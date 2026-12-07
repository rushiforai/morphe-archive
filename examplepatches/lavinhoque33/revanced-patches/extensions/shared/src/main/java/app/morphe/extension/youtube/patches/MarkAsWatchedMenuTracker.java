/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import java.lang.ref.WeakReference;

/**
 * Follows a feed button click to the menu it opens, so Mark as watched is added to that menu only.
 * <p>
 * The app sends the payload of a feed button before it knows if a menu follows, and does not tell which
 * menu a payload belongs to. A click is therefore armed when its payload is complete, and the first menu
 * that is created afterwards consumes it. A click is never used by a second menu, and a payload of another
 * path, such as the full watch history, disarms the click before it.
 * <p>
 * Only used on the main thread. Views are held weakly.
 */
final class MarkAsWatchedMenuTracker {

    /**
     * The click that a menu consumed.
     *
     * @param sender      The clicked view, or null if it is gone.
     * @param feedPayload If the payload of the click was the buffer of a feed element.
     * @param ageMs       Time from the click to the menu.
     */
    record Click(Object sender, String videoId, boolean feedPayload, long ageMs) {
    }

    private boolean payloadHasBuffer;

    private boolean clickArmed;
    private WeakReference<Object> clickSender = new WeakReference<>(null);
    private String clickVideoId = "";
    private boolean clickFeedPayload;
    private long clickTimeMs;

    private WeakReference<Object> boundPanel = new WeakReference<>(null);
    private String boundVideoId = "";

    /**
     * A payload starts, which replaces the one of any earlier click.
     */
    void onPayloadStart() {
        payloadHasBuffer = false;
        clickArmed = false;
    }

    /**
     * The payload of the click is the buffer of a feed element.
     */
    void onPayloadBuffer() {
        payloadHasBuffer = true;
    }

    /**
     * The payload of a click of a view is complete, and its video is known.
     */
    void onClick(Object sender, String videoId, long nowMs) {
        clickArmed = true;
        clickSender = new WeakReference<>(sender);
        clickVideoId = videoId;
        clickFeedPayload = payloadHasBuffer;
        clickTimeMs = nowMs;
    }

    /**
     * A menu is created. The menu is bound to nothing until it is confirmed.
     *
     * @return The click that opened the menu, or null if there is none.
     */
    Click consumeClick(long nowMs) {
        clearBinding();
        if (!clickArmed) {
            return null;
        }

        clickArmed = false;
        Click click = new Click(clickSender.get(), clickVideoId, clickFeedPayload, nowMs - clickTimeMs);
        clickSender = new WeakReference<>(null);
        return click;
    }

    /**
     * The menu was confirmed to be the menu of the video of its click.
     */
    void bind(Object panel, String videoId) {
        boundPanel = new WeakReference<>(panel);
        boundVideoId = videoId;
    }

    void clearBinding() {
        boundPanel = new WeakReference<>(null);
        boundVideoId = "";
    }

    /**
     * @return If the menu is the confirmed one, and its payload still is the payload of its click.
     */
    boolean isBound(Object panel, String liveVideoId) {
        return !boundVideoId.isEmpty() && boundPanel.get() == panel && boundVideoId.equals(liveVideoId);
    }
}
