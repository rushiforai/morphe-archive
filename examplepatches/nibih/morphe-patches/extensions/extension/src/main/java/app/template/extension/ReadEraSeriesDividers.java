package app.template.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.TextPaint;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import org.xmlpull.v1.XmlPullParser;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Series grouping, header spacing, and header drawing for ReadEra's library.
 *
 * ReadEra is R8-processed and many RecyclerView inner classes are renamed, so this class
 * intentionally references only RecyclerView itself, Canvas, View and other framework types.
 * Adapter, LayoutManager and ViewHolder are handled through reflection or Object parameters.
 */
@SuppressWarnings("unused")
public final class ReadEraSeriesDividers {
    private static final String TAG = "readera_series_dividers";
    private static final int TAG_MARGIN = 0x5F52445A;
    private static final Pattern TITLE_SERIES = Pattern.compile(
            "^(.+?)\\s*(?:#\\s*\\d+|\\(\\s*(?:book|volume|vol\\.?|#)?\\s*\\d+[^)]*\\)|[,;]?\\s*(?:book|volume|vol\\.?)\\s*\\d+).*$",
            Pattern.CASE_INSENSITIVE);
    private static final Map<String, String> SERIES_CACHE = new HashMap<>();
    private static volatile Context appContext;
    private static volatile Object capturedAdapter;

    private ReadEraSeriesDividers() {}

    // ------------------------------------------------------------------
    // Patched entry points
    // ------------------------------------------------------------------

    /** Called at the start of the library adapter's list assignment. */
    public static void useAdapter(Object adapter) {
        capturedAdapter = adapter;
    }

    /** Called at the end of the library adapter's list assignment. */
    public static void groupLibrary() {
        Object adapter = capturedAdapter;
        if (adapter == null) return;
        List<Object> docs = docsFrom(adapter);
        if (docs == null) return;
        ensureContext(adapter);
        int grouped = group(docs);
        android.util.Log.d(TAG, "resolved series for " + grouped + "/" + docs.size() + " books");
    }

    /** Called at the start of the item bind method; reserves header space above a series. */
    public static void bind(Object holder, int position) {
        try {
            View item = itemView(holder);
            if (item == null) return;
            Object parent = item.getParent();
            if (!(parent instanceof RecyclerView)) return;
            RecyclerView recycler = (RecyclerView) parent;
            Object adapter = adapterOf(recycler);
            List<Object> docs = docsFrom(adapter);
            if (docs == null) return;
            int index = position - firstDocPosition(adapter);
            int headerPx = Math.round(dp(item.getContext(), 40f));

            ViewGroup.LayoutParams params = item.getLayoutParams();
            if (!(params instanceof ViewGroup.MarginLayoutParams)) return;
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            Object tag = item.getTag(TAG_MARGIN);
            int base = tag instanceof Integer ? (Integer) tag : margins.topMargin;
            if (!(tag instanceof Integer)) item.setTag(TAG_MARGIN, base);

            boolean reserve = false;
            if (index >= 0 && index < docs.size()) {
                String key = groupKey(docs.get(index), false);
                if (!key.isEmpty()) {
                    int span = spanCount(recycler);
                    int start = groupStart(docs, index);
                    reserve = (index / span) == (start / span);
                }
            }
            int wanted = reserve ? base + headerPx : base;
            // Mutate in place: setLayoutParams would request a layout during bind.
            margins.topMargin = wanted;
        } catch (Throwable ignored) {
        }
    }

    /** Called from RecyclerView.onDraw; paints series headers in the reserved margin. */
    public static void draw(RecyclerView parent, Canvas canvas) {
        try {
            if (canvas == null || parent == null) return;
            Object adapter = adapterOf(parent);
            List<Object> docs = docsFrom(adapter);
            if (docs == null) return;
            int first = firstDocPosition(adapter);
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                int index = parent.getChildAdapterPosition(child) - first;
                if (index < 0 || index >= docs.size()) continue;
                if (groupStart(docs, index) != index) continue;
                String key = groupKey(docs.get(index), false);
                if (key.isEmpty()) continue;

                Context ctx = parent.getContext();
                TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);
                text.setColor(0xFF8A8A8A);
                text.setTextSize(dp(ctx, 13f));
                text.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                Paint line = new Paint();
                line.setColor(0xFFD8D8D8);

                float left = parent.getPaddingLeft() + dp(ctx, 16f);
                float right = parent.getWidth() - parent.getPaddingRight() - dp(ctx, 16f);
                float baseline = child.getTop() - dp(ctx, 14f);
                canvas.drawText(key.toUpperCase(Locale.getDefault()), left, baseline, text);
                canvas.drawRect(left, baseline + dp(ctx, 5f), right, baseline + dp(ctx, 6f), line);
            }
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------
    // Series resolution
    // ------------------------------------------------------------------

