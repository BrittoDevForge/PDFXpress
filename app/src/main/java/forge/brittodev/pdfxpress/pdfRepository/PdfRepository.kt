package forge.brittodev.pdfxpress.pdfRepository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class PdfRepository(
    private val context: Context
) {
    private var renderer: PdfRenderer? = null
    private var fileDescriptor: ParcelFileDescriptor? = null

    private val mutex = Mutex()

    fun openPdf(uri: Uri) {
        closePdf()
        fileDescriptor = context.contentResolver.openFileDescriptor(uri, "r")
        fileDescriptor?.let {
            renderer = PdfRenderer(it)
        }
    }

    fun getPageCount(): Int {
        return renderer?.pageCount ?: 0
    }

    suspend fun renderPage(pageNo: Int): Bitmap? = withContext(Dispatchers.IO) {
        mutex.withLock {
            val renderer = renderer ?: return@withContext null
            val page = renderer.openPage(pageNo)
            val scale = 3
            val matrix = Matrix()
            matrix.postScale(scale.toFloat(), scale.toFloat())
            val bitmap =
                createBitmap(page.width * scale, page.height * scale, Bitmap.Config.ARGB_4444)
            page.render(
                bitmap,
                null,
                matrix,
                PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
            )
            page.close()
            return@withLock bitmap
        }
    }


    fun closePdf() {
        renderer?.close()
        fileDescriptor?.close()
        renderer = null
        fileDescriptor = null
    }
}