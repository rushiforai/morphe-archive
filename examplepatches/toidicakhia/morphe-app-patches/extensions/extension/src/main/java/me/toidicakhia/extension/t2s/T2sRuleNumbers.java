/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.t2s;

import android.os.Build;
import android.text.Html;
import android.widget.TextView;

import java.util.IdentityHashMap;
import java.util.List;

import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import me.toidicakhia.extension.shared.reflect.ReflectProxy;

/**
 * Runtime support for the T2S "Number rules" patch.
 *
 * <p>Shows a 1-based position before every rule in the Speaking text process
 * screen: pre-made rows use their position in the full pre-made rule list and
 * custom rows use their position in the full custom rule list. Both stay
 * stable while the "Search rules" filter is showing a subset. Custom rule
 * numbers match the "(rule N)" labels used by the rule conflict preview.</p>
 *
 * <p>Custom rows are emitted by the shared row composable
 * {@code Ll/ta;->a}, which normally builds an {@code Ll/xw5} text lambda.
 * The patch swaps that constructor for {@link #newCustomTextLambda}, which
 * renders the stock HTML format with the rule number prepended. All app
 * classes are accessed through reflection so this extension stays free of
 * compile-time references to obfuscated classes.</p>
 */
public final class T2sRuleNumbers {

    private static final int ITEM_REMOVE_RES = 0x7f1102e8; // tts_settings_text_process_custom_item_remove
    private static final int ITEM_REPLACE_RES = 0x7f1102e9; // tts_settings_text_process_custom_item_replace

    private static final Object CACHE_LOCK = new Object();
    private static volatile List<?> indexedRules;
    private static volatile int indexedSize = -1;
    private static volatile IdentityHashMap<Object, Integer> indexedPositions;

    private static volatile Object unit;

    private T2sRuleNumbers() {
    }

    /**
     * Prefixes {@code text} with the 1-based {@code number} ("N. text").
     * Returns the text unchanged when no number is available.
     */
    public static String prefixed(int number, String text) {
        if (number <= 0 || text == null) {
            return text;
        }
        StringBuilder builder = new StringBuilder(text.length() + 4);
        builder.append(number).append(". ").append(text);
        return builder.toString();
    }

    /**
     * Returns the 1-based identity position of {@code rule} in {@code rules},
     * or 0 when the rule is not part of the list.
     */
    public static int premadeIndex(List<?> rules, Object rule) {
        if (rules == null || rule == null) {
            return 0;
        }
        for (int i = 0, size = rules.size(); i < size; i++) {
            if (rules.get(i) == rule) {
                return i + 1;
            }
        }
        return 0;
    }

    /**
     * Returns the 1-based identity position of the custom rule wrapped by
     * {@code rowLambda} ({@code Ll/kw5} or {@code Ll/lw5}, both holding the
     * rule in field {@code F} and the screen state in field {@code E}) in the
     * full custom rule list, or 0 when it cannot be resolved.
     */
    public static int customNumber(Object rowLambda) {
        try {
            Object rule = readField(rowLambda, "F");
            Object owner = readField(rowLambda, "E");
            if (rule == null || owner == null) {
                return 0;
            }
            Object viewModel = readField(owner, "a");
            if (viewModel == null) {
                return 0;
            }
            ReflectMethod rulesMethod = Reflect.findMethodByCount(viewModel.getClass(), "w0", 0);
            if (rulesMethod == null) {
                return 0;
            }
            Object liveData = rulesMethod.invoke(viewModel);
            if (liveData == null) {
                return 0;
            }
            ReflectMethod getValue = Reflect.findMethodByCount(liveData.getClass(), "getValue", 0);
            if (getValue == null) {
                return 0;
            }
            Object rules = getValue.invoke(liveData);
            return rules instanceof List<?> ? identityPosition((List<?>) rules, rule) : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Builds the TextView update lambda for a rule row. For custom rule rows
     * the stock {@code Ll/xw5} HTML text is prefixed with the rule number;
     * any other caller keeps the stock text unchanged.
     */
    public static Object newCustomTextLambda(
            final String match, final String replacement, final Object rowLambda) {
        try {
            Class<?> lambdaClass = Reflect.loadClass("l.q52");
            return ReflectProxy.newProxy(
                    lambdaClass.getClassLoader(),
                    lambdaClass,
                    (proxy, method, args) -> {
                        if (method.getDeclaringClass() == Object.class) {
                            return objectMethod(proxy, method, args);
                        }
                        if ("M".equals(method.getName()) && args != null && args.length == 1
                                && args[0] instanceof TextView) {
                            renderText((TextView) args[0], match, replacement, rowLambda);
                            return unit();
                        }
                        return null;
                    });
        } catch (Throwable t) {
            throw new RuntimeException("T2S rule numbers: cannot create text lambda", t);
        }
    }

    private static void renderText(
            TextView textView, String match, String replacement, Object rowLambda) {
        String safeMatch = match == null ? "" : match;
        String safeReplacement = replacement == null ? "" : replacement;
        String html;
        if (safeReplacement.length() == 0) {
            html = textView.getContext().getString(ITEM_REMOVE_RES, safeMatch);
        } else {
            html = textView.getContext().getString(ITEM_REPLACE_RES, safeMatch, safeReplacement);
        }
        html = prefixed(customNumber(rowLambda), html);
        if (Build.VERSION.SDK_INT >= 24) {
            textView.setText(Html.fromHtml(html, 63));
        } else {
            textView.setText(Html.fromHtml(html));
        }
    }

    private static int identityPosition(List<?> rules, Object rule) {
        if (rules == null || rule == null) {
            return 0;
        }
        IdentityHashMap<Object, Integer> positions = indexedPositions;
        if (positions == null || indexedRules != rules || indexedSize != rules.size()) {
            synchronized (CACHE_LOCK) {
                positions = indexedPositions;
                if (positions == null || indexedRules != rules || indexedSize != rules.size()) {
                    positions = new IdentityHashMap<>();
                    for (int i = 0, size = rules.size(); i < size; i++) {
                        Object item = rules.get(i);
                        if (item != null && !positions.containsKey(item)) {
                            positions.put(item, i + 1);
                        }
                    }
                    indexedRules = rules;
                    indexedSize = rules.size();
                    indexedPositions = positions;
                }
            }
        }
        Integer position = positions.get(rule);
        return position != null ? position.intValue() : 0;
    }

    private static Object readField(Object target, String name) {
        if (target == null) {
            return null;
        }
        ReflectField field = Reflect.findField(target.getClass(), name);
        if (field == null) {
            return null;
        }
        try {
            return field.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object unit() {
        Object value = unit;
        if (value != null) {
            return value;
        }
        try {
            Class<?> unitClass = Reflect.loadClass("l.he6");
            ReflectField field = Reflect.findField(unitClass, "a");
            unit = field != null ? field.getStatic() : null;
        } catch (Throwable ignored) {
            unit = new Object();
        }
        return unit;
    }

    private static Object objectMethod(Object proxy, ReflectMethod method, Object[] args) {
        String name = method.getName();
        if ("hashCode".equals(name)) {
            return System.identityHashCode(proxy);
        }
        if ("equals".equals(name)) {
            return args != null && args.length == 1 && proxy == args[0];
        }
        if ("toString".equals(name)) {
            return "T2sRuleNumbersText";
        }
        return null;
    }
}
