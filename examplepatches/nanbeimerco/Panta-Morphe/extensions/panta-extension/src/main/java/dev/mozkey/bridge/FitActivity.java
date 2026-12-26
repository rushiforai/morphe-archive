package dev.mozkey.bridge;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.LocaleList;
import android.os.SystemClock;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Making a shape for the 12-key keyboard (from 「12キーの形」): the finger taps and flicks
 * on the keyboard itself, blank meanwhile, as it is told here; or a shape's keys are moved, turned
 * and sized one by one. Gboard has nothing for this, so it is Material 3 Expressive.
 */
public final class FitActivity extends Activity implements FitKeyboard.Host {
    private static final String ADJUST = "adjust", FLICKS = "flicks";
    private static final int MEASURING = 0, DONE = 1, ADJUSTING = 2;
    /** In Panta's preferences: Gboard's own keys in dashes while measuring. */
    private static final String LINES = "strip.fit_lines";

    static Intent measuring(Context ctx, boolean flicks) {
        return new Intent(ctx, FitActivity.class).putExtra(FLICKS, flicks);
    }

    static void adjust(Context ctx, String id) {
        ctx.startActivity(new Intent(ctx, FitActivity.class).putExtra(ADJUST, id));
    }

    private SettingsActivity.Palette c;
    private int mode;
    private EditText field;
    private TextView title, big, small;
    private Guide guide;
    private Bar bar;
    private Slider turn, size;
    private LinearLayout buttons, sliders;
    private View trash;
    private boolean ready, resumed;

    // measuring
    private List<FitShape.Step> steps;
    private final List<FitShape.Touch> done = new ArrayList<>();
    private final List<float[]> path = new ArrayList<>();
    private boolean names = true, lines;
    private String bad;
    private long badAt;
    private String made;                 // the layout this measuring gave

    // adjusting
    private String id;
    private int sel = -1;
    private float grabX, grabY;
    private boolean moved;
    private final List<FitShape.Key[]> undo = new ArrayList<>();
    private float[] sizes;               // each key's width and height as 100 %

    @Override
    protected void onCreate(Bundle state) {
        setTheme(android.R.style.Theme_DeviceDefault_DayNight);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        c = new SettingsActivity.Palette(this);
        id = getIntent().getStringExtra(ADJUST);
        mode = id != null ? ADJUSTING : MEASURING;
        steps = FitShape.steps(getIntent().getBooleanExtra(FLICKS, true));
        lines = Settings.bool(this, LINES, true);
        Window w = getWindow();
        w.setBackgroundDrawable(new ColorDrawable(c.background));
        setContentView(build());
        Edge.toEdge(w, c.dark);
        field.requestFocus();
        show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        opened = SystemClock.uptimeMillis();
        show();
        connect();
    }

    @Override
    protected void onPause() {
        resumed = ready = false;  // looked for again when it is back
        sel = -1;
        FitKeyboard.host(null, false);
        super.onPause();
    }

    private void connect() {
        if (!resumed) return;
        if (mode == DONE) {
            FitKeyboard.host(null, true);
            return;
        }
        FitKeyboard.host(this, false);
        if (FitKeyboard.board() != null) ready(true);
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    // ------------------------------------------------------------------ screen

    private TextView text(String s, float sp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        return t;
    }

    private View round(int icon, String says, View.OnClickListener tap) {
        FrameLayout f = new FrameLayout(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(c.surfaceHighest);
        f.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), g, null));
        ImageView i = new ImageView(this);
        i.setImageDrawable(new LucideIcon(icon, c.onSurface));
        f.addView(i, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        f.setContentDescription(says);
        f.setOnClickListener(tap);
        return f;
    }

