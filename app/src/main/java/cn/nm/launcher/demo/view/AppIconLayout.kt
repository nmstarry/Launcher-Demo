package cn.nm.launcher.demo.view

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.core.content.withStyledAttributes
import cn.nm.launcher.demo.R
import cn.nm.launcher.demo.databinding.AppIconLayoutBinding
import cn.nm.launcher.demo.dpToPxFloat

class AppIconLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {
    private val binding = AppIconLayoutBinding.inflate(LayoutInflater.from(context), this)

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        isFocusable = true
        isClickable = true
        isFocusableInTouchMode = false
        onFocusChangeListener = OnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                animate()
                    .scaleX(1.15f)
                    .scaleY(1.15f)
                    .start()
                elevation = 10F
            } else {
                animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .start()
                elevation = 0f
            }
        }
        context.withStyledAttributes(attrs, R.styleable.AppIconLayout) {
            val label = getString(R.styleable.AppIconLayout_appLabelText) ?: ""
            setLabel(label)
            val bgColor = getColor(R.styleable.AppIconLayout_containerBackgroundColor, Color.WHITE)
            setMainBackgroundColor(bgColor)
            val iconRes = getResourceId(R.styleable.AppIconLayout_appIconSrc, -1)
            if (iconRes != -1) {
                setIcon(iconRes)
            }
        }
    }

    fun setIcon(resId: Int) {
        binding.appIcon.setImageResource(resId)
    }

    fun setMainBackgroundColor(color: Int) {
        val cornerradius = 16.dpToPxFloat()
        binding.iconBackground.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(color)
            cornerRadius = cornerradius
        }
        binding.invertedImage.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(color)
            setCornerRadii(
                floatArrayOf(
                    0f, 0f,
                    0f, 0f,
                    cornerradius, cornerradius,
                    cornerradius, cornerradius,
                )
            )
        }
    }

    fun setLabel(text: String) {
        binding.appLabel.text = text
        binding.invertedImageAppLabel.text = text
    }
}