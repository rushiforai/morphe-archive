package dev.mozkey.bridge;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The strip while a word is offered (see WordOffer). Material 3 Expressive: a button group whose
 * buttons change shape when pressed and take width from their neighbour, spring motion, and a
 * badge that turns from a rounded square into a cookie when the word is registered. Editing, two
 * text fields between the buttons, one above the other where the strip may have two rows: the
 * one typed in is outlined and less round (and wider, side by side).
 */
final class WordOfferView extends LinearLayout {
    private final Pill back, main, side;
    private final Badge badge;
    private final LinearLayout texts;
    private final TextView ruby, word, label, sideText;
    private final View sideIcon;
    private final Field[] fields = new Field[2];
    private final LinearLayout pair;  // the fields
    private boolean stacked;
    private boolean blinking;
    private boolean caretOn = true;
    private int state = WordOffer.NONE;
    private int onContainer, onAccent, accent;

    WordOfferView(Context ctx) {
        super(ctx);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setClipChildren(false);

        back = new Pill(ctx);
        View arrow = new View(ctx);
        back.addView(arrow, new LayoutParams(dp(22), dp(22)));
        back.setTag(arrow);
        back.setContentDescription("修正をやめる");
        back.setOnClickListener(v -> {
            WordOffer.haptic(v);
            WordOffer.cancelEdit();
        });
        addView(back, side(dp(48)));

        main = new Pill(ctx);
        main.setGravity(Gravity.CENTER_VERTICAL);
        main.setPadding(dp(8), 0, dp(16), 0);
        badge = new Badge(ctx);
        LayoutParams blp = new LayoutParams(dp(32), dp(32));
        blp.setMarginEnd(dp(10));
        main.addView(badge, blp);
        texts = new LinearLayout(ctx);
        texts.setOrientation(VERTICAL);
        ruby = text(ctx, 11, false);
        word = text(ctx, 17, true);
        word.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(ruby);
        texts.addView(word);
        main.addView(texts, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
        label = text(ctx, 14, true);
        main.addView(new View(ctx), new LayoutParams(0, 1, 1f));
        LayoutParams llp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        llp.setMarginStart(dp(12));
        main.addView(label, llp);
        main.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        main.setOnClickListener(v -> {
            if (state != WordOffer.OFFER) return;
            WordOffer.haptic(v);
            WordOffer.tapMain();
        });
        main.setOnLongClickListener(v -> WordOffer.longPressMain());  // Android's own haptic
        main.setAccessibilityDelegate(new AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                if (state != WordOffer.OFFER) return;
                info.addAction(new AccessibilityNodeInfo.AccessibilityAction(
                    AccessibilityNodeInfo.ACTION_LONG_CLICK, "単語と読みを修正"));
            }
        });
        LayoutParams mlp = new LayoutParams(0, dp(48), 1f);
        addView(main, mlp);
        pair = new LinearLayout(ctx);
        pair.setClipChildren(false);
        pair.setVisibility(GONE);
        for (int i = 0; i < 2; i++) {
            fields[i] = new Field(ctx, i, i == WordOffer.WORD ? "単語" : "読み");
            LayoutParams p = new LayoutParams(0, dp(48), 1f);
            if (i > 0) p.setMarginStart(dp(4));
            pair.addView(fields[i], p);
        }
        addView(pair, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        side = new Pill(ctx);
        sideIcon = new View(ctx);
        side.addView(sideIcon, new LayoutParams(dp(22), dp(22)));
        sideText = text(ctx, 14, true);
        side.addView(sideText);
        side.setOnClickListener(v -> {
            WordOffer.haptic(v);
            WordOffer.tapSide();
        });
        LayoutParams slp = side(dp(48));
        slp.setMarginStart(dp(4));
        addView(side, slp);

        // Expressive button group: the pressed button widens, its neighbour gives way.
        main.neighbour = side;
        side.neighbour = null;
        side.grows = true;
        back.grows = true;
        ((LayoutParams) back.getLayoutParams()).setMarginEnd(dp(4));
    }

