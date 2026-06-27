package forge.brittodev.pdfxpress.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri


fun renderAllPages(
    uri: String,
    context: Context
): List<Bitmap> {

    var bitmaps: List<Bitmap> = emptyList()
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
            val renderedBitmap = createBitmap(page.width * scale, page.height * scale, Bitmap.Config.ARGB_8888)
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
    return bitmaps
}