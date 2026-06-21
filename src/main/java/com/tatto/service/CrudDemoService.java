package com.tatto.service;

import com.tatto.dao.*;
import com.tatto.model.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.OffsetDateTime;

public class CrudDemoService {

    private final ClientDao clientDao = new ClientDao();
    private final MasterDao masterDao = new MasterDao();
    private final WorkStyleDao workStyleDao = new WorkStyleDao();
    private final SketchDao sketchDao = new SketchDao();
    private final SessionDao sessionDao = new SessionDao();
    private final DiseaseDao diseaseDao = new DiseaseDao();
    private final PortfolioDao portfolioDao = new PortfolioDao();
    private final ConsumablesDao consumablesDao = new ConsumablesDao();
    private final TattooStatusDao tattooStatusDao = new TattooStatusDao();

    public void seedDatabase() throws SQLException {

        seedDiseases();
        seedMastersAndStyles();
        seedClients();
        seedSketches();
        seedSessions();
        seedPortfolios();
        seedConsumables();
        seedTattooStatus();

        System.out.println("База заполнена.");
    }

    private void seedDiseases() throws SQLException {

        diseaseDao.insert(new Disease("Диабет"));
        diseaseDao.insert(new Disease("Гемофилия"));
        diseaseDao.insert(new Disease("Эпилепсия"));
        diseaseDao.insert(new Disease("Гепатит"));
        diseaseDao.insert(new Disease("ВИЧ"));
    }

    private void seedMastersAndStyles() throws SQLException {

        int master1 = masterDao.insert(
                new Master("Алексей", "Волков", "alex.jpg")
        );

        int master2 = masterDao.insert(
                new Master("Мария", "Соколова", "maria.jpg")
        );

        int master3 = masterDao.insert(
                new Master("Иван", "Орлов", "ivan.jpg")
        );

        workStyleDao.insert(
                new WorkStyle("Blackwork", master1)
        );

        workStyleDao.insert(
                new WorkStyle("Realism", master2)
        );

        workStyleDao.insert(
                new WorkStyle("Old School", master3)
        );
    }

    private void seedClients() throws SQLException {

        clientDao.insert(
                new Client("Иван", "Петров", "+79990000001")
        );

        clientDao.insert(
                new Client("Анна", "Смирнова", "+79990000002")
        );

        clientDao.insert(
                new Client("Олег", "Кузнецов", "+79990000003")
        );

        clientDao.insert(
                new Client("Павел", "Орехов", "+79990000004")
        );

        clientDao.insert(
                new Client("Елена", "Соколова", "+79990000005")
        );
    }

    private void seedSketches() throws SQLException {

        int blackworkId = 1;
        int realismId = 2;
        int oldSchoolId = 3;

        sketchDao.insert(
                new Sketch(
                        3,
                        BigDecimal.valueOf(5000),
                        "wolf.jpg",
                        "Wolf",
                        blackworkId
                )
        );

        sketchDao.insert(
                new Sketch(
                        5,
                        BigDecimal.valueOf(12000),
                        "dragon.jpg",
                        "Dragon",
                        realismId
                )
        );

        sketchDao.insert(
                new Sketch(
                        2,
                        BigDecimal.valueOf(3500),
                        "rose.jpg",
                        "Rose",
                        oldSchoolId
                )
        );
    }

    private void seedSessions() throws SQLException {

        sessionDao.insert(
                new Session(
                        OffsetDateTime.now().minusDays(3),
                        OffsetDateTime.now().minusDays(3),
                        OffsetDateTime.now().minusDays(3).plusHours(3),
                        true,
                        1,
                        1
                )
        );

        sessionDao.insert(
                new Session(
                        OffsetDateTime.now().minusDays(1),
                        OffsetDateTime.now().minusDays(1),
                        OffsetDateTime.now().minusDays(1).plusHours(4),
                        true,
                        2,
                        2
                )
        );

        sessionDao.insert(
                new Session(
                        OffsetDateTime.now().plusDays(1),
                        OffsetDateTime.now().plusDays(1),
                        null,
                        false,
                        3,
                        1
                )
        );
    }

    private void seedPortfolios() throws SQLException {

        portfolioDao.insert(
                new Portfolio(
                        (short) 47,
                        (short) 8,
                        1
                )
        );

        portfolioDao.insert(
                new Portfolio(
                        (short) 32,
                        (short) 5,
                        2
                )
        );

        portfolioDao.insert(
                new Portfolio(
                        (short) 56,
                        (short) 12,
                        3
                )
        );
    }

    private void seedConsumables() throws SQLException {

        consumablesDao.insert(
                new Consumables(
                        "Черная краска",
                        450.0,
                        1
                )
        );

        consumablesDao.insert(
                new Consumables(
                        "Трафарет волка",
                        1.0,
                        1
                )
        );

        consumablesDao.insert(
                new Consumables(
                        "Спирт медицинский",
                        200.0,
                        1
                )
        );

        consumablesDao.insert(
                new Consumables(
                        "Красная краска",
                        380.0,
                        2
                )
        );

        consumablesDao.insert(
                new Consumables(
                        "Желтая краска",
                        350.0,
                        2
                )
        );

        consumablesDao.insert(
                new Consumables(
                        "Трафарет дракона",
                        1.0,
                        2
                )
        );

        consumablesDao.insert(
                new Consumables(
                        "Антисептик",
                        150.0,
                        2
                )
        );

        consumablesDao.insert(
                new Consumables(
                        "Красная краска",
                        420.0,
                        3
                )
        );

        consumablesDao.insert(
                new Consumables(
                        "Розовая краска",
                        280.0,
                        3
                )
        );

        consumablesDao.insert(
                new Consumables(
                        "Трафарет розы",
                        1.0,
                        3
                )
        );
    }

    private void seedTattooStatus() throws SQLException {

        tattooStatusDao.insert(
                new TattooStatus(
                        1,
                        1,
                        100.0,
                        "Татуировка выполнена отлично. Клиент доволен результатом.",
                        "wolf_result.jpg"
                )
        );

        tattooStatusDao.insert(
                new TattooStatus(
                        2,
                        2,
                        75.0,
                        "Первая сессия завершена. Требуется вторая сессия для доделки.",
                        "dragon_session1.jpg"
                )
        );

        tattooStatusDao.insert(
                new TattooStatus(
                        3,
                        3,
                        25.0,
                        "Сессия только начата. Нанесены основные контуры.",
                        "rose_session1.jpg"
                )
        );
    }
}