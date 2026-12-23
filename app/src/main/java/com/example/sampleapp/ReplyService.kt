package com.example.sampleapp

import android.app.Notification
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class ReplyService : NotificationListenerService() {

    private val lastReply = HashMap<String, Long>()

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val prefs = getSharedPreferences("auto", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("on", false)) return

        val pkg = sbn.packageName
        if (pkg != "com.whatsapp" && pkg != "com.facebook.orca") return

        val n = sbn.notification ?: return
        if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val extras = n.extras
        val title = extras.getString(Notification.EXTRA_TITLE) ?: return
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return
        if (text.isBlank()) return

        // গ্রুপ চ্যাট বাদ
        if (extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION, false)) return
        if (title.contains(":")) return

        val reply = prefs.getString("reply", "") ?: ""
        if (reply.isBlank()) return

        val waitMin = prefs.getInt("wait", 10)
        val key = pkg + title
        val now = System.currentTimeMillis()
        val last = lastReply[key] ?: 0L
        if (now - last < waitMin * 60_000L) return

        val action = n.actions?.firstOrNull { a ->
            a.remoteInputs != null && a.remoteInputs.isNotEmpty()
        } ?: return

        try {
            val intent = Intent()
            val bundle = Bundle()
            for (ri in action.remoteInputs) {
                bundle.putCharSequence(ri.resultKey, reply)
            }
            RemoteInput.addResultsToIntent(action.remoteInputs, intent, bundle)
            action.actionIntent.send(this, 0, intent)
            lastReply[key] = now
            saveLog(prefs, title, reply)
        } catch (e: Exception) {
            // পাঠানো গেল না, ঠিক আছে
        }
    }

    private fun saveLog(prefs: android.content.SharedPreferences, who: String, msg: String) {
        val old = prefs.getString("log", "") ?: ""
        val line = who + " -> " + msg.take(40)
        val all = (line + "\n" + old).lines().take(30).joinToString("\n")
        prefs.edit().putString("log", all).apply()
    }
}
