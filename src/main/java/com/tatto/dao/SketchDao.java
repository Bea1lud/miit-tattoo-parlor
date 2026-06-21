package com.tatto.dao;

import com.tatto.db.ConnectionManager;
import com.tatto.model.Sketch;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SketchDao {

    public List<Sketch> findAll() throws SQLException {

        String sql = """
                SELECT sketch_id,
                       sketch_difficult,
                       approximate_cost,
                       sketch_photo,
                       sketch_name,
                       workstyle_id
                FROM sketch
                ORDER BY sketch_id
                """;

        List<Sketch> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Sketch> findById(int id) throws SQLException {

        String sql = """
                SELECT sketch_id,
                       sketch_difficult,
                       approximate_cost,
                       sketch_photo,
                       sketch_name,
                       workstyle_id
                FROM sketch
                WHERE sketch_id = ?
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

    public int insert(Sketch sketch) throws SQLException {

        String sql = """
                INSERT INTO sketch
                (sketch_difficult,
                 approximate_cost,
                 sketch_photo,
                 sketch_name,
                 workstyle_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setInt(1, sketch.getSketchDifficult());
            ps.setBigDecimal(2, sketch.getApproximateCost());
            ps.setString(3, sketch.getSketchPhoto());
            ps.setString(4, sketch.getSketchName());
            ps.setInt(5, sketch.getWorkstyleId());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {

                    int id = keys.getInt(1);

                    sketch.setSketchId(id);

                    return id;
                }
            }

            throw new SQLException(
                    "Не удалось получить sketch_id"
            );
        }
    }

    public boolean update(Sketch sketch) throws SQLException {

        String sql = """
                UPDATE sketch
                SET sketch_difficult = ?,
                    approximate_cost = ?,
                    sketch_photo = ?,
                    sketch_name = ?,
                    workstyle_id = ?
                WHERE sketch_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, sketch.getSketchDifficult());
            ps.setBigDecimal(2, sketch.getApproximateCost());
            ps.setString(3, sketch.getSketchPhoto());
            ps.setString(4, sketch.getSketchName());
            ps.setInt(5, sketch.getWorkstyleId());
            ps.setInt(6, sketch.getSketchId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {

        String sql = """
                DELETE FROM sketch
                WHERE sketch_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    public List<Sketch> findByWorkStyleId(int workstyleId)
            throws SQLException {

        String sql = """
                SELECT sketch_id,
                       sketch_difficult,
                       approximate_cost,
                       sketch_photo,
                       sketch_name,
                       workstyle_id
                FROM sketch
                WHERE workstyle_id = ?
                ORDER BY sketch_name
                """;

        List<Sketch> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, workstyleId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }

        return result;
    }

    private Sketch mapRow(ResultSet rs) throws SQLException {

        return new Sketch(
                rs.getInt("sketch_id"),
                rs.getInt("sketch_difficult"),
                rs.getBigDecimal("approximate_cost"),
                rs.getString("sketch_photo"),
                rs.getString("sketch_name"),
                rs.getInt("workstyle_id")
        );
    }
}