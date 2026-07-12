package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfileFlow(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)
}

@Dao
interface SavedStyleDao {
    @Query("SELECT * FROM saved_styles ORDER BY id DESC")
    fun getAllStylesFlow(): Flow<List<SavedStyleEntity>>

    @Query("SELECT * FROM saved_styles ORDER BY id DESC")
    suspend fun getAllStyles(): List<SavedStyleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStyle(style: SavedStyleEntity)

    @Delete
    suspend fun deleteStyle(style: SavedStyleEntity)

    @Query("DELETE FROM saved_styles WHERE id = :id")
    suspend fun deleteStyleById(id: Int)
}

@Dao
interface OutfitPostDao {
    @Query("SELECT * FROM outfit_posts ORDER BY timestamp DESC")
    fun getAllPostsFlow(): Flow<List<OutfitPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: OutfitPostEntity)

    @Delete
    suspend fun deletePost(post: OutfitPostEntity)

    @Query("DELETE FROM outfit_posts WHERE id = :id")
    suspend fun deletePostById(id: Int)
}
