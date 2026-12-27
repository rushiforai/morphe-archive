package e.e.a;

import java.net.URL;

/** Local manifest fixtures only: no sender, network, cookies, credentials or receiver. */
final class CastPlaylistFixture {
    private static void check(boolean ok, String label) { if (!ok) throw new AssertionError(label); }
    public static void main(String[] ignored) throws Exception {
        String raw = "https://media.example.invalid/channel/playlist.m3u8";
        URL base = new URL(raw);
        CastHls first = new CastHls("");
        String master = first.rewrite(base, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=2000\n720/index.m3u8\n");
        String variant = master.split("\n")[2];
        check(first.lookup(variant).toExternalForm().equals("https://media.example.invalid/channel/720/index.m3u8"),"relative variant");
        check(variant.equals(first.route(first.lookup(variant))),"stable route for repeated request");
        String media = first.rewrite(first.lookup(variant),
            "#EXTM3U\n#EXT-X-MAP:URI=\"init.mp4\"\n#EXTINF:6,\nchunk001.m4s\n#EXT-X-BYTERANGE:4096@8192\nchunk002.m4s\n#EXT-X-ENDLIST\n");
        String[] rows = media.split("\n");
        String init = rows[1].split("\"")[1];
        check(first.lookup(init).getPath().endsWith("/720/init.mp4"),"initialization route");
        check("#EXTINF:6,".equals(rows[2]),"media duration");
        check(first.lookup(rows[3]).getPath().endsWith("/720/chunk001.m4s"),"first segment");
        check("#EXT-X-BYTERANGE:4096@8192".equals(rows[4]),"seek byte range");
        check(first.lookup(rows[5]).getPath().endsWith("/720/chunk002.m4s"),"second segment");
        check("#EXT-X-ENDLIST".equals(rows[6]),"VOD boundary");
        CastHls second = new CastHls("");
        check(second.lookup(variant)==null,"session isolation");
        first.clear();
        check(first.lookup(variant)==null && first.lookup(init)==null,"route cleanup");
        System.out.println("10/10 emitted HLS playlist mapping checks (network-free)");
    }
}
