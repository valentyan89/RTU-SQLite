package ru.mirea.sqlite.query.domain.model

/** Запросы для просмотра исходных таблиц по правам выбранной роли. */
val warehouseTables = listOf(
    "assembly",
    "component",
    "component_defect_report",
    "component_supply",
    "component_supply_request",
    "configuration_archive",
    "firmware_calibration",
    "firmware_repository",
    "incoming_quality_control",
    "product_passport",
    "product_test",
    "production_request",
    "production_revision",
    "technical_specification",
).map { table ->
    WarehouseQuery(
        id = "table:$table",
        title = table,
        sql = "SELECT * FROM \"$table\" ORDER BY rowid;",
        roles = WarehouseRole.entries.filter { table in it.consoleSources() }.toSet(),
    )
}
