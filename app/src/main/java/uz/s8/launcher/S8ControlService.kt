package uz.s8.launcher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class S8ControlService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Control Center uchun Maxsus imkoniyatlar xizmati faol holatda ishlaydi
    }

    override fun onInterrupt() {
        // Xizmat vaqtincha to'xtatilganda
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }
}
