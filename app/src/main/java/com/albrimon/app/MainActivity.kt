package com.albrimon.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.albrimon.app.core.ui.theme.AlbrimonTheme
import com.albrimon.app.navigation.AppNavGraph
import dagger.hilt.android.AndroidEntryPoint

/**
 * **Qué es:** Activity (única de la app).
 * **Función principal:** Aloja la interfaz Compose: aplica el tema de Albrimon y muestra el grafo de navegación.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AlbrimonTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavGraph()
                }
            }
        }
    }
}
