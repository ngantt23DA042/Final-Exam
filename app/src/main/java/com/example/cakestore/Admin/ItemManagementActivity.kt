package com.example.cakestore.Admin

import android.os.Bundle
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberImagePainter
import com.example.cakestore.Admin.ViewModel.ItemsViewModel
import com.example.cakestore.Model.ItemsModel

class ItemManagementActivity : AppCompatActivity() {
    private val viewModel = ItemsViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ItemManagementScreen(viewModel)
        }
    }
}

@Composable
fun ItemManagementScreen(viewModel: ItemsViewModel) {
    val itemList by viewModel.items.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }
    var currentItem by remember { mutableStateOf<ItemsModel?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchItems()
    }

    Scaffold(
        topBar = {
            Surface(
                color = Color(0xFFFFF8E1), // Nền vàng nhạt
                elevation = AppBarDefaults.TopAppBarElevation
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .padding(WindowInsets.statusBars.asPaddingValues()),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
                        IconButton(onClick = { backDispatcher?.onBackPressed() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Quay lại", tint = Color.Black)
                        }

                        Text(
                            text = "Manage Products",
                            style = MaterialTheme.typography.h6.copy(fontWeight = FontWeight.Bold),
                            color = Color.Black
                        )
                    }
                }
            }
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    currentItem = null
                    isEditMode = false
                    showDialog = true
                },
                backgroundColor = Color(0xFFFFC107) // Màu vàng đậm cho nút
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Thêm sản phẩm", tint = Color.Black)
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            items(itemList) { item ->
                ItemCard(item, viewModel,
                    onEdit = {
                        currentItem = it
                        isEditMode = true
                        showDialog = true
                    }
                )
            }
        }

        if (showDialog) {
            AddOrEditItemDialog(
                item = currentItem,
                isEdit = isEditMode,
                onDismiss = { showDialog = false },
                onSave = { item ->
                    if (isEditMode) {
                        viewModel.updateItem(item) { success -> showDialog = false }
                    } else {
                        viewModel.addNewItem(item) { success -> showDialog = false }
                    }
                }
            )
        }
    }
}

@Composable
fun ItemCard(item: ItemsModel, viewModel: ItemsViewModel, onEdit: (ItemsModel) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = 4.dp
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Image(
                painter = rememberImagePainter(data = item.picUrl.firstOrNull()),
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp) // Ảnh nhỏ lại
                    .padding(end = 16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.title, style = MaterialTheme.typography.h6)
                Text(text = "Giá: \$${item.price}", style = MaterialTheme.typography.body1)
                Text(text = "Mô tả: ${item.description}", maxLines = 2)
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Nút sửa với màu vàng
                IconButton(onClick = { onEdit(item) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Update", tint = Color(0xFFFFC107))
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Nút xóa với màu vàng
                IconButton(onClick = {
                    viewModel.deleteItem(item) { success -> }
                }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFFC107))
                }
            }
        }
    }
}

@Composable
fun AddOrEditItemDialog(
    item: ItemsModel?,
    isEdit: Boolean,
    onDismiss: () -> Unit,
    onSave: (ItemsModel) -> Unit
) {
    var title by remember { mutableStateOf(item?.title ?: "") }
    var price by remember { mutableStateOf(item?.price?.toString() ?: "") }
    var categoryId by remember { mutableStateOf(item?.categoryId?.toString() ?: "") }
    var description by remember { mutableStateOf(item?.description ?: "") }
    var imageUrl by remember { mutableStateOf(item?.picUrl?.firstOrNull() ?: "") }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text(if (isEdit) "Update Product" else "Add Product") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") }
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price") }
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") }
                )
                OutlinedTextField(
                    value = categoryId,
                    onValueChange = { categoryId = it },
                    label = { Text("Category ID") }
                )
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Image URL") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newItem = ItemsModel(
                        itemId = item?.itemId ?: System.currentTimeMillis().toString(),
                        title = title,
                        price = price.toDoubleOrNull() ?: 0.0,
                        categoryId = categoryId,
                        description = description,
                        picUrl = listOf(imageUrl)
                    )
                    onSave(newItem)
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFFFC107)) // Màu vàng đậm cho button
            ) {
                Text("Save", color = Color.Black) // Chữ màu đen
            }
        },
        dismissButton = {
            OutlinedButton(onClick = { onDismiss() }) {
                Text("Cancel")
            }
        }
    )
}
