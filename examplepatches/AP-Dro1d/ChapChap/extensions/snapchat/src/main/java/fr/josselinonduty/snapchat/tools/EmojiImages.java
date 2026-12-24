package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.IconView;

/**
 * Real custom emoji rendering for Snapchat text: replaces matching emoji characters with
 * ImageSpans backed by bitmaps so ValdiTextView's backing TextView draws an actual image instead
 * of the text glyph. Built-in vector emoji (Lucide paths rendered to bitmaps) work out of the box;
 * user images dropped in Android/data/com.snapchat.android/files/emoji/&lt;hex-codepoints&gt;.png
 * (for example 1f525.png or 2764-fe0f.png) override or extend the map.
 */
public final class EmojiImages {
    private static final String TAG = "SnapTweaksEmojiImg";

    private static final String[] BUILTIN_EMOJI = {
            "\uD83D\uDD25", // fire
            "\u2B50",       // star
            "\u2728",       // sparkles
            "\u2764\uFE0F", // red heart + VS16
            "\u2764",       // heart
            "\u26A1",       // zap
            "\uD83D\uDC7B", // ghost
            "\uD83E\uDD16", // robot
            "\uD83C\uDFAE", // gamepad
            "\uD83D\uDCCD", // map pin
            "\u2600\uFE0F", // sun + VS16
            "\u2600"        // sun
    };
    private static final String[] BUILTIN_ICON = {
            "flame", "star", "sparkles", "heart", "heart", "zap", "ghost", "bot", "gamepad-2", "map-pin", "sun", "sun"
    };
    private static final int[] BUILTIN_COLOR = {
            0xFFFF7A1A, 0xFFFFC83D, 0xFFFFE066, 0xFFFF4D6D, 0xFFFF4D6D, 0xFFFFD43B,
            0xFFB197FC, 0xFF4DD4FF, 0xFF51CF66, 0xFFFF6B9A, 0xFFFFB020, 0xFFFFB020
    };

    private static final Map<String, Bitmap> CACHE = new ConcurrentHashMap<>();
    private static volatile Map<String, File> externalFiles = new HashMap<>();
    private static volatile long lastExternalScan = 0L;
    private static volatile boolean loggedFirst;

    private EmojiImages() {}

