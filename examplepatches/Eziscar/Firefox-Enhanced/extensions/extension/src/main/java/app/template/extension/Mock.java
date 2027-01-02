package app.template.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

/** A live, scaled drawing of the browser's home page with the current settings applied. */
final class Mock extends View implements SharedPreferences.OnSharedPreferenceChangeListener {
    static final int PORTRAIT = 0, LANDSCAPE = 1, SIDEBAR = 2, PAGE = 3;
    private Bitmap wallpaper;
    private boolean looked;
    private final int kind;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SharedPreferences mods, side, firefox, weather;
    private float u;
    private Canvas c;

    /** Set while the "When scrolling" setting is open. */
    boolean scrolling;

    private boolean previewScrolled() {
        return scrolling;
    }

    Mock(Context context, int kind) {
        super(context);
        this.kind = kind;
        mods = context.getSharedPreferences("firefox_mods", 0);
        side = context.getSharedPreferences("fxmods_sidebar", 0);
        firefox = context.getSharedPreferences("fenix_preferences", 0);
        weather = context.getSharedPreferences("firefox_mods_weather", 0);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        for (SharedPreferences p : new SharedPreferences[] {mods, side, firefox, weather}) {
            p.registerOnSharedPreferenceChangeListener(this);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        for (SharedPreferences p : new SharedPreferences[] {mods, side, firefox, weather}) {
            p.unregisterOnSharedPreferenceChangeListener(this);
        }
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
        invalidate();
    }

    private void box(float l, float t, float r, float b, float radius, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        c.drawRoundRect(l * u, t * u, r * u, b * u, radius * u, radius * u, paint);
    }

    private void word(String text, float x, float y, float size, int color, Paint.Align align) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setTextSize(size * u);
        paint.setTextAlign(align);
        c.drawText(text, x * u, y * u, paint);
    }

    /** Firefox's buttons as line drawings: 0 back, 1 forward, 2 home, 3 tabs, 4 menu. */
    private void button(int which, float x, float y, int color) {
        paint.setColor(color);
        paint.setStrokeWidth(2 * u);
        paint.setStyle(Paint.Style.STROKE);
        Path p = new Path();
        if (which < 2) {
            float d = which == 0 ? -1 : 1;
            p.moveTo((x - 8 * d) * u, y * u);
            p.lineTo((x + 8 * d) * u, y * u);
            p.moveTo((x + d) * u, (y - 7) * u);
            p.lineTo((x + 8 * d) * u, y * u);
            p.lineTo((x + d) * u, (y + 7) * u);
        } else if (which == 2) {
            p.moveTo((x - 8) * u, (y - 1) * u);
            p.lineTo(x * u, (y - 8) * u);
            p.lineTo((x + 8) * u, (y - 1) * u);
            p.lineTo((x + 8) * u, (y + 8) * u);
            p.lineTo((x - 8) * u, (y + 8) * u);
            p.close();
        } else if (which == 3) {
            p.addRoundRect((x - 8) * u, (y - 8) * u, (x + 8) * u, (y + 8) * u, 3 * u, 3 * u,
                    Path.Direction.CW);
            word("1", x, y + 4, 11, color, Paint.Align.CENTER);
            paint.setStyle(Paint.Style.STROKE);
        } else {
            paint.setStyle(Paint.Style.FILL);
            for (int i = -1; i < 2; i++) c.drawCircle(x * u, (y + 6 * i) * u, 2 * u, paint);
            return;
        }
        c.drawPath(p, paint);
    }

