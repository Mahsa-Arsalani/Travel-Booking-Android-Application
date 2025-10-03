package com.example.travelbuddies.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.travelbuddies.R
import com.example.travelbuddies.model.entities.BuddyReview
import com.example.travelbuddies.model.entities.User

class WriteReviewPeopleViewModel : ViewModel() {
    var reviewForm by mutableStateOf(BuddyReview())
    var validationErrors by mutableStateOf(BuddyReview())
    lateinit var selectedUser: User

    fun validateFields(): Boolean {
        var isValid = true
        validationErrors = BuddyReview(
            author = reviewForm.author,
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
                body = if (isValidBody(reviewForm.body) == -1) {
                    isValid = false
                    R.string.body_error_1.toString()
                }
                else if (isValidTitle(reviewForm.title) == -2) {
                    isValid = false
                    R.string.body_error_2.toString()
                } else {
                    ""
                },
                rating = if(!isValidRating(reviewForm.rating)) {
                    isValid = false
                    -1.0
                }
                else {
                    1.0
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

    fun addRating(rating: Double) {
        reviewForm = reviewForm.copy(rating = rating)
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

    fun selectedUser(user: User){
        selectedUser = user
    }

    fun createReview(user: User) : BuddyReview{
        val newReview = BuddyReview(
            author =  user,
            title = reviewForm.title,
            body = reviewForm.body,
            rating = reviewForm.rating
        )
        reviewForm = BuddyReview() //clean reviewForm
        return newReview
    }

    fun hasWrittenReview(currentLoggedUser: User, participant: User): Boolean{
        val reviewsList = participant.buddyReviews
        reviewsList.forEachIndexed{ index, _ ->
            if(reviewsList[index].author.id == currentLoggedUser.id)
                return true
        }
        return false
    }
}