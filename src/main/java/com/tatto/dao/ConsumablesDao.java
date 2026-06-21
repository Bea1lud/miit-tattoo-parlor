package com.tatto.dao;

import com.tatto.db.ConnectionManager;
import com.tatto.model.Consumables;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConsumablesDao {

    public List<Consumables> findAll() throws SQLException {

        String sql = """
                SELECT consumables_id,
                       consumable_item,
                       remaining_volume,
                       session_id
                FROM consumables
                ORDER BY consumables_id
                """;

        List<Consumables> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Consumables> findById(int id) throws SQLException {

        String sql = """
                SELECT consumables_id,
                       consumable_item,
                       remaining_volume,
                       session_id
                FROM consumables
                WHERE consumables_id = ?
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

    public int insert(Consumables consumables) throws SQLException {

        String sql = """
                INSERT INTO consumables
                (
                    consumable_item,
                    remaining_volume,
                    session_id
                )
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setString(
                    1,
                    consumables.getConsumableItem()
            );

            ps.setDouble(
                    2,
                    consumables.getRemainingVolume()
            );

            ps.setInt(
                    3,
                    consumables.getSessionId()
            );

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {

                    int id = keys.getInt(1);

                    consumables.setConsumablesId(id);

                    return id;
                }
            }

            throw new SQLException(
                    "Не удалось получить consumables_id"
            );
        }
    }

    public boolean update(
            Consumables consumables
    ) throws SQLException {

        String sql = """
                UPDATE consumables
                SET consumable_item = ?,
                    remaining_volume = ?,
                    session_id = ?
                WHERE consumables_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(
                    1,
                    consumables.getConsumableItem()
            );

            ps.setDouble(
                    2,
                    consumables.getRemainingVolume()
            );

            ps.setInt(
                    3,
                    consumables.getSessionId()
            );

            ps.setInt(
                    4,
                    consumables.getConsumablesId()
            );

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {

        String sql = """
                DELETE FROM consumables
                WHERE consumables_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    public List<Consumables> findBySessionId(
            int sessionId
    ) throws SQLException {

        String sql = """
                SELECT *
                FROM consumables
                WHERE session_id = ?
                ORDER BY consumables_id
                """;

        List<Consumables> result = new ArrayList<>();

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

    private Consumables mapRow(
            ResultSet rs
    ) throws SQLException {

        return new Consumables(
                rs.getInt("consumables_id"),
                rs.getString("consumable_item"),
                rs.getDouble("remaining_volume"),
                rs.getInt("session_id")
        );
    }
}