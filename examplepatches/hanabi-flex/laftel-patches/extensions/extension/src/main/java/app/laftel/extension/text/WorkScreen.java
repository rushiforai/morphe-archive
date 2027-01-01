package app.laftel.extension.text;

import android.view.View;

/** The visible work detail screen (작품 상세), for features outside this package. */
public final class WorkScreen {

    /** The work's title, on one line. */
    public final String title;
    /** The share button at the top right. */
    public final View share;
    /** The ⋮ button to the right of it. */
    public final View more;

    WorkScreen(String title, View share, View more) {
        this.title = title;
        this.share = share;
        this.more = more;
    }

    /** @return the screen in root's window, or null when it is not shown or something covers its top bar. */
    public static WorkScreen find(View root) {
        return TextTargets.workScreen(root);
    }
}
