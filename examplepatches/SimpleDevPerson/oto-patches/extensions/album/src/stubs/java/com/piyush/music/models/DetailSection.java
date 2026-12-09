package com.piyush.music.models;

import kotlin.jvm.internal.DefaultConstructorMarker;

public abstract class DetailSection {
    public DetailSection(SectionType type, DefaultConstructorMarker marker) {}

    public static final class SongSection extends DetailSection {
        public SongSection(Song song) { super(null, null); }
        public Song getSong() { throw new UnsupportedOperationException(); }
    }
}
