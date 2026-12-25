package dao;

import java.sql.*;
import java.util.*;
import java.time.LocalDateTime;
import pojo.*;
import helper.DBConnection;

public class GuardLogDAO {
    /** Saves the login time and returns the log id. */
    public static int login(SecurityGuard g) {
        return Jdbc.insert("INSERT INTO guard_log(guard_id, guard_name, login_time) VALUES(?,?,NOW())",
                g.getUserId(), g.getName());
    }

    public static void logout(int logId) {
        Jdbc.update("UPDATE guard_log SET logout_time = NOW() WHERE log_id = ?", logId);
    }

    public static List<GuardLog> findAll() {
        return Jdbc.query("SELECT * FROM guard_log ORDER BY log_id", r -> new GuardLog(r.getString("guard_name"),
                Jdbc.time(r, "login_time"), Jdbc.time(r, "logout_time")));
    }
}
