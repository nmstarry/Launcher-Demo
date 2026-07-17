package cn.nm.launcher.demo.view

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import cn.nm.launcher.demo.AppInfo
import cn.nm.launcher.demo.databinding.AppItemBinding
import cn.nm.launcher.demo.dpToPxFloat


class AppListAdapter(
    private val onItemClick: (AppInfo) -> Unit
) : ListAdapter<AppInfo, AppListAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AppItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: AppItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.isFocusable = true
            binding.root.isFocusableInTouchMode = false
            binding.root.onFocusChangeListener = View.OnFocusChangeListener { view, hasFocus ->
                if (hasFocus) {
                    view.elevation = 10f
                    view.animate().scaleX(1.15f).scaleY(1.15f).start()
                } else {
                    view.animate().scaleX(1f).scaleY(1f).start()
                    view.elevation = 0f
                }
            }
        }

        fun bind(app: AppInfo) {
            val backgroundColor = app.loadIcon.extractDominantColor()
            binding.appLabel.text = app.loadLabel
            binding.appIcon.setImageDrawable(app.loadIcon)
            binding.root.setOnClickListener { onItemClick(app) }
            val gradientdrawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 8.dpToPxFloat()
                setColor(backgroundColor)
            }
            binding.background.background = gradientdrawable
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<AppInfo>() {
        override fun areItemsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem.packageName == newItem.packageName &&
                    oldItem.name == newItem.name
        }

        override fun areContentsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem == newItem
        }
    }
}

fun Drawable.extractDominantColor(): Int {
    val bitmap = toBitmap(intrinsicWidth, intrinsicHeight)
    val palette = Palette.from(bitmap).generate()
    val dominant = palette.getVibrantColor(
        palette.getMutedColor(
            palette.getDominantColor(Color.LTGRAY)
        )
    )
    return ColorUtils.blendARGB(dominant, Color.WHITE, 0.5f)
}

