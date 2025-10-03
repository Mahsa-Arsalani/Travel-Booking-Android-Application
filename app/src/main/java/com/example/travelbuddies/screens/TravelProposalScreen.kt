package com.example.travelbuddies.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import android.graphics.BitmapFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.travelbuddies.viewmodels.CreateOrEditTravelProposalViewModel
import com.example.travelbuddies.Factory
import com.example.travelbuddies.model.entities.DateRange
import com.example.travelbuddies.model.entities.ItineraryItem
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.viewmodels.TravelProposalViewModel
import com.example.travelbuddies.model.entities.User
import com.example.travelbuddies.viewmodels.UserProfileViewModel
import com.example.travelbuddies.viewmodels.WriteReviewPeopleViewModel
import com.example.travelbuddies.viewmodels.WriteReviewTravelViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelbuddies.model.entities.TravelReview
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import com.example.travelbuddies.R
import com.example.travelbuddies.viewmodels.FavouritesProposalsListViewModel
import com.example.travelbuddies.viewmodels.NotificationsViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun TravelProposalScreen(
    onGoToDuplicateProposal: () -> Unit,
    onGoToUserProfile: () -> Unit,
    onGoToApplyForm: () -> Unit,
    onGoToWriteReviewPeopleScreen: () -> Unit,
    onGoToWriteReviewTravelScreen: () -> Unit,
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory),
    writeReviewTravelViewModel: WriteReviewTravelViewModel = viewModel(factory = Factory),
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
) {
    val travelProposal by travelProposalViewModel.shownProposal.collectAsState()
    val isPastProposal = travelProposalViewModel.isPastProposal(travelProposal.date)
    val currentLoggedUser = userProfileViewModel.currentLoggedUser.collectAsState(initial = User())
    var selectedReviewIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        content = { _ ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(0.dp)
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    ShowTopBar(travelProposal, onGoToDuplicateProposal)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                    {
                        ShowProposalTitle(travelProposal.title)
                        Spacer(modifier = Modifier.height(5.dp))
                        ShowOwnerInfo(travelProposal.owner, onGoToUserProfile)
                        Spacer(modifier = Modifier.height(5.dp))
                        ShowPhotosCarousel(travelProposal.photosBytes)
                        Spacer(modifier = Modifier.height(5.dp))
                        ShowTags(travelProposal.tags)
                        Spacer(modifier = Modifier.height(5.dp))
                        ShowDescription(travelProposal.description)
                        Spacer(modifier = Modifier.height(5.dp))
                        ShowDate(travelProposal.date)
                        Spacer(modifier = Modifier.height(5.dp))
                        ShowItinerary(travelProposal.itinerary)
                        Spacer(modifier = Modifier.height(5.dp))
                        Row {
                            ShowPrice(
                                travelProposal.initialPrice,
                                travelProposal.finalPrice
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        ShowParticipants(
                            travelProposal,
                            currentLoggedUser.value,
                            onGoToUserProfile,
                            onGoToWriteReviewPeopleScreen,
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        ShowParticipateButton(
                            travelProposal,
                            currentLoggedUser.value,
                            onGoToApplyForm
                        )
                    }
                }
                if (isPastProposal
                    && travelProposal.approvedParticipants.any { it.id == currentLoggedUser.value.id }
                    && !writeReviewTravelViewModel.hasWrittenReview(
                        currentLoggedUser.value,
                        travelProposal
                    )
                ) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Button(
                                onClick = {
                                    writeReviewTravelViewModel.selectedTravelProposal(
                                        travelProposal
                                    )
                                    onGoToWriteReviewTravelScreen()

                                },
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .width(200.dp)
                                    .padding(vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color.Black
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                border = BorderStroke(1.dp, Color.Black)
                            ) {
                                Text(stringResource(R.string.add_trip_review), fontSize = 16.sp)
                            }
                        }

                    }

                }
                // Show reviews for past proposals
                if (isPastProposal && travelProposal.travelReviews.isNotEmpty()) {
                    item {
                        ShowReviewsSection(
                            travelReviews = travelProposal.travelReviews,
                            onGoToUserProfile = onGoToUserProfile,
                            onReviewClick = { index -> selectedReviewIndex = index }
                        )
                    }
                }
            }

        }
    )

    // Show review popup
    selectedReviewIndex?.let { index ->
        ReviewPopup(
            travelReview = travelProposal.travelReviews[index],
            onGoToUserProfile = onGoToUserProfile,
            onDismiss = { selectedReviewIndex = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowTopBar(
    travelProposal: TravelProposal,
    onGoToDuplicateProposal: () -> Unit,
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory),
    createOrEditTravelProposalVm: CreateOrEditTravelProposalViewModel = viewModel(factory = Factory),
    favouritesProposalsListViewModel: FavouritesProposalsListViewModel = viewModel(factory = Factory),
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory)
) {
    val scope = rememberCoroutineScope()
    val isFavorite = favouritesProposalsListViewModel.favouritesProposals.collectAsState().value.any { it.id == travelProposal.id }
    val currentFirebaseUser = userProfileViewModel.currentFirebaseUser.collectAsState()
    val currentDbUser = userProfileViewModel.currentLoggedUser.collectAsState()

    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.trip_proposal),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 0.dp)
            )
        },
        actions = {
            if(currentFirebaseUser.value != null && currentDbUser.value.firstName.isNotBlank()) {
                IconButton(
                    onClick = {
                        createOrEditTravelProposalVm.updateEditProposal(travelProposal)
                        onGoToDuplicateProposal()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Duplicate",
                    )
                }

                IconButton(
                    onClick = {
                        scope.launch {
                            travelProposalViewModel.toggleFavourite(travelProposal)
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = Color.Red,
                    )
                }
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun ShowProposalTitle(title: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ShowOwnerInfo(owner: User, onGoToUserProfile: () -> Unit, userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory)) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable {
                userProfileViewModel.updateSelectedUser(owner)
                onGoToUserProfile()
                       },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.clickable {
                userProfileViewModel.updateSelectedUser(owner)
                onGoToUserProfile()
            }
        ) {
            ShowProfileImage(owner, onGoToUserProfile)
        }
        Column(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .clickable {
                    userProfileViewModel.updateSelectedUser(owner)
                    onGoToUserProfile()
                }
        ) {
            Text(
                text = owner.firstName + " " + owner.lastName
            )
            ShowRatingProposalScreen(owner.rating)
        }
    }
}

