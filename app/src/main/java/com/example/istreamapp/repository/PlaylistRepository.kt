package com.example.istreamapp.repository

import com.example.istreamapp.data.Playlist
import com.example.istreamapp.data.PlaylistDao

class PlaylistRepository(private val dao: PlaylistDao) {

    suspend fun addVideo(playlist: Playlist) = dao.insert(playlist)

    suspend fun getPlaylist(userId: Int) =
        dao.getUserPlaylist(userId)
}