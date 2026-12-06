package uz.s8.launcher

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class S8Lang(val code: String, val label: String) {
    UZ("uz", "O'zbekcha"),
    RU("ru", "Русский"),
    EN("en", "English")
}

data class S8WallpaperItem(
    val id: String,
    val title: String,
    val startColor: Long,
    val midColor: Long,
    val endColor: Long,
    val glowColor: Long
)

object S8Wallpapers {
    val items: List<S8WallpaperItem> = listOf(
        S8WallpaperItem(
            id = "midnight_black",
            title = "Midnight Black",
            startColor = 0xFF070B14,
            midColor = 0xFF101D38,
            endColor = 0xFF05070C,
            glowColor = 0xFF2563EB
        ),
        S8WallpaperItem(
            id = "orchid_gray",
            title = "Orchid Gray",
            startColor = 0xFF1B1829,
            midColor = 0xFF3E355C,
            endColor = 0xFF14111F,
            glowColor = 0xFFC084FC
        ),
        S8WallpaperItem(
            id = "coral_blue",
            title = "Coral Blue",
            startColor = 0xFF071A2F,
            midColor = 0xFF0E4D8A,
            endColor = 0xFF051120,
            glowColor = 0xFF38BDF8
        ),
        S8WallpaperItem(
            id = "arctic_silver",
            title = "Arctic Silver",
            startColor = 0xFF141B24,
            midColor = 0xFF334358,
            endColor = 0xFF0E131A,
            glowColor = 0xFF94A3B8
        ),
        S8WallpaperItem(
            id = "maple_gold",
            title = "Maple Gold",
            startColor = 0xFF1F140A,
            midColor = 0xFF5C3816,
            endColor = 0xFF140D06,
            glowColor = 0xFFF59E0B
        ),
        S8WallpaperItem(
            id = "burgundy_red",
            title = "Burgundy Red",
            startColor = 0xFF210912,
            midColor = 0xFF61152E,
            endColor = 0xFF14050A,
            glowColor = 0xFFFB7185
        )
    )

    fun byId(id: String?): S8WallpaperItem =
        items.firstOrNull { it.id == id } ?: items[2]
}

class S8Prefs(context: Context) {
    private val prefs = context.getSharedPreferences("s8_launcher_prefs", Context.MODE_PRIVATE)

    var setupCompleted: Boolean
        get() = prefs.getBoolean("setup_completed", false)
        set(value) = prefs.edit().putBoolean("setup_completed", value).apply()

    var language: S8Lang
        get() {
            val raw = prefs.getString("language", S8Lang.UZ.code) ?: S8Lang.UZ.code
            return S8Lang.entries.firstOrNull { it.code == raw } ?: S8Lang.UZ
        }
        set(value) = prefs.edit().putString("language", value.code).apply()

    var wallpaperId: String
        get() = prefs.getString("wallpaper_id", S8Wallpapers.byId(null).id) ?: "coral_blue"
        set(value) = prefs.edit().putString("wallpaper_id", value).apply()

    var customWallpaperUri: String?
        get() = prefs.getString("custom_wallpaper_uri", null)
        set(value) {
            if (value == null) prefs.edit().remove("custom_wallpaper_uri").apply()
            else prefs.edit().putString("custom_wallpaper_uri", value).apply()
        }

    var controlCenterEnabled: Boolean
        get() = prefs.getBoolean("control_center_enabled", true)
        set(value) = prefs.edit().putBoolean("control_center_enabled", value).apply()

    var isDefaultControlCenter: Boolean
        get() = prefs.getBoolean("default_control_center", true)
        set(value) = prefs.edit().putBoolean("default_control_center", value).apply()
}

suspend fun applyS8WallpaperToSystem(
    context: Context,
    item: S8WallpaperItem,
    width: Int = 1080,
    height: Int = 2220
): Boolean = withContext(Dispatchers.IO) {
    try {
        val w = width.coerceAtLeast(360)
        val h = height.coerceAtLeast(640)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(
                    item.startColor.toInt(),
                    item.midColor.toInt(),
                    item.endColor.toInt()
                ),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            val g = item.glowColor.toInt()
            val translucent = Color.argb(135, Color.red(g), Color.green(g), Color.blue(g))
            shader = RadialGradient(
                w * 0.68f, h * 0.28f, w * 0.78f,
                intArrayOf(translucent, Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(w * 0.68f, h * 0.28f, w * 0.78f, glowPaint)

        val wm = WallpaperManager.getInstance(context)
        wm.setBitmap(bmp)
        bmp.recycle()
        true
    } catch (_: Exception) {
        false
    }
}
