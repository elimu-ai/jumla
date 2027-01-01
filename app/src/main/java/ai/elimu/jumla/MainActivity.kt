package ai.elimu.jumla

import ai.elimu.jumla.ui.NumberScreen
import ai.elimu.jumla.ui.theme.JumlaTheme
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {

    private val numberViewModel: NumberViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            JumlaTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val uiState by numberViewModel.uiState.collectAsStateWithLifecycle()
                    NumberScreen(uiState)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()

        // Reload every time the student returns, e.g. after installing the Content Provider
        numberViewModel.load()
    }
}
