package dao;

import java.sql.*;
import java.util.*;
import java.time.LocalDateTime;
import pojo.*;
import helper.DBConnection;

public class VisitorDAO {
    static Visitor map(ResultSet r) throws SQLException {
        return new Visitor(r.getInt("visitor_id"), r.getString("visitor_name"), r.getString("visitor_phone"),
                r.getString("visitor_email"), IdProof.fromName(r.getString("id_proof")), r.getString("id_number"));
    }

    public static Visitor findVisitorByPhone(String phone) {
        List<Visitor> l = Jdbc.query("SELECT * FROM visitors WHERE visitor_phone = ?", VisitorDAO::map, phone);
        return l.isEmpty() ? null : l.get(0);
    }

    /** Same mobile = same visitor: blank values keep what is already saved. */
    public static Visitor registerVisitor(String name, String phone, String email, IdProof proof, String number) {
        boolean hasId = proof != null && number != null && !number.isEmpty();
        Jdbc.update("INSERT INTO visitors(visitor_name,visitor_phone,visitor_email,id_proof,id_number) VALUES(?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE visitor_name = VALUES(visitor_name), "
                + "visitor_email = IF(VALUES(visitor_email) = '', visitor_email, VALUES(visitor_email)), "
                + "id_proof = IFNULL(VALUES(id_proof), id_proof), "
                + "id_number = IF(VALUES(id_number) = '', id_number, VALUES(id_number))",
                name, phone, email, hasId ? proof.name() : null, hasId ? number : "");
        return findVisitorByPhone(phone);
    }

    public static int count() {
        return Jdbc.query("SELECT COUNT(*) FROM visitors", r -> r.getInt(1)).get(0);
    }
}
