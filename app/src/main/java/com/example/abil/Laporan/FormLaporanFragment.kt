package com.example.abil.Laporan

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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FormLaporanFragment : Fragment() {
    private var _binding: FragmentFormLaporanBinding? = null
    private val binding get() = _binding!!
    private var imageUriLokal: String = ""

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val pathLokal = simpanFotoKeInternal(uri)
            if (pathLokal != null) {
                imageUriLokal = pathLokal
                Glide.with(this)
                    .load(java.io.File(pathLokal))
                    .into(binding.imgPreview)
                binding.layoutPlaceholderFoto.visibility = View.GONE
            } else {
                Toast.makeText(requireContext(), "Gagal memproses foto", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun simpanFotoKeInternal(uri: android.net.Uri): String? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return null
            val file = java.io.File(
                requireContext().filesDir,
                "laporan_${System.currentTimeMillis()}.jpg"
            )
            file.outputStream().use { output ->
                inputStream.copyTo(output)
            }
            inputStream.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormLaporanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardFoto.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnKirim.setOnClickListener {
            val judul = binding.edtJudul.text.toString().trim()
            val desc = binding.edtDeskripsi.text.toString().trim()

            if (judul.isBlank() || desc.isBlank()) {
                Toast.makeText(
                    requireContext(),
                    "Judul dan Deskripsi tidak boleh kosong",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val currentDate = sdf.format(Date())
            val finalImageUrl =
                if (imageUriLokal.isNotEmpty()) imageUriLokal else "https://i.pravatar.cc/150?img=99"

            val data = mapOf(
                "judul" to judul,
                "messageText" to desc,
                "avatarUrl" to finalImageUrl,
                "date" to currentDate,
                "status" to "Diterima",
                "dukungan" to 0,
                "isVoted" to false
            )

            binding.btnKirim.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val response = RetrofitClient.service.addLaporan(
                        RetrofitClient.API_KEY,
                        data
                    )
                    if (_binding == null) return@launch

                    if (response.isSuccessful) {
                        Toast.makeText(
                            requireContext(),
                            "Laporan berhasil dikirim!",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Reset Form
                        binding.edtJudul.text?.clear()
                        binding.edtDeskripsi.text?.clear()
                        binding.imgPreview.setImageDrawable(null)
                        binding.layoutPlaceholderFoto.visibility = View.VISIBLE
                        imageUriLokal = ""

                        // Pindah ke Tab Daftar Laporan
                        val viewPager =
                            requireActivity().findViewById<ViewPager2>(R.id.viewPagerLaporan)
                        viewPager.currentItem = 0
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Gagal: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    if (_binding != null) {
                        Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                    }
                }
                if (_binding != null) {
                    binding.btnKirim.isEnabled = true
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}