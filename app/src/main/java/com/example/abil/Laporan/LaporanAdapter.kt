package com.example.abil.Laporan

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.abil.R
import com.example.abil.data.model.Laporan
import com.example.abil.databinding.ItemLaporanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class LaporanAdapter(
    private val context: Context,
    private val onVoteClick: (Laporan) -> Unit
) : RecyclerView.Adapter<LaporanAdapter.LaporanViewHolder>() {

    private val items = mutableListOf<Laporan>()

    inner class LaporanViewHolder(val binding: ItemLaporanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LaporanViewHolder {
        val binding = ItemLaporanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LaporanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LaporanViewHolder, position: Int) {
        val data = items[position]

        holder.binding.txtJudul.text = data.judul
        holder.binding.txtStatus.text = data.status
        holder.binding.txtDukungan.text = "${data.dukungan} Dukungan"

        Glide.with(context)
            .load(data.avatarUrl)
            .into(holder.binding.imgLapor)

        val btnVote = holder.binding.btnVote
        if (data.isVoted) {
            btnVote.isEnabled = false
            btnVote.text = "Didukung"
            btnVote.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#BDBDBD"))
            btnVote.setTextColor(Color.parseColor("#616161"))
            btnVote.iconTint = ColorStateList.valueOf(Color.parseColor("#616161"))
        } else {
            btnVote.isEnabled = true
            btnVote.text = "Vote"
            val greenColor = ContextCompat.getColor(context, R.color.heritageGreen)
            btnVote.backgroundTintList = ColorStateList.valueOf(greenColor)
            btnVote.setTextColor(Color.WHITE)
            btnVote.iconTint = ColorStateList.valueOf(Color.WHITE)
        }

        // Aksi Klik Seluruh Kartu (Ke Detail)
        holder.binding.root.setOnClickListener {
            val intent = Intent(context, LaporanActivity::class.java).apply {
                putExtra("ID", data.id)
                putExtra("JUDUL", data.judul)
                putExtra("MESSAGE", data.messageText)
                putExtra("AVATAR_URL", data.avatarUrl)
                putExtra("DATE", data.date)
                putExtra("STATUS", data.status)
                putExtra("DUKUNGAN", data.dukungan)
                putExtra("IS_VOTED", data.isVoted)
            }
            context.startActivity(intent)
        }

        btnVote.setOnClickListener {
            if (!data.isVoted) {
                MaterialAlertDialogBuilder(context)
                    .setTitle("Konfirmasi Dukungan")
                    .setMessage("Yakin ingin memberi dukungan untuk \"${data.judul}\"? Vote hanya dapat dilakukan 1 kali dan tidak dapat dibatalkan.")
                    .setPositiveButton("Ya, Dukung") { _, _ ->
                        onVoteClick(data)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateLaporan(newLaporan: List<Laporan>) {
        items.clear()
        items.addAll(newLaporan)
        notifyDataSetChanged()
    }
}