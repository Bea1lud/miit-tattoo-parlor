package com.tatto.dao;

import com.tatto.db.ConnectionManager;
import com.tatto.model.Disease;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class DiseaseDao {

    public List<Disease> findAll() throws SQLException {

        String sql = """
                SELECT disease_id,
                       name_of_disease
                FROM list_of_diseases
                ORDER BY disease_id
                """;

        List<Disease> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Disease> findById(int id) throws SQLException {

        String sql = """
                SELECT disease_id,
                       name_of_disease
                FROM list_of_diseases
                WHERE disease_id = ?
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

    public int insert(Disease disease) throws SQLException {

        String sql = """
                INSERT INTO list_of_diseases
                (name_of_disease)
                VALUES (?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setString(1, disease.getNameOfDisease());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {

                    int id = keys.getInt(1);

                    disease.setDiseaseId(id);

                    return id;
                }
            }

            throw new SQLException(
                    "Не удалось получить disease_id"
            );
        }
    }

    public boolean update(Disease disease) throws SQLException {

        String sql = """
                UPDATE list_of_diseases
                SET name_of_disease = ?
                WHERE disease_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, disease.getNameOfDisease());
            ps.setInt(2, disease.getDiseaseId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {

        String sql = """
                DELETE FROM list_of_diseases
                WHERE disease_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    private Disease mapRow(ResultSet rs) throws SQLException {

        return new Disease(
                rs.getInt("disease_id"),
                rs.getString("name_of_disease")
        );
    }
}
