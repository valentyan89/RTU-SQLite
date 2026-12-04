package ru.mirea.sqlite.query.domain.model

/**
 * Описывает возможные результаты выполнения SQL-команды.
 */
sealed interface SqlResult {
    /**
     * Содержит названия столбцов, строки данных и признак ограничения выдачи.
     */
    data class Rows(
        val columns: List<String>,
        val values: List<List<String>>,
        val truncated: Boolean,
    ) : SqlResult

    /**
     * Подтверждает выполнение команды без табличного результата.
     */
    data object Done : SqlResult
    /**
     * Содержит сообщение об ошибке выполнения команды.
     */
    data class Error(val message: String) : SqlResult
}
