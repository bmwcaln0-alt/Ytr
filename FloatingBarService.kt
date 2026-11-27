package com.riwaq.social

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class FloatingBarService : Service() {
    private lateinit var manager: WindowManager
    private var bubble: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (bubble != null) return START_NOT_STICKY
        manager = getSystemService(WINDOW_SERVICE) as WindowManager

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(10, 8, 10, 8)
            background = GradientDrawable().apply {
                cornerRadius = 60f
                setColor(Color.argb(235, 255, 255, 255))
                setStroke(2, Color.LTGRAY)
            }
        }
        val names = listOf("RIWAQ", "IG", "FB", "TT", "YT", "×")
        names.forEachIndexed { index, name ->
            val button = TextView(this).apply {
                text = name
                textSize = 12f
                setTextColor(Color.DKGRAY)
                gravity = Gravity.CENTER
                setPadding(10, 10, 10, 10)
                setOnClickListener {
                    if (index == names.lastIndex) stopSelf()
                    else if (index > 0) {
                        val urls = listOf("", "https://www.instagram.com/", "https://www.facebook.com/",
                            "https://www.tiktok.com/", "https://m.youtube.com/")
                        val launch = Intent(this@FloatingBarService, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            putExtra("open_url", urls[index])
                        }
                        startActivity(launch)
                    } else {
                        startActivity(Intent(this@FloatingBarService, MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                }
            }
            bar.addView(button)
        }
        val type = if (android.os.Build.VERSION.SDK_INT >= 26)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 100
        }
        manager.addView(bar, params)
        bubble = bar
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        bubble?.let { try { manager.removeView(it) } catch (_: Exception) {} }
        bubble = null
        super.onDestroy()
    }
}
