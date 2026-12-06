package app.southstar21.extension.youtubemusic;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

/**
 * YouTube Music's pages. Each page is a fragment in the activity's fragment container, tagged
 * with its browse id ("FEmusic_home", "FEmusic_library_landing", ...), and the fragment is noted
 * on its view (androidx tags a fragment's view with it), so a view tells which page it's on.
 */
public final class Pages {
    public static final String HOME = "FEmusic_home";
    public static final String LIBRARY = "FEmusic_library_landing";
    /** The Library on its downloads, where YouTube Music opens it while it thinks it's offline. */
    public static final String OFFLINE = "FEmusic_offline";

    private static int fragmentTagId;
    private static int containerId;
    /** The fragment container last found, so a layout pass doesn't look for it again. */
    private static java.lang.ref.WeakReference<ViewGroup> container = new java.lang.ref.WeakReference<>(null);
    /** Fragment's mTag field, once found. */
    private static java.lang.reflect.Field tagField;
    private static java.lang.ref.WeakReference<Activity> containerActivity = new java.lang.ref.WeakReference<>(null);

    private Pages() {
    }

    private static void init(Activity activity) {
        if (fragmentTagId == 0) fragmentTagId = id(activity, "fragment_container_view_tag");
        if (containerId == 0) containerId = id(activity, "fragment_container");
    }

    private static int id(Activity activity, String name) {
        int id = activity.getResources().getIdentifier(name, "id", "com.google.android.apps.youtube.music");
        return id != 0 ? id : activity.getResources().getIdentifier(name, "id", activity.getPackageName());
    }

    /** Whether pages can be told apart here. */
    public static boolean available(Activity activity) {
        init(activity);
        return fragmentTagId != 0 && containerId != 0;
    }

    /** The tag (browse id) of the page the view is on, or null if it's on none. */
    public static String of(View view) {
        if (fragmentTagId == 0) return null;
        for (View v = view; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            Object fragment = v.getTag(fragmentTagId);
            if (fragment != null) return tagOf(fragment);
        }
        return null;
    }

    /** The view of the page with this tag that shows, or null. */
    public static ViewGroup shown(Activity activity, String tag) {
        if (!available(activity)) return null;
        ViewGroup container = Pages.container.get();
        if (container == null || !container.isAttachedToWindow() || containerActivity.get() != activity) {
            View found = activity.findViewById(containerId);
            if (!(found instanceof ViewGroup)) return null;
            container = (ViewGroup) found;
            Pages.container = new java.lang.ref.WeakReference<>(container);
            containerActivity = new java.lang.ref.WeakReference<>(activity);
        }
        for (int i = container.getChildCount() - 1; i >= 0; i--) {
            View page = container.getChildAt(i);
            if (!(page instanceof ViewGroup) || page.getVisibility() != View.VISIBLE) continue;
            Object fragment = page.getTag(fragmentTagId);
            if (fragment != null && tag.equals(tagOf(fragment))) return (ViewGroup) page;
        }
        return null;
    }

    /** A fragment's tag: its mTag field (kept by name), or what its description says. */
    private static String tagOf(Object fragment) {
        try {
            java.lang.reflect.Field field = tagField;
            if (field == null || !field.getDeclaringClass().isInstance(fragment)) {
                field = fragment.getClass().getField("mTag");
                tagField = field;
            }
            Object tag = field.get(fragment);
            if (tag instanceof String) return (String) tag;
        } catch (Throwable ignored) {
            // Read it from the description below.
        }
        String text = String.valueOf(fragment);
        int start = text.lastIndexOf(" tag=");
        if (start < 0) return null;
        int end = text.indexOf(')', start);
        return text.substring(start + 5, end < 0 ? text.length() : end);
    }
}
