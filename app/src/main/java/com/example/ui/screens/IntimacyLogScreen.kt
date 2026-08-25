package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.AppTopBar
import com.example.ui.components.QualityTimeLevelBadge
import com.example.ui.components.SexPositionsGrid
import com.example.ui.components.ShiftChartIndicator
import com.example.ui.theme.*
import com.example.util.DateUtils
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IntimacyLogScreen(viewModel: MainViewModel) {
    val allPartners by viewModel.allPartners.collectAsState()
    val editingLog by viewModel.editingIntimacyLog.collectAsState()
    val customPlaces by viewModel.customPlaces.collectAsState()
    val customActivities by viewModel.customActivities.collectAsState()
    val language by viewModel.language.collectAsState()
    val isStealth by viewModel.isStealthMode.collectAsState()

    val log = editingLog ?: IntimacyLog(
        partnerId = allPartners.firstOrNull()?.id ?: "",
        date = DateUtils.getCurrentDate(),
        dayOfWeek = DateUtils.getDayOfWeek(DateUtils.getCurrentDate(), language)
    )

    // Form states
    var partnerId by remember(log) { mutableStateOf(log.partnerId.ifBlank { allPartners.firstOrNull()?.id ?: "" }) }
    val currentPartner = allPartners.firstOrNull { it.id == partnerId }
    val isLifePartner = currentPartner?.isLifePartner == true

    var date by remember(log) { mutableStateOf(log.date.ifBlank { DateUtils.getCurrentDate() }) }
    var dayOfWeek by remember(date, language) { mutableStateOf(DateUtils.getDayOfWeek(date, language)) }
    var checkInTime by remember(log) { mutableStateOf(log.checkInTime.ifBlank { "10:00 PM" }) }
    var checkOutTime by remember(log) { mutableStateOf(log.checkOutTime.ifBlank { "11:30 PM" }) }
    var shift by remember(log) { mutableStateOf(log.shift) }
    var location by remember(log) { mutableStateOf(log.location) }
    var place by remember(log) { mutableStateOf(log.place) }
    var photoCaptured by remember(log) { mutableStateOf(log.photoCaptured) }
    var videoRecorded by remember(log) { mutableStateOf(log.videoRecorded) }
    var protectionUsed by remember(log) { mutableStateOf(log.protectionUsed) }
    var contraceptionMethod by remember(log) { mutableStateOf(log.contraceptionMethod) }
    var medicineTaken by remember(log) { mutableStateOf(log.medicineTaken) }
    var outfit by remember(log) { mutableStateOf(log.outfit) }
    var accessories by remember(log) { mutableStateOf(log.accessories) }
    var personalNotes by remember(log) { mutableStateOf(log.personalNotes) }
    var sexType by remember(log) { mutableStateOf(log.sexType) }

    // Activities & Positions
    var selectedCoupleActivities by remember(log) {
        mutableStateOf(log.coupleActivities.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet())
    }
    var selectedSexualActivities by remember(log) {
        mutableStateOf(log.sexualActivities.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet())
    }
    var selectedPositions by remember(log) {
        mutableStateOf(log.selectedPositions.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet())
    }

    // Dynamic Rounds & Quality Time
    var personalRounds by remember(log) { mutableStateOf(log.personalRounds.coerceAtLeast(1)) }
    var partnerRounds by remember(log) { mutableStateOf(log.partnerRounds.coerceAtLeast(1)) }

    // Dynamic list of round durations
    val initialRoundDurations = remember(log, personalRounds) {
        val split = log.roundDurations.split(",").mapNotNull { it.trim().toIntOrNull() }
        val list = split.toMutableList()
        while (list.size < personalRounds) list.add(15)
        list.take(personalRounds)
    }
    var roundDurationsList by remember(personalRounds) {
        mutableStateOf(initialRoundDurations)
    }

    val totalQualityTime = remember(roundDurationsList) {
        roundDurationsList.sum()
    }

    // Ratings
    var userRating by remember(log) { mutableStateOf(log.userRating) }
    var partnerRating by remember(log) { mutableStateOf(log.partnerRating) }
    val overallRating by remember(userRating, partnerRating, totalQualityTime) {
        derivedStateOf {
            val base = (userRating + partnerRating) / 2.0
            val bonus = if (totalQualityTime >= 30) 0.5 else 0.0
            (base + bonus).coerceIn(1.0, 5.0)
        }
    }
    var notesVisibility by remember(log) { mutableStateOf(log.notesVisibility) }

    // Custom Place / Activity dialogs
    var showAddPlaceDialog by remember { mutableStateOf(false) }
    var newPlaceName by remember { mutableStateOf("") }

    var showAddActivityDialog by remember { mutableStateOf(false) }
    var newActivityName by remember { mutableStateOf("") }
    var isNewActivitySexual by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ImmersiveBackground,
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = if (editingLog != null) (if (language == "bn") "লগ সম্পাদনা" else "Edit Intimacy Log")
                else viewModel.getString("add_intimacy_log"),
                canNavigateBack = true,
                onNavigateBack = { viewModel.navigateTo(AppScreen.DASHBOARD) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Partner Selector Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = viewModel.getString("partner"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allPartners.forEach { p ->
                            val isSelected = partnerId == p.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { partnerId = p.id },
                                label = { Text(if (p.isLifePartner) "${p.name} (Life Partner)" else p.name) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(android.graphics.Color.parseColor(p.colorHex)))
                                    )
                                },
                                modifier = Modifier.testTag("log_partner_select_${p.id}")
                            )
                        }
                    }
                }
            }

            // Date & Shift Section
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = date,
                            onValueChange = {
                                date = it
                                dayOfWeek = DateUtils.getDayOfWeek(it, language)
                            },
                            label = { Text(viewModel.getString("date")) },
                            leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("log_date_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = dayOfWeek,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(viewModel.getString("day_of_week")) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Special rule: If NOT Life Partner, show Check-in and Check-out
                    if (!isLifePartner) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = checkInTime,
                                onValueChange = { checkInTime = it },
                                label = { Text(viewModel.getString("check_in")) },
                                leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = checkOutTime,
                                onValueChange = { checkOutTime = it },
                                label = { Text(viewModel.getString("check_out")) },
                                leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    // Shift indicator chart
                    Text(
                        text = viewModel.getString("shift"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    ShiftChartIndicator(
                        selectedShift = shift,
                        onSelectShift = { shift = it },
                        language = language
                    )
                }
            }

            // Quality Time & Dynamic Rounds Section
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = viewModel.getString("quality_time_level"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = personalRounds.toString(),
                            onValueChange = {
                                val count = it.toIntOrNull() ?: 1
                                val safeCount = count.coerceIn(1, 10)
                                personalRounds = safeCount
                                val updated = roundDurationsList.toMutableList()
                                while (updated.size < safeCount) updated.add(15)
                                roundDurationsList = updated.take(safeCount)
                            },
                            label = { Text(viewModel.getString("personal_rounds")) },
                            leadingIcon = { Icon(Icons.Default.Repeat, contentDescription = null) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("personal_rounds_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = partnerRounds.toString(),
                            onValueChange = { partnerRounds = (it.toIntOrNull() ?: 1).coerceIn(1, 10) },
                            label = { Text(viewModel.getString("partner_rounds")) },
                            leadingIcon = { Icon(Icons.Default.Group, contentDescription = null) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Dynamic round duration inputs
                    Text(
                        text = if (language == "bn") "প্রতিটি রাউন্ডের সময়কাল ও অর্জিত ব্যাজ:" else "Round durations & awarded badges:",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                    )

                    for (i in 0 until personalRounds) {
                        val duration = roundDurationsList.getOrElse(i) { 15 }
                        val level = QualityTimeLevel.fromMinutes(duration)
                        val levelTitle = if (language == "bn") level.titleBn else level.titleEn

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(level.badge, fontSize = 24.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${if (language == "bn") "রাউন্ড" else "Round"} ${i + 1}: $levelTitle",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "$duration ${if (language == "bn") "মিনিট" else "minutes"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                Slider(
                                    value = duration.toFloat(),
                                    onValueChange = { newVal ->
                                        val updated = roundDurationsList.toMutableList()
                                        if (i < updated.size) {
                                            updated[i] = newVal.toInt()
                                            roundDurationsList = updated
                                        }
                                    },
                                    valueRange = 5f..90f,
                                    steps = 16,
                                    modifier = Modifier.width(130.dp)
                                )
                            }
                        }
                    }

                    // Total Quality Time Badge
                    QualityTimeLevelBadge(
                        minutes = totalQualityTime,
                        language = language,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Location & Place Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = viewModel.getString("place"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    val allPlacesList = remember(customPlaces) {
                        PositionsData.defaultPlaces + customPlaces.map { it.name }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allPlacesList.forEach { p ->
                            FilterChip(
                                selected = place == p,
                                onClick = { place = p },
                                label = { Text(p) }
                            )
                        }

                        AssistChip(
                            onClick = { showAddPlaceDialog = true },
                            label = { Text(viewModel.getString("add_custom_place")) },
                            leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }
            }

            // Protection & Health Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = viewModel.getString("protection"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            ProtectionStatus.YES.name to viewModel.getString("yes"),
                            ProtectionStatus.NO.name to viewModel.getString("no"),
                            ProtectionStatus.NOT_APPLICABLE.name to viewModel.getString("not_applicable")
                        ).forEach { (statusKey, label) ->
                            FilterChip(
                                selected = protectionUsed == statusKey,
                                onClick = { protectionUsed = statusKey },
                                label = { Text(label) }
                            )
                        }
                    }

                    if (protectionUsed == ProtectionStatus.YES.name) {
                        OutlinedTextField(
                            value = contraceptionMethod,
                            onValueChange = { contraceptionMethod = it },
                            label = { Text(viewModel.getString("contraception_method")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = medicineTaken,
                            onCheckedChange = { medicineTaken = it }
                        )
                        Text(viewModel.getString("medicine_taken"), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Special rule: Type of sex (only for additional partners, not Life Partner)
            if (!isLifePartner) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (language == "bn") "মিলনের ধরণ (Couple / Group)" else "Sex Type",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = sexType == SexType.COUPLE.name,
                                onClick = { sexType = SexType.COUPLE.name },
                                label = { Text("Couple") }
                            )
                            FilterChip(
                                selected = sexType == SexType.GROUP.name,
                                onClick = { sexType = SexType.GROUP.name },
                                label = { Text("Group") }
                            )
                        }
                    }
                }
            }

            // Couple Activities Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = viewModel.getString("couple_activities"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    val allCoupleAct = remember(customActivities) {
                        PositionsData.defaultCoupleActivities + customActivities.filter { !it.isSexual }.map { it.name }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allCoupleAct.forEach { act ->
                            val isSelected = selectedCoupleActivities.contains(act)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedCoupleActivities = if (isSelected) selectedCoupleActivities - act else selectedCoupleActivities + act
                                },
                                label = { Text(act) }
                            )
                        }
                        AssistChip(
                            onClick = {
                                isNewActivitySexual = false
                                showAddActivityDialog = true
                            },
                            label = { Text("+ ${if (language == "bn") "নতুন" else "Add"}") }
                        )
                    }
                }
            }

            // Sexual Activities Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = viewModel.getString("sexual_activities"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    val allSexAct = remember(customActivities) {
                        PositionsData.defaultSexualActivities + customActivities.filter { it.isSexual }.map { it.name }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allSexAct.forEach { act ->
                            val isSelected = selectedSexualActivities.contains(act)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedSexualActivities = if (isSelected) selectedSexualActivities - act else selectedSexualActivities + act
                                },
                                label = { Text(act) }
                            )
                        }
                        AssistChip(
                            onClick = {
                                isNewActivitySexual = true
                                showAddActivityDialog = true
                            },
                            label = { Text("+ ${if (language == "bn") "নতুন" else "Add"}") }
                        )
                    }
                }
            }

            // 50 Positions Grid Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = viewModel.getString("sex_positions"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (language == "bn") "পছন্দের পজিশন নির্বাচন করুন (অ্যাবস্ট্রাক্ট আইকনসহ):" else "Select practiced positions:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    SexPositionsGrid(
                        selectedPositions = selectedPositions.toList(),
                        onTogglePosition = { pos ->
                            selectedPositions = if (selectedPositions.contains(pos)) selectedPositions - pos else selectedPositions + pos
                        },
                        language = language
                    )
                }
            }

            // Performance Ratings & Notes
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = viewModel.getString("user_rating"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    StarRatingBar(rating = userRating, onRatingChanged = { userRating = it })

                    Text(
                        text = viewModel.getString("partner_rating"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    StarRatingBar(rating = partnerRating, onRatingChanged = { partnerRating = it })

                    Text(
                        text = "${viewModel.getString("overall_rating")}: ${"%.1f".format(overallRating)} ⭐",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = personalNotes,
                        onValueChange = { personalNotes = it },
                        label = { Text(viewModel.getString("personal_notes")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 3
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = notesVisibility == NotesVisibility.OWNER_ONLY.name,
                            onClick = { notesVisibility = NotesVisibility.OWNER_ONLY.name },
                            label = { Text(viewModel.getString("owner_only")) }
                        )
                        FilterChip(
                            selected = notesVisibility == NotesVisibility.SHARED_WITH_PARTNER.name,
                            onClick = { notesVisibility = NotesVisibility.SHARED_WITH_PARTNER.name },
                            label = { Text(viewModel.getString("shared_with_partner")) }
                        )
                    }
                }
            }

            // Save Button
            Button(
                onClick = {
                    val updatedLog = log.copy(
                        partnerId = partnerId,
                        date = date,
                        dayOfWeek = dayOfWeek,
                        checkInTime = if (isLifePartner) "" else checkInTime,
                        checkOutTime = if (isLifePartner) "" else checkOutTime,
                        shift = shift,
                        location = location,
                        place = place,
                        photoCaptured = photoCaptured,
                        videoRecorded = videoRecorded,
                        protectionUsed = protectionUsed,
                        contraceptionMethod = contraceptionMethod,
                        medicineTaken = medicineTaken,
                        outfit = outfit,
                        accessories = accessories,
                        personalNotes = personalNotes,
                        coupleActivities = selectedCoupleActivities.joinToString(","),
                        sexualActivities = selectedSexualActivities.joinToString(","),
                        sexType = if (isLifePartner) SexType.COUPLE.name else sexType,
                        selectedPositions = selectedPositions.joinToString(","),
                        personalRounds = personalRounds,
                        partnerRounds = partnerRounds,
                        roundDurations = roundDurationsList.joinToString(","),
                        totalQualityTimeMinutes = totalQualityTime,
                        userRating = userRating,
                        partnerRating = partnerRating,
                        overallRating = overallRating,
                        notesVisibility = notesVisibility
                    )
                    viewModel.saveIntimacyLog(updatedLog)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_intimacy_log_btn")
            ) {
                Text(
                    text = viewModel.getString("save_log"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // Add Custom Place Dialog
    if (showAddPlaceDialog) {
        AlertDialog(
            onDismissRequest = { showAddPlaceDialog = false },
            title = { Text(viewModel.getString("add_custom_place")) },
            text = {
                OutlinedTextField(
                    value = newPlaceName,
                    onValueChange = { newPlaceName = it },
                    placeholder = { Text("e.g., Balcony, Luxury Hotel...") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newPlaceName.isNotBlank()) {
                        viewModel.addCustomPlace(newPlaceName)
                        place = newPlaceName.trim()
                        newPlaceName = ""
                        showAddPlaceDialog = false
                    }
                }) {
                    Text(viewModel.getString("save_log"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPlaceDialog = false }) {
                    Text(viewModel.getString("cancel"))
                }
            }
        )
    }

    // Add Custom Activity Dialog
    if (showAddActivityDialog) {
        AlertDialog(
            onDismissRequest = { showAddActivityDialog = false },
            title = { Text(if (isNewActivitySexual) "নতুন ঘনিষ্ঠ কর্মকাণ্ড" else "নতুন যুগল কর্মকাণ্ড") },
            text = {
                OutlinedTextField(
                    value = newActivityName,
                    onValueChange = { newActivityName = it },
                    placeholder = { Text("Enter activity name...") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newActivityName.isNotBlank()) {
                        viewModel.addCustomActivity(newActivityName, isNewActivitySexual)
                        if (isNewActivitySexual) {
                            selectedSexualActivities = selectedSexualActivities + newActivityName.trim()
                        } else {
                            selectedCoupleActivities = selectedCoupleActivities + newActivityName.trim()
                        }
                        newActivityName = ""
                        showAddActivityDialog = false
                    }
                }) {
                    Text(viewModel.getString("save_log"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddActivityDialog = false }) {
                    Text(viewModel.getString("cancel"))
                }
            }
        )
    }
}

@Composable
fun StarRatingBar(
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    maxStars: Int = 5
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (i in 1..maxStars) {
            IconButton(
                onClick = { onRatingChanged(i) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (i <= rating) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = "$i Stars",
                    tint = if (i <= rating) Color(0xFFFFB300) else MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}
