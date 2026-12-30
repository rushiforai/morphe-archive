package app.southstar21.extension.shared.community;

import android.app.Activity;
import android.util.Log;

/**
 * Bug reports and suggestions, as the menu opens them: the notice and the privacy policy until they're
 * agreed to (or what changed, if an older policy was), then the page asked for.
 */
public final class Reports {
    /** The page with your reports, where the menu has no name of its own for it. */
    public static final String TITLE = "Your reports",
            LINE = "What you reported and suggested, and where it got to on GitHub.";

    private final Sheets sheets;
    private final BugPages pages;

    /** {@code title} and {@code line} are the top of the page with your reports. */
    public Reports(Activity activity, Host host, String title, String line) {
        this(new Ui(activity), host, null, title, line);
    }

    Reports(Ui ui, Host host, Sheets sheets, String title, String line) {
        this.sheets = sheets != null ? sheets : new Sheets(ui, host::refresh);
        this.pages = new BugPages(ui, host, this.sheets, title, line);
    }

    /** Your reports, and what's open on GitHub. */
    public void open() {
        agreed(Kind.BUG, pages::openReports);
    }

    /** A new report about {@code patch}, or one still to be chosen (null). */
    public void reportBug(String patch) {
        agreed(Kind.BUG, () -> pages.openForm(Kind.BUG, patch, false));
    }

    /** A new suggestion. */
    public void suggest() {
        agreed(Kind.SUGGESTION, () -> pages.openForm(Kind.SUGGESTION, null, false));
    }

    /** After a crash: a new report about it, about {@code patch} if it points at one. */
    public void reportCrash(String patch) {
        agreed(Kind.BUG, () -> pages.openCrashForm(patch));
    }

    void reset() {
        pages.reset();
    }

    private void agreed(Kind kind, Runnable open) {
        if (!CommunityPatch.isIncluded()) return;
        try {
            if (Api.consented()) open.run();
            else sheets.agreeReports(kind, open);
        } catch (Throwable t) {
            Log.e(CommunityApp.get().logTag(), "Reports failed to open", t);
        }
    }
}
