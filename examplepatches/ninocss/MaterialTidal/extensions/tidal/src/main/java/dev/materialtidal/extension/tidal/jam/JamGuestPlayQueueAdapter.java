package dev.materialtidal.extension.tidal.jam;

import java.util.List;

/**
 * Patch-time adapter implementing TIDAL's {@code PlayQueue} ({@code Lhpd;} / {@code Lfnd;})
 * interface when joined to a Jam as a guest.
 *
 * <p>Read-only queries are forwarded directly to {@link #delegateQueue} (the mirrored local
 * {@code PlayQueue} instance) by patch-generated Smali forwarders. Write/mutation methods are
 * intercepted below and forwarded to the Jam host via {@link JamGuestPlaybackController}.
 */
@SuppressWarnings("unused")
public final class JamGuestPlayQueueAdapter {

    private final JamGuestPlaybackController controller;
    /** Holds the mirrored TIDAL {@code LocalPlayQueue} instance; read directly by generated forwarders. */
    public Object delegateQueue;

    public JamGuestPlayQueueAdapter(JamGuestPlaybackController controller, Object delegateQueue) {
        this.controller = controller;
        this.delegateQueue = delegateQueue;
    }

    public void addAsLastInActivesImpl(Object source) {
        controller.onGuestAddFromSource(source, false);
    }

    public void addAsFirstInActivesImpl(Object source) {
        controller.onGuestAddFromSource(source, true);
    }

    public void appendImpl(List<?> items) {
        controller.onGuestAppendItems(items);
    }

    public void prepareImpl(Object source, Object prepareParams) {
        controller.onGuestPrepareSource(source, prepareParams);
    }

    public void removeIfNotCurrentImpl(int position) {
        controller.onGuestRemoveAtPosition(position);
    }

    public void removeByIdIfNotCurrentImpl(String uid) {
        controller.onGuestRemoveByUid(uid);
    }

    public void reorderImpl(List<?> items, int arg) {
        controller.onGuestReorder(items);
    }

    public void toggleShuffleImpl() {
        controller.onGuestToggleShuffle();
    }

    public Object cycleRepeatImpl() {
        return controller.onGuestCycleRepeat();
    }

    public void setRepeatModeImpl(Object repeatMode) {
        controller.onGuestSetRepeatMode(repeatMode);
    }

    public boolean hasNextImpl() {
        return controller.hasNext();
    }

    public boolean hasPreviousImpl() {
        return controller.hasPrevious();
    }

    public boolean canSeekBackOrForwardImpl() {
        return controller.hasCurrentTrack();
    }

    public boolean canSkipToPreviousOrRewindImpl() {
        return controller.hasCurrentTrack();
    }

    public boolean isShuffleSupportedImpl() {
        return true;
    }

    public boolean isMixesSupportedImpl() {
        return false;
    }

    public Object goToImpl(int position) {
        return JamTidalBridge.nativeQueueGetCurrentItem(delegateQueue);
    }

    public Object goToImpl(int position, boolean removeActives) {
        return JamTidalBridge.nativeQueueGetCurrentItem(delegateQueue);
    }

    public void clearImpl(boolean clearAll) {
    }

    public void clearActivesImpl() {
    }

    public void clearAllExceptCurrentItemImpl() {
    }

    public void initFromImpl(Object otherQueue, int positionMs) {
    }

    public void filterImpl(Object predicate) {
    }

    public void filterImpl(List<?> items, Object predicate, Object eventManager) {
    }

    public void filterForOfflineImpl() {
    }

    public void logToCrashlyticsImpl(Object a, String b, String c, Object d) {
    }

    public void updateItemProgressImpl(Object progress) {
    }

    public Object startAutoPlayImpl() {
        return JamTidalBridge.nativeCreateEmptyObservable();
    }
}
