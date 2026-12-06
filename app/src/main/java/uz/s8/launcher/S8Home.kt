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
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

private data class MiniAppItem(
    val title: String,
    val pkg: String,
    val icon: ImageBitmap?
)

private data class MenuEntry(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onSelect: () -> Unit
)

private enum class MiniScreenMode {
    HOME,
    MENU,
    APPS,
    BROWSER,
    SETTINGS
}

@Composable
fun S8HomeScreen(
    prefs: S8Prefs,
    isDefaultLauncher: Boolean,
    onOpenControlCenter: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onReopenSetupWizard: () -> Unit
) {
    val context = LocalContext.current
    var timeText by remember { mutableStateOf(formatCurrentTime()) }
    var dateText by remember { mutableStateOf(formatCurrentDate()) }

    var screenMode by remember { mutableStateOf(MiniScreenMode.HOME) }
    var selectedMenuIndex by remember { mutableIntStateOf(0) }
    var selectedAppIndex by remember { mutableIntStateOf(0) }
    var appSearch by remember { mutableStateOf("") }
    var browserUrl by remember { mutableStateOf("https://www.google.com") }
    var inputUrlText by remember { mutableStateOf("https://www.google.com") }
    var miniStatusMessage by remember { mutableStateOf("") }

    var installedApps by remember { mutableStateOf<List<MiniAppItem>>(emptyList()) }
    var customGamePackages by remember { mutableStateOf(prefs.getCustomGamePackages()) }

    LaunchedEffect(Unit) {
        while (true) {
            timeText = formatCurrentTime()
            dateText = formatCurrentDate()
            delay(15_000L)
        }
    }

    LaunchedEffect(Unit) {
        installedApps = loadInstalledApps(context)
    }

    val filteredApps = remember(installedApps, appSearch) {
        if (appSearch.isBlank()) {
            installedApps
        } else {
            val q = appSearch.trim().lowercase(Locale.getDefault())
            installedApps.filter { item ->
                item.title.lowercase(Locale.getDefault()).contains(q) ||
                    item.pkg.lowercase(Locale.getDefault()).contains(q)
            }
        }
    }

    val menuItems = remember(prefs.language) {
        listOf(
            MenuEntry(
                title = "Internet",
                subtitle = "Kichik oynada ochish",
                icon = Icons.Rounded.Language,
                onSelect = {
                    inputUrlText = "https://www.google.com"
                    browserUrl = "https://www.google.com"
                    screenMode = MiniScreenMode.BROWSER
                    miniStatusMessage = ""
                }
            ),
            MenuEntry(
                title = "Ilovalar",
                subtitle = "Kichik ekran ro'yxati",
                icon = Icons.Rounded.Home,
                onSelect = {
                    selectedAppIndex = 0
                    screenMode = MiniScreenMode.APPS
                    miniStatusMessage = ""
                }
            ),
            MenuEntry(
                title = "Sozlamalar",
                subtitle = "Mavzu, fon va o'yin rejimi",
                icon = Icons.Rounded.Settings,
                onSelect = {
                    screenMode = MiniScreenMode.SETTINGS
                    miniStatusMessage = ""
                }
            ),
            MenuEntry(
                title = "Boshqaruv paneli",
                subtitle = "Tezkor tugmalar va yorqinlik",
                icon = Icons.Rounded.Tune,
                onSelect = {
                    onOpenControlCenter()
                }
            ),
            MenuEntry(
                title = "Sozlash oynasi",
                subtitle = "Til va boshlang'ich sozlash",
                icon = Icons.Rounded.Palette,
                onSelect = {
                    onReopenSetupWizard()
                }
            )
        )
    }

    fun launchTargetApp(appItem: MiniAppItem) {
        val isGame = isGamePackage(appItem.pkg, appItem.title, customGamePackages)
        if (isGame) {
            miniStatusMessage = "O'yin katta ekranda: " + appItem.title
            openAppFullScreen(context, appItem.pkg)
        } else {
            miniStatusMessage = "Kichik oynada: " + appItem.title
            val launchedMini = openAppInMiniWindow(context, appItem.pkg)
            if (!launchedMini) {
                openAppFullScreen(context, appItem.pkg)
            }
        }
    }

    val customWallpaper = remember(prefs.customWallpaperUri) {
        val rawUri = prefs.customWallpaperUri
        if (rawUri != null && rawUri.isNotBlank()) {
            loadBitmapFromUri(context, Uri.parse(rawUri))
        } else {
            null
        }
    }

    val modeHeaderText = when (screenMode) {
        MiniScreenMode.HOME -> "UZMOBILE • S8"
        MiniScreenMode.MENU -> "MENYU"
        MiniScreenMode.APPS -> "ILOVALAR (" + filteredApps.size.toString() + ")"
        MiniScreenMode.BROWSER -> "KICHIK BRAUZER"
        MiniScreenMode.SETTINGS -> "SOZLAMALAR"
    }

    val launcherStatusText = if (isDefaultLauncher) {
        "Birlamchi launcher"
    } else {
        "Birlamchi emas"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090E))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "S8 MINI LAUNCHER",
                color = Color(0xFFEAB308),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isDefaultLauncher) {
                    Text(
                        text = "Birlamchi emas",
                        color = Color(0xFFFBBF24),
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0x26FBBF24))
                            .clickable { onRequestDefaultLauncher() }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                IconButton(
                    onClick = {
                        screenMode = if (screenMode == MiniScreenMode.SETTINGS) {
                            MiniScreenMode.HOME
                        } else {
                            MiniScreenMode.SETTINGS
                        }
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Sozlamalar",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.54f)
                .clip(RoundedCornerShape(14.dp))
                .border(2.dp, Color(0xFF27272A), RoundedCornerShape(14.dp))
                .background(Color(0xFF101216))
        ) {
            if (customWallpaper != null && screenMode == MiniScreenMode.HOME) {
                Image(
                    bitmap = customWallpaper,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x66060B19))
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF121620),
                                    Color(0xFF182030),
                                    Color(0xFF0E1117)
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = modeHeaderText,
                        color = Color(0xFFE2E8F0),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (screenMode != MiniScreenMode.HOME) {
                            Text(
                                text = "Asosiy",
                                color = Color(0xFFEAB308),
                                fontSize = 11.sp,
                                modifier = Modifier.clickable { screenMode = MiniScreenMode.HOME }
                            )
                        }
                        Text(
                            text = "Panel",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { onOpenControlCenter() }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 6.dp)
                ) {
                    when (screenMode) {
                        MiniScreenMode.HOME -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = timeText,
                                    color = Color.White,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Light,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = dateText,
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 12.sp
                                )
                                if (miniStatusMessage.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = miniStatusMessage,
                                        color = Color(0xFFEAB308),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        MiniScreenMode.MENU -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                itemsIndexed(menuItems) { idx, entry ->
                                    val active = idx == selectedMenuIndex
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) Color(0xFF232014) else Color(0xFF171A21),
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) Color(0xFFEAB308) else Color(0xFF272B36)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedMenuIndex = idx
                                                entry.onSelect()
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(RoundedCornerShape(7.dp))
                                                        .background(Color(0x26EAB308)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = entry.icon,
                                                        contentDescription = entry.title,
                                                        tint = Color(0xFFEAB308),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                                Column {
                                                    Text(
                                                        text = entry.title,
                                                        color = Color.White,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Text(
                                                        text = entry.subtitle,
                                                        color = Color(0xFF94A3B8),
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = Color(0xFF94A3B8),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        MiniScreenMode.APPS -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                OutlinedTextField(
                                    value = appSearch,
                                    onValueChange = {
                                        appSearch = it
                                        selectedAppIndex = 0
                                    },
                                    singleLine = true,
                                    placeholder = {
                                        Text(
                                            text = "Qidiruv...",
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = Color(0xFFEAB308),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    textStyle = TextStyle(
                                        color = Color.White,
                                        fontSize = 12.sp
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFFEAB308),
                                        unfocusedBorderColor = Color(0xFF2E3440),
                                        focusedContainerColor = Color(0xFF151820),
                                        unfocusedContainerColor = Color(0xFF151820)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(4),
                                    contentPadding = PaddingValues(2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(filteredApps) { appItem ->
                                        val isGame = isGamePackage(
                                            appItem.pkg,
                                            appItem.title,
                                            customGamePackages
                                        )
                                        val modeTag = if (isGame) "KATTA" else "KICHIK"
                                        val tagColor = if (isGame) Color(0xFF4ADE80) else Color(0xFFEAB308)
                                        val badgeChar = appItem.title.take(1).uppercase(Locale.getDefault())
                                        val appIcon = appItem.icon

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isGame) Color(0x2622C55E) else Color(0x16FFFFFF)
                                                )
                                                .clickable { launchTargetApp(appItem) }
                                                .padding(4.dp)
                                        ) {
                                            if (appIcon != null) {
                                                Image(
                                                    bitmap = appIcon,
                                                    contentDescription = appItem.title,
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(RoundedCornerShape(7.dp))
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(RoundedCornerShape(7.dp))
                                                        .background(Color(0xFF1E293B)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = badgeChar,
                                                        color = Color.White,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = appItem.title,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = modeTag,
                                                color = tagColor,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        MiniScreenMode.BROWSER -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = inputUrlText,
                                        onValueChange = { inputUrlText = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = Color.White,
                                            fontSize = 11.sp
                                        ),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFFEAB308),
                                            unfocusedBorderColor = Color(0xFF2E3440),
                                            focusedContainerColor = Color(0xFF151820),
                                            unfocusedContainerColor = Color(0xFF151820)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                    )
                                    Button(
                                        onClick = {
                                            val clean = normalizeUrl(inputUrlText)
                                            inputUrlText = clean
                                            browserUrl = clean
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFEAB308),
                                            contentColor = Color(0xFF090A0D)
                                        ),
                                        modifier = Modifier.height(40.dp)
                                    ) {
                                        Text(text = "GO", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                MiniWebViewBox(
                                    url = browserUrl,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            }
                        }

                        MiniScreenMode.SETTINGS -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF1E1A0E),
                                        border = BorderStroke(1.dp, Color(0xFF524312)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "S8 Mini Launcher",
                                                    color = Color.White,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = launcherStatusText,
                                                    color = if (isDefaultLauncher) Color(0xFF4ADE80) else Color(0xFFEAB308),
                                                    fontSize = 11.sp
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = Color(0xFF2A2412),
                                                border = BorderStroke(1.dp, Color(0xFFEAB308)),
                                                modifier = Modifier.clickable { onRequestDefaultLauncher() }
                                            ) {
                                                Text(
                                                    text = "O'zgartirish",
                                                    color = Color(0xFFEAB308),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                item {
                                    Text(
                                        text = "Sozlash",
                                        color = Color(0xFFEAB308),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        QuickSettingTile(
                                            icon = Icons.Rounded.Wallpaper,
                                            tileTitle = "Fon",
                                            onClick = onReopenSetupWizard,
                                            modifier = Modifier.weight(1f)
                                        )
                                        QuickSettingTile(
                                            icon = Icons.Rounded.Tune,
                                            tileTitle = "Panel",
                                            onClick = onOpenControlCenter,
                                            modifier = Modifier.weight(1f)
                                        )
                                        QuickSettingTile(
                                            icon = Icons.Rounded.Language,
                                            tileTitle = "Brauzer",
                                            onClick = { screenMode = MiniScreenMode.BROWSER },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                item {
                                    Text(
                                        text = "O'yin = Katta ekran | Oddiy dastur = Kichik ekran",
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                items(installedApps) { appItem ->
                                    val isGame = isGamePackage(
                                        appItem.pkg,
                                        appItem.title,
                                        customGamePackages
                                    )
                                    val modeText = if (isGame) "KATTA" else "KICHIK"
                                    val modeColor = if (isGame) Color(0xFF4ADE80) else Color(0xFFEAB308)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF161922),
                                        border = BorderStroke(1.dp, Color(0xFF252A38)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                val updated = customGamePackages.toMutableSet()
                                                if (isGame) {
                                                    updated.remove(appItem.pkg)
                                                } else {
                                                    updated.add(appItem.pkg)
                                                }
                                                prefs.setCustomGamePackages(updated)
                                                customGamePackages = updated
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = appItem.title,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = modeText,
                                                color = modeColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Go to",
                        color = Color(0xFFE2E8F0),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.clickable { screenMode = MiniScreenMode.APPS }
                    )
                    Text(
                        text = "Menu",
                        color = Color(0xFFEAB308),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.clickable {
                            selectedMenuIndex = 0
                            screenMode = MiniScreenMode.MENU
                        }
                    )
                    Text(
                        text = "Setting",
                        color = Color(0xFFE2E8F0),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.clickable { screenMode = MiniScreenMode.SETTINGS }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.46f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF11141C))
                .border(1.dp, Color(0xFF232836), RoundedCornerShape(16.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                KeypadActionButton(
                    icon = Icons.Rounded.Call,
                    tint = Color(0xFF22C55E),
                    keyLabel = "Ilovalar",
                    onClick = { screenMode = MiniScreenMode.APPS }
                )

                Box(
                    modifier = Modifier
                        .width(84.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1B202C))
                        .border(1.5.dp, Color(0xFFEAB308), RoundedCornerShape(12.dp))
                        .clickable {
                            when (screenMode) {
                                MiniScreenMode.HOME -> screenMode = MiniScreenMode.MENU
                                MiniScreenMode.MENU -> {
                                    menuItems.getOrNull(selectedMenuIndex)?.onSelect?.invoke()
                                }
                                MiniScreenMode.APPS -> {
                                    filteredApps.getOrNull(selectedAppIndex)?.let { launchTargetApp(it) }
                                }
                                MiniScreenMode.BROWSER -> {
                                    val clean = normalizeUrl(inputUrlText)
                                    inputUrlText = clean
                                    browserUrl = clean
                                }
                                MiniScreenMode.SETTINGS -> screenMode = MiniScreenMode.HOME
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OK",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                KeypadActionButton(
                    icon = Icons.Rounded.CallEnd,
                    tint = Color(0xFFEF4444),
                    keyLabel = "Orqaga",
                    onClick = {
                        screenMode = MiniScreenMode.HOME
                    }
                )
            }

            val rows = listOf(
                listOf("1" to "", "2" to "abc", "3" to "def"),
                listOf("4" to "ghi", "5" to "jkl", "6" to "mno"),
                listOf("7" to "pqrs", "8" to "tuv", "9" to "wxyz"),
                listOf("*" to "panel", "0" to "menyu", "#" to "sozlam")
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { pair ->
                        val num = pair.first
                        val sub = pair.second
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xFF181C26))
                                .clickable {
                                    when (num) {
                                        "1" -> {
                                            inputUrlText = "https://www.google.com"
                                            browserUrl = "https://www.google.com"
                                            screenMode = MiniScreenMode.BROWSER
                                        }
                                        "2" -> screenMode = MiniScreenMode.APPS
                                        "3" -> screenMode = MiniScreenMode.SETTINGS
                                        "0" -> {
                                            selectedMenuIndex = 0
                                            screenMode = MiniScreenMode.MENU
                                        }
                                        "#" -> screenMode = MiniScreenMode.SETTINGS
                                        "*" -> onOpenControlCenter()
                                        else -> {
                                            if (screenMode == MiniScreenMode.APPS && filteredApps.isNotEmpty()) {
                                                val idx = (num.toIntOrNull() ?: 1) - 1
                                                if (idx in filteredApps.indices) {
                                                    selectedAppIndex = idx
                                                    launchTargetApp(filteredApps[idx])
                                                }
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = num,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                if (sub.isNotEmpty()) {
                                    Text(
                                        text = sub,
                                        color = Color(0xFF94A3B8),
                                        fontSize = 8.sp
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
private fun QuickSettingTile(
    icon: ImageVector,
    tileTitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF171A22),
        border = BorderStroke(1.dp, Color(0xFF282E3D)),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0x26EAB308)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = tileTitle,
                    tint = Color(0xFFEAB308),
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tileTitle,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KeypadActionButton(
    icon: ImageVector,
    tint: Color,
    keyLabel: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF181C26))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = keyLabel,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = keyLabel,
            color = Color(0xFFE2E8F0),
            fontSize = 11.sp
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun MiniWebViewBox(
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

private fun normalizeUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return "https://www.google.com"
    return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        trimmed
    } else if (trimmed.contains(".") && !trimmed.contains(" ")) {
        "https://" + trimmed
    } else {
        "https://www.google.com/search?q=" + Uri.encode(trimmed)
    }
}

private fun isGamePackage(
    packageName: String,
    appTitle: String,
    customGames: Set<String>
): Boolean {
    if (customGames.contains(packageName)) return true
    val combined = (packageName + " " + appTitle).lowercase(Locale.getDefault())
    val keywords = listOf(
        "game", "snake", "roblox", "pubg", "freefire", "minecraft",
        "asphalt", "clash", "fifa", "efootball", "car", "racing", "shooter"
    )
    return keywords.any { combined.contains(it) }
}

private fun openAppFullScreen(context: Context, packageName: String) {
    try {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        }
    } catch (_: Exception) { }
}

private fun openAppInMiniWindow(context: Context, packageName: String): Boolean {
    return try {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val options = ActivityOptions.makeBasic()
            context.startActivity(launchIntent, options.toBundle())
            true
        } else {
            context.startActivity(launchIntent)
            true
        }
    } catch (_: Exception) {
        false
    }
}

private suspend fun loadInstalledApps(context: Context): List<MiniAppItem> {
    return withContext(Dispatchers.IO) {
        try {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN, null)
            intent.addCategory(Intent.CATEGORY_LAUNCHER)
            val resolveList = pm.queryIntentActivities(intent, 0)
            resolveList
                .mapNotNull { info ->
                    val packageName = info.activityInfo?.packageName
                    if (packageName == null || packageName == context.packageName) {
                        null
                    } else {
                        val label = info.loadLabel(pm).toString()
                        val bitmap = drawableToBitmap(info.loadIcon(pm))?.asImageBitmap()
                        MiniAppItem(title = label, pkg = packageName, icon = bitmap)
                    }
                }
                .distinctBy { it.pkg }
                .sortedBy { it.title.lowercase(Locale.getDefault()) }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

private fun drawableToBitmap(drawable: Drawable?): Bitmap? {
    if (drawable == null) return null
    if (drawable is BitmapDrawable) {
        val bmp = drawable.bitmap
        if (bmp != null) return bmp
    }
    val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
    val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
    return try {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        bmp
    } catch (_: Exception) {
        null
    }
}

private fun loadBitmapFromUri(context: Context, uri: Uri): ImageBitmap? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)?.asImageBitmap()
        }
    } catch (_: Exception) {
        null
    }
}

private fun formatCurrentTime(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}

private fun formatCurrentDate(): String {
    return SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())
}
