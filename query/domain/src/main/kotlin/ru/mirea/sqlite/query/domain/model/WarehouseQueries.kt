package ru.mirea.sqlite.query.domain.model

import ru.mirea.sqlite.query.domain.model.WarehouseRole.*

private val Warehouse = setOf(Worker, Manager)

/** Готовые отчёты и операции, доступные через выбранную роль. */
val warehouseQueries = listOf(
    WarehouseQuery(
        "tables", "Список таблиц",
        """
        SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT GLOB 'sqlite_*' ORDER BY name
        """.trimIndent(),
        emptySet(),
    ),
    WarehouseQuery(
        "components", "Комплектующие",
        """
        SELECT * FROM component ORDER BY component_id
        """.trimIndent(),
        Warehouse,
    ),
    WarehouseQuery(
        "requests", "Заявки на поставку",
        """
        SELECT * FROM component_supply_request ORDER BY created_at DESC, request_id
        """.trimIndent(),
        Warehouse,
    ),
    WarehouseQuery(
        "requests_by_component", "Заявки по компоненту",
        """
        SELECT request_id, created_at, status, quantity, component_id
        FROM component_supply_request
        WHERE component_id = ?
        ORDER BY created_at DESC, request_id
        """.trimIndent(),
        Warehouse,
        listOf(QueryField("ID компонента", positiveInteger = true, initialValue = "2")),
    ),
    WarehouseQuery(
        "supplies", "Поставки",
        """
        SELECT * FROM component_supply ORDER BY supplied_at DESC, supply_id
        """.trimIndent(),
        Warehouse,
    ),
    WarehouseQuery(
        "quality", "Входной контроль",
        """
        SELECT * FROM incoming_quality_control ORDER BY controlled_at DESC, control_id
        """.trimIndent(),
        Warehouse,
    ),
    WarehouseQuery(
        "supplier", "Поставки ООО Кормушка",
        """
        SELECT * FROM supply_by_Kormuska ORDER BY supplied_at
        """.trimIndent(),
        Warehouse + Auditor,
    ),
    WarehouseQuery(
        "defects", "Отчёт о браке",
        """
        SELECT cs.supply_id, cs.supplier, iqc.status, cdr.description,
               COALESCE('Проверить поставку ' || cs.supply_id || ' от ' || cs.supplier,
                        'Проверить учёт поставок') AS verdict
        FROM component_defect_report cdr
        LEFT JOIN incoming_quality_control iqc ON cdr.control_id = iqc.control_id
        LEFT JOIN component_supply cs ON iqc.supply_id = cs.supply_id
        ORDER BY cdr.defect_report_id
        """.trimIndent(),
        Warehouse + Auditor,
    ),
    WarehouseQuery(
        "defect_count", "Количество по актам за период",
        """
        SELECT COALESCE(SUM(iqc.quantity), 0) AS total
        FROM component_defect_report cdr
        JOIN incoming_quality_control iqc ON cdr.control_id = iqc.control_id
        WHERE iqc.controlled_at BETWEEN ? AND ?
        """.trimIndent(),
        Warehouse + Auditor,
        listOf(
            QueryField("Дата начала (ГГГГ-ММ-ДД)", initialValue = "2025-10-15"),
            QueryField("Дата окончания (ГГГГ-ММ-ДД)", initialValue = "2026-11-08"),
        ),
    ),
    WarehouseQuery(
        "common_defect", "Самый частый брак",
        """
        SELECT cs.component_id, COUNT(*) AS frequency
        FROM incoming_quality_control iqc
        JOIN component_supply cs ON cs.supply_id = iqc.supply_id
        WHERE iqc.status = 'Брак'
        GROUP BY cs.component_id
        ORDER BY frequency DESC, cs.component_id
        LIMIT 1
        """.trimIndent(),
        Warehouse + Auditor,
    ),
    WarehouseQuery(
        "production", "Производственные заказы",
        """
        SELECT * FROM production_request ORDER BY production_request_id
        """.trimIndent(),
        setOf(Assembler, Developer, Tester, Auditor),
    ),
    WarehouseQuery(
        "assembly", "Собранные изделия",
        """
        SELECT * FROM assembly ORDER BY product_id
        """.trimIndent(),
        setOf(Assembler, Developer, Tester),
    ),
    WarehouseQuery(
        "firmware", "Репозиторий прошивок",
        """
        SELECT * FROM firmware_repository ORDER BY firmware_id
        """.trimIndent(),
        setOf(Developer),
    ),
    WarehouseQuery(
        "configuration", "Архив конфигураций",
        """
        SELECT * FROM configuration_archive ORDER BY configuration_id
        """.trimIndent(),
        setOf(Developer),
    ),
    WarehouseQuery(
        "calibrations", "Калибровки",
        """
        SELECT * FROM firmware_calibration ORDER BY product_id, calibration_id
        """.trimIndent(),
        setOf(Developer, Tester),
    ),
    WarehouseQuery(
        "tests", "Испытания изделий",
        """
        SELECT * FROM product_test ORDER BY test_id
        """.trimIndent(),
        setOf(Tester),
    ),
    WarehouseQuery(
        "passport", "Паспорта изделий",
        """
        SELECT * FROM product_passport ORDER BY serial_number
        """.trimIndent(),
        setOf(Tester, Auditor),
    ),
    WarehouseQuery(
        "usage", "Расход компонентов по паспортам",
        """
        with component_usage as (
            select
                c.component_id,
                c.description,
                sum(rev.quantity) as quantity
            from product_passport pp join product_test pt
                on pp.test_id = pt.test_id
            join firmware_calibration fc
                on pt.calibration_id  = fc.calibration_id and pt.product_id = fc.product_id
            join assembly a
                on a.product_id = fc.product_id
            join production_request pr
                on pr.production_request_id = a.production_request_id
            join production_revision rev
                on rev.production_request_id = pr.production_request_id
            join incoming_quality_control iqc
                on rev.control_id = iqc.control_id
            join component_supply cs
                on cs.supply_id = iqc.supply_id
            join component c
                on c.component_id = cs.component_id
            group by c.component_id
        )
        select *
        from component_usage
        """.trimIndent(),
        setOf(Manager, Auditor),
    ),
    WarehouseQuery(
        "staff", "Группы сотрудников по числу записей",
        """
        with staff as (
            select
                iqc.responsible_person as employee,
                'Входной контроллер' as post
            from incoming_quality_control iqc
            union all
            select
                a.assembler,
                'Сборщик'
            from assembly a
            union all
            select
                fc.programmer,
                'Программист'
            from firmware_calibration fc
            union all
            select
                pt.responsible_person,
                'Тестировщик'
            from product_test pt
            order by 1
        ), staff_count as (
            select *,
                count(*) over (partition by staff.employee) as cnt_log
            from staff
        )
        select *,
            case
                when ntile(3) over (ORDER BY sf.cnt_log DESC, sf.employee, sf.post) = 1
                    then 'Высокая'
                when ntile(3) over (ORDER BY sf.cnt_log DESC, sf.employee, sf.post) = 2
                    then 'Средняя'
                when ntile(3) over (ORDER BY sf.cnt_log DESC, sf.employee, sf.post) = 3
                    then 'Низкая'
            end as classification
        from staff_count sf
        """.trimIndent(),
        setOf(Auditor),
    ),
    WarehouseQuery(
        "new_request", "Создать заявку на поставку",
        """
        INSERT INTO component_supply_request (created_at, status, quantity, component_id)
        VALUES (CURRENT_DATE, 'Не выполнен', ?, ?)
        """.trimIndent(),
        Warehouse,
        listOf(QueryField("Количество", positiveInteger = true), QueryField("ID компонента", positiveInteger = true)),
        writes = true,
    ),
    WarehouseQuery(
        "new_control", "Зарегистрировать входной контроль",
        """
        INSERT INTO incoming_quality_control (quantity, responsible_person, controlled_at, status, supply_id)
        VALUES (?, ?, NULL, ?, ?)
        """.trimIndent(),
        Warehouse,
        listOf(QueryField("Количество", positiveInteger = true), QueryField("Ответственный"), QueryField("Результат"), QueryField("ID поставки", positiveInteger = true)),
        writes = true,
    ),
    WarehouseQuery(
        "new_defect", "Оформить акт о браке",
        """
        INSERT INTO component_defect_report (control_id, description) VALUES (?, ?)
        """.trimIndent(),
        Warehouse,
        listOf(QueryField("ID контроля", positiveInteger = true), QueryField("Описание")),
        writes = true,
    ),
    WarehouseQuery(
        "new_supply", "Зарегистрировать поставку",
        """
        INSERT INTO component_supply (supplied_at, supplier, request_id, component_id)
        VALUES (CURRENT_DATE, ?, ?2, (SELECT component_id FROM component_supply_request WHERE request_id = ?2))
        """.trimIndent(),
        setOf(Manager),
        listOf(QueryField("Поставщик"), QueryField("ID заявки", positiveInteger = true)),
        writes = true,
    ),
    WarehouseQuery(
        "status", "Изменить статус заявки",
        """
        UPDATE component_supply_request SET status = ? WHERE request_id = ?
        """.trimIndent(),
        setOf(Manager),
        listOf(QueryField("Новый статус"), QueryField("ID заявки", positiveInteger = true)),
        writes = true,
    ),
    WarehouseQuery(
        "new_assembly", "Зарегистрировать сборку",
        """
        INSERT INTO assembly (production_request_id, assembled_at, assembler)
        VALUES (?, CURRENT_DATE, ?)
        """.trimIndent(),
        setOf(Assembler),
        listOf(QueryField("ID заказа", positiveInteger = true), QueryField("Сборщик")),
        writes = true,
    ),
    WarehouseQuery(
        "new_calibration", "Зарегистрировать калибровку",
        """
        INSERT INTO firmware_calibration (product_id, calibration_id, firmware_id, calibrated_at, programmer)
        VALUES (?, ?, ?, CURRENT_DATE, ?)
        """.trimIndent(),
        setOf(Developer),
        listOf(QueryField("ID изделия", positiveInteger = true), QueryField("ID калибровки", positiveInteger = true), QueryField("ID прошивки", positiveInteger = true), QueryField("Программист")),
        writes = true,
    ),
    WarehouseQuery(
        "new_test", "Записать результат испытания",
        """
        INSERT INTO product_test (test_protocol, test_result, tested_at, responsible_person, product_id, calibration_id)
        VALUES (?, ?, CURRENT_DATE, ?, ?, ?)
        """.trimIndent(),
        setOf(Tester),
        listOf(QueryField("Протокол"), QueryField("Результат"), QueryField("Ответственный"), QueryField("ID изделия", positiveInteger = true), QueryField("ID калибровки", positiveInteger = true)),
        writes = true,
    ),
)
