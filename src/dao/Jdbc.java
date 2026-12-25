package dao;

import java.sql.*;
import java.util.*;
import java.time.LocalDateTime;
import pojo.*;
import helper.DBConnection;

/** Shared PreparedStatement code used by every DAO. */
class Jdbc {
    interface Mapper<T> { T map(ResultSet r) throws SQLException; }

    static <T> List<T> query(String sql, Mapper<T> m, Object... args) {
        try (Connection c = DBConnection.get(); PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, args);
            try (ResultSet r = p.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (r.next()) list.add(m.map(r));
                return list;
            }
        } catch (SQLException e) { throw new DaoException(e); }
    }

    static int update(String sql, Object... args) {
        try (Connection c = DBConnection.get(); PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, args);
            return p.executeUpdate();
        } catch (SQLException e) { throw new DaoException(e); }
    }

    /** INSERT that returns the AUTO_INCREMENT id. */
    static int insert(String sql, Object... args) {
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(p, args);
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) { k.next(); return k.getInt(1); }
        } catch (SQLException e) { throw new DaoException(e); }
    }

    private static void bind(PreparedStatement p, Object[] args) throws SQLException {
        for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
    }

    static LocalDateTime time(ResultSet r, String col) throws SQLException {
        Timestamp t = r.getTimestamp(col);
        return t == null ? null : t.toLocalDateTime();
    }
}
