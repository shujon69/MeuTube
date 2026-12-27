package com.example.mytube

import android.annotation.SuppressLint
import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.webkit.*
import android.widget.FrameLayout
import android.widget.LinearLayout
import java.io.ByteArrayInputStream

// Screen off ba app-er baire gelew WebView-ke "visible" rakhe
class PlayWebView(context: Context) : WebView(context) {
    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(View.VISIBLE)
    }
}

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
        Object.defineProperty(document,'hidden',{get:function(){return false;}});
        Object.defineProperty(document,'visibilityState',{get:function(){return 'visible';}});
        ['visibilitychange','webkitvisibilitychange'].forEach(function(n){
        window.addEventListener(n,function(e){e.stopImmediatePropagation();},true);});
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

    private val theme = """
        (function(){if(window.__mt)return;window.__mt=1;
        function el(t,c,x){var e=document.createElement(t);if(c)e.className=c;if(x)e.textContent=x;return e;}
        var s=el('style');
        s.textContent='ytm-mobile-topbar-renderer,ytm-pivot-bar-renderer{display:none!important}'
        +'ytm-app{padding-bottom:96px!important}html.mt-top ytm-app{padding-top:68px!important}'
        +'.media-item-thumbnail-container,.video-thumbnail-container-large{border-radius:20px!important;overflow:hidden!important}'
        +'.mt-g{position:fixed;left:12px;right:12px;z-index:2147483000;display:flex;align-items:center;border-radius:34px;'
        +'background:linear-gradient(135deg,rgba(255,255,255,.16),rgba(255,255,255,.04) 45%,rgba(255,255,255,.11));'
        +'-webkit-backdrop-filter:blur(18px) saturate(190%);backdrop-filter:blur(18px) saturate(190%);'
        +'border:1px solid rgba(255,255,255,.2);box-shadow:inset 0 1px 1px rgba(255,255,255,.45),inset 0 -1px 2px rgba(255,255,255,.12),0 8px 28px rgba(0,0,0,.45);'
        +'color:#fff;font:600 15px sans-serif}'
        +'.mt-t{top:8px;height:52px;padding:0 8px 0 16px;gap:12px}.mt-b{bottom:12px;height:64px;padding:0 6px}'
        +'.mt-t input{flex:1;min-width:0;height:38px;border:0;outline:0;border-radius:20px;padding:0 16px;background:rgba(0,0,0,.28);color:#fff;font-size:15px}'
        +'.mt-b div{flex:1;text-align:center;padding:8px 0;border-radius:28px;font-size:12px;line-height:17px;white-space:pre;transition:.25s}'
        +'.mt-b div.on{background:rgba(255,255,255,.2);color:#ff4d5a;box-shadow:inset 0 1px 1px rgba(255,255,255,.4)}';
        document.documentElement.appendChild(s);
        var top=el('div','mt-g mt-t'),i=el('input');i.type='search';i.placeholder='Search';
        i.onkeydown=function(e){if(e.key==='Enter'&&i.value.trim()){i.blur();location.href='/results?search_query='+encodeURIComponent(i.value.trim());}};
        top.appendChild(el('span','','\u25B6 MeuTube'));top.appendChild(i);
        var bar=el('div','mt-g mt-b'),tabs=[['\u2302\nHome','/'],['\u25B6\nShorts','/shorts'],['\u2630\nSubs','/feed/subscriptions'],['\u25C9\nLibrary','/feed/library']];
        tabs.forEach(function(t){var d=el('div','',t[0]);d.onclick=function(){location.href=t[1];};t.push(d);bar.appendChild(d);});
        document.body.appendChild(top);document.body.appendChild(bar);
        function tick(){var p=location.pathname,w=p.indexOf('/watch')===0,h=p.indexOf('/shorts')===0;
        top.style.display=(w||h)?'none':'flex';bar.style.display=w?'none':'flex';
        document.documentElement.classList.toggle('mt-top',!(w||h));
        tabs.forEach(function(t){t[2].className=(t[1]==='/'?p==='/':p.indexOf(t[1])===0)?'on':'';});}
        tick();setInterval(tick,400);})();
    """.trimIndent()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        root = FrameLayout(this).apply { fitsSystemWindows = true; setBackgroundColor(bg) }
        page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        web = PlayWebView(this)
        web.setBackgroundColor(bg)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setCookie("https://m.youtube.com", "PREF=f6=400; domain=.youtube.com; path=/")

        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                val url = request.url.toString()
                return if (blocked.any { url.contains(it) })
                    WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                else null
            }
            override fun onPageFinished(view: WebView, url: String) {
                view.evaluateJavascript(adSkip, null)
                view.evaluateJavascript(theme, null)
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

        page.addView(web, LinearLayout.LayoutParams(-1, -1))
        root.addView(page)
        setContentView(root)

        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null)
            web.loadUrl("https://m.youtube.com")
    }

    override fun onPause() {
        super.onPause()
        val service = Intent(this, PlayService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(service) else startService(service)
    }

    override fun onResume() {
        super.onResume()
        stopService(Intent(this, PlayService::class.java))
    }

    // Fullscreen video cholar somoy Home chaple chhoto window (PiP)
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (fullView != null && Build.VERSION.SDK_INT >= 26)
            enterPictureInPictureMode(PictureInPictureParams.Builder().build())
    }

    override fun onDestroy() {
        stopService(Intent(this, PlayService::class.java))
        web.destroy()
        super.onDestroy()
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

}
