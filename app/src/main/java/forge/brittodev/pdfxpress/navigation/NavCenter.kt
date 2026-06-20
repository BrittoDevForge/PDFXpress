package forge.brittodev.pdfxpress.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import forge.brittodev.pdfxpress.ui.screens.HomeScreen
import forge.brittodev.pdfxpress.ui.screens.PDFViewer


@Composable
fun NavCenter(modifier: Modifier = Modifier) {

    val backStack = rememberNavBackStack(HomeScreenRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeAt(backStack.lastIndex) },
        entryProvider = { key ->
            when(key) {
                is HomeScreenRoute -> NavEntry(key) {
                    HomeScreen() { uri ->
                        backStack.add(
                            PDFViewerScreenRoute(uri.toString())
                        )
                    }
                }

                is PDFViewerScreenRoute -> NavEntry(key) {
                    PDFViewer(uri = key.pdfUri)
                }

                else -> NavEntry(key) {
                    Text("Unknown Key")
                }
            }
        }
    )
}