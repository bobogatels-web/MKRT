package com.example.ui.screen

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun FintechSuperApp(
    viewModel: FinanceViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val activeUser by viewModel.activeUser.collectAsState()
    val users by viewModel.allUsers.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val incomes by viewModel.filteredIncomes.collectAsState()
    val allIncomesData by viewModel.allIncomes.collectAsState()
    val recurringTrans by viewModel.recurringTransactions.collectAsState()
    val goals by viewModel.financialGoals.collectAsState()
    val lang by viewModel.currentLanguage.collectAsState()
    val activeNotif by viewModel.activeNotification.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeFilterCat by viewModel.selectedCategoryFilter.collectAsState()

    var activeTab by remember { mutableStateOf("home") } // "home", "stats", "bills", "goals", "about"
    var showAddIncomeDialog by remember { mutableStateOf(false) }
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var showAddRecurringDialog by remember { mutableStateOf(false) }
    var showUserSwitcher by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Background Cyber Brush according to colors chosen
    val bgBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            colors = listOf(DeepBlack, Color(0xFF0A0214), Color(0xFF021014))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFF0F2FA), Color(0xFFE6EAF5))
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        // Subtle Holographic mesh grid background drawings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeColor = if (isDarkTheme) Color(0x0A00F5FF) else Color(0x0F8A2BE2)
            val step = 60.dp.toPx()
            for (x in 0..size.width.toInt() step step.toInt()) {
                drawLine(
                    color = strokeColor,
                    start = androidx.compose.ui.geometry.Offset(x.toFloat(), 0f),
                    end = androidx.compose.ui.geometry.Offset(x.toFloat(), size.height),
                    strokeWidth = 1f
                )
            }
            for (y in 0..size.height.toInt() step step.toInt()) {
                drawLine(
                    color = strokeColor,
                    start = androidx.compose.ui.geometry.Offset(0f, y.toFloat()),
                    end = androidx.compose.ui.geometry.Offset(size.width, y.toFloat()),
                    strokeWidth = 1f
                )
            }
        }

        // Active layout wrapper
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                // Header (Branding & User Profile Switcher)
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Brand and holographic title
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonPurple.copy(alpha = 0.2f))
                                    .border(1.dp, ElectricCyan, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_mascot_icon),
                                    contentDescription = "Mascot Mini",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "WAROHATHUN",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDarkTheme) ElectricCyan else NeonPurple,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = viewModel.getTranslatedText("tagline", "MENTERI KEUANGAN RUMAH TANGGA"),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkTheme) NeonPink else Color.DarkGray,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        // Rightside actions: theme swap + user swapper trigger
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier.testTag("theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Theme Toggle",
                                    tint = if (isDarkTheme) ElectricCyan else NeonPurple
                                )
                            }

                            // Dynamic user pill (Cyber style)
                            Box(
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(19.dp))
                                    .background(
                                        if (isDarkTheme) Color(0xFF151221) else Color(0xFFE5E2F1)
                                    )
                                    .border(
                                        BorderStroke(1.dp, NeonPurple.copy(alpha = 0.4f)),
                                        RoundedCornerShape(19.dp)
                                    )
                                    .clickable { showUserSwitcher = true }
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(NeonPink)
                                    ) {
                                        Text(
                                            text = activeUser.name.take(1).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = activeUser.name,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDarkTheme) Color.White else Color.Black,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = activeUser.role,
                                            fontSize = 7.sp,
                                            color = if (isDarkTheme) ElectricCyan else Color.DarkGray
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "User Dropdown",
                                        tint = if (isDarkTheme) ElectricCyan else NeonPurple,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Glow Divider line (Cyber HUD look)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        ElectricCyan.copy(alpha = 0.5f),
                                        NeonPink.copy(alpha = 0.5f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            },
            bottomBar = {
                // Bottom HUD Navigation Center with customized edge-to-edge / navigationBarsPadding
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    color = if (isDarkTheme) Color(0xE6050505) else Color(0xE6FFFFFF),
                    tonalElevation = 8.dp
                ) {
                    Column {
                        // Glowing top line for the bottom nav
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            NeonPurple.copy(alpha = 0.5f),
                                            ElectricCyan.copy(alpha = 0.8f),
                                            NeonPurple.copy(alpha = 0.5f)
                                        )
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NavItem(
                                label = if (lang == "Indonesian") "Utama" else if (lang == "Jawa") "Dhuwit" else "Home",
                                icon = Icons.Default.Home,
                                isActive = activeTab == "home",
                                isDark = isDarkTheme,
                                onClick = { activeTab = "home" },
                                testTag = "nav_home"
                            )
                            NavItem(
                                label = if (lang == "Indonesian") "Analisis" else if (lang == "Jawa") "Grafik" else "Stats",
                                icon = Icons.Default.List,
                                isActive = activeTab == "stats",
                                isDark = isDarkTheme,
                                onClick = { activeTab = "stats" },
                                testTag = "nav_stats"
                            )
                            NavItem(
                                label = if (lang == "Indonesian") "Rutin" else if (lang == "Jawa") "Ajeg" else "Schedule",
                                icon = Icons.Default.Refresh,
                                isActive = activeTab == "bills",
                                isDark = isDarkTheme,
                                onClick = { activeTab = "bills" },
                                testTag = "nav_bills"
                            )
                            NavItem(
                                label = if (lang == "Indonesian") "Target" else if (lang == "Jawa") "Uborampe" else "Goals",
                                icon = Icons.Default.Star,
                                isActive = activeTab == "goals",
                                isDark = isDarkTheme,
                                onClick = { activeTab = "goals" },
                                testTag = "nav_goals"
                            )
                            NavItem(
                                label = if (lang == "Indonesian") "Tentang" else if (lang == "Jawa") "Pratandha" else "About",
                                icon = Icons.Default.Info,
                                isActive = activeTab == "about",
                                isDark = isDarkTheme,
                                onClick = { activeTab = "about" },
                                testTag = "nav_about"
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                // FAB for quickly adding appropriate things
                if (activeUser.role != "Viewer") {
                    FloatingActionButton(
                        onClick = {
                            when (activeTab) {
                                "home" -> showAddIncomeDialog = true
                                "goals" -> showAddGoalDialog = true
                                "bills" -> showAddRecurringDialog = true
                                else -> showAddIncomeDialog = true
                            }
                        },
                        containerColor = NeonPurple,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier
                            .testTag("floating_action_btn")
                            .border(BorderStroke(2.dp, ElectricCyan), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Item"
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Main Switch Transitions
                Crossfade(
                    targetState = activeTab,
                    modifier = Modifier.fillMaxSize()
                ) { tab ->
                    when (tab) {
                        "home" -> HomeScreen(
                            viewModel = viewModel,
                            isDarkTheme = isDarkTheme,
                            onAddIncomeClick = { showAddIncomeDialog = true }
                        )
                        "stats" -> StatsScreen(
                            viewModel = viewModel,
                            isDarkTheme = isDarkTheme
                        )
                        "bills" -> BillsScreen(
                            viewModel = viewModel,
                            isDarkTheme = isDarkTheme
                        )
                        "goals" -> GoalsScreen(
                            viewModel = viewModel,
                            isDarkTheme = isDarkTheme
                        )
                        "about" -> AboutScreen(
                            viewModel = viewModel,
                            isDarkTheme = isDarkTheme
                        )
                    }
                }

                // HUD overlay persistent notifications if active
                activeNotif?.let { notifMessage ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(top = 16.dp, start = 12.dp, end = 12.dp)
                            .testTag("hud_notification")
                    ) {
                        // Glass panel alert card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isDarkTheme) Color(0xCC08001F) else Color(0xCCE9E5F8)
                                )
                                .border(
                                    BorderStroke(1.dp, NeonPink),
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = "Alert",
                                        tint = NeonPink,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = notifMessage,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkTheme) Color.White else Color.Black
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.dismissNotification() },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close Alert",
                                        tint = if (isDarkTheme) Color.LightGray else Color.DarkGray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Dialog 1: Add Income ---
        if (showAddIncomeDialog) {
            AddIncomeOverlay(
                categories = categories,
                isDark = isDarkTheme,
                onDismiss = { showAddIncomeDialog = false },
                onAdd = { amount, source, buyer, notes, date, time ->
                    viewModel.insertIncome(amount, source, buyer, notes, date, time)
                    showAddIncomeDialog = false
                }
            )
        }

        // --- Dialog 2: Add Goal ---
        if (showAddGoalDialog) {
            AddGoalOverlay(
                isDark = isDarkTheme,
                onDismiss = { showAddGoalDialog = false },
                onAdd = { title, target, current, deadline ->
                    viewModel.insertGoal(title, target, current, deadline)
                    showAddGoalDialog = false
                }
            )
        }

        // --- Dialog 3: Add Recurring ---
        if (showAddRecurringDialog) {
            AddRecurringOverlay(
                isDark = isDarkTheme,
                onDismiss = { showAddRecurringDialog = false },
                onAdd = { amount, source, notes, frequency, nextDue ->
                    viewModel.insertRecurring(amount, source, notes, frequency, nextDue)
                    showAddRecurringDialog = false
                }
            )
        }

        // --- Dialog 4: User/Role Switcher ---
        if (showUserSwitcher) {
            UserSwitcherOverlay(
                currentActive = activeUser,
                users = users,
                isDark = isDarkTheme,
                onDismiss = { showUserSwitcher = false },
                onUserSelected = { user ->
                    viewModel.switchActiveUser(user)
                    showUserSwitcher = false
                }
            )
        }
    }
}

// Subcomponent: Navigation Icon Item
@Composable
fun NavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val transition = updateTransition(targetState = isActive, label = "nav_glow")
    val alpha by transition.animateFloat(label = "alpha") { if (it) 1f else 0.5f }
    val scale by transition.animateFloat(label = "scale") { if (it) 1.1f else 1.0f }

    Column(
        modifier = Modifier
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.scale(scale),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) {
                    if (isDark) ElectricCyan else NeonPurple
                } else {
                    if (isDark) Color.LightGray else Color.Gray
                },
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Normal,
            color = if (isActive) {
                if (isDark) ElectricCyan else NeonPurple
            } else {
                if (isDark) Color.Gray else Color.DarkGray
            }
        )
    }
}
