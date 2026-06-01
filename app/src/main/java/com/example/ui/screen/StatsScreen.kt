package com.example.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Income
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun StatsScreen(
    viewModel: FinanceViewModel,
    isDarkTheme: Boolean
) {
    val incomes by viewModel.filteredIncomes.collectAsState()
    val allIncomesData by viewModel.allIncomes.collectAsState()
    val lang by viewModel.currentLanguage.collectAsState()

    var activeChartType by remember { mutableStateOf("line") } // "line", "bar", "pie"

    val totalIncome = incomes.sumOf { it.amount }

    // Prepare Category Data Map
    val categoryContributions = remember(incomes) {
        incomes.groupBy { it.source }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Document Export Center (Holographic Plate)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    if (isDarkTheme) Color(0x1F00F5FF) else Color(0x1A8A2BE2)
                )
                .border(
                    1.dp,
                    if (isDarkTheme) ElectricCyan.copy(alpha = 0.5f) else NeonPurple.copy(alpha = 0.5f),
                    RoundedCornerShape(24.dp)
                )
                .padding(18.dp)
        ) {
            Column {
                Text(
                    text = "EXPORT COMPLIANCE CENTER",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDarkTheme) ElectricCyan else NeonPurple,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = if (lang == "Indonesian") "Unduh Laporan Rumah Tangga Bersertifikasi" else "Download certified statements & raw feeds.",
                    fontSize = 11.sp,
                    color = if (isDarkTheme) Color.LightGray else Color.DarkGray
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.exportPDF() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_pdf_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "PDF", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.exportXLSX() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_xlsx_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.List, contentDescription = "XLSX", tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("XLSX", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }

                    Button(
                        onClick = { viewModel.exportCSV() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_csv_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "CSV", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Segmented Chart Selector tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (isDarkTheme) Color(0xFF13131D) else Color(0xFFEBEBF5)),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ChartTabItem(
                label = if (lang == "Indonesian") "Line Growth" else "Line Growth",
                isActive = activeChartType == "line",
                isDark = isDarkTheme,
                onClick = { activeChartType = "line" }
            )
            ChartTabItem(
                label = if (lang == "Indonesian") "Bar Harian" else "Daily Bar",
                isActive = activeChartType == "bar",
                isDark = isDarkTheme,
                onClick = { activeChartType = "bar" }
            )
            ChartTabItem(
                label = if (lang == "Indonesian") "Porsi Kontribusi" else "Contrib Pie",
                isActive = activeChartType == "pie",
                isDark = isDarkTheme,
                onClick = { activeChartType = "pie" }
            )
        }

        // Primary HUD Chart Panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    if (isDarkTheme) Color(0xFF111119) else Color(0xFFFFFFFF)
                )
                .border(
                    1.dp,
                    if (isDarkTheme) Color.DarkGray else Color.LightGray,
                    RoundedCornerShape(24.dp)
                )
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (activeChartType == "line") "INCOME ACCUMULATION TRACKER" else if (activeChartType == "bar") "DAILY REVENUE MAPPING" else "CATEGORY POWER MATRIX",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NeonPink,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "Filter Volume: Rp ${String.format("%,.2f", totalIncome)}",
                            fontSize = 11.sp,
                            color = if (isDarkTheme) Color.LightGray else Color.DarkGray
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricCyan.copy(alpha = 0.1f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "LIVE TELEMETRY",
                            fontSize = 8.sp,
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (activeChartType) {
                        "line" -> GrowthLineChart(incomes = incomes, isDark = isDarkTheme)
                        "bar" -> DailyComparisonBarChart(incomes = incomes, isDark = isDarkTheme)
                        "pie" -> CategoryContributePieChart(categoryContributions = categoryContributions, isDark = isDarkTheme)
                    }
                }
            }
        }

        // Quick Insights Metrics Cards Stack
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (lang == "Indonesian") "Parameter & Insights Finansial" else "Scientific Telemetry",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color.White else Color.Black
            )

            // Contribution Grid list
            categoryContributions.take(4).forEach { (catName, sumAmount) ->
                val ratio = if (totalIncome > 0) sumAmount / totalIncome else 0.0
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isDarkTheme) Color(0x12FFFFFF) else Color(0x33000000))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = catName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkTheme) Color.White else Color.Black
                            )
                            Text(
                                text = "Rp ${String.format("%,.0f", sumAmount)} (${String.format("%.1f", ratio * 100)}%)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkTheme) ElectricCyan else NeonPurple
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        // Progress bar representation
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color.Gray.copy(alpha = 0.3f))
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
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun ChartTabItem(
    label: String,
    isActive: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 12.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (isActive) {
                if (isDark) ElectricCyan else NeonPurple
            } else {
                Color.Gray
            }
        )
    }
}

