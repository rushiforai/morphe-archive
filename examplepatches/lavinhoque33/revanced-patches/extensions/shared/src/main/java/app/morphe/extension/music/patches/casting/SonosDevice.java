/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4891
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.casting;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** A Sonos speaker or other UPnP renderer. The UDN comes from the device description. */
record SonosDevice(String ip, String name, String udn, String modelName,
                   String avTransportControlUrl, String renderingControlUrl) implements Speaker {
    @Override
    public String id() {
        return udn;
    }

    @Override
    public String description() {
        return modelName.isEmpty() ? ip : modelName + " · " + ip;
    }

    @Override
    public boolean loadsEachTrack() {
        return true;
    }

    @Override
    public void playStream(String streamUrl, @Nullable TrackInfo track) {
        SonosSoapClient.playStream(this, streamUrl, track);
    }

    @Override
    public void stop() {
        SonosSoapClient.stop(this);
    }

    @Override
    public void setVolume(int volume) {
        SonosSoapClient.setVolume(this, volume);
    }

    @Nullable
    @Override
    public Integer getVolume() {
        return SonosSoapClient.getVolume(this);
    }

    @Override
    public Source getSource(String streamUrl) {
        String sourceUri = SonosSoapClient.getSourceUri(this);
        if (sourceUri == null || sourceUri.isEmpty()) {
            return Source.NONE;
        }
        return streamUrl.equals(sourceUri) || LocalStreamServer.ownsStreamUrl(sourceUri)
                ? Source.STREAM : Source.OTHER;
    }

    @Override
    public boolean isStopped() {
        String state = SonosSoapClient.getTransportState(this);
        return "STOPPED".equals(state) || "NO_MEDIA_PRESENT".equals(state);
    }

    @Nullable
    @Override
    public Double getPlayedSeconds() {
        return SonosSoapClient.getPlayedSeconds(this);
    }

    @NonNull
    @Override
    public String toString() {
        return name + " (" + ip + ")";
    }
}
