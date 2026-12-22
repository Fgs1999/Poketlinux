package com.poketlinux.probe

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.poketlinux.probe.databinding.ActivityMainBinding
import com.poketlinux.probe.ui.GraphicsFragment
import com.poketlinux.probe.ui.HardwareFragment
import com.poketlinux.probe.ui.HomeFragment
import com.poketlinux.probe.ui.ReportFragment
import com.poketlinux.probe.ui.SecurityFragment
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    val viewModel: ProbeViewModel by viewModels()

    private val createDoc = registerForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        try {
            contentResolver.openOutputStream(uri)?.use { it.write(viewModel.exportText().toByteArray()) }
            Toast.makeText(this, "Informe guardado", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error al guardar: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun exportReport() {
        createDoc.launch("POKETLINUX_PROBE_REPORT.txt")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            switchFragment(HomeFragment())
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> switchFragment(HomeFragment())
                R.id.nav_hardware -> switchFragment(HardwareFragment())
                R.id.nav_graphics -> switchFragment(GraphicsFragment())
                R.id.nav_security -> switchFragment(SecurityFragment())
                R.id.nav_report -> switchFragment(ReportFragment())
            }
            true
        }
    }

    private fun switchFragment(f: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, f)
            .commit()
    }
}
