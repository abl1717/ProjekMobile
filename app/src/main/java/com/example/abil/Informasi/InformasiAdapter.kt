package com.example.abil.Informasi

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.abil.R
import com.example.abil.databinding.ItemInformasiBinding
import kotlin.jvm.java

class InformasiAdapter(
    private val context: Context,
    private val infoList: List<InformasiModel>
) : RecyclerView.Adapter<InformasiAdapter.InfoViewHolder>() {

    inner class InfoViewHolder(val binding: ItemInformasiBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InfoViewHolder {
        val binding =
            ItemInformasiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return InfoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InfoViewHolder, position: Int) {
        val item = infoList[position]

        holder.binding.txtJudulInfo.text = item.title
        holder.binding.txtTanggalInfo.text = item.date

        Glide.with(context)
            .load(item.imageUrl)
            .placeholder(R.drawable.suaradesalogo)
            .error(R.drawable.suaradesalogo)
            .into(holder.binding.imgInfoTerkini)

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