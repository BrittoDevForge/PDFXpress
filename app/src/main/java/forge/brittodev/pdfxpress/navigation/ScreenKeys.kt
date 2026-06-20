package forge.brittodev.pdfxpress.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object HomeScreenRoute : NavKey

@Serializable
data class PDFViewerScreenRoute(val pdfUri: String) : NavKey