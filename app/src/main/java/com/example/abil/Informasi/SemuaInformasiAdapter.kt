package com.example.abil.Informasi

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.abil.R
import com.example.abil.databinding.ItemSemuaInformasiBinding

class SemuaInformasiAdapter(
    private val context: Context,
    private val infoList: List<InformasiModel>
) : RecyclerView.Adapter<SemuaInformasiAdapter.SemuaInfoViewHolder>() {

    inner class SemuaInfoViewHolder(val binding: ItemSemuaInformasiBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SemuaInfoViewHolder {
        val binding = ItemSemuaInformasiBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SemuaInfoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SemuaInfoViewHolder, position: Int) {
        val item = infoList[position]

        holder.binding.txtJudulSemuaInfo.text = item.title
        holder.binding.txtTanggalSemuaInfo.text = item.date
        holder.binding.txtRingkasanSemuaInfo.text = item.desc

        Glide.with(context)
            .load(item.imageUrl)
            .placeholder(R.drawable.suaradesalogo)
            .error(R.drawable.suaradesalogo)
            .into(holder.binding.imgSemuaInfo)

        holder.binding.root.setOnClickListener {
            val intent = Intent(context, DetailInformasiActivity::class.java).apply {
                putExtra("TITLE", item.title)
                putExtra("DESC", item.desc)
                putExtra("DATE", item.date)
                putExtra("IMAGE_URL", item.imageUrl)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = infoList.size
}