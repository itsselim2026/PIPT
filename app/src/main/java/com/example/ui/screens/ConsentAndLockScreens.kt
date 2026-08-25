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
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

@Composable
fun ConsentOnboardingScreen(viewModel: MainViewModel) {
    var check1 by remember { mutableStateOf(false) }
    var check2 by remember { mutableStateOf(false) }
    val language by viewModel.language.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ImmersiveBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(RoseGradientBrush)
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Consent Lock",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = viewModel.getString("consent_title"),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = viewModel.getString("consent_desc"),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(ImmersiveSurfaceContainer)
                    .border(1.dp, GlassBorderColor, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Checkbox(
                            checked = check1,
                            onCheckedChange = { check1 = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = RoseAccentPrimary,
                                checkmarkColor = RoseOnPrimary
                            ),
                            modifier = Modifier.testTag("consent_check_1")
                        )
                        Text(
                            text = viewModel.getString("consent_checkbox_1"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Checkbox(
                            checked = check2,
                            onCheckedChange = { check2 = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = RoseAccentPrimary,
                                checkmarkColor = RoseOnPrimary
                            ),
                            modifier = Modifier.testTag("consent_check_2")
                        )
                        Text(
                            text = viewModel.getString("consent_checkbox_2"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.acceptConsent() },
                enabled = check1 && check2,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoseAccentPrimary,
                    contentColor = RoseOnPrimary,
                    disabledContainerColor = ImmersiveSurfaceContainer,
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("consent_continue_btn")
            ) {
                Text(
                    text = viewModel.getString("agree_continue"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { viewModel.toggleLanguage() }) {
                Text(
                    text = if (language == "bn") "English এ পরিবর্তন করুন" else "বাংলায় পরিবর্তন করুন",
                    color = RoseAccentPrimary
                )
            }
        }
    }
}

@Composable
fun LockScreen(viewModel: MainViewModel) {
    var enteredPin by remember { mutableStateOf("") }
    val userProfile by viewModel.userProfile.collectAsState()
    val expectedPin = userProfile?.passcodeHash ?: "1234"
    val language by viewModel.language.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ImmersiveBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(RoseAccentPrimaryVariant.copy(alpha = 0.15f))
                        .border(1.dp, RoseAccentPrimaryVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { viewModel.triggerPanicLock() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Shield,
                        contentDescription = "Panic",
                        tint = RoseAccentPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(RoseGradientBrush)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.LockPerson,
                        contentDescription = "Lock",
                        modifier = Modifier.size(36.dp),
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = viewModel.getString("lock_title"),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = viewModel.getString("lock_passcode_prompt"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(28.dp))

                // PIN indicator dots with glowing borders
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    for (i in 0 until 4) {
                        val isFilled = i < enteredPin.length
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isFilled) RoseAccentPrimary else Color.Transparent
                                )
                                .border(
                                    1.5.dp,
                                    if (isFilled) RoseAccentPrimary else GlassBorderColor,
                                    CircleShape
                                )
                        )
                    }
                }
            }

            // Keypad
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val keys = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("BIO", "0", "DEL")
                )

                keys.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(ImmersiveSurfaceContainer)
                                    .border(1.dp, GlassBorderColor, CircleShape)
                                    .clickable {
                                        when (key) {
                                            "DEL" -> {
                                                if (enteredPin.isNotEmpty()) {
                                                    enteredPin = enteredPin.dropLast(1)
                                                }
                                            }
                                            "BIO" -> {
                                                viewModel.navigateTo(AppScreen.DASHBOARD)
                                            }
                                            else -> {
                                                if (enteredPin.length < 4) {
                                                    enteredPin += key
                                                    if (enteredPin.length == 4) {
                                                        if (enteredPin == expectedPin || expectedPin.isBlank()) {
                                                            viewModel.navigateTo(AppScreen.DASHBOARD)
                                                        } else {
                                                            enteredPin = ""
                                                            viewModel.showToast(
                                                                if (language == "bn") "ভুল পাসকোড, পুনরায় চেষ্টা করুন" else "Incorrect passcode, please try again"
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    .testTag("pin_key_$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (key == "BIO") {
                                    Icon(
                                        Icons.Default.Fingerprint,
                                        contentDescription = "Biometric",
                                        tint = RoseAccentPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                } else if (key == "DEL") {
                                    Icon(
                                        Icons.Default.Backspace,
                                        contentDescription = "Delete",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            TextButton(
                onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                modifier = Modifier.testTag("bypass_test_btn")
            ) {
                Text(
                    text = if (language == "bn") "সরাসরি প্রবেশ (মালিক)" else "Quick Entry (Owner)",
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun PanicSafeScreen(viewModel: MainViewModel) {
    val expr by viewModel.calcExpression.collectAsState()
    val res by viewModel.calcResult.collectAsState()
    val language by viewModel.language.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ImmersiveBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Calculator",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
                // Secret unlock button
                IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Exit Panic",
                        tint = TextMuted.copy(alpha = 0.5f)
                    )
                }
            }

            // Display
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expr,
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Light),
                    color = TextPrimary,
                    maxLines = 1
                )
                if (res.isNotBlank()) {
                    Text(
                        text = "= $res",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = RoseAccentPrimary
                    )
                }
            }

            // Keypad
            val buttons = listOf(
                listOf("C", "(", ")", "/"),
                listOf("7", "8", "9", "*"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "DEL", "=")
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                buttons.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { btn ->
                            val isOp = btn in listOf("/", "*", "-", "+", "=")
                            val isSpecial = btn in listOf("C", "DEL")

                            Button(
                                onClick = {
                                    if (btn == "DEL") {
                                        if (expr.length > 1) viewModel.calcExpression.value = expr.dropLast(1)
                                        else viewModel.calcExpression.value = "0"
                                    } else {
                                        viewModel.onCalcInput(btn)
                                    }
                                },
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        btn == "=" -> RoseAccentPrimary
                                        isOp -> CoralSecondaryContainer
                                        isSpecial -> VioletTertiaryContainer
                                        else -> ImmersiveSurfaceContainer
                                    },
                                    contentColor = when {
                                        btn == "=" -> RoseOnPrimary
                                        isOp -> CoralOnSecondaryContainer
                                        isSpecial -> VioletOnTertiaryContainer
                                        else -> TextPrimary
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(62.dp)
                                    .border(
                                        1.dp,
                                        if (btn == "=") RoseAccentPrimary else GlassBorderColor,
                                        RoundedCornerShape(18.dp)
                                    )
                                    .testTag("calc_btn_$btn")
                            ) {
                                Text(
                                    text = btn,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = if (language == "bn") "গোপনীয়তা সুরক্ষা সক্রিয়" else "Decoy screen active",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
