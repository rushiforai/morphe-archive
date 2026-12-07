package io.github.sabopura.violatv.chat;

import android.app.AlertDialog;
import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.text.style.ImageSpan;
import android.view.View;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.ScreenDialogs;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature E10. A chat line's badges and emotes are images; Twitch opens a card for its own emotes when
 * they're tapped, and nothing for badges or other emotes. While the switch is on, every image without a tap
 * of its own gets one that shows what it is: a badge's set and version (as Twitch's badge registry looked it
 * up), an emote's code, and where its image comes from.
 */
public final class ChatInfo {
    private static final int FEATURE = Features.CHAT_IMAGE_INFO;
    private static final int KEPT = 400;
    /** Badges by image address: set and version, as Twitch's registry gave the address. */
    static final Map<String, String[]> BADGES = Collections.synchronizedMap(new LinkedHashMap<String, String[]>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String[]> eldest) {
            return size() > KEPT;
        }
    });

    private ChatInfo() {
    }

    /** Hook (ReplaceReturn of the joining of a chat line's parts): images without a tap get one that tells what they are. */
    public static SpannedString line(SpannedString joined) {
        try {
            if (!on() || joined == null) return joined;
            ImageSpan[] images = joined.getSpans(0, joined.length(), ImageSpan.class);
            if (images.length == 0) return joined;
            SpannableString copy = null;
            for (ImageSpan image : images) {
                int start = joined.getSpanStart(image), end = joined.getSpanEnd(image);
                if (joined.getSpans(start, end, ClickableSpan.class).length > 0) continue;
                if (copy == null) copy = new SpannableString(joined);
                copy.setSpan(new Info(joined.subSequence(start, end).toString().trim(), image.getDrawable()), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            return copy == null ? joined : new SpannedString(copy);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return joined;
        }
    }

    /**
     * Hook (ReplaceCalls of Map.get where Twitch's badge registry finds a badge's image): reads it once, and notes
     * which badge it is. An error of the read goes on to Twitch as it would without ViolaTV; one of the noting stops
     * the feature, but for the registry's other maps, keyed by something else (a ClassCastException of the key).
     */
    public static Object badge(Map<?, ?> versions, Object key) {
        Object url = null;
        boolean read = false;
        try {
            url = versions.get(key);
            read = true;
            if (url instanceof String && on()) BADGES.put((String) url, new String[] {setOf(key), versionOf(key)});
        } catch (Throwable error) {
            if (!read) throw error;
            if (!(error instanceof ClassCastException)) Guard.failed(FEATURE, error);
        }
        return url;
    }

    /** What an image in chat is, in words: its name or code, and what kind and source. */
    static String describe(String text, String url, String size) {
        boolean japanese = "ja".equals(Locale.getDefault().getLanguage());
        String[] badge = url == null ? null : BADGES.get(url);
        StringBuilder out = new StringBuilder();
        if (badge != null) {
            out.append(japanese ? "バッジ: " : "Badge: ").append(badge[0]).append(japanese ? "（バージョン " : " (version ").append(badge[1]).append(japanese ? "）" : ")");
        } else {
            out.append("Badge".equals(size) ? (japanese ? "バッジ" : "Badge") : (japanese ? "エモート: " : "Emote: ") + text);
        }
        String source = sourceOf(url);
        if (source != null) out.append('\n').append(source);
        if (url != null) out.append('\n').append(url);
        return out.toString();
    }

    /** The service an image address belongs to, or null for Twitch's. */
    static String sourceOf(String url) {
        if (url == null) return null;
        if (url.contains("betterttv.net")) return "BetterTTV";
        if (url.contains("frankerfacez.com")) return "FrankerFaceZ";
        if (url.contains("7tv.app")) return "7TV";
        if (url.contains("fourtf.com")) return "Chatterino";
        return null;
    }

    /** For feature E1: a tap that tells what a third-party emote is, or null while this feature is off. */
    public static ClickableSpan tap(String code, Drawable image) {
        return on() ? new Info(code, image) : null;
    }

    /** A tap on an image that shows what it is. Draws nothing of its own. */
    static final class Info extends ClickableSpan {
        final String text;
        final Drawable image;

        Info(String text, Drawable image) {
            this.text = text;
            this.image = image;
        }

        @Override
        public void onClick(View view) {
            try {
                String url = null, size = null;
                url = io.github.sabopura.violatv.emotes.Emotes.imageUrl(image);
                if (url == null) {
                    try {
                        url = urlOf(image);
                        size = String.valueOf(sizeOf(image));
                    } catch (ClassCastException notTwitchs) {
                        // An image of another kind: only its text is known.
                    }
                }
                ScreenDialogs.keep(new AlertDialog.Builder(view.getContext()).setTitle(text).setMessage(describe(text, url, size)).setPositiveButton(android.R.string.ok, null).show(), FEATURE);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        @Override
        public void updateDrawState(TextPaint paint) {
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of a Twitch chat image's address (a cast that fails for other images). */
    static String urlOf(Object image) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a Twitch chat image's size class (Badge, Emote, ...). */
    static Object sizeOf(Object image) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a badge key's set. */
    static String setOf(Object key) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a badge key's version. */
    static String versionOf(Object key) {
        return null;
    }
}
