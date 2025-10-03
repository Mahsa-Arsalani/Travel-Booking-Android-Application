package com.example.travelbuddies.screens

import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import com.example.travelbuddies.Factory
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.entities.User
import com.example.travelbuddies.viewmodels.SearchViewModel
import com.example.travelbuddies.viewmodels.TravelProposalViewModel
import com.example.travelbuddies.ui.Filters
import com.example.travelbuddies.viewmodels.UserListViewModel
import com.example.travelbuddies.viewmodels.UserProfileViewModel
import java.time.LocalDate
import java.time.ZoneId
import com.example.travelbuddies.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel = viewModel(factory = Factory),
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory),
    userListViewModel: UserListViewModel = viewModel(factory = Factory),
    onProposalClick: () -> Unit,
    onGoToUserProfile: () -> Unit
) {
    var search by rememberSaveable { mutableStateOf("") }
    var showFilterPopup by rememberSaveable { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val travelProposals = searchViewModel.filteredProposals.collectAsState()
    val users = userListViewModel.users.collectAsState(initial = emptyList())
    val priceRange = searchViewModel.priceRange.collectAsState()
    var selectedSegmentedButtonIndex by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(Unit){
        searchViewModel.clearFilters()
    }

    // Apply filters when they change
    LaunchedEffect(searchViewModel.filterState) {
        searchViewModel.recalculateFilteredList(searchViewModel.travelProposals.value, searchViewModel.filterState)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (selectedSegmentedButtonIndex == 0) stringResource(R.string.travel_proposals) else stringResource(R.string.people),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 0.dp)
                    )},
                actions = {
                    SingleChoiceSegmentedButton(selectedSegmentedButtonIndex, onIndexChange = {newIndex -> selectedSegmentedButtonIndex = newIndex})
                },
                modifier = Modifier.padding(end = 16.dp)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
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
                if(selectedSegmentedButtonIndex == 0) {
                    IconButton(onClick = { showFilterPopup = true }) {
                        Icon(imageVector = Icons.Default.FilterList, contentDescription = "Filter")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if(selectedSegmentedButtonIndex == 0) {
                ProposalsList(travelProposals, search, travelProposalViewModel, onProposalClick)
            }
            else {
                PeopleList(users, search, onGoToUserProfile = onGoToUserProfile)
            }
        }

        if (showFilterPopup) {
            FilterPopup(
                searchViewModel = searchViewModel,
                onDismiss = { showFilterPopup = false },
                onApply = {
                    searchViewModel.recalculateFilteredList(searchViewModel.travelProposals.value, searchViewModel.filterState)
                    showFilterPopup = false
                },
                priceRange = priceRange.value,
                travelChips = searchViewModel.travelChips
            )
        }
    }
}

@Composable
fun SingleChoiceSegmentedButton(selectedIndex: Int, onIndexChange: (Int) -> Unit) {
    val options = listOf(stringResource(R.string.trips), stringResource(R.string.people))

    SingleChoiceSegmentedButtonRow {
        options.forEachIndexed { index, label ->
            SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = options.size
                ),
                onClick = { onIndexChange(index) },
                selected = index == selectedIndex,
                label = { Text(label) }
            )
        }
    }
}

@Composable
fun PeopleList(users: State<List<User>>, search: String,
               userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory),
               onGoToUserProfile: () -> Unit){
    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        items(users.value.filter {
            val tokens = search
                .trim()
                .split("\\s+".toRegex())
                .filter { it.isNotBlank() }

            tokens.all { token ->
                it.firstName.contains(token, ignoreCase = true) ||
                        it.lastName.contains(token, ignoreCase = true)
            }
        }) {user ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if(userProfileViewModel.currentFirebaseUser.value != null && userProfileViewModel.currentLoggedUser.value.firstName.isNotBlank()) {
                            userProfileViewModel.updateSelectedUser(user)
                            onGoToUserProfile()
                        }
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column{
                        ShowProfileImage(user, onGoToUserProfile)
                    }
                    Column(
                        modifier = Modifier
                            .padding(vertical = 8.dp, horizontal = 32.dp)
                    ) {
                        Text(
                            text = user.firstName + " " + user.lastName
                        )
                        ShowRatingProposalScreen(user.rating)
                    }
                }
            }
        }
    }
}

