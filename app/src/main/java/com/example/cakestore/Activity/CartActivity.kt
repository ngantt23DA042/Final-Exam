package com.example.cakestore.Activity

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.core.app.NotificationCompat
import coil.compose.rememberAsyncImagePainter
import com.example.project1762.Helper.ChangeNumberItemsListener
import com.example.project1762.Helper.ManagmentCart
import com.example.cakestore.Model.ItemsModel
import com.example.cakestore.Model.OrderDetailModel
import com.example.cakestore.Model.OrderModel
import com.example.cakestore.ViewModel.MainViewModel
import com.google.firebase.database.FirebaseDatabase
import java.time.Instant
import com.example.cakestore.R   // ✅ R CỦA APP


class CartActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CartScreen(ManagmentCart(this)) {
                finish()
            }
        }
    }
}

fun calculatorCart(managmentCart: ManagmentCart, tax: MutableState<Double>) {
    val percentTax = 0.02
    tax.value = Math.round(managmentCart.getTotalFee() * percentTax * 100) / 100.0
}

@Composable
private fun CartScreen(
    managmentCart: ManagmentCart = ManagmentCart(LocalContext.current),
    onBackClick: () -> Unit
) {
    val cartItems = remember { mutableStateOf(listOf<ItemsModel>()) }
    val tax = remember { mutableStateOf(0.0) }

    LaunchedEffect(Unit) {
        cartItems.value = managmentCart.getListCart().map { it.copy() }
        calculatorCart(managmentCart, tax)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ConstraintLayout(
            modifier = Modifier.padding(top = 36.dp)
        ) {
            val (backBtn, cartTxt) = createRefs()

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .constrainAs(cartTxt) {
                        centerTo(parent)
                    },
                text = "Your Cart",
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp
            )
            Image(
                painter = painterResource(R.drawable.back),
                contentDescription = null,
                modifier = Modifier
                    .clickable { onBackClick() }
                    .constrainAs(backBtn) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                    }
            )
        }

        if (cartItems.value.isEmpty()) {
            Text(
                text = "Cart Is Empty",
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            CartList(
                cartItems = ArrayList(cartItems.value),
                managmentCart = managmentCart
            ) {
                cartItems.value = managmentCart.getListCart().map { it.copy() }
                calculatorCart(managmentCart, tax)
            }
            CartSummary(
                itemTotal = managmentCart.getTotalFee(),
                tax = tax.value,
                delivery = 10.0,
                managmentCart = managmentCart,
                onOrderSuccess = {
                    cartItems.value = emptyList()
                }
            )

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

@Composable
fun CartSummary(
    itemTotal: Double,
    tax: Double,
    delivery: Double,
    managmentCart: ManagmentCart,
    onOrderSuccess: () -> Unit
) {
    val total = itemTotal + tax + delivery
    val context = LocalContext.current
    val viewModel = remember { MainViewModel() }

    val showDialog = remember { mutableStateOf(false) }
    val selectedPayment = remember { mutableStateOf("COD") } // COD = Cash on Delivery

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    ) {
        SummaryRow("Item Total:", "$$itemTotal")
        SummaryRow("Tax:", "$$tax")
        SummaryRow("Delivery:", "$$delivery")
        SummaryRow("Total:", "$$total")

        Button(
            onClick = {
                showDialog.value = true
            },
            modifier = Modifier.align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.darkBrown))
        ) {
            Text("Check Out", fontSize = 18.sp, color = Color.White)
        }

        if (showDialog.value) {
            AlertDialog(
                onDismissRequest = { showDialog.value = false },
                confirmButton = {
                    TextButton(onClick = {
                        showDialog.value = false

                        val sharedPref = context.getSharedPreferences("UserPrefs", MODE_PRIVATE)
                        val userId = sharedPref.getString("userId", null)
                        val userEmail = sharedPref.getString("email", null)

                        if (userId == null) {
                            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                            return@TextButton
                        }

                        val order = OrderModel(
                            orderDate = Instant.now().toString(),
                            status = "Pending",
                            totalPrice = total,
                            userId = userId,
                            paymentMethod = selectedPayment.value
                        )

                        viewModel.addOrder(order) { success, orderId ->
                            if (success && orderId != null) {
                                val notifyPref = context.getSharedPreferences("Notifications", MODE_PRIVATE)
                                val oldList = notifyPref.getStringSet("list", mutableSetOf()) ?: mutableSetOf()

                                oldList.add(
                                    "🛒 Order placed successfully\n" +
                                            "Total: $$total\n" +
                                            "Date: ${order.orderDate}"
                                )

                                notifyPref.edit().putStringSet("list", oldList).apply()



                                managmentCart.clearCart()
                                showOrderSuccessNotification(context, total)

                                // Gửi mail xác nhận đơn hàng
                                if (userEmail != null) {
                                    val emailIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "message/rfc822"
                                        putExtra(Intent.EXTRA_EMAIL, arrayOf(userEmail))
                                        putExtra(Intent.EXTRA_SUBJECT, "Confirm your order\n")
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Thank you for your order!\n\n\n" +
                                                    "Total: $$total\n" +
                                                    "Payment method\n: ${selectedPayment.value}\n" +
                                                    "Status: Pending\n" +
                                                    "Date: ${order.orderDate}"
                                        )
                                    }
                                    try {
                                        context.startActivity(Intent.createChooser(emailIntent, "Send email via\n..."))
                                    } catch (ex: ActivityNotFoundException) {
                                        Toast.makeText(context, "No email application installed", Toast.LENGTH_SHORT).show()
                                    }
                                }

                                onOrderSuccess()
                                context.startActivity(Intent(context, CheckoutActivity::class.java))
                            } else {
                                Toast.makeText(context, "Checkout failed", Toast.LENGTH_SHORT).show()
                            }
                        }

                    }) {
                        Text("Confirm")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog.value = false }) {
                        Text("Cancel")
                    }
                },
                title = { Text("Payment confirmation\n") },
                text = {
                    Column {
                        Text("Please select payment method:\n")
                        Spacer(modifier = Modifier.height(8.dp))
                        PaymentOption("COD", "Cash on Delivery", selectedPayment)
                        PaymentOption("Wallet", "Electronic wallet", selectedPayment)
                        PaymentOption("Bank", "Bank card", selectedPayment)
                    }
                }
            )
        }
    }
}

