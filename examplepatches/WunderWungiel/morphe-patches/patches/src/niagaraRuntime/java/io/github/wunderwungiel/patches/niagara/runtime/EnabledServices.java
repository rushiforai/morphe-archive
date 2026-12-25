package io.github.wunderwungiel.patches.niagara.runtime;

import java.util.ArrayList;
import java.util.List;

/** Edits Android's list of enabled accessibility services and keeps the entries of other apps as they are. */
final class EnabledServices {
    private static final String SEPARATOR = ":";

    private EnabledServices() {
    }

    static boolean contains(String list, String packageName, String className) {
        for (String entry : split(list)) {
            if (matches(entry, packageName, className)) {
                return true;
            }
        }
        return false;
    }

    static String without(String list, String packageName, String className) {
        List<String> others = new ArrayList<>();
        for (String entry : split(list)) {
            if (!matches(entry, packageName, className)) {
                others.add(entry);
            }
        }
        return String.join(SEPARATOR, others);
    }

    static String with(String list, String packageName, String className) {
        List<String> all = split(list);
        if (!contains(list, packageName, className)) {
            all.add(packageName + "/" + className);
        }
        return String.join(SEPARATOR, all);
    }

    private static List<String> split(String list) {
        List<String> entries = new ArrayList<>();
        if (list != null) {
            for (String entry : list.split(SEPARATOR)) {
                if (!entry.isEmpty()) {
                    entries.add(entry);
                }
            }
        }
        return entries;
    }

    /** Android also accepts a class name that leaves out the package. */
    private static boolean matches(String entry, String packageName, String className) {
        int slash = entry.indexOf('/');
        if (slash < 0 || !entry.substring(0, slash).equals(packageName)) {
            return false;
        }
        String name = entry.substring(slash + 1);
        return className.equals(name.startsWith(".") ? packageName + name : name);
    }
}
