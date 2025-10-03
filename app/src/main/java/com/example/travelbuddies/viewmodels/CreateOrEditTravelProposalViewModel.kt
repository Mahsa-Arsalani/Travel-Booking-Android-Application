package com.example.travelbuddies.viewmodels

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.travelbuddies.authentication.UserSession
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.entities.DateRange
import com.example.travelbuddies.model.repo.TravelProposalModel
import com.example.travelbuddies.model.entities.ItineraryItem
import com.example.travelbuddies.model.entities.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class CreateOrEditTravelProposalViewModel(private val travelProposalModel: TravelProposalModel) : ViewModel() {
    val travelChips = travelProposalModel.travelChips
    var initialPriceInput by mutableStateOf("")
    var finalPriceInput by mutableStateOf("")
    var maxParticipantsNumberInput by mutableStateOf("")

    var isEditing by mutableStateOf(false)
    var editProposal by mutableStateOf(TravelProposal())
        private set

    var validationErrors by mutableStateOf(TravelProposal())

    //function to set isEditing; necessary to initialize editProposal each time isEditing changes
    fun setIsEditing(isEditing: Boolean) {
        this.isEditing = isEditing
        editProposal = if(isEditing){editProposal} else {
            TravelProposal()
        }
    }

    fun updateEditProposal(proposal: TravelProposal){
        editProposal = proposal
    }

    fun cleanParams(){
        initialPriceInput = ""
        finalPriceInput = ""
        maxParticipantsNumberInput = ""
        validationErrors = TravelProposal()
        editProposal = TravelProposal()
    }

    fun validateFields(): Boolean {
        var isValid = true
        validationErrors = TravelProposal(
            id = 0.toString(),
            title = if (!isValidTitle(editProposal.title)) {
                isValid = false
                "Title length must be between 1 and 50 character"
            }
            else {
                ""
            },
            description = if (!isValidDescription(editProposal.description)) {
                isValid = false
                "Description can not be empty"
            }
            else {
                ""
            },
            date = if(editProposal.date.startDate == 0L || editProposal.date.endDate == 0L) {
                isValid = false
                DateRange(1L,1L)
            }
             else if (!isValidDate(editProposal.date)) {
                isValid = false
                DateRange(2L,2L)
            }
            else if(editProposal.date.startDate == 0L || editProposal.date.endDate == 0L) {
                isValid = false
                DateRange(1L,1L)
            }
            else {
                DateRange(0L, 0L)
            },
            initialPrice = if(isValidInitialPrice(editProposal.initialPrice) == -1){
                isValid = false
                -1
            } else if(isValidInitialPrice(editProposal.initialPrice) == -2) {
                isValid = false
                -1
            } else
                1
            ,
            finalPrice = if(isValidFinalPrice(editProposal.finalPrice) == -1){
                isValid = false
                -1 //too big
            } else if(isValidFinalPrice(editProposal.finalPrice) == -2) {
                isValid = false
                -2  //<0 || <initialPrice
            } else
                    1
            ,
            itinerary = if(editProposal.itinerary.isEmpty()) {
                isValid = false
                listOf(ItineraryItem("Missing days","You must specify at least a day",false))
            }
            else if(isValidItinerary(editProposal.itinerary).second) {
                isValid = false
                isValidItinerary(editProposal.itinerary).first
            }
            else if(isValidItinerary(editProposal.itinerary).third){
                isValid = false
                val days = TimeUnit.MILLISECONDS.toDays(editProposal.date.endDate!! - editProposal.date.startDate!!) + 1

                List(days.toInt()) {
                    ItineraryItem(
                        "Wrong number of days","You must specify the same amount of days of the trip",false
                    )
                }
            }
            else {
                emptyList()
            },
            tags = if(editProposal.tags.isEmpty()) {
                isValid = false
                mutableListOf("You must select at least one tag")
            }
            else {
                mutableListOf()
            },
            owner = User(),
            approvedParticipants = mutableListOf(),
            rejectedParticipants = mutableListOf(),
            pendingParticipants = mutableListOf(),
            maxParticipantsNumber = if(!isValidMaxParticipantsNumber(editProposal.maxParticipantsNumber)) {
                isValid = false
                -1
            } else {
                1
            },
            photosBytes = emptyList(),
            travelReviews = mutableListOf()
        )
        return isValid
    }

    fun updateProposal() {
        if (validateFields()) {
            travelProposalModel.updateProposal(editProposal)
        }
    }

    private fun isValidTitle(title: String): Boolean {
        if(title.isBlank() || title.length > 50) {
            return false
        }
        return true
    }

    private fun isValidDescription(description: String): Boolean {
        if(description.isBlank()) {
            return false
        }
        return true
    }

    private fun isValidDate(date: DateRange): Boolean {
        val now = System.currentTimeMillis()
        if(date.startDate!! < now || date.endDate!! < now) {
            return false
        }
        return true
    }


    private fun isValidInitialPrice(price: Int): Int {
        if(price <= 0)
            return -1
        else
            return 1
    }

    private fun isValidFinalPrice(price: Int): Int {
        if(price <= 0)
            return -1
        else if(price < editProposal.initialPrice)
            return  -2
        else
            return 1
    }

    private fun isValidMaxParticipantsNumber(maxParticipantsNumber: Int): Boolean {
        if(maxParticipantsNumber <= 1) {
            return false
        }
        return true
    }

    private fun isValidItinerary(itinerary: List<ItineraryItem>): Triple<List<ItineraryItem>, Boolean, Boolean> {
        val errorItinerary = itinerary.map { (loc, desc, isFreeActivity) ->
            val locErr = if (loc.isBlank()) "Location can not be empty" else ""
            val descErr = if (desc.isBlank()) "Description can not be empty" else ""
            ItineraryItem(locErr, descErr, isFreeActivity)
        }
        val isError = errorItinerary.any { (locErr, descErr, _) ->
            locErr.isNotEmpty() || descErr.isNotEmpty()
        }
        val validDays = isValidDaysNumber()
        return Triple(errorItinerary, isError, validDays)
    }

    fun isValidDaysNumber(): Boolean{
        var days = 0L
        if(isValidDate(editProposal.date)){
            val millisDiff = editProposal.date.endDate?.minus(editProposal.date.startDate!!)
            days = (millisDiff?.let { TimeUnit.MILLISECONDS.toDays(it) }!!) + 1
        }
        val validDays = editProposal.itinerary.size.toLong() != days  //false if we have less or more itinerary days than travel duration

        return validDays
    }

    fun updateTitle(title: String) {
        editProposal = editProposal.copy(title = title)
    }

    fun updateDescription(description: String) {
        editProposal = editProposal.copy(description = description)
    }

    fun maxNumberOfParticipantChange(number: String){
        maxParticipantsNumberInput = number
        updateMaxParticipantsNumber(number.toIntOrNull())
    }

    private fun updateMaxParticipantsNumber(maxParticipantsNumber: Int?) {
        if(maxParticipantsNumber == null) {
            editProposal = editProposal.copy(maxParticipantsNumber = 0)
        }
        else {
            editProposal = editProposal.copy(maxParticipantsNumber = maxParticipantsNumber)
        }
    }

    fun initialPriceInputChange(price: String){
        initialPriceInput = price
        updateInitialPrice(price.toIntOrNull())
    }

    fun finalPriceInputChange(price: String){
        finalPriceInput = price
        updateFinalPrice(price.toIntOrNull())
    }

    private fun updateInitialPrice(price: Int?) {
        if(price == null) {
            editProposal = editProposal.copy(initialPrice = 0)
        }
        else {
            editProposal = editProposal.copy(initialPrice = price)
        }
    }

    private fun updateFinalPrice(price: Int?) {
        if(price == null) {
            editProposal = editProposal.copy(finalPrice = 0)
        }
        else {
            editProposal = editProposal.copy(finalPrice = price)
        }
    }

    fun updateItinerary(index: Int, updatedItineraryItem: ItineraryItem) {
        editProposal = editProposal.copy(
            itinerary = editProposal.itinerary.mapIndexed { i, currentItineraryItem ->
                if (i == index) {
                    updatedItineraryItem
                } else {
                    currentItineraryItem
                }
            }
        )
    }

    fun updateDate(date: DateRange) {
        val (start, end) = date
        if (start != null && end != null) {
            editProposal = editProposal.copy(date = DateRange(start, end))
        }
    }

    fun addItinerary(itineraryItemToAdd: ItineraryItem) {
        editProposal = editProposal.copy(
            itinerary = editProposal.itinerary.plus(itineraryItemToAdd)
        )
    }

    fun removeItinerary(index: Int) {
        editProposal = editProposal.copy(itinerary = editProposal.itinerary.minus(editProposal.itinerary[index]).toMutableList())
    }

    fun addTag(tag: String) {
        editProposal = editProposal.copy(tags = editProposal.tags.plus(tag).toMutableList())
    }

    fun removeTag(tag: String) {
        editProposal = editProposal.copy(tags = editProposal.tags.minus(tag).toMutableList())
    }

    fun removePhoto(photoBytes: ByteArray) {
        editProposal = editProposal.copy(photosBytes = editProposal.photosBytes - photoBytes)

    }

    fun addPhotoFromUri(context: Context, uri: Uri) {
        CoroutineScope(Dispatchers.IO).launch {
            val bytes: ByteArray? = try {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }

            if (bytes != null) {
                withContext(Dispatchers.Main) {
                    val currentList = editProposal.photosBytes
                    editProposal = editProposal.copy(
                        photosBytes = currentList + bytes
                    )
                }
            }
        }
    }

    fun clearItineraryErrors() {
        validationErrors = validationErrors.copy(itinerary = emptyList())
    }

    fun createProposal() {
        val currentOwner = UserSession.getInstance().currentDbUser.value

        val newProposal = TravelProposal(
            title = editProposal.title,
            description = editProposal.description,
            date = editProposal.date,
            initialPrice = editProposal.initialPrice,
            finalPrice = editProposal.finalPrice,
            itinerary = editProposal.itinerary,
            tags = editProposal.tags,
            owner = currentOwner,
            approvedParticipants = mutableListOf(currentOwner),
            rejectedParticipants = mutableListOf(),
            pendingParticipants = mutableListOf(),
            maxParticipantsNumber = editProposal.maxParticipantsNumber,
            photosBytes = editProposal.photosBytes,
            travelReviews = mutableListOf()
        )
        travelProposalModel.addProposal(newProposal)
        editProposal = TravelProposal() // Reset the form

    }
}