package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Views a feature hides by their resource names at each look at a screen (see ScreenWatch), and puts back when the
 * feature is off. A name the app doesn't have is left out, so a view Twitch removes is simply not there. Every view of a
 * name is hidden, not only the first: Twitch gives one name to views of two layouts and to the rows of a list. Some names
 * are hidden only in the views of a container's name (a name Twitch uses on other screens too).
 *
 * A view is hidden by making it gone (which also takes its room in every kind of layout Twitch puts these in), and
 * remembered with the visibility Twitch had given it. When Twitch shows it again, the next look hides it again and
 * remembers that. Twitch hiding a view that is already gone changes nothing Android tells, so what Twitch wants is
 * known only while ViolaTV doesn't hold the view: a view that leaves the screen (a row Twitch recycles, a screen or
 * stream left, a view Twitch takes out) goes back to Twitch there and then, out of sight, with the visibility it had,
 * so whatever Twitch then sets on it holds. A view once hidden is listened to while the feature is on: when it comes back
 * on the screen and Twitch shows it, it is hidden as it comes, before it is measured. A list's row comes back from its
 * cache while the list scrolls, which lays the row out with no layout of the screen and so no look (Q2c, 2026-12-01: the
 * Turbo offer above Following showed again after a short scroll back). A view new to the screen is hidden at the next look,
 * after its layout and before it is drawn, so for a frame its place may be empty (Q2c: holding that frame back made a
 * stream's video, drawn on its own surface, show a dark band for a moment on a tap). Once the feature is off
 * (or fails), the next look gives each view still held and still gone the visibility it had, and stops listening. One
 * that Twitch hid in place on the open screen meanwhile comes back with it until Twitch next sets it, which no look can
 * tell. Putting back never throws: a view that does is let go. Screens call in on the main thread only.
 */
public final class NamedViews {
    private final String[] names;
    private final String container;
    private final String[] inside;
    private String[] testIds = new String[0];
    /** The ids of [names] and of [inside] in the app, the container's, and react_test_id (0 when absent), found once. */
    private int[] ids;
    private int[] insideIds;
    private int within;
    private int reactTestId;
    /** The views this holds hidden, with the visibility Twitch had given each. */
    private final Map<View, Integer> hidden = new WeakHashMap<>();
    /** The views [leaving] listens to: those hidden since the feature was last off. */
    private final Map<View, Boolean> listened = new WeakHashMap<>();
    /** Whether the last look was on: a view listened to that comes back on the screen is hidden then. */
    private boolean on;
    /** Hears a hidden view leave the window (it goes back to Twitch) and come back (it is hidden again if shown). */
    private final View.OnAttachStateChangeListener leaving = new View.OnAttachStateChangeListener() {
        @Override
        public void onViewAttachedToWindow(View view) {
            try {
                if (on && named(view)) hide(view);
            } catch (Throwable ignored) {
                // Android calls this from Twitch's own work: a view that throws is left as Twitch has it.
            }
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            try {
                Integer was = hidden.remove(view);
                if (was != null && view.getVisibility() == View.GONE) view.setVisibility(was);
            } catch (Throwable ignored) {
                // Android calls this from Twitch's own work: a view that throws is let go, and nothing reaches Twitch.
            }
        }
    };

    public NamedViews(String... names) {
        this(names, null);
    }

    /** The views named [names] anywhere, and those named [inside] that are in a view named [container]. */
    NamedViews(String[] names, String container, String... inside) {
        this.names = names;
        this.container = container;
        this.inside = inside;
    }

    /** Also hides React Native views whose react_test_id tag matches any of [tags]. */
    public NamedViews testIds(String... tags) {
        this.testIds = tags;
        return this;
    }

    /** While [on], hides each named view in [decor] that shows; otherwise puts back the ones this hid. */
    public void look(Activity activity, View decor, boolean on) {
        if (!on) {
            putBack();
            return;
        }
        this.on = true;
        ids(activity);
        if (ids.length > 0 || (insideIds.length > 0 && within != 0) || reactTestId != 0) walk(decor, false);
    }

    /** Hides the named views in [view] that show; [in] once a walk is in a container. */
    private void walk(View view, boolean in) {
        if (view.getVisibility() == View.GONE) return;
        int id = view.getId();
        if ((id != View.NO_ID && (contains(ids, id) || (in && contains(insideIds, id)))) || hasTestId(view)) {
            hide(view);
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        boolean deeper = in || (within != 0 && id == within);
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) walk(group.getChildAt(i), deeper);
    }

    /** Whether [view], come back on the screen, is still one this hides: of a name, a testID, or in its container. */
    private boolean named(View view) {
        if (hasTestId(view)) return true;
        int id = view.getId();
        if (contains(ids, id)) return true;
        if (!contains(insideIds, id)) return false;
        for (ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (((View) parent).getId() == within) return true;
        }
        return false;
    }

    /** Whether [view] carries one of [testIds] on React Native's react_test_id tag. */
    private boolean hasTestId(View view) {
        if (reactTestId == 0) return false;
        Object tag = view.getTag(reactTestId);
        if (!(tag instanceof String)) return false;
        for (String each : testIds) {
            if (each.equals(tag)) return true;
        }
        return false;
    }

    /** Hides [view] if it shows, remembering Twitch's visibility and listening to it; whether it was shown. */
    private boolean hide(View view) {
        int was = view.getVisibility();
        if (was == View.GONE) return false;
        hidden.put(view, was);
        if (listened.put(view, Boolean.TRUE) == null) view.addOnAttachStateChangeListener(leaving);
        view.setVisibility(View.GONE);
        return true;
    }

    /** Fabric can reset a React control to VISIBLE when its text changes, without laying out the window.
     * Check only the controls we hid. A recycled view may already belong to another control. */
    public void rehideReactControls() {
        for (View view : hidden.keySet()) {
            if (view.getVisibility() == View.VISIBLE && hasTestId(view)) hide(view);
        }
    }

    private static boolean contains(int[] ids, int id) {
        for (int each : ids) {
            if (each == id) return true;
        }
        return false;
    }

    /**
     * Gives each view this still holds that is still gone the visibility it had, stops listening to them all, and
     * forgets them. What it holds is taken first, so a view that leaves or comes back meanwhile (Twitch may take one out
     * as another shows) finds nothing to change (Q2c, 2026-12-01: that broke the walk over what it holds).
     */
    public void putBack() {
        on = false;
        if (listened.isEmpty()) return;
        Map<View, Integer> held = new HashMap<>(hidden);
        View[] views = listened.keySet().toArray(new View[0]);
        hidden.clear();
        listened.clear();
        for (View view : views) {
            try {
                view.removeOnAttachStateChangeListener(leaving);
                Integer was = held.get(view);
                if (was != null && view.getVisibility() == View.GONE) view.setVisibility(was);
            } catch (Throwable ignored) {
                // A view that throws is one ViolaTV can no longer reach; it is let go, and the others still go back.
            }
        }
    }

    /** The ids of the names in the app, found once (0, a name it doesn't have, is left out), and the container's. */
    int[] ids(Activity activity) {
        if (ids != null) return ids;
        within = container == null ? 0 : id(activity, container);
        insideIds = found(activity, inside);
        reactTestId = testIds.length == 0 ? 0 : id(activity, "react_test_id");
        ids = found(activity, names);
        return ids;
    }

    private static int[] found(Activity activity, String[] names) {
        int[] found = new int[names.length];
        int count = 0;
        for (String name : names) {
            int id = id(activity, name);
            if (id != 0) found[count++] = id;
        }
        return Arrays.copyOf(found, count);
    }

    private static int id(Activity activity, String name) {
        Resources resources = activity.getResources();
        int id = resources.getIdentifier(name, "id", activity.getPackageName());
        if (id != 0) return id;
        try {
            // Separate app changes the manifest package while resources.arsc keeps Twitch's package name (see StageColors).
            ApplicationInfo info = activity.getApplicationInfo();
            String owner = info == null || info.icon == 0 ? null : resources.getResourcePackageName(info.icon);
            return owner == null ? 0 : resources.getIdentifier(name, "id", owner);
        } catch (Resources.NotFoundException none) {
            return 0;
        }
    }
}
