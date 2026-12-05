import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tabletop mode: Rumble's own choice of the video page's layout, through the injected hook. Outside tabletop mode
 * it answers as Rumble does (a panel beside the video on a wide window in landscape); in tabletop mode a wide
 * window in landscape gets the stacked layout. The view model's layout update the extension repeats exists under
 * the name the patch gave it. Tabletop mode itself (a fold, a window, a player) needs a device and is not probed.
 */
public final class FoldProbe {
    private static final String FOLD = "io.github.jordanwoodson.extension.shared.rumble.RumbleFold";
    private static final String TABLETOP = "io.github.jordanwoodson.extension.shared.Tabletop";
    private static final int PORTRAIT = 1;
    private static final int LANDSCAPE = 2;

    public static void main(String[] args) {
        ProbeSupport.run("tabletop mode's layout choice", FoldProbe::run);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void run() throws Exception {
        if (!ProbeSupport.registered("tabletop_mode")) {
            System.out.println("  no Tabletop mode in this APK");
            return;
        }
        // The use case, made without its constructor around its one field: a tablet, as a foldable's inner screen is.
        Method choose = ProbeSupport.method("rumble.match.video_page_layout_type", "LUe/s;->a(ZZII)LTe/k;");
        Object useCase = ProbeSupport.allocate(choose.getDeclaringClass());
        Field device = null;
        for (Field field : choose.getDeclaringClass().getDeclaredFields()) {
            if (field.getType().isEnum()) device = field;
        }
        ProbeSupport.check(device != null, "the layout use case has a device type");
        device.setAccessible(true);
        device.set(useCase, Enum.valueOf((Class) device.getType(), "Tablet"));

        Method orientation = Class.forName(FOLD).getMethod("orientation", int.class);
        ProbeSupport.check((int) orientation.invoke(null, LANDSCAPE) == LANDSCAPE, "outside tabletop mode the orientation is kept");
        ProbeSupport.check(layout(choose, useCase, 900, LANDSCAPE).equals("WideWithPanel"), "stock: wide landscape has the panel");
        ProbeSupport.check(layout(choose, useCase, 900, PORTRAIT).equals("Wide"), "stock: wide portrait is stacked");
        ProbeSupport.check(layout(choose, useCase, 400, LANDSCAPE).equals("Compact"), "stock: a narrow window is compact");

        // Tabletop mode for a stand-in activity: a state with a margin, as Tabletop keeps it per activity.
        Object activity = ProbeSupport.allocate(android.app.Activity.class);
        Object state = ProbeSupport.allocate(Class.forName(TABLETOP + "$State"));
        ProbeSupport.set(state, "margin", 274);
        Map states = (Map) ProbeSupport.field(Class.forName(TABLETOP), "STATES").get(null);
        states.put(activity, new WeakReference<>(state));
        ProbeSupport.field(Class.forName(FOLD), "main").set(null, new WeakReference<>(activity));
        try {
            ProbeSupport.check((int) orientation.invoke(null, LANDSCAPE) == PORTRAIT, "tabletop mode answers portrait");
            ProbeSupport.check(layout(choose, useCase, 900, LANDSCAPE).equals("Wide"), "tabletop mode: wide landscape is stacked");
            ProbeSupport.check(layout(choose, useCase, 400, LANDSCAPE).equals("Compact"), "tabletop mode: narrow stays compact");
        } finally {
            states.remove(activity);
        }
        ProbeSupport.check(layout(choose, useCase, 900, LANDSCAPE).equals("WideWithPanel"), "and the panel is back after it");

        // The private layout update the extension calls again when tabletop mode starts or ends.
        Method update = ProbeSupport.method("rumble.tabletop_mode.layout_update",
                "Lcom/rumble/battles/feed/presentation/videodetails/VideoDetailsViewModel;->dg(II)V");
        Object name = ProbeSupport.call(FOLD, "chooser", new Class<?>[0]);
        ProbeSupport.check(update.getName().equals(name), "the extension knows the layout update as " + update.getName());
    }

    private static String layout(Method choose, Object useCase, int width, int orientation) throws Exception {
        return ProbeSupport.name(choose.invoke(useCase, false, true, width, orientation));
    }
}
