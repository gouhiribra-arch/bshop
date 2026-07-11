package com.posapp.ui.receipt

import android.content.Context
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import com.posapp.data.entity.AppSettings
import com.posapp.data.entity.Product
import com.posapp.data.entity.Sale
import com.posapp.data.entity.SaleItem
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/** Builds a printable PDF invoice for a completed sale. Uses a right-aligned layout since
 *  iText's base fonts don't shape Arabic script, so numeric/labeled totals stay legible;
 *  product names print as stored. A follow-up improvement is embedding an Arabic-shaping
 *  font (e.g. Amiri/Cairo with iText's complex-script add-on) for fully correct Arabic glyphs. */
object ReceiptGenerator {

    fun generate(
        context: Context,
        sale: Sale,
        items: List<SaleItem>,
        productLookup: Map<Long, Product>,
        settings: AppSettings
    ): File {
        val outDir = File(context.filesDir, "receipts").apply { mkdirs() }
        val file = File(outDir, "${sale.invoiceNumber}.pdf")

        PdfWriter(file).use { writer ->
            PdfDocument(writer).use { pdfDoc ->
                val doc = Document(pdfDoc, PageSize.A5)
                doc.add(Paragraph(settings.storeName).setTextAlignment(TextAlignment.CENTER).setFontSize(18f))
                settings.storePhone?.let { doc.add(Paragraph(it).setTextAlignment(TextAlignment.CENTER).setFontSize(10f)) }

                doc.add(Paragraph("Invoice: ${sale.invoiceNumber}").setFontSize(10f))
                doc.add(Paragraph("Date: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(sale.createdAt))}").setFontSize(10f))

                val table = Table(UnitValue.createPercentArray(floatArrayOf(4f, 1f, 2f, 2f))).useAllAvailableWidth()
                table.addHeaderCell("Item"); table.addHeaderCell("Qty"); table.addHeaderCell("Price"); table.addHeaderCell("Total")
                items.forEach { item ->
                    val name = productLookup[item.productId]?.name ?: "#${item.productId}"
                    table.addCell(name)
                    table.addCell(item.quantity.toString())
                    table.addCell("%.2f".format(item.unitPrice))
                    table.addCell("%.2f".format(item.lineTotal))
                }
                doc.add(table)

                doc.add(Paragraph("Subtotal: %.2f ${settings.currencySymbol}".format(sale.subtotal)).setTextAlignment(TextAlignment.RIGHT))
                doc.add(Paragraph("Discount: %.2f ${settings.currencySymbol}".format(sale.discount)).setTextAlignment(TextAlignment.RIGHT))
                doc.add(Paragraph("Total: %.2f ${settings.currencySymbol}".format(sale.total)).setTextAlignment(TextAlignment.RIGHT).setFontSize(14f))
                doc.add(Paragraph("Paid: %.2f ${settings.currencySymbol}".format(sale.amountPaid)).setTextAlignment(TextAlignment.RIGHT))

                settings.receiptFooterNote?.let { doc.add(Paragraph(it).setTextAlignment(TextAlignment.CENTER).setFontSize(9f)) }
                doc.close()
            }
        }
        return file
    }
}
