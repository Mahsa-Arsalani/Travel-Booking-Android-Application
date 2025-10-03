package com.example.travelbuddies.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.travelbuddies.R
import com.example.travelbuddies.authentication.UserSession
import com.example.travelbuddies.model.entities.User
import com.example.travelbuddies.model.repo.TravelProposalModel
import com.example.travelbuddies.model.repo.UserModel
import kotlinx.coroutines.flow.first

class RegistrationFormViewModel(travelProposalModel: TravelProposalModel) : ViewModel() {

    var form by mutableStateOf(User())
    var validationErrors by mutableStateOf(User())
    private var initialAgeInput by mutableStateOf("")

    val travelPreferencesChips = travelProposalModel.travelChips
    val destinationChips = travelProposalModel.destinationChips

    suspend fun registerUser(): Boolean {
        try {
            val currentUser = UserSession.getInstance().currentUser.first()
            form = form.copy(email = currentUser!!.email!!)
            UserModel.addUserWithId(form, currentUser.uid)
        }
        catch (e: Exception) {
            return false
        }
        return true
    }

    suspend fun validateFields(): Boolean {
        var isValid = true

        validationErrors = User(
            id = "",
            firstName = if (isValidFirstName(form.firstName) == -1) {
                isValid = false
                "-1"
            } else if (isValidFirstName(form.firstName) == -2) {
                isValid = false
                "-2"
            } else if (isValidFirstName(form.firstName) == -3) {
                isValid = false
                "-3"
            } else {
                ""
            },
            lastName = if (isValidLastName(form.lastName) == -1) {
                isValid = false
                "-1"
            } else if (isValidLastName(form.lastName) == -2) {
                isValid = false
                "-2"
            } else if (isValidLastName(form.lastName) == -3) {
                isValid = false
                "-3"
            } else {
                ""
            },
            nickname = if (isValidNickname(form.nickname) == -1) {
                isValid = false
                "-1"
            } else if (isValidNickname(form.nickname) == -2) {
                isValid = false
                "-2"
            } else if (isValidNickname(form.nickname) == -3) {
                isValid = false
                "-3"
            } else if (isValidNickname(form.nickname) == -4) {
                isValid = false
                "-4"
            }
            else {
                ""
            },
            rating = 0.0,
            email = "",
            gender = if (!isValidGender(form.gender)) {
                isValid = false
                "-1"
            } else {
                ""
            },
            age = if (isValidAge(form.age) == -1) {
                isValid = false
                -1
            } else {
                1
            },
            bio = if (isValidBio(form.bio) == -1) {
                isValid = false
                "-1"
            } else if (isValidBio(form.bio) == -2) {
                isValid = false
                "-2"
            } else {
                ""
            },
            instagramLink = if (isValidInstagramLink(form.instagramLink) == -1) {
                isValid = false
                "-1"
            } else {
                ""
            },
            telegramLink = if (isValidTelegramLink(form.telegramLink) == -1) {
                isValid = false
                "-1"
            } else {
                ""
            },
            mostDesiredDestinations = if (form.mostDesiredDestinations.isEmpty()) {
                isValid = false
                listOf(R.string.invalid_destination.toString())
            } else emptyList(),
            travelPreferences = if (form.travelPreferences.isEmpty()) {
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

    fun cleanForm() {
        form = User()
    }

    fun updateFirstName(firstName: String) {
        form = form.copy(firstName = firstName)
    }

    fun updateLastName(lastName: String) {
        form = form.copy(lastName = lastName)
    }

    fun updateNickname(nickname: String) {
        form = form.copy(nickname = nickname)
    }

    fun initialAgeInputChange(age: String) {
        initialAgeInput = age
        updateAge(age.toIntOrNull())
    }

    private fun updateAge(age: Int?) {
        if (age == null) {
            form = form.copy(age = 0)
        } else {
            form = form.copy(age = age)
        }
    }

    fun updateGender(gender: String) {
        form = form.copy(gender = gender)
    }

    fun updateBio(bio: String) {
        form = form.copy(bio = bio)
    }

    fun updateInstagramLink(instagramLink: String) {
        form = form.copy(instagramLink = instagramLink)
    }

    fun updateTelegramLink(telegramLink: String) {
        form = form.copy(telegramLink = telegramLink)
    }

    private fun isValidFirstName(firstName: String): Int {
        val nameRegex = Regex("^[\\p{L}' ]+$")
        if (firstName.isBlank())
            return -1 //empty first name
        if (firstName.length > 50)
            return -2 //first name too long
        if (!nameRegex.matches(firstName))
            return -3 //invalid firstname
        else return 1
    }

    private fun isValidLastName(lastName: String): Int {
        val nameRegex = Regex("^[\\p{L}' ]+$")

        if (lastName.isBlank())
            return -1 //empty last name
        if (lastName.length > 50)
            return -2 //last name too long
        if (!nameRegex.matches(lastName))
            return -3 //invalid last name

        else return 1
    }

    private suspend fun isValidNickname(nickname: String): Int {
        val nicknameRegex = Regex("^[a-zA-Z0-9._-]+$")
        if(nickname.isBlank())
            return -1
        if(nickname.length > 20)
            return -2
        if(!nicknameRegex.matches(nickname))
            return -3
        if (!UserModel.isNicknameAvailable(nickname)) {
            return -4
        }
        return 1
    }

    private fun isValidGender(gender: String): Boolean {
        if (gender.isBlank()) {
            return false
        }
        return true
    }

    private fun isValidAge(age: Int): Int {
        if (age < 18)
            return -1
        else
            return 1
    }

    private fun isValidBio(bio: String): Int {
        if (bio.isBlank()) {
            return -1
        }
        if(bio.length > 300) {
            return -2
        }
        else
            return 1
    }

    private fun isValidInstagramLink(instagramLink: String): Int {
        if(instagramLink.isBlank()) {
            return 1
        }
        if(!instagramLink.startsWith("https://instagram.com/") and !instagramLink.startsWith("https://www.instagram.com/")) {
            return -1
        }
        return 1
    }

    private fun isValidTelegramLink(telegramLink: String): Int {
        if(telegramLink.isBlank()) {
            return 1
        }
        if(!telegramLink.startsWith("https://t.me/")) {
            return -1
        }
        return 1
    }

    fun updateTravelPreferences(travelPreferences: List<String>) {
        form = form.copy(travelPreferences = travelPreferences)
    }

    fun updateMostDesiredDestinations(mostDesiredDestinations: List<String>) {
        form = form.copy(mostDesiredDestinations = mostDesiredDestinations)
    }
}