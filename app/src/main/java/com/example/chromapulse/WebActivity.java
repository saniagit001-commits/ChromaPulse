package com.example.chromapulse;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class WebActivity extends AppCompatActivity {

    // Change this to your own website if you have one
    private static final String HOME = "https://en.wikipedia.org/wiki/Stroop_effect";

    private WebView web;
    private EditText etUrl;
    private ProgressBar bar;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web);
        setTitle("Mini Browser");

        web = findViewById(R.id.webView);
        etUrl = findViewById(R.id.etUrl);
        bar = findViewById(R.id.webProgress);
        Button go = findViewById(R.id.btnGo);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);

        // WebViewClient keeps links inside the app instead of opening Chrome
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView v, String url, Bitmap icon) {
                etUrl.setText(url);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView v, int p) {
                bar.setProgress(p);
                bar.setVisibility(p < 100 ? View.VISIBLE : View.GONE);
            }
        });

        go.setOnClickListener(v -> openTyped());
        etUrl.setOnEditorActionListener((v, actionId, e) -> {
            if (actionId == EditorInfo.IME_ACTION_GO
                    || (e != null && e.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                openTyped();
                return true;
            }
            return false;
        });

        // Back button goes to the previous web page first
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (web.canGoBack()) {
                    web.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        web.loadUrl(HOME);
    }

    private void openTyped() {
        String t = etUrl.getText().toString().trim();
        if (t.isEmpty()) return;
        if (t.contains(" ") || !t.contains(".")) {
            t = "https://www.google.com/search?q=" + Uri.encode(t);
        } else if (!t.startsWith("http")) {
            t = "https://" + t;
        }
        web.loadUrl(t);
    }
}