@Composable
fun ShowPhotosCarousel(
    photos: List<ByteArray>,
) {
    var selectedPhoto by remember { mutableStateOf<ByteArray?>(null) }

    if (photos.isNotEmpty()) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            items(photos) { photo ->
                ShowPhotoWithZoom(photo = photo, onPhotoClick = { selectedPhoto = photo })
            }
        }
    }

    // Show full-screen image viewer when a photo is selected
    selectedPhoto?.let { photo ->
        ImageViewerDialog(
                photo = photo,
                onDismiss = { selectedPhoto = null }
            )

    }
}

@Composable
private fun ShowPhotoWithZoom(photo: ByteArray, onPhotoClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(width = 300.dp, height = 180.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onPhotoClick)
    ) {
        // if (imageBytes != null)
        val imageBytes = photo
        if (imageBytes != null) {             // we decode bytes into Bitmap, then in ImageBitmap
            val bmp = remember(imageBytes) {
                BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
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

@Composable
fun ShowDescription(description:String) {
    Column(Modifier.fillMaxWidth()) {
        Text(text = stringResource(R.string.description) + ": ",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold)
        Text(text = description, fontSize = 16.sp)
    }
}

@Composable
fun ShowTags(tags: List<String>) {
    if (tags.isEmpty()) return
    Column(modifier = Modifier.fillMaxWidth()) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tags) { chip ->
                FilterChip(
                    onClick = {},
                    label = {
                        Text(stringResource(chip.toInt()))
                    },
                    selected = false,
                    enabled = false,
                    colors = FilterChipDefaults.filterChipColors(
                        disabledContainerColor = Color.White,
                        disabledLabelColor = Color.Black
                    )
                )
            }
        }
    }
}

@Composable
fun ShowDate(date: DateRange) {
    val startDate = Date(date.startDate ?: 0L)
    val endDate   = Date(date.endDate   ?: 0L)
    val formattedStartDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(startDate)
    val formattedEndDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(endDate)

    Row(Modifier.fillMaxWidth()) {
        Text(text = stringResource(R.string.date) + ": ",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold)
        Text(text = "$formattedStartDate - $formattedEndDate", fontSize = 16.sp)
    }
}

