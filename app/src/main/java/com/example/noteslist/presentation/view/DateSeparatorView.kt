package com.example.noteslist.presentation.view

import com.example.noteslist.R

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.text.TextPaint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class DateSeparatorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs), DpProvider {

    private val verticalPadding = 8.dp
    private val pillHorizontalPadding = 12.dp
    private val pillVerticalPadding = 4.dp

    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 14.dp
        color = ContextCompat.getColor(context, R.color.date_separator_text)
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }

    private val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.date_separator_bg)
    }

    private val pillRect = RectF()

    var text: String = ""
        set(value) {
            field = value
            invalidate()
        }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val textHeight = textPaint.fontMetrics.descent - textPaint.fontMetrics.ascent
        val total = (textHeight + pillVerticalPadding * 2 + verticalPadding * 2).toInt()
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), resolveSize(total, heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        if (text.isEmpty()) return
        val textWidth = textPaint.measureText(text)
        val pillWidth = textWidth + pillHorizontalPadding * 2
        val cx = width / 2f
        val pillTop = verticalPadding
        val pillBottom = height - verticalPadding
        val cornerRadius = (pillBottom - pillTop) / 2
        pillRect.set(cx - pillWidth / 2, pillTop, cx + pillWidth / 2, pillBottom)
        canvas.drawRoundRect(pillRect, cornerRadius, cornerRadius, pillPaint)
        val baseline = (pillTop + pillBottom) / 2 - (textPaint.ascent() + textPaint.descent()) / 2
        canvas.drawText(text, cx, baseline, textPaint)
    }
}
