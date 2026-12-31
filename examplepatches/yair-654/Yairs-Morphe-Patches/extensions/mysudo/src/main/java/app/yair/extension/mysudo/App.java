package app.yair.extension.mysudo;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.Resources;
import android.view.View;

/** Small things every screen here needs from the app. */
final class App {
    private App() {
    }

    /** The app's name as the launcher shows it: "MySudo Patched", or "MySudo" without the side-by-side patch. */
    static String name(Context context) {
        return context.getApplicationInfo().loadLabel(context.getPackageManager()).toString();
    }

    /**
     * An id from the app's own resources, or 0. In a renamed app, the resources can still have the original name, so
     * the name to search under is taken from a resource (the icon).
     */
    static int id(Context context, String name) {
        Resources resources = context.getResources();
        String owner = resources.getResourcePackageName(context.getApplicationInfo().icon);
        return resources.getIdentifier(name, "id", owner);
    }

    @SuppressWarnings("unchecked")
    static <T extends View> T find(View root, String name) {
        int id = id(root.getContext(), name);
        return id == 0 ? null : (T) root.findViewById(id);
    }

    static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    static Intent launchIntent(Context context) {
        return context.getPackageManager().getLaunchIntentForPackage(context.getPackageName())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    }

    /**
     * Starts the app again from scratch, the way it restarts itself after an account arrives. The screens that are open
     * now have to be closed first, or Android brings them back.
     */
    static void restart(Activity activity) {
        activity.startActivity(launchIntent(activity));
        activity.finishAffinity();
        Runtime.getRuntime().exit(0);
    }
}
