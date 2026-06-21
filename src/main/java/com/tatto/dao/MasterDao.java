package com.tatto.dao;

import com.tatto.db.ConnectionManager;
import com.tatto.model.Master;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class MasterDao {

    public List<Master> findAll() throws SQLException {

        String sql = """
                SELECT master_id,
                       first_name,
                       last_name,
                       master_photo
                FROM master
                ORDER BY master_id
                """;

        List<Master> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Master> findById(int id) throws SQLException {

        String sql = """
                SELECT master_id,
                       first_name,
                       last_name,
                       master_photo
                FROM master
                WHERE master_id = ?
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

    public int insert(Master master) throws SQLException {

        String sql = """
                INSERT INTO master
                (first_name, last_name, master_photo)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setString(1, master.getFirstName());
            ps.setString(2, master.getLastName());
            ps.setString(3, master.getMasterPhoto());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {

                    int id = keys.getInt(1);

                    master.setMasterId(id);

                    return id;
                }
            }

            throw new SQLException(
                    "Не удалось получить master_id"
            );
        }
    }

    public boolean update(Master master) throws SQLException {

        String sql = """
                UPDATE master
                SET first_name = ?,
                    last_name = ?,
                    master_photo = ?
                WHERE master_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, master.getFirstName());
            ps.setString(2, master.getLastName());
            ps.setString(3, master.getMasterPhoto());
            ps.setInt(4, master.getMasterId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {

        String sql = """
                DELETE FROM master
                WHERE master_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    private Master mapRow(ResultSet rs) throws SQLException {

        return new Master(
                rs.getInt("master_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("master_photo")
        );
    }
}