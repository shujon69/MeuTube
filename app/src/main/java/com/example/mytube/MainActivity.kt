package com.example.mytube

import android.annotation.SuppressLint
import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.webkit.*
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.io.ByteArrayInputStream
import java.net.URL
import org.json.JSONArray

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
        s.textContent='ytm-promoted-sparkles-web-renderer,ytm-promoted-video-renderer,ytm-companion-slot,ad-slot-renderer,ytm-thumbnail-overlay-resume-playback-renderer{display:none!important}';
        document.documentElement.appendChild(s);
        document.addEventListener('ratechange',function(e){if(e.target.__sp)localStorage.setItem('mspeed',e.target.playbackRate);},true);
        document.addEventListener('playing',function(e){var x=e.target;if(x.__sp!==x.currentSrc){var r=+localStorage.getItem('mspeed');if(r)x.playbackRate=r;x.__sp=x.currentSrc;}},true);
        var m=false;setInterval(function(){
        var v=document.querySelector('video'),a=document.querySelector('.ad-showing');
        var k=window.__sb;if(k&&v&&!a&&location.search.indexOf(k.id)>0)k.s.forEach(function(g){
        if(v.currentTime>=g[0]&&v.currentTime<g[1]-0.5)v.currentTime=g[1];});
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

    private val player = """
        (function(){if(window.__pl)return;window.__pl=1;
        function el(t,c,x){var e=document.createElement(t);if(c)e.className=c;if(x)e.textContent=x;return e;}
        var st=el('style');st.textContent='#player-control-container{display:none!important}'
        +'.mp{position:absolute;inset:0;z-index:2147483000;font:600 13px sans-serif;color:#fff;transition:opacity .25s;background:rgba(0,0,0,.25)}'
        +'.mp.off{opacity:0;background:none}.mp.off *{pointer-events:none}'
        +'.mp div{position:absolute;display:flex;align-items:center;justify-content:center;box-sizing:border-box}'
        +'.mp .b{border-radius:40px;background:rgba(20,20,20,.38);border:1px solid rgba(255,255,255,.25);box-shadow:inset 0 1px 1px rgba(255,255,255,.3);-webkit-backdrop-filter:blur(8px);backdrop-filter:blur(8px)}'
        +'.mp .s{width:40px;height:40px}.mp svg{width:52%;height:52%;fill:#fff}';
        document.documentElement.appendChild(st);
        var o=el('div','mp'),timer;
        function V(){return document.querySelector('video');}
        function M(){return document.getElementById('movie_player');}
        function show(){o.classList.remove('off');clearTimeout(timer);timer=setTimeout(function(){var v=V();if(v&&!v.paused)o.classList.add('off');},3000);}
        function icon(d){var n='http://www.w3.org/2000/svg',g=document.createElementNS(n,'svg'),p=document.createElementNS(n,'path');
        g.setAttribute('viewBox','0 0 24 24');p.setAttribute('d',d);g.appendChild(p);return g;}
        function btn(css,child,fn,cls){var b=el('div',cls||'b s');b.style.cssText=css;if(child.nodeType)b.appendChild(child);else b.textContent=child;
        b.onclick=function(e){e.stopPropagation();fn(b);show();};o.appendChild(b);return b;}
        var PLAY='M8 5v14l11-7z',PAUSE='M6 5h4v14H6zM14 5h4v14h-4z';
        btn('left:8px;top:8px',icon('M7 9l5 5 5-5 2 2-7 7-7-7z'),function(){location.href='meutube://mini';});
        btn('left:56px;top:8px',icon('M12 3a9 9 0 0 0-9 9v7h6v-7H5a7 7 0 0 1 14 0h-4v7h6v-7a9 9 0 0 0-9-9z'),function(){var v=V();if(v)v.style.opacity=v.style.opacity==='0'?'1':'0';});
        var cc=0;btn('right:56px;top:8px','CC',function(){var m=M();if(!m||!m.loadModule)return;cc=!cc;
        if(cc){m.loadModule('captions');var l=m.getOption('captions','tracklist');if(l&&l[0])m.setOption('captions','track',l[0]);}else m.unloadModule('captions');});
        btn('right:8px;top:8px',icon('M10 2h4l.5 3 2.5 1.4 2.8-1.1 2 3.5-2.3 1.9v2.6l2.3 1.9-2 3.5-2.8-1.1-2.5 1.4-.5 3h-4l-.5-3L7 17.600l-2.800 1.100-2-3.500 2.300-1.900v-2.600L2.200 8.800l2-3.500L7 6.400 9.500 5zM12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z'),function(){
        var c=document.getElementById('player-control-container');o.style.display='none';if(c)c.style.setProperty('display','block','important');
        setTimeout(function(){o.style.display='';if(c)c.style.removeProperty('display');},6000);});
        var mid='top:50%;transform:translate(-50%,-50%);';
        var pp=btn(mid+'left:50%;width:68px;height:68px',icon(PAUSE),function(){var v=V();if(v){if(v.paused)v.play();else v.pause();}},'b');
        btn(mid+'left:28%',icon('M6 6h2v12H6zM20 6v12l-10-6z'),function(){history.back();});
        btn(mid+'left:72%',icon('M16 6h2v12h-2zM4 6l10 6-10 6z'),function(){var m=M();if(m&&m.nextVideo)m.nextVideo();});
        var tm=btn('left:8px;bottom:18px;height:32px;padding:0 12px','0:00',function(){},'b');
        var rates=[1,1.25,1.5,2,0.5];var sp=btn('right:120px;bottom:18px;height:32px;width:44px','1x',function(){var v=V();if(v)v.playbackRate=rates[(rates.indexOf(v.playbackRate)+1)%rates.length];},'b');
        var qs=['hd1080','hd720','large','medium'],qn=['1080p','720p','480p','360p'],q=-1;
        btn('right:54px;bottom:18px;height:32px;width:60px','Auto',function(b){var m=M();if(!m||!m.setPlaybackQualityRange)return;q=(q+1)%4;m.setPlaybackQualityRange(qs[q],qs[q]);b.textContent=qn[q];},'b');
        btn('right:8px;bottom:14px',icon('M4 4h6v2H6v4H4zM14 4h6v6h-2V6h-4zM4 14h2v4h4v2H4zM18 14h2v6h-6v-2h4z'),function(){
        if(document.fullscreenElement)document.exitFullscreen();else if(o.parentNode)o.parentNode.requestFullscreen();});
        var bar=btn('left:8px;right:8px;bottom:0;height:14px','',function(){},'');var line=el('div'),fill=el('div');
        line.style.cssText='left:0;right:0;top:6px;height:3px;background:rgba(255,255,255,.3)';fill.style.cssText='left:0;top:0;height:3px;background:#f33';
        line.appendChild(fill);bar.appendChild(line);
        bar.onclick=function(e){e.stopPropagation();var v=V(),r=bar.getBoundingClientRect();if(v&&isFinite(v.duration))v.currentTime=v.duration*(e.clientX-r.left)/r.width;show();};
        o.onclick=function(e){e.stopPropagation();if(o.classList.contains('off'))show();else o.classList.add('off');};
        function f(n){n=Math.floor(n||0);var h=Math.floor(n/3600),m=Math.floor(n/60)%60,x=n%60;return (h?h+':'+(m<10?'0':''):'')+m+':'+(x<10?'0':'')+x;}
        var was;setInterval(function(){var v=V();if(location.pathname!=='/watch'||!v){o.remove();return;}
        var host=v.closest('.html5-video-player');if(!host)return;if(o.parentNode!==host){host.appendChild(o);show();}
        tm.textContent=f(v.currentTime)+' / '+f(v.duration);sp.textContent=v.playbackRate+'x';fill.style.width=(v.currentTime/v.duration*100||0)+'%';
        if(was!==v.paused){was=v.paused;pp.replaceChildren(icon(was?PLAY:PAUSE));show();}},400);})();
    """.trimIndent()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        root = FrameLayout(this).apply { fitsSystemWindows = true; setBackgroundColor(bg) }
        page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        web = makeWeb()
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)

        page.addView(web, LinearLayout.LayoutParams(-1, -1))
        root.addView(page)
        setContentView(root)

        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null)
            web.loadUrl("https://m.youtube.com")
    }

    private fun makeWeb(): WebView {
        val w = PlayWebView(this)
        w.setBackgroundColor(bg)
        w.settings.javaScriptEnabled = true
        w.settings.domStorageEnabled = true
        w.settings.mediaPlaybackRequiresUserGesture = false
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setCookie("https://m.youtube.com", "PREF=f6=400; domain=.youtube.com; path=/")

        w.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                val url = request.url.toString()
                return if (blocked.any { url.contains(it) })
                    WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                else null
            }
            override fun onPageFinished(view: WebView, url: String) {
                view.evaluateJavascript(adSkip, null)
                view.evaluateJavascript(theme, null)
                view.evaluateJavascript(player, null)
                sponsor(view, url)
            }
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (request.url.scheme != "meutube") return false
                minimize()
                return true
            }
            override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                // notun video khulle popup bondho
                if (view === web && url.contains("/watch")) closeMini()
                sponsor(view, url)
            }
        }
        w.webChromeClient = object : WebChromeClient() {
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
        return w
    }

    // SponsorBlock: sponsor, intro ongsho skip
    private fun sponsor(view: WebView, url: String) {
        if (!url.contains("/watch")) return
        val id = Uri.parse(url).getQueryParameter("v") ?: return
        if (!id.matches(Regex("[A-Za-z0-9_-]{11}"))) return
        Thread {
            try {
                val json = JSONArray(URL("https://sponsor.ajay.app/api/skipSegments?videoID=$id" +
                    "&categories=%5B%22sponsor%22,%22intro%22,%22selfpromo%22,%22interaction%22%5D").readText())
                val list = (0 until json.length()).joinToString(",") {
                    val g = json.getJSONObject(it).getJSONArray("segment")
                    "[${g.getDouble(0)},${g.getDouble(1)}]"
                }
                runOnUiThread { view.evaluateJavascript("window.__sb={id:'$id',s:[$list]};", null) }
            } catch (e: Exception) {
                // ei video-r kono segment nei
            }
        }.start()
    }

    private var mini: FrameLayout? = null
    private var miniWeb: WebView? = null

    // Video-r player-ke puro WebView jure dekhay
    private fun videoOnly(w: WebView, on: Boolean) {
        val css = "#player-container-id{position:fixed!important;inset:0!important;width:100vw!important;height:100vh!important;z-index:2147483600!important;background:#000}" +
            ".html5-video-player,.html5-video-container,video{width:100%!important;height:100%!important;top:0!important;left:0!important;object-fit:contain!important}" +
            ".mp,#player-control-container{display:none!important}"
        w.evaluateJavascript("(function(){var s=document.getElementById('mm');if(s)s.remove();" +
            "if($on){s=document.createElement('style');s.id='mm';s.textContent='$css';" +
            "document.documentElement.appendChild(s);}})();", null)
    }

    private fun minimize() {
        if (mini != null) return
        val playing = web
        page.removeView(playing)
        web = makeWeb()
        page.addView(web, LinearLayout.LayoutParams(-1, -1))
        web.loadUrl("https://m.youtube.com")

        val box = FrameLayout(this)
        box.elevation = 24f
        box.addView(playing, FrameLayout.LayoutParams(-1, -1))
        val touch = View(this)
        var dx = 0f
        var dy = 0f
        var moved = false
        touch.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { dx = box.translationX - e.rawX; dy = box.translationY - e.rawY; moved = false }
                MotionEvent.ACTION_MOVE -> {
                    val x = e.rawX + dx
                    val y = e.rawY + dy
                    if (Math.abs(x - box.translationX) + Math.abs(y - box.translationY) > 8) moved = true
                    box.translationX = x
                    box.translationY = y
                }
                MotionEvent.ACTION_UP -> if (!moved) expand()
            }
            true
        }
        box.addView(touch, FrameLayout.LayoutParams(-1, -1))
        val close = TextView(this)
        close.text = "✕"
        close.textSize = 18f
        close.gravity = Gravity.CENTER
        close.setTextColor(Color.WHITE)
        close.setBackgroundColor(Color.argb(150, 0, 0, 0))
        close.setOnClickListener { closeMini() }
        box.addView(close, FrameLayout.LayoutParams(dp(32), dp(32), Gravity.END or Gravity.TOP))
        root.addView(box, FrameLayout.LayoutParams(dp(240), dp(135), Gravity.END or Gravity.BOTTOM).apply {
            setMargins(0, 0, dp(12), dp(90))
        })
        mini = box
        miniWeb = playing
        videoOnly(playing, true)
    }

    private fun expand() {
        val box = mini ?: return
        val playing = miniWeb ?: return
        page.removeView(web)
        web.destroy()
        box.removeView(playing)
        root.removeView(box)
        mini = null
        miniWeb = null
        web = playing
        page.addView(web, LinearLayout.LayoutParams(-1, -1))
        videoOnly(web, false)
    }

    private fun closeMini() {
        val box = mini ?: return
        root.removeView(box)
        box.removeAllViews()
        miniWeb?.destroy()
        mini = null
        miniWeb = null
    }

    override fun onPictureInPictureModeChanged(inPip: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(inPip, newConfig)
        if (fullView == null && mini == null) videoOnly(web, inPip)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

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
        val watching = mini == null && web.url?.contains("/watch") == true
        if ((fullView != null || watching) && Build.VERSION.SDK_INT >= 26)
            enterPictureInPictureMode(PictureInPictureParams.Builder().build())
    }

    override fun onDestroy() {
        stopService(Intent(this, PlayService::class.java))
        closeMini()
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
        else if (mini == null && web.url?.contains("/watch") == true) minimize()
        else if (web.canGoBack()) web.goBack()
        else super.onBackPressed()
    }

}
