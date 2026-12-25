package main;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import pojo.*;
import helper.*;
import dao.*;

class AdminMenu {
    private final Admin me;

    AdminMenu(Admin me) { this.me = me; }

    private void viewGuardTiming() {
        List<GuardLog> logs = GuardLogDAO.findAll();
        if (logs.isEmpty()) { ConsoleUI.note("No guard has logged in yet."); return; }
        List<String[]> rows = new ArrayList<>();
        for (GuardLog g : logs)
            rows.add(new String[] { g.getGuardName(), g.getLoginTime().format(ConsoleInput.FMT),
                g.getLogoutTime() == null ? "Not logged out" : g.getLogoutTime().format(ConsoleInput.FMT),
                g.getLogoutTime() == null ? "-" : Visit.formatDuration(Duration.between(g.getLoginTime(), g.getLogoutTime())) });
        ConsoleUI.table("GUARD LOGIN / LOGOUT TIMING", new String[] { "Guard", "Login", "Logout", "Duty time" }, rows,
            new int[] { 18, 19, 19, 12 });
    }

    private void printReport() {
        Map<ApprovalStatus, Integer> count = VisitDAO.countByStatus();
        long avg = VisitDAO.averageStaySeconds();
        List<String[]> info = new ArrayList<>();
        info.add(new String[] { "Total visitors", String.valueOf(VisitorDAO.count()) });
        info.add(new String[] { "Total visits", String.valueOf(count.values().stream().mapToInt(Integer::intValue).sum()) });
        info.add(new String[] { "Average stay", avg < 0 ? "-" : Visit.formatDuration(Duration.ofSeconds(avg)) });
        ConsoleUI.card("VISITOR REPORT - SUMMARY", info);
        List<String[]> rows = new ArrayList<>();
        for (ApprovalStatus s : ApprovalStatus.values()) {
            int n = count.getOrDefault(s, 0);
            rows.add(new String[] { s.toString(), String.valueOf(n), ConsoleUI.bar(n) });
        }
        ConsoleUI.table("VISITS BY STATUS", new String[] { "Status", "Count", "Chart" }, rows, new int[] { 12, 6, 20 });
    }

        public void show() {
        while (true) {
            ConsoleUI.menu("ADMIN MENU", me.getName(),
                "1. View residents and flat details", "2. Add user (Resident / Guard)",
                "3. All visitors (visitor history)", "4. Guard summary", "5. Search visitor", "6. View reports", "7. Remove user (Resident / Family / Guard)", "8. Guard login / logout timing", "0. Logout");
            switch (ConsoleInput.ask("Choose: ")) {
                case "1": viewResidents(); break;
                case "2": addUser(); break;
                case "3": viewAllVisits(); break;
                case "4": viewGuardSummary(); break;
                case "5": searchVisitor(); break;
                case "6": viewReports(); break;
                case "7": removeUser(); break;
                case "8": viewGuardTiming(); break;
                case "0": ConsoleUI.ok("Logged out."); return;
                default: ConsoleUI.error("Invalid choice.");
            }
        }
    }

    public void viewResidents() {
        List<String[]> rows = new ArrayList<>();
        for (User u : UserDAO.getUsers())
            if (u instanceof FlatMember) {
                FlatMember m = (FlatMember) u;
                String role = m instanceof Resident ? "Resident (" + ((Resident) m).getOccupancy() + ")" : "Family member";
                String rel = m.getRelation().isEmpty() ? "-" : m.getRelation();
                String age = m.getAge() == 0 ? "-" : String.valueOf(m.getAge());
                rows.add(new String[] { m.getFlatNo(), m.getName(), role, rel, age, m.getPhone(), m.getEmail() });
            }
        if (rows.isEmpty()) { ConsoleUI.note("No residents registered."); return; }
        ConsoleUI.table("RESIDENTS AND FAMILY MEMBERS", new String[] { "Flat", "Name", "Role", "Relation", "Age", "Phone", "Email" }, rows,
            new int[] { 8, 18, 17, 10, 3, 10, 28 });
    }

    public void addUser() {
        ConsoleUI.menu("ADD USER", "Family members are added by the resident", "1. Resident", "2. Security Guard");
        String r = ConsoleInput.ask("Role: ");
        if (!r.equals("1") && !r.equals("2")) { ConsoleUI.error("Invalid role."); return; }
        String name = ConsoleInput.ask("Name: ");
        if (name.isEmpty()) { ConsoleUI.error("Name is required."); return; }
        String email = ConsoleInput.askEmail("Email", false);
        if (email == null) { ConsoleUI.note("Cancelled."); return; }
        if (UserDAO.emailExists(email)) { ConsoleUI.error("This email is already registered."); return; }
        String phone = ConsoleInput.askPhone("Phone");
        if (phone == null) { ConsoleUI.note("Cancelled."); return; }
        if (UserDAO.phoneExists(phone)) { ConsoleUI.error("This phone is already registered."); return; }
        String pass = ConsoleInput.askPassword("Password");
        if (pass == null) { ConsoleUI.note("Cancelled."); return; }
        int age = ConsoleInput.askAge();
        if (age < 0) { ConsoleUI.note("Cancelled."); return; }
        String flat = r.equals("1") ? ConsoleInput.ask("Flat no: ") : "";
        if (r.equals("1") && flat.isEmpty()) { ConsoleUI.error("Flat no is required."); return; }
        if (r.equals("1")) {
            String occ = ConsoleInput.askOccupancy();
            if (occ == null) { ConsoleUI.note("Cancelled."); return; }
            if (UserDAO.occupancyTaken(flat, occ)) { ConsoleUI.error("Flat " + flat + " already has a registered " + occ + "."); return; }
            UserDAO.createResident(name, email, phone, pass, flat, occ, age);
        } else UserDAO.createUser("GUARD", name, email, phone, pass, flat, age);
        ConsoleUI.ok("User added. They can log in with the email " + email + ".");
    }

