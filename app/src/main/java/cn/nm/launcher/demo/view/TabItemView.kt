package cn.nm.launcher.demo.view

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.core.content.withStyledAttributes
import cn.nm.launcher.demo.R
import cn.nm.launcher.demo.databinding.BottomTabItemBinding
import cn.nm.launcher.demo.dpToPxFloat

class TabItemView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private var focusBorderWidth = 2.dpToPxFloat()
    private var focusBorderOutset = -8.dpToPxFloat().toInt()
    private var focusBorderColor = 0xFFFFFFFF.toInt()
    private var normalBorderWidth = 0.dpToPxFloat().toInt()
    private var normalBorderColor = 0x00000000
    private var backgroundDrawable: GradientDrawable
    private var borderDrawable: GradientDrawable

    val binding: BottomTabItemBinding = BottomTabItemBinding.inflate(LayoutInflater.from(context), this)

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        backgroundDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(0XFF0080FF.toInt())
            cornerRadius = 8.dpToPxFloat()
        }

        borderDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setStroke(normalBorderWidth, normalBorderColor)
            cornerRadius = 8.dpToPxFloat()
        }

        val layers = arrayOf(backgroundDrawable, borderDrawable)
        val layerDrawable = LayerDrawable(layers)
        layerDrawable.setLayerInset(
            1,
            focusBorderOutset,
            focusBorderOutset,
            focusBorderOutset,
            focusBorderOutset,
        )
        background = layerDrawable
        binding.tabText.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(0XFF40A0FF.toInt())
            setCornerRadii(
                floatArrayOf(
                    0f, 0f,
                    0f, 0f,
                    backgroundDrawable.cornerRadius, backgroundDrawable.cornerRadius,
                    backgroundDrawable.cornerRadius, backgroundDrawable.cornerRadius,
                )
            )
        }

        isFocusable = true
        isClickable = true
        isFocusableInTouchMode = false

        context.withStyledAttributes(attrs, R.styleable.TabItemView) {
            getString(R.styleable.TabItemView_tabText)?.let { setText(it) }
            val iconRes = getResourceId(R.styleable.TabItemView_tabIcon, -1)
            if (iconRes != -1) setIcon(iconRes)
        }
        onFocusChangeListener = OnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                animate()
                    .scaleX(1.15f)
                    .scaleY(1.15f)
                    .start()
                borderDrawable.setStroke(focusBorderWidth.toInt(), focusBorderColor)
                elevation = 10F
            } else {
                animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .start()
                borderDrawable.setStroke(normalBorderWidth, normalBorderColor)
                elevation = 0f
            }
            background.invalidateSelf()
        }
    }

    fun setText(text: String) {
        binding.tabText.text = text
    }

    fun setIcon(resId: Int) {
        binding.tabIcon.setImageResource(resId)
    }
}

