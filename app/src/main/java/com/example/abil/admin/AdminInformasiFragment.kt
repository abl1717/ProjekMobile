package com.example.abil.Admin

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.abil.R
import com.example.abil.data.api.RetrofitClient
import com.example.abil.data.model.Informasi
import com.example.abil.databinding.FragmentAdminInformasiBinding
import kotlinx.coroutines.launch

class AdminInformasiFragment : Fragment() {

    private var _binding: FragmentAdminInformasiBinding? = null
    private val binding get() = _binding!!
    private lateinit var informasiAdapter: AdminInformasiAdapter

    // Membuat tampilan halaman kelola informasi.
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminInformasiBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    // Menyiapkan toolbar, RecyclerView, tombol tambah, dan data informasi.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        aturToolbar()

        // Menghubungkan adapter dengan fungsi edit dan hapus.
        informasiAdapter = AdminInformasiAdapter(
            ::bukaFormInformasi,
            ::konfirmasiHapus
        )

        // Mengatur daftar informasi menggunakan RecyclerView.
        binding.rvAdminInformasi.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = informasiAdapter
            isNestedScrollingEnabled = false
        }

        // Membuka form untuk menambahkan informasi baru.
        binding.btnTambahInformasi.setOnClickListener {
            bukaFormInformasi(null)
        }

        muatInformasi()
    }

    // Mengatur judul dan warna toolbar halaman Admin.
    private fun aturToolbar() {
        val host = requireActivity() as AppCompatActivity

        host.setSupportActionBar(binding.toolbar)
        host.supportActionBar?.title = "Kelola Informasi"
        host.supportActionBar?.setDisplayHomeAsUpEnabled(false)

        binding.toolbar.setTitleTextColor(Color.WHITE)
        binding.toolbar.setBackgroundColor(Color.parseColor("#1E5631"))
    }

    // Membuka form untuk menambah atau mengedit informasi.
    private fun bukaFormInformasi(info: Informasi?) {
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_container,
                AdminFormInformasiFragment.newInstance(info)
            )
            .addToBackStack("form_informasi")
            .commit()
    }

    // Mengambil daftar informasi dari Supabase.
    private fun muatInformasi() {
        binding.progressAdminInformasi.visibility = View.VISIBLE
        binding.rvAdminInformasi.visibility = View.GONE
        binding.tvKosongAdminInformasi.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val data = RetrofitClient.informasiService.getInformasi(
                    RetrofitClient.API_KEY
                )

                if (_binding != null) {
                    informasiAdapter.submitList(data)

                    // Menampilkan pesan jika belum ada informasi.
                    binding.tvKosongAdminInformasi.visibility =
                        if (data.isEmpty()) View.VISIBLE else View.GONE

                    binding.rvAdminInformasi.visibility =
                        if (data.isEmpty()) View.GONE else View.VISIBLE
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Gagal memuat informasi: ${
                        e.localizedMessage ?: "Periksa koneksi internet."
                    }"
                )
            } finally {
                // Menyembunyikan indikator loading.
                _binding?.progressAdminInformasi?.visibility = View.GONE
            }
        }
    }

    // Meminta konfirmasi sebelum informasi dihapus.
    private fun konfirmasiHapus(info: Informasi) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Informasi")
            .setMessage(
                "Yakin ingin menghapus informasi \"${info.judul}\"?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya, Hapus") { _, _ ->
                hapusInformasi(info)
            }
            .show()
    }

    // Menghapus informasi berdasarkan ID melalui API Supabase.
    private fun hapusInformasi(info: Informasi) {
        binding.progressAdminInformasi.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.informasiService.hapusInformasi(
                    RetrofitClient.API_KEY,
                    "eq.${info.id}"
                )

                if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                    tampilkanPesan("Informasi berhasil dihapus.")
                    muatInformasi()

                } else if (response.isSuccessful) {
                    tampilkanPesan(
                        "Tidak ada data terhapus. Periksa izin DELETE Supabase."
                    )

                } else {
                    val detail = response.errorBody()?.string()
                        ?: response.message()

                    tampilkanPesan(
                        "Gagal menghapus (${response.code()}): $detail"
                    )
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Gagal menghapus informasi: ${e.localizedMessage}"
                )
            } finally {
                // Menyembunyikan indikator loading setelah proses selesai.
                _binding?.progressAdminInformasi?.visibility = View.GONE
            }
        }
    }

    // Menampilkan pesan pemberitahuan kepada Admin.
    private fun tampilkanPesan(teks: String) {
        context?.let {
            Toast.makeText(it, teks, Toast.LENGTH_LONG).show()
        }
    }

    // Membersihkan adapter dan View Binding saat Fragment dihancurkan.
    override fun onDestroyView() {
        binding.rvAdminInformasi.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
