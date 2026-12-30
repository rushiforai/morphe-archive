package app.template.extension.samsungkeyboard.controls;

import android.content.Context;

import java.util.List;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * The "Text editing" toolbar item. Samsung Keyboard's toolbar items ("bees") extend an obfuscated base class, so this
 * class is finished by the patch (samsungkeyboard/features/TextEditingPatch.kt): it gets that base class, a
 * constructor, the item's info (icon and name) and a real {@link #create}. The four methods below keep the names of the
 * keyboard's own item interface. Loaded only by the patched toolbar code.
 */
@SuppressWarnings("unused")
public class TextEditingBee {
    /** The id Samsung's own text editing item had; the keyboard still lists it among its keyboard tools. */
    static final String ID = "text_editing";

    private static final String ICON = "textinput_qwerty_ic_select_all";
    private static final String LABEL = "text_editing";

    public String getBeeId() {
        return ID;
    }

    /** The item was tapped. */
    public void execute() {
        TextEditing.toggle();
    }

    /** Another item was opened; the buttons cover the toolbar, so they are closed only by their own button. */
    public void finish() {
    }

    /** Always available: the base class starts out visible. */
    public void updateBeeVisibility() {
    }

    /** Replaced by the patch: a new item with this icon and name. */
    private static Object create(Context context, int icon, int label) {
        return null;
    }

    /** Patched into the constructor that fills the toolbar's list of [items]. */
    public static void add(Context context, List<Object> items) {
        try {
            if (!HevalSettings.isEnabled(TextEditing.FEATURE)) return;
            int icon = context.getResources().getIdentifier(ICON, "drawable", context.getPackageName());
            int label = context.getResources().getIdentifier(LABEL, "string", context.getPackageName());
            if (icon == 0 || label == 0) throw new IllegalStateException("no icon or name for the toolbar item");
            Object item = create(context, icon, label);
            if (item != null) items.add(item);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(TextEditing.FEATURE, failure);
        }
    }

    /**
     * Where the toolbar asks whether an [item] outside its own list may be shown ([stock]: it is a shortcut item, the
     * only ones it accepts).
     */
    public static boolean accepted(boolean stock, Object item) {
        if (stock || !(item instanceof TextEditingBee)) return stock;
        try {
            return HevalSettings.isEnabled(TextEditing.FEATURE);
        } catch (Throwable failure) {
            return false;
        }
    }
}
