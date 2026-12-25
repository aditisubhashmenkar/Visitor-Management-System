package dao;

import java.sql.*;
import java.util.*;
import java.time.LocalDateTime;
import pojo.*;
import helper.DBConnection;

public class UserDAO {
    static User map(ResultSet r) throws SQLException {
        int id = r.getInt("user_id"), age = r.getInt("age");
        String n = r.getString("name"), e = r.getString("email"), ph = r.getString("phone"),
               pw = r.getString("password"), flat = r.getString("flat_no"), rel = r.getString("relation");
        switch (r.getString("role")) {
            case "ADMIN": return new Admin(id, n, e, ph, pw);
            case "GUARD": return new SecurityGuard(id, n, e, ph, pw, age);
            case "FAMILY": return new FamilyMember(id, n, e, ph, pw, flat, rel, age, r.getInt("resident_id"));
            default: return new Resident(id, n, e, ph, pw, flat, rel, age);
        }
    }

    private static List<User> find(String where, Object... args) {
        return Jdbc.query("SELECT * FROM users " + where + " ORDER BY user_id", UserDAO::map, args);
    }

    public static User login(String email, String password) {
        List<User> l = find("WHERE email = ? AND password = ?", email.trim(), password);
        return l.isEmpty() ? null : l.get(0);
    }

    public static boolean emailExists(String email) { return !find("WHERE email = ?", email.trim()).isEmpty(); }
    public static boolean phoneExists(String phone) { return !find("WHERE phone = ?", phone).isEmpty(); }

    public static boolean occupancyTaken(String flat, String occupancy) {
        return !find("WHERE role = 'RESIDENT' AND flat_no = ? AND relation = ?", flat, occupancy).isEmpty();
    }

    public static List<User> getUsers() { return find(""); }
    public static List<User> getRemovableUsers() { return find("WHERE is_demo = 0"); }

    public static List<SecurityGuard> getGuards() {
        List<SecurityGuard> l = new ArrayList<>();
        for (User u : find("WHERE role = 'GUARD'")) l.add((SecurityGuard) u);
        return l;
    }

    private static int insert(String role, String name, String email, String phone, String password,
                              String flat, String relation, int age, Integer residentId) {
        return Jdbc.insert("INSERT INTO users(role,name,email,phone,password,flat_no,relation,age,resident_id) "
                + "VALUES(?,?,?,?,?,?,?,?,?)", role, name, email, phone, password, flat, relation, age, residentId);
    }

    public static void createUser(String role, String name, String email, String phone, String password, String flat, int age) {
        insert(role, name, email, phone, password, flat, "", age, null);
    }

    public static void createResident(String name, String email, String phone, String password, String flat, String occupancy, int age) {
        insert("RESIDENT", name, email, phone, password, flat, occupancy, age, null);
    }

    public static void createFamilyMember(String name, String email, String phone, String password, String flat,
                                          String relation, int age, int residentId) {
        insert("FAMILY", name, email, phone, password, flat, relation, age, residentId);
    }

    public static List<FamilyMember> getFamilyOf(Resident r) {
        List<FamilyMember> l = new ArrayList<>();
        for (User u : find("WHERE role = 'FAMILY' AND resident_id = ?", r.getUserId())) l.add((FamilyMember) u);
        return l;
    }

    public static List<FamilyMember> getFamilyMembers(Resident r) { return getFamilyOf(r); }

    /** The Tenant if the flat has one, otherwise the Owner. */
    public static Resident findResidentByFlat(String flat) {
        List<User> l = Jdbc.query("SELECT * FROM users WHERE role = 'RESIDENT' AND flat_no = ? "
                + "ORDER BY relation = 'Tenant' DESC LIMIT 1", UserDAO::map, flat.trim());
        return l.isEmpty() ? null : (Resident) l.get(0);
    }

    public static void removeUser(User u) { Jdbc.update("DELETE FROM users WHERE user_id = ? AND is_demo = 0", u.getUserId()); }

    /** Family members and visits go with the resident (ON DELETE CASCADE). */
    public static void removeResident(Resident r) { removeUser(r); }
}
