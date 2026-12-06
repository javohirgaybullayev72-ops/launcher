package uz.s8.launcher

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun SetupWizard(
    prefs: S8Prefs,
    isDefaultLauncher: Boolean,
    onRequestDefaultLauncher: () -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var step by remember { mutableIntStateOf(0) }
    var selectedLang by remember { mutableStateOf(prefs.language) }
    var selectedWall by remember { mutableStateOf(S8Wallpapers.byId(prefs.wallpaperId)) }
    var customUri by remember { mutableStateOf(prefs.customWallpaperUri) }
    var applyingWall by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            customUri = uri.toString()
            prefs.customWallpaperUri = uri.toString()
        }
    }

    val welcomeTitle = when (selectedLang) {
        S8Lang.UZ -> "Xush kelibsiz"
        S8Lang.RU -> "Добро пожаловать"
        S8Lang.EN -> "Welcome"
    }
    val welcomeSub = when (selectedLang) {
        S8Lang.UZ -> "Samsung Galaxy S8 Experience sozlamalari"
        S8Lang.RU -> "Настройка Samsung Galaxy S8 Experience"
        S8Lang.EN -> "Samsung Galaxy S8 Experience setup"
    }
    val stepLangTitle = when (selectedLang) {
        S8Lang.UZ -> "Tilni tanlang"
        S8Lang.RU -> "Выберите язык"
        S8Lang.EN -> "Choose language"
    }
    val stepWallTitle = when (selectedLang) {
        S8Lang.UZ -> "S8 fon rasmini tanlang"
        S8Lang.RU -> "Выберите обои S8"
        S8Lang.EN -> "Choose S8 wallpaper"
    }
    val stepHomeTitle = when (selectedLang) {
        S8Lang.UZ -> "Birlamchi Launcher"
        S8Lang.RU -> "Лаунчер по умолчанию"
        S8Lang.EN -> "Default Launcher"
    }
    val stepHomeDesc = when (selectedLang) {
        S8Lang.UZ -> "S8 Launcher dasturini asosiy ekran sifatida belgilang."
        S8Lang.RU -> "Выберите S8 Launcher как главный экран по умолчанию."
        S8Lang.EN -> "Set S8 Launcher as your default home screen."
    }
    val nextText = when (selectedLang) {
        S8Lang.UZ -> "Keyingisi"
        S8Lang.RU -> "Далее"
        S8Lang.EN -> "Next"
    }
    val backText = when (selectedLang) {
        S8Lang.UZ -> "Orqaga"
        S8Lang.RU -> "Назад"
        S8Lang.EN -> "Back"
    }
    val finishText = when (selectedLang) {
        S8Lang.UZ -> "Boshlash"
        S8Lang.RU -> "Начать"
        S8Lang.EN -> "Get started"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(selectedWall.startColor),
                        Color(selectedWall.midColor),
                        Color(selectedWall.endColor)
                    )
                )
            )
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = welcomeTitle,
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Light
            )
            Text(
                text = welcomeSub,
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { idx ->
                    Box(
                        modifier = Modifier
                            .height(4.dp)
                            .weight(1f)
                            .clip(CircleShape)
                            .background(
                                if (idx <= step) Color(selectedWall.glowColor)
                                else Color.White.copy(alpha = 0.22f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            when (step) {
                0 -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stepLangTitle,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    S8Lang.entries.forEach { lang ->
                        val active = selectedLang == lang
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (active) Color.White.copy(alpha = 0.22f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (active) Color.White else Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable {
                                    selectedLang = lang
                                    prefs.language = lang
                                }
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = lang.label,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (active) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                1 -> {
                    Text(
                        text = stepWallTitle,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(S8Wallpapers.items, key = { it.id }) { item ->
                            val isSel = selectedWall.id == item.id && customUri == null
                            Box(
                                modifier = Modifier
                                    .height(112.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(item.startColor),
                                                Color(item.midColor),
                                                Color(item.glowColor)
                                            )
                                        )
                                    )
                                    .border(
                                        width = if (isSel) 2.5.dp else 1.dp,
                                        color = if (isSel) Color.White else Color.White.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .clickable {
                                        customUri = null
                                        prefs.customWallpaperUri = null
                                        selectedWall = item
                                        prefs.wallpaperId = item.id
                                        applyingWall = true
                                        scope.launch {
                                            applyS8WallpaperToSystem(context, item)
                                            applyingWall = false
                                        }
                                    }
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.align(Alignment.BottomStart)
                                )
                                if (isSel) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .align(Alignment.TopEnd),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (customUri != null) "Galereya rasmi tanlandi" else "Galereyadan rasm tanlash",
                            color = Color.White
                        )
                    }
                    if (applyingWall) {
                        Text(
                            text = "Fon o'rnatilmoqda...",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = stepHomeTitle,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stepHomeDesc,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (isDefaultLauncher) "Holati: Birlamchi Launcher faol" else "Holati: Hali birlamchi emas",
                            color = if (isDefaultLauncher) Color(0xFF4ADE80) else Color(0xFFFBBF24),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onRequestDefaultLauncher,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            )
                        ) {
                            Text(
                                text = when (selectedLang) {
                                    S8Lang.UZ -> "Birlamchi qilib belgilash"
                                    S8Lang.RU -> "Сделать по умолчанию"
                                    S8Lang.EN -> "Set as default"
                                }
                            )
                        }
                    }
                }
            }

            if (step != 1) {
                Spacer(modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = backText, color = Color.White)
                    }
                }

                if (step < 2) {
                    Button(
                        onClick = { step++ },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(text = nextText)
                    }
                } else {
                    Button(
                        onClick = {
                            prefs.setupCompleted = true
                            onFinish()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(text = finishText)
                    }
                }
            }
        }
    }
}
