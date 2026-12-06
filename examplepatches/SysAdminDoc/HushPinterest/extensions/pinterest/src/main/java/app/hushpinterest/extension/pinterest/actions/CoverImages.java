/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.net.URI;
import java.util.function.LongSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * The size a pin's picture is kept at as a board tab cover (#48). A pin in a grid often carries only
 * its 236 pixel wide copy, and stretched across the header that looks blurry. The media host keeps
 * every picture at 736 pixels wide too, and most at 1200, at the same address with that size in it.
 */
public final class CoverImages {
    private CoverImages() {}

    /** The width every picture on the media host has a copy at (see UiHooks.nextOriginal). */
    static final int STANDARD = 736;
    /** The width a cover asks the media host for first, as wide as a phone's screen. */
    static final int SHARP = 1200;
    /** One budget for the question, opening the connection included. */
    static final long DEADLINE_MS = 5000;

    /** A sized or original copy on the media host: the size folder, then the folders and name without the type. */
    private static final Pattern COPY = Pattern.compile("/([1-9][0-9]{0,4}x|originals)/((?:[0-9a-f]{2}/){3}[0-9a-f]{16,64})\\.[A-Za-z]{3,4}");

    /** Whether [url] is a sized copy on the media host narrower than the one a cover asks for. */
    public static boolean sharpens(@Nullable String url) {
        int width = width(url);
        return width > 0 && width < SHARP;
    }

    /**
     * The sharpest copy of a picture to keep as a cover: the 1200 pixel copy when the media host
     * answers for it, otherwise the 736 pixel copy when what was supplied is narrower, otherwise what
     * was supplied. An original and any address off the media host come back as they are. It asks
     * over the network, so worker threads only.
     */
    public static String sharpest(String supplied) {
        return sharpest(supplied, PinTransfer.CLOCK, DEADLINE_MS);
    }

    static String sharpest(String supplied, LongSupplier clock, long budgetMs) {
        if (!sharpens(supplied)) return supplied;
        String sharp = copy(supplied, SHARP);
        if (sharp == null) return supplied;
        try {
            PinMedia.Source candidate = new PinMedia.Source(sharp, "image/jpeg", ".jpg");
            if (PinTransfer.present(candidate, OriginalLookup.connection, clock, clock.getAsLong() + budgetMs)) {
                HookStatus.counted(FamilyNames.BOARD_TABS, "board tab cover kept at 1200 pixels");
                return sharp;
            }
        } catch (IOException | RuntimeException unreachable) {
            HookStatus.counted(FamilyNames.BOARD_TABS, "board tab cover size question unanswered");
        }
        return standard(supplied);
    }

    /**
     * The 736 pixel copy for a sized copy narrower than that, which every picture has, or the address
     * as it is. It asks nothing, so a cover kept before this, at the size a grid supplied, shows
     * sharper too.
     */
    public static String standard(String url) {
        int width = width(url);
        if (width <= 0 || width >= STANDARD) return url;
        String wider = copy(url, STANDARD);
        return wider == null ? url : wider;
    }

    /** The pixel width in a sized copy's address, 0 for an original or anything else. */
    static int width(@Nullable String url) {
        Matcher found = match(url);
        if (found == null || found.group(1).equals("originals")) return 0;
        String size = found.group(1);
        return Integer.parseInt(size.substring(0, size.length() - 1));
    }

    /** The same picture's copy at [width] pixels, always a .jpg, or null for an address off the media host. */
    @Nullable
    static String copy(@Nullable String url, int width) {
        Matcher found = match(url);
        if (found == null) return null;
        URI uri = PinMedia.mediaUri(url);
        return "https://" + uri.getHost() + "/" + width + "x/" + found.group(2) + ".jpg";
    }

    @Nullable
    private static Matcher match(@Nullable String url) {
        URI uri = url == null ? null : PinMedia.mediaUri(url);
        if (uri == null || uri.getRawQuery() != null || uri.getRawFragment() != null || uri.getRawPath() == null) return null;
        Matcher found = COPY.matcher(uri.getRawPath());
        return found.matches() ? found : null;
    }
}
