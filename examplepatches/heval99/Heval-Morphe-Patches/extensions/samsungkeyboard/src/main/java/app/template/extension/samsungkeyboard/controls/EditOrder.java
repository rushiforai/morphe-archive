package app.template.extension.samsungkeyboard.controls;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * The order of the text editing buttons and which are shown, chosen on {@link TextEditingPage} and read each time the
 * row opens. Saved as the button ids with commas between them, a hidden one with a "-" in front. Every order holds every
 * button once, whatever was saved.
 */
final class EditOrder {
    private static final String TAG = "Morphe-SamsungKeyboard";

    private static final String PREFERENCES = "heval_text_editing";
    private static final String KEY = "buttons";

    private final List<EditButton> order = new ArrayList<>();
    private final Set<EditButton> hidden = EnumSet.noneOf(EditButton.class);

    private EditOrder() { }

    /**
     * Reads a saved order. Unknown and repeated ids are skipped, a button the text does not name comes at its usual
     * place, after the button it follows by default, shown unless it {@link EditButton#startsHidden() starts hidden}. So
     * no text, or one with nothing usable, is the default order.
     */
    static EditOrder parse(String saved) {
        EditOrder result = new EditOrder();
        if (saved != null) {
            for (String part : saved.split(",")) {
                String id = part.trim();
                boolean hide = id.startsWith("-");
                EditButton button = EditButton.of(hide ? id.substring(1) : id);
                if (button == null || result.order.contains(button)) continue;
                result.order.add(button);
                if (hide) result.show(button, false);
            }
        }
        EditButton previous = null;
        for (EditButton button : EditButton.values()) {
            if (!result.order.contains(button)) {
                result.order.add(result.order.indexOf(previous) + 1, button);
                if (button.startsHidden()) result.show(button, false);
            }
            previous = button;
        }
        return result;
    }

    String format() {
        StringBuilder text = new StringBuilder();
        for (EditButton button : order) {
            if (text.length() > 0) text.append(',');
            if (!isShown(button)) text.append('-');
            text.append(button.id);
        }
        return text.toString();
    }

    /** Every button, hidden ones too, in order. */
    List<EditButton> all() {
        return new ArrayList<>(order);
    }

    /** The buttons of the row, in order; always at least the one that closes it. */
    List<EditButton> visible() {
        List<EditButton> visible = all();
        visible.removeAll(hidden);
        return visible;
    }

    boolean isShown(EditButton button) {
        return !hidden.contains(button);
    }

    void show(EditButton button, boolean show) {
        if (show) hidden.remove(button);
        else if (button.canHide()) hidden.add(button);
    }

    /** Moves [button] one place up (-1) or down (1); false at the end of the list. */
    boolean move(EditButton button, int by) {
        int from = order.indexOf(button), to = from + by;
        if (to < 0 || to >= order.size()) return false;
        order.remove(from);
        order.add(to, button);
        return true;
    }

    /** The saved order; the default one when it cannot be read (before the first unlock, another type of value). */
    static EditOrder read(Context context) {
        try {
            return parse(preferences(context).getString(KEY, null));
        } catch (RuntimeException failure) {
            Log.w(TAG, "Text editing buttons: order not read: " + failure.getClass().getName());
            return parse(null);
        }
    }

    void save(Context context) {
        preferences(context).edit().putString(KEY, format()).apply();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
