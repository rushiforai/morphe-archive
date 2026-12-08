package app.czyeru.extension.simpletimetracker;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.util.LruCache;
import android.util.Xml;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.graphics.PathParser;

import org.xmlpull.v1.XmlPullParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Loads custom activity icons from {@code Android/data/com.razeeman.util.simpletimetracker/files/custom_icons/}.
 * <ul>
 *   <li>{@code .xml} (Android vector) and {@code .svg} are saved as {@code xml:<file>} / {@code svg:<file>}
 *       and drawn as white masks on {@code background} so the app tints them with the activity color.</li>
 *   <li>{@code .png} and {@code .webp} are saved as {@code img:<file>} and drawn on {@code src} so full
 *       colors stay untinted.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class CustomIcons {
    private static final String TAG = "CustomIcons";
    private static final String DIR_NAME = "custom_icons";
    private static final String PREFIX_XML = "xml:";
    private static final String PREFIX_SVG = "svg:";
    private static final String PREFIX_IMG = "img:";

    private static final int RENDER_SIZE = 96;
    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(64);
    private static final ThreadLocal<Boolean> COLLECTING = new ThreadLocal<>();

    private CustomIcons() {
    }

    public static void beginImages(int arrayId, int targetArrayId) {
        COLLECTING.set(arrayId == targetArrayId);
    }

    public static void endImages(Context context, Map<String, Integer> images, int placeholder) {
        Boolean collecting = COLLECTING.get();
        COLLECTING.remove();
        if (collecting == null || !collecting) return;

        try {
            File dir = iconsDir(context);
            if (dir == null) return;
            if (!dir.exists() && !dir.mkdirs()) return;

            File[] files = dir.listFiles();
            if (files == null) return;
            Arrays.sort(files);
            for (File file : files) {
                if (!file.isFile()) continue;
                String prefix = prefixForFile(file.getName());
                if (prefix != null) {
                    images.put(prefix + file.getName(), placeholder);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Could not list custom icons", e);
        }
    }

    /** Clears any recycled untinted bitmap before a built-in {@code ic_*} drawable binds {@code background}. */
    public static void clearImage(ImageView image) {
        image.setImageDrawable(null);
    }

    /** Tinted custom vectors already use {@code colorIconFiltered}, so skip emoji 0.3f alpha dimming. */
    public static boolean isTintedCustomIcon(String iconName) {
        return iconName != null && (iconName.startsWith(PREFIX_XML) || iconName.startsWith(PREFIX_SVG));
    }

    /** Populates picker search keywords from the custom icon filename stem. */
    public static String searchHint(String iconName, String iconSearch) {
        if (iconSearch != null && !iconSearch.isEmpty()) return iconSearch;
        String fileName = stripPrefix(iconName);
        if (fileName == null) return iconSearch == null ? "" : iconSearch;
        int dot = fileName.lastIndexOf('.');
        String stem = dot > 0 ? fileName.substring(0, dot) : fileName;
        return stem.replace('_', ' ').replace('-', ' ').replace('.', ' ').trim().toLowerCase(Locale.ROOT);
    }

    public static boolean showIconText(ImageView image, TextView textView, String text) {
        boolean untinted = text != null && text.startsWith(PREFIX_IMG);
        Drawable drawable = loadFor(image.getContext(), text);
        if (drawable == null) return false;

        applyDrawable(image, drawable, untinted);
        image.setVisibility(View.VISIBLE);
        textView.setVisibility(View.GONE);
        return true;
    }

    public static void showPickerIcon(ImageView image, String iconName) {
        image.setImageDrawable(null);
        boolean untinted = iconName != null && iconName.startsWith(PREFIX_IMG);
        Drawable drawable = loadFor(image.getContext(), iconName);
        if (drawable != null) applyDrawable(image, drawable, untinted);
    }

    private static void applyDrawable(ImageView image, Drawable drawable, boolean untinted) {
        if (untinted) {
            image.setBackground(null);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImageDrawable(drawable);
        } else {
            image.setImageDrawable(null);
            image.setBackground(drawable);
        }
    }

    private static String prefixForFile(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".xml")) return PREFIX_XML;
        if (lower.endsWith(".svg")) return PREFIX_SVG;
        if (lower.endsWith(".png") || lower.endsWith(".webp")) return PREFIX_IMG;
        return null;
    }

    private static String stripPrefix(String iconName) {
        if (iconName == null) return null;
        if (iconName.startsWith(PREFIX_XML)) return iconName.substring(PREFIX_XML.length());
        if (iconName.startsWith(PREFIX_SVG)) return iconName.substring(PREFIX_SVG.length());
        if (iconName.startsWith(PREFIX_IMG)) return iconName.substring(PREFIX_IMG.length());
        return null;
    }

    private static Drawable loadFor(Context context, String iconName) {
        String fileName = stripPrefix(iconName);
        if (fileName == null || fileName.isEmpty() || fileName.contains("/") || fileName.contains("\\")) {
            return null;
        }

        try {
            File dir = iconsDir(context);
            if (dir == null) return null;
            File file = new File(dir, fileName);
            if (!file.isFile()) return null;

            String key = iconName + "|" + file.lastModified() + "|" + file.length();
            Bitmap bitmap = CACHE.get(key);
            if (bitmap == null) {
                bitmap = iconName.startsWith(PREFIX_IMG) ? decodeRaster(file) : rasterizeVector(file);
                if (bitmap == null) return null;
                CACHE.put(key, bitmap);
            }
            return new BitmapDrawable(context.getResources(), bitmap);
        } catch (Exception e) {
            Log.w(TAG, "Could not load custom icon " + iconName, e);
            return null;
        }
    }

    private static File iconsDir(Context context) {
        File base = context.getExternalFilesDir(null);
        return base == null ? null : new File(base, DIR_NAME);
    }

    private static Bitmap decodeRaster(File file) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

        int sample = 1;
        int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
        while (maxDim / (sample * 2) >= RENDER_SIZE) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap raw = BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
        if (raw == null) return null;
        if (raw.getWidth() <= RENDER_SIZE && raw.getHeight() <= RENDER_SIZE) return raw;

        float scale = Math.min((float) RENDER_SIZE / raw.getWidth(), (float) RENDER_SIZE / raw.getHeight());
        int w = Math.max(1, Math.round(raw.getWidth() * scale));
        int h = Math.max(1, Math.round(raw.getHeight() * scale));
        Bitmap scaled = Bitmap.createScaledBitmap(raw, w, h, true);
        if (scaled != raw) raw.recycle();
        return scaled;
    }

    private static final class VectorPath {
        final String data;
        final boolean evenOdd;
        final boolean fill;
        final float strokeWidth;

        VectorPath(String data, boolean evenOdd, boolean fill, float strokeWidth) {
            this.data = data;
            this.evenOdd = evenOdd;
            this.fill = fill;
            this.strokeWidth = strokeWidth;
        }
    }

    // shortcut: parses <vector>/<svg> viewBox and <path> d/pathData (fill + stroke); <g> transforms and <circle>/<rect> primitives are skipped until needed.
    private static Bitmap rasterizeVector(File file) throws Exception {
        float minX = 0f;
        float minY = 0f;
        float viewportWidth = 24f;
        float viewportHeight = 24f;
        boolean rootFillNone = false;
        float rootStrokeWidth = 0f;
        List<VectorPath> paths = new ArrayList<>();

        try (InputStream stream = new FileInputStream(file)) {
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(stream, null);

            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    String tag = localName(parser.getName());
                    if ("vector".equals(tag) || "svg".equals(tag)) {
                        String viewBox = null;
                        Float w = null;
                        Float h = null;
                        for (int i = 0; i < parser.getAttributeCount(); i++) {
                            String name = localName(parser.getAttributeName(i));
                            String val = parser.getAttributeValue(i);
                            if ("viewportWidth".equals(name)) {
                                viewportWidth = parseDimen(val, viewportWidth);
                            } else if ("viewportHeight".equals(name)) {
                                viewportHeight = parseDimen(val, viewportHeight);
                            } else if ("viewBox".equals(name)) {
                                viewBox = val;
                            } else if ("width".equals(name)) {
                                w = parseDimen(val, -1f);
                            } else if ("height".equals(name)) {
                                h = parseDimen(val, -1f);
                            } else if ("fill".equals(name) && "none".equalsIgnoreCase(val.trim())) {
                                rootFillNone = true;
                            } else if ("stroke-width".equals(name)) {
                                rootStrokeWidth = parseDimen(val, 0f);
                            }
                        }
                        if (viewBox != null) {
                            String[] parts = viewBox.trim().split("[\\s,]+");
                            if (parts.length == 4) {
                                minX = parseDimen(parts[0], 0f);
                                minY = parseDimen(parts[1], 0f);
                                viewportWidth = parseDimen(parts[2], viewportWidth);
                                viewportHeight = parseDimen(parts[3], viewportHeight);
                            }
                        } else if ("svg".equals(tag) && w != null && h != null && w > 0f && h > 0f) {
                            viewportWidth = w;
                            viewportHeight = h;
                        }
                    } else if ("path".equals(tag)) {
                        String data = null;
                        boolean evenOdd = false;
                        Boolean explicitFill = null;
                        float strokeWidth = rootStrokeWidth;
                        boolean hasStroke = rootStrokeWidth > 0f;

                        for (int i = 0; i < parser.getAttributeCount(); i++) {
                            String name = localName(parser.getAttributeName(i));
                            String val = parser.getAttributeValue(i);
                            if ("pathData".equals(name) || "d".equals(name)) {
                                data = val;
                            } else if ("fillType".equals(name) || "fill-rule".equals(name)) {
                                evenOdd = "evenOdd".equalsIgnoreCase(val.trim());
                            } else if ("fill".equals(name) || "fillColor".equals(name)) {
                                explicitFill = !isTransparentColor(val);
                            } else if ("strokeWidth".equals(name) || "stroke-width".equals(name)) {
                                strokeWidth = parseDimen(val, strokeWidth);
                            } else if ("stroke".equals(name) || "strokeColor".equals(name)) {
                                hasStroke = !isTransparentColor(val);
                            }
                        }
                        if (data != null && !data.isEmpty()) {
                            float sw = hasStroke && strokeWidth <= 0f ? 2f : strokeWidth;
                            boolean doFill = explicitFill != null ? explicitFill : !rootFillNone;
                            if (!doFill && sw <= 0f) doFill = true;
                            paths.add(new VectorPath(data, evenOdd, doFill, sw));
                        }
                    }
                }
                event = parser.next();
            }
        }

        if (viewportWidth <= 0f || viewportHeight <= 0f || paths.isEmpty()) return null;

        float scale = Math.min(RENDER_SIZE / viewportWidth, RENDER_SIZE / viewportHeight);
        float dx = (RENDER_SIZE - viewportWidth * scale) / 2f - minX * scale;
        float dy = (RENDER_SIZE - viewportHeight * scale) / 2f - minY * scale;

        Bitmap bitmap = Bitmap.createBitmap(RENDER_SIZE, RENDER_SIZE, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.translate(dx, dy);
        canvas.scale(scale, scale);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(Color.WHITE);
        fillPaint.setStyle(Paint.Style.FILL);

        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setColor(Color.WHITE);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        RectF bounds = new RectF();
        boolean drewAnything = false;
        for (VectorPath vp : paths) {
            Path path = PathParser.createPathFromPathData(vp.data);
            if (path == null) continue;
            path.setFillType(vp.evenOdd ? Path.FillType.EVEN_ODD : Path.FillType.WINDING);
            path.computeBounds(bounds, true);
            if (bounds.isEmpty() && vp.strokeWidth <= 0f) continue;

            if (vp.fill && !bounds.isEmpty()) {
                canvas.drawPath(path, fillPaint);
                drewAnything = true;
            }
            if (vp.strokeWidth > 0f) {
                strokePaint.setStrokeWidth(vp.strokeWidth);
                canvas.drawPath(path, strokePaint);
                drewAnything = true;
            }
        }
        return drewAnything ? bitmap : null;
    }

    private static boolean isTransparentColor(String raw) {
        if (raw == null) return true;
        String v = raw.trim().toLowerCase(Locale.ROOT);
        return v.isEmpty() || "none".equals(v) || "transparent".equals(v)
            || "#00000000".equals(v) || "#0000".equals(v);
    }

    private static float parseDimen(String raw, float fallback) {
        if (raw == null) return fallback;
        String cleaned = raw.trim().replaceAll("(dp|dip|px|pt|sp)$", "").trim();
        try {
            return Float.parseFloat(cleaned);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String localName(String attributeName) {
        int colon = attributeName.indexOf(':');
        return colon < 0 ? attributeName : attributeName.substring(colon + 1);
    }
}
