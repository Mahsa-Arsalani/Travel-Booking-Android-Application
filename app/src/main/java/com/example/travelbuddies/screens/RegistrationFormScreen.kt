package com.example.travelbuddies.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelbuddies.Factory
import com.example.travelbuddies.R
import com.example.travelbuddies.model.entities.User
import com.example.travelbuddies.viewmodels.RegistrationFormViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationFormScreen(
    registrationFormViewModel: RegistrationFormViewModel = viewModel(factory = Factory),
    onGoToMyProfile: () -> Unit
    ) {
    val context = LocalContext.current
    val form = registrationFormViewModel.form
    val errorForm = registrationFormViewModel.validationErrors
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text(stringResource(R.string.register), fontWeight = FontWeight.Bold)},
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

                    OutlinedTextField(
                        value = form.firstName,
                        onValueChange = { registrationFormViewModel.updateFirstName(it) },
                        label = { Text(stringResource(R.string.first_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorForm.firstName == "-1") {
                        Text(
                            stringResource(R.string.first_name_error_1),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (errorForm.firstName == "-2") {
                        Text(
                            stringResource(R.string.first_name_error_2),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (errorForm.firstName == "-3") {
                        Text(
                            stringResource(R.string.first_name_error_3),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = form.lastName,
                        onValueChange = { registrationFormViewModel.updateLastName(it) },
                        label = { Text(stringResource(R.string.last_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorForm.lastName == "-1") {
                        Text(
                            stringResource(R.string.last_name_error_1),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (errorForm.lastName == "-2") {
                        Text(
                            stringResource(R.string.last_name_error_2),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (errorForm.lastName == "-3") {
                        Text(
                            stringResource(R.string.last_name_error_3),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = form.nickname,
                        onValueChange = { registrationFormViewModel.updateNickname(it) },
                        label = { Text(stringResource(R.string.nickname)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorForm.nickname == "-1") {
                        Text(
                            stringResource(R.string.nickname_empty),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (errorForm.nickname == "-2") {
                        Text(
                            stringResource(R.string.nickname_too_long),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    else if (errorForm.nickname == "-3") {
                        Text(
                            stringResource(R.string.invalid_nickname),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    else if (errorForm.nickname == "-4") {
                        Text(
                            stringResource(R.string.nickname_already_exists),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = form.age.toString(),
                        onValueChange = { input ->
                            if (input.length <= 2 && input.isDigitsOnly()) run {
                                registrationFormViewModel.initialAgeInputChange(input)
                            }
                        },
                        label = { Text(stringResource(R.string.age)) },
                        isError = errorForm.age == -1,
                        singleLine = true,
                        maxLines = 1,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorForm.age == -1)  {
                        Text(
                            stringResource(R.string.age_error),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    SelectGender(form, errorForm)

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = form.bio,
                        onValueChange = { registrationFormViewModel.updateBio(it) },
                        label = { Text("Bio") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorForm.bio == "-1") {
                        Text(
                            stringResource(R.string.bio_empty),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (errorForm.bio == "-2") {
                        Text(
                            stringResource(R.string.invalid_bio),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = form.instagramLink,
                        onValueChange = { registrationFormViewModel.updateInstagramLink(it) },
                        label = { Text(stringResource(R.string.instagram_profile_link)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorForm.instagramLink == "-1") {
                        Text(
                            stringResource(R.string.invalid_instagram_link),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = form.telegramLink,
                        onValueChange = { registrationFormViewModel.updateTelegramLink(it) },
                        label = { Text(stringResource(R.string.telegram_profile_link)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorForm.telegramLink == "-1") {
                        Text(
                            stringResource(R.string.invalid_telegram_link),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    FilterChips(registrationFormViewModel)

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            scope.launch{
                                if (registrationFormViewModel.validateFields()) {
                                    val result = registrationFormViewModel.registerUser()
                                    if (result) {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.user_registered),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        onGoToMyProfile()
                                        registrationFormViewModel.cleanForm()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.registration_failed),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                                else {
                                    Toast.makeText(context,context.getString(R.string.invalid_fields), Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(
                                0xFF4CAF50
                            )
                        )
                    ) {
                        Text(stringResource(R.string.submit))
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectGender(form: User,
                 errorForm: User,
                 registrationFormViewModel: RegistrationFormViewModel = viewModel(factory = Factory)
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedGender by remember { mutableStateOf("") }
    val genderOptions = listOf("Male", "Female", "Other")

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        OutlinedTextField(
            value = form.gender,
            onValueChange = { input ->
                registrationFormViewModel.updateGender(input)
            },
            readOnly = true,
            label = { Text(stringResource(R.string.gender)) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            genderOptions.forEach { gender ->
                DropdownMenuItem(
                    text = { Text(gender) },
                    onClick = {
                        selectedGender = gender
                        expanded = false
                        registrationFormViewModel.updateGender(selectedGender)
                    },
                )
            }
        }
    }
    if (errorForm.gender == "-1") {
        Text(
            stringResource(R.string.invalid_gender),
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FilterChips(registrationFormViewModel: RegistrationFormViewModel = viewModel(factory = Factory)) {
    val validationErrors = registrationFormViewModel.validationErrors
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.select_travel_preferences),
            style = MaterialTheme.typography.headlineSmall,
            fontSize = 16.sp
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(registrationFormViewModel.travelPreferencesChips) { chip ->
                FilterChipEntry(chip, true)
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

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(registrationFormViewModel.destinationChips) { chip ->
                FilterChipEntry(chip, false)
            }
        }
        if (validationErrors.mostDesiredDestinations.isNotEmpty()) {
            Text(
                stringResource(validationErrors.mostDesiredDestinations[0].toInt()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun FilterChipEntry(text: String,
                    isTravel: Boolean,
                    registrationFormViewModel: RegistrationFormViewModel = viewModel(factory = Factory)
) {
    val editProfile = registrationFormViewModel.form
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
                    registrationFormViewModel.updateTravelPreferences(selectedTravelChips.minus(text))
                } else {
                    registrationFormViewModel.updateMostDesiredDestinations(selectedDestinationsChips.minus(text))
                }
            } else {
                if (isTravel) {
                    registrationFormViewModel.updateTravelPreferences(selectedTravelChips.plus(text))
                } else {
                    registrationFormViewModel.updateMostDesiredDestinations(selectedDestinationsChips.plus(text))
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
