/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.translation;

import app.mix.extension.syncforreddit.SyncTheme;

import android.content.res.ColorStateList;
import android.view.View;
import android.widget.ImageView;

/**
 * Shows comments translated in place, like Reddit's app. A button in the author row switches a comment
 * between its translation and the original.
 */
@SuppressWarnings("unused")
public final class CommentTranslation {
    private static final String TOGGLE_TAG = "mix_translate_toggle";
    private static final String PART = "body";

    private CommentTranslation() {
    }

    /**
     * Replaces Sync reading a comment's HTML before showing it in [view]. [highlight] is passed back
     * when the row is shown again.
     */
    public static String body(View view, Object comment, String highlight) {
        String html = htmlNative(comment);
        String id = idNative(comment);
        ImageView toggle = toggle(view);
        if (html == null || id == null) {
            if (toggle != null) toggle.setVisibility(View.GONE);
            AutoTranslation.unbind(view);
            return html;
        }
        // Bound either way, so translating from the menu can show the comment again.
        AutoTranslation.bind(view, id, shown -> redrawNative(shown, comment, highlight));
        if (!AutoTranslation.wanted(id)) {
            if (toggle != null) toggle.setVisibility(View.GONE);
            return html;
        }
        String translated = AutoTranslation.translated(id, PART, html);
        if (toggle != null) showToggle(toggle, id);
        return translated == null ? html : translated;
    }

    /** Replaces Sync reading a comment's HTML in a list of comments, such as a profile, shown in [view]. */
    public static String listBody(View view, Object options, Object comment) {
        String html = htmlNative(comment);
        String id = idNative(comment);
        if (html == null || id == null) {
            AutoTranslation.unbind(view);
            return html;
        }
        AutoTranslation.bind(view, id, shown -> redrawListNative(shown, options, comment));
        if (!AutoTranslation.wanted(id)) return html;
        String translated = AutoTranslation.translated(id, PART, html);
        return translated == null ? html : translated;
    }

    /** Replaces Sync's Translate comment sheet: translates [comment] in place, like auto-translate. */
    public static void translate(Object comment) {
        String id = idNative(comment);
        if (id != null) AutoTranslation.request(id);
    }

    /** The translate button in the comment's author row, added to Sync's comment layout. */
    private static ImageView toggle(View content) {
        return content.getParent() instanceof View row ? row.findViewWithTag(TOGGLE_TAG) : null;
    }

    /** Shown on translated comments in the palette's accent colour, dimmed while showing the original. */
    private static void showToggle(ImageView toggle, String id) {
        if (!AutoTranslation.hasTranslation(id, PART)) {
            toggle.setVisibility(View.GONE);
            return;
        }
        boolean original = AutoTranslation.showsOriginal(id);
        toggle.setImageTintList(ColorStateList.valueOf(SyncTheme.accent()));
        toggle.setAlpha(original ? AutoTranslation.ORIGINAL_ALPHA : 1f);
        toggle.setContentDescription(original ? "Show translation" : "Show original");
        toggle.setOnClickListener(button -> AutoTranslation.switchOriginal(id));
        toggle.setOnLongClickListener(button -> TranslationMenu.show(button, id));
        toggle.setVisibility(View.VISIBLE);
    }

    // Bridges to Sync, written during patching.

    public static String htmlNative(Object comment) {
        throw new UnsupportedOperationException();
    }

    public static String idNative(Object comment) {
        throw new UnsupportedOperationException();
    }

    /** Shows [comment] in the list text [view] again with Sync's text [options]. */
    public static void redrawListNative(View view, Object options, Object comment) {
        throw new UnsupportedOperationException();
    }

    /** Shows [comment] in [view] again, as Sync does when binding the row. */
    public static void redrawNative(View view, Object comment, String highlight) {
        throw new UnsupportedOperationException();
    }
}
