package helper;


/** Input checks for email, phone and password. */
public class Validator {
    private static final String EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";

    /** name@example.com style, no spaces, no double dots. */
    public static boolean isValidEmail(String s) {
        return s != null && s.length() <= 60 && s.matches(EMAIL) && !s.contains("..");
    }

    /** Indian mobile number: exactly 10 digits, starting with 6, 7, 8 or 9. */
    public static boolean isValidPhone(String s) {
        return s != null && s.matches("[6-9][0-9]{9}");
    }

    /** 4 to 30 characters, and no | (that character separates fields in the data files). */
    public static boolean isValidPassword(String s) {
        return s != null && s.length() >= 4 && s.length() <= 30 && !s.contains("|");
    }
}
