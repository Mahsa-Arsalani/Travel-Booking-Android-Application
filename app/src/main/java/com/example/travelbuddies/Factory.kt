package com.example.travelbuddies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.travelbuddies.model.repo.NotificationModel
import com.example.travelbuddies.model.repo.TravelProposalModel
import com.example.travelbuddies.model.repo.UserModel
import com.example.travelbuddies.viewmodels.BuddyReviewsViewModel
import com.example.travelbuddies.viewmodels.ApplyFormViewModel
import com.example.travelbuddies.viewmodels.BookedProposalsListViewModel
import com.example.travelbuddies.viewmodels.CreateOrEditTravelProposalViewModel
import com.example.travelbuddies.viewmodels.FavouritesProposalsListViewModel
import com.example.travelbuddies.viewmodels.NotificationsViewModel
import com.example.travelbuddies.viewmodels.RegistrationFormViewModel
import com.example.travelbuddies.viewmodels.SearchViewModel
import com.example.travelbuddies.viewmodels.TravelProposalViewModel
import com.example.travelbuddies.viewmodels.TravelReviewViewModel
import com.example.travelbuddies.viewmodels.UserListViewModel
import com.example.travelbuddies.viewmodels.UserProfileViewModel
import com.example.travelbuddies.viewmodels.WriteReviewPeopleViewModel
import com.example.travelbuddies.viewmodels.WriteReviewTravelViewModel

object Factory : ViewModelProvider.Factory {

    private var userModel: UserModel = UserModel()
    private var travelProposalModel = TravelProposalModel()
    private var notificationModel = NotificationModel()

    // singleton instances for all viewmodels... otherwise since navhost has different scope for each composable, factory would recreate the vm objects for the different composable screeens. but instead they must be the same for all
    private var travelProposalViewModelInstance: TravelProposalViewModel? = null
    private var createOrEditTravelProposalViewModelInstance: CreateOrEditTravelProposalViewModel? = null
    private var searchViewModelInstance: SearchViewModel? = null
    private var userProfileViewModelInstance: UserProfileViewModel? = null
    private var userListViewModelInstance: UserListViewModel? = null
    private var buddyReviewsViewModelInstance: BuddyReviewsViewModel? = null
    private var applyFormViewModelInstance: ApplyFormViewModel? = null
    private var writeReviewPeopleViewModelInstance: WriteReviewPeopleViewModel? = null
    private var writeReviewTravelViewModelInstance: WriteReviewTravelViewModel? = null
    private var travelReviewViewModelInstance: TravelReviewViewModel? = null
    private var favouritesProposalsListViewModelInstance: FavouritesProposalsListViewModel? = null
    private var bookedProposalsListViewModelInstance: BookedProposalsListViewModel? = null
    private var registrationFormViewModelInstance: RegistrationFormViewModel? = null
    private var notificationsViewModelInstance: NotificationsViewModel? = null

    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return when {
            modelClass.isAssignableFrom(TravelProposalViewModel::class.java) -> {
                if (travelProposalViewModelInstance == null) {
                    travelProposalViewModelInstance = TravelProposalViewModel(travelProposalModel)
                }
                travelProposalViewModelInstance as T
            }
            modelClass.isAssignableFrom(CreateOrEditTravelProposalViewModel::class.java) -> {
                if (createOrEditTravelProposalViewModelInstance == null) {
                    createOrEditTravelProposalViewModelInstance = CreateOrEditTravelProposalViewModel(travelProposalModel)
                }
                createOrEditTravelProposalViewModelInstance as T
            }
            modelClass.isAssignableFrom(SearchViewModel::class.java) -> {
                if (searchViewModelInstance == null) {
                    searchViewModelInstance = SearchViewModel(travelProposalModel)
                }
                searchViewModelInstance as T
            }
            modelClass.isAssignableFrom(UserProfileViewModel::class.java) -> {
                if (userProfileViewModelInstance == null) {
                    userProfileViewModelInstance = UserProfileViewModel(userModel, travelProposalModel)
                }
                userProfileViewModelInstance as T
            }
            modelClass.isAssignableFrom(UserListViewModel::class.java) -> {
                if (userListViewModelInstance == null) {
                    userListViewModelInstance = UserListViewModel(userModel)
                }
                userListViewModelInstance as T
            }
            modelClass.isAssignableFrom(BuddyReviewsViewModel::class.java) -> {
                if (buddyReviewsViewModelInstance == null) {
                    buddyReviewsViewModelInstance = BuddyReviewsViewModel(userModel)
                }
                buddyReviewsViewModelInstance as T
            }
            modelClass.isAssignableFrom(ApplyFormViewModel::class.java) -> {
                if(applyFormViewModelInstance == null) {
                    applyFormViewModelInstance = ApplyFormViewModel()
                }
                applyFormViewModelInstance as T
            }
            modelClass.isAssignableFrom(WriteReviewPeopleViewModel::class.java) -> {
                if(writeReviewPeopleViewModelInstance == null) {
                    writeReviewPeopleViewModelInstance = WriteReviewPeopleViewModel()
                }
                writeReviewPeopleViewModelInstance as T
            }
            modelClass.isAssignableFrom(WriteReviewTravelViewModel::class.java) -> {
                if(writeReviewTravelViewModelInstance == null) {
                    writeReviewTravelViewModelInstance = WriteReviewTravelViewModel()
                }
                writeReviewTravelViewModelInstance as T
            }
            modelClass.isAssignableFrom(TravelReviewViewModel::class.java) -> {
                if(travelReviewViewModelInstance == null) {
                    travelReviewViewModelInstance = TravelReviewViewModel(travelProposalModel)
                }
                travelReviewViewModelInstance as T
            }
            modelClass.isAssignableFrom(FavouritesProposalsListViewModel::class.java) -> {
                if(favouritesProposalsListViewModelInstance == null) {
                    favouritesProposalsListViewModelInstance = FavouritesProposalsListViewModel(travelProposalModel)
                }
                favouritesProposalsListViewModelInstance as T
            }
            modelClass.isAssignableFrom(BookedProposalsListViewModel::class.java) -> {
                if(bookedProposalsListViewModelInstance == null) {
                    bookedProposalsListViewModelInstance = BookedProposalsListViewModel(travelProposalModel)
                }
                bookedProposalsListViewModelInstance as T
            }
            modelClass.isAssignableFrom(RegistrationFormViewModel::class.java) -> {
                if(registrationFormViewModelInstance == null) {
                    registrationFormViewModelInstance = RegistrationFormViewModel(travelProposalModel)
                }
                registrationFormViewModelInstance as T
            }
            modelClass.isAssignableFrom(NotificationsViewModel::class.java) -> {
                if(notificationsViewModelInstance == null) {
                    notificationsViewModelInstance = NotificationsViewModel(notificationModel, userModel)
                }
                notificationsViewModelInstance as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel")
        }
    }
}
