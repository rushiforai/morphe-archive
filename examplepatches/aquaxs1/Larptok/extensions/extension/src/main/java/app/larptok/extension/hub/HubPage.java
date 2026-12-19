package app.larptok.extension.hub;

import android.content.Intent;
import android.view.View;

/** One screen inside {@link LarptokHubActivity}: the activity draws the title bar and notice. */
abstract class HubPage {
    final LarptokHubActivity activity;
    final Ui ui;

    HubPage(LarptokHubActivity activity, Ui ui) {
        this.activity = activity;
        this.ui = ui;
    }

    abstract String title();

    /** The scrollable middle of the page. */
    abstract View content();

    /** Optional buttons pinned above the notice, or null. */
    View actions() {
        return null;
    }

    void onResume() {
    }

    void onDestroy() {
    }

    void onActivityResult(int requestCode, int resultCode, Intent data) {
    }
}
