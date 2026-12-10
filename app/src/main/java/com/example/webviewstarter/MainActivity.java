package com.example.webviewstarter;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ProgressBar;

public class MainActivity extends Activity {

    private WebView webView;
    private ProgressBar progressBar;
    private ImageButton settingsButton;

    // Keeps track of the URL currently loaded, so we can
    // detect a change made in Settings and reload.
    private String currentUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        currentUrl = UrlStore.getStartUrl(this);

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

        // Small gear button, top-right corner, opens Settings.
        settingsButton = new ImageButton(this);
        settingsButton.setImageResource(
                android.R.drawable.ic_menu_preferences);
        settingsButton.setBackgroundColor(Color.TRANSPARENT);

        int margin = (int) (12
                * getResources().getDisplayMetrics().density + 0.5f);

        FrameLayout.LayoutParams buttonParams =
                new FrameLayout.LayoutParams(-2, -2,
                        Gravity.TOP | Gravity.END);

        buttonParams.setMargins(margin, margin, margin, margin);

        layout.addView(settingsButton, buttonParams);

        settingsButton.setOnClickListener(v ->
                startActivity(new Intent(
                        MainActivity.this, SettingsActivity.class)));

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
            webView.loadUrl(currentUrl);
        } else {
            webView.restoreState(savedInstanceState);
        }
    }

    // Coming back from Settings: reload only if the URL changed.
    @Override
    protected void onResume() {
        super.onResume();

        String url = UrlStore.getStartUrl(this);

        if (webView != null && !url.equals(currentUrl)) {
            currentUrl = url;
            webView.loadUrl(url);
        }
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
