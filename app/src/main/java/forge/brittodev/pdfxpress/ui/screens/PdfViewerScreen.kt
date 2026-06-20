package forge.brittodev.pdfxpress.ui.screens

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.core.graphics.createBitmap
import forge.brittodev.pdfxpress.ui.components.MyTopBar


@Composable
fun PDFViewer(modifier: Modifier = Modifier, uri: String) {

    val context = LocalContext.current
    var bitmaps by remember {
        mutableStateOf<List<Bitmap>>(emptyList())
    }



    LaunchedEffect(uri) {

        val uri = uri.toUri()

        val fileDescriptor = context.contentResolver.openFileDescriptor(
            uri, "r"
        )

        fileDescriptor?.let { descriptor ->

            val renderer = PdfRenderer(descriptor)

            val pages = mutableListOf<Bitmap>()

            for (pageIndex in 0 until renderer.pageCount) {
                val page = renderer.openPage(pageIndex)
                val scale = 4
                val renderedBitmap = createBitmap(page.width * scale, page.height * scale)
                val matrix = Matrix()
                matrix.postScale(scale.toFloat(), scale.toFloat())
                page.render(
                    renderedBitmap,
                    null,
                    matrix,
                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                )
                pages.add(renderedBitmap)
                page.close()
            }
            bitmaps = pages
            renderer.close()
            fileDescriptor.close()
        }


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
                items(bitmaps) { bit ->
                    Image(
                        bitmap = bit.asImageBitmap(),
                        contentDescription = null,
                        modifier = modifier.clip(
                            shape = RoundedCornerShape(20.dp)
                        )
                    )

                    Spacer(modifier.padding(vertical = 5.dp))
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