@Composable
fun ProposalsList(
    travelProposals: State<List<TravelProposal>>,
    search: String,
    travelProposalViewModel: TravelProposalViewModel,
    onProposalClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        items(travelProposals.value.filter {
            it.title.contains(search, ignoreCase = true)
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
                        Text(text = proposal.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = proposal.description.take(150) + "...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterPopup(
    searchViewModel: SearchViewModel,
    onDismiss: () -> Unit,
    onApply: (Filters) -> Unit,
    priceRange: ClosedFloatingPointRange<Float>,
    travelChips: List<String>
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 9.dp,
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.padding(15.dp).verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.filter_by), style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                DateRangeFilters(searchViewModel)

                Spacer(modifier = Modifier.height(16.dp))

                Text(stringResource(R.string.price_range))
                Text(
                    text = "€${searchViewModel.filterState.initialPrice} - €${searchViewModel.filterState.finalPrice}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                RangeSlider(
                    value = remember(searchViewModel.filterState) {
                        searchViewModel.filterState.initialPrice.toFloat()..searchViewModel.filterState.finalPrice.toFloat()
                    },
                    onValueChange = { range ->
                        searchViewModel.initialPriceInputChange(range.start.toInt().toString())
                        searchViewModel.finalPriceInputChange(range.endInclusive.toInt().toString())
                    },
                    valueRange = priceRange,
                    steps = 0,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchViewModel.groupSizeInput,
                    onValueChange = searchViewModel::groupSizeInputChange,
                    label = { Text(stringResource(R.string.max_group_size)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(stringResource(R.string.select_tags), style = MaterialTheme.typography.labelLarge)

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    travelChips.forEach { tag ->
                        FilterChip(
                            selected = searchViewModel.selectedTags.contains(tag),
                            onClick = { searchViewModel.toggleTag(tag) },
                            label = { Text(stringResource(tag.toInt())) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = {
                        searchViewModel.clearFilters()
                    }) {
                        Text(stringResource(R.string.reset_filters))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(onClick = {
                        onApply(searchViewModel.filterState)
                        onDismiss()
                    }) {
                        Text(stringResource(R.string.show_results))
                    }
                }
            }
        }
    }
}

@Composable
fun DateRangeFilters(vm: SearchViewModel) {
    var selectedDateRange = vm.dateRange
    var showRangeModal by rememberSaveable { mutableStateOf(false) }

    val startDate = Date(selectedDateRange.first)
    val endDate = Date(selectedDateRange.second)
    val formattedStartDate =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(startDate)
    val formattedEndDate =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(endDate)

    OutlinedTextField(
        value = if (selectedDateRange.first != 0L && selectedDateRange.second != 0L) {
            "$formattedStartDate - $formattedEndDate"
        }
        else {
            ""
        },
        onValueChange = {},
        label = { Text(stringResource(R.string.date_range)) },
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        trailingIcon = {
            IconButton(onClick = { showRangeModal = true }) {
                Icon(Icons.Default.DateRange, contentDescription = "Select date range")
            }
        }
    )
    if(showRangeModal) {
        DateRangePickerModalFilters(
            onDateRangeSelected = {
                selectedDateRange = it as Pair<Long, Long>
                showRangeModal = false
                vm.dataRangeInputChange(it)
            },
            onDismiss = { showRangeModal = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangePickerModalFilters(
    onDateRangeSelected: (Pair<Long?, Long?>) -> Unit,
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
                        Pair(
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
                Text("Cancel")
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