package com.ihab.albankheir;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import org.json.JSONObject;

/** Full-screen WebView around the ألبان الخير web app (served from GitHub Pages, so it updates by itself). */
public class MainActivity extends Activity {
    private static final String HOME = "https://ihabali300-png.github.io/alban-elkheir/";
    private static final int PICK_CONTACT = 41;
    private WebView web;
    private volatile String curUrl = "";

    /** Bridge used by the page: window.KheirApp.pickContact() → opens the phone's contacts. */
    public class Bridge {
        @JavascriptInterface public void pickContact() {
            runOnUiThread(() -> {
                try {
                    Intent i = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
                    startActivityForResult(i, PICK_CONTACT);
                } catch (Exception e) { send(null, null); }
            });
        }
        @JavascriptInterface public boolean hasContacts() { return true; }
        /** المفتاح السري للشيت — بيتدّي بس لصفحة التطبيق نفسها. */
        @JavascriptInterface public String getKey() { return curUrl.startsWith(HOME) ? BuildConfig.API_KEY : ""; }
        @JavascriptInterface public void setDayEnd(int h, int m) {
            DayEnd.prefs(MainActivity.this).edit().putInt("h", h).putInt("m", m).apply();
            DayEnd.schedule(MainActivity.this);
        }
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setUserAgentString(s.getUserAgentString() + " KheirApk");
        web.addJavascriptInterface(new Bridge(), "KheirApp");
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView v, String url, android.graphics.Bitmap f) { curUrl = url == null ? "" : url; }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if ("ihabali300-png.github.io".equals(u.getHost())) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (ActivityNotFoundException e) { }
                return true;
            }
        });
        if (saved != null) web.restoreState(saved); else web.loadUrl(getIntent().getBooleanExtra("closeday", false) ? HOME + "?closeday=1" : HOME);
        if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 5);
        DayEnd.schedule(this);
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        if (i != null && i.getBooleanExtra("closeday", false) && web != null)
            web.evaluateJavascript("window.openCloseDay && openCloseDay(true)", null);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != PICK_CONTACT) return;
        if (res != RESULT_OK || data == null || data.getData() == null) { send(null, null); return; }
        String name = null, phone = null;
        try (Cursor c = getContentResolver().query(data.getData(), new String[]{
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER }, null, null, null)) {
            if (c != null && c.moveToFirst()) { name = c.getString(0); phone = c.getString(1); }
        } catch (Exception e) { }
        send(name, phone);
    }

    private void send(String name, String phone) {
        try {
            JSONObject o = new JSONObject();
            o.put("name", name == null ? "" : name);
            o.put("phone", phone == null ? "" : phone);
            final String js = "window.onContactPicked && window.onContactPicked(" + o.toString() + ")";
            runOnUiThread(() -> web.evaluateJavascript(js, null));
        } catch (Exception e) { }
    }

    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); web.saveState(out); }

    @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }
}
