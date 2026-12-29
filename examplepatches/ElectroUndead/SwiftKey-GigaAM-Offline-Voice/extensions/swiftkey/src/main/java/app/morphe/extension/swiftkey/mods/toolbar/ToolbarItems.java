// Adapted from gusruben/swiftkey-mods, GPL-3.0. See THIRD_PARTY_NOTICES.md.
package app.morphe.extension.swiftkey.mods.toolbar;

import android.inputmethodservice.InputMethodService;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;


import app.morphe.extension.swiftkey.I18n;
import app.morphe.extension.swiftkey.mods.editor.TextEditOverlay;
import app.morphe.extension.swiftkey.mods.twothumb.TwoThumbMode;
import app.morphe.extension.swiftkey.mods.typing.CapitalIPatch;
import hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceHook;

/**
 * The mods' toolbar buttons. Each patch appends its id to SwiftKey's list of known toolbar items
 * ({@code add*}, injected in that list's static initializer), and one hook in the toolbar item
 * factory asks {@link #create} for every id SwiftKey has no case for.
 */
@SuppressWarnings("unused")
public final class ToolbarItems {
    public static final int EDITOR = 36;
    public static final int COPY = 92;
    public static final int PASTE = 93;
    public static final int SELECT_ALL = 94;

    private static final String TAG = "SwiftKeyMods";
    // Same telemetry slot as the autocorrect button; the item needs one.
    private static final String TELEMETRY_ITEM_NAME = "AUTOCORRECT";

    private static Constructor<?> itemConstructor;

    private ToolbarItems() {
    }

    private static List<Integer> add(List<Integer> items, int id) {
        List<Integer> list = new ArrayList<>(items);
        if (!list.contains(id)) list.add(id);
        return Collections.unmodifiableList(list);
    }

    public static List<Integer> addCapitalI(List<Integer> items) {
        return add(items, CapitalIPatch.TOOLBAR_ITEM_ID);
    }

    public static List<Integer> addTwoThumb(List<Integer> items) {
        return add(items, TwoThumbMode.TOOLBAR_ITEM_ID);
    }

    public static List<Integer> addTextActions(List<Integer> items) {
        List<Integer> list = new ArrayList<>(items);
        for (int id : new int[]{EDITOR, COPY, PASTE, SELECT_ALL}) {
            if (!list.contains(id)) list.add(id);
        }
        return Collections.unmodifiableList(list);
    }

    public static String textActionLabel(int id) {
        switch (id) {
            case EDITOR: return I18n.tr("Редактор", "Editor", "Editor");
            case COPY: return I18n.tr("Копировать", "Copy", "Copiar");
            case PASTE: return I18n.tr("Вставить", "Paste", "Pegar");
            case SELECT_ALL: return I18n.tr("Выделить всё", "Select all", "Seleccionar todo");
            default: throw new IllegalArgumentException("Unknown text action: " + id);
        }
    }

    /**
     * Injected in the toolbar item factory before its "No toolbar item" throw.
     *
     * @return The item for [id], or null when it isn't one of ours (the factory then throws as stock).
     */
    public static Object create(Class<?> itemClass, int id) {
        if (id == CapitalIPatch.TOOLBAR_ITEM_ID) return CapitalIPatch.createToolbarItem(itemClass);
        if (id == TwoThumbMode.TOOLBAR_ITEM_ID) return TwoThumbMode.createToolbarItem(itemClass);
        if (id >= COPY && id <= SELECT_ALL && TextEditOverlay.isPatchEnabled()) {
            String label = textActionLabel(id);
            return toggleItem(itemClass, id, () -> ToolbarIcons.textActionIcon(id), () -> label, label,
                    () -> runTextAction(id));
        }
        return null;
    }

    public static Object createEditor(Class<?> itemClass, int id) {
        if (id != EDITOR || !TextEditOverlay.isPatchEnabled()) return null;
        String label = textActionLabel(EDITOR);
        return toggleItem(itemClass, id, () -> ToolbarIcons.EDITOR, () -> label, label,
                () -> runTextAction(EDITOR));
    }

    private static void runTextAction(int id) {
        InputMethodService ims = GigaAmVoiceHook.getActiveInputMethodService();
        if (ims == null || !ims.isInputViewShown()) return;
        switch (id) {
            case EDITOR: TextEditOverlay.show(ims); break;
            case COPY: TextEditOverlay.performCopy(ims); break;
            case PASTE: TextEditOverlay.performPaste(ims); break;
            case SELECT_ALL: TextEditOverlay.performSelectAll(ims); break;
        }
    }

    /**
     * Builds an on/off button with the toolbar's toggle item class (the one autocorrect and
     * incognito use): id, telemetry enum, icon, descriptions, caption, click, long click,
     * pre-click, observables, visible, actionable. Built reflectively, so no obfuscated names.
     */
    public static Object toggleItem(Class<?> itemClass, int id, Supplier<Integer> icon, Supplier<String> description,
                                    String caption, Runnable click) {
        try {
            if (itemConstructor == null) {
                for (Constructor<?> constructor : itemClass.getDeclaredConstructors()) {
                    if (constructor.getParameterTypes().length == 12) itemConstructor = constructor;
                }
                if (itemConstructor == null) throw new IllegalStateException("No item constructor in " + itemClass);
                itemConstructor.setAccessible(true);
            }
            Class<?>[] types = itemConstructor.getParameterTypes();
            Supplier<String> captionSupplier = () -> caption;
            Supplier<Boolean> always = () -> Boolean.TRUE;
            return itemConstructor.newInstance(
                    id,
                    telemetryItem(types[1]),
                    icon,
                    description, // Description when actionable, which is always.
                    description,
                    captionSupplier, // Label in the expanded tool grid.
                    listener(types[6], click), // Click.
                    listener(types[7], null), // Long click: not handled.
                    listener(types[8], null), // Before either click.
                    Collections.emptyList(), // Observables; the button redraws itself after a click.
                    always, // Visible.
                    always // Actionable.
            );
        } catch (Exception ex) {
            Log.e(TAG, "Toolbar item " + id + " failed", ex);
            throw new RuntimeException(ex);
        }
    }

    /** Implements one of the toolbar's single-method listener interfaces. */
    private static Object listener(Class<?> type, Runnable action) {
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals":
                        return proxy == args[0];
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    default:
                        return "ModsToolbarListener";
                }
            }
            if (action != null) action.run();
            // The long click listener returns whether it handled the click.
            return method.getReturnType() == boolean.class ? Boolean.FALSE : null;
        };
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object telemetryItem(Class<?> type) {
        try {
            return Enum.valueOf((Class) type, TELEMETRY_ITEM_NAME);
        } catch (Exception ex) {
            return type.getEnumConstants()[0];
        }
    }
}
