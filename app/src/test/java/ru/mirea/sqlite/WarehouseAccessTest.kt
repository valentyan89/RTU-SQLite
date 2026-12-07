package ru.mirea.sqlite

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.mirea.sqlite.query.domain.model.SqlResult
import ru.mirea.sqlite.query.domain.model.WarehouseRole
import ru.mirea.sqlite.query.domain.repository.SqlRepository
import ru.mirea.sqlite.query.domain.usecase.ExecuteSqlUseCase

/** Проверяет ограничения ролей до обращения к базе. */
class WarehouseAccessTest {
    @Test
    fun consoleRoutesNonAdministratorsToReadOnlySources() = runBlocking {
        val repository = RecordingRepository()
        val execute = ExecuteSqlUseCase(repository)
        for (role in WarehouseRole.entries - WarehouseRole.Administrator) {
            assertEquals(SqlResult.Done, execute.executeConsole(role, "SELECT 1"))
            assertEquals(role.consoleSources(), repository.reads.last())
        }
        assertTrue(repository.calls.isEmpty())
        assertTrue("firmware_repository" !in WarehouseRole.Worker.consoleSources())
        assertTrue("firmware_repository" in WarehouseRole.Developer.consoleSources())
        assertEquals(SqlResult.Done, execute.executeConsole(WarehouseRole.Administrator, "SELECT 1"))
        assertEquals(1, repository.calls.size)
    }

    @Test
    fun warehouseWorkerCannotManageSuppliesAndCanSubmitRequest() = runBlocking {
        val repository = RecordingRepository()
        val execute = ExecuteSqlUseCase(repository)
        val worker = WarehouseRole.Worker
        assertTrue(execute.executeOperation(worker, "new_supply", listOf("Поставщик", "1")) is SqlResult.Error)
        assertTrue(execute.executeOperation(worker, "new_request", listOf("-1", "1")) is SqlResult.Error)
        assertTrue(repository.calls.isEmpty())
        assertEquals(SqlResult.Done, execute.executeOperation(worker, "new_request", listOf(" 10 ", "1")))
        assertEquals(listOf("10", "1"), repository.calls.single())
    }

    @Test
    fun auditorReadsReportsButCannotWriteOrReadFirmware() = runBlocking {
        val repository = RecordingRepository()
        val execute = ExecuteSqlUseCase(repository)
        val auditor = WarehouseRole.Auditor
        assertTrue(execute.executeOperation(auditor, "firmware", emptyList()) is SqlResult.Error)
        assertTrue(execute.executeOperation(auditor, "new_request", listOf("10", "1")) is SqlResult.Error)
        assertTrue(repository.calls.isEmpty())
        assertEquals(SqlResult.Done, execute.executeOperation(auditor, "staff", emptyList()))
    }

    @Test
    fun tablePreviewUsesRolePermissions() = runBlocking {
        val repository = RecordingRepository()
        val execute = ExecuteSqlUseCase(repository)
        assertTrue(execute.executeOperation(WarehouseRole.Worker, "table:firmware_repository", emptyList()) is SqlResult.Error)
        assertTrue(repository.calls.isEmpty())
        assertEquals(
            SqlResult.Done,
            execute.executeOperation(WarehouseRole.Worker, "table:component", emptyList()),
        )
    }

    private class RecordingRepository : SqlRepository {
        val calls = mutableListOf<List<String>>()
        val reads = mutableListOf<List<String>>()

        override suspend fun execute(sql: String, arguments: List<String>): SqlResult {
            calls.add(arguments)
            return SqlResult.Done
        }

        override suspend fun readConsole(sql: String, sources: List<String>): SqlResult {
            reads.add(sources)
            return SqlResult.Done
        }
    }
}
