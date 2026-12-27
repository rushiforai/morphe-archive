package dev.mozkey.bridge;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ImageDecoder;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.LocaleList;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The 「液体ガラス」 theme's picture and look (from Gboard's theme list). The keyboard is open under it
 * and follows every change at once.
 */
public final class GlassActivity extends Activity {
    static final String CARD = "card";
    static final String ADD = "+";  // for a card: the user picks a picture
    private static final int PICK = 4201;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<Runnable> refreshers = new ArrayList<>();
    private SettingsActivity.Palette c;
    private SharedPreferences prefs;
    private EditText field, twin;

    @Override
    protected void onCreate(Bundle state) {
        setTheme(android.R.style.Theme_DeviceDefault_DayNight);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        c = new SettingsActivity.Palette(this);
        prefs = Settings.prefs(this);
        Window w = getWindow();
        w.setBackgroundDrawable(new ColorDrawable(c.background));
        setContentView(build());
        Edge.toEdge(w, c.dark);
        if (state == null) choose(getIntent().getStringExtra(CARD));
        field.requestFocus();
        show();
    }

    private void choose(String picture) {
        if (picture == null) return;
        if (ADD.equals(picture)) {
            pick();
            return;
        }
        if (GlassThemes.use(this, picture)) hop();
        show();
    }

    /**
     * Gboard takes up another theme with the next text field, not while its keyboard stays open:
     * the cursor goes to a field nobody sees and comes back.
     */
    private void hop() {
        later = !hasWindowFocus();  // under a dialog or the picker no field gets the keyboard
        if (later) return;
        android.view.WindowInsets in = field.getRootWindowInsets();
        if (in == null || !in.isVisible(android.view.WindowInsets.Type.ime())) return;
        main.removeCallbacks(back);
        twin.requestFocus();
        main.postDelayed(back, 200);
    }

    private final Runnable back = () -> field.requestFocus();
    private boolean later;

    @Override
    public void onWindowFocusChanged(boolean has) {
        super.onWindowFocusChanged(has);
        // The keyboard may still be on its way back up.
        if (has && later) main.postDelayed(this::hop, 400);
    }

    private void show() {
        for (Runnable r : refreshers) r.run();
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    // ------------------------------------------------------------------ the user's own picture

    private void pick() {
        try {
            startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("image/*"), PICK);
        } catch (Throwable t) {
            Toast.makeText(this, "画像を選ぶアプリが見つかりません", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK || result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        SegmentStrip.runOffMain(() -> {
            boolean ok = false;
            List<String> names = Glass.owns(this);
            String name = Glass.OWN + Long.toString(System.currentTimeMillis(), 36);
            File to = Glass.ownFile(this, name), tmp = new File(to.getPath() + ".tmp");
            try {
                // Turned upright by the decoder, and no larger than a keyboard needs. Nothing else
                // of the file (place, date) is kept.
                Bitmap b = ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(), uri), (d, info, src) -> {
                    int w = info.getSize().getWidth(), h = info.getSize().getHeight();
                    float s = Math.min(1f, 2400f / Math.max(w, h));
                    d.setTargetSize(Math.max(1, Math.round(w * s)), Math.max(1, Math.round(h * s)));
                    d.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                });
                try (FileOutputStream out = new FileOutputStream(tmp)) {
                    ok = b.compress(Bitmap.CompressFormat.JPEG, 92, out);
                }
                ok = ok && tmp.renameTo(to);
            } catch (Throwable t) {
                Log.e("MozkeyGlass", "own picture", t);
            }
            final boolean done = ok;
            main.post(() -> {
                if (!done) {
                    Toast.makeText(this, "この画像は読み込めませんでした", Toast.LENGTH_LONG).show();
                    return;
                }
                names.add(name);
                Glass.setOwns(this, names);
                choose(name);
            });
        });
    }

    // ------------------------------------------------------------------ screen

    private TextView text(String s, float sp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        return t;
    }

