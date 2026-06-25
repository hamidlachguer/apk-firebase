package com.example.feature.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.example.core.data.parser.M3uParser
import com.example.core.database.entity.ChannelEntity
import com.example.core.ui.AdaptiveContainer
import com.example.core.ui.DeviceFormFactor
import com.example.core.ui.GlowCircle
import com.example.core.ui.ScreenClassifier
import com.example.core.ui.WindowSizeCategory
import com.example.core.ui.glassmorphic
import com.example.ui.theme.MyApplicationTheme

/**
 * Screen state definition for the Dashboard Hub navigation layer.
 */
enum class DashboardSubScreen {
    Hub,
    ChannelList
}

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onChannelSelected: (ChannelEntity) -> Unit,
    onSettingsClick: () -> Unit,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentSubScreen by remember { mutableStateOf(DashboardSubScreen.Hub) }
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val importStatus by viewModel.importStatus.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val lazyChannels = viewModel.channels.collectAsLazyPagingItems()
    val recentChannels by viewModel.recentChannels.collectAsState()

    // Real-time synchronization progress flows from viewmodel
    val liveTvSync by viewModel.liveTvSyncProgress.collectAsState()
    val vodSync by viewModel.vodSyncProgress.collectAsState()
    val seriesSync by viewModel.seriesSyncProgress.collectAsState()

    AdaptiveContainer { classifier ->
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF0F1115)), // Dark luxury slate background
            containerColor = Color(0xFF0F1115)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (currentSubScreen == DashboardSubScreen.Hub) {
                    // 1. Premium IPTV Hub Screen (Default)
                    DashboardHubContent(
                        classifier = classifier,
                        liveTvProgress = liveTvSync,
                        vodProgress = vodSync,
                        seriesProgress = seriesSync,
                        recentChannels = recentChannels,
                        onChannelSelected = onChannelSelected,
                        onClearRecent = { viewModel.clearRecentChannels() },
                        onCategorySelect = { cat ->
                            viewModel.selectCategory(cat)
                            onCategorySelected(cat)
                        },
                        onUpdateClick = { cat ->
                            viewModel.syncCategory(cat)
                        },
                        onSettingsClick = onSettingsClick
                    )
                } else {
                    // 2. Full performance Channel Browsing Screen with FTS Search & Categories
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Header with Back to Hub option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF161A22))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { currentSubScreen = DashboardSubScreen.Hub },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Retour au Hub",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "LIVETV CANAUX",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        DashboardHeader(
                            searchQuery = searchQuery,
                            onSearchChange = { viewModel.setSearchQuery(it) },
                            importStatus = importStatus,
                            classifier = classifier
                        )

                        Row(modifier = Modifier.fillMaxSize()) {
                            if (classifier.formFactor != DeviceFormFactor.MOBILE) {
                                CategorySidebar(
                                    categories = categories,
                                    selectedCategory = selectedCategory,
                                    onCategorySelect = { viewModel.selectCategory(it) },
                                    classifier = classifier
                                )
                            }

                            Column(modifier = Modifier.fillMaxSize()) {
                                if (classifier.formFactor == DeviceFormFactor.MOBILE) {
                                    CategoryRow(
                                        categories = categories,
                                        selectedCategory = selectedCategory,
                                        onCategorySelect = { viewModel.selectCategory(it) }
                                    )
                                }

                                ChannelGrid(
                                    lazyChannels = lazyChannels,
                                    onChannelClick = onChannelSelected,
                                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                                    classifier = classifier
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Premium Adaptive IPTV Hub content centered layout.
 * Automatically branches layout structure between Mobile and TV.
 */
@Composable
fun DashboardHubContent(
    classifier: ScreenClassifier,
    liveTvProgress: Float,
    vodProgress: Float,
    seriesProgress: Float,
    recentChannels: List<ChannelEntity>,
    onChannelSelected: (ChannelEntity) -> Unit,
    onClearRecent: () -> Unit,
    onCategorySelect: (String) -> Unit,
    onUpdateClick: (String) -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1E2436), Color(0xFF0F1115)),
                    radius = 1800f
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // App Premium Branding Title
        Text(
            text = "PREMIUM PLAYLIST HUB",
            fontSize = if (classifier.formFactor == DeviceFormFactor.TELEVISION) 38.sp else 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Sélectionnez un portail média ou synchronisez votre playlist locale",
            fontSize = if (classifier.formFactor == DeviceFormFactor.TELEVISION) 16.sp else 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp, bottom = 48.dp)
        )

        if (classifier.formFactor == DeviceFormFactor.TELEVISION || classifier.sizeCategory == WindowSizeCategory.EXPANDED) {
            // Landscape TV Layout: Centered 3 Massive Glowing Circles with marked Focus states
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HubCategoryTVItem(
                    title = "Live TV",
                    icon = Icons.Default.LiveTv,
                    progress = liveTvProgress,
                    onClick = { onCategorySelect("Live TV") },
                    onUpdate = { onUpdateClick("Live TV") }
                )
                HubCategoryTVItem(
                    title = "VOD (Cinéma)",
                    icon = Icons.Default.Movie,
                    progress = vodProgress,
                    onClick = { onCategorySelect("VOD") },
                    onUpdate = { onUpdateClick("VOD") }
                )
                HubCategoryTVItem(
                    title = "Séries TV",
                    icon = Icons.Default.VideoLibrary,
                    progress = seriesProgress,
                    onClick = { onCategorySelect("Series") },
                    onUpdate = { onUpdateClick("Series") }
                )
            }
        } else {
            // Portrait Mobile Layout: Vertical stack of elegant cards adapted for tactile gestures
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HubCategoryMobileCard(
                    title = "Live TV",
                    description = "Accès instantané à plus de 2 500 flux HD en direct",
                    icon = Icons.Default.LiveTv,
                    progress = liveTvProgress,
                    onClick = { onCategorySelect("Live TV") },
                    onUpdate = { onUpdateClick("Live TV") }
                )
                HubCategoryMobileCard(
                    title = "VOD (Cinéma)",
                    description = "Films à la demande haute définition",
                    icon = Icons.Default.Movie,
                    progress = vodProgress,
                    onClick = { onCategorySelect("VOD") },
                    onUpdate = { onUpdateClick("VOD") }
                )
                HubCategoryMobileCard(
                    title = "Séries TV",
                    description = "Séries complètes classées par épisodes",
                    icon = Icons.Default.VideoLibrary,
                    progress = seriesProgress,
                    onClick = { onCategorySelect("Series") },
                    onUpdate = { onUpdateClick("Series") }
                )
            }
        }

        // --- Recently Watched Section ---
        if (recentChannels.isNotEmpty()) {
            Spacer(modifier = Modifier.height(40.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = null,
                        tint = Color(0xFF0066FF),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RÉCEMMENT REGARDÉS",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.9f),
                        letterSpacing = 1.5.sp
                    )
                }
                
                Text(
                    text = "EFFACER",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0066FF),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = onClearRecent)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("clear_recent_history_button")
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recent_channels_row"),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                items(recentChannels, key = { it.id }) { channel ->
                    RecentChannelCard(
                        channel = channel,
                        onClick = { onChannelSelected(channel) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Premium Highlight Settings Button
        val settingsInteractionSource = remember { MutableInteractionSource() }
        val isSettingsFocused by settingsInteractionSource.collectIsFocusedAsState()
        val isSettingsHovered by settingsInteractionSource.collectIsHoveredAsState()
        val settingsBgColor by animateColorAsState(
            targetValue = if (isSettingsFocused || isSettingsHovered) Color(0xFF0066FF) else Color.White.copy(alpha = 0.05f),
            animationSpec = tween(150)
        )

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(settingsBgColor)
                .border(
                    width = if (isSettingsFocused) 2.dp else 1.dp,
                    color = if (isSettingsFocused) Color.White else Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(
                    interactionSource = settingsInteractionSource,
                    indication = null,
                    onClick = onSettingsClick
                )
                .hoverable(settingsInteractionSource)
                .focusable(interactionSource = settingsInteractionSource)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Paramètres de l'application",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "PARAMÈTRES",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun RecentChannelCard(
    channel: ChannelEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else if (isFocused || isHovered) 1.05f else 1f,
        animationSpec = tween(150)
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isFocused || isHovered) Color(0xFF0066FF) else Color.White.copy(alpha = 0.1f),
        animationSpec = tween(150)
    )
    
    val cardBgColor = Color(0xFF161A22).copy(alpha = 0.8f)
    
    Card(
        modifier = modifier
            .width(180.dp)
            .height(100.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .hoverable(interactionSource = interactionSource)
            .focusable(interactionSource = interactionSource)
            .testTag("recent_channel_card_${channel.id}"),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
          ) {
              Row(
                  modifier = Modifier.fillMaxSize(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                  // Channel Logo / Fallback Indicator
                  Box(
                      modifier = Modifier
                          .size(48.dp)
                          .clip(RoundedCornerShape(8.dp))
                          .background(Color.White.copy(alpha = 0.05f)),
                      contentAlignment = Alignment.Center
                  ) {
                      if (!channel.logoUrl.isNullOrEmpty()) {
                          AsyncImage(
                              model = channel.logoUrl,
                              contentDescription = null,
                              contentScale = ContentScale.Fit,
                              modifier = Modifier.fillMaxSize()
                          )
                      } else {
                          // Initials Fallback with Gradient
                          Box(
                              modifier = Modifier
                                  .fillMaxSize()
                                  .background(
                                      Brush.linearGradient(
                                          colors = listOf(Color(0xFF1E2436), Color(0xFF0066FF).copy(alpha = 0.6f))
                                      )
                                  ),
                              contentAlignment = Alignment.Center
                          ) {
                              Text(
                                  text = channel.name.take(1).uppercase(),
                                  color = Color.White,
                                  fontSize = 18.sp,
                                  fontWeight = FontWeight.Bold
                              )
                          }
                      }
                  }
                  
                  // Channel details (Name and category/group)
                  Column(
                      modifier = Modifier.weight(1f),
                      verticalArrangement = Arrangement.Center
                  ) {
                      Text(
                          text = channel.name,
                          color = Color.White,
                          fontSize = 13.sp,
                          fontWeight = FontWeight.Bold,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                      )
                      Spacer(modifier = Modifier.height(2.dp))
                      Text(
                          text = channel.groupTitle,
                          color = Color.White.copy(alpha = 0.5f),
                          fontSize = 10.sp,
                          fontWeight = FontWeight.Medium,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                      )
                  }
              }
              
              // Subtle tiny play button/dot overlay in top right corner if hovered or focused
              if (isFocused || isHovered) {
                  Box(
                      modifier = Modifier
                          .align(Alignment.TopEnd)
                          .size(16.dp)
                          .clip(CircleShape)
                          .background(Color(0xFF0066FF)),
                      contentAlignment = Alignment.Center
                  ) {
                      Icon(
                          imageVector = Icons.Default.PlayArrow,
                          contentDescription = null,
                          tint = Color.White,
                          modifier = Modifier.size(10.dp)
                      )
                  }
              }
          }
      }
  }

/**
 * TV Specific Focus-marked item centering a massive Glowing Circle with active state triggers.
 */
@Composable
fun HubCategoryTVItem(
    title: String,
    icon: ImageVector,
    progress: Float,
    onClick: () -> Unit,
    onUpdate: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(12.dp)
    ) {
        // Core GlowCircle design system component
        GlowCircle(
            title = title,
            icon = icon,
            onClick = onClick,
            size = 150.dp
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Focus-marked update button
        val interactionSource = remember { MutableInteractionSource() }
        val isFocused by interactionSource.collectIsFocusedAsState()
        val isHovered by interactionSource.collectIsHoveredAsState()

        val buttonBgColor by animateColorAsState(
            targetValue = if (isFocused || isHovered) Color(0xFF0066FF) else Color.White.copy(alpha = 0.08f),
            animationSpec = tween(150)
        )

        Row(
            modifier = Modifier
                .width(130.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(buttonBgColor)
                .border(
                    width = 1.dp,
                    color = if (isFocused) Color.White else Color.White.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onUpdate
                )
                .hoverable(interactionSource)
                .focusable(interactionSource = interactionSource),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (progress > 0f) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(16.dp),
                    color = Color.White,
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Mettre à jour",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Mobile Custom Glassmorphic Card integrating glow capabilities, tailored for touch targets.
 */
@Composable
fun HubCategoryMobileCard(
    title: String,
    description: String,
    icon: ImageVector,
    progress: Float,
    onClick: () -> Unit,
    onUpdate: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .glassmorphic(cornerRadius = 16.dp)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Mini Circle Glow Accent
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFF0066FF).copy(alpha = 0.15f))
                .border(1.5.dp, Color(0xFF0066FF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = description,
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // Circular Loader and sync interaction button
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .clickable(onClick = onUpdate),
            contentAlignment = Alignment.Center
        ) {
            if (progress > 0f) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(24.dp),
                    color = Color(0xFF0066FF),
                    strokeWidth = 2.5.dp,
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Mettre à jour $title",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun DashboardHeader(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    importStatus: M3uParser.ParseStatus,
    classifier: ScreenClassifier
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF161A22), Color(0xFF0F1115))
                )
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LiveTv,
                    contentDescription = null,
                    tint = Color(0xFF0066FF),
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "EXPLORATEUR CANAUX",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_input"),
            placeholder = { Text("Recherche instantanée...", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.LightGray)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color(0xFF1E222B),
                unfocusedContainerColor = Color(0xFF161A22),
                focusedBorderColor = Color(0xFF0066FF),
                unfocusedBorderColor = Color.Transparent
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        AnimatedVisibility(visible = importStatus is M3uParser.ParseStatus.Progress) {
            val progress = importStatus as? M3uParser.ParseStatus.Progress
            progress?.let {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E222B))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Indexation asynchrone des flux...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                            Text(
                                text = "${it.channelsLoaded} chargés",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF0066FF),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFF0066FF),
                            trackColor = Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategorySidebar(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit,
    classifier: ScreenClassifier
) {
    val widthDp = if (classifier.formFactor == DeviceFormFactor.TELEVISION) 200.dp else 160.dp
    
    LazyColumn(
        modifier = Modifier
            .width(widthDp)
            .fillMaxHeight()
            .background(Color(0xFF12151D))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.05f)
            ),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            val isSelected = category == selectedCategory
            val interactionSource = remember { MutableInteractionSource() }
            val isFocused by interactionSource.collectIsFocusedAsState()

            val bgColor by animateColorAsState(
                targetValue = if (isSelected) Color(0xFF0066FF) else if (isFocused) Color.White.copy(alpha = 0.10f) else Color.Transparent,
                animationSpec = tween(150)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onCategorySelect(category) }
                    )
                    .hoverable(interactionSource)
                    .focusable(interactionSource = interactionSource)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = category,
                    color = if (isSelected || isFocused) Color.White else Color.Gray,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CategoryRow(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF12151D))
            .padding(vertical = 10.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            val isSelected = category == selectedCategory
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) Color(0xFF0066FF) else Color.White.copy(alpha = 0.05f))
                    .clickable { onCategorySelect(category) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = category,
                    color = if (isSelected) Color.White else Color.LightGray,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun ChannelGrid(
    lazyChannels: LazyPagingItems<ChannelEntity>,
    onChannelClick: (ChannelEntity) -> Unit,
    onToggleFavorite: (ChannelEntity) -> Unit,
    classifier: ScreenClassifier
) {
    val columnsCount = when (classifier.formFactor) {
        DeviceFormFactor.TELEVISION -> 4
        DeviceFormFactor.TABLET -> 3
        else -> 1
    }

    if (lazyChannels.itemCount == 0) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color(0xFF0066FF))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Chargement des canaux de la playlist...",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columnsCount),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(lazyChannels.itemCount) { index ->
                val channel = lazyChannels[index]
                if (channel != null) {
                    ChannelGridItem(
                        channel = channel,
                        onClick = { onChannelClick(channel) },
                        onToggleFavorite = { onToggleFavorite(channel) },
                        classifier = classifier
                    )
                }
            }

            lazyChannels.apply {
                when {
                    loadState.refresh is LoadState.Loading -> {
                        item { CircularProgressIndicator(color = Color(0xFF0066FF)) }
                    }
                    loadState.append is LoadState.Loading -> {
                        item { CircularProgressIndicator(color = Color(0xFF0066FF)) }
                    }
                }
            }
        }
    }
}

