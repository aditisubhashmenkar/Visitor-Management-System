package helper;

import java.io.*;
import java.util.*;
import java.time.format.DateTimeFormatter;
import pojo.*;

/** Console user interface helpers ("Control Room" theme): framed menus with solid title bars, grid tables,
 *  coloured status tags and message labels (core Java only). */
public class ConsoleUI {
    private static String H, V, TL, TR, BL, BR, TJ, BJ, LJ, RJ, X;                 // light lines
    private static String HH, HTL, HTJ, HTR, HLJ, HX, HRJ;                         // table header lines (double top / rule)
    private static String DH, DV, DTL, DTR, DBL, DBR, DLJ, DRJ;                    // double lines (banner, emphasis)
    private static String BAR, ARROW, SEP, TICK, HOME;
    private static boolean unicode = true;

    public static final int MAX_TOTAL = 120;   // widest table (characters); longer cells are shortened with ...
    public static boolean ROW_LINES = true;    // true = draw a line between every table row (false = more compact)
    private static final int PANEL = 62;       // width of menus, cards and the banner

    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");

    // ---------- colours (ANSI 256-colour) ----------
    private static boolean color = true;
    private static final String RESET = "\u001B[0m", BOLD = "\u001B[1m";
    private static String fg(int n) { return "\u001B[38;5;" + n + "m"; }
    private static String bgc(int n) { return "\u001B[48;5;" + n + "m"; }
    private static final String WHITE = fg(231), GOLD = fg(220), BLUE = fg(33), STEEL = fg(67), GRAY = fg(244),
        RED = fg(196), GREEN = fg(46), LIGHT = fg(117);

    static { setStyle(true); }

    /** Call once at start. On Windows it switches the console to UTF-8 so the box characters display.
     *  java -Dui.ascii=true  : plain + - | characters instead of box characters
     *  java -Dui.nocolor=true: no colours (also off when the output is not a terminal, or NO_COLOR is set) */
    public static void init() {
        boolean ascii = System.getProperty("ui.ascii") != null;
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        if (!ascii && windows) {
            try {
                new ProcessBuilder("cmd", "/c", "chcp 65001 >nul").inheritIO().start().waitFor();
            } catch (Exception e) {
                ascii = true;
            }
        }
        if (!ascii) {
            try {
                System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8"));
            } catch (Exception e) {
                ascii = true;
            }
        }
        setStyle(!ascii);
        color = System.getProperty("ui.color") != null
            || (System.getProperty("ui.nocolor") == null && System.getenv("NO_COLOR") == null && System.console() != null);
    }

    private static void setStyle(boolean u) {
        unicode = u;
        if (u) {
            H = "─"; V = "│"; TL = "┌"; TR = "┐"; BL = "└"; BR = "┘";
            TJ = "┬"; BJ = "┴"; LJ = "├"; RJ = "┤"; X = "┼";
            HH = "═"; HTL = "╒"; HTJ = "╤"; HTR = "╕"; HLJ = "╞"; HX = "╪"; HRJ = "╡";
            DH = "═"; DV = "║"; DTL = "╔"; DTR = "╗"; DBL = "╚"; DBR = "╝";
            DLJ = "╠"; DRJ = "╣";
            BAR = "█"; ARROW = "►"; SEP = "›"; TICK = "✔"; HOME = "⌂  ";
        } else {
            H = "-"; V = "|"; TL = "+"; TR = "+"; BL = "+"; BR = "+"; TJ = "+"; BJ = "+"; LJ = "+"; RJ = "+"; X = "+";
            HH = "="; HTL = "+"; HTJ = "+"; HTR = "+"; HLJ = "+"; HX = "+"; HRJ = "+";
            DH = "="; DV = "|"; DTL = "+"; DTR = "+"; DBL = "+"; DBR = "+"; DLJ = "+"; DRJ = "+";
            BAR = "#"; ARROW = ">"; SEP = ":"; TICK = "[OK]"; HOME = "";
        }
    }

    /** Wraps text in a colour. Always paint AFTER padding, so the colour codes never change the width. */
    private static String paint(String code, String text) {
        return color ? code + text + RESET : text;
    }

    /** Colour style of a status tag (solid background), or null when the text is not a status. */
    private static String statusStyle(String t) {
        switch (t) {
            case "PENDING":    return bgc(178) + fg(16) + BOLD;
            case "APPROVED":   return bgc(34) + WHITE + BOLD;
            case "REJECTED":   return bgc(160) + WHITE + BOLD;
            case "CANCELLED":  return bgc(160) + WHITE + BOLD;
            case "CHECKED_IN": return bgc(33) + WHITE + BOLD;
            case "COMPLETED":  return bgc(244) + WHITE + BOLD;
            default:           return null;
        }
    }

