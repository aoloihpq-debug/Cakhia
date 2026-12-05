package vn.cakhia.tv;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.media.AudioManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.graphics.Color;

public class MainActivity extends Activity {
    private static final String HOME = "https://cakhiazkk.cc/";
    private WebView webView;
    private FrameLayout root;
    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;
    private WebChromeClient chromeClient;
    private ProgressBar progress;
    private boolean videoFullscreen = false;
    private AudioManager audioManager;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refreshTask = new Runnable() {
        @Override public void run() {
            if (!videoFullscreen && webView != null && HOME.equals(webView.getUrl())) {
                webView.reload();
            }
            handler.postDelayed(this, 5 * 60 * 1000L);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        hideSystemUi();

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        webView = new WebView(this);
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        root.addView(webView, new FrameLayout.LayoutParams(-1, -1));
        root.addView(progress, new FrameLayout.LayoutParams(-1, 5));
        setContentView(root);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setFocusable(true);
        webView.setFocusableInTouchMode(true);
        webView.requestFocus(View.FOCUS_DOWN);
        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return false;
            }
            @Override public void onPageFinished(WebView view, String url) {
                progress.setVisibility(View.GONE);
                installTvPlayerMode(view);
            }
        });

        chromeClient = new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int value) {
                progress.setProgress(value);
                progress.setVisibility(value >= 100 ? View.GONE : View.VISIBLE);
            }
            @Override public void onShowCustomView(View view, CustomViewCallback callback) {
                if (customView != null) { callback.onCustomViewHidden(); return; }
                customView = view;
                customViewCallback = callback;
                videoFullscreen = true;
                requestAudioFocus();
                webView.setVisibility(View.GONE);
                progress.setVisibility(View.GONE);
                root.addView(customView, new FrameLayout.LayoutParams(-1, -1));
                hideSystemUi();
            }
            @Override public void onHideCustomView() {
                if (customView == null) return;
                root.removeView(customView);
                customView = null;
                videoFullscreen = false;
                abandonAudioFocus();
                webView.setVisibility(View.VISIBLE);
                if (customViewCallback != null) customViewCallback.onCustomViewHidden();
                customViewCallback = null;
                hideSystemUi();
            }
        };
        webView.setWebChromeClient(chromeClient);

        if (state == null) webView.loadUrl(HOME);
        else webView.restoreState(state);
        handler.postDelayed(refreshTask, 5 * 60 * 1000L);
    }


    private void requestAudioFocus() {
        if (audioManager == null) return;
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            android.media.AudioFocusRequest request =
                new android.media.AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setOnAudioFocusChangeListener(change -> { })
                    .build();
            audioManager.requestAudioFocus(request);
        } else {
            audioManager.requestAudioFocus(change -> { }, AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN);
        }
    }

    private void abandonAudioFocus() {
        if (audioManager != null) audioManager.abandonAudioFocus(null);
    }

    // TV layout is activated after the viewer starts a video: hide the chat column
    // where it can be identified safely, then let the player occupy the available width.
    private void installTvPlayerMode(WebView view) {
        String js = "(function(){"
          + "if(window.__cakhiaTvModeInstalled)return;window.__cakhiaTvModeInstalled=true;"
          + "function activate(v){"
          + "try{v.muted=false;v.defaultMuted=false;v.volume=1;}catch(e){}"
          + "var style=document.getElementById('cakhia-tv-player-style');"
          + "if(!style){style=document.createElement('style');style.id='cakhia-tv-player-style';"
          + "style.textContent='.cakhia-tv-hide-chat{display:none!important;visibility:hidden!important;width:0!important;max-width:0!important} .cakhia-tv-player{width:100%!important;max-width:100%!important;flex:1 1 100%!important}';"
          + "document.head.appendChild(style);}"
          + "var player=v;for(var i=0;i<6&&player.parentElement;i++){"
          + "var p=player.parentElement;var r=p.getBoundingClientRect();"
          + "if(r.width>innerWidth*.45&&r.height>innerHeight*.25){player=p;break;}player=p;}"
          + "player.classList.add('cakhia-tv-player');"
          + "var nodes=document.querySelectorAll('aside,[class*=chat],[id*=chat],iframe');"
          + "nodes.forEach(function(n){var t=(n.innerText||n.getAttribute('title')||'').toLowerCase();"
          + "var src=(n.getAttribute('src')||'').toLowerCase();"
          + "if((t.includes('tắt chat')||t==='chat'||src.includes('chat'))){"
          + "var box=n;for(var j=0;j<4&&box.parentElement;j++){var b=box.getBoundingClientRect();"
          + "if(b.height>innerHeight*.35&&b.width<innerWidth*.65)break;box=box.parentElement;}"
          + "box.classList.add('cakhia-tv-hide-chat');}});"
          + "}"
          + "document.addEventListener('play',function(e){if(e.target&&e.target.tagName==='VIDEO')activate(e.target);},true);"
          + "document.addEventListener('click',function(e){var v=e.target&&e.target.closest?e.target.closest('video'):null;"
          + "if(v){activate(v);try{if(v.requestFullscreen&&!document.fullscreenElement){var p=v.requestFullscreen();if(p&&p.catch)p.catch(function(){});}}catch(x){}}},true);"
          + "document.querySelectorAll('video').forEach(function(v){v.addEventListener('play',function(){activate(v);});});"
          + "})();";
        view.evaluateJavascript(js, null);
    }

    private void hideSystemUi() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() == KeyEvent.KEYCODE_MENU) {
            if (webView != null) webView.reload();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override public void onBackPressed() {
        if (customView != null) {
            chromeClient.onHideCustomView();
        } else if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (webView != null) webView.saveState(out);
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(refreshTask);
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
