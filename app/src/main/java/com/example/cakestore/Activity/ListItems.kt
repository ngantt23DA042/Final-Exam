package com.example.cakestore.Activity

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat.startActivity
import coil.compose.AsyncImage
import com.example.project1762.Helper.ManagmentCart
import com.example.cakestore.Model.ItemsModel
import com.example.cakestore.R
import com.example.cakestore.ViewModel.MainViewModel


@Composable
fun PopularItem(
    item: ItemsModel,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val userId = getUserId(context)
    var isFavorite by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .width(175.dp)        // ⭐ FIX LỆCH
            .padding(8.dp)
    ) {

        AsyncImage(
            model = item.picUrl.firstOrNull(),
            contentDescription = item.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(195.dp)
                .background(
                    colorResource(R.color.grey),
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable {
                    val intent = Intent(context, DetailActivity::class.java).apply {
                        putExtra("object", item)
                    }
                    startActivity(context, intent, null)
                },
            contentScale = ContentScale.Crop
        )

        Text(
            text = item.title,
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ItemRatings(itemId = item.itemId ?: "", viewModel = viewModel)

            Text(
                text = "$${item.price}",
                color = colorResource(R.color.darkBrown),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // ❤️ Favorite
            Icon(
                painter = painterResource(id = R.drawable.btn_3),
                contentDescription = "Favorite",
                tint = if (isFavorite) Color(0xFFFF69B4) else Color.Gray,
                modifier = Modifier
                    .size(24.dp)
                    .clickable {
                        if (userId == "guest") {
                            Toast.makeText(context, "Login required", Toast.LENGTH_SHORT).show()
                            context.startActivity(Intent(context, LoginActivity::class.java))
                        } else {
                            val itemId = item.itemId ?: return@clickable
                            if (isFavorite) {
                                viewModel.removeFavorite(userId, itemId) {
                                    isFavorite = false
                                }
                            } else {
                                viewModel.addFavorite(userId, itemId) {
                                    isFavorite = true
                                }
                            }
                        }
                    }
            )

            // 🛒 Cart
            IconButton(
                onClick = {
                    if (isGuestUser(context)) {
                        Toast.makeText(context, "Login required", Toast.LENGTH_SHORT).show()
                        context.startActivity(Intent(context, LoginActivity::class.java))
                    } else {
                        val cartManager = ManagmentCart(context)
                        item.numberInCart = 1
                        cartManager.insertItem(item)
                        Toast.makeText(context, "Added to Cart", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.btn_2),
                    contentDescription = "Cart",
                    tint = Color(0xFF5D4037),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun ListItems(items: List<ItemsModel>, viewModel: MainViewModel) {
    LazyRow(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(items) { item ->
            PopularItem(item = item, viewModel = viewModel)
        }
    }
}

@Composable
fun ListItemsFullSize(items: List<ItemsModel>, viewModel: MainViewModel) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(items) { item ->
            PopularItem(item = item, viewModel = viewModel)
        }
    }
}

fun getUserId(context: Context): String {
    val sharedPref = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
    return sharedPref.getString("userId", "guest") ?: "guest"
}

fun isGuestUser(context: Context): Boolean {
    val sharedPref = context.getSharedPreferences("UserPrefs", AppCompatActivity.MODE_PRIVATE)
    return sharedPref.getString("userId", "guest") == "guest"
}

@Composable
fun ItemRatings(itemId: String, viewModel: MainViewModel) {
    val ratings by viewModel.loadRatingsByItemId(itemId).observeAsState(emptyList())

    val averageRating = if (ratings.isNotEmpty()) {
        ratings.sumOf { it.stars }.toDouble() / ratings.size
    } else 0.0

    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painter = painterResource(id = R.drawable.star), contentDescription = null)
        Text(
            text = String.format("%.1f", averageRating),
            modifier = Modifier.padding(start = 4.dp),
            fontSize = 14.sp
        )
    }
}
