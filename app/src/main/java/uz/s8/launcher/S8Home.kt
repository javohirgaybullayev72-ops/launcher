package uz.s8.launcher

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class S8AppInfo(
    val label: String,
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
    val scope = rememberCoroutineScope()

    var apps by remember { mutableStateOf<List<S8AppInfo>>(emptyList()) }
    var drawerOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var homePage by remember { mutableIntStateOf(0) }
    var selectedWall by remember { mutableStateOf(S8Wallpapers.byId(prefs.wallpaperId)) }
    var lang by remember { mutableStateOf(prefs.language) }
    var searchQuery by remember { mutableStateOf("") }
    var verticalDrag by remember { mutableFloatStateOf(0f) }
    var horizontalDrag by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { loadInstalledApps(context) }
        selectedWall = S8Wallpapers.byId(prefs.wallpaperId)
        lang = prefs.language
    }

    val timeStr = remember {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }
    val dateStr = remember {
        SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())
    }

    val homeApps = remember(apps, homePage) {
        val start = homePage * 12
        if (apps.isEmpty()) emptyList()
        else apps.drop(start).take(12)
    }

    val filteredApps = remember(apps, searchQuery) {
        if (searchQuery.isBlank()) apps
        else apps.filter { it.label.contains(searchQuery, ignoreCase = true) }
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
            .pointerInput(drawerOpen, settingsOpen) {
                if (!drawerOpen && !settingsOpen) {
                    detectHorizontalDragGestures(
                        onDragStart = { horizontalDrag = 0f },
                        onHorizontalDrag = { _, dragAmount -> horizontalDrag += dragAmount },
                        onDragEnd = {
                            if (horizontalDrag < -90f) {
                                drawerOpen = true
                            } else if (horizontalDrag > 90f && homePage > 0) {
                                homePage--
                            }
                        }
                    )
                }
            }
            .pointerInput(drawerOpen, settingsOpen) {
                if (!drawerOpen && !settingsOpen) {
                    detectDragGestures(
                        onDragStart = { verticalDrag = 0f },
                        onDragEnd = {
                            if (verticalDrag < -85f) {
                                drawerOpen = true
                            } else if (verticalDrag > 85f) {
                                onOpenControlCenter()
                            }
                            verticalDrag = 0f
                        },
                        onDragCancel = { verticalDrag = 0f },
                        onDrag = { _, dragAmount -> verticalDrag += dragAmount.y }
                    )
                }
            }
    ) {
        // Tepadan pastga tortish yoki Control Center ochish uchun yuqori trigger chiziq
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp)
                .width(44.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.35f))
                .clickable { onOpenControlCenter() }
        )

        // Chekkadagi sozlamalar tugmasi (S8 edge settings)
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clip(RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp)
                )
                .clickable { settingsOpen = true }
                .padding(horizontal = 10.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Sozlamalar",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 42.dp, start = 16.dp, end = 16.dp, bottom = 14.dp)
        ) {
            // S8 soat va sana vidjeti
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = timeStr,
                    color = Color.White,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Thin
                )
                Text(
                    text = dateStr,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Home sahifa ikonkalari
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(homeApps, key = { it.packageName }) { app ->
                    S8AppTile(
                        app = app,
                        onClick = { launchApp(context, app.packageName) }
                    )
                }
            }

            // Tepaga surish ko'rsatkichi / App Drawer tugmasi
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { drawerOpen = true }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Ilovalar",
                    tint = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = when (lang) {
                        S8Lang.UZ -> "Ilovalar"
                        S8Lang.RU -> "Приложения"
                        S8Lang.EN -> "Apps"
                    },
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // S8 pastki Dock paneli
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                apps.take(4).forEach { dockApp ->
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable { launchApp(context, dockApp.packageName) },
                        contentAlignment = Alignment.Center
                    ) {
                        dockApp.icon?.let { bmp ->
                            Image(
                                bitmap = bmp,
                                contentDescription = dockApp.label,
                                modifier = Modifier.size(34.dp)
                            )
                        } ?: Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = dockApp.label,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // S8 App Drawer (tepaga yoki yonga surganda ochiladi)
        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0E17).copy(alpha = 0.96f))
                    .padding(top = 34.dp, start = 14.dp, end = 14.dp, bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when (lang) {
                            S8Lang.UZ -> "Barcha ilovalar"
                            S8Lang.RU -> "Все приложения"
                            S8Lang.EN -> "All apps"
                        },
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(onClick = { drawerOpen = false }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Yopish",
                            tint = Color.White
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f)
                        )
                    },
                    placeholder = {
                        Text(
                            text = when (lang) {
                                S8Lang.UZ -> "Ilova qidirish..."
                                S8Lang.RU -> "Поиск приложений..."
                                S8Lang.EN -> "Search apps..."
                            },
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        S8AppTile(
                            app = app,
                            onClick = {
                                drawerOpen = false
                                launchApp(context, app.packageName)
                            }
                        )
                    }
                }
            }
        }

        // Chekkadagi / sozlamalar oynasi (birlamchi qilish / chiqarish, fon, til, Xush kelibsiz)
        if (settingsOpen) {
            Surface(
                color = Color(0xFF111827).copy(alpha = 0.98f),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "S8 Launcher Sozlamalari",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(onClick = { settingsOpen = false }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isDefaultLauncher) "Holat: Birlamchi Launcher sifatida belgilangan"
                        else "Holat: Birlamchi Launcher emas",
                        color = if (isDefaultLauncher) Color(0xFF4ADE80) else Color(0xFFFBBF24),
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Birlamchi qilish yoki birlamchidan chiqarish (tizim Home sozlamalari)
                    Button(
                        onClick = {
                            if (isDefaultLauncher) {
                                openDefaultHomeSettings(context)
                            } else {
                                onRequestDefaultLauncher()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDefaultLauncher) Color(0xFFDC2626) else Color(0xFF2563EB),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Rounded.Home, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isDefaultLauncher) "Birlamchidan chiqarish"
                            else "Birlamchi qilib belgilash"
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // S8 Infinity fonini almashtirish va tizimga qo'yish
                    OutlinedButton(
                        onClick = {
                            val idx = S8Wallpapers.items.indexOfFirst { it.id == selectedWall.id }
                            val next = S8Wallpapers.items[(idx + 1) % S8Wallpapers.items.size]
                            selectedWall = next
                            prefs.wallpaperId = next.id
                            prefs.customWallpaperUri = null
                            scope.launch {
                                applyS8WallpaperToSystem(context, next)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wallpaper,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "S8 Fon: ${selectedWall.title}",
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Tilni almashtirish
                    OutlinedButton(
                        onClick = {
                            val list = S8Lang.entries
                            val nextLang = list[(list.indexOf(lang) + 1) % list.size]
                            lang = nextLang
                            prefs.language = nextLang
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Til: ${lang.label}",
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Control Center panelini ochish
                    OutlinedButton(
                        onClick = {
                            settingsOpen = false
                            onOpenControlCenter()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Control Center panelini ochish",
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // "Xush kelibsiz" sozlash oynasini qayta ko'rsatish
                    OutlinedButton(
                        onClick = {
                            settingsOpen = false
                            prefs.setupCompleted = false
                            onReopenSetupWizard()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "«Xush kelibsiz» sozlamasini ochish",
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun S8AppTile(
    app: S8AppInfo,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp)
    ) {
        // S8 uslubidagi yumaloq-kvadrat (squircle) icon ramkasi
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            app.icon?.let { bmp ->
                Image(
                    bitmap = bmp,
                    contentDescription = app.label,
                    modifier = Modifier.size(38.dp)
                )
            } ?: Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = app.label,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            color = Color.White,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun loadInstalledApps(context: android.content.Context): List<S8AppInfo> {
    return try {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveList = pm.queryIntentActivities(mainIntent, 0)
        resolveList
            .mapNotNull { ri ->
                val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val title = ri.loadLabel(pm)?.toString() ?: pkg
                val bmp = try {
                    drawableToBitmap(ri.loadIcon(pm))?.asImageBitmap()
                } catch (_: Exception) {
                    null
                }
                S8AppInfo(title, pkg, bmp)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun drawableToBitmap(drawable: Drawable?): Bitmap? {
    if (drawable == null) return null
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        return drawable.bitmap
    }
    val w = drawable.intrinsicWidth.takeIf { it > 0 } ?: 96
    val h = drawable.intrinsicHeight.takeIf { it > 0 } ?: 96
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bmp
}

private fun launchApp(context: android.content.Context, packageName: String) {
    try {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    } catch (_: Exception) { }
}

private fun openDefaultHomeSettings(context: android.content.Context) {
    try {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            val appIntent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(appIntent)
        } catch (_: Exception) { }
    }
}