    // ---------- text helpers ----------
    public static String rep(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }

    private static String pad(String s, int w) {
        if (s.length() > w) s = w > 3 ? s.substring(0, w - 3) + "..." : s.substring(0, w);
        return s + rep(" ", w - s.length());
    }

    private static String center(String s, int w) {
        if (s.length() > w) s = s.substring(0, w);
        int left = (w - s.length()) / 2;
        return rep(" ", left) + s + rep(" ", w - s.length() - left);
    }

    public static String bar(int n) { return rep(BAR, Math.min(n, 20)); }

    // ---------- messages ----------
    private static void label(String bgStyle, String name, String msg) {
        System.out.println("  " + (color ? paint(bgStyle, " " + name + " ") : "[" + name + "]") + " " + msg);
    }
    public static void ok(String msg)    { label(bgc(34) + WHITE + BOLD, "OK", msg); }
    public static void error(String msg) { label(bgc(160) + WHITE + BOLD, "ERROR", msg); }
    public static void note(String msg)  { label(bgc(178) + fg(16) + BOLD, "NOTE", msg); }

    /** Input prompt:  "> Label : "  (gold arrow). A trailing ":" in the text is ignored. */
    public static void prompt(String text) {
        String t = text.trim();
        if (t.endsWith(":")) t = t.substring(0, t.length() - 1).trim();
        System.out.print("  " + paint(GOLD + BOLD, ARROW) + " " + t + paint(GRAY, " : "));
    }

    /** One-line choice list, e.g. choices("1. Guest", "2. Delivery")  ->  [1] Guest   [2] Delivery */
    public static void choices(String... items) {
        StringBuilder sb = new StringBuilder("  ");
        for (String it : items) sb.append(key(it)).append("   ");
        System.out.println(sb.toString().replaceAll("\\s+$", ""));
    }

    /** Solid title bar of the given inner width. */
    private static String titleBar(String text, int w) {
        if (!color) return "== " + text + " ==";
        return paint(bgc(33) + WHITE + BOLD, pad(" " + text, w + 2));
    }

    /** Section heading: a blue title chip. */
    public static void section(String title) {
        System.out.println();
        System.out.println(color ? paint(bgc(33) + WHITE + BOLD, " " + title + " ") : "== " + title + " ==");
    }

    /** "1. Login" becomes a gold "[1] Login" (0 is red). Text without a number is returned as it is. */
    private static String key(String item) {
        int dot = item.indexOf('.');
        if (dot < 1 || !item.substring(0, dot).matches("\\d+")) return item;
        String n = item.substring(0, dot);
        return paint((n.equals("0") ? RED : GOLD) + BOLD, "[" + n + "]") + " " + item.substring(dot + 1).trim();
    }

    // ---------- boxes ----------
    /** Big double-line title box with the tagline underneath. */
    public static void banner(String title) {
        String tag = unicode ? "SAFE   |   SMART   |   SIMPLE" : "Safe  |  Smart  |  Simple";
        int w = Math.max(title.length() + 12, PANEL);
        String edge = GOLD + BOLD;
        System.out.println();
        System.out.println(paint(edge, DTL + rep(DH, w) + DTR));
        System.out.println(paint(edge, DV) + paint(bgc(17) + WHITE + BOLD, center(HOME + title, w)) + paint(edge, DV));
        System.out.println(paint(edge, DLJ + rep(DH, w) + DRJ));
        System.out.println(paint(edge, DV) + paint(GOLD, center(tag, w)) + paint(edge, DV));
        System.out.println(paint(edge, DBL + rep(DH, w) + DBR));
    }

    /** Menu: solid title bar (with optional subtitle), the items as [n] lines inside a frame.
     *  Pass items already numbered, e.g. "1. Login"; lines without a number are printed as plain text. */
    public static void menu(String title, String subtitle, String... items) {
        String head = title + (subtitle == null ? "" : "   -   " + subtitle);
        int w = Math.max(PANEL, head.length() + 6);
        for (String it : items) w = Math.max(w, it.length() + 8);
        System.out.println();
        System.out.println(titleBar(head, w));
        for (String it : items) {
            int dot = it.indexOf('.');
            boolean numbered = dot >= 1 && it.substring(0, dot).matches("\\d+");
            String text = numbered ? "[" + it.substring(0, dot) + "] " + it.substring(dot + 1).trim() : it;
            String shown = numbered ? key(it) : paint(GRAY, it);
            System.out.println(paint(BLUE, V) + " " + shown + rep(" ", Math.max(0, w - 1 - text.length())) + paint(BLUE, V));
        }
        System.out.println(paint(BLUE, BL + rep(H, w) + BR));
    }

