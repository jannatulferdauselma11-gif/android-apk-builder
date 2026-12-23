package com.example.sampleapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("auto", Context.MODE_PRIVATE)

        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(40, 40, 40, 40)

        val title = TextView(this)
        title.text = "সেলার অটো-রিপ্লাই"
        title.textSize = 24f
        box.addView(title)

        val switch = Switch(this)
        switch.text = "অটো-রিপ্লাই চালু"
        switch.isChecked = prefs.getBoolean("on", false)
        switch.setOnCheckedChangeListener { _, on ->
            prefs.edit().putBoolean("on", on).apply()
        }
        box.addView(switch)

        val label = TextView(this)
        label.text = "কাস্টমারকে যে উত্তর যাবে:"
        box.addView(label)

        val replyBox = EditText(this)
        replyBox.setText(prefs.getString("reply", ""))
        replyBox.minLines = 4
        box.addView(replyBox)

        val waitLabel = TextView(this)
        waitLabel.text = "একই কাস্টমারকে আবার উত্তর দেওয়ার আগে অপেক্ষা (মিনিট):"
        box.addView(waitLabel)

        val waitBox = EditText(this)
        waitBox.setText(prefs.getInt("wait", 10).toString())
        box.addView(waitBox)

        val save = Button(this)
        save.text = "সেভ করুন"
        save.setOnClickListener {
            val w = waitBox.text.toString().toIntOrNull() ?: 10
            prefs.edit()
                .putString("reply", replyBox.text.toString())
                .putInt("wait", w)
                .apply()
            Toast.makeText(this, "সেভ হয়েছে", Toast.LENGTH_SHORT).show()
        }
        box.addView(save)

        val perm = Button(this)
        perm.text = "নোটিফিকেশন অনুমতি দিন"
        perm.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        box.addView(perm)

        val logTitle = TextView(this)
        logTitle.text = "কাকে কী উত্তর গেছে:"
        box.addView(logTitle)

        val log = TextView(this)
        log.text = prefs.getString("log", "এখনো কিছু যায়নি")
        box.addView(log)

        val scroll = ScrollView(this)
        scroll.addView(box, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT))
        setContentView(scroll)
    }
}
