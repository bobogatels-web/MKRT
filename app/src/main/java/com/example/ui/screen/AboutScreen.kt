package com.example.ui.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel

@Composable
fun AboutScreen(
    viewModel: FinanceViewModel,
    isDarkTheme: Boolean
) {
    val lang by viewModel.currentLanguage.collectAsState()

    // Breathing float animation for the mascot
    val infiniteTransition = rememberInfiniteTransition(label = "mascot_breath")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteSpecFloat(),
        label = "offset"
    )

    // Footer neon pulse alpha
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // --- SECTION: LANGUAGE SWITCHER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDarkTheme) Color(0xFF141221) else Color(0xFFEBE7F7))
                .border(1.dp, NeonPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            LanguageButton(name = "English", active = lang == "English", onClick = { viewModel.setLanguage("English") })
            LanguageButton(name = "Indonesian", active = lang == "Indonesian", onClick = { viewModel.setLanguage("Indonesian") })
            LanguageButton(name = "Jawa", active = lang == "Jawa", onClick = { viewModel.setLanguage("Jawa") })
        }

        // --- TOP SECTION ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(y = floatOffset.dp)
        ) {
            // Premium Mascot Frame with glowing hexagons
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.Black)
                    .border(
                        BorderStroke(3.dp, Brush.linearGradient(listOf(NeonPurple, ElectricCyan, NeonPink))),
                        RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mascot_icon),
                    contentDescription = "Mascot Avatar Major",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "WAROHATHUN NI'MAH",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = if (isDarkTheme) Color.White else Color.Black,
                textAlign = TextAlign.Center,
                letterSpacing = 1.5.sp
            )

            Text(
                text = viewModel.getTranslatedText("tagline", "MENTERI KEUANGAN RUMAH TANGGA"),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDarkTheme) ElectricCyan else NeonPurple,
                textAlign = TextAlign.Center,
                letterSpacing = 1.2.sp
            )

            Row(
                modifier = Modifier.padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NeonPink.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("v1.0.0", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = NeonPink)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Gray.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("PRODUCTION RELEASE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = if (isDarkTheme) Color.White else Color.Black)
                }
            }
        }

        // --- SECTION: APPLICATION PURPOSE ---
        CardSectionHUD(title = "Tujuan Aplikasi", isDark = isDarkTheme) {
            Text(
                text = viewModel.getTranslatedText("app_purpose", ""),
                fontSize = 12.sp,
                color = if (isDarkTheme) Color.LightGray else Color.DarkGray,
                lineHeight = 18.sp
            )
        }

        // --- SECTION: FEATURES ---
        CardSectionHUD(title = "Fitur Aplikasi", isDark = isDarkTheme) {
            val appFeatures = listOf(
                "Income Management", "Multi User Finance", "Recurring Transactions",
                "Analytics Dashboard", "Financial Goals", "Reports Center",
                "Export PDF", "Export XLSX", "Export CSV", "Notifications",
                "Backup & Restore", "SQLite Offline Database", "MongoDB Sync",
                "Google Login", "Biometric Authentication", "Multi Language Support"
            )

            FlowRow(
                horizontalGap = 8.dp,
                verticalGap = 8.dp
            ) {
                appFeatures.forEach { feat ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isDarkTheme) Color(0x3300F5FF) else Color(0x1F8A2BE2))
                            .border(1.dp, if (isDarkTheme) CyberPanelBorder else Color.LightGray, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = feat,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) ElectricCyan else NeonPurple
                        )
                    }
                }
            }
        }

        // --- SECTION: DESIGN ---
        CardSectionHUD(title = "Design & Concept", isDark = isDarkTheme) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Designer", fontSize = 9.sp, color = Color.Gray)
                    Text("AHMAD AHFANI", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isDarkTheme) Color.White else Color.Black)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NeonPink)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("CYBERPUNK fintech", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            val items = listOf(
                "Tesla Inspired UI", "Revolut Financial Experience", "Binance Dashboard Style",
                "Notion Simplicity", "Cyberpunk 2077 Visual Language", "Premium Fintech Experience"
            )
            items.forEach { bullet ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = "bullet", tint = ElectricCyan, modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(bullet, fontSize = 11.sp, color = if (isDarkTheme) Color.LightGray else Color.DarkGray)
                }
            }
        }

        // --- SECTION: SPONSORS (Holographic Cards) ---
        CardSectionHUD(title = "Sponsors", isDark = isDarkTheme) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SponsorCard(name = "WIGASMADA IBRAHIM", role = "Prime Sponsor & Patron", isDark = isDarkTheme)
                SponsorCard(name = "BOSSAA.ID", role = "Fintech Joint Venture Publisher", isDark = isDarkTheme)
                SponsorCard(name = "NIM LUXLABEL", role = "Luxury Fashion Branding Director", isDark = isDarkTheme)
            }
        }

        // ___ SECTION: SQLite SQLite Backup Core Dashboard ___
        CardSectionHUD(title = "Backup & Local Sync", isDark = isDarkTheme) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Lakukan pencadangan SQLite secara aman. File hasil cadangan dapat ditransfer antar perangkat Android.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.triggerBackup() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("backup_db_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Backup", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CADANGKAN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.triggerRestore() },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("restore_db_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restore", tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PULIHKAN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }

        // --- SECTION: TECHNOLOGY STACK ---
        CardSectionHUD(title = "Technology Stack", isDark = isDarkTheme) {
            val techs = listOf(
                "Flutter", "FlutterFlow", "SQLite", "MongoDB", "Google Authentication",
                "Victory Native Charts", "PDF Generator", "Excel Export", "CSV Export", "Offline First Architecture"
            )
            FlowRow(horizontalGap = 6.dp, verticalGap = 6.dp) {
                techs.forEach { tech ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isDarkTheme) Color(0x33000000) else Color(0x11000000))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(tech, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (isDarkTheme) Color.LightGray else Color.DarkGray)
                    }
                }
            }
        }

        // --- SECTION: SUPPORTED PLATFORMS ---
        CardSectionHUD(title = "Supported Platforms", isDark = isDarkTheme) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Default.Star, "android", tint = ElectricCyan)
                Icon(Icons.Default.Star, "tablet", tint = NeonPurple)
                Icon(Icons.Default.Star, "web", tint = NeonPink)
                Icon(Icons.Default.Star, "desktop", tint = Color.LightGray)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text("Android, Android Tablet, Future Web, Future Desktop", fontSize = 11.sp, color = Color.Gray)
        }

        // --- SECTION: APPLICATION INFORMATION ---
        CardSectionHUD(title = "Informasi Aplikasi", isDark = isDarkTheme) {
            InfoRowItem(label = "App Name", value = "WAROHATHUN NI'MAH", isDark = isDarkTheme)
            InfoRowItem(label = "Category", value = "Household Financial Management", isDark = isDarkTheme)
            InfoRowItem(label = "Type", value = "Fintech Productivity Application", isDark = isDarkTheme)
            InfoRowItem(label = "Target Users", value = "Individuals / Families / Small Teams", isDark = isDarkTheme)
        }

        // --- SECTION: ACKNOWLEDGEMENTS ---
        CardSectionHUD(title = "Acknowledgements", isDark = isDarkTheme) {
            val thanks = listOf("Allah SWT", "Family Support", "Project Sponsors", "Application Users", "Open Source Community")
            thanks.forEach { thankyou ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, "star", tint = NeonPink, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(thankyou, fontSize = 11.sp, color = if (isDarkTheme) Color.LightGray else Color.DarkGray)
                }
            }
        }

        // --- FOOTER (Holographic glowing divider with custom credits) ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 30.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, ElectricCyan.copy(alpha = pulseAlpha), NeonPink.copy(alpha = pulseAlpha), Color.Transparent)
                        )
                    )
            )

            Text(
                text = "Created with FlutterFlow & Android Studio Jetpack Compose",
                fontSize = 11.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Designed By AHMAD AHFANI",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) ElectricCyan else NeonPurple,
                textAlign = TextAlign.Center
            )
            Text(
                text = "All Rights Reserved",
                fontSize = 10.sp,
                color = Color.DarkGray,
                textAlign = TextAlign.Center
            )
            Text(
                text = "WAROHATHUN NI'MAH © 2026",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDarkTheme) Color.White else Color.Black,
                textAlign = TextAlign.Center,
                letterSpacing = 1.sp
            )
        }
    }
}

