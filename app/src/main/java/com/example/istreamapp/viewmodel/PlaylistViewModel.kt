package com.example.istreamapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.istreamapp.data.AppDatabase
import com.example.istreamapp.data.Playlist
import com.example.istreamapp.repository.PlaylistRepository
import kotlinx.coroutines.launch

class PlaylistViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: PlaylistRepository

    init {
        val dao = AppDatabase.getDatabase(application).playlistDao()
        repo = PlaylistRepository(dao)
    }

    fun addVideo(playlist: Playlist) = viewModelScope.launch {
        repo.addVideo(playlist)
    }

    suspend fun getPlaylist(userId: Int): List<Playlist> {
        return repo.getPlaylist(userId)
    }
}