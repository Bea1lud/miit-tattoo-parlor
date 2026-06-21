package com.tatto.dao;

import com.tatto.db.ConnectionManager;
import com.tatto.model.WorkStyle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class WorkStyleDao {

    public List<WorkStyle> findAll() throws SQLException {

        String sql = """
                SELECT workstyle_id,
                       workstyle_name,
                       master_id
                FROM work_style
                ORDER BY workstyle_id
                """;

        List<WorkStyle> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<WorkStyle> findById(int id) throws SQLException {

        String sql = """
                SELECT workstyle_id,
                       workstyle_name,
                       master_id
                FROM work_style
                WHERE workstyle_id = ?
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

    public int insert(WorkStyle workStyle) throws SQLException {

        String sql = """
                INSERT INTO work_style
                (workstyle_name, master_id)
                VALUES (?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setString(1, workStyle.getWorkstyleName());
            ps.setInt(2, workStyle.getMasterId());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {

                    int id = keys.getInt(1);

                    workStyle.setWorkstyleId(id);

                    return id;
                }
            }

            throw new SQLException(
                    "Не удалось получить workstyle_id"
            );
        }
    }

    public boolean update(WorkStyle workStyle) throws SQLException {

        String sql = """
                UPDATE work_style
                SET workstyle_name = ?,
                    master_id = ?
                WHERE workstyle_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, workStyle.getWorkstyleName());
            ps.setInt(2, workStyle.getMasterId());
            ps.setInt(3, workStyle.getWorkstyleId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {

        String sql = """
                DELETE FROM work_style
                WHERE workstyle_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    public List<WorkStyle> findByMasterId(int masterId) throws SQLException {

        String sql = """
                SELECT workstyle_id,
                       workstyle_name,
                       master_id
                FROM work_style
                WHERE master_id = ?
                ORDER BY workstyle_name
                """;

        List<WorkStyle> result = new ArrayList<>();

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

    private WorkStyle mapRow(ResultSet rs) throws SQLException {

        return new WorkStyle(
                rs.getInt("workstyle_id"),
                rs.getString("workstyle_name"),
                rs.getInt("master_id")
        );
    }
}