package ru.mirea.sqlite.query.data.local

import android.content.ContentValues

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
) : SQLiteOpenHelper(context, "warehouse.db", null, 1) {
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
            CREATE TABLE component (
                component_id       INTEGER PRIMARY KEY,
                description        VARCHAR(128) NOT NULL
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE component_supply_request (
                request_id         INTEGER PRIMARY KEY,
                created_at         DATE NOT NULL,
                status             VARCHAR(32) NOT NULL,
                quantity           INTEGER NOT NULL,
                component_id       INTEGER NOT null,
                CONSTRAINT fk_component_supply_request_component
                    FOREIGN KEY (component_id)
                    REFERENCES component (component_id)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE component_supply (
                supply_id          INTEGER PRIMARY KEY,
                supplied_at        DATE NOT NULL,
                supplier           VARCHAR(32) NOT NULL,
                request_id         INTEGER,
                component_id       INTEGER NOT NULL,
                CONSTRAINT fk_component_supply_request
                    FOREIGN KEY (request_id)
                    REFERENCES component_supply_request (request_id),
                CONSTRAINT fk_component_supply_component
                    FOREIGN KEY (component_id)
                    REFERENCES component (component_id)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE incoming_quality_control (
                control_id         INTEGER PRIMARY KEY,
                quantity           INTEGER NOT NULL,
                responsible_person VARCHAR(32) NOT NULL,
                controlled_at      DATE DEFAULT CURRENT_DATE,
                status             VARCHAR(32) NOT NULL,
                supply_id          INTEGER NOT NULL,
                CONSTRAINT fk_quality_control_supply
                    FOREIGN KEY (supply_id)
                    REFERENCES component_supply (supply_id)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE component_defect_report (
                defect_report_id   INTEGER PRIMARY KEY,
                control_id         INTEGER NOT NULL,
                description        VARCHAR(128) NOT NULL,
                CONSTRAINT fk_defect_report_quality_control
                    FOREIGN KEY (control_id)
                    REFERENCES incoming_quality_control (control_id)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE technical_specification (
                technical_specification_id INTEGER PRIMARY KEY,
                casing_requirements        VARCHAR(256) NOT NULL,
                firmware_requirements     VARCHAR(256) NOT NULL,
                created_at                 DATE NOT NULL,
                quantity                   INTEGER NOT NULL
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE configuration_archive (
                configuration_id   INTEGER PRIMARY KEY,
                configuration_drawing CHAR(32) NOT NULL
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE firmware_repository (
                firmware_id        INTEGER PRIMARY KEY,
                firmware_code      VARCHAR(4096) NOT NULL
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE production_request (
                production_request_id INTEGER PRIMARY KEY,
                status                VARCHAR(32) NOT NULL,
                created_at            DATE NOT NULL,
                firmware_id           INTEGER NOT NULL,
                technical_specification_id INTEGER NOT NULL,
                configuration_id      INTEGER NOT NULL,
                CONSTRAINT fk_production_request_firmware
                    FOREIGN KEY (firmware_id)
                    REFERENCES firmware_repository (firmware_id),
                CONSTRAINT fk_production_request_technical_specification
                    FOREIGN KEY (technical_specification_id)
                    REFERENCES technical_specification (technical_specification_id),
                CONSTRAINT fk_production_request_configuration
                    FOREIGN KEY (configuration_id)
                    REFERENCES configuration_archive (configuration_id)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE assembly (
                product_id          INTEGER PRIMARY KEY,
                production_request_id INTEGER NOT NULL,
                assembled_at        DATE NOT NULL,
                assembler           VARCHAR(32) NOT NULL,
                CONSTRAINT fk_assembly_production_request
                    FOREIGN KEY (production_request_id)
                    REFERENCES production_request (production_request_id)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE firmware_calibration (
                product_id          INTEGER NOT NULL,
                calibration_id      INTEGER NOT NULL,
                firmware_id         INTEGER NOT NULL,
                calibrated_at       DATE NOT NULL,
                programmer          VARCHAR(32) NOT NULL,
                CONSTRAINT pk_firmware_calibration
                    PRIMARY KEY (product_id, calibration_id),
                CONSTRAINT fk_calibration_firmware
                    FOREIGN KEY (firmware_id)
                    REFERENCES firmware_repository (firmware_id),
                constraint fk_assembly_id
                    foreign key (product_id)
                    references assembly (product_id)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE product_test (
                test_id             INTEGER PRIMARY KEY,
                test_protocol       VARCHAR(128) NOT NULL,
                test_result         VARCHAR(128) NOT NULL,
                tested_at           DATE NOT NULL,
                responsible_person  VARCHAR(32) NOT NULL,
                product_id          INTEGER NOT NULL,
                calibration_id      INTEGER NOT NULL,
                CONSTRAINT fk_test_calibration
                    FOREIGN KEY (product_id, calibration_id)
                    REFERENCES firmware_calibration (product_id, calibration_id)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE product_passport (
                serial_number       VARCHAR(64) NOT NULL PRIMARY KEY,
                manufactured_at     DATE NOT NULL,
                test_id             INTEGER NOT NULL,
                CONSTRAINT fk_passport_test
                    FOREIGN KEY (test_id)
                    REFERENCES product_test (test_id)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE production_revision (
                production_request_id INTEGER NOT NULL,
                control_id            INTEGER NOT NULL,
                quantity              INTEGER NOT NULL,
                status                VARCHAR(32) NOT NULL,
                CONSTRAINT pk_production_revision
                    PRIMARY KEY (production_request_id, control_id),
                CONSTRAINT fk_revision_production_request
                    FOREIGN KEY (production_request_id)
                    REFERENCES production_request (production_request_id),
                CONSTRAINT fk_revision_quality_control
                    FOREIGN KEY (control_id)
                    REFERENCES incoming_quality_control (control_id)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE INDEX idx_component_supply_request_component
                ON component_supply_request (component_id)
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE INDEX idx_component_supply_request_id
                ON component_supply (request_id)
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE INDEX idx_component_supply_component
                ON component_supply (component_id)
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE INDEX idx_quality_control_supply
                ON incoming_quality_control (supply_id)
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE INDEX idx_defect_report_control
                ON component_defect_report (control_id)
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE INDEX idx_production_request_firmware
                ON production_request (firmware_id)
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE INDEX idx_production_request_specification
                ON production_request (technical_specification_id)
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE INDEX idx_production_request_configuration
                ON production_request (configuration_id)
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE INDEX idx_assembly_request
                ON assembly (production_request_id)
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE INDEX idx_calibration_firmware
                ON firmware_calibration (firmware_id)
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into component
            values (1, 'Аккумулятор'),
            (2, 'ВинтА2М12×1,25-6e×60.58.С.019 ГОСТ 17473-80'),
            (3, 'Пропеллер 5040')
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into component_supply_request
            values (1,'2026-10-24', 'Не выполнен', 100, 1),
            (2, '2026-10-24', 'Не выполнен', 10000, 2),
            (3, '2026-09-17', 'Выполнен', 500, 3),
            (4, '2026-09-05', 'В обработке', 200, 2)
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into component_supply
            values (1, '2026-10-03', 'ГК Рога&Co', 3, 3),
            (2, '2026-09-25', 'ООО Кормушка', null, 2),
            (3, '2026-10-01', 'ООО Кормушка', null, 2)
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into incoming_quality_control
            values (1, 500, 'Иванов И.И.', '2026-10-03', 'Отдан на изготовление запрос 1', 1),
            (2, 5000000, 'Наминал П.Д.', '2026-10-23', 'Брак', 2),
            (3, 10000, 'Петров И.С.', '2026-10-05', 'Пройден контроль качества', 3),
            (4, 50, 'Петров И.С.', '2026-10-05', 'Брак', 3)
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into component_defect_report
            values (1, 2, 'Списать расходы в счёт Гос заказа'),
            (2, 3, 'Списать расходы в счёт поставщика')
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into configuration_archive
            values (1, 'https://zavod/cloud/dr0'),
            (2, 'https://zavod/cloud/dr1')
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into technical_specification
            values (1, 'Нужно, чтоб летал 100 км/ч', 'Нужно, чтобы управлялся двумя кнопками', '2026-10-15', 2),
            (2, 'Нужно, чтоб проходил в проем метрXметр', 'Нужно, чтобы положение gps определялось с точностью до 0.5 метров', '2026-10-20', 3)
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into firmware_repository
            values (1, 'Какой нибудь очень крутой исходный код'),
            (2, 'Какой нибудь исходный код ещё круче')
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into production_request
            values (1, 'Не готов', '2026-10-16', 1, 1, 1),
            (2, 'Принят в работу', '2026-10-16', 1, 1, 1),
            (3, 'Не готов', '2026-10-20', 2, 2, 2),
            (4, 'Не готов', '2026-10-20', 2, 2, 2),
            (5, 'Не готов', '2026-10-20', 2, 2, 2)
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into production_revision
            values (2, 1, 500, 'Одобрено')
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into assembly
            values (1, 2, '2026-10-17', 'Иванов И.И.')
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into firmware_calibration
            values(1, 1, 1, '2026-10-20', 'Петров П.П.'),
            (1, 2, 2, '2026-10-21', 'Петров П.П.')
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into product_test
            values (1, 'Описание тестов', 'Тесты не пройдены', '2026-10-20', 'Сидоров В.М.', 1, 1),
            (2, 'Описание тестов', 'Тесты пройдены', '2026-10-21', 'Сидоров В.М.', 1, 2)
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into product_passport
            values(1, '2026-10-21', 2)
            """.trimIndent(),
        )

        db.execSQL(
            """
            update product_passport
            set manufactured_at = '2026-10-22'
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE VIEW supply_by_Kormuska as
            select cs.supply_id, cs.supplied_at, cs.supplier,
            cs.request_id, cs.component_id, c.description, csr.created_at as request_by,
            csr.status as request_status
            from component_supply cs join component c on c.component_id = cs.component_id
            left join component_supply_request csr on csr.request_id = cs.request_id
            where cs.supplier = 'ООО Кормушка'
            order by 2
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TRIGGER check_set_date
            AFTER INSERT ON incoming_quality_control
            FOR EACH ROW WHEN NEW.controlled_at IS NULL
            BEGIN
                UPDATE incoming_quality_control
                SET controlled_at = CURRENT_DATE
                WHERE control_id = NEW.control_id;
            END
            """.trimIndent(),
        )

        db.execSQL(
            """
            insert into incoming_quality_control
            values(6, 100, 'Дятлев Ю.Д.', null, 'Брак', 2)
            """.trimIndent(),
        )
    }

    /**
     * Обрабатывает повышение версии схемы. Для версии 1 миграций пока нет.
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    /** Выполняет чтение в отдельной базе в памяти, где есть только разрешённые источники. */
    fun readConsole(sql: String, sources: List<String>): SqlResult {
        val keyword = leadingKeyword.find(sql)?.groupValues?.get(1)?.uppercase()
        if (keyword !in setOf("SELECT", "WITH", "VALUES", "EXPLAIN")) {
            return SqlResult.Error("В консоли этой роли разрешены только запросы на чтение.")
        }
        val source = readableDatabase
        return SQLiteDatabase.create(null).use { snapshot ->
            snapshot.beginTransaction()
            try {
                sources.forEach { name -> copySource(source, snapshot, name) }
                snapshot.setTransactionSuccessful()
            } finally {
                snapshot.endTransaction()
            }
            snapshot.execSQL("PRAGMA query_only = ON")
            snapshot.rawQuery(sql, null).use { it.toSqlRows() }
        }
    }

    /** Копирует значения столбцов с их типами без переноса триггеров и ограничений. */
    private fun copySource(source: SQLiteDatabase, snapshot: SQLiteDatabase, name: String) {
        val table = quoteIdentifier(name)
        source.rawQuery("SELECT * FROM $table", null).use { cursor ->
            val columns = cursor.columnNames
            val definitions = columns.joinToString(", ", transform = ::quoteIdentifier)
            snapshot.execSQL("CREATE TABLE $table ($definitions)")
            while (cursor.moveToNext()) {
                val values = ContentValues(columns.size)
                columns.forEachIndexed { index, column ->
                    when (cursor.getType(index)) {
                        Cursor.FIELD_TYPE_NULL -> values.putNull(column)
                        Cursor.FIELD_TYPE_INTEGER -> values.put(column, cursor.getLong(index))
                        Cursor.FIELD_TYPE_FLOAT -> values.put(column, cursor.getDouble(index))
                        Cursor.FIELD_TYPE_BLOB -> values.put(column, cursor.getBlob(index))
                        else -> values.put(column, cursor.getString(index))
                    }
                }
                snapshot.insertOrThrow(table, null, values)
            }
        }
    }

    /** Экранирует имя таблицы или столбца для внутреннего SQL снимка. */
    private fun quoteIdentifier(name: String) = "\"${name.replace("\"", "\"\"")}\""

    /**
     * Выполняет SQL-команду и ограничивает количество возвращаемых строк.
     */
    fun execute(sql: String, arguments: List<String>): SqlResult {
        val keyword = leadingKeyword.find(sql)?.groupValues?.get(1)?.uppercase()
        return when (keyword) {
            null -> SqlResult.Error("Введите SQL-команду.")
            "BEGIN", "COMMIT", "END", "ROLLBACK", "SAVEPOINT", "RELEASE" ->
                SqlResult.Error("Ручное управление транзакциями в редакторе недоступно.")
            "SELECT", "WITH", "VALUES", "EXPLAIN", "PRAGMA" ->
                writableDatabase.rawQuery(sql, arguments.takeIf { it.isNotEmpty() }?.toTypedArray())
                    .use { it.toSqlRows() }
            else -> if (arguments.isEmpty()) {
                writableDatabase.execSQL(sql)
                SqlResult.Done
            } else {
                writableDatabase.compileStatement(sql).use { statement ->
                    arguments.forEachIndexed { index, value -> statement.bindString(index + 1, value) }
                    if (statement.executeUpdateDelete() == 0) SqlResult.Error("Подходящая запись не найдена.")
                    else SqlResult.Done
                }
            }
        }
    }

    /** Преобразует курсор в ограниченную выборку для интерфейса. */
    private fun Cursor.toSqlRows(): SqlResult.Rows {
        val columns = columnNames.toList()
        val rows = buildList {
            while (size < ROW_LIMIT && moveToNext()) {
                add(columns.indices.map { index ->
                    when (getType(index)) {
                        Cursor.FIELD_TYPE_NULL -> "NULL"
                        Cursor.FIELD_TYPE_BLOB -> "[BLOB]"
                        else -> getString(index)
                    }
                })
            }
        }
        return SqlResult.Rows(columns, rows, rows.size == ROW_LIMIT && moveToNext())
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
