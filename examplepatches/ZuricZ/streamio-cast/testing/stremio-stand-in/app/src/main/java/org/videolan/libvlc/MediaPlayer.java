package org.videolan.libvlc;

import android.widget.VideoView;

import org.videolan.libvlc.interfaces.IMedia;

/**
 * Stub of libVLC's MediaPlayer, playing through a VideoView. The methods named native... and
 * getTime and pause are native in libVLC, so the app's R8 build keeps their names; the patch hooks
 * their call sites and the extension calls them. Here they are plain Java.
 */
public class MediaPlayer {
    private final VideoView view;

    public MediaPlayer(VideoView view) {
        this.view = view;
    }

    /** Like libVLC's MediaPlayer(IMedia), only to test the hook; it has no view. */
    public MediaPlayer(IMedia media) {
        this.view = null;
        nativeNewFromMedia(media, null);
    }

    public void setMedia(IMedia media) {
        nativeSetMedia(media);
    }

    public void play() {
        nativePlay();
    }

    public void stop() {
        nativeStop();
    }

    public void release() {
        nativeRelease();
    }

    public long getTime() {
        return view == null ? 0 : view.getCurrentPosition();
    }

    public void pause() {
        if (view != null) view.pause();
    }

    public long nativeSetTime(long time, boolean fast) {
        if (view != null) view.seekTo((int) time);
        return time;
    }

    private void nativeNewFromMedia(IMedia media, Object window) {
    }

    private void nativeSetMedia(IMedia media) {
        if (view != null) view.setVideoURI(((Media) media).getUri());
    }

    private void nativePlay() {
        if (view != null) view.start();
    }

    private void nativeStop() {
        if (view != null) view.stopPlayback();
    }

    private void nativeRelease() {
        nativeStop();
    }
}
