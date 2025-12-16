package com.example.cakestore.Admin

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.rememberImagePainter
import com.example.cakestore.Admin.ViewModel.CategoriesViewModel
import com.example.cakestore.Model.CategoryModel
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight


class CategoryManagementActivity : AppCompatActivity() {
    private val viewModel = CategoriesViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CategoryManagementScreen(viewModel = viewModel)
        }
    }
}


@Composable
fun CategoryManagementScreen(viewModel: CategoriesViewModel) {
    val categories by viewModel.categories.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }
    var currentCategory by remember { mutableStateOf<CategoryModel?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchCategories()
    }

    Scaffold(
        topBar = {
            Surface(
                color = Color(0xFFFFF8E1), // Nền vàng nhạt giống với Admin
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
                            text = "Manage Categories",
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
                    currentCategory = null
                    isEditMode = false
                    showDialog = true
                },
                backgroundColor = Color(0xFFFFC107), // Màu vàng đậm cho nút
                modifier = Modifier.padding(bottom = 80.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm danh mục", tint = Color.Black)
            }
        }
    ) { padding ->

        LazyColumn(modifier = Modifier
            .padding(padding)
            .padding(16.dp)) {

            items(categories) { category ->
                CategoryCard(
                    category = category,
                    onEdit = {
                        currentCategory = it
                        isEditMode = true
                        showDialog = true
                    },
                    onDelete = {
                        viewModel.deleteCategory(category.id) {}
                    }
                )
            }
        }

        if (showDialog) {
            AddOrEditCategoryDialog(
                category = currentCategory,
                isEdit = isEditMode,
                onDismiss = { showDialog = false },
                onSave = { category ->
                    if (isEditMode) {
                        viewModel.updateCategory(category) { showDialog = false }
                    } else {
                        viewModel.addCategory(category) { showDialog = false }
                    }
                }
            )
        }
    }
}

@Composable
fun CategoryCard(category: CategoryModel, onEdit: (CategoryModel) -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = 4.dp
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            // Ảnh nhỏ lại (80dp)
            Image(
                painter = rememberImagePainter(category.picUrl),
                contentDescription = null,
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = category.title, style = MaterialTheme.typography.h6)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Nút chỉnh sửa với màu vàng đậm, chữ đen
                IconButton(onClick = { onEdit(category) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Update", tint = Color(0xFFFFC107)) // Màu vàng
                }
                // Nút xóa với màu vàng đậm, chữ đen
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFFC107)) // Màu vàng
                }
            }
        }
    }
}

@Composable
fun AddOrEditCategoryDialog(
    category: CategoryModel?,
    isEdit: Boolean,
    onDismiss: () -> Unit,
    onSave: (CategoryModel) -> Unit
) {
    var title by remember { mutableStateOf(category?.title ?: "") }
    var imageUrl by remember { mutableStateOf(category?.picUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Update Category" else "Add Category") },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image URL") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newCategory = CategoryModel(
                        id = category?.id ?: System.currentTimeMillis().hashCode(),
                        title = title,
                        picUrl = imageUrl
                    )
                    onSave(newCategory)
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFFFC107)) // Màu vàng đậm cho button
            ) {
                Text("Save", color = Color.Black) // Chữ màu đen
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
