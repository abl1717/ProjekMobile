package com.example.abil

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.abil.data.api.RetrofitClient
import com.example.abil.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.tvKeLogin.setOnClickListener {
            finish()
        }

        binding.btnDaftar.setOnClickListener {
            val nik = binding.edtNik.text.toString().trim()
            val nama = binding.edtNama.text.toString().trim()
            val password = binding.edtPassword.text.toString().trim()
            val konfirmasi = binding.edtKonfirmasiPassword.text.toString().trim()

            // Validasi input dasar
            when {
                nik.length != 16 || !nik.all { it.isDigit() } -> {
                    Toast.makeText(this, "NIK harus berupa 16 digit angka", Toast.LENGTH_SHORT)
                        .show()
                    return@setOnClickListener
                }

                nama.isBlank() -> {
                    Toast.makeText(this, "Nama lengkap tidak boleh kosong", Toast.LENGTH_SHORT)
                        .show()
                    return@setOnClickListener
                }

                password.length < 6 -> {
                    Toast.makeText(this, "Kata sandi minimal 6 karakter", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                password != konfirmasi -> {
                    Toast.makeText(this, "Konfirmasi kata sandi tidak cocok", Toast.LENGTH_SHORT)
                        .show()
                    return@setOnClickListener
                }
            }

            prosesDaftarKeSupabase(nik, nama, password)
        }
    }

    private fun prosesDaftarKeSupabase(nik: String, nama: String, password: String) {
        binding.btnDaftar.isEnabled = false
        binding.btnDaftar.text = "Memproses..."

        lifecycleScope.launch {
            try {
                // 1. Cek apakah NIK sudah terdaftar di Supabase
                val existingUser = RetrofitClient.userService.getUserByNik(
                    RetrofitClient.API_KEY,
                    "eq.$nik"
                )

                if (existingUser.isNotEmpty()) {
                    tampilkanDialog(
                        "NIK Sudah Terdaftar",
                        "NIK $nik sudah digunakan pada akun lain. Satu warga hanya dapat memiliki satu akun."
                    )
                    resetTombol()
                    return@launch
                }

                // 2. Jika belum terdaftar, kirim data akun baru via POST
                val dataUser = mapOf(
                    "nik" to nik,
                    "nama" to nama,
                    "password" to password,
                    "role" to "Warga"
                )

                val response = RetrofitClient.userService.registerUser(
                    RetrofitClient.API_KEY,
                    dataUser
                )

                if (response.isSuccessful) {
                    AlertDialog.Builder(this@RegisterActivity)
                        .setTitle("Pendaftaran Berhasil")
                        .setMessage("Akun atas nama $nama berhasil dibuat. Silakan masuk menggunakan NIK dan kata sandi Anda.")
                        .setCancelable(false)
                        .setPositiveButton("Ke Halaman Login") { dialog, _ ->
                            dialog.dismiss()
                            finish()
                        }
                        .show()
                } else if (response.code() == 409) {
                    tampilkanDialog(
                        "NIK Sudah Terdaftar",
                        "NIK $nik sudah digunakan pada akun lain."
                    )
                    resetTombol()
                } else {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Gagal mendaftar: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    resetTombol()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Koneksi gagal, periksa internet Anda",
                    Toast.LENGTH_SHORT
                ).show()
                resetTombol()
            }
        }
    }

    private fun resetTombol() {
        binding.btnDaftar.isEnabled = true
        binding.btnDaftar.text = "Daftar Sekarang"
    }

    private fun tampilkanDialog(judul: String, pesan: String) {
        AlertDialog.Builder(this)
            .setTitle(judul)
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}