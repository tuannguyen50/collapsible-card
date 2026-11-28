/*
 * Copyright 2018 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// Tuan Thanh Nguyen implemented this code based on the solution in the repository on the
// GitHub. The link to this solution in the repository on the GitHub is
// https://github.com/google/iosched/blob/main/mobile/src/main/java/com/google/samples/apps/iosched/widget/CollapsibleCard.kt.

package tuanthanhnguyen.collapsiblecard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.os.Parcel
import android.os.Parcelable
import android.transition.Transition
import android.transition.TransitionInflater
import android.transition.TransitionManager
import android.util.AttributeSet
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.FrameLayout
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat

class CollapsibleCard @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    companion object {

        private const val DURATION_DEFAULT = 100
        private val TAG = CollapsibleCard::class.java.name
    }

    private var expanded = false
    private val root: View = LayoutInflater.from(context)
        .inflate(
            R.layout.view_collapsible_card,
            this,
            true
        )
    private val cardView: CardView
    private val buttonLayout: LinearLayoutCompat
    private val ivIcon: AppCompatImageView
    private val tvTitle: AppCompatTextView
    private val toggle: Transition
    private var duration = 0L

    init {
        val arr = context.obtainStyledAttributes(
            attrs,
            R.styleable.CollapsibleCard, 0, 0
        )
        val title = arr.getString(R.styleable.CollapsibleCard_title)
        val icon = arr.getDrawable(R.styleable.CollapsibleCard_icon)
        val textColor = arr.getColor(
            R.styleable.CollapsibleCard_text_color,
            ContextCompat.getColor(context, R.color.white)
        )
        val textSize = arr.getDimensionPixelSize(
            R.styleable.CollapsibleCard_text_size,
            resources.getDimensionPixelSize(
                R.dimen.text_size_collapsible_card_default
            )
        )
        duration = arr.getInteger(
            R.styleable.CollapsibleCard_duration,
            DURATION_DEFAULT
        ).toLong()
        var paddingTextIcon = arr.getDimensionPixelSize(
            R.styleable.CollapsibleCard_padding_text_icon,
            resources.getDimensionPixelSize(
                R.dimen.padding_text_icon_collapsible_card_default
            )
        )
        if (title.isNullOrEmpty() || icon == null) {
            paddingTextIcon = 0
        }
        val bgColor = arr.getColor(
            R.styleable.CollapsibleCard_bg_color,
            ContextCompat.getColor(context, R.color.bg_collapsible_card_default)
        )
        val collapsibleCardPadding = arr.getDimensionPixelSize(
            R.styleable.CollapsibleCard_padding,
            resources.getDimensionPixelSize(
                R.dimen.padding_collapsible_card_default
            )
        )
        val expanded = arr.getBoolean(
            R.styleable.CollapsibleCard_expanded,
            true
        )
        val typefacePath = arr.getString(
            R.styleable.CollapsibleCard_typeface
        )
        var typeface: Typeface? = null
        typefacePath?.let {
            if (it.isNotEmpty()) {
                try {
                    typeface = Typeface.createFromAsset(
                        context.assets,
                        typefacePath
                    )
                } catch (e: RuntimeException) {
                    Log.e(TAG, e.toString())
                }
            }
        }
        arr.recycle()

        ivIcon = root.findViewById(R.id.icon)
        tvTitle = root.findViewById(R.id.app_compat_text_view_title)
        cardView = root.findViewById(R.id.card_view)
        buttonLayout = root.findViewById(R.id.button_layout)

        cardView.setCardBackgroundColor(bgColor)

        buttonLayout.setPadding(
            collapsibleCardPadding,
            collapsibleCardPadding,
            collapsibleCardPadding,
            collapsibleCardPadding
        )

        ivIcon.setImageDrawable(icon)

        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize.toFloat())
        tvTitle.text = title
        tvTitle.setTextColor(textColor)
        tvTitle.setPadding(paddingTextIcon, 0, 0, 0)
        typeface?.let {
            tvTitle.typeface = it
        }

        toggle = TransitionInflater.from(context)
            .inflateTransition(R.transition.collapsible_card_toggle)
        setExpanded(expanded)

        calculateRadius()
    }

    fun setDuration(duration: Long) {
        this.duration = duration
    }

    fun setTitle(title: String) {
        tvTitle.text = title
        calculateRadius()
    }

    fun setIconActionButton(drawable: Drawable) {
        ivIcon.setImageDrawable(drawable)
        calculateRadius()
    }

    fun setIconActionButton(resId: Int) {
        ivIcon.setImageResource(resId)
        calculateRadius()
    }

    fun setIconActionButton(bitmap: Bitmap) {
        ivIcon.setImageBitmap(bitmap)
        calculateRadius()
    }

    fun setTextColor(color: Int) {
        tvTitle.setTextColor(color)
    }

    fun setBackgroundButtonColor(color: Int) {
        cardView.setCardBackgroundColor(color)
    }

    fun setPaddingTextIcon(padding: Int) {
        tvTitle.setPadding(padding, 0, 0, 0)
    }

    fun setTextSize(size: Float) {
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
        calculateRadius()
    }

    fun setTextSize(unit: Int, size: Float) {
        tvTitle.setTextSize(unit, size)
        calculateRadius()
    }

    fun setPaddingInsideButton(padding: Int) {
        buttonLayout.setPadding(padding, padding, padding, padding)
        calculateRadius()
    }

    fun setTypeface(style: Int) {
        tvTitle.setTypeface(tvTitle.typeface, style)
        calculateRadius()
    }

    fun setTypeface(typeface: Typeface) {
        tvTitle.typeface = typeface
        calculateRadius()
    }

    fun setExpanded(expanded: Boolean) {
        this.expanded = expanded
        tvTitle.visibility = if (expanded) VISIBLE else GONE
        ivIcon.isActivated = expanded
    }

    fun expand(anim: Boolean = true) {
        if (expanded) return
        expanded = true
        execute(anim)
    }

    fun collapse(anim: Boolean = true) {
        if (!expanded) return
        expanded = false
        execute(anim)
    }

    fun toggle(anim: Boolean = true) {
        expanded = !expanded
        execute(anim)
    }

    private fun execute(anim: Boolean = true) {
        toggle.duration = if (anim) duration else 0
        TransitionManager.beginDelayedTransition(root.parent as ViewGroup, toggle)
        tvTitle.visibility = if (expanded) VISIBLE else GONE
        ivIcon.isActivated = expanded
        calculateRadius()
    }

    fun isExpanded(): Boolean {
        return expanded
    }

    /**
     * Calculates the radius of the button
     */
    private fun calculateRadius() {
        cardView.viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                cardView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                cardView.radius = ((height / 2)
                    - 2 * resources.getDimensionPixelSize(R.dimen.card_elevation)).toFloat()
            }
        })
    }

    override fun onSaveInstanceState(): Parcelable {
        val savedState = SavedState(super.onSaveInstanceState()!!)
        savedState.expanded = expanded
        return savedState
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state is SavedState) {
            super.onRestoreInstanceState(state.superState)
            if (expanded != state.expanded) {
                toggle()
            }
        } else {
            super.onRestoreInstanceState(state)
        }
    }

    internal class SavedState : BaseSavedState {
        var expanded = false

        constructor(source: Parcel) : super(source) {
            expanded = source.readByte().toInt() != 0
        }

        constructor(superState: Parcelable) : super(superState)

        override fun writeToParcel(out: Parcel, flags: Int) {
            super.writeToParcel(out, flags)
            out.writeByte((if (expanded) 1 else 0).toByte())
        }

        companion object {
            @JvmField
            val CREATOR = object : Parcelable.Creator<SavedState> {
                override fun createFromParcel(source: Parcel): SavedState {
                    return SavedState(source)
                }

                override fun newArray(size: Int): Array<SavedState?> {
                    return arrayOfNulls(size)
                }
            }
        }
    }
}