package com.example.abil.Laporan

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
        inflater: LayoutInflater,
        container: ViewGroup?,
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

        // Logika Filter ChipGroup tetap dipertahankan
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

    private fun loadLaporan() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val laporan = RetrofitClient.service.getLaporan(
                    RetrofitClient.API_KEY
                )
                if (_binding == null) return@launch

                messageList.clear()
                messageList.addAll(laporan)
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
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val dataVote = mapOf(
                    "dukungan" to (laporan.dukungan + 1),
                    "isVoted" to true
                )
                val response = RetrofitClient.service.voteLaporan(
                    RetrofitClient.API_KEY,
                    "eq.${laporan.id}",
                    dataVote
                )
                if (_binding == null) return@launch

                if (response.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        "Dukungan untuk \"${laporan.judul}\" berhasil dicatat!",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadLaporan()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal vote: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(
                        requireContext(),
                        "Koneksi gagal",
                        Toast.LENGTH_SHORT
                    ).show()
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