    /** Details block with "Label > value" rows inside a frame (status values become coloured tags). */
    public static void card(String title, List<String[]> rows) {
        int lw = 0, vw = 0;
        for (String[] r : rows) { lw = Math.max(lw, r[0].length()); vw = Math.max(vw, r[1].length()); }
        int cap = Math.max(20, MAX_TOTAL - lw - 12);
        vw = Math.min(vw, cap);
        int w = Math.max(Math.max(PANEL, title.length() + 6), lw + vw + 9);
        System.out.println();
        System.out.println(titleBar(title, w));
        for (String[] r : rows) {
            String v = r[1].length() > cap ? pad(r[1], cap).trim() : r[1];
            String st = statusStyle(v);
            String shown = st != null ? paint(st, " " + v + " ") : paint(LIGHT + BOLD, v);
            int vis = v.length() + (st != null ? 2 : 0);
            System.out.println(paint(BLUE, V) + " " + paint(GOLD, pad(r[0], lw)) + paint(GRAY, " " + SEP + " ") + shown
                + rep(" ", Math.max(0, w - lw - vis - 4)) + paint(BLUE, V));
        }
        System.out.println(paint(BLUE, BL + rep(H, w) + BR));
    }

    /** Strong double-line green box for important results such as ALLOW ENTRY. */
    public static void emphasis(String head, String... lines) {
        String h = unicode ? TICK + "  " + head + "  " + TICK : head;
        int w = Math.max(40, h.length() + 8);
        for (String l : lines) w = Math.max(w, l.length() + 6);
        String edge = GREEN + BOLD;
        System.out.println();
        System.out.println(paint(edge, DTL + rep(DH, w) + DTR));
        System.out.println(paint(edge, DV) + paint(bgc(28) + WHITE + BOLD, center(h, w)) + paint(edge, DV));
        for (String l : lines) System.out.println(paint(edge, DV) + center(l, w) + paint(edge, DV));
        System.out.println(paint(edge, DBL + rep(DH, w) + DBR));
    }

    // ---------- table ----------
    private static int totalWidth(int[] w) {
        int t = 1;
        for (int x : w) t += x + 3;
        return t;
    }

    private static void border(String fill, String left, String mid, String right, int[] w) {
        StringBuilder sb = new StringBuilder(left);
        for (int i = 0; i < w.length; i++) sb.append(rep(fill, w[i] + 2)).append(i == w.length - 1 ? right : mid);
        System.out.println(paint(STEEL, sb.toString()));
    }

    private static void row(String[] cells, int[] w, boolean header) {
        String vb = paint(STEEL, V);
        StringBuilder sb = new StringBuilder(vb);
        for (int i = 0; i < w.length; i++) {
            String p = pad(cells[i], w[i]);
            String t = p.trim();
            String cell;
            if (header) cell = " " + paint(GOLD + BOLD, p) + " ";
            else if (statusStyle(t) != null) cell = paint(statusStyle(t), " " + p + " ");   // solid tag fills the whole cell
            else if (!t.isEmpty() && t.replace(BAR, "").isEmpty()) cell = " " + paint(GREEN, p) + " ";   // bar chart cells
            else cell = " " + p + " ";
            sb.append(cell).append(vb);
        }
        System.out.println(sb);
    }

    /** Grid table. maxW limits each column; if the table is still too wide the longest columns are shortened. */
    public static void table(String title, String[] headers, List<String[]> rows, int[] maxW) {
        int[] minW = new int[headers.length];
        for (int i = 0; i < minW.length; i++) minW[i] = Math.max(4, headers[i].length());
        table(title, headers, rows, maxW, minW);
    }

    /** Same, but minW says how narrow each column may become (use it to protect mobile numbers, times, etc.). */
    public static void table(String title, String[] headers, List<String[]> rows, int[] maxW, int[] minW) {
        int n = headers.length;
        int[] w = new int[n];
        for (int i = 0; i < n; i++) {
            int m = headers[i].length();
            for (String[] r : rows) m = Math.max(m, r[i].length());
            w[i] = Math.min(m, Math.max(maxW[i], headers[i].length()));
        }
        while (totalWidth(w) > MAX_TOTAL) {
            int k = -1;
            for (int i = 0; i < n; i++)
                if (w[i] > minW[i] && (k < 0 || w[i] > w[k])) k = i;
            if (k < 0) break;
            w[k]--;
        }
        System.out.println();
        if (title != null) {
            String count = paint(GRAY, "  (" + rows.size() + " record" + (rows.size() == 1 ? "" : "s") + ")");
            System.out.println((color ? paint(bgc(33) + WHITE + BOLD, " " + title + " ") : "== " + title + " ==") + count);
        }
        border(HH, HTL, HTJ, HTR, w);
        row(headers, w, true);
        border(HH, HLJ, HX, HRJ, w);
        for (int i = 0; i < rows.size(); i++) {
            row(rows.get(i), w, false);
            if (ROW_LINES && i < rows.size() - 1) border(H, LJ, X, RJ, w);
        }
        border(H, BL, BJ, BR, w);
    }

