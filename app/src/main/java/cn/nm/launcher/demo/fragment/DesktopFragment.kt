package cn.nm.launcher.demo.fragment

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import cn.nm.launcher.demo.R
import cn.nm.launcher.demo.databinding.DesktopFragmentBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DesktopFragment : Fragment() {

    private var _binding: DesktopFragmentBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DesktopFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val onclick = {
            parentFragmentManager.beginTransaction()
                .setCustomAnimations(
                    R.anim.slide_in_bottom,
                    R.anim.slide_out_bottom,
                    R.anim.slide_in_bottom,
                    R.anim.slide_out_bottom
                )
                .replace(R.id.fragment_container, AppListFragment())
                .addToBackStack("desktop_to_applist")
                .commit()
        }
        binding.Setting.setOnClickListener {
            onclick()
        }
        binding.myApps.setOnClickListener {
            onclick()
        }

        binding.signalSource.setOnClickListener {
            onclick()
        }
        binding.miracast.setOnClickListener {
            onclick()
        }

        binding.keystone.setOnClickListener {
            onclick()
        }
        binding.netflix.setOnClickListener {
            requireActivity().launchApp("com.netflix.mediaclient")
        }
        binding.youtubo.setOnClickListener {
            requireActivity().launchApp("com.google.android.youtube")
        }
        binding.googlePlay.setOnClickListener {
            requireActivity().launchApp("com.android.vending")
        }
        binding.chrome.setOnClickListener {
            requireActivity().launchApp("com.android.chrome")
        }
        uptime()
    }

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_TIME_TICK) {
                uptime()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        requireActivity().registerReceiver(timeReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        })
    }

    private fun uptime() {
        binding.dateTimeText.text =
            SimpleDateFormat("h:mm a  EEEE, MMMM d ", Locale.ENGLISH).format(Date())
    }

    override fun onPause() {
        super.onPause()
        requireActivity().unregisterReceiver(timeReceiver)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

private fun Context.launchApp(packageName: String) {
    if (packageName.isBlank()) return
    try {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } else {
            Toast.makeText(this, "应用未安装", Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}