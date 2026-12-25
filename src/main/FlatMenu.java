package main;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import pojo.*;
import helper.*;
import dao.*;

class FlatMenu {
    private final FlatMember me;

    FlatMenu(FlatMember me) { this.me = me; }

    void show() {
        if (me instanceof Resident) residentMenu();
        else familyMenu();
    }

        private void familyMenu() {
        while (true) {
            ConsoleUI.menu("FAMILY MEMBER MENU", me.getName() + "  |  Flat " + me.getFlatNo(),
                "1. View visitor requests (approve / reject)", "2. Pre-approve a visitor",
                "3. Flat visitor history", "0. Logout");
            switch (ConsoleInput.ask("Choose: ")) {
                case "1": handleRequests(); break;
                case "2": requestVisit(); break;
                case "3": viewFlatVisits(); break;
                case "0": ConsoleUI.ok("Logged out."); return;
                default: ConsoleUI.error("Invalid choice.");
            }
        }
    }

        private void residentMenu() {
        while (true) {
            ConsoleUI.menu("RESIDENT MENU", me.getName() + "  |  Flat " + me.getFlatNo() + " (" + me.getRelation() + ")",
                "1. View visitor requests (approve / reject)", "2. Pre-approve a visitor",
                "3. Flat visitor history", "4. Cancel visit", "5. Family members (add / view / remove)", "0. Logout");
            switch (ConsoleInput.ask("Choose: ")) {
                case "1": handleRequests(); break;
                case "2": requestVisit(); break;
                case "3": viewFlatVisits(); break;
                case "4": cancelVisit(); break;
                case "5": manageFamily(); break;
                case "0": ConsoleUI.ok("Logged out."); return;
                default: ConsoleUI.error("Invalid choice.");
            }
        }
    }

    public void cancelVisit() {
        int id = ConsoleInput.num("Visit id to cancel: ");
        if (VisitDAO.cancelVisit(id, (Resident) me)) ConsoleUI.ok("Visit cancelled.");
        else ConsoleUI.error("Cannot cancel (wrong id, not yours, or already in progress).");
    }

    // ---------- family members ----------
    public void manageFamily() {
        while (true) {
            ConsoleUI.menu("FAMILY MEMBERS", "Flat " + me.getFlatNo() + " (" + me.getRelation() + ")",
                "1. Add family member", "2. View family members", "3. Remove family member", "0. Back");
            switch (ConsoleInput.ask("Choose: ")) {
                case "1": addFamilyMember(); break;
                case "2": showFamily(UserDAO.getFamilyMembers((Resident) me)); break;
                case "3": removeFamilyMember(); break;
                case "0": return;
                default: ConsoleUI.error("Invalid choice.");
            }
        }
    }

    private void addFamilyMember() {
        ConsoleUI.menu("ADD FAMILY MEMBER", null, "They can log in with their email and password,",
            "and approve or reject visitors of flat " + me.getFlatNo() + ".");
        String name = ConsoleInput.ask("Name: ");
        if (name.isEmpty()) { ConsoleUI.error("Name is required."); return; }
        String email = ConsoleInput.askEmail("Email", false);
        if (email == null) { ConsoleUI.note("Cancelled."); return; }
        if (UserDAO.emailExists(email)) { ConsoleUI.error("This email is already registered."); return; }
        String relation = ConsoleInput.ask("Relation to you (e.g. Wife, Son, Father): ");
        if (relation.isEmpty()) { ConsoleUI.error("Relation is required."); return; }
        int age = ConsoleInput.askAge();
        if (age < 0) { ConsoleUI.note("Cancelled."); return; }
        String phone = ConsoleInput.askPhone("Phone");
        if (phone == null) { ConsoleUI.note("Cancelled."); return; }
        if (UserDAO.phoneExists(phone)) { ConsoleUI.error("This phone is already registered."); return; }
        String pass = ConsoleInput.askPassword("Password");
        if (pass == null) { ConsoleUI.note("Cancelled."); return; }
        UserDAO.createFamilyMember(name, email, phone, pass, me.getFlatNo(), relation, age, me.getUserId());
        ConsoleUI.ok(name + " (" + relation + ", " + age + ") added. They can log in with the email " + email + ".");
    }