    // ---------- visit helpers ----------
    public static String shortType(Visit v) { return v.getVisitorType().replace("Delivery agent", "Delivery"); }

    /** Only the category (Guest / Delivery / Vendor), without the company or service. */
    public static String typeCategory(Visit v) {
        String t = shortType(v);
        int i = t.indexOf(" - ");
        return i < 0 ? t : t.substring(0, i);
    }

    /** HH:mm if the time is today, otherwise dd/MM HH:mm. */
    private static String timeShort(java.time.LocalDateTime t) {
        if (t == null) return "-";
        return t.toLocalDate().equals(java.time.LocalDate.now()) ? t.format(HM) : t.format(SHORT);
    }

    public static String vehicleText(Visit v) {
        if (v.getVehicleNo().isEmpty()) return "-";
        String t = v.getVehicleType().equals("Goods carrier") ? "Goods" : v.getVehicleType();
        return v.getVehicleNo() + " (" + t + ")";
    }

    private static String stayShort(Visit v) {
        if (v.getStayDuration() == null) return "-";
        return Visit.formatDuration(v.getStayDuration()) + (v.getCheckOutTime() == null ? "*" : "");
    }

    /** Table of visits (used for history, search results, waiting lists). */
    public static void visitTable(String title, List<Visit> visits) {
        if (visits.isEmpty()) {
            section(title);
            note("No records found.");
            return;
        }
        String[] h = { "ID", "Visitor", "Mobile", "Flat", "Type", "Vehicle", "Status", "Check-in", "Check-out", "Stay" };
        int[] mw = { 3, 12, 10, 6, 8, 18, 10, 11, 11, 10 };
        int[] min = { 3, 7, 10, 5, 8, 15, 10, 8, 9, 9 };   // mobile, status, times and stay are never cut
        List<String[]> rows = new ArrayList<>();
        boolean inside = false;
        for (Visit v : visits) {
            if (v.getStatus() == ApprovalStatus.CHECKED_IN) inside = true;
            rows.add(new String[] {
                String.valueOf(v.getVisitId()), v.getVisitor().getVisitorName(), v.getVisitor().getPhone(),
                v.getResident().getFlatNo(), typeCategory(v), vehicleText(v), v.getStatus().toString(),
                timeShort(v.getCheckInTime()), timeShort(v.getCheckOutTime()), stayShort(v) });
        }
        table(title, h, rows, mw, min);
        if (inside) System.out.println("  " + paint(GRAY, "* = still inside (stay so far)"));
    }

    /** Full details of one visit in a card. */
    public static void visitCard(String title, Visit v) {
        List<String[]> r = new ArrayList<>();
        r.add(new String[] { "Visit ID", "#" + v.getVisitId() });
        r.add(new String[] { "Visitor", v.getVisitor().getVisitorName() });
        r.add(new String[] { "Mobile", v.getVisitor().getPhone() });
        r.add(new String[] { "ID proof", v.getVisitor().getIdentityProof() });
        r.add(new String[] { "Flat", v.getResident().getFlatNo() + " (" + v.getResident().getName() + ")" });
        r.add(new String[] { "Purpose", v.getPurpose() });
        r.add(new String[] { "Visitor type", v.getVisitorType() });
        r.add(new String[] { "Vehicle", vehicleText(v) });
        r.add(new String[] { "Registered", v.getVisitDateTime().format(ConsoleInput.FMT) });
        r.add(new String[] { "Status", v.getStatus().toString() });
        r.add(new String[] { "Decided by", v.getDecidedBy().isEmpty() ? "-" : v.getDecidedBy() });
        r.add(new String[] { "Check-in", v.getCheckInTime() == null ? "-" : v.getCheckInTime().format(ConsoleInput.FMT) });
        r.add(new String[] { "Check-out", v.getCheckOutTime() == null ? "-" : v.getCheckOutTime().format(ConsoleInput.FMT) });
        r.add(new String[] { "Stay", v.getStayText() });
        card(title, r);
    }
}
