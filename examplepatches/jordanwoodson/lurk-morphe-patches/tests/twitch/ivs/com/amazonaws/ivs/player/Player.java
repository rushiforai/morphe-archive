package com.amazonaws.ivs.player;

/** Compiled against by AdPlayerProbe, never packaged: the names of the app's own player that the probe needs. */
public interface Player {
    enum State { BUFFERING, PLAYING, READY, IDLE, ENDED }

    abstract class Listener {
        public abstract void onCue(Cue cue);
        public abstract void onDurationChanged(long duration);
        public abstract void onError(PlayerException error);
        public abstract void onQualityChanged(Quality quality);
        public abstract void onRebuffering();
        public abstract void onSeekCompleted(long position);
        public abstract void onStateChanged(State state);
        public abstract void onVideoSizeChanged(int width, int height);
        public void onMetadata(String type, java.nio.ByteBuffer data) { }
    }
}