    private View round(int icon, String says, Runnable tap) {
        FrameLayout f = new FrameLayout(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(c.surfaceHighest);
        f.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), g, null));
        ImageView i = new ImageView(this);
        i.setImageDrawable(new LucideIcon(icon, c.onSurface));
        f.addView(i, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        f.setContentDescription(says);
        f.setOnClickListener(v -> tap.run());
        return f;
    }

    private View build() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Rect r = Edge.room(insets, true);
            v.setPadding(dp(16) + r.left, r.top + dp(8), dp(16) + r.right, r.bottom + dp(10));
            return Edge.consumed(insets);
        });

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(round(LucideIcon.ARROW_LEFT, "戻る", this::finish), new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, -2, 1f);
        tl.setMarginStart(dp(12));
        top.addView(text("液体ガラス", 22, c.onSurface), tl);
        top.addView(round(LucideIcon.ROTATE_CCW, "見た目を初期値に戻す", this::reset), new LinearLayout.LayoutParams(dp(48), dp(48)));
        root.addView(top);

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        head(list, "背景の画像");
        list.addView(pictures());
        sliders(list, Glass.PLACE);
        list.addView(remove = action("この画像を削除", LucideIcon.TRASH, this::askRemove));
        refreshers.add(() -> remove.setVisibility(GlassThemes.inUse(this) && Glass.isOwn(Glass.look(this).picture)
            ? View.VISIBLE : View.GONE));
        note(list, () -> "設定はすべて、画像ごとに保存されます。");
        head(list, "上部（アイコン欄と候補の後ろ）");
        sliders(list, Glass.GROUND);
        head(list, "下部（キーボードの下の帯）");
        sliders(list, Glass.FOOT);
        head(list, "ポップアップ");
        sliders(list, Glass.POPUP);
        note(list, () -> "文節の区切りを動かすつまみ");
        list.addView(choice(new String[] {"両隣の文字を拡大", "拡大しない"}, () -> Glass.look(this).loupe ? 0 : 1, i -> {
            prefs.edit().putString(Glass.LOUPE, i == 0 ? "on" : "off").commit();
            Glass.onSettingsChanged(this);
        }), below(8));
        head(list, "ガラスの種類");
        list.addView(choice(Glass.KIND_NAMES, () -> Glass.kindOf(this), i -> {
            // Each kind has its own start values.
            SharedPreferences.Editor e = prefs.edit().putString(Glass.KIND, Glass.KINDS[i]);
            for (Glass.Knob k : Glass.LOOK) e.remove(k.key);
            e.apply();
        }));
        sliders(list, Glass.LOOK);
        head(list, "アクセントカラー");
        list.addView(accents());
        note(list, () -> "Enterキー、✓ボタン、選んでいる文節などの色です。「自動」は、背景の画像で目立つ色になります。"
            + "明るさは、文字が読めるように合わせます。");
        head(list, "文字とガラスの色");
        list.addView(choice(Glass.INK_NAMES, () -> {
            String v = Settings.string(this, Glass.INK, Glass.INKS[0]);
            for (int i = 0; i < Glass.INKS.length; i++) if (Glass.INKS[i].equals(v)) return i;
            return 0;
        }, i -> {
            SharedPreferences.Editor e = prefs.edit();
            if (Glass.INKS[i].equals("own")) {  // starts from what is there
                int now = Glass.letters(this);
                if (!prefs.contains(Glass.LETTER)) e.putString(Glass.LETTER, Glass.LETTERS[now]);
                if (!prefs.contains(Glass.TONE.key)) e.putInt(Glass.TONE.key, Glass.light(Glass.LETTER_INKS[now]) ? -35 : 35);
            }
            e.putString(Glass.INK, Glass.INKS[i]).commit();
            ink();
        }));
        LinearLayout own = new LinearLayout(this);
        own.setOrientation(LinearLayout.VERTICAL);
        sliders(own, new Glass.Knob[] {Glass.TONE});
        own.addView(letters());
        list.addView(own);
        refreshers.add(() -> own.setVisibility(isOwn() ? View.VISIBLE : View.GONE));
        note(list, () -> isOwn() ? "ガラスは決めたとおりの濃さになります。文字が読みにくいときは、明るさか文字の色を変えてください。"
            : "文字が読みにくい場所は、自動で少し濃くなります。");
        TextView off = pill("液体ガラスをやめる", c.surfaceHighest, c.onSurface);
        off.setOnClickListener(v -> {
            GlassThemes.leave(this);
            finish();
        });
        LinearLayout.LayoutParams ol = new LinearLayout.LayoutParams(-1, dp(52));
        ol.topMargin = dp(20);
        ol.bottomMargin = dp(20);
        list.addView(off, ol);
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        field = new EditText(this);
        field.setHint("ここで試し書き");
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        field.setTextColor(c.onSurface);
        field.setHintTextColor(c.onSurfaceVariant);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        field.setImeHintLocales(new LocaleList(Locale.JAPANESE));
        field.setPadding(dp(16), dp(12), dp(16), dp(12));
        field.setMaxLines(2);
        GradientDrawable box = new GradientDrawable();
        box.setColor(c.surface);
        box.setCornerRadius(dp(20));
        field.setBackground(box);
        LinearLayout.LayoutParams fl = new LinearLayout.LayoutParams(-1, -2);
        fl.topMargin = dp(8);
        root.addView(field, fl);
        twin = new EditText(this);
        twin.setInputType(field.getInputType());
        twin.setImeHintLocales(new LocaleList(Locale.JAPANESE));
        twin.setAlpha(0);
        twin.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        root.addView(twin, new LinearLayout.LayoutParams(dp(1), dp(1)));
        return root;
    }

    private View remove;

    private void askRemove() {
        String p = Glass.look(this).picture;
        if (!Glass.isOwn(p)) return;
        new android.app.AlertDialog.Builder(this)
            .setMessage("「" + GlassThemes.name(this, p) + "」とその設定を削除しますか？")
            .setNegativeButton("キャンセル", null)
            .setPositiveButton("削除", (d, w) -> {
                List<String> all = GlassThemes.pictures(this);
                int at = all.indexOf(p);
                choose(all.get(Math.max(0, at - 1)));
                Glass.forget(this, p);
                show();
            })
            .show();
    }

    private boolean isOwn() {
        return Glass.INKS[3].equals(Settings.string(this, Glass.INK, Glass.INKS[0]));
    }

    private interface Text {
        String get();
    }

    private void note(LinearLayout list, Text s) {
        TextView t = text("", 13, c.onSurfaceVariant);
        refreshers.add(() -> t.setText(s.get()));
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, -2);
        l.topMargin = dp(10);
        list.addView(t, l);
    }

    private LinearLayout.LayoutParams below(int dp) {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, -2);
        l.topMargin = dp(dp);
        return l;
    }

    private View action(String s, int icon, Runnable tap) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), 0, dp(12), 0);
        row.setMinimumHeight(dp(48));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), null, new ColorDrawable(0xFFFFFFFF)));
        ImageView i = new ImageView(this);
        i.setImageDrawable(new LucideIcon(icon, c.onSurface));
        row.addView(i, new LinearLayout.LayoutParams(dp(20), dp(20)));
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-2, -2);
        l.setMarginStart(dp(10));
        row.addView(text(s, 14, c.onSurface), l);
        row.setOnClickListener(v -> tap.run());
        return row;
    }

    /** The colours Gboard's letters can have. */
    private View letters() {
        return dots(row -> {
            int now = Glass.letters(this);
            for (int i = 0; i < Glass.LETTERS.length; i++) {
                final int k = i;
                dot(row, Glass.LETTER_INKS[i], Glass.LETTER_NAMES[i], "文字の色 ", i == now,
                    () -> prefs.edit().putString(Glass.LETTER, Glass.LETTERS[k]).commit());
            }
        });
    }

    /** The accent: what the picture proposes, then colours that are always there; each as it will be seen. */
    private View accents() {
        return dots(row -> {
            Glass.Look l = Glass.look(this);
            int[] of = Glass.proposals(this, l.picture);
            boolean seen = l.accent == 0;
            for (int i = 0; i < of.length; i++) {
                boolean on = i == 0 ? l.accent == 0 : !seen && l.accent == of[i];
                seen |= on;
                accent(row, of[i], i == 0 ? "自動" : "画像の色" + (i + 1), on, i == 0);
            }
            for (int i = 0; i < Glass.ACCENTS.length; i++) {
                boolean on = !seen && l.accent == Glass.ACCENT_COLOURS[i];
                seen |= on;
                accent(row, Glass.ACCENT_COLOURS[i], Glass.ACCENT_NAMES[i], on, false);
            }
        });
    }

    private void accent(LinearLayout row, int colour, String name, boolean on, boolean auto) {
        dot(row, Glass.fitted(colour, Glass.LETTER_INKS[Glass.letters(this)]), name, "アクセントカラー ", on, () -> {
            SharedPreferences.Editor e = prefs.edit();
            if (auto) e.remove(Glass.ACCENT_KEY);
            else e.putString(Glass.ACCENT_KEY, String.format("#%06X", colour & 0xFFFFFF));
            e.commit();
        });
    }

    private interface Fill {
        void in(LinearLayout row);
    }

    /** One colour to tap: [set] stores it. */
    private void dot(LinearLayout row, int colour, String name, String says, boolean on, Runnable set) {
        LinearLayout one = new LinearLayout(this);
        one.setOrientation(LinearLayout.VERTICAL);
        one.setGravity(Gravity.CENTER_HORIZONTAL);
        View dot = new View(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(colour);
        g.setStroke(dp(on ? 3 : 1), on ? c.primary : c.onSurfaceVariant);
        dot.setBackground(g);
        one.addView(dot, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView t = text(name, 11, on ? c.primary : c.onSurfaceVariant);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-2, -2);
        tl.topMargin = dp(4);
        one.addView(t, tl);
        one.setContentDescription(says + name);
        one.setSelected(on);
        one.setOnClickListener(v -> {
            set.run();
            ink();
            show();
        });
        row.addView(one, new LinearLayout.LayoutParams(dp(58), -2));
    }

    private View dots(Fill fill) {
        LinearLayout row = new LinearLayout(this);
        row.setPadding(0, dp(4), 0, dp(4));
        refreshers.add(() -> {
            row.removeAllViews();
            fill.in(row);
        });
        HorizontalScrollView h = new HorizontalScrollView(this);
        h.setHorizontalScrollBarEnabled(false);
        h.addView(row);
        return h;
    }

    private void head(LinearLayout list, String s) {
        TextView t = text(s, 14, c.primary);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, -2);
        l.topMargin = dp(18);
        l.bottomMargin = dp(8);
        list.addView(t, l);
    }

    private View pictures() {
        LinearLayout row = new LinearLayout(this);
        HorizontalScrollView h = new HorizontalScrollView(this);
        refreshers.add(() -> {
            row.removeAllViews();
            int at = GlassThemes.pictures(this).indexOf(Glass.look(this).picture);
            // The one in use is to be seen, a new one stands at the far end.
            if (at >= 0) h.post(() -> {
                int x = at * dp(112);
                if (x < h.getScrollX() || x + dp(104) > h.getScrollX() + h.getWidth()) h.smoothScrollTo(x - dp(56), 0);
            });
            List<String> all = GlassThemes.pictures(this);
            for (int i = 0; i <= all.size(); i++) {
                View v;
                if (i < all.size()) {
                    final String p = all.get(i);
                    v = new View(this);
                    v.setBackground(new GlassThemes.Card(this, p, GlassThemes.name(this, p),
                        GlassThemes.inUse(this) && p.equals(Glass.look(this).picture)));
                    v.setContentDescription(GlassThemes.name(this, p));
                    v.setOnClickListener(x -> choose(p));
                } else {
                    v = plus("画像を追加");
                }
                LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(dp(104), dp(82));
                if (i > 0) l.setMarginStart(dp(8));
                row.addView(v, l);
            }
        });
        h.setHorizontalScrollBarEnabled(false);
        h.addView(row);
        return h;
    }

    private View plus(String s) {
        LinearLayout f = new LinearLayout(this);
        f.setOrientation(LinearLayout.VERTICAL);
        f.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setColor(c.surfaceHighest);
        g.setCornerRadius(dp(14));
        f.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), g, null));
        ImageView i = new ImageView(this);
        i.setImageDrawable(new LucideIcon(LucideIcon.PLUS, c.onSurface));
        f.addView(i, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView t = text(s, 11, c.onSurface);
        t.setGravity(Gravity.CENTER);
        f.addView(t);
        f.setOnClickListener(v -> pick());
        return f;
    }

    private TextView pill(String s, int back, int ink) {
        TextView t = text(s, 15, ink);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setColor(back);
        g.setCornerRadius(dp(26));
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), g, null));
        return t;
    }

    private interface Index {
        int get();
    }

    private interface Set {
        void to(int i);
    }

    private View choice(String[] names, Index now, Set set) {
        LinearLayout row = new LinearLayout(this);
        refreshers.add(() -> {
            row.removeAllViews();
            int on = now.get();
            for (int i = 0; i < names.length; i++) {
                final int k = i;
                TextView t = pill(names[i], i == on ? c.primary : c.surfaceHighest, i == on ? c.onPrimary : c.onSurface);
                t.setSelected(i == on);
                t.setOnClickListener(v -> {
                    set.to(k);
                    show();
                });
                LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, dp(48), 1f);
                if (i > 0) l.setMarginStart(dp(6));
                row.addView(t, l);
            }
        });
        return row;
    }

    private void sliders(LinearLayout list, Glass.Knob[] knobs) {
        for (Glass.Knob k : knobs) {
            Slider s = new Slider(this, k);
            refreshers.add(s::load);
            // The lightness chosen by itself takes its place.
            if (k == Glass.MILK) refreshers.add(() -> s.setVisibility(isOwn() ? View.GONE : View.VISIBLE));
            list.addView(s, new LinearLayout.LayoutParams(-1, dp(56)));
        }
    }

    private void reset() {
        SharedPreferences.Editor e = prefs.edit();
        for (Glass.Knob k : Glass.knobs()) e.remove(k.key);
        e.remove(Glass.INK).remove(Glass.LETTER).remove(Glass.ACCENT_KEY).remove(Glass.LOUPE).commit();
        ink();
        show();
    }

    /** Dark or light letters may suit the picture better now. */
    private void ink() {
        Glass.onSettingsChanged(this);
        if (GlassThemes.inUse(this) && Glass.applyTheme(this)) hop();
    }

    /** An M3 Expressive slider with its name before it and its value after it. */
    private final class Slider extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Glass.Knob k;
        private int v;
        private boolean dragging;
        private float dx, dy;

        Slider(Context ctx, Glass.Knob k) {
            super(ctx);
            this.k = k;
            setContentDescription(k.name);
        }

        void load() {
            v = Glass.value(getContext(), k);
            invalidate();
        }

        private float left() {
            return dp(112);
        }

        private float right() {
            return getWidth() - dp(56);
        }

        @Override
        protected void onDraw(Canvas g) {
            float cy = getHeight() / 2f, x = left() + (right() - left()) * (v - k.lo) / (k.hi - k.lo), h = dp(8), gap = dp(6);
            p.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 14, getResources().getDisplayMetrics()));
            p.setColor(c.onSurface);
            float base = cy - (p.ascent() + p.descent()) / 2;
            p.setTextAlign(Paint.Align.LEFT);
            g.drawText(k.name, dp(4), base, p);
            p.setTextAlign(Paint.Align.RIGHT);
            g.drawText(k.lo >= 0 ? v + k.unit : v == 0 ? "透明" : (v < 0 ? "黒 " : "白 ") + Math.abs(v), getWidth() - dp(4), base, p);
            if (k.lo < 0) {  // from the middle, both ways
                float mid = (left() + right()) / 2, a = Math.min(mid, x + gap), b = Math.max(mid, x - gap);
                p.setColor(c.surfaceHighest);
                g.drawRoundRect(left(), cy - h, right(), cy + h, h, h, p);
                p.setColor(c.background);
                g.drawRect(x - gap, cy - h, x + gap, cy + h, p);
                p.setColor(c.primary);
                if (b - a > 1) g.drawRect(a, cy - h, b, cy + h, p);
                float half = dp(dragging ? 1 : 2);
                g.drawRoundRect(x - half, cy - dp(20), x + half, cy + dp(20), half, half, p);
                return;
            }
            p.setColor(c.primary);
            if (x - gap > left()) g.drawRoundRect(left(), cy - h, x - gap, cy + h, h, h, p);
            p.setColor(c.surfaceHighest);
            if (x + gap < right()) g.drawRoundRect(x + gap, cy - h, right(), cy + h, h, h, p);
            p.setColor(c.primary);
            float half = dp(dragging ? 1 : 2);
            g.drawRoundRect(x - half, cy - dp(20), x + half, cy + dp(20), half, half, p);
        }

        private void to(float x) {
            int n = Math.round(k.lo + Math.max(0, Math.min(1, (x - left()) / (right() - left()))) * (k.hi - k.lo));
            if (n == v) return;
            v = n;
            prefs.edit().putInt(k.key, v).apply();
            invalidate();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            float x = e.getX(), y = e.getY();
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (x < left() - dp(12)) return false;
                    dx = x;
                    dy = y;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    // Sideways is the slider's; up and down stays the page's.
                    if (!dragging && Math.abs(x - dx) > ViewConfiguration.get(getContext()).getScaledTouchSlop() / 2f
                            && Math.abs(x - dx) > Math.abs(y - dy)) {
                        dragging = true;
                        getParent().requestDisallowInterceptTouchEvent(true);
                    }
                    if (dragging) to(x);
                    return true;
                case MotionEvent.ACTION_UP:
                    to(x);
                    // fall through
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    if (k == Glass.DIM) ink();
                    invalidate();
                    return true;
                default:
                    return true;
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        main.postDelayed(() -> {
            field.requestFocus();
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(field, 0);
        }, 250);
    }
}
