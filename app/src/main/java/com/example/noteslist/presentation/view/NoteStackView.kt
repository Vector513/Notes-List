package com.example.noteslist.presentation.view

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.animation.Interpolator
import android.view.animation.PathInterpolator
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.withStyledAttributes
import androidx.core.view.doOnLayout
import androidx.core.view.isGone
import com.example.noteslist.R
import com.example.noteslist.domain.Note

class NoteStackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr), DpProvider {

    private var stackSpacing: Float = DEFAULT_STACK_SPACING_DP.dp
    private var stackMaxVisible: Int = DEFAULT_STACK_MAX_VISIBLE

    private var skipAnimation = false

    var isExpanded: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                when {
                    skipAnimation -> { updateChildVisibility(); requestLayout() }
                    value -> startExpandAnimation()
                    else -> { cancelExpandAnimation(); updateChildVisibility(); requestLayout() }
                }
            }
        }

    fun updateStackConfig(spacingDp: Float, maxVisible: Int) {
        stackSpacing = spacingDp.dp
        stackMaxVisible = maxVisible
        cancelExpandAnimation()
        updateChildVisibility()
        requestLayout()
    }

    fun restoreExpanded(expanded: Boolean) {
        skipAnimation = true
        isExpanded = expanded
        skipAnimation = false
    }

    var onExpandChangeListener: ((Boolean) -> Unit)? = null

    private val collapseButton: TextView

    private val noteCount: Int
        get() = childCount - 1

    private val expandInterpolator: Interpolator = PathInterpolator(0.4f, 0.1f, 0.2f, 1.0f)

    init {
        context.withStyledAttributes(attrs, R.styleable.NoteStackView, defStyleAttr, 0) {
            stackSpacing = getDimension(R.styleable.NoteStackView_stackSpacing, stackSpacing)
            stackMaxVisible = getInteger(R.styleable.NoteStackView_stackMaxVisible, stackMaxVisible)
        }
        setOnClickListener {
            if (!isExpanded && noteCount > 1) {
                onExpandChangeListener?.invoke(true)
            }
        }
        collapseButton = createCollapseButton()
        addView(collapseButton)
    }

    fun setNotes(
        notes: List<Note>,
        onNoteClickListener: ((Note) -> Unit)? = null,
        onNoteLongClickListener: ((Note) -> Unit)? = null
    ) {
        cancelExpandAnimation()

        while (noteCount > notes.size) {
            removeViewAt(noteCount - 1)
        }

        for ((index, note) in notes.withIndex()) {
            val noteView = if (index < noteCount) {
                getChildAt(index) as NoteView
            } else {
                NoteView(context).apply {
                    layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
                }.also { addView(it, index) }
            }
            noteView.note = note
            noteView.onNoteClickListener = onNoteClickListener
            noteView.onNoteLongClickListener = onNoteLongClickListener
        }

        updateChildVisibility()
        requestLayout()
    }

    private fun startExpandAnimation() {
        val n = noteCount
        if (n == 0) return

        for (i in 0 until n) {
            getChildAt(i).visibility = VISIBLE
        }
        collapseButton.visibility = VISIBLE
        collapseButton.alpha = 0f
        collapseButton.scaleX = ANIM_COLLAPSE_BUTTON_SCALE_FROM
        collapseButton.scaleY = ANIM_COLLAPSE_BUTTON_SCALE_FROM

        requestLayout()

        doOnLayout {
            val cardDuration = minOf(ANIM_MAX_DURATION, ANIM_BASE_DURATION + n * ANIM_STEP_DURATION)
            val visibleCount = minOf(stackMaxVisible, n)
            val expandedWidth = (measuredWidth - paddingLeft - paddingRight).toFloat()
            val collapsedWidth = expandedWidth - (visibleCount - 1) * stackSpacing
            val initialScaleX = if (expandedWidth > 0) collapsedWidth / expandedWidth else 1f
            val frontCardBottom = paddingTop +
                    ((visibleCount - 1) * stackSpacing).toInt() +
                    getChildAt(visibleCount - 1).measuredHeight

            for (i in 0 until n) {
                val child = getChildAt(i)
                val initialTop = if (i < visibleCount) {
                    paddingTop + (i * stackSpacing).toInt()
                } else {
                    frontCardBottom
                }
                child.pivotX = 0f
                child.scaleX = initialScaleX
                child.translationY = (initialTop - child.top).toFloat()
                child.translationX = if (i < visibleCount) {
                    (i * stackSpacing)
                } else {
                    (visibleCount - 1) * stackSpacing
                }
            }

            for (i in 0 until n) {
                getChildAt(i).animate()
                    .translationY(0f)
                    .translationX(0f)
                    .scaleX(1f)
                    .setStartDelay(i * ANIM_STAGGER_DELAY)
                    .setDuration(cardDuration)
                    .setInterpolator(expandInterpolator)
                    .start()
            }

            val buttonDelay = (n - 1) * ANIM_STAGGER_DELAY + cardDuration + ANIM_COLLAPSE_BUTTON_DELAY
            collapseButton.animate()
                .alpha(1f).scaleX(1f).scaleY(1f)
                .setStartDelay(buttonDelay)
                .setDuration(ANIM_COLLAPSE_BUTTON_DURATION)
                .setInterpolator(expandInterpolator)
                .start()
        }
    }

    private fun cancelExpandAnimation() {
        for (i in 0 until noteCount) {
            val child = getChildAt(i)
            child.animate().cancel()
            child.translationY = 0f
            child.translationX = 0f
            child.scaleX = 1f
            child.pivotX = child.width / 2f
        }
        collapseButton.animate().cancel()
        collapseButton.alpha = 1f
        collapseButton.scaleX = 1f
        collapseButton.scaleY = 1f
    }

    private fun createCollapseButton(): TextView {
        val bg = GradientDrawable().apply {
            setColor(ContextCompat.getColor(context, R.color.collapse_button_bg))
            cornerRadius = COLLAPSE_BUTTON_CORNER_RADIUS_DP.dp
        }

        val ripple = RippleDrawable(
            ColorStateList.valueOf(
                ContextCompat.getColor(context, R.color.collapse_button_ripple)
            ),
            bg,
            null
        )

        return TextView(context).apply {
            text = context.getString(R.string.collapse)
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, COLLAPSE_BUTTON_TEXT_SIZE_SP)
            setTextColor(ContextCompat.getColor(context, R.color.collapse_button_text))
            background = ripple
            setPadding(
                COLLAPSE_BUTTON_H_PADDING_DP.dp.toInt(),
                COLLAPSE_BUTTON_V_PADDING_DP.dp.toInt(),
                COLLAPSE_BUTTON_H_PADDING_DP.dp.toInt(),
                COLLAPSE_BUTTON_V_PADDING_DP.dp.toInt()
            )
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

            setOnClickListener {
                onExpandChangeListener?.invoke(false)
            }
        }
    }

    private fun updateChildVisibility() {
        if (noteCount == 1) {
            getChildAt(0).visibility = VISIBLE
            collapseButton.visibility = GONE
            return
        }

        if (isExpanded) {
            for (i in 0 until noteCount) {
                getChildAt(i).visibility = VISIBLE
            }
            collapseButton.visibility = VISIBLE
        } else {
            for (i in 0 until noteCount) {
                getChildAt(i).visibility = if (i < stackMaxVisible) VISIBLE else GONE
            }
            collapseButton.visibility = GONE
        }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        return !isExpanded && noteCount > 1
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val availableWidth = widthSize - paddingLeft - paddingRight
        val childHeightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)

        val totalHeight: Int
        if (isExpanded) {
            val childWidthSpec = MeasureSpec.makeMeasureSpec(availableWidth, MeasureSpec.EXACTLY)
            var h = 0
            for (i in 0 until childCount) {
                val child = getChildAt(i)
                if (child.isGone) continue
                child.measure(childWidthSpec, childHeightSpec)
                h += child.measuredHeight
            }
            totalHeight = h
        } else {
            val visibleCount = minOf(stackMaxVisible, noteCount)
            if (visibleCount == 0) {
                totalHeight = 0
            } else {
                val noteWidth = availableWidth - (stackSpacing * (visibleCount - 1)).toInt()
                val childWidthSpec = MeasureSpec.makeMeasureSpec(noteWidth, MeasureSpec.EXACTLY)
                for (i in 0 until visibleCount) {
                    getChildAt(i).measure(childWidthSpec, childHeightSpec)
                }
                val frontHeight = getChildAt(visibleCount - 1).measuredHeight
                totalHeight = frontHeight + (stackSpacing * (visibleCount - 1)).toInt()
            }
        }

        setMeasuredDimension(
            widthSize,
            resolveSize(totalHeight + paddingTop + paddingBottom, heightMeasureSpec)
        )
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        if (isExpanded) {
            val left = paddingLeft
            val right = measuredWidth - paddingRight
            var currentTop = paddingTop
            for (i in 0 until noteCount) {
                val child = getChildAt(i)
                if (child.isGone) continue
                child.layout(left, currentTop, right, currentTop + child.measuredHeight)
                currentTop += child.measuredHeight
            }
            collapseButton.layout(left, currentTop, right, currentTop + collapseButton.measuredHeight)
        } else {
            val left = paddingLeft
            val visibleCount = minOf(stackMaxVisible, noteCount)
            for (i in 0 until visibleCount) {
                val child = getChildAt(i)
                val offset = (i * stackSpacing).toInt()
                val top = paddingTop + offset
                val childLeft = left + offset
                child.layout(childLeft, top, childLeft + child.measuredWidth, top + child.measuredHeight)
            }
        }
    }

    private companion object {
        const val DEFAULT_STACK_SPACING_DP = 20f
        const val DEFAULT_STACK_MAX_VISIBLE = 3

        const val ANIM_SLOWDOWN = 1L
        const val ANIM_BASE_DURATION = 200L * ANIM_SLOWDOWN
        const val ANIM_STEP_DURATION = 40L * ANIM_SLOWDOWN
        const val ANIM_MAX_DURATION = 800L * ANIM_SLOWDOWN
        const val ANIM_STAGGER_DELAY = 20L * ANIM_SLOWDOWN
        const val ANIM_COLLAPSE_BUTTON_DELAY = 100L * ANIM_SLOWDOWN
        const val ANIM_COLLAPSE_BUTTON_DURATION = 200L * ANIM_SLOWDOWN
        const val ANIM_COLLAPSE_BUTTON_SCALE_FROM = 0.7f

        const val COLLAPSE_BUTTON_CORNER_RADIUS_DP = 12f
        const val COLLAPSE_BUTTON_H_PADDING_DP = 16f
        const val COLLAPSE_BUTTON_V_PADDING_DP = 14f
        const val COLLAPSE_BUTTON_TEXT_SIZE_SP = 16f
    }
}
