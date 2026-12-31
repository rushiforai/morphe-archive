package app.hushmessenger.extension;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import java.util.Set;

/**
 * Open Facebook links in the Facebook app (#450). Messenger hands a tapped Facebook link to the Facebook app only when
 * Facebook's single sign-on says that app is signed in to the same account. A patched Messenger is signed by whoever
 * patched it, so a Meta-signed Facebook never answers, and Messenger's in-app browser strategy opens every Facebook link
 * in its own browser. The hook asks here first, at the top of that strategy: with the switch on, a facebook.com, fb.com
 * or fb.watch web link goes to the Facebook app's screen for it, and Messenger counts the link as launched. With no
 * Facebook app, the switch off, Pause or safe mode, Messenger's browser opens as before.
 */
public final class FacebookLinksApp {
    static final String KEY = "facebook_links_app";
    /** The sites [LinkPlayer.host] leaves for a Facebook link, m.facebook.com and www.facebook.com included. */
    static final Set<String> HOSTS = Set.of("facebook.com", "fb.com", "fb.watch");

    private FacebookLinksApp() {}

    /** Whether [link] is a Facebook web link, http or https. */
    static boolean facebookLink(Uri link) {
        return LinkPlayer.web(link) && HOSTS.contains(LinkPlayer.host(link));
    }

    /**
     * From the top of Messenger's in-app browser strategy, with its screen and the launch target. True once the Facebook
     * app took the link, and Messenger then reports it launched without opening its browser. When Messenger resumes the
     * strategy after a pause it passes nothing, and the hook doesn't ask.
     */
    public static boolean openInApp(Context context, Intent target) {
        try {
            Uri link = target == null ? null : target.getData();
            if (context == null || !facebookLink(link) || !Settings.enabled(KEY)) return false;
            // The link leaves as a browser would hand it on, so it reaches only Facebook's screens that take those.
            Intent open = new Intent(Intent.ACTION_VIEW, link).addCategory(Intent.CATEGORY_BROWSABLE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Intent app = LinkPlayer.inApp(context.getPackageManager(), open);
            if (app == null) return false;
            try {
                context.startActivity(app);
                return true;
            } catch (ActivityNotFoundException | SecurityException refused) {
                android.util.Log.w("HushMessenger", KEY + ": " + app.getPackage() + " didn't take the link, so Messenger's browser opens it");
                return false;
            }
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't open a Facebook link in the Facebook app", error);
            return false;
        }
    }
}
