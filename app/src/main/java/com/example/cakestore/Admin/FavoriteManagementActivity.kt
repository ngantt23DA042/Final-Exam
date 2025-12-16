package com.example.cakestore.Admin

import android.os.Bundle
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
import com.example.cakestore.Admin.ViewModel.FavoriteViewModel
import com.example.cakestore.Model.FavoriteModel

class FavoriteManagementActivity : AppCompatActivity() {
    private val viewModel: FavoriteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FavoriteAllUsersScreen(viewModel)
        }
    }
}
@Composable
fun FavoriteAllUsersScreen(viewModel: FavoriteViewModel) {
    val allFavorites by viewModel.allFavorites

    LaunchedEffect(Unit) {
        viewModel.loadAllFavorites()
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
                        val backDispatcher = androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
                        IconButton(onClick = { backDispatcher?.onBackPressed() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Quay lại", tint = Color.Black)
                        }

                        Text(
                            text = "View Favorites",
                            style = MaterialTheme.typography.h6.copy(color = Color.Black)
                        )
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            items(allFavorites) { favorite ->
                FavoriteUserItemCard(favorite)
            }
        }
    }
}


@Composable
fun FavoriteUserItemCard(fav: FavoriteModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Hình ảnh sản phẩm
            fav.item.picUrl.firstOrNull()?.let { imageUrl ->
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Product Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Thông tin người dùng và sản phẩm
            Text("UserID: ${fav.userId}", style = MaterialTheme.typography.subtitle1)
            Spacer(modifier = Modifier.height(4.dp))

            Text("Title: ${fav.item.title}", style = MaterialTheme.typography.subtitle1)
            Spacer(modifier = Modifier.height(4.dp))

            Text("ItemID: ${fav.item.itemId}", style = MaterialTheme.typography.body2)
        }
    }
}
