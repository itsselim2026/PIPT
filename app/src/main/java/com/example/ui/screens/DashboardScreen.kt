package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.AppBottomBar
import com.example.ui.components.AppTopBar
import com.example.ui.components.QualityTimeLevelBadge
import com.example.ui.theme.*
import com.example.util.DateUtils
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val allPartners by viewModel.allPartners.collectAsState()
    val allLogs by viewModel.allIntimacyLogs.collectAsState()
    val allMemories by viewModel.allMemories.collectAsState()
    val allCycles by viewModel.allPeriodCycles.collectAsState()
    val selectedPartnerId by viewModel.selectedPartnerFilterId.collectAsState()
    val language by viewModel.language.collectAsState()
    val isStealth by viewModel.isStealthMode.collectAsState()

    var showFabMenu by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }

    val lifePartner = allPartners.firstOrNull { it.isLifePartner } ?: allPartners.firstOrNull()
    val activePartner = if (selectedPartnerId == null) lifePartner else allPartners.firstOrNull { it.id == selectedPartnerId }

    // Relationship days
    val relationshipDays = if (activePartner != null) {
        DateUtils.calculateRelationshipDays(activePartner.relationshipStartDate)
    } else 0L

    // Filter logs for selected partner
    val filteredLogs = if (selectedPartnerId == null) {
        allLogs
    } else {
        allLogs.filter { it.partnerId == selectedPartnerId }
    }

    // Latest period cycle for active partner
    val latestCycle = allCycles.firstOrNull { it.partnerId == (activePartner?.id ?: "") }
    val periodEstimates = if (latestCycle != null) {
        DateUtils.estimatePeriodPredictions(latestCycle.startDate, latestCycle.cycleLengthDays)
    } else null

    // Pulse animation for active partner dot
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Scaffold(
        containerColor = ImmersiveBackground,
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = viewModel.getString("app_title")
            )
        },
        bottomBar = {
            AppBottomBar(
                currentScreen = AppScreen.DASHBOARD,
                onNavigate = { viewModel.navigateTo(it) },
                language = language,
                isStealth = isStealth
            )
        },
        floatingActionButton = {
            Box(contentAlignment = Alignment.BottomEnd) {
                FloatingActionButton(
                    onClick = { showFabMenu = !showFabMenu },
                    containerColor = RoseAccentPrimary,
                    contentColor = RoseOnPrimary,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = RoseAccentPrimaryVariant)
                        .testTag("quick_add_fab")
                ) {
                    Icon(
                        imageVector = if (showFabMenu) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = "Quick Add"
                    )
                }

                DropdownMenu(
                    expanded = showFabMenu,
                    onDismissRequest = { showFabMenu = false },
                    modifier = Modifier
                        .background(ImmersiveSurfaceContainer)
                        .border(1.dp, GlassBorderColor, RoundedCornerShape(16.dp))
                ) {
                    DropdownMenuItem(
                        text = { Text(viewModel.getString("add_intimacy_log"), color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null, tint = RoseAccentPrimary) },
                        onClick = {
                            showFabMenu = false
                            viewModel.startNewIntimacyLog(selectedPartnerId)
                        },
                        modifier = Modifier.testTag("fab_add_intimacy")
                    )
                    DropdownMenuItem(
                        text = { Text(viewModel.getString("add_period_log"), color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Default.WaterDrop, contentDescription = null, tint = CoralSecondary) },
                        onClick = {
                            showFabMenu = false
                            viewModel.startNewPeriodCycle(activePartner?.id ?: "")
                        },
                        modifier = Modifier.testTag("fab_add_period")
                    )
                    DropdownMenuItem(
                        text = { Text(viewModel.getString("add_masturbation_log"), color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = VioletTertiary) },
                        onClick = {
                            showFabMenu = false
                            viewModel.navigateTo(AppScreen.SELF_LOG_FORM)
                        },
                        modifier = Modifier.testTag("fab_add_self_log")
                    )
                    DropdownMenuItem(
                        text = { Text(viewModel.getString("add_memory"), color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color(0xFFFFB74D)) },
                        onClick = {
                            showFabMenu = false
                            viewModel.navigateTo(AppScreen.TIMELINE)
                        },
                        modifier = Modifier.testTag("fab_add_memory")
                    )
                    DropdownMenuItem(
                        text = { Text(viewModel.getString("add_note"), color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null, tint = TextSecondary) },
                        onClick = {
                            showFabMenu = false
                            showAddNoteDialog = true
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))

                // Stats 2-Grid (Relationship Days & Logs)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ImmersiveStatCard(
                        category = if (language == "bn") "সম্পর্ক" else "RELATIONSHIP",
                        value = "$relationshipDays",
                        unit = if (language == "bn") "দিন" else "days",
                        modifier = Modifier.weight(1f)
                    )
                    ImmersiveStatCard(
                        category = if (language == "bn") "ঘনিষ্ঠতা লগ" else "TOTAL LOGS",
                        value = "${filteredLogs.size}",
                        unit = if (language == "bn") "টি রেকর্ড" else "entries",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Partner selection horizontal chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = (if (language == "bn") "সঙ্গী নির্বাচন" else "PARTNER SELECTION").uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = TextMuted
                    )

                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.PARTNERS) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.GroupAdd,
                            contentDescription = "Manage Partners",
                            tint = RoseAccentPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ImmersiveFilterChip(
                        selected = selectedPartnerId == null,
                        onClick = { viewModel.setSelectedPartnerFilter(null) },
                        label = viewModel.getString("all_partners"),
                        hasCheck = selectedPartnerId == null,
                        testTag = "partner_chip_all"
                    )

                    allPartners.forEach { partner ->
                        val isSelected = selectedPartnerId == partner.id
                        ImmersiveFilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setSelectedPartnerFilter(partner.id) },
                            label = if (partner.isLifePartner) "${partner.name} 💖" else partner.name,
                            dotColor = Color(android.graphics.Color.parseColor(partner.colorHex)),
                            testTag = "partner_chip_${partner.id}"
                        )
                    }
                }
            }

            // Hero Main Partner & Cycle Status Card (Immersive UI Glass Card)
            if (activePartner != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(32.dp))
                            .background(ImmersiveSurfaceContainer)
                            .border(1.dp, GlassBorderColor, RoundedCornerShape(32.dp))
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Top Header: Partner Name + Active Status Badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(RoseAccentPrimary.copy(alpha = pulseAlpha))
                                    )
                                    Text(
                                        text = "${activePartner.name} ${if (activePartner.isLifePartner) "(Life Partner)" else ""}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary,
                                            letterSpacing = 0.3.sp
                                        )
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(RoseAccentPrimary.copy(alpha = 0.18f))
                                        .border(1.dp, RoseAccentPrimary.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (language == "bn") "সক্রিয়" else "ACTIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoseAccentPrimary,
                                            letterSpacing = 1.sp
                                        )
                                    )
                                }
                            }

                            // Middle Section: Cycle Phase
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = (if (language == "bn") "মাসিক চক্র অবস্থা" else "MENSTRUAL CYCLE PHASE").uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMuted,
                                        letterSpacing = 1.2.sp
                                    )
                                )

                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (latestCycle != null) "Day 14" else "Track",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Light,
                                            color = Color(0xFFFEF9C3),
                                            letterSpacing = (-0.5).sp
                                        )
                                    )
                                    Text(
                                        text = if (latestCycle != null) "Ovulation Window" else "Start Cycle",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontStyle = FontStyle.Italic,
                                            color = RoseAccentPrimary
                                        ),
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                            }

                            // Cycle Progress Gradient Bar
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (language == "bn") "চক্র শুরু" else "Cycle Start",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = TextMuted)
                                    )
                                    Text(
                                        text = if (language == "bn") "সমাপ্তি" else "Expected End",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = TextMuted)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                                        .padding(1.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(fraction = 0.5f)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(RoseGradientBrush)
                                    )
                                }
                            }

                            // Bottom Sub-grid: Next Period & Last Intimacy
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = (if (language == "bn") "পরবর্তী মাসিক" else "NEXT PERIOD").uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextMuted,
                                            letterSpacing = 0.8.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = periodEstimates?.first ?: (if (language == "bn") "লগ নেই" else "No log"),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = (if (language == "bn") "সর্বশেষ মিলন" else "LAST INTIMACY").uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextMuted,
                                            letterSpacing = 0.8.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = filteredLogs.firstOrNull()?.let { "${it.date} (${it.shift})" }
                                            ?: (if (language == "bn") "কোনো লগ নেই" else "None yet"),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick navigation shortcuts row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ImmersiveQuickNavButton(
                        label = viewModel.getString("analytics"),
                        icon = Icons.Default.BarChart,
                        onClick = { viewModel.navigateTo(AppScreen.ANALYTICS) }
                    )
                    ImmersiveQuickNavButton(
                        label = viewModel.getString("timeline"),
                        icon = Icons.Default.Timeline,
                        onClick = { viewModel.navigateTo(AppScreen.TIMELINE) }
                    )
                    ImmersiveQuickNavButton(
                        label = viewModel.getString("self_log"),
                        icon = Icons.Default.SelfImprovement,
                        onClick = { viewModel.navigateTo(AppScreen.SELF_LOG_FORM) }
                    )
                    ImmersiveQuickNavButton(
                        label = viewModel.getString("database_erd"),
                        icon = Icons.Default.Schema,
                        onClick = { viewModel.navigateTo(AppScreen.ERD_DOCS) }
                    )
                }
            }

            // Recent Logs Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == "bn") "সাম্প্রতিক ঘনিষ্ঠতা লগ" else "Recent Intimacy Logs",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            letterSpacing = 0.2.sp
                        )
                    )
                    TextButton(onClick = { viewModel.startNewIntimacyLog(selectedPartnerId) }) {
                        Text(
                            text = if (language == "bn") "+ নতুন লগ" else "+ New Log",
                            color = RoseAccentPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (filteredLogs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(ImmersiveSurfaceContainer)
                            .border(1.dp, GlassBorderColor, RoundedCornerShape(24.dp))
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = TextMuted
                            )
                            Text(
                                text = if (language == "bn") "এখনো কোনো লগ নেই। প্রথম লগ যোগ করুন!" else "No logs recorded yet. Create your first record!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            } else {
                items(filteredLogs) { log ->
                    val partner = allPartners.firstOrNull { it.id == log.partnerId }
                    IntimacyLogCard(
                        log = log,
                        partner = partner,
                        language = language,
                        isStealth = isStealth,
                        onEdit = { viewModel.editIntimacyLog(log) },
                        onDelete = { viewModel.deleteIntimacyLog(log.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(90.dp))
            }
        }
    }

    if (showAddNoteDialog) {
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            containerColor = ImmersiveSurface,
            title = { Text(viewModel.getString("add_note"), color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text(if (language == "bn") "আপনার ব্যক্তিগত নোট লিখুন..." else "Write private note...", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ImmersiveSurfaceContainer,
                        unfocusedContainerColor = ImmersiveSurfaceContainer,
                        focusedBorderColor = RoseAccentPrimary,
                        unfocusedBorderColor = GlassBorderColor,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (noteText.isNotBlank()) {
                            viewModel.showToast(if (language == "bn") "নোট সংরক্ষিত হয়েছে" else "Note saved")
                            noteText = ""
                            showAddNoteDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseAccentPrimary)
                ) {
                    Text(viewModel.getString("save_log"), color = RoseOnPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoteDialog = false }) {
                    Text(viewModel.getString("cancel"), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun ImmersiveStatCard(
    category: String,
    value: String,
    unit: String,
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
            Text(
                text = category,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 1.sp
                )
            )

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Light,
                        color = TextPrimary
                    )
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
fun ImmersiveFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    hasCheck: Boolean = false,
    dotColor: Color? = null,
    testTag: String
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) RoseAccentPrimary.copy(alpha = 0.18f) else ImmersiveSurfaceContainer)
            .border(
                1.dp,
                if (selected) RoseAccentPrimary else GlassBorderColor,
                RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            } else if (hasCheck) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = RoseAccentPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }

            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) RoseAccentPrimary else TextSecondary
                )
            )
        }
    }
}

