package io.github.sabopura.violatv.ads;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A stream's master playlist from Twitch (HLS): its renditions, each a media playlist's address. */
final class Master {
    private static final Pattern VIDEO = Pattern.compile("VIDEO=\"([^\"]*)\"");
    private static final Pattern RESOLUTION = Pattern.compile("RESOLUTION=\\d+x(\\d+)");
    private static final Pattern BANDWIDTH = Pattern.compile("BANDWIDTH=(\\d+)");
    private static final Pattern CODECS = Pattern.compile("CODECS=\"([^\"]*)\"");

    /** A rendition: its media playlist, its name across sessions (such as "chunked" or "720p60"), its height, bit rate and video codec family. */
    static final class Variant {
        final String url;
        final String video;
        final int height;
        final long bandwidth;
        final String codec;

        Variant(String url, String video, int height, long bandwidth, String codec) {
            this.url = url;
            this.video = video;
            this.height = height;
            this.bandwidth = bandwidth;
            this.codec = codec == null ? "" : codec;
        }

        boolean audioOnly() {
            return "audio_only".equals(video);
        }
    }

    final List<Variant> variants = new ArrayList<>();

    private Master() {
    }

    static Master read(String text) {
        Master master = new Master();
        String info = null;
        for (String line : text.split("\r?\n")) {
            if (line.startsWith("#EXT-X-STREAM-INF:")) {
                info = line;
            } else if (info != null && !line.isEmpty() && !line.startsWith("#")) {
                try {
                    master.variants.add(new Variant(line.trim(), group(VIDEO, info, ""), Integer.parseInt(group(RESOLUTION, info, "0")),
                            Long.parseLong(group(BANDWIDTH, info, "0")), videoCodec(group(CODECS, info, ""))));
                } catch (NumberFormatException invalidVariant) {
                    // A bad resolution or bandwidth belongs to this rendition alone.
                }
                info = null;
            }
        }
        return master;
    }

    static Master fromProxy(String text, String url) {
        Master master = read(text);
        for (int i = master.variants.size() - 1; i >= 0; i--) {
            Variant v = master.variants.get(i);
            String resolved = PlaylistProxy.variantUrl(v.url, url);
            if (resolved == null) master.variants.remove(i);
            else if (!resolved.equals(v.url)) master.variants.set(i, new Variant(resolved, v.video, v.height, v.bandwidth, v.codec));
        }
        return master;
    }

    /** Normalized video codec family ("avc1", "hevc", "av01", or "") from a CODECS attribute list. */
    static String videoCodec(String codecs) {
        for (String raw : codecs.split(",")) {
            String token = raw.trim().toLowerCase(Locale.ROOT);
            if (token.startsWith("avc1") || token.startsWith("avc3")) return "avc1";
            if (token.startsWith("hvc1") || token.startsWith("hev1")) return "hevc";
            if (token.startsWith("av01")) return "av01";
        }
        return "";
    }

    static boolean sameCodec(String a, String b) {
        return a.isEmpty() || b.isEmpty() || a.equals(b);
    }

    private static String group(Pattern pattern, String text, String otherwise) {
        Matcher found = pattern.matcher(text);
        return found.find() ? found.group(1) : otherwise;
    }

    /** The rendition most like [wanted]: compatible video codec first, then same name or nearest height (higher bit rate on a tie). */
    Variant like(Variant wanted) {
        Variant compatible = pick(wanted, true);
        return compatible != null ? compatible : pick(wanted, false);
    }

    private Variant pick(Variant wanted, boolean matchCodec) {
        Variant best = null;
        for (Variant variant : variants) {
            if (variant.audioOnly() != wanted.audioOnly()) continue;
            if (matchCodec && !sameCodec(wanted.codec, variant.codec)) continue;
            if (!wanted.video.isEmpty() && variant.video.equals(wanted.video)) return variant;
            if (variant.height == 0) continue;
            if (best == null) {
                best = variant;
                continue;
            }
            int distance = Math.abs(variant.height - wanted.height), bestDistance = Math.abs(best.height - wanted.height);
            if (distance < bestDistance || (distance == bestDistance && variant.bandwidth > best.bandwidth)) best = variant;
        }
        return best;
    }
}
