package io.github.sabopura.violatv.appearance;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.accessibility.AccessibilityEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.playback.Tools;

/** Compact first section of Twitch's player sheet. Twitch still owns every quality row and the Apply button. */
public final class PlayerPanel extends LinearLayout {
    private final float unit;
    private final StageColors colors;
    private final ViewGroup options;
    private final TextView value;
    private final TextView arrow;
    private final FrameLayout choices;
    private final ScrollView qualityList;
    private final LinearLayout opener;
    private int previousAccess;
    private final Runnable closeList = () -> expand(false);
    private final LinearLayout main;
    private final LinearLayout chat;
    private final Switch flying;
    private final RateDial dial;
    private View selected;
    private boolean centerSelection;
    // Observe performClick after Twitch's own listener, including the already selected row and key presses.
    private final AccessibilityDelegate qualityClicks = new AccessibilityDelegate() {
        @Override public void sendAccessibilityEvent(View row, int event) {
            super.sendAccessibilityEvent(row, event);
            if (event == AccessibilityEvent.TYPE_VIEW_CLICKED) {
                expand(false);
                refresh();
            }
        }
    };

    /** Never guess the row type or the choices. An unfamiliar screen keeps its native controls. */
    public static boolean install(View anchor) {
        if (!Nocturne.laid()) return false;
        try {
            View sheet = anchor;
            int id = StageColors.id(anchor.getContext(), "id", "stream_settings_container");
            while (sheet.getId() != id && sheet.getParent() instanceof View) sheet = (View) sheet.getParent();
            if (id == 0 || sheet.getId() != id) return false;
            View heading = PlayerStyle.find(sheet, "quality_options_header");
            View options = PlayerStyle.find(sheet, "quality_options");
            if (!(heading instanceof TextView) || !(options instanceof LinearLayout)
                    || !(heading.getParent() instanceof LinearLayout) || heading.getParent() != options.getParent()) return false;
            LinearLayout list = (LinearLayout) heading.getParent();
            View shortcuts = PlayerStyle.find(list, "chat_switching_shortcut_section");
            PlayerPanel panel = new PlayerPanel((ViewGroup) options, Tools.player(), Tools.presenter(),
                    Tools.available(Tools.SPEED), Tools.available(Tools.DANMAKU));
            View host = PlayerStyle.find(sheet, "settings_content_frame");
            if (!(host instanceof FrameLayout) || !(list.getParent() instanceof View)
                    || list.getParent().getParent() != host) return false;
            panel.place((FrameLayout) host, list, (TextView) heading, shortcuts);
            return panel.dial != null;
        } catch (Throwable error) {
            Guard.failed(Features.INTERFACE_NOCTURNE, error);
            return false;
        }
    }

