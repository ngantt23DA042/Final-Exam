package com.example.cakestore.Activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.core.content.ContextCompat.startActivity
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.cakestore.Model.CategoryModel
import com.example.cakestore.Model.ItemsModel
import com.example.cakestore.Model.SliderModel
import com.example.cakestore.ViewModel.MainViewModel
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.PagerState
import com.example.cakestore.R   // ✅ R CỦA APP


class MainActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainActivityScreen()
        }
    }
}

@Composable
fun MainActivityScreen() {
    val viewModel = MainViewModel()

    val banners= remember { mutableStateListOf<SliderModel>() }
    val categories = remember { mutableStateListOf<CategoryModel>() }
    val Popular= remember { mutableStateListOf<ItemsModel>() }
    val all= remember { mutableStateListOf<ItemsModel>() }
    val search= remember { mutableStateListOf<ItemsModel>() }
    var showBannerLoading by remember { mutableStateOf(true) }
    var showCatetoryLoading by remember { mutableStateOf(true) }
    var showPopularLoading by remember { mutableStateOf(true) }
    var showAllLoading by remember { mutableStateOf(true) }
    var showSearchLoading by remember { mutableStateOf(true) }
    val searchQuery = remember { mutableStateOf("") }
    var isSearchVisible by remember { mutableStateOf(false) }  // Trạng thái hiển thị TextField
    var showLogoutDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current


    //banner
    LaunchedEffect(Unit) {
        viewModel.loadBanner().observeForever {
            banners.clear()
            banners.addAll(it)
            showBannerLoading=false
        }
    }
    //catetory
    LaunchedEffect(Unit) {
        viewModel.loadCategory().observeForever {
            categories.clear()
            categories.addAll(it)
            showCatetoryLoading = false
        }
    }

    //Popular
    LaunchedEffect(Unit) {
        viewModel.loadPopular().observeForever {
            Popular.clear()
            Popular.addAll(it)
            showPopularLoading=false
        }
    }
    //all item
    LaunchedEffect(Unit) {
        viewModel.loadAllItem().observeForever {
            all.clear()
            all.addAll(it)
            showAllLoading=false
        }
    }
    //Search
    LaunchedEffect(searchQuery.value) { // Khi search query thay đổi
        if (searchQuery.value.isNotEmpty()) {
            viewModel.loadSearch(searchQuery.value).observeForever {
                search.clear()
                search.addAll(it)
                showSearchLoading = false
            }
        }
    }


    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        val (scrollList, bottomMenu) = createRefs()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .constrainAs(scrollList) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    end.linkTo(parent.end)
                    start.linkTo(parent.start)
                }
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 70.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Welcome Back", color = Color.Black)

                        val context = LocalContext.current
                        val email = remember {
                            val sharedPref = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                            mutableStateOf(sharedPref.getString("email", "Guest") ?: "Guest")
                        }

                        Text(
                            text = email.value,
                            color = Color.Black,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 160.dp) // ⭐ DÒNG QUAN TRỌNG
                        )
                    }

                    Row {
                        // Icon tìm kiếm
                        val context = LocalContext.current
                        if (!isSearchVisible) {
                            Image(
                                painter = painterResource(R.drawable.search_icon),
                                contentDescription = null,
                                modifier = Modifier
                                    .clickable {
                                        isSearchVisible = true // Khi nhấn vào, hiển thị ô nhập liệu
                                    }
                            )
                        } else {
                            // Hiển thị ô nhập liệu
                            TextField(
                                value = searchQuery.value,
                                onValueChange = { searchQuery.value = it },
                                label = { Text("Search here") },
                                modifier = Modifier
                                    .height(48.dp)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Color(0xFFF0F0F0)),
                                singleLine = true,
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        val intent = Intent(context, SearchActivity::class.java).apply {
                                            putExtra("searchQuery", searchQuery.value)
                                        }
                                        context.startActivity(intent)
                                    }
                                ),
                                keyboardOptions = KeyboardOptions.Default.copy(
                                    imeAction = ImeAction.Done
                                ),
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        modifier = Modifier.clickable {
                                            searchQuery.value = ""
                                            isSearchVisible = false
                                        }
                                    )
                                }
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Image(
                            painter = painterResource(R.drawable.bell_icon),
                            contentDescription = "Notification",
                            modifier = Modifier.clickable {
                                val intent = Intent(context, NotificationActivity::class.java)
                                context.startActivity(intent)
                            }
                        )


                        Spacer(modifier = Modifier.width(16.dp))

                        if (!isSearchVisible) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.Black,
                                modifier = Modifier
                                    .padding(top = 10.dp)
                                    .clickable {
                                        showLogoutDialog = true  // mở hộp thoại xác nhận
                                    }
                            )
                        }

                    }
                }

            }

            //Banners
            item {
                if (showBannerLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    Banners(banners)
                }
            }
            //CategoryList
            item{
                Text(
                    text="Types of Cakes",
                    color = Color.Black,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top=24.dp)
                        .padding(horizontal = 16.dp)
                )
            }

            item{
                if(showCatetoryLoading){
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .height(50.dp),
                        contentAlignment = Alignment.Center
                    ){
                        CircularProgressIndicator()
                    }
                }else{
                    CategoryList(categories)
                }
            }
            //All Item
            item {
                val context = LocalContext.current
                SectionTitle("Most Popular", "See All") {
                    val intent = Intent(context, ListItemsActivity::class.java).apply {
                        putExtra("isAll", true)
                        putExtra("title", "All Products")
                    }
                    startActivity(context, intent, null)
                }
            }
            //Popular item
            item {
                if(showPopularLoading){
                    Box(modifier = Modifier
                        .fillMaxSize()
                        .height(200.dp),
                        contentAlignment = Alignment.Center
                    ){
                        CircularProgressIndicator()
                    }
                }else{
                    ListItems(items = Popular, viewModel = viewModel)
                }
            }
        }

        BottomMenu(
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(bottomMenu) {
                    bottom.linkTo(parent.bottom)
                }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure logout?") },
            confirmButton = {
                Text(
                    "Logout",
                    color = Color.Red,
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable {
                            val sharedPref = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                            sharedPref.edit().clear().apply()

                            val intent = Intent(context, LoginActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                            context.startActivity(intent)
                            showLogoutDialog = false
                        }
                )
            },
            dismissButton = {
                Text(
                    "Cancel",
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable { showLogoutDialog = false }
                )
            }
        )
    }


}



