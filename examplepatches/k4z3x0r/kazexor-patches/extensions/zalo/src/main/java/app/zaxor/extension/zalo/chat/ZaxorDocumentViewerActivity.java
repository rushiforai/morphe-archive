/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Lightweight, zero-dependency built-in document viewer for PDF, plain text, and sanitized HTML.
 */
public final class ZaxorDocumentViewerActivity extends Activity {
    private static final int MAX_TEXT_BYTES = 2 * 1024 * 1024;
    private PdfRenderer pdfRenderer;
    private ParcelFileDescriptor pdfFd;
    private int currentPageIndex;
    private ImageView pdfPageView;
    private TextView pageIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        Uri uri = intent != null ? intent.getParcelableExtra(ZaxorDocumentViewer.EXTRA_URI) : null;
        String mime = intent != null ? intent.getStringExtra(ZaxorDocumentViewer.EXTRA_MIME) : "";
        String name = intent != null ? intent.getStringExtra(ZaxorDocumentViewer.EXTRA_NAME) : "Document";
        if (uri == null) {
            finish();
            return;
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0D1117"));

        root.addView(buildTopBar(name != null ? name : "Document"));

        String lowerMime = mime != null ? mime.toLowerCase(Locale.ROOT) : "";
        String lowerName = name != null ? name.toLowerCase(Locale.ROOT) : "";
        if ("application/pdf".equals(lowerMime) || lowerName.endsWith(".pdf")) {
            buildPdfContent(root, uri);
        } else if ("text/html".equals(lowerMime) || lowerName.endsWith(".html") || lowerName.endsWith(".htm")) {
            buildHtmlContent(root, uri);
        } else {
            buildTextContent(root, uri);
        }
        setContentView(root);
    }

    private View buildTopBar(String title) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(Color.parseColor("#161B22"));
        int pad = dp(12);
        bar.setPadding(pad, pad, pad, pad);

        TextView closeBtn = new TextView(this);
        closeBtn.setText("✕");
        closeBtn.setTextColor(Color.WHITE);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        closeBtn.setPadding(dp(8), dp(4), dp(14), dp(4));
        closeBtn.setOnClickListener(v -> finish());
        bar.addView(closeBtn);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(Color.WHITE);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setSingleLine(true);
        bar.addView(titleView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return bar;
    }

    private void buildPdfContent(LinearLayout root, Uri uri) {
        try {
            pdfFd = getContentResolver().openFileDescriptor(uri, "r");
            if (pdfFd == null) {
                fallbackAndFinish();
                return;
            }
            pdfRenderer = new PdfRenderer(pdfFd);
            if (pdfRenderer.getPageCount() <= 0) {
                fallbackAndFinish();
                return;
            }
        } catch (Throwable err) {
            fallbackAndFinish();
            return;
        }

        ScrollView scroll = new ScrollView(this);
        pdfPageView = new ImageView(this);
        pdfPageView.setAdjustViewBounds(true);
        pdfPageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        pdfPageView.setBackgroundColor(Color.WHITE);
        scroll.addView(pdfPageView, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(Color.parseColor("#161B22"));
        nav.setPadding(dp(12), dp(8), dp(12), dp(8));

        TextView prev = makeNavButton("◀");
        pageIndicator = new TextView(this);
        pageIndicator.setTextColor(Color.WHITE);
        pageIndicator.setPadding(dp(16), 0, dp(16), 0);
        TextView next = makeNavButton("▶");

        prev.setOnClickListener(v -> renderPdfPage(currentPageIndex - 1));
        next.setOnClickListener(v -> renderPdfPage(currentPageIndex + 1));

        nav.addView(prev);
        nav.addView(pageIndicator);
        nav.addView(next);
        root.addView(nav);

        renderPdfPage(0);
    }

    private TextView makeNavButton(String label) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        btn.setPadding(dp(16), dp(8), dp(16), dp(8));
        return btn;
    }

    private void renderPdfPage(int index) {
        if (pdfRenderer == null) return;
        int total = pdfRenderer.getPageCount();
        if (index < 0 || index >= total) return;
        currentPageIndex = index;
        try (PdfRenderer.Page page = pdfRenderer.openPage(index)) {
            int width = Math.max(720, getResources().getDisplayMetrics().widthPixels);
            int height = Math.max(1, (int) ((long) width * page.getHeight() / Math.max(1, page.getWidth())));
            Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bmp.eraseColor(Color.WHITE);
            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            pdfPageView.setImageBitmap(bmp);
            pageIndicator.setText((index + 1) + " / " + total);
        } catch (Throwable err) {
            Toast.makeText(this, "Cannot render page " + (index + 1), Toast.LENGTH_SHORT).show();
        }
    }

    private void buildHtmlContent(LinearLayout root, Uri uri) {
        String html = readText(uri);
        if (html == null) {
            fallbackAndFinish();
            return;
        }
        WebView web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        web.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        root.addView(web, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private void buildTextContent(LinearLayout root, Uri uri) {
        String text = readText(uri);
        if (text == null) {
            fallbackAndFinish();
            return;
        }
        ScrollView scroll = new ScrollView(this);
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#E6EDF3"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setTextIsSelectable(true);
        int pad = dp(14);
        tv.setPadding(pad, pad, pad, pad);
        scroll.addView(tv);
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private String readText(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int total = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                int take = Math.min(n, MAX_TEXT_BYTES - total);
                if (take > 0) {
                    out.write(buf, 0, take);
                    total += take;
                }
                if (total >= MAX_TEXT_BYTES) break;
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable err) {
            return null;
        }
    }

    private void fallbackAndFinish() {
        Toast.makeText(this, "Unable to open document in built-in viewer", Toast.LENGTH_SHORT).show();
        finish();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        try {
            if (pdfRenderer != null) pdfRenderer.close();
        } catch (Throwable ignored) { }
        try {
            if (pdfFd != null) pdfFd.close();
        } catch (Throwable ignored) { }
        super.onDestroy();
    }
}
