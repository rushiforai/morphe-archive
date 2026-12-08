package com.sauzask.nicoid;

/** Host fixture for the Cast sender fields that own ephemeral options. */
@SuppressWarnings("unused")
public final class NicoidChormecastSenderService {
    private String t;
    private String castTransferId;
    private int castTransferQuality;
    private int castTransferComments;

    public void set(String video, String transferredVideo, int quality, int comments) {
        t = video;
        castTransferId = transferredVideo;
        castTransferQuality = quality;
        castTransferComments = comments;
    }
}
