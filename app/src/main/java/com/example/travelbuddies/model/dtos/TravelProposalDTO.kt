package com.example.travelbuddies.model.dtos

import android.util.Base64
import android.util.Log
import com.example.travelbuddies.model.entities.DateRange
import com.example.travelbuddies.model.entities.ItineraryItem
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.entities.TravelReview
import com.example.travelbuddies.model.entities.User
import com.google.firebase.firestore.DocumentId
import java.util.UUID

data class TravelProposalDTO(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val date: DateRangeDTO = DateRangeDTO(),
    val initialPrice: Int = 0,
    val finalPrice: Int = 0,
    val itinerary: List<ItineraryItemDTO> = emptyList(),
    val tags: List<String> = emptyList(),
    val ownerId: String = "",   // plain user ID
    val approvedParticipants: List<ParticipantDTO> = emptyList(),
    val rejectedParticipants: List<ParticipantDTO> = emptyList(),
    val pendingParticipants: List<ParticipantDTO> = emptyList(),
    val maxParticipantsNumber: Int = 0,
    var photosUrls: List<String> = emptyList(),
    val travelReviews: List<TravelReviewDTO> = emptyList()
) {
    companion object {
        fun fromDomain(
            proposal: TravelProposal,
            generateGroupId: () -> String = { UUID.randomUUID().toString() }
        ): TravelProposalDTO {
            val ownerId = proposal.owner.id.ifBlank { "" }

            val approvedDTOs = proposal.approvedParticipants.map { user ->
                ParticipantDTO.fromDomain(user, generateGroupId())
            }

            val rejectedDTOs = proposal.rejectedParticipants.map { user ->
                ParticipantDTO.fromDomain(user, generateGroupId())
            }

            val pendingDTOs = proposal.pendingParticipants.flatMap { userGroup ->
                val groupId = generateGroupId()
                userGroup.map { user ->
                    ParticipantDTO.fromDomain(user, groupId)
                }
            }

            val itineraryDTOs = proposal.itinerary.map { ItineraryItemDTO().fromDomain(it) }

            val reviewDTOs = proposal.travelReviews.map { TravelReviewDTO.fromDomain(it) }

            return TravelProposalDTO(
                id                    = proposal.id.ifBlank { "" },
                title                 = proposal.title.ifBlank { "" },
                description           = proposal.description.ifBlank { "" },
                date                  = DateRangeDTO().fromDomain(proposal.date),
                initialPrice          = proposal.initialPrice,
                finalPrice            = proposal.finalPrice,
                itinerary             = itineraryDTOs,
                tags                  = proposal.tags,
                ownerId               = ownerId,
                approvedParticipants  = approvedDTOs,
                rejectedParticipants  = rejectedDTOs,
                pendingParticipants   = pendingDTOs, // <— This is now a flat list
                maxParticipantsNumber = proposal.maxParticipantsNumber,
                photosUrls            = emptyList(),
                travelReviews         = reviewDTOs
            )
        }
    }

    fun toDomain(userFetcher: (String) -> User?): TravelProposal {  // this will be called by travelmodel

        // userFetcher performs usersById[userId] so it returns the User object with that userId

        val ownerUser = userFetcher(ownerId) ?: User(
            id                      = ownerId,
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

        val approved = approvedParticipants.map { it.toDomain(userFetcher) }

        val rejected = rejectedParticipants.map { it.toDomain(userFetcher) }

        val pendingGroups: List<List<User>> = pendingParticipants
            .groupBy { it.groupId }               // Map<groupId, List<com.example.travelbuddies.model.dtos.ParticipantDTO>>
            .values                                // Collection<List<com.example.travelbuddies.model.dtos.ParticipantDTO>>
            .map { dtoListForOneGroup ->
                dtoListForOneGroup.map { dto ->
                    dto.toDomain(userFetcher)
                }
            }

        val itineraryItems = itinerary.map { it.toDomain() }

        val reviews = travelReviews.map { it.toDomain(userFetcher) }

        // Scarica i byte da ciascun URL (in modo bloccante, semplice)
        val imageBytesArray: MutableList<ByteArray> = mutableListOf()
        photosUrls.forEach { urlStr ->
            if (urlStr.isNotBlank()) {
                try {
                    // NOTA: operazione di rete bloccante
                    val url = java.net.URL(urlStr)
                    val bytes = url.openStream().readBytes()
                    imageBytesArray.add(bytes)
                } catch (e: Exception) {
                    Log.e("TravelProposalDTO", "Failed to download photo from $urlStr: $e")
                    }
            }
        }


        return TravelProposal(
            id                     = id.ifBlank { "" },
            title                  = title,
            description            = description,
            date                   = date.toDomain(),
            initialPrice           = initialPrice,
            finalPrice             = finalPrice,
            itinerary              = itineraryItems,
            tags                   = tags,
            owner                  = ownerUser,
            approvedParticipants   = approved,
            rejectedParticipants   = rejected,
            pendingParticipants    = pendingGroups,        // <— Now a List<List<User>>
            maxParticipantsNumber  = maxParticipantsNumber,
            photosBytes            = imageBytesArray,
            travelReviews          = reviews
        )
    }
}

data class ParticipantDTO(
    val groupId: String = "",
    val userId: String = "",      // non‐empty if registered; empty if guest

    // Guest fields (only used when userId == "")
    val firstName: String = "",
    val lastName: String = "",
    val gender: String = "",
    val age: Int = 0              // never null
) {
    companion object {
        fun fromDomain(user: User, existingGroupId: String? = null): ParticipantDTO {
            val gid = existingGroupId ?: UUID.randomUUID().toString()
            return if (user.id.isNotBlank()) {
                // Registered user
                ParticipantDTO(
                    groupId   = gid,
                    userId    = user.id,
                    firstName = "",
                    lastName  = "",
                    gender    = "",
                    age       = 0
                )
            } else {
                // Guest user
                ParticipantDTO(
                    groupId   = gid,
                    userId    = "",
                    firstName = user.firstName.ifBlank { "" },
                    lastName  = user.lastName.ifBlank { "" },
                    gender    = user.gender.ifBlank { "" },
                    age       = user.age            // must be non‐null
                )
            }
        }
    }

    fun toDomain(userFetcher: (String) -> User?): User {
        return if (userId.isNotBlank()) {
            userFetcher(userId) ?: User(
                id                      = userId,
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
        } else {
            User(
                id                      = "",
                firstName               = firstName.ifBlank { "" },
                lastName                = lastName.ifBlank { "" },
                nickname                = "",
                rating                  = 0.0,
                email                   = "",
                gender                  = gender.ifBlank { "" },
                age                     = age,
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
        }
    }
}

data class TravelReviewDTO(
    val authorId: String = "",
    val title: String = "",
    val itineraryRating: Double = 0.0,
    val priceRating: Double = 0.0,
    val locationRating: Double = 0.0,
    val foodRating: Double = 0.0,
    val body: String = "",
    val photosUrls: List<String> = emptyList(),
) {
    companion object {
        fun fromDomain(review: TravelReview): TravelReviewDTO {

            // Encode ByteArray→Base64 string (if non‐null)
            val base64imagesArray = mutableListOf<String>()
            review.photosBytes.forEach { base64imagesArray.add( Base64.encodeToString(it, Base64.DEFAULT)) }


            return TravelReviewDTO(
                authorId        = review.author.id.ifBlank { "" },
                title           = review.title.ifBlank { "" },
                itineraryRating = review.itineraryRating,
                priceRating     = review.priceRating,
                locationRating  = review.locationRating,
                foodRating      = review.foodRating,
                body            = review.body.ifBlank { "" },
                photosUrls      = emptyList(),
            )
        }
    }

    fun toDomain(userFetcher: (String) -> User?): TravelReview {
        val authorUser = userFetcher(authorId) ?: User(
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

        // Scarica i byte da ciascun URL (in modo bloccante, semplice)
        val imageBytesArray: MutableList<ByteArray> = mutableListOf()
        photosUrls.forEach { urlStr ->
            if (urlStr.isNotBlank()) {
                try {
                    // NOTA: operazione di rete bloccante
                    val url = java.net.URL(urlStr)
                    val bytes = url.openStream().readBytes()
                    imageBytesArray.add(bytes)
                } catch (e: Exception) {
                    Log.e("TravelProposalDTO", "Failed to download photo from $urlStr: $e")
                }
            }
        }

        return TravelReview(
            author         = authorUser,
            title          = title,
            itineraryRating= itineraryRating,
            priceRating    = priceRating,
            locationRating = locationRating,
            foodRating     = foodRating,
            body           = body,
            photosBytes    = imageBytesArray
        )
    }
}

data class DateRangeDTO(
    val startDate: Long? = 0L,
    val endDate: Long? = 0L
) {
    fun toDomain(): DateRange {
        return DateRange(
            startDate = startDate,
            endDate = endDate
        )
    }
    fun fromDomain(dr: DateRange): DateRangeDTO {
        return DateRangeDTO(
            startDate = dr.startDate,
            endDate = dr.endDate
        )
    }
}

data class ItineraryItemDTO(
    val location: String = "",
    val description: String = "",
    val isGroupActivity: Boolean = false
) {
    fun toDomain(): ItineraryItem {
        return ItineraryItem(
            location = location,
            description = description,
            isGroupActivity = isGroupActivity
        )
    }
    fun fromDomain(item: ItineraryItem): ItineraryItemDTO {
        return ItineraryItemDTO(
            location        = item.location.ifBlank { "" },
            description     = item.description.ifBlank { "" },
            isGroupActivity = item.isGroupActivity
        )
    }
}
