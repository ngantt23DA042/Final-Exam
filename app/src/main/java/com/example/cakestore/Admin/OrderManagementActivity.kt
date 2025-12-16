package com.example.cakestore.Admin

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.cakestore.Admin.ViewModel.OrderDetailViewModel
import com.example.cakestore.Admin.ViewModel.OrdersViewModel
import com.example.cakestore.Admin.ViewModel.ItemsViewModel
import com.example.cakestore.Model.OrderModel

class OrderManagementActivity : AppCompatActivity() {
    private val viewModel = OrdersViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OrderManagementScreen(viewModel)
        }
    }
}
@Composable
fun OrderManagementScreen(viewModel: OrdersViewModel) {
    val orders by viewModel.orders.collectAsState()
    val detailViewModel = remember { OrderDetailViewModel() }
    val itemViewModel = remember { ItemsViewModel() }

    val orderDetails by detailViewModel.orderDetail.collectAsState()
    val items by itemViewModel.items.collectAsState()

    var selectedOrderId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchOrders()
        detailViewModel.fetchOrderDetail()
        itemViewModel.fetchItems()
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
                        val backDispatcher =
                            LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
                        IconButton(onClick = { backDispatcher?.onBackPressed() }) {
                            Icon(
                                Icons.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.Black
                            )
                        }

                        Text(
                            text = "Manage Orders",
                            style = MaterialTheme.typography.h6,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            items(orders) { order ->
                OrderCard(
                    order = order,
                    onDelete = { viewModel.deleteOrder(order.orderId) {} },
                    onUpdateStatus = { newStatus ->
                        viewModel.updateOrderStatus(
                            order.orderId,
                            newStatus
                        ) {}
                    },
                    onViewDetails = { selectedOrderId = it }
                )
            }
        }

        selectedOrderId?.let { orderId ->
            val filteredDetails = orderDetails.filter { it.orderId == orderId }

            val itemMap = remember(items) {
                items.associateBy { it.itemId }
            }

            AlertDialog(
                onDismissRequest = { selectedOrderId = null },
                title = { Text("Order Detail $orderId") },
                text = {
                    Column(modifier = Modifier.heightIn(max = 400.dp)) {
                        if (filteredDetails.isEmpty()) {
                            Text("Don't have order detail")
                        } else {
                            filteredDetails.forEach { detail ->
                                val item = itemMap[detail.itemId]
                                val itemName = item?.title ?: "Unknown Item"
                                val itemImage = item?.picUrl?.firstOrNull()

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
                                                color = MaterialTheme.colors.primary
                                            )
                                        }
                                    }

                                    Column {
                                        Text("Item ID: ${detail.itemId}", color = Color.Gray, fontSize = 12.sp)
                                        Text(itemName, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
                                        Text("Quantity: ${detail.quantity}")
                                        Text("Price: \$${detail.price}")
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { selectedOrderId = null }) {
                        Text("Exit")
                    }
                }
            )
        }
    }
}
@Composable
fun OrderCard(
    order: OrderModel,
    onDelete: () -> Unit,
    onUpdateStatus: (String) -> Unit,
    onViewDetails: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Order ID: ${order.orderId}", style = MaterialTheme.typography.subtitle1)
            Text("Date: ${order.orderDate}")
            Text("Status: ${order.status}")
            Text("Payment method: ${order.paymentMethod}")
            Text("Total: \$${order.totalPrice}")

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onUpdateStatus("Done") },
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFFFC107))
                ) {
                    Icon(Icons.Filled.Done, contentDescription = "Update", tint = Color.Black)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Update", color = Color.Black)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFFFC107))
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color.Black)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete", color = Color.Black)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { onViewDetails(order.orderId) },
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFFFC107))
                ) {
                    Text("Detail", color = Color.Black)
                }
            }
        }
    }
}
