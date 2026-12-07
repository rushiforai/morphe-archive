package com.amazonaws.ivs.player;

/** Compile-time stub of the player interface of the app (Amazon IVS). Only the methods used are listed. */
public interface Player {
    enum State {
        BUFFERING,
        PLAYING,
        READY,
        IDLE,
        ENDED
    }

    long getBufferedPosition();

    long getLiveLatency();

    float getPlaybackRate();

    long getPosition();

    State getState();

    boolean isMuted();

    void setPlaybackRate(float rate);
}
