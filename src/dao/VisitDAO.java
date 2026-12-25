package dao;

import java.sql.*;
import java.util.*;
import java.time.LocalDateTime;
import pojo.*;
import helper.DBConnection;

public class VisitDAO {
    private static final String SELECT = "SELECT v.*, p.visitor_name, p.visitor_phone, p.visitor_email, p.id_proof, p.id_number, "
            + "u.* FROM visits v JOIN visitors p ON p.visitor_id = v.visitor_id JOIN users u ON u.user_id = v.resident_id ";

    private static Visit map(ResultSet r) throws SQLException {
        Visit v = new Visit(r.getInt("visit_id"), VisitorDAO.map(r), (Resident) UserDAO.map(r),
                r.getString("purpose"), Jdbc.time(r, "visit_time"));
        v.restore(ApprovalStatus.valueOf(r.getString("status")), Jdbc.time(r, "check_in"), Jdbc.time(r, "check_out"));
        v.setEntryDetails(r.getString("visitor_type"), r.getString("vehicle_no"), r.getString("vehicle_type"));
        v.setDecidedBy(r.getString("decided_by"));
        v.setRegisteredBy(r.getString("registered_by"));
        v.setCheckInBy(r.getString("check_in_by"));
        v.setCheckOutBy(r.getString("check_out_by"));
        return v;
    }

    private static List<Visit> find(String where, Object... args) {
        return Jdbc.query(SELECT + where + " ORDER BY v.visit_id", VisitDAO::map, args);
    }

    public static List<Visit> getVisits() { return find(""); }

    public static Visit findVisit(int id) {
        List<Visit> l = find("WHERE v.visit_id = ?", id);
        return l.isEmpty() ? null : l.get(0);
    }

    /** details = {visitor type, vehicle number, vehicle type} */
    public static Visit createVisitRequest(Visitor p, Resident r, String purpose, LocalDateTime when,
                                           String[] details, String registeredBy) {
        int id = Jdbc.insert("INSERT INTO visits(visitor_id,resident_id,purpose,visit_time,visitor_type,vehicle_no,"
                + "vehicle_type,registered_by) VALUES(?,?,?,?,?,?,?,?)", p.getVisitorId(), r.getUserId(), purpose, when,
                details[0], details[1], details[2], registeredBy);
        return findVisit(id);
    }

    private static boolean decide(int id, String status, String by) {
        return Jdbc.update("UPDATE visits SET status = ?, decided_by = ? WHERE visit_id = ? AND status = 'PENDING'",
                status, by, id) == 1;
    }
    public static boolean approveVisit(int id, String by) { return decide(id, "APPROVED", by); }
    public static boolean rejectVisit(int id, String by) { return decide(id, "REJECTED", by); }

    public static boolean checkInVisitor(int id, String guard) {
        return Jdbc.update("UPDATE visits SET status = 'CHECKED_IN', check_in = ?, check_in_by = ? "
                + "WHERE visit_id = ? AND status = 'APPROVED'", LocalDateTime.now().withNano(0), guard, id) == 1;
    }

    public static boolean checkOutVisitor(int id, String guard) {
        return Jdbc.update("UPDATE visits SET status = 'COMPLETED', check_out = ?, check_out_by = ? "
                + "WHERE visit_id = ? AND status = 'CHECKED_IN'", LocalDateTime.now().withNano(0), guard, id) == 1;
    }

    public static boolean cancelVisit(int id, Resident r) {
        return Jdbc.update("UPDATE visits SET status = 'CANCELLED' WHERE visit_id = ? AND resident_id = ? "
                + "AND status IN ('PENDING','APPROVED')", id, r.getUserId()) == 1;
    }

    public static List<Visit> getVisitsOf(Resident r) { return find("WHERE v.resident_id = ?", r.getUserId()); }

    public static boolean hasActiveVisits(Resident r) {
        return !find("WHERE v.resident_id = ? AND v.status IN ('PENDING','APPROVED','CHECKED_IN')", r.getUserId()).isEmpty();
    }

    public static List<Visit> getInsideByFlat(String flat) {
        return find("WHERE v.status = 'CHECKED_IN' AND u.flat_no = ?", flat.trim());
    }

    public static List<Visit> searchByMobile(String q) {
        return q.trim().isEmpty() ? new ArrayList<>() : find("WHERE p.visitor_phone LIKE CONCAT('%', ?, '%')", q.trim());
    }

    public static List<Visit> searchByName(String q) {
        return q.trim().isEmpty() ? new ArrayList<>() : find("WHERE p.visitor_name LIKE CONCAT('%', ?, '%')", q.trim());
    }

    public static Map<ApprovalStatus, Integer> countByStatus() {
        Map<ApprovalStatus, Integer> m = new EnumMap<>(ApprovalStatus.class);
        Jdbc.query("SELECT status, COUNT(*) FROM visits GROUP BY status",
                r -> m.put(ApprovalStatus.valueOf(r.getString(1)), r.getInt(2)));
        return m;
    }

    /** Average stay of completed visits in seconds, -1 if there are none. */
    public static long averageStaySeconds() {
        return Jdbc.query("SELECT IFNULL(FLOOR(AVG(TIMESTAMPDIFF(SECOND, check_in, check_out))), -1) "
                + "FROM visits WHERE status = 'COMPLETED'", r -> r.getLong(1)).get(0);
    }
}
