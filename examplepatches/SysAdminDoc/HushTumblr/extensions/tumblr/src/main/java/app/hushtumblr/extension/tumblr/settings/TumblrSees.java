/*
 * Ported from https://github.com/SysAdminDoc/HushGram (GPL-3.0), MetaSees.java,
 * modified for HushTumblr (Tumblr), 2026.
 */
package app.hushtumblr.extension.tumblr.settings;

import android.preference.Preference;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.settings.BooleanSetting;

/**
 * The red "!" on a switch Tumblr can see, with a red last line under it that says so. A switch
 * gets it only when its hook stops, holds back, fakes or adds something Tumblr sends to its own
 * servers. One that only changes what this phone shows (hiding ads, rows, tabs or buttons, the
 * layout, colours) gets nothing, and so does one whose change goes to someone else (Google's push
 * service, the people a link is shared with).
 *
 * <p>No HushTumblr user has reported a suspended account, so the line says only that Tumblr can see
 * the switch, not that it can cost the account. Painted as the row binds, in the leading icon's
 * place, so the row's own summary and the words a search looks through stay as they were.
 */
final class TumblrSees {
    /** The switches Tumblr can see, by setting key. */
    static final Set<String> KEYS = keys(
            // Tumblr's own tracking, flag exposure, network and performance logging, held back.
            Settings.DISABLE_ANALYTICS,
            // An empty advertising ID where Tumblr's requests carried the phone's.
            Settings.HIDE_ADVERTISING_ID,
            // A larger image size asked of Tumblr's media servers than the app would pick.
            Settings.SHARPER_IMAGES,
            // Requests nobody tapped for: your followers list, and whether this account may see
            // mature posts.
            Settings.SHOW_MUTUAL_MARKERS,
            Settings.REVEAL_ALLOWED_MATURE_CONTENT,
            // Posts of up to 30 images, a bigger one sent as a draft and then the post.
            Settings.MORE_IMAGES_PER_POST,
            // A blog's own page of posts asked for where the viewer asked for related posts.
            Settings.FULL_SCREEN_STAYS_ON_BLOG);

    private TumblrSees() {
    }

    private static Set<String> keys(BooleanSetting... settings) {
        Set<String> keys = new HashSet<>();
        for (BooleanSetting setting : settings) keys.add(setting.key);
        return Collections.unmodifiableSet(keys);
    }

    /** Whether [row] is a switch Tumblr can see. */
    static boolean marked(Preference row) {
        String key = row.getKey();
        return key != null && KEYS.contains(key);
    }

    /** The line under a marked switch. */
    static String line() {
        return L10n.t("Tumblr can see this.");
    }

    /** The red on the screen's one dark look. */
    static int red() {
        return ScreenColors.DEFAULT.danger;
    }

    /** Paints the red "!" and the red line on a marked row. Any other row is left as it was bound. */
    static void paint(View row, Preference preference) {
        if (!marked(preference)) return;
        int shown = preference.isEnabled() ? red() : ScreenColors.half(red());
        ImageView icon = row.findViewById(android.R.id.icon);
        if (icon != null) {
            icon.clearColorFilter();
            icon.setImageTintList(null);
            icon.setImageDrawable(new CategoryTiles.Glyph(row.getContext(), CategoryTiles.Glyph.BANG_RING, shown));
            icon.setVisibility(View.VISIBLE);
        }
        TextView summary = row.findViewById(android.R.id.summary);
        if (summary == null) return;
        // Android hides an empty summary without clearing it, so a hidden one's text is another row's.
        CharSequence own = summary.getVisibility() == View.VISIBLE ? summary.getText() : null;
        summary.setText(withLine(own, shown));
        summary.setVisibility(View.VISIBLE);
    }

    /**
     * Leaves only the red line in [summary] when the row's description goes behind its "?".
     * Answers false for a summary with no line, which the caller hides as before.
     */
    static boolean keepOnlyLine(TextView summary) {
        CharSequence text = summary.getText();
        if (!(text instanceof Spanned)) return false;
        Spanned spanned = (Spanned) text;
        Line[] lines = spanned.getSpans(0, spanned.length(), Line.class);
        if (lines.length == 0) return false;
        int start = spanned.getSpanStart(lines[0]);
        if (start > 0) summary.setText(spanned.subSequence(start, spanned.length()));
        summary.setVisibility(View.VISIBLE);
        return true;
    }

    /** [own] with the red line after it, on a line of its own. A line already there isn't doubled. */
    static CharSequence withLine(@Nullable CharSequence own, int color) {
        CharSequence base = own;
        if (own instanceof Spanned) {
            Spanned spanned = (Spanned) own;
            Line[] lines = spanned.getSpans(0, spanned.length(), Line.class);
            if (lines.length > 0) {
                int start = spanned.getSpanStart(lines[0]);
                base = spanned.subSequence(0, Math.max(0, start - 1));
            }
        }
        SpannableStringBuilder text = new SpannableStringBuilder();
        if (!TextUtils.isEmpty(base)) text.append(base).append('\n');
        int start = text.length();
        text.append(line());
        text.setSpan(new Line(color), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    /** The red line's colour, a type of its own so the line can be found again. */
    static final class Line extends ForegroundColorSpan {
        Line(int color) {
            super(color);
        }
    }
}
