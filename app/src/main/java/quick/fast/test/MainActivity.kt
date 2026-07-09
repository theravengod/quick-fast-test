package quick.fast.test

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.koin.android.ext.android.inject
import quick.fast.test.net.NetManager
import quick.fast.test.ui.MainScreen
import quick.fast.test.ui.theme.QuickFastTestTheme

class MainActivity : ComponentActivity() {

    val netManager: NetManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuickFastTestTheme {
                MainScreen()
            }
        }
    }

    override fun onDestroy() {
        try {
            netManager.client.close()
        } catch (e: Exception) {}
        super.onDestroy()
    }
}