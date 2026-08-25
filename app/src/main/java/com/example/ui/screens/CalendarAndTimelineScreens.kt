package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Memory
import com.example.ui.components.AppBottomBar
import com.example.ui.components.AppTopBar
import com.example.ui.theme.*
import com.example.util.DateUtils
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(viewModel: MainViewModel) {
    val allLogs by viewModel.allIntimacyLogs.collectAsState()
    val allCycles by viewModel.allPeriodCycles.collectAsState()
    val allPartners by viewModel.allPartners.collectAsState()
    val allSelfLogs by viewModel.allSelfLogs.collectAsState()
    val language by viewModel.language.collectAsState()
    val isStealth by viewModel.isStealthMode.collectAsState()
    val selectedDate by viewModel.selectedCalendarDate.collectAsState()

    var selectedDayNumber by remember { mutableStateOf(20) }

    // Logs on selected date
    val logsOnSelectedDate = allLogs.filter { it.date.startsWith("%02d".format(selectedDayNumber)) }
    val cyclesOnSelectedDate = allCycles.filter { it.startDate.startsWith("%02d".format(selectedDayNumber)) }
    val selfLogsOnSelectedDate = allSelfLogs.filter { it.date.startsWith("%02d".format(selectedDayNumber)) }

    Scaffold(
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = viewModel.getString("calendar"),
                canNavigateBack = true,
                onNavigateBack = { viewModel.navigateTo(AppScreen.DASHBOARD) }
            )
        },
        bottomBar = {
            AppBottomBar(
                currentScreen = AppScreen.CALENDAR,
                onNavigate = { viewModel.navigateTo(it) },
                language = language,
                isStealth = isStealth
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Header Month
            Card(
                shape = RoundedCornerShape(16.dp),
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
                    Text(
                        text = if (language == "bn") "আগস্ট ২০২৬" else "August 2026",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = {}) { Icon(Icons.Default.ChevronLeft, contentDescription = null) }
                        IconButton(onClick = {}) { Icon(Icons.Default.ChevronRight, contentDescription = null) }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Weekday labels
            val weekDays = if (language == "bn") listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
            else listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                weekDays.forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 31 Days Grid for August
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.height(260.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Initial offset for August 2026 (Aug 1 is Saturday -> 6 empty slots)
                items(6) {
                    Box(modifier = Modifier.size(40.dp))
                }

                items(31) { index ->
                    val dayNum = index + 1
                    val dayStr = "%02d".format(dayNum)
                    val isSelected = selectedDayNumber == dayNum

                    val hasIntimacy = allLogs.any { it.date.startsWith(dayStr) }
                    val hasPeriod = allCycles.any { it.startDate.startsWith(dayStr) }
                    val hasSelfLog = allSelfLogs.any { it.date.startsWith(dayStr) }

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    hasIntimacy -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    hasPeriod -> Color(0xFFFFCDD2)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }
                            )
                            .clickable {
                                selectedDayNumber = dayNum
                                viewModel.setSelectedCalendarDate("$dayStr-08-2026")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "$dayNum",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            // Indicators row
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (hasIntimacy) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) Color.White else Color(0xFFE05375))
                                    )
                                }
                                if (hasPeriod) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFD32F2F))
                                    )
                                }
                                if (hasSelfLog && !isStealth) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF7B1FA2))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 10.dp))

            // Selected Day Bottom Card Details
            Text(
                text = "${viewModel.getString("date")}: %02d-08-2026".format(selectedDayNumber),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (logsOnSelectedDate.isEmpty() && cyclesOnSelectedDate.isEmpty() && selfLogsOnSelectedDate.isEmpty()) {
                    item {
                        Text(
                            text = if (language == "bn") "এই তারিখে কোনো তথ্য সংরক্ষিত নেই।" else "No events logged for this date.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                items(logsOnSelectedDate) { log ->
                    val partner = allPartners.firstOrNull { it.id == log.partnerId }
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "💖 ${if (isStealth) "ঘনিষ্ঠতা লগ" else partner?.name ?: "Partner"} (${log.shift})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Quality Time: ${log.totalQualityTimeMinutes} min • Place: ${log.place} • Protection: ${log.protectionUsed}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (log.personalNotes.isNotBlank()) {
                                Text(
                                    text = "\"${log.personalNotes}\"",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                items(cyclesOnSelectedDate) { cycle ->
                    val partner = allPartners.firstOrNull { it.id == cycle.partnerId }
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "🩸 ${viewModel.getString("period_tracker")} - ${partner?.name ?: ""}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                            )
                            Text(
                                text = "Flow: ${cycle.flow} • Symptoms: ${cycle.symptoms}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                items(selfLogsOnSelectedDate) { selfLog ->
                    if (!isStealth) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "🌿 ${viewModel.getString("self_log")} (${selfLog.time})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Duration: ${selfLog.durationMinutes} min • Mood: ${selfLog.mood}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(70.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineMemoriesScreen(viewModel: MainViewModel) {
    val allPartners by viewModel.allPartners.collectAsState()
    val allMemories by viewModel.allMemories.collectAsState()
    val language by viewModel.language.collectAsState()
    val isStealth by viewModel.isStealthMode.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(DateUtils.getCurrentDate()) }
    var category by remember { mutableStateOf("Anniversary") }
    var description by remember { mutableStateOf("") }
    var partnerId by remember { mutableStateOf(allPartners.firstOrNull()?.id ?: "") }

    Scaffold(
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = viewModel.getString("memories"),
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
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Memory")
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
                Text(
                    text = if (language == "bn") "সম্পর্কের স্মরণীয় টাইমলাইন" else "Relationship Milestone Timeline",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            if (allMemories.isEmpty()) {
                item {
                    Text(
                        text = if (language == "bn") "কোনো স্মৃতি যুক্ত করা হয়নি। + বাটনে ক্লিক করে যোগ করুন।" else "No memories logged yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                items(allMemories) { memory ->
                    val partner = allPartners.firstOrNull { it.id == memory.partnerId }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("✨", fontSize = 18.sp)
                                    Text(
                                        text = memory.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Text(
                                    text = "${memory.date} • ${memory.category} (${partner?.name ?: "Partner"})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (memory.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = memory.description,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.deleteMemory(memory.id) }) {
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

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(viewModel.getString("add_memory")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (language == "bn") "স্মৃতির শিরোনাম" else "Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text(viewModel.getString("date")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text(if (language == "bn") "ক্যাটেগরি (যেমনঃ বার্ষিকী, প্রথম দেখা, ভ্রমণ)" else "Category") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(if (language == "bn") "বর্ণনা" else "Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        viewModel.saveMemory(
                            Memory(
                                partnerId = partnerId.ifBlank { allPartners.firstOrNull()?.id ?: "" },
                                title = title,
                                date = date,
                                category = category,
                                description = description
                            )
                        )
                        title = ""
                        description = ""
                        showAddDialog = false
                    }
                }) {
                    Text(viewModel.getString("save_log"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(viewModel.getString("cancel"))
                }
            }
        )
    }
}
