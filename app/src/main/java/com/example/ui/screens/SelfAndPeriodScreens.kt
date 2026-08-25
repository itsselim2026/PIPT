package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.AppBottomBar
import com.example.ui.components.AppTopBar
import com.example.ui.theme.*
import com.example.util.DateUtils
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelfLogScreen(viewModel: MainViewModel) {
    val allSelfLogs by viewModel.allSelfLogs.collectAsState()
    val language by viewModel.language.collectAsState()
    val isStealth by viewModel.isStealthMode.collectAsState()

    var date by remember { mutableStateOf(DateUtils.getCurrentDate()) }
    var time by remember { mutableStateOf(DateUtils.getCurrentTime()) }
    var durationMinutes by remember { mutableStateOf(15) }
    var mood by remember { mutableStateOf("Relaxed") }
    var watching by remember { mutableStateOf("Audio / Erotica") }
    var privateNotes by remember { mutableStateOf("") }
    var showAddForm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = viewModel.getString("masturbation_title"),
                canNavigateBack = true,
                onNavigateBack = { viewModel.navigateTo(AppScreen.DASHBOARD) }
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
            FloatingActionButton(
                onClick = { showAddForm = !showAddForm },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(if (showAddForm) Icons.Default.Close else Icons.Default.Add, contentDescription = "Add")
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
                // Guarantee Banner
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = viewModel.getString("private_data_guarantee"),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (showAddForm) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = if (language == "bn") "নতুন সেলফ লগ তৈরি করুন" else "New Self Log Entry",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = date,
                                    onValueChange = { date = it },
                                    label = { Text(viewModel.getString("date")) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                OutlinedTextField(
                                    value = time,
                                    onValueChange = { time = it },
                                    label = { Text(if (language == "bn") "সময়" else "Time") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "${viewModel.getString("duration_minutes")}: $durationMinutes min",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Slider(
                                    value = durationMinutes.toFloat(),
                                    onValueChange = { durationMinutes = it.toInt() },
                                    valueRange = 2f..60f,
                                    steps = 28
                                )
                            }

                            OutlinedTextField(
                                value = mood,
                                onValueChange = { mood = it },
                                label = { Text(viewModel.getString("mood")) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = watching,
                                onValueChange = { watching = it },
                                label = { Text(viewModel.getString("watching_fantasy")) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = privateNotes,
                                onValueChange = { privateNotes = it },
                                label = { Text(viewModel.getString("personal_notes")) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                minLines = 2
                            )

                            Button(
                                onClick = {
                                    viewModel.saveSelfLog(
                                        SelfLog(
                                            date = date,
                                            time = time,
                                            durationMinutes = durationMinutes,
                                            mood = mood,
                                            watching = watching,
                                            privateNotes = privateNotes
                                        )
                                    )
                                    showAddForm = false
                                    privateNotes = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("save_self_log_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(viewModel.getString("save_log"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Self Logs list
            item {
                Text(
                    text = if (language == "bn") "পূর্বে সংরক্ষিত লগসমূহ (${allSelfLogs.size})" else "Previous Logs (${allSelfLogs.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            if (allSelfLogs.isEmpty()) {
                item {
                    Text(
                        text = if (language == "bn") "কোনো রেকর্ড পাওয়া যায়নি।" else "No self logs recorded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                items(allSelfLogs) { log ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("🌿", fontSize = 18.sp)
                                    Text(
                                        text = "${log.date} • ${log.time}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${log.durationMinutes} min • Mood: ${log.mood} • ${log.watching}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (log.privateNotes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "\"${log.privateNotes}\"",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.deleteSelfLog(log.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PeriodTrackerScreen(viewModel: MainViewModel) {
    val allPartners by viewModel.allPartners.collectAsState()
    val allCycles by viewModel.allPeriodCycles.collectAsState()
    val editingCycle by viewModel.editingPeriodCycle.collectAsState()
    val language by viewModel.language.collectAsState()
    val isStealth by viewModel.isStealthMode.collectAsState()

    var partnerId by remember(editingCycle, allPartners) {
        mutableStateOf(editingCycle?.partnerId ?: allPartners.firstOrNull()?.id ?: "")
    }
    val currentPartner = allPartners.firstOrNull { it.id == partnerId }

    var startDate by remember(editingCycle) { mutableStateOf(editingCycle?.startDate ?: DateUtils.getCurrentDate()) }
    var endDate by remember(editingCycle) { mutableStateOf(editingCycle?.endDate ?: "") }
    var cycleLengthDays by remember(editingCycle) { mutableStateOf(editingCycle?.cycleLengthDays ?: 28) }
    var flow by remember(editingCycle) { mutableStateOf(editingCycle?.flow ?: PeriodFlow.MEDIUM.name) }
    var selectedSymptoms by remember(editingCycle) {
        mutableStateOf(editingCycle?.symptoms?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: setOf("Cramps"))
    }
    var mood by remember(editingCycle) { mutableStateOf(editingCycle?.mood ?: "Normal") }
    var notes by remember(editingCycle) { mutableStateOf(editingCycle?.notes ?: "") }

    val partnerCycles = allCycles.filter { it.partnerId == partnerId }
    val latestCycle = partnerCycles.firstOrNull()

    val predictions = remember(startDate, cycleLengthDays) {
        DateUtils.estimatePeriodPredictions(startDate, cycleLengthDays)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = viewModel.getString("period_tracker"),
                canNavigateBack = true,
                onNavigateBack = { viewModel.navigateTo(AppScreen.DASHBOARD) }
            )
        },
        bottomBar = {
            AppBottomBar(
                currentScreen = AppScreen.PERIOD_TRACKER,
                onNavigate = { viewModel.navigateTo(it) },
                language = language,
                isStealth = isStealth
            )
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
                // Partner selection
                Text(
                    text = viewModel.getString("partner"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allPartners.forEach { p ->
                        FilterChip(
                            selected = partnerId == p.id,
                            onClick = { partnerId = p.id },
                            label = { Text(if (p.isLifePartner) "${p.name} 💖" else p.name) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(p.colorHex)))
                                )
                            }
                        )
                    }
                }
            }

            // Predictions Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (language == "bn") "চক্র ও ডিম্বস্ফোটন পূর্বাভাস" else "Cycle & Ovulation Forecast",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(viewModel.getString("next_period"), style = MaterialTheme.typography.labelSmall)
                                Text(
                                    predictions.first,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Column {
                                Text(viewModel.getString("ovulation_estimate"), style = MaterialTheme.typography.labelSmall)
                                Text(
                                    predictions.second,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF8E24AA)
                                )
                            }

                            Column {
                                Text(viewModel.getString("fertile_window"), style = MaterialTheme.typography.labelSmall)
                                Text(
                                    "${predictions.third.first} ~ ${predictions.third.second}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF00897B)
                                )
                            }
                        }

                        Text(
                            text = viewModel.getString("medical_disclaimer"),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Entry Form
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = if (language == "bn") "পিরিয়ড তথ্য লিপিবদ্ধ করুন" else "Log Period Entry",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = startDate,
                                onValueChange = { startDate = it },
                                label = { Text(if (language == "bn") "শুরুর তারিখ" else "Start Date") },
                                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("period_start_date_input"),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = endDate,
                                onValueChange = { endDate = it },
                                label = { Text(if (language == "bn") "শেষের তারিখ" else "End Date") },
                                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "${viewModel.getString("cycle_length")}: $cycleLengthDays days",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Slider(
                                value = cycleLengthDays.toFloat(),
                                onValueChange = { cycleLengthDays = it.toInt() },
                                valueRange = 21f..40f,
                                steps = 18
                            )
                        }

                        // Flow selection
                        Text(
                            text = viewModel.getString("period_flow"),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                PeriodFlow.LIGHT.name to viewModel.getString("flow_light"),
                                PeriodFlow.MEDIUM.name to viewModel.getString("flow_medium"),
                                PeriodFlow.HEAVY.name to viewModel.getString("flow_heavy")
                            ).forEach { (fKey, label) ->
                                FilterChip(
                                    selected = flow == fKey,
                                    onClick = { flow = fKey },
                                    label = { Text(label) }
                                )
                            }
                        }

                        // Symptoms multi-select
                        Text(
                            text = viewModel.getString("symptoms"),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PositionsData.defaultSymptoms.forEach { symptom ->
                                val isSelected = selectedSymptoms.contains(symptom)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedSymptoms = if (isSelected) selectedSymptoms - symptom else selectedSymptoms + symptom
                                    },
                                    label = { Text(symptom) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text(viewModel.getString("personal_notes")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            minLines = 2
                        )

                        Button(
                            onClick = {
                                viewModel.savePeriodCycle(
                                    PeriodCycle(
                                        id = editingCycle?.id ?: java.util.UUID.randomUUID().toString(),
                                        partnerId = partnerId,
                                        startDate = startDate,
                                        endDate = endDate,
                                        cycleLengthDays = cycleLengthDays,
                                        flow = flow,
                                        symptoms = selectedSymptoms.joinToString(","),
                                        mood = mood,
                                        notes = notes
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_period_btn")
                        ) {
                            Text(viewModel.getString("save_log"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // History
            item {
                Text(
                    text = if (language == "bn") "পূর্বের চক্র রেকর্ডসমূহ" else "Cycle History",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            if (partnerCycles.isEmpty()) {
                item {
                    Text(
                        text = if (language == "bn") "কোনো রেকর্ড পাওয়া যায়নি।" else "No historical period cycles recorded.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                items(partnerCycles) { cycle ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${cycle.startDate} ${if (cycle.endDate.isNotBlank()) "➔ " + cycle.endDate else ""}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Cycle: ${cycle.cycleLengthDays}d • Flow: ${cycle.flow} • Symptoms: ${cycle.symptoms}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.deletePeriodCycle(cycle.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}
