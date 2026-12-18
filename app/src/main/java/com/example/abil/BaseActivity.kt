
package com.example.abil

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.abil.Admin.AdminDashboardFragment
import com.example.abil.Admin.AdminInformasiFragment
import com.example.abil.Admin.AdminLaporanFragment
import com.example.abil.Admin.AdminProfileFragment
import com.example.abil.Home.HomeFragment
import com.example.abil.Informasi.InformasiFragment
import com.example.abil.Laporan.LaporanFragment
import com.example.abil.Profile.ProfileFragment
import com.example.abil.databinding.ActivityBaseBinding

class BaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseBinding
    private var isAdmin = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                0
            )
            insets
        }

        val pref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val role = pref.getString("role", "")

        isAdmin = role.equals("Admin", ignoreCase = true)

        if (role.isNullOrBlank()) {
            Toast.makeText(this, "Silakan login kembali", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Mengatur menu berdasarkan role
        binding.bottomNav.menu.clear()

        if (isAdmin) {
            binding.bottomNav.inflateMenu(R.menu.admin_bottom_nav_menu)
            tampilkanFragment(AdminDashboardFragment())
        } else {
            binding.bottomNav.inflateMenu(R.menu.bottom_nav_menu)
            tampilkanFragment(HomeFragment())
        }

        binding.bottomNav.setOnItemSelectedListener { item ->

            if (isAdmin) {
                when (item.itemId) {
                    R.id.admin_dashboard -> {
                        tampilkanFragment(AdminDashboardFragment())
                        true
                    }

                    R.id.admin_laporan -> {
                        tampilkanFragment(AdminLaporanFragment())
                        true
                    }

                    R.id.admin_informasi -> {
                        tampilkanFragment(AdminInformasiFragment())
                        true
                    }

                    R.id.admin_profil -> {
                        tampilkanFragment(AdminProfileFragment())
                        true
                    }

                    else -> false
                }
            } else {
                when (item.itemId) {
                    R.id.home -> {
                        tampilkanFragment(HomeFragment())
                        true
                    }

                    R.id.lapor -> {
                        tampilkanFragment(LaporanFragment())
                        true
                    }

                    R.id.info -> {
                        tampilkanFragment(InformasiFragment())
                        true
                    }

                    R.id.profil -> {
                        tampilkanFragment(ProfileFragment())
                        true
                    }

                    else -> false
                }
            }
        }
    }

    private fun tampilkanFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }
}
