
package com.namecopy.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private lateinit var namesInput: EditText
    private lateinit var countText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("name_copy", MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(8, 13, 25))
        }

        val title = TextView(this).apply {
            text = "♥ NAME-COPY"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "প্রতি লাইনে একটি করে নাম লিখুন"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(0, 15, 0, 15)
        }

        root.addView(subtitle)

        namesInput = EditText(this).apply {
            hint = "Tanmoy\nRoky\nBayzid"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setBackgroundColor(Color.rgb(24, 34, 54))
            minLines = 8
            gravity = Gravity.TOP
            setText(prefs.getString("names", ""))
        }

        root.addView(
            namesInput,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        countText = TextView(this).apply {
            setTextColor(Color.CYAN)
            textSize = 16f
            setPadding(0, 12, 0, 12)
        }

        root.addView(countText)
        updateCount()

        val save = Button(this).apply {
            text = "নামগুলো Save করুন"
            setOnClickListener {
                saveNames()
                Toast.makeText(
                    this@MainActivity,
                    "নাম Save হয়েছে",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        root.addView(save)

        val start = Button(this).apply {
            text = "Floating ♥ চালু করুন"

            setOnClickListener {
                saveNames()

                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else {
                    val service = Intent(
                        this@MainActivity,
                        FloatingService::class.java
                    )

                    startForegroundService(service)
                }
            }
        }

        root.addView(start)

        val stop = Button(this).apply {
            text = "Floating ♥ বন্ধ করুন"

            setOnClickListener {
                stopService(
                    Intent(
                        this@MainActivity,
                        FloatingService::class.java
                    )
                )
            }
        }

        root.addView(stop)

        setContentView(root)
    }

    private fun saveNames() {
        getSharedPreferences("name_copy", MODE_PRIVATE)
            .edit()
            .putString("names", namesInput.text.toString())
            .apply()

        updateCount()
    }

    private fun updateCount() {
        if (!::countText.isInitialized) return

        val total = namesInput.text.toString()
            .lines()
            .count { it.trim().isNotEmpty() }

        countText.text = "মোট নাম: $total"
    }
}
