package com.example.reel_counter

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.*

class ReelAccessibilityService : AccessibilityService() {

    // The reel node id that was last *counted* successfully
    private var lastCountedReelId: String? = null

    // The reel node id that is currently pending confirmation (user must stay 3s)
    private var pendingReelId: String? = null

    // Time when last reel was counted (ms)
    private var lastCountTime = 0L

    // Minimum time between counts to avoid duplicates (ms)
    private val cooldown = 500L // 500ms cooldown

    // Handler + runnable for the 3-second confirmation delay
    private val handler = Handler(Looper.getMainLooper())
    private var confirmRunnable: Runnable? = null

    // Threshold for considering reel "watched" (ms)
    private val WATCH_THRESHOLD_MS = 3000L // 3 seconds

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        // Only track Instagram package events
        val packageName = event.packageName?.toString() ?: return
        if (packageName != "com.instagram.android") return

        // Only care about scroll or window changes (these events indicate UI changed)
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED ||
            event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) {
            val rootNode = rootInActiveWindow ?: return
            val reelNode = findCurrentReel(rootNode) ?: run {
                // If we can't find a visible reel, cancel any pending confirmation
                cancelPendingConfirmation()
                return
            }

            val reelId = getNodeUniqueId(reelNode) ?: run {
                cancelPendingConfirmation()
                return
            }

            // If this reel is already counted recently, ignore
            val now = System.currentTimeMillis()
            if (reelId == lastCountedReelId && now - lastCountTime <= cooldown) {
                // still within cooldown of counted reel — ignore
                return
            }

            // If a different reel is pending, cancel its confirmation and start a new one
            if (reelId != pendingReelId) {
                cancelPendingConfirmation()
                pendingReelId = reelId
                startConfirmationTimer(reelId)
            }
            // else: same reel is already pending, do nothing (waiting for timer)
        }
    }

    private fun startConfirmationTimer(reelId: String) {
        // Prepare runnable to run after WATCH_THRESHOLD_MS
        confirmRunnable = Runnable {
            // Verify that the reel is still visible and its ID matches pendingReelId
            val root = rootInActiveWindow
            if (root != null) {
                val visibleNode = findCurrentReel(root)
                val currentVisibleId = visibleNode?.let { getNodeUniqueId(it) }
                if (currentVisibleId != null && currentVisibleId == reelId) {
                    // Still on the same reel -> count it (respect cooldown & dedup)
                    val now = System.currentTimeMillis()
                    if (reelId != lastCountedReelId || now - lastCountTime > cooldown) {
                        // Update last counted info and increment counts
                        lastCountedReelId = reelId
                        lastCountTime = now
                        incrementReelCount()
                    }
                }
            }
            // Clear pending and runnable references
            pendingReelId = null
            confirmRunnable = null
        }

        // Post delayed confirmation
        handler.postDelayed(confirmRunnable!!, WATCH_THRESHOLD_MS)
    }

    private fun cancelPendingConfirmation() {
        confirmRunnable?.let { handler.removeCallbacks(it) }
        confirmRunnable = null
        pendingReelId = null
    }

    // Recursive function to find the current visible reel node
    // Heuristic: node with non-empty contentDescription occupying >70% of screen height
    private fun findCurrentReel(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        // Check this node first
        if (!node.contentDescription.isNullOrEmpty()) {
            val bounds = android.graphics.Rect().also { node.getBoundsInScreen(it) }
            val screenHeight = resources.displayMetrics.heightPixels

            val visibleHeight = bounds.bottom - bounds.top
            if (visibleHeight >= screenHeight * 0.7) {
                return node
            }
        }

        // Recurse children
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val result = findCurrentReel(child)
            if (result != null) return result
        }
        return null
    }

    // Generate a unique ID for deduplication from contentDescription + rounded bounds
    private fun getNodeUniqueId(node: AccessibilityNodeInfo): String? {
        val desc = node.contentDescription?.toString() ?: return null
        val bounds = android.graphics.Rect().also { node.getBoundsInScreen(it) }

        // Round bounds to nearest 10 pixels to avoid tiny accidental shifts
        val top = (bounds.top / 10) * 10
        val bottom = (bounds.bottom / 10) * 10

        return "$desc-$top-$bottom"
    }

    // Increment counters: daily, monthly, all-time, hourly
    private fun incrementReelCount() {
        val prefs = getSharedPreferences("reel_counter_prefs", Context.MODE_PRIVATE)

        // Keys
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val monthKey = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
        val allTimeKey = "all_time_reels"

        // Update daily
        val todayCount = prefs.getInt(todayKey, 0) + 1
        prefs.edit().putInt(todayKey, todayCount).apply()

        // Update month
        val monthCount = prefs.getInt(monthKey, 0) + 1
        prefs.edit().putInt(monthKey, monthCount).apply()

        // Update all-time
        val allTimeCount = prefs.getInt(allTimeKey, 0) + 1
        prefs.edit().putInt(allTimeKey, allTimeCount).apply()

        // Update hourly stats
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val hourlyPrefs = getSharedPreferences("hourly_reel_stats", Context.MODE_PRIVATE)
        val curHourCount = hourlyPrefs.getInt(hour.toString(), 0) + 1
        hourlyPrefs.edit().putInt(hour.toString(), curHourCount).apply()

    }

    override fun onInterrupt() {
        // Clean up any pending runnables
        cancelPendingConfirmation()
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelPendingConfirmation()
    }
}
