package com.example.travelbuddies.viewmodels

import androidx.lifecycle.ViewModel
import com.example.travelbuddies.authentication.UserSession
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.repo.TravelProposalModel

class BookedProposalsListViewModel (private val travelProposalModel: TravelProposalModel) : ViewModel() {

    val bookedProposals = travelProposalModel.bookedProposals

    fun removePendingParticipants(travelProposal: TravelProposal) {
        val usersGroup = travelProposal.pendingParticipants.find { group ->
            group.any { it.id == UserSession.getInstance().currentDbUser.value.id }
        }
        travelProposalModel.removePendingParticipants(
            proposalId = travelProposal.id,
            groupUsers = usersGroup
        )
    }
}