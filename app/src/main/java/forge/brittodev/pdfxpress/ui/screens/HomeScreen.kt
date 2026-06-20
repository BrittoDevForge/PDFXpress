package forge.brittodev.pdfxpress.ui.screens

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import forge.brittodev.pdfxpress.ui.components.MyTopBar


@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onPickClicked: (Uri) -> Unit
) {
    val pdfPickLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) {
        uri -> uri?.let { onPickClicked(it) }
    }
    Scaffold(
        topBar = {
            MyTopBar()
        }
    ) { innerPadding ->
        Surface(
            modifier.padding(innerPadding)
        ) {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier.fillMaxSize()
            ) {
                FilledTonalButton(
                    onClick = { pdfPickLauncher.launch(
                        arrayOf("application/pdf")
                    ) }
                ) {
                    Text(
                        text = "Pick PDF",
                        fontSize = 24.sp
                    )
                }
            }
        }
    }
}