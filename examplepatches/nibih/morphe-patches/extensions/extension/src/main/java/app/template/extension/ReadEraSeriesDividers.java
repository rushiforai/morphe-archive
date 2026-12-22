package app.template.extension;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.TextPaint;
import android.content.Context;
import android.net.Uri;
import android.util.TypedValue;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import org.xmlpull.v1.XmlPullParser;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Series grouping and section dividers for ReadEra's library RecyclerView. */
@SuppressWarnings("unused")
public final class ReadEraSeriesDividers {
    private static final String TAG = "readera_series_dividers";
    private static final Pattern SERIES = Pattern.compile(
            "^(.+?)\\s*(?:#\\s*\\d+|\\(\\s*(?:book|volume|vol\\.?|#)?\\s*\\d+[^)]*\\)|[,;]?\\s*(?:book|volume|vol\\.?)\\s*\\d+).*$",
            Pattern.CASE_INSENSITIVE);

    private static final Map<String, String> SERIES_CACHE = new HashMap<>();
    private static volatile Context appContext;

    private ReadEraSeriesDividers() {}

    /** Groups books by stored EPUB series metadata, falling back to title series markers. */
    public static void group(List<?> books) {
        if (books == null || books.size() < 2) return;
        try {
            final List<Object> copy = new ArrayList<>(books);
            final List<Integer> original = new ArrayList<>();
            for (int i = 0; i < books.size(); i++) original.add(i);
            Collections.sort(original, new Comparator<Integer>() {
                @Override public int compare(Integer a, Integer b) {
                    String ka = seriesKey(bookSeries(copy.get(a), title(copy.get(a))));
                    String kb = seriesKey(bookSeries(copy.get(b), title(copy.get(b))));
                    if (!ka.equals(kb)) {
                        if (ka.isEmpty()) return 1;
                        if (kb.isEmpty()) return -1;
                        return ka.compareToIgnoreCase(kb);
                    }
                    return a.compareTo(b);
                }
            });
            List<Object> sorted = new ArrayList<>(books.size());
            for (Integer i : original) sorted.add(copy.get(i));
            List<Object> mutable = (List<Object>) books;
            mutable.clear();
            mutable.addAll(sorted);
        } catch (Throwable ignored) {
        }
    }

    public static void attach(RecyclerView recycler) {
        if (recycler == null) return;
        if (appContext == null) appContext = recycler.getContext().getApplicationContext();
        if (recycler.getTag(TAG.hashCode()) != null) return;
        recycler.setTag(TAG.hashCode(), Boolean.TRUE);
        recycler.addItemDecoration(new DividerDecoration(recycler));
    }

    /** Stored series metadata -> title marker fallback. */
    private static String bookSeries(Object book, String title) {
        String metadata = epubSeries(book);
        return metadata != null && !metadata.isEmpty() ? metadata : title;
    }

