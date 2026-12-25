package helper;

import java.util.*;
import pojo.*;

/** Console screens for choosing and typing an ID proof. */
public class IdProofInput {

    // ==================================================================
    //  Console screens
    // ==================================================================

    /** The ID proof type and (normalized) number typed by the user. */
    public static class Entry {
        public final IdProof type;
        public final String number;

        public Entry(IdProof type, String number) {
            this.type = type;
            this.number = number;
        }
    }

    /**
     * Shows the ID proof menu and returns the chosen enum constant.
     * With allowSkip = true, option [0] returns null (for returning visitors).
     */
    public static IdProof chooseType(boolean allowSkip) {
        IdProof[] types = IdProof.values();
        List<String> items = new ArrayList<>();
        for (int i = 0; i < types.length; i++)
            items.add((i + 1) + ". " + String.format("%-17s", types[i].getDisplayName()) + types[i].getFormatHint());
        if (allowSkip) items.add("0. Skip (keep existing ID proof)");
        ConsoleUI.menu("SELECT ID PROOF", null, items.toArray(new String[0]));

        while (true) {
            String s = ConsoleInput.ask("Select ID proof: ");
            if (allowSkip && s.equals("0")) return null;
            try {
                int c = Integer.parseInt(s);
                if (c >= 1 && c <= types.length) return types[c - 1];
            } catch (NumberFormatException e) {
                // handled by the message below
            }
            ConsoleUI.error("Enter a number from the menu.");
        }
    }

    /** Asks for the number of this ID type until it is valid; returns it normalized. */
    public static String readNumber(IdProof p) {
        ConsoleUI.note("Format: " + p.getFormatHint());
        while (true) {
            String number = p.normalize(ConsoleInput.ask(p.getDisplayName() + " number: "));
            if (p.isValid(number)) {
                List<String[]> rows = new ArrayList<>();
                rows.add(new String[] { "Type", p.getDisplayName() });
                rows.add(new String[] { "Number", p.format(number) });
                ConsoleUI.card("ID PROOF ACCEPTED", rows);
                return number;
            }
            ConsoleUI.error("Invalid " + p.getDisplayName() + " number. Expected: " + p.getFormatHint());
        }
    }

    /**
     * Full ID proof step for a visitor: choose the type, type the number, check it.
     * A returning visitor who already has an ID proof may skip (returns null = keep the saved one).
     */
    public static Entry askFor(Visitor existing) {
        boolean canSkip = existing != null && existing.getIdProof() != null;
        if (canSkip) ConsoleUI.note("Saved ID proof: " + IdProof.describe(existing.getIdProof(), existing.getIdNumber()));
        IdProof type = chooseType(canSkip);
        if (type == null) return null;
        String number = readNumber(type);
        if (canSkip && existing.getIdProof() == type) {
            if (type.matches(existing.getIdNumber(), number)) ConsoleUI.ok("ID matches the saved record.");
            else ConsoleUI.note("This is a different ID number. The record will be updated.");
        }
        return new Entry(type, number);
    }
}
