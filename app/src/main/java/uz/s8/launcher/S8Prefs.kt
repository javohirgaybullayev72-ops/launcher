package uz.s8.launcher

import android.content.Context
import android.content.SharedPreferences

class S8Prefs(context: Context) {

    private val sharedPrefs: SharedPreferences =
        context.getSharedPreferences("s8_launcher_prefs", Context.MODE_PRIVATE)

    var language: String
        get() = sharedPrefs.getString("language", "uz") ?: "uz"
        set(value) {
            sharedPrefs.edit().putString("language", value).apply()
        }

    var customWallpaperUri: String?
        get() = sharedPrefs.getString("custom_wallpaper_uri", null)
        set(value) {
            sharedPrefs.edit().putString("custom_wallpaper_uri", value).apply()
        }

    var keypadTone: Boolean
        get() = sharedPrefs.getBoolean("keypad_tone", true)
        set(value) {
            sharedPrefs.edit().putBoolean("keypad_tone", value).apply()
        }

    var keypadVibration: Boolean
        get() = sharedPrefs.getBoolean("keypad_vibration", true)
        set(value) {
            sharedPrefs.edit().putBoolean("keypad_vibration", value).apply()
        }

    fun getCustomGamePackages(): Set<String> {
        return sharedPrefs.getStringSet("custom_game_packages", emptySet())?.toSet() ?: emptySet()
    }

    fun setCustomGamePackages(packages: Set<String>) {
        sharedPrefs.edit().putStringSet("custom_game_packages", packages.toSet()).apply()
    }
}
