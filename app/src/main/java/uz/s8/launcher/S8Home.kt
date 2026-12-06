package uz.s8.launcher

import android.annotation.SuppressLint
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ClassicScreenMode {
    HOME,
    MENU,
    APPS,
    BROWSER,
    PANEL,
    SETTINGS
}

private data class ClassicMenuOption(
    val label: String,
    val icon: ImageVector,
    val action: () -> Unit
)

private data class InstalledClassicApp(
    val appName: String,
    val packageName: String,
    val icon: ImageBitmap?
)

@Composable
fun S8HomeScreen(
    prefs: S8Prefs,
    isDefaultLauncher: Boolean,
    onOpenControlCenter: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onReopenSetupWizard: () -> Unit
) {
    val context = LocalContext.current

    var currentTime by remember { mutableStateOf(getTimeString()) }
    var currentDate by remember { mutableStateOf(getDateString()) }
    var screenMode by remember { mutableStateOf(ClassicScreenMode.HOME) }
    var selectedMenuIdx by remember { mutableIntStateOf(0) }
    var selectedAppIdx by remember { mutableIntStateOf(0) }
    var appPageIdx by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    var urlInput by remember { mutableStateOf("google.com") }
    var activeUrl by remember { mutableStateOf("https://www.google.com") }

    var brightnessVal by remember { mutableFloatStateOf(0.55f) }
    var quickFilterOn by remember { mutableStateOf(false) }
    var quickDiamondOn by remember { mutableStateOf(true) }
    var quickBluetoothOn by remember { mutableStateOf(false) }
    var quickSwapOn by remember { mutableStateOf(false) }

    var keypadToneOn by remember { mutableStateOf(true) }
    var keypadVibOn by remember { mutableStateOf(true) }
    var customPhoneName by remember { mutableStateOf("NOKIA ULTRA PRO") }
    var statusBanner by remember { mutableStateOf("") }

    var allApps by remember { mutableStateOf<List<InstalledClassicApp>>(emptyList()) }
    var customGamePkgs by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(Unit) {
        customGamePkgs = readSavedGamePackages(prefs)
        allApps = queryLauncherApps(context)
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = getTimeString()
            currentDate = getDateString()
            delay(15_000L)
        }
    }

    val filteredApps = remember(allApps, searchQuery, quickFilterOn) {
        val baseList = if (searchQuery.isBlank()) {
            allApps
        } else {
            val q = searchQuery.trim().lowercase(Locale.getDefault())
            allApps.filter { app ->
                app.appName.lowercase(Locale.getDefault()).contains(q) ||
                    app.packageName.lowercase(Locale.getDefault()).contains(q)
            }
        }
        if (quickFilterOn) {
            baseList.filter { app ->
                isGameApp(app.packageName, app.appName, customGamePkgs)
            }
        } else {
            baseList
        }
    }

    val pageSize = 16
    val totalPages = if (filteredApps.isEmpty()) 1 else ((filteredApps.size - 1) / pageSize) + 1
    val safePageIdx = appPageIdx.coerceIn(0, totalPages - 1)
    val pagedApps = remember(filteredApps, safePageIdx) {
        val start = safePageIdx * pageSize
        val end = (start + pageSize).coerceAtMost(filteredApps.size)
        if (start < end) filteredApps.subList(start, end) else emptyList()
    }

    val wallpaperBitmap = remember(prefs.customWallpaperUri) {
        val raw = prefs.customWallpaperUri
        if (raw != null && raw.isNotBlank()) {
            decodeBitmapFromUri(context, Uri.parse(raw))
        } else {
            null
        }
    }

    fun openSmartApp(app: InstalledClassicApp) {
        val game = isGameApp(app.packageName, app.appName, customGamePkgs)
        if (game) {
            statusBanner = "O'yin: " + app.appName
            launchAppStandard(context, app.packageName)
        } else {
            statusBanner = "Kichik oyna: " + app.appName
            val openedMini = launchAppMiniWindow(context, app.packageName)
            if (!openedMini) {
                launchAppStandard(context, app.packageName)
            }
        }
    }

    fun openCameraShortcut() {
        try {
            val camIntent = Intent("android.media.action.STILL_IMAGE_CAMERA").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(camIntent)
        } catch (_: Exception) {
            screenMode = ClassicScreenMode.APPS
        }
    }

    val menuOptions = remember(customPhoneName) {
        listOf(
            ClassicMenuOption(
                label = "Internet",
                icon = Icons.Rounded.Language,
                action = {
                    urlInput = "google.com"
                    activeUrl = "https://www.google.com"
                    screenMode = ClassicScreenMode.BROWSER
                }
            ),
            ClassicMenuOption(
                label = "Camera",
                icon = Icons.Rounded.PhotoCamera,
                action = { openCameraShortcut() }
            ),
            ClassicMenuOption(
                label = "Snake Classic Game",
                icon = Icons.Rounded.SportsEsports,
                action = {
                    searchQuery = "snake"
                    screenMode = ClassicScreenMode.APPS
                }
            ),
            ClassicMenuOption(
                label = "Customize Launcher",
                icon = Icons.Rounded.Palette,
                action = { screenMode = ClassicScreenMode.SETTINGS }
            ),
            ClassicMenuOption(
                label = "Exit Launcher",
                icon = Icons.Rounded.Lock,
                action = {
                    try {
                        val selector = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(selector)
                    } catch (_: Exception) {
                        screenMode = ClassicScreenMode.HOME
                    }
                }
            )
        )
    }

    val operatorLabel = remember(prefs.language) {
        if (prefs.language.equals("ru", ignoreCase = true)) {
            "Ucell"
        } else {
            "Ucell"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF030406))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Yuqori NOKIA ULTRA PRO sarlavhasi
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = customPhoneName,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 2.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Kichik klassik ekran oynasi
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.49f)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    when (screenMode) {
                        ClassicScreenMode.MENU -> Color(0xFF5D7A7E)
                        ClassicScreenMode.BROWSER -> Color.White
                        ClassicScreenMode.SETTINGS -> Color(0xFF0A0B0E)
                        else -> Color(0xFF0B1522)
                    }
                )
        ) {
            if (screenMode == ClassicScreenMode.HOME || screenMode == ClassicScreenMode.PANEL || screenMode == ClassicScreenMode.APPS) {
                if (wallpaperBitmap != null) {
                    Image(
                        bitmap = wallpaperBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    DefaultAlpineWallpaper(modifier = Modifier.fillMaxSize())
                }
            }

            when (screenMode) {
                ClassicScreenMode.HOME -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Yuqori signal, musiqa, Wi-Fi va batareya qatori
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SignalBarsWidget()
                                Text(
                                    text = "♪",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Wifi,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                BatteryPillWidget(percentText = "34")
                            }
                        }

                        // Markazda operator nomi, sana va o'ngda soat
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = operatorLabel,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                text = currentDate,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            if (statusBanner.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = statusBanner,
                                    color = Color(0xFFFDE047),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // O'ng tarafdagi qora soat lentasi
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xE606080A))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = currentTime,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        // Pastki Go to | Menu | Setting qatori
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Go to",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.clickable {
                                    appPageIdx = 0
                                    screenMode = ClassicScreenMode.APPS
                                }
                            )
                            Text(
                                text = "Menu",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.clickable {
                                    selectedMenuIdx = 0
                                    screenMode = ClassicScreenMode.MENU
                                }
                            )
                            Text(
                                text = "Setting",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.clickable {
                                    screenMode = ClassicScreenMode.SETTINGS
                                }
                            )
                        }
                    }
                }

                ClassicScreenMode.MENU -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF5D7A7E))
                            .padding(top = 6.dp, bottom = 4.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Go to",
                            color = Color(0xFF0A0F12),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            itemsIndexed(menuOptions) { index, item ->
                                val isSelected = index == selectedMenuIdx
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isSelected) Color(0xFF232528) else Color.Transparent
                                        )
                                        .clickable {
                                            selectedMenuIdx = index
                                            item.action()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = item.label,
                                        color = if (isSelected) Color.White else Color(0xFF0A0F12),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "Exit",
                                color = Color(0xFF0A0F12),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.clickable {
                                    screenMode = ClassicScreenMode.HOME
                                }
                            )
                        }
                    }
                }

                ClassicScreenMode.BROWSER -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE5E7EB))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = urlInput,
                                onValueChange = { urlInput = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = Color(0xFF111827),
                                    fontSize = 11.sp
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFF3F4F6),
                                    unfocusedContainerColor = Color(0xFFF3F4F6),
                                    focusedBorderColor = Color(0xFF9CA3AF),
                                    unfocusedBorderColor = Color(0xFFD1D5DB)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                            )
                            Button(
                                onClick = {
                                    val normalized = formatBrowserUrl(urlInput)
                                    activeUrl = normalized
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFE5E7EB),
                                    contentColor = Color(0xFF111827)
                                ),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text(
                                    text = "GO",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        EmbeddedMiniBrowser(
                            url = activeUrl,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }

                ClassicScreenMode.PANEL -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x55000000))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // 4 ta tezkor tugma
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                QuickToggleSquare(
                                    icon = Icons.Rounded.FilterAlt,
                                    active = quickFilterOn,
                                    activeTint = Color(0xFF111827),
                                    onClick = { quickFilterOn = !quickFilterOn }
                                )
                                QuickToggleSquare(
                                    icon = Icons.Rounded.Diamond,
                                    active = quickDiamondOn,
                                    activeTint = Color(0xFF84CC16),
                                    onClick = { quickDiamondOn = !quickDiamondOn }
                                )
                                QuickToggleSquare(
                                    icon = Icons.Rounded.Bluetooth,
                                    active = quickBluetoothOn,
                                    activeTint = Color(0xFF111827),
                                    onClick = {
                                        quickBluetoothOn = !quickBluetoothOn
                                        try {
                                            context.startActivity(
                                                Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        } catch (_: Exception) { }
                                    }
                                )
                                QuickToggleSquare(
                                    icon = Icons.Rounded.SwapVert,
                                    active = quickSwapOn,
                                    activeTint = Color(0xFF111827),
                                    onClick = {
                                        quickSwapOn = !quickSwapOn
                                        onOpenControlCenter()
                                    }
                                )
                            }

                            // Yorqinlik slayderi
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0x99374151))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WbSunny,
                                        contentDescription = null,
                                        tint = Color(0xFF111827),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Slider(
                                    value = brightnessVal,
                                    onValueChange = { value -> brightnessVal = value },
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color.White,
                                        activeTrackColor = Color.White,
                                        inactiveTrackColor = Color(0x889CA3AF)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(24.dp)
                                )
                            }

                            // Yashil Customize Launcher tugmasi
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(19.dp))
                                    .background(Color(0xFF84CC16))
                                    .clickable { screenMode = ClassicScreenMode.SETTINGS },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Customize Launcher",
                                    color = Color(0xFF0A0D06),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            // Pastki o'ngda Exit
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = "Exit",
                                    color = Color(0xFF090D10),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.clickable { screenMode = ClassicScreenMode.HOME }
                                )
                            }
                        }
                    }
                }

                ClassicScreenMode.APPS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x4D040810))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (searchQuery.isNotEmpty() || quickFilterOn) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (searchQuery.isNotEmpty()) ("Qidiruv: " + searchQuery) else "O'yinlar",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Tozalash",
                                    color = Color(0xFFFDE047),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        searchQuery = ""
                                        quickFilterOn = false
                                    }
                                )
                            }
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            itemsIndexed(pagedApps) { idx, app ->
                                val isSelected = idx == selectedAppIdx
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (isSelected) Color(0x55FFFFFF) else Color.Transparent
                                        )
                                        .clickable {
                                            selectedAppIdx = idx
                                            openSmartApp(app)
                                        }
                                        .padding(2.dp)
                                ) {
                                    val appBmp = app.icon
                                    if (appBmp != null) {
                                        Image(
                                            bitmap = appBmp,
                                            contentDescription = app.appName,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFF1F2937)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = app.appName.take(1).uppercase(Locale.getDefault()),
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = app.appName,
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        // Pastki sahifa nuqtalari
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val dotCount = totalPages.coerceAtMost(14)
                            for (p in 0 until dotCount) {
                                val activeDot = p == (safePageIdx % dotCount)
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 2.dp)
                                        .size(if (activeDot) 6.dp else 5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (activeDot) Color.White else Color(0x88CBD5E1)
                                        )
                                        .clickable { appPageIdx = p }
                                )
                            }
                        }
                    }
                }

                ClassicScreenMode.SETTINGS -> {
                    SettingsScreenContent(
                        isDefaultLauncher = isDefaultLauncher,
                        keypadToneOn = keypadToneOn,
                        onToggleKeypadTone = { keypadToneOn = it },
                        keypadVibOn = keypadVibOn,
                        onToggleKeypadVib = { keypadVibOn = it },
                        onRequestDefaultLauncher = onRequestDefaultLauncher,
                        onReopenSetupWizard = onReopenSetupWizard,
                        onOpenControlCenter = onOpenControlCenter,
                        onBackHome = { screenMode = ClassicScreenMode.HOME },
                        onRenamePhone = {
                            customPhoneName = if (customPhoneName == "NOKIA ULTRA PRO") {
                                "CLASSIC 1280 PRO"
                            } else {
                                "NOKIA ULTRA PRO"
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Pastki jismoniy telefon klaviaturasi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.47f)
                .background(Color(0xFF040507))
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Yuqori softkey va qo'ng'iroq / kvadrat OK tugmalari qatori
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HardwareKeyCap(
                        widthDp = 56,
                        heightDp = 24,
                        onClick = {
                            when (screenMode) {
                                ClassicScreenMode.HOME -> screenMode = ClassicScreenMode.APPS
                                ClassicScreenMode.APPS -> {
                                    appPageIdx = (appPageIdx - 1).coerceAtLeast(0)
                                }
                                else -> screenMode = ClassicScreenMode.HOME
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = null,
                            tint = Color(0xFFD1D5DB),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    HardwareKeyCap(
                        widthDp = 56,
                        heightDp = 28,
                        onClick = { screenMode = ClassicScreenMode.APPS }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "Ilovalar",
                            tint = Color(0xFF22C55E),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Markaziy katta kvadrat OK tugmasi
                HardwareKeyCap(
                    widthDp = 82,
                    heightDp = 56,
                    radiusDp = 12,
                    borderColor = Color(0xFFE5E7EB),
                    onClick = {
                        when (screenMode) {
                            ClassicScreenMode.HOME -> {
                                selectedMenuIdx = 0
                                screenMode = ClassicScreenMode.MENU
                            }
                            ClassicScreenMode.MENU -> {
                                menuOptions.getOrNull(selectedMenuIdx)?.action?.invoke()
                            }
                            ClassicScreenMode.APPS -> {
                                pagedApps.getOrNull(selectedAppIdx)?.let { openSmartApp(it) }
                            }
                            ClassicScreenMode.BROWSER -> {
                                activeUrl = formatBrowserUrl(urlInput)
                            }
                            ClassicScreenMode.PANEL -> {
                                screenMode = ClassicScreenMode.SETTINGS
                            }
                            ClassicScreenMode.SETTINGS -> {
                                screenMode = ClassicScreenMode.HOME
                            }
                        }
                    }
                ) {
                    Text(
                        text = "OK",
                        color = Color(0xFFE5E7EB),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HardwareKeyCap(
                        widthDp = 56,
                        heightDp = 24,
                        onClick = { screenMode = ClassicScreenMode.SETTINGS }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = null,
                            tint = Color(0xFFD1D5DB),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    HardwareKeyCap(
                        widthDp = 56,
                        heightDp = 28,
                        onClick = {
                            screenMode = when (screenMode) {
                                ClassicScreenMode.HOME -> ClassicScreenMode.HOME
                                ClassicScreenMode.APPS -> {
                                    if (appPageIdx + 1 < totalPages) {
                                        appPageIdx += 1
                                        ClassicScreenMode.APPS
                                    } else {
                                        ClassicScreenMode.HOME
                                    }
                                }
                                else -> ClassicScreenMode.HOME
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = "Orqaga",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 1..9, *, 0, # tugmalari
            val keypadMatrix = listOf(
                listOf("1" to "", "2" to "abc", "3" to "def"),
                listOf("4" to "ghi", "5" to "jkl", "6" to "mno"),
                listOf("7" to "pqrs", "8" to "tuv", "9" to "wxyz"),
                listOf("*" to "LOCK", "0" to "TORCH", "#" to "")
            )

            keypadMatrix.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { pair ->
                        val keyDigit = pair.first
                        val keySub = pair.second

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF1A1D22), Color(0xFF0E1013))
                                    )
                                )
                                .border(1.dp, Color(0xFF23272E), RoundedCornerShape(8.dp))
                                .clickable {
                                    when (keyDigit) {
                                        "1" -> {
                                            urlInput = "google.com"
                                            activeUrl = "https://www.google.com"
                                            screenMode = ClassicScreenMode.BROWSER
                                        }
                                        "2" -> {
                                            appPageIdx = 0
                                            screenMode = ClassicScreenMode.APPS
                                        }
                                        "3" -> screenMode = ClassicScreenMode.SETTINGS
                                        "0" -> {
                                            screenMode = if (screenMode == ClassicScreenMode.PANEL) {
                                                ClassicScreenMode.HOME
                                            } else {
                                                ClassicScreenMode.PANEL
                                            }
                                        }
                                        "*" -> {
                                            screenMode = if (screenMode == ClassicScreenMode.PANEL) {
                                                ClassicScreenMode.HOME
                                            } else {
                                                ClassicScreenMode.PANEL
                                            }
                                        }
                                        "#" -> screenMode = ClassicScreenMode.SETTINGS
                                        else -> {
                                            val digitNum = keyDigit.toIntOrNull()
                                            if (digitNum != null && pagedApps.isNotEmpty()) {
                                                val targetIdx = (digitNum - 1).coerceIn(0, pagedApps.lastIndex)
                                                selectedAppIdx = targetIdx
                                                openSmartApp(pagedApps[targetIdx])
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = keyDigit,
                                    color = Color(0xFFE5E7EB),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = FontFamily.Monospace
                                )
                                when (keySub) {
                                    "LOCK" -> Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = Color(0xFFE5E7EB),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    "TORCH" -> Icon(
                                        imageVector = Icons.Rounded.FlashlightOn,
                                        contentDescription = null,
                                        tint = Color(0xFFE5E7EB),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    "" -> Unit
                                    else -> Text(
                                        text = keySub,
                                        color = Color(0xFFD1D5DB),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreenContent(
    isDefaultLauncher: Boolean,
    keypadToneOn: Boolean,
    onToggleKeypadTone: (Boolean) -> Unit,
    keypadVibOn: Boolean,
    onToggleKeypadVib: (Boolean) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onReopenSetupWizard: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onBackHome: () -> Unit,
    onRenamePhone: () -> Unit
) {
    val defaultStatusText = if (isDefaultLauncher) "Default launcher" else "Not default"
    val defaultStatusColor = if (isDefaultLauncher) Color(0xFF22C55E) else Color(0xFFEAB308)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0B0E))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Settings",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Back",
                    color = Color(0xFFEAB308),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onBackHome() }
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1E1908),
                border = BorderStroke(1.dp, Color(0xFF5A470E)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFACC15)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhoneAndroid,
                                contentDescription = null,
                                tint = Color(0xFF111827),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Classic 1280 Launcher",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = defaultStatusText,
                                color = defaultStatusColor,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF2B220B),
                        border = BorderStroke(1.dp, Color(0xFFEAB308)),
                        modifier = Modifier.clickable { onRequestDefaultLauncher() }
                    ) {
                        Text(
                            text = "Change",
                            color = Color(0xFFEAB308),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Customize",
                color = Color(0xFFEAB308),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CustomizeMiniCard(
                    icon = Icons.Rounded.Visibility,
                    title = "Preview",
                    onClick = onBackHome,
                    modifier = Modifier.weight(1f)
                )
                CustomizeMiniCard(
                    icon = Icons.Rounded.Palette,
                    title = "Phone Theme",
                    onClick = onOpenControlCenter,
                    modifier = Modifier.weight(1f)
                )
                CustomizeMiniCard(
                    icon = Icons.Rounded.Wallpaper,
                    title = "Wallpaper",
                    onClick = onReopenSetupWizard,
                    modifier = Modifier.weight(1f)
                )
                CustomizeMiniCard(
                    icon = Icons.Rounded.PhoneAndroid,
                    title = "Phone name",
                    onClick = onRenamePhone,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Keypad",
                color = Color(0xFFEAB308),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF14161B),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF2B220B)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = Color(0xFFEAB308),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Keypad tone",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Play a sound when pressing keys",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Switch(
                            checked = keypadToneOn,
                            onCheckedChange = onToggleKeypadTone,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFFEAB308)
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF2B220B)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Vibration,
                                    contentDescription = null,
                                    tint = Color(0xFFEAB308),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Keypad vibration",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Vibrate when pressing keys",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Switch(
                            checked = keypadVibOn,
                            onCheckedChange = onToggleKeypadVib,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFFEAB308)
                            )
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Support & about",
                color = Color(0xFFEAB308),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF14161B),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SupportRowItem(
                        icon = Icons.Rounded.HelpOutline,
                        title = "Tutorial",
                        subtitle = "How to use?",
                        onClick = onReopenSetupWizard
                    )
                    SupportRowItem(
                        icon = Icons.Rounded.Star,
                        title = "Rate Classic 1280 Launcher",
                        subtitle = "Send feedback",
                        onClick = onBackHome
                    )
                    SupportRowItem(
                        icon = Icons.Rounded.Language,
                        title = "Language",
                        subtitle = "System default",
                        onClick = onReopenSetupWizard
                    )
                    SupportRowItem(
                        icon = Icons.Rounded.PrivacyTip,
                        title = "Privacy policy",
                        subtitle = "View app privacy policy",
                        onClick = onBackHome
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomizeMiniCard(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF16181E),
        border = BorderStroke(1.dp, Color(0xFF262A34)),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF2B220B)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color(0xFFEAB308),
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SupportRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF2B220B)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFFEAB308),
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF9CA3AF),
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF9CA3AF),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun QuickToggleSquare(
    icon: ImageVector,
    active: Boolean,
    activeTint: Color,
    onClick: () -> Unit
) {
    val bgColor = if (active) Color(0xFFE5E7EB) else Color(0xFFF3F4F6)
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = activeTint,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun HardwareKeyCap(
    widthDp: Int,
    heightDp: Int,
    radiusDp: Int = 8,
    borderColor: Color = Color(0xFF23272E),
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .width(widthDp.dp)
            .height(heightDp.dp)
            .clip(RoundedCornerShape(radiusDp.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A1D22), Color(0xFF0C0E11))
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(radiusDp.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun SignalBarsWidget() {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.SwapVert,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(13.dp)
        )
        val heights = listOf(5, 7, 9, 11, 13)
        heights.forEach { h ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h.dp)
                    .background(Color.White)
            )
        }
    }
}

@Composable
private fun BatteryPillWidget(percentText: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(26.dp)
                .height(14.dp)
                .border(1.dp, Color.White, RoundedCornerShape(2.dp))
                .padding(1.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.34f)
                    .align(Alignment.CenterStart)
                    .background(Color(0x44FFFFFF))
            )
            Text(
                text = percentText,
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(6.dp)
                .background(Color.White)
        )
    }
}

@Composable
private fun DefaultAlpineWallpaper(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0E4D54),
                            Color(0xFF1E7E78),
                            Color(0xFF5A4535),
                            Color(0xFF132634)
                        )
                    )
                )
        )
        ComposeCanvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = Color(0x337DF9C2),
                radius = w * 0.42f,
                center = Offset(w * 0.2f, h * 0.15f)
            )
            drawLine(
                color = Color(0x55FFFFFF),
                start = Offset(0f, h * 0.56f),
                end = Offset(w * 0.48f, h * 0.25f),
                strokeWidth = 3f
            )
            drawLine(
                color = Color(0x55FFFFFF),
                start = Offset(w * 0.48f, h * 0.25f),
                end = Offset(w * 0.92f, h * 0.54f),
                strokeWidth = 3f
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EmbeddedMiniBrowser(
    url: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                loadUrl(url)
            }
        },
        update = { webView ->
            if (webView.url != url) {
                webView.loadUrl(url)
            }
        },
        modifier = modifier
    )
}