// Subcomponent: Mini flow layout for badges
@Composable
fun FlowRow(
    horizontalGap: androidx.compose.ui.unit.Dp,
    verticalGap: androidx.compose.ui.unit.Dp,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.layout.Layout(content = content) { measurables, constraints ->
        var x = 0
        var y = 0
        var rowHeight = 0
        val hGap = horizontalGap.roundToPx()
        val vGap = verticalGap.roundToPx()

        val placeables = measurables.map { measurable ->
            val placeable = measurable.measure(constraints)
            if (x + placeable.width > constraints.maxWidth) {
                x = 0
                y += rowHeight + vGap
                rowHeight = 0
            }
            x += placeable.width + hGap
            rowHeight = maxOf(rowHeight, placeable.height)
            placeable
        }

        x = 0
        y = 0
        rowHeight = 0
        layout(constraints.maxWidth, y + rowHeight + 100) {
            placeables.forEach { placeable ->
                if (x + placeable.width > constraints.maxWidth) {
                    x = 0
                    y += rowHeight + vGap
                    rowHeight = 0
                }
                placeable.placeRelative(x, y)
                x += placeable.width + hGap
                rowHeight = maxOf(rowHeight, placeable.height)
            }
        }
    }
}

@Composable
fun LanguageButton(
    name: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clickable(onClick = onClick)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) NeonPurple else Color.Transparent)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = name,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) Color.White else Color.Gray
        )
    }
}

@Composable
fun CardSectionHUD(
    title: String,
    isDark: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) Color(0x12FFFFFF) else Color(0x33000000))
            .border(1.dp, if (isDark) Color(0x22FFFFFF) else Color.LightGray, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = title.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark) ElectricCyan else NeonPurple,
                letterSpacing = 1.sp
            )
            content()
        }
    }
}

@Composable
fun SponsorCard(
    name: String,
    role: String,
    isDark: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isDark) {
                    Brush.horizontalGradient(colors = listOf(Color(0xFF13092B), Color(0xFF03161A)))
                } else {
                    Brush.horizontalGradient(colors = listOf(Color(0xFFEBE7F7), Color(0xFFE0F3F5)))
                }
            )
            .border(
                1.dp,
                if (isDark) CyberPanelBorder else Color.LightGray,
                RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(name, fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (isDark) Color.White else Color.Black)
                Text(role, fontSize = 9.sp, color = Color.Gray)
            }
            Icon(Icons.Default.Star, contentDescription = "Sponsor Badge", tint = NeonPink, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun InfoRowItem(
    label: String,
    value: String,
    isDark: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else Color.Black)
    }
}

@Composable
fun infiniteSpecFloat(): InfiniteRepeatableSpec<Float> {
    return infiniteRepeatable(
        animation = tween(2200, easing = EaseInOutSine),
        repeatMode = RepeatMode.Reverse
    )
}
