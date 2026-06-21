package com.tatto.dao;

import com.tatto.db.ConnectionManager;
import com.tatto.model.Session;

import java.sql.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class SessionDao {

    public List<Session> findAll() throws SQLException {

        String sql = """
                SELECT session_id,
                       session_date,
                       start_time,
                       end_time,
                       session_status,
                       client_id,
                       master_id
                FROM "session"
                ORDER BY session_id
                """;

        List<Session> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Session> findById(int id) throws SQLException {

        String sql = """
                SELECT session_id,
                       session_date,
                       start_time,
                       end_time,
                       session_status,
                       client_id,
                       master_id
                FROM "session"
                WHERE session_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }
        }
    }

    public int insert(Session session) throws SQLException {

        String sql = """
                INSERT INTO "session"
                (
                    session_date,
                    start_time,
                    end_time,
                    session_status,
                    client_id,
                    master_id
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setObject(1, session.getSessionDate());
            ps.setObject(2, session.getStartTime());
            ps.setObject(3, session.getEndTime());
            ps.setBoolean(4, session.getSessionStatus());
            ps.setInt(5, session.getClientId());
            ps.setInt(6, session.getMasterId());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {

                    int id = keys.getInt(1);

                    session.setSessionId(id);

                    return id;
                }
            }

            throw new SQLException(
                    "Не удалось получить session_id"
            );
        }
    }

    public boolean update(Session session) throws SQLException {

        String sql = """
                UPDATE "session"
                SET session_date = ?,
                    start_time = ?,
                    end_time = ?,
                    session_status = ?,
                    client_id = ?,
                    master_id = ?
                WHERE session_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setObject(1, session.getSessionDate());
            ps.setObject(2, session.getStartTime());
            ps.setObject(3, session.getEndTime());
            ps.setBoolean(4, session.getSessionStatus());
            ps.setInt(5, session.getClientId());
            ps.setInt(6, session.getMasterId());
            ps.setInt(7, session.getSessionId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {

        String sql = """
                DELETE FROM "session"
                WHERE session_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    public List<Session> findByClientId(int clientId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM "session"
                WHERE client_id = ?
                ORDER BY session_date
                """;

        List<Session> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, clientId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }

        return result;
    }

    public List<Session> findByMasterId(int masterId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM "session"
                WHERE master_id = ?
                ORDER BY session_date
                """;

        List<Session> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, masterId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }

        return result;
    }

    private Session mapRow(ResultSet rs) throws SQLException {

        return new Session(
                rs.getInt("session_id"),
                rs.getObject("session_date",
                        java.time.OffsetDateTime.class),
                rs.getObject("start_time",
                        java.time.OffsetDateTime.class),
                rs.getObject("end_time",
                        java.time.OffsetDateTime.class),
                rs.getBoolean("session_status"),
                rs.getInt("client_id"),
                rs.getInt("master_id")
        );
    }
    public boolean isMasterBusy(int masterId,
                                OffsetDateTime startTime)
            throws SQLException {

        String sql = """
        SELECT COUNT(*)
        FROM "session"
        WHERE master_id = ?
          AND start_time = ?
        """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, masterId);
            ps.setObject(2, startTime);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}