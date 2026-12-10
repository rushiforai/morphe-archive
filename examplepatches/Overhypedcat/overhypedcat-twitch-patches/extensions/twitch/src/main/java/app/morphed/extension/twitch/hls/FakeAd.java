package app.morphed.extension.twitch.hls;

/**
 * Turns the newest segments of a live media playlist into a stitched ad, the way Twitch marks one:
 * a stitched-ad DATERANGE and segments that are not titled "live". Only for testing the ad blocker
 * on a device when Twitch serves no ads (see StreamAdsPatch, debug.twitchmorphed.fake_ad).
 */
public final class FakeAd {
    /** The ad's announced length: the cover counts down to its end. */
    static final int SECONDS = 30;

    /** The ad's marker, starting at startDate (as the playlist writes times), SECONDS long. */
    static String marker(String startDate) {
        return "#EXT-X-DATERANGE:ID=\"stitched-ad-test\",CLASS=\"twitch-stitched-ad\",START-DATE=\"" + startDate
                + "\",DURATION=" + SECONDS + ",X-TV-TWITCH-AD-POD-LENGTH=\"1\"";
    }

    private FakeAd() {
    }

    /** {@code text} with its last {@code count} segments made ads; unchanged if it has no live segments. */
    public static String inject(String text, int count) {
        String[] lines = Lines.of(text);
        int live = 0;
        for (String line : lines) {
            if (line.startsWith("#EXTINF") && line.contains(",live")) live++;
        }
        if (live == 0 || count <= 0) return text;

        int toConvert = Math.min(count, live);
        int firstConverted = live - toConvert;
        // (the ad starts where its first segment does: a time the marker can count from)
        String startDate = "2026-01-01T00:00:00.000Z";
        String time = null;
        int counted = 0;
        for (String line : lines) {
            if (line.startsWith("#EXT-X-PROGRAM-DATE-TIME:")) time = line.substring("#EXT-X-PROGRAM-DATE-TIME:".length());
            if (line.startsWith("#EXTINF") && line.contains(",live") && counted++ == firstConverted) {
                if (time != null) startDate = time;
                break;
            }
            if (line.startsWith("#EXTINF")) time = null;
        }
        StringBuilder out = new StringBuilder(text.length() + 256);
        boolean markerAdded = false;
        int seen = 0;
        for (String line : lines) {
            boolean segmentTag = line.startsWith("#EXTINF") || line.startsWith("#EXT-X-PROGRAM-DATE-TIME");
            if (!markerAdded && segmentTag) {
                out.append(marker(startDate)).append('\n');
                markerAdded = true;
            }
            if (line.startsWith("#EXTINF") && line.contains(",live")) {
                if (seen++ >= firstConverted) line = line.replace(",live", ",Amazon|test-ad");
            }
            out.append(line).append('\n');
        }
        return out.toString();
    }
}
