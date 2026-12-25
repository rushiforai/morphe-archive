package dev.mozkey.bridge;

import android.animation.LayoutTransition;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * "使い方": the tutorial, on the real keyboard. A welcome, four lessons told by what is done in the
 * strip (TutorialLesson), a summary, and the list to take any of them again. It can be left at any
 * point (X), and is offered by itself only once, to someone who has just installed Panta.
 */
public final class TutorialActivity extends Activity implements Tutorial.Listener {
    static final String SCREEN = "screen";
    static final int WELCOME = -1, FINISH = -2, HUB = -3;  // others: the lesson

    private static final String PREFS = "panta_tutorial";
    private static final String SEEN = "seen", RESUME = "resume", LESSONS_DONE = "done",
        ASIDE = "aside", PRACTICE = "practice";

    private final Handler main = new Handler(Looper.getMainLooper());
    private SettingsActivity.Palette c;
    private int soft, onSoft, soft3, onSoft3;  // M3's primary and tertiary containers
    private SharedPreferences prefs;

    private FrameLayout root, holder;
    private LinearLayout page;
    private TutorialViews.Wave wave;
    private TextView skip;
    private TutorialViews.Burst burst;
    private int screen = HUB;
    private boolean single;  // one lesson opened from the list: back there after it
    private boolean resumed;

    // The lesson's views, one set for all of them: the field keeps the keyboard up in between.
    private View lessonPage;
    private TutorialViews.Badge badge;
    private TextView title, scene, instruction;
    private LinearLayout card, low;
    private ImageView cardIcon;
    private EditText field;
    private LinearLayout fieldRow, nextRow;
    private TextView nextButton;

    private int run;           // changes with every (re)start of a lesson
    private int step = -1;
    private boolean ready, done, registering;
    private String first;
    private long startedAt, setAt;
    private int sets;  // how often its sentence was set to what it begins with

    // ------------------------------------------------------------------ opening it

    static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void open(Context ctx, int screen) {
        Intent i = new Intent(ctx, TutorialActivity.class).putExtra(SCREEN, screen);
        if (!(ctx instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);  // the keyboard
        ctx.startActivity(i);
    }

    /**
     * The settings screen opened: someone new is shown the tutorial, once. Not who has had Panta
     * (the app was updated since, and has its dictionary).
     */
    static boolean offer(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p.getBoolean(RESUME, false)) {  // the keyboard was restarted for the dictionary
            p.edit().putBoolean(RESUME, false).apply();
            open(ctx, WELCOME);
            return true;
        }
        if (p.getBoolean(SEEN, false)) return false;
        p.edit().putBoolean(SEEN, true).apply();
        if (!isNew(ctx)) return false;
        open(ctx, WELCOME);
        return true;
    }

    static boolean isNew(Context ctx) {
        try {
            android.content.pm.PackageInfo i = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return i.firstInstallTime == i.lastUpdateTime || !DataAssets.hasMozcData(ctx);
        } catch (Exception e) {
            return false;
        }
    }

    /** For the row in the settings. */
    static String summary(Context ctx) {
        int n = Integer.bitCount(prefs(ctx).getInt(LESSONS_DONE, 0));
        return n == 0 ? "基本の操作を、実際に打ちながら覚えられます（約2分）"
            : n < TutorialLesson.ALL.length ? n + " / " + TutorialLesson.ALL.length + " 完了・続きから始められます"
            : "すべて完了・いつでも受け直せます";
    }

    // ------------------------------------------------------------------ the activity

