package oto.online;

final class OnlineTrack {
    // Oto persists positive song IDs. Leave bits 58–61 free for the priority queue's flags.
    private static final long ONLINE_ID = 1L << 57;
    private static final long BASE_MASK = (ONLINE_ID << 1) - 1;
    final String title;
    final String artist;
    final long seconds;
    final String youtubeUrl;
    final String artwork;

    OnlineTrack(String title, String artist, long seconds, String youtubeUrl, String artwork) {
        this.title = title;
        this.artist = artist;
        this.seconds = seconds;
        this.youtubeUrl = youtubeUrl;
        this.artwork = artwork;
    }

    static long stableId(String video) {
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < video.length(); i++) hash = (hash ^ video.charAt(i)) * 0x100000001b3L;
        return ONLINE_ID | (hash & (ONLINE_ID - 1));
    }

    static boolean hasOnlineId(long id) { return id > 0 && (id & ONLINE_ID) != 0; }

    static long baseId(long id) { return id & BASE_MASK; }
}
