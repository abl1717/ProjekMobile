
package com.example.abil.Admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.abil.R
import com.example.abil.data.model.Informasi
import com.example.abil.databinding.ItemAddInformasiBinding

class AdminInformasiAdapter(
    private val onEdit: (Informasi) -> Unit,
    private val onDelete: (Informasi) -> Unit
) : RecyclerView.Adapter<AdminInformasiAdapter.InformasiViewHolder>() {

    // Menyimpan daftar informasi yang akan ditampilkan.
    private val items = mutableListOf<Informasi>()

    // Menyimpan View Binding untuk setiap item informasi.
    inner class InformasiViewHolder(
        val binding: ItemAddInformasiBinding
    ) : RecyclerView.ViewHolder(binding.root)

    // Membuat tampilan item informasi dari file XML.
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): InformasiViewHolder {
        val binding = ItemAddInformasiBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return InformasiViewHolder(binding)
    }

    // Mengisi tampilan item dengan data informasi.
    override fun onBindViewHolder(
        holder: InformasiViewHolder,
        position: Int
    ) {
        val item = items[position]

        with(holder.binding) {
            tvJudulItemInformasi.text = item.judul
            tvTanggalItemInformasi.text = item.tanggal
            tvDeskripsiItemInformasi.text = item.deskripsi

            // Menampilkan gambar informasi menggunakan Glide.
            Glide.with(imgItemInformasi)
                .load(item.gambar)
                .placeholder(R.drawable.suaradesalogo)
                .error(R.drawable.suaradesalogo)
                .centerCrop()
                .into(imgItemInformasi)

            // Menjalankan aksi edit ketika tombol ditekan.
            btnEditItemInformasi.setOnClickListener {
                onEdit(item)
            }

            // Menjalankan aksi hapus ketika tombol ditekan.
            btnHapusItemInformasi.setOnClickListener {
                onDelete(item)
            }
        }
    }

    // Mengembalikan jumlah item informasi dalam daftar.
    override fun getItemCount(): Int = items.size

    // Memperbarui daftar informasi dan menyegarkan RecyclerView.
    fun submitList(data: List<Informasi>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }
}
