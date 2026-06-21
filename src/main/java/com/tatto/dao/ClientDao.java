package com.tatto.dao;

import com.tatto.db.ConnectionManager;
import com.tatto.model.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDao {

    public List<Client> findAll() throws SQLException {
        String sql = """
                SELECT client_id,
                       first_name,
                       last_name,
                       phone_number
                FROM client
                ORDER BY client_id
                """;

        List<Client> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Client> findById(int id) throws SQLException {
        String sql = """
                SELECT client_id,
                       first_name,
                       last_name,
                       phone_number
                FROM client
                WHERE client_id = ?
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
    public Optional<Client> findByPhone(String phone) throws SQLException {

        String sql = """
            SELECT client_id,
                   first_name,
                   last_name,
                   phone_number
            FROM client
            WHERE phone_number = ?
            """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, phone);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }
        }
    }

    public int insert(Client client) throws SQLException {
        String sql = """
                INSERT INTO client
                (first_name, last_name, phone_number)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setString(1, client.getFirstName());
            ps.setString(2, client.getLastName());
            ps.setString(3, client.getPhoneNumber());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    client.setClientId(id);
                    return id;
                }
            }

            throw new SQLException("Не удалось получить client_id");
        }
    }

    public boolean update(Client client) throws SQLException {
        String sql = """
                UPDATE client
                SET first_name = ?,
                    last_name = ?,
                    phone_number = ?
                WHERE client_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, client.getFirstName());
            ps.setString(2, client.getLastName());
            ps.setString(3, client.getPhoneNumber());
            ps.setInt(4, client.getClientId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = """
                DELETE FROM client
                WHERE client_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        return new Client(
                rs.getInt("client_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("phone_number")
        );
    }
}