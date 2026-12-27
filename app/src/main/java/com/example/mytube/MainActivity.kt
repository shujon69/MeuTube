package com.example.mytube

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.Intent
import android.net.Uri

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var linkInput: EditText

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(15, 15, 18)
        window.navigationBarColor = Color.rgb(15, 15, 18)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(12))
            setBackgroundColor(Color.rgb(15, 15, 18))
        }
        val title = TextView(this).apply {
            text = "MyTube"
            textSize = 27f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        page.addView(title)

        val subtitle = TextView(this).apply {
            text = "YouTube video player"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(3), 0, dp(16))
        }
        page.addView(subtitle)

        linkInput = EditText(this).apply {
            hint = "Paste YouTube video link or video ID"
            setSingleLine(true)
            textSize = 14f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setPadding(dp(12), 0, dp(12), 0)
            imeOptions = EditorInfo.IME_ACTION_GO
            background = rounded(Color.rgb(38, 38, 43), dp(10))
        }
        page.addView(linkInput, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(50)
        ))

        val playButton = Button(this).apply {
            text = "PLAY VIDEO"
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(220, 35, 45), dp(10))
            setOnClickListener { playFromInput() }
        }
        page.addView(playButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
        ).apply { topMargin = dp(10); bottomMargin = dp(12) })

        val searchButton = TextView(this).apply {
            text = "Search videos on YouTube ↗"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 105, 110))
            setPadding(0, dp(6), 0, dp(12))
            setOnClickListener {
                val query = linkInput.text.toString().trim()
                val url = if (query.isBlank()) "https://www.youtube.com"
                    else "https://www.youtube.com/results?search_query=" + Uri.encode(query)
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }
        page.addView(searchButton)

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.loadsImagesAutomatically = true
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
        }
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
        page.addView(webView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(page)

        webView.loadDataWithBaseURL(
            "https://www.youtube.com", welcomeHtml(), "text/html", "UTF-8", null
        )
        linkInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                playFromInput()
                true
            } else false
        }
    }

    private fun playFromInput() {
        val videoId = extractVideoId(linkInput.text.toString().trim())
        if (videoId == null) {
            Toast.makeText(this, "Enter a valid YouTube link or video ID.", Toast.LENGTH_LONG).show()
            return
        }
        webView.loadDataWithBaseURL(
            "https://www.youtube.com", playerHtml(videoId), "text/html", "UTF-8", null
        )
    }

    private fun extractVideoId(value: String): String? {
        if (value.matches(Regex("^[A-Za-z0-9_-]{11}$"))) return value
        val uri = runCatching { Uri.parse(value) }.getOrNull() ?: return null
        val host = uri.host?.lowercase() ?: return null
        val id = when {
            host == "youtu.be" || host.endsWith(".youtu.be") -> uri.lastPathSegment
            host.contains("youtube.com") -> uri.getQueryParameter("v")
                ?: Regex("/(?:shorts|embed|live)/([A-Za-z0-9_-]{11})")
                    .find(uri.path.orEmpty())?.groupValues?.getOrNull(1)
            else -> null
        }
        return id?.takeIf { it.matches(Regex("^[A-Za-z0-9_-]{11}$")) }
    }

    private fun welcomeHtml() = """
        <!doctype html><html><head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <style>
          body{margin:0;background:#09090b;color:#eee;font:16px Arial,sans-serif;
          display:flex;align-items:center;justify-content:center;min-height:100vh;text-align:center}
          .box{padding:24px;color:#aaa}.mark{font-size:48px;color:#e52332}
          h2{color:#fff;margin-bottom:8px}
        </style></head><body><div class="box">
        <div class="mark">▶</div><h2>Ready to watch?</h2>
        <p>Paste a YouTube video link above and tap PLAY VIDEO.</p>
        <p>Use the search link to find videos on YouTube.</p>
        </div></body></html>
    """.trimIndent()

    private fun playerHtml(id: String) = """
        <!doctype html><html><head>
        <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
        <style>
          html,body{margin:0;padding:0;background:#000;width:100%;height:100%;overflow:hidden}
          .player{position:absolute;inset:0}
          iframe{width:100%;height:100%;border:0}
        </style></head><body><div class="player">
          <iframe src="https://www.youtube.com/embed/$id?playsinline=1&rel=0"
            title="YouTube video player"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
            referrerpolicy="strict-origin-when-cross-origin" allowfullscreen></iframe>
        </div></body></html>
    """.trimIndent()

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }
    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
