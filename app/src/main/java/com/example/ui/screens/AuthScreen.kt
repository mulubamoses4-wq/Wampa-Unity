package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.Roles
import com.example.ui.theme.WampaDeepEmerald
import com.example.ui.theme.WampaGold
import com.example.ui.theme.WampaMintTint
import com.example.ui.theme.WampaTealPrimary

@Composable
fun AuthScreen(
    errorMessage: String?,
    onClearError: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (name: String, email: String, password: String, phone: String, birthday: String, role: String) -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("admin@wampa.unity") }
    var password by remember { mutableStateOf("admin123") }
    var showPassword by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var birthday by remember { mutableStateOf("08-22") }
    var chosenRole by remember { mutableStateOf(Roles.MEMBER) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WampaDeepEmerald, WampaTealPrimary, MaterialTheme.colorScheme.background),
                    startY = 0f,
                    endY = 900f
                )
            )
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            // Brand emblem
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = R.drawable.app_icon_fg,
                    contentDescription = "Wampa Unity Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Wampa Unity",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Text(
                text = "Save Together • Celebrate Together • Thrive Together",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    TabRow(
                        selectedTabIndex = if (isRegisterMode) 1 else 0,
                        containerColor = Color.Transparent
                    ) {
                        Tab(
                            selected = !isRegisterMode,
                            onClick = {
                                isRegisterMode = false
                                onClearError()
                            },
                            text = { Text("Sign In", style = MaterialTheme.typography.labelLarge) },
                            modifier = Modifier.testTag("auth_tab_login")
                        )
                        Tab(
                            selected = isRegisterMode,
                            onClick = {
                                isRegisterMode = true
                                onClearError()
                            },
                            text = { Text("Join Unity", style = MaterialTheme.typography.labelLarge) },
                            modifier = Modifier.testTag("auth_tab_register")
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    AnimatedContent(targetState = isRegisterMode, label = "auth_mode") { register ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (register) {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text("Full Name") },
                                    leadingIcon = { Icon(Icons.Rounded.Person, null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("register_name_input")
                                )
                            }

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address") },
                                leadingIcon = { Icon(Icons.Rounded.Email, null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_email_input")
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password") },
                                leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Toggle password visibility"
                                        )
                                    }
                                },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_password_input")
                            )

                            if (register) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        label = { Text("Phone") },
                                        leadingIcon = { Icon(Icons.Rounded.Phone, null) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        modifier = Modifier.weight(1.2f)
                                    )
                                    OutlinedTextField(
                                        value = birthday,
                                        onValueChange = { birthday = it },
                                        label = { Text("MM-DD") },
                                        leadingIcon = { Icon(Icons.Rounded.Cake, null) },
                                        singleLine = true,
                                        modifier = Modifier.weight(0.9f)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Account Role:", style = MaterialTheme.typography.labelMedium)
                                    FilterChip(
                                        selected = chosenRole == Roles.MEMBER,
                                        onClick = { chosenRole = Roles.MEMBER },
                                        label = { Text("Member") }
                                    )
                                    FilterChip(
                                        selected = chosenRole == Roles.ADMIN,
                                        onClick = { chosenRole = Roles.ADMIN },
                                        label = { Text("Admin") }
                                    )
                                }

                                Surface(
                                    color = WampaMintTint,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Badge,
                                            contentDescription = null,
                                            tint = WampaDeepEmerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            "Auto-generates your unique @username & Member Code (e.g., WU-00106).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WampaDeepEmerald
                                        )
                                    }
                                }
                            }

                            if (!errorMessage.isNullOrBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = errorMessage,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    if (register) {
                                        onRegister(fullName, email, password, phone, birthday, chosenRole)
                                    } else {
                                        onLogin(email, password)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("auth_submit_button")
                            ) {
                                Text(
                                    if (register) "Create Member Account" else "Enter Wampa Unity",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            if (!register) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Quick Demo Accounts (Pre-Seeded)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                                ) {
                                    AssistChip(
                                        onClick = {
                                            email = "admin@wampa.unity"
                                            password = "admin123"
                                            onClearError()
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.Shield,
                                                contentDescription = null,
                                                tint = WampaGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text("Admin Demo") },
                                        modifier = Modifier.testTag("demo_admin_chip")
                                    )
                                    AssistChip(
                                        onClick = {
                                            email = "amara@wampa.unity"
                                            password = "member123"
                                            onClearError()
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.Person,
                                                contentDescription = null,
                                                tint = WampaTealPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text("Member Demo") },
                                        modifier = Modifier.testTag("demo_member_chip")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                "100% local embedded database • Works offline on first launch",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
