package com.tatto.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class SchemaInitializer {

    private static final Logger log =
            LoggerFactory.getLogger(SchemaInitializer.class);

    public static void initialize() throws SQLException {
        log.info("Создание схемы БД...");
        executeSqlFile("schema.sql");
        log.info("Схема БД успешно создана");
    }

    private static void executeSqlFile(String fileName) throws SQLException {

        String sql;

        try (InputStream is =
                     SchemaInitializer.class
                             .getClassLoader()
                             .getResourceAsStream(fileName)) {

            if (is == null) {
                throw new RuntimeException(
                        "SQL файл не найден: " + fileName
                );
            }

            sql = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8)
            ).lines().collect(Collectors.joining("\n"));

        } catch (Exception e) {
            throw new RuntimeException(
                    "Ошибка чтения файла " + fileName,
                    e
            );
        }

        try (Connection connection =
                     ConnectionManager.getConnection();
             Statement statement =
                     connection.createStatement()) {

            statement.execute(sql);

            log.info("Файл {} успешно выполнен", fileName);
        }
    }
}