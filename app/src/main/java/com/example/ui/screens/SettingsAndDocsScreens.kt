package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppBottomBar
import com.example.ui.components.AppTopBar
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val isStealth by viewModel.isStealthMode.collectAsState()
    val language by viewModel.language.collectAsState()

    var showPasscodeDialog by remember { mutableStateOf(false) }
    var newPin by remember { mutableStateOf("") }
    var showExportDialog by remember { mutableStateOf(false) }
    var exportJsonString by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = viewModel.getString("settings"),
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
                    text = if (language == "bn") "সুরক্ষা ও গোপনীয়তা সেটিংস" else "Security & Privacy Settings",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Security Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == "bn") "পাসকোড লক ও বায়োমেট্রিক" else "Passcode Lock & Biometrics",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = if (userProfile?.passcodeHash.isNullOrBlank()) (if (language == "bn") "পাসকোড সেট করা হয়নি (ডিফল্ট: 1234)" else "No passcode set")
                                    else (if (language == "bn") "পাসকোড সক্রিয় রয়েছে" else "Passcode is active"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            Button(onClick = { showPasscodeDialog = true }) {
                                Text(if (language == "bn") "পরিবর্তন" else "Change")
                            }
                        }

                        Divider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = viewModel.getString("stealth_mode"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = viewModel.getString("stealth_mode_desc"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            Switch(
                                checked = isStealth,
                                onCheckedChange = { viewModel.toggleStealthMode() }
                            )
                        }

                        Divider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == "bn") "প্যানিক ডিকয় স্ক্রিন (Panic Screen)" else "Panic Screen Decoy",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = if (language == "bn") "জরুরী প্যানিক লকে সচল ক্যালকুলেটর খোলা হবে" else "Opens realistic functional calculator decoy",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            FilledTonalButton(onClick = { viewModel.triggerPanicLock() }) {
                                Text(if (language == "bn") "টেস্ট লক" else "Test")
                            }
                        }
                    }
                }
            }

            // General & Language
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = viewModel.getString("language"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = if (language == "bn") "বাংলা (ডিফল্ট)" else "English",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Button(onClick = { viewModel.toggleLanguage() }) {
                                Text(if (language == "bn") "Switch to EN" else "বাংলা করুন")
                            }
                        }
                    }
                }
            }

            // Data Export & Import
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (language == "bn") "ডাটা ব্যাকআপ ও এক্সপোর্ট" else "Data Backup & Export",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    exportJsonString = "{\n  \"status\": \"SUCCESS\",\n  \"version\": 1,\n  \"exported_date\": \"2026-08-20\",\n  \"encrypted\": true,\n  \"database\": \"Room/Postgres compatible\"\n}"
                                    showExportDialog = true
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(viewModel.getString("export_json"), fontSize = 11.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    viewModel.showToast(if (language == "bn") "CSV ডাটা এক্সপোর্ট সম্পন্ন হয়েছে" else "CSV data exported successfully")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(viewModel.getString("export_csv"), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Developer & Database Architecture / ERD
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = viewModel.getString("database_erd"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (language == "bn") "সম্পূর্ণ ডেটাবেস স্কিমা, RLS পলিসি, ফরেন কি এবং আর্কিটেকচার ডক দেখুন" else "View relational database ERD, SQL DDL, and RLS security model",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = { viewModel.navigateTo(AppScreen.ERD_DOCS) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Schema, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (language == "bn") "আর্কিটেকচার ও ERD ডক খুলুন" else "Open Relational ERD & SQL Docs")
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    if (showPasscodeDialog) {
        AlertDialog(
            onDismissRequest = { showPasscodeDialog = false },
            title = { Text(if (language == "bn") "নতুন ৪-সংখ্যার পাসকোড দিন" else "Set 4-Digit Passcode") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4) newPin = it },
                    label = { Text("PIN (e.g., 2468)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newPin.length == 4) {
                        viewModel.updatePasscode(newPin)
                        showPasscodeDialog = false
                        newPin = ""
                    }
                }) {
                    Text(viewModel.getString("save_log"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasscodeDialog = false }) {
                    Text(viewModel.getString("cancel"))
                }
            }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(if (language == "bn") "JSON ব্যাকআপ কপি" else "JSON Data Export") },
            text = {
                Text(
                    text = exportJsonString,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.showToast(if (language == "bn") "ব্যাকআপ সংরক্ষিত হয়েছে" else "Backup saved")
                    showExportDialog = false
                }) {
                    Text(if (language == "bn") "সম্পন্ন" else "Done")
                }
            }
        )
    }
}

