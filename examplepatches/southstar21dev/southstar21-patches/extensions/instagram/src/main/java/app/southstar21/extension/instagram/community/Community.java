package app.southstar21.extension.instagram.community;

import android.app.Activity;

/** Community themes and bug reports, from outside the package: the menu's rows and the garage. */
public final class Community {
    private Community() {
    }

    /** The menu's pages for Community and bug reports, framed by {@code host}. */
    public static Pages pages(Activity activity, Host host) {
        return new Pages(activity, host);
    }

    /** The menu's Community page without the Community patch: what it is, and how to get it. */
    public static android.view.View unavailablePage(Activity activity, Runnable back) {
        return Pages.unavailable(activity, back);
    }

    /** "Share to Community" on a saved build in the garage. */
    public static void shareBuild(Activity activity, String name, String code) {
        if (!CommunityPatch.isIncluded()) return;
        Pages.sheets(activity).share(name, code);
    }

    // region Bug reports

    /** Whether reports can be sent from the app: the Community patch is in this build. */
    public static boolean canReport() {
        return CommunityPatch.isIncluded();
    }

    /**
     * Whether the menu has a Health page: the Community patch is in this build and the privacy
     * policy as it is now was agreed to.
     */
    public static boolean healthShown() {
        try {
            return CommunityPatch.isIncluded() && Api.consented();
        } catch (Throwable t) {
            return false;
        }
    }

    /** Without the Community patch: GitHub's own form for a new issue, in the browser. */
    public static void openNewIssue(Activity activity) {
        open(activity, Bugs.newIssueUrl());
    }

    /** Open bug issues on GitHub, for {@code patch} if given, in the browser. */
    public static void openKnownIssues(Activity activity, String patch) {
        open(activity, Bugs.knownUrl(patch));
    }

    /**
     * How many bug issues are open on GitHub for {@code patch}. Answers only once the privacy
     * policy is agreed to (nothing is asked of the server before that), else never.
     */
    public static void knownIssues(String patch, Api.Callback<Integer> callback) {
        if (!CommunityPatch.isIncluded() || !Api.consented()) return;
        try {
            Bugs.known(patch, (counts, error) -> {
                if (counts == null || counts.length == 0 || error != null) return;
                try {
                    callback.done(counts[0], null);
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void open(Activity activity, String url) {
        try {
            activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse(url)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable ignored) {
        }
    }

    // endregion
}
