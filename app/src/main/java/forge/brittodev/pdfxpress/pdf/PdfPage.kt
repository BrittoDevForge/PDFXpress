package forge.brittodev.pdfxpress.pdf

import android.graphics.Bitmap
import android.widget.Spinner
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import forge.brittodev.pdfxpress.pdfViewModel.PdfViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


@Composable
fun PdfPage(
    modifier: Modifier = Modifier,
    viewModel: PdfViewModel,
    pageNo: Int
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
            CircularProgressIndicator(
                modifier.size(100.dp)
            )
        }
    }

}