    private void showFamily(List<FamilyMember> list) {
        if (list.isEmpty()) { ConsoleUI.note("No family members added yet."); return; }
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            FamilyMember f = list.get(i);
            rows.add(new String[] { String.valueOf(i + 1), f.getName(), f.getRelation(), String.valueOf(f.getAge()),
                f.getEmail(), f.getPhone() });
        }
        ConsoleUI.table("FAMILY MEMBERS - FLAT " + me.getFlatNo() + " (" + me.getRelation().toUpperCase() + ")",
            new String[] { "No", "Name", "Relation", "Age", "Email", "Phone" }, rows,
            new int[] { 3, 18, 12, 3, 28, 10 });
    }

    private void removeFamilyMember() {
        List<FamilyMember> list = UserDAO.getFamilyMembers((Resident) me);
        if (list.isEmpty()) { ConsoleUI.note("No family members to remove."); return; }
        showFamily(list);
        int n = ConsoleInput.num("Number to remove (0 = cancel): ");
        if (n == 0) { ConsoleUI.note("Cancelled."); return; }
        if (n < 1 || n > list.size()) { ConsoleUI.error("Invalid number."); return; }
        FamilyMember f = list.get(n - 1);
        UserDAO.removeUser(f);
        ConsoleUI.ok(f.getName() + " was removed.");
    }

    protected boolean sameFlat(Visit v) {
        return v.getResident().getFlatNo().equalsIgnoreCase(me.getFlatNo());
    }

    /** The resident of this flat (visits are always saved under the resident). */
    protected Resident owner() {
        return me instanceof Resident ? (Resident) me : UserDAO.findResidentByFlat(me.getFlatNo());
    }

    /** Visitors registered by the guard wait here. Any member of the flat can decide. */
    public void handleRequests() {
        List<String[]> rows = new ArrayList<>();
        for (Visit v : VisitDAO.getVisits())
            if (sameFlat(v) && v.getStatus() == ApprovalStatus.PENDING)
                rows.add(new String[] { String.valueOf(v.getVisitId()), v.getVisitor().getVisitorName(), v.getVisitor().getPhone(),
                    v.getPurpose(), ConsoleUI.shortType(v), ConsoleUI.vehicleText(v),
                    v.getVisitDateTime().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm")) });
        if (rows.isEmpty()) { ConsoleUI.note("No pending visitor requests for flat " + me.getFlatNo() + "."); return; }
        ConsoleUI.table("PENDING VISITOR REQUESTS - FLAT " + me.getFlatNo(),
            new String[] { "ID", "Visitor", "Mobile", "Purpose", "Type", "Vehicle", "Registered" }, rows,
            new int[] { 3, 14, 10, 16, 18, 18, 11 });
        int id = ConsoleInput.num("Visit id: ");
        Visit v = VisitDAO.findVisit(id);
        if (v == null || !sameFlat(v) || v.getStatus() != ApprovalStatus.PENDING) { ConsoleUI.error("Invalid id."); return; }
        String d = ConsoleInput.ask("Approve (A) / Reject (R): ");
        String by = me.getName() + " (" + me.getRoleLabel() + ")";
        if (d.equalsIgnoreCase("A")) { VisitDAO.approveVisit(id, by); ConsoleUI.ok("Visitor approved by " + by + ". The guard can now check them in."); }
        else if (d.equalsIgnoreCase("R")) { VisitDAO.rejectVisit(id, by); ConsoleUI.ok("Visitor rejected by " + by + "."); }
        else ConsoleUI.note("No change.");
    }

    /** Pre-approve a visitor before they arrive. The visit is approved straight away. */
    public void requestVisit() {
        Resident owner = owner();
        if (owner == null) { ConsoleUI.error("No resident is registered for flat " + me.getFlatNo() + "."); return; }
        ConsoleUI.menu("PRE-APPROVE A VISITOR", null, "Enter the visitor's details below");
        String name = ConsoleInput.ask("Visitor name: ");
        if (name.isEmpty()) { ConsoleUI.error("Visitor name is required."); return; }
        String phone = ConsoleInput.askPhone("Visitor phone");
        if (phone == null) { ConsoleUI.note("Cancelled."); return; }
        String email = ConsoleInput.askEmail("Visitor email", true);
        if (email == null) { ConsoleUI.note("Cancelled."); return; }
        IdProofInput.Entry id = IdProofInput.askFor(VisitorDAO.findVisitorByPhone(phone));   // null = keep the saved ID proof
        String purpose = ConsoleInput.ask("Purpose: ");
        java.time.LocalDateTime when = java.time.LocalDateTime.now().withNano(0); // taken automatically
        String[] d = ConsoleInput.askEntryDetails();
        Visitor v = VisitorDAO.registerVisitor(name, phone, email, id == null ? null : id.type, id == null ? "" : id.number);
        Visit visit = VisitDAO.createVisitRequest(v, owner, purpose, when, d, "");
        VisitDAO.approveVisit(visit.getVisitId(), me.getName() + " (" + me.getRoleLabel() + ")");
        visit = VisitDAO.findVisit(visit.getVisitId());
        ConsoleUI.visitCard("VISIT PRE-APPROVED", visit);
        ConsoleUI.note("Give the visitor Visit ID " + visit.getVisitId() + ". The guard uses it to check them in.");
    }

    /** All visits of this flat, whoever in the flat handled them. */
    public void viewFlatVisits() {
        List<Visit> list = new ArrayList<>();
        for (Visit v : VisitDAO.getVisits()) if (sameFlat(v)) list.add(v);
        ConsoleUI.visitTable("VISITOR HISTORY - FLAT " + me.getFlatNo(), list);
    }
}
