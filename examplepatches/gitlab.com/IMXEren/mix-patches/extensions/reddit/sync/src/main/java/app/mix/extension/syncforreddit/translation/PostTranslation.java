/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.translation;

import app.mix.extension.syncforreddit.SyncTheme;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.text.style.ImageSpan;
import android.view.View;
import android.widget.TextView;

/**
 * Shows post titles and text translated in place. A translate icon after a translated title switches
 * the post between its translation and the original.
 */
@SuppressWarnings("unused")
public final class PostTranslation {
    private static final String TITLE = "title";
    private static final String BODY = "body";
    private static final String PREVIEW = "preview";
    private static final String ICON = "outline_translate_24";
    // Relative to the title's text size, so the icon looks as large as its letters.
    private static final float ICON_SCALE = 1.15f;
    private static final int OPAQUE = 255;

    private PostTranslation() {
    }

    /** Replaces the title Sync shows in [view]. */
    public static String title(String title, TextView view, Object post) {
        String id = CommentTranslation.idNative(post);
        if (id == null) {
            AutoTranslation.unbind(view);
            return title;
        }
        // Bound either way, so translating from the menu can show the post again.
        if (redrawTitleNative(view, post, false)) AutoTranslation.bind(view, id, shown -> redrawTitleNative(shown, post, true));
        if (!AutoTranslation.wanted(id)) return title;
        String translated = AutoTranslation.translatedPlain(id, TITLE, title);
        return translated == null ? title : translated;
    }

    /** Adds the translate icon after the title in Sync's title [builder] when the post is translated. */
    public static void icon(Object builder, TextView view, Object post) {
        String id = CommentTranslation.idNative(post);
        if (id == null || !AutoTranslation.wanted(id)) return;
        if (!AutoTranslation.hasTranslation(id, TITLE) && !AutoTranslation.hasTranslation(id, BODY)
                && !AutoTranslation.hasTranslation(id, PREVIEW)) return;
        Drawable icon = icon(view.getContext(), AutoTranslation.showsOriginal(id), Math.round(view.getTextSize()));
        if (icon == null) return;
        appendNative(builder, " ");
        appendNative(builder, "\u00a0", new CenteredIcon(icon), new Toggle(id));
    }

    /** Called as Sync starts showing [post]'s text in [view], to show it again the same way later. */
    public static void bindBody(View view, Object post, boolean expanded) {
        String id = CommentTranslation.idNative(post);
        if (id == null) AutoTranslation.unbind(view);
        else AutoTranslation.bind(view, id, shown -> redrawBodyNative(shown, post, expanded));
    }

    /** Replaces Sync reading the post text it shows. */
    public static String body(Object post) {
        String html = selftextNative(post);
        String id = CommentTranslation.idNative(post);
        if (html == null || id == null || !AutoTranslation.wanted(id)) return html;
        String translated = AutoTranslation.translated(id, BODY, html);
        return translated == null ? html : translated;
    }

    /** As [body], for a view that only needs its text set again. */
    public static String body(View view, Object post) {
        String id = CommentTranslation.idNative(post);
        if (id == null) AutoTranslation.unbind(view);
        else AutoTranslation.bind(view, id, shown -> showBodyNative(shown, body(post)));
        return body(post);
    }

    /** Replaces the start of a text post's text that Sync shows in lists, which has no formatting. */
    public static String preview(View view, Object post) {
        String text = previewNative(post);
        String id = CommentTranslation.idNative(post);
        if (text == null || id == null) {
            AutoTranslation.unbind(view);
            return text;
        }
        // Only the text is set again, as Sync's own way also shows a view hidden for reuse.
        AutoTranslation.bind(view, id, shown -> showPreviewNative(shown, preview(shown, post)));
        if (!AutoTranslation.wanted(id)) return text;
        String translated = AutoTranslation.translatedPlain(id, PREVIEW, text);
        return translated == null ? text : translated;
    }

    /** Replaces Sync's translate sheet for [post]: translates its title and text in place, like auto-translate. */
    public static void translate(Object post) {
        String id = CommentTranslation.idNative(post);
        if (id != null) AutoTranslation.request(id);
    }

    private static Drawable icon(Context context, boolean original, int size) {
        int resource = context.getResources().getIdentifier(ICON, "drawable", context.getPackageName());
        if (resource == 0) return null;
        Drawable icon = context.getDrawable(resource).mutate();
        icon.setTint(SyncTheme.accent());
        icon.setAlpha(Math.round(OPAQUE * (original ? AutoTranslation.ORIGINAL_ALPHA : 1f)));
        int side = Math.round(size * ICON_SCALE);
        icon.setBounds(0, 0, side, side);
        return icon;
    }

    /** An icon centred on the text around it, without changing the line's height. */
    private static final class CenteredIcon extends ImageSpan {
        CenteredIcon(Drawable icon) {
            super(icon);
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt metrics) {
            return getDrawable().getBounds().right;
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
            Drawable icon = getDrawable();
            Paint.FontMetricsInt metrics = paint.getFontMetricsInt();
            int middle = y + (metrics.ascent + metrics.descent) / 2;
            canvas.save();
            canvas.translate(x, middle - icon.getBounds().height() / 2f);
            icon.draw(canvas);
            canvas.restore();
        }
    }

    /** Switches the post between its translation and original. Sync's text views call it on a tap. */
    public static final class Toggle extends ClickableSpan {
        private final String id;

        Toggle(String id) {
            this.id = id;
        }

        @Override
        public void onClick(View view) {
            AutoTranslation.switchOriginal(id);
        }

        /** Sync's text views also report long presses, which open the translation settings. */
        public void onLongClick(View view) {
            TranslationMenu.show(view, id);
        }

        @Override
        public void updateDrawState(TextPaint paint) {
        }
    }

    // Bridges to Sync, written during patching.

    /** Appends [text] with [spans] to Sync's title builder. */
    public static void appendNative(Object builder, String text, Object... spans) {
        throw new UnsupportedOperationException();
    }

    public static String selftextNative(Object post) {
        throw new UnsupportedOperationException();
    }

    public static String previewNative(Object post) {
        throw new UnsupportedOperationException();
    }

    public static void showBodyNative(View view, String html) {
        throw new UnsupportedOperationException();
    }

    public static void showPreviewNative(View view, String text) {
        throw new UnsupportedOperationException();
    }

    /** Shows [post]'s title in [view] again when [redraw]. False when [view] is not a post title. */
    public static boolean redrawTitleNative(View view, Object post, boolean redraw) {
        throw new UnsupportedOperationException();
    }

    public static void redrawBodyNative(View view, Object post, boolean expanded) {
        throw new UnsupportedOperationException();
    }
}