@Composable
fun CategoryList(categories: SnapshotStateList<CategoryModel>) {
    var selectedIndex by remember { mutableStateOf(-1) }
    val context = LocalContext.current

    LazyRow(modifier = Modifier
        .fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(start = 16.dp, end=16.dp)
    ) {
        items(categories.size) {index->
            CategoryItem(item = categories[index]
                , isSelected = selectedIndex==index,
                onItemClick = {
                    selectedIndex=index
                    Handler(Looper.getMainLooper()).postDelayed({
                        val intent=Intent(context, ListItemsActivity::class.java).apply {
                            putExtra("id", categories[index].id.toString())
                            putExtra("title", categories[index].title)
                        }
                        startActivity(context, intent, null)
                    },500)
                }
            )
        }
    }
}

@Composable
fun CategoryItem(item: CategoryModel, isSelected: Boolean, onItemClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable { onItemClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(if (isSelected) 60.dp else 50.dp)
                .clip(CircleShape)
                .border(2.dp, if (isSelected) colorResource(R.color.veryLightBrown) else colorResource(R.color.white), CircleShape) // đường viền mỏng 2dp
                .background(Color.White), // nền trắng bên trong
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = item.picUrl,
                contentDescription = item.title,
                modifier = Modifier
                    .size(if (isSelected) 50.dp else 40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = item.title,
            color = colorResource(R.color.darkBrown),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}




@Composable
fun SectionTitle(title: String, actionText: String, onActionClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Color.Black,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = actionText,
            color = colorResource(R.color.darkBrown),
            modifier = Modifier.clickable { onActionClick() }
        )
    }
}



