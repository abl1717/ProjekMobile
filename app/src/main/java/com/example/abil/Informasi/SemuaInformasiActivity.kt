package com.example.abil.Informasi

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.abil.R
import com.example.abil.data.api.RetrofitClient
import com.example.abil.databinding.ActivitySemuaInformasiBinding
import kotlinx.coroutines.launch

class SemuaInformasiActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySemuaInformasiBinding
    private var dataInfo: List<InformasiModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySemuaInformasiBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply { title = "Semua Informasi"; setDisplayHomeAsUpEnabled(true); setDisplayShowHomeEnabled(true); setHomeAsUpIndicator(R.drawable.ic_arrow_back) }
        binding.rvSemuaInformasi.layoutManager = LinearLayoutManager(this)
        binding.chipGroupSemuaInfo.setOnCheckedStateChangeListener { _, ids ->
            tampilkan(if (ids.firstOrNull() == R.id.chipInfoTerlama) dataInfo.sortedBy { it.date } else dataInfo.sortedByDescending { it.date })
        }
        muatInformasi()
    }

    private fun muatInformasi() {
        lifecycleScope.launch {
            try {
                dataInfo = RetrofitClient.informasiService.getInformasi(RetrofitClient.API_KEY)
                    .map { InformasiModel(it.judul, it.deskripsi, it.tanggal, it.gambar ?: "") }
                tampilkan(dataInfo.sortedByDescending { it.date })
            } catch (_: Exception) {
                Toast.makeText(this@SemuaInformasiActivity, "Gagal memuat informasi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun tampilkan(list: List<InformasiModel>) { binding.rvSemuaInformasi.adapter = SemuaInformasiAdapter(this, list) }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        android.R.id.home -> { onBackPressedDispatcher.onBackPressed(); true }
        else -> super.onOptionsItemSelected(item)
    }
}
