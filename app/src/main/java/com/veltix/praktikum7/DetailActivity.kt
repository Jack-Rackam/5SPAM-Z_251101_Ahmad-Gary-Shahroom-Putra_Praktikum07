package com.veltix.praktikum7

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil3.load
import coil3.request.error
import coil3.request.placeholder
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class DetailActivity : AppCompatActivity() {
    private lateinit var progress: ProgressBar
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        ApiClient.init(this)

        progress = findViewById(R.id.progress)
        tvStatus = findViewById(R.id.tvStatus)

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        loadDetail(intent.getIntExtra(EXTRA_ID, -1))
    }

    private fun loadDetail(id: Int) {
        if (id <= 0) {
            tvStatus.text = "Id film tidak valid"
            progress.visibility = View.GONE
            return
        }

        progress.visibility = View.VISIBLE
        tvStatus.text = "Memuat detail film..."

        lifecycleScope.launch {
            try {
                val response = ApiClient.filmApi.getFilm(id)
                val film = response.data
                if (response.success && film != null) {
                    tvStatus.text = ""
                    show(film)
                } else {
                    tvStatus.text = response.message
                }
            } catch (e: HttpException) {
                tvStatus.text = if (e.code() == 404) {
                    "Film tidak ditemukan"
                } else {
                    "Gagal memuat detail (kode ${e.code()})"
                }
            } catch (e: IOException) {
                tvStatus.text = "Tidak dapat terhubung ke server"
                Log.e("Film", "Gagal memuat detail id=$id", e)
            } finally {
                progress.visibility = View.GONE
            }
        }
    }

    private fun show(film: Film) {
        val info = listOfNotNull(
            film.year?.toString(),
            film.runtime?.let { "$it menit" },
            if (film.rating > 0) "Rating ${film.rating}" else null
        ).joinToString(" • ")

        findViewById<TextView>(R.id.tvTitle).text = film.title
        findViewById<TextView>(R.id.tvInfo).text = info
        findViewById<TextView>(R.id.tvCategories).text =
            film.categories.joinToString(", ") { it.name }
        findViewById<TextView>(R.id.tvTagline).text = film.tagline.orEmpty()
        findViewById<TextView>(R.id.tvOverview).text =
            film.overview?.takeIf { it.isNotBlank() } ?: "Sinopsis belum tersedia"

        findViewById<ImageView>(R.id.ivPoster).load(film.posterUrl) {
            placeholder(android.R.drawable.ic_menu_gallery)
            error(android.R.drawable.ic_menu_gallery)
        }
    }

    companion object {
        const val EXTRA_ID = "extra_id"
    }
}