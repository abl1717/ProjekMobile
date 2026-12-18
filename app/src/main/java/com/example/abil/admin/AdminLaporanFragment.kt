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
import com.example.abil.data.api.RetrofitClient
import com.example.abil.data.model.Laporan
import com.example.abil.databinding.FragmentAdminLaporanBinding
import kotlinx.coroutines.launch

class AdminLaporanFragment : Fragment() {

    // Menghubungkan komponen XML dengan kode Kotlin.
    private var _binding: FragmentAdminLaporanBinding? = null
    private val binding get() = _binding!!

    // Menyimpan adapter untuk daftar laporan.
    private lateinit var laporanAdapter: AdminLaporanAdapter

    // Menyediakan pilihan status laporan.
    private val pilihanStatus = arrayOf(
        "Diterima",
        "Diverifikasi",
        "Diproses",
        "Selesai"
    )

    // Membuat tampilan halaman kelola laporan.
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminLaporanBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    // Menyiapkan toolbar, adapter, dan mengambil data laporan.
    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        aturToolbar()

        // Menghubungkan adapter dengan fungsi ubah status dan hapus.
        laporanAdapter = AdminLaporanAdapter(
            onUbahStatus = ::dialogUbahStatus,
            onHapus = ::konfirmasiHapus
        )

        // Mengatur daftar laporan menggunakan RecyclerView.
        binding.rvAdminLaporan.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = laporanAdapter
            isNestedScrollingEnabled = false
        }

        muatLaporan()
    }

    // Mengatur judul dan warna toolbar halaman laporan.
    private fun aturToolbar() {
        val host = requireActivity() as AppCompatActivity

        host.setSupportActionBar(binding.toolbar)
        host.supportActionBar?.title = "Kelola Laporan"
        host.supportActionBar?.setDisplayHomeAsUpEnabled(false)

        binding.toolbar.setTitleTextColor(Color.WHITE)
        binding.toolbar.setBackgroundColor(
            Color.parseColor("#1E5631")
        )
    }

    // Mengambil data laporan dan identitas warga dari Supabase.
    private fun muatLaporan() {

        binding.progressAdminLaporan.visibility = View.VISIBLE
        binding.rvAdminLaporan.visibility = View.GONE
        binding.tvKosongAdminLaporan.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            try {

                // Mengambil data laporan.
                val dataLaporan = RetrofitClient.service.getLaporan(
                    RetrofitClient.API_KEY
                )

                // Mengambil identitas warga tanpa mengambil password.
                val dataPelapor = RetrofitClient.userService.getAllWarga(
                    RetrofitClient.API_KEY
                )

                if (_binding == null) return@launch

                // Membuat pasangan NIK dan nama warga.
                val daftarNama = dataPelapor.associate {
                    it.nik to it.nama
                }

                // Mengirim data laporan dan nama pelapor ke adapter.
                laporanAdapter.submitList(
                    dataLaporan,
                    daftarNama
                )

                // Menampilkan pesan jika belum ada laporan.
                binding.tvKosongAdminLaporan.visibility =
                    if (dataLaporan.isEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }

                // Menampilkan daftar laporan jika tersedia.
                binding.rvAdminLaporan.visibility =
                    if (dataLaporan.isEmpty()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }

            } catch (e: Exception) {

                // Menampilkan pesan jika data gagal dimuat.
                tampilkanPesan(
                    "Gagal memuat laporan: ${
                        e.localizedMessage ?: "Periksa koneksi internet."
                    }"
                )

            } finally {
                // Menyembunyikan indikator loading.
                _binding?.progressAdminLaporan?.visibility = View.GONE
            }
        }
    }

    // Menampilkan pilihan status yang dapat dipilih Admin.
    private fun dialogUbahStatus(laporan: Laporan) {

        val index = pilihanStatus.indexOfFirst {
            it.equals(laporan.status, true)
        }.coerceAtLeast(0)

        AlertDialog.Builder(requireContext())
            .setTitle("Ubah Status Laporan")
            .setSingleChoiceItems(
                pilihanStatus,
                index
            ) { dialog, posisi ->

                dialog.dismiss()
                konfirmasiUbahStatus(
                    laporan,
                    pilihanStatus[posisi]
                )
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // Meminta konfirmasi sebelum status laporan diperbarui.
    private fun konfirmasiUbahStatus(
        laporan: Laporan,
        statusBaru: String
    ) {
        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Status")
            .setMessage(
                "Ubah status laporan \"${laporan.judul}\" menjadi $statusBaru?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya, Ubah") { _, _ ->
                simpanStatus(laporan, statusBaru)
            }
            .show()
    }

    // Mengirim perubahan status laporan ke Supabase.
    private fun simpanStatus(
        laporan: Laporan,
        statusBaru: String
    ) {
        binding.progressAdminLaporan.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            try {

                val response = RetrofitClient.service.updateStatusLaporan(
                    RetrofitClient.API_KEY,
                    "eq.${laporan.id}",
                    mapOf("status" to statusBaru)
                )

                if (response.isSuccessful) {
                    tampilkanPesan("Status laporan berhasil diperbarui.")
                    muatLaporan()
                } else {
                    val detail = response.errorBody()?.string()
                        ?: response.message()

                    tampilkanPesan(
                        "Gagal mengubah status (${response.code()}): $detail"
                    )
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Gagal mengubah status: ${e.localizedMessage}"
                )
            } finally {
                // Menyembunyikan indikator loading setelah proses selesai.
                _binding?.progressAdminLaporan?.visibility = View.GONE
            }
        }
    }

    // Meminta konfirmasi sebelum laporan dihapus.
    private fun konfirmasiHapus(laporan: Laporan) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Laporan")
            .setMessage(
                "Yakin ingin menghapus laporan \"${laporan.judul}\"?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya, Hapus") { _, _ ->
                hapusLaporan(laporan)
            }
            .show()
    }

    // Menghapus laporan berdasarkan ID melalui API Supabase.
    private fun hapusLaporan(laporan: Laporan) {
        binding.progressAdminLaporan.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            try {

                val response = RetrofitClient.service.hapusLaporan(
                    RetrofitClient.API_KEY,
                    "eq.${laporan.id}"
                )

                if (
                    response.isSuccessful &&
                    !response.body().isNullOrEmpty()
                ) {
                    tampilkanPesan("Laporan berhasil dihapus.")
                    muatLaporan()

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
                    "Gagal menghapus laporan: ${e.localizedMessage}"
                )
            } finally {
                // Menyembunyikan indikator loading.
                _binding?.progressAdminLaporan?.visibility = View.GONE
            }
        }
    }

    // Menampilkan pesan pemberitahuan kepada Admin.
    private fun tampilkanPesan(teks: String) {
        context?.let {
            Toast.makeText(
                it,
                teks,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Membersihkan adapter dan View Binding saat Fragment dihancurkan.
    override fun onDestroyView() {
        _binding?.rvAdminLaporan?.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
