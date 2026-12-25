package main;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import pojo.*;
import helper.*;
import dao.*;

class GuardMenu {
    private final SecurityGuard me;

    GuardMenu(SecurityGuard me) { this.me = me; }

        public void show() {
        while (true) {
            ConsoleUI.menu("SECURITY GUARD MENU", me.getName(),
                "1. Register visitor entry", "2. Check-in visitor", "3. Check-out visitor",
                "4. Search visitor", "5. Visitors waiting or inside", "6. Visitors inside - by flat no.",
                "7. Total visitor history", "0. Logout");
            switch (ConsoleInput.ask("Choose: ")) {
                case "1": registerVisitorEntry(); break;
                case "2": checkInVisitor(); break;
                case "3": checkOutVisitor(); break;
                case "4": searchVisitor(); break;
                case "5": viewActiveVisitors(); break;
                case "6": viewInsideByFlat(); break;
                case "7": viewTotalHistory(); break;
                case "0": ConsoleUI.ok("Logged out."); return;
                default: ConsoleUI.error("Invalid choice.");
            }
        }
    }

    /** A visitor arrives at the gate: the guard records the details and the request goes to the resident. */
    public void registerVisitorEntry() {
        ConsoleUI.menu("REGISTER VISITOR ENTRY", null, "Enter the visitor's details below");
        String name = ConsoleInput.ask("Visitor name: ");
        if (name.isEmpty()) { ConsoleUI.error("Visitor name is required."); return; }
        String phone = ConsoleInput.askPhone("Visitor mobile");
        if (phone == null) { ConsoleUI.note("Cancelled."); return; }
        String flat = ConsoleInput.ask("Flat number: ");
        Resident r = UserDAO.findResidentByFlat(flat);
        if (r == null) { ConsoleUI.error("No resident is registered for flat " + flat + "."); return; }
        String purpose = ConsoleInput.ask("Purpose of visit: ");
        IdProofInput.Entry id = IdProofInput.askFor(VisitorDAO.findVisitorByPhone(phone));   // null = keep the saved ID proof
        String[] d = ConsoleInput.askEntryDetails();
        Visitor v = VisitorDAO.registerVisitor(name, phone, "", id == null ? null : id.type, id == null ? "" : id.number);
        Visit visit = VisitDAO.createVisitRequest(v, r, purpose, java.time.LocalDateTime.now().withNano(0), d, me.getName());
        ConsoleUI.visitCard("VISIT REGISTERED - REQUEST SENT TO FLAT " + r.getFlatNo().toUpperCase(), visit);
        ConsoleUI.note("Date and time were recorded automatically. The resident or a family member of flat "
            + r.getFlatNo() + " must approve it, then use Check-in.");
    }

    public void checkInVisitor() {
        List<Visit> waiting = new ArrayList<>();
        for (Visit x : VisitDAO.getVisits()) if (x.getStatus() == ApprovalStatus.APPROVED) waiting.add(x);
        if (waiting.isEmpty()) {
            ConsoleUI.note("No approved visitors to check in. (Pending visitors need the resident's approval first.)");
            return;
        }
        ConsoleUI.visitTable("APPROVED VISITORS WAITING AT THE GATE", waiting);
        int id = ConsoleInput.num("Visit id: ");
        Visit v = VisitDAO.findVisit(id);
        if (v == null) { ConsoleUI.error("No visit with id " + id + "."); return; }
        switch (v.getStatus()) {
            case APPROVED:
                VisitDAO.checkInVisitor(id, me.getName());
                v = VisitDAO.findVisit(id);
                ConsoleUI.emphasis("ALLOW ENTRY", "Visit #" + id + "  -  " + v.getVisitor().getVisitorName(),
                    "Going to flat " + v.getResident().getFlatNo(),
                    "Entry time: " + v.getCheckInTime().format(ConsoleInput.FMT));
                break;
            case PENDING:    ConsoleUI.error("Do NOT allow yet. Waiting for resident approval."); break;
            case REJECTED:   ConsoleUI.error("DENY. Resident rejected this visitor."); break;
            case CHECKED_IN: ConsoleUI.note("Already checked in."); break;
            default:         ConsoleUI.error("Cannot check in. Status: " + v.getStatus());
        }
    }

