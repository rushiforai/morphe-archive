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

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

/**
 * Cricbuzz: the "More" screen's row and its tap.
 *
 * The More screen is Compose: it maps the server's menu to MoreMenuUiModel items and renders one row per item, and
 * the tap handler switches on the item. {@link #addRow} prepends our row to whatever list the screen is about to
 * render, and remembers the exact instance; {@link #clicked} answers the tap by identity, so no field or string of
 * the model has to be read, whatever the obfuscator names them this release.
 */
public final class CricbuzzRows {
    /**
     * The one row instance, kept for the life of the process. The screen's list is rebuilt on every recomposition
     * and Compose keeps the item it first drew when a new one is equal, so a fresh row per call would make the tapped
     * item a different object from the remembered one, and the tap would fall through to the app (the dev.13 bug).
     */
    private static volatile Object row;

    private CricbuzzRows() {
    }

    /** Prepend the Jigar row to the More screen's list; a list that already carries it is passed through. */
    public static List addRow(List list) {
        try {
            if (list == null) return list;
            for (Object item : list) if (item == row()) return list;
            List out = new ArrayList(list);
            Object item = row() != null ? row() : newRow();
            if (item == null) return list;
            out.add(0, item);
            return out;
        } catch (Throwable error) {
            JigarLog.debug("cricbuzz more row: could not add: " + error);
            return list;
        }
    }

    /**
     * The More screen's tap handler, called with whatever it receives. Our row: opens the menu and returns the app's
     * kotlin.Unit object for the handler to return. Anything else: null, and the app's own handling runs.
     */
    public static Object clicked(Object item) {
        Object ours = row();
        if (item == null || ours == null || (item != ours && !item.equals(ours))) return null;
        JigarLog.debug("cricbuzz more row: tapped");
        Object unit = unit();
        if (unit == null) return null;
        JigarRows.openMenu(null);
        return unit;
    }

    /**
     * Home's header, after Cricbuzz has set it up for the screen (FeaturedFragment.onStart): the "Go Premium" button is
     * hidden, and the profile icon a subscriber sees in that corner is shown in its place. The views are found by
     * their resource names, which this release keeps. Nothing changes when the user is not signed in (Log In shows).
     */
    public static void homeHeader(Object fragment) {
        try {
            if (fragment == null) return;
            android.view.View root = null;
            for (java.lang.reflect.Method m : fragment.getClass().getMethods()) {
                if (m.getName().equals("getView") && m.getParameterTypes().length == 0) {
                    root = (android.view.View) m.invoke(fragment);
                    break;
                }
            }
            if (root == null) return;
            android.view.View premium = view(root, "tvGoPremium");
            if (premium == null || premium.getVisibility() != android.view.View.VISIBLE) return;
            premium.setVisibility(android.view.View.GONE);
            android.view.View login = view(root, "tvLogin");
            android.view.View profile = view(root, "img_action_settings");
            if (profile != null && (login == null || login.getVisibility() != android.view.View.VISIBLE)) {
                profile.setVisibility(android.view.View.VISIBLE);
            }
            JigarLog.debug("cricbuzz home: Go Premium hidden");
        } catch (Throwable error) {
            JigarLog.debug("cricbuzz home: " + error);
        }
    }

    private static android.view.View view(android.view.View root, String name) {
        android.content.Context context = root.getContext();
        int id = context.getResources().getIdentifier(name, "id", context.getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static volatile Object unit;

    /** kotlin.Unit's single instance, found by its type: R8 renames the INSTANCE field. */
    private static Object unit() {
        Object cached = unit;
        if (cached != null) return cached;
        try {
            Class<?> type = Class.forName("kotlin.Unit");
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) && field.getType() == type) {
                    field.setAccessible(true);
                    cached = field.get(null);
                    unit = cached;
                    return cached;
                }
            }
        } catch (Throwable error) {
            JigarLog.debug("cricbuzz more row: no Unit: " + error);
        }
        return null;
    }

    private static Object row() {
        return row;
    }

    /** The row: MoreMenuUiModel's constructor is (name, icon id, app link); an unknown icon id falls back to the app's own placeholder. */
    private static Object newRow() {
        Class<?> model;
        try {
            model = Class.forName("com.cricbuzz.android.lithium.app.compose.more.ui.model.MoreMenuUiModel");
        } catch (Throwable error) {
            return null;
        }
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : model.getDeclaredConstructors()) {
            Class<?>[] types = candidate.getParameterTypes();
            if (types.length == 3 && types[0] == String.class && types[1] == String.class && types[2] == String.class) {
                candidate.setAccessible(true);
                constructor = candidate;
                break;
            }
        }
        if (constructor == null) return null;
        try {
            synchronized (CricbuzzRows.class) {
                if (row == null) row = constructor.newInstance("Jigar Morphe", "", "");
                return row;
            }
        } catch (Throwable error) {
            JigarLog.debug("cricbuzz more row: could not build: " + error);
            return null;
        }
    }
}
