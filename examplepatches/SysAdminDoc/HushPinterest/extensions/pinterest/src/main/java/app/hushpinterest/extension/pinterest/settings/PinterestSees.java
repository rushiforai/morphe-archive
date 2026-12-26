/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushThreads (Threads), 2026.
 */
package app.hushpinterest.extension.pinterest.settings;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.TwoStatePreference;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.settings.BooleanSetting;

/**
 * The switches that change what the app tells Pinterest, so Pinterest can see when they're on.
 * Each wears a red ! in place of its icon and a red line under its title, on its page, in the long
 * list and in search. Nobody has reported a Pinterest account banned for these patches, so the
 * line says only that Pinterest can see it.
 */
final class PinterestSees {
    /** The keys of the marked switches. */
    static final Set<String> KEYS = keys(
            // Holds back the usage reports the app would upload.
            Settings.DISABLE_ANALYTICS,
            // Pinterest gets an empty advertising ID with tracking limited, where it would get the phone's.
            Settings.HIDE_ADVERTISING_ID,
            // Asks Pinterest's servers for each pin's original image instead of the large size.
            Settings.ORIGINAL_IMAGES,
            // Asks Pinterest's servers for the largest video stream instead of a capped one.
            Settings.BEST_VIDEO_QUALITY);

    private PinterestSees() {
    }

    private static Set<String> keys(BooleanSetting... settings) {
        Set<String> keys = new HashSet<>();
        for (BooleanSetting setting : settings) keys.add(setting.key);
        return Collections.unmodifiableSet(keys);
    }

    /** Whether [row] is one of the marked switches. */
    static boolean marked(@Nullable Preference row) {
        return row != null && row.hasKey() && KEYS.contains(row.getKey());
    }

    /** Whether [build] has a patch with one of the marked switches, so Switches Pinterest can see has a list. */
    static boolean inBuild(Set<PatchFamily> build) {
        for (PatchFamily family : build) {
            for (BooleanSetting setting : family.switches) if (KEYS.contains(setting.key)) return true;
        }
        return false;
    }

    /** The marked switches in [group], at any depth, in the screen's order and each once. */
    static List<TwoStatePreference> rows(PreferenceGroup group) {
        List<TwoStatePreference> found = new ArrayList<>();
        collect(group, new HashSet<>(), found);
        return found;
    }

    private static void collect(PreferenceGroup group, Set<String> seen, List<TwoStatePreference> found) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            if (row instanceof PreferenceGroup) collect((PreferenceGroup) row, seen, found);
            else if (row instanceof TwoStatePreference && marked(row) && seen.add(row.getKey())) {
                found.add((TwoStatePreference) row);
            }
        }
    }

    /** The red line's words. */
    static String line() {
        return L10n.t("Pinterest can see this.");
    }

    /**
     * Gives a bound [view] of a marked [row] its red ! and its red line: under the description, or
     * alone when [lineOnly] (the description sits behind the row's ?).
     */
    static void paint(View view, Preference row, ScreenColors colors, boolean lineOnly) {
        if (!marked(row)) return;
        ImageView icon = view.findViewById(android.R.id.icon);
        if (icon != null) {
            float density = view.getResources().getDisplayMetrics().density;
            icon.setImageDrawable(new Bang(colors.danger, density));
            icon.setImageTintList(null);
            icon.setBackground(null);
            icon.setImageAlpha(row.isEnabled() ? 0xFF : 0x80);
        }
        TextView summary = view.findViewById(android.R.id.summary);
        if (summary == null) return;
        summary.setText(withLine(lineOnly ? null : row.getSummary(), colors.danger));
        summary.setVisibility(View.VISIBLE);
    }

    /** [description] with the red line after it, or the line alone. */
    static CharSequence withLine(@Nullable CharSequence description, int red) {
        SpannableStringBuilder text = new SpannableStringBuilder();
        if (!TextUtils.isEmpty(description)) text.append(description).append('\n');
        int start = text.length();
        text.append(line());
        text.setSpan(new ForegroundColorSpan(red), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    /** A red ring with an ! in it, drawn on a 24 grid so it sits where a row's icon does. */
    static final class Bang extends Drawable {
        final int color;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size;

        Bang(int color, float density) {
            this.color = color;
            paint.setColor(color);
            size = Math.round(24 * density);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float unit = Math.min(bounds.width(), bounds.height()) / 24f;
            float x = bounds.exactCenterX();
            float y = bounds.exactCenterY();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * unit);
            canvas.drawCircle(x, y, 9 * unit, paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(x - unit, y - 5.5f * unit, x + unit, y + 1.5f * unit, unit, unit, paint);
            canvas.drawCircle(x, y + 4.5f * unit, 1.25f * unit, paint);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
