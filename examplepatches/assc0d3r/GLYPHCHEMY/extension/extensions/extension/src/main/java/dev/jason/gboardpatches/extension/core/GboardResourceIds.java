package dev.jason.gboardpatches.extension.core;

import android.content.Context;
import android.content.res.Resources;

import dev.jason.gboardpatches.extension.packagerename.GboardPackageIdentity;

/**
 * Resource lookups by name that survive Change package name.
 *
 * <p>{@code getIdentifier}'s package argument is matched against the <em>resource table's</em>
 * package name, not the manifest's, and those two are not the same on a build made with Change
 * package name: that patch rewrites {@code AndroidManifest.xml} while {@code resources.arsc} stays
 * {@code com.google.android.inputmethod.latin}. Asking only with {@code getPackageName()} then
 * requests a package the table does not contain, and a miss answers 0 — an icon that resolves to
 * nothing on exactly the installs that renamed Gboard to keep it beside the stock copy.
 *
 * <p>So every caller asks the app's own name first and the table's name second; the second ask
 * costs nothing when the first succeeds. One copy of that rule, so its call sites cannot drift.
 *
 * <p>{@link dev.jason.gboardpatches.extension.clipboard.header.GboardClipboardHeaderLayout} is
 * deliberately not one of them: it starts from an id it has already resolved and reads the package
 * off the table with {@code getResourcePackageName}, which assumes nothing in the first place.
 */
public final class GboardResourceIds {

    private GboardResourceIds() {
    }

    /** The id of {@code type/name} in {@code context}'s own app, or 0 when the build lacks it. */
    public static int byName(Context context, String type, String name) {
        if (context == null) {
            return 0;
        }
        return byName(context.getResources(), context.getPackageName(), type, name);
    }

    /**
     * The id of {@code type/name} in {@code resources}, asked under {@code packageName} first and
     * under the name the table was built with second, or 0 when neither resolves.
     *
     * <p>This overload is for callers that already hold Gboard's resources — the second-toolbar
     * editor is handed them rather than reading them off a context, and they may not be the ones
     * {@code context.getResources()} returns.
     */
    public static int byName(Resources resources, String packageName, String type, String name) {
        if (resources == null || type == null || name == null || name.isEmpty()) {
            return 0;
        }
        int id = resources.getIdentifier(name, type, packageName);
        if (id != 0) {
            return id;
        }
        if (GboardPackageIdentity.OFFICIAL_PACKAGE.equals(packageName)) {
            return 0;
        }
        return resources.getIdentifier(name, type, GboardPackageIdentity.OFFICIAL_PACKAGE);
    }
}
