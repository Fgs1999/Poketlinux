package com.poketlinux.probe.ui

import android.content.pm.PackageManager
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
import com.poketlinux.probe.ProbeViewModel
import com.poketlinux.probe.databinding.FragmentSectionBinding
import com.poketlinux.probe.diagnostics.ShizukuChecks
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

class SecurityFragment : Fragment() {
    private val vm: ProbeViewModel by activityViewModels()
    private lateinit var adapter: CheckAdapter
    private var binding: FragmentSectionBinding? = null

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        if (grantResult == PackageManager.PERMISSION_GRANTED) {
            runShizuku()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val b = FragmentSectionBinding.inflate(inflater, container, false)
        binding = b
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = CheckAdapter()
        binding?.recycler?.layoutManager = LinearLayoutManager(requireContext())
        binding?.recycler?.adapter = adapter

        val btn = Button(requireContext()).apply { text = "Comparar con Shizuku" }
        binding?.actions?.addView(btn)
        btn.setOnClickListener {
            val perm = try { Shizuku.checkSelfPermission() } catch (e: Exception) { PackageManager.PERMISSION_DENIED }
            if (perm == PackageManager.PERMISSION_GRANTED) {
                runShizuku()
            } else {
                Shizuku.addRequestPermissionResultListener(permissionListener)
                try {
                    Shizuku.requestPermission(1001)
                } catch (e: Exception) {
                    android.widget.Toast.makeText(requireContext(), "Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.report.collect { report ->
                    val checks = report?.sections?.firstOrNull { it.name == "Seguridad" }?.checks ?: emptyList()
                    adapter.submit(checks)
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

    private fun runShizuku() {
        viewLifecycleOwner.lifecycleScope.launch {
            val ctx = requireContext().applicationContext
            val shizukuChecks = ShizukuChecks.run(ctx)
            // Merge into current report by re-running all? Simpler: trigger full run
            vm.runAll()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        try { Shizuku.removeRequestPermissionResultListener(permissionListener) } catch (_: Exception) {}
        binding = null
    }
}
