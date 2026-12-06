package uz.s8.launcher

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SetupWizard(
    prefs: S8Prefs,
    onFinished: () -> Unit = {}
) {
    SetupWizardScreen(prefs = prefs, onFinished = onFinished)
}

@Composable
fun SetupWizardScreen(
    prefs: S8Prefs,
    onFinished: () -> Unit
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    var chosenLang by remember { mutableStateOf(prefs.selectedLang) }
    var chosenWallpaper by remember { mutableStateOf(prefs.customWallpaperUri) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val str = uri.toString()
            chosenWallpaper = str
            prefs.customWallpaperUri = str
        }
    }

    val stepTitle = when (stepIndex) {
        0 -> when (chosenLang) {
            S8Lang.UZ -> "Tilni tanlang"
            S8Lang.RU -> "Выберите язык"
            S8Lang.EN -> "Choose language"
        }
        1 -> when (chosenLang) {
            S8Lang.UZ -> "Fon rasmini tanlang"
            S8Lang.RU -> "Выберите обои"
            S8Lang.EN -> "Choose wallpaper"
        }
        else -> when (chosenLang) {
            S8Lang.UZ -> "Tayyor"
            S8Lang.RU -> "Готово"
            S8Lang.EN -> "All set"
        }
    }

    val nextButtonLabel = when (chosenLang) {
        S8Lang.UZ -> if (stepIndex < 2) "Davom etish" else "Boshlash"
        S8Lang.RU -> if (stepIndex < 2) "Далее" else "Начать"
        S8Lang.EN -> if (stepIndex < 2) "Next" else "Start"
    }

    val backButtonLabel = when (chosenLang) {
        S8Lang.UZ -> "Orqaga"
        S8Lang.RU -> "Назад"
        S8Lang.EN -> "Back"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0B0E))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "NOKIA ULTRA PRO",
                color = Color(0xFFEAB308),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.6.sp
            )

            Text(
                text = stepTitle,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            when (stepIndex) {
                0 -> {
                    val langOptions = listOf(
                        S8Lang.UZ to "O'zbekcha",
                        S8Lang.RU to "Русский",
                        S8Lang.EN to "English"
                    )
                    langOptions.forEach { entry ->
                        val langItem = entry.first
                        val langLabel = entry.second
                        val selected = chosenLang == langItem

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) Color(0xFF231D09) else Color(0xFF14161B),
                            border = BorderStroke(
                                1.dp,
                                if (selected) Color(0xFFEAB308) else Color(0xFF262A34)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    chosenLang = langItem
                                    prefs.selectedLang = langItem
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = langLabel,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (selected) "✓" else "",
                                    color = Color(0xFFEAB308),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                1 -> {
                    val wallpaperStatus = if (chosenWallpaper != null) {
                        "Fon tanlandi"
                    } else {
                        "Standart tog' foni"
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF14161B),
                        border = BorderStroke(1.dp, Color(0xFF262A34)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = wallpaperStatus,
                                color = Color(0xFFE5E7EB),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { imagePicker.launch("image/*") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFEAB308),
                                        contentColor = Color(0xFF0A0B0E)
                                    )
                                ) {
                                    Text(text = "Galereyadan", fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        chosenWallpaper = null
                                        prefs.customWallpaperUri = null
                                    }
                                ) {
                                    Text(text = "Standart", color = Color.White)
                                }
                            }
                        }
                    }
                }

                else -> {
                    val summaryLangText = when (chosenLang) {
                        S8Lang.UZ -> "Til: O'zbekcha"
                        S8Lang.RU -> "Язык: Русский"
                        S8Lang.EN -> "Language: English"
                    }
                    val summaryWallText = if (chosenWallpaper != null) {
                        "Fon: Maxsus rasm"
                    } else {
                        "Fon: Standart"
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF14161B),
                        border = BorderStroke(1.dp, Color(0xFF262A34)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = summaryLangText,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = summaryWallText,
                                color = Color(0xFF9CA3AF),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (stepIndex > 0) {
                OutlinedButton(
                    onClick = { stepIndex -= 1 },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(text = backButtonLabel, color = Color.White)
                }
            }

            Button(
                onClick = {
                    if (stepIndex < 2) {
                        stepIndex += 1
                    } else {
                        prefs.selectedLang = chosenLang
                        prefs.setupCompleted = true
                        onFinished()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEAB308),
                    contentColor = Color(0xFF0A0B0E)
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(
                    text = nextButtonLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
