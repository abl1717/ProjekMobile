package com.example.abil.Profile

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.abil.LoginActivity
import com.example.abil.R
import com.example.abil.TutorialScreenActivity
import com.example.abil.WebViewActivity
import com.example.abil.data.api.RetrofitClient
import com.example.abil.databinding.FragmentProfileBinding
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)
        val user = requireActivity().intent.getStringExtra("username")
            ?: sharedPref.getString("username", "Warga")

        // 1. Tampilkan Nama & Avatar Profil
        binding.txtProfileName.text = user
        Glide.with(this)
            .load("https://i.pravatar.cc/150?img=12")
            .placeholder(R.drawable.suaradesalogo)
            .error(R.drawable.suaradesalogo)
            .into(binding.imgProfileAvatar)

        // 2. Aksi Menu Layanan & Informasi
        binding.menuWebDesa.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }

        binding.menuPanduan.setOnClickListener {
            val intent = Intent(requireContext(), TutorialScreenActivity::class.java)
            intent.putExtra("FROM_PROFILE", true)
            startActivity(intent)
        }

        binding.menuTentang.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Tentang SuaraDesa")
                .setMessage(
                    "SuaraDesa (Smart Governance Mobile Platform) adalah aplikasi penghubung aspirasi dan pengaduan warga desa kepada Pemerintah Desa secara transparan.\n\nVersi 1.0"
                )
                .setPositiveButton("Tutup") { dialog, _ -> dialog.dismiss() }
                .show()
        }

        // 3. Tombol Logout (sesuai logika yang sudah berjalan)
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya") { dialog, _ ->
                    val editor = sharedPref.edit()
                    editor.clear()
                    editor.apply()
                    dialog.dismiss()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                    requireActivity().finish()
                }
                .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            loadRingkasanAktivitas()
        }
    }

    private fun loadRingkasanAktivitas() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)
        val nik = sharedPref.getString("nik", "") ?: ""

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val daftarLaporan = RetrofitClient.service.getLaporan(RetrofitClient.API_KEY)
                val daftarVoteUser = if (nik.isNotEmpty()) {
                    RetrofitClient.service.getUserVotes(RetrofitClient.API_KEY, "eq.$nik")
                } else {
                    emptyList()
                }

                if (_binding == null) return@launch

                binding.txtTotalLaporan.text = daftarLaporan.size.toString()
                binding.txtTotalVote.text = daftarVoteUser.size.toString()
            } catch (e: Exception) {
                if (_binding != null) {
                    binding.txtTotalLaporan.text = "-"
                    binding.txtTotalVote.text = "-"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}