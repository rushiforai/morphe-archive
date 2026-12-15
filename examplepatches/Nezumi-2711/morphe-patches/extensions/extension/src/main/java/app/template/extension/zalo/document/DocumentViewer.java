package app.template.extension.zalo.document;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.modernui.ModernHeader;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Open documents in app. Hooked into Zalo's file opener ({@code openFile()}) right after it builds the
 * ACTION_VIEW intent: PDF, plain text and HTML open in a full-screen page here; anything else, or any
 * file that fails to load, goes on to the external app as before.
 */
public final class DocumentViewer {
    private static final String TAG = "DocumentViewer";

    private DocumentViewer() {
    }

    /**
     * Called by Zalo's opener with its ACTION_VIEW intent (data = file Uri readable by Zalo, read grant set).
     * Returns true when the viewer took the file; false lets Zalo open it externally. Any thread.
     */
    public static boolean open(Context context, Intent intent) {
        try {
            Activity activity = activity(context);
            Uri uri = intent == null ? null : intent.getData();
            if (activity == null || uri == null) return false;
            String name = displayName(activity, uri);
            int kind = DocumentTypes.kind(name);
            if (kind == DocumentTypes.NONE) return false;
            // Load before returning, so a broken or locked file falls back without a page flashing up.
            Object content = kind == DocumentTypes.PDF ? openPdf(activity, uri)
                : readText(activity, uri, kind == DocumentTypes.HTML);
            Intent original = new Intent(intent);
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    show(activity, original, name, kind, content);
                } catch (RuntimeException failure) {
                    // Too late to hand back to Zalo: do what it would have done.
                    NezumiLog.e(Patch.OPEN_DOCUMENTS_IN_APP, TAG, "viewer failed, opening externally", failure);
                    if (content instanceof PdfRenderer) ((PdfRenderer) content).close();
                    start(activity, original);
                }
            });
            return true;
        } catch (Exception | OutOfMemoryError failure) {
            // Password-protected PDF (SecurityException), damaged file (IOException), unreadable Uri.
            NezumiLog.w(Patch.OPEN_DOCUMENTS_IN_APP, TAG, "falling back to external app", failure);
            return false;
        }
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static String displayName(Context context, Uri uri) {
        try (Cursor cursor = context.getContentResolver()
                .query(uri, new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null)) {
            if (cursor != null && cursor.moveToFirst() && !cursor.isNull(0)) return cursor.getString(0);
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.OPEN_DOCUMENTS_IN_APP, TAG, "display name query failed", failure);
        }
        return uri.getLastPathSegment();
    }

    private static PdfRenderer openPdf(Context context, Uri uri) throws IOException {
        ParcelFileDescriptor descriptor = context.getContentResolver().openFileDescriptor(uri, "r");
        if (descriptor == null) throw new IOException("no descriptor for " + uri);
        try {
            return new PdfRenderer(descriptor); // closes the descriptor when the renderer closes
        } catch (IOException | RuntimeException failure) {
            descriptor.close();
            throw failure;
        }
    }

    /** The decoded text, and whether it was cut at {@link DocumentTypes#TEXT_LIMIT}. */
    private static final class Text {
        final String value;
        final boolean truncated;

        Text(String value, boolean truncated) {
            this.value = value;
            this.truncated = truncated;
        }
    }

    private static Text readText(Context context, Uri uri, boolean html) throws IOException {
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) throw new IOException("no stream for " + uri);
            byte[] buffer = new byte[DocumentTypes.TEXT_LIMIT];
            int length = 0;
            int read;
            while (length < buffer.length && (read = input.read(buffer, length, buffer.length - length)) > 0) {
                length += read;
            }
            boolean truncated = length == buffer.length && input.read() >= 0;
            return new Text(DocumentTypes.decode(buffer, length, html), truncated);
        }
    }

    // ==================== page ====================

    private static void show(Activity activity, Intent original, String name, int kind, Object content) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            if (content instanceof PdfRenderer) ((PdfRenderer) content).close();
            return;
        }
        boolean dark = ZaloUi.isDarkMode(activity);
        Dialog page = ZaloUi.page(activity, DocumentTypes.title(name), dark);
        TextView title = page.getWindow().getDecorView().findViewWithTag(ZaloUi.PAGE_TITLE_TAG);
        LinearLayout bar = (LinearLayout) title.getParent();
        int onHeader = title.getCurrentTextColor();
        ScrollView stockScroll = (ScrollView) page.getWindow().getDecorView().findViewWithTag("nezumi-list").getParent();
        LinearLayout screen = (LinearLayout) stockScroll.getParent();
        int background = ZaloUi.section(activity, dark);
        if (ModernHeader.pagesUseFlatHeader(activity)) flatHeaderEdge(bar, dark);

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setBackgroundColor(background);
        screen.removeView(stockScroll);
        screen.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        if (kind == DocumentTypes.PDF) {
            PdfRenderer renderer = (PdfRenderer) content;
            FrameLayout frame = new FrameLayout(activity);
            // A floating pill, as Modern UI's bottom navigation.
            TextView indicator = ZaloUi.text(activity, "", dark);
            indicator.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            indicator.setTextColor(ZaloUi.primaryText(activity, dark));
            indicator.setBackground(pill(ZaloUi.surface(activity, dark)));
            indicator.setElevation(ZaloUi.px(activity, 3));
            int pad = ZaloUi.px(activity, 8);
            indicator.setPadding(pad * 2, pad * 3 / 4, pad * 2, pad * 3 / 4);
            PdfPageView pages = new PdfPageView(activity, renderer, background,
                (index, count) -> indicator.setText((index + 1) + "/" + count));
            frame.addView(pages, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
            FrameLayout.LayoutParams indicatorParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            indicatorParams.bottomMargin = ZaloUi.px(activity, 16);
            frame.addView(indicator, indicatorParams);
            body.addView(frame, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            page.setOnDismissListener(dialog -> pages.close());
        } else {
            Text text = (Text) content;
            if (text.truncated) {
                body.addView(ZaloUi.banner(activity, "File quá lớn, chỉ hiển thị 2 MB đầu.",
                    "Mở bằng app khác", dark, () -> openExternally(activity, original)));
            }
            FrameLayout frame = new FrameLayout(activity);
            body.addView(frame, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            if (kind == DocumentTypes.HTML) {
                WebView web = htmlView(activity, text.value);
                frame.addView(web);
                View[] source = new View[1];
                // The button shows where a tap goes: </> to the source, the globe back to the page.
                ImageView toggle = new ImageView(activity);
                Drawable codeIcon = new CodeIcon(onHeader, ZaloUi.px(activity, 24));
                Drawable pageIcon = ZaloUi.zdsIcon(activity, "globe", false);
                if (pageIcon != null) pageIcon.setTint(onHeader);
                toggle.setImageDrawable(codeIcon);
                toggle.setScaleType(ImageView.ScaleType.CENTER);
                toggle.setContentDescription("Xem mã nguồn");
                // Only if Zalo's globe icon is missing: keep </> and mark the source mode with a pill.
                GradientDrawable selected = pageIcon == null ? pill((onHeader & 0x00FFFFFF) | 0x1F000000) : null;
                toggle.setOnClickListener(view -> {
                    if (source[0] == null) {
                        source[0] = textList(activity, text.value, dark, background);
                        frame.addView(source[0]);
                    }
                    boolean showSource = web.getVisibility() == View.VISIBLE;
                    source[0].setVisibility(showSource ? View.VISIBLE : View.GONE);
                    web.setVisibility(showSource ? View.GONE : View.VISIBLE);
                    if (pageIcon != null) toggle.setImageDrawable(showSource ? pageIcon : codeIcon);
                    else toggle.setBackground(showSource ? selected : null);
                    toggle.setContentDescription(showSource ? "Xem trang" : "Xem mã nguồn");
                });
                LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
                    ZaloUi.px(activity, 40), ZaloUi.px(activity, 40));
                toggleParams.gravity = Gravity.CENTER_VERTICAL;
                toggleParams.leftMargin = ZaloUi.px(activity, 4);
                toggleParams.rightMargin = ZaloUi.px(activity, 4);
                bar.addView(toggle, toggleParams);
                page.setOnDismissListener(dialog -> web.destroy());
            } else {
                frame.addView(textList(activity, text.value, dark, background));
            }
        }

        addBarIcon(bar, activity, "share", "Chia sẻ", onHeader, () -> share(activity, original));
        addBarIcon(bar, activity, "open_out_app", "Mở bằng app khác", onHeader, () -> openExternally(activity, original));
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /** Modern UI's flat header edge, as on its chat header: a half-dp hairline and a 4dp shadow over the content. */
    private static void flatHeaderEdge(LinearLayout bar, boolean dark) {
        Context context = bar.getContext();
        Drawable surface = bar.getBackground() != null ? bar.getBackground() : new ColorDrawable(ZaloUi.surface(context, dark));
        LayerDrawable layers = new LayerDrawable(new Drawable[] { surface, new ColorDrawable(ZaloUi.divider(context, dark)) });
        layers.setLayerGravity(1, Gravity.BOTTOM);
        layers.setLayerHeight(1, Math.max(1, ZaloUi.px(context, 1) / 2));
        bar.setBackground(layers);
        bar.setElevation(ZaloUi.px(context, 4));
    }

    private static GradientDrawable pill(int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(10_000f); // clamped to half the height: fully rounded ends
        return shape;
    }

    /** A 24-unit line icon "</>" (no code icon in Zalo's set), stroked like its line icons. */
    private static final class CodeIcon extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int size;

        CodeIcon(int color, int size) {
            this.size = size;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            path.moveTo(8, 7);
            path.lineTo(3, 12);
            path.lineTo(8, 17);
            path.moveTo(16, 7);
            path.lineTo(21, 12);
            path.lineTo(16, 17);
            path.moveTo(14, 4);
            path.lineTo(10, 20);
        }

        @Override
        public void draw(Canvas canvas) {
            float scale = getBounds().width() / 24f;
            paint.setStrokeWidth(1.5f);
            canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(scale, scale);
            canvas.drawPath(path, paint);
            canvas.restore();
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static void addBarIcon(LinearLayout bar, Context context, String icon, String label, int color, Runnable action) {
        ImageView button = new ImageView(context);
        Drawable drawable = ZaloUi.zdsIcon(context, icon, false);
        if (drawable == null) return;
        button.setImageDrawable(drawable);
        button.setImageTintList(ColorStateList.valueOf(color));
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setContentDescription(label);
        button.setOnClickListener(view -> action.run());
        bar.addView(button, new LinearLayout.LayoutParams(ZaloUi.px(context, 48), ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /** Text in list rows of {@link DocumentTypes#CHUNK} chars, so only the visible part is laid out. */
    private static ListView textList(Context context, String value, boolean dark, int background) {
        List<String> rows = DocumentTypes.chunks(value, DocumentTypes.CHUNK);
        ListView list = new ListView(context);
        list.setBackgroundColor(background);
        list.setDivider(null);
        list.setItemsCanFocus(true);
        int pad = ZaloUi.px(context, 16);
        list.setAdapter(new BaseAdapter() {
            @Override
            public int getCount() {
                return rows.size();
            }

            @Override
            public Object getItem(int position) {
                return rows.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView row = (TextView) convertView;
                if (row == null) {
                    row = ZaloUi.text(context, "", dark);
                    row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                    row.setTypeface(Typeface.MONOSPACE);
                    row.setTextIsSelectable(true);
                    row.setPadding(pad, 0, pad, 0);
                }
                row.setText(rows.get(position));
                return row;
            }
        });
        list.setPadding(0, pad / 2, 0, pad / 2);
        list.setClipToPadding(false);
        return list;
    }

    /** Untrusted HTML from a chat: no script, no file or content access, no network; http(s) links open outside. */
    @SuppressLint("SetJavaScriptEnabled")
    private static WebView htmlView(Activity activity, String html) {
        WebView web = new WebView(activity);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setBlockNetworkLoads(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String scheme = request.getUrl().getScheme();
                if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
                    try {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, request.getUrl()));
                    } catch (ActivityNotFoundException failure) {
                        Toast.makeText(activity, "Không có ứng dụng để mở liên kết", Toast.LENGTH_SHORT).show();
                    }
                }
                return true;
            }
        });
        web.loadDataWithBaseURL(null, html, "text/html", "utf-8", null);
        return web;
    }

    // ==================== actions ====================

    private static void openExternally(Activity activity, Intent original) {
        start(activity, Intent.createChooser(original, "Mở bằng"));
    }

    private static void share(Activity activity, Intent original) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType(original.getType());
        send.putExtra(Intent.EXTRA_STREAM, original.getData());
        send.setClipData(ClipData.newRawUri("", original.getData()));
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        start(activity, Intent.createChooser(send, "Chia sẻ"));
    }

    private static void start(Activity activity, Intent intent) {
        try {
            activity.startActivity(intent);
        } catch (ActivityNotFoundException failure) {
            Toast.makeText(activity, "Không có ứng dụng phù hợp", Toast.LENGTH_SHORT).show();
        }
    }
}
