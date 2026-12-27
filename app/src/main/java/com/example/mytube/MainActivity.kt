package com.example.mytube

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

private data class VideoItem(
    val id: String,
    val title: String,
    val channel: String,
    val description: String,
    val thumbnail: String
)

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var root: LinearLayout
    private lateinit var searchInput: EditText
    private lateinit var resultsArea: LinearLayout
    private lateinit var resultsScroll: ScrollView
    private lateinit var player: WebView
    private lateinit var playerPanel: LinearLayout
    private lateinit var status: TextView
    private var showingPlayer = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 13, 17)
        window.navigationBarColor = Color.rgb(12, 13, 17)
        buildHome()
        if (BuildConfig.YOUTUBE_API_KEY.isNotBlank()) {
            searchVideos("popular videos")
        } else {
            showApiKeyHelp()
        }
    }

    private fun buildHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(16), dp(12), dp(16), 0)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = TextView(this).apply {
            text = "▶  MyTube"
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        header.addView(logo, LinearLayout.LayoutParams(0, dp(48), 1f))
        val homeLabel = TextView(this).apply {
            text = "VIDEO"
            textSize = 11f
            setTextColor(red)
            typeface = Typeface.DEFAULT_BOLD
        }
        header.addView(homeLabel)
        root.addView(header)

        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(panel, 15)
            setPadding(dp(12), 0, dp(8), 0)
        }
        searchInput = EditText(this).apply {
            hint = "Search videos on YouTube"
            setHintTextColor(muted)
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            background = null
        }
        searchRow.addView(searchInput, LinearLayout.LayoutParams(0, dp(52), 1f))
        val searchButton = TextView(this).apply {
            text = "SEARCH"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = rounded(red, 11)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            setOnClickListener { submitSearch() }
        }
        searchRow.addView(searchButton)
        val searchParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(56)
        ).apply { topMargin = dp(10); bottomMargin = dp(14) }
        root.addView(searchRow, searchParams)
        searchInput.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEARCH) {
                submitSearch()
                true
            } else false
        }

        val heading = TextView(this).apply {
            text = "Discover videos"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        root.addView(heading)
        status = TextView(this).apply {
            text = "Search for a video or explore popular videos."
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(5), 0, dp(10))
        }
        root.addView(status)

        resultsScroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }
        resultsArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(20))
        }
        resultsScroll.addView(resultsArea)
        root.addView(resultsScroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        playerPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            background = rounded(panel, 14)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        val close = TextView(this).apply {
            text = "‹  BACK TO RESULTS"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(dp(4), dp(5), dp(4), dp(8))
            setOnClickListener { closePlayer() }
        }
        playerPanel.addView(close)
        player = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
        }
        playerPanel.addView(player, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(220)
        ))
        root.addView(playerPanel, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(8) })

        setContentView(root)
    }

    private fun submitSearch() {
        val query = searchInput.text.toString().trim()
        if (query.isBlank()) {
            Toast.makeText(this, "Type a video name first", Toast.LENGTH_SHORT).show()
        } else {
            searchVideos(query)
        }
    }

    private fun searchVideos(query: String) {
        val key = BuildConfig.YOUTUBE_API_KEY
        if (key.isBlank()) {
            showApiKeyHelp()
            return
        }
        status.text = "Searching for “$query”…"
        resultsArea.removeAllViews()
        worker.execute {
            try {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val endpoint = "https://www.googleapis.com/youtube/v3/search" +
                    "?part=snippet&type=video&maxResults=20&q=$encoded&key=$key"
                val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 15000
                    readTimeout = 15000
                }
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val json = JSONObject(response)
                val items = json.optJSONArray("items")
                val videos = mutableListOf<VideoItem>()
                if (items != null) {
                    for (i in 0 until items.length()) {
                        val item = items.getJSONObject(i)
                        val id = item.getJSONObject("id").optString("videoId")
                        val snippet = item.getJSONObject("snippet")
                        val thumbs = snippet.getJSONObject("thumbnails")
                        val thumb = thumbs.optJSONObject("high")
                            ?: thumbs.optJSONObject("medium")
                            ?: thumbs.optJSONObject("default")
                        if (id.isNotBlank() && thumb != null) {
                            videos.add(VideoItem(
                                id,
                                snippet.optString("title", "YouTube video"),
                                snippet.optString("channelTitle", "YouTube channel"),
                                snippet.optString("description", ""),
                                thumb.optString("url", "")
                            ))
                        }
                    }
                }
                runOnUiThread {
                    status.text = if (videos.isEmpty()) "No videos found. Try another search."
                        else "${videos.size} videos found"
                    videos.forEach { addVideoCard(it) }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Could not load videos. Check internet and API key."
                    val detail = when {
                        e.message?.contains("403") == true -> "API key or YouTube Data API quota problem."
                        e.message?.contains("404") == true -> "YouTube API endpoint not found."
                        else -> e.message ?: "Unknown error"
                    }
                    addMessage("$detail\nPlease check your YouTube Data API v3 key.")
                }
            }
        }
    }

    private fun addVideoCard(video: VideoItem) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel, 14)
            setPadding(dp(9), dp(9), dp(9), dp(10))
            isClickable = true
            setOnClickListener { openVideo(video.id) }
        }
        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = rounded(Color.rgb(30, 31, 36), 10)
        }
        card.addView(image, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(190)
        ))
        loadThumbnail(video.thumbnail, image)

        val title = TextView(this).apply {
            text = video.title
            textSize = 16f
            maxLines = 2
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, dp(9), 0, dp(4))
        }
        card.addView(title)
        val channel = TextView(this).apply {
            text = video.channel
            textSize = 13f
            setTextColor(muted)
        }
        card.addView(channel)
        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(13) }
        resultsArea.addView(card, params)
    }

    private fun loadThumbnail(url: String, target: ImageView) {
        if (url.isBlank()) return
        worker.execute {
            try {
                val bitmap = URL(url).openStream().use { android.graphics.BitmapFactory.decodeStream(it) }
                runOnUiThread { target.setImageBitmap(bitmap) }
            } catch (_: Exception) { }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun openVideo(id: String) {
        showingPlayer = true
        resultsScroll.visibility = View.GONE
        playerPanel.visibility = View.VISIBLE
        player.loadDataWithBaseURL(
            "https://www.youtube.com",
            """
            <!doctype html><html><head>
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>html,body{margin:0;background:#000;width:100%;height:100%;overflow:hidden}
            iframe{width:100%;height:100%;border:0}</style></head><body>
            <iframe src="https://www.youtube.com/embed/$id?playsinline=1&rel=0"
            title="YouTube video player"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
            referrerpolicy="strict-origin-when-cross-origin" allowfullscreen></iframe>
            </body></html>
            """.trimIndent(),
            "text/html", "UTF-8", null
        )
    }

    private fun closePlayer() {
        player.stopLoading()
        player.loadUrl("about:blank")
        playerPanel.visibility = View.GONE
        resultsScroll.visibility = View.VISIBLE
        showingPlayer = false
    }

    private fun showApiKeyHelp() {
        status.text = "One-time setup needed to enable video search."
        addMessage(
            "To show live YouTube search results and thumbnails, add a YouTube Data API v3 key to GitHub Actions Secrets as YOUTUBE_API_KEY. See README for simple steps."
        )
    }

    private fun addMessage(message: String) {
        val box = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(muted)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = rounded(panel, 12)
        }
        resultsArea.addView(box)
    }

    override fun onBackPressed() {
        if (showingPlayer) closePlayer() else super.onBackPressed()
    }

    override fun onDestroy() {
        worker.shutdownNow()
        if (::player.isInitialized) player.destroy()
        super.onDestroy()
    }

    private fun rounded(color: Int, radiusDp: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }
    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private val bg = Color.rgb(12, 13, 17)
        private val panel = Color.rgb(29, 30, 36)
        private val muted = Color.rgb(166, 168, 178)
        private val red = Color.rgb(235, 42, 56)
    }
}
