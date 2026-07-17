package cn.nm.launcher.demo

import android.content.res.Resources
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.RecyclerView
import cn.nm.launcher.demo.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private val viewmold: ViewModel by viewModels()
    private lateinit var activityMainBinding: ActivityMainBinding

    override fun onCreate(bundling: Bundle?) {
        super.onCreate(bundling)
        viewmold.getLaunchableApps()
        ActivityMainBinding.inflate(layoutInflater).also { activityMainBinding = it }
        enableEdgeToEdge()
        systemBars()
        setContentView(activityMainBinding.root)
    }

    fun systemBars() {
        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { view, insets ->
            insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
                .apply {
                    view.setPadding(left, top, right, bottom)
                }
            WindowInsetsCompat.CONSUMED
            insets
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        ViewCompat.setWindowInsetsAnimationCallback(
            window.decorView,
            object : WindowInsetsAnimationCompat.Callback(
                DISPATCH_MODE_STOP
            ) {
                override fun onProgress(
                    insets: WindowInsetsCompat,
                    runningAnimations: List<WindowInsetsAnimationCompat>
                ): WindowInsetsCompat {
                    insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
                        .apply {
                            window.decorView.setPadding(left, top, right, bottom)
                        }

                    return insets
                }

                override fun onEnd(animation: WindowInsetsAnimationCompat) {

                }
            }
        )
    }
}

class SpacingItemDecoration(private val spacingPxX: Int = 0, private val spacingPxY: Int = 0) :
    RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        val itemCount = state.itemCount
        if (position < itemCount - 1) {
            if (spacingPxY != 0) {
                outRect.bottom = spacingPxY
                if ((position + 1) % 4 != 0) outRect.right = spacingPxX
            } else {
                outRect.right = spacingPxX
            }
        }
    }
}

fun Int.dpToPxFloat(): Float {
    return this * Resources.getSystem().displayMetrics.density
}