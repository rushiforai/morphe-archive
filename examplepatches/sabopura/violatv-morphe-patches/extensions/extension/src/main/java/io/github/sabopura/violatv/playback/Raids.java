package io.github.sabopura.violatv.playback;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Locale;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D15. When the channel being watched raids another, Twitch's Android player moves the viewer
 * there through its router, with a destination that carries the raid's ID. While the switch is on, that
 * move is held back and a note at the bottom of the screen offers it; a tap makes the move Twitch would have
 * made. The note goes after a while.
 */
public final class Raids {
    private static final int FEATURE = Features.PLAYBACK_RAIDS;
    static final long NOTE_MILLIS = 12_000;
    /** Set while the note's tap makes the move, so the router lets it through. */
    private static volatile boolean following;

    private Raids() {
    }

    /** Hook (SkipIf at the entry of the app's router to a destination): holds back a raid's move. */
    public static boolean route(Object router, Object activity, Object destination) {
        try {
            if (!on() || following) return false;
            String raid;
            try {
                raid = raidOf(destination);
            } catch (ClassCastException notAStream) {
                return false;
            }
            if (raid == null || raid.isEmpty() || !(activity instanceof Activity)) return false;
            offer((Activity) activity, () -> follow(router, activity, destination));
            return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** Makes the held-back move. */
    static void follow(Object router, Object activity, Object destination) {
        following = true;
        try {
            go(router, activity, destination);
        } finally {
            following = false;
        }
    }

    /**
     * A note at the bottom of [activity]: a tap runs [move]; it goes after a while either way. In picture-in-picture
     * the window is the video alone and takes no tap, so no note covers it there (QA 1.1.0, R1-5).
     */
    static void offer(Activity activity, Runnable move) {
        if (activity.isInPictureInPictureMode()) return;
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        TextView note = new TextView(activity);
        boolean japanese = "ja".equals(Locale.getDefault().getLanguage());
        note.setText(japanese ? "レイドが始まりました。タップでレイド先へ移ります" : "A raid started. Tap to go along");
        note.setTextColor(Color.WHITE);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        float density = activity.getResources().getDisplayMetrics().density;
        int pad = Math.round(14 * density);
        note.setPadding(pad, Math.round(10 * density), pad, Math.round(10 * density));
        GradientDrawable back = new GradientDrawable();
        back.setColor(0xF0772CE8);
        back.setCornerRadius(20 * density);
        note.setBackground(back);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        place.bottomMargin = Math.round(96 * density);
        note.setOnClickListener(v -> {
            decor.removeView(note);
            move.run();
        });
        decor.addView(note, place);
        new Handler(Looper.getMainLooper()).postDelayed(() -> decor.removeView(note), NOTE_MILLIS);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of a stream destination's raid ID (a cast that fails for any other destination). */
    static String raidOf(Object destination) {
        return null;
    }

    /** A bridge: the patch fills this with the router's move to a destination. */
    static void go(Object router, Object activity, Object destination) {
    }
}
