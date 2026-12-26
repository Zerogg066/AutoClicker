package com.example.autoclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.*
import android.widget.TextView
import android.widget.Toast
import kotlin.math.max

class ClickAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val points = mutableListOf<Point>()
    private val windows = mutableListOf<View>()
    private var bar: View? = null
    private var running = false
    private var round = 0
    private var startedAt = 0L
    private var sequenceIndex = 0
    private var compact = false
    private data class Point(var x: Int, var y: Int, val view: TextView)

    companion object { var instance: ClickAccessibilityService? = null }

    override fun onServiceConnected() { super.onServiceConnected(); instance = this }
    fun showBarFromOutside() = showBar()
    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) {}
    override fun onInterrupt() { stopClicks() }


    override fun onStartCommand(intent: android.content.Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "SHOW") showBar()
        return android.app.Service.START_STICKY
    }

    private fun params(type: Int = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START }

    private fun showBar() {
        if (bar != null) return
        val row = android.widget.LinearLayout(this).apply { orientation = android.widget.LinearLayout.HORIZONTAL; setPadding(7, 5, 7, 5); setBackgroundColor(0xDD444444.toInt()) }
        fun add(label: String, color: Int, click: () -> Unit) {
            val b = TextView(this).apply { text = label; textSize = 22f; setTextColor(color); gravity = Gravity.CENTER; setPadding(9, 5, 9, 5); setOnClickListener { click() } }
            row.addView(b)
        }
        add("▶", 0xFF19B9E8.toInt()) { if (running) stopClicks() else startClicks() }
        add("＋", 0xFF00D084.toInt()) { addPoint() }
        add("▣", 0xFFE91E63.toInt()) { removeLastPoint() }
        add("ALL", -1) { if (running) stopClicks() else startClicks() }
        add("⚙", 0xFFFFD000.toInt()) { Toast.makeText(this, "ตั้งค่าได้จากหน้าแอป Auto Clicker", Toast.LENGTH_SHORT).show() }
        add("×", -1) { stopClicks(); removeAll() }
        val lp = params().apply { x = 12; y = 160 }
        windowManager.addView(row, lp); bar = row; windows.add(row)
        row.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0f; var sy = 0f; var ox = 0; var oy = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                if (e.action == MotionEvent.ACTION_DOWN) { sx = e.rawX; sy = e.rawY; ox = lp.x; oy = lp.y; return false }
                if (e.action == MotionEvent.ACTION_MOVE) { lp.x = ox + (e.rawX - sx).toInt(); lp.y = oy + (e.rawY - sy).toInt(); windowManager.updateViewLayout(row, lp); return true }
                return false
            }
        })
    }

    private fun addPoint() {
        val marker = TextView(this).apply { text = "${points.size + 1}"; textSize = 18f; gravity = Gravity.CENTER; setTextColor(-1); setBackgroundColor(0xCC1769D2.toInt()); setPadding(13, 8, 13, 8) }
        val lp = params().apply { x = 180 + points.size * 35; y = 500 + points.size * 35 }
        windowManager.addView(marker, lp); windows.add(marker)
        val p = Point(lp.x, lp.y, marker); points.add(p)
        marker.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0f; var sy = 0f; var ox = 0; var oy = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { sx = e.rawX; sy = e.rawY; ox = lp.x; oy = lp.y; return true }
                    MotionEvent.ACTION_MOVE -> { lp.x = ox + (e.rawX - sx).toInt(); lp.y = oy + (e.rawY - sy).toInt(); p.x = lp.x + marker.width / 2; p.y = lp.y + marker.height / 2; windowManager.updateViewLayout(marker, lp); return true }
                    MotionEvent.ACTION_UP -> return true
                }; return true
            }
        })
        Toast.makeText(this, "เพิ่มจุด ${points.size} แล้ว ลากไปวางตำแหน่งที่ต้องการ", Toast.LENGTH_SHORT).show()
    }

    private fun removeLastPoint() {
        if (points.isEmpty()) return
        val p = points.removeAt(points.lastIndex); try { windowManager.removeView(p.view) } catch (_: Exception) {}
        windows.remove(p.view); points.forEachIndexed { i, point -> point.view.text = "${i + 1}" }
    }

    private fun startClicks() {
        if (running) return
        if (points.isEmpty()) { Toast.makeText(this, "กด + เพื่อเพิ่มจุดก่อน", Toast.LENGTH_SHORT).show(); return }
        if (instance == null) { Toast.makeText(this, "กรุณาเปิด Accessibility ก่อน", Toast.LENGTH_LONG).show(); return }
        running = true; round = 0; sequenceIndex = 0; startedAt = System.currentTimeMillis(); clickCycle()
    }

    private fun clickCycle() {
        if (!running) return
        val prefs = getSharedPreferences("settings", Context.MODE_PRIVATE)
        val stopMode = prefs.getString("stop", "infinite")
        if (stopMode == "rounds" && round >= max(1, prefs.getInt("rounds", 10))) { stopClicks(); return }
        if (stopMode == "time" && System.currentTimeMillis() - startedAt >= max(1, prefs.getInt("minutes", 5)) * 60_000L) { stopClicks(); return }
        val duration = max(1L, prefs.getLong("press", 80))
        val hide = prefs.getBoolean("hide", false)
        if (hide) points.forEach { it.view.visibility = View.INVISIBLE }
        if (prefs.getBoolean("sequential", false)) {
            val p = points[sequenceIndex % points.size]
            dispatch(listOf(p), duration) { if (hide) points.forEach { it.view.visibility = View.VISIBLE }; sequenceIndex++; if (sequenceIndex % points.size == 0) round++; scheduleNext() }
        } else {
            dispatch(points.toList(), duration) { if (hide) points.forEach { it.view.visibility = View.VISIBLE }; round++; scheduleNext() }
        }
    }

    private fun dispatch(targets: List<Point>, duration: Long, done: () -> Unit) {
        val builder = GestureDescription.Builder()
        targets.forEach { point ->
            val path = Path().apply { moveTo(point.x.toFloat(), point.y.toFloat()) }
            builder.addStroke(GestureDescription.StrokeDescription(path, 0, duration))
        }
        val gesture = builder.build()
        val accepted = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) { done() }
            override fun onCancelled(gestureDescription: GestureDescription?) { if (running) done() }
        }, null)
        if (!accepted) handler.postDelayed({ if (running) done() }, duration)
    }

    private fun scheduleNext() {
        if (!running) return
        val interval = max(1L, getSharedPreferences("settings", Context.MODE_PRIVATE).getLong("interval", 100))
        handler.postDelayed({ clickCycle() }, interval)
    }

    private fun stopClicks() { running = false; handler.removeCallbacksAndMessages(null); points.forEach { it.view.visibility = View.VISIBLE } }
    private fun removeAll() { windows.toList().forEach { try { windowManager.removeView(it) } catch (_: Exception) {} }; windows.clear(); points.clear(); bar = null }
    override fun onUnbind(intent: android.content.Intent?): Boolean { instance = null; stopClicks(); removeAll(); return super.onUnbind(intent) }
    override fun onDestroy() { instance = null; stopClicks(); removeAll(); super.onDestroy() }
}
