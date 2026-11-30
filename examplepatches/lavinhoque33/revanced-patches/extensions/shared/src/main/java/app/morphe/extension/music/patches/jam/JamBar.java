/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3014
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-11-28.
 */

package app.morphe.extension.music.patches.jam;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.function.Consumer;

import app.morphe.extension.music.patches.player.MusicPlayerLightTheme;
import app.morphe.extension.music.patches.utils.MusicLightTheme;
import app.morphe.extension.shared.utils.ResourceUtils;

/** A real child of YTM's player bottom sheet, never an overlay. */
public final class JamBar extends LinearLayout {

    /** Must match the layout height the patch gives this bar. */
    private static final int HEIGHT_DP = 48;

    private final TextView title, subtitle, action;
    private final ProgressBar progress;
    private final ImageView people;
    private final Consumer<JSONObject> observer = this::render;
    private final Runnable restyle = this::applyColors;

    public JamBar(Context c, AttributeSet attrs) {
        super(c, attrs);
        if (!JamUI.enabled()) {
            setVisibility(GONE);
            title = null;
            subtitle = null;
            action = null;
            progress = null;
            people = null;
            return;
        }
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding(JamUI.dp(c, 16), 0, JamUI.dp(c, 8), 0);
        FrameLayout icon = new FrameLayout(c);
        addView(icon, new LayoutParams(JamUI.dp(c, 24), JamUI.dp(c, 24)));
        people = new ImageView(c);

        int id = ResourceUtils.getDrawableIdentifier("yt_outline_people_vd_theme_24");

        if (id != 0) people.setImageResource(id);
        icon.addView(people, new FrameLayout.LayoutParams(-1, -1));
        progress = new ProgressBar(c);
        icon.addView(progress, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout labels = new LinearLayout(c);
        labels.setOrientation(VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        labels.setPadding(JamUI.dp(c, 12), 0, JamUI.dp(c, 8), 0);
        addView(labels, new LayoutParams(0, -1, 1));
        title = new TextView(c);
        title.setTextSize(14);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setSingleLine();
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        labels.addView(title);
        subtitle = new TextView(c);
        subtitle.setTextSize(11);
        subtitle.setSingleLine();
        subtitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        labels.addView(subtitle);
        action = new TextView(c);
        action.setTextSize(13);
        action.setGravity(Gravity.CENTER);
        action.setPadding(JamUI.dp(c, 12), 0, JamUI.dp(c, 12), 0);
        addView(action, new LayoutParams(-2, -1));
        android.util.TypedValue selectable = new android.util.TypedValue();
        c.getTheme().resolveAttribute(
                android.R.attr.selectableItemBackground,
                selectable,
                true
        );
        setBackgroundResource(selectable.resourceId);
        setOnClickListener(v -> JamUI.open(c));
        setFocusable(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        labels.setImportantForAccessibility(
                IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        );
        action.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        applyColors();
        render(JamUI.latest);
    }

    /** Light draws this row on the pale page; the raised sheet and every other theme keep the stock light text. */
    private void applyColors() {
        final boolean pale = MusicLightTheme.isEnabled() && MusicPlayerLightTheme.isPaleBackdrop();
        final int primary = pale ? MusicLightTheme.FOREGROUND : 0xffeeeeee;
        title.setTextColor(primary);
        action.setTextColor(primary);
        subtitle.setTextColor(pale ? MusicLightTheme.MUTED : 0xffbbbbbb);
        people.setColorFilter(pale ? MusicLightTheme.MUTED : 0xffeeeeee);
        progress.setIndeterminateTintList(ColorStateList.valueOf(primary));
    }

    private void render(JSONObject view) {
        String role = JamPanel.role(view);
        title.setText(JamPanel.title(view));
        subtitle.setText(JamPanel.status(view));
        action.setText(
                "Host".equals(role)
                        ? str("morphe_music_jam_manage")
                        : "Participant".equals(role)
                        ? str("morphe_music_jam_details")
                        : "Joining".equals(role)
                        ? str("morphe_music_jam_cancel")
                        : str("morphe_music_jam_open")
        );
        boolean busy = JamPanel.waiting(view);
        progress.setVisibility(busy ? VISIBLE : GONE);
        people.setVisibility(busy ? GONE : VISIBLE);
        setContentDescription(
                title.getText() +
                        ". " +
                        subtitle.getText() +
                        ". " +
                        action.getText()
        );
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (JamUI.enabled()) {
            JamUI.observe(getContext(), observer);
            MusicPlayerLightTheme.observeBackdrop(restyle);
            applyColors();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (JamUI.enabled()) {
            JamUI.unobserve(observer);
            MusicPlayerLightTheme.unobserveBackdrop(restyle);
        }
        super.onDetachedFromWindow();
    }

    /**
     * Injection point. Makes room for this bar in the collapsed player bottom sheet.
     */
    public static int getBottomSheetPeekHeight(View watchWhileLayout, int original) {
        if (!JamUI.enabled()) return original;
        return original + JamUI.dp(watchWhileLayout.getContext(), HEIGHT_DP);
    }
}
