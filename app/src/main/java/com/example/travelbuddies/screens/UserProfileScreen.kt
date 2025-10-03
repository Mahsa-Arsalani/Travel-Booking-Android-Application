package com.example.travelbuddies.screens

import android.Manifest
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.foundation.Image
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelbuddies.Factory
import com.example.travelbuddies.R
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.entities.User
import com.example.travelbuddies.viewmodels.BuddyReviewsViewModel
import com.example.travelbuddies.viewmodels.CreateOrEditTravelProposalViewModel
import com.example.travelbuddies.viewmodels.NotificationsViewModel
import com.example.travelbuddies.viewmodels.SearchViewModel
import com.example.travelbuddies.viewmodels.TravelProposalViewModel
import com.example.travelbuddies.viewmodels.UserProfileViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun UserProfileScreen(
    onGoToSettings: () -> Unit,
    onGoToPersonalReview: () -> Unit,
    onGoToEditProfile: () -> Unit,
    onGotoCreateProposal: () -> Unit,
    onGoToProposal: () -> Unit,
    onGoToEditProposal: () -> Unit,
    onSignInClick: () -> Unit,
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory)
    ) {

    val showCamera = userProfileViewModel.showCamera
    val context = LocalContext.current

    if (showCamera) {
        CameraPreviewScreen(
            onImageCaptured = { uri: Uri ->
                userProfileViewModel.updateProfileImageFromUri(context, uri)
                userProfileViewModel.updateShowCamera(false)
            },
            onClose = {
                userProfileViewModel.updateShowCamera(false)
            }
        )
        return
    }

    val shownProfile = userProfileViewModel.shownUserProfile.collectAsState()
    val currentLoggedUser = userProfileViewModel.currentLoggedUser.collectAsState()
    val isCurrentUser = shownProfile.value.id == currentLoggedUser.value.id
    val currentFirebaseUser = userProfileViewModel.currentFirebaseUser.collectAsState()

    BackHandler(enabled = userProfileViewModel.isEditing) {
        userProfileViewModel.toggleEditing()
    }

    Scaffold(
        floatingActionButton = {
            if(isCurrentUser && !userProfileViewModel.isEditing && currentFirebaseUser.value != null && shownProfile.value.firstName.isNotBlank()) {
                AddProposalFAB(onGotoCreateProposal)
            }
        },
        topBar = {
            if (!userProfileViewModel.isEditing) {
                ShowTopBar(
                    title = stringResource(R.string.profile),
                    actions = {
                        if (isCurrentUser && currentFirebaseUser.value != null && shownProfile.value.firstName.isNotBlank()) {
                            IconButton(onClick = onGoToEditProfile) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = stringResource(R.string.edit_profile),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }

                            IconButton(onClick = onGoToSettings) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        if (currentFirebaseUser.value == null || shownProfile.value.firstName.isBlank()) {
            LoginMenu(onSignInClick = { onSignInClick() })
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if(isCurrentUser) {
                    if (userProfileViewModel.isEditing) {
                        EditableProfilePane(currentLoggedUser.value)
                    } else {
                        ShowInfo(
                            onGoToPersonalReview = onGoToPersonalReview,
                            onProposalClick = onGoToProposal,
                            onEditProposal = onGoToEditProposal
                        )
                    }
                }
                else {
                    ShowInfo(
                        onGoToPersonalReview = onGoToPersonalReview,
                        onProposalClick = onGoToProposal,
                        onEditProposal = onGoToEditProposal
                    )
                }
            }
        }
    }
}

@Composable
fun LoginMenu(onSignInClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.sign_in))
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onSignInClick) {
            Text(stringResource(R.string.sign_in_google))
        }
    }
}