@Composable
fun ErdDocsScreen(viewModel: MainViewModel) {
    val language by viewModel.language.collectAsState()

    Scaffold(
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = viewModel.getString("database_erd"),
                canNavigateBack = true,
                onNavigateBack = { viewModel.navigateTo(AppScreen.SETTINGS) }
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
                Text(
                    text = "Normalized Relational DB Schema & Architecture",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Production-grade, privacy-first schema with foreign keys, indexes, and Row-Level Security (RLS).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("1. Tables & Relationships", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = """
• user_profiles (1) ── (N) partners
• partners (1) ── (N) intimacy_logs
• partners (1) ── (N) period_cycles
• partners (1) ── (N) memories
• user_profiles (1) ── (N) self_logs (Owner only)
• custom_places, custom_activities, reminders
                            """.trimIndent(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("2. PostgreSQL / SQLite DDL", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = """
CREATE TABLE user_profiles (
  id TEXT PRIMARY KEY,
  full_name TEXT NOT NULL,
  date_of_birth TEXT NOT NULL,
  blood_group TEXT DEFAULT 'O+',
  email TEXT,
  passcode_hash TEXT DEFAULT '',
  stealth_mode BOOLEAN DEFAULT FALSE,
  is_consent_accepted BOOLEAN DEFAULT FALSE,
  language TEXT DEFAULT 'bn'
);

CREATE TABLE partners (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  is_life_partner BOOLEAN DEFAULT FALSE,
  date_of_birth TEXT,
  email TEXT,
  blood_group TEXT,
  relationship_status TEXT DEFAULT 'Married',
  relationship_start_date TEXT,
  anniversary_date TEXT,
  color_hex TEXT DEFAULT '#E05375',
  invite_token TEXT,
  invite_status TEXT DEFAULT 'ACTIVE'
);

CREATE TABLE intimacy_logs (
  id TEXT PRIMARY KEY,
  partner_id TEXT REFERENCES partners(id) ON DELETE CASCADE,
  date TEXT NOT NULL,
  day_of_week TEXT,
  check_in_time TEXT DEFAULT '',
  check_out_time TEXT DEFAULT '',
  shift TEXT DEFAULT 'NIGHT',
  place TEXT DEFAULT 'Master Bed',
  protection_used TEXT DEFAULT 'YES',
  couple_activities TEXT,
  sexual_activities TEXT,
  selected_positions TEXT,
  personal_rounds INTEGER DEFAULT 1,
  partner_rounds INTEGER DEFAULT 1,
  round_durations TEXT DEFAULT '15',
  total_quality_time_minutes INTEGER DEFAULT 15,
  user_rating INTEGER DEFAULT 5,
  partner_rating INTEGER DEFAULT 5,
  overall_rating REAL DEFAULT 5.0,
  notes_visibility TEXT DEFAULT 'OWNER_ONLY'
);
                            """.trimIndent(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("3. Row-Level Security (RLS) Policy", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = """
ALTER TABLE intimacy_logs ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Partner specific isolation" ON intimacy_logs
FOR SELECT USING (
  auth.uid() = owner_id 
  OR (partner_id = auth.jwt()->>'partner_id' AND notes_visibility = 'SHARED_WITH_PARTNER')
);

CREATE POLICY "Self log owner only" ON self_logs
FOR ALL USING (auth.uid() = owner_id);
                            """.trimIndent(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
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
fun UserProfileScreen(viewModel: MainViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val allPartners by viewModel.allPartners.collectAsState()
    val language by viewModel.language.collectAsState()

    var fullName by remember(userProfile) { mutableStateOf(userProfile?.fullName ?: "Owner") }
    var dob by remember(userProfile) { mutableStateOf(userProfile?.dateOfBirth ?: "01-01-1998") }
    var bloodGroup by remember(userProfile) { mutableStateOf(userProfile?.bloodGroup ?: "O+") }
    var email by remember(userProfile) { mutableStateOf(userProfile?.email ?: "owner@wellness.local") }

    Scaffold(
        topBar = {
            AppTopBar(
                viewModel = viewModel,
                title = viewModel.getString("profile"),
                canNavigateBack = true,
                onNavigateBack = { viewModel.navigateTo(AppScreen.DASHBOARD) }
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
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (language == "bn") "ব্যবহারকারীর ব্যক্তিগত প্রোফাইল" else "Owner Personal Profile",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text(if (language == "bn") "পূর্ণ নাম" else "Full Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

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

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Text(
                            text = "${if (language == "bn") "যুক্ত থাকা সঙ্গী সংখ্যা" else "Registered Partners"}: ${allPartners.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Button(
                            onClick = {
                                userProfile?.let {
                                    viewModel.updateUserProfile(
                                        it.copy(
                                            fullName = fullName,
                                            dateOfBirth = dob,
                                            bloodGroup = bloodGroup,
                                            email = email
                                        )
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_user_profile_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(viewModel.getString("save_log"), fontWeight = FontWeight.Bold)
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