    private static String epubSeries(Object book) {
        Context ctx = appContext;
        if (ctx == null || book == null) return "";
        try {
            Object raw = book.getClass().getMethod("z").invoke(book);
            if (!(raw instanceof Uri)) return "";
            Uri uri = (Uri) raw;
            String cacheKey = uri.toString();
            synchronized (SERIES_CACHE) {
                String cached = SERIES_CACHE.get(cacheKey);
                if (cached != null) return cached;
            }
            InputStream in = ctx.getContentResolver().openInputStream(uri);
            String found = in == null ? "" : readEpubSeries(in);
            synchronized (SERIES_CACHE) {
                if (SERIES_CACHE.size() > 500) SERIES_CACHE.clear();
                SERIES_CACHE.put(cacheKey, found);
            }
            return found;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String readEpubSeries(InputStream stream) {
        ZipInputStream zip = null;
        try {
            zip = new ZipInputStream(stream);
            ZipEntry entry;
            int scanned = 0;
            byte[] buf = new byte[4096];
            while ((entry = zip.getNextEntry()) != null && scanned < 3) {
                String name = entry.getName() == null ? "" : entry.getName().toLowerCase(Locale.US);
                if (!entry.isDirectory() && (name.endsWith(".opf") || name.endsWith(".xml") && scanned == 0 && name.contains("metadata"))) {
                    scanned++;
                    StringBuilder xml = new StringBuilder();
                    int n;
                    while (xml.length() < 524288 && (n = zip.read(buf)) > 0) {
                        xml.append(new String(buf, 0, n, "UTF-8"));
                    }
                    String series = parseOpfSeries(xml.toString());
                    if (!series.isEmpty()) return series;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            try { if (zip != null) zip.close(); } catch (Throwable ignored) {}
        }
        return "";
    }

    private static String parseOpfSeries(String xml) {
        try {
            XmlPullParser p = android.util.Xml.newPullParser();
            p.setInput(new java.io.StringReader(xml));
            Map<String, String> collections = new HashMap<>();
            String calibre = "";
            int type;
            while ((type = p.next()) != XmlPullParser.END_DOCUMENT) {
                if (type != XmlPullParser.START_TAG) continue;
                String tag = p.getName() == null ? "" : p.getName().toLowerCase(Locale.US);
                if (!"meta".equals(tag)) continue;
                String name = attr(p, "name");
                String property = attr(p, "property");
                String id = attr(p, "id");
                String refines = attr(p, "refines");
                String content = attr(p, "content");
                if ("calibre:series".equalsIgnoreCase(name) && content != null && !content.trim().isEmpty()) {
                    calibre = content.trim();
                } else if ("belongs-to-collection".equalsIgnoreCase(property)) {
                    String text = p.nextText();
                    if (text != null && !text.trim().isEmpty()) {
                        if (id != null && !id.isEmpty()) collections.put("#" + id, text.trim());
                        if (calibre.isEmpty()) calibre = text.trim();
                    }
                } else if ("collection-type".equalsIgnoreCase(property) && "series".equalsIgnoreCase(
                        content == null ? "" : content.trim()) && refines != null) {
                    String nameForId = collections.get(refines);
                    if (nameForId != null) calibre = nameForId;
                }
            }
            return calibre;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String attr(XmlPullParser p, String name) {
        for (int i = 0; i < p.getAttributeCount(); i++) {
            String n = p.getAttributeName(i);
            if (n != null && (name.equalsIgnoreCase(n) || n.toLowerCase(Locale.US).endsWith(":" + name))) {
                return p.getAttributeValue(i);
            }
        }
        return null;
    }

    private static String title(Object book) {
        if (book == null) return "";
        try {
            Object t = book.getClass().getMethod("w").invoke(book);
            return t instanceof String ? ((String) t).trim() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String seriesKey(String title) {
        if (title == null || title.isEmpty()) return "";
        Matcher m = SERIES.matcher(title);
        if (!m.matches()) return "";
        String key = m.group(1).trim();
        return key.length() >= 2 ? key : "";
    }

    private static final class DividerDecoration extends RecyclerView.ItemDecoration {
        private final RecyclerView recycler;
        private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint();

        DividerDecoration(RecyclerView recycler) {
            this.recycler = recycler;
            textPaint.setColor(0xFF8A8A8A);
            textPaint.setTextSize(dp(13f));
            textPaint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));
            fillPaint.setColor(0xFFD8D8D8);
        }

        private float dp(float v) {
            return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                    recycler.getResources().getDisplayMetrics());
        }

        private List<?> docs() {
            RecyclerView.Adapter<?> adapter = recycler.getAdapter();
            if (adapter == null) return null;
            try {
                Field f = adapter.getClass().getDeclaredField("e");
                f.setAccessible(true);
                Object v = f.get(adapter);
                return v instanceof List ? (List<?>) v : null;
            } catch (Throwable ignored) {
                return null;
            }
        }

        private int firstDocPosition() {
            RecyclerView.Adapter<?> adapter = recycler.getAdapter();
            if (adapter == null) return 0;
            try {
                Field f = adapter.getClass().getDeclaredField("h");
                f.setAccessible(true);
                return f.getInt(adapter) + 1;
            } catch (Throwable ignored) {
                return 0;
            }
        }

        private String headerFor(int position) {
            List<?> docs = docs();
            int idx = position - firstDocPosition();
            if (docs == null || idx < 0 || idx >= docs.size()) return "";
            String key = seriesKey(bookSeries(docs.get(idx), title(docs.get(idx))));
            if (key.isEmpty()) return "";
            if (idx == 0) return key;
            String prev = seriesKey(bookSeries(docs.get(idx - 1), title(docs.get(idx - 1))));
            return key.equals(prev) ? "" : key;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            int pos = parent.getChildAdapterPosition(view);
            outRect.top = pos >= 0 && !headerFor(pos).isEmpty() ? Math.round(dp(40f)) : 0;
        }

        @Override
        public void onDraw(Canvas canvas, RecyclerView parent, RecyclerView.State state) {
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                int pos = parent.getChildAdapterPosition(child);
                if (pos < 0) continue;
                String header = headerFor(pos);
                if (header.isEmpty()) continue;
                float left = parent.getPaddingLeft() + dp(16f);
                float right = parent.getWidth() - parent.getPaddingRight() - dp(16f);
                float top = child.getTop() - dp(40f);
                float baseline = top + dp(26f);
                canvas.drawText(header.toUpperCase(Locale.getDefault()), left, baseline, textPaint);
                canvas.drawRect(left, baseline + dp(7f), right, baseline + dp(8f), fillPaint);
            }
        }
    }
}
