package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * In-app WebView page for links when openLinksExternally is off.
 * Header: close X, page title, overflow. Overflow opens the top-right
 * popup chip (back / share url / forward / refresh) per vol 21 section 3.
 */
final class WebviewPage implements HarpyPage {

    interface Host {
        void onWebviewBack();
    }

    private static final String MENU_TAG = "f4t_webview_actions_sheet";

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private final String initialUrl;
    private HarpyTheme theme;

    private LinearLayout rootView;
    private LinearLayout headerBar;
    private ImageView backButton;
    private TextView titleView;
    private ImageView moreButton;
    private HarpyLinearProgress progressBar;
    private WebView webView;
    private boolean destroyed;

    WebviewPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx, String url) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.initialUrl = url != null ? url : "";
    }

    @Override
    public View onCreateView() {
        if (rootView != null && webView != null) return rootView;
        if (rootView != null) rootView = null;

        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));

        headerBar = new LinearLayout(activity);
        headerBar.setOrientation(LinearLayout.HORIZONTAL);
        headerBar.setGravity(Gravity.CENTER_VERTICAL);
        headerBar.setPadding(dp(8), dp(4), dp(8), dp(4));

        backButton = HarpyIcons.create(activity,
                HarpyIcons.Icon.CLOSE, dp(20), theme.text);
        backButton.setPadding(dp(10), dp(10), dp(10), dp(10));
        backButton.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onWebviewBack();
            }
        });
        HarpyA11y.button(backButton, HarpyI18n.t("common.close", "close"));
        headerBar.addView(backButton);

        titleView = new TextView(activity);
        titleView.setText(initialTitle(initialUrl));
        titleView.setTextSize(17);
        titleView.setTypeface(Fonts.comfortaa(activity, false));
        titleView.setTextColor(theme.text);
        titleView.setSingleLine(true);
        titleView.setGravity(Gravity.CENTER);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, -2, 1f);
        titleParams.leftMargin = dp(4);
        titleParams.rightMargin = dp(4);
        headerBar.addView(titleView, titleParams);

        moreButton = HarpyIcons.create(activity,
                HarpyIcons.Icon.ELLIPSIS_VERTICAL, dp(20), theme.text);
        moreButton.setPadding(dp(10), dp(10), dp(10), dp(10));
        moreButton.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        moreButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showActionsPopup();
            }
        });
        HarpyA11y.button(moreButton, HarpyI18n.t("action.more", "more actions"));
        headerBar.addView(moreButton);
        rootView.addView(headerBar, new LinearLayout.LayoutParams(-1, dp(52)));

        progressBar = new HarpyLinearProgress(activity, theme);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        progressBar.setVisibility(View.GONE);
        rootView.addView(progressBar, new LinearLayout.LayoutParams(-1, dp(3)));

        webView = new WebView(activity);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request != null ? request.getUrl() : null;
                return handleUri(uri);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUri(url != null ? Uri.parse(url) : null);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (destroyed || progressBar == null) return;
                if (newProgress >= 100) {
                    progressBar.setVisibility(View.GONE);
                } else {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                }
            }

            @Override
            public void onReceivedTitle(WebView view, String title) {
                if (destroyed || titleView == null) return;
                if (title != null && !title.trim().isEmpty()) {
                    titleView.setText(title.trim());
                }
            }
        });

        rootView.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1f));
        applyHeaderTheme();

        if (isHttpScheme(initialUrl)) {
            webView.loadUrl(initialUrl);
        }
        return rootView;
    }

    private static boolean isTcoHost(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return false;
        try {
            String host = Uri.parse(rawUrl).getHost();
            return host != null && "t.co".equalsIgnoreCase(host);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private boolean handleUri(Uri uri) {
        if (uri == null) return false;
        String scheme = uri.getScheme();
        if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
            if (activity instanceof HarpyActivity && isTcoHost(initialUrl)) {
                String target = uri.toString();
                if (!isTcoHost(target)) {
                    HarpyActivity harpy = (HarpyActivity) activity;
                    if (harpy.openXUrlInternally(target)) {
                        host.onWebviewBack();
                        return true;
                    }
                    if (harpy.isOpenLinksExternallyEnabled()) {
                        NavIntents.openExternally(activity, target);
                        host.onWebviewBack();
                        return true;
                    }
                }
            }
            return false;
        }
        if ("twitter".equalsIgnoreCase(scheme) || "x".equalsIgnoreCase(scheme)) {
            if (activity instanceof HarpyActivity
                    && ((HarpyActivity) activity).openXUrlInternally(uri.toString())) {
                host.onWebviewBack();
                return true;
            }
            return true;
        }
        if ("javascript".equalsIgnoreCase(scheme)
                || "data".equalsIgnoreCase(scheme)
                || "file".equalsIgnoreCase(scheme)
                || "content".equalsIgnoreCase(scheme)) {
            return true;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Throwable ignored) {
        }
        return true;
    }

    private String currentUrl() {
        if (webView != null) {
            String url = webView.getUrl();
            if (url != null && !url.isEmpty()) return url;
        }
        return initialUrl;
    }

    /** Top-right popup chip: back / share url / forward / refresh (vol 21 section 3). */
    private void showActionsPopup() {
        if (activity.getWindow() == null || webView == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        final ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(MENU_TAG) != null) return;

        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(MENU_TAG);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View scrim = new View(activity);
        scrim.setBackgroundColor(0x66000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissPopup(overlay);
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.HORIZONTAL);
        panel.setGravity(Gravity.CENTER_VERTICAL);
        panel.setPadding(dp(6), dp(4), dp(6), dp(4));
        panel.setClickable(true);
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(theme.solidCard1);
        panelBg.setCornerRadius(dp(12));
        panelBg.setStroke(Math.max(1, dp(1)), theme.divider);
        panel.setBackground(panelBg);

        final String url = currentUrl();
        panel.addView(popupIconButton(overlay, HarpyIcons.Icon.BACK_CHEVRON,
                webView.canGoBack(), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (webView != null) webView.goBack();
                    }
                }));
        panel.addView(popupShareButton(overlay, url));
        panel.addView(popupIconButton(overlay, HarpyIcons.Icon.BACK_CHEVRON,
                webView.canGoForward(), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (webView != null) webView.goForward();
                    }
                }, true));
        panel.addView(popupIconButton(overlay, HarpyIcons.Icon.REFRESH, true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (webView != null) webView.reload();
                    }
                }));

        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
        panelParams.topMargin = topInsetPx + dp(52) + dp(6);
        panelParams.rightMargin = dp(8);
        overlay.addView(panel, panelParams);
        decor.addView(overlay);
    }

    private View popupIconButton(final View overlay, HarpyIcons.Icon icon,
                                 boolean enabled, final View.OnClickListener action) {
        return popupIconButton(overlay, icon, enabled, action, false);
    }

    private View popupIconButton(final View overlay, HarpyIcons.Icon icon,
                                 boolean enabled, final View.OnClickListener action,
                                 boolean mirror) {
        FrameLayout cell = new FrameLayout(activity);
        ImageView iconView = HarpyIcons.create(activity, icon, dp(20), theme.text);
        iconView.setScaleX(mirror ? -1f : 1f);
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(dp(20), dp(20));
        ip.gravity = Gravity.CENTER;
        cell.addView(iconView, ip);
        cell.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        cell.setAlpha(enabled ? 1f : 0.38f);
        cell.setEnabled(enabled);
        if (enabled) {
            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismissPopup(overlay);
                    action.onClick(v);
                }
            });
        }
        return cell;
    }

    private View popupShareButton(final View overlay, final String url) {
        LinearLayout cell = new LinearLayout(activity);
        cell.setOrientation(LinearLayout.HORIZONTAL);
        cell.setGravity(Gravity.CENTER_VERTICAL);
        cell.setPadding(dp(8), dp(6), dp(8), dp(6));
        ImageView iconView = HarpyIcons.create(activity,
                HarpyIcons.Icon.SHARE, dp(18), theme.text);
        iconView.setLayoutParams(new LinearLayout.LayoutParams(dp(18), dp(18)));
        cell.addView(iconView);
        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("webview.share_url", "share url"));
        label.setTextSize(13);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(6);
        cell.addView(label, lp);
        cell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissPopup(overlay);
                try {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, url);
                    Intent chooser = Intent.createChooser(send, "share");
                    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(chooser);
                } catch (Throwable ignored) {
                }
            }
        });
        return cell;
    }

    private void dismissPopup(View overlay) {
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    private void applyHeaderTheme() {
        if (headerBar != null) headerBar.setBackgroundColor(theme.solidCard1);
        if (backButton != null) HarpyIcons.setColor(backButton, theme.text);
        if (titleView != null) titleView.setTextColor(theme.text);
        if (moreButton != null) HarpyIcons.setColor(moreButton, theme.text);
        if (progressBar != null) {
            progressBar.setTheme(theme);
        }
    }

    private static String initialTitle(String url) {
        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            if (host != null && !host.isEmpty()) return host;
        } catch (Throwable ignored) {
        }
        return "web";
    }

    private static boolean isHttpScheme(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase(java.util.Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    @Override
    public boolean onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return false;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        applyHeaderTheme();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        HarpyOverlays.dismissByTag(activity, MENU_TAG);
        if (webView != null) {
            try {
                webView.stopLoading();
                webView.setWebViewClient(new WebViewClient());
                webView.setWebChromeClient(new WebChromeClient());
                if (webView.getParent() instanceof ViewGroup) {
                    ((ViewGroup) webView.getParent()).removeView(webView);
                }
                webView.destroy();
            } catch (Throwable ignored) {
            }
            webView = null;
        }
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
