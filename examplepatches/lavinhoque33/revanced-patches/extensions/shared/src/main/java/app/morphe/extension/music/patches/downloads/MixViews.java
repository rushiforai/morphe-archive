/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * The pieces the pages of the mixes share. They are our own full screen pages over the Downloads view, as the page
 * of No Playlist is: a header with a back arrow, then rows on translucent cards.
 */
final class MixViews {
    private static final int HEADER_HEIGHT_DP = 56;
    private static final int CARD_RADIUS_DP = 14;
    /** The foreground at 8%: a card that lets the page behind it through. */
    private static final int CARD_TINT = 0x14FFFFFF;
    private static final int MUTED_TINT = 0xB3FFFFFF;

    private MixViews() {}

    static int foreground() {
        return BaseThemeUtils.getAppForegroundColor();
    }

    static int muted() {
        return foreground() & MUTED_TINT;
    }

    /** A full screen page with the app's background; {@link #show} puts it on screen. */
    static LinearLayout page(Context context) {
        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setFitsSystemWindows(true);
        page.setBackgroundColor(BaseThemeUtils.getAppBackgroundColor());
        return page;
    }

    static Dialog dialog(Activity activity) {
        return new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
    }

    static void show(Dialog dialog, View page) {
        try {
            dialog.setContentView(page);
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) {
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        } catch (WindowManager.BadTokenException ex) {
            Logger.printException(() -> "Could not show a page of the mixes", ex);
        }
    }

    /** The back arrow, the title over an optional second line, and an optional action at the right end. */
    static LinearLayout header(Context context, String title, @Nullable TextView subtitle, Dialog dialog,
                               @Nullable View action) {
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Utils.dipToPixels(HEADER_HEIGHT_DP)));

        TextView back = text(context, 24, false, foreground());
        back.setText("\u2190");
        back.setGravity(Gravity.CENTER);
        back.setContentDescription(context.getString(android.R.string.cancel));
        back.setOnClickListener(view -> dialog.dismiss());
        header.addView(back, new LinearLayout.LayoutParams(Utils.dipToPixels(HEADER_HEIGHT_DP),
                ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading = text(context, 20, true, foreground());
        heading.setText(title);
        texts.addView(heading);
        if (subtitle != null) {
            subtitle.setTextSize(13);
            subtitle.setTextColor(muted());
            texts.addView(subtitle);
        }
        header.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (action != null) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, Utils.dipToPixels(40));
            params.setMarginEnd(Utils.dipToPixels(12));
            header.addView(action, params);
        }
        return header;
    }

    static TextView text(Context context, int sizeSp, boolean bold, int color) {
        TextView view = new TextView(context);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    /** The heading of a group of cards. */
    static TextView section(Context context, String title) {
        TextView view = text(context, 14, true, muted());
        view.setText(title);
        view.setPadding(Utils.dipToPixels(20), Utils.dipToPixels(16), Utils.dipToPixels(20), Utils.dipToPixels(8));
        return view;
    }

    /**
     * A row on a translucent card: a title over a summary of up to two lines, and a short text at the right end.
     * {@code onTrailing} makes that text a control of its own; without it the whole card runs {@code onClick}.
     */
    static LinearLayout card(Context context, String title, String summary, String trailing,
                             @Nullable Runnable onClick, @Nullable Runnable onTrailing) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(Utils.dipToPixels(60));
        card.setPadding(Utils.dipToPixels(16), Utils.dipToPixels(10), Utils.dipToPixels(8), Utils.dipToPixels(10));
        card.setBackground(CustomDialog.createRoundedBackground(CARD_RADIUS_DP, foreground() & CARD_TINT));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(Utils.dipToPixels(16), 0, Utils.dipToPixels(16), Utils.dipToPixels(8));
        card.setLayoutParams(params);

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView heading = text(context, 16, true, foreground());
        heading.setText(title);
        texts.addView(heading);
        if (!summary.isEmpty()) {
            TextView detail = text(context, 13, false, muted());
            detail.setSingleLine(false);
            detail.setMaxLines(2);
            detail.setText(summary);
            texts.addView(detail);
        }
        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (!trailing.isEmpty()) {
            TextView end = text(context, 13, onTrailing != null, onTrailing != null ? foreground() : muted());
            end.setText(trailing);
            end.setGravity(Gravity.CENTER);
            end.setPadding(Utils.dipToPixels(12), Utils.dipToPixels(8), Utils.dipToPixels(8), Utils.dipToPixels(8));
            if (onTrailing != null) end.setOnClickListener(view -> onTrailing.run());
            card.addView(end, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        if (onClick != null) card.setOnClickListener(view -> onClick.run());
        return card;
    }

    /** {@code 45 min}, {@code 2 h} or {@code 1 h 30 min}. */
    static String lengthText(long minutes) {
        long hours = minutes / 60;
        long rest = minutes % 60;
        if (hours == 0) return str("morphe_music_mixes_minutes", rest);
        return rest == 0 ? str("morphe_music_mixes_hours", hours)
                : str("morphe_music_mixes_hours_minutes", hours, rest);
    }

    static String songsText(int songs) {
        return songs == 1 ? str("morphe_music_offline_library_song_one")
                : str("morphe_music_offline_library_songs_count", songs);
    }
}