@Composable
fun EditableProfilePane(currentLoggedUser: User, userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory)) {
    val errorProfile = userProfileViewModel.validationErrors
    val editProfile = userProfileViewModel.editProfile
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    var showImageDialog by remember { mutableStateOf(false) }

    // launcher for camera permission, we use it below if user clicks on camera button to change profile pic
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()  // android api to request camera permission
    ) { isGranted ->
        if (isGranted) {
            userProfileViewModel.updateShowCamera(true)    // if permission is granted, we show camera (MainActivity let it handle to CameraHandler.kt)
        }else {
            Toast.makeText(context, context.getString(R.string.camera_permission_denied) , Toast.LENGTH_SHORT).show()
        }
    }

    // launcher for gallery selection, we use it below if user clicks on gallery button to change profile pic
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        try {
            if (uri != null) {
                userProfileViewModel.updateProfileImageFromUri(context, uri)
            }
        } catch (e: java.lang.NullPointerException) {
            // Semplicemente ignoriamo il risultato “corrotto” (Bundle null)
            e.printStackTrace()
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {

        Text(
            text = stringResource(R.string.edit_profile),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        // profile image section
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RectangleShape)
        ) {
            ProfileImage(
                imageBytes = userProfileViewModel.editProfile.profileImageBytes,
                monogram = currentLoggedUser.monogram
            )
        }

        TextButton(onClick = { showImageDialog = true }) {
            Text(stringResource(R.string.change_profile_image))
        }

        if (showImageDialog) {
            ShowImageSelectionDialog(
                onCameraClick = {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onGalleryClick = {
                    galleryLauncher.launch("image/*")
                },
                onDismiss = { showImageDialog = false }
            )
        }

        // form fields
        OutlinedTextField(
            value = editProfile.firstName,
            onValueChange = userProfileViewModel::updateFirstName,
            label = { Text(stringResource(R.string.first_name)) },
            isError = errorProfile.firstName.isNotEmpty(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = Modifier.width(200.dp)
        )
        if (errorProfile.firstName.isNotEmpty()) {
            Text(
                stringResource(errorProfile.firstName.toInt()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.width(200.dp)
            )
        }

        OutlinedTextField(
            value = editProfile.lastName,
            onValueChange = userProfileViewModel::updateLastName,
            label = { Text(stringResource(R.string.last_name)) },
            isError = errorProfile.lastName.isNotEmpty(),
            modifier = Modifier.width(200.dp)
        )
        if (errorProfile.lastName.isNotEmpty()) {
            Text(stringResource(errorProfile.lastName.toInt()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.width(200.dp)
            )
        }

        OutlinedTextField(
            value = editProfile.age.toString(),
            onValueChange = { input ->
                if (input.length < 3 && input.isDigitsOnly()) {
                    userProfileViewModel.updateAge(input.toIntOrNull())
                }
            },
            label = { Text(stringResource(R.string.age)) },
            isError = errorProfile.age == -1,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.width(80.dp)
        )
        if (errorProfile.age == -1) {
            Text(
                stringResource(R.string.invalid_age),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.width(150.dp)
            )
        }

        OutlinedTextField(
            value = editProfile.nickname,
            onValueChange = userProfileViewModel::updateNickname,
            label = { Text(stringResource(R.string.nickname)) },
            isError = errorProfile.nickname.isNotEmpty(),
            modifier = Modifier.width(200.dp)
        )
        if (errorProfile.nickname.isNotEmpty()) {
            Text(stringResource(errorProfile.nickname.toInt()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.width(200.dp)
            )
        }

        OutlinedTextField(
            value = editProfile.bio,
            onValueChange = userProfileViewModel::updateBio,
            label = { Text("Bio") },
            isError = errorProfile.bio.isNotEmpty(),
            modifier = Modifier.width(300.dp)
        )
        if (errorProfile.bio.isNotEmpty()) {
            Text(stringResource(errorProfile.bio.toInt()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.width(300.dp)
            )
        }

        OutlinedTextField(
            value = editProfile.instagramLink,
            onValueChange = userProfileViewModel::updateInstagramLink,
            label = { Text(stringResource(R.string.instagram_profile_link)) },
            isError = errorProfile.instagramLink.isNotEmpty(),
            modifier = Modifier.width(300.dp)
        )
        if (errorProfile.instagramLink.isNotEmpty()) {
            Text(stringResource(errorProfile.instagramLink.toInt()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.width(300.dp)
            )
        }

        OutlinedTextField(
            value = editProfile.telegramLink,
            onValueChange = userProfileViewModel::updateTelegramLink,
            label = { Text(stringResource(R.string.telegram_profile_link)) },
            isError = errorProfile.telegramLink.isNotEmpty(),
            modifier = Modifier.width(300.dp)
        )
        if (errorProfile.telegramLink.isNotEmpty()) {
            Text(stringResource(errorProfile.telegramLink.toInt()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.width(300.dp)
            )
        }

        FilterChips(userProfileViewModel)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(
                16.dp,
                alignment = Alignment.CenterHorizontally
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    userProfileViewModel.toggleEditing()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                border = BorderStroke(1.dp, Color.Black)
            ) {
                Text(stringResource(R.string.cancel_edit))
            }

            Button(
                onClick = {
                    scope.launch{
                        userProfileViewModel.updateProfile()
                    }
                }
            ) {
                Text(stringResource(R.string.confirm_edit))
            }
        }
    }
}

@Composable
fun AddProposalFAB(onGoToCreateProposal: () -> Unit) {
    FloatingActionButton(
        onClick = { onGoToCreateProposal() },
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(
            bottom = 32.dp,
            end = 16.dp
        )
    ) {
        Icon(Icons.Filled.Add, "Add new proposal")
    }
}

@Composable
fun ShowImageSelectionDialog(
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.select_profile_picture)) },
        text = {
            Column {
                Button(
                    onClick = {
                        onCameraClick()
                        onDismiss()
                    }
                ) {
                    Text("Use Camera")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        onGalleryClick()
                        onDismiss()
                    }
                ) {
                    Text(stringResource(R.string.select_from_gallery))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun FilterChips(userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory)) {
    val validationErrors = userProfileViewModel.validationErrors

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.select_travel_preferences),
            style = MaterialTheme.typography.headlineSmall,
            fontSize = 16.sp
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(userProfileViewModel.travelChips) { chip ->
                FilterChipEntry(chip, userProfileViewModel, true)
            }
        }
        if (validationErrors.travelPreferences.isNotEmpty()) {
            Text(
                stringResource(validationErrors.travelPreferences[0].toInt()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.select_desired_destinations),
            style = MaterialTheme.typography.headlineSmall,
            fontSize = 16.sp
        )
        if (validationErrors.mostDesiredDestinations.isNotEmpty()) {
            Text(
                stringResource(validationErrors.mostDesiredDestinations[0].toInt()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(userProfileViewModel.destinationChips) { chip ->
                FilterChipEntry(chip, userProfileViewModel, false)
            }
        }
    }
}

@Composable
fun FilterChipEntry(text: String, viewModel: UserProfileViewModel, isTravel: Boolean) {
    val editProfile = viewModel.editProfile
    val selectedTravelChips = editProfile.travelPreferences
    val selectedDestinationsChips = editProfile.mostDesiredDestinations
    var selected by remember { mutableStateOf(false) }

    if (selectedTravelChips.contains(text) || selectedDestinationsChips.contains(text)) {
        selected = true
    }

    FilterChip(
        onClick = {
            if (selected) {
                if (isTravel) {
                    viewModel.updateTravelPreferences(selectedTravelChips.minus(text))
                } else {
                    viewModel.updateMostDesiredDestinations(selectedDestinationsChips.minus(text))
                }
            } else {
                if (isTravel) {
                    viewModel.updateTravelPreferences(selectedTravelChips.plus(text))
                } else {
                    viewModel.updateMostDesiredDestinations(selectedDestinationsChips.plus(text))
                }
            }
            selected = !selected
        },
        label = {
            Text(stringResource(text.toInt()))
        },
        selected = selected,
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Filled.Done,
                    contentDescription = "Done icon",
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        } else {
            null
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowTopBar(
    title: String,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 0.dp)
            )
        },
        actions = actions
    )
}

@Composable
fun ShowInfo(
    userProfileViewmodel: UserProfileViewModel = viewModel(factory = Factory),
    createOrEditTravelProposalViewModel: CreateOrEditTravelProposalViewModel = viewModel(factory = Factory),
    searchViewModel: SearchViewModel = viewModel(factory = Factory),
    notificationsViewModel: NotificationsViewModel = viewModel(factory = Factory),
    onGoToPersonalReview: () -> Unit,
    onProposalClick: () -> Unit,
    onEditProposal: () -> Unit,
) {
    val userProfile = userProfileViewmodel.shownUserProfile.collectAsState()
    val configuration = LocalConfiguration.current
    val travelProposals by searchViewModel.travelProposals.collectAsState(initial=emptyList())
    val now = System.currentTimeMillis()

    // Filter proposals by the shown profile's ID
    val proposals = travelProposals
        .filter { it.owner.id == userProfile.value.id && it.date.startDate!! > now }
        .sortedBy { it.date.startDate }
        .take(10)

    val oldProposals = travelProposals
        .filter { it -> it.date.endDate!! < now && (it.owner.id == userProfile.value.id || it.approvedParticipants.any { it.id == userProfile.value.id }) }
        .sortedByDescending { it.date.endDate }
        .take(10)

    if (configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            ProfileImage(
                imageBytes = userProfile.value.profileImageBytes,
                monogram = userProfile.value.monogram
            )

            ProfileInfoBig(value = userProfile.value.firstName + " " + userProfile.value.lastName)
            ProfileInfoSmall(value = userProfile.value.nickname)
            ShowRatingProfileScreen(value = userProfile.value.rating, onGoToPersonalReview, userProfile.value)
            Text(text = userProfile.value.gender+", "+userProfile.value.age.toString())
            Spacer(modifier = Modifier.height(5.dp))
            ProfileInfoSmall(value = userProfile.value.bio)
            Spacer(modifier = Modifier.height(5.dp))
            if (userProfile.value.instagramLink.isNotBlank() || userProfile.value.telegramLink.isNotBlank())
                ShowIcons(userProfile.value.instagramLink, userProfile.value.telegramLink)
            Spacer(modifier = Modifier.height(5.dp))
            ShowTags(label = stringResource(R.string.what_i_like), value = userProfile.value.travelPreferences)
            ShowTags(
                label = stringResource(R.string.my_most_desired_destinations),
                value = userProfile.value.mostDesiredDestinations
            )
            Spacer(Modifier.height(18.dp))
            ShowProposals(
                travelProposalViewModel = viewModel(factory = Factory),
                userProfileViewModel = viewModel(factory = Factory),
                proposals = proposals,
                oldProposals = oldProposals,
                onProposalClick = { proposal ->
                    createOrEditTravelProposalViewModel.updateEditProposal(proposal)
                    onProposalClick()
                },
                onEditProposal = { proposal ->
                    createOrEditTravelProposalViewModel.updateEditProposal(proposal)
                    onEditProposal()
                },
                onDeleteProposal = { proposal ->
                    userProfileViewmodel.deleteProposal(proposal)
                    proposal.approvedParticipants.forEach { participant ->
                        if (participant.id != proposal.owner.id) {
                            notificationsViewModel.addNotification(
                                "canceled_trip",
                                proposal.id,
                                participant
                            )
                        }
                    }
                    proposal.pendingParticipants.forEach { participant ->
                        notificationsViewModel.addNotification(
                            "canceled_trip",
                            proposal.id,
                            participant[0] //only to the first user of each pending group (only the one registered to the app)
                        )
                    }
                }
            )
        }
    }
    else {
        Row(modifier = Modifier.padding(16.dp)) {
            ProfileImage(
                imageBytes = userProfile.value.profileImageBytes,
                monogram = userProfile.value.monogram
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                ProfileInfoBig(value = userProfile.value.firstName + " " + userProfile.value.lastName)
                ProfileInfoSmall(value = userProfile.value.nickname)
                ShowRatingProfileScreen(value = userProfile.value.rating, onGoToPersonalReview, userProfile.value)
                ProfileInfoSmall(value = userProfile.value.bio)
                if (userProfile.value.instagramLink.isNotBlank() || userProfile.value.telegramLink.isNotBlank())
                    ShowIcons(userProfile.value.instagramLink, userProfile.value.telegramLink)
            }
        }
        Column (modifier = Modifier.padding(16.dp)) {
            Spacer(modifier = Modifier.height(5.dp))
            ShowTags(label = stringResource(R.string.what_i_like), value = userProfile.value.travelPreferences)
            ShowTags(
                label = stringResource(R.string.my_most_desired_destinations),
                value = userProfile.value.mostDesiredDestinations
            )
            Spacer(Modifier.height(18.dp))
            ShowProposals(
                travelProposalViewModel = viewModel(factory = Factory),
                userProfileViewModel = viewModel(factory = Factory),
                proposals = proposals,
                oldProposals = oldProposals,
                onProposalClick = { proposal ->
                    createOrEditTravelProposalViewModel.updateEditProposal(proposal)
                    onProposalClick()
                },
                onEditProposal = { proposal ->
                    createOrEditTravelProposalViewModel.updateEditProposal(proposal)

                    onEditProposal()
                },
                onDeleteProposal = { proposal ->
                    userProfileViewmodel.deleteProposal(proposal)
                    proposal.approvedParticipants.forEach { participant ->
                        if (participant.id != proposal.owner.id) {
                            notificationsViewModel.addNotification(
                                "canceled_trip",
                                proposal.id,
                                participant
                            )
                        }
                    }
                    proposal.pendingParticipants.forEach { participant ->
                        notificationsViewModel.addNotification(
                            "canceled_trip",
                            proposal.id,
                            participant[0] //only to the first user of each pending group (only the one registered to the app)
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun ShowRatingProfileScreen(value: Double, onGoToPersonalReview: () -> Unit, shownProfile: User, buddyReviewScreenViewModel: BuddyReviewsViewModel = viewModel(factory = Factory)) {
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

        Button(
            onClick = {
                buddyReviewScreenViewModel.updateSelectedUser(shownProfile)
                onGoToPersonalReview() },
            modifier = Modifier
                .height(24.dp)
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFD1CAD6)),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF2F0F6),
                contentColor = Color(0xFF5F5970)
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
        ) {
            Text(
                text = stringResource(R.string.all_reviews),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun ProfileInfoBig(value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ProfileInfoSmall(value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun ProfileImage(imageBytes: ByteArray?, monogram: String) {
    Box(
        modifier = Modifier
            .size(120.dp) // fixed size for profile image
            .clip(RectangleShape)
            .background(MaterialTheme.colorScheme.primary)
    ) {
        if (imageBytes != null) {
            // we decode bytes into Bitmap, then in ImageBitmap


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
                return@Box
            }
        } else {
            //if user has not a profile pic, we show a monogram
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = monogram,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = Color.White,
                        fontSize = 32.sp
                    )
                )
            }
        }
    }
}

@Composable
fun ShowTags(label: String, value: List<String>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(value) { chip ->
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
fun ShowIcons(instagramLink: String, telegramLink: String) {
    val context = LocalContext.current
    Row {
        if (instagramLink.isNotBlank()) {
            Image(
                painter = painterResource(id = R.drawable.instagram_icon),
                contentDescription = "Instagram",
                modifier = Modifier
                    .size(22.dp)
                    .clickable {
                        val intent = Intent(Intent.ACTION_VIEW, instagramLink.toUri())
                        context.startActivity(intent)
                    }
            )
        }
        Spacer(Modifier.width(6.dp))

        if (telegramLink.isNotBlank()) {
            Image(
                painter = painterResource(id = R.drawable.telegram_icon),
                contentDescription = "Telegram",
                modifier = Modifier
                    .size(22.dp)
                    .clickable {
                        val intent = Intent(Intent.ACTION_VIEW, telegramLink.toUri())
                        context.startActivity(intent)
                    }
            )
        }
    }
}

@Composable
fun ShowProposals(
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory),
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    proposals: List<TravelProposal>,
    oldProposals: List<TravelProposal>,
    onProposalClick: (TravelProposal) -> Unit,
    onEditProposal: (TravelProposal) -> Unit,
    onDeleteProposal: (TravelProposal) -> Unit
) {
    val currentLoggedUser = userProfileViewModel.currentLoggedUser.collectAsState()

    Text(stringResource(R.string.my_current_proposals), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(16.dp))
    
    if (proposals.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Currently there are no proposals",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )
        }
    } else {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(221.dp)
        ) {
            items(proposals) { proposal ->
                var expanded by remember { mutableStateOf(false) }
                Box(
                    Modifier
                        .width(260.dp)
                        .height(160.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            travelProposalViewModel.updateShownProposal(proposal)
                            onProposalClick(proposal)
                        }
                ) {
                    if (proposal.photosBytes.isNotEmpty()) {
                        ShowPhoto(photoBytes = proposal.photosBytes.first())
                    }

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

                    if(proposal.pendingParticipants.isNotEmpty() && proposal.approvedParticipants.size < proposal.maxParticipantsNumber && proposal.owner.id == currentLoggedUser.value.id) {
                        Box(
                            modifier = Modifier
                                .padding(8.dp)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .align(Alignment.TopStart)
                        ){
                            Text(
                                text = "\uD83D\uDFE1",  // it's the yellow dot
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                        }
                    }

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

                    if (proposal.owner.id == currentLoggedUser.value.id) {
                        Box(
                            modifier = Modifier
                                .padding(8.dp)
                                .size(32.dp)
                                .align(Alignment.TopEnd)
                        ) {
                            IconButton(
                                onClick = { expanded = true },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Options", tint = Color.White)
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false}
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Edit")},
                                    onClick = {
                                        expanded = false
                                        onEditProposal(proposal)

                                    },
                                    leadingIcon = { Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit")}
                                )
                                DropdownMenuItem(
                                    text = { Text("Remove") },
                                    onClick = {
                                        expanded = false
                                        onDeleteProposal(proposal)

                                    },
                                    leadingIcon = { Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Text(stringResource(R.string.my_past_trips), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(16.dp))
    
    if (oldProposals.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.currently_no_proposals),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )
        }
    } else {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(221.dp)
        ) {
            items(oldProposals) { proposal ->
                Box(
                    Modifier
                        .width(260.dp)
                        .height(160.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            travelProposalViewModel.updateShownProposal(proposal)
                            onProposalClick(proposal)
                        }
                ) {
                    if (proposal.photosBytes.isNotEmpty()) {
                        ShowPhoto(photoBytes = proposal.photosBytes.first())
                    }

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
}
