package com.example.cakestore.Activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import coil.compose.rememberAsyncImagePainter
import com.example.project1762.Helper.ManagmentCart
import com.example.cakestore.Model.ItemsModel
import com.example.cakestore.Model.RatingModel
import com.example.cakestore.R
import com.example.cakestore.ViewModel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class DetailActivity : BaseActivity() {
    private lateinit var item: ItemsModel
    private lateinit var managerCart: ManagmentCart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        item = intent.getSerializableExtra("object") as ItemsModel
        managerCart = ManagmentCart(this)


        setContent {
            DetailScreen(
                item = item,
                onBackClick = { finish() },
                onAddToCartClick = {
                    if (isGuestUser(this)) {
                        Toast.makeText(
                            this,
                            "Login required to add to cart",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        item.numberInCart = 1
                        managerCart.insertItem(item)
                    }
                },
                onCartClick = {
                    startActivity(Intent(this, CartActivity::class.java))
                }
            )
        }
    }


    @Composable
    private fun DetailScreen(
        item: ItemsModel,
        onBackClick: () -> Unit,
        onAddToCartClick: () -> Unit,
        onCartClick: () -> Unit
    ) {
        var selectedImageUrl by remember { mutableStateOf(item.picUrl.first()) }
        var selectedModeIndex by remember { mutableStateOf(-1) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .verticalScroll(rememberScrollState())
        ) {
            ConstraintLayout(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
                    .padding(bottom = 16.dp)
            ) {
                val (back, fav, mainImage, thumbnail) = createRefs()
                Image(
                    painter = rememberAsyncImagePainter(model = selectedImageUrl),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            colorResource(R.color.grey),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .constrainAs(mainImage) {
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            end.linkTo(parent.end)
                            start.linkTo(parent.start)
                        }
                )
                Image(
                    painter = painterResource(R.drawable.back),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 48.dp, start = 16.dp)
                        .clickable { onBackClick() }
                        .constrainAs(back) {
                            top.linkTo(parent.top)
                            start.linkTo(parent.start)
                        }
                )
                LazyRow(
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .background(
                            color = colorResource(R.color.white),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .constrainAs(thumbnail) {
                            bottom.linkTo(parent.bottom)
                            end.linkTo(parent.end)
                            start.linkTo(parent.start)
                        }
                ) {
                    items(item.picUrl) { imageUrl ->
                        ImageThumbnail(
                            imageUrl = imageUrl,
                            isSelected = selectedImageUrl == imageUrl,
                            onClick = { selectedImageUrl = imageUrl }
                        )

                    }
                }

            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 16.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = item.title,
                    fontSize = 23.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(end = 16.dp),
                )

                Text(
                    text = "$${item.price}",
                    fontSize = 22.sp
                )
                item.itemId?.let { ItemRatings(itemId = it, viewModel = MainViewModel()) }

            }

            ModelSelected(
                models = item.model,
                selectedModeIndex = selectedModeIndex,
                onModelSelected = { selectedModeIndex = it }
            )

            Text(
                text = item.description,
                fontSize = 14.sp,
                color = Color.Black,
                modifier = Modifier.padding(16.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                IconButton(
                    onClick = onCartClick,
                    modifier = Modifier.background(
                        colorResource(R.color.grey),
                        shape = RoundedCornerShape(10.dp)
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.btn_2),
                        contentDescription = "Cart",
                        tint = Color.Black
                    )
                }
                Button(
                    onClick = onAddToCartClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.darkBrown),
                        contentColor = colorResource(R.color.white)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                        .height(50.dp)
                ) {
                    Text(text = "Add to Cart", fontSize = 18.sp)
                }

            }
            Text(
                text = "Review",
                fontSize = 23.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            item.itemId?.let { RatingInput(itemId = it, viewModel = MainViewModel()) }

            item.itemId?.let { RatingList(itemId = it, viewModel = MainViewModel()) }
        }



    }

    fun isGuestUser(context: Context): Boolean {
        val sharedPref = context.getSharedPreferences("UserPrefs", MODE_PRIVATE)
        return sharedPref.getString("userId", "") == "guest"
    }


    private @Composable
    fun ModelSelected(
        models: ArrayList<String>,
        selectedModeIndex: Int,
        onModelSelected: (Int) -> Unit
    ) {
        LazyRow(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp)) {
            itemsIndexed(models) { index, model ->
                Box(modifier = Modifier
                    .padding(end = 16.dp)
                    .height(40.dp)
                    .then(
                        if (index == selectedModeIndex) {
                            Modifier.border(
                                1.dp,
                                colorResource(R.color.darkBrown),
                                RoundedCornerShape(10.dp)
                            )
                        } else {
                            Modifier.border(
                                1.dp,
                                colorResource(R.color.darkBrown),
                                RoundedCornerShape(10.dp)
                            )
                        }
                    )
                    .background(
                        if (index == selectedModeIndex) colorResource(R.color.darkBrown) else
                            colorResource(R.color.white),
                        shape = RoundedCornerShape(10.dp)

                    )
                    .clickable { onModelSelected(index) }
                    .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = model,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (index == selectedModeIndex) colorResource(R.color.white)
                        else colorResource(R.color.black),
                        modifier = Modifier.align(Alignment.Center)

                    )

                }
            }
        }

    }

    @Composable
    fun ItemRatings(itemId: String, viewModel: MainViewModel) {
        val ratings by viewModel.loadRatingsByItemId(itemId).observeAsState(emptyList())

        val averageRating = if (ratings.isNotEmpty()) {
            ratings.sumOf { it.stars }.toDouble() / ratings.size
        } else {
            0.0
        }

        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.star),
                    contentDescription = null
                )
                Text(
                    text = String.format("%.1f", averageRating),
                    modifier = Modifier.padding(start = 8.dp),
                    fontSize = 22.sp,
                )
            }
        }
    }



    private @Composable
    fun ImageThumbnail(imageUrl: String, isSelected: Boolean, onClick: () -> Unit) {
        val backColor = if (isSelected) colorResource(R.color.darkBrown) else
            colorResource(R.color.grey)

        Box(
            modifier = Modifier
                .padding(4.dp)
                .size(55.dp)
                .then(
                    if (isSelected) {
                        Modifier.border(
                            1.dp,
                            colorResource(R.color.darkBrown),
                            RoundedCornerShape(10.dp)
                        )
                    } else {
                        Modifier
                    }
                )
                .background(backColor, shape = RoundedCornerShape(10.dp))
                .clickable(onClick = onClick)
        ) {
            Image(
                painter = rememberAsyncImagePainter(model = imageUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()

            )

        }
    }

    @Composable
    fun RatingList(itemId: String, viewModel: MainViewModel) {
        val ratings by viewModel.loadRatingsByItemId(itemId).observeAsState(emptyList())

        // Hiển thị danh sách đánh giá chi tiết
        if (ratings.isNotEmpty()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                ratings.forEach { rating ->
                    RatingItem(rating = rating)
                }
            }
        } else {
            Text(
                text = "Don't have review",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)            )
        }

    }

    @Composable
    fun RatingItem(rating: RatingModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .background(Color(0xFFF6F6F6), RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "User: ${rating.userId}",
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(text = rating.date, fontSize = 12.sp, color = Color.Gray)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                repeat(rating.stars) {
                    Icon(
                        painter = painterResource(id = R.drawable.star),
                        contentDescription = null,
                        tint = Color.Yellow,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (rating.comment.isNotBlank()) {
                Text(
                    text = rating.comment,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }


    @Composable
    fun RatingInput(itemId: String, viewModel: MainViewModel) {
        var stars by remember { mutableStateOf(0) }
        var comment by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Your Rating:")
            Spacer(modifier = Modifier.weight(1f))

            // Rating: chọn sao
            Row {
                for (i in 1..5) {
                    Icon(
                        painter = painterResource(id = R.drawable.star),
                        contentDescription = null,
                        tint = if (i <= stars) Color.Yellow else Color.Gray,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { stars = i } // lưu số sao được chọn
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Nhập bình luận
            Text("Your Comment:")
            Spacer(modifier = Modifier.weight(1f))

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it }, // lưu nội dung bình luận
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Write something...") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            val context = LocalContext.current

            Button(
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.darkBrown),
                    contentColor = colorResource(R.color.white)
                ),
                onClick = {
                    if (isGuestUser(context)) {
                        Toast.makeText(context, "Login required to review", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (stars > 0 && comment.isNotBlank()) {
                        val sharedPref = context.getSharedPreferences("UserPrefs", MODE_PRIVATE)
                        val userId = sharedPref.getString("userId", null)
                        val rating = userId?.let {
                            RatingModel(
                                ratingId = "",
                                itemId = itemId,
                                userId = userId,
                                stars = stars,
                                comment = comment,
                                date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                            )
                        }

                        if (rating != null) {
                            viewModel.addRating(rating) { success ->
                                if (success) {
                                    Toast.makeText(context, "Sucessfully", Toast.LENGTH_SHORT).show()
                                    stars = 0
                                    comment = ""
                                } else {
                                    Toast.makeText(context, "Fail", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                }
            ) {
                Text("Submit")
            }

        }
    }

}


