package com.tatto;

import com.tatto.dao.ClientDao;
import com.tatto.dao.ConsumablesDao;
import com.tatto.dao.DiseaseDao;
import com.tatto.dao.MasterDao;
import com.tatto.dao.PortfolioDao;
import com.tatto.dao.SessionDao;
import com.tatto.dao.SketchDao;
import com.tatto.dao.TattooStatusDao;
import com.tatto.dao.WorkStyleDao;
import com.tatto.db.ConnectionManager;
import com.tatto.db.SchemaInitializer;
import com.tatto.model.Client;
import com.tatto.model.Consumables;
import com.tatto.model.Disease;
import com.tatto.model.Master;
import com.tatto.model.Portfolio;
import com.tatto.model.Session;
import com.tatto.model.Sketch;
import com.tatto.model.TattooStatus;
import com.tatto.model.WorkStyle;
import com.tatto.service.BusinessQueryService;
import com.tatto.service.CrudDemoService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;

public class Main {

    private static final ClientDao clientDao = new ClientDao();
    private static final MasterDao masterDao = new MasterDao();
    private static final WorkStyleDao workStyleDao = new WorkStyleDao();
    private static final SketchDao sketchDao = new SketchDao();
    private static final SessionDao sessionDao = new SessionDao();
    private static final PortfolioDao portfolioDao = new PortfolioDao();
    private static final ConsumablesDao consumablesDao = new ConsumablesDao();
    private static final TattooStatusDao tattooStatusDao = new TattooStatusDao();
    private static final DiseaseDao diseaseDao = new DiseaseDao();

    private static final BusinessQueryService stats = new BusinessQueryService();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final String PHONE_PATTERN = "\\+7\\d{10}";


    public static void main(String[] args) throws SQLException {

        System.out.println("""

                =====================================
                      TATTOO STUDIO SYSTEM
                =====================================
                """);

        try {


            SchemaInitializer.initialize();

            System.out.println("База данных готова.\n");

        } catch (SQLException e) {

            System.err.println(
                    "Ошибка инициализации БД: "
                            + e.getMessage()
            );

            return;
        }
        new CrudDemoService().seedDatabase();

        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        while (running) {

            System.out.print("""

                    === Tattoo Studio ===

                    1. Для клиентов
                    2. Для работников

                    0. Выход

                    > """);

            switch (scanner.nextLine().trim()) {

                case "1" -> clientMenu(scanner);

                case "2" -> workerMenu(scanner);

                case "0" -> running = false;

                default -> System.out.println(
                        "Неверный выбор."
                );
            }
        }

        ConnectionManager.close();

        System.out.println(
                "\nДо свидания!"
        );
    }

    // =====================================================
    // CLIENT MENU
    // =====================================================

    private static void clientMenu(Scanner scanner) {

        while (true) {

            System.out.print("""

                    === Tattoo Studio | Клиент ===

                    1. Записаться на сеанс
                    2. Мои записи
                    3. Посмотреть мастеров
                    4. Посмотреть стили
                    5. Посмотреть эскизы
                    6. Проверить противопоказания

                    0. Назад

                    > """);

            try {

                switch (scanner.nextLine().trim()) {

                    case "1" -> bookSession(scanner);

                    case "2" -> myBookings(scanner);

                    case "3" -> printMasters();

                    case "4" -> printStyles();

                    case "5" -> printSketches();

                    case "6" -> checkContraindications(scanner);

                    case "0" -> {
                        return;
                    }

                    default -> System.out.println("Неверный выбор.");
                }

            } catch (SQLException e) {
                System.err.println("Ошибка БД: " + e.getMessage());
            }
        }
    }

