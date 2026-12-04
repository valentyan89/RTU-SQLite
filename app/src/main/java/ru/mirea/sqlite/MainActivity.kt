package ru.mirea.sqlite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import dagger.hilt.android.AndroidEntryPoint
import ru.mirea.sqlite.presentation.editor.SqlViewModel
import ru.mirea.sqlite.presentation.navigation.AppNavHost
import ru.mirea.sqlite.ui.theme.SQLiteTheme

/**
 * Запускает Compose-интерфейс и хранит общую ViewModel для экранов.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    /**
     * Подключает тему и навигацию при создании Activity.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val model = ViewModelProvider(this)[SqlViewModel::class.java]
        setContent {
            SQLiteTheme {
                AppNavHost(model)
            }
        }
    }
}
