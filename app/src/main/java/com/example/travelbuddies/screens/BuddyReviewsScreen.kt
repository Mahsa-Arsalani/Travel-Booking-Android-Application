package com.example.travelbuddies.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelbuddies.Factory
import com.example.travelbuddies.R
import com.example.travelbuddies.model.entities.BuddyReview
import com.example.travelbuddies.viewmodels.BuddyReviewsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalReviewScreen(
    buddyReviewsViewModel: BuddyReviewsViewModel = viewModel(factory = Factory),
    onGotoUserProfile: () -> Unit
) {
    val currentProfile = buddyReviewsViewModel.currentProfile.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(R.string.all_reviews),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 0.dp)
                    )
                }
            )
        }
    ){ paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            BuddyReviewsList(currentProfile.value.buddyReviews, onGotoUserProfile)
        }
    }
}

@Composable
fun BuddyReviewsList(reviews: List<BuddyReview>, onGoToUserProfile: () -> Unit){
    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        items(reviews) {review ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, start = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column{
                        ShowProfileImage(review.author, onGoToUserProfile)
                    }
                    Column(
                        modifier = Modifier
                            .padding(vertical = 8.dp, horizontal = 32.dp)
                    ) {

                        Text(
                            text = review.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        ShowRatingProposalScreen(review.rating)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ){
                    Text(
                        text = review.body
                    )
                }
            }
        }
    }
}