package com.example.cakestore.Admin

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cakestore.Activity.BaseActivity
import com.example.cakestore.R


class AdminActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AdminDashboardScreen(
                onNavigateToOrders = {
                    startActivity(Intent(this, OrderManagementActivity::class.java))
                },
                onNavigateToUsers = {
                    startActivity(Intent(this, UserManagementActivity::class.java))
                },

                onNavigateToItems = {
                    startActivity(Intent(this, ItemManagementActivity::class.java))
                },
                onNavigateToCategorys = {
                    startActivity(Intent(this, CategoryManagementActivity::class.java))
                },
                onNavigateToRatings = {
                    startActivity(Intent(this, RatingManagementActivity::class.java))
                },
                onNavigateToFavorite ={
                    startActivity(Intent(this, FavoriteManagementActivity::class.java))
                },
                onLogout = {
                    finish()
                }
            )
        }
    }
}

@Composable
fun AdminDashboardScreen(
    onNavigateToOrders: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToItems: () -> Unit,
    onNavigateToRatings: () -> Unit,
    onNavigateToCategorys: () -> Unit,
    onNavigateToFavorite: () -> Unit,
    onLogout: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFFFF8E1) // Màu nền vàng nhạt giống với login
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(modifier = Modifier.height(50.dp))

                Text(
                    text = "ADMIN DASHBOARD",
                    style = MaterialTheme.typography.h4.copy(
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFC107)
                    ),
                    modifier = Modifier.padding(bottom = 40.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ButtonWithIcon(
                        onClick = onNavigateToOrders,
                        text = "Manage Orders",
                        iconRes = R.drawable.icondonhang,
                        backgroundColor = Color(0xFFFFC107),
                        textColor = Color.Black
                    )
                    ButtonWithIcon(
                        onClick = onNavigateToUsers,
                        text = "Manage Users",
                        iconRes = R.drawable.nguoidung,
                        backgroundColor = Color(0xFFFFC107),
                        textColor = Color.Black
                    )
                    ButtonWithIcon(
                        onClick = onNavigateToCategorys,
                        text = "Manage Categories",
                        iconRes = R.drawable.donhang,
                        backgroundColor = Color(0xFFFFC107),
                        textColor = Color.Black
                    )
                    ButtonWithIcon(
                        onClick = onNavigateToItems,
                        text = "Manage Products",
                        iconRes = R.drawable.sanpham,
                        backgroundColor = Color(0xFFFFC107),
                        textColor = Color.Black
                    )
                    ButtonWithIcon(
                        onClick = onNavigateToRatings,
                        text = "View Ratings",
                        iconRes = R.drawable.danhgia,
                        backgroundColor = Color(0xFFFFC107),
                        textColor = Color.Black
                    )
                    ButtonWithIcon(
                        onClick = onNavigateToFavorite,
                        text = "View Favorites",
                        iconRes = R.drawable.favorite,
                        backgroundColor = Color(0xFFFFC107),
                        textColor = Color.Black
                    )
                    ButtonWithIcon(
                        onClick = onLogout,
                        text = "Logout",
                        iconRes = R.drawable.back,
                        backgroundColor = Color(0xFFFFC107),
                        textColor = Color.Black
                    )

                }
            }
            Image(
                painter = painterResource(id = R.drawable.admin),
                contentDescription = "Background Image",
                modifier = Modifier
                    .padding(top = 600.dp)
                    .fillMaxWidth()
                    .height(300.dp)
                    .alpha(0.4f),
                contentScale = ContentScale.Crop
            )
        }

    }
}

@Composable
fun ButtonWithIcon(
    onClick: () -> Unit,
    text: String,
    iconRes: Int,
    backgroundColor: Color,
    textColor: Color
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = backgroundColor,
            contentColor = textColor
        ),
        shape = RoundedCornerShape(10.dp),
        elevation = ButtonDefaults.elevation(defaultElevation = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = text,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.body1.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