    /** Remove a resident, a family member or a guard. The admin and the 3 built-in demo users cannot be removed. */
    public void removeUser() {
        List<User> list = UserDAO.getRemovableUsers();
        if (list.isEmpty()) { ConsoleUI.note("There is no user to remove."); return; }
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            User u = list.get(i);
            String role = u instanceof Resident ? "Resident" : u instanceof FamilyMember ? "Family member" : "Security Guard";
            String flat = u instanceof FlatMember ? ((FlatMember) u).getFlatNo() : "-";
            String rel = u instanceof FlatMember && !((FlatMember) u).getRelation().isEmpty() ? ((FlatMember) u).getRelation() : "-";
            rows.add(new String[] { String.valueOf(i + 1), u.getName(), role, flat, rel,
                u.getAge() == 0 ? "-" : String.valueOf(u.getAge()), u.getPhone() });
        }
        ConsoleUI.table("REMOVE USER", new String[] { "No", "Name", "Role", "Flat", "Relation", "Age", "Phone" }, rows,
            new int[] { 3, 18, 14, 8, 10, 3, 10 });
        int n = ConsoleInput.num("Number to remove (0 = cancel): ");
        if (n == 0) { ConsoleUI.note("Cancelled."); return; }
        if (n < 1 || n > list.size()) { ConsoleUI.error("Invalid number."); return; }
        User u = list.get(n - 1);

        if (u instanceof Resident) {
            Resident r = (Resident) u;
            if (VisitDAO.hasActiveVisits(r)) {
                ConsoleUI.error(r.getName() + " still has visitors waiting, approved or inside. Finish or cancel those visits first.");
                return;
            }
            ConsoleUI.note("Removing " + r.getName() + " will also delete " + UserDAO.getFamilyOf(r).size()
                + " family member(s) and " + VisitDAO.getVisitsOf(r).size() + " visit record(s) of this resident.");
        }
        if (!ConsoleInput.ask("Type YES to remove " + u.getName() + ": ").equalsIgnoreCase("YES")) {
            ConsoleUI.note("Cancelled. Nobody was removed.");
            return;
        }
        if (u instanceof Resident) UserDAO.removeResident((Resident) u);
        else UserDAO.removeUser(u);
        ConsoleUI.ok(u.getName() + " was removed.");
    }

    public void viewAllVisits() {
        ConsoleUI.visitTable("ALL VISITORS (VISITOR HISTORY)", VisitDAO.getVisits());
    }

    /** One action of a guard: registering an entry, checking a visitor in or out. */
    private static class GuardEvent {
        LocalDateTime time;
        String guard, action;
        Visit visit;

        GuardEvent(LocalDateTime time, String guard, String action, Visit visit) {
            this.time = time;
            this.guard = guard;
            this.action = action;
            this.visit = visit;
        }
    }

    /** What every guard did: entries registered, check-ins, check-outs and the last activity. */
    public void viewGuardSummary() {
        List<SecurityGuard> guards = UserDAO.getGuards();
        if (guards.isEmpty()) { ConsoleUI.note("No guards have been added yet."); return; }

        List<GuardEvent> events = new ArrayList<>();
        for (Visit v : VisitDAO.getVisits()) {
            if (!v.getRegisteredBy().isEmpty())
                events.add(new GuardEvent(v.getVisitDateTime(), v.getRegisteredBy(), "Registered entry", v));
            if (!v.getCheckInBy().isEmpty() && v.getCheckInTime() != null)
                events.add(new GuardEvent(v.getCheckInTime(), v.getCheckInBy(), "Check-in", v));
            if (!v.getCheckOutBy().isEmpty() && v.getCheckOutTime() != null)
                events.add(new GuardEvent(v.getCheckOutTime(), v.getCheckOutBy(), "Check-out", v));
        }
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss");

        List<String[]> summary = new ArrayList<>();
        for (SecurityGuard g : guards) {
            int reg = 0, in = 0, out = 0;
            LocalDateTime last = null;
            for (GuardEvent e : events) {
                if (!e.guard.equalsIgnoreCase(g.getName())) continue;
                if (e.action.equals("Registered entry")) reg++;
                else if (e.action.equals("Check-in")) in++;
                else out++;
                if (last == null || e.time.isAfter(last)) last = e.time;
            }
            summary.add(new String[] { g.getName(), String.valueOf(reg), String.valueOf(in), String.valueOf(out),
                last == null ? "-" : last.format(f) });
        }
        ConsoleUI.table("GUARD SUMMARY", new String[] { "Guard", "Registered", "Check-ins", "Check-outs", "Last activity" },
            summary, new int[] { 18, 10, 9, 10, 14 });
    }

    public void searchVisitor() {
        SearchMenu.show();
    }

    public void viewReports() {
        printReport();
    }
}
