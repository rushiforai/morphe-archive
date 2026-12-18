package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.Predicate;

/**
 * Shared declarative Android View &amp; Dialog builders for the Rambler Enhancements UI.
 * Keeps typography, spacing, DayNight palette styling, ripple drawables, and tracked dialog
 * lifecycle consistent across {@link RamblerEnhancementsActivity} and all dialog/section helpers.
 */
final class RamblerUiFactory {

    static final class SearchBarViews {
        final LinearLayout container;
        final EditText input;
        final TextView actionBtn;

        SearchBarViews(LinearLayout container, EditText input, TextView actionBtn) {
            this.container = container;
            this.input = input;
            this.actionBtn = actionBtn;
        }
    }

    private RamblerUiFactory() {}

    static int dp(Context ctx, int value) { return RamblerWaveformDialogs.dp(ctx, value); }
    static RamblerWaveformDialogs.Palette palette(Context ctx) { return RamblerWaveformDialogs.palette(ctx); }
    static boolean isUsable(Activity activity) { return activity != null && !activity.isFinishing() && !activity.isDestroyed(); }

    // -------------------------------------------------------------------------
    // LayoutParams, Containers & Drawables
    // -------------------------------------------------------------------------

    static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    static LinearLayout.LayoutParams matchWrap(Context ctx, int topDp, int bottomDp) {
        LinearLayout.LayoutParams lp = matchWrap();
        lp.topMargin = dp(ctx, topDp);
        lp.bottomMargin = dp(ctx, bottomDp);
        return lp;
    }

