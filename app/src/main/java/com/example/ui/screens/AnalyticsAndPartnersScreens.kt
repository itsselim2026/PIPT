package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Partner
import com.example.data.model.ProtectionStatus
import com.example.ui.components.AppBottomBar
import com.example.ui.components.AppTopBar
import com.example.ui.components.StatCard
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

@Composable
fun AnalyticsScreen(viewModel: MainViewModel) {
    val allLogs by viewModel.allIntimacyLogs.collectAsState()
    val allPartners by viewModel.allPartners.collectAsState()
    val allSelfLogs by viewModel.allSelfLogs.collectAsState()
    val allCycles by viewModel.allPeriodCycles.collectAsState()
    val language by viewModel.language.collectAsState()
    val isStealth by viewModel.isStealthMode.collectAsState()

    val totalIntimacyCount = allLogs.size
    val totalQualityMinutes = allLogs.sumOf { it.totalQualityTimeMinutes }
    val avgQualityTime = if (totalIntimacyCount > 0) totalQualityMinutes / totalIntimacyCount else 0

    val protectedCount = allLogs.count { it.protectionUsed == ProtectionStatus.YES.name }
    val protectionRate = if (totalIntimacyCount > 0) (protectedCount * 100) / totalIntimacyCount else 100

    Scaffold(
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = viewModel.getString("analytics"),
                canNavigateBack = true,
                onNavigateBack = { viewModel.navigateTo(AppScreen.DASHBOARD) }
            )
        },
        bottomBar = {
            AppBottomBar(
                currentScreen = AppScreen.ANALYTICS,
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
                Text(
                    text = if (language == "bn") "ব্যক্তিগত সুস্থতা ও অ্যানালিটিক্স" else "Intimacy & Wellness Analytics",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Summary Metrics 2x2
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = if (language == "bn") "মোট ঘনিষ্ঠতা" else "Total Logs",
                        value = "$totalIntimacyCount",
                        icon = Icons.Default.Favorite,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = if (language == "bn") "গড় কোয়ালিটি টাইম" else "Avg Quality Time",
                        value = "$avgQualityTime min",
                        icon = Icons.Default.Timer,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = if (language == "bn") "সুরক্ষা ব্যবহারের হার" else "Protection Rate",
                        value = "$protectionRate%",
                        icon = Icons.Default.Security,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = if (language == "bn") "মাসিক সেলফ লগ" else "Self Logs",
                        value = "${allSelfLogs.size}",
                        icon = Icons.Default.SelfImprovement,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Partner-wise Breakdown
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (language == "bn") "সঙ্গীভিত্তিক কার্যক্রম বিশ্লেষণ" else "Partner-wise Activity Distribution",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )

                        allPartners.forEach { partner ->
                            val pLogs = allLogs.filter { it.partnerId == partner.id }
                            val pPercent = if (totalIntimacyCount > 0) (pLogs.size.toFloat() / totalIntimacyCount) else 0f

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(partner.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                                    Text("${pLogs.size} logs (${(pPercent * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                                }
                                LinearProgressIndicator(
                                    progress = { pPercent },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = Color(android.graphics.Color.parseColor(partner.colorHex))
                                )
                            }
                        }
                    }
                }
            }

            // Period and Cycle Stats
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (language == "bn") "পিরিয়ড চক্রের গড় পরিসংখ্যান" else "Period & Cycle Metrics",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        val avgCycleLength = if (allCycles.isNotEmpty()) allCycles.map { it.cycleLengthDays }.average().toInt() else 28
                        Text(
                            text = "${if (language == "bn") "গড় চক্র সময়কাল" else "Average Cycle Length"}: $avgCycleLength ${if (language == "bn") "দিন" else "days"}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${if (language == "bn") "লিপিবদ্ধ চক্র সংখ্যা" else "Recorded Cycles"}: ${allCycles.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun PartnersScreen(viewModel: MainViewModel) {
    val allPartners by viewModel.allPartners.collectAsState()
    val language by viewModel.language.collectAsState()
    val isStealth by viewModel.isStealthMode.collectAsState()

    Scaffold(
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = viewModel.getString("partners"),
                canNavigateBack = true,
                onNavigateBack = { viewModel.navigateTo(AppScreen.DASHBOARD) }
            )
        },
        bottomBar = {
            AppBottomBar(
                currentScreen = AppScreen.SETTINGS,
                onNavigate = { viewModel.navigateTo(it) },
                language = language,
                isStealth = isStealth
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.startNewPartner() },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Partner")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (language == "bn") "সঙ্গীদের তালিকা ও অনুমতি" else "Partner Profiles & Access Controls",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            items(allPartners) { partner ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (partner.isLifePartner) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(partner.colorHex)))
                                )
                                Text(
                                    text = if (partner.isLifePartner) "${partner.name} 💖 (${viewModel.getString("life_partner")})" else partner.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Row {
                                IconButton(onClick = { viewModel.editPartner(partner) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                                }
                                if (!partner.isLifePartner) {
                                    IconButton(onClick = { viewModel.deletePartner(partner) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }

                        Text(
                            text = "DOB: ${partner.dateOfBirth} • Blood: ${partner.bloodGroup} • Status: ${partner.relationshipStatus}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Anniversary: ${partner.anniversaryDate} • Invite: ${partner.inviteStatus} (Token: ${partner.inviteToken})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun PartnerFormScreen(viewModel: MainViewModel) {
    val editingPartner by viewModel.editingPartner.collectAsState()
    val language by viewModel.language.collectAsState()

    val partner = editingPartner ?: Partner(name = "")

    var name by remember(partner) { mutableStateOf(partner.name) }
    var dob by remember(partner) { mutableStateOf(partner.dateOfBirth) }
    var email by remember(partner) { mutableStateOf(partner.email) }
    var bloodGroup by remember(partner) { mutableStateOf(partner.bloodGroup) }
    var bodyType by remember(partner) { mutableStateOf(partner.bodyType) }
    var relationshipStatus by remember(partner) { mutableStateOf(partner.relationshipStatus) }
    var relationshipStartDate by remember(partner) { mutableStateOf(partner.relationshipStartDate) }
    var anniversaryDate by remember(partner) { mutableStateOf(partner.anniversaryDate) }
    var colorHex by remember(partner) { mutableStateOf(partner.colorHex) }
    val isLifePartner = partner.isLifePartner

    Scaffold(
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = if (partner.name.isBlank()) (if (language == "bn") "নতুন সঙ্গী যোগ করুন" else "Add New Partner")
                else (if (language == "bn") "সঙ্গীর তথ্য সম্পাদনা" else "Edit Partner Profile"),
                canNavigateBack = true,
                onNavigateBack = { viewModel.navigateTo(AppScreen.PARTNERS) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (language == "bn") "নাম / ডাকনাম" else "Name / Nickname") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text("DOB (DD-MM-YYYY)") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = bloodGroup,
                        onValueChange = { bloodGroup = it },
                        label = { Text("Blood Group") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = bodyType,
                    onValueChange = { bodyType = it },
                    label = { Text("Body Type / Figure Structure") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = relationshipStartDate,
                        onValueChange = { relationshipStartDate = it },
                        label = { Text(if (language == "bn") "সম্পর্কের শুরু" else "Start Date") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = anniversaryDate,
                        onValueChange = { anniversaryDate = it },
                        label = { Text(if (language == "bn") "বার্ষিকী (DD-MM)" else "Anniversary") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (language == "bn") "রং ট্যাগ নির্বাচন করুন:" else "Color Tag:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("#E05375", "#AB47BC", "#26A69A", "#FFA726", "#42A5F5", "#EC407A").forEach { cHex ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(cHex)))
                                .clickable { colorHex = cHex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (colorHex == cHex) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            viewModel.savePartner(
                                partner.copy(
                                    name = name,
                                    dateOfBirth = dob,
                                    email = email,
                                    bloodGroup = bloodGroup,
                                    bodyType = bodyType,
                                    relationshipStatus = relationshipStatus,
                                    relationshipStartDate = relationshipStartDate,
                                    anniversaryDate = anniversaryDate,
                                    colorHex = colorHex
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_partner_profile_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(viewModel.getString("save_log"), fontWeight = FontWeight.Bold)
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}
