package com.example.treadmillsync

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// WHOOP Color Palette
val WhoopObsidian = Color(0xFF0B0E14)
val WhoopCardBg = Color(0xFF161B26)
val WhoopBorder = Color(0xFF252E3E)
val WhoopVolt = Color(0xFFCFFF04)
val WhoopCyan = Color(0xFF00E5FF)
val WhoopTextPrimary = Color(0xFFF7F9FC)
val WhoopTextMuted = Color(0xFF8F9BB3)

// ==========================================
// OPTION 1: WHOOP STRAIN GAUGE LAYOUT
// ==========================================
@Composable
fun Option1StrainGaugeScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WhoopObsidian)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TREADMILL SYNC",
                        color = WhoopTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "WHOOP STRAIN MODE",
                        color = WhoopVolt,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                // Live Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(WhoopCardBg)
                        .border(1.dp, WhoopBorder, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(WhoopVolt)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE",
                            color = WhoopTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.5f))

            // Strain Arc Gauge + Central Metric
            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sweepAngle = 240f
                    val startAngle = 150f
                    val strokeWidth = 16.dp.toPx()

                    // Background Track
                    drawArc(
                        color = WhoopBorder,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Active Arc Gradient
                    drawArc(
                        brush = Brush.horizontalGradient(listOf(WhoopCyan, WhoopVolt)),
                        startAngle = startAngle,
                        sweepAngle = sweepAngle * 0.5f, // 12.5 / 25 km/h
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "12.5",
                        color = WhoopTextPrimary,
                        fontSize = 60.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 60.sp
                    )
                    Text(
                        text = "KM / H",
                        color = WhoopVolt,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(WhoopCardBg)
                            .border(1.dp, WhoopBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "4:48 MIN/KM",
                            color = WhoopTextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Steppers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircleStepButton("-1", WhoopTextPrimary)
                    CircleStepButton("-0.1", WhoopTextMuted)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircleStepButton("+0.1", WhoopTextMuted)
                    CircleStepButton("+1", WhoopVolt)
                }
            }

            Spacer(modifier = Modifier.weight(0.8f))

            // Quick Access Pills
            Text(
                text = "TARGET STRAIN SPEEDS",
                color = WhoopTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            val presets = listOf(5.0f, 10.0f, 11.0f, 12.5f, 14.0f, 16.0f)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(presets) { p ->
                    val isSelected = p == 12.5f
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isSelected) WhoopVolt else WhoopCardBg)
                            .border(1.dp, if (isSelected) WhoopVolt else WhoopBorder, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "%.1f".format(p),
                            color = if (isSelected) WhoopObsidian else WhoopTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun CircleStepButton(text: String, textColor: Color) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(WhoopCardBg)
            .border(1.dp, WhoopBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

// ==========================================
// OPTION 2: WHOOP MULTI-METRIC DASHBOARD
// ==========================================
@Composable
fun Option2MultiMetricDashboardScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WhoopObsidian)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ATHLETIC DASHBOARD",
                    color = WhoopTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                IconButton(
                    onClick = {},
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(WhoopCardBg)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = WhoopTextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Hero Speed Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(WhoopCardBg)
                    .border(1.dp, WhoopCyan.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CURRENT SPEED",
                            color = WhoopCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "12.5",
                                color = WhoopTextPrimary,
                                fontSize = 54.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "KM/H",
                                color = WhoopTextMuted,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                        }
                    }

                    // Steppers inside card
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WhoopObsidian)
                                .border(1.dp, WhoopBorder, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("-", color = WhoopTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WhoopCyan)
                                .border(1.dp, WhoopCyan, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = WhoopObsidian)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sub Telemetry Cards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    title = "PACE",
                    value = "4:48",
                    unit = "MIN/KM",
                    accentColor = WhoopTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "EST. CADENCE",
                    value = "168",
                    unit = "SPM",
                    accentColor = WhoopVolt,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Quick Access Grid
            Text(
                text = "PRESET SPEEDS",
                color = WhoopTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            val presets = listOf(5.0f, 10.0f, 11.0f, 12.5f, 14.0f, 16.0f)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(presets) { p ->
                    val isSelected = p == 12.5f
                    Box(
                        modifier = Modifier
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) WhoopCyan else WhoopCardBg)
                            .border(1.dp, if (isSelected) WhoopCyan else WhoopBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "%.1f".format(p),
                            color = if (isSelected) WhoopObsidian else WhoopTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun MetricTile(title: String, value: String, unit: String, accentColor: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(WhoopCardBg)
            .border(1.dp, WhoopBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = title,
                color = WhoopTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    color = accentColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = unit,
                    color = WhoopTextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }
    }
}

// ==========================================
// OPTION 3: HYBRID ARC + WORKOUT PHASES
// ==========================================
@Composable
fun Option3HybridPhasesScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WhoopObsidian)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WORKOUT SYNC",
                    color = WhoopTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(WhoopVolt.copy(alpha = 0.15f))
                        .border(1.dp, WhoopVolt, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "TEMPO PHASE",
                        color = WhoopVolt,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.5f))

            // Central Speed Display
            Text(
                text = "14.0",
                color = WhoopTextPrimary,
                fontSize = 80.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "KM / H",
                color = WhoopVolt,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Curved Arc Slider Mock
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(WhoopBorder)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.56f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Brush.horizontalGradient(listOf(WhoopCyan, WhoopVolt)))
                        .align(Alignment.CenterStart)
                )
            }

            Spacer(modifier = Modifier.weight(0.8f))

            // Workout Phase Buttons
            Text(
                text = "WORKOUT PHASES",
                color = WhoopTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            val phases = listOf(
                "WARMUP" to 5.0f,
                "RECOVERY" to 8.0f,
                "TEMPO" to 14.0f,
                "INTERVAL" to 16.0f,
                "SPRINT" to 18.0f
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                phases.forEach { (name, speed) ->
                    val isActive = speed == 14.0f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isActive) WhoopVolt else WhoopCardBg)
                            .border(1.dp, if (isActive) WhoopVolt else WhoopBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = name,
                                color = if (isActive) WhoopObsidian else WhoopTextPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "%.1f KM/H".format(speed),
                                color = if (isActive) WhoopObsidian else WhoopTextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================
@Preview(name = "Option 1: WHOOP Strain Gauge", showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
fun PreviewOption1() {
    Option1StrainGaugeScreen()
}

@Preview(name = "Option 2: WHOOP Multi-Metric Dashboard", showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
fun PreviewOption2() {
    Option2MultiMetricDashboardScreen()
}

@Preview(name = "Option 3: WHOOP Hybrid Workout Phases", showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
fun PreviewOption3() {
    Option3HybridPhasesScreen()
}
