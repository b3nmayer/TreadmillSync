package com.example.treadmillsync

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.treadmillsync.ui.theme.*
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private var bleService: BleService? = null
    private var isBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as BleService.LocalBinder
            bleService = binder.getService()
            isBound = true
            viewModel.bleService = bleService
            viewModel.bleManager = bleService?.bleManager
            checkPermissionsAndStart()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
            bleService = null
            viewModel.bleService = null
            viewModel.bleManager = null
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.all { it }) {
            startBleService()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        Intent(this, BleService::class.java).also { intent ->
            bindService(intent, connection, Context.BIND_AUTO_CREATE)
        }

        setContent {
            TreadmillSyncTheme {
                TreadmillApp(viewModel)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }

    private fun checkPermissionsAndStart() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            permissions.add(Manifest.permission.BLUETOOTH)
            permissions.add(Manifest.permission.BLUETOOTH_ADMIN)
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val missingPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isEmpty()) {
            startBleService()
        } else {
            requestPermissionLauncher.launch(missingPermissions.toTypedArray())
        }
    }

    private fun startBleService() {
        val intent = Intent(this, BleService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        viewModel.bleManager?.startAdvertising()
    }
}

@Composable
fun TreadmillApp(viewModel: MainViewModel) {
    var showSettings by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(WhoopObsidian)) {
        AnimatedContent(
            targetState = showSettings,
            transitionSpec = {
                if (targetState) {
                    slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                } else {
                    slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                }
            },
            label = "ScreenTransition"
        ) { isSettings ->
            if (isSettings) {
                SettingsScreen(viewModel, onBack = { showSettings = false })
            } else {
                MainControlScreen(viewModel, onOpenSettings = { showSettings = true })
            }
        }
    }
}

@Composable
fun MainControlScreen(viewModel: MainViewModel, onOpenSettings: () -> Unit) {
    val displaySpeed = viewModel.getDisplaySpeed()
    val isMetric = viewModel.unit == SpeedUnit.METRIC
    val unitText = if (isMetric) "KM / H" else "MPH"
    val maxArcSpeed = if (isMetric) 20.0f else 20.0f * 0.621371f

    val speedKmh = viewModel.speedKmh
    val paceString = if (speedKmh > 0.5f) {
        val totalSeconds = if (isMetric) (3600 / speedKmh).toInt() else (3600 / (speedKmh * 0.621371f)).toInt()
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        val unitPace = if (isMetric) "min/km" else "min/mi"
        "%d:%02d %s".format(minutes, seconds, unitPace)
    } else {
        if (isMetric) "--:-- min/km" else "--:-- min/mi"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // WHOOP Top Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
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

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Live Broadcast Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(WhoopCardBg)
                        .border(1.dp, WhoopBorder, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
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
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(WhoopCardBg)
                        .border(1.dp, WhoopBorder, CircleShape)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = WhoopTextPrimary, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(modifier = Modifier.weight(0.3f))

        // Strain Gauge Circular Gauge + Central Metrics
        Box(
            modifier = Modifier.size(240.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sweepAngle = 240f
                val startAngle = 150f
                val strokeWidth = 14.dp.toPx()

                // Background Gauge Track
                drawArc(
                    color = WhoopBorder,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Active Strain Arc Gradient
                val activeSweep = ((displaySpeed / maxArcSpeed) * sweepAngle).coerceIn(0f, sweepAngle)
                if (activeSweep > 0f) {
                    drawArc(
                        brush = Brush.horizontalGradient(listOf(WhoopCyan, WhoopVolt)),
                        startAngle = startAngle,
                        sweepAngle = activeSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "%.1f".format(displaySpeed),
                    color = WhoopTextPrimary,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 58.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = unitText,
                    color = WhoopVolt,
                    fontSize = 12.sp,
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
                        text = paceString,
                        color = WhoopTextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Stepper Buttons (-1, -0.1, +0.1, +1)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircleStepButton(text = "-1", textColor = WhoopTextPrimary) { viewModel.decrementWhole() }
                CircleStepButton(text = "-0.1", textColor = WhoopTextMuted) { viewModel.decrementDecimal() }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircleStepButton(text = "+0.1", textColor = WhoopTextMuted) { viewModel.incrementDecimal() }
                CircleStepButton(text = "+1", textColor = WhoopVolt) { viewModel.incrementWhole() }
            }
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // Target Strain Speeds Header
        Text(
            text = "TARGET STRAIN SPEEDS",
            color = WhoopTextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(start = 8.dp, bottom = 10.dp)
        )

        // 3 Rows (9 Buttons) Preset Grid
        val presets = if (isMetric) viewModel.presetsMetric else viewModel.presetsImperial

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            itemsIndexed(presets) { _, preset ->
                val isSelected = (displaySpeed * 10).roundToInt() == (preset * 10).roundToInt()
                WhoopPresetButton(
                    value = preset,
                    isSelected = isSelected,
                    onClick = { viewModel.setSpeedFromDisplay(preset) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun CircleStepButton(text: String, textColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(WhoopCardBg)
            .border(1.dp, WhoopBorder, CircleShape)
            .clickable { onClick() },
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

@Composable
fun WhoopPresetButton(value: Float, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (isSelected) WhoopVolt else WhoopCardBg)
            .border(
                1.dp,
                if (isSelected) WhoopVolt else WhoopBorder,
                RoundedCornerShape(24.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "%.1f".format(value),
            color = if (isSelected) WhoopObsidian else WhoopTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SettingsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SETTINGS",
                color = WhoopTextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp
            )
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(WhoopCardBg)
                    .border(1.dp, WhoopBorder, CircleShape)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = WhoopTextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        SettingsSectionTitle("SPEED UNIT")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(WhoopCardBg)
                .border(1.dp, WhoopBorder, RoundedCornerShape(16.dp))
                .padding(4.dp)
        ) {
            UnitToggleButton(
                text = "METRIC (KM/H)",
                isSelected = viewModel.unit == SpeedUnit.METRIC,
                onClick = { viewModel.unit = SpeedUnit.METRIC }
            )
            UnitToggleButton(
                text = "IMPERIAL (MPH)",
                isSelected = viewModel.unit == SpeedUnit.IMPERIAL,
                onClick = { viewModel.unit = SpeedUnit.IMPERIAL }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        SettingsSectionTitle("PRESET BUTTONS (9 PRESETS)")
        val presets = if (viewModel.unit == SpeedUnit.METRIC) viewModel.presetsMetric else viewModel.presetsImperial

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(presets) { index, preset ->
                PresetEditField(
                    value = preset,
                    onValueChange = { viewModel.updatePreset(index, it) }
                )
            }
        }
    }
}

@Composable
fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        color = WhoopTextMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
    )
}

@Composable
fun RowScope.UnitToggleButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) WhoopVolt else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) WhoopObsidian else WhoopTextMuted,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun PresetEditField(value: Float, onValueChange: (Float) -> Unit) {
    var textValue by remember(value) { mutableStateOf(value.toString()) }

    OutlinedTextField(
        value = textValue,
        onValueChange = {
            textValue = it
            it.toFloatOrNull()?.let { f -> onValueChange(f) }
        },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = WhoopTextPrimary,
            unfocusedTextColor = WhoopTextPrimary,
            focusedContainerColor = WhoopCardBg,
            unfocusedContainerColor = WhoopCardBg,
            focusedBorderColor = WhoopVolt,
            unfocusedBorderColor = WhoopBorder
        ),
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
    )
}
