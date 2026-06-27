package forge.brittodev.pdfxpress.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer

import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
import java.net.URI


fun renderPage(
    uri: String,
    pageNo: Int,
    context: Context
): Bitmap {
    val pdfUri = uri.toUri()
    val fileDescriptor = context.contentResolver.openFileDescriptor(pdfUri,"r")
    var pdfBitmap: Bitmap? = null

    fileDescriptor?.let {
        val renderer = PdfRenderer(fileDescriptor)
        val page = renderer.openPage(pageNo)
        val scale = 4
        val bitmap = createBitmap(page.width*scale,page.height*scale, Bitmap.Config.ARGB_8888)
        val matrix = Matrix()
        matrix.postScale(scale.toFloat(),scale.toFloat())

        page.render(
            bitmap,
            null,
            matrix,
            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
        )
        pdfBitmap = bitmap
        page.close()
        renderer.close()
    }
    fileDescriptor?.close()
    return pdfBitmap!!
}