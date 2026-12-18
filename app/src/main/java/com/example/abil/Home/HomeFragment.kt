package com.example.abil.Home

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.abil.Informasi.InformasiAdapter
import com.example.abil.Informasi.InformasiFragment
import com.example.abil.Informasi.InformasiModel
import com.example.abil.Laporan.LaporanFragment
import com.example.abil.R
import com.example.abil.data.api.RetrofitClient
import com.example.abil.databinding.FragmentHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val timeHandler = Handler(Looper.getMainLooper())
    private var timeRunnable: Runnable? = null

    private var dataPengumuman: List<InformasiModel> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        aturSapaanPengguna()
        aturFotoProfil()
        aturRecyclerView()
        startClock()
        muatPengumuman()
        aturNavigasi()
    }

    // Menampilkan nama pengguna
    private fun aturSapaanPengguna() {
        val sharedPref = requireContext().getSharedPreferences(
            "user_pref",
            MODE_PRIVATE
        )

        val username = requireActivity().intent.getStringExtra("username")
            ?: sharedPref.getString("username", "Warga")
            ?: "Warga"

        binding.txtUsername.text = "Halo, $username!"
    }

    // Menampilkan foto profil
    private fun aturFotoProfil() {
        Glide.with(this)
            .load("https://i.pravatar.cc/150?img=12")
            .placeholder(R.drawable.suaradesalogo)
            .error(R.drawable.suaradesalogo)
            .into(binding.imgProfile)
    }

    // Menyiapkan daftar pengumuman
    private fun aturRecyclerView() {
        binding.rvPengumumanHome.layoutManager =
            LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )

        binding.rvPengumumanHome.setHasFixedSize(true)
        binding.rvPengumumanHome.isNestedScrollingEnabled = false

        binding.rvPengumumanHome.adapter =
            InformasiAdapter(requireContext(), emptyList())
    }

    // Mengambil pengumuman langsung dari Supabase
    private fun muatPengumuman() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.informasiService.getInformasi(
                    RetrofitClient.API_KEY
                )

                if (_binding == null) return@launch

                dataPengumuman = response
                    .map { informasi ->
                        InformasiModel(
                            title = informasi.judul,
                            desc = informasi.deskripsi,
                            date = informasi.tanggal,
                            imageUrl = informasi.gambar.orEmpty()
                        )
                    }
                    .sortedByDescending { it.date }

                binding.rvPengumumanHome.adapter =
                    InformasiAdapter(
                        requireContext(),
                        dataPengumuman
                    )

            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(
                        requireContext(),
                        "Pengumuman gagal dimuat: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Jam dan tanggal real-time
    private fun startClock() {
        val timeFormat = SimpleDateFormat(
            "HH:mm",
            Locale("id", "ID")
        )

        val dateFormat = SimpleDateFormat(
            "EEEE, dd MMM yyyy",
            Locale("id", "ID")
        )

        timeRunnable = object : Runnable {
            override fun run() {
                if (_binding == null) return

                val currentTime = Date()

                binding.txtJam.text = timeFormat.format(currentTime)
                binding.txtTgl.text = dateFormat.format(currentTime)

                timeHandler.postDelayed(this, 60000)
            }
        }

        timeRunnable?.let {
            timeHandler.post(it)
        }
    }

    // Navigasi tombol beranda
    private fun aturNavigasi() {

        // Tombol buat laporan baru
        binding.btnLaporBeranda.setOnClickListener {
            val laporanFragment = LaporanFragment()

            laporanFragment.arguments = Bundle().apply {
                putInt("TARGET_TAB", 1)
            }

            pindahFragment(
                laporanFragment,
                R.id.btnLaporBeranda
            )
        }

        // Menu laporan
        binding.btnLaporRound.setOnClickListener {
            pindahFragment(
                LaporanFragment(),
                R.id.btnLaporRound
            )
        }

        // Menu informasi
        binding.btnInfoRound.setOnClickListener {
            pindahFragment(
                InformasiFragment(),
                R.id.btnInfoRound
            )
        }

        // Menu vote
        binding.btnVoteRound.setOnClickListener {
            pindahFragment(
                LaporanFragment(),
                R.id.btnVoteRound
            )
        }
    }

    // Mengganti fragment dan memperbarui Bottom Navigation
    private fun pindahFragment(
        fragment: Fragment,
        bottomNavId: Int
    ) {
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_container,
                fragment
            )
            .addToBackStack(null)
            .commit()

        requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottom_nav)
            ?.selectedItemId = bottomNavId
    }

    override fun onDestroyView() {
        timeRunnable?.let {
            timeHandler.removeCallbacks(it)
        }

        binding.rvPengumumanHome.adapter = null

        _binding = null
        super.onDestroyView()
    }
}
