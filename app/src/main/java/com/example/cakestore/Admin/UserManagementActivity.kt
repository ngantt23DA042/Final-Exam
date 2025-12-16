package com.example.cakestore.Admin

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.appcompat.app.AppCompatActivity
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
import com.example.cakestore.Admin.ViewModel.UsersViewModel
import com.example.cakestore.Model.UserModel
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

class UserManagementActivity : AppCompatActivity() {
    private val viewModel = UsersViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UserManagementScreen(viewModel = viewModel)
        }
    }
}

@Composable
fun UserManagementScreen(viewModel: UsersViewModel) {
    val users by remember { mutableStateOf(viewModel.users) }

    var showDialog by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf<UserModel?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchUsers()
    }

    Scaffold(
        topBar = {
            Surface(
                color = Color(0xFFFFF8E1), // Light Yellow Background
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
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                        }

                        Text(
                            text = "Manage Users",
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
                    currentUser = null
                    isEditMode = false
                    showDialog = true
                },
                backgroundColor = Color(0xFFFFC107) // Gold Color for Floating Button
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.Black)
            }
        }
    ) { paddingValues ->

        LazyColumn(modifier = Modifier
            .padding(paddingValues)
            .padding(16.dp)) {

            items(users) { user ->
                UserCard(
                    user = user,
                    onEdit = {
                        currentUser = it
                        isEditMode = true
                        showDialog = true
                    },
                    onDelete = {
                        viewModel.deleteUser(user.userId) {}
                    }
                )
            }
        }

        if (showDialog) {
            AddOrEditUserDialog(
                user = currentUser,
                isEdit = isEditMode,
                onDismiss = { showDialog = false },
                onSave = { user ->
                    if (isEditMode) {
                        viewModel.updateUser(user) { showDialog = false }
                    } else {
                        viewModel.addUser(user) { showDialog = false }
                    }
                }
            )
        }
    }
}

@Composable
fun UserCard(user: UserModel, onEdit: (UserModel) -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = 4.dp
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = user.email, style = MaterialTheme.typography.h6)
                Text(text = user.phone, style = MaterialTheme.typography.body2)
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Edit Button with Gold Color
                IconButton(onClick = { onEdit(user) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFFFFC107))
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Delete Button with Gold Color
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFFC107))
                }
            }
        }
    }
}

@Composable
fun AddOrEditUserDialog(
    user: UserModel?,
    isEdit: Boolean,
    onDismiss: () -> Unit,
    onSave: (UserModel) -> Unit
) {
    var email by remember { mutableStateOf(user?.email ?: "") }
    var phone by remember { mutableStateOf(user?.phone ?: "") }
    var address by remember { mutableStateOf(user?.address ?: "") }
    var roleId by remember { mutableStateOf(user?.roleId ?: 2) } // Default to role 2

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Edit User" else "Add User") },
        text = {
            Column {
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") })
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") })
                OutlinedTextField(value = roleId.toString(), onValueChange = { roleId = it.toIntOrNull() ?: 2 }, label = { Text("Role ID") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isEdit && user?.userId == null) {
                        return@Button
                    }

                    val userId = if (isEdit) user!!.userId else System.currentTimeMillis().hashCode().toString()

                    val newUser = UserModel(
                        userId = userId,
                        email = email,
                        phone = phone,
                        address = address,
                        roleId = roleId
                    )
                    onSave(newUser)
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFFFC107)) // Gold Button Color
            ) {
                Text("Save", color = Color.Black)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Black)

            }
        }
    )
}
