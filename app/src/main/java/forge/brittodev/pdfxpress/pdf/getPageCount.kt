package forge.brittodev.pdfxpress.pdf

import android.content.Context
import android.graphics.pdf.PdfRenderer
import androidx.core.net.toUri


fun getPageCount(
    uri: String,
    context: Context
): Int {
    var pageCount: Int? = null
    val pdfUri = uri.toUri()
    val fileDescriptor = context.contentResolver.openFileDescriptor(
        pdfUri,"r"
    )

    fileDescriptor?.let {
        val renderer = PdfRenderer(fileDescriptor)
        pageCount = renderer.pageCount
    }
    fileDescriptor?.close()
    return pageCount!!
}