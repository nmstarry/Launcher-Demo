package cn.nm.launcher.demo.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import cn.nm.launcher.demo.SpacingItemDecoration
import cn.nm.launcher.demo.ViewModel
import cn.nm.launcher.demo.databinding.AppListFragmentBinding
import cn.nm.launcher.demo.dpToPxFloat
import cn.nm.launcher.demo.view.AppListAdapter
import kotlinx.coroutines.launch

class AppListFragment : Fragment() {

    private var _binding: AppListFragmentBinding? = null
    private val binding get() = _binding!!
    private val viewmold: ViewModel by activityViewModels()

    private lateinit var adapterX: AppListAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = AppListFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapterX = AppListAdapter { app ->
            val intent = Intent(Intent.ACTION_MAIN).apply {
                setClassName(app.packageName, app.name)
                addCategory(Intent.CATEGORY_LAUNCHER)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(requireActivity(), "无法启动该应用", Toast.LENGTH_SHORT).show()
            }
        }
        binding.applist.apply {
            layoutManager = GridLayoutManager(requireContext(), 4)
            adapter = adapterX

            addItemDecoration(
                SpacingItemDecoration(
                    16.dpToPxFloat().toInt(),
                    16.dpToPxFloat().toInt()
                )
            )
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmold.listapps.collect { apps ->
                    adapterX.submitList(apps)
                }

            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}