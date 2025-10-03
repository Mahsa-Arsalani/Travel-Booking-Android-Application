package com.example.travelbuddies.viewmodels

import androidx.lifecycle.ViewModel
import com.example.travelbuddies.model.entities.User
import com.example.travelbuddies.model.repo.UserModel
import kotlinx.coroutines.flow.StateFlow

class UserListViewModel(userModel: UserModel) : ViewModel() {

    val users: StateFlow<List<User>> = userModel.usersListState

}