    private static void bookSession(Scanner scanner) throws SQLException {

        System.out.println("\n=== ЗАПИСЬ НА СЕАНС ===");

        String firstName = readLine(scanner, "Имя: ");
        String lastName = readLine(scanner, "Фамилия: ");
        String phone = readPhone(scanner, "Телефон (+7XXXXXXXXXX): ");

        String diseasesInput = readOptionalLine(
                scanner,
                "Ваши заболевания через запятую (если нет — оставьте пустым): "
        );

        if (hasContraindication(diseasesInput)) {
            System.out.println(
                    "Извините, запись невозможна. Обнаружено противопоказание."
            );
            return;
        }

        System.out.println("\nВыберите мастера:");
        List<Master> masters = masterDao.findAll();

        if (masters.isEmpty()) {
            System.out.println(
                    "В салоне пока нет мастеров. Запись невозможна."
            );
            return;
        }

        for (Master m : masters) {
            System.out.printf(
                    "  %d) %s %s%n",
                    m.getMasterId(),
                    m.getFirstName(),
                    m.getLastName()
            );
        }

        int masterId = readInt(scanner, "ID мастера: ");

        if (masterDao.findById(masterId).isEmpty()) {
            System.out.println("Мастер с таким ID не найден. Запись отменена.");
            return;
        }

        OffsetDateTime date = readDateTime(scanner, "Дата и время сеанса");

        if (date.isBefore(OffsetDateTime.now())) {
            System.out.println("Нельзя записаться на прошедшую дату.");
            return;
        }

        if (sessionDao.isMasterBusy(masterId, date)) {
            System.out.println(
                    "Этот мастер уже записан на данное время."
            );
            return;
        }

        int clientId;

        Optional<Client> existingClient =
                clientDao.findByPhone(phone);

        if (existingClient.isPresent()) {

            clientId = existingClient.get().getClientId();

            System.out.println(
                    "Найден существующий клиент. ID = " + clientId
            );

        } else {

            Client client = new Client(
                    firstName,
                    lastName,
                    phone
            );

            clientId = clientDao.insert(client);

            System.out.println(
                    "Создан новый клиент. ID = " + clientId
            );
        }

        Session session = new Session(
                date,       // session_date
                date,       // start_time
                null,       // end_time (ещё не завершён)
                false,      // session_status (не завершён)
                clientId,
                masterId
        );

        int sessionId = sessionDao.insert(session);

        System.out.printf(
                "%nЗапись создана! Клиент ID=%d, сеанс ID=%d%n",
                clientId,
                sessionId
        );
    }


    private static boolean hasContraindication(String input)
            throws SQLException {

        if (input == null || input.isBlank()) {
            return false;
        }

        Set<String> reference = new HashSet<>();
        for (Disease d : diseaseDao.findAll()) {
            reference.add(d.getNameOfDisease().trim().toLowerCase());
        }

        for (String part : input.split(",")) {
            String name = part.trim().toLowerCase();
            if (!name.isEmpty() && reference.contains(name)) {
                return true;
            }
        }

        return false;
    }

    private static void myBookings(Scanner scanner) throws SQLException {

        int clientId = readInt(scanner, "Ваш ID клиента: ");
        if (clientDao.findById(clientId).isEmpty()) {
            System.out.println("Клиент не найден.");
            return;
        }
        stats.sessionsByClient(clientId);
    }

    private static void checkContraindications(Scanner scanner)
            throws SQLException {

        String input = readOptionalLine(
                scanner,
                "Заболевания через запятую (если нет — оставьте пустым): "
        );

        if (hasContraindication(input)) {
            System.out.println(
                    "Извините, запись невозможна. Обнаружено противопоказание."
            );
        } else {
            System.out.println("Противопоказаний не обнаружено. Можно записываться.");
        }
    }

    private static void printMasters() throws SQLException {
        System.out.println("\n=== МАСТЕРА ===");
        for (Master m : masterDao.findAll()) {
            System.out.println(m);
        }
    }

    private static void printStyles() throws SQLException {
        System.out.println("\n=== СТИЛИ ===");
        for (WorkStyle ws : workStyleDao.findAll()) {
            System.out.println(ws);
        }
    }

    private static void printSketches() throws SQLException {
        System.out.println("\n=== ЭСКИЗЫ ===");
        for (Sketch s : sketchDao.findAll()) {
            System.out.println(s);
        }
    }

    // =====================================================
    // WORKER MENU
    // =====================================================

