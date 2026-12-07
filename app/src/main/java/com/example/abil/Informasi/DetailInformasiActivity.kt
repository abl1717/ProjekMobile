package com.example.abil.Informasi

import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.abil.R
import com.example.abil.databinding.ActivityDetailInformasiBinding

class DetailInformasiActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailInformasiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailInformasiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Detail Informasi"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        val title = intent.getStringExtra("TITLE") ?: "-"
        val desc = intent.getStringExtra("DESC") ?: "-"
        val date = intent.getStringExtra("DATE") ?: "-"
        val imageUrl = intent.getStringExtra("IMAGE_URL") ?: ""

        binding.txtJudulDetail.text = title
        binding.txtDescDetail.text = desc
        binding.txtTanggalDetail.text = date

        Glide.with(this)
            .load(imageUrl)
            .placeholder(R.drawable.suaradesalogo)
            .error(R.drawable.suaradesalogo)
            .into(binding.imgDetailInfo)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}