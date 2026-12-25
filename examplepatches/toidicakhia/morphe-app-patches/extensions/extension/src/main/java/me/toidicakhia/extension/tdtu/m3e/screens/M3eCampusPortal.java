package me.toidicakhia.extension.tdtu.m3e.screens;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Themed in-app portal WebView sub-screen. */
final class M3eCampusPortal {
    private final M3eCampusScreen self;

    M3eCampusPortal(M3eCampusScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 8: Themed In-App Portal WebView
    // -------------------------------------------------------------------------

    @SuppressLint("SetJavaScriptEnabled")
    void renderWebViewSubScreen() {
        if (self.subContainer == null) {
            return;
        }
        destroyWebView();
        self.subContainer.removeAllViews();
        self.subContainer.setBackgroundColor(self.scheme.background);

        final LinearLayout shell = M3eComponents.col(self.activity);
        final boolean[] webErrorShown = new boolean[]{false};
        final String[] webErrorMsg = new String[]{TdtuM3eStrings.get("error_network")};
        final Runnable showWebError = new Runnable() {
            @Override
            public void run() {
                if (webErrorShown[0]) {
                    return;
                }
                webErrorShown[0] = true;
                if (self.webProgress != null) {
                    self.webProgress.setVisibility(View.GONE);
                }
                LinearLayout errBox = M3eComponents.col(self.activity);
                int p = M3eComponents.dp(self.activity, 16);
                errBox.setPadding(p, p, p, p);
                errBox.addView(self.uiBuilders.buildErrorState(webErrorMsg[0], new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        renderWebViewSubScreen();
                    }
                }));
                TextView ext = self.uiBuilders.createPillBtn(
                        TdtuM3eStrings.get("open_browser"),
                        self.scheme.secondaryContainer,
                        self.scheme.onSecondaryContainer,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                self.uiBuilders.openExternalBrowser(self.webUrl);
                            }
                        });
                errBox.addView(ext, M3eComponents.marginLp(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, M3eComponents.dp(self.activity, 12), 0, 0));
                errBox.setGravity(Gravity.CENTER_HORIZONTAL);
                shell.addView(errBox, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            }
        };
        shell.setPadding(0, self.topInsetPx, 0, self.rawBottomInsetPx);

        LinearLayout topBar = M3eComponents.hRow(self.activity);
        self.webTopBar = topBar;
        topBar.setBackgroundColor(self.scheme.surfaceContainerLow);
        topBar.setPadding(M3eComponents.dp(self.activity, 6), M3eComponents.dp(self.activity, 6),
                M3eComponents.dp(self.activity, 6), M3eComponents.dp(self.activity, 6));
        self.webBackBtn = self.uiBuilders.createHeaderIconBtn(M3eIcons.Icon.BACK, TdtuM3eStrings.get("back"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        self.backFromToolbar();
                    }
                });
        topBar.addView(self.webBackBtn);

        TextView titleTv = M3eTypography.text(self.activity, self.webTitle, M3eTypography.Role.TITLE_MEDIUM, self.scheme.onSurface);
        self.webTitleTv = titleTv;
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        topBar.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        self.webExtBtn = self.uiBuilders.createHeaderIconBtn(M3eIcons.Icon.EXTERNAL, TdtuM3eStrings.get("open_browser"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        self.uiBuilders.openExternalBrowser(self.webUrl);
                    }
                });
        topBar.addView(self.webExtBtn);
        shell.addView(topBar, M3eComponents.matchWrap());

        self.webProgress = new M3eComponents.WavyProgressView(self.activity, M3eComponents.WavyProgressView.Mode.LINEAR);
        self.webProgress.applyScheme(self.scheme);
        self.webProgress.setThicknessDp(3f);
        self.webProgress.setAmplitudeDp(2f);
        self.webProgress.setIndeterminate(true);
        shell.addView(self.webProgress, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, M3eComponents.dp(self.activity, 12)));

        if (!M3eScreenKit.isAllowedTdtuPortalUrl(self.webUrl)) {
            if (M3eScreenKit.isSafeHttpUrl(self.webUrl)) {
                self.uiBuilders.openExternalBrowser(self.webUrl);
            }
            shell.addView(self.uiBuilders.buildErrorState(TdtuM3eStrings.get("error_generic"), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    self.uiBuilders.openExternalBrowser(self.webUrl);
                }
            }));
            self.subContainer.addView(shell, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return;
        }

        try {
            self.portalWebView = new WebView(self.activity);
            WebSettings settings = self.portalWebView.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setAllowFileAccessFromFileURLs(false);
            settings.setAllowUniversalAccessFromFileURLs(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            }
            settings.setBuiltInZoomControls(true);
            settings.setDisplayZoomControls(false);
            settings.setUseWideViewPort(true);
            settings.setLoadWithOverviewMode(true);
            self.portalWebView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    String target = (request != null && request.getUrl() != null)
                            ? request.getUrl().toString() : null;
                    return handlePortalNavigation(target);
                }

                @Override
                @SuppressWarnings("deprecation")
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    return handlePortalNavigation(url);
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    if (self.webProgress != null) {
                        self.webProgress.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                    if ((request != null && !request.isForMainFrame()) || webErrorShown[0]
                            || view == null || self.portalWebView != view || self.mode != M3eCampusScreen.MODE_WEBVIEW) {
                        return;
                    }
                    view.setVisibility(View.GONE);
                    webErrorMsg[0] = TdtuM3eStrings.get("error_network");
                    showWebError.run();
                }

                @Override
                @TargetApi(Build.VERSION_CODES.O)
                public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                    if (self.webProgress != null) {
                        self.webProgress.setVisibility(View.GONE);
                    }
                    boolean isCurrent = view != null && self.portalWebView == view && self.mode == M3eCampusScreen.MODE_WEBVIEW;
                    if (view != null) {
                        try {
                            ViewGroup parent = view.getParent() instanceof ViewGroup
                                    ? (ViewGroup) view.getParent() : null;
                            if (parent != null) {
                                parent.removeView(view);
                            }
                            view.destroy();
                        } catch (Throwable ignored) {
                        }
                        if (self.portalWebView == view) {
                            self.portalWebView = null;
                        }
                    }
                    if (isCurrent) {
                        webErrorMsg[0] = TdtuM3eStrings.get("error_generic");
                        showWebError.run();
                    }
                    return true;
                }
            });
            self.portalWebView.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onProgressChanged(WebView view, int newProgress) {
                    if (self.webProgress == null) {
                        return;
                    }
                    if (newProgress >= 100) {
                        self.webProgress.setVisibility(View.GONE);
                    } else {
                        self.webProgress.setVisibility(View.VISIBLE);
                        self.webProgress.setIndeterminate(false);
                        self.webProgress.setProgress(newProgress / 100f);
                    }
                }
            });
            self.portalWebView.loadUrl(self.webUrl);
            shell.addView(self.portalWebView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        } catch (Throwable ignored) {
            shell.addView(self.uiBuilders.buildErrorState(TdtuM3eStrings.get("error_generic"), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    self.uiBuilders.openExternalBrowser(self.webUrl);
                }
            }));
        }

        self.subContainer.addView(shell, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private boolean handlePortalNavigation(String url) {
        if (M3eScreenKit.isAllowedTdtuPortalUrl(url)) {
            return false;
        }
        if (M3eScreenKit.isSafeHttpUrl(url)) {
            self.uiBuilders.openExternalBrowser(url);
            return true;
        }
        return true;
    }

    void updateWebViewChromeTheme() {
        if (self.subContainer != null) {
            self.subContainer.setBackgroundColor(self.scheme.background);
        }
        if (self.webTopBar != null) {
            self.webTopBar.setBackgroundColor(self.scheme.surfaceContainerLow);
        }
        if (self.webTitleTv != null) {
            self.webTitleTv.setTextColor(self.scheme.onSurface);
        }
        if (self.webBackBtn != null) {
            self.webBackBtn.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.BACK, 22f, self.scheme.onSurface));
            self.webBackBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 28)),
                    null,
                    M3eShapes.pill(Color.WHITE)
            ));
        }
        if (self.webExtBtn != null) {
            self.webExtBtn.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.EXTERNAL, 22f, self.scheme.onSurface));
            self.webExtBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 28)),
                    null,
                    M3eShapes.pill(Color.WHITE)
            ));
        }
        if (self.webProgress != null) {
            self.webProgress.applyScheme(self.scheme);
        }
    }

    void updateWebViewInsets() {
        if (self.subContainer != null && self.subContainer.getChildCount() > 0) {
            View child = self.subContainer.getChildAt(0);
            child.setPadding(0, self.topInsetPx, 0, self.rawBottomInsetPx);
        }
    }

    void destroyWebView() {
        if (self.portalWebView != null) {
            try {
                ViewGroup parent = self.portalWebView.getParent() instanceof ViewGroup
                        ? (ViewGroup) self.portalWebView.getParent() : null;
                if (parent != null) {
                    parent.removeView(self.portalWebView);
                }
                self.portalWebView.stopLoading();
                self.portalWebView.loadUrl("about:blank");
                self.portalWebView.removeAllViews();
                self.portalWebView.destroy();
            } catch (Throwable ignored) {
            }
            self.portalWebView = null;
        }
        self.webTopBar = null;
        self.webBackBtn = null;
        self.webTitleTv = null;
        self.webExtBtn = null;
        self.webProgress = null;
        self.handbookView.destroyHandbookWebView();
    }
}
