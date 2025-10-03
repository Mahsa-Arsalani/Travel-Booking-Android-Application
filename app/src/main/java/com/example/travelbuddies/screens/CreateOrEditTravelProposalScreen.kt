package com.example.travelbuddies.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.text.isDigitsOnly
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.travelbuddies.viewmodels.CreateOrEditTravelProposalViewModel
import com.example.travelbuddies.Factory
import com.example.travelbuddies.R
import com.example.travelbuddies.model.entities.DateRange
import com.example.travelbuddies.model.entities.ItineraryItem
import com.example.travelbuddies.viewmodels.NotificationsViewModel
import com.example.travelbuddies.viewmodels.WriteReviewTravelViewModel
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateOrEditTravelProposalScreen(
    onExit: () -> Unit,
    createOrEditTravelProposalViewModel: CreateOrEditTravelProposalViewModel = viewModel(factory = Factory),
    notificationsViewModel: NotificationsViewModel = viewModel(factory = Factory)
    ) {
    val errorProposal = createOrEditTravelProposalViewModel.validationErrors
    val editProposal = createOrEditTravelProposalViewModel.editProposal
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val multipleGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        uris.forEach { uri ->
            createOrEditTravelProposalViewModel.addPhotoFromUri(context, uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (createOrEditTravelProposalViewModel.isEditing) stringResource(R.string.edit_proposal) else stringResource(R.string.create_new_proposal), fontWeight = FontWeight.Bold) },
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
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(onClick = { multipleGalleryLauncher.launch("image/*") }) {
                        Text(stringResource(R.string.select_from_gallery))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (editProposal.photosBytes.isNotEmpty()) {   // show photos in a carousel if there are any selected
                        ShowEditablePhotosCarousel(
                            photosBytes = editProposal.photosBytes,
                            createOrEditTravelProposalViewModel
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                FilterChips(createOrEditTravelProposalViewModel)

                OutlinedTextField(
                    value = editProposal.title,
                    onValueChange = createOrEditTravelProposalViewModel::updateTitle,
                    label = { Text(stringResource(R.string.trip_title)) },
                    isError = errorProposal.title.isNotEmpty(),
                    singleLine = true,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorProposal.title.isNotEmpty()) {
                    Text(
                        errorProposal.title,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = editProposal.description,
                    onValueChange = createOrEditTravelProposalViewModel::updateDescription,
                    label = { Text(stringResource(R.string.trip_description)) },
                    isError = errorProposal.description.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 5
                )
                if (errorProposal.description.isNotEmpty()) {
                    Text(
                        errorProposal.description,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                DateRange(createOrEditTravelProposalViewModel)

                Column {
                    Text(stringResource(R.string.insert_price_range), style = MaterialTheme.typography.titleMedium)

                    Row {
                        OutlinedTextField(
                            value = if(createOrEditTravelProposalViewModel.isEditing || editProposal.initialPrice.toString() != "0") editProposal.initialPrice.toString()
                                    else createOrEditTravelProposalViewModel.initialPriceInput,
                            onValueChange = { input ->
                                if (input.length < 9 && input.isDigitsOnly()) {
                                    createOrEditTravelProposalViewModel.initialPriceInputChange(input)
                                }
                            },
                            label = { Text(stringResource(R.string.initial_price)) },
                            placeholder = {
                                Text(
                                    "€",
                                    style = TextStyle(color = Color.Gray)
                                )
                            },
                            isError = errorProposal.initialPrice == -1,
                            supportingText = {
                                if (errorProposal.initialPrice == -1)
                                    Text(stringResource(R.string.invalid_initial_price))
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )

                        OutlinedTextField(
                            value = if(createOrEditTravelProposalViewModel.isEditing || editProposal.finalPrice.toString() != "0") editProposal.finalPrice.toString()
                                    else createOrEditTravelProposalViewModel.finalPriceInput,
                            onValueChange = { input ->
                                if(input.length < 9 && input.isDigitsOnly()) {
                                    createOrEditTravelProposalViewModel.finalPriceInputChange(input)
                                }
                            },
                            label = { Text(stringResource(R.string.final_price)) },
                            placeholder = {
                                Text(
                                    "€",
                                    style = TextStyle(color = Color.Gray)
                                )
                            },
                            isError = errorProposal.finalPrice == -1 || errorProposal.finalPrice == -2,
                            supportingText = {
                                if (errorProposal.finalPrice == -1)
                                    Text(stringResource(R.string.invalid_final_price_1))
                                else if (errorProposal.finalPrice == -2)
                                    Text(stringResource(R.string.invalid_final_price_2))
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                    }
                }

                if (!createOrEditTravelProposalViewModel.isEditing){
                    OutlinedTextField(
                        value = if(createOrEditTravelProposalViewModel.isEditing || editProposal.maxParticipantsNumber.toString() != "0") editProposal.maxParticipantsNumber.toString()
                                else createOrEditTravelProposalViewModel.maxParticipantsNumberInput,
                        onValueChange = { input ->
                            if (input.length < 4 && input.isDigitsOnly()) {
                                createOrEditTravelProposalViewModel.maxNumberOfParticipantChange(input)
                            }
                        },
                        label = { Text(stringResource(R.string.max_number_of_participants)) },
                        isError = errorProposal.maxParticipantsNumber == -1,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 5
                    )
                    if (errorProposal.maxParticipantsNumber == -1) {
                        Text(
                            stringResource(R.string.invalid_max_participants),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.itinerary), style = MaterialTheme.typography.titleMedium)

                editProposal.itinerary.forEachIndexed { index, itineraryStop ->
                    val (location, desc, isGroupActivity) = itineraryStop
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = location,
                            onValueChange = {
                                createOrEditTravelProposalViewModel.updateItinerary(index, ItineraryItem(it, desc, isGroupActivity))
                            },
                            label = { Text(stringResource(R.string.day) + " ${index + 1} " + stringResource(R.string.location)) },
                            isError = errorProposal.itinerary.isNotEmpty() && errorProposal.itinerary[index].location.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (errorProposal.itinerary.isNotEmpty() && errorProposal.itinerary[index].location.isNotBlank()) {
                            Text(
                                text = errorProposal.itinerary[index].location,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = desc,
                            onValueChange = {
                                createOrEditTravelProposalViewModel.updateItinerary(index, ItineraryItem(location, it, isGroupActivity))
                            },
                            label = { Text(stringResource(R.string.day) + " ${index + 1} " + stringResource(R.string.description)) },
                            isError = errorProposal.itinerary.isNotEmpty() && errorProposal.itinerary[index].description.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                        if (errorProposal.itinerary.isNotEmpty() && errorProposal.itinerary[index].description.isNotBlank()) {
                            Text(
                                text = errorProposal.itinerary[index].description,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = stringResource(R.string.group_activity),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Checkbox(
                                checked = isGroupActivity,
                                onCheckedChange = {
                                    createOrEditTravelProposalViewModel.updateItinerary(index, ItineraryItem(location, desc, it))
                                }
                            )
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {

                            TextButton(
                                onClick = {
                                    createOrEditTravelProposalViewModel.removeItinerary(index)
                                }
                            ) {
                                Text(stringResource(R.string.remove_day))
                            }
                        }
                    }
                }
                if (errorProposal.itinerary.isNotEmpty() && errorProposal.itinerary[0].location == "Missing days") {
                    Text(
                        text = errorProposal.itinerary[0].description,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if(createOrEditTravelProposalViewModel.isValidDaysNumber()){
                    Button(
                        onClick = {
                            createOrEditTravelProposalViewModel.addItinerary(ItineraryItem("", "", false))
                            createOrEditTravelProposalViewModel.clearItineraryErrors()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black),
                        border = BorderStroke(1.dp, Color.Black)
                    ) {
                        Text(stringResource(R.string.add_day_to_itinerary))
                    }
                } else {
                    Button(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(
                            disabledContainerColor = Color.Red,
                            disabledContentColor = Color.White),
                        border = BorderStroke(1.dp, Color.Black)
                    ) {
                        Text(stringResource(R.string.itinerary_error_button))
                    }
                }


                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider()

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
                            onExit()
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
                            if (createOrEditTravelProposalViewModel.validateFields()) {
                                coroutineScope.launch {
                                    if (createOrEditTravelProposalViewModel.isEditing) {
                                        createOrEditTravelProposalViewModel.updateProposal()
                                        val updatedProposal = createOrEditTravelProposalViewModel.editProposal
                                        updatedProposal.approvedParticipants.forEach { participant ->
                                            if (participant.id != updatedProposal.owner.id) {
                                                notificationsViewModel.addNotification(
                                                    "edited_trip",
                                                    updatedProposal.id,
                                                    participant
                                                )
                                            }
                                        }
                                        updatedProposal.pendingParticipants.forEach { participant ->
                                            notificationsViewModel.addNotification(
                                                "edited_trip",
                                                updatedProposal.id,
                                                participant[0] //only to the first user of each pending group (only the one registered to the app)
                                            )
                                        }
                                    } else {
                                        createOrEditTravelProposalViewModel.createProposal()
                                    }
                                    Toast.makeText(
                                        context,
                                        if (createOrEditTravelProposalViewModel.isEditing)
                                            context.getString(R.string.proposal_edited)
                                        else
                                            context.getString(R.string.proposal_created),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    onExit()
                                }
                            } else {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.invalid_fields),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) {
                        Text(stringResource(R.string.save_proposal))
                    }
                }

            }
        }
    )
}

@Composable
fun <T> ShowEditablePhotosCarousel(
    photosBytes: List<ByteArray>,
    vm: T
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        items(photosBytes) { photoBytes ->
            ShowDeletablePhoto(photoBytes = photoBytes, vm = vm)
        }
    }
}

@Composable
fun <T> ShowDeletablePhoto(
    photoBytes: ByteArray,
    vm: T
) {
    Box(
        modifier = Modifier
            .size(width = 300.dp, height = 180.dp)  // I must NOT use fill maxsize otherwise pics are invisible because width was not defined
            .clip(RoundedCornerShape(12.dp))
    ) {
        if (photoBytes != null) {             // we decode bytes into Bitmap, then in ImageBitmap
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
        IconButton(
            onClick = {
                when (vm) {
                    is CreateOrEditTravelProposalViewModel -> vm.removePhoto(photoBytes)
                    is WriteReviewTravelViewModel -> vm.removePhoto(photoBytes)
                }
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(24.dp)
                .background(Color.White.copy(alpha = 0.7f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove photo",
                tint = Color.Black,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun DateRange(createOrEditTravelProposalViewModel: CreateOrEditTravelProposalViewModel = viewModel(factory = Factory)) {
    var selectedDateRange = createOrEditTravelProposalViewModel.editProposal.date
    var showRangeModal by rememberSaveable { mutableStateOf(false) }

    val startDate = Date(selectedDateRange.startDate ?: 0L)
    val endDate   = Date(selectedDateRange.endDate   ?: 0L)
    val formattedStartDate =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(startDate)
    val formattedEndDate =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(endDate)

    OutlinedTextField(
        value = if (selectedDateRange.startDate != 0L && selectedDateRange.endDate != 0L) {
            "$formattedStartDate - $formattedEndDate"
        }
        else {
            ""
        },
        onValueChange = {},
        label = { Text(stringResource(R.string.date_range)) },
        isError = createOrEditTravelProposalViewModel.validationErrors.date == DateRange(1L,1L),
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        trailingIcon = {
            IconButton(onClick = { showRangeModal = true }) {
                Icon(Icons.Default.DateRange, contentDescription = "Select date range")
            }
        }
    )
    if (createOrEditTravelProposalViewModel.validationErrors.date == DateRange(1L,1L)) {
        Text(stringResource(R.string.data_range_error_1),
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth()
        )
    }
    else if (createOrEditTravelProposalViewModel.validationErrors.date == DateRange(2L,2L)) {
        Text(
            stringResource(R.string.data_range_error_2),
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if(showRangeModal) {
        DateRangePickerModal(
            onDateRangeSelected = {
                selectedDateRange = it
                showRangeModal = false
                createOrEditTravelProposalViewModel.updateDate(it)
            },
            onDismiss = { showRangeModal = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangePickerModal(
    onDateRangeSelected: (DateRange) -> Unit,
    onDismiss: () -> Unit
) {
    val dateRangePickerState = rememberDateRangePickerState(
        selectableDates =
            object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val minDay = LocalDate
                    .now()
                    .plusDays(1)
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
                return utcTimeMillis > minDay
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onDateRangeSelected(
                        DateRange(
                            dateRangePickerState.selectedStartDateMillis,
                            dateRangePickerState.selectedEndDateMillis
                        )
                    )
                    onDismiss()
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    ) {
        DateRangePicker(
            state = dateRangePickerState,
            title = {},
            showModeToggle = false,
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
        )
    }
}

@Composable
fun FilterChips(createOrEditTravelProposalViewModel: CreateOrEditTravelProposalViewModel = viewModel(factory = Factory)) {
    Column(modifier = Modifier.fillMaxWidth()) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(createOrEditTravelProposalViewModel.travelChips) { chip ->
                val isSelected = createOrEditTravelProposalViewModel.editProposal.tags.contains(chip)
                FilterChipEntryEditProposal(chip, isSelected)
            }
        }
    }
    if (createOrEditTravelProposalViewModel.validationErrors.tags.isNotEmpty()) {
        Text(
            createOrEditTravelProposalViewModel.validationErrors.tags[0],
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FilterChipEntryEditProposal(
    text: String,
    isSelected: Boolean,
    createOrEditTravelProposalViewModel: CreateOrEditTravelProposalViewModel = viewModel(factory = Factory)
) {
    FilterChip(
        onClick = {
            if (isSelected) {
                createOrEditTravelProposalViewModel.removeTag(text)
            }
            else {
                createOrEditTravelProposalViewModel.addTag(text)
            }
        },
        label = {
            Text(stringResource(text.toInt()))
        },
        selected = isSelected,
        leadingIcon = if (isSelected) {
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

