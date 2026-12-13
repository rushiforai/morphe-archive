package e.e.a;

import java.util.Arrays;
import java.util.Objects;
import java.util.Random;

/** Host differential model against the repository HLS reference implementations. */
public final class PolicyCheck {
    private static volatile int sink;

    static boolean digits(String s) {
        int i = s.length();
        if (i == 0) return false;
        do {
            int n = s.charAt(--i) - '0';
            if (n < 0 || n >= 10) return false;
        } while (i != 0);
        return true;
    }

    static HlsBlankSegmentPolicy.Result blank(String s) {
        return s != null && !s.contains("blank/") && s.indexOf('%') < 0
                ? new HlsBlankSegmentPolicy.Result(s, 0) : HlsBlankSegmentPolicy.annotate(s);
    }

    static HlsFullSegmentPolicy.Result full(String s) {
        return s != null && !s.contains("#EXT-X-PART:")
                ? new HlsFullSegmentPolicy.Result(s, 0, 0, false) : HlsFullSegmentPolicy.normalize(s);
    }

    static void check(String s) {
        var a = HlsBlankSegmentPolicy.annotate(s);
        var b = blank(s);
        var c = HlsFullSegmentPolicy.normalize(a.playlist);
        var d = full(b.playlist);
        if (!Objects.equals(a.playlist,b.playlist) || a.added != b.added
                || !Objects.equals(c.playlist,d.playlist) || c.partsFound != d.partsFound
                || c.removedTags != d.removedTags || c.converted != d.converted)
            throw new AssertionError("Playlist mismatch");
    }

    static long time(String s, boolean fast) {
        long start = System.nanoTime();
        for (int i=0; i<500; i++) {
            var playlist = fast ? full(blank(s).playlist)
                    : HlsFullSegmentPolicy.normalize(HlsBlankSegmentPolicy.annotate(s).playlist);
            sink = playlist.playlist.length() + playlist.partsFound;
        }
        return System.nanoTime() - start;
    }

    public static void main(String[] args) {
        Random r = new Random(246);
        String[] parts = {"#EXT-X-PART:URI=x", "#EXTINF:3,", "blank/a", "a.ts",
                "https://dlive.nicovideo.jp/%62lank/audio", "#EXT-X-GAP", "", "#EXT-X-KEY:URI=y",
                "#EXT-X-PART-INF:", "#EXT-X-PRELOAD-HINT:", "bad%zz", "x/blank%2Fy"};
        check(null);
        check("");
        for (int i=0; i<5000; i++) {
            StringBuilder b = new StringBuilder("#EXTM3U\n");
            for (int n=r.nextInt(20); n>0; n--)
                b.append(parts[r.nextInt(parts.length)]).append(r.nextBoolean()?"\n":"\r\n");
            check(b.toString());
        }
        for (int i=0; i<=65535; i++) {
            String s = "012" + (char)i + "3";
            if (digits(s)!=s.matches("[0-9]+")) throw new AssertionError(i);
        }
        if (digits("") || !digits("0")) throw new AssertionError();
        String s = "#EXTM3U\n" + "#EXTINF:3,\nvideo/1.ts\n".repeat(64);
        long[] a = new long[7], b = new long[7];
        time(s,false); time(s,true);
        for(int i=0;i<7;i++){ a[i]=time(s,false); b[i]=time(s,true); }
        Arrays.sort(a); Arrays.sort(b);
        System.out.println("5002 HLS + 65538 digit checks OK, median host ns/500 plain playlists " + a[3] + " -> " + b[3]);
    }
}
