
package com.example.abil.Admin

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.abil.data.api.RetrofitClient
import com.example.abil.databinding.FragmentAdminDashboardBinding
import kotlinx.coroutines.launch

class AdminDashboardFragment : Fragment() {

    // Menghubungkan komponen XML dengan kode Kotlin.
    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!

    // Membuat tampilan halaman Dashboard Admin.
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminDashboardBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    // Menjalankan pengaturan toolbar, nama Admin, dan statistik.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        aturToolbar()

        // Mengambil nama Admin dari SharedPreferences.
        val nama = requireContext()
            .getSharedPreferences("user_pref", Context.MODE_PRIVATE)
            .getString("username", "Admin")

        binding.tvAdminNama.text = "Selamat datang, $nama"

        muatStatistik()
    }

    // Mengatur judul, warna, dan tampilan toolbar Admin.
    private fun aturToolbar() {
        val activity = requireActivity() as AppCompatActivity

        activity.setSupportActionBar(binding.toolbar)
        activity.supportActionBar?.title = "Dashboard Admin"
        activity.supportActionBar?.setDisplayHomeAsUpEnabled(false)

        binding.toolbar.setTitleTextColor(Color.WHITE)
        binding.toolbar.setBackgroundColor(Color.parseColor("#1E5631"))
    }

    // Mengambil data laporan dari Supabase dan menghitung statistiknya.
    private fun muatStatistik() {
        binding.progressAdminDashboard.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val laporan = RetrofitClient.service.getLaporan(
                    RetrofitClient.API_KEY
                )

                binding.tvAdminTotal.text = laporan.size.toString()

                binding.tvAdminDiterima.text =
                    laporan.count {
                        it.status.equals("Diterima", true)
                    }.toString()

                binding.tvAdminVerifikasi.text =
                    laporan.count {
                        it.status.equals("Diverifikasi", true)
                    }.toString()

                binding.tvAdminDiproses.text =
                    laporan.count {
                        it.status.equals("Diproses", true)
                    }.toString()

                binding.tvAdminSelesai.text =
                    laporan.count {
                        it.status.equals("Selesai", true)
                    }.toString()

            } catch (e: Exception) {
                // Menampilkan pesan jika pengambilan statistik gagal.
                context?.let {
                    Toast.makeText(
                        it,
                        "Gagal mengambil statistik: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } finally {
                // Menyembunyikan indikator loading setelah proses selesai.
                _binding?.progressAdminDashboard?.visibility = View.GONE
            }
        }
    }

    // Membersihkan View Binding ketika tampilan Fragment dihancurkan.
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
