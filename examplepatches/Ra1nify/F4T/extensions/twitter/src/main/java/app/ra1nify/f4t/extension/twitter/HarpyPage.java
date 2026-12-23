package app.ra1nify.f4t.extension.twitter;

import android.content.Intent;
import android.view.View;

import java.util.Collections;
import java.util.List;

/** One navigable surface inside the Harpy shell. */
interface HarpyPage {

    View onCreateView();

    /** Top actions for this page, rendered inline or in the floating action menu. */
    default List<PageAction> pageActions() {
        return Collections.emptyList();
    }

    default String pageActionsOwnerTag() {
        return "";
    }

    default boolean pageActionsBadgeVisible() {
        return false;
    }

    /** Host switched between inline top actions and the floating action button. */
    default void onTopActionsModeChanged(boolean floating) {
    }

    /** Called when the shell window size class/tier or layout mode changes. */
    default void onWindowSizeChanged(HarpyLayout layout) {
    }

    /**
     * True when this primary page can keep its list visible while a tweet detail is
     * shown in the tablet right-hand detail column.
     */
    default boolean supportsDetail() {
        return false;
    }

    /** Highlights the left-column card matching the currently open detail root. */
    default void setSelectedDetailTweetId(long tweetId) {
    }

    default void onShow() {
    }

    default void onHide() {
    }

    default boolean onBackPressed() {
        return false;
    }

    default void onThemeChanged(HarpyTheme theme) {
    }

    default void onFilterStateChanged() {
    }

    default void onDestroy() {
    }

    default void onActivityResult(int requestCode, int resultCode, Intent data) {
    }

    default void onRequestPermissionsResult(int requestCode, String[] permissions,
                                            int[] grantResults) {
    }
}
