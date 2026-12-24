/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.net.Uri;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A diagram or image of a README or comment on a full screen of its own, where it can be pinched and dragged. The page
 * it sits in is as tall as its content inside a scrolling list, so it cannot zoom in place.
 */
@SuppressWarnings("unused")
public final class DiagramViewer {
    private final WebView page;

    private DiagramViewer(WebView page) {
        this.page = page;
    }

    /**
     * Lets the page of a markdown view open the viewer, as {@code window.fakhDiagram}.
     *
     * @param page The view, before it loads its page.
     */
    public static void attach(WebView page) {
        page.addJavascriptInterface(new DiagramViewer(page), "fakhDiagram");
    }

    /**
     * Opens a diagram. Called by the page, off the main thread.
     *
     * @param svg  The drawn diagram.
     * @param dark Whether it was drawn for a dark page.
     */
    @JavascriptInterface
    public void open(String svg, boolean dark) {
        page.post(() -> show(svg, null, null, dark));
    }

    /**
     * Opens an image. Called by the page, off the main thread.
     *
     * @param address The address of the image.
     * @param link    The link the image is in, for when the image cannot be loaded.
     * @param dark    Whether the page is dark.
     */
    @JavascriptInterface
    public void openImage(String address, String link, boolean dark) {
        page.post(() -> show(imageTag(address), address, link, dark));
    }

    /** The HTML of an image. */
    private static String imageTag(String address) {
        return "<img src=\"" + TextUtils.htmlEncode(address) + "\">";
    }

    /**
     * The address that keeps working for an image attached to an issue or comment. The page gets a signed one, which
     * stops working some minutes after the page was loaded.
     *
     * @return The lasting address, or the same one for any other image.
     */
    private static String lastingAddress(String address) {
        Matcher id = Pattern.compile("-([0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12})\\.").matcher(address);
        return "private-user-images.githubusercontent.com".equals(Uri.parse(address).getHost()) && id.find()
                ? "https://github.com/user-attachments/assets/" + id.group(1) : address;
    }

    /**
     * Shows a diagram or image in a full screen dialog, closed by Back or its button.
     *
     * @param content The HTML to show.
     * @param address The address of the image, or null for a diagram.
     * @param link    The link the image is in, or null for a diagram.
     * @param dark    Whether the page is dark.
     */
    private void show(String content, String address, String link, boolean dark) {
        Context context = page.getContext();
        Dialog dialog = new Dialog(context, dark
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        String background = dark ? "#0d1117" : "#ffffff";

        // JavaScript stays off: the diagram is only looked at.
        WebView view = new WebView(context);
        WebSettings settings = view.getSettings();
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        view.setBackgroundColor(Color.parseColor(background));
        view.setWebViewClient(new WebViewClient() {
            // The address being shown, or null once there is nothing left to try.
            private String shown = address;

            @Override
            public boolean shouldOverrideUrlLoading(WebView ignored, WebResourceRequest request) {
                return true;
            }

            @Override
            public void onReceivedError(WebView ignored, WebResourceRequest request, WebResourceError error) {
                failed();
            }

            @Override
            public void onReceivedHttpError(WebView ignored, WebResourceRequest request, WebResourceResponse response) {
                failed();
            }

            /** Tries the lasting address, then leaves the link to the app, which opens the file or the browser. */
            private void failed() {
                if (shown == null) return;
                String lasting = lastingAddress(address);
                if (!shown.equals(lasting)) {
                    shown = lasting;
                    load(view, imageTag(lasting), background);
                    return;
                }
                shown = null;
                dialog.dismiss();
                page.evaluateJavascript("location.href = "
                        + JSONObject.quote(lasting.equals(address) ? link : lasting), null);
            }
        });
        load(view, content, background);

        float density = context.getResources().getDisplayMetrics().density;
        int padding = Math.round(16 * density);
        TextView close = new TextView(context);
        close.setText("✕");
        close.setContentDescription(context.getString(android.R.string.cancel));
        close.setTextSize(22);
        close.setTextColor(dark ? Color.WHITE : Color.BLACK);
        close.setPadding(padding, padding, padding, padding);
        close.setOnClickListener(ignored -> dialog.dismiss());

        FrameLayout root = new FrameLayout(context);
        root.setFitsSystemWindows(true);
        root.setBackgroundColor(Color.parseColor(background));
        root.addView(view, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(close, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END));
        dialog.setContentView(root);
        dialog.setOnDismissListener(ignored -> {
            root.removeView(view);
            view.destroy();
        });
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    /**
     * Loads a page with only the diagram or image. The page is wider than the screen and shown whole: a page as wide as
     * the screen cannot be zoomed by a double tap. The content takes all of it and keeps its shape, so it starts fitted
     * and centered.
     */
    private static void load(WebView view, String content, String background) {
        view.loadDataWithBaseURL(null, "<!DOCTYPE html><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=1000,maximum-scale=10\">"
                + "<style>html,body{margin:0;height:100%;background:" + background + "}"
                + "body>*{display:block;width:100%!important;height:100%!important;max-width:none!important;"
                + "object-fit:contain}</style>"
                + content, "text/html", "utf-8", null);
    }
}
