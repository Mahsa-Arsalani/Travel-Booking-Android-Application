package com.example.travelbuddies.viewmodels

import androidx.lifecycle.ViewModel
import com.example.travelbuddies.model.entities.User
import com.example.travelbuddies.model.repo.UserModel
import com.example.travelbuddies.model.entities.BuddyReview
import kotlinx.coroutines.flow.MutableStateFlow

class BuddyReviewsViewModel(private val userModel: UserModel): ViewModel() {
   val currentProfile = MutableStateFlow(User())

    fun updateSelectedUser(user: User) {
        currentProfile.value = user
    }

    fun addReview(review: BuddyReview, user: User){
        userModel.addBuddyReview(review, user)
    }
}