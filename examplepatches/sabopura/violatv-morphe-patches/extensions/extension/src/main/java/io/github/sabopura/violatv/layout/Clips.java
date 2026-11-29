package io.github.sabopura.violatv.layout;

import android.os.Bundle;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G4, Hide Clips: the Clips tab of Home (through Home's shared hooks) and of a channel's page.
 *
 * A channel's page takes its tabs from the entries of its tab enum (Kotlin's EnumEntries, a List) when it is
 * made, and every reader asks the list whether it holds a tab before asking where it is. So the page gets
 * a list without Clips, unless it was opened for a clip.
 */
public final class Clips {
    private static final int FEATURE = Features.INTERFACE_HIDE_CLIPS;
    static final String ENTRIES = "kotlin.enums.EnumEntries";
    static final String CLIPS_TAB = "CLIPS";

    private Clips() {
    }

    /** Hook (ReplaceResult of the tab enum's getEntries() in the channel page's tabs, with the page's arguments). */
    public static Object channelTabs(Object entries, Bundle arguments) {
        try {
            if (!on() || openedForClips(arguments)) return entries;
            List<?> tabs = (List<?>) entries;
            List<Object> kept = new ArrayList<>();
            for (Object tab : tabs) if (!(tab instanceof Enum && CLIPS_TAB.equals(((Enum<?>) tab).name()))) kept.add(tab);
            if (kept.size() == tabs.size()) return entries;
            return listLike(entries, Collections.unmodifiableList(kept));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return entries;
        }
    }

    /** For Home's shared hooks: whether Home's Clips tab goes. */
    static boolean hidesHomeTab() {
        return on();
    }

    /** Whether the page's arguments ask for a clip or for its Clips tab, the way Twitch's page reads them. */
    static boolean openedForClips(Bundle arguments) {
        if (arguments == null) return false;
        return arguments.getString("clipId") != null || "clips_content".equals(arguments.getString("contentType"))
                || CLIPS_TAB.equalsIgnoreCase(arguments.getString("profileScope"));
    }

    /** [list] as an object of the same interface as [original] (EnumEntries), which the page's field is typed with. */
    static Object listLike(Object original, List<?> list) throws ClassNotFoundException {
        Class<?> type = Class.forName(ENTRIES, false, original.getClass().getClassLoader());
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> forward(list, method, args));
    }

    private static Object forward(List<?> list, Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(list, args);
        } catch (InvocationTargetException thrown) {
            throw thrown.getCause();
        }
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
