package com.example.abil.Admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.abil.data.api.RetrofitClient
import com.example.abil.data.model.Informasi
import com.example.abil.databinding.FragmentAdminFormInformasiBinding
import kotlinx.coroutines.launch

class AdminFormInformasiFragment : Fragment() {

    // Menghubungkan komponen XML dengan kode Kotlin.
    private var _binding: FragmentAdminFormInformasiBinding? = null
    private val binding get() = _binding!!

    // Menyimpan ID informasi dan menentukan mode tambah atau edit.
    private var informasiId: Long? = null
    private var modeEdit = false

    // Mengambil ID informasi jika halaman dibuka dalam mode edit.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        informasiId = arguments?.takeIf {
            it.containsKey(ARG_ID)
        }?.getLong(ARG_ID)

        modeEdit = informasiId != null
    }

    // Membuat tampilan form informasi.
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminFormInformasiBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    // Menjalankan pengaturan toolbar, data edit, dan tombol form.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        aturToolbar()
        isiDataEdit()
        aturTombol()
    }

    // Mengatur toolbar sesuai mode tambah atau edit informasi.
    private fun aturToolbar() {
        val activity = requireActivity() as AppCompatActivity

        activity.setSupportActionBar(binding.toolbar)
        activity.supportActionBar?.title =
            if (modeEdit) "Edit Informasi" else "Tambah Informasi"

        activity.supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Mengembalikan pengguna ke halaman sebelumnya.
        binding.toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnSimpanInformasi.text =
            if (modeEdit) "Perbarui Informasi" else "Simpan Informasi"
    }

    // Mengisi form menggunakan data informasi yang akan diedit.
    private fun isiDataEdit() {
        if (!modeEdit) return

        val args = requireArguments()

        binding.etJudulInformasi.setText(args.getString(ARG_JUDUL, ""))
        binding.etDeskripsiInformasi.setText(
            args.getString(ARG_DESKRIPSI, "")
        )
        binding.etTanggalInformasi.setText(
            args.getString(ARG_TANGGAL, "")
        )
        binding.etGambarInformasi.setText(
            args.getString(ARG_GAMBAR, "")
        )

        binding.etJudulInformasi.setSelection(
            binding.etJudulInformasi.text?.length ?: 0
        )
    }

    // Mengatur aksi tombol batal dan simpan informasi.
    private fun aturTombol() {
        binding.btnBatalInformasi.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnSimpanInformasi.setOnClickListener {
            simpanInformasi()
        }
    }

    // Memeriksa input dan menyimpan atau memperbarui informasi ke Supabase.
    private fun simpanInformasi() {
        val judul = binding.etJudulInformasi.text
            ?.toString()?.trim().orEmpty()

        val deskripsi = binding.etDeskripsiInformasi.text
            ?.toString()?.trim().orEmpty()

        val tanggal = binding.etTanggalInformasi.text
            ?.toString()?.trim().orEmpty()

        val gambar = binding.etGambarInformasi.text
            ?.toString()?.trim().orEmpty()

        // Memeriksa apakah judul sudah diisi.
        if (judul.isBlank()) {
            binding.etJudulInformasi.error = "Judul wajib diisi"
            binding.etJudulInformasi.requestFocus()
            return
        }

        // Memeriksa apakah deskripsi sudah diisi.
        if (deskripsi.isBlank()) {
            binding.etDeskripsiInformasi.error = "Deskripsi wajib diisi"
            binding.etDeskripsiInformasi.requestFocus()
            return
        }

        // Memeriksa format tanggal agar sesuai YYYY-MM-DD.
        if (tanggal.isBlank() ||
            !tanggal.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))
        ) {
            binding.etTanggalInformasi.error =
                "Gunakan format YYYY-MM-DD"
            binding.etTanggalInformasi.requestFocus()
            return
        }

        // Menonaktifkan tombol selama proses penyimpanan.
        binding.btnSimpanInformasi.isEnabled = false
        binding.btnBatalInformasi.isEnabled = false
        binding.btnSimpanInformasi.text = "Menyimpan..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Menyiapkan data informasi yang akan dikirim ke Supabase.
                val body = mutableMapOf<String, Any>(
                    "judul" to judul,
                    "deskripsi" to deskripsi,
                    "tanggal" to tanggal
                )

                if (gambar.isNotBlank()) {
                    body["gambar"] = gambar
                } else if (modeEdit) {
                    body["gambar"] = ""
                }

                // Memilih proses tambah atau perbarui berdasarkan mode form.
                val response = if (modeEdit) {
                    RetrofitClient.informasiService.ubahInformasi(
                        RetrofitClient.API_KEY,
                        "eq.$informasiId",
                        body
                    )
                } else {
                    RetrofitClient.informasiService.tambahInformasi(
                        RetrofitClient.API_KEY,
                        body
                    )
                }

                // Menampilkan pesan sesuai hasil penyimpanan.
                if (response.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        if (modeEdit)
                            "Informasi berhasil diperbarui."
                        else
                            "Informasi berhasil ditambahkan.",
                        Toast.LENGTH_SHORT
                    ).show()

                    parentFragmentManager.popBackStack()
                } else {
                    val error = response.errorBody()?.string()
                        ?: response.message()

                    Toast.makeText(
                        requireContext(),
                        "Gagal (${response.code()}): $error",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                // Menampilkan pesan jika terjadi kesalahan koneksi atau proses.
                if (isAdded) {
                    Toast.makeText(
                        requireContext(),
                        "Terjadi kesalahan: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } finally {
                // Mengaktifkan kembali tombol setelah proses selesai.
                _binding?.let {
                    it.btnSimpanInformasi.isEnabled = true
                    it.btnBatalInformasi.isEnabled = true
                    it.btnSimpanInformasi.text =
                        if (modeEdit) "Perbarui Informasi"
                        else "Simpan Informasi"
                }
            }
        }
    }

    // Membersihkan View Binding ketika tampilan Fragment dihancurkan.
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // Menyediakan kunci argumen dan fungsi untuk membuka form informasi.
    companion object {
        private const val ARG_ID = "informasi_id"
        private const val ARG_JUDUL = "informasi_judul"
        private const val ARG_DESKRIPSI = "informasi_deskripsi"
        private const val ARG_TANGGAL = "informasi_tanggal"
        private const val ARG_GAMBAR = "informasi_gambar"

        // Membuat halaman form dengan data jika sedang mengedit informasi.
        fun newInstance(info: Informasi? = null): AdminFormInformasiFragment {
            return AdminFormInformasiFragment().apply {
                arguments = Bundle().apply {
                    if (info != null) {
                        putLong(ARG_ID, info.id)
                        putString(ARG_JUDUL, info.judul)
                        putString(ARG_DESKRIPSI, info.deskripsi)
                        putString(ARG_TANGGAL, info.tanggal)
                        putString(ARG_GAMBAR, info.gambar)
                    }
                }
            }
        }
    }
}
