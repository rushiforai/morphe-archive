/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import androidx.annotation.Nullable;

/** What other parts of the extension may ask about a pin, answered from the media model it carries. */
public final class PinFacts {
    private PinFacts() {}

    /** The pin's id when it is a real pin with media, or null. */
    @Nullable
    public static String id(@Nullable Object pin) {
        return PinMedia.id(pin);
    }

    /**
     * The width and height of the largest copy of a picture pin that Pinterest sent with it. Null
     * for a video, for something that isn't a pin, and for a pin that came without sizes.
     */
    @Nullable
    public static int[] imageSize(@Nullable Object pin) {
        PinMedia.Resolution media = PinMedia.resolve(pin);
        if (media == null || media.source == null || PinMedia.kind(media) != PinMedia.Kind.IMAGE) return null;
        if (media.width == null || media.height == null) return null;
        return new int[] {media.width, media.height};
    }

    /**
     * The file type of the copy {@link #imageSize} measures, read from its address: JPEG, PNG, WebP or
     * GIF. Null whenever that is, and when the address doesn't tell.
     */
    @Nullable
    public static String imageType(@Nullable Object pin) {
        return imageSize(pin) == null ? null : PinMedia.typeName(PinMedia.resolve(pin).source.mime);
    }

    /**
     * True when the copy {@link #imageSize} measures is the original upload, which Pinterest sends as
     * images.orig when the app asks for it, rather than a display size such as 736x.
     */
    public static boolean original(@Nullable Object pin) {
        return imageSize(pin) != null && !PinMedia.standIn(PinMedia.resolve(pin));
    }

    /**
     * The media host's address for the copy {@link #imageSize} measures. Null whenever that is, and
     * for an address off Pinterest's media host.
     */
    @Nullable
    public static String imageUrl(@Nullable Object pin) {
        if (imageSize(pin) == null) return null;
        PinMedia.Source source = PinMedia.source(pin);
        return source == null || PinMedia.mediaUri(source.url) == null ? null : source.url;
    }

    /**
     * Pinterest's type for the reaction you have on the pin, or 0 when you have none or the pin
     * came without it. Pinterest only asks for it when a pin's own page loads.
     */
    public static int reaction(@Nullable Object pin) {
        Object value = pin == null ? null : PinMedia.field(pin, "reaction_by_me");
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    /** The pin's title as Pinterest sent it, else its grid title, trimmed. Null when it has neither. */
    @Nullable
    public static String title(@Nullable Object pin) {
        if (pin == null) return null;
        for (String name : new String[] {"title", "grid_title"}) {
            Object value = PinMedia.field(pin, name);
            if (value instanceof String && !((String) value).trim().isEmpty()) return ((String) value).trim();
        }
        return null;
    }
}
