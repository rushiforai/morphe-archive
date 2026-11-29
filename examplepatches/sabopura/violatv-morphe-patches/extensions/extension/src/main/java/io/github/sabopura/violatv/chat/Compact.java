package io.github.sabopura.violatv.chat;

import android.text.SpannableString;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Features E11. A chat line's badges and emotes are each an image Twitch's line builder makes: badges in
 * one helper (with the image's size class "Badge"), emotes in another (their code under an image). While
 * "Hide badges" is on, a badge's image is left out; while "Emotes as text" is on, an emote is its code alone.
 * Both work in live chat, its history and video chat replay.
 */
public final class Compact {
    private Compact() {
    }

    /** Hook (ReplaceReturn of the line builder's image helper, with its image): nothing for a badge while hidden. */
    public static SpannableString image(SpannableString made, Object image) {
        try {
            if (on(Features.CHAT_HIDE_BADGES) && "Badge".equals(String.valueOf(sizeOf(image)))) return new SpannableString("");
        } catch (Throwable error) {
            Guard.failed(Features.CHAT_HIDE_BADGES, error);
        }
        return made;
    }

    /** Hook (ReplaceReturn of the line builder's emote): the emote's code alone while emotes are text. */
    public static SpannableString emote(SpannableString made) {
        try {
            if (made != null && on(Features.CHAT_EMOTES_AS_TEXT)) return new SpannableString(made.toString());
        } catch (Throwable error) {
            Guard.failed(Features.CHAT_EMOTES_AS_TEXT, error);
        }
        return made;
    }

    static boolean on(int feature) {
        return Settings.enabled(feature) && !Guard.failed(feature);
    }

    /** A bridge: the patch fills this with a read of an image's size class (an enum: Badge, Emote, ...). */
    static Object sizeOf(Object image) {
        return null;
    }
}
