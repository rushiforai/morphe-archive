package io.github.sabopura.violatv.ads;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A stream's master playlist from Twitch (HLS): its renditions, each a media playlist's address. */
final class Master {
    private static final Pattern VIDEO = Pattern.compile("VIDEO=\"([^\"]*)\"");
    private static final Pattern RESOLUTION = Pattern.compile("RESOLUTION=\\d+x(\\d+)");
    private static final Pattern BANDWIDTH = Pattern.compile("BANDWIDTH=(\\d+)");

    /** A rendition: its media playlist, its name across sessions (such as "chunked" or "720p60"), its height and bit rate. */
    static final class Variant {
        final String url;
        final String video;
        final int height;
        final long bandwidth;

        Variant(String url, String video, int height, long bandwidth) {
            this.url = url;
            this.video = video;
            this.height = height;
            this.bandwidth = bandwidth;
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
                master.variants.add(new Variant(line.trim(), group(VIDEO, info, ""), Integer.parseInt(group(RESOLUTION, info, "0")),
                        Long.parseLong(group(BANDWIDTH, info, "0"))));
                info = null;
            }
        }
        return master;
    }

    private static String group(Pattern pattern, String text, String otherwise) {
        Matcher found = pattern.matcher(text);
        return found.find() ? found.group(1) : otherwise;
    }

    /** The rendition most like [wanted]: the same one by name, else the nearest height, the higher bit rate on a tie. */
    Variant like(Variant wanted) {
        Variant best = null;
        for (Variant variant : variants) {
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
