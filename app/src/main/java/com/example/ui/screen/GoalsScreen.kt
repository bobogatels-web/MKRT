package com.example.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FinancialGoal
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel

@Composable
fun GoalsScreen(
    viewModel: FinanceViewModel,
    isDarkTheme: Boolean
) {
    val goals by viewModel.financialGoals.collectAsState()
    val lang by viewModel.currentLanguage.collectAsState()

    var activeTopUpGoal by remember { mutableStateOf<FinancialGoal?>(null) }
    var topUpAmountText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            // HUD goals info
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (isDarkTheme) Color(0x1F00F5FF) else Color(0x0A8A2BE2))
                    .border(
                        1.dp,
                        ElectricCyan.copy(alpha = 0.4f),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = "FINANCIAL TARGET MONITOR",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ElectricCyan,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = if (lang == "Indonesian") "Lacak pencapaian dan target likuiditas omah secara real-time." else "Track progress of active investment and corporate ambitions.",
                        fontSize = 11.sp,
                        color = if (isDarkTheme) Color.LightGray else Color.DarkGray
                    )
                }
            }
        }

        item {
            Text(
                text = if (lang == "Indonesian") "Daftar Target Milenial" else "Active Household Missions",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color.White else Color.Black
            )
        }

        if (goals.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "No goals",
                            tint = Color.Gray,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (lang == "Indonesian") "Belum ada misi target dimasukkan." else "None configured.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        } else {
            items(goals) { goal ->
                FinancialGoalCardHUD(
                    goal = goal,
                    isDark = isDarkTheme,
                    onTopUpClick = { activeTopUpGoal = goal },
                    onDelete = { viewModel.deleteGoal(goal) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Top-Up Overlay popup
    if (activeTopUpGoal != null) {
        val targetGoal = activeTopUpGoal!!
        AlertDialog(
            onDismissRequest = { activeTopUpGoal = null },
            title = {
                Text(
                    text = "Top-Up: ${targetGoal.title}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color.White else Color.Black
                )
            },
            text = {
                OutlinedTextField(
                    value = topUpAmountText,
                    onValueChange = { topUpAmountText = it },
                    label = { Text("Jumlah Top Up (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = topUpAmountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            val nextGoal = targetGoal.copy(currentAmount = targetGoal.currentAmount + amt)
                            viewModel.updateGoal(nextGoal)
                            viewModel.triggerNotification("Top Up Rp $amt berhasil dialokasikan untuk ${targetGoal.title}!")
                        }
                        topUpAmountText = ""
                        activeTopUpGoal = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeTopUpGoal = null }) {
                    Text("Cancel")
                }
            },
            containerColor = if (isDarkTheme) Color(0xFF151522) else Color.White
        )
    }
}

@Composable
fun FinancialGoalCardHUD(
    goal: FinancialGoal,
    isDark: Boolean,
    onTopUpClick: () -> Unit,
    onDelete: () -> Unit
) {
    val ratio = if (goal.targetAmount > 0) goal.currentAmount / goal.targetAmount else 0.0
    val percentage = (ratio * 100).coerceIn(0.0, 100.0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) Color(0x3300F5FF) else Color(0x0A8A2BE2))
            .border(
                1.dp,
                if (isDark) CyberPanelBorder else Color.LightGray,
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = goal.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color.Black
                    )
                    Text(
                        text = "Deadline: ${goal.deadline}",
                        fontSize = 9.sp,
                        color = Color.Gray
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onTopUpClick,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("topup_goal_btn")
                    ) {
                        Text("TOP UP", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(24.dp)
                            .testTag("delete_goal_btn")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Calculations row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Rp ${String.format("%,.0f", goal.currentAmount)} / Rp ${String.format("%,.0f", goal.targetAmount)}",
                    fontSize = 10.sp,
                    color = if (isDark) Color.LightGray else Color.DarkGray
                )
                Text(
                    text = "${String.format("%.1f", percentage)}%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) ElectricCyan else NeonPurple
                )
            }

            // Glowing bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Gray.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(ratio.toFloat().coerceIn(0f, 1f))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NeonPurple, ElectricCyan)
                            )
                        )
                )
            }
        }
    }
}
