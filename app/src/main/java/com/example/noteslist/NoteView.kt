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
import androidx.core.content.withStyledAttributes
import androidx.core.graphics.withTranslation
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class NoteView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0
) : View(context, attrs, defStyleAttr, defStyleRes) {

    var note: Note? = null
        set(value) {
            field = value
            onNoteChanged()
        }

    private var bgColor: Int = 0
    private var txtColor: Int = 0
    private var titleRowColor: Int = 0
    private var cornerRadius: Float = 0f
    private var elevationSize: Float = 0f
    private var shadowExtra: Float = 0f

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val titleRowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val badgeCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val badgeCheckPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fadePaint = Paint()

    private val rectF = RectF()
    private val titleRowPath = Path()
    private val titleRowRadii = floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
    private val starPath = Path()
    private val checkPath = Path()

    private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale("ru"))

    private var cachedFormattedDate: String = ""
    private var cachedBodyLayout: StaticLayout? = null
    private var lastLayoutWidth: Int = -1
    private var fadeWidth: Int = 0
    private var pathsDirty: Boolean = true

    private val horizontalPadding = 16.dp
    private val verticalPadding = 16.dp
    private val titleRowVerticalPadding = 14.dp
    private val starSize = 18.dp
    private val starVerticalOffset = 2.dp
    private val starRightMargin = 6.dp
    private val lineSpacing = 10.dp
    private val metaTopMargin = 12.dp
    private val badgeRadius = 10.dp
    private val badgeMargin = 8.dp
    private val checkStrokeWidth = 2.dp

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
            titleRowColor = getColor(
                R.styleable.NoteView_noteTitleRowColor,
                ContextCompat.getColor(context, R.color.note_title_row_bg)
            )
            cornerRadius = getDimension(R.styleable.NoteView_noteCornerRadius, 12.dp)
            elevationSize = getDimension(R.styleable.NoteView_noteElevation, 4.dp)
        }
        shadowExtra = elevationSize * 1.5f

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
                pathsDirty = true
                applyStyle()
                invalidate()
            }
        }

        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    private fun onNoteChanged() {
        cachedFormattedDate = note?.createdTime?.format(dateFormatter).orEmpty()
        cachedBodyLayout = null
        pathsDirty = true
        applyStyle()
        requestLayout()
        invalidate()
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
            style = Paint.Style.FILL
        }

        titleRowPaint.apply {
            color = titleRowColor
            style = Paint.Style.FILL
        }

        badgeCirclePaint.apply {
            color = ContextCompat.getColor(context, R.color.note_badge)
            style = Paint.Style.FILL
        }

        badgeCheckPaint.apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = checkStrokeWidth
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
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
            titleRowColor = getColor(
                R.styleable.NoteView_noteTitleRowColor,
                ContextCompat.getColor(context, R.color.note_title_row_bg)
            )
        }

        backgroundPaint.color = bgColor
        textPaint.color = txtColor
        metaPaint.color = metaColor(txtColor)
        titleRowPaint.color = titleRowColor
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
        val left = paddingLeft.toFloat() + shadowExtra / 2
        val right = w - paddingRight.toFloat() - shadowExtra / 2
        fadeWidth = (right - left - horizontalPadding * 2).toInt()
        pathsDirty = true
        updateFadeShader()
    }

    private fun getOrCreateBodyLayout(width: Int): StaticLayout? {
        val text = note?.text
        if (text.isNullOrEmpty()) return null
        if (cachedBodyLayout != null && lastLayoutWidth == width) return cachedBodyLayout
        cachedBodyLayout = buildStaticLayout(text, textPaint, width)
        lastLayoutWidth = width
        return cachedBodyLayout
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val availableWidth = (widthSize - paddingLeft - paddingRight - horizontalPadding * 2).toInt()

        val titleHeight = titlePaint.fontMetrics.let { it.descent - it.ascent }
        val titleRowHeight = titleRowVerticalPadding * 2 + titleHeight

        val bodyHeight = getOrCreateBodyLayout(availableWidth)?.height?.toFloat() ?: 0f

        val metaHeight = metaPaint.fontMetrics.let { it.descent - it.ascent }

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
        titleRowRadii[4] = 0f; titleRowRadii[5] = 0f
        titleRowRadii[6] = 0f; titleRowRadii[7] = 0f
        titleRowPath.addRoundRect(rectF, titleRowRadii, Path.Direction.CW)
        canvas.drawPath(titleRowPath, titleRowPaint)

        var currentY = top + titleRowVerticalPadding

        val baseline = currentY - titlePaint.fontMetrics.ascent
        val textCenterY = baseline + (titlePaint.fontMetrics.ascent + titlePaint.fontMetrics.descent) / 2

        val textStartX: Float = if (n.isImportant) {
            if (pathsDirty) {
                val starCx = contentLeft + starSize / 2
                buildStarPath(starCx, textCenterY - starVerticalOffset, starSize / 2, starSize / 4)
            }
            canvas.drawPath(starPath, starPaint)
            contentLeft + starSize + starRightMargin
        } else {
            contentLeft
        }

        val ellipsizedTitle = TextUtils.ellipsize(
            n.title, titlePaint, contentRight - textStartX, TextUtils.TruncateAt.END
        )
        canvas.drawText(
            ellipsizedTitle, 0, ellipsizedTitle.length,
            textStartX, currentY - titlePaint.fontMetrics.ascent, titlePaint
        )
        currentY += titleHeight + titleRowVerticalPadding + lineSpacing

        val textWidth = (contentRight - contentLeft).toInt()
        val layout = getOrCreateBodyLayout(textWidth)
        if (layout != null) {
            canvas.withTranslation(contentLeft, currentY) {
                layout.draw(this)

                val isTruncated = layout.lineCount >= MAX_TEXT_LINES &&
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

        canvas.drawText(cachedFormattedDate, contentLeft, currentY - metaPaint.fontMetrics.ascent, metaPaint)

        if (n.isRead) {
            val cx = right - badgeMargin - badgeRadius
            val cy = bottom - badgeMargin - badgeRadius
            canvas.drawCircle(cx, cy, badgeRadius, badgeCirclePaint)
            if (pathsDirty) {
                buildCheckPath(cx, cy, badgeRadius * 0.65f)
            }
            canvas.drawPath(checkPath, badgeCheckPaint)
        }

        pathsDirty = false
    }

    private fun buildStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float) {
        starPath.reset()
        val angleStep = PI / 5
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = angleStep * i - PI / 2
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
        }
        starPath.close()
    }

    private fun buildCheckPath(cx: Float, cy: Float, size: Float) {
        checkPath.reset()
        checkPath.moveTo(cx - size * 0.5f, cy - size * 0.1f)
        checkPath.lineTo(cx - size * 0.15f, cy + size * 0.4f)
        checkPath.lineTo(cx + size * 0.55f, cy - size * 0.45f)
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
        private const val MAX_TEXT_LINES = 2
        private const val META_ALPHA = 150
    }
}
