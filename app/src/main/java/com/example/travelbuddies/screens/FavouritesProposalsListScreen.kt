package com.example.travelbuddies.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelbuddies.Factory
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.viewmodels.FavouritesProposalsListViewModel
import com.example.travelbuddies.viewmodels.TravelProposalViewModel
import com.example.travelbuddies.viewmodels.UserProfileViewModel
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import com.example.travelbuddies.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesProposalsScreen(
    favouritesProposalsListViewModel: FavouritesProposalsListViewModel = viewModel(factory = Factory),
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory),
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    onProposalClick: () -> Unit,
    onSignInClick: () -> Unit
) {

    val keyboardController = LocalSoftwareKeyboardController.current
    val favouritesProposals = favouritesProposalsListViewModel.favouritesProposals.collectAsState()
    val currentFirebaseUser = userProfileViewModel.currentFirebaseUser.collectAsState()
    val currentDbUser = userProfileViewModel.currentLoggedUser.collectAsState()
    var search by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.my_favourites),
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
                        label = { Text(stringResource(R.string.search)) },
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
                FavouritesList(
                    favouritesProposals = favouritesProposals,
                    search = search,
                    travelProposalViewModel = travelProposalViewModel,
                    onProposalClick = onProposalClick
                )
            }
        }
    }
}

@Composable
fun FavouritesList(
    favouritesProposals: State<List<TravelProposal>>,
    search: String,
    travelProposalViewModel: TravelProposalViewModel,
    onProposalClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(favouritesProposals.value.filter {
            val tokens = search
                .trim()
                .split("\\s+".toRegex())
                .filter { it.isNotBlank() }

            tokens.all { token ->
                it.title.contains(token, ignoreCase = true)
            }
        }) { proposal ->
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
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 8.dp, top = 8.dp)
                        ) {
                            val isFavorite = favouritesProposals.value.contains(proposal)
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                                tint = Color.Red,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        scope.launch {
                                            travelProposalViewModel.toggleFavourite(proposal)
                                        }
                                    }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = proposal.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = proposal.description.take(150) + "...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
