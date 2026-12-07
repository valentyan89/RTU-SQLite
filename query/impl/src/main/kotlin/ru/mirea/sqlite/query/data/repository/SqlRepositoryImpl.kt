package ru.mirea.sqlite.query.data.repository

import android.database.SQLException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.mirea.sqlite.query.data.local.ProductionDatabase
import ru.mirea.sqlite.query.domain.model.SqlResult
import ru.mirea.sqlite.query.domain.repository.SqlRepository

/**
 * Связывает интерфейс репозитория с локальной базой SQLite.
 */
internal class SqlRepositoryImpl @Inject constructor(
    private val database: ProductionDatabase,
) : SqlRepository {
    /**
     * Выполняет SQL вне главного потока и преобразует ошибки SQLite в результат.
     */
    override suspend fun execute(sql: String, arguments: List<String>): SqlResult = withContext(Dispatchers.IO) {
        try {
            database.execute(sql, arguments)
        } catch (error: SQLException) {
            SqlResult.Error(error.message ?: "Ошибка SQLite.")
        }
    }

    /** Выполняет запрос к снимку данных, доступных выбранной роли. */
    override suspend fun readConsole(sql: String, sources: List<String>): SqlResult = withContext(Dispatchers.IO) {
        try {
            database.readConsole(sql, sources)
        } catch (error: SQLException) {
            SqlResult.Error(error.message ?: "Ошибка SQLite.")
        }
    }
}