private fun readSavedGamePackages(prefs: S8Prefs): Set<String> {
    return try {
        val method = prefs.javaClass.getMethod("getCustomGamePackages")
        val res = method.invoke(prefs)
        if (res is Set<*>) {
            res.mapNotNull { it?.toString() }.toSet()
        } else {
            emptySet()
        }
    } catch (_: Exception) {
        emptySet()
    }
}

private fun saveGamePackages(prefs: S8Prefs, packages: Set<String>) {
    try {
        val method = prefs.javaClass.getMethod("setCustomGamePackages", Set::class.java)
        method.invoke(prefs, packages)
    } catch (_: Exception) { }
}

private fun formatBrowserUrl(raw: String): String {
    val clean = raw.trim()
    if (clean.isEmpty()) return "https://www.google.com"
    return if (clean.startsWith("http://") || clean.startsWith("https://")) {
        clean
    } else if (clean.contains(".") && !clean.contains(" ")) {
        "https://" + clean
    } else {
        "https://www.google.com/search?q=" + Uri.encode(clean)
    }
}

private fun isGameApp(
    packageName: String,
    appName: String,
    customGames: Set<String>
): Boolean {
    if (customGames.contains(packageName)) return true
    val combined = (packageName + " " + appName).lowercase(Locale.getDefault())
    val gameTerms = listOf(
        "game", "snake", "roblox", "pubg", "freefire", "minecraft",
        "asphalt", "clash", "fifa", "efootball", "racing", "shooter"
    )
    return gameTerms.any { term -> combined.contains(term) }
}

