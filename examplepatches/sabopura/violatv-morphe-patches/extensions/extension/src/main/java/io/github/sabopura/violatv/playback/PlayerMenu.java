package io.github.sabopura.violatv.playback;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import io.github.sabopura.violatv.appearance.PlayerPanel;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/**
 * Rows ViolaTV adds to the player's settings (the gear's sheet), under Twitch's own rows (Background audio,
 * Picture in picture), drawn like them: each feature that is in and switched on adds its rows. A row's text, and
 * whether it shows, are read again each time the sheet shows, so it tells the current state (the speed, the
 * sleep timer's time left) and a row whose player has nothing to act on is hidden.
 */
final class PlayerMenu {
    private static final int FEATURE = Features.CORE_PLAYER_HOOKS;
    static final String ANCHOR = "background_audio_wrapper";
    static final String ANCHOR_TEXT = "background_audio_text";
    /** Marks the rows ViolaTV added, so a sheet built again gets them once. */
    static final String MARK = "violatv.player_menu";

    /** One row: its text now, what a tap does, whether the tap closes the sheet, and whether it shows now. */
    static final class Row {
        final Supplier<String> text;
        final Runnable tap;
        final boolean closes;
        final BooleanSupplier shown;

        Row(Supplier<String> text, Runnable tap, boolean closes) {
            this(text, tap, closes, () -> true);
        }

        Row(Supplier<String> text, Runnable tap, boolean closes, BooleanSupplier shown) {
            this.text = text;
            this.tap = tap;
            this.closes = closes;
            this.shown = shown;
        }
    }

    /** The list of the sheet shown last, for [refresh]. */
    private static WeakReference<ViewGroup> list = new WeakReference<>(null);

    private PlayerMenu() {
    }

