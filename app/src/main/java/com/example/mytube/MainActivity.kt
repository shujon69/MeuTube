package com.example.mytube

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.*
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.io.ByteArrayInputStream

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var page: LinearLayout
    private lateinit var web: WebView
    private var fullView: View? = null
    private var fullCallback: WebChromeClient.CustomViewCallback? = null
    private val bg = Color.rgb(12, 13, 17)

    private val blocked = listOf("doubleclick.net", "googlesyndication.com",
        "googleadservices.com", "/pagead/", "/api/stats/ads")

    private val adSkip = """
        (function(){if(window.__ab)return;window.__ab=1;
        var s=document.createElement('style');
        s.textContent='ytm-promoted-sparkles-web-renderer,ytm-promoted-video-renderer,ytm-companion-slot,ad-slot-renderer{display:none!important}';
        document.documentElement.appendChild(s);
        var m=false;setInterval(function(){
        var v=document.querySelector('video'),a=document.querySelector('.ad-showing');
        if(a&&v){if(!v.muted){v.muted=true;m=true;}
        if(isFinite(v.duration))v.currentTime=v.duration;
        var b=document.querySelector('.ytp-ad-skip-button,.ytp-skip-ad-button,.ytp-ad-skip-button-modern');
        if(b)b.click();}else if(m&&v){v.muted=false;m=false;}},300);})();
    """.trimIndent()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        root = FrameLayout(this).apply { fitsSystemWindows = true; setBackgroundColor(bg) }
        page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        web = WebView(this)
        web.setBackgroundColor(bg)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        CookieManager.getInstance().setAcceptCookie(true)

        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                val url = request.url.toString()
                return if (blocked.any { url.contains(it) })
                    WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                else null
            }
            override fun onPageFinished(view: WebView, url: String) {
                view.evaluateJavascript(adSkip, null)
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                fullView = view
                fullCallback = callback
                page.visibility = View.GONE
                root.addView(view, FrameLayout.LayoutParams(-1, -1))
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            }
            override fun onHideCustomView() { exitFullscreen() }
        }

        page.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        page.addView(bottomBar(), LinearLayout.LayoutParams(-1, dp(62)).apply {
            setMargins(dp(12), dp(6), dp(12), dp(8))
        })
        root.addView(page)
        setContentView(root)

        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null)
            web.loadUrl("https://m.youtube.com")
    }

    private fun bottomBar(): LinearLayout {
        val bar = LinearLayout(this)
        bar.background = GradientDrawable().apply {
            setColor(Color.rgb(29, 30, 36))
            cornerRadius = dp(31).toFloat()
        }
        val tabs = listOf(
            "⌂\nHome" to "/", "▶\nShorts" to "/shorts",
            "⌕\nSearch" to "/results?search_query=", "☰\nSubs" to "/feed/subscriptions",
            "◉\nLibrary" to "/feed/library")
        for ((label, path) in tabs) {
            val t = TextView(this)
            t.text = label
            t.textSize = 12f
            t.gravity = Gravity.CENTER
            t.setTextColor(Color.WHITE)
            t.setOnClickListener { web.loadUrl("https://m.youtube.com$path") }
            bar.addView(t, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        }
        return bar
    }

    private fun exitFullscreen() {
        val v = fullView ?: return
        root.removeView(v)
        fullView = null
        page.visibility = View.VISIBLE
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        window.decorView.systemUiVisibility = 0
        fullCallback?.onCustomViewHidden()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }

    override fun onBackPressed() {
        if (fullView != null) exitFullscreen()
        else if (web.canGoBack()) web.goBack()
        else super.onBackPressed()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
