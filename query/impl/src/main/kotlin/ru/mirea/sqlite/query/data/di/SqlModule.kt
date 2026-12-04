package ru.mirea.sqlite.query.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ru.mirea.sqlite.query.data.repository.SqlRepositoryImpl
import ru.mirea.sqlite.query.domain.repository.SqlRepository
import ru.mirea.sqlite.query.domain.usecase.ExecuteSqlUseCase

/**
 * Регистрирует репозиторий и сценарий выполнения запросов в Hilt.
 */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class SqlModule {
    /**
     * Связывает интерфейс репозитория с реализацией на SQLite.
     */
    @Binds
    abstract fun bindSqlRepository(implementation: SqlRepositoryImpl): SqlRepository

    companion object {
        /**
         * Создаёт сценарий выполнения команды с выбранным репозиторием.
         */
        @Provides
        fun provideExecuteSqlUseCase(repository: SqlRepository) = ExecuteSqlUseCase(repository)
    }
}
