package app.template.extension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Gives the homepage menu's icon row the same choices as the menu on websites. */
public final class HomeMenu {
    private HomeMenu() {}

    private static Map<?, ?> custom;

    public static void remember(Map<?, ?> sections) {
        custom = sections;
    }

    public static ArrayList<Object> apply(ArrayList<Object> sections) {
        try {
            Object info = custom == null ? null : custom.get("library");
            if (info == null) return sections;
            ArrayList<Object> result = new ArrayList<>(sections);
            for (int i = 0; i < result.size(); i++) {
                Object section = result.get(i);
                if (!"library".equals(Reflect.call(section, "getId"))) continue;
                ArrayList<Object> items = new ArrayList<>();
                for (Object wanted : (List<?>) Reflect.call(info, "getItems")) {
                    Object id = Reflect.call(wanted, "getId");
                    for (Object item : (List<?>) Reflect.call(section, "getItems")) {
                        if (id.equals(Reflect.call(item, "getId"))) items.add(item);
                    }
                }
                if (items.isEmpty()) {
                    result.remove(i);
                } else {
                    result.set(i, section.getClass()
                            .getMethod("copy$default", section.getClass(), ArrayList.class)
                            .invoke(null, section, items));
                }
                break;
            }
            return result;
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not change the homepage menu", e);
            return sections;
        }
    }
}
