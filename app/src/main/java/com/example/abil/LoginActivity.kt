
package com.example.abil

import android.content.Intent
import android.os.Bundle
import android.util.Log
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
import java.io.IOException
import retrofit2.HttpException

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)

        // Menu daftar akun warga
        binding.tvDaftar.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Proses login
        binding.btnLogin.setOnClickListener {

            val nik = binding.edtUser.text.toString().trim()
            val pass = binding.edtPassword.text.toString().trim()

            if (nik.isBlank() || pass.isBlank()) {
                Toast.makeText(
                    this,
                    "NIK dan kata sandi wajib diisi",
                    Toast.LENGTH_SHORT
                ).show()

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

                        // Simpan data pengguna
                        sharedPref.edit()
                            .putBoolean("isLogin", true)
                            .putString("username", akun.nama)
                            .putString("nik", akun.nik)
                            .putString("role", akun.role)
                            .apply()

                        // Admin dan Warga masuk melalui BaseActivity
                        // Fragment ditentukan berdasarkan role di BaseActivity
                        val intent = Intent(
                            this@LoginActivity,
                            BaseActivity::class.java
                        )

                        intent.putExtra("username", akun.nama)

                        startActivity(intent)
                        finish()

                    } else {

                        AlertDialog.Builder(this@LoginActivity)
                            .setTitle("Login Gagal")
                            .setMessage(
                                "NIK tidak ditemukan atau kata sandi salah."
                            )
                            .setPositiveButton("OK", null)
                            .show()
                    }

                } catch (e: HttpException) {

                    // Menampilkan error dari Supabase
                    val errorBody = try {
                        e.response()?.errorBody()?.string()
                    } catch (_: Exception) {
                        null
                    }

                    Log.e(
                        "LOGIN_ERROR",
                        "HTTP ${e.code()}: $errorBody",
                        e
                    )

                    Toast.makeText(
                        this@LoginActivity,
                        "Error API ${e.code()}: ${errorBody ?: e.message()}",
                        Toast.LENGTH_LONG
                    ).show()

                } catch (e: IOException) {

                    Log.e("LOGIN_ERROR", "Masalah koneksi jaringan", e)

                    Toast.makeText(
                        this@LoginActivity,
                        "Tidak dapat menghubungi server. Periksa koneksi.",
                        Toast.LENGTH_LONG
                    ).show()

                } catch (e: Exception) {

                    Log.e("LOGIN_ERROR", "Kesalahan login", e)

                    Toast.makeText(
                        this@LoginActivity,
                        "Terjadi kesalahan: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()

                } finally {

                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Masuk"
                }
            }
        }
    }
}
