package com.example.istreamapp.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.istreamapp.R
import com.example.istreamapp.data.Playlist
import com.example.istreamapp.utils.SessionManager
import com.example.istreamapp.viewmodel.PlaylistViewModel
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions

class HomeActivity : AppCompatActivity() {

    private lateinit var vm: PlaylistViewModel
    private lateinit var session: SessionManager
    private var youTubePlayer: YouTubePlayer? = null
    private var isPlayerReady = false
    private var pendingVideoId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        vm = ViewModelProvider(this)[PlaylistViewModel::class.java]
        session = SessionManager(this)

        if (session.getUser() == -1) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val youtubePlayerView = findViewById<YouTubePlayerView>(R.id.youtube_player_view)
        
        // Use default initialization for maximum compatibility
        youtubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
            override fun onReady(player: YouTubePlayer) {
                Log.d("IStreamApp", "YouTube Player is READY")
                youTubePlayer = player
                isPlayerReady = true
                
                // Play pending video if any
                pendingVideoId?.let { 
                    Log.d("IStreamApp", "Playing pending video: $it")
                    player.loadVideo(it, 0f)
                    pendingVideoId = null
                }
                
                // If we came from Playlist, play the video
                val urlFromIntent = intent.getStringExtra("VIDEO_URL")
                if (urlFromIntent != null) {
                    val videoId = extractVideoId(urlFromIntent)
                    if (videoId != null) {
                        player.loadVideo(videoId, 0f)
                    }
                    intent.removeExtra("VIDEO_URL")
                }
            }

            override fun onError(player: YouTubePlayer, error: com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants.PlayerError) {
                Log.e("IStreamApp", "Player Error: $error")
                Toast.makeText(this@HomeActivity, "Playback error: $error", Toast.LENGTH_SHORT).show()
            }
        })

        lifecycle.addObserver(youtubePlayerView)

        val urlInput = findViewById<EditText>(R.id.etUrl)

        findViewById<Button>(R.id.btnPlay).setOnClickListener {
            val url = urlInput.text.toString().trim()
            if (url.isNotEmpty()) {
                val videoId = extractVideoId(url)
                if (videoId != null) {
                    if (isPlayerReady && youTubePlayer != null) {
                        Log.d("IStreamApp", "Loading video immediately: $videoId")
                        youTubePlayer?.loadVideo(videoId, 0f)
                    } else {
                        Log.d("IStreamApp", "Queueing video: $videoId (Ready: $isPlayerReady)")
                        pendingVideoId = videoId
                        Toast.makeText(this, "Player is starting, please wait...", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Invalid YouTube URL format", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please enter a YouTube URL", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            val url = urlInput.text.toString().trim()
            if (extractVideoId(url) != null) {
                vm.addVideo(Playlist(userId = session.getUser(), videoUrl = url))
                Toast.makeText(this, "Added to playlist", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Invalid YouTube URL", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnPlaylist).setOnClickListener {
            startActivity(Intent(this, PlaylistActivity::class.java))
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            session.logout()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun extractVideoId(url: String): String? {
        if (url.isBlank()) return null
        
        return try {
            when {
                url.contains("v=") -> url.substringAfter("v=").substringBefore("&")
                url.contains("youtu.be/") -> url.substringAfterLast("youtu.be/").substringBefore("?").substringBefore("&")
                url.contains("embed/") -> url.substringAfter("embed/").substringBefore("?").substringBefore("&")
                url.contains("shorts/") -> url.substringAfter("shorts/").substringBefore("?").substringBefore("&")
                url.length == 11 && !url.contains("/") -> url
                else -> null
            }
        } catch (e: Exception) {
            null
        }?.takeIf { it.length == 11 }
    }
}