    private static void workerMenu(Scanner scanner) {

        while (true) {

            System.out.print("""

                    === Tattoo Studio | Работник ===

                    1. Клиенты
                    2. Мастера
                    3. Стили
                    4. Эскизы
                    5. Сеансы
                    6. Портфолио
                    7. Расходники
                    8. Статусы татуировок
                    9. Заболевания
                    10. Статистика

                    0. Назад

                    > """);

            try {

                switch (scanner.nextLine().trim()) {

                    case "1" -> clientCrud(scanner);
                    case "2" -> masterCrud(scanner);
                    case "3" -> workStyleCrud(scanner);
                    case "4" -> sketchCrud(scanner);
                    case "5" -> sessionCrud(scanner);
                    case "6" -> portfolioCrud(scanner);
                    case "7" -> consumablesCrud(scanner);
                    case "8" -> tattooStatusCrud(scanner);
                    case "9" -> diseaseCrud(scanner);
                    case "10" -> statisticsMenu(scanner);

                    case "0" -> {
                        return;
                    }

                    default -> System.out.println("Неверный выбор.");
                }

            } catch (SQLException e) {
                System.err.println("Ошибка БД: " + e.getMessage());
            }
        }
    }

    private static void clientCrud(Scanner scanner) throws SQLException {

        while (true) {
            switch (crudMenu(scanner, "Клиенты")) {

                case "1" -> {
                    for (Client c : clientDao.findAll()) {
                        System.out.println(c);
                    }
                }
                case "2" -> clientDao.findById(readInt(scanner, "ID: "))
                        .ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найдено.")
                        );
                case "3" -> {
                    Client c = new Client(
                            readLine(scanner, "Имя: "),
                            readLine(scanner, "Фамилия: "),
                            readPhone(scanner, "Телефон (+7XXXXXXXXXX): ")
                    );
                    int id = clientDao.insert(c);
                    System.out.println("Создан клиент ID=" + id);
                }
                case "4" -> {
                    int id = readInt(scanner, "ID для изменения: ");
                    clientDao.findById(id).ifPresentOrElse(c -> {
                        c.setFirstName(readLine(scanner, "Имя: "));
                        c.setLastName(readLine(scanner, "Фамилия: "));
                        c.setPhoneNumber(readPhone(scanner, "Телефон (+7XXXXXXXXXX): "));
                        runUpdate(() -> clientDao.update(c));
                    }, () -> System.out.println("Не найдено."));
                }
                case "5" -> {
                    boolean ok = clientDao.delete(readInt(scanner, "ID: "));
                    System.out.println(ok ? "Удалено." : "Не найдено.");
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }


    private static void masterCrud(Scanner scanner) throws SQLException {

        while (true) {
            switch (crudMenu(scanner, "Мастера")) {

                case "1" -> {
                    for (Master m : masterDao.findAll()) {
                        System.out.println(m);
                    }
                }
                case "2" -> masterDao.findById(readInt(scanner, "ID: "))
                        .ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найдено.")
                        );
                case "3" -> {
                    Master m = new Master(
                            readLine(scanner, "Имя: "),
                            readLine(scanner, "Фамилия: "),
                            readLine(scanner, "Фото (путь/имя файла): ")
                    );
                    int id = masterDao.insert(m);
                    System.out.println("Создан мастер ID=" + id);
                }
                case "4" -> {
                    int id = readInt(scanner, "ID для изменения: ");
                    masterDao.findById(id).ifPresentOrElse(m -> {
                        m.setFirstName(readLine(scanner, "Имя: "));
                        m.setLastName(readLine(scanner, "Фамилия: "));
                        m.setMasterPhoto(readLine(scanner, "Фото: "));
                        runUpdate(() -> masterDao.update(m));
                    }, () -> System.out.println("Не найдено."));
                }
                case "5" -> {
                    boolean ok = masterDao.delete(readInt(scanner, "ID: "));
                    System.out.println(ok ? "Удалено." : "Не найдено.");
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void workStyleCrud(Scanner scanner) throws SQLException {

        while (true) {
            switch (crudMenu(scanner, "Стили")) {

                case "1" -> {
                    for (WorkStyle ws : workStyleDao.findAll()) {
                        System.out.println(ws);
                    }
                }
                case "2" -> workStyleDao.findById(readInt(scanner, "ID: "))
                        .ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найдено.")
                        );
                case "3" -> {
                    String name = readLine(scanner, "Название стиля: ");
                    int masterId = readExistingId(
                            scanner,
                            "ID мастера: ",
                            mid -> masterDao.findById(mid).isPresent(),
                            "Мастер с таким ID не найден."
                    );
                    WorkStyle ws = new WorkStyle(name, masterId);
                    int id = workStyleDao.insert(ws);
                    System.out.println("Создан стиль ID=" + id);
                }
                case "4" -> {
                    int id = readInt(scanner, "ID для изменения: ");
                    Optional<WorkStyle> found = workStyleDao.findById(id);
                    if (found.isEmpty()) {
                        System.out.println("Не найдено.");
                    } else {
                        WorkStyle ws = found.get();
                        ws.setWorkstyleName(readLine(scanner, "Название: "));
                        ws.setMasterId(readExistingId(
                                scanner,
                                "ID мастера: ",
                                mid -> masterDao.findById(mid).isPresent(),
                                "Мастер с таким ID не найден."
                        ));
                        runUpdate(() -> workStyleDao.update(ws));
                    }
                }
                case "5" -> {
                    boolean ok = workStyleDao.delete(readInt(scanner, "ID: "));
                    System.out.println(ok ? "Удалено." : "Не найдено.");
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void sketchCrud(Scanner scanner) throws SQLException {

        while (true) {
            switch (crudMenu(scanner, "Эскизы")) {

                case "1" -> {
                    for (Sketch s : sketchDao.findAll()) {
                        System.out.println(s);
                    }
                }
                case "2" -> sketchDao.findById(readInt(scanner, "ID: "))
                        .ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найдено.")
                        );
                case "3" -> {
                    int difficult = readPositiveInt(scanner, "Сложность (число): ");
                    BigDecimal cost = readPositiveBigDecimal(scanner, "Примерная стоимость: ");
                    String photo = readLine(scanner, "Фото: ");
                    String name = readLine(scanner, "Название: ");
                    int workstyleId = readExistingId(
                            scanner,
                            "ID стиля: ",
                            wid -> workStyleDao.findById(wid).isPresent(),
                            "Стиль с таким ID не найден."
                    );
                    Sketch s = new Sketch(difficult, cost, photo, name, workstyleId);
                    int id = sketchDao.insert(s);
                    System.out.println("Создан эскиз ID=" + id);
                }
                case "4" -> {
                    int id = readInt(scanner, "ID для изменения: ");
                    Optional<Sketch> found = sketchDao.findById(id);
                    if (found.isEmpty()) {
                        System.out.println("Не найдено.");
                    } else {
                        Sketch s = found.get();
                        s.setSketchDifficult(readPositiveInt(scanner, "Сложность: "));
                        s.setApproximateCost(readPositiveBigDecimal(scanner, "Стоимость: "));
                        s.setSketchPhoto(readLine(scanner, "Фото: "));
                        s.setSketchName(readLine(scanner, "Название: "));
                        s.setWorkstyleId(readExistingId(
                                scanner,
                                "ID стиля: ",
                                wid -> workStyleDao.findById(wid).isPresent(),
                                "Стиль с таким ID не найден."
                        ));
                        runUpdate(() -> sketchDao.update(s));
                    }
                }
                case "5" -> {
                    boolean ok = sketchDao.delete(readInt(scanner, "ID: "));
                    System.out.println(ok ? "Удалено." : "Не найдено.");
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void sessionCrud(Scanner scanner) throws SQLException {

        while (true) {
            switch (crudMenu(scanner, "Сеансы")) {

                case "1" -> {
                    for (Session s : sessionDao.findAll()) {
                        System.out.println(s);
                    }
                }
                case "2" -> sessionDao.findById(readInt(scanner, "ID: "))
                        .ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найдено.")
                        );
                case "3" -> {
                    OffsetDateTime date = readDateTime(scanner, "Дата сеанса");
                    OffsetDateTime start = readDateTime(scanner, "Начало");
                    OffsetDateTime end = readDateTimeNullable(scanner, "Окончание");
                    boolean status = readBoolean(scanner, "Завершён? (true/false): ");
                    int clientId = readExistingId(
                            scanner,
                            "ID клиента: ",
                            cid -> clientDao.findById(cid).isPresent(),
                            "Клиент с таким ID не найден."
                    );
                    int masterId = readExistingId(
                            scanner,
                            "ID мастера: ",
                            mid -> masterDao.findById(mid).isPresent(),
                            "Мастер с таким ID не найден."
                    );

                    if (end != null && end.isBefore(start)) {
                        System.out.println(
                                "Время окончания не может быть раньше времени начала."
                        );
                    } else if (sessionDao.isMasterBusy(masterId, start)) {
                        System.out.println(
                                "Этот мастер уже записан на данное время."
                        );
                    } else {
                        Session s = new Session(
                                date, start, end, status, clientId, masterId
                        );
                        int id = sessionDao.insert(s);
                        System.out.println("Создан сеанс ID=" + id);
                    }
                }
                case "4" -> {
                    int id = readInt(scanner, "ID для изменения: ");
                    Optional<Session> found = sessionDao.findById(id);
                    if (found.isEmpty()) {
                        System.out.println("Не найдено.");
                    } else {
                        Session s = found.get();
                        OffsetDateTime date = readDateTime(scanner, "Дата сеанса");
                        OffsetDateTime start = readDateTime(scanner, "Начало");
                        OffsetDateTime end = readDateTimeNullable(scanner, "Окончание");
                        boolean status = readBoolean(scanner, "Завершён? (true/false): ");
                        int clientId = readExistingId(
                                scanner,
                                "ID клиента: ",
                                cid -> clientDao.findById(cid).isPresent(),
                                "Клиент с таким ID не найден."
                        );
                        int masterId = readExistingId(
                                scanner,
                                "ID мастера: ",
                                mid -> masterDao.findById(mid).isPresent(),
                                "Мастер с таким ID не найден."
                        );

                        if (end != null && end.isBefore(start)) {
                            System.out.println(
                                    "Время окончания не может быть раньше времени начала."
                            );
                        } else {
                            s.setSessionDate(date);
                            s.setStartTime(start);
                            s.setEndTime(end);
                            s.setSessionStatus(status);
                            s.setClientId(clientId);
                            s.setMasterId(masterId);
                            runUpdate(() -> sessionDao.update(s));
                        }
                    }
                }
                case "5" -> {
                    boolean ok = sessionDao.delete(readInt(scanner, "ID: "));
                    System.out.println(ok ? "Удалено." : "Не найдено.");
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void portfolioCrud(Scanner scanner) throws SQLException {

        while (true) {
            switch (crudMenu(scanner, "Портфолио")) {

                case "1" -> {
                    for (Portfolio p : portfolioDao.findAll()) {
                        System.out.println(p);
                    }
                }
                case "2" -> portfolioDao.findById(readInt(scanner, "ID: "))
                        .ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найдено.")
                        );
                case "3" -> {
                    short works = readPositiveShort(scanner, "Количество работ: ");
                    short experience = readPositiveShort(scanner, "Опыт (лет): ");
                    int masterId = readExistingId(
                            scanner,
                            "ID мастера: ",
                            mid -> masterDao.findById(mid).isPresent(),
                            "Мастер с таким ID не найден."
                    );
                    Portfolio p = new Portfolio(works, experience, masterId);
                    int id = portfolioDao.insert(p);
                    System.out.println("Создано портфолио ID=" + id);
                }
                case "4" -> {
                    int id = readInt(scanner, "ID для изменения: ");
                    Optional<Portfolio> found = portfolioDao.findById(id);
                    if (found.isEmpty()) {
                        System.out.println("Не найдено.");
                    } else {
                        Portfolio p = found.get();
                        p.setNumberOfWorks(readPositiveShort(scanner, "Количество работ: "));
                        p.setWorkExperience(readPositiveShort(scanner, "Опыт (лет): "));
                        p.setMasterId(readExistingId(
                                scanner,
                                "ID мастера: ",
                                mid -> masterDao.findById(mid).isPresent(),
                                "Мастер с таким ID не найден."
                        ));
                        runUpdate(() -> portfolioDao.update(p));
                    }
                }
                case "5" -> {
                    boolean ok = portfolioDao.delete(readInt(scanner, "ID: "));
                    System.out.println(ok ? "Удалено." : "Не найдено.");
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void consumablesCrud(Scanner scanner) throws SQLException {

        while (true) {
            switch (crudMenu(scanner, "Расходники")) {

                case "1" -> {
                    for (Consumables c : consumablesDao.findAll()) {
                        System.out.println(c);
                    }
                }
                case "2" -> consumablesDao.findById(readInt(scanner, "ID: "))
                        .ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найдено.")
                        );
                case "3" -> {
                    String item = readLine(scanner, "Наименование: ");
                    double volume = readPositiveDouble(scanner, "Остаток (объём): ");
                    int sessionId = readExistingId(
                            scanner,
                            "ID сеанса: ",
                            sid -> sessionDao.findById(sid).isPresent(),
                            "Сеанс с таким ID не найден."
                    );
                    Consumables c = new Consumables(item, volume, sessionId);
                    int id = consumablesDao.insert(c);
                    System.out.println("Создан расходник ID=" + id);
                }
                case "4" -> {
                    int id = readInt(scanner, "ID для изменения: ");
                    Optional<Consumables> found = consumablesDao.findById(id);
                    if (found.isEmpty()) {
                        System.out.println("Не найдено.");
                    } else {
                        Consumables c = found.get();
                        c.setConsumableItem(readLine(scanner, "Наименование: "));
                        c.setRemainingVolume(readPositiveDouble(scanner, "Остаток: "));
                        c.setSessionId(readExistingId(
                                scanner,
                                "ID сеанса: ",
                                sid -> sessionDao.findById(sid).isPresent(),
                                "Сеанс с таким ID не найден."
                        ));
                        runUpdate(() -> consumablesDao.update(c));
                    }
                }
                case "5" -> {
                    boolean ok = consumablesDao.delete(readInt(scanner, "ID: "));
                    System.out.println(ok ? "Удалено." : "Не найдено.");
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void tattooStatusCrud(Scanner scanner) throws SQLException {

        while (true) {
            switch (crudMenu(scanner, "Статусы татуировок")) {

                case "1" -> {
                    for (TattooStatus t : tattooStatusDao.findAll()) {
                        System.out.println(t);
                    }
                }
                case "2" -> tattooStatusDao.findById(readInt(scanner, "ID: "))
                        .ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найдено.")
                        );
                case "3" -> {
                    int sketchId = readExistingId(
                            scanner,
                            "ID эскиза: ",
                            sid -> sketchDao.findById(sid).isPresent(),
                            "Эскиз с таким ID не найден."
                    );
                    int sessionId = readExistingId(
                            scanner,
                            "ID сеанса: ",
                            sid -> sessionDao.findById(sid).isPresent(),
                            "Сеанс с таким ID не найден."
                    );
                    double percent = readPercent(scanner, "Процент выполнения (0-100): ");
                    String comment = readLine(scanner, "Комментарий мастера: ");
                    String photo = readLine(scanner, "Фото результата: ");
                    TattooStatus t = new TattooStatus(
                            sketchId, sessionId, percent, comment, photo
                    );
                    int id = tattooStatusDao.insert(t);
                    System.out.println("Создан статус ID=" + id);
                }
                case "4" -> {
                    int id = readInt(scanner, "ID для изменения: ");
                    Optional<TattooStatus> found = tattooStatusDao.findById(id);
                    if (found.isEmpty()) {
                        System.out.println("Не найдено.");
                    } else {
                        TattooStatus t = found.get();
                        t.setSketchId(readExistingId(
                                scanner,
                                "ID эскиза: ",
                                sid -> sketchDao.findById(sid).isPresent(),
                                "Эскиз с таким ID не найден."
                        ));
                        t.setSessionId(readExistingId(
                                scanner,
                                "ID сеанса: ",
                                sid -> sessionDao.findById(sid).isPresent(),
                                "Сеанс с таким ID не найден."
                        ));
                        t.setPercentWork(readPercent(scanner, "Процент выполнения (0-100): "));
                        t.setMasterComment(readLine(scanner, "Комментарий: "));
                        t.setResultPhoto(readLine(scanner, "Фото результата: "));
                        runUpdate(() -> tattooStatusDao.update(t));
                    }
                }
                case "5" -> {
                    boolean ok = tattooStatusDao.delete(readInt(scanner, "ID: "));
                    System.out.println(ok ? "Удалено." : "Не найдено.");
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void diseaseCrud(Scanner scanner) throws SQLException {

        while (true) {
            switch (crudMenu(scanner, "Заболевания")) {

                case "1" -> {
                    for (Disease d : diseaseDao.findAll()) {
                        System.out.println(d);
                    }
                }
                case "2" -> diseaseDao.findById(readInt(scanner, "ID: "))
                        .ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найдено.")
                        );
                case "3" -> {
                    Disease d = new Disease(readLine(scanner, "Название заболевания: "));
                    int id = diseaseDao.insert(d);
                    System.out.println("Создано заболевание ID=" + id);
                }
                case "4" -> {
                    int id = readInt(scanner, "ID для изменения: ");
                    diseaseDao.findById(id).ifPresentOrElse(d -> {
                        d.setNameOfDisease(readLine(scanner, "Название: "));
                        runUpdate(() -> diseaseDao.update(d));
                    }, () -> System.out.println("Не найдено."));
                }
                case "5" -> {
                    boolean ok = diseaseDao.delete(readInt(scanner, "ID: "));
                    System.out.println(ok ? "Удалено." : "Не найдено.");
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void statisticsMenu(Scanner scanner) {

        while (true) {

            System.out.print("""

                    === Tattoo Studio | Статистика ===

                    1. Расчётная выручка
                    2. Количество проведённых сеансов
                    3. Средняя стоимость сеанса
                    4. Загруженность мастеров
                    5. Количество клиентов у мастеров
                    6. Популярность стилей
                    7. Средняя стоимость эскизов по стилям
                    8. Самые дорогие эскизы
                    9. Самые сложные эскизы
                    10. ТОП мастеров по опыту
                    11. ТОП мастеров по количеству работ
                    12. Активные сеансы
                    13. Завершённые сеансы

                    0. Назад

                    > """);

            try {

                switch (scanner.nextLine().trim()) {

                    case "1" -> stats.estimatedRevenue();
                    case "2" -> stats.completedSessionsCount();
                    case "3" -> stats.averageSessionCost();
                    case "4" -> stats.sessionsPerMaster();
                    case "5" -> stats.clientsPerMaster();
                    case "6" -> stats.stylePopularity();
                    case "7" -> stats.averageSketchCostByStyle();
                    case "8" -> stats.mostExpensiveSketches();
                    case "9" -> stats.hardestSketches();
                    case "10" -> stats.topMastersByExperience();
                    case "11" -> stats.topMastersByWorks();
                    case "12" -> stats.activeSessions();
                    case "13" -> stats.completedSessions();

                    case "0" -> {
                        return;
                    }

                    default -> System.out.println("Неверный выбор.");
                }

            } catch (SQLException e) {
                System.err.println("Ошибка БД: " + e.getMessage());
            }
        }
    }


    private static String crudMenu(Scanner scanner, String title) {

        System.out.printf("""

                === Работник | %s ===

                1. Показать все
                2. Найти по ID
                3. Добавить
                4. Изменить
                5. Удалить

                0. Назад

                > """, title);

        return scanner.nextLine().trim();
    }

    @FunctionalInterface
    private interface SqlUpdate {
        boolean run() throws SQLException;
    }

    private static void runUpdate(SqlUpdate update) {
        try {
            System.out.println(update.run() ? "Обновлено." : "Не удалось обновить.");
        } catch (SQLException e) {
            System.err.println("Ошибка БД: " + e.getMessage());
        }
    }

    // =====================================================
    // ВВОД И ВАЛИДАЦИЯ
    // =====================================================

    @FunctionalInterface
    private interface ExistenceCheck {
        boolean exists(int id) throws SQLException;
    }


    private static int readExistingId(Scanner scanner,
                                      String prompt,
                                      ExistenceCheck check,
                                      String notFoundMessage)
            throws SQLException {
        while (true) {
            int id = readInt(scanner, prompt);
            if (check.exists(id)) {
                return id;
            }
            System.out.println(notFoundMessage);
        }
    }


    private static String readLine(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);

            String value = scanner.nextLine().trim();

            if (!value.isBlank()) {
                return value;
            }

            System.out.println("Поле не может быть пустым.");
        }
    }

    private static String readOptionalLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }


    private static String readPhone(Scanner scanner, String prompt) {
        while (true) {
            String value = readLine(scanner, prompt);
            if (value.matches(PHONE_PATTERN)) {
                return value;
            }
            System.out.println(
                    "Номер должен быть в формате +7XXXXXXXXXX (например, +79991234567)."
            );
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }


    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Значение не может быть отрицательным.");
        }
    }

    private static short readShort(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Short.parseShort(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }


    private static short readPositiveShort(Scanner scanner, String prompt) {
        while (true) {
            short value = readShort(scanner, prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Значение не может быть отрицательным.");
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Введите число.");
            }
        }
    }

    private static double readPositiveDouble(Scanner scanner, String prompt) {
        while (true) {
            double value = readDouble(scanner, prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Значение не может быть отрицательным.");
        }
    }

    private static BigDecimal readBigDecimal(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return new BigDecimal(scanner.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Введите число.");
            }
        }
    }

    private static BigDecimal readPositiveBigDecimal(Scanner scanner, String prompt) {
        while (true) {
            BigDecimal value = readBigDecimal(scanner, prompt);
            if (value.signum() >= 0) {
                return value;
            }
            System.out.println("Значение не может быть отрицательным.");
        }
    }

    private static double readPercent(Scanner scanner, String prompt) {
        while (true) {
            double value = readDouble(scanner, prompt);
            if (value >= 0 && value <= 100) {
                return value;
            }
            System.out.println("Процент должен быть в диапазоне от 0 до 100.");
        }
    }

    private static boolean readBoolean(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim().toLowerCase();
        return line.equals("true") || line.equals("1") || line.equals("да");
    }


    private static OffsetDateTime readDateTime(Scanner scanner, String label) {
        while (true) {
            System.out.printf(
                    "%s (формат 2026-06-22 21:00, пусто = сейчас): ",
                    label
            );
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return OffsetDateTime.now();
            }
            try {
                LocalDateTime ldt = LocalDateTime.parse(line, DATE_FORMAT);
                return ldt.atZone(ZoneId.systemDefault()).toOffsetDateTime();
            } catch (Exception e) {
                System.out.println("Неверный формат, попробуйте снова.");
            }
        }
    }


    private static OffsetDateTime readDateTimeNullable(Scanner scanner, String label) {
        while (true) {
            System.out.printf(
                    "%s (формат 2026-06-21 14:30, '-' = нет): ",
                    label
            );
            String line = scanner.nextLine().trim();
            if (line.isEmpty() || line.equals("-")) {
                return null;
            }
            try {
                LocalDateTime ldt = LocalDateTime.parse(line, DATE_FORMAT);
                return ldt.atZone(ZoneId.systemDefault()).toOffsetDateTime();
            } catch (Exception e) {
                System.out.println("Неверный формат, попробуйте снова.");
            }
        }
    }
}
