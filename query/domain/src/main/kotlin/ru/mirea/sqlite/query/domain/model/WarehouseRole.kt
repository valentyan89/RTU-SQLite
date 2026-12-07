package ru.mirea.sqlite.query.domain.model

/**
 * Учебные роли и доступные им участки работы.
 */
enum class WarehouseRole(val title: String, val description: String) {
    Worker("Работник склада", "Читает складские данные, создаёт заявки и регистрирует входной контроль"),
    Manager("Администратор склада", "Управляет поставками и статусами заявок, просматривает отчёты склада"),
    Assembler("Оператор сборки", "Читает заказы и регистрирует собранные изделия"),
    Developer("Инженер-разработчик", "Читает конфигурации и прошивки, регистрирует калибровки"),
    Tester("Инженер-испытатель", "Читает калибровки и оформляет результаты испытаний"),
    Auditor("Наблюдатель", "Читает отчёты по складу и производству"),
    Administrator("Администратор базы", "Выполняет произвольный SQL в учебной базе");

    /** Определяет источники данных, доступные в консоли только для чтения. */
    fun consoleSources(): List<String> = when (this) {
        Worker, Manager -> listOf(
            "component", "component_supply_request", "component_supply",
            "incoming_quality_control", "component_defect_report", "supply_by_Kormuska",
        )
        Assembler -> listOf("production_request", "assembly")
        Developer -> listOf(
            "production_request", "assembly", "firmware_repository", "configuration_archive", "firmware_calibration",
        )
        Tester -> listOf("production_request", "assembly", "firmware_calibration", "product_test", "product_passport")
        Auditor -> listOf("production_request", "product_passport", "supply_by_Kormuska")
        Administrator -> emptyList()
    }
}

/**
 * Поле формы, передаваемое в SQLite как параметр.
 */
data class QueryField(
    val label: String,
    val positiveInteger: Boolean = false,
    val initialValue: String = "",
)

/**
 * Разрешённый шаблон SQL с явным перечнем ролей.
 */
data class WarehouseQuery(
    val id: String,
    val title: String,
    val sql: String,
    val roles: Set<WarehouseRole>,
    val fields: List<QueryField> = emptyList(),
    val writes: Boolean = false,
) {
    /** Проверяет доступ к этому шаблону. */
    fun isAvailableTo(role: WarehouseRole) = role == WarehouseRole.Administrator || role in roles
}
