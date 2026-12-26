package uk.reuben.wouldyourather;

import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.*;

public class Main extends Activity {
    private WebView web;
    private static final String BASE = "https://wouldurather.org/";
    private FrameLayout root;
    private View custom;
    private WebChromeClient.CustomViewCallback callback;
    private LinearLayout error;

    private void showError(String reason) {
        if (isFinishing() || isDestroyed()) return;
        if (custom != null) callback.onCustomViewHidden();
        ((TextView)error.getChildAt(0)).setText(reason);
        web.setVisibility(View.INVISIBLE);
        error.setVisibility(View.VISIBLE);
    }

    @Override public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        web = new WebView(this);
        web.setBackgroundColor(0xff111111);
        root = new FrameLayout(this);
        root.setBackgroundColor(0xff111111);
        root.addView(web);
        error = new LinearLayout(this);
        error.setOrientation(LinearLayout.VERTICAL);
        error.setGravity(Gravity.CENTER);
        TextView message = new TextView(this);
        message.setTextSize(18);
        message.setGravity(Gravity.CENTER);
        message.setPadding(48,48,48,48);
        error.addView(message);
        Button retry = new Button(this);
        retry.setText("Try again");
        retry.setOnClickListener(v -> {
            error.setVisibility(View.GONE);
            web.setVisibility(View.VISIBLE);
            web.loadUrl(BASE);
        });
        error.addView(retry);
        error.setVisibility(View.GONE);
        root.addView(error);
        setContentView(root);
        if (android.os.Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener((view,insets) -> {
                android.graphics.Insets pad = insets.getInsets(WindowInsets.Type.systemBars() |
                    WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(pad.left,pad.top,pad.right,pad.bottom);
                return insets;
            });
        }
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View view, CustomViewCallback cb) {
                if (custom != null) { cb.onCustomViewHidden(); return; }
                custom = view;
                callback = cb;
                root.addView(view);
                root.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            }
            @Override public void onHideCustomView() {
                if (custom == null) return;
                root.removeView(custom);
                custom = null;
                callback = null;
                root.setSystemUiVisibility(0);
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                return !req.getUrl().toString().startsWith(BASE);
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) showError("Can’t connect to wouldurather.org. Check your connection and try again.");
            }
            @Override public void onReceivedHttpError(WebView view, WebResourceRequest req, WebResourceResponse res) {
                if (req.isForMainFrame()) showError("Would You Rather is temporarily unavailable.");
            }
            @Override public void onReceivedSslError(WebView view, SslErrorHandler handler, android.net.http.SslError err) {
                handler.cancel();
                showError("Couldn’t verify the secure connection to wouldurather.org.");
            }
        });
        web.loadUrl(BASE);
    }
    @Override public void onBackPressed() {
        if (custom != null) { callback.onCustomViewHidden(); return; }
        if (error.getVisibility() == View.VISIBLE) { finish(); return; }
        web.evaluateJavascript("(()=>{const d=document.querySelector('dialog[open]');if(d)d.close();else if(!document.querySelector('#game').hidden)document.querySelector('#home').click();else return false;return true})()",
            result -> { if (!"true".equals(result)) finish(); });
    }
    @Override public void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
