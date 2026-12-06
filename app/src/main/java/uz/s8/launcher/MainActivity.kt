package uz.s8.launcher

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

class MainActivity : ComponentActivity() {

    private lateinit var prefs: S8Prefs
    private var showSetupState = mutableStateOf(false)
    private var controlCenterOpenState = mutableStateOf(false)
    private var stateTick = mutableIntStateOf(0)

    private val roleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        stateTick.intValue++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = S8Prefs(this)
        showSetupState.value = !prefs.setupCompleted

        setContent {
            val context = LocalContext.current
            val lifecycleOwner = LocalLifecycleOwner.current
            val tick by stateTick

            var isDefaultLauncher by remember(tick) {
                mutableStateOf(checkIsDefaultLauncher(context))
            }
            var showSetup by showSetupState
            var controlCenterOpen by controlCenterOpenState

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        isDefaultLauncher = checkIsDefaultLauncher(context)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            S8RootScreen(
                prefs = prefs,
                isDefaultLauncher = isDefaultLauncher,
                showSetup = showSetup,
                controlCenterOpen = controlCenterOpen,
                onRequestDefaultLauncher = { requestDefaultLauncher() },
                onFinishSetup = { showSetupState.value = false },
                onReopenSetup = { showSetupState.value = true },
                onOpenControlCenter = {
                    if (prefs.controlCenterEnabled) {
                        controlCenterOpenState.value = true
                    }
                },
                onDismissControlCenter = { controlCenterOpenState.value = false },
                onOpenAccessibilitySettings = { openAccessibilitySettings() },
                onPrefsChanged = { stateTick.intValue++ }
            )
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (controlCenterOpenState.value) {
            controlCenterOpenState.value = false
            return
        }
        if (showSetupState.value) {
            return
        }
        @Suppress("DEPRECATION")
        super.onBackPressed()
    }

    private fun requestDefaultLauncher() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                    roleLauncher.launch(intent)
                    return
                }
            }
        } catch (_: Exception) { }

        try {
            val selector = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(selector)
        } catch (_: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
            } catch (_: Exception) { }
        }
    }

    private fun openAccessibilitySettings() {
        try {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        } catch (_: Exception) {
            try {
                startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:$packageName")
                    )
                )
            } catch (_: Exception) { }
        }
    }
}

@Composable
private fun S8RootScreen(
    prefs: S8Prefs,
    isDefaultLauncher: Boolean,
    showSetup: Boolean,
    controlCenterOpen: Boolean,
    onRequestDefaultLauncher: () -> Unit,
    onFinishSetup: () -> Unit,
    onReopenSetup: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onDismissControlCenter: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onPrefsChanged: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (showSetup) {
            SetupWizard(
                prefs = prefs,
                isDefaultLauncher = isDefaultLauncher,
                onRequestDefaultLauncher = onRequestDefaultLauncher,
                onFinish = onFinishSetup
            )
        } else {
            S8HomeScreen(
                prefs = prefs,
                isDefaultLauncher = isDefaultLauncher,
                onOpenControlCenter = onOpenControlCenter,
                onRequestDefaultLauncher = onRequestDefaultLauncher,
                onReopenSetupWizard = onReopenSetup
            )
        }

        S8ControlCenterOverlay(
            visible = controlCenterOpen && prefs.controlCenterEnabled,
            prefs = prefs,
            onDismiss = onDismissControlCenter,
            onOpenAccessibilitySettings = onOpenAccessibilitySettings,
            onPrefsChanged = onPrefsChanged
        )
    }
}

private fun checkIsDefaultLauncher(context: Context): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = context.packageManager.resolveActivity(
            intent,
            PackageManager.MATCH_DEFAULT_ONLY
        )
        val pkg = resolveInfo?.activityInfo?.packageName
        pkg == context.packageName
    } catch (_: Exception) {
        false
    }
}
