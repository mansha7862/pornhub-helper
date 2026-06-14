package com.example.data.repository

import com.example.data.database.Creator
import com.example.data.database.Video
import com.example.data.database.AlertLog
import com.example.data.database.CreatorDao
import com.example.data.database.VideoDao
import com.example.data.database.AlertDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.random.Random

class CreatorRepository(
    private val creatorDao: CreatorDao,
    private val videoDao: VideoDao,
    private val alertDao: AlertDao
) {
    val allCreators: Flow<List<Creator>> = creatorDao.getAllCreators()
    val subscribedCreators: Flow<List<Creator>> = creatorDao.getSubscribedCreators()
    val allVideos: Flow<List<Video>> = videoDao.getAllVideos()
    val allAlerts: Flow<List<AlertLog>> = alertDao.getAllAlerts()

    suspend fun prepopulateIfNeeded() {
        val current = creatorDao.getAllCreators().first()
        if (current.isEmpty()) {
            val presets = listOf(
                Creator(
                    id = "angelawhite",
                    name = "Angela White",
                    avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                    subscribers = "12.2M",
                    videoCount = 456,
                    verified = true,
                    isSubscribed = true,
                    category = "Popular"
                ),
                Creator(
                    id = "evaelfie",
                    name = "Eva Elfie",
                    avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                    subscribers = "8.8M",
                    videoCount = 212,
                    verified = true,
                    isSubscribed = true,
                    category = "Verified"
                ),
                Creator(
                    id = "sweetiefox",
                    name = "Sweetie Fox",
                    avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150",
                    subscribers = "7.4M",
                    videoCount = 184,
                    verified = true,
                    isSubscribed = false,
                    category = "Verified"
                ),
                Creator(
                    id = "lanarhoades",
                    name = "Lana Rhoades",
                    avatarUrl = "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=150",
                    subscribers = "15.1M",
                    videoCount = 112,
                    verified = true,
                    isSubscribed = false,
                    category = "Popular"
                ),
                Creator(
                    id = "jordielnino",
                    name = "Jordi El Nino Polla",
                    avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                    subscribers = "14.2M",
                    videoCount = 524,
                    verified = true,
                    isSubscribed = false,
                    category = "Male Stars"
                ),
                Creator(
                    id = "manuelferrara",
                    name = "Manuel Ferrara",
                    avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                    subscribers = "11.1M",
                    videoCount = 834,
                    verified = true,
                    isSubscribed = false,
                    category = "Male Stars"
                ),
                Creator(
                    id = "melody_marks",
                    name = "Melody Marks",
                    avatarUrl = "https://images.unsplash.com/photo-1554151228-14d9def656e4?w=150",
                    subscribers = "5.3M",
                    videoCount = 98,
                    verified = true,
                    isSubscribed = false,
                    category = "Verified"
                )
            )
            creatorDao.insertCreators(presets)

            // Let's add 2 initial videos from the subscribed creators so the list has data initially
            val initialVideos = listOf(
                Video(
                    id = "ang_vid_1",
                    creatorId = "angelawhite",
                    creatorName = "Angela White",
                    title = "EXCLUSIVE Summer Vlog: Behind the Scenes & Photoshoot Details!",
                    duration = "14:22",
                    views = "450K",
                    rating = "98%",
                    uploadTimestamp = System.currentTimeMillis() - 7200000, // 2 hours ago
                    videoUrl = "https://www.pornhub.com/model/angela-white",
                    isNew = false
                ),
                Video(
                    id = "eva_vid_1",
                    creatorId = "evaelfie",
                    creatorName = "Eva Elfie",
                    title = "Q&A Time: Answering Your Juiciest Fan Assumptions Honestly 💖",
                    duration = "18:45",
                    views = "280K",
                    rating = "99%",
                    uploadTimestamp = System.currentTimeMillis() - 36000000, // 10 hours ago
                    videoUrl = "https://www.pornhub.com/model/eva-elfie",
                    isNew = false
                )
            )
            videoDao.insertVideos(initialVideos)
        }
    }

    suspend fun insertCreator(creator: Creator) = creatorDao.insertCreator(creator)

    suspend fun deleteCreatorById(id: String) {
        creatorDao.deleteCreatorById(id)
        videoDao.deleteVideosByCreator(id)
    }

    suspend fun updateSubscription(id: String, isSubscribed: Boolean) {
        creatorDao.updateSubscription(id, isSubscribed)
    }

    suspend fun markVideoAsRead(id: String) = videoDao.markVideoAsRead(id)

    suspend fun markAllVideosAsRead() = videoDao.markAllVideosAsRead()

    suspend fun clearAlerts() = alertDao.clearAllAlerts()
    
    suspend fun markAlertAsRead(id: Int) = alertDao.markAlertAsRead(id)

    // Simulate new video upload for a random creator or a specific creator
    suspend fun simulateNewVideoUpload(creatorId: String? = null): Video? {
        val targets = if (creatorId != null) {
            val c = creatorDao.getCreatorById(creatorId)
            if (c != null) listOf(c) else emptyList()
        } else {
            creatorDao.getSubscribedCreators().first()
        }

        if (targets.isEmpty()) return null

        // Pick one creator
        val targetCreator = targets[Random.nextInt(targets.size)]

        val durationMin = Random.nextInt(8, 25)
        val durationSec = Random.nextInt(10, 60)
        val durationStr = String.format("%02d:%02d", durationMin, durationSec)

        val ratingPct = Random.nextInt(92, 100)
        val ratingStr = "$ratingPct%"

        val viewsCount = Random.nextInt(20, 200)
        val viewsStr = "${viewsCount}K"

        val titleTemplates = listOf(
            "EXCLUSIVE Vlog in Paradise: My Sunny Day Diary ✨",
            "Special Fan Milestone Event! Massive Behind the Scenes Celebration 🥂",
            "Midnight Chat & Q&A: Read the Juiciest Fan Assumptions Revealed!",
            "Tackling Spicy Truth or Dare with Top Guest Models Tour!",
            "Unboxing VIP Mystery Mail from Fans & Trying Everything On!",
            "Late Night Sneak Peek: Exclusive Studio Session Sneak Peek",
            "Behind the Camera Routine: Secret Morning Preparation Vlog"
        )
        val videoTitle = titleTemplates[Random.nextInt(titleTemplates.size)]
        val videoId = "vid_" + System.currentTimeMillis()
        val videoUrl = "https://www.pornhub.com/model/${targetCreator.id}"

        val newVideo = Video(
            id = videoId,
            creatorId = targetCreator.id,
            creatorName = targetCreator.name,
            title = videoTitle,
            duration = durationStr,
            views = viewsStr,
            rating = ratingStr,
            uploadTimestamp = System.currentTimeMillis(),
            videoUrl = videoUrl,
            isNew = true
        )

        // Insert into DB
        videoDao.insertVideo(newVideo)

        // Increment creator video count
        creatorDao.updateSpecs(targetCreator.id, targetCreator.videoCount + 1, System.currentTimeMillis())

        // Insert into alert logs
        val alert = AlertLog(
            creatorId = targetCreator.id,
            creatorName = targetCreator.name,
            videoTitle = videoTitle,
            timestamp = System.currentTimeMillis()
        )
        alertDao.insertAlert(alert)

        return newVideo
    }
}
