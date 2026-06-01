package com.example.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CustomCategory
import com.example.data.model.Income
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: FinanceViewModel,
    isDarkTheme: Boolean,
    onAddIncomeClick: () -> Unit
) {
    val incomes by viewModel.filteredIncomes.collectAsState()
    val allIncomesData by viewModel.allIncomes.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val activeUser by viewModel.activeUser.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeFilterCat by viewModel.selectedCategoryFilter.collectAsState()
    val lang by viewModel.currentLanguage.collectAsState()

    var showEditDialogForIncome by remember { mutableStateOf<Income?>(null) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }

    val totalAmount = allIncomesData.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Balances Telemetry Display (Tesla HUD vibe)
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (isDarkTheme) {
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF0F0024), Color(0xFF021215))
                            )
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFE5E0FA), Color(0xFFD6EEF1))
                            )
                        }
                    )
                    .border(
                        BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lang == "Indonesian") "SALDO RUMAH TANGGA SHARED" else if (lang == "Jawa") "SALDO BARENGAN OMAH" else "TOTAL SHARED BALANCE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDarkTheme) ElectricCyan else NeonPurple,
                            letterSpacing = 1.2.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NeonPink.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "OFFLINE FIRST",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonPink
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Rp ${String.format("%,.2f", totalAmount)}",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // HUD details grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (lang == "Indonesian") "Total Volume" else "Total Influx",
                                fontSize = 9.sp,
                                color = if (isDarkTheme) Color.LightGray else Color.DarkGray
                            )
                            Text(
                                text = "${allIncomesData.size} Transaksi",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkTheme) ElectricCyan else NeonPurple
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Menteri Keuangan",
                                fontSize = 9.sp,
                                color = if (isDarkTheme) Color.LightGray else Color.DarkGray
                            )
                            Text(
                                text = activeUser.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkTheme) Color.White else Color.Black
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Security Level",
                                fontSize = 9.sp,
                                color = if (isDarkTheme) Color.LightGray else Color.DarkGray
                            )
                            Text(
                                text = activeUser.role.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NeonPink
                            )
                        }
                    }
                }
            }
        }

        // Search & Category Add Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_input"),
                    placeholder = {
                        Text(
                            text = if (lang == "Indonesian") "Cari transaksi..." else "Search cashflows...",
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = if (isDarkTheme) ElectricCyan else NeonPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = if (isDarkTheme) Color.DarkGray else Color.LightGray,
                        focusedLabelColor = ElectricCyan,
                        focusedContainerColor = if (isDarkTheme) Color(0x33000000) else Color(0x33FFFFFF),
                        unfocusedContainerColor = if (isDarkTheme) Color(0x1F000000) else Color(0x1FFFFFFF)
                    ),
                    singleLine = true
                )

                // Add Category Quick Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isDarkTheme) Color(0x1A00F5FF) else Color(0x1A8A2BE2)
                        )
                        .border(
                            1.dp,
                            if (isDarkTheme) ElectricCyan.copy(alpha = 0.5f) else NeonPurple.copy(alpha = 0.5f),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { showAddCategoryDialog = true }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Custom Category",
                        tint = if (isDarkTheme) ElectricCyan else NeonPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Category Filter Quick Slider
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lang == "Indonesian") "Kategori Sumber" else "Income Sources",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                    if (activeFilterCat != null) {
                        Text(
                            text = if (lang == "Indonesian") "Reset Filter" else "Reset",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonPink,
                            modifier = Modifier.clickable { viewModel.setCategoryFilter(null) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        CategoryPill(
                            name = if (lang == "Indonesian") "Semua" else "All",
                            isSelected = activeFilterCat == null,
                            isDark = isDarkTheme,
                            onClick = { viewModel.setCategoryFilter(null) }
                        )
                    }
                    items(categories) { cat ->
                        CategoryPill(
                            name = cat.name,
                            isSelected = activeFilterCat == cat.name,
                            isDark = isDarkTheme,
                            onClick = { viewModel.setCategoryFilter(cat.name) }
                        )
                    }
                }
            }
        }

        // Transactions Header
        item {
            Text(
                text = if (lang == "Indonesian") "Arus Keuangan Terdata" else "Live Household Registry",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color.White else Color.Black,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Transction List Item Card
        if (incomes.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "No cashflows",
                            tint = Color.Gray,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (lang == "Indonesian") "Belum ada transaksi terhubung." else "No income transactions matching filters.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(incomes) { item ->
                IncomeCardHUD(
                    income = item,
                    isDark = isDarkTheme,
                    onClick = { showEditDialogForIncome = item },
                    onDelete = {
                        viewModel.deleteIncome(item)
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // --- Edit Dialog ---
    if (showEditDialogForIncome != null) {
        val incomeToEdit = showEditDialogForIncome!!
        EditIncomeOverlay(
            income = incomeToEdit,
            categories = categories,
            isDark = isDarkTheme,
            onDismiss = { showEditDialogForIncome = null },
            onUpdate = { updatedIncome ->
                viewModel.updateIncome(updatedIncome)
                showEditDialogForIncome = null
            }
        )
    }

    // --- Add Category Dialog ---
    if (showAddCategoryDialog) {
        AddCustomCategoryOverlay(
            isDark = isDarkTheme,
            onDismiss = { showAddCategoryDialog = false },
            onAdd = { customName ->
                viewModel.insertCategory(customName)
                showAddCategoryDialog = false
            }
        )
    }
}

@Composable
fun CategoryPill(
    name: String,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) {
                    if (isDark) NeonPurple else NeonPurple.copy(alpha = 0.8f)
                } else {
                    if (isDark) Color(0xFF161522) else Color(0xFFEBEBF5)
                }
            )
            .border(
                1.dp,
                if (isSelected) ElectricCyan else Color.Transparent,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = name,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.White else (if (isDark) Color.LightGray else Color.DarkGray)
        )
    }
}

@Composable
fun IncomeCardHUD(
    income: Income,
    isDark: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isDark) Color(0x3300F5FF) else Color(0x0A8A2BE2)
            )
            .border(
                1.dp,
                if (isDark) CyberPanelBorder else Color.LightGray,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Category/Source Cyber Badge Icon
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isDark) Color(0xFF100E22) else Color(0xFFEDEAF8)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (income.source) {
                            "Photo Editing" -> Icons.Default.Search
                            "Shopee Affiliate", "TikTok Affiliate" -> Icons.Default.Home
                            "Chat GPT" -> Icons.Default.Info
                            "CapCut Pro", "Video Editing" -> Icons.Default.List
                            "Netflix" -> Icons.Default.Home
                            else -> Icons.Default.Add
                        },
                        contentDescription = "Source Icon",
                        tint = NeonPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = income.source,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color.Black
                    )
                    Text(
                        text = "${income.notes} (${income.buyer})",
                        fontSize = 10.sp,
                        color = if (isDark) Color.LightGray else Color.DarkGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${income.date} ${income.time}",
                        fontSize = 8.sp,
                        color = Color.Gray
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "+Rp ${String.format("%,.0f", income.amount)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDark) ElectricCyan else Color(0xFF00AA50)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (income.status == "Success") Color(0x2200FF00) else Color(0x22FFFF00)
                            )
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = income.status.uppercase(),
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (income.status == "Success") Color.Green else Color.DarkGray
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_income_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = NeonPink,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
