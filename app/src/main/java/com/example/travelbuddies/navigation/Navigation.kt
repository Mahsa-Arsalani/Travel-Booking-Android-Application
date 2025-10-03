package com.example.travelbuddies.navigation

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material3.Scaffold
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.travelbuddies.Factory
import com.example.travelbuddies.screens.*
import com.example.travelbuddies.viewmodels.CreateOrEditTravelProposalViewModel
import com.example.travelbuddies.viewmodels.UserProfileViewModel
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.travelbuddies.authentication.GoogleSignInActivity

@Composable
fun AppNavigation(
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    createOrEditTravelProposalVm: CreateOrEditTravelProposalViewModel = viewModel(factory = Factory),
    navController: NavHostController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val context = LocalContext.current

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) { // Login was successful and user already exists in DB
            userProfileViewModel.showMyProfile()  // Update shownUserProfile
        } else if (result.resultCode == 6666)  { // Login was successful but user doesn't exist in DB
            navController.navigate("registration") // Navigate to registration screen
        }
        else if(result.resultCode == 6665) {  // Login was cancelled
            Toast.makeText(context, "Error, can not log in", Toast.LENGTH_SHORT).show()
        }
    }

    var currentRoute: String = navBackStackEntry
        ?.destination
        ?.route
        ?: BottomNavItem.Home.route

    Scaffold(
        bottomBar = {
            if (currentRoute != "registration") {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        currentRoute = route
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(
                route = "home",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                HomeScreen(
                    onProposalClick = {
                        navController.navigate("travelProposal")
                    },
                    onGoToNotifications = {
                        navController.navigate("notifications")
                    }
                )
            }

            composable("login") {
                LoginScreen {
                    context.startActivity(
                        Intent(context, GoogleSignInActivity::class.java)
                    )
                }
            }

            composable(
                route = "notifications",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                NotificationsScreen(
                    onProposalClick = {
                        navController.navigate("travelProposal")
                    },
                )
            }

            composable(
                route = "travelProposal",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                TravelProposalScreen(
                    onGoToDuplicateProposal = {
                        navController.navigate("createOrEditProposal")
                    },
                    onGoToUserProfile = {
                        navController.navigate("userProfile")
                    },
                    onGoToApplyForm = {
                        navController.navigate("applyForm")
                    },
                    onGoToWriteReviewPeopleScreen = {
                        navController.navigate("writeReviewPeople")
                    },
                    onGoToWriteReviewTravelScreen = {
                        navController.navigate("writeReviewTravel")
                    },
                )
            }

            composable(
                route = "personalReviews",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                PersonalReviewScreen(onGotoUserProfile = {
                    navController.navigate("userProfile")
                })
            }

            composable(
                route = "userProfile",  // I have to put both userProfile and myUserProfile routes because I can reach my profile by both ways, either by clicking on the icon in bottom bar or normally by clicking my profile pic in a review or in a proposal
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                UserProfileScreen(
                    onGoToPersonalReview = {
                        navController.navigate("personalReviews")
                    },
                    onGoToSettings = {
                        navController.navigate("settings")
                    },
                    onGoToEditProfile = {
                        userProfileViewModel.toggleEditing()
                    },
                    onGotoCreateProposal = {
                        createOrEditTravelProposalVm.cleanParams()
                        navController.navigate("createOrEditProposal")
                    },
                    onGoToProposal = {
                        navController.navigate("travelProposal")
                    },
                    onGoToEditProposal = {
                        createOrEditTravelProposalVm.setIsEditing(true)
                        navController.navigate("createOrEditProposal")
                    },
                    onSignInClick = {
                        val intent = Intent(context, GoogleSignInActivity::class.java)
                        googleSignInLauncher.launch(intent)
                    }
                )
            }

            composable(
                route = "myUserProfile",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                userProfileViewModel.showMyProfile()
                UserProfileScreen(
                    onGoToPersonalReview = {
                        navController.navigate("personalReviews")
                    },
                    onGoToSettings = {
                        navController.navigate("settings")
                    },
                    onGoToEditProfile = {
                        userProfileViewModel.toggleEditing()
                    },
                    onGotoCreateProposal = {
                        createOrEditTravelProposalVm.cleanParams()
                        navController.navigate("createOrEditProposal")
                    },
                    onGoToProposal = {
                        navController.navigate("travelProposal")
                    },
                    onGoToEditProposal = {
                        createOrEditTravelProposalVm.setIsEditing(true)
                        navController.navigate("createOrEditProposal")
                    },
                    onSignInClick = {
                        val intent = Intent(context, GoogleSignInActivity::class.java)
                        googleSignInLauncher.launch(intent)
                    }
                )
            }

            composable(
                route = "searchScreen",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                SearchScreen(
                    onProposalClick = {
                        navController.navigate("travelProposal")
                    },
                    onGoToUserProfile = {
                        navController.navigate("userProfile")
                    }
                )
            }

            composable(
                route = "favouritesProposals",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                FavouritesProposalsScreen(
                    onProposalClick = {
                        navController.navigate("travelProposal")
                    },
                    onSignInClick = {
                        val intent = Intent(context, GoogleSignInActivity::class.java)
                        googleSignInLauncher.launch(intent)
                    }
//                    onGoToUserProfile = {
//                        navController.navigate("userProfile")
//                    }
                )
            }

            composable(
                route = "bookedProposals",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                BookedProposalsListScreen(
                    onProposalClick = {
                        navController.navigate("travelProposal")
                    },
                    onSignInClick = {
                        val intent = Intent(context, GoogleSignInActivity::class.java)
                        googleSignInLauncher.launch(intent)
                    }
//                    onGoToUserProfile = {
//                        navController.navigate("userProfile")
//                    }
                )
            }

            composable(
                route = "createOrEditProposal",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                CreateOrEditTravelProposalScreen(
                    onExit = {
                        createOrEditTravelProposalVm.setIsEditing(false)
                        createOrEditTravelProposalVm.cleanParams()
                        navController.navigate("myUserProfile") {
                        }
                    }
                )
            }

            composable(
                route = "applyForm",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                ApplyFormScreen(
                    onGoToHome = {
                        navController.navigate("home")
                    }
                )
            }

            composable(
                route = "writeReviewPeople",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                WriteReviewPeopleScreen(
                    onGoToHome = {
                        navController.navigate("home") {
                            popUpTo("travelProposal") {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(
                route = "writeReviewTravel",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                WriteReviewTravelScreen(
                    onGoToTravelProposal = {
                        navController.navigate("home") {
                            popUpTo("travelProposal") {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(
                route = "settings",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                SettingsScreen(
                    onLogoutClick = {
                        val intent = Intent(context, GoogleSignInActivity::class.java).apply {
                            action = GoogleSignInActivity.ACTION_SIGN_OUT
                        }
                        context.startActivity(intent)
                    }
                )
            }

            composable(
                route = "registration",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
                RegistrationFormScreen(
                    onGoToMyProfile = {
                        userProfileViewModel.showMyProfile()
                        navController.navigate("myUserProfile")
                    }
                )
            }
        }
    }
}
