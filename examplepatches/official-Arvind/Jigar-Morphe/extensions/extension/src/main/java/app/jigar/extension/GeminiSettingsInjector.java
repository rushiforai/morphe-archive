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

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;

/**
 * Injects a native AndroidX Preference row titled "Jigar Morphe" directly into Gemini's
 * real Settings screen (SettingsItemsProvider PreferenceGroup), inheriting the host app's
 * Material You theme, typography, spacing, and ripple.
 *
 * Captures the live SettingsItemsProvider instance so the in-process dialog can launch
 * genuinely hidden native Gemini screens (Debug Options, Labs, Remote Execution, Offline Mode,
 * Gems Manager, Daily Brief) directly through the app's own router.
 */
public final class GeminiSettingsInjector {
    private static final String PREF_KEY = "jigar_morphe_gemini_settings";
    private static final String PREF_TITLE = "Jigar Morphe";
    private static final String PREF_SUMMARY = "Hidden screens & feature toggles";

    private static volatile WeakReference<Object> sProviderRef = new WeakReference<>(null);
    private static volatile String sKeyField = "s";
    private static volatile String sClickField = "o";
    private static volatile String sPersistentField = "w";
    private static volatile String sSetKeyMethod = "J";
    private static volatile String sSetTitleMethod = "L";
    private static volatile String sAddPrefMethod = "ac";

    private GeminiSettingsInjector() {
    }

    /** Two-argument entry point capturing the live SettingsItemsProvider (`this`). */
    public static void injectGroup(Object provider, Object group) {
        if (provider != null) {
            sProviderRef = new WeakReference<>(provider);
        }
        injectGroup(group);
    }

    /** Single-argument entry point using config set at patch time or defaults. */
    public static void injectGroup(Object group) {
        injectGroup(group, sKeyField, sClickField, sPersistentField, sSetKeyMethod, sSetTitleMethod, sAddPrefMethod);
    }

    public static void configure(
            String keyField, String clickField, String persistentField,
            String setKeyMethod, String setTitleMethod, String addPrefMethod) {
        if (keyField != null) sKeyField = keyField;
        if (clickField != null) sClickField = clickField;
        if (persistentField != null) sPersistentField = persistentField;
        if (setKeyMethod != null) sSetKeyMethod = setKeyMethod;
        if (setTitleMethod != null) sSetTitleMethod = setTitleMethod;
        if (addPrefMethod != null) sAddPrefMethod = addPrefMethod;
    }

    public static void injectGroup(
            Object group,
            String keyFieldName,
            String clickFieldName,
            String persistentFieldName,
            String setKeyMethodName,
            String setTitleMethodName,
            String addPrefMethodName) {
        if (group == null) return;
        try {
            final Context context = extractContext(group);
            if (context == null) {
                JigarLog.note("gemini settings: could not resolve Context from PreferenceGroup");
                return;
            }
            if (hasRow(group, keyFieldName)) {
                return;
            }

            ClassLoader cl = group.getClass().getClassLoader();
            Class<?> prefClass = Class.forName("androidx.preference.Preference", false, cl);
            Constructor<?> ctor = prefClass.getConstructor(Context.class);
            Object pref = ctor.newInstance(context);

            Field persistentField = findField(prefClass, persistentFieldName);
            if (persistentField != null && persistentField.getType() == boolean.class) {
                persistentField.setBoolean(pref, false);
            }

            Method setKey = findMethod(prefClass, setKeyMethodName, String.class);
            if (setKey != null) setKey.invoke(pref, PREF_KEY);

            Method setTitle = findMethod(prefClass, setTitleMethodName, CharSequence.class);
            if (setTitle != null) setTitle.invoke(pref, PREF_TITLE);

            Method setSummary = findMethod(prefClass, "setSummary", CharSequence.class);
            if (setSummary != null) setSummary.invoke(pref, PREF_SUMMARY);

            Field clickField = findField(prefClass, clickFieldName);
            if (clickField != null) {
                Class<?> listenerType = clickField.getType();
                if (listenerType.isInterface()) {
                    Object listener = Proxy.newProxyInstance(
                            cl,
                            new Class<?>[]{listenerType},
                            new InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy, Method method, Object[] args) {
                                    Class<?> ret = method.getReturnType();
                                    if (ret == boolean.class) {
                                        openSettings(context);
                                        return Boolean.TRUE;
                                    }
                                    if (ret == Boolean.class) {
                                        openSettings(context);
                                        return Boolean.TRUE;
                                    }
                                    return null;
                                }
                            });
                    clickField.set(pref, listener);
                }
            }

