package forge.brittodev.pdfxpress.pdfViewModel

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import forge.brittodev.pdfxpress.pdfRepository.PdfRepository

class PdfViewModel(
    val repo: PdfRepository
) : ViewModel() {
    private val cache = mutableMapOf<Int, Bitmap>()

    fun open(uri: Uri) {
        repo.openPdf(uri)
    }

    fun pageCount(): Int = repo.getPageCount()

    suspend fun getPage(index: Int): Bitmap {
        return cache[index] ?: run {
            val bitmap = repo.renderPage(index)
            if(bitmap != null) {
                cache[index] = bitmap
            }
            return bitmap!!
        }
    }
}