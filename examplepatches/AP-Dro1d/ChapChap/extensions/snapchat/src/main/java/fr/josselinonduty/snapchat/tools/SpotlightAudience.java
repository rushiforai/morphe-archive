package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;

/**
 * CC04 Spotlight audience check: before the final Post action in a manual Auto Spotlight run,
 * show destination, Share-to-Story state and caption. Cancel returns to the editor without posting
 * or consuming the media. Preview dialog exposes the same summary interactively.
 */
public final class SpotlightAudience {
    private SpotlightAudience() {}

    public static String summary(String caption) {
        String cap = caption == null ? "" : caption.trim();
        String shown = cap.isEmpty() ? "(empty caption)" : cap;
        return "Destinations: Spotlight\n"
                + "Share to Story: OFF (enforced before posting)\n"
                + "Caption (" + cap.length() + " chars): " + shown;
    }

    public static boolean shouldReview(boolean manualRun, boolean prefEnabled) {
        return manualRun && prefEnabled;
    }

    public static boolean confirmBeforePost(Context app, String caption) {
        Activity a = null;
        try { a = ModOverlay.getResumedActivity(); } catch (Throwable ignored) {}
        if (a == null) {
            try { a = ModOverlay.getCurrentActivity(); } catch (Throwable ignored) {}
        }
        if (a == null) return false;
        final Activity host = a;
        final CountDownLatch latch = new CountDownLatch(1);
        final boolean[] approved = {false};
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                new AlertDialog.Builder(host, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle(Loc.t("Spotlight audience check"))
                        .setMessage(summary(caption))
                        .setPositiveButton(Loc.t("Post now"), (d, w) -> {
                            approved[0] = true;
                            latch.countDown();
                        })
                        .setNegativeButton(Loc.t("Cancel (back to editor)"), (d, w) -> {
                            approved[0] = false;
                            latch.countDown();
                        })
                        .setCancelable(false)
                        .setOnCancelListener(d -> {
                            approved[0] = false;
                            latch.countDown();
                        })
                        .show();
            } catch (Throwable t) {
                approved[0] = false;
                latch.countDown();
            }
        });
        try {
            if (!latch.await(180L, TimeUnit.SECONDS)) return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
        return approved[0];
    }

    public static void showPreview(Activity a, String caption) {
        if (a == null) return;
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Spotlight audience check"))
                .setMessage(summary(caption) + Loc.t("\n\nCancel/Back returns to the editor with the same media. Nothing is posted by this check."))
                .setPositiveButton(Loc.t("Looks good"), null)
                .setNegativeButton(Loc.t("Back to editor"), null)
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            String sum = summary("Trending video caption #spotlight");
            boolean fields = sum.contains("Destinations: Spotlight") && sum.contains("Share to Story: OFF")
                    && sum.contains("Caption (33 chars): Trending video caption #spotlight");
            sb.append((fields ? "PASS " : "FAIL ") + "audience_summary_fields\n");
            if (fields) pass++; else fail++;

            String empty = summary("   ");
            boolean emptyOk = empty.contains("(empty caption)") && empty.contains("Caption (0 chars)");
            sb.append((emptyOk ? "PASS " : "FAIL ") + "audience_empty_caption\n");
            if (emptyOk) pass++; else fail++;

            boolean gate = shouldReview(true, true) && !shouldReview(true, false)
                    && !shouldReview(false, true) && !shouldReview(false, false);
            sb.append((gate ? "PASS " : "FAIL ") + "audience_review_gate_manual_only\n");
            if (gate) pass++; else fail++;

            boolean prefStable = Prefs.BC_SPOTLIGHT_AUDIENCE_CHECK.equals("bc_spotlight_audience_check");
            sb.append((prefStable ? "PASS " : "FAIL ") + "audience_pref_key_stable\n");
            if (prefStable) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL audience_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
