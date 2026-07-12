package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val gender: String = "여성", // 남성, 여성, 기타
    val ageGroup: String = "20대", // 10대, 20대, 30대, 40대 이상
    val lastLocationName: String = "서울",
    val lastLatitude: Double = 37.5665,
    val lastLongitude: Double = 126.9780,
    val themeMode: String = "LIGHT" // SYSTEM, LIGHT, DARK
)

@Entity(tableName = "saved_styles")
data class SavedStyleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val gender: String, // 남성, 여성, 공용
    val ageGroup: String, // 10대, 20대, 30대, 40대 이상, 전체
    val tempMin: Float,
    val tempMax: Float,
    val top: String,
    val bottom: String,
    val outer: String = "",
    val footwear: String = "",
    val accessory: String = "",
    val description: String = "",
    val isCustom: Boolean = false // 사용자가 직접 추가했는지 여부
)

@Entity(tableName = "outfit_posts")
data class OutfitPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // YYYY-MM-DD
    val temperature: Float,
    val weatherDescription: String,
    val top: String,
    val bottom: String,
    val outer: String = "",
    val footwear: String = "",
    val accessory: String = "",
    val memo: String = "",
    val satisfaction: Int = 5, // 1 to 5 stars
    val timestamp: Long = System.currentTimeMillis()
)
