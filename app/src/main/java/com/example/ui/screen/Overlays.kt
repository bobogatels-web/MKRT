package com.example.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

// --- OVERLAY: Add Income ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddIncomeOverlay(
    categories: List<CustomCategory>,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onAdd: (amount: Double, source: String, buyer: String, notes: String, date: String, time: String) -> Unit
) {
    var amountStr by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Photo Editing") }
    var buyerText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }
    var catExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(if (isDark) Color(0xFF11111E) else Color(0xFFFFFFFF))
                .border(2.dp, ElectricCyan, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NEW INCOME TELEMETRY",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = ElectricCyan
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Jumlah (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_income_amount")
                )

                // Category selector spinner trigger
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        label = { Text("Sumber / Kategori") },
                        readOnly = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { catExpanded = true }
                            .testTag("add_income_source_trigger")
                    )
                    DropdownMenu(
                        expanded = catExpanded,
                        onDismissRequest = { catExpanded = false },
                        modifier = Modifier.background(if (isDark) Color(0xFF16152B) else Color.White)
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name, color = if (isDark) Color.White else Color.Black) },
                                onClick = {
                                    selectedCategory = cat.name
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = buyerText,
                    onValueChange = { buyerText = it },
                    label = { Text("Klien / Pembeli") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_income_buyer")
                )

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Keterangan Catatan") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_income_notes")
                )

                Button(
                    onClick = {
                        val amount = amountStr.toDoubleOrNull() ?: 0.0
                        if (amount > 0 && buyerText.isNotEmpty()) {
                            val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault())
                            val dateStr = sdfDate.format(Date())
                            val timeStr = sdfTime.format(Date())
                            onAdd(amount, selectedCategory, buyerText, notesText, dateStr, timeStr)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_income_btn")
                ) {
                    Text("TRANSACTION COMPLIANT SUCCESS", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

// --- OVERLAY: Edit Income ---
@Composable
fun EditIncomeOverlay(
    income: Income,
    categories: List<CustomCategory>,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onUpdate: (Income) -> Unit
) {
    var amountStr by remember { mutableStateOf(income.amount.toString()) }
    var selectedCategory by remember { mutableStateOf(income.source) }
    var buyerText by remember { mutableStateOf(income.buyer) }
    var notesText by remember { mutableStateOf(income.notes) }
    var statusText by remember { mutableStateOf(income.status) }
    var catExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(if (isDark) Color(0xFF11111E) else Color(0xFFFFFFFF))
                .border(2.dp, NeonPink, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EDIT TRANSACTION",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = NeonPink
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Jumlah (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_income_amount")
                )

                // Category selector trigger
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        label = { Text("Sumber / Kategori") },
                        readOnly = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { catExpanded = true }
                            .testTag("edit_income_source_trigger")
                    )
                    DropdownMenu(
                        expanded = catExpanded,
                        onDismissRequest = { catExpanded = false },
                        modifier = Modifier.background(if (isDark) Color(0xFF16152B) else Color.White)
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name, color = if (isDark) Color.White else Color.Black) },
                                onClick = {
                                    selectedCategory = cat.name
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = buyerText,
                    onValueChange = { buyerText = it },
                    label = { Text("Klien / Pembeli") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_income_buyer")
                )

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Keterangan Catatan") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_income_notes")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { statusText = "Success" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (statusText == "Success") Color.Green else Color.Gray),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("SUCCESS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }

                    Button(
                        onClick = { statusText = "Pending" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (statusText == "Pending") Color.Yellow else Color.Gray),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("PENDING", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }

                Button(
                    onClick = {
                        val amount = amountStr.toDoubleOrNull() ?: 0.0
                        if (amount > 0 && buyerText.isNotEmpty()) {
                            onUpdate(
                                income.copy(
                                    amount = amount,
                                    source = selectedCategory,
                                    buyer = buyerText,
                                    notes = notesText,
                                    status = statusText
                                )
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_edit_income_btn")
                ) {
                    Text("UPDATE REGISTER", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// --- OVERLAY: Add Custom Category ---
@Composable
fun AddCustomCategoryOverlay(
    isDark: Boolean,
    onDismiss: () -> Unit,
    onAdd: (name: String) -> Unit
) {
    var nameText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(if (isDark) Color(0xFF11111D) else Color.White)
                .border(2.dp, ElectricCyan, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ADD COMPLIANCE SOURCE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "close", tint = Color.Gray)
                    }
                }

                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Kategori Baru") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_cat_input")
                )

                Button(
                    onClick = {
                        if (nameText.isNotEmpty()) {
                            onAdd(nameText)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("add_cat_submit_btn")
                ) {
                    Text("ADD CATEGORY", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// --- OVERLAY: Add Goal ---
@Composable
fun AddGoalOverlay(
    isDark: Boolean,
    onDismiss: () -> Unit,
    onAdd: (title: String, target: Double, current: Double, deadline: String) -> Unit
) {
    var titleText by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }
    var currentText by remember { mutableStateOf("") }
    var deadlineText by remember { mutableStateOf("2026-12-31") }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(if (isDark) Color(0xFF11111E) else Color(0xFFFFFFFF))
                .border(2.dp, ElectricCyan, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NEW OBJECTIVE MISSION",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = ElectricCyan
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text("Nama Target (contoh: Investasi Tesla)") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_title")
                )

                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    label = { Text("Sasaran Target (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_target")
                )

                OutlinedTextField(
                    value = currentText,
                    onValueChange = { currentText = it },
                    label = { Text("Modal Celengan Awal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_initial")
                )

                OutlinedTextField(
                    value = deadlineText,
                    onValueChange = { deadlineText = it },
                    label = { Text("Tenggat Waktu Misi (YYYY-MM-DD)") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_deadline")
                )

                Button(
                    onClick = {
                        val target = targetText.toDoubleOrNull() ?: 0.0
                        val current = currentText.toDoubleOrNull() ?: 0.0
                        if (titleText.isNotEmpty() && target > 0) {
                            onAdd(titleText, target, current, deadlineText)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_goal_btn")
                ) {
                    Text("LAUNCH INVESTMENT MISSION", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

// --- OVERLAY: Add Recurring ---
@Composable
fun AddRecurringOverlay(
    isDark: Boolean,
    onDismiss: () -> Unit,
    onAdd: (amount: Double, source: String, notes: String, frequency: String, nextDue: String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var sourceText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }
    var periodExpanded by remember { mutableStateOf(false) }
    var selectedPeriod by remember { mutableStateOf("Monthly") }
    var nextDueDateText by remember { mutableStateOf("2026-06-15") }

    val periods = listOf("Daily", "Weekly", "Monthly", "Yearly")

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(if (isDark) Color(0xFF11111E) else Color(0xFFFFFFFF))
                .border(2.dp, NeonPink, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NEW RECURRING BILL MATRIX",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = NeonPink
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Biaya / Dana Otomatis (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_rec_amount")
                )

                OutlinedTextField(
                    value = sourceText,
                    onValueChange = { sourceText = it },
                    label = { Text("Nama Layanan (contoh: Netflix)") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_rec_source")
                )

                // Period Choice trigger
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedPeriod,
                        onValueChange = {},
                        label = { Text("Frekuensi Periode") },
                        readOnly = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { periodExpanded = true }
                            .testTag("add_rec_period_trigger")
                    )
                    DropdownMenu(
                        expanded = periodExpanded,
                        onDismissRequest = { periodExpanded = false },
                        modifier = Modifier.background(if (isDark) Color(0xFF16152B) else Color.White)
                    ) {
                        periods.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p, color = if (isDark) Color.White else Color.Black) },
                                onClick = {
                                    selectedPeriod = p
                                    periodExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Catatan Layanan") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_rec_notes")
                )

                OutlinedTextField(
                    value = nextDueDateText,
                    onValueChange = { nextDueDateText = it },
                    label = { Text("Jatuh Tempo Pertama (YYYY-MM-DD)") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_rec_nextdue")
                )

                Button(
                    onClick = {
                        val amount = amountText.toDoubleOrNull() ?: 0.0
                        if (amount > 0 && sourceText.isNotEmpty()) {
                            onAdd(amount, sourceText, notesText, selectedPeriod, nextDueDateText)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_rec_btn")
                ) {
                    Text("DEPLOY RECURRING INTEGRATION", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 11.sp)
                }
            }
        }
    }
}

// --- OVERLAY: UserSwitcher ---
@Composable
fun UserSwitcherOverlay(
    currentActive: User,
    users: List<User>,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onUserSelected: (User) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(if (isDark) Color(0xFF10101C) else Color(0xFFFFFFFF))
                .border(2.dp, NeonPurple, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SECURITY ACCESS CREDENTIALS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = NeonPurple,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Switch active household profile role.",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(users) { usr ->
                        val isCurr = usr.id == currentActive.id
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isCurr) NeonPurple.copy(alpha = 0.2f) else (if (isDark) Color(0x0CFFFFFF) else Color(0x0C000000))
                                )
                                .border(
                                    1.dp,
                                    if (isCurr) ElectricCyan else Color.Transparent,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onUserSelected(usr) }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (isCurr) ElectricCyan else NeonPurple),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Person, "user", tint = Color.Black, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(usr.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else Color.Black)
                                        Text(usr.email, fontSize = 9.sp, color = Color.Gray)
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isCurr) ElectricCyan.copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.1f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(usr.role.uppercase(), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = if (isCurr) ElectricCyan else Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