private fun launchAppStandard(context: Context, packageName: String) {
    try {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    } catch (_: Exception) { }
}

private fun launchAppMiniWindow(context: Context, packageName: String): Boolean {
    return try {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val opts = ActivityOptions.makeBasic()
            context.startActivity(intent, opts.toBundle())
            true
        } else {
            context.startActivity(intent)
            true
        }
    } catch (_: Exception) {
        false
    }
}

private suspend fun queryLauncherApps(context: Context): List<InstalledClassicApp> {
    return withContext(Dispatchers.IO) {
        try {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN, null)
            mainIntent.addCategory(Intent.CATEGORY_LAUNCHER)
            val activities = pm.queryIntentActivities(mainIntent, 0)
            activities
                .mapNotNull { info ->
                    val pkg = info.activityInfo?.packageName
                    if (pkg == null || pkg == context.packageName) {
                        null
                    } else {
                        val title = info.loadLabel(pm).toString()
                        val bmp = drawableToImageBitmap(info.loadIcon(pm))
                        InstalledClassicApp(appName = title, packageName = pkg, icon = bmp)
                    }
                }
                .distinctBy { item -> item.packageName }
                .sortedBy { item -> item.appName.lowercase(Locale.getDefault()) }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

private fun drawableToImageBitmap(drawable: Drawable?): ImageBitmap? {
    if (drawable == null) return null
    if (drawable is BitmapDrawable) {
        val existing = drawable.bitmap
        if (existing != null) return existing.asImageBitmap()
    }
    val w = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
    val h = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
    return try {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        bitmap.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

private fun decodeBitmapFromUri(context: Context, uri: Uri): ImageBitmap? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input)?.asImageBitmap()
        }
    } catch (_: Exception) {
        null
    }
}

private fun getTimeString(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}

private fun getDateString(): String {
    return SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date())
}
