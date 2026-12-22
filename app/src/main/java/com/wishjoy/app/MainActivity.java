package com.wishjoy.app;

import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.LinearLayout;
import android.widget.Toast;
import com.google.android.gms.ads.*;

public class MainActivity extends Activity {
    private WebView web;
    private AdView banner;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFF7F2);
        // keep content clear of the status and navigation bars
        root.setFitsSystemWindows(true);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.addJavascriptInterface(new Bridge(), "Android");
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));

        banner = new AdView(this);
        banner.setAdSize(AdSize.BANNER);
        banner.setAdUnitId(getString(R.string.banner_id));
        banner.setVisibility(View.GONE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(banner, lp);
        setContentView(root);

        new Thread(() -> {
            MobileAds.initialize(this, status -> {});
            runOnUiThread(() -> banner.loadAd(new AdRequest.Builder().build()));
        }).start();

        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.goBack()", handled -> {
            if (!"true".equals(handled)) finish();
        });
    }

    @Override protected void onPause() { web.evaluateJavascript("window.pauseSound&&pauseSound()", null); banner.pause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); web.evaluateJavascript("window.resumeSound&&resumeSound()", null); banner.resume(); }
    @Override protected void onDestroy() { banner.destroy(); web.destroy(); super.onDestroy(); }

    private void send(String text, String pkg) {
        Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text);
        if (pkg != null) {
            try {
                startActivity(i.setPackage(pkg));
                return;
            } catch (ActivityNotFoundException e) {
                i.setPackage(null);
            }
        }
        startActivity(Intent.createChooser(i, "Send your wish"));
    }

    class Bridge {
        @JavascriptInterface public void showAd(boolean on) {
            runOnUiThread(() -> banner.setVisibility(on ? View.VISIBLE : View.GONE));
        }
        @JavascriptInterface public void whatsapp(String text) { runOnUiThread(() -> send(text, "com.whatsapp")); }
        @JavascriptInterface public void share(String text) { runOnUiThread(() -> send(text, null)); }
        @JavascriptInterface public void copy(String text) {
            runOnUiThread(() -> {
                ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                        .setPrimaryClip(ClipData.newPlainText("wish", text));
                Toast.makeText(MainActivity.this, "Copied", Toast.LENGTH_SHORT).show();
            });
        }
    }
}
