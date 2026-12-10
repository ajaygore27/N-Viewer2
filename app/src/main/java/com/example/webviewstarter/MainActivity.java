package com.example.webviewstarter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.Bitmap;
import android.net.Uri;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

public class MainActivity extends Activity {

    // Default start URL, used only on the very first launch.
    // After that the URL is stored in preferences and can be
    // changed at runtime by LONG-PRESSING the back button.
    private static final String DEFAULT_START_URL =
            "https://netmirror.plus/";

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_START_URL = "start_url";

    private WebView webView;
    private ProgressBar progressBar;

    /** Returns the currently configured start URL. */
    private String getStartUrl() {
        SharedPreferences prefs =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(KEY_START_URL, DEFAULT_START_URL);
    }

    /** Saves a new start URL so it survives app restarts. */
    private void setStartUrl(String url) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putString(KEY_START_URL, url)
                .apply();
    }

    /** Shows a dialog letting the user type any address. */
    private void showUrlDialog() {
        final EditText input = new EditText(this);
        input.setText(getStartUrl());
        input.setSelection(input.getText().length());
        input.setHint("https://example.com/");

        new AlertDialog.Builder(this)
                .setTitle("Change start address")
                .setView(input)
                .setPositiveButton("Load", (dialog, which) -> {
                    String url = input.getText().toString().trim();

                    if (url.isEmpty()) {
                        Toast.makeText(this, "Address is empty",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!url.startsWith("http://")
                            && !url.startsWith("https://")) {
                        url = "https://" + url;
                    }

                    setStartUrl(url);

                    if (webView != null) {
                        webView.loadUrl(url);
                    }

                    Toast.makeText(this, "Saved: " + url,
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout layout = new FrameLayout(this);

        webView = new WebView(this);
        progressBar = new ProgressBar(
                this, null,
                android.R.attr.progressBarStyleHorizontal
        );

        progressBar.setMax(100);

        layout.addView(webView,
                new FrameLayout.LayoutParams(-1, -1));

        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams(-1, 5);

        layout.addView(progressBar, params);

        setContentView(layout);

        // Cookie support
        CookieManager cookieManager =
                CookieManager.getInstance();

        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        // WebView settings
        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(true);
        settings.setSupportZoom(true);
        settings.setAllowFileAccess(false);

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onProgressChanged(
                    WebView view, int progress) {

                progressBar.setProgress(progress);

                progressBar.setVisibility(
                        progress >= 100 ? View.GONE : View.VISIBLE
                );
            }

            // Handle links requesting a new window.
            @Override
            public boolean onCreateWindow(
                    WebView view,
                    boolean isDialog,
                    boolean isUserGesture,
                    android.os.Message resultMsg) {

                if (!isUserGesture) {
                    return false;
                }

                WebView popupWebView = new WebView(MainActivity.this);

                popupWebView.getSettings().setJavaScriptEnabled(true);
                popupWebView.getSettings().setDomStorageEnabled(true);

                popupWebView.setWebViewClient(new WebViewClient() {

                    @Override
                    public boolean shouldOverrideUrlLoading(
                            WebView view,
                            WebResourceRequest request) {

                        Uri uri = request.getUrl();

                        if ("https".equalsIgnoreCase(uri.getScheme())
                                || "http".equalsIgnoreCase(uri.getScheme())) {

                            webView.loadUrl(uri.toString());
                        }

                        popupWebViewCleanup(view);
                        return true;
                    }
                });

                WebView.WebViewTransport transport =
                        (WebView.WebViewTransport) resultMsg.obj;

                transport.setWebView(popupWebView);
                resultMsg.sendToTarget();

                return true;
            }
        });

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    WebResourceRequest request) {

                String scheme = request.getUrl().getScheme();

                return !("https".equalsIgnoreCase(scheme)
                        || "http".equalsIgnoreCase(scheme));
            }

            @Override
            public void onPageStarted(
                    WebView view, String url, Bitmap favicon) {

                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(
                    WebView view, String url) {

                progressBar.setVisibility(View.GONE);
                CookieManager.getInstance().flush();
            }
        });

        if (savedInstanceState == null) {
            webView.loadUrl(getStartUrl());
        } else {
            webView.restoreState(savedInstanceState);
        }
    }

    // Long-press the back button to change the start address.
    @Override
    public boolean onKeyLongPress(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            showUrlDialog();
            return true;
        }
        return super.onKeyLongPress(keyCode, event);
    }

    private void popupWebViewCleanup(WebView view) {
        view.stopLoading();
        view.destroy();
    }

    @Override
    public void onBackPressed() {

        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        if (webView != null) {
            webView.saveState(outState);
        }

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {

        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
        }

        super.onDestroy();
    }
}
