package helper;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import pojo.*;

/** Small helper for reading input from the console. */
public class ConsoleInput {
    private static final Scanner SC = new Scanner(System.in);
    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public static String ask(String prompt) {
        ConsoleUI.prompt(prompt);
        return SC.nextLine().trim();
    }

    public static int num(String prompt) {
        try {
            return Integer.parseInt(ask(prompt));
        } catch (Exception e) {
            return -1;
        }
    }

    /** Age 1 to 120. Asks again until valid. Typing 0 cancels (returns -1). */
    public static int askAge() {
        while (true) {
            String s = ask("Age (0 = cancel): ");
            if (s.equals("0")) return -1;
            try {
                int a = Integer.parseInt(s);
                if (a >= 1 && a <= 120) return a;
            } catch (NumberFormatException e) { /* fall through */ }
            ConsoleUI.error("Enter a valid age between 1 and 120.");
        }
    }

    /** Owner or Tenant. Returns null if cancelled (0). */
    public static String askOccupancy() {
        ConsoleUI.choices("1. Owner", "2. Tenant");
        while (true) {
            String s = ask("You are (0 = cancel): ");
            if (s.equals("0")) return null;
            if (s.equals("1")) return Resident.OWNER;
            if (s.equals("2")) return Resident.TENANT;
            ConsoleUI.error("Enter 1 for Owner or 2 for Tenant.");
        }
    }

    /** Mobile number. Asks again until it is valid. Typing 0 cancels (returns null). */
    public static String askPhone(String label) {
        while (true) {
            String s = ask(label + " (10 digits, 0 = cancel): ");
            if (s.equals("0")) return null;
            if (Validator.isValidPhone(s)) return s;
            ConsoleUI.error("Invalid mobile number. Enter 10 digits starting with 6, 7, 8 or 9.");
        }
    }

    /** Email. Asks again until it is valid. Typing 0 cancels (returns null). With optional = true a blank is accepted (returns ""). */
    public static String askEmail(String label, boolean optional) {
        while (true) {
            String s = ask(label + (optional ? " (blank = skip, 0 = cancel): " : " (0 = cancel): "));
            if (s.equals("0")) return null;
            if (optional && s.isEmpty()) return "";
            if (Validator.isValidEmail(s)) return s.toLowerCase();
            ConsoleUI.error("Invalid email. Example: name@example.com");
        }
    }

    /** Password (4-30 characters). Asks again until it is valid. Typing 0 cancels (returns null). */
    public static String askPassword(String label) {
        while (true) {
            String s = ask(label + " (4-30 characters, 0 = cancel): ");
            if (s.equals("0")) return null;
            if (Validator.isValidPassword(s)) return s;
            ConsoleUI.error("Password must be 4 to 30 characters and cannot contain the | character.");
        }
    }

    /** Input fields for visitor type and vehicle. Returns {type, vehicleNo, vehicleType}. */
    public static String[] askEntryDetails() {
        ConsoleUI.choices("1. Guest", "2. Delivery", "3. Vendor");
        String t = ask("Visitor type: ");
        String type = "Guest";
        if (t.equals("2")) {
            String company = ask("Company name: ");
            type = company.isEmpty() ? "Delivery agent" : "Delivery agent - " + company;
        } else if (t.equals("3")) {
            String service = ask("Service (plumber, electrician...): ");
            type = service.isEmpty() ? "Vendor" : "Vendor - " + service;
        }
        String vehNo = "", vehType = "";
        if (ask("Coming with vehicle? (y/n): ").equalsIgnoreCase("y")) {
            vehNo = ask("Vehicle number: ");
            ConsoleUI.choices("1. 2W", "2. 4W", "3. Goods carrier");
            String vt = ask("Vehicle type: ");
            vehType = vt.equals("2") ? "4W" : vt.equals("3") ? "Goods carrier" : "2W";
        }
        return new String[] { type, vehNo, vehType };
    }

    /** Blank input means "now". Returns null if the text is not a valid date and time. */
    public static LocalDateTime dateTime(String prompt) {
        String s = ask(prompt);
        if (s.isEmpty()) return LocalDateTime.now().withSecond(0).withNano(0);
        try {
            return LocalDateTime.parse(s, FMT);
        } catch (Exception e) {
            return null;
        }
    }
}
