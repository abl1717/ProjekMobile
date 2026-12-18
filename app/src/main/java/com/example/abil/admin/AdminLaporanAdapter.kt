
package com.example.abil.Admin

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.abil.R
import com.example.abil.data.model.Laporan
import com.example.abil.databinding.ItemAdminLaporanBinding

class AdminLaporanAdapter(
    private val onUbahStatus: (Laporan) -> Unit,
    private val onHapus: (Laporan) -> Unit
) : RecyclerView.Adapter<AdminLaporanAdapter.LaporanViewHolder>() {

    // Menyimpan daftar laporan yang ditampilkan.
    private val items = mutableListOf<Laporan>()

    // Menyimpan pasangan NIK dan nama pelapor.
    private var daftarNamaPelapor: Map<String, String> = emptyMap()

    // Menyimpan View Binding untuk setiap item laporan.
    inner class LaporanViewHolder(
        val binding: ItemAdminLaporanBinding
    ) : RecyclerView.ViewHolder(binding.root)

    // Membuat tampilan item laporan dari file XML.
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): LaporanViewHolder {

        val binding = ItemAdminLaporanBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return LaporanViewHolder(binding)
    }

    // Mengisi tampilan item dengan data laporan.
    override fun onBindViewHolder(
        holder: LaporanViewHolder,
        position: Int
    ) {

        val item = items[position]

        with(holder.binding) {

            // Menampilkan judul, deskripsi, dan tanggal laporan.
            tvJudulLaporanAdmin.text = item.judul
            tvDeskripsiLaporanAdmin.text = item.messageText
            tvTanggalLaporanAdmin.text =
                "Tanggal laporan: ${item.date}"

            // Menampilkan nama dan NIK pelapor.
            val nikPelapor = item.nik

            if (nikPelapor.isNullOrBlank()) {
                tvNamaPelaporAdmin.text = "Pelapor belum tercatat"
                tvNikPelaporAdmin.text = "NIK: -"
            } else {
                tvNamaPelaporAdmin.text =
                    daftarNamaPelapor[nikPelapor]
                        ?: "Nama warga tidak ditemukan"

                tvNikPelaporAdmin.text = "NIK: $nikPelapor"
            }

            // Menampilkan status laporan dengan huruf kapital.
            tvStatusLaporanAdmin.text = item.status.uppercase()

            // Menentukan warna berdasarkan status laporan.
            val (background, foreground) = when (
                item.status.lowercase()
            ) {
                "diterima" ->
                    0xFFFFF0DC.toInt() to 0xFF9A6428.toInt()

                "diverifikasi" ->
                    0xFFE5F0FF.toInt() to 0xFF2864A5.toInt()

                "diproses" ->
                    0xFFFFF5D9.toInt() to 0xFF947016.toInt()

                "selesai" ->
                    0xFFE3F5E8.toInt() to 0xFF287343.toInt()

                else ->
                    0xFFEEEEEE.toInt() to 0xFF555555.toInt()
            }

            // Menerapkan warna latar dan teks pada status.
            tvStatusLaporanAdmin.backgroundTintList =
                ColorStateList.valueOf(background)

            tvStatusLaporanAdmin.setTextColor(foreground)

            // Menampilkan foto laporan menggunakan Glide.
            Glide.with(imgFotoLaporanAdmin)
                .load(item.avatarUrl)
                .placeholder(R.drawable.suaradesalogo)
                .error(R.drawable.suaradesalogo)
                .centerCrop()
                .into(imgFotoLaporanAdmin)

            // Menjalankan aksi ubah status ketika tombol ditekan.
            btnUbahStatusLaporan.setOnClickListener {
                onUbahStatus(item)
            }

            // Menjalankan aksi hapus ketika tombol ditekan.
            btnHapusLaporanAdmin.setOnClickListener {
                onHapus(item)
            }
        }
    }

    // Mengembalikan jumlah laporan dalam daftar.
    override fun getItemCount(): Int = items.size

    // Memperbarui daftar laporan dan nama pelapor.
    fun submitList(
        data: List<Laporan>,
        namaPelapor: Map<String, String>
    ) {
        items.clear()
        items.addAll(data)

        daftarNamaPelapor = namaPelapor

        // Memperbarui tampilan RecyclerView.
        notifyDataSetChanged()
    }
}
