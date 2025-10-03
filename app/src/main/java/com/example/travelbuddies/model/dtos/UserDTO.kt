package com.example.travelbuddies.model.dtos

import android.util.Log
import com.example.travelbuddies.model.entities.BuddyReview
import com.example.travelbuddies.model.entities.User
import com.google.firebase.firestore.DocumentId
import kotlinx.coroutines.tasks.await

data class UserDTO(
    @DocumentId
    val id: String = "",
    val firstName: String? = null,
    val lastName: String? = null,
    val nickname: String? = null,
    val rating: Double? = null,
    val email: String? = null,
    val gender: String? = null,
    val age: Int? = null,
    val bio: String? = null,
    val instagramLink: String? = null,
    val telegramLink: String? = null,
    val mostDesiredDestinations: List<String>? = null,
    val travelPreferences: List<String>? = null,
    val profileImageUrl: String? = null,
    val buddyReviews: List<BuddyReviewDTO>? = null,
    val favouriteProposalIds: List<String>? = null,
    val bookedProposalIds: List<String>? = null,
    val notifications: List<NotificationDTO>? = null
) {

    companion object {
        fun fromDomain(user: User): UserDTO {
            return UserDTO(
                id = user.id.ifBlank { "" },
                firstName = user.firstName.ifBlank { "" },
                lastName = user.lastName.ifBlank { "" },
                nickname = user.nickname.ifBlank { "" },
                rating = user.rating.takeIf { it != 0.0 },
                email = user.email.ifBlank { "" },
                gender = user.gender.ifBlank { "" },
                age = user.age.takeIf { it != 0 },
                bio = user.bio.ifBlank { "" },
                instagramLink = user.instagramLink.ifBlank { "" },
                telegramLink = user.telegramLink.ifBlank { "" },
                mostDesiredDestinations = user.mostDesiredDestinations.takeIf { it.isNotEmpty() },
                travelPreferences = user.travelPreferences.takeIf { it.isNotEmpty() },
                profileImageUrl = null,
                buddyReviews = user.buddyReviews
                    .takeIf { it.isNotEmpty() }
                    ?.map { BuddyReviewDTO.fromDomain(it) },
                favouriteProposalIds = user.favouriteProposalIds.takeIf { it.isNotEmpty() },
                bookedProposalIds = user.bookedProposalIds?.takeIf { it.isNotEmpty() },
                notifications = user.notifications
                    ?.takeIf { it.isNotEmpty() }
                    ?.map { NotificationDTO.fromDomain(it) }

            )
        }
    }

    suspend fun toDomain(): User {
        var imageBytesArray: ByteArray? = null
        if (profileImageUrl!=null) {
            try {
                // operazione di rete bloccante
                val url = java.net.URL(profileImageUrl)
                val bytes = url.openStream().readBytes()
                imageBytesArray = bytes
            } catch (e: Exception) {
                Log.e("UserDTO", "Failed to download photo from $profileImageUrl: $e")
            }
        }

        val completeBuddyReviews = buddyReviews?.map { reviewDTO ->
            reviewDTO.toDomain()
        } ?: emptyList()

        return User(
            id                      = id.ifBlank { "" },
            firstName               = firstName.orEmpty(),
            lastName                = lastName.orEmpty(),
            nickname                = nickname.orEmpty(),
            rating                  = rating ?: 0.0,
            email                   = email.orEmpty(),
            gender                  = gender.orEmpty(),
            age                     = age ?: 0,
            bio                     = bio.orEmpty(),
            instagramLink           = instagramLink.orEmpty(),
            telegramLink            = telegramLink.orEmpty(),
            mostDesiredDestinations = mostDesiredDestinations ?: emptyList(),
            travelPreferences       = travelPreferences ?: emptyList(),
            profileImageBytes       = imageBytesArray,
            buddyReviews            = completeBuddyReviews,
            favouriteProposalIds    = favouriteProposalIds ?: emptyList(),
            bookedProposalIds       = bookedProposalIds,
            notifications           = notifications?.map { it.toDomain() } ?: emptyList()
        )
    }
}

data class BuddyReviewDTO(
    val authorId: String = "",
    val title: String = "",
    val rating: Double = 0.0,
    val body: String = ""
) {
    companion object {
        fun fromDomain(review: BuddyReview): BuddyReviewDTO {
            return BuddyReviewDTO(
                authorId = review.author.id.ifBlank { "" },
                title    = review.title.ifBlank { "" },
                rating   = review.rating,
                body     = review.body.ifBlank { "" }
            )
        }
    }

    suspend fun toDomain(): BuddyReview {
        val authorUser = try {
            val snapshot = com.example.travelbuddies.model.repo.Collections.users.document(authorId).get().await()
            val authorDTO = snapshot.toObject(UserDTO::class.java)

            // Scarica i byte da URL (in modo bloccante, semplice)
            var imageBytesArray: ByteArray? = null
            if (authorDTO?.profileImageUrl !=null) {
                try {
                    // NOTA: operazione di rete bloccante
                    val url = java.net.URL(authorDTO?.profileImageUrl)
                    val bytes = url.openStream().readBytes()
                    imageBytesArray = bytes
                } catch (e: Exception) {
                    Log.e("UserDTO", "Failed to download photo from $authorDTO?.profileImageUrl: $e")
                }

            }

            // Convert to domain WITHOUT fetching buddy reviews to prevent recursion
            authorDTO?.let {
                User(
                    id                      = it.id.ifBlank { "" },
                    firstName               = it.firstName.orEmpty(),
                    lastName                = it.lastName.orEmpty(),
                    nickname                = it.nickname.orEmpty(),
                    rating                  = it.rating ?: 0.0,
                    email                   = it.email.orEmpty(),
                    gender                  = it.gender.orEmpty(),
                    age                     = it.age ?: 0,
                    bio                     = it.bio.orEmpty(),
                    instagramLink           = it.instagramLink.orEmpty(),
                    telegramLink            = it.telegramLink.orEmpty(),
                    mostDesiredDestinations = it.mostDesiredDestinations ?: emptyList(),
                    travelPreferences       = it.travelPreferences ?: emptyList(),
                    profileImageBytes       = imageBytesArray,
                    buddyReviews            = emptyList(), // NO buddy reviews to prevent recursion
                    favouriteProposalIds    = it.favouriteProposalIds ?: emptyList(),
                    bookedProposalIds       = it.bookedProposalIds
                )
            }
        } catch (e: Exception) {
            Log.e("BuddyReviewDTO", "Error fetching author user: $e")
            null
        }

        val finalAuthor = authorUser ?: User(
            id                      = authorId,
            firstName               = "",
            lastName                = "",
            nickname                = "",
            rating                  = 0.0,
            email                   = "",
            gender                  = "",
            age                     = 0,
            bio                     = "",
            instagramLink           = "",
            telegramLink            = "",
            mostDesiredDestinations = emptyList(),
            travelPreferences       = emptyList(),
            profileImageBytes       = null,
            buddyReviews            = emptyList(),
            favouriteProposalIds    = emptyList(),
            bookedProposalIds       = emptyList()
        )

        return BuddyReview(
            author = finalAuthor,
            title  = title,
            rating = rating,
            body   = body
        )
    }
}