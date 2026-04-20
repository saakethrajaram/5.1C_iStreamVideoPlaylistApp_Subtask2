package com.example.istreamapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.istreamapp.R
import com.example.istreamapp.utils.SessionManager
import com.example.istreamapp.viewmodel.PlaylistViewModel
import kotlinx.coroutines.launch

class PlaylistActivity : AppCompatActivity() {

    private lateinit var vm: PlaylistViewModel
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlist)

        vm = ViewModelProvider(this)[PlaylistViewModel::class.java]
        session = SessionManager(this)

        if (session.getUser() == -1) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val listView = findViewById<ListView>(R.id.listView)

        lifecycleScope.launch {
            val data = vm.getPlaylist(session.getUser())
            val urls = data.map { it.videoUrl }

            val adapter = ArrayAdapter(this@PlaylistActivity,
                android.R.layout.simple_list_item_1, urls)

            listView.adapter = adapter

            listView.setOnItemClickListener { _, _, position, _ ->
                val intent = Intent(this@PlaylistActivity, HomeActivity::class.java)
                intent.putExtra("VIDEO_URL", urls[position])
                startActivity(intent)
            }
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            session.logout()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}