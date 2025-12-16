package com.example.cakestore.Admin

import android.os.Bundle
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.cakestore.Admin.ViewModel.RatingViewModel
import com.example.cakestore.Model.RatingModel

class RatingManagementActivity : AppCompatActivity() {
    private val viewModel: RatingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RatingManagementScreen(viewModel)
        }
    }
}

@Composable
fun RatingManagementScreen(viewModel: RatingViewModel) {
    val ratings by viewModel.ratings.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchRatings()
    }

    Scaffold(
        topBar = {
            Surface(
                color = Color(0xFFFFF8E1),
                elevation = AppBarDefaults.TopAppBarElevation
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .padding(WindowInsets.statusBars.asPaddingValues()),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
                        IconButton(onClick = { backDispatcher?.onBackPressed() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Quay lại", tint = Color.Black)
                        }

                        Text(
                            text = "View Ratings",
                            style = MaterialTheme.typography.h6.copy(color = Color.Black),
                        )
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            items(ratings) { rating ->
                val item = viewModel.getItemById(rating.itemId)
                RatingCard(
                    rating = rating,
                    imageUrl = item?.picUrl?.firstOrNull(),
                    title = item?.title ?: "No Title"
                )
            }
        }
    }
}

@Composable
fun RatingCard(rating: RatingModel, imageUrl: String?, title: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Hình ảnh sản phẩm
            if (!imageUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Product Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Tiêu đề sản phẩm
            Text(text = "Title: $title", style = MaterialTheme.typography.subtitle1)
            Spacer(modifier = Modifier.height(8.dp))

            Text("ItemID: ${rating.itemId}", style = MaterialTheme.typography.body1)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Rating: ${rating.stars} sao", style = MaterialTheme.typography.body1)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Comment: ${rating.comment}", style = MaterialTheme.typography.body1)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Date: ${rating.date}", style = MaterialTheme.typography.body1)
            Spacer(modifier = Modifier.height(8.dp))
            Text("UserID: ${rating.userId}", style = MaterialTheme.typography.body1)
        }
    }
}
