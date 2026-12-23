package app.morphe.extension.syncforreddit.ui.fonts;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;

import androidx.annotation.Nullable;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

import com.laurencedawson.reddit_sync.singleton.SettingsSingleton;
import com.laurencedawson.reddit_sync.ui.fragment_dialogs.bottom.material_dialogs.base.AbstractSelectionDialogBottomSheet;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen;

/**
 * A weight for a part of a view, offered beside its font and size on Sync's "Select property"
 * sheet. The font a part is in keeps its family and changes only its weight, and one of Sync's
 * own sans fonts, which follows the app font, stays one.
 *
 * @noinspection unused
 */
public final class Weights {
    private Weights() {}

    private static final String[] NAMES = {
            "Light", "Regular", "Medium", "Semibold", "Bold", "Italic"};

    /** The entry each sheet was given, so a tap on it is known as ours. */
    private static final Map<Object, Object> entries = new WeakHashMap<>();

    /** Adds the Weight entry to a "Select property" sheet as it builds its entries. */
    public static void add(Object sheet) {
        try {
            int icon = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, "outline_format_size_24");
            AbstractSelectionDialogBottomSheet.h entry = ((AbstractSelectionDialogBottomSheet) sheet)
                    .t4(new AbstractSelectionDialogBottomSheet.h(icon, "Weight"));
            entries.put(sheet, entry);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fonts: could not offer a weight: " + ex);
        }
    }

    /** @return Whether the tap was on the Weight entry, which is then answered here. */
    public static boolean tapped(Object sheet, Object entry) {
        if (entry == null || entries.get(sheet) != entry) return false;
        try {
            String key = argument(sheet, "typeface_key");
            Activity activity = activityOf(sheet);
            ((AbstractSelectionDialogBottomSheet) sheet).x3();
            if (key == null || activity == null) return true;
            int kept = SettingsSingleton.d().e(key);
            int current = Fonts.weightOfAny(kept);
            OnScreen.show(new AlertDialog.Builder(activity)
                    .setTitle("Weight")
                    .setSingleChoiceItems(NAMES, current, (dialog, which) -> {
                        keep(key, kept, which);
                        dialog.dismiss();
                    }));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fonts: could not choose a weight: " + ex);
        }
        return true;
    }

    /** Keeps the part's font at another weight, through Sync's own setter. */
    private static void keep(String key, int kept, int weight) {
        try {
            String value = Integer.toString(Fonts.atWeight(kept, weight));
            SettingsSingleton.d().C(key, value);
            SettingsSingleton.s();
            rebuild();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fonts: could not keep a weight: " + ex);
        }
    }

    /** Has the customization page made again, so its preview shows the new weight. */
    private static void rebuild() {
        try {
            Object bus = Class.forName("j9.a").getMethod("a").invoke(null);
            Object event = Class.forName("h7.i0").getConstructor().newInstance();
            bus.getClass().getMethod("i", Object.class).invoke(bus, event);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fonts: could not redraw the page: " + ex);
        }
    }

    /** One of the sheet's arguments, found by shape since a fragment's accessors are renamed. */
    @Nullable
    private static String argument(Object sheet, String name) {
        for (Method each : sheet.getClass().getMethods()) {
            if (each.getParameterTypes().length != 0 || each.getReturnType() != Bundle.class) continue;
            try {
                Bundle arguments = (Bundle) each.invoke(sheet);
                if (arguments != null && arguments.containsKey(name)) return arguments.getString(name);
            } catch (Throwable ignored) {
                // Some throw where the fragment is not attached.
            }
        }
        return null;
    }

    @Nullable
    private static Activity activityOf(Object sheet) {
        for (Method each : sheet.getClass().getMethods()) {
            if (each.getParameterTypes().length != 0
                    || !Activity.class.isAssignableFrom(each.getReturnType())) continue;
            try {
                Object found = each.invoke(sheet);
                if (found instanceof Activity) return (Activity) found;
            } catch (Throwable ignored) {
                // Not attached.
            }
        }
        return null;
    }
}
