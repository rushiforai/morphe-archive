package app.pvlang.extension.primevideo;

import android.content.DialogInterface;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * Long-press menu of a tile: adds "Add to To watch" / "Hide" (or their reverse) to the options of
 * {@code com.amazon.avod.client.dialog.WatchOptionsLongClickListener}.
 * <p>
 * The options are {@code com.amazon.avod.dialog.DialogOption} proxies (interface: getDisplayText, getIcon,
 * getMetricParameter, getPageAction, getRefMarker, executeAction) – modelled on the app's HideDialogOption.
 */
@SuppressWarnings("unused")
public final class MenuOptions {

    private static final String TAG = "PVLang";
    private static final String DIALOG_OPTION = "com.amazon.avod.dialog.DialogOption";
    private static final String OPTIONAL = "com.google.common.base.Optional";
    private static final String FABLE_ICON = "com.amazon.pv.fable.FableIcon";

    private static volatile boolean broken;

    private MenuOptions() {
    }

    /** Hook: end of the WatchOptionsLongClickListener constructor – appends our options to additionalOptions. */
    public static void onLongClickListener(Object listener) {
        if (broken || listener == null) return;
        try {
            Object viewModel = readField(listener, "titleCardViewModel");
            Object id = viewModel == null ? null : Reflect.callOrNull(viewModel, "getTitleId");
            if (!(id instanceof String)) return;

            Field field = findField(listener.getClass(), "additionalOptions");
            Object current = field.get(listener);
            List<Object> options = new ArrayList<>();
            if (current instanceof List) options.addAll((List<?>) current);
            options.add(option(UserLists.WATCH, (String) id, viewModel));
            options.add(option(UserLists.HIDDEN, (String) id, viewModel));
            field.set(listener, options);
        } catch (Throwable t) {
            broken = true;
            Log.e(TAG, "MenuOptions", t);
        }
    }

    private static Object option(String list, String id, Object viewModel) throws Exception {
        Class<?> optionClass = Class.forName(DIALOG_OPTION);
        return Proxy.newProxyInstance(optionClass.getClassLoader(), new Class<?>[]{optionClass},
                new OptionHandler(list, id, viewModel));
    }

    private static final class OptionHandler implements InvocationHandler {
        private final String list;
        private final String id;
        private final Object viewModel;

        OptionHandler(String list, String id, Object viewModel) {
            this.list = list;
            this.id = id;
            this.viewModel = viewModel;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            switch (method.getName()) {
                case "getDisplayText":
                    return text();
                case "getIcon":
                    return icon();
                case "getMetricParameter":
                    return absent();
                case "getPageAction":
                case "getRefMarker":
                    return null;
                case "executeAction":
                    UserLists.toggleWithToast(list, id, viewModel);
                    if (args != null && args.length == 1 && args[0] instanceof DialogInterface) {
                        try {
                            ((DialogInterface) args[0]).dismiss();
                        } catch (Throwable ignored) {
                        }
                    }
                    return null;
                case "equals":
                    return args != null && proxy == args[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return "PVLangOption(" + list + "," + id + ")";
                default:
                    return null;
            }
        }

        private CharSequence text() {
            if (UserLists.WATCH.equals(list)) {
                return UserLists.isWatch(id) ? "Remove from To watch" : "Add to To watch";
            }
            return UserLists.isHidden(id) ? "Unhide" : "Hide (PVLang)";
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private Object icon() throws Exception {
            String name;
            if (UserLists.WATCH.equals(list)) {
                name = UserLists.isWatch(id) ? "BOOKMARK_FILLED" : "BOOKMARK";
            } else {
                name = UserLists.isHidden(id) ? "VISIBLE" : "HIDE";
            }
            try {
                Object icon = Enum.valueOf((Class) Class.forName(FABLE_ICON), name);
                return Class.forName(OPTIONAL).getMethod("of", Object.class).invoke(null, icon);
            } catch (Throwable t) {
                return absent();
            }
        }
    }

    private static Object absent() throws Exception {
        return Class.forName(OPTIONAL).getMethod("absent").invoke(null);
    }

    private static Object readField(Object target, String name) {
        try {
            return findField(target.getClass(), name).get(target);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(type.getName() + "." + name);
    }
}