    @Override
    protected void onCreate(Bundle state) {
        setTheme(android.R.style.Theme_DeviceDefault_DayNight);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        c = new SettingsActivity.Palette(this);
        String m = c.dark ? "_dark" : "_light";
        soft = SettingsActivity.Palette.sys(this, "system_primary_container" + m, c.dark ? 0xFF294777 : 0xFFD6E3FF);
        onSoft = SettingsActivity.Palette.sys(this, "system_on_primary_container" + m, c.dark ? 0xFFD6E3FF : 0xFF001B3E);
        soft3 = SettingsActivity.Palette.sys(this, "system_tertiary_container" + m, c.dark ? 0xFF573E5C : 0xFFFAD8FD);
        onSoft3 = SettingsActivity.Palette.sys(this, "system_on_tertiary_container" + m, c.dark ? 0xFFFAD8FD : 0xFF28132E);
        prefs = prefs(this);
        prefs.edit().putBoolean(SEEN, true).apply();
        TutorialNotice.off(this);
        returnWord();
        Window w = getWindow();
        w.setDecorFitsSystemWindows(false);
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            | WindowManager.LayoutParams.SOFT_INPUT_STATE_UNCHANGED);
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        w.setBackgroundDrawable(new ColorDrawable(c.background));
        setContentView(build());
        WindowInsetsController ic = w.getDecorView().getWindowInsetsController();
        if (ic != null) {
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            ic.setSystemBarsAppearance(c.dark ? 0 : light, light);
        }
        single = state != null && state.getBoolean("single");
        show(state != null ? state.getInt(SCREEN, HUB) : getIntent().getIntExtra(SCREEN, HUB));
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt(SCREEN, screen);
        out.putBoolean("single", single);
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        if (screen >= 0 && !done) start();
        if (screen == WELCOME) show(WELCOME);
    }

    @Override
    protected void onPause() {
        resumed = false;
        stop();
        super.onPause();
    }

    /** Back from choosing the keyboard. */
    @Override
    public void onWindowFocusChanged(boolean has) {
        super.onWindowFocusChanged(has);
        if (!has) return;
        if (screen == WELCOME && !downloading) main.postDelayed(() -> {
            if (resumed && screen == WELCOME && !downloading) fillWelcome();
        }, 300);
        if (screen >= 0) showKeyboard();
    }

    @Override
    public void onBackPressed() {
        if (screen >= 0 && single) show(HUB);
        else finish();
    }

    private int dp(float v) {
        return TutorialViews.dp(this, v);
    }

    // ------------------------------------------------------------------ the frame

    private View build() {
        root = new FrameLayout(this);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(24), dp(8), dp(12), dp(8));
        wave = new TutorialViews.Wave(this, c.primary, soft);
        bar.addView(wave, new LinearLayout.LayoutParams(0, dp(24), 1f));
        skip = new TextView(this);
        skip.setText("スキップ");
        skip.setTextColor(c.primary);
        skip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        skip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        skip.setGravity(Gravity.CENTER);
        skip.setPadding(dp(14), 0, dp(14), 0);
        skip.setBackground(ripple(null, dp(24)));
        skip.setOnClickListener(v -> next());
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, dp(48));
        sp.setMarginStart(dp(8));
        bar.addView(skip, sp);
        FrameLayout close = new FrameLayout(this);
        GradientDrawable oval = new GradientDrawable();
        oval.setShape(GradientDrawable.OVAL);
        oval.setColor(c.surfaceHighest);
        close.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), oval, null));
        ImageView x = new ImageView(this);
        x.setImageDrawable(new LucideIcon(LucideIcon.X, c.onSurface));
        close.addView(x, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        close.setContentDescription("閉じる");
        close.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(dp(48), dp(48));
        cl.setMarginStart(dp(4));
        bar.addView(close, cl);
        page.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        holder = new FrameLayout(this);
        page.addView(holder, new LinearLayout.LayoutParams(-1, 0, 1f));
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));
        burst = new TutorialViews.Burst(this, new int[] {c.primary, soft3, soft, onSoft3});
        root.addView(burst, new FrameLayout.LayoutParams(-1, -1));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets i = insets.getInsets(WindowInsets.Type.systemBars()
                | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
            page.setPadding(i.left, i.top, i.right, i.bottom);
            return WindowInsets.CONSUMED;
        });
        return root;
    }

    private RippleDrawable ripple(GradientDrawable shape, float radius) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radius);
        return new RippleDrawable(ColorStateList.valueOf(c.pressed), shape, mask);
    }

    private static GradientDrawable round(int color, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(r);
        return g;
    }

    private TextView text(String s, float sp, int color, boolean strong) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        if (strong) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    /** Shows [s]: WELCOME, FINISH, HUB or a lesson. */
    void show(int s) {
        boolean lesson = s >= 0, was = screen >= 0;
        if (was && !lesson) {
            stop();
            hideKeyboard();
        }
        boolean same = s == screen && holder.getChildCount() > 0;
        screen = s;
        skip.setVisibility(lesson ? View.VISIBLE : View.GONE);
        wave.setVisibility(s == HUB ? View.INVISIBLE : View.VISIBLE);
        View v;
        if (lesson) {
            if (lessonPage == null) lessonPage = buildLesson();
            v = lessonPage;
        } else {
            v = s == WELCOME ? buildWelcome() : s == FINISH ? buildFinish() : buildHub();
            if (s == WELCOME) wave.set(0f, false);
            if (s == FINISH) wave.set(1f, true);
        }
        if (v.getParent() != holder) {
            holder.removeAllViews();
            holder.addView(v, new FrameLayout.LayoutParams(-1, -1));
        }
        if (!same) enter(v);
        if (lesson) start();
    }

    private void enter(View v) {
        if (!Tutorial.moving()) return;
        SegmentStrip.Spring s = new SegmentStrip.Spring(0.8f, 380f);
        v.setAlpha(0f);
        v.setTranslationX(dp(48));
        v.animate().alpha(1f).translationX(0).setInterpolator(s).setDuration(s.durationMs()).start();
    }

    private LinearLayout column(View[] scrollOut, View bottom) {
        LinearLayout all = new LinearLayout(this);
        all.setOrientation(LinearLayout.VERTICAL);
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout in = new LinearLayout(this);
        in.setOrientation(LinearLayout.VERTICAL);
        in.setPadding(dp(24), dp(8), dp(24), dp(16));
        sv.addView(in, new ViewGroup.LayoutParams(-1, -2));
        all.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
        if (bottom != null) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(dp(24), dp(8), dp(24), dp(20));
            all.addView(bottom, lp);
        }
        scrollOut[0] = in;
        return all;
    }

    private static LinearLayout.LayoutParams below(int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = top;
        return lp;
    }

    // ------------------------------------------------------------------ welcome

    private LinearLayout setup;
    private TextView begin;
    private boolean downloading;
    private TextView downloadText;
    private TutorialViews.Wave downloadWave;

    private View buildWelcome() {
        begin = TutorialViews.button(this, "はじめる", c.primary, c.onPrimary, () -> {
            if (!enabledHere()) {
                Toast.makeText(this, "先に、上の準備をすませてください", Toast.LENGTH_SHORT).show();
                return;
            }
            single = false;
            show(firstOpen());
        });
        TextView later = TutorialViews.button(this, "あとで", c.surfaceHighest, c.onSurface, this::finish);
        View[] in = new View[1];
        View v = column(in, TutorialViews.group(this, new float[] {1f, 1.8f}, later, begin));
        LinearLayout l = (LinearLayout) in[0];
        TutorialViews.Hero hero = new TutorialViews.Hero(this,
            new int[] {c.primary, c.onPrimary, soft3, onSoft3, soft, onSoft});
        l.addView(hero, new LinearLayout.LayoutParams(-1, dp(196)));
        hero.enter();
        l.addView(text("Pantaへ\nようこそ", 44, c.onSurface, true), below(dp(20)));
        l.addView(text("基本の操作を、実際に打ちながら2分で覚えられます。", 17, c.onSurfaceVariant, false), below(dp(10)));
        setup = new LinearLayout(this);
        setup.setOrientation(LinearLayout.VERTICAL);
        l.addView(setup, below(dp(20)));
        fillWelcome();
        return v;
    }

    private boolean isDefault() {
        String now = android.provider.Settings.Secure.getString(getContentResolver(),
            android.provider.Settings.Secure.DEFAULT_INPUT_METHOD);
        return now != null && now.startsWith(getPackageName() + "/");
    }

    private boolean enabledHere() {
        return isDefault() && DataAssets.hasMozcData(this) && !downloading;
    }

    /** What is still to be set up before the lessons. */
    private void fillWelcome() {
        if (setup == null) return;
        setup.removeAllViews();
        downloadText = null;
        downloadWave = null;
        boolean data = DataAssets.hasMozcData(this), mine = isDefault();
        if (!data || downloading) {
            LinearLayout r = setupRow(LucideIcon.DOWNLOAD, "変換辞書を入れる",
                "日本語の変換に使います（約 46 MB）。入れたあと、キーボードが一度再起動します。", true, !mine, this::download);
            downloadText = (TextView) r.getTag();
            downloadWave = new TutorialViews.Wave(this, c.primary, soft);
            downloadWave.setVisibility(downloading ? View.VISIBLE : View.GONE);
            ((ViewGroup) downloadText.getParent()).addView(downloadWave, new LinearLayout.LayoutParams(-1, dp(20)));
        }
        if (!mine) {
            boolean on = false;
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            for (InputMethodInfo i : imm.getEnabledInputMethodList()) on |= i.getPackageName().equals(getPackageName());
            final boolean enabled = on;
            setupRow(LucideIcon.KEYBOARD, "キーボードをPantaに切り替える",
                enabled ? "タップして、一覧からPantaを選んでください。" : "タップして、一覧のPantaをオンにしてください。",
                data && !downloading, true, () -> {
                    if (enabled) imm.showInputMethodPicker();
                    else startActivity(new Intent(android.provider.Settings.ACTION_INPUT_METHOD_SETTINGS));
                });
        }
        if (data && mine && !downloading) {
            setup.addView(readyRow(DataAssets.hasZenzModel(this)
                ? "準備はできています"
                : "準備はできています。AIによる変換の補正（Zenz）は、あとから設定で追加できます"));
        }
        begin.setAlpha(enabledHere() ? 1f : 0.38f);
    }

    private View readyRow(String s) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        TutorialViews.Badge b = new TutorialViews.Badge(this).still();
        b.set(0, "", LucideIcon.CHECK, soft, onSoft, false);
        r.addView(b, new LinearLayout.LayoutParams(dp(32), dp(32)));
        TextView t = text(s, 14, c.onSurfaceVariant, false);
        t.setPadding(dp(12), 0, 0, 0);
        r.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        return r;
    }

    private LinearLayout setupRow(int icon, String name, String detail, boolean top, boolean bottom, Runnable onTap) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(16), dp(14), dp(16), dp(14));
        float a = dp(top ? 24 : 4), b = dp(setup.getChildCount() == 0 && !bottom || bottom && !top ? 24 : 4);
        if (top && bottom) b = dp(4);
        GradientDrawable g = new GradientDrawable();
        g.setColor(c.surface);
        g.setCornerRadii(new float[] {a, a, a, a, b, b, b, b});
        r.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), g, null));
        TutorialViews.Badge badge = new TutorialViews.Badge(this).still();
        badge.set(setup.getChildCount(), "", icon, soft, onSoft, false);
        r.addView(badge, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(16), 0, 0, 0);
        texts.addView(text(name, 17, c.onSurface, false));
        TextView d = text(detail, 14, c.onSurfaceVariant, false);
        d.setPadding(0, dp(2), 0, 0);
        texts.addView(d);
        r.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        r.setOnClickListener(v -> onTap.run());
        r.setTag(d);
        setup.addView(r, below(setup.getChildCount() == 0 ? 0 : dp(2)));
        return r;
    }

    private void download() {
        if (downloading) return;
        if (checkSelfPermission(android.Manifest.permission.INTERNET)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "オフラインモードではダウンロードできません。設定の「データ管理」で、"
                + "ファイルから入れてください", Toast.LENGTH_LONG).show();
            return;
        }
        downloading = true;
        fillWelcome();
        new Thread(() -> {
            try {
                DataAssets.downloadFile(this, DataAssets.MOZC_DOWNLOAD_URL, DataAssets.mozcFile(this),
                    DataAssets.MOZC_EXPECTED_SHA256, false, (got, total) -> {
                        long all = total > 0 ? total : DataAssets.MOZC_EXPECTED_BYTES;
                        float f = Math.min(1f, got / (float) all);
                        runOnUiThread(() -> {
                            if (downloadText == null) return;
                            downloadText.setText("ダウンロード中… " + Math.round(f * 100) + "%");
                            downloadWave.set(f, false);
                        });
                    });
                runOnUiThread(this::restartKeyboard);
            } catch (Throwable t) {
                String why = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
                runOnUiThread(() -> {
                    downloading = false;
                    if (isDestroyed()) return;
                    fillWelcome();
                    Toast.makeText(this, "ダウンロードできませんでした: " + why, Toast.LENGTH_LONG).show();
                });
            }
        }, "panta-dl-tutorial").start();
    }

    /**
     * Gboard may hold a session of its own engine: the process starts anew with the dictionary, as
     * after a download from the settings, and the tutorial with it (at the latest when the
     * settings are opened again).
     */
    private void restartKeyboard() {
        prefs.edit().putBoolean(RESUME, true).commit();
        Toast.makeText(this, "辞書を入れました。キーボードを再起動します。画面が閉じたら、"
            + "設定の「日本語入力」を開くと続きから始まります", Toast.LENGTH_LONG).show();
        main.postDelayed(() -> {
            if (!isDestroyed()) {
                startActivity(new Intent(this, SettingsActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            }
            android.os.Process.killProcess(android.os.Process.myPid());
        }, 1200);
    }

    // ------------------------------------------------------------------ the lessons

    private View buildLesson() {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        ScrollView sv = new ScrollView(this);
        LinearLayout in = new LinearLayout(this);
        in.setOrientation(LinearLayout.VERTICAL);
        in.setPadding(dp(24), dp(4), dp(24), dp(8));
        sv.addView(in, new ViewGroup.LayoutParams(-1, -2));
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        badge = new TutorialViews.Badge(this);
        head.addView(badge, new LinearLayout.LayoutParams(dp(64), dp(64)));
        title = text("", 30, c.onSurface, true);
        title.setPadding(dp(16), 0, 0, 0);
        title.setAutoSizeTextTypeUniformWithConfiguration(20, 30, 1, TypedValue.COMPLEX_UNIT_SP);
        title.setMaxLines(1);
        title.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(title, new LinearLayout.LayoutParams(0, dp(48), 1f));
        in.addView(head);
        scene = text("", 16, c.onSurfaceVariant, false);
        in.addView(scene, below(dp(10)));
        v.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        low = new LinearLayout(this);
        low.setOrientation(LinearLayout.VERTICAL);
        low.setPadding(dp(16), dp(4), dp(16), dp(12));
        if (Tutorial.moving()) low.setLayoutTransition(new LayoutTransition());
        card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(12));
        card.setMinimumHeight(dp(64));
        cardIcon = new ImageView(this);
        card.addView(cardIcon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        instruction = text("", 17, onSoft, true);
        instruction.setPadding(dp(12), 0, 0, 0);
        instruction.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        card.addView(instruction, new LinearLayout.LayoutParams(0, -2, 1f));
        low.addView(card, new LinearLayout.LayoutParams(-1, -2));

        fieldRow = new LinearLayout(this);
        fieldRow.setGravity(Gravity.CENTER_VERTICAL);
        field = new EditText(this);
        field.setBackground(round(c.surface, dp(28)));
        field.setTextColor(c.onSurface);
        field.setHintTextColor(c.outline);
        field.setHint("ここに入力されます");
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        field.setPadding(dp(20), 0, dp(20), 0);
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT);
        field.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        field.setPrivateImeOptions(Tutorial.FIELD);
        field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        field.setSaveEnabled(false);
        field.setOnEditorActionListener((t, a, e) -> true);  // Enter with nothing open: stay
        fieldRow.addView(field, new LinearLayout.LayoutParams(0, dp(56), 1f));
        FrameLayout again = new FrameLayout(this);
        again.setBackground(ripple(round(c.surfaceHighest, dp(20)), dp(20)));
        ImageView ri = new ImageView(this);
        ri.setImageDrawable(new LucideIcon(LucideIcon.ROTATE_CCW, c.onSurface));
        again.addView(ri, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        again.setContentDescription("やり直す");
        again.setOnClickListener(x -> start());
        LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(dp(56), dp(56));
        al.setMarginStart(dp(8));
        fieldRow.addView(again, al);
        low.addView(fieldRow, below(dp(8)));

        nextButton = TutorialViews.button(this, "次へ", c.primary, c.onPrimary, this::next);
        nextRow = TutorialViews.group(this, new float[] {1f, 1.8f},
            TutorialViews.button(this, "もう一度", c.surfaceHighest, c.onSurface, this::start), nextButton);
        nextRow.setVisibility(View.GONE);
        low.addView(nextRow, below(dp(8)));
        v.addView(low, new LinearLayout.LayoutParams(-1, -2));
        return v;
    }

    /** The lesson from its beginning: an empty field, then its sentence. */
    private void start() {
        if (screen < 0 || lessonPage == null) return;
        final TutorialLesson l = TutorialLesson.ALL[screen];
        final int me = ++run;
        ready = done = registering = false;
        first = null;
        step = -1;
        sets = 0;
        setAt = 0;
        startedAt = SystemClock.uptimeMillis();
        Tutorial.guide(Tutorial.NONE, 0);
        badge.set(screen, String.valueOf(screen + 1), -1, c.primary, c.onPrimary, false);
        title.setText(l.title);
        scene.setText(l.scene);
        scene.setVisibility(View.VISIBLE);
        nextRow.setVisibility(View.GONE);
        fieldRow.setVisibility(View.VISIBLE);
        if (!resumed) return;  // onResume starts it
        if (screen == TutorialLesson.WORD) putWordAside(); else returnWord();
        Tutorial.set(this, this);
        onCovered(Tutorial.covered());
        field.setText("");
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.restartInput(field);
        showKeyboard();
        progress(0);
        if (screen == TutorialLesson.TYPE) {
            ready = true;
            setStep(0);
            return;
        }
        say(LucideIcon.KEYBOARD, "練習の文を入力しています…", false);
        main.postDelayed(() -> type(me, 0), 500);
    }

    /** The lesson's sentence typed for the user, once the keyboard is there; else asked for. */
    private void type(int me, int tries) {
        if (me != run || !resumed || screen < 0 || ready) return;
        InputMethodService ims = SegmentStrip.service();
        boolean here = ims != null && ims.isInputViewShown() && Tutorial.isField(ims.getCurrentInputEditorInfo());
        if (here && field.length() == 0 && Glide.demo(TutorialLesson.ALL[screen].reading,
                () -> me == run && resumed && !done, () -> main.postDelayed(() -> askToType(me), 1500))) {
            return;
        }
        if (here && tries >= 3 || tries >= 12) {
            askToType(me);
            return;
        }
        if (!here && tries == 4) showKeyboard();
        main.postDelayed(() -> type(me, tries + 1), 300);
    }

    private void askToType(int me) {
        if (me != run || screen < 0 || ready || done) return;
        if (!isDefault()) {
            say(LucideIcon.KEYBOARD, "キーボードをPantaに切り替えると、練習できます", false);
            return;
        }
        String now = field.getText().toString();
        if (now.matches("[ -~]+")) {
            say(LucideIcon.KEYBOARD, "キーボードを日本語に切り替えてから、入力欄の右の矢印を押してください", false);
        } else if (now.isEmpty()) {
            say(LucideIcon.KEYBOARD, "まず、下のキーボードで「" + TutorialLesson.ALL[screen].reading
                + "」と入力してください", false);
        } else {
            say(LucideIcon.ROTATE_CCW, "練習の文をうまく出せませんでした。入力欄の右の矢印を押すと、出し直します", false);
        }
    }

    /** The strip comes up over the app when a segment is picked: the field stays above it. */
    @Override
    public void onCovered(int px) {
        int to = dp(12) + px;
        if (low == null || to == lowTo) return;
        lowTo = to;
        int from = low.getPaddingBottom();
        if (coverAnim != null) coverAnim.cancel();
        if (!Tutorial.moving() || from == to) {
            low.setPadding(dp(16), dp(4), dp(16), to);
            return;
        }
        SegmentStrip.Spring s = new SegmentStrip.Spring(1f, 800f);
        coverAnim = android.animation.ValueAnimator.ofInt(from, to);
        coverAnim.setDuration(s.durationMs());
        coverAnim.setInterpolator(s);
        coverAnim.addUpdateListener(a -> low.setPadding(dp(16), dp(4), dp(16), (int) a.getAnimatedValue()));
        coverAnim.start();
    }

    private android.animation.ValueAnimator coverAnim;
    private int lowTo = -1;

    private void stop() {
        run++;
        Tutorial.set(this, null);
        returnWord();
    }

    private void showKeyboard() {
        final int me = run;
        field.requestFocus();
        main.postDelayed(() -> {
            if (me != run || !resumed || screen < 0) return;
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(field, 0);
        }, 80);
    }

    private void hideKeyboard() {
        ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(root.getWindowToken(), 0);
    }

    private void say(int icon, String s, boolean good) {
        card.setBackground(round(good ? soft3 : soft, dp(good ? 28 : 20)));
        cardIcon.setImageDrawable(new LucideIcon(icon, good ? onSoft3 : onSoft));
        instruction.setTextColor(good ? onSoft3 : onSoft);
        if (s.contentEquals(instruction.getText())) return;
        instruction.setText(s);
        if (!Tutorial.moving()) return;
        SegmentStrip.Spring sp = new SegmentStrip.Spring(0.6f, 600f);
        card.setScaleX(0.96f);
        card.setScaleY(0.96f);
        card.animate().scaleX(1f).scaleY(1f).setInterpolator(sp).setDuration(sp.durationMs()).start();
    }

    private void progress(float inLesson) {
        wave.set((screen + inLesson) / TutorialLesson.ALL.length, true);
    }

    private void setStep(int s) {
        TutorialLesson l = TutorialLesson.ALL[screen];
        if (s > step && step >= 0) field.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
        step = s;
        String t = l.steps[s];
        if (t.contains("%s")) t = t.replace("%s", first == null ? "合う" : first);
        say(LucideIcon.CHEVRON_RIGHT, t, false);
        progress(s / (float) l.steps.length);
        int kind = Tutorial.NONE, index = l.target;
        switch (screen) {
            case TutorialLesson.TYPE:
                if (s == 1) kind = Tutorial.BUTTON;
                break;
            case TutorialLesson.PICK:
                if (s == 0) kind = Tutorial.SEGMENT;
                break;
            case TutorialLesson.SPLIT:
                kind = Tutorial.DRAG_LEFT;
                break;
            default:
                kind = s == 0 ? Tutorial.JOIN : s == 1 ? Tutorial.SEGMENT : s == 2 ? Tutorial.BUTTON : Tutorial.NONE;
                if (s == 0) index = 1;
                break;
        }
        Tutorial.guide(kind, index);
    }

    @Override
    public void onStrip(List<String[]> segs) {
        if (screen < 0 || done || registering || segs.isEmpty()) return;
        TutorialLesson l = TutorialLesson.ALL[screen];
        if (!ready && !TutorialLesson.begins(screen, segs)) {
            StringBuilder all = new StringBuilder();
            for (String[] s : segs) all.append(s[1]);
            if (!all.toString().equals(l.reading)) return;  // still being typed
            // Typed, but this phone's words made something else of it (公園|出会う).
            long now = SystemClock.uptimeMillis();
            if (sets > 0 && now - setAt < 500) return;
            if (sets < 3) {
                sets++;
                setAt = now;
                final int me = run;
                main.post(() -> {
                    if (me == run && !ready) SegmentStrip.setSentence(TutorialLesson.spec(screen));
                });
                main.postDelayed(() -> {
                    if (me == run && !ready) onStrip(SegmentStrip.shown());
                }, 600);
                return;
            }
        }
        if (screen == TutorialLesson.PICK && !ready) {
            String[] t = l.targetOf(segs);
            first = t == null ? null : t[0];
        }
        int s = l.step(screen, segs, first);
        if (s == TutorialLesson.LOST) {
            if (!ready) return;  // still being typed
            Tutorial.guide(Tutorial.NONE, 0);
            step = -1;
            say(LucideIcon.ROTATE_CCW, "文が変わりました。入力欄の右の矢印を押すと、はじめの文に戻ります", false);
            return;
        }
        ready = true;
        if (s == TutorialLesson.DONE) finishLesson();
        else if (s != step) setStep(s);
        else if (screen == TutorialLesson.SPLIT && !segs.get(0)[1].equals("ここでは")) {
            say(LucideIcon.ROTATE_CCW, "おしい。「ここで」のすぐ後ろまで動かしてください。入力欄の右の矢印で、はじめに戻せます", false);
        }
    }

    @Override
    public void onClosed() {
        // Our own emptying of the field closes the sentence before, too.
        if (screen < 0 || done || registering || SystemClock.uptimeMillis() - startedAt < 450
            || field.length() == 0) return;
        if (screen == TutorialLesson.TYPE) {
            finishLesson();
            return;
        }
        if (!ready) return;
        final int me = run;
        ready = false;
        Tutorial.guide(Tutorial.NONE, 0);
        say(LucideIcon.ROTATE_CCW, "文が決まりました。もう一度、はじめの文を出します", false);
        main.postDelayed(() -> {
            if (me == run && resumed) start();
        }, 1200);
    }

    @Override
    public void onRegistering(boolean open) {
        if (screen != TutorialLesson.WORD || done) return;
        registering = open;
        if (open) setStep(3);
    }

    @Override
    public void onRegistered(String value, String reading) {
        if (screen != TutorialLesson.WORD || done) return;
        prefs.edit().putString(PRACTICE, reading + "\t" + value).apply();
        finishLesson();
    }

    private void finishLesson() {
        done = true;
        TutorialLesson l = TutorialLesson.ALL[screen];
        prefs.edit().putInt(LESSONS_DONE, prefs.getInt(LESSONS_DONE, 0) | 1 << screen).apply();
        Tutorial.guide(Tutorial.NONE, 0);
        badge.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
        badge.set(screen + 2, "", LucideIcon.CHECK, soft3, onSoft3, true);
        burst.from(badge);
        progress(1f);
        say(LucideIcon.CHECK, l.end, true);
        nextButton.setText(single ? "一覧へ" : screen == TutorialLesson.ALL.length - 1 ? "完了" : "次へ");
        scene.setVisibility(View.GONE);
        nextRow.setVisibility(View.VISIBLE);
    }

    private void next() {
        if (single) show(HUB);
        else if (screen + 1 < TutorialLesson.ALL.length) {
            show(screen + 1);
            enter(lessonPage);
        } else show(FINISH);
    }

    /** The first lesson not done yet. */
    private int firstOpen() {
        int d = prefs.getInt(LESSONS_DONE, 0);
        for (int i = 0; i < TutorialLesson.ALL.length; i++) if ((d & 1 << i) == 0) return i;
        return 0;
    }

    // ------------------------------------------------------------------ the practice word

    /** The practice word as registered before would make the lesson's sentence come out as one. */
    private void putWordAside() {
        Set<String> out = new HashSet<>(prefs.getStringSet(ASIDE, new HashSet<>()));
        for (WordStore.Entry e : WordStore.list(this)) {
            if (e.reading.equals(TutorialLesson.WORD_READING)) out.add(e.value);
        }
        if (out.isEmpty()) return;
        prefs.edit().putStringSet(ASIDE, out).commit();
        for (String v : out) WordStore.remove(this, TutorialLesson.WORD_READING, v);
        SegmentStrip.runOffMain(MozkeyBridge::reloadWords);
    }

    private void returnWord() {
        Set<String> out = prefs.getStringSet(ASIDE, new HashSet<>());
        if (out.isEmpty()) return;
        for (String v : out) WordStore.add(this, TutorialLesson.WORD_READING, v);
        prefs.edit().remove(ASIDE).commit();
        SegmentStrip.runOffMain(MozkeyBridge::reloadWords);
    }

    // ------------------------------------------------------------------ the summary

    private View buildFinish() {
        View[] in = new View[1];
        View v = column(in, TutorialViews.group(this, new float[] {1f},
            TutorialViews.button(this, "使いはじめる", c.primary, c.onPrimary, this::finish)));
        LinearLayout l = (LinearLayout) in[0];
        TutorialViews.Badge b = new TutorialViews.Badge(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(120), dp(120));
        l.addView(b, lp);
        b.set(0, "", LucideIcon.CHECK, soft3, onSoft3, false);
        b.post(() -> {
            b.set(2, "", LucideIcon.CHECK, c.primary, c.onPrimary, true);
            burst.from(b);
        });
        l.addView(text("基本は\nこれでばっちり", 40, c.onSurface, true), below(dp(16)));
        String[][] all = {{"文節をタップ", "候補を選ぶ"}, {"縦線をドラッグ", "区切りを動かす"},
            {"縦線をタップ", "つなげる"}, {"本のボタン", "単語を登録"}};
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < all.length; i++) {
            LinearLayout r = new LinearLayout(this);
            r.setPadding(dp(20), dp(13), dp(20), dp(13));
            r.setBackground(part(i == 0, i == all.length - 1));
            r.addView(text(all[i][0], 16, c.onSurface, true), new LinearLayout.LayoutParams(0, -2, 1f));
            r.addView(text(all[i][1], 16, c.onSurfaceVariant, false), new LinearLayout.LayoutParams(0, -2, 1f));
            list.addView(r, below(i == 0 ? 0 : dp(2)));
        }
        l.addView(list, below(dp(20)));
        String word = prefs.getString(PRACTICE, null);
        if (word != null && word.contains("\t")) l.addView(practiceCard(word), below(dp(12)));
        l.addView(text("設定の「使い方」から、いつでも受け直せます。", 14, c.onSurfaceVariant, false), below(dp(16)));
        return v;
    }

    private GradientDrawable part(boolean top, boolean bottom) {
        float a = dp(top ? 24 : 4), b = dp(bottom ? 24 : 4);
        GradientDrawable g = new GradientDrawable();
        g.setColor(c.surface);
        g.setCornerRadii(new float[] {a, a, a, a, b, b, b, b});
        return g;
    }

    private View practiceCard(String word) {
        final int tab = word.indexOf('\t');
        final String reading = word.substring(0, tab), value = word.substring(tab + 1);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(round(soft3, dp(24)));
        box.setPadding(dp(20), dp(16), dp(20), dp(16));
        TextView t = text("練習で登録した「" + value + "」は、どうしますか？", 16, onSoft3, false);
        box.addView(t);
        LinearLayout[] row = new LinearLayout[1];
        Runnable[] after = new Runnable[2];
        TextView drop = TutorialViews.button(this, "消す", c.surface, c.onSurface, () -> {
            WordStore.remove(this, reading, value);
            SegmentStrip.runOffMain(MozkeyBridge::reloadWords);
            after[0].run();
        });
        TextView keep = TutorialViews.button(this, "残す", c.surface, c.onSurface, () -> after[1].run());
        row[0] = TutorialViews.group(this, new float[] {1f, 1f}, drop, keep);
        after[0] = () -> answered(t, row[0], "「" + value + "」を消しました。");
        after[1] = () -> answered(t, row[0], "「" + value + "」を残しました。設定の「登録した単語」で消せます。");
        box.addView(row[0], below(dp(12)));
        return box;
    }

    private void answered(TextView t, View row, String s) {
        prefs.edit().remove(PRACTICE).apply();
        t.setText(s);
        row.setVisibility(View.GONE);
    }

    // ------------------------------------------------------------------ the list

    private View buildHub() {
        int d = prefs.getInt(LESSONS_DONE, 0), n = Integer.bitCount(d), all = TutorialLesson.ALL.length;
        String go = n == 0 ? "はじめる" : n < all ? "続きから" : "もう一度はじめから";
        TextView main = TutorialViews.button(this, go, c.primary, c.onPrimary, () -> begin(n == all ? 0 : firstOpen()));
        View bottom = n > 0 && n < all
            ? TutorialViews.group(this, new float[] {1f, 1.4f},
                TutorialViews.button(this, "はじめから", c.surfaceHighest, c.onSurface, () -> begin(0)), main)
            : TutorialViews.group(this, new float[] {1f}, main);
        View[] in = new View[1];
        View v = column(in, bottom);
        LinearLayout l = (LinearLayout) in[0];
        l.addView(text("使い方", 44, c.onSurface, true));
        l.addView(text("実際に打ちながら覚えられます。気になるところだけでも大丈夫です。", 16, c.onSurfaceVariant, false), below(dp(8)));
        l.addView(text("基本コース", 14, c.primary, true), below(dp(24)));
        for (int i = 0; i < all; i++) {
            final int at = i;
            boolean ok = (d & 1 << i) != 0;
            LinearLayout r = new LinearLayout(this);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(16), dp(12), dp(16), dp(12));
            r.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), part(i == 0, i == all - 1), null));
            TutorialViews.Badge b = new TutorialViews.Badge(this).still();
            b.set(i, String.valueOf(i + 1), ok ? LucideIcon.CHECK : -1, ok ? c.primary : soft, ok ? c.onPrimary : onSoft, false);
            r.addView(b, new LinearLayout.LayoutParams(dp(48), dp(48)));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setPadding(dp(16), 0, dp(8), 0);
            texts.addView(text(TutorialLesson.ALL[i].title, 18, c.onSurface, false));
            texts.addView(text(ok ? "完了" : "約30秒", 14, c.onSurfaceVariant, false));
            r.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
            ImageView more = new ImageView(this);
            more.setImageDrawable(new LucideIcon(LucideIcon.CHEVRON_RIGHT, c.onSurfaceVariant));
            r.addView(more, new LinearLayout.LayoutParams(dp(22), dp(22)));
            r.setOnClickListener(x -> {
                if (!canPractise()) return;
                single = true;
                show(at);
            });
            l.addView(r, below(i == 0 ? dp(10) : dp(2)));
        }
        return v;
    }

    private void begin(int lesson) {
        if (!canPractise()) return;
        single = false;
        show(lesson);
    }

    /** Else what is missing is shown (the welcome's). */
    private boolean canPractise() {
        if (enabledHere()) return true;
        show(WELCOME);
        return false;
    }
}
