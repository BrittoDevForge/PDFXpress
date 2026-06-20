package forge.brittodev.pdfxpress

import android.os.Bundle
import android.util.Log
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
import forge.brittodev.pdfxpress.navigation.NavCenter
import forge.brittodev.pdfxpress.ui.screens.PDFViewer
import forge.brittodev.pdfxpress.ui.theme.PDFXpressTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pdfUri = intent?.data
        enableEdgeToEdge()
        setContent {
            PDFXpressTheme {
                Log.d("URI", pdfUri.toString())
                if (intent.data != null) {
                    PDFViewer(uri = pdfUri.toString())
                } else {
                    NavCenter()
                }
            }
        }
    }
}