    public void checkOutVisitor() {
        List<Visit> inside = new ArrayList<>();
        for (Visit x : VisitDAO.getVisits()) if (x.getStatus() == ApprovalStatus.CHECKED_IN) inside.add(x);
        if (inside.isEmpty()) {
            ConsoleUI.note("No visitor is checked in. Use Check-in first (the visit must be APPROVED).");
            return;
        }
        ConsoleUI.visitTable("VISITORS CURRENTLY INSIDE", inside);
        int id = ConsoleInput.num("Visit id: ");
        Visit v = VisitDAO.findVisit(id);
        if (v == null) { ConsoleUI.error("No visit with id " + id + "."); return; }
        switch (v.getStatus()) {
            case CHECKED_IN:
                VisitDAO.checkOutVisitor(id, me.getName());
                v = VisitDAO.findVisit(id);
                ConsoleUI.visitCard("CHECK-OUT COMPLETE", v);
                break;
            case APPROVED:  ConsoleUI.error("Visit #" + id + " is approved but not checked in yet. Use Check-in (option 2) first."); break;
            case PENDING:   ConsoleUI.error("Visit #" + id + " is still waiting for the resident's approval."); break;
            case REJECTED:  ConsoleUI.error("Visit #" + id + " was rejected. The visitor never entered."); break;
            case COMPLETED: ConsoleUI.note("Visit #" + id + " is already checked out."); break;
            default:        ConsoleUI.error("Cannot check out. Status: " + v.getStatus());
        }
    }

    public void searchVisitor() {
        SearchMenu.show();
    }

    public void viewActiveVisitors() {
        List<Visit> active = new ArrayList<>();
        for (Visit v : VisitDAO.getVisits())
            if (v.getStatus() == ApprovalStatus.PENDING || v.getStatus() == ApprovalStatus.APPROVED
                || v.getStatus() == ApprovalStatus.CHECKED_IN) active.add(v);
        ConsoleUI.visitTable("VISITORS WAITING OR INSIDE", active);
    }

    /** Who (and how many) are inside for one flat. Blank flat number = count for every flat. */
    public void viewInsideByFlat() {
        String flat = ConsoleInput.ask("Flat number (blank = all flats): ");
        if (flat.isEmpty()) {
            java.util.Map<String, Integer> count = new java.util.TreeMap<>();
            for (Visit v : VisitDAO.getVisits())
                if (v.getStatus() == ApprovalStatus.CHECKED_IN) count.merge(v.getResident().getFlatNo().toUpperCase(), 1, Integer::sum);
            if (count.isEmpty()) { ConsoleUI.note("No visitor is inside right now."); return; }
            List<String[]> rows = new ArrayList<>();
            int total = 0;
            for (java.util.Map.Entry<String, Integer> e : count.entrySet()) {
                rows.add(new String[] { e.getKey(), String.valueOf(e.getValue()) });
                total += e.getValue();
            }
            ConsoleUI.table("VISITORS INSIDE - ALL FLATS", new String[] { "Flat", "Inside" }, rows, new int[] { 10, 8 });
            ConsoleUI.note("Total visitors inside the society: " + total);
            return;
        }
        if (UserDAO.findResidentByFlat(flat) == null) { ConsoleUI.error("No resident is registered for flat " + flat + "."); return; }
        List<Visit> inside = VisitDAO.getInsideByFlat(flat);
        ConsoleUI.visitTable("VISITORS INSIDE - FLAT " + flat.toUpperCase(), inside);
        if (!inside.isEmpty()) ConsoleUI.note(inside.size() + " visitor(s) inside flat " + flat.toUpperCase() + ".");
    }

    /** Every visit ever recorded, newest last (same list the admin sees). */
    public void viewTotalHistory() {
        ConsoleUI.visitTable("TOTAL VISITOR HISTORY", VisitDAO.getVisits());
        ConsoleUI.note("Total visits recorded: " + VisitDAO.getVisits().size());
    }
}
