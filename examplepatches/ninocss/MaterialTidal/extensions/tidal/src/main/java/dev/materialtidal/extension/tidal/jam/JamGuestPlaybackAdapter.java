package dev.materialtidal.extension.tidal.jam;

/**
 * Patch-time adapter implementing TIDAL's {@code Playback} ({@code Litd;} / {@code Lird;})
 * interface when the device is joined as a guest in a MaterialTidal Jam session.
 *
 * <p>Reports {@link #isLocal()} as {@code false} so zero audio plays locally on the guest device
 * while Now Playing, Mini-Player, Lockscreen controls, and the Play Queue operate normally and
 * forward every action to the Jam host.
 */
@SuppressWarnings("unused")
public final class JamGuestPlaybackAdapter {

    private final JamGuestPlaybackController controller;

    public JamGuestPlaybackAdapter(JamGuestPlaybackController controller) {
        this.controller = controller;
    }

    public Integer getCurrentBitDepth() {
        return null;
    }

    public Integer getCurrentBitRate() {
        return null;
    }

    public String getCurrentCodec() {
        return null;
    }

    public int getCurrentMediaDuration() {
        return controller.getCurrentMediaDurationMs();
    }

    public int getCurrentMediaPosition() {
        return controller.getCurrentMediaPositionMs();
    }

    public Integer getCurrentSampleRate() {
        return null;
    }

    public Object getPlayQueueImpl() {
        return controller.getPlayQueueAdapter();
    }

    public Object getStateImpl() {
        return JamTidalBridge.nativeMapStateNameToEnum(controller.getStateName());
    }

    public Object getVideoPlayerControllerImpl() {
        return null;
    }

    public Object getVolumeProviderImpl() {
        return null;
    }

    public boolean isCurrentStreamAudioOnly() {
        return true;
    }

    public boolean isCurrentStreamDolbyAtmos() {
        return false;
    }

    public boolean isCurrentStreamHiResLosslessQuality() {
        return false;
    }

    public boolean isCurrentStreamHighQuality() {
        return false;
    }

    public boolean isCurrentStreamLossless() {
        return false;
    }

    public boolean isCurrentStreamLowQuality() {
        return false;
    }

    public boolean isCurrentStreamMasterQuality() {
        return false;
    }

    public boolean isCurrentStreamOnline() {
        return true;
    }

    public boolean isCurrentStreamPaygatedPreview() {
        return false;
    }

    public boolean isCurrentStreamPreview() {
        return false;
    }

    public boolean isLocal() {
        return false;
    }

    public boolean isRepeatSupported() {
        return true;
    }

    public boolean isSeekingSupported() {
        return true;
    }

    public void onActionNext() {
        controller.onActionNext();
    }

    public void onActionPause() {
        controller.onActionPause();
    }

    public void onActionPlay() {
        controller.onActionPlay();
    }

    public void onActionPlayPosition(int position, boolean removeActives, boolean autoPlay) {
        controller.onActionPlayPosition(position);
    }

    public void onActionPrevious(boolean forcePrevious) {
        controller.onActionPrevious(forcePrevious);
    }

    public void onActionSeekTo(int positionMs) {
        controller.onActionSeekTo(positionMs);
    }

    public void onActionStopImpl(Object endReason) {
        controller.onActionStop();
    }

    public void onActionTogglePlayback() {
        controller.onActionTogglePlayback();
    }

    public void onActionWifiQualityChanged() {
    }

    public void onActivatedImpl(int positionMs, Object previousPlayback) {
        controller.onActivated(positionMs, previousPlayback);
    }

    public void onDeactivated() {
        controller.onDeactivated();
    }

    public void onServicePreEnterForeground() {
    }

    public void onServicePreLeaveForeground() {
    }

    public void onTaskRemoved() {
        controller.onTaskRemoved();
    }
}
