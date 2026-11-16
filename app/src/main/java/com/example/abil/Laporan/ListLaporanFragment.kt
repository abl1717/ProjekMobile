package com.example.abil.Laporan

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.abil.R
import com.example.abil.data.AppDatabase
import com.example.abil.data.entity.LaporanEntity
import com.example.abil.databinding.FragmentListLaporanBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class ListLaporanFragment : Fragment() {
    private var _binding: FragmentListLaporanBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private lateinit var adapterLaporan: LaporanAdapter

    private val messageList = mutableListOf<LaporanEntity>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListLaporanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        db = AppDatabase.getInstance(requireContext())
        // Inisialisasi RecyclerView awal
        binding.rvLaporanItems.layoutManager = LinearLayoutManager(requireContext())
        adapterLaporan = LaporanAdapter(requireContext(), messageList)
        binding.rvLaporanItems.adapter = adapterLaporan

        // Logika Filter
        binding.chipGroupLaporan.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull()
            if (selectedChipId != null) {
                val filteredData = when (selectedChipId) {
                    R.id.chipTerbaru -> messageList.sortedByDescending { it.date }
                    R.id.chipTerlama -> messageList.sortedBy { it.date }
                    else -> messageList
                }
                binding.rvLaporanItems.adapter = LaporanAdapter(requireContext(), filteredData)
            }
        }
    }

    // Ambil data terbaru dari database setiap kali Fragment tampil
    override fun onResume() {
        super.onResume()
        viewLifecycleOwner.lifecycleScope.launch {
            val dataDariDb = db.laporanDao().getAllLaporan()
            messageList.clear()
            messageList.addAll(dataDariDb)

            // Kembalikan ke adapter utama dan refresh
            binding.rvLaporanItems.adapter = adapterLaporan
            adapterLaporan.notifyDataSetChanged()
        }
    }
}