    /** A narrow strip (a floating keyboard) or a long word: the word matters more than the label. */
    private void fit() {
        int w = room;
        if (w <= 0) return;
        boolean done = state == WordOffer.DONE || state == WordOffer.HIDDEN;
        float need = label.getPaint().measureText(label.getText().toString()) + dp(12);
        int others = dp(4) + side.restWidth + main.getPaddingLeft() + main.getPaddingRight() + dp(42);
        float texts = Math.max(word.getPaint().measureText(word.getText().toString()),
                ruby.getPaint().measureText(ruby.getText().toString()));
        int v = !done && others + texts + need > w ? GONE : VISIBLE;
        if (label.getVisibility() != v) label.setVisibility(v);
        // What was done matters more than the word.
        int t = done && others + texts + need > w ? GONE : VISIBLE;
        if (this.texts.getVisibility() != t) {
            this.texts.setVisibility(t);
            LayoutParams p = (LayoutParams) label.getLayoutParams();
            p.setMarginStart(t == GONE ? 0 : dp(12));
            label.setLayoutParams(p);
        }
    }

    private int room;

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        if (w != room) {
            room = w;
            if (state != WordOffer.NONE) fit();
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    private LayoutParams side(int w) {
        return new LayoutParams(w, dp(48));
    }

    private TextView text(Context ctx, int sp, boolean strong) {
        TextView t = new TextView(ctx);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setSingleLine(true);
        t.setIncludeFontPadding(false);
        if (strong) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
            getResources().getDisplayMetrics()));
    }

    // ------------------------------------------------------------------ what it shows

    /**
     * The height of a row: what the strip has room for. With [gap] >= 0 the fields are in two rows
     * that far apart, and the buttons beside them as high as both.
     */
    void setButtonHeight(int h, int gap) {
        int all = gap < 0 ? h : 2 * h + gap;
        for (Pill p : new Pill[] {back, main, side}) {
            if (p.getLayoutParams().height != all) {
                p.getLayoutParams().height = all;
                p.requestLayout();
            }
            p.setFull(h / 2f);
        }
        stacked = gap >= 0;
        pair.setOrientation(stacked ? VERTICAL : HORIZONTAL);
        for (int i = 0; i < 2; i++) {
            LayoutParams p = (LayoutParams) fields[i].getLayoutParams();
            p.height = h;
            p.width = stacked ? LayoutParams.MATCH_PARENT : 0;
            p.setMarginStart(stacked || i == 0 ? 0 : dp(4));
            p.topMargin = stacked && i > 0 ? gap : 0;
            fields[i].setLayoutParams(p);
            fields[i].share();
        }
    }

    private boolean segment;

    /** The fields register from a segment: closed with a cross, [note] what the segment becomes. */
    void fromSegment(boolean on, String note) {
        segment = on;
        fields[WordOffer.READING].note(note);
    }

    void show(int next, String value, String reading, int[] pal, boolean dark) {
        if (next == WordOffer.NONE) {
            state = next;
            stopBlink();
            return;
        }
        boolean hidden = next == WordOffer.HIDDEN;
        colors(pal, dark, next == WordOffer.EDIT, hidden);
        boolean changed = next != state;
        boolean entering = state == WordOffer.NONE;
        state = next;
        boolean edit = next == WordOffer.EDIT, done = next == WordOffer.DONE;
        back.setVisibility(edit ? VISIBLE : GONE);
        main.setVisibility(edit ? GONE : VISIBLE);
        pair.setVisibility(edit ? VISIBLE : GONE);
        ruby.setText(reading.isEmpty() ? "読み？" : reading);
        word.setText(value);
        label.setText(hidden ? "もう出しません" : done ? "登録しました"
            : reading.isEmpty() ? "読みを入れて登録" : "辞書に登録");
        main.setClickable(next == WordOffer.OFFER);
        main.setLongClickable(next == WordOffer.OFFER);
        main.setContentDescription(hidden ? value + "のボタンはもう出しません" : done ? value + "を登録しました"
            : reading.isEmpty() ? value + "の読みを入れて辞書に登録"
            : value + "、読み " + reading + "、辞書に登録");
        boolean undo = done || hidden;
        boolean said = undo || (edit && segment);  // in words, not an icon
        sideIcon.setVisibility(said ? GONE : VISIBLE);
        sideText.setVisibility(said ? VISIBLE : GONE);
        sideText.setText(hidden ? "元に戻す" : done ? "取り消す" : "登録");
        if (edit) sideText.setTextColor(onAccent);
        back.setContentDescription(segment ? "登録をやめる" : "修正をやめる");
        side.setContentDescription(hidden ? "またボタンを出す" : done ? "登録を取り消す" : edit ? "この単語と読みで登録" : "登録しない");
        sideIcon.setBackground(new LucideIcon(edit ? LucideIcon.CHECK : LucideIcon.X,
            edit ? onAccent : onContainer));
        ((View) back.getTag()).setBackground(new LucideIcon(
            segment ? LucideIcon.X : LucideIcon.ARROW_LEFT, onContainer));
        side.rest(said ? Math.round(sideText.getPaint().measureText(sideText.getText().toString())) + dp(32) : dp(edit ? 56 : 48), changed);
        fit();
        badge.set(done, changed && !entering);
        if (edit) startBlink();
        else stopBlink();
        if (entering) enter();
        else if (changed) swap();
        if (changed && done) performHapticFeedback(HapticFeedbackConstants.CONFIRM);
    }

    private void colors(int[] pal, boolean dark, boolean edit, boolean hidden) {
        int bg = pal[0], chip = pal[1], text = pal[2];
        accent = pal[5];
        onAccent = pal.length > 6 ? pal[6] : bg;
        // The container as tinted as the text on it allows (4.5:1).
        float t = dark || SegmentStrip.luminanceOf(bg) < 0.5 ? 0.48f : 0.30f;
        // An accent across the colour wheel from the keys (Science's yellow on blue) mixes to
        // grey: the container is then a lighter or darker tone of the keys' own colour.
        int tint = opposed(chip, accent) ? text : accent;
        if (tint == text) t = 0.20f;
        int container = SegmentStrip.mixColor(chip, tint, t);
        while (t > 0.06f && contrast(text, container) < 4.5) {
            t -= 0.04f;
            container = SegmentStrip.mixColor(chip, tint, t);
        }
        onContainer = text;
        int quiet = SegmentStrip.mixColor(chip, tint, tint == text ? 0.04f : Math.min(t, 0.10f));
        main.color(hidden ? quiet : container, text);
        back.color(quiet, text);
        side.color(edit ? accent : quiet, edit ? onAccent : text);
        for (TextView v : new TextView[] {ruby, word, label, sideText}) v.setTextColor(text);
        for (Field f : fields) f.color(container, quiet, text, accentOn(quiet, text));
        badge.color(hidden ? container : accent, hidden ? text : onAccent);
        badge.off = hidden;
    }

    /** The accent where it can be told from [fill] (3:1), else the text's colour. */
    private int accentOn(int fill, int text) {
        return contrast(accent, fill) >= 3 ? accent : text;
    }

    /** What field [i] shows: [from, to) of [text] is being composed, the cursor behind it. */
    void field(int i, boolean on, String text, int from, int to) {
        field(i, on, text, from, to, false);
    }

    /** [all]: the whole text is selected. */
    void field(int i, boolean on, String text, int from, int to, boolean all) {
        fields[i].all = all;
        fields[i].set(on, text, from, to);
    }

    private static boolean opposed(int a, int b) {
        float[] x = new float[3], y = new float[3];
        SegmentStrip.toHsl(a, x);
        SegmentStrip.toHsl(b, y);
        float d = Math.abs(x[0] - y[0]);
        return x[1] > 0.15f && y[1] > 0.15f && Math.min(d, 360f - d) > 70f;
    }

    private static double contrast(int a, int b) {
        double x = Color.luminance(a | 0xFF000000), y = Color.luminance(b | 0xFF000000);
        return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05);
    }

    // ------------------------------------------------------------------ motion

    /** In: a fast spatial spring (it may overshoot); the fade does not bounce. */
    private void enter() {
        SegmentStrip.Spring s = new SegmentStrip.Spring(0.6f, 800f);
        setAlpha(0f);
        setScaleX(0.92f);
        setScaleY(0.92f);
        animate().cancel();
        animate().scaleX(1f).scaleY(1f).setInterpolator(s).setDuration(s.durationMs()).start();
        fade(this);
    }

    private void swap() {
        for (int i = 0; i < main.getChildCount(); i++) fade(main.getChildAt(i));
        for (Field f : fields) fade(f);
        fade(sideIcon);
        fade(sideText);
    }

    private static void fade(View v) {
        SegmentStrip.Spring s = new SegmentStrip.Spring(1f, 3800f);
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(s.durationMs());
        a.setInterpolator(s);
        a.addUpdateListener(x -> v.setAlpha((float) x.getAnimatedValue()));
        a.start();
    }

    /** Field [i] (-1: nothing in them) cannot be registered as it is. */
    void refuse(int i) {
        performHapticFeedback(HapticFeedbackConstants.REJECT);
        if (i < 0 && state == WordOffer.EDIT) {
            i = WordOffer.WORD;
            fields[i].hint("登録できませんでした");
        } else if (i < 0) label.setText("登録できませんでした");
        else fields[i].hint(i == WordOffer.WORD ? "40字以内で入力" : "ひらがなで入力");
        View shaken = i < 0 ? main : fields[i];
        SegmentStrip.Spring s = new SegmentStrip.Spring(0.25f, 1400f);
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(s.durationMs());
        a.setInterpolator(s);
        a.addUpdateListener(x -> shaken.setTranslationX(dp(10) * (1f - (float) x.getAnimatedValue())));
        a.start();
    }

    // Timed, not animated: with animations off it would end at once, the cursor gone.
    private final Runnable blink = new Runnable() {
        @Override
        public void run() {
            caret(!caretOn);
            postDelayed(this, 500);
        }
    };

    private void caret(boolean on) {
        caretOn = on;
        for (Field f : fields) f.invalidate();
    }

    private void startBlink() {
        if (!blinking) steady();
    }

    /** The cursor shows, and blinks from now on (again after something was typed). */
    private void steady() {
        blinking = true;
        removeCallbacks(blink);
        caret(true);
        postDelayed(blink, 500);
    }

    private void stopBlink() {
        blinking = false;
        removeCallbacks(blink);
    }

    @Override
    protected void onDetachedFromWindow() {
        stopBlink();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
    }

    /** A button of the group: fully round, less so while pressed. */
    private final class Pill extends LinearLayout {
        private final GradientDrawable shape = new GradientDrawable();
        private final GradientDrawable mask = new GradientDrawable();
        private final RippleDrawable ripple;
        private float full = dp(24), press;  // 0 at rest .. 1 pressed
        private int restWidth = dp(48);
        private float extra;
        private ValueAnimator anim, widthAnim;
        Pill neighbour;
        boolean grows;

        Pill(Context ctx) {
            super(ctx);
            setGravity(Gravity.CENTER);
            mask.setColor(Color.WHITE);
            ripple = new RippleDrawable(ColorStateList.valueOf(0x1F000000), shape, mask);
            setBackground(ripple);
            round();
        }

        void color(int fill, int content) {
            shape.setColor(fill);
            ripple.setColor(ColorStateList.valueOf((content & 0xFFFFFF) | 0x1F000000));
        }

        void setFull(float r) {
            if (r == full) return;
            full = r;
            round();
        }

        private void round() {
            float r = Math.max(0f, full + (dp(12) - full) * press);
            shape.setCornerRadius(r);
            mask.setCornerRadius(r);
        }

        /** Its width at rest (not for the one that takes the room left). */
        void rest(int w, boolean animate) {
            if (w == restWidth) return;
            int from = restWidth;
            restWidth = w;
            if (widthAnim != null) widthAnim.cancel();
            if (!animate) {
                width();
                return;
            }
            SegmentStrip.Spring s = new SegmentStrip.Spring(0.8f, 380f);
            widthAnim = ValueAnimator.ofFloat(from, w);
            widthAnim.setDuration(s.durationMs());
            widthAnim.setInterpolator(s);
            widthAnim.addUpdateListener(x -> {
                getLayoutParams().width = Math.round((float) x.getAnimatedValue() + extra);
                requestLayout();
            });
            widthAnim.start();
        }

        private void width() {
            getLayoutParams().width = Math.round(restWidth + extra);
            requestLayout();
        }

        private void press(boolean down) {
            if (anim != null) anim.cancel();
            SegmentStrip.Spring s = new SegmentStrip.Spring(down ? 0.8f : 0.6f, 800f);
            anim = ValueAnimator.ofFloat(press, down ? 1f : 0f);
            anim.setDuration(s.durationMs());
            anim.setInterpolator(s);
            anim.addUpdateListener(x -> {
                press = (float) x.getAnimatedValue();
                round();
                if (grows) {
                    extra = dp(10) * press;
                    width();
                }
                if (neighbour != null) {
                    neighbour.extra = -dp(6) * press;
                    neighbour.width();
                }
            });
            anim.start();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (isClickable()) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) press(true);
                else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) press(false);
            }
            return super.onTouchEvent(e);
        }
    }

    /** A text field: its name above what it holds, which is scrolled to keep the cursor in sight. */
    private final class Field extends View {
        private final int index;
        private final String name;
        private final android.text.TextPaint small = new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final android.text.TextPaint big = new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private String text = "", hint = "", note = "";
        private int from, to, fillOn, fillOff, ink, line;
        private boolean on, all;
        private float focus, scroll;  // 0 .. 1 typed in
        private ValueAnimator anim;

        Field(Context ctx, int index, String name) {
            super(ctx);
            this.index = index;
            this.name = name;
            small.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 11,
                getResources().getDisplayMetrics()));
            big.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 15,
                getResources().getDisplayMetrics()));
            big.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            setClickable(true);
        }

        void color(int fillOn, int fillOff, int ink, int line) {
            this.fillOn = fillOn;
            this.fillOff = fillOff;
            this.ink = ink;
            this.line = line;
            invalidate();
        }

        void note(String n) {
            if (n.equals(note)) return;
            note = n;
            invalidate();
        }

        void hint(String h) {
            hint = h;
            invalidate();
        }

        void set(boolean focused, String t, int from, int to) {
            if (!t.equals(text)) hint = "";
            if (focused && blinking && !(on && t.equals(text) && to == this.to)) steady();
            if (focused != on) {
                on = focused;
                if (anim != null) anim.cancel();
                SegmentStrip.Spring s = new SegmentStrip.Spring(0.8f, 380f);
                anim = ValueAnimator.ofFloat(focus, on ? 1f : 0f);
                anim.setDuration(s.durationMs());
                anim.setInterpolator(s);
                anim.addUpdateListener(x -> {
                    focus = (float) x.getAnimatedValue();
                    share();
                    invalidate();
                });
                anim.start();
            }
            text = t;
            this.from = from;
            this.to = to;
            share();
            setContentDescription(name + " " + (t.isEmpty() ? "空" : t) + (on ? "、入力中" : "") + (all ? "、すべて選択中" : "")
                + (note.isEmpty() ? "" : "、" + note));
            invalidate();
        }

        /** Its share of the row: what its text needs, and some more while typed in. */
        private void share() {
            if (stacked) {
                ((LayoutParams) getLayoutParams()).weight = 0;
                return;
            }
            float w = Math.max(dp(40), Math.min(dp(110), big.measureText(text))) + 2 * pad() + dp(2)
                + dp(16) * focus;
            LayoutParams p = (LayoutParams) getLayoutParams();
            if (Math.abs(p.weight - w) < 0.5f) return;
            p.weight = w;
            requestLayout();
        }

        private float pad() {
            return dp(12);
        }

        /** Scrolled so that the cursor (or, not typed in, the start) shows. */
        private void follow() {
            float room = getWidth() - 2 * pad(), wide = big.measureText(text) + dp(2);
            float x = on && !all ? big.measureText(text, 0, to) : 0;
            if (x - scroll > room - dp(2)) scroll = x - room + dp(2);
            if (x < scroll) scroll = x;
            scroll = Math.max(0, Math.min(scroll, Math.max(0, wide - room)));
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), k = Math.max(0f, Math.min(1f, focus));
            float r = h / 2f + (dp(14) - h / 2f) * k;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(SegmentStrip.mixColor(fillOff, fillOn, k));
            c.drawRoundRect(0, 0, w, h, r, r, paint);
            if (k > 0) {
                float s = dp(2) * k;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s);
                paint.setColor(line);
                c.drawRoundRect(s / 2, s / 2, w - s / 2, h - s / 2, r - s / 2, r - s / 2, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            follow();
            float sh = small.descent() - small.ascent(), bh = big.descent() - big.ascent();
            float top = (h - sh - bh) / 2f;
            c.save();
            c.clipRect(pad() - dp(1), 0, w - pad() + dp(1), h);
            small.setColor(ink);
            String title = hint.isEmpty() ? name : hint;
            c.drawText(title, pad(), top - small.ascent(), small);
            if (!note.isEmpty()) {
                // Behind the name, at the right; its end (the word and what follows) is kept.
                float free = w - 2 * pad() - small.measureText(title) - dp(12);
                String n = TextUtils.ellipsize(note, small, free, TextUtils.TruncateAt.MIDDLE).toString();
                if (free > dp(48)) c.drawText(n, w - pad() - small.measureText(n), top - small.ascent(), small);
            }
            float x = pad() - scroll, y = top + sh - big.ascent();
            big.setColor(ink);
            float room = w - 2 * pad();
            String t = text;
            if (!on && big.measureText(t) > room + dp(1)) {
                int n = big.breakText(t, true, Math.max(0, room - big.measureText("…")), null);
                t = t.substring(0, n) + "…";
            }
            if (all) {
                paint.setColor((line & 0x00FFFFFF) | 0x59000000);
                c.drawRoundRect(x - dp(1), top + sh, x + big.measureText(text) + dp(1), top + sh + bh,
                    dp(4), dp(4), paint);
            }
            c.drawText(t, x, y, big);
            paint.setColor(ink);
            if (to > from) {
                c.drawRect(x + big.measureText(text, 0, from), y + dp(2),
                    x + big.measureText(text, 0, to), y + dp(3.5f), paint);
            }
            if (on && caretOn && !all) {
                float at = x + big.measureText(text, 0, to);
                paint.setColor(line);
                c.drawRect(at, top + sh + dp(1), at + dp(2), top + sh + bh - dp(1), paint);
            }
            c.restore();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_UP && isPressed()) {
                float x = e.getX() - pad() + scroll;
                int best = 0;
                float near = Float.MAX_VALUE;
                for (int i = 0; i <= text.length(); i = i < text.length()
                        ? text.offsetByCodePoints(i, 1) : i + 1) {
                    float d = Math.abs(big.measureText(text, 0, i) - x);
                    if (d < near) {
                        near = d;
                        best = i;
                    }
                }
                setPressed(false);
                pick(best);
                return true;
            }
            return super.onTouchEvent(e);
        }

        @Override
        public boolean performClick() {  // a screen reader's: at the end
            super.performClick();
            pick(text.length());
            return true;
        }

        private void pick(int offset) {
            WordOffer.haptic(this);
            WordOffer.tapField(index, offset);
        }
    }

    /** "+" on a rounded square; registered, a check on a nine-sided cookie. */
    private final class Badge extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private float f;  // 0 plus .. 1 registered
        private boolean on;
        private boolean off;  // a cross: no button for the word any more
        private ValueAnimator anim;
        private int icon;

        Badge(Context ctx) {
            super(ctx);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void color(int fill, int onFill) {
            paint.setColor(fill);
            icon = onFill;
            invalidate();
        }

        void set(boolean done, boolean animate) {
            if (done == on && anim == null) return;
            if (done == on) return;
            on = done;
            if (anim != null) anim.cancel();
            if (!animate) {
                f = done ? 1f : 0f;
                invalidate();
                return;
            }
            SegmentStrip.Spring s = new SegmentStrip.Spring(0.5f, 500f);
            anim = ValueAnimator.ofFloat(f, done ? 1f : 0f);
            anim.setDuration(s.durationMs());
            anim.setInterpolator(s);
            anim.addUpdateListener(x -> {
                f = (float) x.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }

        @Override
        protected void onDraw(Canvas c) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f, half = Math.min(cx, cy);
            float k = Math.max(0f, Math.min(1f, f));
            path.reset();
            int n = 360;
            for (int i = 0; i < n; i++) {
                double a = 2 * Math.PI * i / n;
                double ca = Math.abs(Math.cos(a)), sa = Math.abs(Math.sin(a));
                // A rounded square (a superellipse) at rest, the cookie when registered.
                double square = 0.94 / Math.pow(Math.pow(ca, 5) + Math.pow(sa, 5), 1 / 5.0);
                double cookie = 0.93 + 0.07 * Math.cos(9 * a);
                double r = half * Math.min(1.12, square + (cookie - square) * k);
                float x = (float) (cx + r * Math.cos(a)), y = (float) (cy + r * Math.sin(a));
                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            path.close();
            c.save();
            c.rotate(80f * f, cx, cy);
            float scale = 1f - 0.12f * (float) Math.sin(Math.PI * k);
            c.scale(scale, scale, cx, cy);
            c.drawPath(path, paint);
            c.restore();
            LucideIcon i = new LucideIcon(f < 0.5f ? off ? LucideIcon.X : LucideIcon.PLUS : LucideIcon.CHECK, icon);
            int s = Math.round(dp(18) * (0.4f + 0.6f * Math.min(1.2f, Math.abs(f * 2f - 1f))));
            i.setBounds(Math.round(cx - s / 2f), Math.round(cy - s / 2f),
                Math.round(cx + s / 2f), Math.round(cy + s / 2f));
            i.draw(c);
        }
    }
}
