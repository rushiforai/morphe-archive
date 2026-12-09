package com.piyush.music.models;

public abstract class Song {
    public abstract long getId();
    public abstract String getTitle();
    public abstract String getArtistName();
    public abstract int getTrackNumber();
    public abstract int getDiscNumber();
    public abstract int getTrackTotal();
    public abstract int getYear();
    public abstract long getDuration();
    public abstract boolean isDeleted();
}
