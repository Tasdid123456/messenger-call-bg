package com.rocky.messengerbg;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private static final String HOME_URL = "https://www.messenger.com/";
    private static final int REQ_MEDIA = 101;
    private WebView webView;

    private static final String CALL_BG_JS =
            "(() => {"
            + "if (window.top !== window || window.__rockyCallBackgroundReady) return;"
            + "if (!/(^|\\.)messenger\\.com$/i.test(location.hostname)) return;"
            + "window.__rockyCallBackgroundReady = true;"
            + "const BTN_ID='rocky-call-bg-edit-btn', STYLE_ID='rocky-call-bg-edit-style';"
            + "const originals=new Map(); let autoEnabled=true, manualOff=false, scanQueued=false, scanTimer=0, wasActive=false;"
            + "const style=document.createElement('style'); style.id=STYLE_ID;"
            + "style.textContent=`#${BTN_ID}{position:fixed!important;right:18px!important;bottom:92px!important;z-index:2147483647!important;padding:10px 18px!important;border:1px solid #4df39a!important;border-radius:999px!important;background:#07130c!important;color:#eafff3!important;font:700 12px/1 Arial,sans-serif!important;box-shadow:0 0 12px #19d45a!important;cursor:pointer!important}.rocky-call-bg-active{background-size:cover!important;background-position:center!important;background-repeat:no-repeat!important}.rocky-call-bg-active video{opacity:0!important;}`;"
            + "(document.head||document.documentElement).appendChild(style);"
            + "const btn=document.createElement('button'); btn.id=BTN_ID; btn.type='button'; btn.textContent='AUTO ON'; btn.style.display='none';"
            + "const activeMode=()=>autoEnabled&&!manualOff;"
            + "const burst=()=>{let p=0;clearInterval(scanTimer);scanTimer=setInterval(()=>{if(!activeMode()||p++>=25){clearInterval(scanTimer);return;}applyBg();},650);};"
            + "btn.addEventListener('click',()=>{if(activeMode()){manualOff=true;autoEnabled=false;clearInterval(scanTimer);restoreBg();btn.textContent='EDIT';}else{manualOff=false;autoEnabled=true;applyBg();burst();btn.textContent='AUTO ON';}});"
            + "document.documentElement.appendChild(btn);"
            + "const vis=el=>{const r=el.getBoundingClientRect();return r.width>=22&&r.height>=22&&r.bottom>0&&r.right>0&&r.top<innerHeight&&r.left<innerWidth;};"
            + "const tileOk=el=>{const r=el.getBoundingClientRect();return r.width>=24&&r.height>=24;};"
            + "function tileOf(m){let n=m&&m.parentElement;for(let i=0;i<14&&n&&n!==document.body&&n!==document.documentElement;i++,n=n.parentElement){if(!tileOk(n))continue;const r=n.getBoundingClientRect(),ratio=r.width/Math.max(1,r.height);if(ratio>.3&&ratio<3.5)return n;}return null;}"
            + "function urlOf(el){for(const raw of [el.currentSrc,el.src,el.getAttribute('src'),el.getAttribute('data-src'),el.getAttribute('poster')]){const s=(raw||'').trim();if(!s||/^(data:image\\/svg|blob:)/i.test(s))continue;if(/emoji|blank|placeholder|messenger_logo|favicon|static\\.xx/i.test(s))continue;if(/^(https?:|\\/|data:image)/i.test(s))return s;}return '';}"
            + "function callActive(){const t=(document.body?.innerText||'').toLowerCase();return /participants|people in call|leave call|end call|call controls|কলের সদস্য/.test(t)||[...document.querySelectorAll('video')].some(vis)||[...document.querySelectorAll('img')].some(i=>vis(i)&&tileOf(i));}"
            + "function saveOrig(t){if(originals.has(t))return;originals.set(t,{bg:t.style.backgroundImage,sz:t.style.backgroundSize,pos:t.style.backgroundPosition,rep:t.style.backgroundRepeat,had:t.classList.contains('rocky-call-bg-active')});}"
            + "function applyBg(){const best=new Map();for(const el of document.querySelectorAll('img,video[poster]')){const u=urlOf(el),t=tileOf(el);if(!u||!t)continue;const r=el.getBoundingClientRect();if(r.width<18||r.height<18)continue;const a=r.width*r.height,p=best.get(t);if(!p||a>p.a)best.set(t,{u,a});}for(const [t,it] of best){if(!t.isConnected)continue;saveOrig(t);t.classList.add('rocky-call-bg-active');t.style.backgroundImage=`url(\"${it.u.replace(/\"/g,'%22')}\")`;t.style.backgroundSize='cover';t.style.backgroundPosition='center';t.style.backgroundRepeat='no-repeat';}}"
            + "function restoreBg(){for(const [t,o] of originals){if(!t?.isConnected)continue;t.style.backgroundImage=o.bg;t.style.backgroundSize=o.sz;t.style.backgroundPosition=o.pos;t.style.backgroundRepeat=o.rep;if(!o.had)t.classList.remove('rocky-call-bg-active');}originals.clear();}"
            + "function upd(){const act=callActive();btn.style.display=act?'block':'none';if(act&&!wasActive){manualOff=false;autoEnabled=true;applyBg();burst();btn.textContent='AUTO ON';}else if(act&&activeMode()){applyBg();}else if(!act&&wasActive){clearInterval(scanTimer);restoreBg();btn.textContent='EDIT';}wasActive=act;}"
            + "const obs=new MutationObserver(()=>{if(scanQueued)return;scanQueued=true;requestAnimationFrame(()=>{scanQueued=false;upd();});});"
            + "obs.observe(document.documentElement,{childList:true,subtree:true,attributes:true,attributeFilter:['src','poster','class','style']});upd();"
            + "})();";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ensurePermissions();

        webView = findViewById(R.id.messengerWebView);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        CookieManager.getInstance().setAcceptCookie(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
                boolean allowed = host.equals("messenger.com") || host.endsWith(".messenger.com")
                        || host.equals("m.me") || host.endsWith(".m.me")
                        || host.equals("facebook.com") || host.endsWith(".facebook.com");
                if (!allowed) {
                    view.loadUrl(HOME_URL);
                    return true;
                }
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                view.evaluateJavascript(CALL_BG_JS, null);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(() -> request.grant(request.getResources()));
            }
        });

        webView.loadUrl(HOME_URL);
    }

    private void ensurePermissions() {
        String[] perms = {Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO};
        boolean need = false;
        for (String p : perms) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                need = true;
                break;
            }
        }
        if (need) {
            ActivityCompat.requestPermissions(this, perms, REQ_MEDIA);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
