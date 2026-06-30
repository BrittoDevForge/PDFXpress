package forge.brittodev.pdfxpress.ui.screens

import android.util.Log
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.currentRecomposeScope
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PlatformImeOptions
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import forge.brittodev.pdfxpress.pdf.PdfPage
import forge.brittodev.pdfxpress.pdfRepository.PdfRepository
import forge.brittodev.pdfxpress.pdfViewModel.PdfViewModel
import forge.brittodev.pdfxpress.ui.components.MyTopBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds


@Composable
fun PDFViewer(modifier: Modifier = Modifier, uri: String) {

    val context = LocalContext.current
    val activity = LocalActivity.current as ComponentActivity
    val scope = rememberCoroutineScope()
    val controller = WindowCompat.getInsetsController(
        activity.window,
        activity.window.decorView
    )

    val viewModel = remember { PdfViewModel(PdfRepository(context)) }
    var pageCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(uri) {
        viewModel.open(uri.toUri())
        pageCount = viewModel.pageCount()
        Log.d("PageCount",pageCount.toString())
    }

    var scale by remember { mutableFloatStateOf(1f) }
    val zoom by remember { derivedStateOf { "${(scale * 100).toInt()}%" } }
    var inZoomProgress by remember { mutableStateOf(false) }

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
        inZoomProgress = true
        delay(3.seconds)
        inZoomProgress = false
    }

    // page NO
    val listState = rememberLazyListState()
    val currentPageNo by remember {
        derivedStateOf { listState.firstVisibleItemIndex + 1 }
    }
    var showIndicator by remember { mutableStateOf(false) }
    var isReadingMode by remember { mutableStateOf(false) }

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            showIndicator = true
            isReadingMode = true
        } else {
            isReadingMode = false
            delay(2.seconds)
            showIndicator = false
        }
    }
    LaunchedEffect(isReadingMode) {
        if (isReadingMode) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    var pageJumpNo by remember { mutableStateOf("") }
    Log.d("PageJumpNO", pageJumpNo)
    var isValidPageNo by remember { mutableStateOf(false) }
    LaunchedEffect(pageJumpNo) {
        Log.d("inside effect",pageJumpNo)
        if (!pageJumpNo.isEmpty() && pageJumpNo.length <=pageCount.toString().length) {
            Log.d("inside if", pageJumpNo)
            isValidPageNo = if (pageJumpNo.toIntOrNull() != null)
                pageJumpNo.toInt() <= pageCount
            else false
            Log.d("inside if",isValidPageNo.toString())
        } else {
            isValidPageNo = false
        }
    }


    Scaffold(
        topBar = {
            AnimatedVisibility(
                visible = !isReadingMode
            ) {
                MyTopBar()
            }
        },
        contentWindowInsets = WindowInsets()
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)

        ) {
            Box(
                Modifier
                    .weight(0.8f)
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
                this@Column.AnimatedVisibility(
                    visible = inZoomProgress,
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .clip(shape = RoundedCornerShape(50))
                            .background(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = zoom,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                }

            }

            this@Column.AnimatedVisibility(
                visible = !isReadingMode,
            ) {
                Column(
                    Modifier
                        .weight(0.2f)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = pageJumpNo,
                        onValueChange = { pageJumpNo = it },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                listState.animateScrollToItem(pageJumpNo.toInt() - 1)
                            }
                        },
                        enabled = isValidPageNo
                    ) {
                        Text("Jump")
                    }
                }
            }
        }
    }
}