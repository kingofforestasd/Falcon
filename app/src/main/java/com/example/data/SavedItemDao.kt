package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedItemDao {

    @Query("SELECT * FROM saved_items WHERE section = :section ORDER BY savedAtMillis DESC, id DESC")
    fun observeBySection(section: String): Flow<List<SavedItemEntity>>

    @Query("SELECT COUNT(*) FROM saved_items WHERE section = :section")
    fun observeCountBySection(section: String): Flow<Int>

    @Query("SELECT * FROM saved_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SavedItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SavedItemEntity): Long

    @Query("UPDATE saved_items SET title = :title, description = :description, thumbnailPath = :thumbnailPath WHERE id = :id")
    suspend fun updateMetadata(id: Long, title: String, description: String, thumbnailPath: String?)

    @Query("DELETE FROM saved_items WHERE id = :id")
    suspend fun deleteById(id: Long)
}