    /** Returns an ImageSpan-backed CharSequence when at least one emoji image was drawn, else input. */
    public static CharSequence render(CharSequence input, float textSizePx) {
        try {
            if (input == null || input.length() == 0) return input;
            if (!Prefs.getBool(Prefs.CUSTOM_EMOJI_IMAGES_ON, false)) return input;
            Context ctx = ModOverlay.getAppContext();
            if (ctx == null) return input;
            int size = Math.max(24, Math.min(180, Math.round(textSizePx > 0f ? textSizePx * 1.12f : 42f)));
            ensureExternal(ctx);
            String s = input.toString();
            List<String> keys = new ArrayList<>();
            for (String k : BUILTIN_EMOJI) if (!keys.contains(k)) keys.add(k);
            for (String k : externalFiles.keySet()) if (!keys.contains(k)) keys.add(k);
            // Longest keys first so multi-codepoint emoji win over shorter prefixes.
            keys.sort((a, b) -> Integer.compare(b.length(), a.length()));

            SpannableStringBuilder sb = null;
            int pos = 0;
            int len = s.length();
            while (pos < len) {
                int bestIdx = -1;
                String bestKey = null;
                for (String key : keys) {
                    int idx = s.indexOf(key, pos);
                    if (idx >= 0 && (bestIdx < 0 || idx < bestIdx
                            || (idx == bestIdx && bestKey != null && key.length() > bestKey.length()))) {
                        bestIdx = idx;
                        bestKey = key;
                    }
                }
                if (bestIdx < 0 || bestKey == null) break;
                Bitmap bmp = bitmapFor(ctx, bestKey, size);
                if (bmp == null) {
                    pos = bestIdx + bestKey.length();
                    continue;
                }
                if (sb == null) sb = new SpannableStringBuilder();
                if (bestIdx > pos) sb.append(s, pos, bestIdx);
                int start = sb.length();
                sb.append('\uFFFC');
                Drawable d = new BitmapDrawable(ctx.getResources(), bmp);
                d.setBounds(0, 0, bmp.getWidth(), bmp.getHeight());
                sb.setSpan(new ImageSpan(d, ImageSpan.ALIGN_BASELINE), start, start + 1,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                if (!loggedFirst) {
                    loggedFirst = true;
                    Log.i(TAG, "rendered emoji image key=" + bestKey + " size=" + size + "px icon=" + iconFor(bestKey));
                }
                pos = bestIdx + bestKey.length();
            }
            if (sb == null) return input;
            if (pos < len) sb.append(s, pos, len);
            // Force StaticLayout in StackDrawLayout's j321 text drawable: BoringLayout.isBoring
            // rejects any ParagraphStyle span, and StaticLayout draws our ImageSpans properly.
            try {
                sb.setSpan(new android.text.style.LeadingMarginSpan.Standard(0, 0), 0, sb.length(),
                        Spanned.SPAN_INCLUSIVE_INCLUSIVE);
            } catch (Throwable ignored) {
            }
            return sb;
        } catch (Throwable t) {
            return input;
        }
    }

    public static CharSequence renderForValdiHelper(Object helper, CharSequence input) {
        float size = 42f;
        try {
            java.lang.reflect.Field f = helper.getClass().getDeclaredField("a");
            f.setAccessible(true);
            Object tv = f.get(helper);
            if (tv instanceof TextView) size = ((TextView) tv).getTextSize();
        } catch (Throwable ignored) {
        }
        return render(input, size);
    }

    public static CharSequence renderForView(Object view, CharSequence input) {
        float size = 42f;
        try {
            if (view instanceof TextView) {
                size = ((TextView) view).getTextSize();
            } else if (view instanceof View) {
                Object backing = null;
                try {
                    backing = view.getClass().getMethod("getBackingTextView").invoke(view);
                } catch (Throwable ignored) {
                }
                if (backing instanceof TextView) size = ((TextView) backing).getTextSize();
            }
        } catch (Throwable ignored) {
        }
        return render(input, size);
    }

    private static String iconFor(String key) {
        for (int i = 0; i < BUILTIN_EMOJI.length; i++) {
            if (BUILTIN_EMOJI[i].equals(key)) return BUILTIN_ICON[i];
        }
        return "external";
    }

    private static int colorFor(String key) {
        for (int i = 0; i < BUILTIN_EMOJI.length; i++) {
            if (BUILTIN_EMOJI[i].equals(key)) return BUILTIN_COLOR[i];
        }
        return 0xFFFFFFFF;
    }

    private static void ensureExternal(Context ctx) {
        long now = System.currentTimeMillis();
        if (now - lastExternalScan < 4000L) return;
        lastExternalScan = now;
        try {
            File dir = new File(ctx.getExternalFilesDir(null), "emoji");
            if (!dir.exists()) dir.mkdirs();
            File[] files = dir.listFiles();
            if (files == null) return;
            Map<String, File> map = new HashMap<>();
            for (File f : files) {
                if (f == null || !f.isFile()) continue;
                String name = f.getName();
                int dot = name.lastIndexOf('.');
                String base = dot > 0 ? name.substring(0, dot) : name;
                String ext = dot > 0 ? name.substring(dot + 1).toLowerCase(java.util.Locale.US) : "";
                if (!(ext.equals("png") || ext.equals("webp") || ext.equals("jpg") || ext.equals("jpeg"))) continue;
                String key = emojiFromFileBase(base);
                if (key != null && !key.isEmpty()) map.put(key, f);
            }
            externalFiles = map;
        } catch (Throwable ignored) {
        }
    }

    /** 1f525 -> U+1F525; 2764-fe0f -> U+2764 U+FE0F; otherwise treat the base name as the literal key. */
    private static String emojiFromFileBase(String base) {
        if (base == null || base.isEmpty()) return null;
        String[] parts = base.split("[-_]");
        StringBuilder sb = new StringBuilder();
        boolean hexOk = true;
        for (String part : parts) {
            if (part.isEmpty() || part.length() > 6 || !part.matches("[0-9a-fA-F]+")) {
                hexOk = false;
                break;
            }
            try {
                int cp = Integer.parseInt(part, 16);
                if (!Character.isValidCodePoint(cp)) {
                    hexOk = false;
                    break;
                }
                sb.appendCodePoint(cp);
            } catch (Throwable t) {
                hexOk = false;
                break;
            }
        }
        return hexOk ? sb.toString() : base;
    }

    /** Parses the absolute-command 24x24 Lucide path spec used by Icons. */
    private static android.graphics.Path buildPath(String spec) {
        android.graphics.Path path = new android.graphics.Path();
        String spaced = spec.replaceAll("([MLCQZ])", " $1 ");
        String[] tok = spaced.trim().split("\\s+");
        int i = 0;
        float cx = 0f, cy = 0f, sx = 0f, sy = 0f;
        char cmd = 0;
        while (i < tok.length) {
            String t = tok[i];
            if (t.isEmpty()) { i++; continue; }
            char c = t.charAt(0);
            if (c == 'M' || c == 'L' || c == 'C' || c == 'Q' || c == 'Z') {
                cmd = c;
                i++;
                if (c == 'Z') {
                    path.close();
                    cx = sx; cy = sy;
                    continue;
                }
            }
            if (i >= tok.length) break;
            try {
                if (cmd == 'M') {
                    cx = Float.parseFloat(tok[i++]); cy = Float.parseFloat(tok[i++]);
                    path.moveTo(cx, cy); sx = cx; sy = cy; cmd = 'L';
                } else if (cmd == 'L') {
                    cx = Float.parseFloat(tok[i++]); cy = Float.parseFloat(tok[i++]);
                    path.lineTo(cx, cy);
                } else if (cmd == 'Q') {
                    float x1 = Float.parseFloat(tok[i++]), y1 = Float.parseFloat(tok[i++]);
                    cx = Float.parseFloat(tok[i++]); cy = Float.parseFloat(tok[i++]);
                    path.quadTo(x1, y1, cx, cy);
                } else if (cmd == 'C') {
                    float x1 = Float.parseFloat(tok[i++]), y1 = Float.parseFloat(tok[i++]);
                    float x2 = Float.parseFloat(tok[i++]), y2 = Float.parseFloat(tok[i++]);
                    cx = Float.parseFloat(tok[i++]); cy = Float.parseFloat(tok[i++]);
                    path.cubicTo(x1, y1, x2, y2, cx, cy);
                } else {
                    i++;
                }
            } catch (Throwable t2) {
                break;
            }
        }
        return path;
    }

    private static Bitmap bitmapFor(Context ctx, String key, int size) {
        String cacheKey = key + "@" + size;
        Bitmap cached = CACHE.get(cacheKey);
        if (cached != null && !cached.isRecycled()) return cached;
        File ext = externalFiles.get(key);
        if (ext != null) {
            try {
                Bitmap src = BitmapFactory.decodeFile(ext.getAbsolutePath());
                if (src != null) {
                    Bitmap scaled = Bitmap.createScaledBitmap(src, size, size, true);
                    if (scaled != src) src.recycle();
                    CACHE.put(cacheKey, scaled);
                    return scaled;
                }
            } catch (Throwable ignored) {
            }
        }
        String icon = iconFor(key);
        if ("external".equals(icon)) return null;
        try {
            Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            android.graphics.Paint disc = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            disc.setColor(colorFor(key));
            canvas.drawCircle(size / 2f, size / 2f, size * 0.46f, disc);
            // White Lucide glyph drawn directly onto the bitmap from Icons.path(key).
            String spec = fr.josselinonduty.snapchat.ui.Icons.path(icon);
            if (spec != null && !spec.isEmpty()) {
                android.graphics.Path path = buildPath(spec);
                android.graphics.Paint glyph = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                glyph.setStyle(android.graphics.Paint.Style.STROKE);
                glyph.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                glyph.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                glyph.setColor(0xFFFFFFFF);
                glyph.setStrokeWidth(2.1f);
                int inner = Math.max(8, Math.round(size * 0.68f));
                float scale = inner / 24f;
                canvas.save();
                canvas.translate((size - inner) / 2f, (size - inner) / 2f);
                canvas.scale(scale, scale);
                canvas.drawPath(path, glyph);
                canvas.restore();
            }
            CACHE.put(cacheKey, bmp);
            return bmp;
        } catch (Throwable t) {
            return null;
        }
    }
}
