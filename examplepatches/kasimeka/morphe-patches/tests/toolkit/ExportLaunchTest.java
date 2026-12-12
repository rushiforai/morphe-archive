import app.morphe.extension.shared.patches.toolkit.ExportPreflight;
import app.morphe.extension.shared.patches.toolkit.ExportText;
import app.morphe.extension.shared.patches.toolkit.PreflightWarning;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class ExportLaunchTest {
    private static final long MB = 1024L * 1024L;
    private static final long GB = 1024L * MB;
    private static int checks;

    private static void check(boolean ok, String m) {
        checks++;
        if (!ok) throw new AssertionError(m);
    }

    private static MediaItem item(String key, long size, long quota, String url) {
        return new MediaItem("dk-" + key, key, key + ".jpg", size, quota, 0L, url, 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
    }

    public static void main(String[] args) {
        List<MediaItem> remote = Arrays.asList(item("a", 300 * MB, 0, "https://lh3/x"), item("b", 300 * MB, 0, ""));
        List<MediaItem> local = Collections.singletonList(item("c", 10 * MB, 0, "/sdcard/c.jpg"));
        check(ExportPreflight.totalBytes(remote) == 600 * MB, "Sizes add up");
        check(ExportPreflight.needsNetwork(remote) && !ExportPreflight.needsNetwork(local), "Only https needs the network");

        check(ExportPreflight.network(false, false, true, 9 * GB) == null, "Local items never wait on the network");
        check(ExportPreflight.network(true, false, true, 9 * GB) == PreflightWarning.NoInternet.INSTANCE,
                "No connection is asked about first");
        PreflightWarning metered = ExportPreflight.network(true, true, true, 600 * MB);
        check(metered instanceof PreflightWarning.MeteredLarge && metered.message.contains("600.0 MB"),
                "A large download on mobile data is asked about: " + metered);
        check(ExportPreflight.network(true, true, true, 499 * MB) == null, "A small one on mobile data is not");
        check(ExportPreflight.network(true, true, false, 9 * GB) == null, "Nothing to ask on Wi-Fi");

        check(ExportText.finished(true, 4, 3).contains("moved 3 original(s) to the Photos trash")
                        && !ExportText.finished(true, 4, 3).contains("freed"),
                "Safe Offload's ending says where the originals went, not that space is free");
        check(ExportText.finished(false, 4, 0).equals("Exported 4 item(s) to Pictures/GooglePhotos_Export"), "Plain export");
        check(ExportText.activeDetail("a.jpg", 512 * 1024, 1024 * 1024).equals("a.jpg • 512 KB / 1.0 MB (50%)"),
                ExportText.activeDetail("a.jpg", 512 * 1024, 1024 * 1024));
        check(ExportText.activeDetail("a.jpg", 2048, 0).equals("a.jpg • 2 KB"), "No total, no percent");

        System.out.println("Passed " + checks + " export launch checks.");
    }
}
