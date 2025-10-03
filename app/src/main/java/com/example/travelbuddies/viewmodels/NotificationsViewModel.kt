package com.example.travelbuddies.viewmodels

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.travelbuddies.R
import com.example.travelbuddies.authentication.UserSession
import com.example.travelbuddies.model.entities.Notification
import com.example.travelbuddies.model.entities.User
import com.example.travelbuddies.model.repo.NotificationModel
import com.example.travelbuddies.model.repo.UserModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val notificationModel: NotificationModel,
    private val userModel: UserModel,
) : ViewModel() {

    val notificationChips = notificationModel.notificationChips
    val selectedTags = mutableStateListOf<String>()

    val currentLoggedUser = UserSession.getInstance().currentDbUser

    private val _filteredNotifications = MutableStateFlow<List<Notification>>(emptyList())
    val filteredNotifications: StateFlow<List<Notification>> = _filteredNotifications.asStateFlow()

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    var areNotificationsEnabled = MutableStateFlow<Boolean>(true)

    init {
        // Watch for changes in currentLoggedUser to ensure user ID is available
        CoroutineScope(Dispatchers.IO).launch {
            currentLoggedUser.collectLatest { user ->
                if (user.id.isNotEmpty()) {
                    Log.d("NotificationsViewModel", "Fetching notifications for user: ${user.id}")
                    userModel.getUserNotificationsFlow(user.id).collect { notificationsList ->
                        Log.d("NotificationsViewModel", "Received notifications: $notificationsList")
                        _notifications.value = notificationsList
                        recalculateFilteredTags()
                    }
                } else {
                    Log.w("NotificationsViewModel", "User ID is empty, skipping notifications fetch")
                    _notifications.value = emptyList()
                    _filteredNotifications.value = emptyList()
                }
            }
        }
    }

    fun changeNotificationsEnabled(enabled: Boolean) {
        areNotificationsEnabled.value = enabled
    }

    fun addNotification(tag: String, travelId: String, user: User) {
        val notification = when (tag) {
            "new_trip_buddy" -> Notification(notificationChips.getValue(tag), R.string.new_trip_buddy_message.toString(), travelId)
            "last_minute" -> Notification(notificationChips.getValue(tag), R.string.last_minute_message.toString(), travelId)
            "canceled_trip" -> Notification(notificationChips.getValue(tag), R.string.cancelled_trip_message.toString(), travelId)
            "edited_trip" -> Notification(notificationChips.getValue(tag), R.string.edited_trip_message.toString(), travelId)
            "new_buddy_review" -> Notification(notificationChips.getValue(tag), R.string.new_buddy_review_message.toString(), travelId)
            "new_trip_review" -> Notification(notificationChips.getValue(tag), R.string.new_trip_review_message.toString(), travelId)
            "application_status_update" -> Notification(notificationChips.getValue(tag), R.string.application_status_update_message.toString(), travelId)
            else -> return
        }
        userModel.addNotification(notification, user)
        recalculateFilteredTags()
    }

    fun toggleTag(key: String) {
        if (selectedTags.contains(key)) {
            selectedTags.remove(key)
        } else {
            selectedTags.add(key)
        }
        recalculateFilteredTags()
    }

    fun recalculateFilteredTags() {
        Log.d("NotificationsViewModel", "Recalculating filtered tags. Selected tags: $selectedTags")
        if (selectedTags.isEmpty()) {
            _filteredNotifications.value = _notifications.value
        } else {
            _filteredNotifications.value = _notifications.value.filter { notification ->
                selectedTags.any { tag ->
                    notification.tag.equals(tag, ignoreCase = true)
                }
            }
        }
        Log.d("NotificationsViewModel", "Filtered notifications: ${_filteredNotifications.value}")
    }

    fun deleteNotification(notification: Notification) {
        Log.d("NotificationsViewModel", "Deleting notification: $notification")
        val updatedNotifications = _notifications.value.filter { it.id != notification.id }
        _notifications.value = updatedNotifications
        recalculateFilteredTags()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val updatedUser = currentLoggedUser.value.copy(notifications = updatedNotifications)
                userModel.updateUser(updatedUser)
                Log.d("NotificationsViewModel", "User notifications updated in DB")
            } catch (e: Exception) {
                Log.e("NotificationsViewModel", "Error deleting notification", e)
            }
        }
    }
}