    static LinearLayout.LayoutParams matchHeight(Context ctx, int heightDp) {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, heightDp));
    }

    static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    static LinearLayout.LayoutParams wrap(Context ctx, int startDp, int endDp) {
        LinearLayout.LayoutParams lp = wrap();
        lp.setMarginStart(dp(ctx, startDp));
        lp.setMarginEnd(dp(ctx, endDp));
        return lp;
    }

    static LinearLayout.LayoutParams weight1() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
    }

    static LinearLayout.LayoutParams weight1(Context ctx, int startDp, int endDp) {
        LinearLayout.LayoutParams lp = weight1();
        lp.setMarginStart(dp(ctx, startDp));
        lp.setMarginEnd(dp(ctx, endDp));
        return lp;
    }

    static LinearLayout col(Context ctx) {
        LinearLayout ll = new LinearLayout(ctx);
        ll.setOrientation(LinearLayout.VERTICAL);
        return ll;
    }

    static LinearLayout col(Context ctx, int sDp, int tDp, int eDp, int bDp) {
        LinearLayout ll = col(ctx);
        ll.setPaddingRelative(dp(ctx, sDp), dp(ctx, tDp), dp(ctx, eDp), dp(ctx, bDp));
        return ll;
    }

    static LinearLayout row(Context ctx) {
        LinearLayout ll = new LinearLayout(ctx);
        ll.setOrientation(LinearLayout.HORIZONTAL);
        return ll;
    }

    static LinearLayout rowCenter(Context ctx) {
        LinearLayout ll = row(ctx);
        ll.setGravity(Gravity.CENTER_VERTICAL);
        return ll;
    }

    static LinearLayout rowCenter(Context ctx, int sDp, int tDp, int eDp, int bDp) {
        LinearLayout ll = rowCenter(ctx);
        ll.setPaddingRelative(dp(ctx, sDp), dp(ctx, tDp), dp(ctx, eDp), dp(ctx, bDp));
        return ll;
    }

    static LinearLayout card(Context ctx, int hPadDp, int vPadDp, boolean selected) {
        LinearLayout c = col(ctx, hPadDp, vPadDp, hPadDp, vPadDp);
        c.setBackground(RamblerWaveformDialogs.tileBackground(ctx, selected));
        return c;
    }

    static ScrollView wrapScroll(Context ctx, View child) {
        ScrollView sv = new ScrollView(ctx);
        sv.addView(child, matchWrap());
        return sv;
    }

    static void enableNestedVerticalScroll(ScrollView scroll, boolean onlyWhenScrollable) {
        scroll.setOnTouchListener((v, event) -> {
            ViewParent parent = v.getParent();
            if (parent != null && event != null) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                    if (!onlyWhenScrollable || scroll.canScrollVertically(1) || scroll.canScrollVertically(-1)) {
                        parent.requestDisallowInterceptTouchEvent(true);
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    parent.requestDisallowInterceptTouchEvent(false);
                }
            }
            return false;
        });
    }

    static GradientDrawable roundedBg(Context ctx, int fillColor, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setCornerRadius(dp(ctx, radiusDp));
        return d;
    }

    static GradientDrawable roundedBg(Context ctx, int fillColor, int radiusDp, int strokeDp, int strokeColor) {
        GradientDrawable d = roundedBg(ctx, fillColor, radiusDp);
        d.setStroke(Math.max(1, dp(ctx, strokeDp)), strokeColor);
        return d;
    }

    static RippleDrawable rippleBg(
            Context ctx, int fillColor, int radiusDp, int strokeDp, int strokeColor, int pressedColor) {
        GradientDrawable bg = strokeDp > 0
                ? roundedBg(ctx, fillColor, radiusDp, strokeDp, strokeColor)
                : roundedBg(ctx, fillColor, radiusDp);
        return new RippleDrawable(ColorStateList.valueOf(pressedColor), bg, roundedBg(ctx, Color.WHITE, radiusDp));
    }

    static void styleSelectableChip(
            Context ctx, TextView view, RamblerWaveformDialogs.Palette pal,
            boolean selected, int radiusDp, int unselectedFill) {
        view.setBackground(rippleBg(ctx, selected ? pal.selected : unselectedFill,
                radiusDp, 1, selected ? pal.accent : pal.stroke, pal.pressed));
        view.setTextColor(selected ? pal.accent : pal.primary);
        view.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
    }

    static Drawable subTileBackground(Context ctx, RamblerWaveformDialogs.Palette pal) {
        return roundedBg(ctx, pal.surfaceAlt, 12);
    }

    // -------------------------------------------------------------------------
    // Text, Buttons & Inputs
    // -------------------------------------------------------------------------

    static TextView text(Context ctx, String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        if (text != null) tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    static TextView fieldLabel(Context ctx, String text, RamblerWaveformDialogs.Palette pal) {
        return text(ctx, text, 12f, pal.accent, true);
    }

    static TextView emptyMessage(Context ctx, String text, RamblerWaveformDialogs.Palette pal) {
        TextView tv = text(ctx, text, 13f, pal.secondary, false);
        tv.setPadding(dp(ctx, 4), dp(ctx, 14), dp(ctx, 4), dp(ctx, 14));
        return tv;
    }

    static TextView linkAction(
            Context ctx, String label, float sp, int color,
            int sPadDp, int tPadDp, int ePadDp, int bPadDp, Runnable onClick) {
        TextView btn = text(ctx, label, sp, color, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPaddingRelative(dp(ctx, sPadDp), dp(ctx, tPadDp), dp(ctx, ePadDp), dp(ctx, bPadDp));
        int minTouch = dp(ctx, 48);
        btn.setMinWidth(minTouch);
        btn.setMinimumWidth(minTouch);
        btn.setMinHeight(minTouch);
        btn.setMinimumHeight(minTouch);
        btn.setClickable(true);
        btn.setFocusable(true);
        if (onClick != null) btn.setOnClickListener(v -> onClick.run());
        return btn;
    }

    static TextView chipButton(
            Context ctx, String label, RamblerWaveformDialogs.Palette pal,
            boolean selected, int radiusDp, int unselectedFill, int hPadDp, int vPadDp) {
        TextView btn = new TextView(ctx);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        btn.setPaddingRelative(dp(ctx, hPadDp), dp(ctx, vPadDp), dp(ctx, hPadDp), dp(ctx, vPadDp));
        int minTouch = dp(ctx, 48);
        btn.setMinHeight(minTouch);
        btn.setMinimumHeight(minTouch);
        btn.setMinWidth(minTouch);
        btn.setMinimumWidth(minTouch);
        btn.setClickable(true);
        btn.setFocusable(true);
        styleSelectableChip(ctx, btn, pal, selected, radiusDp, unselectedFill);
        return btn;
    }

    static TextView badgePill(
            Context ctx, String label, float sp, int textColor, int bgColor, int hPadDp, int vPadDp) {
        TextView tv = text(ctx, label, sp, textColor, true);
        tv.setPadding(dp(ctx, hPadDp), dp(ctx, vPadDp), dp(ctx, hPadDp), dp(ctx, vPadDp));
        tv.setBackground(roundedBg(ctx, bgColor, 999));
        return tv;
    }

    static EditText singleLineInput(
            Context ctx, String hint, String initial, int inputType, RamblerWaveformDialogs.Palette pal) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setSingleLine(true);
        if (inputType != 0) et.setInputType(inputType);
        if (pal != null) { et.setTextColor(pal.primary); et.setHintTextColor(pal.secondary); }
        if (initial != null) { et.setText(initial); et.setSelection(et.getText().length()); }
        return et;
    }

    static EditText multiLineInput(
            Context ctx, String hint, String initial, int inputType, int minLines, int maxLines) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setInputType(inputType);
        et.setMinLines(minLines);
        et.setMaxLines(maxLines);
        if (initial != null) { et.setText(initial); et.setSelection(et.getText().length()); }
        return et;
    }

    static CheckBox checkBox(Context ctx, String label, float sp, int color, boolean checked) {
        CheckBox cb = new CheckBox(ctx);
        cb.setText(label);
        if (sp > 0f) cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        cb.setTextColor(color);
        cb.setChecked(checked);
        return cb;
    }

    static SearchBarViews searchBar(
            Context ctx, String hint, String initialQuery, String actionLabel,
            RamblerWaveformDialogs.Palette pal, Runnable onAction) {
        LinearLayout bar = rowCenter(ctx, 14, 2, 14, 2);
        bar.setBackground(RamblerWaveformDialogs.tileBackground(ctx, false));
        EditText input = singleLineInput(ctx, hint, initialQuery == null ? "" : initialQuery,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, pal);
        input.setBackground(null);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        int minTouch = dp(ctx, 48);
        input.setMinHeight(minTouch);
        input.setMinimumHeight(minTouch);
        input.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        bar.addView(input, weight1());
        TextView actionBtn = linkAction(ctx, actionLabel, 12f, pal.accent, 10, 6, 2, 6, onAction);
        bar.addView(actionBtn);
        return new SearchBarViews(bar, input, actionBtn);
    }

    static void onTextChanged(EditText edit, Consumer<String> listener) {
        edit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { listener.accept(s == null ? "" : s.toString()); }
        });
    }

    static String rawTextOf(EditText input) { return input.getText() == null ? "" : input.getText().toString(); }
    static String trimmedTextOf(EditText input) { return rawTextOf(input).trim(); }

    // -------------------------------------------------------------------------
    // Settings Screen Rows
    // -------------------------------------------------------------------------

    static TextView addSectionHeader(
            Context ctx, LinearLayout container, String title, RamblerWaveformDialogs.Palette pal) {
        TextView header = text(ctx, title, 13f, pal.accent, true);
        container.addView(header, matchWrap(ctx, container.getChildCount() == 0 ? 2 : 16, 8));
        return header;
    }

    static LinearLayout addSettingsRow(
            Context ctx, LinearLayout container, String title, String summary,
            String badgeValue, boolean clickable, Runnable onClick) {
        RamblerWaveformDialogs.Palette pal = palette(ctx);
        LinearLayout card = card(ctx, 16, 13, false);
        boolean activeStyle = clickable || onClick == null;
        card.setEnabled(activeStyle);
        card.setClickable(clickable && onClick != null);
        card.setFocusable(clickable && onClick != null);
        card.setAlpha(activeStyle ? 1.0f : 0.55f);
        if (clickable && onClick != null) card.setOnClickListener(v -> onClick.run());

        LinearLayout topLine = rowCenter(ctx);
        topLine.addView(text(ctx, title, 15f, pal.primary, true), weight1());
        if (badgeValue != null && !badgeValue.isEmpty()) {
            topLine.addView(text(ctx, badgeValue, 13f, activeStyle ? pal.accent : pal.secondary, true), wrap(ctx, 10, 0));
        }
        card.addView(topLine);
        card.addView(text(ctx, summary, 13f, pal.secondary, false), matchWrap(ctx, 4, 0));
        container.addView(card, matchWrap(ctx, 0, 9));
        return card;
    }

    /** Renders a visibly grayed-out, non-clickable settings row (e.g. "Coming soon" features). */
    static LinearLayout addDisabledRow(
            Context ctx, LinearLayout container, String title, String summary, String badgeValue) {
        return addDisabledRowWithSecretTap(ctx, container, title, summary, badgeValue, null);
    }

    /**
     * Renders a disabled settings row that preserves standard non-clickable accessibility/visual state
     * while letting Developer Options users trigger a hidden tap sequence cleanly.
     */
    static LinearLayout addDisabledRowWithSecretTap(
            Context ctx, LinearLayout container, String title, String summary, String badgeValue,
            Runnable onSecretTap) {
        RamblerWaveformDialogs.Palette pal = palette(ctx);
        LinearLayout card = onSecretTap != null
                ? new SecretTapDisabledCard(ctx, onSecretTap)
                : col(ctx, 16, 13, 16, 13);
        if (onSecretTap != null) {
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPaddingRelative(dp(ctx, 16), dp(ctx, 13), dp(ctx, 16), dp(ctx, 13));
        }
        card.setBackground(RamblerWaveformDialogs.tileBackground(ctx, false));
        card.setEnabled(false);
        card.setClickable(false);
        card.setFocusable(false);
        card.setAlpha(0.50f);

        LinearLayout topLine = rowCenter(ctx);
        TextView titleView = text(ctx, title, 15f, pal.secondary, true);
        titleView.setEnabled(false);
        topLine.addView(titleView, weight1());
        if (badgeValue != null && !badgeValue.isEmpty()) {
            TextView pill = text(ctx, badgeValue, 11.5f, pal.secondary, true);
            pill.setEnabled(false);
            pill.setPadding(dp(ctx, 9), dp(ctx, 3), dp(ctx, 9), dp(ctx, 3));
            pill.setBackground(roundedBg(ctx, Color.TRANSPARENT, 99, 1, pal.stroke));
            topLine.addView(pill, wrap(ctx, 10, 0));
        }
        card.addView(topLine);
        if (summary != null && !summary.isEmpty()) {
            TextView summaryView = text(ctx, summary, 13f, pal.secondary, false);
            summaryView.setEnabled(false);
            card.addView(summaryView, matchWrap(ctx, 4, 0));
        }
        container.addView(card, matchWrap(ctx, 0, 9));
        return card;
    }

    private static final class SecretTapDisabledCard extends LinearLayout {
        private final Runnable onSecretTap;
        private final int touchSlop;
        private float downX;
        private float downY;
        private boolean tracking;

        SecretTapDisabledCard(Context ctx, Runnable onSecretTap) {
            super(ctx);
            this.onSecretTap = onSecretTap;
            this.touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (isEnabled() || onSecretTap == null || ev == null
                    || !RamblerEnhancementsSettings.isAndroidDeveloperOptionsEnabled(getContext())) {
                tracking = false;
                return super.dispatchTouchEvent(ev);
            }
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> {
                    downX = ev.getX();
                    downY = ev.getY();
                    tracking = true;
                    return true;
                }
                case MotionEvent.ACTION_MOVE -> {
                    if (tracking && (Math.abs(ev.getX() - downX) > touchSlop
                            || Math.abs(ev.getY() - downY) > touchSlop)) {
                        tracking = false;
                    }
                    return tracking;
                }
                case MotionEvent.ACTION_UP -> {
                    boolean tapCompleted = tracking
                            && Math.abs(ev.getX() - downX) <= touchSlop
                            && Math.abs(ev.getY() - downY) <= touchSlop;
                    tracking = false;
                    if (tapCompleted) {
                        onSecretTap.run();
                    }
                    return true;
                }
                case MotionEvent.ACTION_CANCEL -> {
                    tracking = false;
                    return false;
                }
                default -> {
                    return tracking || super.dispatchTouchEvent(ev);
                }
            }
        }
    }

    static LinearLayout addToggleRow(
            Context ctx, LinearLayout container, String title, String tagBadge,
            String summary, boolean initialChecked, Consumer<Boolean> onToggle) {
        RamblerWaveformDialogs.Palette pal = palette(ctx);
        LinearLayout card = card(ctx, 16, 13, false);
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout topLine = rowCenter(ctx);
        LinearLayout titleWrap = rowCenter(ctx);
        titleWrap.addView(text(ctx, title, 15f, pal.primary, true), wrap());
        if (tagBadge != null && !tagBadge.isEmpty()) {
            TextView pill = text(ctx, tagBadge, 10f, pal.accent, true);
            pill.setPadding(dp(ctx, 7), dp(ctx, 2), dp(ctx, 7), dp(ctx, 2));
            int r = Color.red(pal.accent), g = Color.green(pal.accent), b = Color.blue(pal.accent);
            pill.setBackground(roundedBg(ctx, Color.argb(38, r, g, b), 99, 1, Color.argb(110, r, g, b)));
            titleWrap.addView(pill, wrap(ctx, 8, 0));
        }
        topLine.addView(titleWrap, weight1());

        Switch toggle = new Switch(ctx);
        toggle.setChecked(initialChecked);
        toggle.setClickable(false);
        toggle.setFocusable(false);
        toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int minTouch = dp(ctx, 48);
        toggle.setMinimumWidth(minTouch);
        toggle.setMinimumHeight(minTouch);
        toggle.setOnCheckedChangeListener((ignored, checked) -> onToggle.accept(checked));
        topLine.addView(toggle);
        card.addView(topLine);
        card.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Switch.class.getName());
                info.setCheckable(true);
                info.setChecked(toggle.isChecked());
            }
        });
        card.setOnClickListener(v -> toggle.setChecked(!toggle.isChecked()));
        card.addView(text(ctx, summary, 13f, pal.secondary, false), matchWrap(ctx, 4, 0));
        container.addView(card, matchWrap(ctx, 0, 9));
        return card;
    }

    static void addSliderRow(
            Context ctx, LinearLayout container, String title, String summary, String contentDesc,
            int minVal, int maxVal, int initialVal, IntFunction<String> badgeFmt,
            IntConsumer onLiveChange, IntConsumer onCommit) {
        RamblerWaveformDialogs.Palette pal = palette(ctx);
        int clampedInit = Math.max(minVal, Math.min(maxVal, initialVal));
        LinearLayout card = card(ctx, 16, 13, false);

        LinearLayout header = rowCenter(ctx);
        header.addView(text(ctx, title, 15f, pal.primary, true), weight1());
        TextView valueBadge = text(ctx, badgeFmt.apply(clampedInit), 13f, pal.accent, true);
        header.addView(valueBadge, wrap());
        card.addView(header, matchWrap());
        card.addView(text(ctx, summary, 12.5f, pal.secondary, false), matchWrap(ctx, 3, 0));

        SeekBar seekBar = new SeekBar(ctx);
        seekBar.setMax(maxVal - minVal);
        seekBar.setProgress(clampedInit - minVal);
        seekBar.setContentDescription(contentDesc);
        boolean[] tracking = {false};
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int val = minVal + progress;
                valueBadge.setText(badgeFmt.apply(val));
                if (fromUser && !tracking[0] && onLiveChange != null) onLiveChange.accept(val);
            }

            @Override public void onStartTrackingTouch(SeekBar bar) { tracking[0] = true; }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                tracking[0] = false;
                if (onCommit != null) onCommit.accept(minVal + bar.getProgress());
            }
        });
        card.addView(seekBar, matchWrap(ctx, 8, 0));
        container.addView(card, matchWrap(ctx, 0, 10));
    }

    // -------------------------------------------------------------------------
    // Dialog Builders
    // -------------------------------------------------------------------------

    static AlertDialog showValidatedDialog(
            Context ctx, String title, View content, String positiveLabel,
            String neutralLabel, Runnable onNeutral, Predicate<AlertDialog> onPositiveValidate) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(ctx)) return null;
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx)
                .setTitle(title).setView(content)
                .setPositiveButton(positiveLabel, null)
                .setNegativeButton("Cancel", null);
        if (neutralLabel != null && onNeutral != null) {
            builder.setNeutralButton(neutralLabel, (ignored, which) -> onNeutral.run());
        }
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> {
            View saveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (saveBtn != null) {
                saveBtn.setOnClickListener(v -> { if (onPositiveValidate.test(dialog)) dialog.dismiss(); });
            }
        });
        return RamblerEnhancementsActivity.showTrackedDialog(ctx, dialog);
    }

    static void showNumberInputDialog(
            Context ctx, String title, String hint, int initialValue, boolean prefillIfInRange,
            int min, int max, String rangeError, String invalidError, IntConsumer onValid) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(ctx)) return;
        LinearLayout box = col(ctx, 20, 10, 20, 4);
        String prefill = (prefillIfInRange && initialValue >= min && initialValue <= max)
                ? Integer.toString(initialValue) : null;
        EditText input = singleLineInput(ctx, hint, prefill, InputType.TYPE_CLASS_NUMBER, null);
        box.addView(input, matchWrap());
        showValidatedDialog(ctx, title, box, "Save", null, null, dialog -> {
            try {
                int val = Integer.parseInt(trimmedTextOf(input));
                if (val < min || val > max) { Toast.makeText(ctx, rangeError, Toast.LENGTH_SHORT).show(); return false; }
                onValid.accept(val);
                return true;
            } catch (NumberFormatException err) {
                Toast.makeText(ctx, invalidError, Toast.LENGTH_SHORT).show();
                return false;
            }
        });
    }

    static void showTextInputDialog(
            Context ctx, String title, String hint, String initialValue,
            boolean singleLine, boolean secret, Consumer<String> onSave) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(ctx)) return;
        LinearLayout container = col(ctx, 20, 12, 20, 4);
        EditText input;
        if (singleLine) {
            int type = secret
                    ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS)
                    : (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            input = singleLineInput(ctx, hint, initialValue == null ? "" : initialValue, type, null);
            if (secret) input.setImeOptions(input.getImeOptions() | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        } else {
            input = multiLineInput(ctx, hint, initialValue == null ? "" : initialValue,
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 3, 8);
        }
        container.addView(input, matchWrap());
        RamblerEnhancementsActivity.showTrackedDialog(ctx, new AlertDialog.Builder(ctx)
                .setTitle(title).setView(container)
                .setPositiveButton("Save", (ignored, which) -> onSave.accept(rawTextOf(input)))
                .setNegativeButton("Cancel", null));
    }

    static void showSingleChoiceDialog(
            Context ctx, String title, String[] items, String[] values,
            String currentValue, Consumer<String> onSelect) {
        int checked = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(currentValue)) { checked = i; break; }
        }
        RamblerEnhancementsActivity.showTrackedDialog(ctx, new AlertDialog.Builder(ctx)
                .setTitle(title)
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    if (which >= 0 && which < values.length) onSelect.accept(values[which]);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null));
    }

    static void showStyledChoiceDialog(
            RamblerEnhancementsActivity activity, String title, String subtitle,
            String[] values, String[] titles, String[] descriptions, String currentValue,
            boolean dismissOnSelect, String positiveButtonLabel, Runnable onDismiss, Consumer<String> onSelect) {
        if (!isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = palette(activity);
        LinearLayout root = col(activity, 18, 6, 18, 4);
        if (subtitle != null && !subtitle.isEmpty()) {
            root.addView(text(activity, subtitle, 12.5f, pal.secondary, false), matchWrap(activity, 0, 12));
        }

        LinearLayout[] cards = new LinearLayout[values.length];
        TextView[] titleViews = new TextView[values.length];
        TextView[] checkViews = new TextView[values.length];
        AlertDialog[] dialogRef = {null};

        for (int i = 0; i < values.length; i++) {
            final int rowIndex = i;
            final String optionValue = values[i];
            boolean isSelected = optionValue.equals(currentValue);

            LinearLayout card = rowCenter(activity, 14, 11, 14, 11);
            card.setClickable(true);
            card.setFocusable(true);
            card.setSelected(isSelected);
            card.setBackground(RamblerWaveformDialogs.tileBackground(activity, isSelected));

            LinearLayout textCol = col(activity);
            TextView titleView = text(activity, titles[i], 14.5f, isSelected ? pal.accent : pal.primary, true);
            textCol.addView(titleView);
            TextView descView = text(activity, descriptions[i], 12f, pal.secondary, false);
            descView.setLineSpacing(0f, 1.15f);
            textCol.addView(descView, matchWrap(activity, 2, 0));

            TextView checkBadge = text(activity, "", 12f, pal.background, true);
            checkBadge.setGravity(Gravity.CENTER);
            styleChoiceCheckBadge(activity, checkBadge, pal, isSelected);

            card.addView(textCol, weight1(activity, 0, 12));
            card.addView(checkBadge, new LinearLayout.LayoutParams(dp(activity, 22), dp(activity, 22)));
            cards[i] = card;
            titleViews[i] = titleView;
            checkViews[i] = checkBadge;

            card.setOnClickListener(ignored -> {
                for (int j = 0; j < cards.length; j++) {
                    boolean active = j == rowIndex;
                    cards[j].setSelected(active);
                    cards[j].setBackground(RamblerWaveformDialogs.tileBackground(activity, active));
                    titleViews[j].setTextColor(active ? pal.accent : pal.primary);
                    styleChoiceCheckBadge(activity, checkViews[j], pal, active);
                }
                onSelect.accept(optionValue);
                if (dismissOnSelect && dialogRef[0] != null) dialogRef[0].dismiss();
            });
            root.addView(card, matchWrap(activity, 0, i == values.length - 1 ? 2 : 8));
        }

        ScrollView scroll = new ScrollView(activity);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.addView(root);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity).setTitle(title).setView(scroll);
        if (positiveButtonLabel != null) builder.setPositiveButton(positiveButtonLabel, null);
        else builder.setNegativeButton("Cancel", null);
        AlertDialog dialog = builder.create();
        dialogRef[0] = dialog;
        activity.trackDialog(dialog, onDismiss != null ? ignored -> onDismiss.run() : null);
        dialog.show();
    }

    private static void styleChoiceCheckBadge(
            Context ctx, TextView badge, RamblerWaveformDialogs.Palette pal, boolean selected) {
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        if (selected) {
            circle.setColor(pal.accent);
            badge.setText("\u2713");
            badge.setTextColor(pal.background);
        } else {
            circle.setColor(Color.TRANSPARENT);
            circle.setStroke(dp(ctx, 1), pal.stroke);
            badge.setText("");
        }
        badge.setBackground(circle);
    }
}
