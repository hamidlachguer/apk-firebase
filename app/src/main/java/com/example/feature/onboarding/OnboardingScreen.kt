package com.example.feature.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feature.settings.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val isUpdating by viewModel.isUpdating.collectAsState()
    val updateStatus by viewModel.manualUpdateStatus.collectAsState()
    val focusManager = LocalFocusManager.current

    var subType by remember { mutableStateOf("M3U") } // "M3U" or "XTREAM"
    var subName by remember { mutableStateOf("") }
    var subUrl by remember { mutableStateOf("") }
    var subUser by remember { mutableStateOf("") }
    var subPass by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    val isKeyboardVisible = WindowInsets.isImeVisible

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F1115))
    ) {
        // Decorative background gradient or glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0066FF).copy(alpha = 0.15f), Color.Transparent)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Pane: Beautiful Info (Hidden when keyboard is visible to maximize form space)
            if (!isKeyboardVisible) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Premium visual header (Compact for landscape)
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0066FF).copy(alpha = 0.15f))
                            .border(2.dp, Color(0xFF0066FF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LiveTv,
                            contentDescription = null,
                            tint = Color(0xFF0066FF),
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Bienvenue sur HLIPTV",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Configurez votre premier abonnement IPTV pour commencer à regarder vos chaînes favorites.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }

            // Right Pane: Form Card (Takes full weight if keyboard is visible)
            Box(
                modifier = Modifier
                    .weight(if (isKeyboardVisible) 1f else 1.2f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .testTag("onboarding_form_card"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF161A22)),
                    shape = RoundedCornerShape(16.dp),
                    border = borderStroke()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(14.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Ajouter un abonnement",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        // Type Selector Tabs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("M3U" to "M3U Playlist", "XTREAM" to "Xtream Codes").forEach { (type, label) ->
                                val isSelected = subType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) Color(0xFF0066FF) else Color.Transparent)
                                        .clickable(enabled = !isUpdating) { subType = type }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color.White else Color.LightGray,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Input fields
                        OutlinedTextField(
                            value = subName,
                            onValueChange = { subName = it },
                            label = { Text("Nom de l'abonnement", fontSize = 11.sp) },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            singleLine = true,
                            enabled = !isUpdating,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input"),
                            leadingIcon = { Icon(Icons.Default.Label, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(18.dp)) },
                            colors = outlinedTextFieldColors()
                        )

                        OutlinedTextField(
                            value = subUrl,
                            onValueChange = { subUrl = it },
                            label = { Text(if (subType == "XTREAM") "URL du serveur" else "URL du fichier M3U", fontSize = 11.sp) },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            singleLine = true,
                            enabled = !isUpdating,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_url_input"),
                            leadingIcon = { Icon(Icons.Default.Link, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(18.dp)) },
                            colors = outlinedTextFieldColors()
                        )

                        if (subType == "XTREAM") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = subUser,
                                    onValueChange = { subUser = it },
                                    label = { Text("Identifiant", fontSize = 11.sp) },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                    singleLine = true,
                                    enabled = !isUpdating,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("onboarding_username_input"),
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(18.dp)) },
                                    colors = outlinedTextFieldColors()
                                )

                                OutlinedTextField(
                                    value = subPass,
                                    onValueChange = { subPass = it },
                                    label = { Text("Mot de passe", fontSize = 11.sp) },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                    singleLine = true,
                                    enabled = !isUpdating,
                                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("onboarding_password_input"),
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(18.dp)) },
                                    trailingIcon = {
                                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                            Icon(
                                                imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = if (isPasswordVisible) "Masquer le mot de passe" else "Afficher le mot de passe",
                                                tint = Color.LightGray,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    colors = outlinedTextFieldColors()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // Sync & Save Button
                        val isValid = subName.isNotBlank() && subUrl.isNotBlank() && 
                                (subType == "M3U" || (subUser.isNotBlank() && subPass.isNotBlank()))

                        Button(
                            onClick = {
                                if (isValid && !isUpdating) {
                                    focusManager.clearFocus()
                                    viewModel.addSubscription(
                                        name = subName,
                                        type = subType,
                                        url = subUrl,
                                        username = if (subType == "XTREAM") subUser else null,
                                        password = if (subType == "XTREAM") subPass else null
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0066FF),
                                disabledContainerColor = Color(0xFF0066FF).copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("onboarding_submit_button"),
                            enabled = isValid && !isUpdating
                        ) {
                            if (isUpdating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Enregistrer & Synchroniser", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        // Progress Area
                        AnimatedVisibility(visible = isUpdating || (updateStatus?.isNotEmpty() == true)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.02f))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = updateStatus ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.LightGray,
                                        fontSize = 11.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isUpdating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(12.dp),
                                            color = Color(0xFF0066FF),
                                            strokeWidth = 1.5.dp
                                        )
                                    }
                                }
                                if (isUpdating) {
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth().height(3.dp),
                                        color = Color(0xFF0066FF),
                                        trackColor = Color.DarkGray.copy(alpha = 0.3f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun borderStroke() = androidx.compose.foundation.BorderStroke(
    width = 1.dp,
    color = Color.White.copy(alpha = 0.08f)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun outlinedTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = Color(0xFF0066FF),
    unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
    focusedLabelColor = Color(0xFF0066FF),
    unfocusedLabelColor = Color.LightGray.copy(alpha = 0.6f),
    focusedLeadingIconColor = Color(0xFF0066FF),
    unfocusedLeadingIconColor = Color.LightGray
)
