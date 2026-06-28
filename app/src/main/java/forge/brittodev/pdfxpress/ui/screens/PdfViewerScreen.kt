package forge.brittodev.pdfxpress.ui.screens

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import forge.brittodev.pdfxpress.pdf.PdfPage
import forge.brittodev.pdfxpress.pdfRepository.PdfRepository
import forge.brittodev.pdfxpress.pdfViewModel.PdfViewModel
import forge.brittodev.pdfxpress.ui.components.MyTopBar
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds


@Composable
fun PDFViewer(modifier: Modifier = Modifier, uri: String) {

    val context = LocalContext.current

    val viewModel = remember { PdfViewModel(PdfRepository(context)) }
    var pageCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(uri) {
        viewModel.open(uri.toUri())
        pageCount = viewModel.pageCount()
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var translationX by remember { mutableFloatStateOf(0f) }
    var translationY by remember { mutableFloatStateOf(0f) }

    var isDoubleTap by remember { mutableStateOf(false) }
    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = tween(300)
    )

    LaunchedEffect(scale) {
        if (scale <= 1f) {
            translationX = 0f
            translationY = 0f
        }
    }

    // page NO

    val listState = rememberLazyListState()
    val currentPageNo by remember {
        derivedStateOf { listState.firstVisibleItemIndex + 1 }
    }
    var showIndicator by remember { mutableStateOf(false) }

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            showIndicator = true
        } else {
            delay(2.seconds)
            showIndicator = false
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
            Box(
                Modifier.weight(0.8f)
                    .clipToBounds()
                    .background(color = Color.Black),
                contentAlignment = Alignment.Center
            ) {
                LazyColumn(
                    modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { centroid, pan, zoom, rotation ->

                                Log.d("center","$centroid")
                                Log.d("pan","$pan")
                                Log.d("zoom","$zoom")
                                Log.d("rotation","$rotation")

                                scale = (scale*zoom).coerceIn(.8f,5f)

                                translationX +=  pan.x
                                translationY += pan.y
                                isDoubleTap = false
                            }
                        }
                        .pointerInput("tap") {
                            detectTapGestures(
                                onDoubleTap = {
                                    scale = if (scale == 1f) 2f else 1f
                                    isDoubleTap = true
                                    Log.d("double tap" , "tapped")
                                },
                                onTap = {
                                    showIndicator = !showIndicator
                                }
                            )
                        }
                        .graphicsLayer(
                            scaleX = if (isDoubleTap) animatedScale else scale,
                            scaleY = if (isDoubleTap) animatedScale else scale,
                            translationX = if (scale > 1f) translationX else 0f,
                            translationY = if (scale > 1f) translationY else 0f
                        ),
                    state = listState
                ) {
                    items(count = pageCount, key = {it}) {
                        PdfPage(viewModel = viewModel, pageNo = it)
                    }
                }

                // next box elem

                this@Column.AnimatedVisibility(
                    visible = showIndicator,
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .size(80.dp,50.dp)
                            .border(
                                width = 2.dp,
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            .background(
                                color = MaterialTheme.colorScheme.surface.copy(
                                    alpha = 0.6f
                                ),
                                shape = RoundedCornerShape(16.dp),
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$currentPageNo / $pageCount",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 18.sp
                        )
                    }
                }

            }

            Column(
                modifier
                    .fillMaxWidth()
                    .weight(.2f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$currentPageNo / $pageCount"
                )
            }
        }
    }

}