    PlayerPanel(ViewGroup options, View player, Object presenter, boolean speed, boolean danmaku) {
        super(options.getContext());
        Context context = getContext();
        this.options = options;
        setOrientation(VERTICAL);
        colors = new StageColors(context);
        unit = getResources().getDisplayMetrics().density;
        setPadding(dp(12), dp(4), dp(12), dp(8));
        main = column();
        chat = column();
        chat.setPadding(dp(4), dp(8), dp(4), 0);
        addView(main);
        addView(chat);
        opener = new LinearLayout(context);
        opener.setPadding(dp(14), dp(6), dp(12), dp(6));
        opener.setGravity(Gravity.CENTER_VERTICAL);
        opener.setMinimumHeight(dp(54));
        opener.setBackground(PlayerStyle.face(colors.face, StageColors.mix(colors.face, colors.text, .16f), dp(18), unit));
        TextView label = label(colors.text("Quality", "画質"), Tools.QUALITY);
        opener.addView(label, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        value = label("", null);
        value.setGravity(Gravity.END);
        value.setTextColor(colors.accent);
        opener.addView(value, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1.45f));
        arrow = label("⌄", null);
        arrow.setPadding(dp(8), 0, dp(4), dp(4));
        opener.addView(arrow);
        main.addView(opener);
        choices = new FrameLayout(context);
        choices.setVisibility(GONE);
        choices.setOnClickListener(v -> expand(false));
        choices.setContentDescription(colors.text("Close quality list", "画質一覧を閉じる"));
        qualityList = new ScrollView(context) {
            @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                super.onLayout(changed, left, top, right, bottom);
                if (centerSelection) {
                    centerSelection = false;
                    scrollTo(0, selected == null ? 0 : selected.getTop() - (getHeight() - selected.getHeight()) / 2);
                }
            }
        };
        qualityList.setBackground(PlayerStyle.face(colors.face, StageColors.mix(colors.face, colors.text, .15f), dp(18), unit));
        qualityList.setPadding(dp(5), dp(5), dp(5), dp(5));
        qualityList.setClipToOutline(true);
        qualityList.setVerticalScrollBarEnabled(true);
        choices.addView(qualityList);
        opener.setOnClickListener(v -> expand(choices.getVisibility() != VISIBLE));
        opener.setFocusable(true);
        if (speed) {
            String title = colors.text("Playback speed", "再生速度");
            dial = new RateDial(context, player, presenter);
            dial.setContentDescription(title);
            LinearLayout caption = new LinearLayout(context);
            caption.setGravity(Gravity.CENTER_VERTICAL);
            caption.setPadding(dp(12), 0, 0, 0);
            caption.addView(label(title, Tools.SPEED), new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
            TextView reset = label(colors.text("Reset to 1×", "等速に戻す"), null);
            reset.setTextSize(13);
            reset.setTextColor(colors.text2);
            reset.setPadding(dp(8), 0, dp(12), 0);
            reset.setMinimumHeight(dp(48));
            reset.setFocusable(true);
            reset.setOnClickListener(v -> dial.choose(RateDial.NORMAL));
            caption.addView(reset);
            main.addView(caption);
            LinearLayout controls = new LinearLayout(context);
            controls.setGravity(Gravity.CENTER_VERTICAL);
            controls.addView(step(-1), dp(48), dp(48));
            controls.addView(dial, new LayoutParams(0, dp(64), 1));
            controls.addView(step(1), dp(48), dp(48));
            main.addView(controls);
        } else dial = null;
        if (danmaku) {
            flying = new Switch(context);
            flying.setText(colors.text("Danmaku", "弾幕"));
            flying.setTextColor(colors.text);
            StageIcon icon = new StageIcon(Tools.DANMAKU, colors.text2);
            icon.set(Tools.DANMAKU, true);
            icon.setBounds(0, 0, dp(20), dp(20));
            flying.setCompoundDrawablesRelative(icon, null, null, null);
            flying.setCompoundDrawablePadding(dp(8));
            flying.setTypeface(colors.semibold);
            flying.setTextSize(15);
            flying.setMinimumHeight(dp(52));
            flying.setPadding(dp(12), 0, dp(12), 0);
            bindDanmaku(flying, player, presenter);
            chat.addView(flying);
        } else flying = null;
    }

    /** A thumb drag changes the checked state without performing a click. */
    static void bindDanmaku(Switch flying, View player, Object presenter) {
        flying.setChecked(Tools.active(Tools.DANMAKU));
        flying.setOnCheckedChangeListener((button, checked) -> {
            if (checked != Tools.active(Tools.DANMAKU) && Tools.samePlayer(player, presenter)) {
                Tools.tap(Tools.DANMAKU, button);
            }
            button.setChecked(Tools.active(Tools.DANMAKU));
        });
    }

