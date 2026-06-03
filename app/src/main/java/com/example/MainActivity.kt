package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FavoriteItem
import com.example.viewmodel.MainViewModel

// Color Palette Definition for Minimalist Boutique Theme
private val BackgroundWarm = Color(0xFFFAF9F6)     // Soft Alabaster / Ivory
private val SurfaceWhite = Color(0xFFFFFFFF)       // Pure White
private val PrimaryAccentKey = Color(0xFF2C3E35)   // Deep Spruce / Pine Gray
private val SecondaryAccentKey = Color(0xFFE2DDD1) // Warm Sand
private val TextPrimary = Color(0xFF1E2421)        // Rich Deep Charcoal
private val TextSecondary = Color(0xFF5A645E)      // Muted Sage Gray
private val RedCoral = Color(0xFFD64D4D)           // Heart Coral Red
private val LightPebble = Color(0xFFF1EDE4)        // Light Beige
private val DarkForest = Color(0xFF4C5B52)         // Deep Forest Sage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CustomAppTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = BackgroundWarm
                ) { innerPadding ->
                    JokeQuoteGeneratorScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CustomAppTheme(content: @Composable () -> Unit) {
    val colorScheme = lightColorScheme(
        primary = PrimaryAccentKey,
        secondary = SecondaryAccentKey,
        background = BackgroundWarm,
        surface = SurfaceWhite,
        onPrimary = Color.White,
        onBackground = TextPrimary,
        onSurface = TextPrimary
    )
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalLayoutApi::class)
@Composable
fun JokeQuoteGeneratorScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    val currentTextToCopy = remember(viewModel.currentContent, viewModel.currentAdditional, viewModel.selectedType) {
        if (viewModel.selectedType == "Joke") {
            if (viewModel.currentAdditional != null) {
                "${viewModel.currentContent}\n\n${viewModel.currentAdditional}"
            } else {
                viewModel.currentContent
            }
        } else {
            "\"${viewModel.currentContent}\" — ${viewModel.currentAdditional ?: "Unknown"}"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundWarm)
    ) {
        // App Header Row
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "AURA",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Light,
                    letterSpacing = 10.sp,
                    fontFamily = FontFamily.Serif,
                    color = PrimaryAccentKey
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = "wit & wisdom generator",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = TextSecondary
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = SecondaryAccentKey.copy(alpha = 0.5f), thickness = 1.dp)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                // Segmented Selector for Joke / Quote Mode
                CustomSegmentedControl(
                    selectedType = viewModel.selectedType,
                    onTypeSelected = { viewModel.selectType(it) },
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }

            // Joke Categories Sub-Row Filter
            if (viewModel.selectedType == "Joke") {
                item {
                    CategoryFilterRow(
                        selectedCategory = viewModel.selectedJokeCategory,
                        onCategorySelected = { viewModel.selectJokeCategory(it) },
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                // Add positive breathing space matching categories height for layout consistency
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Core Content Presentation Card with Transition Animation
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 4.dp,
                                shape = RoundedCornerShape(24.dp),
                                clip = false,
                                ambientColor = PrimaryAccentKey.copy(alpha = 0.15f),
                                spotColor = PrimaryAccentKey.copy(alpha = 0.15f)
                            ),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, SecondaryAccentKey.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp, vertical = 32.dp)
                        ) {
                            // Stylized Giant Quotation Marks background indicator
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = if (viewModel.selectedType == "Joke") "“" else "“",
                                    fontSize = 72.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondaryAccentKey.copy(alpha = 0.7f),
                                    lineHeight = 24.sp,
                                    modifier = Modifier.offset(y = (-10).dp)
                                )

                                // Connection State Badge (Online / Offline Fallback indicators)
                                NetworkStateBadge(isOffline = viewModel.isCurrentOffline)
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Smooth animation container when the text shifts
                            AnimatedContent(
                                targetState = viewModel.contentId,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(450)) +
                                            slideInVertically(
                                                animationSpec = tween(450),
                                                initialOffsetY = { 20 }
                                            ) togetherWith
                                            fadeOut(animationSpec = tween(300))
                                },
                                label = "content_transition_animation"
                            ) { _ ->
                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = viewModel.currentContent,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 20.sp,
                                            lineHeight = 32.sp,
                                            color = TextPrimary
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    if (viewModel.selectedType == "Joke" && viewModel.currentAdditional != null) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        HorizontalDivider(
                                            color = SecondaryAccentKey.copy(alpha = 0.3f),
                                            thickness = 1.dp,
                                            modifier = Modifier.fillMaxWidth(0.3f)
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = viewModel.currentAdditional ?: "",
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = FontFamily.Serif,
                                                fontWeight = FontWeight.Bold,
                                                fontStyle = FontStyle.Italic,
                                                fontSize = 18.sp,
                                                lineHeight = 28.sp,
                                                color = DarkForest
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    if (viewModel.selectedType == "Quote") {
                                        Spacer(modifier = Modifier.height(24.dp))
                                        Text(
                                            text = "— ${viewModel.currentAdditional ?: "Unknown"}",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontFamily = FontFamily.SansSerif,
                                                letterSpacing = 1.sp,
                                                fontSize = 14.sp,
                                                color = TextSecondary
                                            ),
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(32.dp))
                            HorizontalDivider(color = SecondaryAccentKey.copy(alpha = 0.3f), thickness = 1.dp)
                            Spacer(modifier = Modifier.height(20.dp))

                            // Card Footer controls (Categories, Copy, Share, Heart Favorites)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Category name label badge
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(LightPebble)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (viewModel.selectedType == "Joke") Icons.Default.SentimentVerySatisfied else Icons.Default.FormatQuote,
                                        contentDescription = "Category",
                                        tint = DarkForest,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = viewModel.currentCategory,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = DarkForest,
                                            fontFamily = FontFamily.SansSerif
                                        )
                                    )
                                }

                                // Interactive share/actions
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Clipboard copy
                                    IconButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(currentTextToCopy))
                                            Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("copy_card_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy Content",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    // Android Share Intent trigger
                                    IconButton(
                                        onClick = {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, currentTextToCopy)
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share with"))
                                        },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("share_card_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Share Content",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    // Room Save/Delete toggle Favorite
                                    IconButton(
                                        onClick = { viewModel.toggleFavoriteCurrent() },
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (viewModel.isCurrentFavorited) RedCoral.copy(alpha = 0.1f)
                                                else Color.Transparent
                                            )
                                            .testTag("favorite_card_button")
                                    ) {
                                        Icon(
                                            imageVector = if (viewModel.isCurrentFavorited) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = "Toggle Saved State",
                                            tint = if (viewModel.isCurrentFavorited) RedCoral else TextSecondary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Big Action Button centered
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = { viewModel.fetchNext() },
                        enabled = !viewModel.isLoading,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryAccentKey,
                            contentColor = Color.White,
                            disabledContainerColor = PrimaryAccentKey.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(56.dp)
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(50.dp),
                                ambientColor = PrimaryAccentKey.copy(alpha = 0.3f),
                                spotColor = PrimaryAccentKey.copy(alpha = 0.3f)
                            )
                            .testTag("generate_button"),
                        contentPadding = PaddingValues(horizontal = 24.dp)
                    ) {
                        if (viewModel.isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Fetch Next",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (viewModel.selectedType == "Joke") "SURPRISE ME" else "INSPIRE ME",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp,
                                    fontFamily = FontFamily.SansSerif
                                )
                            )
                        }
                    }
                }
            }

            // Saved Favorites Container Section
            item {
                Spacer(modifier = Modifier.height(36.dp))
                FavoritesHeader(count = favorites.size)
            }

            if (favorites.isEmpty()) {
                item {
                    EmptyFavoritesCard()
                }
            } else {
                items(favorites, key = { it.id }) { item ->
                    FavoriteItemRow(
                        item = item,
                        onDeleteClick = { viewModel.removeFavorite(item) },
                        onRowClick = {
                            viewModel.selectFavorite(item)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CustomSegmentedControl(
    selectedType: String,
    onTypeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(LightPebble)
            .padding(6.dp)
    ) {
        // Toggle 1: Jokes
        val selectedJokes = selectedType == "Joke"
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (selectedJokes) PrimaryAccentKey else Color.Transparent)
                .clickable { onTypeSelected("Joke") }
                .padding(vertical = 12.dp)
                .testTag("mode_tab_joke"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "JOKES",
                color = if (selectedJokes) Color.White else TextSecondary,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.SansSerif
                )
            )
        }

        // Toggle 2: Quotes
        val selectedQuotes = selectedType == "Quote"
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (selectedQuotes) PrimaryAccentKey else Color.Transparent)
                .clickable { onTypeSelected("Quote") }
                .padding(vertical = 12.dp)
                .testTag("mode_tab_quote"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "QUOTES",
                color = if (selectedQuotes) Color.White else TextSecondary,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.SansSerif
                )
            )
        }
    }
}

