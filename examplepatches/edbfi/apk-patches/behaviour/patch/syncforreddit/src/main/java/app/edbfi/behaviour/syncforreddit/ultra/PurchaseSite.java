// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.ultra;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * A method that asks for Sync Ultra where the app talks to Sync's servers about it, or picks where tags are kept. The
 * patches make Ultra's check pass for everyone, so these ask the purchase check instead, which keeps meaning "bought".
 * A site left out would contact Sync's servers or hide the user's own tags. The backup screen's check for a cloud backup
 * asks for Ultra too, but isn't here: the patches empty it. Each site is the one method, of the class compiled from its
 * source file, that holds all its literals.
 */
public final class PurchaseSite {
    public static final List<PurchaseSite> ALL = Collections.unmodifiableList(Arrays.asList(
            // Each start: sends the Reddit username, SIM country, FCM token and installer to Sync ("hmmm").
            new PurchaseSite(1, "BaseActivity.java", ".AO-"),
            // Ultra tags live under other keys, filled from Sync's servers: the user's own tags would disappear.
            new PurchaseSite(1, "NewUserTagManager.java", "###USER_TAG_ULTRA###"),
            new PurchaseSite(1, "NewUserTagManager.java", "user_tags_ultra"),
            // Fetching tags and paints from Sync, from Force refresh and from Sync's push messages.
            new PurchaseSite(1, "UltraGrabTagsJob.java", " scheduling"),
            new PurchaseSite(1, "UltraGrabPaintsJob.java", " scheduling"),
            // Force refresh and Import local (which only uploads) in the tags sheet.
            new PurchaseSite(2, "UltraManageTagSelectionBottomSheet.java", "Force refresh", "Import local ("),
            // Clear all sends the account's username to Sync to clear its copy.
            new PurchaseSite(1, "UltraManageTagSelectionBottomSheet.java", "TODO", "Refreshing"),
            new PurchaseSite(1, "UltraManagePaintSelectionBottomSheet.java", "TODO", "Refreshing")));

    /** How many times the method asks for Ultra. */
    public final int checks;
    public final String sourceFile;
    public final List<String> literals;

    private PurchaseSite(int checks, String sourceFile, String... literals) {
        this.checks = checks;
        this.sourceFile = sourceFile;
        this.literals = Collections.unmodifiableList(Arrays.asList(literals));
    }
}
