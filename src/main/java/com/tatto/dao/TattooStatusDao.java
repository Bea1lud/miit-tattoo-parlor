package com.tatto.dao;

import com.tatto.db.ConnectionManager;
import com.tatto.model.TattooStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class TattooStatusDao {

    public List<TattooStatus> findAll() throws SQLException {

        String sql = """
                SELECT tattoo_id,
                       sketch_id,
                       session_id,
                       percent_work,
                       master_comment,
                       result_photo
                FROM tattoo_status
                ORDER BY tattoo_id
                """;

        List<TattooStatus> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<TattooStatus> findById(int id)
            throws SQLException {

        String sql = """
                SELECT tattoo_id,
                       sketch_id,
                       session_id,
                       percent_work,
                       master_comment,
                       result_photo
                FROM tattoo_status
                WHERE tattoo_id = ?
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

    public int insert(TattooStatus tattooStatus)
            throws SQLException {

        String sql = """
                INSERT INTO tattoo_status
                (
                    sketch_id,
                    session_id,
                    percent_work,
                    master_comment,
                    result_photo
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setInt(
                    1,
                    tattooStatus.getSketchId()
            );

            ps.setInt(
                    2,
                    tattooStatus.getSessionId()
            );

            ps.setDouble(
                    3,
                    tattooStatus.getPercentWork()
            );

            ps.setString(
                    4,
                    tattooStatus.getMasterComment()
            );

            ps.setString(
                    5,
                    tattooStatus.getResultPhoto()
            );

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {

                    int id = keys.getInt(1);

                    tattooStatus.setTattooId(id);

                    return id;
                }
            }

            throw new SQLException(
                    "Не удалось получить tattoo_id"
            );
        }
    }

    public boolean update(TattooStatus tattooStatus)
            throws SQLException {

        String sql = """
                UPDATE tattoo_status
                SET sketch_id = ?,
                    session_id = ?,
                    percent_work = ?,
                    master_comment = ?,
                    result_photo = ?
                WHERE tattoo_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(
                    1,
                    tattooStatus.getSketchId()
            );

            ps.setInt(
                    2,
                    tattooStatus.getSessionId()
            );

            ps.setDouble(
                    3,
                    tattooStatus.getPercentWork()
            );

            ps.setString(
                    4,
                    tattooStatus.getMasterComment()
            );

            ps.setString(
                    5,
                    tattooStatus.getResultPhoto()
            );

            ps.setInt(
                    6,
                    tattooStatus.getTattooId()
            );

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id)
            throws SQLException {

        String sql = """
                DELETE FROM tattoo_status
                WHERE tattoo_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    public List<TattooStatus> findBySessionId(
            int sessionId
    ) throws SQLException {

        String sql = """
                SELECT *
                FROM tattoo_status
                WHERE session_id = ?
                ORDER BY tattoo_id
                """;

        List<TattooStatus> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, sessionId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }

        return result;
    }

    private TattooStatus mapRow(ResultSet rs)
            throws SQLException {

        return new TattooStatus(
                rs.getInt("tattoo_id"),
                rs.getInt("sketch_id"),
                rs.getInt("session_id"),
                rs.getDouble("percent_work"),
                rs.getString("master_comment"),
                rs.getString("result_photo")
        );
    }
}