    /** An M3 Expressive button: a pill that becomes squarer while it is pressed. */
    private TextView button(String s, boolean filled, Runnable tap) {
        TextView t = text(s, 16, filled ? c.onPrimary : c.onSurface);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(24), 0, dp(24), 0);
        GradientDrawable g = new GradientDrawable();
        g.setColor(filled ? c.primary : c.surfaceHighest);
        g.setCornerRadius(dp(28));
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(filled ? 0x33FFFFFF : c.pressed), g, null));
        t.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) morph(g, 12);
            if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) morph(g, 28);
            return false;
        });
        t.setOnClickListener(v -> tap.run());
        return t;
    }

    private void morph(GradientDrawable g, float to) {
        android.animation.ValueAnimator a = android.animation.ValueAnimator.ofFloat(g.getCornerRadius(), dp(to));
        a.setDuration(180);
        a.addUpdateListener(v -> g.setCornerRadius((float) v.getAnimatedValue()));
        a.start();
    }

    private View build() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Rect r = Edge.room(insets, true);
            v.setPadding(dp(16) + r.left, r.top + dp(8), dp(16) + r.right, r.bottom + dp(12));
            return Edge.consumed(insets);
        });
        root.setOnClickListener(v -> keyboard());

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(round(LucideIcon.ARROW_LEFT, "戻る", v -> finish()), new LinearLayout.LayoutParams(dp(48), dp(48)));
        title = text("", 22, c.onSurface);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, -2, 1f);
        tl.setMarginStart(dp(12));
        top.addView(title, tl);
        trash = round(LucideIcon.TRASH, "この形を削除", v -> askDelete());
        top.addView(trash, new LinearLayout.LayoutParams(dp(48), dp(48)));
        root.addView(top);

        bar = new Bar(this);
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, dp(8));
        bl.topMargin = dp(14);
        root.addView(bar, bl);

        guide = new Guide(this);
        root.addView(guide, new LinearLayout.LayoutParams(-1, 0, 1f));

        big = text("", 24, c.onSurface);
        big.setGravity(Gravity.CENTER);
        root.addView(big, new LinearLayout.LayoutParams(-1, -2));
        small = text("", 14, c.onSurfaceVariant);
        small.setGravity(Gravity.CENTER);
        small.setMinLines(2);
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, -2);
        sl.topMargin = dp(6);
        root.addView(small, sl);

        sliders = new LinearLayout(this);
        sliders.setOrientation(LinearLayout.VERTICAL);
        turn = new Slider(this, "傾き", -45, 45, "°");
        size = new Slider(this, "大きさ", 40, 220, "%");
        sliders.addView(turn, new LinearLayout.LayoutParams(-1, dp(64)));
        sliders.addView(size, new LinearLayout.LayoutParams(-1, dp(64)));
        root.addView(sliders);

        field = new EditText(this);
        field.setHint("ここで試し書き");
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        field.setTextColor(c.onSurface);
        field.setHintTextColor(c.onSurfaceVariant);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        field.setImeHintLocales(new LocaleList(Locale.JAPANESE));
        field.setPadding(dp(16), dp(14), dp(16), dp(14));
        field.setMaxLines(4);
        GradientDrawable box = new GradientDrawable();
        box.setColor(c.surface);
        box.setCornerRadius(dp(20));
        field.setBackground(box);
        root.addView(field, new LinearLayout.LayoutParams(-1, -2));

        buttons = new LinearLayout(this);
        LinearLayout.LayoutParams ul = new LinearLayout.LayoutParams(-1, dp(56));
        ul.topMargin = dp(12);
        root.addView(buttons, ul);
        return root;
    }

    private void keyboard() {
        field.requestFocus();
        ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(field, 0);
    }

    private void buttons(TextView... b) {
        buttons.removeAllViews();
        for (int i = 0; i < b.length; i++) {
            if (b.length > 2) {  // narrower: the words shrink rather than break
                b[i].setPadding(dp(10), 0, dp(10), 0);
                b[i].setMaxLines(1);
                b[i].setAutoSizeTextTypeUniformWithConfiguration(10, 15, 1, TypedValue.COMPLEX_UNIT_SP);
            }
            LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, -1, 1f);
            if (i > 0) l.setMarginStart(dp(8));
            buttons.addView(b[i], l);
        }
    }

    /** The mode as it is now. */
    private void show() {
        boolean measure = mode == MEASURING, adjust = mode == ADJUSTING;
        guide.setVisibility(View.VISIBLE);
        title.setText(adjust || made != null ? layout().name : measuring());
        trash.setVisibility(adjust && layout().mine ? View.VISIBLE : View.GONE);
        bar.setVisibility(measure ? View.VISIBLE : View.GONE);
        sliders.setVisibility(adjust ? View.VISIBLE : View.GONE);
        // Kept focused while it cannot be seen: the keyboard stays open for it.
        field.setAlpha(mode == DONE ? 1f : 0f);
        field.getLayoutParams().height = mode == DONE ? -2 : 1;
        field.requestLayout();
        if (measure) {
            TextView back = button("ひとつ戻る", false, this::back);
            back.setAlpha(done.isEmpty() ? .4f : 1f);
            buttons(back, button(names ? "文字を隠す" : "文字を出す", false, () -> {
                names = !names;
                show();
            }), button(lines ? "点線を消す" : "点線を出す", false, () -> {
                lines = !lines;
                Settings.prefs(this).edit().putBoolean(LINES, lines).apply();
                show();
            }));
            step();
        } else if (adjust) {
            TextView back = button("元に戻す", false, this::back);
            back.setAlpha(undo.isEmpty() ? .4f : 1f);
            buttons(back, button("完了", true, this::finish));
            chosen();
        } else {
            big.setText("できました");
            small.setText("下のキーボードで試し書きができます。");
            buttons(button("測り直す", false, this::again), button("この形を使う", true, () -> {
                FitLayouts.turnOn(this);
                finish();
            }));
        }
        redraw();
    }

    private void redraw() {
        FitKeyboard.Board b = FitKeyboard.board();
        if (b != null) b.invalidate();
        guide.invalidate();
        bar.invalidate();
    }

    // ------------------------------------------------------------------ measuring

    private String measuring() {
        return steps.size() > FitShape.KANA ? "自分の指で測る" : "タップだけで測る";
    }

    private void step() {
        if (done.size() >= steps.size()) return;
        FitShape.Step s = steps.get(done.size());
        title.setText(measuring() + "　" + (done.size() + 1) + " / " + steps.size());
        if (!ready) {
            missing("Gboardの日本語の「12キー」で測ります。地球儀のキーで切り替えられます。キーボードが無いときは、この画面をタップしてください。");
            small.setTextColor(c.onSurfaceVariant);
            return;
        }
        String n = FitShape.name(s.key);
        big.setText(s.dir < 0 ? "「" + n + "」を置く場所をタップ"
            : "「" + n + "」の場所から" + FitShape.SAY[s.dir] + "へフリック");
        small.setText(bad != null ? bad : s.dir < 0 ? "キーボードの上の、指が自然に届く場所で"
            : "いつもの指の動きのままで（「" + FitShape.letter(s.key, s.dir) + "」）");
        small.setTextColor(bad != null ? error() : c.onSurfaceVariant);
    }

    /** No 12-key keyboard to work on; while one opens, that is nothing to say yet. */
    private void missing(String how) {
        String why = floating() ? FitKeyboard.FLOATS : FitKeyboard.why();
        boolean opening = why == null && SystemClock.uptimeMillis() - opened < 1200;
        big.setText(opening ? "" : why != null ? "このキーボードでは使えません" : "12キーを出してください");
        small.setText(opening ? "" : why != null ? why : how);
        if (!opening) guide.setVisibility(View.GONE);  // up, where no floating keyboard lies over it
        if (!opening) return;
        field.removeCallbacks(late);
        field.postDelayed(late, 1250);
    }

    /** The keyboard is shown and takes no room from this screen. */
    private boolean floating() {
        android.view.WindowInsets in = field.getRootWindowInsets();
        if (android.os.Build.VERSION.SDK_INT < 30 || in == null) return false;
        int ime = android.view.WindowInsets.Type.ime();
        return in.isVisible(ime) && in.getInsets(ime).bottom < dp(120);
    }

    private long opened;
    /** Says why there is no keyboard to work on, for as long as there is none. */
    private final Runnable late = new Runnable() {
        @Override
        public void run() {
            if (ready || !resumed) return;
            if (mode == MEASURING) step();
            else if (mode == ADJUSTING) chosen();
            field.removeCallbacks(this);
            field.postDelayed(this, 1000);
        }
    };

    private int error() {
        return SettingsActivity.Palette.sys(this, c.dark ? "system_error_dark" : "system_error_light",
            c.dark ? 0xFFFFB4AB : 0xFFBA1A1A);
    }

    private void back() {
        if (mode == MEASURING && !done.isEmpty()) {
            done.remove(done.size() - 1);
            bad = null;
            guide.step();
            show();
        } else if (mode == ADJUSTING && !undo.isEmpty()) {
            FitKeyboard.chase(undo.remove(undo.size() - 1), -1);
            store();
            show();
        }
    }

    private void again() {
        if (made != null) {
            FitLayouts l = FitLayouts.load(this);
            l.remove(made);
            l.save(this);
        }
        made = null;
        done.clear();
        bad = null;
        mode = MEASURING;
        ready = false;
        connect();
        show();
    }

    private void measured() {
        FitShape.Key[] k = FitShape.fromTouches(steps, done, FitKeyboard.height());
        FitLayouts l = FitLayouts.load(this);
        made = l.add(null, k, FitKeyboard.height()).id;
        l.save(this);  // the keyboard takes it
        mode = DONE;
        guide.step();
        connect();
        show();
        field.post(FitKeyboard::grow);
    }

    // ------------------------------------------------------------------ the keyboard's side

    @Override
    public void ready(boolean on) {
        field.post(() -> {
            if (ready == on) return;
            ready = on;
            if (on && mode == ADJUSTING) FitKeyboard.show(FitShape.stretch(layout().keys, layout().h, FitKeyboard.height()));
            show();
        });
    }

    @Override
    public void down(float x, float y) {
        if (mode == ADJUSTING) {
            FitShape.Key[] k = FitKeyboard.shape();
            sel = FitShape.hit(k, x, y);
            grabX = x - k[sel].x;
            grabY = y - k[sel].y;
            moved = false;
            show();
            return;
        }
        path.clear();
        path.add(new float[] {x, y});
        bad = null;
        redraw();
    }

    @Override
    public void move(float x, float y) {
        if (mode == ADJUSTING) {
            if (sel < 0) return;
            if (!moved) {
                if (Math.hypot(x - grabX - FitKeyboard.shape()[sel].x, y - grabY - FitKeyboard.shape()[sel].y) < 3) return;
                moved = true;
                keep();
            }
            change(k -> {
                k.x = FitShape.clamp(x - grabX, 16, FitShape.W - 16);
                k.y = FitShape.clamp(y - grabY, 12, FitKeyboard.height() - 12);
            });
            return;
        }
        if (path.isEmpty()) return;
        path.add(new float[] {x, y});
        redraw();
    }

    @Override
    public void up(float x, float y, boolean cancelled) {
        if (mode == ADJUSTING) {
            if (moved) store();
            moved = false;
            show();
            return;
        }
        if (path.isEmpty() || cancelled || done.size() >= steps.size()) {
            path.clear();
            redraw();
            return;
        }
        float[] a = path.get(0), m = path.get(path.size() / 2);
        FitShape.Touch t = new FitShape.Touch(a[0], a[1], m[0] - a[0], m[1] - a[1], x - a[0], y - a[1]);
        path.clear();
        bad = FitShape.wrong(steps, done, t);
        if (bad == null) {
            done.add(t);
            guide.step();
        } else {
            badAt = SystemClock.uptimeMillis();
            guide.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        }
        if (done.size() == steps.size()) measured();
        else show();
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path line = new Path();
    private final RectF box = new RectF();

    @Override
    public boolean draw(Canvas g, FitKeyboard.Board b, float h) {
        int[] p = FitKeyboard.colors(this);
        if (mode != MEASURING) return false;
        FitShape.Key[] k = FitShape.measured(steps, done);
        int now = done.size() < steps.size() ? steps.get(done.size()).key : -1;
        paint.setTextAlign(Paint.Align.CENTER);
        if (lines) {
            standard(g, p, now);
        } else {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(SegmentStrip.mixColor(p[0], p[2], .22f));
            for (float y = 10; y < h; y += 16) for (float x = 11; x < FitShape.W; x += 16) g.drawCircle(x, y, 1.1f, paint);
        }
        for (int i = 0; i < k.length; i++) {
            if (k[i] == null) continue;
            if (i == now) {  // its flicks so far
                paint.setColor(p[5]);
                g.drawCircle(k[i].x, k[i].y, 5, paint);
                for (int n = 0; n < done.size(); n++) {
                    if (steps.get(n).key == i && steps.get(n).dir >= 0) arrow(g, done.get(n), p[5]);
                }
                continue;
            }
            g.save();
            g.translate(k[i].x, k[i].y);
            g.rotate(k[i].t);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(b.keyColor());
            box.set(-19, -12, 19, 12);
            g.drawRoundRect(box, 7, 7, paint);
            if (names) {
                paint.setColor(p[2]);
                paint.setTextSize(i == FitShape.SMALL ? 12 : 16);
                g.drawText(i == FitShape.SMALL ? "゛゜" : FitShape.name(i), 0, i == FitShape.SMALL ? 5 : 5.7f, paint);
            }
            g.restore();
        }
        if (path.size() > 1) {
            line.reset();
            line.moveTo(path.get(0)[0], path.get(0)[1]);
            for (float[] q : path) line.lineTo(q[0], q[1]);
            stroke(p[5], 5);
            g.drawPath(line, paint);
        }
        return true;
    }

    private final android.graphics.DashPathEffect dashes = new android.graphics.DashPathEffect(new float[] {4.5f, 4}, 0);

    /** Where Gboard's own keys are, in dashes; the one asked for ([now]) stands out. */
    private void standard(Canvas g, int[] p, int now) {
        for (int i = 0; i < FitShape.KEYS; i++) {
            RectF r = FitKeyboard.standard(i);
            r.inset(1, 1);
            float round = i == 15 || i == 19 ? r.height() / 2 : 5;
            stroke(i == now ? p[5] : SegmentStrip.mixColor(p[0], p[2], i < FitShape.KANA ? .42f : .24f), i == now ? 1.8f : 1.1f);
            paint.setStrokeCap(Paint.Cap.BUTT);
            paint.setPathEffect(dashes);
            g.drawRoundRect(r, round, round, paint);
            paint.setPathEffect(null);
            paint.setStyle(Paint.Style.FILL);
            if (!names || i >= FitShape.KANA) continue;
            paint.setColor(i == now ? p[5] : SegmentStrip.mixColor(p[0], p[2], .42f));
            paint.setTextSize(i == FitShape.SMALL ? 12 : 15);
            g.drawText(i == FitShape.SMALL ? "゛゜" : FitShape.name(i), r.centerX(), r.centerY() + 5.4f, paint);
        }
    }

    @Override
    public void over(Canvas g, FitShape.Outline[] o, Path[] paths) {
        if (mode != ADJUSTING || sel < 0) return;
        stroke(FitKeyboard.colors(this)[5], 2.6f);
        g.drawPath(paths[sel], paint);
    }

    private void stroke(int color, float w) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(w);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(color);
    }

    private void arrow(Canvas g, FitShape.Touch t, int color) {
        line.reset();
        line.moveTo(t.x, t.y);
        float cx = 2 * t.hx - t.dx / 2, cy = 2 * t.hy - t.dy / 2;  // through the middle of the way
        line.quadTo(t.x + cx, t.y + cy, t.x + t.dx, t.y + t.dy);
        double a = Math.atan2(t.dy - cy, t.dx - cx);
        for (int s = -1; s <= 1; s += 2) {
            line.moveTo((float) (t.x + t.dx - 7 * Math.cos(a + s * .5)), (float) (t.y + t.dy - 7 * Math.sin(a + s * .5)));
            line.lineTo(t.x + t.dx, t.y + t.dy);
        }
        stroke(color, 2.4f);
        g.drawPath(line, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    // ------------------------------------------------------------------ adjusting

    private FitLayouts.Layout layout() {
        FitLayouts l = FitLayouts.load(this);
        FitLayouts.Layout a = l.get(made != null ? made : id);
        return a != null ? a : l.current();
    }

    private interface Change {
        void to(FitShape.Key k);
    }

    private void keep() {
        FitShape.Key[] k = FitKeyboard.shape(), was = new FitShape.Key[k.length];
        for (int i = 0; i < k.length; i++) was[i] = k[i].copy();
        undo.add(was);
        if (undo.size() > 60) undo.remove(0);
    }

    /** Changes the key chosen, from how all of them were before this touch: the others give way. */
    private void change(Change how) {
        FitShape.Key[] was = undo.get(undo.size() - 1);
        FitShape.Key k = FitKeyboard.shape()[sel].copy();
        k.x = was[sel].x;
        k.y = was[sel].y;
        how.to(k);
        FitKeyboard.chase(FitShape.settle(was, sel, k, FitKeyboard.height()), sel);
    }

    /** Saves the shape as it is now: in the user's own layout, or a copy of the sample. */
    private void store() {
        FitLayouts l = FitLayouts.load(this);
        FitLayouts.Layout a = l.get(id);
        if (a == null || !a.mine) {
            a = l.add((a == null ? "" : a.name) + "の調整", FitKeyboard.shape(), FitKeyboard.height());
            id = a.id;
        } else {
            a.keys = FitKeyboard.shape();
            a.h = FitKeyboard.height();
            l.choose(id);
        }
        l.save(this);
    }

    private void chosen() {
        if (!ready) {
            missing("キーボードが無いときは、この画面をタップしてください。");
        } else if (sel < 0) {
            big.setText("キーをドラッグ");
            small.setText("キーを動かすと、まわりのキーがよけて形も変わります。タップで選ぶと、傾きと大きさを変えられます。");
        } else {
            big.setText("「" + (sel < FitShape.KANA ? FitShape.name(sel) : OTHERS[sel - FitShape.KANA]) + "」");
            small.setText("ドラッグで動かせます。");
        }
        FitShape.Key[] k = ready ? FitKeyboard.shape() : null;
        boolean on = k != null && sel >= 0;
        if (on && sizes == null) {
            sizes = new float[k.length * 2];
            for (int i = 0; i < k.length; i++) {
                sizes[2 * i] = k[i].w;
                sizes[2 * i + 1] = k[i].h;
            }
        }
        turn.set(on ? k[sel].t : 0, on, v -> {
            float by = v - FitKeyboard.shape()[sel].t;
            change(q -> {
                q.t = v;
                for (int i = 0; i < 4; i++) if (!Float.isNaN(q.a[i])) q.a[i] = FitShape.norm(q.a[i] + by);
            });
        });
        size.set(on ? k[sel].w / sizes[2 * sel] * 100 : 100, on, v -> change(q -> {
            q.w = sizes[2 * sel] * v / 100;
            q.h = sizes[2 * sel + 1] * v / 100;
        }));
    }

    private static final String[] OTHERS = {"元に戻す", "◀", "☺記", "あa1", "削除", "▶", "変換", "改行"};

    private void askDelete() {
        new AlertDialog.Builder(this).setMessage("「" + layout().name + "」を削除しますか？")
            .setNegativeButton("キャンセル", null)
            .setPositiveButton("削除", (d, w) -> {
                FitLayouts l = FitLayouts.load(this);
                l.remove(id);
                l.save(this);
                finish();
            }).show();
    }

    // ------------------------------------------------------------------ parts

    /** How far the measuring is: a piece for each key. */
    private final class Bar extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        Bar(Context ctx) {
            super(ctx);
        }

        @Override
        protected void onDraw(Canvas g) {
            float gap = dp(4), w = (getWidth() - gap * (FitShape.KANA - 1)) / FitShape.KANA, r = getHeight() / 2f;
            for (int k = 0; k < FitShape.KANA; k++) {
                int all = 0, have = 0;
                for (int i = 0; i < steps.size(); i++) {
                    if (steps.get(i).key != k) continue;
                    all++;
                    if (i < done.size()) have++;
                }
                float x = k * (w + gap);
                p.setColor(c.surfaceHighest);
                g.drawRoundRect(x, 0, x + w, getHeight(), r, r, p);
                if (have == 0) continue;
                p.setColor(c.primary);
                g.drawRoundRect(x, 0, x + Math.max(2 * r, w * have / all), getHeight(), r, r, p);
            }
        }
    }

    /** What to type next, drawn as Gboard's bubble shows a key's five letters. */
    private final class Guide extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private long since = SystemClock.uptimeMillis();

        Guide(Context ctx) {
            super(ctx);
        }

        void step() {
            since = SystemClock.uptimeMillis();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas g) {
            float r = Math.min(getHeight() / 2f - dp(8), dp(92)), cx = getWidth() / 2f, cy = getHeight() / 2f;
            if (r < dp(30)) return;
            float t = Math.min(1, (SystemClock.uptimeMillis() - since) / 420f), e = LongPress.spring(t);
            if (mode == DONE) {
                finished(g, cx, cy, r * .72f * e, t);
                if (t < 1) postInvalidateOnAnimation();
                return;
            }
            if (mode != MEASURING || !ready || done.size() >= steps.size()) return;
            FitShape.Step s = steps.get(done.size());
            float shake = 0;
            if (bad != null) {
                float b = (SystemClock.uptimeMillis() - badAt) / 380f;
                if (b < 1) shake = (float) Math.sin(b * Math.PI * 6) * (1 - b) * dp(9);
                if (b < 1) postInvalidateOnAnimation();
            }
            cx += shake;
            p.setColor(c.surface);
            p.setShadowLayer(dp(6), 0, dp(2), 0x33000000);
            g.drawCircle(cx, cy, r, p);
            p.clearShadowLayer();
            float off = r * .62f, dot = r * .3f;
            float tx = s.dir == FitShape.LEFT ? -off : s.dir == FitShape.RIGHT ? off : 0;
            float ty = s.dir == FitShape.UP ? -off : s.dir == FitShape.DOWN ? off : 0;
            p.setColor(c.primary);  // slides out of the middle, the way the finger is to go
            g.drawCircle(cx + tx * e, cy + ty * e, s.dir < 0 ? r * .36f : dot, p);
            p.setTextAlign(Paint.Align.CENTER);
            for (int d = -1; d < 4; d++) {
                if (d + 1 >= FitShape.ROWS[s.key].length()) continue;
                String l = s.key == FitShape.SMALL && d < 0 ? "大⇔小" : FitShape.letter(s.key, d);
                float x = cx + (d == FitShape.LEFT ? -off : d == FitShape.RIGHT ? off : 0);
                float y = cy + (d == FitShape.UP ? -off : d == FitShape.DOWN ? off : 0);
                p.setTextSize(l.length() > 1 ? r * .2f : d < 0 ? r * .46f : r * .32f);
                p.setColor(d == s.dir && t > .12f ? c.onPrimary : c.onSurface);
                g.drawText(l, x, y - (p.ascent() + p.descent()) / 2, p);
            }
            if (t < 1) postInvalidateOnAnimation();
        }
    }

    /** A check on one of M3 Expressive's shapes, the cookie. */
    private void finished(Canvas g, float x, float y, float r, float t) {
        line.reset();
        for (int i = 0; i <= 180; i++) {
            double a = Math.PI * 2 * i / 180 + t * .5, far = r * (1 + .07 * Math.cos(9 * a));
            float px = (float) (x + far * Math.cos(a)), py = (float) (y + far * Math.sin(a));
            if (i == 0) line.moveTo(px, py);
            else line.lineTo(px, py);
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(c.primary);
        g.drawPath(line, paint);
        LucideIcon check = new LucideIcon(LucideIcon.CHECK, c.onPrimary);
        int h = Math.round(r * .5f);
        check.setBounds(Math.round(x) - h, Math.round(y) - h, Math.round(x) + h, Math.round(y) + h);
        check.draw(g);
    }

    private interface Slid {
        void to(float v);
    }

    /** M3 Expressive's slider: a thick track with a bar for its handle. */
    private final class Slider extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String name, unit;
        private final float lo, hi;
        private float v;
        private boolean on, dragging;
        private Slid slid;

        Slider(Context ctx, String name, float lo, float hi, String unit) {
            super(ctx);
            this.name = name;
            this.lo = lo;
            this.hi = hi;
            this.unit = unit;
        }

        void set(float v, boolean on, Slid slid) {
            if (!dragging) this.v = FitShape.clamp(v, lo, hi);
            this.on = on;
            this.slid = slid;
            setAlpha(on ? 1f : .4f);
            invalidate();
        }

        private float left() {
            return dp(72);
        }

        private float right() {
            return getWidth() - dp(56);
        }

        @Override
        protected void onDraw(Canvas g) {
            float cy = getHeight() / 2f, x = left() + (right() - left()) * (v - lo) / (hi - lo), h = dp(8), gap = dp(6);
            p.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 14, getResources().getDisplayMetrics()));
            p.setColor(c.onSurface);
            float base = cy - (p.ascent() + p.descent()) / 2;
            p.setTextAlign(Paint.Align.LEFT);
            g.drawText(name, dp(8), base, p);
            p.setTextAlign(Paint.Align.RIGHT);
            g.drawText(Math.round(v) + unit, getWidth() - dp(4), base, p);
            p.setColor(c.primary);
            if (x - gap > left()) g.drawRoundRect(left(), cy - h, x - gap, cy + h, h, h, p);
            p.setColor(c.surfaceHighest);
            if (x + gap < right()) g.drawRoundRect(x + gap, cy - h, right(), cy + h, h, h, p);
            p.setColor(c.primary);
            float half = dp(dragging ? 1 : 2);
            g.drawRoundRect(x - half, cy - dp(22), x + half, cy + dp(22), half, half, p);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (!on || slid == null) return false;
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                dragging = true;
                keep();
            }
            v = Math.round(FitShape.clamp(lo + (e.getX() - left()) / (right() - left()) * (hi - lo), lo, hi));
            slid.to(v);
            if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                dragging = false;
                store();
                FitActivity.this.show();
            }
            invalidate();
            return true;
        }
    }
}