    private TextView step(int direction) {
        TextView button = label(direction < 0 ? "−" : "+", null);
        button.setGravity(Gravity.CENTER);
        button.setTextSize(20);
        button.setContentDescription(direction < 0 ? colors.text("Slower", "遅くする") : colors.text("Faster", "速くする"));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(colors.accent), new InsetDrawable(
                PlayerStyle.face(colors.face, StageColors.mix(colors.face, colors.text, .16f), dp(20), unit), dp(5)), null));
        button.setFocusable(true);
        button.setOnClickListener(v -> dial.choose(dial.getProgress() + direction));
        return button;
    }

    private int dp(int size) {
        return Math.round(size * unit);
    }

    private LinearLayout column() {
        LinearLayout column = new LinearLayout(getContext());
        column.setOrientation(VERTICAL);
        column.setPadding(dp(4), 0, dp(4), 0);
        return column;
    }

    private TextView label(String text, String icon) {
        TextView label = new TextView(getContext());
        label.setText(text);
        label.setTextSize(15);
        label.setTextColor(colors.text);
        label.setTypeface(colors.semibold);
        label.setGravity(Gravity.CENTER_VERTICAL);
        if (icon != null) {
            StageIcon glyph = new StageIcon(icon, colors.text2);
            glyph.setBounds(0, 0, dp(20), dp(20));
            label.setCompoundDrawablePadding(dp(8));
            label.setCompoundDrawablesRelative(glyph, null, null, null);
        }
        return label;
    }

    // Only the checkbox inside each native shortcut row accepts taps. Keep its drawable and listener intact.
    void sizeShortcutTargets(View view) {
        if (view.isClickable()) {
            view.setMinimumWidth(Math.max(view.getMinimumWidth(), dp(48)));
            view.setMinimumHeight(Math.max(view.getMinimumHeight(), dp(48)));
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) sizeShortcutTargets(group.getChildAt(i));
        }
    }

    void place(FrameLayout host, LinearLayout list, TextView heading, View shortcuts) {
        // The native list casts each direct child of quality_options to LabeledCheckBox.
        // Use the existing viewport above Apply. Adding rows to the scrolling column would resize the sheet.
        int index = list.indexOfChild(heading);
        View title = PlayerStyle.find(list, "profile_header");
        if (title instanceof TextView && title.getParent() == list) {
            index = list.indexOfChild(title) + 1;
            ((TextView) title).setText(colors.text("Player settings", "プレイヤー設定"));
        }
        list.addView(this, index, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        list.removeView(options);
        qualityList.addView(options, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        host.addView(choices);
        options.addOnLayoutChangeListener((v, l, t, r, b, oldL, oldT, oldR, oldB) -> refresh());
        heading.setVisibility(GONE);
        // Fold the remaining native sections together. Their own visibility and callbacks stay with Twitch.
        int after = list.indexOfChild(this) + 1;
        LinearLayout details = new LinearLayout(getContext());
        details.setOrientation(VERTICAL);
        if (shortcuts != null && shortcuts.getParent() == list) {
            sizeShortcutTargets(shortcuts);
            list.removeView(shortcuts);
            shortcuts.setBackground(PlayerStyle.face(colors.face, StageColors.mix(colors.face, colors.text, .11f), dp(18), unit));
            chat.addView(shortcuts, 0);
        }
        if (title != null && title.getParent() == list && after < list.getChildCount()) {
            while (list.getChildCount() > after) {
                View child = list.getChildAt(after);
                list.removeViewAt(after);
                details.addView(child);
            }
            TextView more = label(colors.text("More settings", "詳細設定"), StageIcon.MORE);
            more.setMinimumHeight(dp(52));
            more.setPadding(dp(18), 0, dp(18), 0);
            more.setFocusable(true);
            details.setVisibility(GONE);
            more.setOnClickListener(v -> {
                boolean open = details.getVisibility() == GONE;
                details.setVisibility(open ? VISIBLE : GONE);
                more.setText(open ? colors.text("Fewer settings", "詳細設定を閉じる") : colors.text("More settings", "詳細設定"));
            });
            list.addView(more);
            list.addView(details);
        }
        if (io.github.sabopura.violatv.core.Settings.enabled(Features.PLAYBACK_GESTURES)) {
            list.addView(new LauncherEditor(getContext()), after);
        }
        update();
    }

    private void expand(boolean open) {
        removeCallbacks(closeList);
        if (open == (choices.getVisibility() == VISIBLE)) return;
        View viewport = (View) getParent().getParent();
        if (open) {
            previousAccess = viewport.getImportantForAccessibility();
            FrameLayout host = (FrameLayout) choices.getParent();
            Rect anchor = new Rect();
            opener.getDrawingRect(anchor);
            host.offsetDescendantRectToMyCoords(opener, anchor);
            int top = Math.max(0, anchor.bottom);
            FrameLayout.LayoutParams bounds = new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            bounds.setMargins(anchor.left, top + dp(5), host.getWidth() - anchor.right, dp(8));
            centerSelection = true;
            qualityList.setLayoutParams(bounds);
            // Keep the adjacent chat column whole on a wide screen, and cover full-width controls below it.
            Rect column = new Rect();
            main.getDrawingRect(column);
            host.offsetDescendantRectToMyCoords(main, column);
            int surface = viewport.getBackground() instanceof ColorDrawable
                    ? ((ColorDrawable) viewport.getBackground()).getColor() : colors.base;
            LayerDrawable mask = new LayerDrawable(new ColorDrawable[]{
                    new ColorDrawable(surface), new ColorDrawable(surface)});
            mask.setLayerInset(0, column.left, top, host.getWidth() - column.right, 0);
            int below = getOrientation() == HORIZONTAL ? column.top + Math.max(main.getHeight(), chat.getHeight()) : top;
            mask.setLayerInsetTop(1, below);
            choices.setBackground(mask);
        }
        viewport.setImportantForAccessibility(open ? IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS : previousAccess);
        choices.setVisibility(open ? VISIBLE : GONE);
        value.setVisibility(open ? INVISIBLE : VISIBLE);
        arrow.animate().rotation(open ? 180 : 0).setDuration(180).start();
        if (open) {
            qualityList.setAlpha(0);
            qualityList.setTranslationY(-dp(5));
            qualityList.animate().translationY(0).alpha(1).setDuration(180).start();
        }
    }

    /** Keep the native checkbox, selected state, accessibility and Apply behaviour. */
    private static final class QualityFace extends StateListDrawable {
        final boolean picked;

        QualityFace(StageColors colors, float d, boolean picked) {
            this.picked = picked;
            addState(new int[]{android.R.attr.state_pressed}, PlayerStyle.face(
                    StageColors.mix(colors.face, colors.accent, .29f), colors.accent, 14 * d, d));
            addState(new int[]{android.R.attr.state_focused}, PlayerStyle.face(colors.face, colors.accent, 14 * d, d));
            // Twitch's LabeledCheckBox stores its own flag without calling View.setSelected().
            if (picked) addState(new int[0], PlayerStyle.face(
                    StageColors.mix(colors.face, colors.accent, .20f),
                    StageColors.mix(colors.face, colors.accent, .68f), 14 * d, d));
        }
    }

    void update() {
        View picked = null;
        for (int i = 0; i < options.getChildCount(); i++) {
            View row = options.getChildAt(i);
            boolean checked = row.isSelected() && row.getVisibility() == VISIBLE;
            if (!(row.getBackground() instanceof QualityFace) || ((QualityFace) row.getBackground()).picked != checked) {
                int left = row.getPaddingLeft(), top = row.getPaddingTop();
                int right = row.getPaddingRight(), bottom = row.getPaddingBottom();
                row.setAccessibilityDelegate(qualityClicks);
                row.setBackground(new QualityFace(colors, unit, checked));
                row.setPadding(left, top, right, bottom);
                row.setMinimumHeight(Math.max(row.getMinimumHeight(), dp(48)));
            }
            if (checked) picked = row;
        }
        View label = picked == null ? null : PlayerStyle.find(picked, "checkbox_label");
        CharSequence now = label instanceof TextView ? ((TextView) label).getText() : Tools.state(Tools.QUALITY);
        if (!android.text.TextUtils.equals(value.getText(), now)) value.setText(now);
        selected = picked;
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (dial != null) dial.sync();
        if (flying != null) flying.setChecked(Tools.active(Tools.DANMAKU));
    }

    @Override protected void onMeasure(int w, int h) {
        boolean wide = MeasureSpec.getSize(w) >= dp(640) && chat.getChildCount() > 0
                && getResources().getConfiguration().fontScale <= 1.3f;
        if (getOrientation() != (wide ? HORIZONTAL : VERTICAL)) {
            setOrientation(wide ? HORIZONTAL : VERTICAL);
            for (int i = 0; i < getChildCount(); i++) {
                LayoutParams params = (LayoutParams) getChildAt(i).getLayoutParams();
                params.width = wide ? 0 : LayoutParams.MATCH_PARENT;
                params.weight = wide ? 1 : 0;
            }
        }
        super.onMeasure(w, h);
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        if (changed && choices.getVisibility() == VISIBLE) post(closeList);
        refresh();
    }

    private void refresh() {
        if (opener.getVisibility() == GONE) return;
        try {
            update();
        } catch (Throwable error) {
            Guard.failed(Features.INTERFACE_NOCTURNE, error);
            // Leave the native choices accessible inline without blocking the rest of the sheet.
            expand(false);
            opener.setVisibility(GONE);
            qualityList.removeView(options);
            main.addView(options, 0);
        }
    }
}
