package com.example.travelbuddies.viewmodels

import androidx.lifecycle.ViewModel
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.repo.TravelProposalModel
import com.example.travelbuddies.model.entities.TravelReview

class TravelReviewViewModel(private val travelProposalModel: TravelProposalModel): ViewModel() {

    fun addReview(review: TravelReview, travelProposal: TravelProposal){
        travelProposalModel.addTravelReview(review, travelProposal)
    }
}