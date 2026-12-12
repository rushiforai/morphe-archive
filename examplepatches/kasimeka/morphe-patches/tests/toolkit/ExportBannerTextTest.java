import app.morphe.extension.shared.patches.toolkit.BannerLine;
import app.morphe.extension.shared.patches.toolkit.ExportBannerText;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState;

public final class ExportBannerTextTest {
    private static final long MB = 1024L * 1024L;

    public static void main(String[] args) {
        BannerLine running = ExportBannerText.lineFor(SessionState.RUNNING, 3, 5 * MB, 50 * MB);
        if (running == null || running.getCanResume()
                || !running.getText().equals("Downloading • 5.0 MB / 50.0 MB (3 left)")) {
            throw new AssertionError(String.valueOf(running));
        }
        BannerLine paused = ExportBannerText.lineFor(SessionState.PAUSED, 1, 0L, MB);
        if (paused == null || !paused.getCanResume() || !paused.getText().equals("Paused • 1 left")) {
            throw new AssertionError(String.valueOf(paused));
        }
        if (ExportBannerText.lineFor(SessionState.RUNNING, 0, MB, MB) != null) throw new AssertionError("nothing left");
        for (SessionState s : new SessionState[]{SessionState.IDLE, SessionState.CANCELLED}) {
            if (ExportBannerText.lineFor(s, 5, 0L, MB) != null) throw new AssertionError(s + " shows no banner");
        }
        BannerLine offloading = ExportBannerText.lineFor(SessionState.COMPLETED, 14000, 9 * MB, 9 * MB);
        if (offloading == null || offloading.getCanResume()
                || !offloading.getText().equals("Freeing up storage • 14000 uploading, checking or trashing")) {
            throw new AssertionError("Downloads done with offload work left is still in progress: " + offloading);
        }
        if (ExportBannerText.lineFor(SessionState.COMPLETED, 0, MB, MB) != null) throw new AssertionError("all done");
        System.out.println("Passed 8 export banner checks.");
    }
}
