package com.example.travelbuddies.viewmodels

import androidx.lifecycle.ViewModel
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.entities.DateRange
import com.example.travelbuddies.model.repo.TravelProposalModel
import com.example.travelbuddies.model.entities.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class TravelProposalViewModel(val travelProposalModel: TravelProposalModel) : ViewModel() {
    var shownProposal = MutableStateFlow(TravelProposal())

    fun addApprovedParticipants(travelProposalId: String, userGroup: List<User>) {
        CoroutineScope(Dispatchers.IO).launch {
            travelProposalModel.addApprovedParticipants(travelProposalId, userGroup)
            val newProposal = travelProposalModel.getTravelProposalById(travelProposalId)
            updateShownProposal(newProposal!!)
        }
    }

    fun addRejectedParticipants(travelProposalId: String, userGroup: List<User>) {
        CoroutineScope(Dispatchers.IO).launch {
            travelProposalModel.addRejectedParticipants(travelProposalId, userGroup)
            val newProposal = travelProposalModel.getTravelProposalById(travelProposalId)
            updateShownProposal(newProposal!!)
        }
    }

    fun addPendingParticipants(travelProposalId: String, userGroup: List<User>) {
        CoroutineScope(Dispatchers.IO).launch {
            travelProposalModel.addPendingParticipants(travelProposalId, userGroup)
            travelProposalModel.addBookedProposal(travelProposalId, userGroup[0].id)
            val newProposal = travelProposalModel.getTravelProposalById(travelProposalId)
            updateShownProposal(newProposal!!)
        }
    }

    fun isPastProposal(date: DateRange): Boolean {
        val now = System.currentTimeMillis()
        if(date.startDate!! < now || date.endDate!! < now) {
            return true
        }
        return false
    }

    fun updateShownProposal(proposal: TravelProposal) {
        shownProposal.value = proposal
    }

    fun toggleFavourite(travelProposal: TravelProposal) {
        travelProposalModel.toggleFavourite(travelProposal)
    }

    //checks if the user is logged (or is an unregistered person)
    fun isRegisteredUser(user: User): Boolean{
        return user.id!=""  // since if user is registered it has an ID

    }

    suspend fun getTravelProposalById(id: String): TravelProposal? {
        return travelProposalModel.getTravelProposalById(id)
    }
}