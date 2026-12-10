package oto.online;

final class OnlineTrack {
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
        return (hash | Long.MIN_VALUE) & ~1L;
    }
}
