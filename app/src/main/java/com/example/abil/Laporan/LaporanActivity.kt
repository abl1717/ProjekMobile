package com.example.abil.Laporan

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.abil.R
import com.example.abil.data.api.RetrofitClient
import com.example.abil.databinding.ActivityLaporanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class LaporanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLaporanBinding

    private var laporanId: Long = -1L
    private var jumlahDukungan: Int = 0
    private var sudahVoted: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Setup Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Detail Laporan"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        // Ambil data dari Intent
        laporanId = intent.getLongExtra("ID", -1L)
        val judul = intent.getStringExtra("JUDUL") ?: "-"
        val message = intent.getStringExtra("MESSAGE") ?: "-"
        val avatarUrl = intent.getStringExtra("AVATAR_URL") ?: ""
        val date = intent.getStringExtra("DATE") ?: "-"
        val status = intent.getStringExtra("STATUS") ?: "Diterima"
        jumlahDukungan = intent.getIntExtra("DUKUNGAN", 0)
        sudahVoted = intent.getBooleanExtra("IS_VOTED", false)

        // Tampilkan data ke UI
        binding.txtJudul.text = judul
        binding.txtMessage.text = message
        binding.txtTanggal.text = date
        binding.txtStatus.text = status
        binding.txtDukungan.text = "$jumlahDukungan Dukungan"

        android.util.Log.d("DETAIL_LAPORAN", "URL Foto: $avatarUrl")

        Glide.with(this)
            .load(avatarUrl)
            .placeholder(R.drawable.suaradesalogo) // tampil saat loading
            .error(R.drawable.suaradesalogo)       // tampil jika URL gagal/kosong
            .into(binding.imgDetailLaporan)

        updateTampilanTombolVote()

        // Aksi tombol Vote di halaman Detail
        binding.btnVoteDetail.setOnClickListener {
            if (!sudahVoted && laporanId != -1L) {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Konfirmasi Dukungan")
                    .setMessage("Yakin ingin memberi dukungan untuk \"$judul\"? Vote hanya dapat dilakukan 1 kali dan tidak dapat dibatalkan.")
                    .setPositiveButton("Ya, Dukung") { _, _ ->
                        kirimVoteKeSupabase(judul)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    private fun updateTampilanTombolVote() {
        val btn = binding.btnVoteDetail
        if (sudahVoted) {
            btn.isEnabled = false
            btn.text = "Sudah Didukung"
            btn.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#BDBDBD"))
            btn.setTextColor(Color.parseColor("#616161"))
            btn.iconTint = ColorStateList.valueOf(Color.parseColor("#616161"))
        } else {
            btn.isEnabled = true
            btn.text = "Beri Dukungan (Vote)"
            val greenColor = ContextCompat.getColor(this, R.color.heritageGreen)
            btn.backgroundTintList = ColorStateList.valueOf(greenColor)
            btn.setTextColor(Color.WHITE)
            btn.iconTint = ColorStateList.valueOf(Color.WHITE)
        }
    }

    private fun kirimVoteKeSupabase(judul: String) {
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val nik = sharedPref.getString("nik", "") ?: ""

        if (nik.isEmpty()) {
            Toast.makeText(
                this,
                "Sesi NIK tidak ditemukan, silakan login ulang",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        binding.btnVoteDetail.isEnabled = false

        lifecycleScope.launch {
            try {
                // 1. Simpan vote ke tabel_vote per NIK
                val bodyVote = mapOf(
                    "laporan_id" to laporanId,
                    "nik" to nik
                )
                val voteResponse = RetrofitClient.service.addVote(RetrofitClient.API_KEY, bodyVote)

                if (voteResponse.isSuccessful) {
                    // 2. Perbarui jumlah dukungan di tabel_laporan
                    val dukunganBaru = jumlahDukungan + 1
                    val dataDukungan = mapOf(
                        "dukungan" to dukunganBaru
                    )
                    RetrofitClient.service.voteLaporan(
                        RetrofitClient.API_KEY,
                        "eq.$laporanId",
                        dataDukungan
                    )

                    jumlahDukungan = dukunganBaru
                    sudahVoted = true
                    binding.txtDukungan.text = "$jumlahDukungan Dukungan"
                    updateTampilanTombolVote()
                    Toast.makeText(
                        this@LaporanActivity,
                        "Dukungan untuk \"$judul\" berhasil dicatat!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (voteResponse.code() == 409) {
                    sudahVoted = true
                    updateTampilanTombolVote()
                    Toast.makeText(
                        this@LaporanActivity,
                        "Anda sudah mendukung laporan ini",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    binding.btnVoteDetail.isEnabled = true
                    Toast.makeText(
                        this@LaporanActivity,
                        "Gagal vote: ${voteResponse.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                binding.btnVoteDetail.isEnabled = true
                Toast.makeText(
                    this@LaporanActivity,
                    "Koneksi gagal",
                    Toast.LENGTH_SHORT
                ).show()
            }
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