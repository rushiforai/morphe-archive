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

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Truecaller's bottom bar. One method builds the list of tabs (qq6.b in 26.47.6); the bar's menu and its saved state
 * both come from that list, so a tab left out of it is simply not there. Each tab is an object with a no-argument
 * method returning its com.truecaller.bottombar.BottomBarButtonType; that enum keeps its name in every release, so
 * the tab is recognised by it rather than by the renamed classes.
 *
 * Never throws. Calls is never removed, at least two tabs always stay (Truecaller ignores a shorter list), and on any
 * doubt the list goes back unchanged.
 */
public final class TruecallerTabs {
    public static final String PREMIUM_KEY = "tc_hide_tab_premium";
    public static final String ASSISTANT_KEY = "tc_hide_tab_assistant";
    public static final String SCAM_FEED_KEY = "tc_hide_tab_scam";
    public static final String FAMILY_KEY = "tc_hide_tab_family";
    public static final String INVITE_KEY = "tc_hide_tab_invite";
    public static final String MESSAGES_KEY = "tc_hide_tab_messages";
    public static final String YOU_KEY = "tc_force_you_tab";

    private static final String TYPE = "com.truecaller.bottombar.BottomBarButtonType";
    private static final ConcurrentHashMap<Class<?>, Method> TYPE_GETTERS = new ConcurrentHashMap<>();

    private TruecallerTabs() {
    }

    /** The switch for a tab type, or null for tabs that are always kept. */
    private static String switchFor(String type) {
        switch (type) {
            case "PREMIUM":
                return PREMIUM_KEY;
            case "ASSISTANT":
                return ASSISTANT_KEY;
            case "SCAM_FEED":
                return SCAM_FEED_KEY;
            case "FAMILY_PROTECTION_CONFIG":
                return FAMILY_KEY;
            case "INVITE":
                return INVITE_KEY;
            case "MESSAGES":
                return MESSAGES_KEY;
            default:
                return null;
        }
    }

    /** Whether a tab's switch is on. Messages stays unless asked; the rest go once the patch is in. */
    static boolean hidden(String key) {
        return JigarSwitches.imo(key, !MESSAGES_KEY.equals(key));
    }

    /**
     * Called first in Truecaller's "show the You tab" check (qq6.c in 26.47.6). Truecaller answers it from four of its
     * own server flags, read once per app start, so the tab comes and goes as its experiment changes. With this switch
     * on the answer is always yes; off (the default), Truecaller decides as before. Never throws.
     */
    public static boolean forceYouTab() {
        try {
            boolean on = JigarSwitches.imo(YOU_KEY, false);
            if (on) JigarLog.debug("bottom bar: You tab kept on");
            return on;
        } catch (Throwable error) {
            return false;
        }
    }

    /** Called with the list Truecaller is about to return; returns the list to use. */
    public static List<?> filter(List<?> tabs) {
        try {
            if (tabs == null || tabs.size() < 3) return tabs;
            ArrayList<Object> kept = new ArrayList<>(tabs.size());
            int removed = 0;
            for (Object tab : tabs) {
                String type = typeOf(tab);
                String key = type == null ? null : switchFor(type);
                if (key != null && hidden(key)) {
                    removed++;
                } else {
                    kept.add(tab);
                }
            }
            if (removed == 0 || kept.size() < 2) return tabs;
            JigarLog.debug("bottom bar: " + removed + " tab(s) hidden, " + kept.size() + " kept");
            return kept;
        } catch (Throwable error) {
            return tabs;
        }
    }

    /** The tab's BottomBarButtonType name, found by the method's return type; null if there is none. */
    private static String typeOf(Object tab) {
        if (tab == null) return null;
        try {
            Class<?> type = tab.getClass();
            Method getter = TYPE_GETTERS.get(type);
            if (getter == null) {
                for (Method method : type.getMethods()) {
                    if (method.getParameterTypes().length == 0 && TYPE.equals(method.getReturnType().getName())) {
                        getter = method;
                        break;
                    }
                }
                if (getter == null) return null;
                getter.setAccessible(true);
                TYPE_GETTERS.put(type, getter);
            }
            Object value = getter.invoke(tab);
            return value instanceof Enum ? ((Enum<?>) value).name() : null;
        } catch (Throwable error) {
            return null;
        }
    }
}
