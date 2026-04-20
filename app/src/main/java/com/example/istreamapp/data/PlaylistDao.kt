package com.example.istreamapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PlaylistDao {

    @Insert
    suspend fun insert(playlist: Playlist)

    @Query("SELECT * FROM playlist WHERE userId = :userId")
    suspend fun getUserPlaylist(userId: Int): List<Playlist>
}