package cn.nm.launcher.demo

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ViewModel(app: Application) : AndroidViewModel(app) {
    private val _listapps = MutableStateFlow<List<AppInfo>>(listOf())
    val listapps = _listapps.asStateFlow()

    fun getLaunchableApps() {
        viewModelScope.launch {
            _listapps.update {
                getLaunchableApps(application.applicationContext)
            }
        }
    }

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            getLaunchableApps()
        }
    }

    init {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        application.registerReceiver(packageChangeReceiver, filter)
    }

    override fun onCleared() {
        try {
            application.unregisterReceiver(packageChangeReceiver)
        } catch (e: IllegalArgumentException) {
        }
    }
}

data class AppInfo(
    val loadLabel: String,
    val packageName: String,
    val name: String,
    val loadIcon: Drawable
)

private suspend fun getLaunchableApps(context: Context): List<AppInfo> {
    return withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        val packageManager = context.packageManager
        val activities: List<ResolveInfo> =
            packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        activities.map { resolveInfo ->
            val activityInfo = resolveInfo.activityInfo
            AppInfo(
                loadLabel = resolveInfo.loadLabel(packageManager).toString(),
                packageName = activityInfo.packageName,
                name = activityInfo.name,
                loadIcon = resolveInfo.loadIcon(packageManager)
            )
        }.filter { it.packageName != context.packageName }.sortedBy { it.loadLabel }
    }
}


