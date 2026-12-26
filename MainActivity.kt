package com.example.autoclicker

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val teal = 0xFF399F9D.toInt()
    private lateinit var interval: EditText
    private lateinit var press: EditText
    private lateinit var rounds: EditText
    private lateinit var minutes: EditText
    private lateinit var infinite: RadioButton
    private lateinit var byRounds: RadioButton
    private lateinit var byTime: RadioButton
    private lateinit var hideTargets: CheckBox
    private lateinit var sequential: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("settings", Context.MODE_PRIVATE)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 22, 22, 22); setBackgroundColor(0xFFF7F8F8.toInt()) }
        val title = TextView(this).apply { text = "Auto Clicker"; textSize = 26f; setTextColor(teal); setPadding(0, 12, 0, 22) }
        root.addView(title)
        root.addView(section("ตั้งค่าการคลิก"))
        interval = field(root, "ระยะห่างระหว่างการคลิก (มิลลิวินาที)", prefs.getLong("interval", 100).toString())
        press = field(root, "ระยะเวลากดค้าง (มิลลิวินาที)", prefs.getLong("press", 80).toString())
        root.addView(section("เงื่อนไขการหยุด"))
        val group = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        infinite = RadioButton(this).apply { text = "ทำงานไม่จำกัด"; isChecked = prefs.getString("stop", "infinite") == "infinite" }
        byTime = RadioButton(this).apply { text = "จำกัดเวลา (นาที)"; isChecked = prefs.getString("stop", "infinite") == "time" }
        byRounds = RadioButton(this).apply { text = "จำกัดจำนวนรอบ"; isChecked = prefs.getString("stop", "infinite") == "rounds" }
        group.addView(infinite); group.addView(byTime); group.addView(byRounds); root.addView(group)
        minutes = field(root, "เวลาที่ต้องการ", prefs.getInt("minutes", 5).toString())
        rounds = field(root, "จำนวนรอบ", prefs.getInt("rounds", 10).toString())
        root.addView(section("ตั้งค่าขั้นสูง"))
        hideTargets = CheckBox(this).apply { text = "ซ่อนจุดเป้าหมายขณะคลิกอัตโนมัติ"; isChecked = prefs.getBoolean("hide", false) }
        sequential = CheckBox(this).apply { text = "คลิกตามลำดับหมายเลข (ปิด = พร้อมกัน)"; isChecked = prefs.getBoolean("sequential", false) }
        root.addView(hideTargets); root.addView(sequential)
        val save = button("บันทึกและเปิดแถบปุ่มลอย") {
            val i = interval.num(100).coerceAtLeast(1); val p = press.num(80).coerceAtLeast(1)
            prefs.edit().putLong("interval", i).putLong("press", p).putInt("rounds", rounds.num(10)).putInt("minutes", minutes.num(5)).putBoolean("hide", hideTargets.isChecked).putBoolean("sequential", sequential.isChecked).putString("stop", when { byTime.isChecked -> "time"; byRounds.isChecked -> "rounds"; else -> "infinite" }).apply()
            if (!Settings.canDrawOverlays(this)) { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))); Toast.makeText(this, "อนุญาตให้แสดงทับแอปอื่น แล้วกลับมากดปุ่มนี้อีกครั้ง", Toast.LENGTH_LONG).show() }
            else { if (ClickAccessibilityService.instance == null) Toast.makeText(this, "กรุณาเปิด Accessibility ให้บริการทำงานก่อน แล้วกลับมากดอีกครั้ง", Toast.LENGTH_LONG).show() else { ClickAccessibilityService.instance?.showBarFromOutside(); Toast.makeText(this, "เปิดแถบลอยแล้ว", Toast.LENGTH_SHORT).show() } }
        }
        root.addView(save)
        val access = button("เปิดสิทธิ์ Accessibility") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        root.addView(access)
        val note = TextView(this).apply { text = "วิธีใช้: เปิดสิทธิ์ Accessibility และสิทธิ์แสดงทับแอปอื่น → เปิดแถบลอย → กด + เพื่อเพิ่มจุด แล้วลากจุดไปยังตำแหน่งที่ต้องการ → กด ALL เพื่อเริ่มทุกจุดพร้อมกัน"; textSize = 14f; setTextColor(0xFF555555.toInt()); setPadding(4, 20, 4, 10) }
        root.addView(note)
        val scroll = ScrollView(this); scroll.addView(root); setContentView(scroll)
    }

    private fun EditText.num(default: Int) = text.toString().toIntOrNull() ?: default
    private fun section(s: String) = TextView(this).apply { text = s; textSize = 19f; setTextColor(0xFF222222.toInt()); setPadding(0, 18, 0, 8) }
    private fun field(root: LinearLayout, label: String, value: String): EditText {
        root.addView(TextView(this).apply { text = label; textSize = 15f; setTextColor(0xFF555555.toInt()) })
        val e = EditText(this).apply { setText(value); inputType = 2; textSize = 18f }
        root.addView(e); return e
    }
    private fun button(label: String, action: () -> Unit) = Button(this).apply { text = label; setTextColor(-1); setBackgroundColor(teal); setOnClickListener { action() }; val p = layoutParams; setPadding(8, 14, 8, 14) }
}
