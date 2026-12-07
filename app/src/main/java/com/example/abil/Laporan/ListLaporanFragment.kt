package com.example.abil.Laporan

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.abil.R
import com.example.abil.data.api.RetrofitClient
import com.example.abil.data.model.Laporan
import com.example.abil.databinding.FragmentListLaporanBinding
import kotlinx.coroutines.launch

class ListLaporanFragment : Fragment() {
    private var _binding: FragmentListLaporanBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapterLaporan: LaporanAdapter
    private val messageList = mutableListOf<Laporan>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListLaporanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapterLaporan = LaporanAdapter(requireContext()) { laporan ->
            voteLaporan(laporan)
        }

        binding.rvLaporanItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLaporanItems.adapter = adapterLaporan

        binding.chipGroupLaporan.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull()
            if (selectedChipId != null) {
                val filteredData = when (selectedChipId) {
                    R.id.chipTerbaru -> messageList.sortedByDescending { it.date }
                    R.id.chipTerlama -> messageList.sortedBy { it.date }
                    else -> messageList
                }
                adapterLaporan.updateLaporan(filteredData)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadLaporan()
    }

    private fun getCurrentUserNik(): String {
        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)
        return sharedPref.getString("nik", "") ?: ""
    }

    private fun loadLaporan() {
        val nik = getCurrentUserNik()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val daftarLaporan = RetrofitClient.service.getLaporan(RetrofitClient.API_KEY)

                // Ambil daftar ID laporan yang pernah di-vote oleh NIK akun ini
                val votedIds = if (nik.isNotEmpty()) {
                    RetrofitClient.service.getUserVotes(RetrofitClient.API_KEY, "eq.$nik")
                        .map { it.laporanId }
                        .toSet()
                } else {
                    emptySet()
                }

                if (_binding == null) return@launch

                // Tandai isVoted sesuai riwayat akun yang sedang login saja
                val laporanPerUser = daftarLaporan.map { item ->
                    item.copy(isVoted = item.id in votedIds)
                }

                messageList.clear()
                messageList.addAll(laporanPerUser)
                adapterLaporan.updateLaporan(messageList)
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memuat daftar laporan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun voteLaporan(laporan: Laporan) {
        val nik = getCurrentUserNik()
        if (nik.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Sesi NIK tidak ditemukan, silakan login ulang",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // 1. Catat vote untuk NIK ini di tabel_vote
                val bodyVote = mapOf(
                    "laporan_id" to laporan.id,
                    "nik" to nik
                )
                val voteResponse = RetrofitClient.service.addVote(RetrofitClient.API_KEY, bodyVote)

                if (_binding == null) return@launch

                if (voteResponse.isSuccessful) {
                    // 2. Tambah total dukungan di tabel_laporan (tanpa mengubah isVoted global)
                    val dataDukungan = mapOf(
                        "dukungan" to (laporan.dukungan + 1)
                    )
                    RetrofitClient.service.voteLaporan(
                        RetrofitClient.API_KEY,
                        "eq.${laporan.id}",
                        dataDukungan
                    )

                    Toast.makeText(
                        requireContext(),
                        "Dukungan untuk \"${laporan.judul}\" berhasil dicatat!",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadLaporan()
                } else if (voteResponse.code() == 409) {
                    Toast.makeText(
                        requireContext(),
                        "Anda sudah mendukung laporan ini",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadLaporan()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal vote: ${voteResponse.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        binding.rvLaporanItems.adapter = null
        _binding = null
        super.onDestroyView()
    }
}