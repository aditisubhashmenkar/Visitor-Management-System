package pojo;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

/**
 * ID proof types as an enum: AADHAAR_CARD, PAN_CARD, DRIVING_LICENCE, COMPANY_ID.
 * A Visitor stores the enum constant itself plus the ID number - no text field for the proof.
 */
public enum IdProof {

    AADHAAR_CARD("Aadhaar Card", "Aadhaar", "[2-9][0-9]{11}", "12 digits, e.g. 2345 6789 0123"),
    PAN_CARD("PAN Card", "PAN", "[A-Z]{5}[0-9]{4}[A-Z]", "10 characters, e.g. ABCDE1234F"),
    DRIVING_LICENCE("Driving Licence", "DL", "[A-Z]{2}[0-9]{13}", "15 characters, e.g. MH12 2019 0001234"),
    COMPANY_ID("Company ID", "Company ID", "[A-Z0-9-]{3,15}", "3-15 letters/digits, e.g. EMP-1024");

    private final String displayName;
    private final String shortName;
    private final String pattern;
    private final String formatHint;

    IdProof(String displayName, String shortName, String pattern, String formatHint) {
        this.displayName = displayName;
        this.shortName = shortName;
        this.pattern = pattern;
        this.formatHint = formatHint;
    }

    public String getDisplayName() { return displayName; }
    public String getShortName() { return shortName; }
    public String getFormatHint() { return formatHint; }

    // ==================================================================
    //  Validation and formatting
    // ==================================================================

    /** Trim, upper-case, and remove spaces/hyphens (Company IDs keep their hyphen). */
    public String normalize(String input) {
        String s = input.trim().toUpperCase();
        if (this != COMPANY_ID) {
            s = s.replaceAll("[\\s-]", "");
        }
        return s;
    }

    public boolean isValid(String normalizedNumber) {
        return normalizedNumber.matches(pattern);
    }

    /** Readable form: 2345 6789 0123 / MH12 2019 0001234 / ABCDE1234F. */
    public String format(String normalizedNumber) {
        if ((this == AADHAAR_CARD || this == DRIVING_LICENCE) && normalizedNumber.length() > 8) {
            return normalizedNumber.substring(0, 4) + " "
                 + normalizedNumber.substring(4, 8) + " "
                 + normalizedNumber.substring(8);
        }
        return normalizedNumber;
    }

    /** True if the typed text is the same ID number (spaces and letter case are ignored). */
    public boolean matches(String storedNumber, String typed) {
        if (storedNumber == null || typed == null || typed.trim().isEmpty()) return false;
        return normalize(typed).equals(storedNumber);
    }

    /** Text for screens, e.g. "Aadhaar Card - 2345 6789 0123"; "-" when there is no proof. */
    public static String describe(IdProof type, String number) {
        if (type == null || number == null || number.isEmpty()) return "-";
        return type.displayName + " - " + type.format(number);
    }

    /** Enum constant from its saved name (e.g. "PAN_CARD"); null if empty or unknown. */
    public static IdProof fromName(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return valueOf(text.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
