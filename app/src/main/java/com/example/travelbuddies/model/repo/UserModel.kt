package com.example.travelbuddies.model.repo

import android.util.Log
import com.example.travelbuddies.authentication.UserSession
import com.example.travelbuddies.model.dtos.BuddyReviewDTO
import com.example.travelbuddies.model.dtos.NotificationDTO
import com.example.travelbuddies.model.dtos.UserDTO
import com.example.travelbuddies.model.entities.BuddyReview
import com.example.travelbuddies.model.entities.Notification
import com.example.travelbuddies.model.entities.User
import com.google.firebase.firestore.FieldValue
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.FileUploadResponse
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class UserModel {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())    // A CoroutineScope simply defines the lifecycle and context (dispatcher + job) for any coroutines launched within it, so all related coroutines share that common parent and can be managed together. A SupervisorJob ensures that if one listener flow in your model's CoroutineScope (i.e., usersListState, loggedUserState, or travelProposals) fails, it won't cancel the other flows in that same scope. Using Dispatchers.IO means those coroutines run on a shared background thread pool optimized for blocking or I/O‐bound work rather than on the main thread.

    private fun getUsersList(): Flow<List<User>> = callbackFlow {
        val listener = Collections.users
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val dtoList = snapshot.toObjects(UserDTO::class.java)
                    launch {
                        try {
                            val domainList = dtoList.map { it.toDomain() }
                            trySend(domainList)
                        } catch (e: Exception) {
                            Log.e("UsersModel", "Error converting users with buddy reviews: $e")
                            trySend(emptyList())
                        }
                    }
                } else {
                    Log.e("UsersModel", "Error loading users: $error")
                    trySend(emptyList())
                }
            }
        awaitClose { listener.remove() }
    }

    val usersListState: StateFlow<List<User>> = getUsersList()
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val usersMapState: StateFlow<Map<String, User>> = getUsersMap()
        .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    private fun getUsersMap(): Flow<Map<String, User>> {
        return usersListState.map { userList ->
            userList.associateBy { it.id }
        }
    }

    companion object {
        suspend fun getUserById(id: String): User? {
            val snapshot = Collections.users.document(id).get().await()
            val dto = snapshot.toObject(UserDTO::class.java)
            return dto?.toDomain()
        }

        suspend fun addUserWithId(user: User, id: String) {
            Collections.users.document(id).set(UserDTO.fromDomain(user)).await()
        }

        suspend fun isNicknameAvailable(nickname: String): Boolean {
            val snapshot = Collections.users.whereEqualTo("nickname", nickname).get().await()
            if(!snapshot.isEmpty) {
                return false
            }
            return true
        }
    }

    object SupabaseClient { // credentials to use supabase
        private const val SUPABASE_URL = "https://eqxtkgdbgjldzbtxoqjn.supabase.co"
        private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVxeHRrZ2RiZ2psZHpidHhvcWpuIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDkxMTYyMDgsImV4cCI6MjA2NDY5MjIwOH0.38Wc3Oc5XbIVk5lsMrAzdEu4EZTPE1s3kTZC3oqH1zU"

        val client by lazy {
            createSupabaseClient(
                supabaseUrl = SUPABASE_URL,
                supabaseKey = SUPABASE_ANON_KEY
            ) {
                install(Storage)
            }
        }

        val storage by lazy { client.storage }
    }

    private fun getUserNotifications(userId: String): Flow<List<Notification>> = callbackFlow {
        if (userId!=="") {
            val listener = Collections.users.document(userId)   // listener on the user
                .addSnapshotListener { snapshot, error ->
                    if (snapshot != null && snapshot.exists()) {
                        try {
                            val userDTO = snapshot.toObject(UserDTO::class.java)
                            val notifications =
                                userDTO?.notifications?.map { it.toDomain() } ?: emptyList()
                            Log.d(
                                "UserModel",
                                "User notifications updated: ${notifications.size} notifications"
                            )
                            trySend(notifications)
                        } catch (e: Exception) {
                            Log.e("UserModel", "Error converting user notifications: $e")
                            trySend(emptyList())
                        }
                    } else {
                        Log.e("UserModel", "Error loading user notifications: $error")
                        trySend(emptyList())
                    }
                }
            awaitClose { listener.remove() }
        } else
            awaitClose { }
    }

    fun getUserNotificationsFlow(userId: String): Flow<List<Notification>> {
        return getUserNotifications(userId)
    }

    fun addNotification(notification: Notification, user: User){
        val notificationDTO = NotificationDTO.fromDomain(notification)

        Collections.users.document(user.id)
            .update("notifications", FieldValue.arrayUnion(notificationDTO))
            .addOnSuccessListener {
                Log.d("Firestore", "Notification added successfully.")
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Error adding notification", e)
            }
    }

    private val TAG = "UserModel"

    fun updateUser(updatedUser: User) {
        // Update UserSession immediately
        UserSession.getInstance().setCurrentDbUser(updatedUser)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userId = updatedUser.id.ifBlank {
                    Log.w("UpdateUser", "User ID is blank, aborting update")
                    return@launch
                }

                // Step 1: Save the User to Firestore without profile image URL
                val dto = UserDTO.fromDomain(updatedUser).copy(
                    profileImageUrl = null // Explicitly set to null initially
                )
                Collections.users
                    .document(userId)
                    .set(dto)
                    .addOnSuccessListener {
                        Log.d("UpdateUser", "Successfully saved initial User with ID $userId")
                    }
                    .addOnFailureListener { e ->
                        Log.e("UpdateUser", "Failed to save initial User $userId: ${e.message}", e)
                    }

                Log.d("UpdateUser", "UserSession updated with notifications: ${updatedUser.notifications}")

                // Step 2: Upload profile image to Supabase and update Firestore with URL
                updatedUser.profileImageBytes?.let { bytes ->
                    try {
                        val bucketId = "travelbuddies"
                        val filePath = "$userId/profile.jpg"
                        Log.d("UpdateUser", "Uploading profile image to Supabase: $filePath")

                        // Upload image to Supabase
                        val uploadResponse: FileUploadResponse = SupabaseClient.storage
                            .from(bucketId)
                            .upload(filePath, bytes) {
                                upsert = true
                            }
                        Log.d("UpdateUser", "Supabase key returned = ${uploadResponse.key}")

                        // Get public URL
                        val photoUrl: String = SupabaseClient.storage
                            .from(bucketId)
                            .publicUrl(filePath)
                        Log.d("UpdateUser", "Profile image URL: $photoUrl")

                        // Update Firestore with the profile image URL
                        Collections.users
                            .document(userId)
                            .update("profileImageUrl", photoUrl)
                            .addOnSuccessListener {
                                Log.d("UpdateUser", "Successfully updated User $userId with profile image URL")
                            }
                            .addOnFailureListener { e ->
                                Log.e("UpdateUser", "Failed to update User $userId with profile image URL: ${e.message}", e)
                            }
                    } catch (e: Exception) {
                        Log.e("UpdateUser", "Error uploading profile image: ${e.message}", e)
                    }
                } ?: Log.d("UpdateUser", "No profile image to upload for User $userId")

            } catch (e: Exception) {
                Log.e("UpdateUser", "Error in updateUser: ${e.message}", e)
            }
        }
    }

    fun addBuddyReview(review: BuddyReview, user: User) {
        val updatedReviews = user.buddyReviews.toMutableList().plus(review)

        val totalRating = updatedReviews.sumOf { it.rating }
        val newRating = if (updatedReviews.isNotEmpty()) totalRating / updatedReviews.size else 0.0

        val reviewDTO = BuddyReviewDTO.fromDomain(review)
        val updates = hashMapOf(
            "buddyReviews" to FieldValue.arrayUnion(reviewDTO),
            "rating" to newRating
        )

        Collections.users.document(user.id)
            .update(updates)
            .addOnSuccessListener {
                Log.d("Firestore", "Buddy review added successfully.")
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Error adding buddy review", e)
            }
    }

}