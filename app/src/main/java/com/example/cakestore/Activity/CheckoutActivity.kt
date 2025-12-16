package com.example.cakestore.Activity

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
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
import androidx.constraintlayout.compose.ConstraintLayout
import com.example.cakestore.Model.OrderDetailModel
import com.example.cakestore.ViewModel.MainViewModel
import androidx.compose.runtime.livedata.observeAsState
import coil.compose.rememberAsyncImagePainter
import com.example.cakestore.R   // ✅ R CỦA APP


class CheckoutActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CheckoutScreen {
                finish()
            }
        }
    }
}

@Composable
fun CheckoutScreen(
    viewModel: MainViewModel = remember { MainViewModel() },
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val orders by viewModel.orders.observeAsState(emptyList())
    val orderDetailsMap = remember { mutableStateMapOf<String, List<OrderDetailModel>>() }
    val expandedOrders = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(Unit) {
        val sharedPref = context.getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val userId = sharedPref.getString("userId", null)
        userId?.let { viewModel.getOrdersByUser(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        ConstraintLayout(modifier = Modifier.padding(top = 36.dp)) {
            val (backBtn, titleText) = createRefs()

            Text(
                text = "Your Orders",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .constrainAs(titleText) { centerTo(parent) }
            )

            Image(
                painter = painterResource(id = R.drawable.back),
                contentDescription = "Back",
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onBackClick() }
                    .constrainAs(backBtn) {
                        start.linkTo(parent.start)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (orders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("You have no orders yet.", fontSize = 18.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(orders) { order ->
                    val isExpanded = expandedOrders[order.orderId] ?: false

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F0F0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedOrders[order.orderId] = !isExpanded
                                if (!orderDetailsMap.containsKey(order.orderId)) {
                                    viewModel.getOrderDetailsByOrderId(order.orderId) {
                                        orderDetailsMap[order.orderId] = it
                                    }
                                }
                            }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Order ID: ${order.orderId}", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text("Date: ${order.orderDate}", fontSize = 15.sp)
                            Text("Status: ${order.status}", fontSize = 15.sp)
                            Text("Total: $${order.totalPrice}", fontSize = 15.sp)

                            AnimatedVisibility(visible = isExpanded) {
                                Column {
                                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                                    Text("Order Details:", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)

                                    val details = orderDetailsMap[order.orderId]
                                    if (details == null) {
                                        CircularProgressIndicator(
                                            modifier = Modifier
                                                .padding(top = 8.dp)
                                                .size(24.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        details.forEach { detail ->
                                            var itemImage by remember { mutableStateOf<String?>(null) }
                                            var itemName by remember { mutableStateOf("Loading...") }

                                            LaunchedEffect(detail.itemId) {
                                                viewModel.getItemById(detail.itemId) { item ->
                                                    itemImage = item?.picUrl?.getOrNull(0)
                                                    itemName = item?.title ?: "Unknown"
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (itemImage != null) {
                                                    Image(
                                                        painter = rememberAsyncImagePainter(model = itemImage),
                                                        contentDescription = null,
                                                        modifier = Modifier
                                                            .size(64.dp)
                                                            .padding(end = 12.dp)
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(64.dp)
                                                            .padding(end = 12.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(20.dp),
                                                            strokeWidth = 2.dp,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                }

                                                Column {
                                                    Text(itemName, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                                                    Text("Quantity: ${detail.quantity}", fontSize = 14.sp)
                                                    Text("Price: $${detail.price}", fontSize = 14.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    ConstraintLayout {
        val (bottomMenu) = createRefs()

        BottomMenu(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 820.dp)
                .constrainAs(bottomMenu) {
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        )
    }
}
