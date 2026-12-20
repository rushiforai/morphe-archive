package dev.jason.gboardpatches.extension.clipboard.header;

import android.content.Context;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.TextView;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import java.lang.reflect.*;
import java.util.function.*;

/** Resolves the clipboard header and its edit action for the admitted target. */
public final class GboardClipboardHeaderBinding implements GboardClipboardHeaderActions.Access {
    static final String ICONS_NAME = "key_pos_clipboard_icons";
    static final String CONTROL_ANCHOR_NAME = "key_pos_clipboard_batch_pin";
    static final String CLS_CLIPBOARD_KEYBOARD = "com.google.android.apps.inputmethod.libs.clipboard.ClipboardKeyboard";
    static final String CLS_ADAPTER = "fqn", CLS_ADAPTER_BASE = "jt", CLS_RECYCLER = "android.support.v7.widget.RecyclerView";
    public final Method open, close, state, dataChanged, touch;
    private final Field adapter, recycler, owner, recyclerAdapter, panelV2;
    private final Method headerView;
    private final Object headerKind, bodyKind;
    private final Class<?> softKeyboard, softKey;
    private final GboardClipboardSelectionBinding selection;
    private final Function<Context, GboardClipboardHeaderActions.Settings> settings;
    private final Consumer<Throwable> reporter;

    public GboardClipboardHeaderBinding(ClassLoader loader, Function<Context, GboardClipboardHeaderActions.Settings> settings,
            Consumer<Throwable> reporter) throws ReflectiveOperationException {
        this.settings = settings;
        this.reporter = reporter;
        Class<?> keyboard = resolveClass(CLS_CLIPBOARD_KEYBOARD, loader);
        Class<?> baseKeyboard = resolveClass("com.google.android.libraries.inputmethod.keyboard.impl.Keyboard", loader);
        Class<?> adapterClass = resolveClass(CLS_ADAPTER, loader), adapterBase = resolveClass(CLS_ADAPTER_BASE, loader);
        Class<?> kind = resolveClass("qcl", loader), recyclerClass = resolveClass(CLS_RECYCLER, loader);
        softKeyboard = resolveClass("com.google.android.libraries.inputmethod.widgets.SoftKeyboardView", loader);
        Class<?> candidateSoftKey = GboardReflect.classOrNull("com.google.android.libraries.inputmethod.widgets.SoftKeyView", loader);
        softKey = candidateSoftKey != null && View.class.isAssignableFrom(candidateSoftKey) ? candidateSoftKey : null;
        if (!baseKeyboard.isAssignableFrom(keyboard) || !adapterBase.isAssignableFrom(adapterClass)
                || !View.class.isAssignableFrom(recyclerClass) || !ViewGroup.class.isAssignableFrom(softKeyboard)) {
            throw new NoSuchFieldException("Clipboard header hierarchy mismatch");
        }
        adapter = field(keyboard, "c", adapterClass, false);
        recycler = field(adapterClass, "j", recyclerClass, false);
        owner = field(adapterClass, "w", keyboard, false);
        recyclerAdapter = field(recyclerClass, "k", adapterBase, false);
        panelV2 = field(keyboard, "o", boolean.class, false);
        headerKind = field(kind, "a", kind, true).get(null);
        bodyKind = field(kind, "b", kind, true).get(null);
        headerView = method(baseKeyboard, "eN", View.class, kind);
        open = method(keyboard, "e", void.class, EditorInfo.class, Object.class);
        close = method(keyboard, "h", void.class);
        state = method(keyboard, "M", void.class, int.class, int.class);
        dataChanged = method(adapterClass, "M", void.class, boolean.class);
        touch = method(softKeyboard, "dispatchTouchEvent", boolean.class, MotionEvent.class);
        selection = GboardClipboardSelectionBinding.resolve(loader);
    }

    static Class<?> resolveClass(String name, ClassLoader loader) throws ClassNotFoundException {
        Class<?> c = GboardReflect.classOrNull(name, loader);
        if (c == null) throw new ClassNotFoundException(name);
        return c;
    }

    public void attach(Object keyboard) throws ReflectiveOperationException {
        Object header = actionRoot(keyboard);
        if (!(header instanceof View view) || !softKeyboard.isInstance(view)) return;
        int iconsId = GboardClipboardHeaderLayout.idByName(view, ICONS_NAME);
        int anchorId = GboardClipboardHeaderLayout.idByName(view, CONTROL_ANCHOR_NAME);
        if (iconsId == 0 || anchorId == 0) throw new NoSuchFieldException("Clipboard header id names missing");
        View icons = view.findViewById(iconsId), anchor = view.findViewById(anchorId);
        Object value = adapter.get(keyboard), list = value == null ? null : recycler.get(value);
        if (!(icons instanceof LinearLayout row) || anchor == null || anchor.getParent() != row || !(list instanceof View body)) return;
        TextView text = softKey == null ? null : GboardClipboardHeaderLayout.findTitle(view, row, softKey);
        GboardClipboardHeaderActions.attach(keyboard, view, row, anchor, text, body, this, selection);
    }

    private Object actionRoot(Object keyboard) throws ReflectiveOperationException {
        return headerView.invoke(keyboard, panelV2.getBoolean(keyboard) ? bodyKind : headerKind);
    }

    public Object keyboardForAdapter(Object value) throws IllegalAccessException { return owner.get(value); }

    @Override public boolean isCurrent(Object keyboard, View header) throws ReflectiveOperationException {
        Object value = adapter.get(keyboard), list = value == null ? null : recycler.get(value);
        return actionRoot(keyboard) == header && list instanceof View view && view.isAttachedToWindow() && recyclerAdapter.get(list) == value;
    }

    @Override public GboardClipboardHeaderActions.Settings settings(Context context) { return settings.apply(context); }
    @Override public void report(Throwable failure) { reporter.accept(failure); }

    static Field field(Class<?> type, String name, Class<?> expected, boolean isStatic) throws NoSuchFieldException {
        Field result = GboardReflect.findField(type, name);
        if (result == null || result.getDeclaringClass() != type || result.getType() != expected || Modifier.isStatic(result.getModifiers()) != isStatic) {
            throw new NoSuchFieldException(type.getName() + "." + name);
        }
        return result;
    }

    static Method method(Class<?> type, String name, Class<?> result, Class<?>... params) throws NoSuchMethodException {
        Method value = GboardReflect.findMethod(type, name, params);
        if (value == null || value.getDeclaringClass() != type || value.getReturnType() != result || Modifier.isStatic(value.getModifiers())) {
            throw new NoSuchMethodException(type.getName() + "." + name);
        }
        return value;
    }
}