    @Override
    protected void onMeasure(int width, int height) {
        setMeasuredDimension(MeasureSpec.getSize(width), MeasureSpec.getSize(height));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        c = canvas;
        boolean wide = kind == LANDSCAPE;
        // The phone's own shape, in dp, so everything keeps its real proportions.
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        float shortSide = Math.min(metrics.widthPixels, metrics.heightPixels) / metrics.density;
        float longSide = Math.max(metrics.widthPixels, metrics.heightPixels) / metrics.density;
        float w = wide ? longSide : shortSide, h = wide ? shortSide : longSide;
        u = Math.min(getWidth() / w, getHeight() / h);
        if (u <= 0) return;
        c.save();
        c.translate((getWidth() - w * u) / 2, (getHeight() - h * u) / 2);
        Path screen = new Path();
        screen.addRoundRect(0, 0, w * u, h * u, 24 * u, 24 * u, Path.Direction.CW);
        c.clipPath(screen);
        Context x = getContext();
        boolean night = Reflect.night(x);
        int text = night ? 0xFFE6E1E5 : 0xFF1D1B20;
        int surface = FirefoxMods.surfaceOf(x);
        int field = Cards.color(x);
        int page = surface;
        int accent = Pages.accent(x);
        box(0, 0, w, h, 0, surface);

        if (kind == PAGE) {
            webPage(w, h, surface, field, text, accent);
        } else if (kind == LANDSCAPE) {
            site(w, h, 0);
        } else {
            picture(w, h);
            home(w, wide, text, field, accent, page);
        }

        // Navigation.
        int shape = mods.getInt("shape", 0);
        int type = mods.getInt("landscape", 2);
        float gap = mods.getInt("bottom_gap", 8);
        float round = shape == 2 ? 14 : 26;
        if (wide) {
            landscape(w, h, shape, type, gap, surface, field, text);
        } else {
            boolean floating = shape != 3;
            float inset = floating ? w * (100 - mods.getInt("width", 92)) / 200 : 0;
            float tall = 52 + mods.getInt("height", 0);
            float bottom = h - (floating ? gap : 0);
            float r = floating ? Math.min(round, tall / 2) : 0;
            box(inset, bottom - tall, w - inset, bottom, r, surface);
            int look = mods.getInt("style", 0);
            if (floating && look == 1) box(inset, bottom - tall, w - inset, bottom, r, accent & 0x33FFFFFF);
            if (floating && look == 2) {
                SearchWidget.frame(c, x, new RectF(inset * u, (bottom - tall) * u,
                        (w - inset) * u, bottom * u), r * u);
            }
            float from = inset + 32, step = (w - 2 * from) / 4;
            for (int i = 0; i < 5; i++) button(i, from + i * step, bottom - tall / 2, text);
        }

        if (kind == SIDEBAR && side.getBoolean("enabled", true)) {
            sidebar(w, h, mods.getInt("corners", 24), surface, field, text, accent);
        }
        c.restore();
        // A frame, so the phone stands out from a page of the same color.
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2 * metrics.density);
        paint.setColor(Reflect.night(x) ? 0xFF77767F : 0xFF9A99A3);
        float ox = (getWidth() - w * u) / 2, oy = (getHeight() - h * u) / 2, edge = metrics.density;
        canvas.drawRoundRect(ox + edge, oy + edge, ox + w * u - edge, oy + h * u - edge,
                24 * u, 24 * u, paint);
    }

    /** The wallpaper chosen in Firefox, if it has a picture. */
    private void picture(float w, float h) {
        if (!looked) {
            looked = true;
            String name = firefox.getString("pref_key_current_wallpaper", "");
            java.io.File[] files = name.isEmpty() ? null : new java.io.File(
                    new java.io.File(getContext().getFilesDir(), "wallpapers"), name).listFiles();
            if (files != null) {
                BitmapFactory.Options small = new BitmapFactory.Options();
                small.inSampleSize = 4;
                for (java.io.File file : files) {
                    if (wallpaper != null && !file.getName().startsWith("portrait")) continue;
                    Bitmap next = BitmapFactory.decodeFile(file.getPath(), small);
                    if (next != null) wallpaper = next;
                }
            }
        }
        if (wallpaper == null) return;
        float scale = Math.max(w * u / wallpaper.getWidth(), h * u / wallpaper.getHeight());
        float left = (w * u - wallpaper.getWidth() * scale) / 2;
        float top = (h * u - wallpaper.getHeight() * scale) / 2;
        c.drawBitmap(wallpaper, null, new RectF(left, top, left + wallpaper.getWidth() * scale,
                top + wallpaper.getHeight() * scale), paint);
    }

    /** Firefox's home page: mask, logo, search box, shortcuts and the trackers pill. */
    private void home(float w, boolean wide, int text, int field, int accent, int page) {
        Context x = getContext();
        float middle = w / 2;
        // The header, search bar and shortcuts move together with the position setting.
        float moved = wide ? 0 : Math.max(-40, mods.getInt("search_offset", 0));
        c.save();
        c.translate(0, moved * u);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2 * u);
        paint.setColor(text);
        c.drawOval((w - 34) * u, 66 * u, (w - 14) * u, 78 * u, paint);
        Drawable logo = Header.themed(x, "fenixWordmarkLogo");
        if (logo == null) logo = x.getApplicationInfo().loadIcon(x.getPackageManager());
        boolean icon = mods.getBoolean("header_logo", true);
        String name = Header.name(mods);
        paint.setTypeface(Font.wordmark(x));
        paint.setTextSize(36 * u);
        float side1 = mods.getInt("header_size", 40);
        float wide1 = paint.measureText(name) / u + (icon ? side1 + 8 : 0);
        float from = middle - Math.min(wide1, w - 40) / 2;
        if (icon) {
            float top = 133 - side1 / 2, radius = side1 * mods.getInt("header_round", 0) / 100f;
            c.save();
            Path clip = new Path();
            clip.addRoundRect(from * u, top * u, (from + side1) * u, (top + side1) * u,
                    radius * u, radius * u, Path.Direction.CW);
            c.clipPath(clip);
            logo.setBounds((int) (from * u), (int) (top * u), (int) ((from + side1) * u),
                    (int) ((top + side1) * u));
            logo.draw(c);
            c.restore();
            from += side1 + 8;
        }
        word(name, from, 146, 36, text, Paint.Align.LEFT);
        paint.setTypeface(Typeface.DEFAULT);
        float half = Math.min(w - 32, 600) / 2;
        box(middle - half, 192, middle + half, 248, 28, field);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(text);
        paint.setStrokeWidth(2 * u);
        c.drawCircle((middle - half + 26) * u, 219 * u, 7 * u, paint);
        c.drawLine((middle - half + 31) * u, 224 * u, (middle - half + 36) * u, 229 * u, paint);
        word("Search or enter address", middle - half + 56, 225, 16, 0xFF9A99A3, Paint.Align.LEFT);
        if (wide || !Pages.firefox(x, "pref_key_show_top_sites", true)) {
            c.restore();
            return;
        }
        String[] names = {"Wikipedia", "YouTube", "GitHub", "Reddit", "Mozilla", "News", "Maps"};
        int[] colors = {0xFFECECEC, 0xFFFF0033, 0xFF24292F, 0xFFFF4500, accent, 0xFF1E8E3E, 0xFF1A73E8};
        float cell = (w - 24) / 4;
        for (int i = 0; i < names.length; i++) {
            float cx = 12 + cell * (i % 4 + 0.5f), cy = 322 + i / 4 * 114;
            if (mods.getBoolean("shortcut_back", true)) {
                float half2 = Math.max(60, mods.getInt("shortcut_size", 36) + 16) / 2f;
                box(cx - half2, cy - half2, cx + half2, cy + half2, half2, field);
            }
            float side = mods.getInt("shortcut_size", 36);
            box(cx - side / 2, cy - side / 2, cx + side / 2, cy + side / 2,
                    side * mods.getInt("shortcut_round", 24) / 100f, colors[i]);
            word(names[i].substring(0, 1), cx, cy + 6, 18, i == 0 ? 0xFF222222 : 0xFFFFFFFF,
                    Paint.Align.CENTER);
            if (mods.getBoolean("shortcut_labels", true)) {
                word(names[i], cx, cy + 48, 13, text, Paint.Align.CENTER);
            }
        }
        box(middle - 90, 520, middle + 90, 556, 18, field);
        word("15 trackers blocked", middle, 543, 14, text, Paint.Align.CENTER);
        c.restore();
        if (weather.getBoolean("on", true)) {
            float wide2 = weather.getInt("wide", 100), high = weather.getInt("height", 34);
            float px = 8 + Math.max(0, w - wide2 - 16) * weather.getInt("across", 0) / 100f;
            float py = 40 + 15 + weather.getInt("down", 0);
            box(px, py, px + wide2, py + high, Math.min(weather.getInt("round", 28), high / 2), field);
            word(weather.getString("text", "⛅  24°C"), px + wide2 / 2, py + high / 2 + 5,
                    Math.min(14, high * 0.46f), text, Paint.Align.CENTER);
        }
    }

    /** A plain sample website from the given height down. */
    private void site(float w, float h, float top) {
        box(0, top, w, h, 0, 0xFFF9F9FB);
        box(20, top + 24, w * 0.6f, top + 44, 6, 0xFF33323A);
        box(20, top + 64, w - 20, top + 224, 14, 0xFFD9D8E0);
        for (int i = 0; i < 9; i++) {
            box(20, top + 248 + i * 30, w - 20 - i % 3 * 40, top + 260 + i * 30, 6, 0xFFC4C3CC);
        }
    }

    private void landscape(float w, float h, int shape, int type, float gap, int surface,
            int field, int text) {
        float round = shape == 2 ? 14 : 26, t = h - gap - 52;
        if (shape == 3) {
            box(0, 0, w, 56, 0, surface);
            box(16, 6, w - 160, 50, mods.getInt("corners", 24), field);
            int[] icons = {0, 1, 3, 4};
            for (int i = 0; i < 4; i++) button(icons[i], w - 128 + i * 34, 28, text);
        } else if (type == 3) {
            box(0, 0, w, 56, 0, surface);
            for (int i = 0; i < 3; i++) button(i, 32 + i * 48, 28, text);
            box(160, 8, w - 112, 48, mods.getInt("corners", 24), field);
            word("mozilla.org", 180, 33, 14, text, Paint.Align.LEFT);
            button(3, w - 76, 28, text);
            button(4, w - 32, 28, text);
        } else {
            float search;
            if (type == 2) {
                box(0, h - 56, w, h, 0, surface);
                for (int i = 0; i < 5; i++) button(i, 36 + i * (w - 184) / 4, h - 28, text);
                search = w - 104;
                t = h - 54;
            } else if (type == 1) {
                box(12, t, 166, t + 52, round, surface);
                box(w - 126, t, w - 12, t + 52, round, surface);
                for (int i = 0; i < 3; i++) button(i, 40 + i * 49, t + 26, text);
                for (int i = 3; i < 5; i++) button(i, w - 98 + (i - 3) * 56, t + 26, text);
                search = w - 186;
            } else {
                box(w - 280, t, w - 12, t + 52, round, surface);
                for (int i = 0; i < 5; i++) button(i, w - 244 + i * 49, t + 26, text);
                search = w - 340;
            }
            box(search, t, search + 52, t + 52, 26, surface);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * u);
            paint.setColor(text);
            c.drawCircle((search + 24) * u, (t + 24) * u, 7 * u, paint);
            c.drawLine((search + 29) * u, (t + 29) * u, (search + 35) * u, (t + 35) * u, paint);
        }
    }

    /** A website with the address bar over it, for the address bar's own settings. */
    private void webPage(float w, float h, int surface, int field, int text, int accent) {
        float corner = mods.getInt("corners", 24);
        int design = mods.getInt("corner_style", 1);
        int scroll = mods.getInt("scroll", 2);
        float top = 112;
        // "When scrolling" previews the scrolled page.
        boolean scrolled = previewScrolled();
        if (scrolled && scroll != 0) top = scroll == 2 ? 40 : 0;
        site(w, h, top);
        if (top > 0) box(0, 0, w, top, 0, surface);
        if (top == 112) {
            box(16, 52, w - 16, 104, 26, field);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(text);
            paint.setStrokeWidth(2 * u);
            c.drawCircle(40 * u, 78 * u, 8 * u, paint);
            word("mozilla.org", 62, 84, 16, text, Paint.Align.LEFT);
        }
        if (design == 1 && top > 0) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(surface);
            FirefoxMods.Wedges.draw(c, paint, 0, top * u, w * u, corner * u, true);
        }
        if (top != 112) return;
        int progress = mods.getInt("progress", 0);
        float thick = mods.getInt("progress_width", progress == 0 ? 30 : 20) / 10f;
        float edge = design == 1 ? corner * u : 0;
        if (progress == 0) LoadingBar.line(c, edge, top * u, w * u - 2 * edge, 0, false, accent, -thick, thick, 60);
        if (progress == 1) LoadingBar.line(c, 0, top * u, w * u, edge, true, accent, 0, thick, 60);
        RectF box = new RectF(16 * u, 52 * u, (w - 16) * u, 104 * u);
        if (progress == 2) LoadingBar.around(c, box, accent, thick, 60);
        if (progress == 3) LoadingBar.inside(c, box, accent, thick, 60);
    }

    private void sidebar(float w, float h, float corner, int surface, int field, int text, int accent) {
        boolean right = side.getBoolean("right", false);
        box(0, 0, w, h, 0, 0x66000000);
        float wide = Math.min(360, w * 0.8f), l = right ? w - wide : 0, end = l + wide;
        box(l, 0, end, h, corner, surface);
        word("Bookmarks", l + 20, 64, 28, text, Paint.Align.LEFT);
        box(l + 16, 84, end - 16, 128, Math.min(corner, 22), field);
        word("Search", l + 52, 111, 14, 0xFF9A99A3, Paint.Align.LEFT);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2 * u);
        paint.setColor(text);
        c.drawCircle((l + 34) * u, 105 * u, 6 * u, paint);
        float y = 144;
        int[] colors = {0xFFFF0033, 0xFF24292F, 0xFF1A73E8, 0xFFFF4500, 0xFF1E8E3E};
        if (side.getBoolean("favorites", true)) {
            float cell = (wide - 32) / 5;
            for (int i = 0; i < 5; i++) {
                float cx = l + 16 + cell * (i + 0.5f);
                if (side.getBoolean("icon_back", false)) {
                    box(cx - 23, y, cx + 23, y + 46, Math.min(corner, 23), field);
                }
                box(cx - 14, y + 9, cx + 14, y + 37, 8, colors[i]);
                word("YGWRM".substring(i, i + 1), cx, y + 29, 14, 0xFFFFFFFF, Paint.Align.CENTER);
            }
            y += 62;
        }
        boolean tabs = side.getBoolean("tabs", true);
        y = list(l, end, y, corner, field, text, accent, new String[] {"Mobile Bookmarks", "Reading", "GitHub"}, 2);
        if (tabs) {
            word("Open tabs", l + 20, y + 26, 14, accent, Paint.Align.LEFT);
            list(l, end, y + 38, corner, field, text, accent, new String[] {"mozilla.org", "Wikipedia"}, 0);
        }
        box(l + 16, h - 68, l + 140, h - 20, Math.min(corner, 24), accent);
        word("+  Add", l + 78, h - 38, 15, surface, Paint.Align.CENTER);
        for (int i = 0; i < 2; i++) box(end - 64 - i * 56, h - 68, end - 16 - i * 56, h - 20, Math.min(corner, 24), field);
        word("\u26F6", end - 96, h - 37, 20, text, Paint.Align.CENTER);
        word("\u2699", end - 40, h - 37, 20, text, Paint.Align.CENTER);
    }

    /** A group of rows as the sidebar shows them; the first "folders" rows are folders. */
    private float list(float l, float end, float y, float corner, int field, int text, int accent,
            String[] names, int folders) {
        for (int i = 0; i < names.length; i++) {
            float top = i == 0 ? Math.min(corner, 26) : 4;
            float bottom = i == names.length - 1 ? Math.min(corner, 26) : 4;
            box(l + 12, y, end - 12, y + 52, Math.min(top, bottom), field);
            if (top > 4) box(l + 12, y, end - 12, y + 30, top, field);
            if (bottom > 4) box(l + 12, y + 22, end - 12, y + 52, bottom, field);
            if (i < folders) {
                box(l + 28, y + 17, l + 38, y + 23, 2, accent);
                box(l + 28, y + 20, l + 50, y + 36, 3, accent);
            } else {
                box(l + 29, y + 16, l + 49, y + 36, 6, accent);
                word(names[i].substring(0, 1).toUpperCase(), l + 39, y + 31, 12, field, Paint.Align.CENTER);
            }
            word(names[i], l + 66, y + 31, 15, text, Paint.Align.LEFT);
            y += 55;
        }
        return y + 8;
    }
}
