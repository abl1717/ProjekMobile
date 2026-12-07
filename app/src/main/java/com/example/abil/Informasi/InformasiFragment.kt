package com.example.abil.Informasi

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.abil.R
import com.example.abil.databinding.FragmentInformasiBinding

class InformasiFragment : Fragment() {
    private var _binding: FragmentInformasiBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInformasiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup Toolbar
        val appCompatActivity = requireActivity() as AppCompatActivity
        appCompatActivity.setSupportActionBar(binding.toolbar)
        appCompatActivity.supportActionBar?.apply {
            title = "Papan Informasi"
        }

        // Urutkan data berdasarkan tanggal terbaru
        val sortedData = InformasiData.listInformasi.sortedByDescending { it.date }

        // 1. Set Data Highlight (Item terbaru)
        if (sortedData.isNotEmpty()) {
            val highlightData = sortedData.first()
            binding.txtJudulHighlight.text = highlightData.title
            binding.txtTanggalHighlight.text = highlightData.date

            Glide.with(this)
                .load(highlightData.imageUrl)
                .placeholder(R.drawable.suaradesalogo)
                .error(R.drawable.suaradesalogo)
                .into(binding.imgHighlight)

            val bukaDetailHighlight = View.OnClickListener {
                val intent = Intent(requireContext(), DetailInformasiActivity::class.java).apply {
                    putExtra("TITLE", highlightData.title)
                    putExtra("DESC", highlightData.desc)
                    putExtra("DATE", highlightData.date)
                    putExtra("IMAGE_URL", highlightData.imageUrl)
                }
                startActivity(intent)
            }

            binding.cardHighlight.setOnClickListener(bukaDetailHighlight)
            binding.imgHighlight.setOnClickListener(bukaDetailHighlight)
        }

        // 2. Set Data Info Terkini (Sisa data setelah highlight)
        val rvData = sortedData.drop(1)

        binding.rvInfoTerkini.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )
        binding.rvInfoTerkini.adapter = InformasiAdapter(requireContext(), rvData)

        // 3. Tombol Lihat Semua -> Buka SemuaInformasiActivity
        binding.txtLihatSemua.setOnClickListener {
            startActivity(Intent(requireContext(), SemuaInformasiActivity::class.java))
        }
    }

    override fun onDestroyView() {
        binding.rvInfoTerkini.adapter = null
        _binding = null
        super.onDestroyView()
    }
}