package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CreatorDao {
    @Query("SELECT * FROM creators ORDER BY name ASC")
    fun getAllCreators(): Flow<List<Creator>>

    @Query("SELECT * FROM creators WHERE isSubscribed = 1 ORDER BY name ASC")
    fun getSubscribedCreators(): Flow<List<Creator>>

    @Query("SELECT * FROM creators WHERE id = :id LIMIT 1")
    suspend fun getCreatorById(id: String): Creator?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreator(creator: Creator)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreators(creators: List<Creator>)

    @Query("UPDATE creators SET isSubscribed = :isSubscribed WHERE id = :id")
    suspend fun updateSubscription(id: String, isSubscribed: Boolean)

    @Query("UPDATE creators SET videoCount = :videoCount, lastChecked = :lastChecked WHERE id = :id")
    suspend fun updateSpecs(id: String, videoCount: Int, lastChecked: Long)

    @Delete
    suspend fun deleteCreator(creator: Creator)

    @Query("DELETE FROM creators WHERE id = :id")
    suspend fun deleteCreatorById(id: String)
}

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos ORDER BY uploadTimestamp DESC")
    fun getAllVideos(): Flow<List<Video>>

    @Query("SELECT * FROM videos WHERE creatorId = :creatorId ORDER BY uploadTimestamp DESC")
    fun getVideosByCreator(creatorId: String): Flow<List<Video>>

    @Query("SELECT * FROM videos WHERE isNew = 1 ORDER BY uploadTimestamp DESC")
    fun getNewVideos(): Flow<List<Video>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: Video)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<Video>)

    @Query("UPDATE videos SET isNew = 0 WHERE id = :id")
    suspend fun markVideoAsRead(id: String)

    @Query("UPDATE videos SET isNew = 0")
    suspend fun markAllVideosAsRead()

    @Query("DELETE FROM videos WHERE creatorId = :creatorId")
    suspend fun deleteVideosByCreator(creatorId: String)
}

@Dao
interface AlertDao {
    @Query("SELECT * FROM alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<AlertLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertLog)

    @Query("UPDATE alerts SET isRead = 1 WHERE id = :id")
    suspend fun markAlertAsRead(id: Int)

    @Query("DELETE FROM alerts")
    suspend fun clearAllAlerts()
}
