package com.veltix.praktikum7

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private lateinit var adapter: FilmAdapter
    private lateinit var progress: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var tvSession: TextView
    private lateinit var btnLoad: Button
    private lateinit var btnLogout: Button
    private val films = mutableListOf<Film>()
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiClient.init(this)
        session = SessionManager(this)

        // Tanpa token, layar login dibuka lebih dulu.
        if (!session.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        progress = findViewById(R.id.progress)
        tvStatus = findViewById(R.id.tvStatus)
        tvSession = findViewById(R.id.tvSession)
        btnLoad = findViewById(R.id.btnLoad)
        btnLogout = findViewById(R.id.btnLogout)

        adapter = FilmAdapter(this, films)
        tvSession.text = "Masuk sebagai ${session.name()}"

        val listView = findViewById<ListView>(R.id.listFilm)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra(DetailActivity.EXTRA_ID, films[position].id)
            startActivity(intent)
        }

        btnLoad.setOnClickListener { loadFilms() }
        btnLogout.setOnClickListener { logout() }

        loadFilms()
    }

    private fun loadFilms() {
        progress.visibility = View.VISIBLE
        btnLoad.isEnabled = false
        tvStatus.text = "Memuat data film..."

        lifecycleScope.launch {
            try {
                // /films bersifat publik: token yang dicabut tetap dijawab 200.
                // Karena itu sesi diperiksa lebih dulu ke endpoint terlindungi.
                ApiClient.filmApi.me()
                val response = ApiClient.filmApi.getFilms(LIMIT, 0)
                val payload = response.data
                if (response.success && payload != null) {
                    films.clear()
                    films.addAll(payload.items)
                    adapter.notifyDataSetChanged()
                    val total = payload.total
                    tvStatus.text = "Menampilkan ${payload.items.size} dari $total film"
                } else {
                    tvStatus.text = response.message
                }
            } catch (e: HttpException) {
                if (e.code() == 401) {
                    // Token dicabut di server: sesi lokal dibuang.
                    Log.w("Film", "Sesi berakhir, kembali ke layar login")
                    session.clear()
                    startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                    finish()
                } else {
                    tvStatus.text = "Gagal memuat daftar (kode ${e.code()})"
                }
            } catch (e: IOException) {
                tvStatus.text = "Tidak dapat terhubung ke server"
                Log.e("Film", "Gagal memuat daftar", e)
            } finally {
                progress.visibility = View.GONE
                btnLoad.isEnabled = true
            }
        }
    }

    private fun logout() {
        lifecycleScope.launch {
            try {
                ApiClient.filmApi.logout()
            } catch (e: IOException) {
                Log.w("Login", "Logout server gagal, salinan lokal tetap dihapus", e)
            }
            session.clear()
            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            finish()
        }
    }

    companion object {
        private const val LIMIT = 20
    }
}