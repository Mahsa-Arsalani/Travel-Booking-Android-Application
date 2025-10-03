package com.example.travelbuddies.screens

import android.util.Log
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.travelbuddies.Factory
import com.example.travelbuddies.model.entities.Notification
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.repo.LastMinuteReminder
import com.example.travelbuddies.model.repo.TravelProposalModel
import com.example.travelbuddies.viewmodels.NotificationsViewModel
import com.example.travelbuddies.viewmodels.TravelProposalViewModel
import com.example.travelbuddies.viewmodels.UserProfileViewModel
import kotlinx.coroutines.launch

@Composable
fun ReminderHandler(
    snackbarHostState: SnackbarHostState,
    navController: NavController,
    travelProposalModel: TravelProposalModel,
    travelProposalViewModel: TravelProposalViewModel,
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    notificationsViewModel: NotificationsViewModel = viewModel (factory = Factory )
) {
    val coroutineScope = rememberCoroutineScope()
    val currentFirebaseUser = userProfileViewModel.currentFirebaseUser.collectAsState()
    val currentDbUser = userProfileViewModel.currentLoggedUser.collectAsState()

    val shownNotifications = remember { mutableSetOf<String>() }

    var lastProcessedNotificationCount by remember { mutableStateOf(0) }

    var areNotificationsEnabled = notificationsViewModel.areNotificationsEnabled.collectAsState()

    val context = LocalContext.current

    //Collects travel proposals
    LaunchedEffect(Unit) {
        Log.d("ReminderHandler", "Starting to collect travel proposals")
        travelProposalModel.travelProposals.collect { proposals ->
            Log.d("ReminderHandler", "Received ${proposals.size} proposals")
            val favouriteProposals = proposals.filter { proposal ->
                currentDbUser.value.favouriteProposalIds.contains(proposal.id)
            }
            checkUpcomingTrips(favouriteProposals)
        }
    }

    //Collects last minute trips
    LaunchedEffect(currentDbUser.value) {
        Log.d("ReminderHandler", "Starting to collect reminder events")

        LastMinuteReminder.reminderEvents.collect { proposal ->
            Log.d("ReminderHandler", "Received reminder event for trip: ${proposal.title}")
            val message = "This trip expires in 24 hours!"
            val notificationKey = "last_minute_${proposal.id}"

            if (!shownNotifications.contains(notificationKey)) {
                shownNotifications.add(notificationKey) // immediatly add to avoid duplicates

                coroutineScope.launch {
                    try {
                        val result = snackbarHostState.showSnackbar(
                            message = message,
                            actionLabel = "Check now!",
                            duration = SnackbarDuration.Short,
                            withDismissAction = true
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            Log.d(
                                "ReminderHandler",
                                "Snackbar action clicked, navigating to trip: ${proposal.id}"
                            )
                            travelProposalViewModel.updateShownProposal(proposal)
                            navController.navigate("travelProposal")

                            // Mark the last minute notification as viewed
                            val notification = Notification(
                                tag = "last_minute",
                                message = context.getString(message.toInt()),
                                travelProposalId = proposal.id,
                                viewed = true
                            )
                            userProfileViewModel.markNotificationAsViewed(notification)
                        }
                    } catch (e: Exception) {
                        Log.e("ReminderHandler", "Error showing snackbar", e)
                        // Remove if there was an error
                        shownNotifications.remove(notificationKey)
                    }
                }
            } else {
                Log.d("ReminderHandler", "Notification already shown: $notificationKey")
            }
        }
    }

    //Collects user notifications from database
    LaunchedEffect(currentFirebaseUser.value?.uid) {
        currentFirebaseUser.value?.uid?.let { userId ->
            Log.d("ReminderHandler", "Starting to collect notification events for user: $userId")

            userProfileViewModel.getUserNotifications(userId).collect { notifications ->
                Log.d("ReminderHandler", "Received ${notifications.size} notifications from database")

                // filter only the notifications with viewed=false
                val unviewedNotifications = notifications.filter { !it.viewed }

                // controls if there are new notifications to show
                if (unviewedNotifications.size > lastProcessedNotificationCount) {
                    // only takes new notifications (the newly added)
                    val newNotifications = unviewedNotifications.drop(lastProcessedNotificationCount)
                    lastProcessedNotificationCount = unviewedNotifications.size

                    Log.d("ReminderHandler", "Processing ${newNotifications.size} new notifications")

                    newNotifications.forEach { notification ->
                        Log.d("ReminderHandler", "Processing new notification: ${notification.message}")

                        // Create unique key for this notification
                        val notificationKey = "${notification.id}}"

                        if (!shownNotifications.contains(notificationKey)) {
                            shownNotifications.add(notificationKey) // Add immediately to avoid duplicates

                            Log.d("ReminderHandler", "Showing new notification: ${notification.message}")
                            coroutineScope.launch {
                                try {
                                    if (areNotificationsEnabled.value) {
                                        val result = snackbarHostState.showSnackbar(
                                            message = context.getString(notification.message.toInt()),
                                            actionLabel = "View",
                                            duration = SnackbarDuration.Short,
                                            withDismissAction = true
                                        )

                                        if (result == SnackbarResult.ActionPerformed) {
                                            Log.d(
                                                "ReminderHandler",
                                                "Snackbar action clicked, navigating to trip: ${notification.travelProposalId}"
                                            )
                                            travelProposalViewModel.getTravelProposalById(
                                                notification.travelProposalId
                                            )?.let { proposal ->
                                                travelProposalViewModel.updateShownProposal(proposal)
                                                navController.navigate("travelProposal")
                                            }
                                        }
                                    }

                                    // Mark notification as viewed sempre, anche se non si clicca l'azione
                                    userProfileViewModel.markNotificationAsViewed(notification)

                                } catch (e: Exception) {
                                    Log.e("ReminderHandler", "Error showing snackbar", e)
                                    shownNotifications.remove(notificationKey)
                                }
                            }
                        } else {
                            Log.d("ReminderHandler", "Notification already shown: $notificationKey")
                            // Marca come vista anche se già mostrata
                            userProfileViewModel.markNotificationAsViewed(notification)
                        }
                    }
                } else if (unviewedNotifications.isEmpty()) {
                    // Reset del contatore se non ci sono più notifiche non visualizzate
                    lastProcessedNotificationCount = 0
                }
            }
        }
    }
}

private fun checkUpcomingTrips(proposals: List<TravelProposal>) {
    val now = System.currentTimeMillis()
    val twentyFourHoursMs = 24L * 60L * 60L * 1000L
    val cutoff = now + twentyFourHoursMs //max time range to check (24h from now)

    val proposalsToRemind: List<TravelProposal> = proposals.filter { proposal ->
        proposal.date.startDate in now..cutoff
    }

    Log.d("ReminderHandler", "Found ${proposalsToRemind.size} trips starting in next 24 hours")
    proposalsToRemind.forEach { proposal ->
        Log.d("ReminderHandler", "Sending reminder for trip: ${proposal.title}")
        LastMinuteReminder.sendReminderEvent(proposal)
    }
}