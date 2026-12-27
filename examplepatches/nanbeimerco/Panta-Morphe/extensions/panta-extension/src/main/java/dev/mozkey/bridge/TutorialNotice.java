package dev.mozkey.bridge;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.UserManager;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The strip's word that there is a tutorial, when the keyboard opens: to everyone, also who only
 * updated Panta. Gone with the first key; at most {@link #TIMES} times, and never again after its
 * cross or once the tutorial was opened. Main thread.
 */
final class TutorialNotice extends LinearLayout {
    static final int NONE = 0, NEEDS_DATA = 1, NEW = 2, UPDATED = 3;
    static final int TIMES = 3;
    private static final String SHOWN = "notice_shown", OFF = "notice_off";
    private static final long SETTLE_MS = 350, SAME_OPENING_MS = 10_000;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Object TOKEN = new Object();
    private static int kind = NONE;
    private static long countedAt = -SAME_OPENING_MS;

    // ------------------------------------------------------------------ when

    static boolean showing() {
        return kind != NONE;
    }

    /** The keyboard's window came up or went. */
    static void window(boolean visible) {
        main.removeCallbacksAndMessages(TOKEN);
        if (visible) {
            main.postAtTime(TutorialNotice::offer, TOKEN, SystemClock.uptimeMillis() + SETTLE_MS);
        } else if (kind != NONE) {
            kind = NONE;
            SegmentStrip.showOffer();
        }
    }

    private static void offer() {
        InputMethodService ims = SegmentStrip.service();
        // The tutorial is about live conversion.
        if (kind != NONE || ims == null || !ims.isInputViewShown() || InputMode.simple()) return;
        // The settings cannot be read, nor a screen opened, before the phone is unlocked.
        UserManager um = (UserManager) ims.getSystemService(Context.USER_SERVICE);
        KeyguardManager km = (KeyguardManager) ims.getSystemService(Context.KEYGUARD_SERVICE);
        if (um != null && !um.isUserUnlocked() || km != null && km.isKeyguardLocked()) return;
        if (Tutorial.active() || SoftCommit.inPasswordField() || !SegmentStrip.idle()
            || !field(ims.getCurrentInputEditorInfo(), ims.getPackageName())) return;
        int k = next(ims);
        if (k == NONE) return;
        long now = SystemClock.uptimeMillis();
        if (now - countedAt >= SAME_OPENING_MS) {
            SharedPreferences p = TutorialActivity.prefs(ims);
            p.edit().putInt(SHOWN, p.getInt(SHOWN, 0) + 1).apply();
        }
        countedAt = now;
        kind = k;
        MozkeyBridge.trace("tutorial notice " + k);
        SegmentStrip.showOffer();
    }

    /** Ordinary text in another app. */
    static boolean field(EditorInfo ei, String own) {
        return ei != null && !own.equals(ei.packageName)
            && (ei.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT;
    }

    /** What there is to say now, NONE when it was said often enough. */
    static int next(Context ctx) {
        SharedPreferences p = TutorialActivity.prefs(ctx);
        if (p.getBoolean(OFF, false) || p.getInt(SHOWN, 0) >= TIMES) return NONE;
        return !DataAssets.hasMozcData(ctx) ? NEEDS_DATA : TutorialActivity.isNew(ctx) ? NEW : UPDATED;
    }

    /** A key was touched: not in the way of typing. */
    static void typed() {
        main.removeCallbacksAndMessages(TOKEN);
        if (kind == NONE) return;
        kind = NONE;
        SegmentStrip.showOffer();
    }

    /** Never again. */
    static void off(Context ctx) {
        TutorialActivity.prefs(ctx).edit().putBoolean(OFF, true).apply();
        kind = NONE;
    }

    private static void close() {
        InputMethodService ims = SegmentStrip.service();
        if (ims != null) off(ims);
        SegmentStrip.showOffer();
    }

    private static void open() {
        InputMethodService ims = SegmentStrip.service();
        if (ims == null) return;
        int screen = kind == UPDATED ? TutorialActivity.HUB : TutorialActivity.WELCOME;
        close();
        TutorialActivity.open(ims, screen);
        ims.requestHideSelf(0);
    }

    // ------------------------------------------------------------------ the view

    private final LinearLayout.LayoutParams fill = new LinearLayout.LayoutParams(0, -1, 1f);
    private int drawn = NONE, ink, key, accent, onAccent;

    TutorialNotice(Context ctx) {
        super(ctx);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
    }

    private int dp(float v) {
        return TutorialViews.dp(getContext(), v);
    }

    /** From the strip's rendering. */
    void show(int[] pal) {
        show(kind, pal);
    }

    void show(int k, int[] pal) {
        if (k == NONE) {
            drawn = NONE;
            return;
        }
        int on = pal.length > 6 ? pal[6] : pal[0];
        if (k == drawn && ink == pal[2] && key == pal[1] && accent == pal[5] && onAccent == on) return;
        boolean enter = drawn == NONE;
        drawn = k;
        key = pal[1];
        ink = pal[2];
        accent = pal[5];
        onAccent = on;
        removeAllViews();
        TextView t = new TextView(getContext());
        t.setText(k == NEEDS_DATA ? "Pantaの変換を使うには、辞書の準備が必要です"
            : k == NEW ? "Pantaの使い方を2分で練習できます"
            : "単語の登録など、使い方を練習できるようになりました");
        t.setTextColor(ink);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setMaxLines(2);
        t.setPadding(dp(10), 0, dp(8), 0);
        t.setAutoSizeTextTypeUniformWithConfiguration(10, 14, 1, TypedValue.COMPLEX_UNIT_SP);
        addView(t, fill);
        TextView b = TutorialViews.button(getContext(),
            k == NEEDS_DATA ? "準備する" : k == NEW ? "はじめる" : "見てみる", accent, onAccent, () -> {
                SegmentStrip.keyHaptic(this);
                open();
            });
        b.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        b.setPadding(dp(16), 0, dp(16), 0);
        b.setMinimumHeight(0);
        addView(b, new LinearLayout.LayoutParams(-2, dp(40)));
        FrameLayout x = new FrameLayout(getContext());
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(key);
        shape.setCornerRadius(dp(20));
        x.setBackground(new RippleDrawable(ColorStateList.valueOf((ink & 0x00FFFFFF) | 0x1F000000), shape, null));
        ImageView i = new ImageView(getContext());
        i.setImageDrawable(new LucideIcon(LucideIcon.X, ink));
        x.addView(i, new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER));
        x.setContentDescription("案内を閉じる");
        x.setOnClickListener(v -> {
            SegmentStrip.keyHaptic(v);
            close();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(40), dp(40));
        lp.setMarginStart(dp(6));
        addView(x, lp);
        if (!enter || !Tutorial.moving()) return;
        SegmentStrip.Spring s = new SegmentStrip.Spring(0.7f, 380f);
        setAlpha(0f);
        setTranslationX(dp(32));
        animate().alpha(1f).translationX(0).setInterpolator(s).setDuration(s.durationMs()).start();
    }
}
