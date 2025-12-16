package com.example.cakestore.Activity

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.project1762.Helper.ManagmentCart
import com.example.cakestore.Model.ItemsModel
import com.example.cakestore.ViewModel.MainViewModel
import com.example.cakestore.R   // ✅ R CỦA APP


class FavoriteActivity : BaseActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FavoriteScreen(
                viewModel = viewModel,
                onBackClick = { finish() },
                onFavoritesChanged = { userId ->
                    viewModel.loadFavorites(userId) // Gọi lại sau khi xóa
                }
            )
        }
    }
}

@Composable
fun FavoriteScreen(
    viewModel: MainViewModel,
    onBackClick: () -> Unit,
    onFavoritesChanged: (String) -> Unit
) {
    val context = LocalContext.current
    val favorites by viewModel.favoriteItems

    val userId = remember {
        context.getSharedPreferences("UserPrefs", MODE_PRIVATE)
            .getString("userId", null)
    }

    LaunchedEffect(userId) {
        userId?.let {
            viewModel.loadFavorites(it)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Text(
                text = "Your Favorites",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.width(48.dp))
        }

        if (favorites.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No favorite items found.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(favorites) { item ->
                    FavoriteItemCard(
                        item = item,
                        onRemoveClick = {
                            userId?.let { uid ->
                                item.itemId?.let { itemId ->
                                    viewModel.removeFavorite(uid, itemId) { success ->
                                        if (success) {
                                            Toast.makeText(context, "Removed from favorites", Toast.LENGTH_SHORT).show()
                                            onFavoritesChanged(uid)
                                        } else {
                                            Toast.makeText(context, "Failed to remove", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        },
                        onAddToCartClick = {
                            item.numberInCart = 1
                            ManagmentCart(context).insertItem(item)
                            Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FavoriteItemCard(
    item: ItemsModel,
    onRemoveClick: () -> Unit,
    onAddToCartClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image
            Image(
                painter = rememberAsyncImagePainter(model = item.picUrl.firstOrNull()),
                contentDescription = item.title,
                modifier = Modifier
                    .size(80.dp)
                    .padding(end = 12.dp)
            )

            // Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Price: $${item.price}", fontSize = 14.sp, color = Color.Gray)
            }

            // Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onAddToCartClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.btn_2),
                        contentDescription = "Add to Cart",
                        tint = Color(0xFF5D4037),
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onRemoveClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "Remove Favorite",
                        tint = Color.Red
                    )
                }
            }
        }
    }
}