// Custom Draw: Line Chart
@Composable
fun GrowthLineChart(incomes: List<Income>, isDark: Boolean) {
    val dataPoints = remember(incomes) {
        // Sort by date, accumulate amount
        val sorted = incomes.sortedBy { it.date }
        var currentSum = 0.0
        sorted.map {
            currentSum += it.amount
            currentSum
        }
    }

    if (dataPoints.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Insufficient data to plot line.", color = Color.Gray, fontSize = 11.sp)
        }
        return
    }

    val maxVal = dataPoints.maxOrNull() ?: 1.0
    val minVal = 0.0

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Draw grid lines
        val gridLinesCount = 4
        for (i in 0..gridLinesCount) {
            val y = height * i / gridLinesCount
            drawLine(
                color = if (isDark) Color(0x33FFFFFF) else Color(0x1F000000),
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1f
            )
        }

        // Build path
        val path = Path()
        val points = dataPoints.indices.map { i ->
            val x = if (dataPoints.count() > 1) {
                width * i / (dataPoints.count() - 1)
            } else {
                width / 2f
            }
            // Invert Y axis
            val normalizedY = (dataPoints[i] - minVal) / (maxVal - minVal)
            val y = height - (normalizedY.toFloat() * height * 0.85f)
            Offset(x, y)
        }

        // Draw Line gradient overlay
        if (points.isNotEmpty()) {
            path.moveTo(points.first().x, points.first().y)
            for (i in 1 until points.count()) {
                path.lineTo(points[i].x, points[i].y)
            }
            drawPath(
                path = path,
                color = ElectricCyan,
                style = Stroke(width = 4f)
            )

            // Subtle glowing bottom fill
            val fillPath = Path().apply {
                addPath(path)
                lineTo(points.last().x, height)
                lineTo(points.first().x, height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(ElectricCyan.copy(alpha = 0.25f), Color.Transparent)
                )
            )

            // Draw data nodes
            points.forEach { pt ->
                drawCircle(
                    color = NeonPink,
                    radius = 5f,
                    center = pt
                )
            }
        }
    }
}

// Custom Draw: Bar Chart
@Composable
fun DailyComparisonBarChart(incomes: List<Income>, isDark: Boolean) {
    // Map of day index sums
    val dayMap = remember(incomes) {
        val days = Array(7) { 0.0 }
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        incomes.forEach { item ->
            try {
                val date = sdf.parse(item.date)
                if (date != null) {
                    cal.time = date
                    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // Sun = 1, Sat = 7
                    // Shift to Mon = 0, Sun = 6
                    val idx = if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - 2
                    days[idx] = days[idx] + item.amount
                }
            } catch (e: Exception) {
                days[0] += item.amount
            }
        }
        days
    }

    val maxVal = dayMap.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
    val daysLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        val barCount = 7
        val barSpacing = 20.dp.toPx()
        val availableWidth = width - (barSpacing * (barCount + 1))
        val barWidth = availableWidth / barCount

        for (i in 0 until barCount) {
            val ratio = dayMap[i] / maxVal
            val barHeight = (ratio * height * 0.8f).toFloat()

            val x = barSpacing + i * (barWidth + barSpacing)
            val y = height - barHeight - 20.dp.toPx()

            // Draw bar using dynamic gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(NeonPink, NeonPurple)
                ),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight)
            )

            // Draw shadow base lines
            drawLine(
                color = if (isDark) ElectricCyan else NeonPurple,
                start = Offset(x, height - 18.dp.toPx()),
                end = Offset(x + barWidth, height - 18.dp.toPx()),
                strokeWidth = 2f
            )
        }
    }
}

// Custom Draw: Pie Chart
@Composable
fun CategoryContributePieChart(
    categoryContributions: List<Pair<String, Double>>,
    isDark: Boolean
) {
    if (categoryContributions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Insufficient ledger rows present.", color = Color.Gray, fontSize = 11.sp)
        }
        return
    }

    val total = categoryContributions.sumOf { it.second }
    val colors = listOf(NeonPurple, ElectricCyan, NeonPink, Color(0xFFE040FB), Color(0xFF00E5FF), Color(0xFFFF4081))

    Canvas(modifier = Modifier.fillMaxSize()) {
        val diameter = size.minDimension * 0.75f
        val x = (size.width - diameter) / 2
        val y = (size.height - diameter) / 2

        var currentAngle = 0f
        categoryContributions.forEachIndexed { idx, pair ->
            val sweep = ((pair.second / total) * 360f).toFloat()
            drawArc(
                color = colors[idx % colors.size],
                startAngle = currentAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset(x, y),
                size = Size(diameter, diameter)
            )
            currentAngle += sweep
        }
    }
}