    /** Groups books by stored EPUB series metadata, falling back to title markers. Returns matching count. */
    @SuppressWarnings("unchecked")
    public static int group(List<?> books) {
        if (books == null || books.size() < 2) return 0;
        try {
            final List<Object> list = (List<Object>) books;
            int size = list.size();
            final String[] keys = new String[size];
            final Object[] items = new Object[size];
            int series = 0;
            for (int i = 0; i < size; i++) {
                items[i] = list.get(i);
                keys[i] = groupKey(items[i], true);
                if (!keys[i].isEmpty()) series++;
            }
            Integer[] order = new Integer[size];
            for (int i = 0; i < size; i++) order[i] = i;
            java.util.Arrays.sort(order, new Comparator<Integer>() {
                @Override public int compare(Integer a, Integer b) {
                    String ka = keys[a];
                    String kb = keys[b];
                    if (!ka.equals(kb)) {
                        if (ka.isEmpty()) return 1;
                        if (kb.isEmpty()) return -1;
                        return ka.compareToIgnoreCase(kb);
                    }
                    return a.compareTo(b);
                }
            });
            list.clear();
            for (int i : order) list.add(items[i]);
            return series;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static String groupKey(Object book, boolean allowParse) {
        return mergeKey(epubSeries(book, allowParse), title(book));
    }

    /** Metadata series is used verbatim; title markers are only a fallback. */
    static String mergeKey(String metadata, String title) {
        if (metadata != null && !metadata.trim().isEmpty()) return metadata.trim();
        return titleSeries(title);
    }

    private static String titleSeries(String title) {
        if (title == null || title.isEmpty()) return "";
        Matcher m = TITLE_SERIES.matcher(title);
        if (!m.matches()) return "";
        String key = m.group(1).trim();
        return key.length() >= 2 ? key : "";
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

    private static Uri uri(Object book) {
        if (book == null) return null;
        try {
            Object u = book.getClass().getMethod("z").invoke(book);
            return u instanceof Uri ? (Uri) u : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String epubSeries(Object book, boolean allowParse) {
        Context ctx = appContext;
        Uri uri = uri(book);
        if (uri == null) return "";
        String cacheKey = uri.toString();
        synchronized (SERIES_CACHE) {
            String cached = SERIES_CACHE.get(cacheKey);
            if (cached != null) return cached;
        }
        if (!allowParse || ctx == null) return "";
        String found = "";
        try {
            InputStream in = ctx.getContentResolver().openInputStream(uri);
            if (in != null) found = readEpubSeries(in);
        } catch (Throwable ignored) {
        }
        synchronized (SERIES_CACHE) {
            if (SERIES_CACHE.size() > 1000) SERIES_CACHE.clear();
            SERIES_CACHE.put(cacheKey, found);
        }
        return found;
    }

    private static String readEpubSeries(InputStream stream) {
        ZipInputStream zip = null;
        try {
            zip = new ZipInputStream(stream);
            ZipEntry entry;
            byte[] buf = new byte[4096];
            while ((entry = zip.getNextEntry()) != null) {
                String name = entry.getName() == null ? "" : entry.getName().toLowerCase(Locale.US);
                if (!entry.isDirectory() && name.endsWith(".opf")) {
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
                } else if ("collection-type".equalsIgnoreCase(property)
                        && "series".equalsIgnoreCase(content == null ? "" : content.trim())
                        && refines != null) {
                    String named = collections.get(refines);
                    if (named != null) calibre = named;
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

    // ------------------------------------------------------------------
    // Reflection helpers (no RecyclerView inner classes)
    // ------------------------------------------------------------------

    private static Object adapterOf(RecyclerView parent) {
        try {
            return parent.getClass().getMethod("getAdapter").invoke(parent);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object layoutManagerOf(RecyclerView parent) {
        try {
            return parent.getClass().getMethod("getLayoutManager").invoke(parent);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int spanCount(RecyclerView parent) {
        try {
            Object lm = layoutManagerOf(parent);
            if (lm == null) return 1;
            Object span = lm.getClass().getMethod("getSpanCount").invoke(lm);
            return span instanceof Integer ? Math.max(1, (Integer) span) : 1;
        } catch (Throwable ignored) {
            return 1;
        }
    }

    private static View itemView(Object holder) {
        if (holder == null) return null;
        try {
            Field f = holder.getClass().getField("itemView");
            Object v = f.get(holder);
            return v instanceof View ? (View) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void ensureContext(Object adapter) {
        if (appContext != null || adapter == null) return;
        for (Field f : adapter.getClass().getDeclaredFields()) {
            try {
                f.setAccessible(true);
                Object value = f.get(adapter);
                if (value == null) continue;
                Object context = value.getClass().getMethod("getContext").invoke(value);
                if (context instanceof Context) {
                    appContext = ((Context) context).getApplicationContext();
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static Object field(Object owner, String name) {
        if (owner == null) return null;
        try {
            Field f = owner.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(owner);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Object> docsFrom(Object adapter) {
        if (adapter == null) return null;
        Object named = field(adapter, "e");
        if (named instanceof List) return (List<Object>) named;
        for (Field f : adapter.getClass().getDeclaredFields()) {
            if (!List.class.isAssignableFrom(f.getType())) continue;
            try {
                f.setAccessible(true);
                Object value = f.get(adapter);
                if (value instanceof List) {
                    List<?> list = (List<?>) value;
                    if (list.isEmpty() || (list.get(0) != null
                            && list.get(0).getClass().getName().startsWith("ha.d0"))) {
                        return (List<Object>) value;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static int firstDocPosition(Object adapter) {
        Object h = field(adapter, "h");
        if (h instanceof Integer) return Math.max(0, ((Integer) h) + 1);
        return 0;
    }

    private static int groupStart(List<?> docs, int index) {
        String key = groupKey(docs.get(index), false);
        if (key.isEmpty()) return index;
        int start = index;
        while (start > 0 && key.equals(groupKey(docs.get(start - 1), false))) start--;
        return start;
    }

    private static float dp(Context ctx, float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                ctx.getResources().getDisplayMetrics());
    }
}
