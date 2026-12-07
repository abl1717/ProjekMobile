package com.example.abil

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.abil.data.api.RetrofitClient
import com.example.abil.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)

        // Arahkan ke halaman Buat Akun Baru
        binding.tvDaftar.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Proses Login via Supabase
        binding.btnLogin.setOnClickListener {
            val nik = binding.edtUser.text.toString().trim()
            val pass = binding.edtPassword.text.toString().trim()

            if (nik.isBlank() || pass.isBlank()) {
                Toast.makeText(this, "NIK dan kata sandi wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnLogin.isEnabled = false
            binding.btnLogin.text = "Memproses..."

            lifecycleScope.launch {
                try {
                    val hasil = RetrofitClient.userService.getUserByNik(
                        RetrofitClient.API_KEY,
                        "eq.$nik"
                    )

                    val akun = hasil.firstOrNull()
                    if (akun != null && akun.password == pass) {
                        val editor = sharedPref.edit()
                        editor.putBoolean("isLogin", true)
                        editor.putString("username", akun.nama)
                        editor.putString("nik", akun.nik)
                        editor.putString("role", akun.role)
                        editor.apply()

                        val intent = Intent(this@LoginActivity, BaseActivity::class.java)
                        intent.putExtra("username", akun.nama)
                        startActivity(intent)
                        finish()
                    } else {
                        AlertDialog.Builder(this@LoginActivity)
                            .setTitle("Login Gagal")
                            .setMessage("NIK tidak ditemukan atau kata sandi salah.")
                            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                            .show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Koneksi gagal, periksa internet Anda",
                        Toast.LENGTH_SHORT
                    ).show()
                } finally {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Masuk"
                }
            }
        }
    }
}