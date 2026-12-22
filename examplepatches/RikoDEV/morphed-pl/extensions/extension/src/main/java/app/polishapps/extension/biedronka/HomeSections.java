package app.polishapps.extension.biedronka;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Removes sections from the Moja Biedronka home screen. The server sends the home screen as a list of
 * sections and the app maps each one to a model whose type is a `DashboardSection` enum constant
 * (LOYALTY, STORE, STORIES, CAROUSELS, LEAFLETS, WHATS_NEW, BH_BANNER, AD, ZONES, WRAPPED). The list is
 * filtered where it is built, so a hidden section is never rendered and none of its data is requested.
 *
 * The section type is read reflectively: R8 renames the accessor, so it is located as the public
 * no-argument method that returns an enum declaring the WHATS_NEW and BH_BANNER constants.
 */
@SuppressWarnings("unused")
public final class HomeSections {

    private static final Map<Class<?>, Method> TYPE_ACCESSORS = new ConcurrentHashMap<>();
    private static final Method NONE;

    static {
        Method none = null;
        try {
            none = Object.class.getMethod("hashCode");
        } catch (NoSuchMethodException ignored) {
        }
        NONE = none;
    }

    private HomeSections() {
    }

    public static ArrayList<?> hideStories(ArrayList<?> sections) {
        return without(sections, "STORIES");
    }

    /** Keeps the first carousel, which holds the Shakeomat entry, and removes every other one. */
    public static ArrayList<?> hideExtraCarousels(ArrayList<?> sections) {
        if (sections == null) {
            return null;
        }
        boolean kept = false;
        Iterator<?> iterator = sections.iterator();
        while (iterator.hasNext()) {
            if ("CAROUSELS".equals(typeOf(iterator.next()))) {
                if (kept) {
                    iterator.remove();
                }
                kept = true;
            }
        }
        return sections;
    }

    public static ArrayList<?> hideLeaflets(ArrayList<?> sections) {
        return without(sections, "LEAFLETS");
    }

    public static ArrayList<?> hideWhatsNew(ArrayList<?> sections) {
        return without(sections, "WHATS_NEW");
    }

    public static ArrayList<?> hideBanners(ArrayList<?> sections) {
        return without(sections, "BH_BANNER");
    }

    public static ArrayList<?> hideSponsoredAds(ArrayList<?> sections) {
        return without(sections, "AD");
    }

    public static ArrayList<?> hideWrapped(ArrayList<?> sections) {
        return without(sections, "WRAPPED");
    }

    public static ArrayList<?> hideLoyalty(ArrayList<?> sections) {
        return without(sections, "LOYALTY");
    }

    public static ArrayList<?> hideStore(ArrayList<?> sections) {
        return without(sections, "STORE");
    }

    private static ArrayList<?> without(ArrayList<?> sections, String type) {
        if (sections == null) {
            return null;
        }
        Iterator<?> iterator = sections.iterator();
        while (iterator.hasNext()) {
            if (type.equals(typeOf(iterator.next()))) {
                iterator.remove();
            }
        }
        return sections;
    }

    private static String typeOf(Object section) {
        if (section == null) {
            return null;
        }
        try {
            Method accessor = TYPE_ACCESSORS.get(section.getClass());
            if (accessor == null) {
                accessor = findAccessor(section.getClass());
                TYPE_ACCESSORS.put(section.getClass(), accessor);
            }
            if (accessor == NONE) {
                return null;
            }
            Object value = accessor.invoke(section);
            return value instanceof Enum ? ((Enum<?>) value).name() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findAccessor(Class<?> type) {
        for (Method method : type.getMethods()) {
            if (method.getParameterTypes().length != 0 || !method.getReturnType().isEnum()) {
                continue;
            }
            boolean sectionType = false;
            boolean bannerType = false;
            for (Object constant : method.getReturnType().getEnumConstants()) {
                String name = ((Enum<?>) constant).name();
                sectionType |= name.equals("WHATS_NEW");
                bannerType |= name.equals("BH_BANNER");
            }
            if (sectionType && bannerType) {
                return method;
            }
        }
        return NONE;
    }
}