@Composable
fun ImmersiveQuickNavButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ImmersiveSurfaceContainer)
            .border(1.dp, GlassBorderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoseAccentPrimary)
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

@Composable
fun IntimacyLogCard(
    log: IntimacyLog,
    partner: Partner?,
    language: String,
    isStealth: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(ImmersiveSurfaceContainer)
            .border(1.dp, GlassBorderColor, RoundedCornerShape(24.dp))
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (partner != null) Color(android.graphics.Color.parseColor(partner.colorHex))
                                else RoseAccentPrimary
                            )
                    )
                    Text(
                        text = if (isStealth) (if (language == "bn") "রেকর্ড" else "Entry") else (partner?.name ?: "Partner"),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "• ${log.date} (${log.dayOfWeek})",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                Box {
                    IconButton(onClick = { showMenu = true }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = TextMuted)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier
                            .background(ImmersiveSurface)
                            .border(1.dp, GlassBorderColor, RoundedCornerShape(14.dp))
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (language == "bn") "সম্পাদনা" else "Edit", color = TextPrimary) },
                            onClick = {
                                showMenu = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(if (language == "bn") "মুছে ফেলুন" else "Delete", color = Color(0xFFEF4444)) },
                            onClick = {
                                showMenu = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            // Quality time badge
            QualityTimeLevelBadge(
                minutes = log.totalQualityTimeMinutes,
                language = language
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == "bn") "স্থান ও শিফট" else "Place & Shift",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = TextMuted)
                    )
                    Text(
                        text = "${log.place} (${log.shift})",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, color = TextPrimary)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == "bn") "সুরক্ষা" else "Protection",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = TextMuted)
                    )
                    Text(
                        text = if (log.protectionUsed == ProtectionStatus.YES.name) "🛡️ ${if (language == "bn") "ব্যবহৃত (${log.contraceptionMethod})" else "Used"}"
                        else "⚠️ ${if (language == "bn") "ব্যবহৃত হয়নি" else "No"}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = if (log.protectionUsed == ProtectionStatus.YES.name) Color(0xFF34D399) else Color(0xFFF87171)
                        )
                    )
                }
            }

            if (!isStealth && log.selectedPositions.isNotBlank()) {
                Text(
                    text = if (language == "bn") "পজিশন: ${log.selectedPositions}" else "Positions: ${log.selectedPositions}",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoseAccentPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (log.personalNotes.isNotBlank()) {
                Text(
                    text = "\"${log.personalNotes}\"",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontStyle = FontStyle.Italic),
                    color = TextSecondary
                )
            }
        }
    }
}
