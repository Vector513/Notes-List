package com.example.noteslist.presentation.view

import com.example.noteslist.R
import com.example.noteslist.domain.Note

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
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

    private val collapseButton: TextView

    private val noteCount: Int
        get() = childCount - 1

    init {
        isChildrenDrawingOrderEnabled = true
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

    private fun createCollapseButton(): TextView {
        val cornerRadius = 12.dp
        val hPadding = 16.dp.toInt()
        val vPadding = 14.dp.toInt()
        val bg = GradientDrawable().apply {
            setColor(ContextCompat.getColor(context, R.color.collapse_button_bg))
            this.cornerRadius = cornerRadius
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
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTextColor(ContextCompat.getColor(context, R.color.collapse_button_text))
            background = ripple
            setPadding(hPadding, vPadding, hPadding, vPadding)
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
                val frontHeight = getChildAt(0).measuredHeight
                totalHeight = frontHeight + (stackSpacing * (visibleCount - 1)).toInt()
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
