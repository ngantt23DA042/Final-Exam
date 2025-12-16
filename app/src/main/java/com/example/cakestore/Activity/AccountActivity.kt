package com.example.cakestore.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.example.cakestore.R
import com.example.cakestore.ViewModel.MainViewModel

class AccountActivity : BaseActivity() {
    private val viewModel by viewModels<MainViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val userId = sharedPref.getString("userId", null)

        userId?.let {
            viewModel.loadUser(it)
        }

        setContent {
            AccountScreen(viewModel = viewModel) {
                finish()
            }
        }
    }
}

@Composable
fun AccountScreen(
    viewModel: MainViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val user by viewModel.user.observeAsState()

    var email by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var isEditing by remember { mutableStateOf(false) }

    LaunchedEffect(user) {
        user?.let {
            email = it.email
            address = it.address
            phone = it.phone
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
    ) {
        Header(onBackClick)

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(visible = user != null) {
            user?.let {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    // Avatar giả lập
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.CenterHorizontally)
                            .background(colorResource(R.color.grey), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar",
                            tint = colorResource(R.color.darkBrown),
                            modifier = Modifier.size(60.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isEditing) {
                        EditableInfoCard(icon = Icons.Default.Email, label = "Email", text = email, onValueChange = { email = it })
                        EditableInfoCard(
                            icon = Icons.Default.Lock,
                            label = "Current Password",
                            text = currentPassword,
                            onValueChange = { currentPassword = it },
                            isPassword = true
                        )

                        EditableInfoCard(
                            icon = Icons.Default.Lock,
                            label = "New Password",
                            text = newPassword,
                            onValueChange = { newPassword = it },
                            isPassword = true
                        )

                        EditableInfoCard(
                            icon = Icons.Default.Lock,
                            label = "Confirm New Password",
                            text = confirmNewPassword,
                            onValueChange = { confirmNewPassword = it },
                            isPassword = true
                        )

                        EditableInfoCard(icon = Icons.Default.Home, label = "Address", text = address, onValueChange = { address = it })
                        EditableInfoCard(icon = Icons.Default.Phone, label = "Phone", text = phone, onValueChange = { phone = it })

                        Button(
                            onClick = {
                                if (currentPassword != user?.password) {
                                    Toast.makeText(context, "Current password is incorrect", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (newPassword != confirmNewPassword) {
                                    Toast.makeText(context, "New passwords do not match", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                val updatedUser = user?.copy(
                                    email = email,
                                    password = newPassword,
                                    address = address,
                                    phone = phone
                                )
                                updatedUser?.let {
                                    viewModel.updateUser(it)
                                    Toast.makeText(context, "Information updated", Toast.LENGTH_SHORT).show()
                                    isEditing = false

                                    currentPassword = ""
                                    newPassword = ""
                                    confirmNewPassword = ""
                                }
                            },
                            modifier = Modifier
                                .padding(top = 16.dp)
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.darkBrown))
                        ) {
                            Text(text = "Save Changes", color = Color.White, fontSize = 16.sp)
                        }

                    } else {
                        DisplayInfoCard(icon = Icons.Default.Email, label = "Email", value = email)
                        DisplayInfoCard(icon = Icons.Default.Home, label = "Address", value = address)
                        DisplayInfoCard(icon = Icons.Default.Phone, label = "Phone", value = phone)

                        Button(
                            onClick = { isEditing = true },
                            modifier = Modifier
                                .padding(top = 16.dp)
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.darkBrown))
                        ) {
                            Text(text = "Edit Information", color = Color.White, fontSize = 16.sp)
                        }
                    }



                }
            }
        }

        if (user == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 32.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                CircularProgressIndicator(color = colorResource(id = R.color.darkBrown))
            }
        }
    }
}

@Composable
fun Header(onBackClick: () -> Unit) {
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
            text = "Your Account",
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
}


@Composable
fun EditableInfoCard(
    icon: ImageVector,
    label: String,
    text: String,
    onValueChange: (String) -> Unit,
    isPassword: Boolean = false
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colorResource(R.color.darkBrown),
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            androidx.compose.material3.OutlinedTextField(
                value = text,
                onValueChange = onValueChange,
                singleLine = true,
                shape = RoundedCornerShape(12.dp), // Bo góc
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp), // Kích thước chữ
                visualTransformation = if (isPassword)
                    androidx.compose.ui.text.input.PasswordVisualTransformation()
                else
                    androidx.compose.ui.text.input.VisualTransformation.None,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorResource(R.color.darkBrown),
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = colorResource(R.color.darkBrown),
                    focusedLabelColor = colorResource(R.color.darkBrown)
                )
            )
        }
    }

}

@Composable
fun DisplayInfoCard(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colorResource(R.color.darkBrown),
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(text = value, fontSize = 16.sp, color = Color.DarkGray)
        }
    }
}