@Composable
fun ChannelGridItem(
    channel: ChannelEntity,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    classifier: ScreenClassifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val isActive = isFocused || isHovered

    val itemScale by animateFloatAsState(
        targetValue = if (isActive) 1.04f else 1.0f,
        animationSpec = tween(150)
    )

    val itemBgColor by animateColorAsState(
        targetValue = if (isActive) Color(0xFF1F2433) else Color(0xFF161A22),
        animationSpec = tween(150)
    )

    val itemBorderColor by animateColorAsState(
        targetValue = if (isActive) Color(0xFF0066FF) else Color.White.copy(alpha = 0.05f),
        animationSpec = tween(150)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = itemScale
                scaleY = itemScale
            }
            .clip(RoundedCornerShape(12.dp))
            .background(itemBgColor)
            .border(1.dp, itemBorderColor, RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .hoverable(interactionSource)
            .focusable(interactionSource = interactionSource)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = channel.logoUrl?.ifEmpty { "https://picsum.photos/200?random=${channel.id}" } ?: "https://picsum.photos/200?random=${channel.id}",
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.DarkGray)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = channel.name,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = channel.groupTitle,
                fontSize = 11.sp,
                color = Color(0xFF0066FF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (channel.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favori",
                tint = if (channel.isFavorite) Color.Red else Color.Gray,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// Previews
@Preview(name = "TV Landscape Preview", device = "id:tv_1080p", widthDp = 960, heightDp = 540)
@Composable
fun TVHubPreview() {
    MyApplicationTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F1115))
        ) {
            DashboardHubContent(
                classifier = ScreenClassifier(
                    sizeCategory = WindowSizeCategory.EXPANDED,
                    formFactor = DeviceFormFactor.TELEVISION
                ),
                liveTvProgress = 0f,
                vodProgress = 0f,
                seriesProgress = 0f,
                recentChannels = emptyList(),
                onChannelSelected = {},
                onClearRecent = {},
                onCategorySelect = {},
                onUpdateClick = {},
                onSettingsClick = {}
            )
        }
    }
}

@Preview(name = "Mobile Portrait Preview", device = "spec:width=360dp,height=800dp,dpi=440")
@Composable
fun MobileHubPreview() {
    MyApplicationTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F1115))
        ) {
            DashboardHubContent(
                classifier = ScreenClassifier(
                    sizeCategory = WindowSizeCategory.COMPACT,
                    formFactor = DeviceFormFactor.MOBILE
                ),
                liveTvProgress = 0.45f,
                vodProgress = 0f,
                seriesProgress = 0f,
                recentChannels = emptyList(),
                onChannelSelected = {},
                onClearRecent = {},
                onCategorySelect = {},
                onUpdateClick = {},
                onSettingsClick = {}
            )
        }
    }
}
