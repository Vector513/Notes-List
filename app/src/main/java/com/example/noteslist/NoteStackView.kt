package com.example.noteslist

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.withStyledAttributes
import androidx.core.view.isGone

class NoteStackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr), DpProvider {

    private var stackSpacing: Float = 20.dp
    private var stackMaxVisible: Int = 3

    var isExpanded: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                updateChildVisibility()
                requestLayout()
            }
        }

    var onExpandChangeListener: ((Boolean) -> Unit)? = null

    private var collapseButton: TextView? = null

    private val noteCount: Int
        get() = childCount - 1


    private val collapseCornerRadius = 12.dp
    private val collapseTextSize = 16f
    private val collapseHorizontalPadding = 16.dp.toInt()
    private val collapseVerticalPadding = 14.dp.toInt()

    init {
        isChildrenDrawingOrderEnabled = true
        context.withStyledAttributes(attrs, R.styleable.NoteStackView, defStyleAttr, 0) {
            stackSpacing = getDimension(R.styleable.NoteStackView_stackSpacing, stackSpacing)
            stackMaxVisible = getInteger(R.styleable.NoteStackView_stackMaxVisible, stackMaxVisible)
        }
        setOnClickListener {
            if (!isExpanded) {
                onExpandChangeListener?.invoke(true)
            }
        }
    }

    fun setNotes(
        notes: List<Note>,
        onNoteClickListener: ((Note) -> Note)? = null
    ) {
        removeAllViews()
        collapseButton = null

        val sorted = notes.sortedByDescending { it.createdTime }
        for (note in sorted) {
            val noteView = NoteView(context).apply {
                this.note = note
                this.onNoteClickListener = { clickedNote ->
                    onNoteClickListener?.invoke(clickedNote) ?: clickedNote
                }
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            }
            addView(noteView)
        }

        collapseButton = createCollapseButton()
        addView(collapseButton)

        updateChildVisibility()
        requestLayout()
    }

    private fun createCollapseButton(): TextView {
        val bg = GradientDrawable().apply {
            setColor(ContextCompat.getColor(context, R.color.collapse_button_bg))
            cornerRadius = collapseCornerRadius
        }
        return TextView(context).apply {
            text = context.getString(R.string.collapse)
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, collapseTextSize)
            setTextColor(ContextCompat.getColor(context, R.color.collapse_button_text))
            background = bg
            setPadding(collapseHorizontalPadding, collapseVerticalPadding, collapseHorizontalPadding, collapseVerticalPadding)
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            setOnClickListener {
                onExpandChangeListener?.invoke(false)
            }
        }
    }

    private fun updateChildVisibility() {
        if (isExpanded) {
            for (i in 0 until noteCount) {
                getChildAt(i).visibility = VISIBLE
            }
            collapseButton?.visibility = VISIBLE
            isClickable = false
        } else {
            for (i in 0 until noteCount) {
                getChildAt(i).visibility = if (i < stackMaxVisible) VISIBLE else GONE
            }
            collapseButton?.visibility = GONE
            isClickable = true
        }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        return !isExpanded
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
                for (i in visibleCount - 1 downTo 0) {
                    val stackIndex = visibleCount - 1 - i
                    val leftOffset = (stackIndex * stackSpacing).toInt()
                    val w = MeasureSpec.makeMeasureSpec(availableWidth - leftOffset, MeasureSpec.EXACTLY)
                    getChildAt(i).measure(w, childHeightSpec)
                }
                val topHeight = getChildAt(visibleCount - 1).measuredHeight
                totalHeight = topHeight + (stackSpacing * (visibleCount - 1)).toInt()
            }
        }

        setMeasuredDimension(
            widthSize,
            resolveSize(totalHeight + paddingTop + paddingBottom, heightMeasureSpec)
        )
    }

    override fun getChildDrawingOrder(childCount: Int, drawingPosition: Int): Int {
        if (isExpanded) return drawingPosition
        val visibleCount = minOf(stackMaxVisible, noteCount)
        return if (drawingPosition < visibleCount) {
            visibleCount - 1 - drawingPosition
        } else {
            drawingPosition
        }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        if (isExpanded) {
            val left = paddingLeft
            val right = measuredWidth - paddingRight
            var currentTop = paddingTop
            for (i in 0 until childCount) {
                val child = getChildAt(i)
                if (child.isGone) continue
                child.layout(left, currentTop, right, currentTop + child.measuredHeight)
                currentTop += child.measuredHeight
            }
        } else {
            val left = paddingLeft
            val visibleCount = minOf(stackMaxVisible, noteCount)
            for (i in visibleCount - 1 downTo 0) {
                val child = getChildAt(i)
                val stackIndex = visibleCount - 1 - i
                val offset = (stackIndex * stackSpacing).toInt()
                val top = paddingTop + offset
                val childLeft = left + offset
                child.layout(childLeft, top, childLeft + child.measuredWidth, top + child.measuredHeight)
            }
        }
    }
}
