/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.Context;
import android.content.Intent;
import android.view.View;

/**
 * Wires a "Jigar Morphe" row into an app's own navigation drawer. The drawer item class of the host
 * app is obfuscated, so everything is done through reflection with the names the patch read out of
 * this build. Every failure is swallowed: a renamed host class only costs the row, never the app.
 */
public final class DrawerSupport {
    /** Filled in by the patch so the helper matches this build of the app. */
    public static String itemClass;      // the drawer item class, e.g. "bn7"
    public static String iconClass;      // e.g. "f00", its builder turns an Icon2 + two colours into a glyph
    public static String iconEnumClass;  // e.g. "...CommunityMaterial$Icon2"
    public static String iconEnumValue;  // e.g. "cmd_shield_outline"
    public static String stringRes;      // app resource name of the row label
    public static String iconRes1;       // app color resource for the icon
    public static String iconRes2;       // app color resource for the icon glyph
    /** Method names read from the same build; each falls back to the last known name when unset. */
    public static String labelMethod;    // item.<label>(int) sets the row label
    public static String iconMethod;     // iconClass.<glyph>(IIcon, int, int) builds the glyph
    public static String iconSetter;     // super.<iconSetter>(glyph) puts it on the row
    public static long identifier = 7331L; // must stay in sync with the patch's click hook

    private DrawerSupport() {
    }

    /** Builds the drawer row, or null when anything is missing. Never throws. */
    public static Object item() {
        try {
            Context context = appContext();
            if (context == null || itemClass == null) {
                return null;
            }
            Class<?> item = Class.forName(itemClass);
            Object row = item.getDeclaredConstructor().newInstance();

            int name = id(context, stringRes, "string");
            if (name == 0) {
                return null;
            }
            // The row label: item.<label>(int).
            callLabel(item, row, name);

            if (iconClass != null && iconEnumClass != null && iconEnumValue != null) {
                try {
                    Class<?> enumClass = Class.forName(iconEnumClass);
                    Object icon = Enum.valueOf((Class<? extends Enum>) enumClass.asSubclass(Enum.class), iconEnumValue);
                    int color1 = id(context, iconRes1, "color");
                    int color2 = id(context, iconRes2, "color");
                    Object glyph = buildGlyph(icon, color1, color2);
                    setIcon(item, row, glyph);
                } catch (Exception e) {
                    // A row without an icon is fine; log why for debugging.
                    android.util.Log.e("JigarDrawer", "icon", e);
                }
            }

            // The row identifier lives on the item's own fields; the selection flag keeps it unselectable.
            java.lang.reflect.Field idField = null;
            for (Class<?> c = item; c != null && idField == null; c = c.getSuperclass()) {
                try {
                    idField = c.getDeclaredField("a");
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (idField != null) {
                idField.setAccessible(true);
                idField.setLong(row, identifier);
            }
            try {
                java.lang.reflect.Field sel = item.getSuperclass().getDeclaredField("c");
                sel.setAccessible(true);
                sel.setBoolean(row, false);
            } catch (NoSuchFieldException ignored) {
            }
            return row;
        } catch (Exception e) {
            return null;
        }
    }

    /** item.&lt;label&gt;(int): the configured name first, then any single-int setter. */
    private static void callLabel(Class<?> item, Object row, int name) {
        String configured = labelMethod == null ? "g" : labelMethod;
        for (Class<?> c = item; c != null; c = c.getSuperclass()) {
            for (java.lang.reflect.Method m : c.getMethods()) {
                if (m.getName().equals(configured) && m.getParameterCount() == 1
                        && m.getParameterTypes()[0] == int.class) {
                    try {
                        m.invoke(row, name);
                    } catch (Exception ignored) {
                    }
                    return;
                }
            }
        }
    }

    /** iconClass.&lt;glyph&gt;(IIcon, int, int): the configured name first, then any static 3-arg builder. */
    private static Object buildGlyph(Object icon, int color1, int color2) {
        String configured = iconMethod == null ? "x" : iconMethod;
        Class<?> cls;
        try {
            cls = Class.forName(iconClass);
        } catch (Exception e) {
            return null;
        }
        java.lang.reflect.Method fallback = null;
        for (java.lang.reflect.Method m : cls.getMethods()) {
            if (m.getParameterCount() != 3 || !m.getParameterTypes()[0].isInstance(icon)) {
                continue;
            }
            if (m.getName().equals(configured)) {
                try {
                    return m.invoke(null, icon, color1, color2);
                } catch (Exception ignored) {
                    return null;
                }
            }
            fallback = m;
        }
        if (fallback != null) {
            try {
                return fallback.invoke(null, icon, color1, color2);
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    /** super.&lt;iconSetter&gt;(glyph): the configured name first, then any single-argument setter that takes the glyph. */
    private static void setIcon(Class<?> item, Object row, Object glyph) {
        if (glyph == null) {
            return;
        }
        String configured = iconSetter == null ? "f" : iconSetter;
        java.lang.reflect.Method fallback = null;
        for (Class<?> c = item; c != null; c = c.getSuperclass()) {
            for (java.lang.reflect.Method m : c.getMethods()) {
                if (m.getParameterCount() != 1 || !m.getParameterTypes()[0].isInstance(glyph)) {
                    continue;
                }
                if (m.getName().equals(configured)) {
                    try {
                        m.invoke(row, glyph);
                    } catch (Exception ignored) {
                    }
                    return;
                }
                fallback = m;
            }
        }
        if (fallback != null) {
            try {
                fallback.invoke(row, glyph);
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * Called at the top of the host's drawer click dispatch. Returns true when the click was
     * ours and the menu was opened, so the caller returns immediately.
     */
    public static boolean clicked(View view, Object drawerItem) {
        try {
            if (drawerItem == null || identifier == 0L) {
                return false;
            }
            long id = 0L;
            for (Class<?> c = drawerItem.getClass(); c != null && id == 0L; c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField("a");
                    f.setAccessible(true);
                    id = f.getLong(drawerItem);
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (id != identifier || view == null) {
                return false;
            }
            Context context = view.getContext();
            context.startActivity(new Intent(context, MenuActivity.class));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static Context appContext() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            java.lang.reflect.Method m = at.getDeclaredMethod("currentApplication");
            m.setAccessible(true);
            return (Context) m.invoke(null);
        } catch (Exception e) {
            return null;
        }
    }

    private static int id(Context context, String name, String type) {
        if (name == null || name.isEmpty()) {
            return 0;
        }
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }
}
