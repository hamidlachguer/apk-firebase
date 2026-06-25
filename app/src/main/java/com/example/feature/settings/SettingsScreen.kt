package com.example.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdCard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Link
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ui.glassmorphic
import com.example.ui.theme.MyApplicationTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    val theme by viewModel.theme.collectAsState()
    val osdDelaySeconds by viewModel.osdDelaySeconds.collectAsState()
    val hardwareDecodingEnabled by viewModel.hardwareDecodingEnabled.collectAsState()
    val bufferPreset by viewModel.bufferPreset.collectAsState()
    val autoUpdatePlaylist by viewModel.autoUpdatePlaylist.collectAsState()
    
    val manualUpdateStatus by viewModel.manualUpdateStatus.collectAsState()
    val isUpdating by viewModel.isUpdating.collectAsState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F1115)),
        containerColor = Color(0xFF0F1115),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF161A22), Color(0xFF0F1115))
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.05f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retour",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "PARAMÈTRES DE L'APPLICATION",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Configurez l'interface, le lecteur vidéo et la synchronisation",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray.copy(alpha = 0.7f)
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section 1: Général (Choix du Thème)
            item {
                SettingsCard(
                    title = "Général",
                    icon = Icons.Default.Palette,
                    description = "Personnalisation graphique de votre application IPTV."
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Thème visuel de l'interface",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(
                                "BLUE" to "Bleu",
                                "DARK_BLUE" to "Bleu Foncé",
                                "NIGHT_BLUE" to "Bleu Nuit"
                            ).forEach { (value, label) ->
                                val isSelected = theme == value
                                val interactionSource = remember { MutableInteractionSource() }
                                val isFocused by interactionSource.collectIsFocusedAsState()

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) Color(0xFF0066FF) else Color.White.copy(alpha = 0.05f)
                                        )
                                        .border(
                                            width = if (isFocused) 2.dp else 1.dp,
                                            color = if (isFocused) Color.White else if (isSelected) Color(0xFF0066FF) else Color.White.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .focusable(interactionSource = interactionSource)
                                        .hoverable(interactionSource)
                                        .clickable { viewModel.setTheme(value) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = label,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Lecteur OSD & Décodage & Buffer
            item {
                SettingsCard(
                    title = "Lecteur Vidéo (ExoPlayer)",
                    icon = Icons.Default.Settings,
                    description = "Ajustements de performance, décodage matériel et affichage de l'OSD."
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // OSD Delay Segmented Button
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = Color(0xFF0066FF), modifier = Modifier.size(16.dp))
                                Text("Délai de disparition de l'OSD", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(3, 6, 9).forEach { seconds ->
                                    val isSelected = osdDelaySeconds == seconds
                                    val interactionSource = remember { MutableInteractionSource() }
                                    val isFocused by interactionSource.collectIsFocusedAsState()

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isSelected) Color(0xFF0066FF) else Color.White.copy(alpha = 0.05f)
                                            )
                                            .border(
                                                width = if (isFocused) 2.dp else 1.dp,
                                                color = if (isFocused) Color.White else if (isSelected) Color(0xFF0066FF) else Color.White.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .focusable(interactionSource = interactionSource)
                                            .hoverable(interactionSource)
                                            .clickable { viewModel.setOsdDelaySeconds(seconds) }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${seconds} secondes",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // HW decoding toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Memory, contentDescription = null, tint = Color(0xFF0066FF), modifier = Modifier.size(16.dp))
                                    Text("Accélération matérielle (GPU)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Text(
                                    text = "Recommandé pour la lecture fluide des flux 4K (HEVC, AV1, VP9).",
                                    color = Color.LightGray.copy(alpha = 0.6f),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Switch(
                                checked = hardwareDecodingEnabled,
                                onCheckedChange = { viewModel.setHardwareDecodingEnabled(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF0066FF)
                                )
                            )
                        }

                        // Buffer Preset Choice
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Speed, contentDescription = null, tint = Color(0xFF0066FF), modifier = Modifier.size(16.dp))
                                Text("Taille du buffer réseau", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    "LOW_LATENCY" to "Basse Latence (Zapping ultra-rapide, buffer 1-5s)",
                                    "BALANCED" to "Équilibré (Standard, buffer 5-15s)",
                                    "HIGH_BUFFER" to "Grand Buffer (Connexions instables, buffer 15-45s)"
                                ).forEach { (preset, label) ->
                                    val isSelected = bufferPreset == preset
                                    val interactionSource = remember { MutableInteractionSource() }
                                    val isFocused by interactionSource.collectIsFocusedAsState()

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isSelected) Color(0xFF0066FF).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.04f)
                                            )
                                            .border(
                                                width = if (isFocused) 2.dp else 1.dp,
                                                color = if (isFocused) Color.White else if (isSelected) Color(0xFF0066FF) else Color.Transparent,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .focusable(interactionSource = interactionSource)
                                            .hoverable(interactionSource)
                                            .clickable { viewModel.setBufferPreset(preset) }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color(0xFF0066FF),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 2.5: Gestion des abonnements IPTV (M3U & Xtream Codes)
            item {
                val subscriptions by viewModel.subscriptions.collectAsState()
                val activeSubscription by viewModel.activeSubscription.collectAsState()
                
                var showAddForm by remember { mutableStateOf(false) }
                var subType by remember { mutableStateOf("M3U") } // "M3U" or "XTREAM"
                var subName by remember { mutableStateOf("") }
                var subUrl by remember { mutableStateOf("") }
                var subUser by remember { mutableStateOf("") }
                var subPass by remember { mutableStateOf("") }
                
                SettingsCard(
                    title = "Abonnements IPTV",
                    icon = Icons.Default.Dns,
                    description = "Gérez vos abonnements M3U ou Xtream Codes. Choisissez l'abonnement actif à charger au démarrage."
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "Abonnements enregistrés",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        if (subscriptions.isEmpty()) {
                            Text(
                                text = "Aucun abonnement enregistré. L'application utilise les chaînes de démonstration par défaut.",
                                color = Color.LightGray.copy(alpha = 0.5f),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                subscriptions.forEach { sub ->
                                    val isActive = sub.isActive
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isActive) Color(0xFF0066FF).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isActive) Color(0xFF0066FF) else Color.White.copy(alpha = 0.05f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { viewModel.toggleSubscriptionActive(sub.id, !isActive) }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isActive) Color(0xFF10B981) else Color.Gray)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = sub.name,
                                                    color = Color.White,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = if (sub.type == "XTREAM") "Xtream Codes: ${sub.url}" else "M3U: ${sub.url}",
                                                    color = Color.LightGray.copy(alpha = 0.6f),
                                                    fontSize = 10.sp,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Switch(
                                                checked = isActive,
                                                onCheckedChange = { viewModel.toggleSubscriptionActive(sub.id, it) },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = Color(0xFF0066FF)
                                                )
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            IconButton(
                                                onClick = { viewModel.deleteSubscription(sub.id) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Supprimer",
                                                    tint = Color.Red.copy(alpha = 0.8f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Button(
                            onClick = { showAddForm = !showAddForm },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (showAddForm) Color.White.copy(alpha = 0.08f) else Color(0xFF0066FF)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(40.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (showAddForm) Icons.Default.Check else Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showAddForm) "Fermer le formulaire" else "Ajouter un abonnement",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        
                        if (showAddForm) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.02f))
                                    .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(10.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Nouveau profil d'abonnement",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    listOf("M3U" to "M3U Playlist", "XTREAM" to "Xtream Codes").forEach { (type, label) ->
                                        val isSelected = subType == type
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isSelected) Color(0xFF0066FF) else Color.White.copy(alpha = 0.05f))
                                                .clickable { subType = type }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                
                                OutlinedTextField(
                                    value = subName,
                                    onValueChange = { subName = it },
                                    label = { Text("Nom de l'abonnement", fontSize = 11.sp) },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color(0xFF0066FF),
                                        unfocusedIndicatorColor = Color.White.copy(alpha = 0.2f),
                                        focusedLabelColor = Color(0xFF0066FF),
                                        unfocusedLabelColor = Color.LightGray.copy(alpha = 0.6f)
                                    )
                                )
                                
                                OutlinedTextField(
                                    value = subUrl,
                                    onValueChange = { subUrl = it },
                                    label = { Text(if (subType == "XTREAM") "URL du serveur (ex: http://host.com:8080)" else "URL du fichier M3U", fontSize = 11.sp) },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color(0xFF0066FF),
                                        unfocusedIndicatorColor = Color.White.copy(alpha = 0.2f),
                                        focusedLabelColor = Color(0xFF0066FF),
                                        unfocusedLabelColor = Color.LightGray.copy(alpha = 0.6f)
                                    )
                                )
                                
                                if (subType == "XTREAM") {
                                    OutlinedTextField(
                                        value = subUser,
                                        onValueChange = { subUser = it },
                                        label = { Text("Identifiant / Username", fontSize = 11.sp) },
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color(0xFF0066FF),
                                            unfocusedIndicatorColor = Color.White.copy(alpha = 0.2f),
                                            focusedLabelColor = Color(0xFF0066FF),
                                            unfocusedLabelColor = Color.LightGray.copy(alpha = 0.6f)
                                        )
                                    )
                                    
                                    OutlinedTextField(
                                        value = subPass,
                                        onValueChange = { subPass = it },
                                        label = { Text("Mot de passe / Password", fontSize = 11.sp) },
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color(0xFF0066FF),
                                            unfocusedIndicatorColor = Color.White.copy(alpha = 0.2f),
                                            focusedLabelColor = Color(0xFF0066FF),
                                            unfocusedLabelColor = Color.LightGray.copy(alpha = 0.6f)
                                        )
                                    )
                                }
                                
                                Button(
                                    onClick = {
                                        if (subName.isNotBlank() && subUrl.isNotBlank()) {
                                            viewModel.addSubscription(
                                                name = subName,
                                                type = subType,
                                                url = subUrl,
                                                username = if (subType == "XTREAM") subUser else null,
                                                password = if (subType == "XTREAM") subPass else null
                                            )
                                            subName = ""
                                            subUrl = ""
                                            subUser = ""
                                            subPass = ""
                                            showAddForm = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().height(42.dp),
                                    enabled = subName.isNotBlank() && subUrl.isNotBlank()
                                ) {
                                    Text("Enregistrer et synchroniser", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Playlist (Mise à jour Manuel / Auto avec WorkManager)
            item {
                SettingsCard(
                    title = "Gestion de Playlist & Flux",
                    icon = Icons.Default.Sync,
                    description = "Mettez à jour manuellement votre catalogue de chaînes ou planifiez des synchronisations automatiques."
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // WorkManager background update toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.AutoMode, contentDescription = null, tint = Color(0xFF0066FF), modifier = Modifier.size(16.dp))
                                    Text("Mise à jour automatique", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Text(
                                    text = "Planifie une tâche d'arrière-plan (WorkManager) toutes les 12 heures pour actualiser les listes.",
                                    color = Color.LightGray.copy(alpha = 0.6f),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Switch(
                                checked = autoUpdatePlaylist,
                                onCheckedChange = { viewModel.setAutoUpdatePlaylist(context, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF0066FF)
                                )
                            )
                        }

                        // Manual trigger button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF0066FF), modifier = Modifier.size(16.dp))
                                    Text("Mise à jour manuelle", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Text(
                                    text = "Force l'indexation immédiate de l'abonnement IPTV en local.",
                                    color = Color.LightGray.copy(alpha = 0.6f),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            
                            val triggerInteractionSource = remember { MutableInteractionSource() }
                            val triggerFocused by triggerInteractionSource.collectIsFocusedAsState()
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isUpdating) Color.DarkGray else Color(0xFF0066FF))
                                    .border(
                                        width = if (triggerFocused) 2.dp else 1.dp,
                                        color = if (triggerFocused) Color.White else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .focusable(interactionSource = triggerInteractionSource)
                                    .clickable(enabled = !isUpdating) {
                                        viewModel.triggerManualUpdate()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isUpdating) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Text("Actualiser", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Display state/status message
                        manualUpdateStatus?.let { status ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF161A22))
                                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = status,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!isUpdating) {
                                        IconButton(onClick = { viewModel.clearStatus() }, modifier = Modifier.size(24.dp)) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Confirmer",
                                                tint = Color(0xFF10B981),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 4: Stockage (Sécurisé)
            item {
                SettingsCard(
                    title = "Stockage des données",
                    icon = Icons.Default.SdCard,
                    description = "Chiffrement et isolation de vos informations de connexion."
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.02f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Stockage chiffré actif (EncryptedSharedPreferences AES-256)",
                            color = Color(0xFF10B981),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun SettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .glassmorphic(cornerRadius = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0066FF).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color(0xFF0066FF),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = description,
                        color = Color.LightGray.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                content()
            }
        }
    }
}

@Preview(name = "Settings Preview", widthDp = 400, heightDp = 800)
@Composable
fun SettingsScreenPreview() {
    MyApplicationTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F1115))
                .padding(24.dp)
        ) {
            SettingsCard(
                title = "Général",
                icon = Icons.Default.Palette,
                description = "Personnalisation graphique de votre application IPTV."
            ) {
                Text("Content preview", color = Color.White)
            }
        }
    }
}
