package com.example.abil.Informasi

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.abil.R
import com.example.abil.data.api.RetrofitClient
import com.example.abil.databinding.FragmentInformasiBinding
import kotlinx.coroutines.launch

class InformasiFragment : Fragment() {
    private var _binding: FragmentInformasiBinding? = null
    private val binding get() = _binding!!
    private var dataInfo: List<InformasiModel> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInformasiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbar)
        activity.supportActionBar?.title = "Papan Informasi"
        binding.rvInfoTerkini.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.txtLihatSemua.setOnClickListener { startActivity(Intent(requireContext(), SemuaInformasiActivity::class.java)) }
        muatInformasi()
    }

    override fun onResume() { super.onResume(); if (_binding != null) muatInformasi() }

    private fun muatInformasi() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val remote = RetrofitClient.informasiService.getInformasi(RetrofitClient.API_KEY)
                if (_binding == null) return@launch
                dataInfo = remote.map { InformasiModel(it.judul, it.deskripsi, it.tanggal, it.gambar ?: "") }
                    .sortedByDescending { it.date }
                tampilkanInformasi()
            } catch (_: Exception) {
                if (_binding != null) Toast.makeText(requireContext(), "Informasi belum dapat dimuat. Periksa koneksi.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun tampilkanInformasi() {
        if (dataInfo.isEmpty()) {
            binding.txtJudulHighlight.text = "Belum ada informasi"
            binding.txtTanggalHighlight.text = "Informasi desa akan tampil di sini"
            binding.rvInfoTerkini.adapter = InformasiAdapter(requireContext(), emptyList())
            return
        }
        val highlight = dataInfo.first()
        binding.txtJudulHighlight.text = highlight.title
        binding.txtTanggalHighlight.text = highlight.date
        Glide.with(this).load(highlight.imageUrl).placeholder(R.drawable.suaradesalogo).error(R.drawable.suaradesalogo).into(binding.imgHighlight)
        val bukaDetail = View.OnClickListener {
            startActivity(Intent(requireContext(), DetailInformasiActivity::class.java).apply {
                putExtra("TITLE", highlight.title); putExtra("DESC", highlight.desc)
                putExtra("DATE", highlight.date); putExtra("IMAGE_URL", highlight.imageUrl)
            })
        }
        binding.cardHighlight.setOnClickListener(bukaDetail)
        binding.imgHighlight.setOnClickListener(bukaDetail)
        binding.rvInfoTerkini.adapter = InformasiAdapter(requireContext(), dataInfo.drop(1))
    }

    override fun onDestroyView() { binding.rvInfoTerkini.adapter = null; _binding = null; super.onDestroyView() }
}
