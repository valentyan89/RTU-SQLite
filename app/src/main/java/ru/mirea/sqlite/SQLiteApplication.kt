package ru.mirea.sqlite

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Создаёт корневой компонент Hilt при запуске приложения.
 */
@HiltAndroidApp
class SQLiteApplication : Application()