fun showOrderSuccessNotification(context: Context, total: Double) {
    val channelId = "order_channel"

    val manager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Order Notification",
            NotificationManager.IMPORTANCE_HIGH
        )
        manager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle("Order placed successfully 🎉")
        .setContentText("Total amount: $$total")
        .setAutoCancel(true)
        .build()

    manager.notify(1, notification)
}


@Composable
fun PaymentOption(value: String, label: String, selected: MutableState<String>) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { selected.value = value }
            .padding(vertical = 4.dp)
    ) {
        RadioButton(
            selected = selected.value == value,
            onClick = { selected.value = value }
        )
        Text(text = label, modifier = Modifier.padding(start = 8.dp))
    }
}



@Composable
fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.SemiBold,
            color = colorResource(R.color.darkBrown)
        )
        Text(
            text = value,
            color = Color.Black
        )
    }
}

@Composable
fun CartList(
    cartItems: ArrayList<ItemsModel>,
    managmentCart: ManagmentCart,
    onItemChange: () -> Unit
) {
    LazyColumn(Modifier.padding(top = 16.dp)) {
        items(cartItems, key = { it.title }) { item ->
            CartItem(cartItems, item, managmentCart, onItemChange)
        }
    }
}




@Composable
fun CartItem(
    cartItems: ArrayList<ItemsModel>,
    item: ItemsModel,
    managmentCart: ManagmentCart,
    onItemChange: () -> Unit
) {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        val (pic, titleTxt, feeEachTime, totalTxt, Quantity, deleteBtn) = createRefs()

        Image(
            painter = rememberAsyncImagePainter(item.picUrl[0]),
            contentDescription = null,
            modifier = Modifier
                .size(90.dp)
                .background(
                    colorResource(R.color.grey),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(8.dp)
                .constrainAs(pic) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        )

        Text(
            text = item.title,
            modifier = Modifier
                .constrainAs(titleTxt) {
                    start.linkTo(pic.end)
                    top.linkTo(pic.top)
                }
                .padding(start = 8.dp, top = 8.dp)
        )

        Text(
            text = "$${item.price}",
            color = colorResource(R.color.darkBrown),
            modifier = Modifier
                .constrainAs(feeEachTime) {
                    start.linkTo(titleTxt.start)
                    top.linkTo(titleTxt.bottom)
                }
                .padding(start = 8.dp, top = 8.dp)
        )

        Text(
            text = "$${item.numberInCart * item.price}",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .constrainAs(totalTxt) {
                    start.linkTo(titleTxt.start)
                    bottom.linkTo(pic.bottom)
                }
                .padding(start = 8.dp)
        )

        Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = "Delete",
            tint = Color.Gray,
            modifier = Modifier
                .size(50.dp)
                .clickable {
                    val index = cartItems.indexOf(item)
                    if (index != -1) {
                        managmentCart.removeItem(cartItems, index)
                        onItemChange()
                    }
                }
                .constrainAs(deleteBtn) {
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                }
                .padding(4.dp)
        )


        ConstraintLayout(
            modifier = Modifier
                .width(100.dp)
                .constrainAs(Quantity) {
                    end.linkTo(parent.end)
                    bottom.linkTo(parent.bottom)
                }
                .background(
                    colorResource(R.color.grey),
                    shape = RoundedCornerShape(100.dp)
                )
        ) {
            val (plusCartBtn, minusCartBtn, numberItemText) = createRefs()

            Text(
                text = item.numberInCart.toString(),
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.constrainAs(numberItemText) {
                    end.linkTo(parent.end)
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
            )

            Box(
                modifier = Modifier
                    .padding(2.dp)
                    .size(28.dp)
                    .background(
                        color = colorResource(id = R.color.darkBrown),
                        shape = RoundedCornerShape(100.dp)
                    )
                    .constrainAs(plusCartBtn) {
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                    .clickable {
                        managmentCart.plusItem(
                            cartItems,
                            cartItems.indexOf(item),
                            object : ChangeNumberItemsListener {
                                override fun onChanged() {
                                    onItemChange()
                                }
                            }
                        )
                    }
            ) {
                Text(
                    text = "+",
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center),
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .padding(2.dp)
                    .size(28.dp)
                    .background(
                        colorResource(R.color.white),
                        shape = RoundedCornerShape(100.dp)
                    )
                    .constrainAs(minusCartBtn) {
                        start.linkTo(parent.start)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                    .clickable {
                        val itemIndex = cartItems.indexOf(item)
                        if (itemIndex != -1) {
                            managmentCart.minusItem(
                                cartItems,
                                itemIndex,
                                object : ChangeNumberItemsListener {
                                    override fun onChanged() {
                                        onItemChange()
                                    }
                                }
                            )
                        }
                    }
            ) {
                Text(
                    text = "-",
                    color = colorResource(R.color.darkBrown),
                    modifier = Modifier.align(Alignment.Center),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
