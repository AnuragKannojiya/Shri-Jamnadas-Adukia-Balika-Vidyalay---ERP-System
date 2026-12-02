package com.example.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import java.io.FileOutputStream

object PdfExportHelper {

    fun printDocument(
        context: Context,
        jobName: String,
        lines: List<Pair<String, Boolean>>
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                val pdf = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                val page = pdf.startPage(pageInfo)
                drawPdfLines(page.canvas, lines)
                pdf.finishPage(page)
                try {
                    destination?.fileDescriptor?.let { fd ->
                        pdf.writeTo(FileOutputStream(fd))
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                } finally {
                    pdf.close()
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    private fun drawPdfLines(canvas: Canvas, lines: List<Pair<String, Boolean>>) {
        val titlePaint = Paint().apply {
            color = Color.parseColor("#93000B")
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1B1C1A")
            textSize = 11.5f
            isAntiAlias = true
        }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#E4BEB9")
            strokeWidth = 1.5f
        }

        var y = 52f
        lines.forEach { (text, isHeader) ->
            if (text == "---") {
                canvas.drawLine(40f, y, 555f, y, dividerPaint)
                y += 16f
            } else {
                canvas.drawText(text, 40f, y, if (isHeader) titlePaint else bodyPaint)
                y += if (isHeader) 24f else 18f
            }
        }
    }
}
