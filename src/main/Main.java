package main;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import pojo.*;
import helper.*;
import dao.*;

public class Main {
    public static void main(String[] args) {
        ConsoleUI.init();
        try (java.sql.Connection c = DBConnection.get()) {
            // connection test
        } catch (java.sql.SQLException e) {
            ConsoleUI.error("Cannot connect to MySQL: " + e.getMessage());
            ConsoleUI.note("Start MySQL, run database.sql and keep the connector jar in the lib folder.");
            return;
        }

        while (true) {
            ConsoleUI.banner("SOCIETY VISITOR MANAGEMENT SYSTEM");
            ConsoleUI.menu("MAIN MENU", null, "1. Login", "2. Register as Resident", "0. Exit");
            String c = ConsoleInput.ask("Choose: ");
            if (c.equals("0")) { ConsoleUI.ok("Thank you. Bye!"); return; }
            if (c.equals("2")) { guarded(() -> register()); continue; }
            if (!c.equals("1")) { ConsoleUI.error("Invalid choice."); continue; }
            guarded(() -> login());
        }
    }

    /** A database error returns to the main menu instead of closing the program. */
    static void guarded(Runnable action) {
        try { action.run(); }
        catch (DaoException e) { ConsoleUI.error("Database error: " + e.getMessage()); }
    }

    static void login() {
        ConsoleUI.menu("LOGIN", null, "Log in with your email and password");
        String email = ConsoleInput.ask("Email: ");
        String pass = ConsoleInput.ask("Password: ");
        User u = Validator.isValidEmail(email) ? UserDAO.login(email, pass) : null;
        if (u == null) { ConsoleUI.error("Invalid email or password."); return; }
        String role = u instanceof Admin ? "Admin" : u instanceof FlatMember ? ((FlatMember) u).getRoleLabel() : "Security Guard";
        ConsoleUI.ok("Welcome, " + u.getName() + " (" + role + ")");
        if (u instanceof Admin) new AdminMenu((Admin) u).show();
        else if (u instanceof FlatMember) new FlatMenu((FlatMember) u).show();
        else {
            SecurityGuard g = (SecurityGuard) u;
            int logId = GuardLogDAO.login(g);                 // login time
            try {
                new GuardMenu(g).show();
            } finally {
                GuardLogDAO.logout(logId);                    // logout time
            }
        }
    }

    static void register() {
        ConsoleUI.menu("RESIDENT REGISTRATION", null, "Enter your details below");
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
        String flat = ConsoleInput.ask("Flat no: ");
        if (flat.isEmpty()) { ConsoleUI.error("Flat no is required."); return; }
        String occ = ConsoleInput.askOccupancy();
        if (occ == null) { ConsoleUI.note("Cancelled."); return; }
        if (UserDAO.occupancyTaken(flat, occ)) { ConsoleUI.error("Flat " + flat + " already has a registered " + occ + "."); return; }
        UserDAO.createResident(name, email, phone, pass, flat, occ, age);
        ConsoleUI.ok("Registered as " + occ + " of flat " + flat + ". You can now log in with your email and password.");
    }
}

