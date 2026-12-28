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
import android.graphics.Outline
import android.graphics.drawable.GradientDrawable
import android.util.Rational
import android.view.ViewOutlineProvider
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
    private lateinit var page: FrameLayout
    private lateinit var webBox: FrameLayout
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
        +'.mt-b div{flex:1;min-width:0;height:52px;display:flex;flex-direction:column;align-items:center;justify-content:center;border-radius:28px;font-size:11px;line-height:14px;transition:background .25s}'
        +'.mt-b svg{width:24px;height:24px;fill:currentColor;margin-bottom:2px}'
        +'ytm-chip-cloud-chip-renderer .chip-container{border-radius:20px!important}'
        +'.mt-b div.on{background:rgba(255,255,255,.2);color:#ff4d5a;box-shadow:inset 0 1px 1px rgba(255,255,255,.4)}';
        document.documentElement.appendChild(s);
        var top=el('div','mt-g mt-t'),i=el('input');i.type='search';i.placeholder='Search';
        i.onkeydown=function(e){if(e.key==='Enter'&&i.value.trim()){i.blur();location.href='/results?search_query='+encodeURIComponent(i.value.trim());}};
        top.appendChild(el('span','','\u25B6 MeuTube'));top.appendChild(i);
        var so=false,bar=el('div','mt-g mt-b'),tabs=[['Home','/','M12 3l9 8h-3v10h-4v-6h-4v6H6V11H3z'],
        ['Shorts','/shorts','M5 3h14v18H5zM10 8v8l6-4z'],
        ['Search','/results','M10 3a7 7 0 1 0 4.2 12.6l5 5 1.4-1.4-5-5A7 7 0 0 0 10 3zm0 2a5 5 0 1 1 0 10 5 5 0 0 1 0-10z'],
        ['You','/feed/library','M12 3a5 5 0 1 0 0 10 5 5 0 0 0 0-10zM4 21c0-4 4-6 8-6s8 2 8 6z']];
        tabs.forEach(function(t){var d=el('div'),n='http://www.w3.org/2000/svg',g=document.createElementNS(n,'svg'),q=document.createElementNS(n,'path');
        g.setAttribute('viewBox','0 0 24 24');q.setAttribute('d',t[2]);q.setAttribute('fill-rule','evenodd');g.appendChild(q);
        d.appendChild(g);d.appendChild(el('span','',t[0]));d.onclick=function(){if(t[1]==='/results'){so=true;tick();i.focus();}else location.href=t[1];};t[2]=d;bar.appendChild(d);});
        document.body.appendChild(top);document.body.appendChild(bar);
        var css=el('style');css.textContent='.mt-s{width:36px;height:36px;border:0;border-radius:18px;background:rgba(0,0,0,.28);color:#fff;font-size:18px}'
        +'.mt-p{position:fixed;left:12px;right:12px;top:68px;z-index:2147483001;display:none;padding:8px;border-radius:24px;background:rgba(28,28,32,.97);border:1px solid rgba(255,255,255,.2);color:#fff;font:600 15px sans-serif}'
        +'.mt-p div{padding:14px 12px;display:flex;justify-content:space-between}'
        +'html.mt-ns ytm-reel-shelf-renderer,html.mt-ns ytm-rich-section-renderer:has(a[href^="/shorts"]){display:none!important}';
        document.documentElement.appendChild(css);
        function get(k){return localStorage.getItem(k)||'';}
        var pn=el('div','mt-p'),mins=[0,15,30,60];
        function row(name,value,fn){var r=el('div'),b=el('span','',value());r.appendChild(el('span','',name));r.appendChild(b);
        r.onclick=function(){fn();b.textContent=value();};pn.appendChild(r);return function(){b.textContent=value();};}
        function flip(k){localStorage.setItem(k,get(k)==='1'?'':'1');}
        var sleepRow=row('Sleep timer',function(){var l=+get('mt-sleep')-Date.now();return l>0?Math.ceil(l/60000)+' min':'Off';},function(){
        var l=(+get('mt-sleep')-Date.now())/60000,n=0;for(var j=1;j<mins.length;j++){if(mins[j]>l+0.5){n=mins[j];break;}}
        localStorage.setItem('mt-sleep',n?Date.now()+n*60000:'');});
        row('Loop video',function(){return get('mt-loop')?'On':'Off';},function(){flip('mt-loop');});
        row('Hide Shorts',function(){return get('mt-noshorts')?'On':'Off';},function(){flip('mt-noshorts');});
        row('Picture-in-picture',function(){return get('mt-nopip')?'Off':'On';},function(){flip('mt-nopip');location.href='meutube://pip-'+(get('mt-nopip')?'off':'on');});
        var gear=el('button','mt-s','\u2699');gear.onclick=function(){sleepRow();pn.style.display=pn.style.display==='block'?'none':'block';};
        top.appendChild(gear);document.body.appendChild(pn);
        setInterval(function(){var v=document.querySelector('video'),e=+get('mt-sleep');
        if(v){v.loop=!!get('mt-loop')&&!document.querySelector('.ad-showing');if(e&&Date.now()>e&&Date.now()<e+10000)v.pause();}
        var ns=!!get('mt-noshorts');document.documentElement.classList.toggle('mt-ns',ns);tabs[1][2].style.display=ns?'none':'';
        if(top.style.display==='none')pn.style.display='none';},500);
        function tick(){var p=location.pathname,w=p.indexOf('/watch')===0,h=p.indexOf('/shorts')===0;
        top.style.display=(w||(h&&!so))?'none':'flex';if(p!=='/'&&!h)so=false;i.style.visibility=(so||p==='/results')?'visible':'hidden';bar.style.display=w?'none':'flex';
        document.documentElement.classList.toggle('mt-top',!(w||h));
        tabs.forEach(function(t){t[2].className=(t[1]==='/'?p==='/':p.indexOf(t[1])===0)?'on':'';});}
        tick();setInterval(tick,400);
        var moved=null;setInterval(function(){
        var app=document.querySelector('ytm-app'),c=document.getElementById('player-container-id');
        if(location.pathname!=='/watch'){if(moved){moved.style.marginTop='';if(c)c.style.top='';moved=null;}return;}
        if(!app||!c||document.getElementById('mm'))return;
        var y=c.getBoundingClientRect().top;
        if(!moved&&window.scrollY===0&&y>20&&y<100){app.style.marginTop='-'+y+'px';moved=app;}
        if(moved&&getComputedStyle(c).position==='fixed')c.style.top='0px';},400);})();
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
        page = FrameLayout(this)
        web = makeWeb()
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)

        webBox = boxFor(web)
        page.addView(webBox, fullParams())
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
                when (request.url.host) {
                    "mini" -> minimize()
                    "pip-on" -> getPreferences(MODE_PRIVATE).edit().putBoolean("pip", true).apply()
                    "pip-off" -> getPreferences(MODE_PRIVATE).edit().putBoolean("pip", false).apply()
                }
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

    // Protiti WebView nijer box-e thake; box theke kokhono khola hoy na, tai video thame na
    private var mini: FrameLayout? = null
    private var miniWeb: WebView? = null
    private val miniControls = mutableListOf<View>()

    private fun boxFor(w: WebView) = FrameLayout(this).apply { addView(w, FrameLayout.LayoutParams(-1, -1)) }

    private fun fullParams() = FrameLayout.LayoutParams(-1, -1)

    // Nicher bar-er thik upore chhoto player
    private fun miniParams() = FrameLayout.LayoutParams(dp(256), dp(144), Gravity.END or Gravity.BOTTOM).apply {
        setMargins(0, 0, dp(12), dp(88))
    }

    // Akar bodlanor somoy video nije theme gele abar chalay (2 second porjonto)
    private fun keepPlaying(w: WebView) {
        w.evaluateJavascript("(function(){var v=document.querySelector('video');if(!v||v.paused)return;" +
            "clearInterval(window.__kt);var end=Date.now()+2000;window.__kt=setInterval(function(){" +
            "if(Date.now()>end||v.ended){clearInterval(window.__kt);return;}if(v.paused)v.play();},150);})();", null)
    }

    // Video-r player-ke puro WebView jure dekhay
    private fun videoOnly(w: WebView, on: Boolean) {
        val css = "#player-container-id{position:fixed!important;inset:0!important;width:100vw!important;height:100vh!important;z-index:2147483600!important;background:#000}" +
            ".html5-video-player,.html5-video-container,video{width:100%!important;height:100%!important;top:0!important;left:0!important;object-fit:contain!important}" +
            ".mp,#player-control-container{display:none!important}"
        w.evaluateJavascript("(function(){var s=document.getElementById('mm');if(s)s.remove();" +
            "if($on){s=document.createElement('style');s.id='mm';s.textContent='$css';" +
            "document.documentElement.appendChild(s);}})();", null)
    }

    private fun miniButton(label: String, gravity: Int, click: (TextView) -> Unit): TextView {
        val b = TextView(this)
        b.text = label
        b.textSize = 15f
        b.gravity = Gravity.CENTER
        b.setTextColor(Color.WHITE)
        b.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.argb(150, 20, 20, 20))
            setStroke(dp(1), Color.argb(70, 255, 255, 255))
        }
        b.setOnClickListener { click(b) }
        b.layoutParams = FrameLayout.LayoutParams(dp(34), dp(34), gravity).apply { setMargins(dp(6), dp(6), dp(6), dp(6)) }
        return b
    }

    private fun minimize() {
        if (mini != null) return
        val playing = web
        val box = webBox
        keepPlaying(playing)
        videoOnly(playing, true)

        web = makeWeb()
        webBox = boxFor(web)
        page.addView(webBox, 0, fullParams())
        web.loadUrl("https://m.youtube.com")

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
        val close = miniButton("✕", Gravity.END or Gravity.TOP) { closeMini() }
        val toggle = miniButton("❚❚", Gravity.START or Gravity.BOTTOM) { b ->
            playing.evaluateJavascript("(function(){clearInterval(window.__kt);var v=document.querySelector('video');" +
                "if(!v)return false;if(v.paused){v.play();return false;}v.pause();return true;})();") { paused ->
                b.text = if (paused == "true") "▶" else "❚❚"
            }
        }
        miniControls.clear()
        miniControls.addAll(listOf(touch, close, toggle))
        box.addView(touch, FrameLayout.LayoutParams(-1, -1))
        box.addView(close)
        box.addView(toggle)

        box.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, dp(18).toFloat())
            }
        }
        box.elevation = dp(12).toFloat()
        box.clipToOutline = true
        box.layoutParams = miniParams()
        mini = box
        miniWeb = playing
    }

    // PiP-er jonno popup-ke puro screen kora, pore abar chhoto kora
    private fun fillScreen(box: FrameLayout, on: Boolean) {
        miniControls.forEach { it.visibility = if (on) View.GONE else View.VISIBLE }
        box.clipToOutline = !on
        box.translationX = 0f
        box.translationY = 0f
        box.layoutParams = if (on) fullParams() else miniParams()
    }

    private fun expand() {
        val box = mini ?: return
        val playing = miniWeb ?: return
        keepPlaying(playing)
        page.removeView(webBox)
        webBox.removeAllViews()
        web.destroy()
        miniControls.forEach { box.removeView(it) }
        miniControls.clear()
        box.clipToOutline = false
        box.elevation = 0f
        box.translationX = 0f
        box.translationY = 0f
        box.layoutParams = fullParams()
        mini = null
        miniWeb = null
        web = playing
        webBox = box
        videoOnly(web, false)
    }

    private fun closeMini() {
        val box = mini ?: return
        page.removeView(box)
        box.removeAllViews()
        miniControls.clear()
        miniWeb?.destroy()
        mini = null
        miniWeb = null
    }

    override fun onPictureInPictureModeChanged(inPip: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(inPip, newConfig)
        val box = mini
        val playing = miniWeb ?: web
        keepPlaying(playing)
        if (box != null) fillScreen(box, inPip)
        else if (fullView == null) videoOnly(web, inPip)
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

    // Video ba popup cholar somoy Home chaple system-er chhoto window (PiP)
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT < 26) return
        if (!getPreferences(MODE_PRIVATE).getBoolean("pip", true)) return
        val box = mini
        val watching = box == null && web.url?.contains("/watch") == true
        if (fullView == null && box == null && !watching) return
        keepPlaying(miniWeb ?: web)
        if (box != null) fillScreen(box, true)
        val entered = try {
            enterPictureInPictureMode(PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9)).build())
        } catch (e: IllegalStateException) {
            false
        }
        if (!entered && box != null) fillScreen(box, false)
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
