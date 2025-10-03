package com.example.travelbuddies.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelbuddies.Factory
import com.example.travelbuddies.R
import com.example.travelbuddies.model.entities.Notification
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.viewmodels.NotificationsViewModel
import com.example.travelbuddies.viewmodels.SearchViewModel
import com.example.travelbuddies.viewmodels.TravelProposalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    notificationsViewModel: NotificationsViewModel = viewModel(factory = Factory),
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory),
    searchViewModel: SearchViewModel = viewModel(factory = Factory),
    onProposalClick: () -> Unit
) {

    val notificationChips = notificationsViewModel.notificationChips
    val filteredNotifications = notificationsViewModel.filteredNotifications.collectAsState()
    val travelProposals by searchViewModel.travelProposals.collectAsState(initial=emptyList())

    LaunchedEffect(Unit) {
        notificationsViewModel.recalculateFilteredTags()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(R.string.notifications),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 0.dp)
                    )
                },
                modifier = Modifier.padding(end = 16.dp)
            )
        }
    ){ paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Filter chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notificationChips.entries.toList()) { chip ->
                    FilterChip(
                        selected = notificationsViewModel.selectedTags.contains(chip.value),
                        onClick = { notificationsViewModel.toggleTag(chip.value) },
                        label = { Text(stringResource(chip.value.toInt())) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            // Notifications list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = filteredNotifications.value,
                    key = { it.id }
                ) { notification ->
                    SwipeableNotificationCard(
                        notification = notification,
                        travelProposals = travelProposals,
                        travelProposalViewModel = travelProposalViewModel,
                        onDelete = {
                            // cosi l'eliminazione aggiorna immediatamente lo stato
                            notificationsViewModel.deleteNotification(it)
                        },
                        onProposalClick = onProposalClick
                    )
                }
            }
        }
    }
}


@Composable
fun SwipeableNotificationCard(
    notification: Notification,
    travelProposals: List<TravelProposal>,
    travelProposalViewModel: TravelProposalViewModel,
    onDelete: (Notification) -> Unit,
    onProposalClick: () -> Unit,
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val swipeThreshold = 100f
    val context = LocalContext.current
    var cardHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current // Ottieni LocalDensity nel contesto composable

    Box(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        // Background with delete icon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight) // Imposta l'altezza uguale a quella della Card
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.weight(1f))

            if (offsetX < 0) {
                IconButton(
                    onClick = { onDelete(notification) },
                    modifier = Modifier
                        .fillMaxHeight() // L'IconButton occupa tutta l'altezza del Row
                        .width(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.error)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onError
                    )
                }
            }
        }

        // Notification Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val travelProposal = travelProposals.find { it.id == notification.travelProposalId }
                    if (travelProposal == null) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.proposal_not_found),
                            Toast.LENGTH_SHORT
                        ).show()
                        return@clickable
                    }
                    travelProposalViewModel.updateShownProposal(travelProposal)
                    onProposalClick()
                }
                .offset { IntOffset(offsetX.toInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (offsetX < -swipeThreshold) {
                                onDelete(notification)
                            }
                            offsetX = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            val newOffset = offsetX + dragAmount
                            offsetX = if (newOffset < 0f) {
                                newOffset.coerceIn(-200f, 0f)
                            } else {
                                0f
                            }
                        }
                    )
                }
                .onGloballyPositioned { coordinates ->
                    // Usa density per convertire l'altezza in Dp
                    cardHeight = with(density) { coordinates.size.height.toDp() }
                },
            colors = CardDefaults.cardColors(
                containerColor = if (notification.viewed)
                    MaterialTheme.colorScheme.surfaceVariant
                else
                    MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(notification.tag.toInt()),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(notification.message.toInt()),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}