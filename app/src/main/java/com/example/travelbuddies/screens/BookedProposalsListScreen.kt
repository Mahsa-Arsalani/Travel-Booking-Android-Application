package com.example.travelbuddies.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelbuddies.Factory
import com.example.travelbuddies.R
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.viewmodels.BookedProposalsListViewModel
import com.example.travelbuddies.viewmodels.TravelProposalViewModel
import com.example.travelbuddies.viewmodels.UserProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookedProposalsListScreen(
    bookedProposalsListViewModel: BookedProposalsListViewModel = viewModel(factory = Factory),
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    onProposalClick: () -> Unit,
    onSignInClick: () -> Unit
) {

    val keyboardController = LocalSoftwareKeyboardController.current
    var search by rememberSaveable { mutableStateOf("") }
    val bookedProposals = bookedProposalsListViewModel.bookedProposals.collectAsState(initial = emptyList())
    val currentFirebaseUser = userProfileViewModel.currentFirebaseUser.collectAsState()
    val currentDbUser = userProfileViewModel.currentLoggedUser.collectAsState()

    Scaffold(
    topBar = {
        TopAppBar(
            title = {
                Text(
                    text = stringResource(R.string.booked_proposals_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 0.dp)
                )
            },
            modifier = Modifier.padding(end = 16.dp)
        )
    }
    ) { paddingValues ->
        if (currentFirebaseUser.value == null || currentDbUser.value.firstName.isBlank()) {
            LoginMenu(onSignInClick = { onSignInClick() })
        }
        else {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        label = {Text(stringResource(R.string.search))},
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        maxLines = 1,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = { keyboardController?.hide() }
                        )
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                BookedList(bookedProposals, search, onProposalClick = onProposalClick)
            }
        }
    }
}

@Composable
fun BookedList(
    bookedProposals: State<List<TravelProposal>>,
    search: String,
    onProposalClick: () -> Unit,
    bookedProposalsListViewModel: BookedProposalsListViewModel = viewModel(factory = Factory),
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory)
) {
    val loggedUser = userProfileViewModel.currentLoggedUser.collectAsState()
    var isCancelButtonVisible by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        items(bookedProposals.value.filter {
            val tokens = search
                .trim()
                .split("\\s+".toRegex())
                .filter { it.isNotBlank() }

            tokens.all { token ->
                it.title.contains(token, ignoreCase = true)
            }
        }) {proposal ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        travelProposalViewModel.updateShownProposal(proposal)
                        onProposalClick()
                    }
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        when {
                            proposal.photosBytes.isNotEmpty() -> {
                                // if (imageBytes != null)
                                val imageBytes = proposal.photosBytes.first()
                                if (imageBytes != null) {             // we decode bytes into Bitmap, then in ImageBitmap
                                    val bmp = remember(imageBytes) {
                                        BitmapFactory.decodeByteArray(
                                            imageBytes,
                                            0,
                                            imageBytes.size
                                        )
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
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(8.dp)
                                .background(Color(0xB0E0F7FA), RoundedCornerShape(40))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            val userId = loggedUser.value.id

                            val statusText = when {
                                proposal.pendingParticipants.any { group ->
                                    group.any { it.id == userId }
                                } -> {
                                    "\uD83D\uDFE1 " + stringResource(R.string.requested_status)
                                }
                                proposal.approvedParticipants.any { it.id == userId } -> {
                                    "\uD83D\uDFE2 " + stringResource(R.string.accepted_status)
                                }

                                else -> {
                                    "\uD83D\uDD34 " + stringResource(R.string.rejected_status)
                                }
                            }

                            Text(
                                text = statusText,
                                modifier = Modifier.padding(horizontal = 4.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Text(
                            text = proposal.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = proposal.description.take(150) + "...",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        val isPending = proposal.pendingParticipants.any { group ->
                            group.any { it.id == loggedUser.value.id }
                        }

                        if (isPending && isCancelButtonVisible) {
                            Row {
                                Button(
                                    onClick = {
                                        isCancelButtonVisible = false
                                        bookedProposalsListViewModel.removePendingParticipants(proposal)
                                    },
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Red,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text("Cancel request")
                                }
                            }
                        }
                    }
                }

            }
        }
    }
}
