package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IntimacyShift
import com.example.data.model.PositionsData
import com.example.data.model.QualityTimeLevel
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppTopBar(
    viewModel: MainViewModel,
    title: String,
    canNavigateBack: Boolean = false,
    onNavigateBack: () -> Unit = {}
) {
    val isStealth by viewModel.isStealthMode.collectAsState()
    val language by viewModel.language.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    val displayTitle = if (isStealth) {
        if (language == "bn") "ব্যক্তিগত স্বাস্থ্য ডায়েরি" else "Personal Wellness Journal"
    } else {
        title
    }

    val firstLetter = userProfile?.fullName?.firstOrNull()?.uppercase() ?: "U"
    val todayFormatted = remember(language) {
        val sdf = SimpleDateFormat("EEEE, d MMMM", if (language == "bn") Locale("bn") else Locale.ENGLISH)
        sdf.format(Date())
    }

    Surface(
        color = ImmersiveBackground,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left profile / back + greeting
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (canNavigateBack) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassFillColor)
                            .border(1.dp, GlassBorderColor, RoundedCornerShape(14.dp))
                            .clickable { onNavigateBack() }
                            .testTag("back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(RoseGradientBrush)
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            .clickable { viewModel.navigateTo(AppScreen.USER_PROFILE) }
                            .testTag("profile_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = firstLetter,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                Column {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            letterSpacing = 0.2.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isStealth) {
                            if (language == "bn") "গোপনীয় মোড সক্রিয়" else "Stealth Active"
                        } else todayFormatted,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isStealth) RoseAccentPrimary else TextMuted,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
            }

            // Right action buttons with glass morphism
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Language switch glass button
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassFillColor)
                        .border(1.dp, GlassBorderColor, RoundedCornerShape(14.dp))
                        .clickable { viewModel.toggleLanguage() }
                        .padding(horizontal = 10.dp)
                        .testTag("language_toggle_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (language == "bn") "ENG" else "বাং",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = RoseAccentPrimary
                        )
                    )
                }

                // Stealth Toggle
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isStealth) RoseAccentPrimary.copy(alpha = 0.2f) else GlassFillColor)
                        .border(
                            1.dp,
                            if (isStealth) RoseAccentPrimary.copy(alpha = 0.5f) else GlassBorderColor,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { viewModel.toggleStealthMode() }
                        .testTag("stealth_toggle_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isStealth) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Stealth Mode",
                        tint = if (isStealth) RoseAccentPrimary else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Instant Panic Safe Decoy
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(RoseAccentPrimaryVariant.copy(alpha = 0.15f))
                        .border(1.dp, RoseAccentPrimaryVariant.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .clickable { viewModel.triggerPanicLock() }
                        .testTag("panic_lock_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Panic Lock",
                        tint = RoseAccentPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AppBottomBar(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    language: String,
    isStealth: Boolean
) {
    Surface(
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
        ) {
            // Glass Nav Container
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.dp, GlassBorderColor, RoundedCornerShape(26.dp)),
                color = ImmersiveSurface.copy(alpha = 0.88f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Dashboard Item
                    NavItem(
                        icon = Icons.Default.Dashboard,
                        label = if (language == "bn") "ড্যাশবোর্ড" else "Home",
                        isSelected = currentScreen == AppScreen.DASHBOARD,
                        onClick = { onNavigate(AppScreen.DASHBOARD) },
                        testTag = "nav_dashboard"
                    )

                    // Calendar Item
                    NavItem(
                        icon = Icons.Default.CalendarMonth,
                        label = if (language == "bn") "ক্যালেন্ডার" else "Calendar",
                        isSelected = currentScreen == AppScreen.CALENDAR,
                        onClick = { onNavigate(AppScreen.CALENDAR) },
                        testTag = "nav_calendar"
                    )

                    // Spacer for Center Floating Action
                    Spacer(modifier = Modifier.width(48.dp))

                    // Period Tracker Item
                    NavItem(
                        icon = Icons.Default.WaterDrop,
                        label = if (language == "bn") "পিরিয়ড" else "Cycle",
                        isSelected = currentScreen == AppScreen.PERIOD_TRACKER,
                        onClick = { onNavigate(AppScreen.PERIOD_TRACKER) },
                        testTag = "nav_period"
                    )

                    // Settings Item
                    NavItem(
                        icon = Icons.Default.Settings,
                        label = if (language == "bn") "সেটিংস" else "More",
                        isSelected = currentScreen in listOf(AppScreen.SETTINGS, AppScreen.ANALYTICS, AppScreen.TIMELINE, AppScreen.PARTNERS),
                        onClick = { onNavigate(AppScreen.SETTINGS) },
                        testTag = "nav_settings"
                    )
                }
            }

            // Center Floating Intimacy Log Button
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-6).dp)
                    .size(54.dp)
                    .shadow(12.dp, CircleShape, spotColor = RoseAccentPrimaryVariant)
                    .clip(CircleShape)
                    .background(RoseGradientBrush)
                    .border(3.dp, ImmersiveBackground, CircleShape)
                    .clickable { onNavigate(AppScreen.INTIMACY_LOG_FORM) }
                    .testTag("nav_intimacy"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isStealth) Icons.Default.FavoriteBorder else Icons.Default.Favorite,
                    contentDescription = "Intimacy Log",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) RoseAccentPrimary else TextMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) RoseAccentPrimary else TextMuted
            )
        )
    }
}