@Composable
fun ShowItinerary(itinerary: List<ItineraryItem>) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.itinerary) +":",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
    itinerary.forEachIndexed { index, stopData ->
        val (location, description, isGroupActivity) = stopData
        ItineraryStop(
            location = location,
            description = description,
            isGroupActivity = isGroupActivity,
            dayNumber = "${index + 1}" // label of day
        )
    }
}

@Composable
fun ShowPrice(initialPrice: Int, finalPrice : Int) {
    Row(Modifier.fillMaxWidth()) {
        Text(text = stringResource(R.string.price) + ": ",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold)
        Text(text = "$initialPrice-$finalPrice€", fontSize = 16.sp)
    }
}

@Composable
fun ShowProfileImage(
    user: User,
    onGoToUserProfile: () -> Unit,
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory))
{

    // if (imageBytes != null)
    val imageBytes = user.profileImageBytes
    if (imageBytes != null) {             // we decode bytes into Bitmap, then in ImageBitmap
        val bmp = remember(imageBytes) {
            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        }
        val imageBitmap = remember(bmp) {
            bmp?.asImageBitmap()
        }
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(4.dp)
                    .size(50.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    )
                    .clickable {
                        if (travelProposalViewModel.isRegisteredUser(user) && userProfileViewModel.currentFirebaseUser.value != null && userProfileViewModel.currentLoggedUser.value.firstName.isNotBlank()) {
                            userProfileViewModel.updateSelectedUser(user)
                            onGoToUserProfile()
                        }
                    }
            )
        }
    } else {
        Box(
            modifier = Modifier
                .padding(4.dp)
                .size(50.dp)
                .clip(CircleShape)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = CircleShape
                )
                .clickable {
                    if (travelProposalViewModel.isRegisteredUser(user) && userProfileViewModel.currentFirebaseUser.value != null && userProfileViewModel.currentLoggedUser.value.firstName.isNotBlank()) {
                        userProfileViewModel.updateSelectedUser(user)
                        onGoToUserProfile()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = user.monogram,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 32.sp
                )
            )
        }
    }
}

