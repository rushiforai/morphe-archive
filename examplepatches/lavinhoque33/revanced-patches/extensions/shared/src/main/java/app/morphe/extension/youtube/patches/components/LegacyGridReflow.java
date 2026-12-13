/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;

import androidx.annotation.Nullable;

import java.util.List;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Hides the 'Members only' cards of the grid of the channel Videos tab and closes their gaps (issue 159) in the app
 * versions before YouTube 20.22, where the grid is not a protocol buffer of the Litho component, and where the rows
 * are converted one after the other, each of them when the app reads its element.
 * <p>
 * {@link ChannelGridReflow} deals out the cards of a whole page, so it needs every row of the page before the
 * first one is converted. The app reads the elements of a list in a loop, after it has the list. So that the page
 * is complete, the app asks {@link #prefetch} with the items of the list and the objects that convert them before
 * the loop. {@link #prefetch} makes the app read every element once, with {@link #onElement} recording the rows,
 * and then the loop reads them again and {@link #onElement} rewrites each row with the plan of its page.
 * A row that lost all its cards is replaced by an empty element, which the app does not show.
 */
@SuppressWarnings("unused")
public final class LegacyGridReflow {

    /**
     * Implemented by the objects that convert the items of a list into elements, which the patch adds to them.
     */
    public interface ElementSource {
        /**
         * Reads the element of the item as the app does, which passes its bytes through the hooks of the elements.
         *
         * @return The bytes of the element, or null if the item has none.
         */
        @Nullable
        byte[] patch_prefetchElement(Object item);
    }

    /**
     * A grid has several rows, a list with fewer items cannot be one.
     */
    private static final int MIN_ITEMS = 2;

    private static final byte[] EMPTY_ELEMENT = new byte[0];

    private static final ThreadLocal<Boolean> prefetching = new ThreadLocal<>();

    private LegacyGridReflow() {
    }

    /**
     * Injection point. Called with the items of a list and the objects that convert them, in the same order,
     * before the app converts them.
     */
    public static void prefetch(List<?> items, List<?> sources) {
        if (!Settings.HIDE_MEMBERS_ONLY_VIDEOS.get() || isPrefetching()) return;

        final int size = items.size();
        if (size < MIN_ITEMS || size != sources.size()) return;

        boolean complete = false;
        prefetching.set(true);
        try {
            for (int index = 0; index < size; index++) {
                if (sources.get(index) instanceof ElementSource source) {
                    source.patch_prefetchElement(items.get(index));
                }
            }
            complete = true;
        } catch (Exception ex) {
            Logger.printException(() -> "prefetch failure", ex);
        } finally {
            prefetching.remove();
            ChannelGridReflow.finishPrefetch(complete);
        }
    }

    /**
     * @return If the current thread reads the elements of a list before the app converts them.
     */
    static boolean isPrefetching() {
        return Boolean.TRUE.equals(prefetching.get());
    }

    /**
     * Injection point. Called with the bytes of every element when the app reads it.
     *
     * @return The same bytes while the elements are read before the loop, then the bytes of the row with the cards
     *         that the plan of its page gives to it, or an empty element for a row without cards.
     */
    public static byte[] onElement(byte[] element) {
        try {
            if (isPrefetching()) {
                return ChannelGridReflow.recordElement(element);
            }

            byte[] rewritten = ChannelGridReflow.rewrite(element);
            if (rewritten != element && ChannelGridReflow.isEmptiedRow(element)) {
                Logger.printDebug(() -> "Hiding the grid row that lost all its cards");
                return EMPTY_ELEMENT;
            }
            return rewritten;
        } catch (Exception ex) {
            Logger.printException(() -> "onElement failure", ex);
            return element;
        }
    }
}
