package com.twitchrn.player;

/** A stand-in for the React Native player's playback, with the private fields the extension reads by reflection. */
public class PlaybackSlot {
    private final Object playerCustody;
    private final Object edge;
    public boolean ownsAdState;
    public Runnable lastSourceFence;
    public String loadedUrl;

    public PlaybackSlot(Object playerCustody, Object edge) {
        this.playerCustody = playerCustody;
        this.edge = edge;
    }

    public PlaybackSlot(Object playerCustody, Object edge, String loadedUrl) {
        this.playerCustody = playerCustody;
        this.edge = edge;
        this.loadedUrl = loadedUrl;
    }
}
