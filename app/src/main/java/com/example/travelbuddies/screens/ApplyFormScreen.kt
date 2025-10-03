package com.example.travelbuddies.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelbuddies.Factory
import com.example.travelbuddies.R
import com.example.travelbuddies.model.entities.User
import com.example.travelbuddies.viewmodels.ApplyFormViewModel
import com.example.travelbuddies.viewmodels.NotificationsViewModel
import com.example.travelbuddies.viewmodels.TravelProposalViewModel
import com.example.travelbuddies.viewmodels.UserProfileViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyFormScreen(
    onGoToHome: () -> Unit,
    notificationsViewModel: NotificationsViewModel = viewModel(factory = Factory),
    applyFormViewModel: ApplyFormViewModel = viewModel(factory = Factory),
    travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory),
    userProfileViewModel: UserProfileViewModel = viewModel(factory = Factory)
){
    val context = LocalContext.current
    val form = applyFormViewModel.form
    val errorForm = applyFormViewModel.validationErrors
    val travelProposal = travelProposalViewModel.shownProposal.collectAsState()
    val currentLoggedUser = userProfileViewModel.currentLoggedUser.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text(stringResource(R.string.apply_for_trip), fontWeight = FontWeight.Bold)},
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
                   form.forEachIndexed { index, _ ->
                       Row(
                           modifier = Modifier.fillMaxWidth(),
                           horizontalArrangement = Arrangement.Start)
                       {
                           Text(
                               text = stringResource(R.string.person) +" n.${index + 1} ",
                               style = MaterialTheme.typography.titleLarge,
                               fontWeight = FontWeight.Bold)
                       }

                        OutlinedTextField(
                            value = if(index == 0) currentLoggedUser.value.firstName else form[index].firstName,
                            onValueChange = { input ->
                                applyFormViewModel.addFirstName(input, index)
                            },
                            label = { Text(stringResource(R.string.first_name)) },
                            enabled = index != 0,
                            isError = (errorForm[index].firstName == "-1" ||
                                    errorForm[index].firstName == "-2" ||
                                    errorForm[index].firstName == "-3") && index != 0,
                            singleLine = true,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (errorForm[index].firstName == "-1" && index != 0) {
                            Text(
                                stringResource(R.string.first_name_error_1),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (errorForm[index].firstName == "-2" && index != 0) {
                            Text(stringResource(R.string.first_name_error_2),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (errorForm[index].firstName == "-3" && index != 0) {
                            Text(stringResource(R.string.first_name_error_3),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = if(index == 0) currentLoggedUser.value.lastName else form[index].lastName,
                            onValueChange = { input ->
                                applyFormViewModel.addLastName(input, index)
                            },
                            label = { Text(stringResource(R.string.last_name)) },
                            enabled = index != 0,
                            isError = (errorForm[index].lastName == "-1" ||
                                       errorForm[index].lastName == "-2" ||
                                       errorForm[index].lastName == "-3") && index != 0,
                            singleLine = true,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth()
                        )
                       if (errorForm[index].lastName == "-1" && index != 0) {
                           Text(
                               stringResource(R.string.last_name_error_1),
                               color = MaterialTheme.colorScheme.error,
                               modifier = Modifier.fillMaxWidth()
                           )
                       } else if (errorForm[index].lastName == "-2" && index != 0) {
                           Text(
                               stringResource(R.string.last_name_error_2),
                               color = MaterialTheme.colorScheme.error,
                               modifier = Modifier.fillMaxWidth()
                           )
                       } else if (errorForm[index].lastName == "-3" && index != 0) {
                           Text(
                               stringResource(R.string.last_name_error_3),
                               color = MaterialTheme.colorScheme.error,
                               modifier = Modifier.fillMaxWidth()
                           )
                       }

                       Spacer(modifier = Modifier.height(12.dp))
                       SelectGender(form, errorForm, index, currentLoggedUser.value, applyFormViewModel)

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = if (index == 0) currentLoggedUser.value.age.toString()
                                    else if (form[index].age == 0) ""
                                    else form[index].age.toString(),
                            onValueChange = { input ->
                                if (input.length <= 2 && input.isDigitsOnly()) run {
                                    applyFormViewModel.initialAgeInputChange(input, index)
                                }
                            },
                            label = { Text(stringResource(R.string.age)) },
                            enabled = index != 0,
                            isError = errorForm[index].age == -1 && index != 0,
                            singleLine = true,
                            maxLines = 1,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (errorForm[index].age == -1 && index != 0) {
                            Text(
                                stringResource(R.string.age_error),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                       Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = if(index == 0) currentLoggedUser.value.email else form[index].email,
                            onValueChange = { input ->
                                applyFormViewModel.addEmail(input, index)
                            },
                            label = { Text("Email") },
                            enabled = index != 0,
                            placeholder = {
                                Text(
                                    "example@email.com",
                                    style = TextStyle(color = Color.Gray)
                                )
                            },
                            isError = (errorForm[index].email == "-1" || errorForm[index].email == "-2") && index != 0,
                            singleLine = true,
                            maxLines = 1,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (errorForm[index].email == "-1" && index != 0)
                            Text(stringResource(R.string.email_error_1),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth())
                        else if (errorForm[index].email == "-2" && index != 0)
                            Text(stringResource(R.string.email_error_2),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth())

                        if(index != 0){
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        applyFormViewModel.removePerson(index)
                                    }
                                ) {
                                    Text(stringResource(R.string.remove_person))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(22.dp))

                   } //  end forEachIndexed
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Button(
                            onClick = {
                                applyFormViewModel.addPerson()
                            },
                            modifier = Modifier
                                .padding(end = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            border = BorderStroke(1.dp, Color.Black)
                        ) {
                            Text(stringResource(R.string.add_person))
                        }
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
                                applyFormViewModel.form = mutableStateListOf(User()) //clean form
                                applyFormViewModel.validationErrors = mutableStateListOf(User()) //clean form
                               onGoToHome()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black),
                            border = BorderStroke(1.dp, Color.Black)
                        ) {
                            Text(stringResource(R.string.cancel))
                        }

                        if(applyFormViewModel.checkGroupSize(travelProposal.value, form)) {
                            Button(
                                onClick = {
                                    if (applyFormViewModel.validateFields()) {
                                        form[0] = currentLoggedUser.value //add the current logged user's information in the form
                                        travelProposalViewModel.addPendingParticipants(travelProposal.value.id, form)
                                        notificationsViewModel.addNotification("new_trip_buddy", travelProposal.value.id, travelProposal.value.owner)
                                        applyFormViewModel.form = mutableStateListOf(User()) //clean form
                                        applyFormViewModel.validationErrors = mutableStateListOf(User()) //clean form
                                        onGoToHome()
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.application_submitted),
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
                                Text(stringResource(R.string.submit))
                            }
                        }
                        else{
                            val remainingSlots = travelProposal.value.maxParticipantsNumber - travelProposal.value.approvedParticipants.size
                            Button(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .heightIn(min = 64.dp),
                                colors = ButtonDefaults.buttonColors(
                                    disabledContainerColor = Color.Red,
                                    disabledContentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                Text(stringResource(R.string.sorry_size_too_big) + " $remainingSlots " + stringResource(R.string.slots_remaining),
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp)
                            }
                        }
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectGender(form: MutableList<User>,
                 errorForm: MutableList<User>, index: Int,
                 currentLoggedUser:User,
                 applyFormViewModel: ApplyFormViewModel = viewModel(factory = Factory)) {
    var expanded by remember { mutableStateOf(false) }
    var selectedGender by remember { mutableStateOf("") }
    val genderOptions = listOf("Male", "Female", "Other")

    ExposedDropdownMenuBox(
        expanded = if(index == 0) false else expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        OutlinedTextField(
            value = if(index == 0) currentLoggedUser.gender else form[index].gender,
            onValueChange = { input ->
                applyFormViewModel.addGender(input, index)
            },
            readOnly = true,
            label = { Text(stringResource(R.string.gender)) },
            enabled = index != 0,
            isError = errorForm[index].gender.isNotEmpty() && index != 0,
            supportingText = {
                Text(errorForm[index].gender)
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = if(index == 0) false else expanded)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = if(index == 0) false else expanded,
            onDismissRequest = { expanded = false }
        ) {
            genderOptions.forEach { gender ->
                DropdownMenuItem(
                    text = { Text(gender) },
                    onClick = {
                        selectedGender = gender
                        expanded = false
                        applyFormViewModel.addGender(selectedGender, index)
                    },
                )
            }
        }
    }
}
