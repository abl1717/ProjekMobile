
package com.example.abil.Laporan

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.abil.R
import com.example.abil.data.api.RetrofitClient
import com.example.abil.databinding.FragmentFormLaporanBinding
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FormLaporanFragment : Fragment() {

    private var _binding: FragmentFormLaporanBinding? = null
    private val binding get() = _binding!!

    // Menyimpan lokasi foto yang dipilih pengguna.
    private var imageUriLokal: String = ""

    // Membuka galeri untuk memilih foto laporan.
    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->

            if (uri != null && _binding != null) {
                val pathLokal = simpanFotoKeInternal(uri)

                if (pathLokal != null) {
                    imageUriLokal = pathLokal

                    // Menampilkan foto yang sudah dipilih.
                    Glide.with(this)
                        .load(File(pathLokal))
                        .into(binding.imgPreview)

                    binding.layoutPlaceholderFoto.visibility = View.GONE

                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memproses foto",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    // Menyalin foto dari galeri ke penyimpanan internal aplikasi.
    private fun simpanFotoKeInternal(uri: Uri): String? {
        return try {
            val inputStream =
                requireContext().contentResolver.openInputStream(uri)
                    ?: return null

            val file = File(
                requireContext().filesDir,
                "laporan_${System.currentTimeMillis()}.jpg"
            )

            inputStream.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            file.absolutePath

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Membuat tampilan form laporan.
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormLaporanBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    // Mengatur tombol pemilihan foto dan pengiriman laporan.
    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Membuka galeri ketika area foto ditekan.
        binding.cardFoto.setOnClickListener {
            pickImage.launch("image/*")
        }

        // Mengirim laporan ketika tombol kirim ditekan.
        binding.btnKirim.setOnClickListener {
            kirimLaporan()
        }
    }

    // Memvalidasi dan mengirim data laporan beserta NIK ke Supabase.
    private fun kirimLaporan() {

        val judul = binding.edtJudul.text.toString().trim()
        val deskripsi = binding.edtDeskripsi.text.toString().trim()

        // Memastikan judul dan deskripsi tidak kosong.
        if (judul.isBlank() || deskripsi.isBlank()) {
            Toast.makeText(
                requireContext(),
                "Judul dan deskripsi tidak boleh kosong",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Mengambil NIK dari akun yang sedang login.
        val sharedPref = requireContext().getSharedPreferences(
            "user_pref",
            Context.MODE_PRIVATE
        )

        val nikPelapor = sharedPref.getString("nik", null)

        // Menghentikan proses jika NIK tidak ditemukan.
        if (nikPelapor.isNullOrBlank()) {
            Toast.makeText(
                requireContext(),
                "NIK pengguna tidak ditemukan. Silakan login kembali.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Mengambil tanggal laporan dengan format tahun-bulan-tanggal.
        val currentDate = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Date())

        // Menggunakan foto pilihan atau gambar cadangan jika belum memilih foto.
        val finalImageUrl = if (imageUriLokal.isNotEmpty()) {
            imageUriLokal
        } else {
            "https://i.pravatar.cc/150?img=99"
        }

        // Menyiapkan data laporan beserta NIK pelapor.
        val data = mapOf(
            "judul" to judul,
            "messageText" to deskripsi,
            "avatarUrl" to finalImageUrl,
            "date" to currentDate,
            "status" to "Diterima",
            "dukungan" to 0,
            "isVoted" to false,
            "nik" to nikPelapor
        )

        // Menonaktifkan tombol selama laporan dikirim.
        binding.btnKirim.isEnabled = false
        binding.btnKirim.text = "Mengirim..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {

                // Mengirim data laporan melalui Retrofit.
                val response = RetrofitClient.service.addLaporan(
                    RetrofitClient.API_KEY,
                    data
                )

                if (_binding == null) return@launch

                if (response.isSuccessful) {

                    // Memberi tahu pengguna bahwa laporan berhasil dikirim.
                    Toast.makeText(
                        requireContext(),
                        "Laporan berhasil dikirim!",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Mengosongkan form setelah laporan berhasil dikirim.
                    binding.edtJudul.text?.clear()
                    binding.edtDeskripsi.text?.clear()
                    binding.imgPreview.setImageDrawable(null)

                    binding.layoutPlaceholderFoto.visibility = View.VISIBLE

                    imageUriLokal = ""

                    // Kembali ke halaman utama laporan.
                    val viewPager = requireActivity()
                        .findViewById<ViewPager2>(R.id.viewPagerLaporan)

                    viewPager.currentItem = 0

                } else {

                    // Menampilkan detail jika pengiriman laporan gagal.
                    val error = response.errorBody()?.string()
                        ?: response.message()

                    Toast.makeText(
                        requireContext(),
                        "Gagal mengirim laporan (${response.code()}): $error",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                // Menampilkan pesan jika terjadi masalah koneksi.
                context?.let {
                    Toast.makeText(
                        it,
                        "Koneksi gagal: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } finally {

                // Mengaktifkan kembali tombol setelah proses selesai.
                _binding?.let {
                    it.btnKirim.isEnabled = true
                    it.btnKirim.text = "Kirim Laporan"
                }
            }
        }
    }

    // Membersihkan View Binding ketika tampilan Fragment dihancurkan.
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
