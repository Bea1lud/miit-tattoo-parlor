package com.tatto.service;

import com.tatto.db.ConnectionManager;

import java.sql.*;

public class BusinessQueryService {

    public void sessionsByClient(int clientId) throws SQLException {

        System.out.println("\n=== СЕАНСЫ КЛИЕНТА ===");

        String sql = """
            SELECT
                c.first_name,
                c.last_name,
                s.session_id,
                s.session_date,
                m.first_name AS master_name,
                m.last_name AS master_last_name
            FROM client c
            JOIN "session" s
                ON c.client_id = s.client_id
            JOIN master m
                ON s.master_id = m.master_id
            WHERE c.client_id = ?
            ORDER BY s.session_date
            """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, clientId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    System.out.printf(
                            "%s %s | session=%d | master=%s %s | %s%n",
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getInt("session_id"),
                            rs.getString("master_name"),
                            rs.getString("master_last_name"),
                            rs.getObject("session_date")
                    );
                }
            }
        }
    }


    public void sessionsByMaster(int masterId) throws SQLException {

        System.out.println("\n=== СЕАНСЫ МАСТЕРА ===");

        String sql = """
            SELECT
                s.session_id,
                s.session_date,
                c.first_name,
                c.last_name
            FROM "session" s
            JOIN client c
                ON s.client_id = c.client_id
            WHERE s.master_id = ?
            ORDER BY s.session_date
            """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, masterId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    System.out.printf(
                            "session=%d | client=%s %s | %s%n",
                            rs.getInt("session_id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getObject("session_date")
                    );
                }
            }
        }
    }


    public void sessionsPerMaster() throws SQLException {

        System.out.println("\n=== КОЛИЧЕСТВО СЕАНСОВ ПО МАСТЕРАМ ===");

        String sql = """
            SELECT
                m.master_id,
                m.first_name,
                m.last_name,
                COUNT(s.session_id) AS sessions_count
            FROM master m
            LEFT JOIN "session" s
                ON m.master_id = s.master_id
            GROUP BY
                m.master_id,
                m.first_name,
                m.last_name
            ORDER BY sessions_count DESC
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.printf(
                        "%d | %s %s | sessions=%d%n",
                        rs.getInt("master_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getInt("sessions_count")
                );
            }
        }
    }

    public void clientsPerMaster() throws SQLException {

        System.out.println("\n=== КЛИЕНТЫ ПО МАСТЕРАМ ===");

        String sql = """
            SELECT
                m.master_id,
                m.first_name,
                m.last_name,
                COUNT(DISTINCT s.client_id) AS clients_count
            FROM master m
            LEFT JOIN "session" s
                ON m.master_id = s.master_id
            GROUP BY
                m.master_id,
                m.first_name,
                m.last_name
            ORDER BY clients_count DESC
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.printf(
                        "%s %s -> %d клиентов%n",
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getInt("clients_count")
                );
            }
        }
    }


    public void sketchesByStyle() throws SQLException {

        System.out.println("\n=== ЭСКИЗЫ ПО СТИЛЯМ ===");

        String sql = """
            SELECT
                ws.workstyle_name,
                sk.sketch_name,
                sk.approximate_cost
            FROM work_style ws
            JOIN sketch sk
                ON ws.workstyle_id = sk.workstyle_id
            ORDER BY ws.workstyle_name
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.printf(
                        "%s -> %s (%s)%n",
                        rs.getString("workstyle_name"),
                        rs.getString("sketch_name"),
                        rs.getBigDecimal("approximate_cost")
                );
            }
        }
    }


    public void averageSketchCostByStyle() throws SQLException {

        System.out.println("\n=== СРЕДНЯЯ СТОИМОСТЬ ЭСКИЗОВ ===");

        String sql = """
            SELECT
                ws.workstyle_name,
                ROUND(
                    AVG(sk.approximate_cost),
                    2
                ) AS avg_cost
            FROM work_style ws
            JOIN sketch sk
                ON ws.workstyle_id = sk.workstyle_id
            GROUP BY ws.workstyle_name
            ORDER BY avg_cost DESC
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.printf(
                        "%s -> %s%n",
                        rs.getString("workstyle_name"),
                        rs.getBigDecimal("avg_cost")
                );
            }
        }
    }


    public void stylePopularity() throws SQLException {

        System.out.println("\n=== ПОПУЛЯРНОСТЬ СТИЛЕЙ ===");

        String sql = """
            SELECT
                ws.workstyle_name,
                COUNT(sk.sketch_id) AS sketches_count
            FROM work_style ws
            LEFT JOIN sketch sk
                ON ws.workstyle_id = sk.workstyle_id
            GROUP BY ws.workstyle_name
            ORDER BY sketches_count DESC
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.printf(
                        "%s -> %d эскизов%n",
                        rs.getString("workstyle_name"),
                        rs.getInt("sketches_count")
                );
            }
        }
    }


    public void hardestSketches() throws SQLException {

        System.out.println("\n=== САМЫЕ СЛОЖНЫЕ ЭСКИЗЫ ===");

        String sql = """
            SELECT
                sketch_name,
                sketch_difficult,
                approximate_cost
            FROM sketch
            ORDER BY sketch_difficult DESC
            LIMIT 10
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.printf(
                        "%s | difficulty=%d | cost=%s%n",
                        rs.getString("sketch_name"),
                        rs.getInt("sketch_difficult"),
                        rs.getBigDecimal("approximate_cost")
                );
            }
        }
    }


    public void activeSessions() throws SQLException {

        System.out.println("\n=== АКТИВНЫЕ СЕАНСЫ ===");

        String sql = """
            SELECT
                session_id,
                session_date
            FROM "session"
            WHERE session_status = false
            ORDER BY session_date
            """;

        executeSimpleSessionQuery(sql);
    }


    public void completedSessions() throws SQLException {

        System.out.println("\n=== ЗАВЕРШЕННЫЕ СЕАНСЫ ===");

        String sql = """
            SELECT
                session_id,
                session_date
            FROM "session"
            WHERE session_status = true
            ORDER BY session_date
            """;

        executeSimpleSessionQuery(sql);
    }

    public void estimatedRevenue() throws SQLException {

        System.out.println("\n=== РАСЧЁТНАЯ ВЫРУЧКА ===");
        // Если что, считается следующим образом: собираются завершенные сеансы, суммируется стоимость эскизов, привязанных к сеансу через tatto_status

        String sql = """
            SELECT COALESCE(SUM(sk.approximate_cost), 0) AS revenue
            FROM "session" s
            JOIN tattoo_status ts
                ON ts.session_id = s.session_id
            JOIN sketch sk
                ON sk.sketch_id = ts.sketch_id
            WHERE s.session_status = true
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {

                System.out.printf(
                        "Выручка по завершённым сеансам: %s%n",
                        rs.getBigDecimal("revenue")
                );
            }
        }
    }


    public void completedSessionsCount() throws SQLException {

        System.out.println("\n=== КОЛИЧЕСТВО ПРОВЕДЁННЫХ СЕАНСОВ ===");

        String sql = """
            SELECT COUNT(*) AS cnt
            FROM "session"
            WHERE session_status = true
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {

                System.out.printf(
                        "Проведено сеансов: %d%n",
                        rs.getInt("cnt")
                );
            }
        }
    }

    public void averageSessionCost() throws SQLException {

        System.out.println("\n=== СРЕДНЯЯ СТОИМОСТЬ СЕАНСА ==="); // Стоимость одного сеанса = сумма стоимости его эскизов.

        String sql = """
            SELECT COALESCE(ROUND(AVG(per_session.total), 2), 0) AS avg_cost
            FROM (
                SELECT s.session_id,
                       SUM(sk.approximate_cost) AS total
                FROM "session" s
                JOIN tattoo_status ts
                    ON ts.session_id = s.session_id
                JOIN sketch sk
                    ON sk.sketch_id = ts.sketch_id
                GROUP BY s.session_id
            ) per_session
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {

                System.out.printf(
                        "Средняя стоимость сеанса: %s%n",
                        rs.getBigDecimal("avg_cost")
                );
            }
        }
    }

    public void mostExpensiveSketches() throws SQLException {

        System.out.println("\n=== САМЫЕ ДОРОГИЕ ЭСКИЗЫ ===");

        String sql = """
            SELECT sketch_name,
                   approximate_cost
            FROM sketch
            ORDER BY approximate_cost DESC NULLS LAST
            LIMIT 10
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.printf(
                        "%s | cost=%s%n",
                        rs.getString("sketch_name"),
                        rs.getBigDecimal("approximate_cost")
                );
            }
        }
    }

    public void topMastersByExperience() throws SQLException {

        System.out.println("\n=== ТОП МАСТЕРОВ ПО ОПЫТУ ===");

        String sql = """
            SELECT m.first_name,
                   m.last_name,
                   p.work_experience
            FROM master m
            JOIN portfolio p
                ON p.master_id = m.master_id
            ORDER BY p.work_experience DESC
            LIMIT 10
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.printf(
                        "%s %s | опыт=%d лет%n",
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getInt("work_experience")
                );
            }
        }
    }

    public void topMastersByWorks() throws SQLException {

        System.out.println("\n=== ТОП МАСТЕРОВ ПО КОЛИЧЕСТВУ РАБОТ ===");

        String sql = """
            SELECT m.first_name,
                   m.last_name,
                   p.number_of_works
            FROM master m
            JOIN portfolio p
                ON p.master_id = m.master_id
            ORDER BY p.number_of_works DESC
            LIMIT 10
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.printf(
                        "%s %s | работ=%d%n",
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getInt("number_of_works")
                );
            }
        }
    }

    private void executeSimpleSessionQuery(String sql)
            throws SQLException {

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.printf(
                        "session=%d | %s%n",
                        rs.getInt("session_id"),
                        rs.getObject("session_date")
                );
            }
        }
    }
}
