package com.example.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object PdfMaker {
    fun createAndSharePdf(context: Context, title: String, content: String) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // roughly A4
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()

        paint.color = Color.BLACK
        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText(title.ifEmpty { "Note" }, 50f, 50f, paint)

        paint.textSize = 16f
        paint.isFakeBoldText = false
        var y = 100f
        
        val lines = content.split("\n")
        for (line in lines) {
            var currentLine = line
            while (currentLine.isNotEmpty() && y < 800f) {
                val charsToDraw = paint.breakText(currentLine, true, 495f, null)
                canvas.drawText(currentLine.substring(0, charsToDraw), 50f, y, paint)
                currentLine = currentLine.substring(charsToDraw)
                y += 24f
            }
            if (y >= 800f) break
        }

        document.finishPage(page)

        val tempDir = File(context.cacheDir, "exports")
        tempDir.mkdirs()
        val file = File(tempDir, "Note_${System.currentTimeMillis()}.pdf")
        
        try {
            document.writeTo(FileOutputStream(file))
        } catch (e: Exception) {
            e.printStackTrace()
        }
        document.close()

        try {
            val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Note PDF"))
        } catch(e: Exception) {
            e.printStackTrace()
        }
    }
}
