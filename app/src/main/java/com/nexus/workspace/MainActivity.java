package com.nexus.workspace;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.content.SharedPreferences;

public class MainActivity extends Activity {
    private WebView web;
    private SharedPreferences prefs;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(android.graphics.Color.rgb(7,7,11));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(7,7,11));
        prefs = getSharedPreferences("nexus", MODE_PRIVATE);
        web = new WebView(this);
        web.setBackgroundColor(android.graphics.Color.rgb(7,7,11));
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "NexusNative");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
    private class Bridge {
        @JavascriptInterface public void save(String key, String value) { prefs.edit().putString(key, value).apply(); }
        @JavascriptInterface public String load(String key) { return prefs.getString(key, ""); }
        @JavascriptInterface public void remove(String key) { prefs.edit().remove(key).apply(); }
    }
    @Override public void onBackPressed() { if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed(); }
}