@Composable
fun CategoryFilterRow(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf("Any", "Programming", "Misc", "Pun", "Spooky")

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        items(categories) { category ->
            val isSelected = selectedCategory == category
            val displayTitle = if (category == "Misc") "General" else category
            
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .background(if (isSelected) PrimaryAccentKey else SurfaceWhite)
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isSelected) PrimaryAccentKey else SecondaryAccentKey.copy(alpha = 0.6f)
                        ),
                        RoundedCornerShape(30.dp)
                    )
                    .clickable { onCategorySelected(category) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("category_chip_$category"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayTitle,
                    color = if (isSelected) Color.White else TextPrimary,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontFamily = FontFamily.SansSerif
                    )
                )
            }
        }
    }
}

@Composable
fun NetworkStateBadge(
    isOffline: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .background(if (isOffline) Color(0xFFFDF4E5) else Color(0xFFE8F6F0))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Blinking indicator dot
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (isOffline) Color(0xFFD97706) else Color(0xFF10B981))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (isOffline) "OFFLINE CACHE" else "LIVE WIFI",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            fontFamily = FontFamily.SansSerif,
            color = if (isOffline) Color(0xFFB45309) else Color(0xFF047857)
        )
    }
}

@Composable
fun FavoritesHeader(
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "SAVED FAVORITES",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                fontFamily = FontFamily.SansSerif,
                color = PrimaryAccentKey
            )
        )
        // Bubble Badge
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(SecondaryAccentKey)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = count.toString(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun EmptyFavoritesCard(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, SecondaryAccentKey.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Star Placeholder",
                    tint = SecondaryAccentKey,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No saved bits yet.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif,
                    color = TextPrimary
                )
                Text(
                    text = "Tap the heart icon on any joke or quote\nto save it here for offline browsing.",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun FavoriteItemRow(
    item: FavoriteItem,
    onDeleteClick: () -> Unit,
    onRowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp)
            .clickable { onRowClick() },
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SecondaryAccentKey.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Type Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (item.type == "JOKE") Color(0xFFE8F2EE) else Color(0xFFF1EDE4)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.type,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.type == "JOKE") DarkForest else TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "#${item.category}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.content,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Serif,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.additionalContent != null) {
                    Text(
                        text = if (item.type == "JOKE") "Punchline: ${item.additionalContent}" else "— ${item.additionalContent}",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Serif,
                        color = if (item.type == "JOKE") DarkForest else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontStyle = FontStyle.Italic,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { onDeleteClick() },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete item",
                    tint = RedCoral.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
