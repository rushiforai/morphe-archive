package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;

/**
 * Where our own views go on Maps' main screen (the speed and battery pill, the trip bar): under Maps' cards, so the
 * search page, the cards and their menus cover them, and over the map.
 * <p>
 * Maps' car UI puts every card into one view, added once to the FrameLayout {@code overlay_main_view_holder}
 * (300005.E: {@code fxt.h} adds it, nothing there reads the holder's children by index). Our views go in as the
 * holder's first children, without elevation: a raised child draws over its siblings whatever its index. When
 * Maps has no such id (another Maps build), callers keep their views on top as before; while the id exists but the
 * holder is not in the window (Maps still building its views), they wait with their views hidden.
 */
final class MapLayer {
    private static final String TAG = "MorpheMapLayer";
    private static final String HOLDER = "overlay_main_view_holder";
    /** The holder's id: -1 before the lookup, 0 when Maps has no such id. */
    private static int holderId = -1;
    private static WeakReference<FrameLayout> holder = new WeakReference<>(null);
    /** The last display besides the car's main one that Maps was seen on, and whether it is a launcher's frame. Main thread. */
    private static int otherDisplay = Display.DEFAULT_DISPLAY;
    private static boolean otherIsFrame;
    private static String otherMaker;

    private MapLayer() {
    }

    /** Whether Maps is on another display than the car's main one. */
    static boolean elsewhere(Display display) {
        return display.getDisplayId() != Display.DEFAULT_DISPLAY;
    }

    /** Whether [display], where Maps is {@link #elsewhere}, is a launcher's frame, not the instrument cluster. Asked once for a display. Main thread. */
    static boolean inFrame(Activity activity, Display display) {
        if (display.getDisplayId() != otherDisplay) {
            otherIsFrame = ClusterMap.launcherFrame(activity, display);
            otherDisplay = display.getDisplayId();
            otherMaker = ClusterMap.maker(display);
            DisplayMetrics real = new DisplayMetrics();
            display.getRealMetrics(real);
            ReportLog.i(TAG, "Maps is " + (otherIsFrame ? "in a launcher's frame" : "on another display") + ": " + WindowRefreshPatch.describe(display)
                    + ", " + real.widthPixels + "x" + real.heightPixels + " at " + real.densityDpi + " dpi, Maps at "
                    + activity.getResources().getDisplayMetrics().densityDpi + " dpi");
        }
        return otherIsFrame;
    }

    /** The package of the launcher whose frame Maps was last seen in, null when Android does not say. Main thread. */
    static String launcher() {
        return otherMaker;
    }

    /** Maps' holder of its cards in this activity's window, or null. Main thread. */
    static FrameLayout belowCards(Activity activity) {
        View decor = activity.getWindow().peekDecorView();
        if (decor == null) return null;
        FrameLayout known = holder.get();
        if (known != null && known.isAttachedToWindow() && known.getRootView() == decor) return known;
        if (holderId < 0) holderId = lookUp(activity);
        if (holderId == 0) return null;
        View found = decor.findViewById(holderId);
        if (!(found instanceof FrameLayout) || !found.isAttachedToWindow()) return null;
        holder = new WeakReference<>((FrameLayout) found);
        return (FrameLayout) found;
    }

    /**
     * Moves [view] under Maps' cards when the holder is there, else onto [fallback] on top when Maps has no such id;
     * nothing when it is already in place. Returns the layer for the report, "below_cards" or "on_top", or null while
     * Maps has the id but not the holder yet (the caller hides the view and tries again later).
     */
    static String place(Activity activity, View view, ViewGroup fallback, ViewGroup.LayoutParams params, float topElevation) {
        FrameLayout below = belowCards(activity);
        if (below == null && holderId != 0) return null;
        ViewGroup parent = below != null ? below : fallback;
        if (view.getParent() != parent) {
            if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
            view.setElevation(below != null ? 0 : topElevation);
            if (below != null) parent.addView(view, 0, params);
            else parent.addView(view, params);
        }
        return below != null ? "below_cards" : "on_top";
    }

    /**
     * Maps' view id [name], 0 when Maps has no such id. Maps' resources keep their original package name: the id is
     * looked up in the package of the app's icon.
     */
    static int id(Activity activity, String name) {
        Resources resources = activity.getResources();
        int icon = activity.getApplicationInfo().icon;
        String resourcePackage = icon != 0 ? resources.getResourcePackageName(icon) : activity.getPackageName();
        return resources.getIdentifier(name, "id", resourcePackage);
    }

    private static int lookUp(Activity activity) {
        try {
            int id = id(activity, HOLDER);
            if (id == 0) ReportLog.w(TAG, "Maps' " + HOLDER + " not found: our views stay on top of Maps' cards");
            return id;
        } catch (Throwable error) {
            ReportLog.w(TAG, "Maps' " + HOLDER + " not looked up: our views stay on top of Maps' cards", error);
            return 0;
        }
    }
}
