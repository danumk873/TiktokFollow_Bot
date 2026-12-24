package com.autoengage

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class EngageService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var whitelist: Set<String> = emptySet()
    private var baseDelay: Long = 4000L
    private var lastActionAt = 0L
    private var lastUsername = ""

    override fun onServiceConnected() {
        super.onServiceConnected()
        reloadConfig()
    }

    private fun reloadConfig() {
        val prefs = getSharedPreferences("autoengage", Context.MODE_PRIVATE)
        whitelist = prefs.getString("whitelist", "")
            ?.split(",")
            ?.map { it.trim().lowercase() }
            ?.filter { it.isNotEmpty() }
            ?.toSet() ?: emptySet()
        baseDelay = prefs.getInt("delay", 4000).toLong()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.packageName != "com.zhiliaoapp.musically" &&
            event.packageName != "com.ss.android.ugc.trill") return

        val root = rootInActiveWindow ?: return
        val username = extractUsername(root)

        if (username.isNotEmpty() && username != lastUsername) {
            lastUsername = username
            reloadConfig()
        }

        if (whitelist.isEmpty() || username !in whitelist) return

        val now = System.currentTimeMillis()
        if (now - lastActionAt < baseDelay) return

        // Exact match only — jangan klik tab "Mengikuti"
        if (tapExactText(root, "Follow") || tapExactText(root, "Ikuti")) {
            lastActionAt = now
            return
        }

        if (tapLike(root)) {
            lastActionAt = now
        }
    }

    private fun extractUsername(root: AccessibilityNodeInfo): String {
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.add(root)
        while (stack.isNotEmpty()) {
            val node = stack.removeFirst()
            val txt = node.text?.toString()?.trim() ?: ""
            if (txt.startsWith("@") && txt.length > 1) {
                return txt.substring(1).lowercase()
            }
            // Fallback: header profil tanpa @
            val viewId = node.viewIdResourceName ?: ""
            if (viewId.endsWith(":id/user_name") || viewId.endsWith(":id/title")) {
                val clean = txt.trim().removePrefix("@").lowercase()
                if (clean.isNotEmpty()) return clean
            }
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { stack.add(it) }
            }
        }
        return ""
    }

    private fun tapExactText(root: AccessibilityNodeInfo, label: String): Boolean {
        val nodes = root.findAccessibilityNodeInfosByText(label)
        for (n in nodes) {
            val text = n.text?.toString()?.trim() ?: continue
            // Exact match: "Follow" / "Ikuti" saja, bukan "Mengikuti 0"
            if (!text.equals(label, ignoreCase = true)) continue
            val clickable = findClickable(n) ?: continue
            if (clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
        }
        return false
    }

    private fun tapLike(root: AccessibilityNodeInfo): Boolean {
        val likeIds = listOf(
            "com.zhiliaoapp.musically:id/like_btn",
            "com.ss.android.ugc.trill:id/like_btn"
        )
        for (id in likeIds) {
            val nodes = root.findAccessibilityNodeInfosByViewId(id) ?: continue
            for (n in nodes) {
                if (n.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
            }
        }
        return false
    }

    private fun findClickable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var cur: AccessibilityNodeInfo? = node
        var depth = 0
        while (cur != null && depth < 6) {
            if (cur.isClickable) return cur
            cur = cur.parent
            depth++
        }
        return null
    }

    override fun onInterrupt() {
        handler.removeCallbacksAndMessages(null)
    }
}
