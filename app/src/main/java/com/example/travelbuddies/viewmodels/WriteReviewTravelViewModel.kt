package com.example.travelbuddies.viewmodels

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.travelbuddies.R
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.entities.TravelReview
import com.example.travelbuddies.model.entities.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.collections.plus

class WriteReviewTravelViewModel: ViewModel() {
    var reviewForm by mutableStateOf(TravelReview())
    var validationErrors by mutableStateOf(TravelReview())
    lateinit var selectedTravelProposal: TravelProposal

    fun validateFields(): Boolean {
        var isValid = true
        validationErrors = TravelReview(
            author = reviewForm.author, //author of the review
            title = if (isValidTitle(reviewForm.title) == -1) {
                isValid = false
                R.string.title_error_1.toString()
            }
            else if (isValidTitle(reviewForm.title) == -2) {
                isValid = false
                R.string.title_error_2.toString()
            } else {
                ""
            },
            itineraryRating = if(!isValidRating(reviewForm.itineraryRating)) {
                isValid = false
                -1.0
            }
            else {
                1.0
            },
            priceRating = if(!isValidRating(reviewForm.priceRating)) {
                isValid = false
                -1.0
            }
            else {
                1.0
            },
            locationRating = if(!isValidRating(reviewForm.locationRating)) {
                isValid = false
                -1.0
            }
            else {
                1.0
            },
            foodRating = if(!isValidRating(reviewForm.foodRating)) {
                isValid = false
                -1.0
            }
            else {
                1.0
            },
            body = if (isValidBody(reviewForm.body) == -1) {
                isValid = false
                R.string.body_error_1.toString()
            }
            else if (isValidTitle(reviewForm.title) == -2) {
                isValid = false
                R.string.body_error_2.toString()
            } else {
                ""
            }
        )
        return isValid
    }

    fun addTitle(title: String) {
        reviewForm = reviewForm.copy(title = title)
    }

    fun addBody(body: String) {
        reviewForm = reviewForm.copy(body = body)
    }

    fun addItineraryRating(rating: Double) {
        reviewForm = reviewForm.copy(itineraryRating = rating)
    }

    fun addPriceRating(rating: Double) {
        reviewForm = reviewForm.copy(priceRating = rating)
    }

    fun addLocationRating(rating: Double) {
        reviewForm = reviewForm.copy(locationRating = rating)
    }

    fun addFoodRating(rating: Double) {
        reviewForm = reviewForm.copy(foodRating = rating)
    }

    fun addPhotoFromUri(context: Context, uri: Uri) {
        // Usare un CoroutineScope esplicito su Dispatchers.IO,
        // così ogni volta si lancia su un nuovo scope indipendente:
        CoroutineScope(Dispatchers.IO).launch {
            // 1) Carica in I/O i byte dal ContentResolver
            val bytes: ByteArray? = try {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }

            // 2) Torniamo sul Main (Compose) per aggiornare lo state
            if (bytes != null) {
                withContext(Dispatchers.Main) {
                    val currentList = reviewForm.photosBytes
                    reviewForm = reviewForm.copy(
                        photosBytes = currentList + bytes
                    )
                }
            }
        }

    }

    fun removePhoto(photoBytes: ByteArray) {
        reviewForm = reviewForm.copy(photosBytes = reviewForm.photosBytes - photoBytes)
    }

    private fun isValidTitle(title: String): Int {
        if(title.isBlank() ){
            return -1 //empty title
        } else if(title.length > 50){
            return -2 //title too long
        }
        return 1
    }

    private fun isValidBody(body: String): Int {
        if(body.isBlank() ){
            return -1 //empty title
        } else if(body.length > 500){
            return -2 //title too long
        }
        return 1
    }

    private fun isValidRating(rating: Double): Boolean {
        if(rating == 0.0) {
            return false
        }
        return true
    }

    fun createReview(user: User) : TravelReview{
        val newReview = TravelReview(
            author = user,
            title = reviewForm.title,
            itineraryRating = reviewForm.itineraryRating,
            priceRating = reviewForm.priceRating,
            locationRating = reviewForm.locationRating,
            foodRating = reviewForm.foodRating,
            body = reviewForm.body,
            photosBytes = reviewForm.photosBytes,
        )
        reviewForm = TravelReview() //clean reviewForm
        return newReview
    }


    fun selectedTravelProposal(travelProposal: TravelProposal){
        selectedTravelProposal = travelProposal
    }

    fun hasWrittenReview(currentLoggedUser: User, travelProposal: TravelProposal): Boolean{
        val reviewsList = travelProposal.travelReviews
        reviewsList.forEachIndexed{ index, _ ->
            if(reviewsList[index].author.id == currentLoggedUser.id)
                return true
        }
        return false
    }
}