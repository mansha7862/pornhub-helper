package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.Creator
import com.example.data.database.Video
import com.example.data.database.AlertLog
import com.example.data.repository.CreatorRepository
import com.example.util.NotificationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CreatorTrackerViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = CreatorRepository(
        database.creatorDao(),
        database.videoDao(),
        database.alertDao()
    )

    // Raw databases
    val allCreators: StateFlow<List<Creator>> = repository.allCreators
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVideos: StateFlow<List<Video>> = repository.allVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAlerts: StateFlow<List<AlertLogState>> = repository.allAlerts
        .map { list ->
            list.map { alert ->
                AlertLogState(
                    id = alert.id,
                    creatorId = alert.creatorId,
                    creatorName = alert.creatorName,
                    videoTitle = alert.videoTitle,
                    timestamp = alert.timestamp,
                    isRead = alert.isRead
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog: StateFlow<Boolean> = _showAddDialog.asStateFlow()

    init {
        NotificationHelper.createNotificationChannel(application)
        viewModelScope.launch {
            repository.prepopulateIfNeeded()
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun setShowAddDialog(show: Boolean) {
        _showAddDialog.value = show
    }

    // Toggle creator track status
    fun toggleSubscription(id: String, isTracked: Boolean) {
        viewModelScope.launch {
            repository.updateSubscription(id, isTracked)
        }
    }

    // Delete creator
    fun deleteCreator(id: String) {
        viewModelScope.launch {
            repository.deleteCreatorById(id)
        }
    }

    // Add custom creator manually
    fun addCreator(name: String, username: String, category: String, subscriberCountStr: String) {
        if (name.isBlank() || username.isBlank()) return
        viewModelScope.launch {
            val formattedId = username.trim().lowercase().replace(" ", "_")
            val newCreator = Creator(
                id = formattedId,
                name = name.trim(),
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150", // preset avatar Unsplash placeholder
                subscribers = if (subscriberCountStr.isBlank()) "500K" else subscriberCountStr.trim(),
                videoCount = 12,
                verified = false,
                isSubscribed = true,
                category = category
            )
            repository.insertCreator(newCreator)
            _showAddDialog.value = false
        }
    }

    // Mark video as viewed/read
    fun markVideoAsRead(videoId: String) {
        viewModelScope.launch {
            repository.markVideoAsRead(videoId)
        }
    }

    // Mark all videos as read
    fun markAllVideosAsRead() {
        viewModelScope.launch {
            repository.markAllVideosAsRead()
        }
    }

    // Clear alert system logs
    fun clearAlertLogs() {
        viewModelScope.launch {
            repository.clearAlerts()
        }
    }

    fun markAlertAsRead(alertId: Int) {
        viewModelScope.launch {
            repository.markAlertAsRead(alertId)
        }
    }

    // Simulate Sync: look up tracked creators, select one, and simulate a "new video upload"!
    fun syncAndCheckUploads(context: Context) {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            // Simulate networking delay
            delay(1500)

            val newlyUploadedVideo = repository.simulateNewVideoUpload()
            _isRefreshing.value = false

            if (newlyUploadedVideo != null) {
                // Show standard System Toast message
                Toast.makeText(
                    context,
                    "Checked uploads: ${newlyUploadedVideo.creatorName} uploaded a new video!",
                    Toast.LENGTH_LONG
                ).show()

                // Dispatch beautiful system notification!
                NotificationHelper.showUploadNotification(
                    context = context,
                    creatorName = newlyUploadedVideo.creatorName,
                    videoTitle = newlyUploadedVideo.title,
                    videoUrl = newlyUploadedVideo.videoUrl
                )
            } else {
                Toast.makeText(
                    context,
                    "No new videos found. Make sure you are tracking at least one creator!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}

// Simple state model representing Alert logs dynamically in Kotlin
data class AlertLogState(
    val id: Int,
    val creatorId: String,
    val creatorName: String,
    val videoTitle: String,
    val timestamp: Long,
    val isRead: Boolean
)
