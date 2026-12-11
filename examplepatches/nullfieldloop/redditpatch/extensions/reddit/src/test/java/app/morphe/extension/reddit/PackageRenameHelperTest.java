/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.After;
import org.junit.Test;

public class PackageRenameHelperTest {
    @After
    public void resetPackages() {
        PackageRenameHelper.ORIGINAL_PACKAGE = "com.reddit.frontpage";
        PackageRenameHelper.TARGET_PACKAGE = "com.reddit.frontpage";
    }

    @Test
    public void noOpWhenPackageNotRenamed() {
        assertEquals(
            "com.reddit.frontpage.fileprovider",
            PackageRenameHelper.rewriteAuthority("com.reddit.frontpage.fileprovider")
        );
    }

    @Test
    public void rewritesMatchingAuthorityWhenRenamed() {
        PackageRenameHelper.ORIGINAL_PACKAGE = "com.reddit.frontpage";
        PackageRenameHelper.TARGET_PACKAGE = "com.reddit.frontpage.rif";

        assertEquals(
            "com.reddit.frontpage.rif.fileprovider",
            PackageRenameHelper.rewriteAuthority("com.reddit.frontpage.fileprovider")
        );
        assertEquals(
            "com.reddit.frontpage.rif.androidx-startup",
            PackageRenameHelper.rewriteAuthority("com.reddit.frontpage.androidx-startup")
        );
    }

    @Test
    public void leavesUnrelatedAuthoritiesAndNullsUntouched() {
        PackageRenameHelper.ORIGINAL_PACKAGE = "com.reddit.frontpage";
        PackageRenameHelper.TARGET_PACKAGE = "com.reddit.frontpage.rif";

        assertEquals(
            "com.google.android.gms.fonts",
            PackageRenameHelper.rewriteAuthority("com.google.android.gms.fonts")
        );
        assertEquals(
            "com.reddit.frontpage",
            PackageRenameHelper.rewriteAuthority("com.reddit.frontpage")
        );
        assertNull(PackageRenameHelper.rewriteAuthority(null));
    }
}
