package app.dan.extension;

import android.app.Application;
import android.content.Intent;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Adds "Cài đặt patch" to Tài khoản → Khác and opens PatchSettingsActivity when it is tapped.
 * The "Khác" list is built locally in AccountScreenComponentsKt (not server-driven).
 */
@SuppressWarnings("unused")
public final class AccountMenuHook {
    private static final String TAG = "DanPatches";
    static final String LABEL = "Cài đặt patch";
    private static final String SECTION_OTHER = "Khác";
    private static final String LOGOUT = "Đăng xuất";

    private AccountMenuHook() {
    }

    /** Called at the start of MenuSection.<init>(String title, List items); returns the items to use. */
    public static Object addPatchSettingsItem(String title, Object items) {
        try {
            if (!SECTION_OTHER.equals(title) || !(items instanceof List)) return items;
            List<?> list = (List<?>) items;
            if (list.isEmpty()) return items;
            for (Object item : list) if (LABEL.equals(call(item, "getLabel"))) return items;

            Object template = list.get(0); // "Cài đặt tài khoản"
            Object type = call(template, "getItemType");
            Object icon = call(template, "getIconId");
            Application app = PatchSettings.application();
            if (app != null) {
                int id = app.getResources().getIdentifier("ds_setting_fill_24px", "drawable", app.getPackageName());
                if (id != 0) icon = id;
            }
            Class<?> model = template.getClass();
            Constructor<?> ctor = model.getConstructor(findTypeClass(model),
                    String.class, Integer.class, Integer.class, int.class, String.class, String.class);
            Object item = ctor.newInstance(type, LABEL, icon, null, 0, null, null);

            List<Object> result = new ArrayList<>(list);
            int insertAt = result.size();
            for (int i = 0; i < result.size(); i++) {
                if (LOGOUT.equals(call(result.get(i), "getLabel"))) { insertAt = i; break; }
            }
            result.add(insertAt, item);
            return result;
        } catch (Throwable t) {
            Log.e(TAG, "addPatchSettingsItem failed", t);
            return items;
        }
    }

    /** Called at the start of AccountTabComposeFragment.access$onMenuItemClick; true = handled. */
    public static boolean onMenuItemClick(Object fragment, Object item) {
        try {
            if (!LABEL.equals(call(item, "getLabel"))) return false;
            Application app = PatchSettings.application();
            if (app == null) return false;
            Intent intent = new Intent(app, PatchSettingsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            app.startActivity(intent);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "onMenuItemClick failed", t);
            return false;
        }
    }

    private static Class<?> findTypeClass(Class<?> model) throws NoSuchMethodException {
        return model.getMethod("getItemType").getReturnType();
    }

    private static Object call(Object target, String name) {
        try {
            Method m = target.getClass().getMethod(name);
            return m.invoke(target);
        } catch (Throwable t) {
            return null;
        }
    }
}
