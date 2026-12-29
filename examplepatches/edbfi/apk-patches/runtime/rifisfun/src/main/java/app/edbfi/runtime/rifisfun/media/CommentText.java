// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.media;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ClickableSpan;
import android.text.style.MetricAffectingSpan;
import android.text.style.URLSpan;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import app.edbfi.behaviour.rifisfun.media.ImageLinks;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Puts a comment's text in its row, with its links to images shown as the images. The images are part of the text the
 * row holds, which is where a row's next text finds the ones to give back. All of it runs on the main thread.
 */
public final class CommentText {
    static final String TAG = "edbfi";

    /**
     * Links whose image failed to load, which stay links: a row that scrolls back would change its height each time. rif
     * makes new links when it renders the comment again, as after a reload or a revealed spoiler, and the old ones leave
     * this set with the old text.
     */
    private static final Set<URLSpan> FAILED = Collections.newSetFromMap(new WeakHashMap<>());

    /**
     * Holds images only while their row is on screen: rif's list keeps rows it scrolled off, and puts some of them back
     * without setting their text again.
     */
    private static final View.OnAttachStateChangeListener ON_SCREEN = new View.OnAttachStateChangeListener() {
        @Override
        public void onViewAttachedToWindow(View view) {
            try {
                load((TextView) view);
            } catch (RuntimeException error) {
                Log.w(TAG, "Loading a comment's images failed", error);
            }
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            try {
                clear((TextView) view);
            } catch (RuntimeException error) {
                Log.w(TAG, "Clearing a comment's images failed", error);
            }
        }
    };

    private CommentText() {}

    /** Whether rif's settings allow images to load now. */
    public interface Setting {
        boolean allowsImages();
    }

    /** Sets the row's text, with images if it has any and the setting allows them. Only throws what setText does. */
    public static void set(TextView view, CharSequence text, Setting setting) {
        CharSequence shown = text;
        try {
            clear(view);
            shown = withImages(view, text, setting);
        } catch (RuntimeException error) {
            Log.w(TAG, "Showing a comment's images failed", error);
        }
        view.setText(shown);
        if (shown == text) return;
        view.removeOnAttachStateChangeListener(ON_SCREEN);
        view.addOnAttachStateChangeListener(ON_SCREEN);
        if (view.isAttachedToWindow()) ON_SCREEN.onViewAttachedToWindow(view);
    }

    static void failed(URLSpan link) {
        FAILED.add(link);
    }

    /** A copy of the text with images over its links to them, or the text itself, which rif keeps, if it has none. */
    private static CharSequence withImages(TextView view, CharSequence text, Setting setting) {
        if (!(text instanceof Spanned)) return text;
        Spanned stock = (Spanned) text;
        SpannableString shown = null;
        int images = 0;
        URLSpan[] links = stock.getSpans(0, stock.length(), URLSpan.class);
        // Android 7 gives them in no useful order, and the first ones are shown.
        Arrays.sort(links, (one, other) -> Integer.compare(stock.getSpanStart(one), stock.getSpanStart(other)));
        for (URLSpan link : links) {
            int start = stock.getSpanStart(link);
            int end = stock.getSpanEnd(link);
            if (!ImageLinks.isImage(link.getURL(), stock.subSequence(start, end).toString())) continue;
            // Android draws a link with bold or other such text in parts, and the image in each.
            if (stock.nextSpanTransition(start, end, MetricAffectingSpan.class) < end) continue;
            // A spoiler in the link: rif marks it by a clickable span of its own until it is revealed.
            if (stock.getSpans(start, end, ClickableSpan.class).length > 1) continue;
            // A failed one counts too, or another would take its place when the row is filled again.
            if (++images > ImageLinks.LIMIT) break;
            if (FAILED.contains(link)) continue;
            if (shown == null) {
                if (!setting.allowsImages()) return text;
                shown = new SpannableString(stock);
            }
            shown.setSpan(new CommentImage(view, link, setting), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return shown == null ? text : shown;
    }

    private static void load(TextView view) {
        for (CommentImage image : images(view)) image.load();
    }

    private static void clear(TextView view) {
        for (CommentImage image : images(view)) image.clear();
    }

    private static CommentImage[] images(TextView view) {
        CharSequence text = view.getText();
        return text instanceof Spanned ? ((Spanned) text).getSpans(0, text.length(), CommentImage.class) : new CommentImage[0];
    }
}
