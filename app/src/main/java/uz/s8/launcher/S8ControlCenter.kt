package uz.s8.launcher

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun S8ControlCenterOverlay(
    prefs: S8Prefs,
    onDismiss: () -> Unit = {}
) {
    S8ControlCenterScreen(prefs = prefs, onClose = onDismiss)
}

@Composable
fun S8ControlCenterScreen(
    prefs: S8Prefs,
    onClose: () -> Unit = {}
) {
    val context = LocalContext.current

    var enabledState by remember { mutableStateOf(prefs.controlCenterEnabled) }
    var isDefaultControlCenter by remember { mutableStateOf(prefs.controlCenterEnabled) }
    var wifiActive by remember { mutableStateOf(true) }
    var bluetoothActive by remember { mutableStateOf(false) }
    var torchActive by remember { mutableStateOf(false) }
    var brightnessLevel by remember { mutableFloatStateOf(0.55f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE60A0B0E))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Control Center",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Yopish",
                    color = Color(0xFFEAB308),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onClose() }
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF14161B),
                border = BorderStroke(1.dp, Color(0xFF262A34)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isDefaultControlCenter) {
                                "Asosiy panel faol"
                            } else {
                                "Standart rejim"
                            },
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (enabledState) {
                                "Tezkor boshqaruv yoqilgan"
                            } else {
                                "Tezkor boshqaruv o'chirilgan"
                            },
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp
                        )
                    }

                    Switch(
                        checked = enabledState,
                        onCheckedChange = { checked ->
                            enabledState = checked
                            isDefaultControlCenter = checked
                            prefs.controlCenterEnabled = checked
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFFEAB308)
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ControlTile(
                    icon = Icons.Rounded.Wifi,
                    label = "Wi-Fi",
                    active = wifiActive,
                    onClick = {
                        wifiActive = !wifiActive
                        try {
                            context.startActivity(
                                Intent(Settings.ACTION_WIFI_SETTINGS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (_: Exception) { }
                    },
                    modifier = Modifier.weight(1f)
                )
                ControlTile(
                    icon = Icons.Rounded.Bluetooth,
                    label = "Bluetooth",
                    active = bluetoothActive,
                    onClick = {
                        bluetoothActive = !bluetoothActive
                        try {
                            context.startActivity(
                                Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (_: Exception) { }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ControlTile(
                    icon = Icons.Rounded.FlashlightOn,
                    label = "Fonar",
                    active = torchActive,
                    onClick = { torchActive = !torchActive },
                    modifier = Modifier.weight(1f)
                )
                ControlTile(
                    icon = Icons.Rounded.Settings,
                    label = "Sozlamalar",
                    active = false,
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(Settings.ACTION_SETTINGS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (_: Exception) { }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF14161B),
                border = BorderStroke(1.dp, Color(0xFF262A34)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Yorqinlik",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = brightnessLevel,
                        onValueChange = { value -> brightnessLevel = value },
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFEAB308),
                            activeTrackColor = Color(0xFFEAB308),
                            inactiveTrackColor = Color(0xFF2D323D)
                        )
                    )
                }
            }
        }

        Button(
            onClick = {
                isDefaultControlCenter = true
                enabledState = true
                prefs.controlCenterEnabled = true
                onClose()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFEAB308),
                contentColor = Color(0xFF0A0B0E)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = "Saqlash va qaytish",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun ControlTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (active) Color(0xFF2A230B) else Color(0xFF14161B)
    val borderCol = if (active) Color(0xFFEAB308) else Color(0xFF262A34)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderCol),
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFFEAB308) else Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
