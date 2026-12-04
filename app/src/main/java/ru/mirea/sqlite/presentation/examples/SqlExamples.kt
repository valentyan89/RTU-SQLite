package ru.mirea.sqlite.presentation.examples

/**
 * Хранит название примера и текст SQL-команды.
 */
data class SqlExample(val title: String, val sql: String)

/**
 * Набор запросов для работы с учебной базой.
 */
val examples = listOf(
    SqlExample("Изделия", "SELECT id_product, serial_number, model, status_product\nFROM product\nORDER BY id_product;"),
    SqlExample("Список таблиц", "SELECT name\nFROM sqlite_master\nWHERE type = 'table' AND name NOT GLOB 'sqlite_*'\nORDER BY name;"),
    SqlExample("Подсчёт по статусу", "SELECT COUNT(*) AS total\nFROM product\nWHERE status_product = 'Ready';"),
    SqlExample("Подсчёт по статусу и заявке", "SELECT COUNT(*) AS total\nFROM product\nWHERE status_product = 'Ready' AND id_request = 10;"),
    SqlExample("Смена статуса изделия", "UPDATE product\nSET status_product = 'Tested'\nWHERE id_product = 19 AND serial_number = 'SN-9070-001';"),
    SqlExample("Представление резервов", "SELECT * FROM reserving_components\nWHERE id_task = 102;"),
    SqlExample("Триггер резервирования", "INSERT INTO reserving (id_task, id_component, reserve_status, quantity)\nVALUES (103, 5, 'Reserved', 50);"),
    SqlExample("Ошибка нехватки компонентов", "INSERT INTO reserving (id_task, id_component, reserve_status, quantity)\nVALUES (103, 6, 'Reserved', 5000);"),
    SqlExample("Проверка внешнего ключа", "UPDATE factory_task\nSET id_request = 10\nWHERE id_request = 3;"),
    SqlExample("Оконная функция NTILE", "SELECT name, available,\n       NTILE(3) OVER (ORDER BY available DESC, id_component) AS stock_group\nFROM component;"),
    SqlExample("Оконная функция LAG", "SELECT id_task, id_component, quantity,\n       quantity - LAG(quantity) OVER (PARTITION BY id_task ORDER BY id_component) AS delta\nFROM reserving;"),
    SqlExample("Оконная функция LEAD", "SELECT id_request, id_product, serial_number, model,\n       LEAD(model) OVER (PARTITION BY id_request ORDER BY id_product, serial_number) AS next_model\nFROM product;"),
    SqlExample("Список таблиц и представлений", "SELECT name, type FROM sqlite_master\nWHERE type IN ('table', 'view') AND name NOT LIKE 'sqlite_%'\nORDER BY type, name;"),
)
