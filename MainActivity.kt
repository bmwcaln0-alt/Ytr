package com.riwaq.social

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

data class SocialApp(val title: String, val url: String)

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var page: LinearLayout
    private lateinit var topBar: LinearLayout
    private val prefs by lazy { getSharedPreferences("riwaq_theme", Context.MODE_PRIVATE) }

    private val apps = listOf(
        SocialApp("Instagram", "https://www.instagram.com/"),
        SocialApp("Facebook", "https://www.facebook.com/"),
        SocialApp("TikTok", "https://www.tiktok.com/"),
        SocialApp("YouTube", "https://m.youtube.com/"),
        SocialApp("Telegram", "https://web.telegram.org/"),
        SocialApp("X", "https://x.com/"),
        SocialApp("Reddit", "https://www.reddit.com/"),
        SocialApp("Pinterest", "https://www.pinterest.com/")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        val initialUrl = extractOpenUrl(intent)
        if (!initialUrl.isNullOrBlank()) {
            web.loadUrl(initialUrl)
        } else if (savedInstanceState == null) {
            web.loadUrl(apps.first().url)
        }
        maybeAskOverlayPermission()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        val targetUrl = extractOpenUrl(intent)
        if (!targetUrl.isNullOrBlank() && ::web.isInitialized) {
            web.loadUrl(targetUrl)
        }
    }

    private fun extractOpenUrl(intent: Intent?): String? {
        val raw = intent?.getStringExtra("open_url")?.trim() ?: return null
        return if (raw.startsWith("https://") || raw.startsWith("http://")) raw else null
    }

    private fun buildScreen() {
        val gradient = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.rgb(255, 255, 255), Color.rgb(224, 226, 231), Color.rgb(246, 246, 248))
        )
        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradient
            setPadding(16, 20, 16, 12)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "RIWAQ"
            textSize = 25f
            setTextColor(Color.rgb(38, 39, 45))
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))

        val profile = TextView(this).apply {
            text = "mexicano  ·  @k6w_w"
            textSize = 12f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(12, 9, 12, 9)
            background = glassDrawable(28)
        }
        header.addView(profile)
        page.addView(header)

        val subtitle = TextView(this).apply {
            text = "مساحتك الاجتماعية، كلها في مكان واحد"
            textSize = 13f
            setTextColor(Color.rgb(105, 106, 114))
            setPadding(2, 5, 2, 12)
        }
        page.addView(subtitle)

        val scroller = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }
        topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        apps.forEach { app ->
            val chip = TextView(this).apply {
                text = "●  ${app.title}"
                textSize = 13f
                setTextColor(Color.rgb(45, 46, 52))
                gravity = Gravity.CENTER
                setPadding(15, 12, 15, 12)
                background = glassDrawable(40)
                setOnClickListener { web.loadUrl(app.url) }
            }
            val lp = LinearLayout.LayoutParams(-2, -2)
            lp.marginEnd = 8
            topBar.addView(chip, lp)
        }
        scroller.addView(topBar)
        page.addView(scroller)

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 12, 0, 10)
        }
        val section = TextView(this).apply {
            text = "التطبيقات والمواقع"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(42, 43, 49))
        }
        controls.addView(section, LinearLayout.LayoutParams(0, -2, 1f))
        val settings = TextView(this).apply {
            text = "⚙ تخصيص"
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setPadding(13, 9, 13, 9)
            background = glassDrawable(24)
            setOnClickListener { showAppearanceSettings() }
        }
        controls.addView(settings)
        page.addView(controls)

        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val url = request?.url ?: return false
                    val scheme = url.scheme ?: ""
                    if (scheme == "http" || scheme == "https") return false
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, url))
                        true
                    } catch (_: Exception) {
                        true
                    }
                }
            }
            setBackgroundColor(Color.TRANSPARENT)
        }
        val webCard = FrameLayout(this).apply {
            background = glassDrawable(24)
            clipToOutline = true
            addView(web, FrameLayout.LayoutParams(-1, -1))
        }
        page.addView(webCard, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 0)
        }
        listOf("الرئيسية", "RIWAQ AI", "العرض العائم").forEachIndexed { i, label ->
            val item = TextView(this).apply {
                text = label
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(55, 56, 63))
                setPadding(12, 10, 12, 10)
                setOnClickListener {
                    when (i) {
                        0 -> web.loadUrl("https://www.google.com/")
                        1 -> showAiInfo()
                        2 -> startFloatingBar()
                    }
                }
            }
            bottom.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }
        page.addView(bottom)

        setContentView(page)
        applySavedAppearance()
    }

    private fun glassDrawable(radius: Int): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius.toFloat()
            setColor(Color.argb(185, 255, 255, 255))
            setStroke(1, Color.argb(150, 255, 255, 255))
        }

    private fun showAppearanceSettings() {
        val options = arrayOf(
            "تدرج أبيض ورمادي (الافتراضي)",
            "أبيض",
            "رمادي زجاجي",
            "تدرج أزرق فاتح",
            "تدرج بنفسجي فاتح"
        )
        AlertDialog.Builder(this)
            .setTitle("تخصيص مظهر RIWAQ")
            .setSingleChoiceItems(options, prefs.getInt("background", 0)) { dialog, which ->
                prefs.edit().putInt("background", which).apply()
                applySavedAppearance()
                dialog.dismiss()
            }
            .setNegativeButton("إغلاق", null)
            .setNeutralButton("شكل الأيقونات: دائري") { _, _ ->
                Toast.makeText(this, "الأيقونات الدائرية هي النمط الافتراضي. خيارات إضافية قابلة للتوسعة.", Toast.LENGTH_LONG).show()
            }
            .show()
    }

    private fun applySavedAppearance() {
        val colors = when (prefs.getInt("background", 0)) {
            1 -> intArrayOf(Color.WHITE, Color.WHITE)
            2 -> intArrayOf(Color.rgb(220, 222, 226), Color.rgb(245, 245, 247))
            3 -> intArrayOf(Color.rgb(235, 246, 255), Color.rgb(210, 230, 248))
            4 -> intArrayOf(Color.rgb(246, 240, 255), Color.rgb(225, 215, 246))
            else -> intArrayOf(Color.WHITE, Color.rgb(224, 226, 231), Color.rgb(246, 246, 248))
        }
        page.background = GradientDrawable(GradientDrawable.Orientation.TL_BR, colors)
    }

    private fun showAiInfo() {
        AlertDialog.Builder(this)
            .setTitle("RIWAQ AI")
            .setMessage("مساحة المساعد الذكي. لربط الردود التلقائية الفعلية، يلزم إعداد خادم آمن ومزود ذكاء اصطناعي وربط واجهات API الرسمية لكل منصة. لا يمكن للتطبيق قراءة الرسائل الخاصة تلقائياً من جميع الشبكات.")
            .setPositiveButton("حسناً", null)
            .show()
    }

    private fun maybeAskOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            AlertDialog.Builder(this)
                .setTitle("تفعيل الشريط العائم")
                .setMessage("يمكنك السماح لـ RIWAQ بالظهور فوق التطبيقات الأخرى لتسهيل الانتقال. هذا الإذن اختياري.")
                .setPositiveButton("فتح الإعدادات") { _, _ ->
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }
                .setNegativeButton("لاحقاً", null)
                .show()
        }
    }

    private fun startFloatingBar() {
        if (!Settings.canDrawOverlays(this)) {
            maybeAskOverlayPermission()
            return
        }
        startService(Intent(this, FloatingBarService::class.java))
        Toast.makeText(this, "تم طلب تشغيل شريط RIWAQ العائم", Toast.LENGTH_SHORT).show()
    }

    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::web.isInitialized) web.destroy()
        super.onDestroy()
    }
}
