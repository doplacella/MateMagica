package com.example.print

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.R
import com.example.model.PrintableWorksheet
import com.example.model.WorksheetDoodleTheme
import com.example.model.WorksheetExercise
import com.example.model.WorksheetFigure
import com.example.model.WorksheetFigureType
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

object WorksheetPdfPrinter {

    fun printWorksheet(
        context: Context,
        worksheet: PrintableWorksheet,
        studentName: String?,
        includeAnswerKey: Boolean
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "MateMagica_${worksheet.source.id}_${worksheet.difficulty.name}"
        val adapter = WorksheetPrintAdapter(
            context = context.applicationContext,
            worksheet = worksheet,
            studentName = studentName,
            includeAnswerKey = includeAnswerKey
        )
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()
        printManager.print(jobName, adapter, attributes)
    }
}

private class WorksheetPrintAdapter(
    private val context: Context,
    private val worksheet: PrintableWorksheet,
    private val studentName: String?,
    private val includeAnswerKey: Boolean
) : PrintDocumentAdapter() {

    private var totalPages = 1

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
        totalPages = if (includeAnswerKey) 2 else 1
        val info = PrintDocumentInfo.Builder("MateMagica_${worksheet.source.id}.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(totalPages)
            .build()
        callback?.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback?
    ) {
        if (destination == null) {
            callback?.onWriteFailed("Destinazione PDF non valida")
            return
        }

        val pdf = PdfDocument()
        val logoBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.ic_launcher_art)

        try {
            val pageInfo1 = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page1 = pdf.startPage(pageInfo1)
            drawWorksheetPage(page1.canvas, logoBitmap)
            pdf.finishPage(page1)

            if (includeAnswerKey) {
                val pageInfo2 = PdfDocument.PageInfo.Builder(595, 842, 2).create()
                val page2 = pdf.startPage(pageInfo2)
                drawAnswerKeyPage(page2.canvas, logoBitmap)
                pdf.finishPage(page2)
            }

            if (cancellationSignal?.isCanceled == true) {
                callback?.onWriteCancelled()
                return
            }

            FileOutputStream(destination.fileDescriptor).use { out ->
                pdf.writeTo(out)
            }
            callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (t: Throwable) {
            callback?.onWriteFailed(t.message ?: "Errore durante la creazione del PDF")
        } finally {
            pdf.close()
            logoBitmap?.recycle()
        }
    }

    private fun drawWorksheetPage(canvas: Canvas, logoBitmap: Bitmap?) {
        val w = 595f
        val h = 842f
        canvas.drawColor(Color.WHITE)

        drawCloudBorder(canvas, w, h)
        val headerBottom = drawSheetHeader(
            canvas = canvas,
            logoBitmap = logoBitmap,
            subtitle = "Scheda Casuale da Stampare e Colorare • #${worksheet.seedNumber}",
            showStudentFields = true
        )

        val contentLeft = 52f
        val contentRight = w - 52f

        // Title & instructions box
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E1B4B")
            textSize = 16.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 11.5f
        }
        val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4F46E5")
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }

        val bannerTop = headerBottom + 10f
        val bannerBottom = bannerTop + 56f
        canvas.drawRoundRect(
            RectF(contentLeft, bannerTop, contentRight, bannerBottom),
            12f,
            12f,
            boxStroke
        )
        canvas.drawText(
            "${worksheet.title}  (${worksheet.difficulty.label} • ${worksheet.difficulty.gradeHint} Primaria)",
            contentLeft + 12f,
            bannerTop + 21f,
            titlePaint
        )
        drawWrappedText(
            canvas = canvas,
            text = worksheet.instructions,
            x = contentLeft + 12f,
            y = bannerTop + 39f,
            maxWidth = (contentRight - contentLeft) - 80f,
            paint = bodyPaint,
            lineHeight = 14f
        )

        // Colorable theme doodle on right side of banner
        drawThemeColoringDoodle(
            canvas = canvas,
            theme = worksheet.source.doodleTheme,
            cx = contentRight - 34f,
            cy = (bannerTop + bannerBottom) / 2f
        )

        // Exercises section
        var y = bannerBottom + 20f
        val footerTop = h - 108f
        val availableHeight = (footerTop - y).coerceAtLeast(320f)
        val count = worksheet.exercises.size.coerceAtLeast(1)
        val rowHeight = (availableHeight / count).coerceIn(48f, 76f)

        worksheet.exercises.forEach { ex ->
            if (y + rowHeight <= footerTop + 6f) {
                drawExerciseRow(
                    canvas = canvas,
                    exercise = ex,
                    left = contentLeft,
                    top = y,
                    right = contentRight,
                    height = rowHeight - 8f
                )
                y += rowHeight
            }
        }

        // Colorable reward stars footer
        drawColoringFooter(canvas, contentLeft, contentRight, footerTop, h - 46f)
    }

    private fun drawAnswerKeyPage(canvas: Canvas, logoBitmap: Bitmap?) {
        val w = 595f
        val h = 842f
        canvas.drawColor(Color.WHITE)

        drawCloudBorder(canvas, w, h)
        val headerBottom = drawSheetHeader(
            canvas = canvas,
            logoBitmap = logoBitmap,
            subtitle = "Foglio Soluzioni • ${worksheet.title} (#${worksheet.seedNumber})",
            showStudentFields = false
        )

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E1B4B")
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val itemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 12.5f
        }

        var y = headerBottom + 28f
        canvas.drawText("Soluzioni degli Esercizi (${worksheet.difficulty.label}):", 54f, y, titlePaint)
        y += 28f

        worksheet.exercises.forEach { ex ->
            val line = "${ex.number}.  ${ex.prompt}   →   ${ex.solution}"
            y = drawWrappedText(
                canvas = canvas,
                text = line,
                x = 58f,
                y = y,
                maxWidth = w - 116f,
                paint = itemPaint,
                lineHeight = 18f
            ) + 12f
        }
    }

    private fun drawCloudBorder(canvas: Canvas, width: Float, height: Float) {
        val left = 26f
        val top = 26f
        val right = width - 26f
        val bottom = height - 26f
        val bumpDepth = 11f

        val path = Path()
        val topBumps = 22
        val sideBumps = 30

        path.moveTo(left, top)
        val topStep = (right - left) / topBumps
        for (i in 0 until topBumps) {
            val x1 = left + i * topStep
            val x2 = x1 + topStep
            path.quadTo((x1 + x2) / 2f, top - bumpDepth, x2, top)
        }

        val sideStep = (bottom - top) / sideBumps
        for (i in 0 until sideBumps) {
            val y1 = top + i * sideStep
            val y2 = y1 + sideStep
            path.quadTo(right + bumpDepth, (y1 + y2) / 2f, right, y2)
        }

        for (i in 0 until topBumps) {
            val x1 = right - i * topStep
            val x2 = x1 - topStep
            path.quadTo((x1 + x2) / 2f, bottom + bumpDepth, x2, bottom)
        }

        for (i in 0 until sideBumps) {
            val y1 = bottom - i * sideStep
            val y2 = y1 - sideStep
            path.quadTo(left - bumpDepth, (y1 + y2) / 2f, left, y2)
        }
        path.close()

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFF")
            style = Paint.Style.FILL
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#312E81")
            style = Paint.Style.STROKE
            strokeWidth = 2.4f
        }
        val innerLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            style = Paint.Style.STROKE
            strokeWidth = 1.0f
        }

        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)
        canvas.drawRoundRect(
            RectF(left + 12f, top + 12f, right - 12f, bottom - 12f),
            14f,
            14f,
            innerLinePaint
        )
    }

    private fun drawSheetHeader(
        canvas: Canvas,
        logoBitmap: Bitmap?,
        subtitle: String,
        showStudentFields: Boolean
    ): Float {
        val left = 52f
        val top = 50f
        val logoSize = 48f

        if (logoBitmap != null) {
            val saveCount = canvas.save()
            val clipPath = Path().apply {
                addRoundRect(RectF(left, top, left + logoSize, top + logoSize), 12f, 12f, Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
            canvas.drawBitmap(
                logoBitmap,
                null,
                RectF(left, top, left + logoSize, top + logoSize),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            )
            canvas.restoreToCount(saveCount)
        }

        val logoBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#312E81")
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        canvas.drawRoundRect(RectF(left, top, left + logoSize, top + logoSize), 12f, 12f, logoBorder)

        val appPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#312E81")
            textSize = 19f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 11f
        }

        canvas.drawText("MateMagica", left + logoSize + 12f, top + 20f, appPaint)
        canvas.drawText(subtitle, left + logoSize + 12f, top + 37f, subPaint)

        // Small decorative cloud on top right to color
        drawOutlineCloud(canvas, 515f, top + 24f, 18f)

        var bottom = top + logoSize + 10f
        if (showStudentFields) {
            val fieldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E293B")
                textSize = 11.5f
            }
            val displayStudent = if (!studentName.isNullOrBlank()) studentName else "____________________"
            canvas.drawText(
                "Nome: $displayStudent      Classe: ____ Primaria      Data: ____/____/______",
                left,
                bottom + 14f,
                fieldPaint
            )
            bottom += 22f
        }
        return bottom
    }

    private fun drawExerciseRow(
        canvas: Canvas,
        exercise: WorksheetExercise,
        left: Float,
        top: Float,
        right: Float,
        height: Float
    ) {
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1.3f
        }
        val numBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val numStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#312E81")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val numTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#312E81")
            textSize = 12f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val promptPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 12.5f
        }
        val answerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val rect = RectF(left, top, right, top + height)
        canvas.drawRoundRect(rect, 10f, 10f, cardPaint)
        canvas.drawRoundRect(rect, 10f, 10f, borderPaint)

        // Number circle (left)
        val cx = left + 20f
        val cy = top + height / 2f
        canvas.drawCircle(cx, cy, 11f, numBgPaint)
        canvas.drawCircle(cx, cy, 11f, numStrokePaint)
        canvas.drawText("${exercise.number}", cx, cy + 4f, numTextPaint)

        val hasFigure = exercise.figure.type != WorksheetFigureType.NONE
        val textMaxWidth = if (hasFigure) (right - left) - 180f else (right - left) - 115f
        drawWrappedText(
            canvas = canvas,
            text = exercise.prompt,
            x = left + 40f,
            y = top + 20f,
            maxWidth = textMaxWidth,
            paint = promptPaint,
            lineHeight = 15f
        )

        if (hasFigure) {
            drawColorableFigure(
                canvas = canvas,
                figure = exercise.figure,
                centerX = right - 102f,
                centerY = cy
            )
        }

        if (exercise.answerSpaceHint.isNotBlank()) {
            answerPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(exercise.answerSpaceHint, right - 12f, cy + 5f, answerPaint)
        }
    }

    private fun drawColorableFigure(
        canvas: Canvas,
        figure: WorksheetFigure,
        centerX: Float,
        centerY: Float
    ) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.FILL
        }

        when (figure.type) {
            WorksheetFigureType.FRACTION_BAR -> {
                val barW = 86f
                val barH = 18f
                val startX = centerX - barW / 2f
                val startY = centerY - barH / 2f
                val parts = figure.denominator.coerceIn(2, 10)
                val partW = barW / parts
                for (i in 0 until parts) {
                    val cell = RectF(startX + i * partW, startY, startX + (i + 1) * partW, startY + barH)
                    if (i < figure.numerator) {
                        canvas.drawRect(cell, fill)
                    }
                    canvas.drawRect(cell, stroke)
                }
            }
            WorksheetFigureType.SQUARE -> {
                val s = 28f
                canvas.drawRect(centerX - s / 2f, centerY - s / 2f, centerX + s / 2f, centerY + s / 2f, stroke)
            }
            WorksheetFigureType.RECTANGLE -> {
                val rw = 42f
                val rh = 24f
                canvas.drawRect(centerX - rw / 2f, centerY - rh / 2f, centerX + rw / 2f, centerY + rh / 2f, stroke)
            }
            WorksheetFigureType.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(centerX, centerY - 14f)
                    lineTo(centerX + 18f, centerY + 14f)
                    lineTo(centerX - 18f, centerY + 14f)
                    close()
                }
                canvas.drawPath(path, stroke)
            }
            WorksheetFigureType.RIGHT_ANGLE -> {
                canvas.drawLine(centerX - 14f, centerY - 14f, centerX - 14f, centerY + 14f, stroke)
                canvas.drawLine(centerX - 14f, centerY + 14f, centerX + 18f, centerY + 14f, stroke)
                canvas.drawRect(centerX - 14f, centerY + 4f, centerX - 4f, centerY + 14f, stroke)
            }
            WorksheetFigureType.NONE -> Unit
        }
    }

    private fun drawColoringFooter(
        canvas: Canvas,
        left: Float,
        right: Float,
        top: Float,
        bottom: Float
    ) {
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4F46E5")
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E1B4B")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 10.5f
        }

        canvas.drawRoundRect(RectF(left, top, right, bottom), 12f, 12f, borderPaint)
        canvas.drawText("Angolo Colora & Premi:", left + 14f, top + 18f, titlePaint)
        canvas.drawText(worksheet.coloringPrompt, left + 14f, top + 34f, bodyPaint)

        // 5 colorable outline stars
        val starY = top + 46f
        for (i in 0 until 5) {
            drawOutlineStar(canvas, left + 26f + i * 34f, starY, 11f)
        }
        // Plus a colorable cloud on the right
        drawOutlineCloud(canvas, right - 44f, top + 33f, 20f)
    }

    private fun drawThemeColoringDoodle(
        canvas: Canvas,
        theme: WorksheetDoodleTheme,
        cx: Float,
        cy: Float
    ) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        when (theme) {
            WorksheetDoodleTheme.STARS -> drawOutlineStar(canvas, cx, cy, 17f)
            WorksheetDoodleTheme.CLOUDS -> drawOutlineCloud(canvas, cx, cy, 17f)
            WorksheetDoodleTheme.PIZZA -> {
                canvas.drawCircle(cx, cy, 16f, stroke)
                canvas.drawLine(cx - 16f, cy, cx + 16f, cy, stroke)
                canvas.drawLine(cx, cy - 16f, cx, cy + 16f, stroke)
            }
            WorksheetDoodleTheme.SHAPES -> {
                canvas.drawRect(cx - 15f, cy - 12f, cx + 2f, cy + 5f, stroke)
                val tri = Path().apply {
                    moveTo(cx + 8f, cy - 14f)
                    lineTo(cx + 19f, cy + 12f)
                    lineTo(cx - 3f, cy + 12f)
                    close()
                }
                canvas.drawPath(tri, stroke)
            }
            WorksheetDoodleTheme.COINS -> {
                canvas.drawCircle(cx - 6f, cy, 12f, stroke)
                canvas.drawCircle(cx + 8f, cy + 2f, 10f, stroke)
            }
        }
    }

    private fun drawOutlineStar(canvas: Canvas, cx: Float, cy: Float, outerR: Float) {
        val innerR = outerR * 0.45f
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = Math.toRadians((i * 36 - 90).toDouble())
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        canvas.drawPath(path, stroke)
    }

    private fun drawOutlineCloud(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val path = Path().apply {
            addCircle(cx - radius * 0.45f, cy + radius * 0.1f, radius * 0.45f, Path.Direction.CW)
            addCircle(cx + radius * 0.45f, cy + radius * 0.1f, radius * 0.45f, Path.Direction.CW)
            addCircle(cx, cy - radius * 0.15f, radius * 0.58f, Path.Direction.CW)
            addRect(
                cx - radius * 0.5f,
                cy + radius * 0.05f,
                cx + radius * 0.5f,
                cy + radius * 0.55f,
                Path.Direction.CW
            )
        }
        canvas.drawPath(path, fill)
        // Outer outline around cloud silhouette
        canvas.drawArc(
            RectF(cx - radius * 0.9f, cy - radius * 0.35f, cx, cy + radius * 0.55f),
            120f,
            150f,
            false,
            stroke
        )
        canvas.drawArc(
            RectF(cx - radius * 0.58f, cy - radius * 0.73f, cx + radius * 0.58f, cy + radius * 0.43f),
            195f,
            150f,
            false,
            stroke
        )
        canvas.drawArc(
            RectF(cx, cy - radius * 0.35f, cx + radius * 0.9f, cy + radius * 0.55f),
            -90f,
            150f,
            false,
            stroke
        )
        canvas.drawLine(cx - radius * 0.68f, cy + radius * 0.52f, cx + radius * 0.68f, cy + radius * 0.52f, stroke)
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        val words = text.split(" ")
        var line = ""
        var currentY = y
        for (word in words) {
            val testLine = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(testLine) > maxWidth && line.isNotEmpty()) {
                canvas.drawText(line, x, currentY, paint)
                line = word
                currentY += lineHeight
            } else {
                line = testLine
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line, x, currentY, paint)
        }
        return currentY
    }
}
