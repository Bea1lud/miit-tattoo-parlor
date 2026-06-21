package com.tatto.dao;

import com.tatto.db.ConnectionManager;
import com.tatto.model.Portfolio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class PortfolioDao {

    public List<Portfolio> findAll() throws SQLException {

        String sql = """
                SELECT portfolio_id,
                       number_of_works,
                       work_experience,
                       master_id
                FROM portfolio
                ORDER BY portfolio_id
                """;

        List<Portfolio> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Portfolio> findById(int id)
            throws SQLException {

        String sql = """
                SELECT portfolio_id,
                       number_of_works,
                       work_experience,
                       master_id
                FROM portfolio
                WHERE portfolio_id = ?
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

    public int insert(Portfolio portfolio)
            throws SQLException {

        String sql = """
                INSERT INTO portfolio
                (
                    number_of_works,
                    work_experience,
                    master_id
                )
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setShort(
                    1,
                    portfolio.getNumberOfWorks()
            );

            ps.setShort(
                    2,
                    portfolio.getWorkExperience()
            );

            ps.setInt(
                    3,
                    portfolio.getMasterId()
            );

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {

                    int id = keys.getInt(1);

                    portfolio.setPortfolioId(id);

                    return id;
                }
            }

            throw new SQLException(
                    "Не удалось получить portfolio_id"
            );
        }
    }

    public boolean update(Portfolio portfolio)
            throws SQLException {

        String sql = """
                UPDATE portfolio
                SET number_of_works = ?,
                    work_experience = ?,
                    master_id = ?
                WHERE portfolio_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setShort(
                    1,
                    portfolio.getNumberOfWorks()
            );

            ps.setShort(
                    2,
                    portfolio.getWorkExperience()
            );

            ps.setInt(
                    3,
                    portfolio.getMasterId()
            );

            ps.setInt(
                    4,
                    portfolio.getPortfolioId()
            );

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id)
            throws SQLException {

        String sql = """
                DELETE FROM portfolio
                WHERE portfolio_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    public Optional<Portfolio> findByMasterId(
            int masterId
    ) throws SQLException {

        String sql = """
                SELECT *
                FROM portfolio
                WHERE master_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, masterId);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }
        }
    }

    private Portfolio mapRow(ResultSet rs)
            throws SQLException {

        return new Portfolio(
                rs.getInt("portfolio_id"),
                rs.getShort("number_of_works"),
                rs.getShort("work_experience"),
                rs.getInt("master_id")
        );
    }
}