package com.example.abdullahcorporation.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.example.abdullahcorporation.data.local.entity.Farmer
import com.example.abdullahcorporation.data.local.entity.Invoice
import com.example.abdullahcorporation.data.local.entity.InvoiceItem
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InvoicePdfGenerator(private val context: Context) {

    fun generateInvoicePdf(invoice: Invoice, farmer: Farmer?, items: List<InvoiceItem>): File? {
        val pdfDocument = PdfDocument()
        val paint = Paint()
        val titlePaint = Paint()

        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        titlePaint.textAlign = Paint.Align.CENTER
        titlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        titlePaint.textSize = 24f
        canvas.drawText("Abdullah Corporation", 297f, 50f, titlePaint)
        
        titlePaint.textSize = 20f
        canvas.drawText("عبد اللہ کارپوریشن", 297f, 80f, titlePaint)

        titlePaint.textSize = 12f
        titlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Fertilizer Retail & Seed Store", 297f, 100f, titlePaint)

        canvas.drawLine(50f, 120f, 545f, 120f, paint)

        paint.textSize = 12f
        canvas.drawText("Customer: ${farmer?.fullName ?: "N/A"}", 50f, 150f, paint)
        canvas.drawText("Invoice #: ${invoice.invoiceNumber}", 50f, 170f, paint)
        
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        canvas.drawText("Date: ${dateFormat.format(Date(invoice.date))}", 400f, 150f, paint)

        var y = 210f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Item (پروڈکٹ)", 50f, y, paint)
        canvas.drawText("Qty (مقدار)", 300f, y, paint)
        canvas.drawText("Rate (ریٹ)", 400f, y, paint)
        canvas.drawText("Total (کل)", 500f, y, paint)
        
        canvas.drawLine(50f, y + 5, 545f, y + 5, paint)
        y += 25f

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        items.forEach { item ->
            canvas.drawText(item.productName, 50f, y, paint)
            canvas.drawText(item.quantity.toString(), 300f, y, paint)
            canvas.drawText(String.format(Locale.US, "%.2f", item.saleRateAtTime), 400f, y, paint)
            canvas.drawText(String.format(Locale.US, "%.2f", item.quantity * item.saleRateAtTime), 500f, y, paint)
            y += 20f
        }

        y += 20f
        canvas.drawLine(50f, y, 545f, y, paint)
        y += 30f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Grand Total: Rs. ${String.format(Locale.US, "%.2f", invoice.totalAmount)}", 400f, y, paint)
        y += 20f
        canvas.drawText("Paid: Rs. ${String.format(Locale.US, "%.2f", invoice.amountReceived)}", 400f, y, paint)
        y += 20f
        paint.color = Color.RED
        canvas.drawText("Balance: Rs. ${String.format(Locale.US, "%.2f", invoice.remainingBalance)}", 400f, y, paint)
        paint.color = Color.BLACK

        y += 50f
        titlePaint.textSize = 14f
        canvas.drawText("Thank you for your business!", 297f, y, titlePaint)
        y += 20f
        canvas.drawText("آپ کی تعاون کا شکریہ", 297f, y, titlePaint)

        pdfDocument.finishPage(page)

        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Invoice_${invoice.invoiceNumber}.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(file))
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            pdfDocument.close()
        }
        return file
    }
}
