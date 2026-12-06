package uz.s8.launcher

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun S8ControlCenterOverlay(
    visible: Boolean,
    prefs: S8Prefs,
    onDismiss: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onPrefsChanged: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable { onDismiss() }
        ) {
            S8ControlCenterPanel(
                prefs = prefs,
                onDismiss = onDismiss,
                onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                onPrefsChanged = onPrefsChanged,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .clickable(enabled = false) {}
            )
        }
    }
}

@Composable
fun S8ControlCenterPanel(
    prefs: S8Prefs,
    onDismiss: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onPrefsChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var panelEnabled by remember { mutableStateOf(prefs.controlCenterEnabled) }
    var isDefaultPanel by remember { mutableStateOf(prefs.isDefaultControlCenter) }

    var wifiOn by remember { mutableStateOf(isWifiEnabled(context)) }
    var btOn by remember { mutableStateOf(isBluetoothEnabled(context)) }
    var torchOn by remember { mutableStateOf(false) }
    var autoRotateOn by remember { mutableStateOf(isAutoRotateEnabled(context)) }
    var brightness by remember { mutableFloatStateOf(currentBrightness(context)) }
    var volume by remember { mutableFloatStateOf(currentVolume(context)) }

    LaunchedEffect(Unit) {
        wifiOn = isWifiEnabled(context)
        btOn = isBluetoothEnabled(context)
        autoRotateOn = isAutoRotateEnabled(context)
        brightness = currentBrightness(context)
        volume = currentVolume(context)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(Color(0xFF101622).copy(alpha = 0.96f))
            .padding(top = 34.dp, start = 16.dp, end = 16.dp, bottom = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "S8 Control Center",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = when {
                        !panelEnabled -> "O'chirilgan"
                        isDefaultPanel -> "Birlamchi boshqaruv paneli"
                        else -> "Birlamchi emas"
                    },
                    color = if (panelEnabled && isDefaultPanel) Color(0xFF38BDF8) else Color(0xFFFBBF24),
                    fontSize = 12.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenAccessibilitySettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Control Center yoqish/o'chirish va birlamchi qilish / chiqarish boshqaruvi
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Control Center faolligi",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (panelEnabled) "Yoqilgan" else "O'chirilgan",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = panelEnabled,
                onCheckedChange = { enabled ->
                    panelEnabled = enabled
                    prefs.controlCenterEnabled = enabled
                    if (!enabled) {
                        prefs.isDefaultControlCenter = false
                        isDefaultPanel = false
                    }
                    onPrefsChanged()
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isDefaultPanel) "Birlamchi panel (chiqarish mumkin)" else "Birlamchi panel qilib belgilash",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (isDefaultPanel) "Hozir birlamchi sifatida belgilangan" else "Birlamchi holatga o'tkazilmagan",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isDefaultPanel) Color(0xFFEF4444).copy(alpha = 0.22f)
                        else Color(0xFF2563EB)
                    )
                    .clickable {
                        if (isDefaultPanel) {
                            prefs.isDefaultControlCenter = false
                            isDefaultPanel = false
                        } else {
                            prefs.controlCenterEnabled = true
                            panelEnabled = true
                            prefs.isDefaultControlCenter = true
                            isDefaultPanel = true
                            onOpenAccessibilitySettings()
                        }
                        onPrefsChanged()
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (isDefaultPanel) "Chiqarish" else "Birlamchi",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // S8 tezkor tugmalar qatori 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            S8QuickTile(
                icon = Icons.Rounded.Wifi,
                label = "Wi-Fi",
                active = wifiOn,
                onClick = {
                    try {
                        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Exception) { }
                    wifiOn = isWifiEnabled(context)
                },
                modifier = Modifier.weight(1f)
            )
            S8QuickTile(
                icon = Icons.Rounded.Bluetooth,
                label = "Bluetooth",
                active = btOn,
                onClick = {
                    try {
                        context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Exception) { }
                    btOn = isBluetoothEnabled(context)
                },
                modifier = Modifier.weight(1f)
            )
            S8QuickTile(
                icon = Icons.Rounded.ScreenRotation,
                label = "Aylanish",
                active = autoRotateOn,
                onClick = {
                    val next = !autoRotateOn
                    if (setAutoRotate(context, next)) {
                        autoRotateOn = next
                    } else {
                        openWriteSettings(context)
                    }
                },
                modifier = Modifier.weight(1f)
            )
            S8QuickTile(
                icon = Icons.Rounded.FlashlightOn,
                label = "Fonar",
                active = torchOn,
                onClick = {
                    val next = !torchOn
                    if (setFlashlight(context, next)) {
                        torchOn = next
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Yorqinlik slayderi
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Rounded.BrightnessHigh,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Slider(
                value = brightness,
                onValueChange = { v ->
                    brightness = v
                    if (!setBrightness(context, v)) {
                        openWriteSettings(context)
                    }
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF38BDF8),
                    activeTrackColor = Color(0xFF38BDF8),
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                ),
                modifier = Modifier.weight(1f)
            )
        }

        // Ovoz slayderi
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Rounded.VolumeUp,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Slider(
                value = volume,
                onValueChange = { v ->
                    volume = v
                    setVolume(context, v)
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF38BDF8),
                    activeTrackColor = Color(0xFF38BDF8),
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun S8QuickTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (active) Color(0xFF2563EB) else Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun isWifiEnabled(context: Context): Boolean =
    try {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        wm?.isWifiEnabled == true
    } catch (_: Exception) {
        false
    }

private fun isBluetoothEnabled(context: Context): Boolean =
    try {
        val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        bm?.adapter?.isEnabled == true
    } catch (_: Exception) {
        false
    }

private fun isAutoRotateEnabled(context: Context): Boolean =
    try {
        Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
    } catch (_: Exception) {
        false
    }

private fun setAutoRotate(context: Context, enabled: Boolean): Boolean {
    if (!Settings.System.canWrite(context)) return false
    return try {
        Settings.System.putInt(
            context.contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            if (enabled) 1 else 0
        )
        true
    } catch (_: Exception) {
        false
    }
}

private fun setFlashlight(context: Context, enabled: Boolean): Boolean =
    try {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        val camId = cm?.cameraIdList?.firstOrNull()
        if (camId != null) {
            cm.setTorchMode(camId, enabled)
            true
        } else false
    } catch (_: Exception) {
        false
    }

private fun currentBrightness(context: Context): Float =
    try {
        val v = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        (v / 255f).coerceIn(0.05f, 1f)
    } catch (_: Exception) {
        0.5f
    }

private fun setBrightness(context: Context, fraction: Float): Boolean {
    if (!Settings.System.canWrite(context)) return false
    return try {
        val value = (fraction.coerceIn(0.05f, 1f) * 255).toInt()
        Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
        true
    } catch (_: Exception) {
        false
    }
}

private fun currentVolume(context: Context): Float =
    try {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val cur = am?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        val max = am?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    } catch (_: Exception) {
        0.5f
    }

private fun setVolume(context: Context, fraction: Float) {
    try {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).toInt()
        am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    } catch (_: Exception) { }
}

private fun openWriteSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(context)) {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) { }
    }
}