@Composable
fun ShowRatingProposalScreen(value: Double) {
    var isHalf=false
    val roundedRating = value.roundToInt()
    if (roundedRating - value == 0.5) isHalf = true

    val rating = value.toInt()

    Row {
        if(isHalf){ //if the rating is exactly .5 we show the half star
            repeat(rating) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Star",
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.StarHalf,
                contentDescription = "Half star",
            )
            repeat(5 - roundedRating) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Star",
                    tint = Color.Gray
                )
            }
        }
        else { //else the rating is rounded to the closest integer
            repeat(roundedRating) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Star",
                )
            }
            repeat(5 - roundedRating) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Star",
                    tint = Color.Gray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowParticipants(
    travelProposal: TravelProposal,
    currentLoggedUser: User,
    onGoToUserProfile: () -> Unit,
    onGoToWriteReviewPeopleScreen: () -> Unit,
    writeReviewPeopleViewModel: WriteReviewPeopleViewModel = viewModel(factory = Factory),
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory),
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    notificationsViewModel: NotificationsViewModel = viewModel(factory = Factory),
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    //var applyGroups by remember { mutableStateOf(travelProposal.pendingParticipants) }

    Row {
        Text(
            text = stringResource(R.string.participants) +": ",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "(${travelProposal.maxParticipantsNumber - travelProposal.approvedParticipants.size} " + stringResource(R.string.available_slots) + " ${travelProposal.maxParticipantsNumber})",
            fontSize = 16.sp
        )
    }

    //approved participants
    Row(Modifier.fillMaxWidth()) {
        travelProposal.approvedParticipants.take(3).forEach { participant ->
            ShowProfileImage(participant, onGoToUserProfile)
        }
        Box(
            modifier = Modifier
                .padding(4.dp)
                .size(50.dp)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {
                    showBottomSheet = true
                },
                colors = if (travelProposal.pendingParticipants.isNotEmpty() && userProfileViewModel.isProposalYours(travelProposal.owner)) {
                    ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFDE21),
                        contentColor = Color.Black
                    )
                } else {
                    ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    )
                },
                contentPadding = PaddingValues(0.dp)
            ) {
                if (travelProposal.approvedParticipants.size > 3) {
                    Text(
                        text = "+${travelProposal.approvedParticipants.size - 3}",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = Color.Black,
                            fontSize = 24.sp
                        ),
                    )
                } else if (travelProposal.approvedParticipants.isNotEmpty()) {
                    Text(text = "...")
                } else if (travelProposal.pendingParticipants.isNotEmpty()) {
                    Text(text = "...")
                }
            }
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showBottomSheet = false
            },
            sheetState = sheetState,
        ) {
            // If the viewer is not the owner
            if (!userProfileViewModel.isProposalYours(travelProposal.owner)) {
                LazyColumn {
                    items(travelProposal.approvedParticipants) { participant ->
                        Row(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                                ShowProfileImage(participant, onGoToUserProfile)
                            }
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = participant.firstName + " " + participant.lastName,
                                    modifier = Modifier.clickable {
                                        if (travelProposalViewModel.isRegisteredUser(participant)
                                            && userProfileViewModel.currentFirebaseUser.value != null
                                            && userProfileViewModel.currentLoggedUser.value.firstName.isNotBlank()
                                        ) {
                                            userProfileViewModel.updateSelectedUser(participant)
                                            onGoToUserProfile()
                                        }
                                    }
                                )
                                ShowRatingProposalScreen(participant.rating)
                                Text(text = participant.gender + ", "+participant.age.toString())

                            }

                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                if (travelProposalViewModel.isPastProposal(travelProposal.date)
                                    && currentLoggedUser.id != participant.id
                                    && !writeReviewPeopleViewModel.hasWrittenReview(
                                        currentLoggedUser,
                                        participant
                                    )
                                    && travelProposal.approvedParticipants.any { it.id == currentLoggedUser.id }
                                ) {
                                    Button(
                                        onClick = {
                                            writeReviewPeopleViewModel.selectedUser(participant)
                                            onGoToWriteReviewPeopleScreen()
                                        },
                                        modifier = Modifier
                                            .wrapContentWidth()
                                            .padding(vertical = 8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = Color.Black,
                                        ),
                                        border = BorderStroke(1.dp, Color.Black),
                                        contentPadding = PaddingValues(horizontal = 12.dp)
                                    ) {
                                        Text("Add review", fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
            // If the viewer is the owner
            else {
                LazyColumn {  // approved participants
                    items(travelProposal.approvedParticipants) { participant ->
                        Row(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                                ShowProfileImage(
                                    participant,
                                    onGoToUserProfile
                                )
                            }
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = participant.firstName + " " + participant.lastName,
                                    modifier = Modifier.clickable {
                                        if (travelProposalViewModel.isRegisteredUser(participant)
                                            && userProfileViewModel.currentFirebaseUser.value != null
                                            && userProfileViewModel.currentLoggedUser.value.firstName.isNotBlank()
                                        ) {
                                            userProfileViewModel.updateSelectedUser(participant)
                                            onGoToUserProfile()
                                        }
                                    }
                                )
                                ShowRatingProposalScreen(participant.rating)
                                Text(text = participant.gender + ", "+participant.age.toString())

                            }
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                if (travelProposalViewModel.isPastProposal(travelProposal.date)
                                    && currentLoggedUser.id != participant.id
                                    && !writeReviewPeopleViewModel.hasWrittenReview(
                                        currentLoggedUser,
                                        participant
                                    )
                                ) {
                                    Button(
                                        onClick = {
                                            writeReviewPeopleViewModel.selectedUser(participant)
                                            onGoToWriteReviewPeopleScreen()
                                        },
                                        modifier = Modifier
                                            .wrapContentWidth()
                                            .padding(vertical = 8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = Color.Black,
                                        ),
                                        border = BorderStroke(1.dp, Color.Black),
                                        contentPadding = PaddingValues(horizontal = 12.dp)
                                    ) {
                                        Text("Add review", fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }

                    // pending participants
                    if (travelProposal.approvedParticipants.size != travelProposal.maxParticipantsNumber
                        || !travelProposalViewModel.isPastProposal(travelProposal.date)
                    ) {
                        if (travelProposal.pendingParticipants.isNotEmpty()) {
                            items(travelProposal.pendingParticipants) { applicationParticipants ->
                                Card(
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    elevation = CardDefaults.cardElevation(4.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color(0xFFF0F0F0)
                                    )
                                ) {
                                    if (applicationParticipants.size > 1) {
                                        Text(
                                            "Group application: ",
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                    applicationParticipants.forEach { participant ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                                                ShowProfileImage(participant, onGoToUserProfile)
                                            }
                                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                                Text(
                                                    text = participant.firstName + " " + participant.lastName,
                                                    modifier = Modifier.clickable {
                                                        if (travelProposalViewModel.isRegisteredUser(participant)
                                                            && userProfileViewModel.currentFirebaseUser.value != null
                                                            && userProfileViewModel.currentLoggedUser.value.firstName.isNotBlank()
                                                        ) {
                                                            userProfileViewModel.updateSelectedUser(participant)
                                                            onGoToUserProfile()
                                                        }
                                                    }
                                                )
                                                ShowRatingProposalScreen(participant.rating)
                                                Text(text = participant.gender + ", "+participant.age.toString())

                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.weight(1f))

                                    if (travelProposal.maxParticipantsNumber - travelProposal.approvedParticipants.size < applicationParticipants.size) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Spacer(modifier = Modifier.weight(1f))
                                            IconButton(
                                                onClick = {
                                                    travelProposalViewModel.addRejectedParticipants(
                                                        travelProposal.id,
                                                        applicationParticipants
                                                    )
                                                    notificationsViewModel.addNotification("application_status_update", travelProposal.id, applicationParticipants[0])
                                                    showBottomSheet = false
                                                },
                                                modifier = Modifier.size(32.dp),
                                                colors = IconButtonDefaults.iconButtonColors(
                                                    containerColor = Color.Red,
                                                    contentColor = Color.White
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = "Close"
                                                )
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Spacer(modifier = Modifier.weight(1f))
                                            IconButton(
                                                onClick = {
                                                    travelProposalViewModel.addApprovedParticipants(travelProposal.id, applicationParticipants)
                                                    notificationsViewModel.addNotification("application_status_update", travelProposal.id, applicationParticipants[0])
                                                    showBottomSheet = false
                                                },
                                                modifier = Modifier.size(32.dp),
                                                colors = IconButtonDefaults.iconButtonColors(
                                                    containerColor = Color.Green,
                                                    contentColor = Color.White
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = "Check"
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            IconButton(
                                                onClick = {
                                                    travelProposalViewModel.addRejectedParticipants(
                                                        travelProposal.id,
                                                        applicationParticipants
                                                    )
                                                    notificationsViewModel.addNotification("application_status_update", travelProposal.id, applicationParticipants[0])
                                                    showBottomSheet = false
                                                },
                                                modifier = Modifier.size(32.dp),
                                                colors = IconButtonDefaults.iconButtonColors(
                                                    containerColor = Color.Red,
                                                    contentColor = Color.White
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = "Close"
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // rejected participants
                        if (!travelProposalViewModel.isPastProposal(travelProposal.date)) {
                            items(travelProposal.rejectedParticipants) { participant ->
                                Row(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                                        ShowProfileImage(participant, onGoToUserProfile)
                                    }
                                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                        Text(
                                            text = participant.firstName + " " + participant.lastName,
                                            modifier = Modifier.clickable {
                                                if (travelProposalViewModel.isRegisteredUser(participant)
                                                    && userProfileViewModel.currentFirebaseUser.value != null
                                                    && userProfileViewModel.currentLoggedUser.value.firstName.isNotBlank()
                                                ) {
                                                    userProfileViewModel.updateSelectedUser(participant)
                                                    onGoToUserProfile()
                                                }
                                            }
                                        )
                                        ShowRatingProposalScreen(participant.rating)
                                        Text(text = participant.gender + ", "+participant.age.toString())
                                    }
                                    Column(
                                        modifier = Modifier.padding(
                                            horizontal = 32.dp,
                                            vertical = 24.dp
                                        )
                                    ) {
                                        Text(
                                            text = "Rejected",
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}


    @Composable
    fun ShowParticipateButton(
        travelProposal: TravelProposal,
        currentLoggedUser: User,
        onGoToApplyForm: () -> Unit,
        vm: TravelProposalViewModel = viewModel(factory = Factory),
        userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory)
    ) {
        var showButton by remember { mutableStateOf(true) }
        val currentFirebaseUser = userProfileViewModel.currentFirebaseUser.collectAsState()
        val currentDbUser = userProfileViewModel.currentLoggedUser.collectAsState()

        // Show button only if: User is logged, User is not the owner, User is not already a pending participant, User is not already an approved participant, User is not already a rejected participant, the trip is not full
        if (currentFirebaseUser.value != null && currentDbUser.value.firstName.isNotBlank() && showButton && !userProfileViewModel.isProposalYours(travelProposal.owner) &&
            !travelProposal.pendingParticipants.any { group ->
                group.any { it.id == currentLoggedUser.id }
            } &&
            !travelProposal.approvedParticipants.any { it.id == currentLoggedUser.id } &&
            !travelProposal.rejectedParticipants.any { it.id == currentLoggedUser.id } &&
            travelProposal.approvedParticipants.size != travelProposal.maxParticipantsNumber &&
            !vm.isPastProposal(travelProposal.date)
        ) {
            Button(
                onClick = {
                    onGoToApplyForm()
                    showButton = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50),
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text(stringResource(R.string.send_request_to_join), fontSize = 16.sp)
            }
        } else if (travelProposal.approvedParticipants.size == travelProposal.maxParticipantsNumber) {
            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = Color.Red,
                    disabledContentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text(stringResource(R.string.trip_is_full), fontSize = 16.sp)
            }
        } else if (vm.isPastProposal(travelProposal.date))
            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = Color.Red,
                    disabledContentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text(stringResource(R.string.trip_is_expired), fontSize = 16.sp)
            }

    }

    @Composable
    fun ItineraryStop(
        location: String,
        description: String,
        isGroupActivity: Boolean,
        dayNumber: String
    ) {
        val type = if (isGroupActivity) stringResource(R.string.group_only) else stringResource(R.string.free_time)

        Column(Modifier.fillMaxWidth()) {
            var isExpanded by remember { mutableStateOf(false) }

            Column {
                Button(
                    onClick = { isExpanded = !isExpanded },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.outlineVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.day) + " $dayNumber: $location",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (isExpanded) {
                            Icon(
                                imageVector = Icons.Default.ArrowDropUp,
                                contentDescription = "ArrowUp",
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "ArrowDown",
                            )
                        }
                    }
                }
                if (isExpanded) {
                    Text(description)
                    Text(type, fontSize = 12.sp, color = Color.DarkGray)
                }
            }
        }
    }

@Composable
fun ShowReviewsSection(
    travelReviews: List<TravelReview>,
    onGoToUserProfile: () -> Unit,
    onReviewClick: (Int) -> Unit,
) {
    if (travelReviews.isNotEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Reviews",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            travelReviews.forEachIndexed { index, review ->
                ReviewCard(
                    travelReview = review,
                    onGoToUserProfile = onGoToUserProfile,
                    onReviewClick = { onReviewClick(index) }
                )
            }
        }
    }
}

@Composable
fun ReviewCard(
    travelReview: TravelReview,
    onGoToUserProfile: () -> Unit,
    onReviewClick: () -> Unit,
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory)
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onReviewClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShowProfileImage(travelReview.author, onGoToUserProfile)
                    Column(
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = "${travelReview.author.firstName} ${travelReview.author.lastName}",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.clickable{
                                if(travelProposalViewModel.isRegisteredUser(travelReview.author)){
                                    userProfileViewModel.updateSelectedUser(travelReview.author)
                                    onGoToUserProfile()
                                }
                            }
                        )
                        ShowRatingProposalScreen(travelReview.author.rating)
                    }
                }
            }
            Text(
                text = travelReview.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = travelReview.body,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
            if (travelReview.photosBytes.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(travelReview.photosBytes) { photo ->
                        // if (imageBytes != null)
                        val imageBytes = photo
                        if (imageBytes != null) {             // we decode bytes into Bitmap, then in ImageBitmap
                            val bmp = remember(imageBytes) {
                                BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                            }
                            val imageBitmap = remember(bmp) {
                                bmp?.asImageBitmap()
                            }
                            if (imageBitmap != null) {
                                Image(
                                    bitmap = imageBitmap,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewPopup(
    travelReview: TravelReview,
    onGoToUserProfile: () -> Unit,
    onDismiss: () -> Unit,
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory)
) {
    var selectedPhoto by remember { mutableStateOf<ByteArray?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.8f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShowProfileImage(travelReview.author, onGoToUserProfile)
                        Column(
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(
                                text = "${travelReview.author.firstName} ${travelReview.author.lastName}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.clickable{
                                    if(travelProposalViewModel.isRegisteredUser(travelReview.author)){
                                        userProfileViewModel.updateSelectedUser(travelReview.author)
                                        onGoToUserProfile()
                                    }
                                }
                            )
                            ShowRatingProposalScreen(travelReview.author.rating)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
                Text(
                    text = travelReview.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Specific ratings section
                Column(
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.itinerary), style = MaterialTheme.typography.bodyLarge)
                        ShowRatingProposalScreen(travelReview.itineraryRating)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.price), style = MaterialTheme.typography.bodyLarge)
                        ShowRatingProposalScreen(travelReview.priceRating)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Location", style = MaterialTheme.typography.bodyLarge)
                        ShowRatingProposalScreen(travelReview.locationRating)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Food", style = MaterialTheme.typography.bodyLarge)
                        ShowRatingProposalScreen(travelReview.foodRating)
                    }
                }

                Text(
                    text = travelReview.body,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                if (travelReview.photosBytes.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(travelReview.photosBytes) { photo ->
                            // if (imageBytes != null)
                            val imageBytes = photo
                            if (imageBytes != null) {             // we decode bytes into Bitmap, then in ImageBitmap
                                val bmp = remember(imageBytes) {
                                    BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                                }
                                val imageBitmap = remember(bmp) {
                                    bmp?.asImageBitmap()
                                }
                                if (imageBitmap != null) {
                                    Image(
                                        bitmap = imageBitmap,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(120.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { selectedPhoto = photo },
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Show full-screen image viewer when a photo is selected
    selectedPhoto?.let { photo ->
        ImageViewerDialog(
                photo = photo,
                onDismiss = { selectedPhoto = null }
            )

    }
}

@Composable
private fun ImageViewerDialog(
    photo: ByteArray,
    onDismiss: () -> Unit
) {
    // State variables for gesture handling
    var scale by remember { mutableFloatStateOf(1f) }        // Current zoom level (1.0 = 100%)
    var offset by remember { mutableStateOf(Offset.Zero) }  // Current pan position
    var lastOffset by remember { mutableStateOf(Offset.Zero) }  // Previous pan position for gesture continuity
    var lastScale by remember { mutableFloatStateOf(1f) }    // Previous zoom level for gesture continuity

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                // Gesture detection for pinch-to-zoom and pan
                .pointerInput(Unit) {   // from docs: "pointerInput block will never restart since it specifies a key of 'Unit', which never changes"
                    detectTransformGestures { _, pan, zoom, _ ->  // basically this api does everything lol
                        // Calculate new scale with zoom constraints (0.5x to 3x)
                        val newScale = (lastScale * zoom).coerceIn(0.5f, 3f)
                        scale = newScale
                        lastScale = newScale

                        // Update pan position with gesture delta
                        val newOffset = lastOffset + pan
                        offset = newOffset
                        lastOffset = newOffset
                    }
                }
                // you can even double tap gesture to reset zoom and pan
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            scale = 1f
                            lastScale = 1f
                            offset = Offset.Zero
                            lastOffset = Offset.Zero
                        }
                    )
                }
        ) {
            // if (imageBytes != null)
            val imageBytes = photo
            if (imageBytes != null) {             // we decode bytes into Bitmap, then in ImageBitmap
                val bmp = remember(imageBytes) {
                    BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                }
                val imageBitmap = remember(bmp) {
                    bmp?.asImageBitmap()
                }
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "Zoomable image",
                        modifier = Modifier
                            .fillMaxSize()
                            // Apply transform matrix for zoom and pan
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            ),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }
        }
    }
}