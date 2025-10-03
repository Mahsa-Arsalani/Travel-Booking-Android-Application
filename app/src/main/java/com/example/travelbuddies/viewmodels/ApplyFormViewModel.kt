package com.example.travelbuddies.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.entities.User

class ApplyFormViewModel : ViewModel()  {
    var form = mutableStateListOf(User())
    var validationErrors = mutableStateListOf(User())
    private var initialAgeInput by mutableStateOf("")

    fun validateFields(): Boolean {
        var isValid = true

        form.forEachIndexed { index, _ ->
            val error = User(
                id = "",

                firstName = when (isValidFirstName(form[index].firstName, index)) {
                    -1 -> { isValid = false; "-1" }
                    -2 -> { isValid = false; "-2" }
                    -3 -> { isValid = false; "-3" }
                    else -> ""
                },

                lastName = when (isValidLastName(form[index].lastName, index)) {
                    -1 -> { isValid = false; "-1" }
                    -2 -> { isValid = false; "-2" }
                    -3 -> { isValid = false; "-3" }
                    else -> ""
                },

                nickname = "",
                rating   = 0.0,

                email = when (isValidEmail(form[index].email, index)) {
                    // Only the first person’s email (index == 0) is not allowed to be empty
                    -1 -> if (index == 0) { isValid = false; "-1" } else ""
                    -2 -> { isValid = false; "-2" }
                    else -> ""
                },

                gender = if (!isValidGender(form[index].gender, index)) {
                    isValid = false; "Gender can not be empty"
                } else "" ,

                age = if (isValidAge(form[index].age, index) == -1) {
                    isValid = false; -1
                } else {
                    1
                },

                bio             = "",
                instagramLink   = "",
                telegramLink    = "",

                mostDesiredDestinations = emptyList(),
                travelPreferences       = emptyList(),

                profileImageBytes       = null,

                buddyReviews          = emptyList(),
                favouriteProposalIds  = emptyList(),
                bookedProposalIds     = emptyList()
            )

            if (index < validationErrors.size) {
                validationErrors[index] = error
            } else {
                validationErrors.add(error)
            }
        }

        return isValid
    }

    fun initialAgeInputChange(age: String, index: Int){
        initialAgeInput = age
        addAge(age.toIntOrNull(), index)
    }

    fun addFirstName(firstName: String, index: Int) {
        form[index] = form[index].copy(firstName = firstName)
    }

    fun addLastName(lastName: String, index: Int) {
        form[index] = form[index].copy(lastName = lastName)
    }

    fun addGender(gender: String, index: Int) {
        form[index] = form[index].copy(gender = gender)
    }

    private fun addAge(age: Int?, index: Int) {
        if (age == null) {
            form[index] = form[index].copy(age = 0)
        } else {
            form[index] = form[index].copy(age = age)
        }
    }

    fun addEmail(email: String, index: Int){
        form[index] = form[index].copy(email = email)
    }

    fun addPerson(){
        form.add(User())
        validationErrors.add(User())
    }

    fun removePerson(index: Int){
        form.removeAt(index)
        validationErrors.removeAt(index)
    }

    private fun isValidFirstName(firstName: String, index: Int): Int {
        val nameRegex = Regex("^[\\p{L}' ]+$")

        if(index == 0)
            return 1

        if(firstName.isBlank())
            return -1 //empty first name

        if(firstName.length > 50)
            return -2 //first name too long

        if(!nameRegex.matches(firstName))
            return -3 //invalid firstname

        else return 1
    }

    private fun isValidLastName(lastName: String, index: Int): Int {
        val nameRegex = Regex("^[\\p{L}' ]+$")

        if(index == 0)
            return 1

        if(lastName.isBlank())
            return -1 //empty last name

        if(lastName.length > 50)
            return -2 //last name too long

        if(!nameRegex.matches(lastName))
            return -3 //invalid last name

        else return 1
    }

    private fun isValidGender(gender: String, index: Int): Boolean {
        if(index == 0)
            return true

        if(gender.isBlank()) {
            return false
        }
        return true
    }

    private fun isValidAge(age: Int, index: Int): Int {
        if(index == 0)
            return 1
        if(age < 0)
            return -1
        else
            return 1
    }

    private fun isValidEmail(email: String, index: Int): Int {
        if(index == 0)
            return 1

        if(email.isBlank() || email.length > 50) {
            return -1 //email is empty
        }
        else {
            val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
            if(!emailRegex.matches(email))
                return -2 //invalid email
            else
                return 1 //valid email
        }
    }

    //checks if the application group is too big to be accepted
    fun checkGroupSize(travelProposal: TravelProposal, participantsGroup: List<User>): Boolean{
        var isValid = false

        if((travelProposal.maxParticipantsNumber - travelProposal.approvedParticipants.size) >= participantsGroup.size) //if the group is smaller than the number of remaining slot
            isValid = true

        return isValid
    }
}


