package com.example.travelbuddies.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelbuddies.Factory
import com.example.travelbuddies.viewmodels.UserProfileViewModel
import com.example.travelbuddies.viewmodels.SearchViewModel
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.layout.ContentScale
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.viewmodels.TravelProposalViewModel
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import com.example.travelbuddies.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    searchViewModel: SearchViewModel = viewModel(factory = Factory),
    onProposalClick: () -> Unit,
    onGoToNotifications: () -> Unit
) {
    val currentLoggedUser by userProfileViewModel.currentLoggedUser.collectAsState()
    val travelProposals by searchViewModel.travelProposals.collectAsState(initial=emptyList())
    val currentFirebaseUser = userProfileViewModel.currentFirebaseUser.collectAsState()
    val now = System.currentTimeMillis()

    // Suggested travels: future proposals, not owned by user, max 10, sorted by start date
    var suggestedTravels = emptyList<TravelProposal>()
    if (currentLoggedUser.id!="") { // if user is logged
        suggestedTravels = travelProposals
            .filter { it.date.startDate!! > now && it.owner.id != currentLoggedUser.id && it.tags.any { tag -> tag in currentLoggedUser.travelPreferences } }
            .take(10)
    }else{
        suggestedTravels = travelProposals
            .filter { it.date.startDate!! > now }
            .take(10)
    }

    // Past Trips: proposals ended in the past, max 10, sorted by end date descending
    val pastTrips = travelProposals
        .filter { it.date.endDate!! < now }
        .sortedByDescending { it.date.endDate }
        .take(10)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Home page",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 0.dp)
                    )
                },
                actions = {
                    if(currentFirebaseUser.value != null && currentLoggedUser.firstName.isNotBlank()) {
                        IconButton(
                            onClick = { onGoToNotifications() },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                modifier = Modifier.padding(end = 16.dp)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(text = stringResource(R.string.suggested_trips), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            ShowTravelsCarousel(travels = suggestedTravels, onProposalClick = onProposalClick)
            Spacer(Modifier.height(24.dp))

            Text(text = stringResource(R.string.past_trips), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            ShowTravelsCarousel(travels = pastTrips, onProposalClick = onProposalClick)
        }
    }
}

@Composable
fun ShowTravelsCarousel(travels: List<TravelProposal>,
                        onProposalClick: () -> Unit,
                        travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory)) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        items(travels) { proposal ->
            Box(
                Modifier
                    .width(260.dp)
                    .height(160.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        travelProposalViewModel.updateShownProposal(proposal)
                        onProposalClick()
                    }
            ) {
                // Background image
                if (proposal.photosBytes.isNotEmpty()) {
                    ShowPhoto(photoBytes = proposal.photosBytes.first())
                }

                // Gradient overlay for better text visibility
                Box(
                    Modifier
                        .matchParentSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.25f)
                                ),
                                startY = 0f,
                                endY = 300f
                            )
                        )
                        .border(
                            BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(20.dp)
                        )
                )
                
                // Title with improved styling
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = proposal.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ShowPhoto(photoBytes: ByteArray) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
    ) {
        if (photoBytes.isNotEmpty()) {             // we decode bytes into Bitmap, then in ImageBitmap
            val bmp = remember(photoBytes) {
                BitmapFactory.decodeByteArray(photoBytes, 0, photoBytes.size)
            }
            val imageBitmap = remember(bmp) {
                bmp?.asImageBitmap()
            }
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}