            Method addPref = findMethod(group.getClass(), addPrefMethodName, prefClass);
            if (addPref != null) {
                addPref.invoke(group, pref);
                JigarLog.debug("gemini settings: injected native Jigar Morphe row into Gemini Settings");
            } else {
                JigarLog.note("gemini settings: addPref method not found: " + addPrefMethodName);
            }
        } catch (Throwable error) {
            JigarLog.note("gemini settings: injectGroup failed: " + error);
        }
    }

    /**
     * Fallback hook for AceSettingsActivity (Proactive Assistance sub-screen).
     */
    public static void inject(Object fragment) {
        if (fragment == null) return;
        try {
            Method getScreen = findNoArgMethod(fragment.getClass(), "getPreferenceScreen");
            if (getScreen == null) return;
            Object screen = getScreen.invoke(fragment);
            if (screen == null) return;
            Method findPref = findMethod(screen.getClass(), "findPreference", CharSequence.class);
            if (findPref != null && findPref.invoke(screen, PREF_KEY) != null) return;
            Method getContext = findNoArgMethod(fragment.getClass(), "getContext");
            final Context context = getContext != null ? (Context) getContext.invoke(fragment) : null;
            if (context == null) return;
            Class<?> prefClass = Class.forName("androidx.preference.Preference", false,
                    fragment.getClass().getClassLoader());
            Object pref = prefClass.getConstructor(Context.class).newInstance(context);
            Method setKey = findMethod(prefClass, "setKey", String.class);
            if (setKey != null) setKey.invoke(pref, PREF_KEY);
            Method setTitle = findMethod(prefClass, "setTitle", CharSequence.class);
            if (setTitle != null) setTitle.invoke(pref, PREF_TITLE);
            Method addPref = findMethod(screen.getClass(), "addPreference", prefClass);
            if (addPref != null) addPref.invoke(screen, pref);
        } catch (Throwable error) {
            JigarLog.note("gemini settings: fragment inject failed: " + error);
        }
    }

    public static void maybeHideBanner(View view) {
        if (view == null) return;
        try {
            if (GeminiFlags.hideDisclaimers()) {
                view.setVisibility(View.GONE);
            }
        } catch (Throwable error) {
            JigarLog.note("gemini banner: hide failed: " + error);
        }
    }

    private static Context extractContext(Object group) {
        try {
            Method m = findNoArgMethod(group.getClass(), "getContext");
            if (m != null) {
                Object c = m.invoke(group);
                if (c instanceof Context) return (Context) c;
            }
        } catch (Throwable ignored) {
        }
        Class<?> cur = group.getClass();
        while (cur != null && cur != Object.class) {
            for (Field f : cur.getDeclaredFields()) {
                if (Context.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(group);
                        if (v instanceof Context) return (Context) v;
                    } catch (Throwable ignored) {
                    }
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static boolean hasRow(Object group, String keyFieldName) {
        Class<?> cur = group.getClass();
        while (cur != null && cur != Object.class) {
            for (Field f : cur.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object listObj = f.get(group);
                        if (listObj instanceof List) {
                            for (Object item : (List<?>) listObj) {
                                if (item == null) continue;
                                Field kf = findField(item.getClass(), keyFieldName);
                                if (kf != null) {
                                    Object kv = kf.get(item);
                                    if (PREF_KEY.equals(kv)) return true;
                                }
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            cur = cur.getSuperclass();
        }
        return false;
    }

    private static void openSettings(final Context context) {
        try {
            showNativeToggleDialog(context);
        } catch (Throwable dialogError) {
            JigarLog.note("gemini settings: dialog failed, falling back to SettingsActivity: " + dialogError);
            try {
                Intent intent = new Intent();
                intent.setClassName(context.getPackageName(), "app.linkedin.extension.SettingsActivity");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } catch (Throwable error) {
                JigarLog.note("gemini settings: failed to launch SettingsActivity: " + error);
            }
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    private static void showNativeToggleDialog(final Context context) {
        final String[] keys = new String[] {
            GeminiFlags.GROUP_WEB,
            GeminiFlags.GROUP_REGION,
            GeminiFlags.GROUP_MEDIA,
            GeminiFlags.GROUP_MODE_PICKER,
            GeminiFlags.GROUP_CLEAN,
            GeminiFlags.GROUP_THINKING,
        };
        final String[] labels = new String[] {
            "Web capability flags (Canvas, Deep Research, Agent)",
            "All-region flags (Memory, Notebooks, Skills)",
            "Media gen flags (Image, Video, Music)",
            "Mode picker flags (header & composer bar)",
            "Hide disclaimers & upsells",
            "All thinking levels (Minimal → XHigh, Normal & Task)",
        };

        ScrollView scroll = new ScrollView(context);
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int padH = dp(context, 20);
        int padV = dp(context, 8);
        root.setPadding(padH, padV, padH, padV);
        scroll.addView(root);

        final AlertDialog[] dialogHolder = new AlertDialog[1];

        // Section 1: Genuinely hidden native Gemini screens
        addSectionHeader(context, root, "HIDDEN SCREENS");
        addHiddenScreenRow(context, root, dialogHolder, "Debug Options", "Internal DebugSettings screen", "u", -1);
        addHiddenScreenRow(context, root, dialogHolder, "Gemini Labs", "Experimental LabsSettings screen", "M", -1);
        addHiddenScreenRow(context, root, dialogHolder, "Remote Execution", "Hidden remote execution settings", "ae", -1);
        addHiddenScreenRow(context, root, dialogHolder, "Gems Manager", "Manage custom Gems", null, 7);
        addHiddenScreenRow(context, root, dialogHolder, "Daily Brief", "Hidden Daily Brief submenu", null, 13);
        addWebShortcutRow(context, root, dialogHolder, "Add Custom MCP (Web)", "Open gemini.google.com/apps to add MCP servers", "https://gemini.google.com/apps");

        // Section 2: Live GeminiFlags groups
        addSectionHeader(context, root, "CAPABILITY FLAGS");
        final CheckBox[] boxes = new CheckBox[keys.length];
        for (int i = 0; i < keys.length; i++) {
            final int idx = i;
            CheckBox cb = new CheckBox(context);
            cb.setText(labels[i]);
            cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            cb.setChecked(GeminiFlags.isGroupEnabled(keys[i]));
            cb.setPadding(dp(context, 4), dp(context, 8), dp(context, 4), dp(context, 8));
            cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    GeminiFlags.switchSet(keys[idx], isChecked);
                    try {
                        JigarPrefs.store(context).edit().putBoolean(keys[idx], isChecked).apply();
                    } catch (Throwable ignored) {
                    }
                    JigarLog.debug("gemini settings: toggled " + keys[idx] + " = " + isChecked);
                }
            });
            boxes[i] = cb;
            root.addView(cb);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Jigar Morphe · Gemini");
        builder.setView(scroll);
        builder.setPositiveButton("Done", null);
        builder.setNeutralButton("Reset all ON", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                for (int i = 0; i < keys.length; i++) {
                    GeminiFlags.switchSet(keys[i], true);
                    try {
                        JigarPrefs.store(context).edit().putBoolean(keys[i], true).apply();
                    } catch (Throwable ignored) {
                    }
                }
                Toast.makeText(context, "All capability flags reset ON", Toast.LENGTH_SHORT).show();
            }
        });
        AlertDialog dialog = builder.create();
        dialogHolder[0] = dialog;
        dialog.show();
    }

    private static void addSectionHeader(Context context, LinearLayout parent, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
        tv.setLetterSpacing(0.08f);
        tv.setTextColor(Color.parseColor("#8AB4F8"));
        tv.setPadding(0, dp(context, 12), 0, dp(context, 4));
        parent.addView(tv);
    }

    private static void addHiddenScreenRow(
            final Context context,
            LinearLayout parent,
            final AlertDialog[] dialogHolder,
            final String title,
            final String subtitle,
            final String navMethod,
            final int cknaCaseId) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 4), dp(context, 10), dp(context, 4), dp(context, 10));
        row.setClickable(true);
        row.setFocusable(true);
        TypedValue outValue = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)) {
            row.setBackgroundResource(outValue.resourceId);
        }

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textCol.setLayoutParams(colParams);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(titleView.getTypeface(), Typeface.BOLD);
        textCol.addView(titleView);

        TextView subView = new TextView(context);
        subView.setText(subtitle);
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subView.setAlpha(0.72f);
        textCol.addView(subView);

        TextView chevron = new TextView(context);
        chevron.setText("›");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setAlpha(0.6f);
        chevron.setPadding(dp(context, 8), 0, 0, 0);

        row.addView(textCol);
        row.addView(chevron);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (dialogHolder[0] != null) {
                    try {
                        dialogHolder[0].dismiss();
                    } catch (Throwable ignored) {
                    }
                }
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        launchHiddenScreen(context, title, navMethod, cknaCaseId);
                    }
                });
            }
        });
        parent.addView(row);
    }

    private static void addWebShortcutRow(
            final Context context,
            LinearLayout parent,
            final AlertDialog[] dialogHolder,
            final String title,
            final String subtitle,
            final String url) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 4), dp(context, 10), dp(context, 4), dp(context, 10));
        row.setClickable(true);
        row.setFocusable(true);
        TypedValue outValue = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)) {
            row.setBackgroundResource(outValue.resourceId);
        }

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(titleView.getTypeface(), Typeface.BOLD);
        textCol.addView(titleView);

        TextView subView = new TextView(context);
        subView.setText(subtitle);
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subView.setAlpha(0.72f);
        textCol.addView(subView);

        TextView chevron = new TextView(context);
        chevron.setText("↗");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        chevron.setAlpha(0.6f);
        chevron.setPadding(dp(context, 8), 0, 0, 0);

        row.addView(textCol);
        row.addView(chevron);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (dialogHolder[0] != null) {
                    try {
                        dialogHolder[0].dismiss();
                    } catch (Throwable ignored) {
                    }
                }
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                } catch (Throwable error) {
                    JigarLog.note("gemini web shortcut: failed to open " + url + ": " + error);
                    Toast.makeText(context, "Could not open browser", Toast.LENGTH_SHORT).show();
                }
            }
        });
        parent.addView(row);
    }

    private static void launchHiddenScreen(Context context, String label, String navMethod, int cknaCaseId) {
        Object provider = sProviderRef.get();
        if (provider == null) {
            JigarLog.note("gemini hidden: provider missing for " + label);
            Toast.makeText(context, "Reopen Gemini Settings and try again", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            if (navMethod != null) {
                Object nav = findNavigator(provider);
                if (nav == null) {
                    JigarLog.note("gemini hidden: navigator not found for " + label);
                    Toast.makeText(context, "Router unavailable for " + label, Toast.LENGTH_SHORT).show();
                    return;
                }
                Method m = findNoArgMethod(nav.getClass(), navMethod);
                if (m == null) {
                    JigarLog.note("gemini hidden: method " + navMethod + "() not found on " + nav.getClass().getName());
                    Toast.makeText(context, label + " method missing on this version", Toast.LENGTH_SHORT).show();
                    return;
                }
                m.invoke(nav);
                JigarLog.debug("gemini hidden: launched " + label + " via " + nav.getClass().getSimpleName() + "." + navMethod + "()");
                return;
            }
            if (cknaCaseId >= 0) {
                ClassLoader cl = provider.getClass().getClassLoader();
                Class<?> cknaClass = Class.forName("ckna", false, cl);
                Class<?> prefClass = Class.forName("androidx.preference.Preference", false, cl);
                Constructor<?> cknaCtor = cknaClass.getDeclaredConstructor(provider.getClass(), int.class);
                cknaCtor.setAccessible(true);
                Object listener = cknaCtor.newInstance(provider, cknaCaseId);
                Object dummyPref = prefClass.getConstructor(Context.class).newInstance(context);
                Method aMethod = findMethod(cknaClass, "a", prefClass);
                if (aMethod != null) {
                    aMethod.invoke(listener, dummyPref);
                    JigarLog.debug("gemini hidden: launched " + label + " via ckna case " + cknaCaseId);
                } else {
                    JigarLog.note("gemini hidden: ckna.a(Preference) not found for " + label);
                    Toast.makeText(context, label + " handler missing", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Throwable error) {
            JigarLog.note("gemini hidden: failed to launch " + label + ": " + error);
            Toast.makeText(context, label + " failed: " + error.getClass().getSimpleName(), Toast.LENGTH_SHORT).show();
        }
    }

    private static Object findNavigator(Object provider) {
        Field gField = findField(provider.getClass(), "g");
        if (gField != null) {
            try {
                Object val = gField.get(provider);
                if (val != null && findNoArgMethod(val.getClass(), "M") != null && findNoArgMethod(val.getClass(), "u") != null) {
                    return val;
                }
            } catch (Throwable ignored) {
            }
        }
        Class<?> cur = provider.getClass();
        while (cur != null && cur != Object.class) {
            for (Field f : cur.getDeclaredFields()) {
                try {
                    f.setAccessible(true);
                    Object val = f.get(provider);
                    if (val != null && findNoArgMethod(val.getClass(), "M") != null && findNoArgMethod(val.getClass(), "u") != null) {
                        return val;
                    }
                } catch (Throwable ignored) {
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static Field findField(Class<?> type, String name) {
        if (name == null || name.isEmpty()) return null;
        Class<?> cur = type;
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (Throwable next) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        Class<?> cur = type;
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (Throwable next) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> type, String name, Class<?> param) {
        if (name == null || name.isEmpty()) return null;
        Class<?> cur = type;
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name, param);
                m.setAccessible(true);
                return m;
            } catch (Throwable next) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }
}
