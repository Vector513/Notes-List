package com.example.noteslist

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.withTranslation
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.core.content.withStyledAttributes

class NoteView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0
) : View(context, attrs, defStyleAttr, defStyleRes) {

    var note: Note? = null
        set(value) {
            if (field == value) return
            field = value
            applyStyle()
            requestLayout()
            invalidate()
        }

    private var bgColor: Int = 0
    private var txtColor: Int = 0
    private var cornerRadius: Float = 0f
    private var elevationSize: Float = 0f

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val starPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val titleRowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val badgeCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val badgeCheckPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)

    private val rectF = RectF()
    private val titleRowPath = Path()
    private val fadePaint = Paint()
    private val titleRowRadii = FloatArray(8)
    private var fadeWidth: Int = 0
    private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale("ru"))

    private val horizontalPadding = 16.dp
    private val verticalPadding = 16.dp
    private val titleRowVerticalPadding = 14.dp
    private val starRightMargin = 6.dp
    private val lineSpacing = 10.dp
    private val metaTopMargin = 12.dp
    private val badgeRadius = 10.dp
    private val badgeMargin = 8.dp

    private val Int.dp: Float
        get() = this * context.resources.displayMetrics.density

    init {
        context.withStyledAttributes(attrs, R.styleable.NoteView, defStyleAttr, defStyleRes) {
            bgColor = getColor(
                R.styleable.NoteView_noteBackgroundColor,
                ContextCompat.getColor(context, R.color.note_bg_unread)
            )
            txtColor = getColor(
                R.styleable.NoteView_noteTextColor,
                ContextCompat.getColor(context, R.color.note_text_default)
            )
            cornerRadius = getDimension(R.styleable.NoteView_noteCornerRadius, 12.dp)
            elevationSize = getDimension(R.styleable.NoteView_noteElevation, 4.dp)
        }

        setupPaints()

        if (isInEditMode) {
            note = Note(
                title = "Preview заметка",
                text = "Это превью текста заметки в несколько строк. Попытайтесь прочесть вслух",
                isRead = false,
                createdTime = OffsetDateTime.now(),
                isImportant = false
            )
        }

        setOnClickListener {
            note?.let { n ->
                n.isRead = !n.isRead
                applyStyle()
                invalidate()
            }
        }

        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    private fun setupPaints() {
        backgroundPaint.apply {
            color = bgColor
            style = Paint.Style.FILL
            setShadowLayer(elevationSize, 0f, elevationSize / 2, Color.argb(60, 0, 0, 0))
        }

        titlePaint.apply {
            color = txtColor
            textSize = 18.dp
            isFakeBoldText = true
        }

        textPaint.apply {
            color = txtColor
            textSize = 14.dp
        }

        metaPaint.apply {
            color = metaColor(txtColor)
            textSize = 12.dp
        }

        starPaint.apply {
            color = ContextCompat.getColor(context, R.color.note_important_star)
            textSize = 20.dp
            isFakeBoldText = true
        }

        titleRowPaint.apply {
            color = ContextCompat.getColor(context, R.color.note_title_row_bg)
            style = Paint.Style.FILL
        }

        badgeCirclePaint.apply {
            color = COLOR_BADGE
            style = Paint.Style.FILL
        }

        badgeCheckPaint.apply {
            color = Color.WHITE
            textSize = 12.dp
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
    }

    private fun applyStyle() {
        val isRead = note?.isRead ?: false
        val styleRes = if (isRead) R.style.NoteStyle_Read else R.style.NoteStyle_NotRead

        context.withStyledAttributes(styleRes, R.styleable.NoteView) {
            bgColor = getColor(
                R.styleable.NoteView_noteBackgroundColor,
                ContextCompat.getColor(context, R.color.note_bg_unread)
            )
            txtColor = getColor(
                R.styleable.NoteView_noteTextColor,
                ContextCompat.getColor(context, R.color.note_text_default)
            )
        }

        backgroundPaint.color = bgColor
        textPaint.color = txtColor
        metaPaint.color = metaColor(txtColor)

        titleRowPaint.color = ContextCompat.getColor(
            context,
            if (isRead) R.color.note_title_row_bg_read else R.color.note_title_row_bg
        )
        titlePaint.color = txtColor
        updateFadeShader()
    }

    private fun updateFadeShader() {
        if (fadeWidth <= 0) return
        val fadeStart = fadeWidth * 0.7f
        fadePaint.shader = LinearGradient(
            fadeStart, 0f, fadeWidth.toFloat(), 0f,
            Color.TRANSPARENT, bgColor, Shader.TileMode.CLAMP
        )
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val shadowExtra = elevationSize * 1.5f
        val left = paddingLeft.toFloat() + shadowExtra / 2
        val right = w - paddingRight.toFloat() - shadowExtra / 2
        fadeWidth = (right - left - horizontalPadding * 2).toInt()
        updateFadeShader()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val availableWidth = widthSize - paddingLeft - paddingRight - horizontalPadding * 2

        val titleHeight = titlePaint.fontMetrics.let { it.descent - it.ascent }
        val titleRowHeight = titleRowVerticalPadding * 2 + titleHeight

        val bodyHeight = if (note?.text.isNullOrEmpty()) {
            0f
        } else {
            buildStaticLayout(note?.text.orEmpty(), textPaint, availableWidth.toInt())
                .height.toFloat()
        }

        val metaHeight = metaPaint.fontMetrics.let { it.descent - it.ascent }
        val shadowExtra = elevationSize * 1.5f

        val totalHeight = titleRowHeight + lineSpacing +
                bodyHeight + metaTopMargin + metaHeight + verticalPadding + shadowExtra

        setMeasuredDimension(
            widthSize,
            resolveSize(totalHeight.toInt() + paddingTop + paddingBottom, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val n = note ?: return

        val shadowExtra = elevationSize * 1.5f
        val left = paddingLeft.toFloat() + shadowExtra / 2
        val top = paddingTop.toFloat()
        val right = width - paddingRight.toFloat() - shadowExtra / 2
        val bottom = height - paddingBottom.toFloat() - shadowExtra

        rectF.set(left, top, right, bottom)
        canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, backgroundPaint)

        val contentLeft = left + horizontalPadding
        val contentRight = right - horizontalPadding

        val titleHeight = titlePaint.fontMetrics.let { it.descent - it.ascent }
        val titleRowHeight = titleRowVerticalPadding * 2 + titleHeight
        val cr = cornerRadius
        titleRowPath.reset()
        rectF.set(left, top, right, top + titleRowHeight)
        titleRowRadii[0] = cr; titleRowRadii[1] = cr
        titleRowRadii[2] = cr; titleRowRadii[3] = cr
        titleRowPath.addRoundRect(rectF, titleRowRadii, Path.Direction.CW)
        canvas.drawPath(titleRowPath, titleRowPaint)

        var currentY = top + titleRowVerticalPadding

        val textStartX: Float
        if (n.isImportant) {
            val starWidth = starPaint.measureText("★")
            canvas.drawText("★", contentLeft, currentY - titlePaint.fontMetrics.ascent, starPaint)
            textStartX = contentLeft + starWidth + starRightMargin
        } else {
            textStartX = contentLeft
        }

        val ellipsizedTitle = TextUtils.ellipsize(
            n.title, titlePaint, contentRight - textStartX, TextUtils.TruncateAt.END
        )
        canvas.drawText(
            ellipsizedTitle, 0, ellipsizedTitle.length,
            textStartX, currentY - titlePaint.fontMetrics.ascent, titlePaint
        )
        currentY += titleHeight + titleRowVerticalPadding + lineSpacing

        if (n.text.isNotEmpty()) {
            val textWidth = (contentRight - contentLeft).toInt()
            val layout = buildStaticLayout(n.text, textPaint, textWidth)

            canvas.withTranslation(contentLeft, currentY) {
                layout.draw(this)

                val isTruncated = layout.lineCount >= 2 &&
                        layout.getEllipsisCount(layout.lineCount - 1) > 0
                if (isTruncated) {
                    val lastLineTop = layout.getLineTop(layout.lineCount - 1).toFloat()
                    drawRect(
                        textWidth * 0.7f,
                        lastLineTop,
                        textWidth.toFloat(),
                        layout.height.toFloat(),
                        fadePaint
                    )
                }

            }
            currentY += layout.height + metaTopMargin
        } else {
            currentY += metaTopMargin
        }

        val formattedDate = n.createdTime.format(dateFormatter)
        canvas.drawText(formattedDate, contentLeft, currentY - metaPaint.fontMetrics.ascent, metaPaint)

        if (n.isRead) {
            val cx = right - badgeMargin - badgeRadius
            val cy = bottom - badgeMargin - badgeRadius
            canvas.drawCircle(cx, cy, badgeRadius, badgeCirclePaint)
            val checkY = cy - (badgeCheckPaint.fontMetrics.ascent + badgeCheckPaint.fontMetrics.descent) / 2
            canvas.drawText("✓", cx, checkY, badgeCheckPaint)
        }
    }

    private fun buildStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(0))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(MAX_TEXT_LINES)
            .setEllipsize(TextUtils.TruncateAt.END)
            .setIncludePad(false)
            .build()
    }

    private fun metaColor(color: Int): Int {
        return Color.argb(META_ALPHA, Color.red(color), Color.green(color), Color.blue(color))
    }

    companion object {
        private const val COLOR_BADGE = 0xFF4CAF50.toInt()
        private const val MAX_TEXT_LINES = 2
        private const val META_ALPHA = 150
    }
}