/**
 * Visual badge and level card for Quality Time with Immersive styling
 */
@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(100.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(ImmersiveSurfaceContainer)
            .border(1.dp, GlassBorderColor, RoundedCornerShape(24.dp))
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null, tint = RoseAccentPrimary, modifier = Modifier.size(20.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Visual badge and level card for Quality Time with Immersive styling
 */
@Composable
fun QualityTimeLevelBadge(
    minutes: Int,
    language: String = "bn",
    modifier: Modifier = Modifier
) {
    val level = QualityTimeLevel.fromMinutes(minutes)
    val title = if (language == "bn") level.titleBn else level.titleEn

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ImmersiveGlassCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, RoseAccentPrimary.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(level.badge, fontSize = 20.sp)
            Column {
                Text(
                    text = "$title ($minutes min)",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = if (language == "bn") "কোয়ালিটি টাইম লেভেল" else "Quality Time Level",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = RoseAccentPrimary,
                        letterSpacing = 0.5.sp
                    )
                )
            }
        }
    }
}

/**
 * Compact shift chart indicator (Morning, Afternoon, Evening, Night) with Immersive theme
 */
@Composable
fun ShiftChartIndicator(
    selectedShift: String,
    onSelectShift: (String) -> Unit,
    language: String = "bn"
) {
    val shifts = listOf(
        Triple(IntimacyShift.MORNING.name, "☀️", if (language == "bn") "সকাল" else "Morning"),
        Triple(IntimacyShift.AFTERNOON.name, "🌤️", if (language == "bn") "দুপুর" else "Afternoon"),
        Triple(IntimacyShift.EVENING.name, "🌅", if (language == "bn") "সন্ধ্যা" else "Evening"),
        Triple(IntimacyShift.NIGHT.name, "🌙", if (language == "bn") "রাত" else "Night")
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ImmersiveSurfaceContainer)
            .border(1.dp, GlassBorderColor, RoundedCornerShape(20.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        shifts.forEach { (shiftName, emoji, label) ->
            val isSelected = selectedShift == shiftName
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isSelected) RoseGradientBrush else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .clickable { onSelectShift(shiftName) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(emoji, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSelected) Color.White else TextMuted,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    )
                }
            }
        }
    }
}

/**
 * Multi-select 50 positions grid with tasteful non-explicit symbols & editable position names
 */
@Composable
fun SexPositionsGrid(
    selectedPositions: List<String>,
    onTogglePosition: (String) -> Unit,
    language: String = "bn"
) {
    var searchQuery by remember { mutableStateOf("") }
    val positions = PositionsData.default50Positions

    val filteredPositions = remember(searchQuery, language) {
        if (searchQuery.isBlank()) positions
        else positions.filter {
            it.defaultNameEn.contains(searchQuery, ignoreCase = true) ||
                    it.defaultNameBn.contains(searchQuery, ignoreCase = true) ||
                    it.categoryEn.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(if (language == "bn") "৫০টি পজিশন খুঁজুন..." else "Search 50 positions...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = RoseAccentPrimary) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ImmersiveSurfaceContainer,
                unfocusedContainerColor = ImmersiveSurfaceContainer,
                focusedBorderColor = RoseAccentPrimary,
                unfocusedBorderColor = GlassBorderColor,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            singleLine = true
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.height(270.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredPositions) { item ->
                val name = if (language == "bn") item.defaultNameBn else item.defaultNameEn
                val isSelected = selectedPositions.contains(item.defaultNameEn) || selectedPositions.contains(item.defaultNameBn)

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) RosePrimaryContainer.copy(alpha = 0.8f) else ImmersiveSurfaceContainer
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) RoseAccentPrimary else GlassBorderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onTogglePosition(if (language == "bn") item.defaultNameBn else item.defaultNameEn)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(item.iconSymbol, fontSize = 20.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = if (isSelected) RoseOnPrimaryContainer else TextPrimary
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (language == "bn") item.categoryBn else item.categoryEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = TextMuted
                            )
                        }
                        if (isSelected) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = RoseAccentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