@OptIn(ExperimentalPagerApi::class)
@Composable
fun Banners(banners: List<SliderModel>) {
    AutoSlidingCarousel(banners = banners)
}

@OptIn(ExperimentalPagerApi::class)
@Composable
fun AutoSlidingCarousel(
    modifier: Modifier = Modifier.padding(top = 16.dp),
    pagerState: PagerState = remember { PagerState() },
    banners: List<SliderModel>
) {

    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

    Column(modifier = modifier.fillMaxSize()) {
        HorizontalPager(
            count = banners.size,
            state = pagerState
        ) { page ->
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(banners[page].url)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 8.dp)
                    .height(160.dp)
                    .clip(RoundedCornerShape(20.dp))
            )

        }

        DotIndicator(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .align(Alignment.CenterHorizontally),
            totalDots = banners.size,
            selectedIndex = if (isDragged) pagerState.currentPage else pagerState.currentPage,
            dotSize = 8.dp
        )
    }
}

@Composable
fun DotIndicator(
    modifier: Modifier = Modifier,
    totalDots: Int,
    selectedIndex: Int,
    selectedColor: Color = colorResource(R.color.darkBrown),
    unselectedColor: Color = colorResource(R.color.grey),
    dotSize: Dp
) {
    LazyRow(
        modifier = modifier.wrapContentSize()
    ) {
        items(totalDots) { index ->
            IndicatorDot(
                color = if (index == selectedIndex) selectedColor else unselectedColor,
                size = dotSize
            )
            if (index != totalDots - 1) {
                Spacer(modifier = Modifier.padding(horizontal = 2.dp))
            }
        }
    }
}

@Composable
fun IndicatorDot(
    modifier: Modifier = Modifier,
    size: Dp,
    color: Color
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun BottomMenu(modifier: Modifier) {
    val context = LocalContext.current
    Row(
        modifier = modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 32.dp)
            .background(
                colorResource(R.color.darkBrown),
                shape = RoundedCornerShape(10.dp)
            ),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        BottomMenuItem(
            icon = painterResource(R.drawable.btn_1),
            text = "Explorer",
            onItemClick = {
                val intent = Intent(context, ListItemsActivity::class.java).apply {
                    putExtra("isAll", true)
                    putExtra("title", "All Products")
                }
                context.startActivity(intent)
            }
        )

        BottomMenuItem(
            icon = painterResource(R.drawable.btn_2),
            text = "Cart",
            onItemClick = {
                val intent = Intent(context, CartActivity::class.java)
                context.startActivity(intent)
            }
        )

        BottomMenuItem(
            icon = painterResource(R.drawable.btn_4),
            text = "Orders",
            onItemClick = {
                val intent = Intent(context, CheckoutActivity::class.java)
                context.startActivity(intent)
            }
        )

        BottomMenuItem(
            icon = painterResource(R.drawable.btn_3),
            text = "Favorite",
            onItemClick = {
                val intent = Intent(context, FavoriteActivity::class.java)
                context.startActivity(intent)
            }
        )
        BottomMenuItem(
            icon = painterResource(R.drawable.btn_5),
            text = "Profile",
            onItemClick = {
                val intent = Intent(context, AccountActivity::class.java)
                context.startActivity(intent)
            }
        )
    }
}


@Composable
fun BottomMenuItem(icon:Painter, text:String, onItemClick: (() -> Unit)?= null){
    Column(modifier = Modifier
        .height(70.dp)
        .clickable { onItemClick?.invoke()}
        .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
        Icon(icon, contentDescription = text, tint = Color.White)
        Spacer(modifier = Modifier.padding(vertical = 4.dp))
        Text(text, color = Color.White, fontSize = 10.sp)
    }
}


