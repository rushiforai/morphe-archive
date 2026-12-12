import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.EntrySnapshot;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionSnapshot;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState;
import app.morphe.extension.shared.patches.toolkit.ExportText;
import app.morphe.extension.shared.patches.toolkit.NetworkErrors;
import app.morphe.extension.shared.patches.toolkit.NotificationText;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;

import java.io.EOFException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.net.ssl.SSLHandshakeException;

public final class ExportTextTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static SessionSnapshot snapshot(SessionState state, boolean cloud, String note, int total, int pending,
                                            int active, int done, int failed, int trashed, double speed, long eta,
                                            List<EntrySnapshot> activeEntries) {
        return new SessionSnapshot(state, cloud, note, total, pending, active, done, failed, trashed,
                2_097_152L, 4_194_304L, speed, eta, activeEntries);
    }

    private static EntrySnapshot downloading(String name, long done, long total) {
        MediaItem item = new MediaItem("dk" + name, "mk", name, total, total, 0L, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
        Entry entry = new Entry(item, "dk" + name);
        entry.start();
        entry.progressed(done);
        return new EntrySnapshot(entry);
    }

    public static void main(String[] args) {
        check("0 B".equals(ExportText.formatBytes(0)) && "1023 B".equals(ExportText.formatBytes(1023)),
                "Bytes below a kilobyte are plain bytes");
        check("1 KB".equals(ExportText.formatBytes(1024)) && "1 KB".equals(ExportText.formatBytes(1536)),
                "Kilobytes are whole numbers");
        check("1.0 MB".equals(ExportText.formatBytes(1_048_576)) && "1.5 MB".equals(ExportText.formatBytes(1_572_864)),
                "Megabytes have one decimal");
        check("1.0 GB".equals(ExportText.formatBytes(1_073_741_824L))
                        && "12.5 GB".equals(ExportText.formatBytes(13_421_772_800L)),
                "Gigabytes have one decimal");

        check("".equals(ExportText.formatEta(0)) && "".equals(ExportText.formatEta(-5)), "No time left shows nothing");
        check("~45s left".equals(ExportText.formatEta(45)), "Seconds");
        check("~1m left".equals(ExportText.formatEta(60)) && "~59m left".equals(ExportText.formatEta(3599)), "Minutes");
        check("~1h 0m left".equals(ExportText.formatEta(3600)) && "~1h 2m left".equals(ExportText.formatEta(3725)),
                "Hours and minutes");

        NotificationText paused = ExportText.notification(
                snapshot(SessionState.PAUSED, true, "", 10, 4, 1, 5, 0, 0, 0.0, 0L, Collections.emptyList()));
        check("Export paused • 5 left".equals(paused.getTitle()), "Paused title: " + paused.getTitle());
        check("5 / 10 (2.0 MB / 4.0 MB)".equals(paused.getSummary()), "Summary: " + paused.getSummary());

        NotificationText noted = ExportText.notification(
                snapshot(SessionState.RUNNING, false, "Waiting on connection", 10, 4, 1, 5, 0, 0, 3.0, 0L,
                        Collections.emptyList()));
        check("Waiting on connection • 5 left".equals(noted.getTitle()), "A status note leads the title");

        NotificationText running = ExportText.notification(
                snapshot(SessionState.RUNNING, true, "", 10, 4, 1, 5, 2, 3, 2.5, 90L, Collections.emptyList()));
        check("Safe Offload • 5 left • 2.5 MB/s • 2 failed".equals(running.getTitle()), "Title: " + running.getTitle());
        check(running.getSummary().endsWith(" • ~1m left"), "Summary carries the time left: " + running.getSummary());
        check(running.getExpanded().contains("Speed: 2.5 MB/s • ~1m left")
                        && running.getExpanded().contains("Cloud freed: 3 items"),
                "Expanded text shows speed and freed items: " + running.getExpanded());
        NotificationText plain = ExportText.notification(
                snapshot(SessionState.RUNNING, false, "", 10, 4, 1, 5, 0, 0, 0.0, 0L, Collections.emptyList()));
        check(plain.getTitle().startsWith("Downloading • 5 left") && !plain.getExpanded().contains("Speed"),
                "A plain download has no speed line yet");
        check(ExportText.notification(snapshot(SessionState.RUNNING, false, "", 1, 0, 1, 0, 0, 0, 0.1, 0L,
                Collections.emptyList())).getTitle().contains("0.1 MB/s"), "0.1 MB/s is shown");
        check(!ExportText.notification(snapshot(SessionState.RUNNING, false, "", 1, 0, 1, 0, 0, 0, 0.09, 0L,
                Collections.emptyList())).getTitle().contains("MB/s"), "Below 0.1 MB/s is not shown");

        List<EntrySnapshot> many = new ArrayList<>();
        many.add(downloading("small-one.jpg", 100L, 1000L));
        many.add(downloading("big-video-with-a-rather-long-file-name.mp4", 10_485_760L, 20_971_520L));
        NotificationText withActive = ExportText.notification(
                snapshot(SessionState.RUNNING, false, "", 3, 1, 2, 0, 0, 0, 0.0, 0L, many));
        check(withActive.getExpanded().contains("• big-video-wit…ile-name.mp4 • 10.0 MB / 20.0 MB (50%)")
                        && !withActive.getExpanded().contains("small-one"),
                "Only large downloads are listed, with a shortened name: " + withActive.getExpanded());
        NotificationText single = ExportText.notification(snapshot(SessionState.RUNNING, false, "", 1, 0, 1, 0, 0, 0,
                0.0, 0L, Collections.singletonList(downloading("only.jpg", 100L, 1000L))));
        check(single.getExpanded().contains("• only.jpg • 100 B / 1000 B (10%)"),
                "A lone download is always listed: " + single.getExpanded());

        check(NetworkErrors.isTransient(new UnknownHostException("x")) && NetworkErrors.isTransient(new ConnectException())
                        && NetworkErrors.isTransient(new SocketTimeoutException()) && NetworkErrors.isTransient(new EOFException())
                        && NetworkErrors.isTransient(new SSLHandshakeException("x")),
                "Dropped-connection exceptions are transient");
        check(NetworkErrors.isTransient(new IOException("Connection reset by peer"))
                        && NetworkErrors.isTransient(new IOException("Read timed out")),
                "Dropped-connection messages are transient");
        check(NetworkErrors.isTransient(new RuntimeException("wrapped", new IOException("Broken pipe"))),
                "A transient cause deep in the chain counts");
        check(!NetworkErrors.isTransient(new FileNotFoundException("gone")) && !NetworkErrors.isTransient(null)
                        && !NetworkErrors.isTransient(new IOException("disk full")),
                "Other failures and no error are not transient");

        NotificationText offloaded = ExportText.finishedNotification(snapshot(SessionState.COMPLETED, true, "", 5,
                0, 0, 4, 1, 3, 0.0, 0L, Collections.emptyList()));
        check(offloaded.getTitle().equals("Safe Offload finished with errors")
                        && offloaded.getSummary().equals("4 exported, 3 original(s) moved to the Photos trash, 1 failed")
                        && !offloaded.getSummary().contains("freed"),
                "Finished Safe Offload names the trash, not freed storage: " + offloaded);
        NotificationText exported = ExportText.finishedNotification(snapshot(SessionState.COMPLETED, false, "", 2,
                0, 0, 2, 0, 0, 0.0, 0L, Collections.emptyList()));
        check(exported.getTitle().equals("Export complete") && exported.getSummary().equals("2 exported"),
                "Finished export: " + exported);

        System.out.println("Passed " + checks + " export text checks.");
    }
}
