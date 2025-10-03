package com.example.travelbuddies.model.repo

import com.example.travelbuddies.model.dtos.ParticipantDTO
import com.example.travelbuddies.model.dtos.TravelProposalDTO
import android.util.Log
import com.example.travelbuddies.R
import com.example.travelbuddies.authentication.UserSession
import com.example.travelbuddies.model.dtos.TravelReviewDTO
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.entities.TravelReview
import com.example.travelbuddies.model.entities.User
import com.google.firebase.firestore.FieldValue
import io.github.jan.supabase.storage.FileUploadResponse
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await


class TravelProposalModel(
    private val userModel: UserModel = UserModel()
) {

    companion object {
        private const val TAG = "TravelProposalsModel"
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())    // cosa fa: Crea un CoroutineScope per gestire coroutine, usando Dispatchers.IO (thread per I/O) e SupervisorJob (se una coroutine fallisce, altre continuano). Necessario?: Sì, per eseguire operazioni asincrone (es. ascolto Firestore, upload Supabase) senza bloccare il thread principale e gestire il ciclo di vita delle coroutine.

    val travelProposals: StateFlow<List<TravelProposal>> = getTravelProposals() // usare solo getTravelProposals() (un Flow) richiede ai consumatori di ricollegarsi ogni volta e non garantisce lo stato corrente senza gestione manuale. StateFlow semplifica: i consumatori vedono subito l'ultimo stato e ricevono aggiornamenti automatici... ad es dalla UI.  Con SharingStarted.Eagerly, i dati sono pronti subito.
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    private val currentDbUser = UserSession.getInstance().currentDbUser

    private fun getTravelProposalDTOs(): Flow<List<TravelProposalDTO>> = callbackFlow {
        val listener = Collections.travelProposals
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val dtoList = snapshot.toObjects(TravelProposalDTO::class.java)
                    trySend(dtoList)
                } else {
                    Log.e("TravelProposalsModel", "Error loading proposals: $error")
                    trySend(emptyList())
                }
            }
        awaitClose { listener.remove() }
    }

    fun getTravelProposals(): Flow<List<TravelProposal>> {
        val usersMapFlow = userModel.usersMapState
        val dtosFlow: Flow<List<TravelProposalDTO>> = getTravelProposalDTOs()

        return usersMapFlow.combine(dtosFlow) { usersById, dtoList ->   // combine unisce i due flussi; ogni volta che uno dei due cambia (es. nuove proposte o nuovi utenti), il blocco si riesegue.
            dtoList.map { dto ->
                dto.toDomain { userId ->
                    usersById[userId]
                        ?: User(
                            id    = userId,
                            firstName = "",
                            lastName  = "",
                            nickname  = "",
                            rating    = 0.0,
                            email     = "",
                            gender    = "",
                            age       = 0,
                            bio       = "",
                            instagramLink = "",
                            telegramLink  = "",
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
    }

    suspend fun addApprovedParticipants(proposalId: String, groupUsers: List<User>) {
        if (groupUsers.isEmpty()) return

        val dtoList = groupUsers.map {
            ParticipantDTO.fromDomain(it, UUID.randomUUID().toString())
        }
        val dtoArray = dtoList.toTypedArray()

        removePendingParticipantsSuspend(proposalId,groupUsers)

        Collections.travelProposals
            .document(proposalId)
            .update("approvedParticipants", FieldValue.arrayUnion(*dtoArray))
            .addOnSuccessListener {
                Log.d(TAG, "Added ${groupUsers.size} approved user(s) to $proposalId")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to add approved user(s) to $proposalId: $e")
            }
    }

    suspend fun addRejectedParticipants(proposalId: String, groupUsers: List<User>) {
        if (groupUsers.isEmpty()) return

        val dtoList = groupUsers.map {
            ParticipantDTO.fromDomain(it, UUID.randomUUID().toString())
        }
        val dtoArray = dtoList.toTypedArray()

        removePendingParticipantsSuspend(proposalId,groupUsers)

        Collections.travelProposals
            .document(proposalId)
            .update("rejectedParticipants", FieldValue.arrayUnion(*dtoArray))
            .addOnSuccessListener {
                Log.d(TAG, "Added ${groupUsers.size} rejected user(s) to $proposalId")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to add rejected user(s) to $proposalId: $e")
            }
    }

    fun addPendingParticipants(proposalId: String, groupUsers: List<User>) {
        if (groupUsers.isEmpty()) {
            Log.w(TAG, "addPendingParticipants: empty userGroup; nothing to add")
            return
        }

        val groupId = UUID.randomUUID().toString()
        val dtoList = groupUsers.map { user ->
            ParticipantDTO.fromDomain(user, groupId)
        }
        val dtoArray = dtoList.toTypedArray()

        Collections.travelProposals
            .document(proposalId)
            .update("pendingParticipants", FieldValue.arrayUnion(*dtoArray))
            .addOnSuccessListener {
                Log.d(TAG, "Added pending group (size=${groupUsers.size}) to $proposalId")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to add pending group to $proposalId: $e")
            }

    }

    private suspend fun removePendingParticipantsSuspend(proposalId: String, groupUsers: List<User>?) {
        val snapshot = Collections.travelProposals.document(proposalId).get().await()
        val dto = snapshot.toObject(TravelProposalDTO::class.java)

        val updatedList = dto!!.pendingParticipants.filter { participantDTO ->
            groupUsers?.none { user -> user.id == participantDTO.userId } ?: true
        }
        Collections.travelProposals.document(proposalId).update("pendingParticipants", updatedList).await()
    }

    fun removePendingParticipants(proposalId: String, groupUsers: List<User>?) {
        Collections.travelProposals
            .document(proposalId)
            .get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.exists()) {
                    Log.w(TAG, "Document $proposalId does not exist; nothing to remove.")
                    return@addOnSuccessListener
                }

                val dto = snapshot.toObject(TravelProposalDTO::class.java)
                if (dto == null) {
                    Log.e(TAG, "Failed to parse TravelProposalDTO for $proposalId.")
                    return@addOnSuccessListener
                }

                val updatedList = dto.pendingParticipants.filter { participantDTO ->
                    groupUsers?.none { user -> user.id == participantDTO.userId } ?: true
                }

                Collections.travelProposals
                    .document(proposalId)
                    .update("pendingParticipants", updatedList)
                    .addOnSuccessListener {
                        Log.d(TAG, "Successfully removed pending $groupUsers from proposal $proposalId")
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Error updating pendingParticipants for $proposalId: ${e.message}")
                    }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error fetching document $proposalId: ${e.message}")
            }
    }

    val favouritesProposals: StateFlow<List<TravelProposal>> =
        combine(    // filtra le proposte in base ai preferiti dell'utente corrente, aggiornandosi quando cambiano le proposte o i dati dell'utente.
            travelProposals,
            currentDbUser
        ) { proposals, currentUser ->
            val favIds = currentUser.favouriteProposalIds
            proposals.filter { it.id in favIds }
        }
            .stateIn(
                scope = scope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )

    val bookedProposals: StateFlow<List<TravelProposal>> =
        combine(
            travelProposals,
            currentDbUser
        ) { proposals, currentUser ->
            val bookedIds = currentUser.bookedProposalIds ?: emptyList()
            proposals.filter { it.id in bookedIds }
        }
            .stateIn(
                scope = scope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )

    fun toggleFavourite(travelProposal: TravelProposal) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val currentUser = currentDbUser.value
                val currentFavourites = currentUser.favouriteProposalIds.toMutableList()
                if (travelProposal.id in currentFavourites) {
                    currentFavourites.remove(travelProposal.id)
                    Log.d(TAG, "Removing proposal ${travelProposal.id} from favourites")
                } else {
                    currentFavourites.add(travelProposal.id)
                    Log.d(TAG, "Adding proposal ${travelProposal.id} to favourites")
                }
                // Update the user's favouriteProposalIds in Firestore
                Collections.users.document(currentUser.id)
                    .update("favouriteProposalIds", currentFavourites)
                    .addOnSuccessListener {
                        Log.d(TAG, "Successfully updated favourite proposals for user ${currentUser.id}. New list: $currentFavourites")
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Error updating favourite proposals: ${e.message}")
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Error in toggleFavourite: ${e.message}")
            }
        }
    }

    fun addBookedProposal(proposalId: String, userId: String) {
        Collections.users.document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val currentBookedIds = document.get("bookedProposalIds") as? List<String> ?: emptyList()
                    val updatedBookedIds = currentBookedIds + proposalId

                    Collections.users.document(userId)
                        .update("bookedProposalIds", updatedBookedIds)
                        .addOnSuccessListener {
                            Log.d("UserModel", "Successfully added proposal $proposalId to user's booked proposals")
                        }
                        .addOnFailureListener { e ->
                            Log.e("UserModel", "Error updating booked proposals: ${e.message}")
                        }
                }
            }
            .addOnFailureListener { e ->
                Log.e("UserModel", "Error getting user document: ${e.message}")
            }
    }

    fun updateProposal(travelProposal: TravelProposal) {
        scope.launch {
            try {
                val proposalId = travelProposal.id.ifBlank { UUID.randomUUID().toString() }
                val updatedDomain = travelProposal.copy(id = proposalId)

                // Create DTO without photos URLs initially
                val dto = TravelProposalDTO.fromDomain(
                    proposal = updatedDomain,
                    generateGroupId = { UUID.randomUUID().toString() }
                )
                dto.photosUrls = emptyList() // Explicitly set empty list for now

                // Save to Firestore immediately
                Collections.travelProposals
                    .document(proposalId)
                    .set(dto)
                    .addOnSuccessListener {
                        Log.d(TAG, "Successfully saved initial TravelProposal with ID $proposalId")
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Failed to save initial TravelProposal $proposalId: ${e.message}")
                    }

                // Step 2: Upload images to Supabase and update the database with URLs
                if (updatedDomain.photosBytes.isNotEmpty()) {
                    val bucketId = "travelbuddies"
                    val urlsList = mutableListOf<String>()

                    updatedDomain.photosBytes.forEachIndexed { index, bytes ->
                        try {
                            val filePath = "$proposalId/${index}-${UUID.randomUUID()}.jpg"

                            // Upload image to Supabase
                            val uploadResponse: FileUploadResponse = UserModel.SupabaseClient.storage
                                .from(bucketId)
                                .upload(filePath, bytes) {
                                    upsert = true // Allows overwriting existing files
                                }

                            val uploadedKey = uploadResponse.key
                            Log.d(TAG, "Supabase key returned = $uploadedKey")

                            // Get public URL
                            val publicUrl: String = UserModel.SupabaseClient.storage
                                .from(bucketId)
                                .publicUrl(filePath)

                            urlsList.add(publicUrl)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error uploading image $index to Supabase: ${e.message}")
                        }
                    }

                    // Update Firestore with the image URLs
                    if (urlsList.isNotEmpty()) {
                        Collections.travelProposals
                            .document(proposalId)
                            .update("photosUrls", urlsList)
                            .addOnSuccessListener {
                                Log.d(TAG, "Successfully updated TravelProposal $proposalId with image URLs")
                            }
                            .addOnFailureListener { e ->
                                Log.e(TAG, "Failed to update TravelProposal $proposalId with image URLs: ${e.message}")
                            }
                    }
                } else {
                    Log.d(TAG, "No images to upload for TravelProposal $proposalId")
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error in updateProposal: ${e.message}")
            }
        }
    }

    fun deleteProposal(proposalId: String) {
        Collections.travelProposals
            .document(proposalId)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "Successfully removed TravelProposal with ID $proposalId")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to remove TravelProposal $proposalId: ${e.message}")
            }
    }

    fun addProposal(proposal: TravelProposal) {
        scope.launch {
            try {
                val proposalId = proposal.id.ifBlank { UUID.randomUUID().toString() }
                val updatedDomain = proposal.copy(id = proposalId)

                val bucketId = "travelbuddies"
                val urlsList = mutableListOf<String>()

                if (updatedDomain.photosBytes.isNotEmpty()) {
                    updatedDomain.photosBytes.forEachIndexed { index, bytes ->
                        val filePath = "$proposalId/${index}-${UUID.randomUUID()}.jpg"

                        try {
                            val uploadResponse = UserModel.SupabaseClient.storage
                                .from(bucketId)
                                .upload(filePath, bytes)

                            Log.d(TAG, "Supabase key restituita = ${uploadResponse.key}")

                            val publicUrl = UserModel.SupabaseClient.storage
                                .from(bucketId)
                                .publicUrl(filePath)

                            urlsList.add(publicUrl)
                        } catch (uploadException: Exception) {
                            Log.e(TAG, "Failed to upload photo $index for proposal $proposalId: ${uploadException.message}")
                        }
                    }
                }

                val dto = TravelProposalDTO.fromDomain(
                    proposal = updatedDomain,
                    generateGroupId = { UUID.randomUUID().toString() }
                )

                // Assegna gli URL al dto
                if (urlsList.isNotEmpty()) {
                    dto.photosUrls = urlsList
                }

                Collections.travelProposals
                    .document(proposalId)
                    .set(dto)
                    .addOnSuccessListener {
                        Log.d(TAG, "Successfully added TravelProposal with ID $proposalId")
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Failed to add TravelProposal: ${e.message}")
                    }

            } catch (e: Exception) {
                Log.e(TAG, "Error in addProposal: ${e.message}", e)
            }
        }
    }

    fun addTravelReview(review: TravelReview, travelProposal: TravelProposal) {
        scope.launch {
            try {
                val proposalId = travelProposal.id.ifBlank {
                    Log.w("AddTravelReview", "TravelProposal ID is blank, aborting review addition")
                    return@launch
                }

                // Step 1: Save the TravelReview to Firestore without image URLs
                val baseDto = TravelReviewDTO.fromDomain(review)
                val initialDto = baseDto.copy(photosUrls = emptyList()) // Set empty list initially

                Collections.travelProposals
                    .document(proposalId)
                    .update("travelReviews", FieldValue.arrayUnion(initialDto))
                    .addOnSuccessListener {
                        Log.d("AddTravelReview", "Successfully added initial TravelReview to proposal $proposalId")
                    }
                    .addOnFailureListener { e ->
                        Log.e("AddTravelReview", "Failed to add initial TravelReview to proposal $proposalId: ${e.message}", e)
                    }

                // Step 2: Upload images to Supabase and update Firestore with URLs
                if (review.photosBytes.isNotEmpty()) {
                    val bucketId = "travelbuddies"
                    val urlsList = mutableListOf<String>()

                    review.photosBytes.forEachIndexed { index, bytes ->
                        try {
                            val filePath = "$proposalId/reviews/${UUID.randomUUID()}.jpg"
                            Log.d("AddTravelReview", "Uploading review image $index to Supabase: $filePath")

                            // Upload image to Supabase
                            val uploadResponse = UserModel.SupabaseClient.storage
                                .from(bucketId)
                                .upload(filePath, bytes)
                            Log.d("AddTravelReview", "Supabase key returned = ${uploadResponse.key}")

                            // Get public URL
                            val publicUrl: String = UserModel.SupabaseClient.storage
                                .from(bucketId)
                                .publicUrl(filePath)
                            urlsList.add(publicUrl)
                        } catch (uploadException: Exception) {
                            Log.e("AddTravelReview", "Failed to upload review image $index for proposal $proposalId: ${uploadException.message}")
                        }
                    }

                    // Step 3: Update Firestore with the image URLs
                    if (urlsList.isNotEmpty()) {
                        // Remove the initial review and add the updated one with URLs
                        val updatedDto = baseDto.copy(photosUrls = urlsList)
                        Collections.travelProposals
                            .document(proposalId)
                            .update(
                                mapOf(
                                    "travelReviews" to FieldValue.arrayRemove(initialDto),
                                    "travelReviews" to FieldValue.arrayUnion(updatedDto)
                                )
                            )
                            .addOnSuccessListener {
                                Log.d("AddTravelReview", "Successfully updated TravelReview with image URLs for proposal $proposalId")
                            }
                            .addOnFailureListener { e ->
                                Log.e("AddTravelReview", "Failed to update TravelReview with image URLs for proposal $proposalId: ${e.message}", e)
                            }
                    } else {
                        Log.d("AddTravelReview", "No image URLs to update for TravelReview in proposal $proposalId")
                    }
                } else {
                    Log.d("AddTravelReview", "No images to upload for TravelReview in proposal $proposalId")
                }

            } catch (e: Exception) {
                Log.e("AddTravelReview", "Error in addTravelReview: ${e.message}", e)
            }
        }
    }

    suspend fun getTravelProposalById(proposalId: String): TravelProposal? {
        val snapshot = Collections.travelProposals.document(proposalId).get().await()
        val dto = snapshot.toObject(TravelProposalDTO::class.java)

        val usersById = userModel.usersMapState.value // Get current value of the StateFlow

        val proposal = dto?.toDomain { userIdToResolve ->
            usersById[userIdToResolve]
                ?: User( // Default/fallback User object if not found in the map
                    id                        = userIdToResolve,
                    firstName                 = "",
                    lastName                  = "",
                    nickname                  = "",
                    rating                    = 0.0,
                    email                     = "",
                    gender                    = "",
                    age                       = 0,
                    bio                       = "",
                    instagramLink             = "",
                    telegramLink              = "",
                    mostDesiredDestinations   = emptyList(),
                    travelPreferences         = emptyList(),
                    profileImageBytes         = null,
                    buddyReviews              = emptyList(),
                    favouriteProposalIds      = emptyList(),
                    bookedProposalIds         = emptyList()
                )
        }

        return proposal
    }

    val travelChips = listOf(R.string.adventure.toString(), R.string.culture.toString(), R.string.family.toString(), R.string.food_drink.toString(), R.string.historic.toString(), R.string.nature.toString(), R.string.party.toString(), R.string.photography.toString(), R.string.relax.toString(), R.string.shopping.toString())
    val destinationChips = listOf(R.string.sea.toString(), R.string.city.toString(), R.string.forest.toString(), R.string.mountain.toString(), R.string.desert.toString(), R.string.island.toString(), R.string.landmark.toString(), R.string.national_park.toString(), R.string.camping.toString(), R.string.countryside.toString())
}