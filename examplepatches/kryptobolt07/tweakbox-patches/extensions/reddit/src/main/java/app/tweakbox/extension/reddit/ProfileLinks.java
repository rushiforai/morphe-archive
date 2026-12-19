package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

/**
 * A profile's own posts live in its {@code u_} community. Reddit's website treats {@code r/u_name} as the profile
 * {@code u/name}, but the app's community route opens an empty community page for it. Every community route passes
 * through here first; a profile community opens Reddit's own profile screen through Reddit's own link handling, so
 * Back returns to the screen the tap came from.
 */
public final class ProfileLinks {
    private ProfileLinks() {}

    /** True when {@code community} named a profile and its profile screen was opened in place of the community. */
    public static boolean openProfile(Context context, String community) {
        String owner = owner(community);
        if (context == null || owner == null) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.reddit.com/user/" + owner))
                    .setPackage(context.getPackageName());
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (RuntimeException failed) {
            Log.w("TweakboxRecover", "Profile link unavailable (" + failed.getClass().getSimpleName() + ")");
            return false;
        }
    }

    /** The username a community route names, or null for a real community. Accepts {@code u_name} and {@code r/u_name}. */
    static String owner(String community) {
        if (community == null) return null;
        String name = community.startsWith("/") ? community.substring(1) : community;
        if (name.regionMatches(true, 0, "r/", 0, 2)) name = name.substring(2);
        String owner = ArchiveModel.profileOwner(name);
        return owner != null && owner.matches("[A-Za-z0-9_-]{2,30}") ? owner : null;
    }
}
