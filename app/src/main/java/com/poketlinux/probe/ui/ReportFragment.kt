package com.poketlinux.probe.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.poketlinux.probe.MainActivity
import com.poketlinux.probe.ProbeViewModel
import com.poketlinux.probe.databinding.FragmentSectionBinding
import kotlinx.coroutines.launch

class ReportFragment : Fragment() {
    private val vm: ProbeViewModel by activityViewModels()
    private lateinit var adapter: CheckAdapter
    private var binding: FragmentSectionBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val b = FragmentSectionBinding.inflate(inflater, container, false)
        binding = b
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = CheckAdapter()
        binding?.recycler?.layoutManager = LinearLayoutManager(requireContext())
        binding?.recycler?.adapter = adapter

        val exportBtn = Button(requireContext()).apply { text = "Exportar informe" }
        binding?.actions?.addView(exportBtn)
        exportBtn.setOnClickListener {
            (activity as? MainActivity)?.exportReport()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.report.collect { report ->
                    val all = report?.sections?.flatMap { it.checks } ?: emptyList()
                    adapter.submit(all)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.running.collect { running ->
                    binding?.progress?.visibility = if (running) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
