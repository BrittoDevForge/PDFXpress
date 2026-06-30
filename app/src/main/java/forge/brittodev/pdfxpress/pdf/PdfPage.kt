package forge.brittodev.pdfxpress.pdf

import android.graphics.Bitmap
import android.icu.number.Scale
import android.widget.Spinner
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import forge.brittodev.pdfxpress.pdfViewModel.PdfViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PdfPage(
    modifier: Modifier = Modifier,
    viewModel: PdfViewModel,
    pageNo: Int,
    scale: Float = 1f
) {

    var bitmap by remember {
        mutableStateOf<Bitmap?>(null)
    }
    LaunchedEffect(pageNo) {
        bitmap = viewModel.getPage(pageNo)
    }

    Box(
        modifier.fillMaxWidth()
            .aspectRatio(.707f),
        contentAlignment = Alignment.Center
    ) {
        bitmap?.asImageBitmap()?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        } ?: run {
            LoadingIndicator(
                modifier = Modifier.size(48.dp)
            )
        }
    }

}