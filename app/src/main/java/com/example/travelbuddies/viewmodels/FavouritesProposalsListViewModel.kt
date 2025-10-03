package com.example.travelbuddies.viewmodels

import androidx.lifecycle.ViewModel
import com.example.travelbuddies.model.repo.TravelProposalModel

class FavouritesProposalsListViewModel (travelProposalModel: TravelProposalModel) : ViewModel() {

    val favouritesProposals = travelProposalModel.favouritesProposals
}