    /** The sheet looked up its Background audio row: ViolaTV's rows go under the rows around it. */
    static void found(View anchor) {
        anchor.post(() -> {
            try {
                add(anchor);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        });
    }

    /** The rows of the features that are in and on, in the order they show. */
    static List<Row> rows() {
        return rows(false);
    }

    private static List<Row> rows(boolean inlineSpeed) {
        List<Row> rows = new ArrayList<>();
        if (PlayerEvents.applied(Features.PLAYBACK_RELOAD) && Reload.on()) {
            rows.add(new Row(() -> Notice.text("Reload the stream", "配信を読み込み直す"), Reload::fromMenu, true, Reload::shown));
        }
        if (PlayerEvents.applied(Features.PLAYBACK_AUDIO_ONLY) && AudioOnly.manualAllowed()) {
            rows.add(new Row(AudioOnly::menuLabel, AudioOnly::manualToggle, false, AudioOnly::menuShown));
        }
        if (!inlineSpeed && PlayerEvents.applied(Features.PLAYBACK_SPEED) && Speed.on()) rows.add(new Row(Speed::label, Speed::choose, true));
        if (PlayerEvents.applied(Features.PLAYBACK_CHANNEL_MEMORY) && ChannelMemory.on()) {
            rows.add(new Row(ChannelMemory::label, ChannelMemory::choose, true, ChannelMemory::shown));
        }
        if (PlayerEvents.applied(Features.PLAYBACK_VOD_CHAPTERS) && VodChapters.shown()) rows.add(new Row(VodChapters::label, VodChapters::choose, true));
        if (PlayerEvents.applied(Features.PLAYBACK_SLEEP_TIMER) && Sleep.on()) rows.add(new Row(Sleep::label, Sleep::choose, true));
        if (PlayerEvents.applied(Features.PLAYBACK_MUTE_LOCK) && TouchLock.on()) {
            // Mute shows only while the player on screen has Twitch's button, which comes and goes with its controls.
            rows.add(new Row(TouchLock::muteLabel, TouchLock::toggleMute, false, TouchLock::muteShown));
            rows.add(new Row(() -> Notice.text("Lock the screen", "画面をロックする"), TouchLock::lock, true, TouchLock::on));
        }
        if (PlayerEvents.applied(Features.PLAYBACK_LIVE_CAPTIONS) && LiveCaptions.on()) {
            rows.add(new Row(LiveCaptions::menuToggleLabel, LiveCaptions::toggleFromMenu, false));
            rows.add(new Row(LiveCaptions::menuRecapLabel, LiveCaptions::requestRecapFromMenu, true, LiveCaptions::captionsActive));
            rows.add(new Row(LiveCaptions::menuHistoryLabel, CaptionHistorySheet::show, true));
        }
        return rows;
    }

    static void add(View anchor) {
        if (!(anchor.getParent() instanceof ViewGroup)) return;
        ViewGroup list = (ViewGroup) anchor.getParent();
        for (int i = 0; i < list.getChildCount(); i++) {
            if (MARK.equals(list.getChildAt(i).getTag())) return;
        }
        List<Row> rows = PlayerPanel.install(anchor) ? rows(true) : rows();
        if (rows.isEmpty()) return;
        PlayerMenu.list = new WeakReference<>(list);
        TextView model = anchor.findViewById(PlayerEvents.id(anchor, ANCHOR_TEXT));
        for (Row row : rows) list.addView(rowView(anchor, model, row));
    }

    /** A row drawn like [anchor] (Twitch's row), with [model]'s type (Twitch's row text). */
    static View rowView(View anchor, TextView model, Row row) {
        Context context = anchor.getContext();
        FrameLayout frame = new FrameLayout(context);
        frame.setTag(MARK);
        Drawable back = anchor.getBackground();
        if (back != null && back.getConstantState() != null) {
            frame.setBackground(back.getConstantState().newDrawable().mutate());
        }
        ViewGroup.LayoutParams anchorSize = anchor.getLayoutParams();
        int height = anchorSize != null ? anchorSize.height : ViewGroup.LayoutParams.WRAP_CONTENT;
        // The list turns plain layout params into its own when the row is added.
        frame.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height));
        TextView text = new TextView(context);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_VERTICAL | Gravity.START);
        if (model != null) {
            text.setTextSize(TypedValue.COMPLEX_UNIT_PX, model.getTextSize());
            text.setTextColor(model.getTextColors());
            text.setTypeface(model.getTypeface());
            if (model.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) model.getLayoutParams();
                place.leftMargin = margins.leftMargin;
                place.rightMargin = margins.rightMargin;
            }
        }
        text.setSingleLine(true);
        // A long label (a chapter's title, or any at a large font) ends in an ellipsis, as Twitch's own rows do, not cut off.
        text.setEllipsize(TextUtils.TruncateAt.END);
        text.setTag(row);
        frame.addView(text, place);
        show(frame, text, row);
        frame.setClickable(true);
        frame.setOnClickListener(v -> {
            try {
                if (row.closes) close(v);
                row.tap.run();
                text.setText(row.text.get());
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        });
        frame.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                try {
                    show(frame, text, row);
                } catch (Throwable error) {
                    Guard.failed(FEATURE, error);
                }
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
            }
        });
        return frame;
    }

    /** Reads [row] again into its [frame] and [text]: shown or hidden, and its text while shown. */
    static void show(View frame, TextView text, Row row) {
        boolean shown = row.shown.getAsBoolean();
        frame.setVisibility(shown ? View.VISIBLE : View.GONE);
        if (shown) text.setText(row.text.get());
    }

    /**
     * Closes the sheet [inside] is in, as Android's back does. On the stream screen the sheet is a bottom sheet in
     * the screen itself, which the screen's back closes first (its classes are renamed, so it can't be asked
     * directly); a sheet shown as a dialog closes on a tap outside it (the dialog's own "touch outside" view).
     */
    @SuppressWarnings("deprecation")
    static void close(View inside) {
        int outside = PlayerEvents.id(inside, "touch_outside");
        View tap = outside == 0 ? null : inside.getRootView().findViewById(outside);
        if (tap != null && tap.performClick()) return;
        Activity activity = Landscape.activityOf(inside.getContext());
        if (activity != null) activity.onBackPressed();
    }

    /** Reads every row again (after a choice in a row's list, from that list's own listener). */
    static void refresh() {
        try {
            ViewGroup shown = list.get();
            if (shown == null) return;
            for (int i = 0; i < shown.getChildCount(); i++) {
                View child = shown.getChildAt(i);
                if (!MARK.equals(child.getTag()) || !(child instanceof ViewGroup) || ((ViewGroup) child).getChildCount() == 0) continue;
                View text = ((ViewGroup) child).getChildAt(0);
                if (text instanceof TextView && text.getTag() instanceof Row) show(child, (TextView) text, (Row) text.getTag());
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }
}
