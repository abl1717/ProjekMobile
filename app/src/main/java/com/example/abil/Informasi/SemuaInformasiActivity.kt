package com.example.abil.Informasi

import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.abil.R
import com.example.abil.databinding.ActivitySemuaInformasiBinding

class SemuaInformasiActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySemuaInformasiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySemuaInformasiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Semua Informasi"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        val dataAwal = InformasiData.listInformasi.sortedByDescending { it.date }
        binding.rvSemuaInformasi.layoutManager = LinearLayoutManager(this)
        binding.rvSemuaInformasi.adapter = SemuaInformasiAdapter(this, dataAwal)

        binding.chipGroupSemuaInfo.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedId = checkedIds.firstOrNull()
            val sortedList = when (selectedId) {
                R.id.chipInfoTerlama -> InformasiData.listInformasi.sortedBy { it.date }
                else -> InformasiData.listInformasi.sortedByDescending { it.date }
            }
            binding.rvSemuaInformasi.adapter = SemuaInformasiAdapter(this, sortedList)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}