package com.example.travelbuddies.viewmodels

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.travelbuddies.R
import com.example.travelbuddies.model.repo.TravelProposalModel
import com.example.travelbuddies.model.entities.User
import com.example.travelbuddies.model.repo.UserModel
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.authentication.UserSession
import com.example.travelbuddies.model.entities.Notification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserProfileViewModel (
    private val userModel: UserModel,
    private val travelProposalModel: TravelProposalModel) : ViewModel()
{
    val shownUserProfile = MutableStateFlow(UserSession.getInstance().currentDbUser.value)
    var currentLoggedUser = UserSession.getInstance().currentDbUser
    val currentFirebaseUser = UserSession.getInstance().currentUser
    val travelChips = travelProposalModel.travelChips
    val destinationChips = travelProposalModel.destinationChips
    val users = userModel.usersListState

    fun getUserNotifications(userId: String): Flow<List<Notification>> {
        return userModel.getUserNotificationsFlow(userId)
    }

    fun isProposalYours(maybeOwner: User): Boolean {
        return currentLoggedUser.value.id == maybeOwner.id
    }

    fun updateSelectedUser(user: User) {
        shownUserProfile.value = user
    }

    fun deleteProposal(proposal: TravelProposal) {
        if (proposal.owner.id == currentLoggedUser.value.id)
            travelProposalModel.deleteProposal(proposal.id)
    }

    fun showMyProfile() {
        shownUserProfile.value = currentLoggedUser.value
    }

    // these variables are created via mutableStateOf which creates a state holder that Compose observes. When the value changes, Compose re-composes any composable reading this state. It's essential for reactive UI updates in Compose
    var isEditing by mutableStateOf(false)
        private set
    var editProfile by mutableStateOf(User())
        private set

    internal var showCamera by mutableStateOf(false)

    var validationErrors by mutableStateOf(User())
        private set

    fun toggleEditing() {
        isEditing = !isEditing
        editProfile = currentLoggedUser.value.copy()
        validationErrors = User()
    }

    fun updateShowCamera(show: Boolean) {
        showCamera = show
    }

    fun updateProfileImageFromUri(context: Context, uri: Uri) {
        CoroutineScope(Dispatchers.IO).launch {
            val bytes: ByteArray? = try {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }

            if (bytes != null) {
                withContext(Dispatchers.Main) {
                    editProfile = editProfile.copy(
                        profileImageBytes = bytes
                    )
                }
            }
        }
    }

    suspend fun updateProfile() {
        if(validateFields()){
            userModel.updateUser(editProfile)
            showMyProfile()
            isEditing= false
        }
    }

    private suspend fun validateFields(): Boolean {
        var isValid = true
        validationErrors = User(
            id = "",
            firstName = if (!isValidName(editProfile.firstName)) {
                isValid = false
                R.string.invalid_first_name.toString()
            } else "",
            lastName = if (!isValidName(editProfile.lastName)) {
                isValid = false
                R.string.invalid_last_name.toString()
            } else "",
            nickname = if (isValidNickname(editProfile.nickname) == -1) {
                isValid = false
                R.string.invalid_nickname.toString()
            }
            else if (isValidNickname(editProfile.nickname) == -2){
                isValid = false
                R.string.nickname_already_exists.toString()
            } else "",
            rating = 0.0,
            email = "",
            gender = if (editProfile.gender.isBlank()){
                isValid = false
                R.string.invalid_gender.toString()
            } else "",
            age = if (editProfile.age > 100 || editProfile.age < 16) {
                isValid = false
                -1
            }else 1,
            bio = if (editProfile.bio.isBlank() || editProfile.bio.length > 300) {
                isValid = false
                R.string.invalid_bio.toString()
            } else "",
            instagramLink = if (!isValidInstagramLink(editProfile.instagramLink)) {
                isValid = false
                R.string.invalid_instagram_link.toString()
            } else "",
            telegramLink = if (!isValidTelegramLink(editProfile.telegramLink)) {
                isValid = false
                R.string.invalid_telegram_link.toString()
            } else "",
            mostDesiredDestinations = if (editProfile.mostDesiredDestinations.isEmpty()) {
                isValid = false
                listOf(R.string.invalid_destination.toString())
            } else emptyList(),
            travelPreferences = if (editProfile.travelPreferences.isEmpty()) {
                isValid = false
                listOf(R.string.invalid_preference.toString())
            } else emptyList(),
            profileImageBytes = null,
            buddyReviews = emptyList(),
            favouriteProposalIds = emptyList(),
            bookedProposalIds = emptyList(),
        )
        return isValid
    }

    private fun isValidName(name: String): Boolean {
        if(name.isBlank() || name.length > 50) {
            return false
        }
        val nameRegex = Regex("^[\\p{L}' ]+$")
        return nameRegex.matches(name)
    }

    private suspend fun isValidNickname(nickname: String): Int {
        val nicknameRegex = Regex("^[a-zA-Z0-9._-]+$")
        if(nickname.isBlank() || nickname.length > 20 || !nicknameRegex.matches(nickname)) {
            return -1
        }
        if(nickname != currentLoggedUser.value.nickname && !UserModel.isNicknameAvailable(nickname)) {
            return -2
        }
        return 1
    }

    private fun isValidInstagramLink(instagramLink: String): Boolean {
        if(instagramLink.isBlank()) {
            return true
        }
        if(!instagramLink.startsWith("https://instagram.com/") and !instagramLink.startsWith("https://www.instagram.com/")) {
            return false
        }
        return true
    }

    private fun isValidTelegramLink(telegramLink: String): Boolean {
        if(telegramLink.isBlank()) {
            return true
        }
        if(!telegramLink.startsWith("https://t.me/")) {
            return false
        }
        return true
    }

    fun updateFirstName(firstName: String) {
        editProfile = editProfile.copy(firstName = firstName)
    }

    fun updateLastName(lastName: String) {
        editProfile = editProfile.copy(lastName = lastName)
    }

    fun updateNickname(nickname: String) {
        editProfile = editProfile.copy(nickname = nickname)
    }

    fun updateBio(bio:String) {
        editProfile = editProfile.copy(bio = bio)
    }

    fun updateAge(age: Int?) {
        if(age == null)  {
            editProfile = editProfile.copy(age = 0)
        }
        else {
            editProfile = editProfile.copy(age = age)
        }
    }

    fun updateTravelPreferences(travelPreferences: List<String>) {
        editProfile = editProfile.copy(travelPreferences = travelPreferences)
    }

    fun updateMostDesiredDestinations(mostDesiredDestinations: List<String>) {
        editProfile = editProfile.copy(mostDesiredDestinations = mostDesiredDestinations)

    }

    fun updateInstagramLink(instagramLink: String) {
        editProfile = editProfile.copy(instagramLink = instagramLink)
    }

    fun updateTelegramLink(telegramLink: String) {
        editProfile = editProfile.copy(telegramLink = telegramLink)
    }

    fun markNotificationAsViewed(notification: Notification): User {
        val currentUser = currentLoggedUser.value
        var notificationsAlreadyUpToDate = false
        var updatedNotifications: List<Notification> = currentUser.notifications?.map {
            if (it.id == notification.id) {
                notificationsAlreadyUpToDate = true
                it.copy(viewed = true)
            } else {
                it
            }
        } ?: emptyList()
        if (!notificationsAlreadyUpToDate) {
            updatedNotifications += notification.copy(viewed = true)
        }
        val updatedUser = currentUser.copy(notifications = updatedNotifications.filterIsInstance<Notification>())
        userModel.updateUser(updatedUser)
        return updatedUser
    }
}