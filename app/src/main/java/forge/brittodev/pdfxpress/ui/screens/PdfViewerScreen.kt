package forge.brittodev.pdfxpress.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import forge.brittodev.pdfxpress.pdf.PdfPage
import forge.brittodev.pdfxpress.pdf.getPageCount
import forge.brittodev.pdfxpress.pdf.renderAllPages
import forge.brittodev.pdfxpress.pdfRepository.PdfRepository
import forge.brittodev.pdfxpress.pdfViewModel.PdfViewModel
import forge.brittodev.pdfxpress.ui.components.MyTopBar


@Composable
fun PDFViewer(modifier: Modifier = Modifier, uri: String) {

    val context = LocalContext.current

    val viewModel = remember { PdfViewModel(PdfRepository(context)) }
    var pageCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(uri) {
        viewModel.open(uri.toUri())
        pageCount = viewModel.pageCount()
    }


    Scaffold(
        topBar = { MyTopBar() }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier
                    .fillMaxWidth()
                    .weight(.8f)
            ) {
                items(count = pageCount, key = {it}) {
                    PdfPage(viewModel = viewModel , pageNo = it)
                }
            }
            Column(
                modifier
                    .fillMaxWidth()
                    .weight(.2f)
            ) {

            }
        }
    }

}