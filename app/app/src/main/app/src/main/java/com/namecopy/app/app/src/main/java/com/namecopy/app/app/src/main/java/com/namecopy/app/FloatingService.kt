
package com.namecopy.app

import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.*
import android.view.*
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class FloatingService : Service() {

    private lateinit var windowManager: WindowManager
    private var bubble: TextView? = null
    private var index = 0

    private var names: List<String> = emptyList()

    override fun onCreate() {
        super.onCreate()

        createNotification()

        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        loadNames()
        showBubble()
    }

    private fun createNotification() {

        val channelId = "name_copy_channel"

        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                channelId,
                "Name-Copy",
                NotificationManager.IMPORTANCE_LOW
            )

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        val notification =
            if (Build.VERSION.SDK_INT >= 26) {
                Notification.Builder(this, channelId)
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(this)
            }
                .setContentTitle("Name-Copy চালু আছে")
                .setContentText("Floating Bubble চলছে")
                .setSmallIcon(android.R.drawable.ic_menu_edit)
                .build()

        startForeground(101, notification)
    }

    private fun loadNames() {
        val raw = getSharedPreferences(
            "name_copy",
            MODE_PRIVATE
        ).getString("names", "") ?: ""

        names = raw.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    private fun showBubble() {

        val view = TextView(this).apply {
            text = "♥"
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(160, 0, 35))
            elevation = 15f
        }

        val params = WindowManager.LayoutParams(
            dp(65),
            dp(65),
            if (Build.VERSION.SDK_INT >= 26)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.START
        params.x = dp(20)
        params.y = dp(180)

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        view.setOnTouchListener { _, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()

                    if (abs(dx) > dp(5) || abs(dy) > dp(5)) {
                        moved = true
                    }

                    params.x = startX + dx
                    params.y = startY + dy

                    windowManager.updateViewLayout(view, params)
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!moved) copyNext()
                    true
                }

                else -> true
            }
        }

        bubble = view
        windowManager.addView(view, params)
    }

    private fun copyNext() {

        loadNames()

        if (names.isEmpty()) {
            Toast.makeText(
                this,
                "আগে নাম লিখে Save করুন",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (index >= names.size) index = 0

        val name = names[index]

        val clipboard = getSystemService(
            CLIPBOARD_SERVICE
        ) as ClipboardManager

        clipboard.setPrimaryClip(
            ClipData.newPlainText("Name-Copy", name)
        )

        index++

        Toast.makeText(
            this,
            "কপি হয়েছে: $name",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        bubble?.let {
            windowManager.removeView(it)
        }

        bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
