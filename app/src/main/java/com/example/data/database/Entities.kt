package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "creators")
data class Creator(
    @PrimaryKey val id: String, // username or slug
    val name: String,
    val avatarUrl: String,
    val subscribers: String,
    val videoCount: Int,
    val verified: Boolean = true,
    val isSubscribed: Boolean = false,
    val lastChecked: Long = System.currentTimeMillis(),
    val category: String = "Popular"
)

@Entity(tableName = "videos")
data class Video(
    @PrimaryKey val id: String, // unique video slug or compound key
    val creatorId: String,
    val creatorName: String,
    val title: String,
    val duration: String,
    val views: String,
    val rating: String,
    val uploadTimestamp: Long,
    val videoUrl: String,
    val isNew: Boolean = true
)

@Entity(tableName = "alerts")
data class AlertLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val creatorId: String,
    val creatorName: String,
    val videoTitle: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
