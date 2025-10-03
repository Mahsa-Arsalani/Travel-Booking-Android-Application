package com.example.travelbuddies.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelbuddies.Factory
import com.example.travelbuddies.R
import com.example.travelbuddies.model.entities.TravelReview
import com.example.travelbuddies.viewmodels.NotificationsViewModel
import com.example.travelbuddies.viewmodels.TravelProposalViewModel
import com.example.travelbuddies.viewmodels.TravelReviewViewModel
import com.example.travelbuddies.viewmodels.UserProfileViewModel
import com.example.travelbuddies.viewmodels.WriteReviewTravelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriteReviewTravelScreen(
    onGoToTravelProposal: () -> Unit,
    writeReviewTravelViewModel: WriteReviewTravelViewModel = viewModel(factory = Factory),
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
    travelReviewViewModel: TravelReviewViewModel = viewModel(factory = Factory),
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory),
    notificationsViewModel: NotificationsViewModel = viewModel(factory = Factory),
){
    val context = LocalContext.current
    val reviewForm = writeReviewTravelViewModel.reviewForm
    val validationErrors = writeReviewTravelViewModel.validationErrors
    var itineraryRating by remember { mutableDoubleStateOf(0.0) }
    var priceRating by remember { mutableDoubleStateOf(0.0) }
    var locationRating by remember { mutableDoubleStateOf(0.0) }
    var foodRating by remember { mutableDoubleStateOf(0.0) }
    val currentLoggedUser = userProfileViewModel.currentLoggedUser.collectAsState()
    val travelProposal = travelProposalViewModel.shownProposal.collectAsState()


    val multipleGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        // Ogni volta che l’utente seleziona X immagini, le passiamo al ViewModel
        uris.forEach { uri ->
            writeReviewTravelViewModel.addPhotoFromUri(context, uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.review_your_travel) , fontWeight = FontWeight.Bold) },
            )
        },
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ){
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(onClick = { multipleGalleryLauncher.launch("image/*") }) {
                        Text(stringResource(R.string.select_from_gallery))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (reviewForm.photosBytes.isNotEmpty() ) {
                        ShowEditablePhotosCarousel(
                            photosBytes = reviewForm.photosBytes,
                            vm = writeReviewTravelViewModel
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                OutlinedTextField(
                    value = reviewForm.title,
                    onValueChange = { input ->
                        writeReviewTravelViewModel.addTitle(input)
                    },
                    label = { Text(stringResource(R.string.title)) },
                    isError = validationErrors.title.isNotEmpty() ,
                    singleLine = true,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )
                if (validationErrors.title.isNotEmpty()) {
                    Text(
                        stringResource(validationErrors.title.toInt()),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.itinerary), style = MaterialTheme.typography.bodyLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SelectTravelRating(itineraryRating, onRatingChange = { newRating ->
                                itineraryRating = newRating
                                writeReviewTravelViewModel.addItineraryRating(itineraryRating)
                            })
                        }
                    }
                    Row {
                        if(writeReviewTravelViewModel.validationErrors.itineraryRating == -1.0) {
                            Text(
                                stringResource(R.string.rating_error),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        Text(stringResource(R.string.price), style = MaterialTheme.typography.bodyLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SelectTravelRating(priceRating, onRatingChange = { newRating ->
                                priceRating = newRating
                                writeReviewTravelViewModel.addPriceRating(priceRating)
                            })
                        }
                    }
                    Row {
                        if(writeReviewTravelViewModel.validationErrors.priceRating == -1.0) {
                            Text(
                                stringResource(R.string.rating_error),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        Text(stringResource(R.string.location), style = MaterialTheme.typography.bodyLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SelectTravelRating(locationRating, onRatingChange = { newRating ->
                                locationRating = newRating
                                writeReviewTravelViewModel.addLocationRating(locationRating)
                            })
                        }
                    }
                    Row {
                        if(writeReviewTravelViewModel.validationErrors.locationRating == -1.0) {
                            Text(
                                stringResource(R.string.rating_error),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        Text(stringResource(R.string.food), style = MaterialTheme.typography.bodyLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SelectTravelRating(foodRating, onRatingChange = { newRating ->
                                foodRating = newRating
                                writeReviewTravelViewModel.addFoodRating(foodRating)
                            })
                        }
                    }
                    Row {
                        if(writeReviewTravelViewModel.validationErrors.foodRating == -1.0) {
                            Text(
                                stringResource(R.string.rating_error),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                }


                OutlinedTextField(
                    value = reviewForm.body,
                    onValueChange = { input ->
                        writeReviewTravelViewModel.addBody(input)
                    },
                    label = { Text(stringResource(R.string.description)) },
                    isError = validationErrors.body.isNotEmpty() ,
                    singleLine = true,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )
                if (validationErrors.body.isNotEmpty()) {
                    Text(
                        stringResource(validationErrors.body.toInt()),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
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
                            writeReviewTravelViewModel.reviewForm = TravelReview()
                            writeReviewTravelViewModel.validationErrors = TravelReview()
                            onGoToTravelProposal()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        border = BorderStroke(1.dp, Color.Black)
                    ) {
                        Text(stringResource(R.string.cancel))
                    }

                    Button(
                        onClick = {
                            if (writeReviewTravelViewModel.validateFields()) {
                                travelReviewViewModel.addReview(writeReviewTravelViewModel.createReview(currentLoggedUser.value), writeReviewTravelViewModel.selectedTravelProposal)
                                if(currentLoggedUser.value.id!=travelProposal.value.owner.id)
                                    notificationsViewModel.addNotification("new_trip_review", travelProposal.value.id, travelProposal.value.owner)
                                onGoToTravelProposal()
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.review_created),
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.invalid_fields),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(
                                0xFF4CAF50
                            )
                        )
                    ) {
                        Text(stringResource(R.string.post_review))
                    }
                }
            }
        }
    )
}

@Composable
fun SelectTravelRating(
    rating: Double,
    onRatingChange: (Double) -> Unit,
) {
    val starCount = 5
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ){
        for (i in 1..starCount) {
            Icon(
                imageVector = if (i <= rating.toInt()) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = "Star $i",
                tint = Color(0xFFFFD700),
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onRatingChange(i.toDouble()) }
            )
        }
    }
}


