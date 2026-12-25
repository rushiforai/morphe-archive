// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.ultra;

import app.edbfi.behaviour.app.AppMethod;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * A method that asks for Sync Ultra where the app talks to Sync's servers about it, or picks where tags are kept. The
 * patches make Ultra's check pass for everyone, so these ask the purchase check instead, which keeps meaning "bought".
 * A site left out would contact Sync's servers or hide the user's own tags. The backup screen's check for a cloud backup
 * asks for Ultra too, but isn't here: the patches empty it.
 */
public final class PurchaseSite {
    public static final List<PurchaseSite> ALL = Collections.unmodifiableList(Arrays.asList(
            // Each start: sends the Reddit username, SIM country, FCM token and installer to Sync ("hmmm").
            new PurchaseSite(1, AppMethod.from("BaseActivity.java",
                    "Lcom/laurencedawson/reddit_sync/ui/activities/BaseActivity;->onCreate(Landroid/os/Bundle;)V", ".AO-")),
            // Ultra tags live under other keys, filled from Sync's servers: the user's own tags would disappear.
            new PurchaseSite(1, AppMethod.from("NewUserTagManager.java", "Ld8/m;->r()Ljava/lang/String;", "###USER_TAG_ULTRA###")),
            new PurchaseSite(1, AppMethod.from("NewUserTagManager.java", "Ld8/m;->s()Ljava/lang/String;", "user_tags_ultra")),
            // Fetching tags and paints from Sync, from Force refresh and from Sync's push messages.
            new PurchaseSite(1, AppMethod.from("UltraGrabTagsJob.java",
                    "Lcom/laurencedawson/reddit_sync/ultra/jobs/UltraGrabTagsJob;->m()V", " scheduling")),
            new PurchaseSite(1, AppMethod.from("UltraGrabPaintsJob.java",
                    "Lcom/laurencedawson/reddit_sync/ultra/jobs/UltraGrabPaintsJob;->m()V", " scheduling")),
            // Force refresh and Import local (which only uploads) in the tags sheet.
            new PurchaseSite(2, AppMethod.from("UltraManageTagSelectionBottomSheet.java",
                    "Lka/e;->m0(Landroid/view/View;)V", "Force refresh", "Import local (")),
            // Clear all sends the account's username to Sync to clear its copy.
            new PurchaseSite(1, AppMethod.from("UltraManageTagSelectionBottomSheet.java",
                    "Lka/e;->B4(Landroid/view/MenuItem;Landroid/view/MenuItem;Landroid/view/MenuItem;Ljava/util/HashSet;Landroid/view/MenuItem;)Z",
                    "TODO", "Refreshing")),
            new PurchaseSite(1, AppMethod.from("UltraManagePaintSelectionBottomSheet.java",
                    "Lja/e;->B4(Landroid/view/MenuItem;Landroid/view/MenuItem;Landroid/view/MenuItem;Ljava/util/HashSet;Landroid/view/MenuItem;)Z",
                    "TODO", "Refreshing"))));

    /** How many times the method asks for Ultra. */
    public final int checks;
    public final AppMethod method;

    private PurchaseSite(int checks, AppMethod method) {
        this.checks = checks;
        this.method = method;
    }
}
