package ru.mirea.sqlite.query.data.local

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import ru.mirea.sqlite.query.domain.model.SqlResult

/**
 * Открывает локальную учебную базу и выполняет SQL-команды.
 */
@Singleton
internal class ProductionDatabase @Inject constructor(
    @ApplicationContext context: Context,
) : SQLiteOpenHelper(context, "production.db", null, 1) {
    /**
     * Включает проверку ограничений внешних ключей.
     */
    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    /**
     * Создаёт таблицы, заполняет учебные данные, добавляет триггер и представление.
     */
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE request (
                id_request INTEGER PRIMARY KEY,
                title_request TEXT NOT NULL,
                status_request TEXT NOT NULL,
                date_creating DATE NOT NULL
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE calendar_plan (
                id_calendar_plan INTEGER PRIMARY KEY,
                start_date DATE NOT NULL,
                end_date DATE NOT NULL,
                completing_priority TEXT NOT NULL
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE component (
                id_component INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                available INTEGER NOT NULL
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE product(
                id_product INTEGER NOT NULL,
                serial_number VARCHAR(20) NOT NULL,
                status_product VARCHAR(20) NOT NULL,
                model VARCHAR(20) NOT NULL,
                id_request INTEGER NOT NULL,
                primary key (id_product, serial_number),
                FOREIGN KEY (id_request) REFERENCES request(id_request)
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE factory_plan(
                id_factory_plan INTEGER NOT NULL,
                id_request INTEGER NOT NULL,
                factory_plan_description TEXT NULL,
                status_factory_plan VARCHAR(20) NOT NULL,
                id_calendar_plan INTEGER NOT NULL,
                FOREIGN KEY (id_request) REFERENCES request(id_request),
                FOREIGN KEY (id_calendar_plan) REFERENCES calendar_plan(id_calendar_plan),
                primary key (id_factory_plan, id_request)
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE factory_task(
                id_task INTEGER NOT NULL,
                factory_task_title VARCHAR(255) NOT NULL,
                limitation DATE NOT NULL,
                task_status VARCHAR(20) NOT NULL,
                id_factory_plan INTEGER NOT NULL,
                id_request INTEGER NOT NULL,
                FOREIGN KEY (id_factory_plan, id_request) REFERENCES factory_plan(id_factory_plan, id_request),
                primary key (id_task)
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE reserving(
                id_task INTEGER NOT NULL,
                id_component INTEGER NOT NULL,
                reserve_status VARCHAR(20) NOT NULL,
                quantity INTEGER NOT NULL,
                FOREIGN KEY (id_task) REFERENCES factory_task(id_task),
                FOREIGN KEY (id_component) REFERENCES component(id_component),
                primary key (id_task, id_component)
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE quality_check(
                id_check INTEGER NOT NULL,
                id_product INTEGER NOT NULL,
                serial_number VARCHAR(20) NOT NULL,
                result VARCHAR(20) NOT NULL,
                check_description TEXT NULL,
                test_date DATE NOT NULL,
                FOREIGN KEY (id_product, serial_number) REFERENCES product(id_product, serial_number),
                primary key (id_check, id_product, serial_number)
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE stress_test(
                id_test INTEGER PRIMARY KEY,
                duration DATE NOT NULL,
                test_status VARCHAR(20) NOT NULL,
                test_description TEXT NULL,
                id_product INTEGER NOT NULL,
                id_check INTEGER NOT NULL,
                serial_number VARCHAR(20) NOT NULL,
                FOREIGN KEY (id_product, id_check, serial_number) REFERENCES quality_check(id_product, id_check, serial_number)
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE defect(
                id_defect INTEGER PRIMARY KEY,
                defect_description TEXT NULL
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE reject(
                id_reject INTEGER PRIMARY KEY,
                id_defect INTEGER NOT NULL,
                solution VARCHAR(255) NOT NULL,
                id_product INTEGER NOT NULL,
                id_check INTEGER NOT NULL,
                serial_number VARCHAR(20) NOT NULL,
                FOREIGN KEY (id_defect) REFERENCES defect(id_defect),
                FOREIGN KEY (id_product, id_check, serial_number) REFERENCES quality_check(id_product, id_check, serial_number)
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE report(
                id_report INTEGER PRIMARY KEY,
                content TEXT NOT NULL,
                date_formatting DATE NOT NULL,
                id_product INTEGER NOT NULL,
                id_check INTEGER NOT NULL,
                serial_number VARCHAR(20) NOT NULL,
                FOREIGN KEY (id_product, id_check, serial_number) REFERENCES quality_check(id_product, id_check, serial_number)
            );
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO request (id_request, title_request, status_request, date_creating)
            VALUES
            (1, 'Производство партии RTX 4090', 'In Progress', '2026-08-18'),
            (2, 'Производство партии RTX 4080 Super', 'In Progress', '2026-07-18'),
            (3, 'Производство партии RX 6900 XT', 'Pending', '2026-09-18'),
            (4, 'Производство партии RTX 4060 Ti', 'Completed', '2026-05-18'),
            (5, 'Производство партии RX 7800 XT', 'In Progress', '2026-07-18');
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO request (
                id_request,
                title_request,
                status_request,
                date_creating
            )
            VALUES
            (6, 'Производство партии RTX 4070', 'In Progress', '2026-09-20'),
            (7, 'Производство партии RTX 5070', 'Pending', '2026-10-01'),
            (8, 'Производство партии RX 7900 XTX', 'Completed', '2026-06-10'),
            (9, 'Производство партии RTX 5080', 'In Progress', '2026-10-15'),
            (10, 'Производство партии RX 9070 XT', 'Pending', '2026-11-01');
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO calendar_plan (id_calendar_plan, start_date, end_date, completing_priority)
            VALUES
            (1, '2026-08-18', '2026-09-25', 'Medium'),
            (2, '2026-07-18', '2026-08-28', 'High'),
            (3, '2026-09-20', '2027-01-11', 'Low'),
            (4, '2026-05-18', '2026-06-28', 'Ended'),
            (5, '2026-07-18', '2026-09-02', 'High');
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO factory_plan (id_factory_plan, id_request, factory_plan_description, status_factory_plan, id_calendar_plan) VALUES
            (101,    10, 'Cборки и подготовка плат к монтажу', 'Approved', 1),
            (2, 2, 'Сборка и подготовка системы охлаждения RTX 4080 Super', 'Approved', 2),
            (3, 3, 'План пайки чипов памяти GDDR6 для RX 6900 XT', 'Draft', 3),
            (4, 4, 'Завершенный план сборки RTX 4060 Ti', 'Finished', 4),
            (5, 5, 'План компонентов smt монтажа для RX 7800 XT', 'Approved', 5);
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO factory_task (id_task, factory_task_title, limitation, task_status, id_factory_plan, id_request) VALUES
            (107, 'Пайка чипов графических процессоров', '2026-09-10', 'In Progress', 101, 10),
            (102, 'Установка питания VRM', '2026-08-15', 'In Progress', 2, 2),
            (103, 'Монтаж чипов видеопамяти GDDR6', '2026-10-05', 'Pending', 3, 3),
            (104, 'Установка кулеров', '2026-06-15', 'Completed', 4, 4),
            (105, 'Прошивка заводского BIOS', '2026-08-25', 'In Progress', 5, 5);
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO component (id_component, name, available)
            VALUES
            (1, 'Чип NVIDIA AD103', 200),
            (2, 'Микроконтроллер управления подсветкой ARGB ITE', 1500),
            (3, 'Текстолитовая плата', 450),
            (4, 'Кулер', 250),
            (5, 'Мосфеты VRM 50A', 3500),
            (6, 'Чип NVIDIA AD104', 350),
            (7, 'Чип NVIDIA AD106', 500),
            (8, 'Чип AMD Navi 31', 180),
            (9, 'Чип AMD Navi 32', 220),
            (10, 'Чип Intel ACM-G11', 400),
            (11, 'Память GDDR6X 1GB Samsung', 2500),
            (12, 'Память GDDR6X 2GB Micron', 1800),
            (13, 'Память GDDR6 2GB SK Hynix', 3000),
            (14, 'Память GDDR6 4GB Samsung', 1500),
            (15, 'Память GDDR6 8GB Micron', 1200),
            (16, 'Память GDDR6 16GB SK Hynix', 800),
            (17, 'Память GDDR6X 4GB Samsung', 1000),
            (18, 'Память GDDR6X 8GB Micron', 600);
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO reserving (id_task, id_component, reserve_status, quantity)
            VALUES
            (107, 15, 'Reserved', 40),
            (107, 2, 'Reserved', 640),
            (102, 5, 'Reserved', 1000),
            (103, 3, 'Pending', 80),
            (104, 13, 'Released', 150);
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO product (id_product, serial_number, status_product, model, id_request)
            VALUES
            (1, 'SN-4060T-001', 'Tested', 'RTX 4060 Ti 8 Gb', 4),
            (6, 'SN-4060T-002', 'Tested', 'RTX 4060 Ti 12 Gb', 4),
            (2, 'SN-4080S-001', 'In Testing', 'RTX 4080 Super', 2),
            (3, 'SN-6900-001', 'Planned', 'RX 6900 XT', 3),
            (4, 'SN-4090-001', 'Ready', 'RTX 4090 Ti', 1),
            (5, 'SN-7800-001', 'Defective', 'RX 7800 XT', 5);
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO quality_check (id_check, id_product, serial_number, result, check_description, test_date)
            VALUES
            (1, 1, 'SN-4060T-001', 'Passed', 'Первичный стендовый контроль и геометрия платы в норме', '2026-06-01'),
            (2, 6, 'SN-4060T-002', 'Passed', 'Проверка цепей питания и интерфейса PCIe прошла успешно', '2026-06-02'),
            (3, 2, 'SN-4080S-001', 'Passed', 'Контроль пайка BGA-шаров прошёл без дефектов', '2026-07-25'),
            (4, 3, 'SN-6900-001', 'Pending', 'Плановый осмотр перед сборкой', '2026-09-21'),
            (5, 5, 'SN-7800-001', 'Failed', 'Обнаружен перегрев зоны VRM и нестабильность напряжения', '2026-07-22');
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO defect (id_defect, defect_description)
            VALUES
            (1, 'Перегрев зоны VRM / силовой обвязки'),
            (2, 'КЗ по питанию 12V (пробой мосфета)'),
            (3, 'Отвал BGA-шара под чипом видеопамяти'),
            (4, 'Ошибки чтения/записи в FurMark (артефакты)'),
            (5, 'Механическое повреждение текстолита');
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO reject (id_reject, id_defect, solution, id_product, id_check, serial_number)
            VALUES
            (1, 1, 'Замена термопрокладок VRM и повторная протяжка системы охлаждения', 5, 5, 'SN-7800-001'),
            (2, 2, 'Замена силового транзистора на паяльной станции', 1, 1, 'SN-4060T-001'),
            (3, 3, 'Реболлинг чипа памяти #2 SK Hynix', 2, 3, 'SN-4080S-001'),
            (4, 4, 'Повторная прошивка vBIOS и снижение заводских частот', 6, 2, 'SN-4060T-002'),
            (5, 5, 'Списание текстолитовой платы в утилизацию', 3, 4, 'SN-6900-001');
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO stress_test (id_test, duration, test_status, test_description, id_product, id_check, serial_number)
            VALUES
            (1, '2026-06-02', 'Passed', 'Суточный тест стабильности в 3DMark TimeSpy. Макс temp 65C', 1, 1, 'SN-4060T-001'),
            (2, '2026-06-03', 'Passed', 'Тест памяти OCCT (8 часов). 0 ошибок', 6, 2, 'SN-4060T-002'),
            (3, '2026-07-26', 'In Progress', 'Тест FurMark под 100% нагрузкой TDP', 2, 3, 'SN-4080S-001'),
            (4, '2026-09-22', 'Planned', 'Плановый стресс-тест под нагрузки AMD Software', 3, 4, 'SN-6900-001'),
            (5, '2026-07-23', 'Failed', 'Аварийное отключение (BSOD) через 4 минуты после старта FurMark', 5, 5, 'SN-7800-001');
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO product (
                id_product,
                serial_number,
                status_product,
                model,
                id_request
            )
            VALUES
            (7,  'SN-4070-001',  'Ready',      'RTX 4070',       6),
            (8,  'SN-4070-002',  'Tested',     'RTX 4070',       6),
            (9,  'SN-4070-003',  'In Testing', 'RTX 4070',       6),

            (10, 'SN-5070-001',  'Planned',    'RTX 5070',       7),
            (11, 'SN-5070-002',  'Planned',    'RTX 5070',       7),
            (12, 'SN-5070-003',  'Ready',      'RTX 5070',       7),

            (13, 'SN-7900-001',  'Tested',     'RX 7900 XTX',    8),
            (14, 'SN-7900-002',  'Tested',     'RX 7900 XTX',    8),
            (15, 'SN-7900-003',  'Defective',  'RX 7900 XTX',    8),

            (16, 'SN-5080-001',  'In Testing', 'RTX 5080',       9),
            (17, 'SN-5080-002',  'Ready',      'RTX 5080',       9),
            (18, 'SN-5080-003',  'Planned',    'RTX 5080',       9),

            (19, 'SN-9070-001',  'Ready',      'RX 9070 XT',    10),
            (20, 'SN-9070-002',  'Tested',     'RX 9070 XT',    10),
            (21, 'SN-9070-003',  'Defective',  'RX 9070 XT',    10);
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TRIGGER reserve_components
            BEFORE INSERT ON reserving
            FOR EACH ROW
            BEGIN
                SELECT RAISE(ABORT, 'Quantity must be positive') WHERE NEW.quantity <= 0;
                SELECT RAISE(ABORT, 'Not enough components')
                WHERE NOT EXISTS (
                    SELECT 1 FROM component
                    WHERE id_component = NEW.id_component AND available >= NEW.quantity
                );
                UPDATE component
                SET available = available - NEW.quantity
                WHERE id_component = NEW.id_component;
            END;
            """.trimIndent(),
        )

        db.execSQL(
            """
            INSERT INTO reserving VALUES (107, 4, 'Reserved', 50);
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE VIEW reserving_components AS
            SELECT r.id_task, c.name, r.quantity, c.available, r.reserve_status
            FROM reserving r
            JOIN component c ON r.id_component = c.id_component
            WHERE r.reserve_status = 'Reserved';
            """.trimIndent(),
        )
    }

    /**
     * Обрабатывает повышение версии схемы. Для версии 1 миграций пока нет.
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    /**
     * Выполняет SQL-команду и ограничивает количество возвращаемых строк.
     */
    fun execute(sql: String): SqlResult {
        val keyword = leadingKeyword.find(sql)?.groupValues?.get(1)?.uppercase()
        return when (keyword) {
            null -> SqlResult.Error("Введите SQL-команду.")
            "BEGIN", "COMMIT", "END", "ROLLBACK", "SAVEPOINT", "RELEASE" ->
                SqlResult.Error("Ручное управление транзакциями в редакторе недоступно.")
            "SELECT", "WITH", "VALUES", "EXPLAIN", "PRAGMA" ->
                writableDatabase.rawQuery(sql, null).use { cursor ->
                    val columns = cursor.columnNames.toList()
                    val rows = buildList {
                        while (size < ROW_LIMIT && cursor.moveToNext()) {
                            add(columns.indices.map { index ->
                                when (cursor.getType(index)) {
                                    Cursor.FIELD_TYPE_NULL -> "NULL"
                                    Cursor.FIELD_TYPE_BLOB -> "[BLOB]"
                                    else -> cursor.getString(index)
                                }
                            })
                        }
                    }
                    SqlResult.Rows(columns, rows, rows.size == ROW_LIMIT && cursor.moveToNext())
                }
            else -> {
                writableDatabase.execSQL(sql)
                SqlResult.Done
            }
        }
    }

    private companion object {
        /**
         * Максимальное число строк, которое показывается пользователю.
         */
        const val ROW_LIMIT = 200
        /**
         * Находит первое ключевое слово команды, пропуская пробелы и комментарии.
         */
        val leadingKeyword = Regex("""\A(?:\s+|--[^\r\n]*|/\*[\s\S]*?\*/)*([a-zA-Z]+)""")
    }
}
