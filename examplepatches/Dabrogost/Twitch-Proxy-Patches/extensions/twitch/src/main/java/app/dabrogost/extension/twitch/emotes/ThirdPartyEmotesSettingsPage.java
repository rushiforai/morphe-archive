package app.dabrogost.extension.twitch.emotes;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Native Twitch settings destination for configuring third-party chat emotes (7TV, BTTV, FFZ),
 * animated emotes, zero-width overlays, Emote Picker, autocomplete, tap-to-preview, and caching.
 */
public final class ThirdPartyEmotesSettingsPage {
    private ThirdPartyEmotesSettingsPage() {
    }

    public static int composeRowIcon(Object twitchCallback) {
        try {
            Activity activity = findHost(twitchCallback).activity;
            for (String resName : new String[]{"emote", "ic_emote", "smiley", "settings"}) {
                int id = activity.getResources().getIdentifier(
                        resName, "drawable", activity.getPackageName());
                if (id != 0) {
                    return id;
                }
            }
        } catch (RuntimeException ignored) {
        }
        return android.R.drawable.ic_menu_gallery;
    }

    public static Object createComposeClickCallback(Object twitchCallback) {
        if (twitchCallback == null) {
            throw new IllegalArgumentException("Twitch Settings callback is missing");
        }
        Class<?> callbackType = findComposeCallbackType(twitchCallback.getClass());
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "toString": return "TwitchThirdPartyEmotesSettingsCallback";
                    case "hashCode": return System.identityHashCode(proxy);
                    case "equals": return args != null && args.length == 1 && proxy == args[0];
                    default: return null;
                }
            }
            if ("invoke".equals(method.getName()) && method.getParameterTypes().length == 0) {
                open(twitchCallback);
                return kotlinUnit(twitchCallback.getClass().getClassLoader());
            }
            throw new UnsupportedOperationException(method.toString());
        };
        return Proxy.newProxyInstance(
                twitchCallback.getClass().getClassLoader(),
                new Class<?>[]{callbackType},
                handler);
    }

    public static View createView(Object fragment) {
        Activity activity = activityFrom(fragment);
        if (activity == null) {
            throw new IllegalStateException("Third-Party Emotes settings page is not attached to an Activity");
        }

        int gap = dp(activity, 12);
        int side = dp(activity, 20);
        int bgColor = themeColor(activity, android.R.attr.colorBackground, 0xFF0E0E10);
        int primaryText = themeColor(activity, android.R.attr.textColorPrimary, 0xFFFFFFFF);
        int secondaryText = themeColor(activity, android.R.attr.textColorSecondary, 0xFFBBBBBB);

        LinearLayout page = new LinearLayout(activity);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setFocusableInTouchMode(true);
        page.setBackgroundColor(bgColor);

        LinearLayout toolbar = new LinearLayout(activity);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(side, 0, side, 0);
        TextView title = new TextView(activity);
        title.setText("Third-Party Emotes");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(primaryText);
        toolbar.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        page.addView(toolbar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 64)));

        ScrollView scroll = new ScrollView(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(side, gap, side, dp(activity, 28));
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Master Toggle
        Switch masterSwitch = addToggle(
                content, activity,
                "Enable Third-Party Emotes",
                "Master toggle for all 7TV, BTTV, and FFZ emotes in chat.",
                ThirdPartyEmoteConfig.isMasterEnabled(),
                primaryText, secondaryText, gap
        );

        sectionHeader(content, activity, "Providers", secondaryText, gap);
        Switch sevenTvSwitch = addToggle(
                content, activity,
                "7TV Emotes",
                "Show global and channel 7TV emotes.",
                ThirdPartyEmoteConfig.isSevenTvEnabled(),
                primaryText, secondaryText, gap
        );
        Switch bttvSwitch = addToggle(
                content, activity,
                "BetterTTV (BTTV) Emotes",
                "Show global, channel, and shared BTTV emotes.",
                ThirdPartyEmoteConfig.isBttvEnabled(),
                primaryText, secondaryText, gap
        );
        Switch ffzSwitch = addToggle(
                content, activity,
                "FrankerFaceZ (FFZ) Emotes",
                "Show global and room FFZ emotes.",
                ThirdPartyEmoteConfig.isFfzEnabled(),
                primaryText, secondaryText, gap
        );

        sectionHeader(content, activity, "Chat Features", secondaryText, gap);
        Switch animatedSwitch = addToggle(
                content, activity,
                "Animated Emotes",
                "Play animated GIF emotes in chat, picker, and preview cards.",
                ThirdPartyEmoteConfig.isAnimatedEnabled(),
                primaryText, secondaryText, gap
        );
        Switch zeroWidthSwitch = addToggle(
                content, activity,
                "Zero-Width / Overlay Emotes",
                "Composite zero-width overlay emotes onto the preceding emote.",
                ThirdPartyEmoteConfig.isZeroWidthEnabled(),
                primaryText, secondaryText, gap
        );
        Switch pickerSwitch = addToggle(
                content, activity,
                "Third-Party Emote Picker",
                "Add 7TV, BTTV, and FFZ tabs to Twitch's Emote Picker.",
                ThirdPartyEmoteConfig.isPickerEnabled(),
                primaryText, secondaryText, gap
        );
        Switch autocompleteSwitch = addToggle(
                content, activity,
                "Third-Party Autocomplete",
                "Include 7TV, BTTV, and FFZ emotes in :emote chat autocomplete.",
                ThirdPartyEmoteConfig.isAutocompleteEnabled(),
                primaryText, secondaryText, gap
        );
        Switch previewSwitch = addToggle(
                content, activity,
                "Tap-to-Preview (Emote Card)",
                "Tap third-party emotes in chat to open Twitch's native emote card.",
                ThirdPartyEmoteConfig.isPreviewEnabled(),
                primaryText, secondaryText, gap
        );

        sectionHeader(content, activity, "Cache & Image Loading", secondaryText, gap);
        TextView cacheStatus = new TextView(activity);
        cacheStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        cacheStatus.setTextColor(secondaryText);
        cacheStatus.setText(EmoteImageCache.getStatsSummary());
        content.addView(cacheStatus, rowParams(gap));

        LinearLayout cacheButtons = new LinearLayout(activity);
        cacheButtons.setOrientation(LinearLayout.HORIZONTAL);
        Button refreshBtn = new Button(activity);
        refreshBtn.setText("Refresh Emotes");
        Button clearBtn = new Button(activity);
        clearBtn.setText("Clear Cache");
        cacheButtons.addView(refreshBtn);
        cacheButtons.addView(clearBtn);
        content.addView(cacheButtons, rowParams(gap));

        TextView note = new TextView(activity);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setTextColor(secondaryText);
        note.setText("Re-enter a stream after toggling providers or picker/autocomplete to reload channel emote sets.");
        content.addView(note, rowParams(gap));

        final Switch[] childSwitches = {
                sevenTvSwitch, bttvSwitch, ffzSwitch,
                animatedSwitch, zeroWidthSwitch, pickerSwitch, autocompleteSwitch, previewSwitch
        };

        Runnable persistAndSync = () -> {
            boolean master = masterSwitch.isChecked();
            for (Switch child : childSwitches) {
                child.setEnabled(master);
                child.setAlpha(master ? 1f : 0.45f);
            }
            ThirdPartyEmoteConfig.saveSettings(
                    master,
                    sevenTvSwitch.isChecked(),
                    bttvSwitch.isChecked(),
                    ffzSwitch.isChecked(),
                    animatedSwitch.isChecked(),
                    pickerSwitch.isChecked(),
                    autocompleteSwitch.isChecked(),
                    zeroWidthSwitch.isChecked(),
                    previewSwitch.isChecked()
            );
        };
        persistAndSync.run();

        masterSwitch.setOnCheckedChangeListener((btn, checked) -> persistAndSync.run());
        for (Switch child : childSwitches) {
            child.setOnCheckedChangeListener((btn, checked) -> persistAndSync.run());
        }

        refreshBtn.setOnClickListener(v -> {
            ThirdPartyEmoteStore.clearAndRefreshGlobals();
            cacheStatus.setText(EmoteImageCache.getStatsSummary());
            Toast.makeText(activity, "Refreshing global 7TV / BTTV / FFZ emotes…", Toast.LENGTH_SHORT).show();
        });

        clearBtn.setOnClickListener(v -> {
            EmoteImageCache.clearCache();
            cacheStatus.setText(EmoteImageCache.getStatsSummary());
            Toast.makeText(activity, "Third-party emote image cache cleared", Toast.LENGTH_SHORT).show();
        });

        return page;
    }

    private static void sectionHeader(
            LinearLayout parent,
            Context context,
            String text,
            int color,
            int gap
    ) {
        TextView header = new TextView(context);
        header.setText(text.toUpperCase());
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        header.setTypeface(null, android.graphics.Typeface.BOLD);
        header.setTextColor(color);
        header.setPadding(0, gap, 0, dp(context, 4));
        parent.addView(header, rowParams(dp(context, 4)));
    }

    private static Switch addToggle(
            LinearLayout parent,
            Context context,
            String title,
            String subtitle,
            boolean initialValue,
            int primaryColor,
            int secondaryColor,
            int gap
    ) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);

        Switch sw = new Switch(context);
        sw.setText(title);
        sw.setTextColor(primaryColor);
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        sw.setChecked(initialValue);
        box.addView(sw, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(context);
            sub.setText(subtitle);
            sub.setTextColor(secondaryColor);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            sub.setPadding(0, dp(context, 2), 0, 0);
            box.addView(sub, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        parent.addView(box, rowParams(gap));
        return sw;
    }

    // -------------------------------------------------------------------------
    // Dynamic Twitch Settings Navigation (zero hardcoded obfuscated names)
    // -------------------------------------------------------------------------

    private static void open(Object twitchCallback) {
        Host host = findHost(twitchCallback);
        try {
            ClassLoader loader = twitchCallback.getClass().getClassLoader();
            Class<?> fragmentClass = Class.forName(
                    "app.dabrogost.extension.twitch.emotes.ThirdPartyEmotesSettingsPageFragment",
                    true,
                    loader
            );
            Object navigator = findNavigator(host.fragment, fragmentClass);
            if (navigator == null) {
                throw new IllegalStateException("Twitch settings navigator not found");
            }
            Object pageFragment = fragmentClass.getConstructor().newInstance();
            Method destination = findDestinationMethod(navigator.getClass(), fragmentClass);
            destination.setAccessible(true);
            destination.invoke(navigator, (Bundle) null, pageFragment, host.activity, "ThirdPartyEmotes");
        } catch (Throwable e) {
            Log.e(ThirdPartyEmoteConfig.TAG, "Could not open Third-Party Emotes settings page", e);
            Toast.makeText(
                    host.activity,
                    "Could not open Third-Party Emotes settings: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private static Object findNavigator(Object hostFragment, Class<?> fragmentClass) {
        if (hostFragment == null) {
            return null;
        }
        for (Class<?> type = hostFragment.getClass(); type != null; type = type.getSuperclass()) {
            String pkg = type.getName();
            if (pkg.startsWith("java.") || pkg.startsWith("android.") || pkg.startsWith("androidx.")) {
                break;
            }
            for (Field field : type.getDeclaredFields()) {
                if (field.getType().isPrimitive()) continue;
                Object value;
                try {
                    field.setAccessible(true);
                    value = field.get(hostFragment);
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    continue;
                }
                if (value == null) continue;
                if (findDestinationMethod(value.getClass(), fragmentClass) != null) {
                    return value;
                }
                Object nested = findNavigatorInFields(value, fragmentClass);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    private static Object findNavigatorInFields(Object container, Class<?> fragmentClass) {
        for (Class<?> type = container.getClass(); type != null; type = type.getSuperclass()) {
            String pkg = type.getName();
            if (pkg.startsWith("java.") || pkg.startsWith("android.") || pkg.startsWith("androidx.")) {
                break;
            }
            for (Field field : type.getDeclaredFields()) {
                if (field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(container);
                    if (value != null && findDestinationMethod(value.getClass(), fragmentClass) != null) {
                        return value;
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                }
            }
        }
        return null;
    }

    private static Method findDestinationMethod(Class<?> type, Class<?> fragmentClass) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getReturnType() != Void.TYPE) continue;
                Class<?>[] p = method.getParameterTypes();
                if (p.length == 4
                        && p[0] == Bundle.class
                        && p[1] != Object.class
                        && p[1].isAssignableFrom(fragmentClass)
                        && Activity.class.isAssignableFrom(p[2])
                        && p[3] == String.class) {
                    return method;
                }
            }
        }
        return null;
    }

    private static Host findHost(Object callback) {
        if (callback == null) throw new IllegalArgumentException("Twitch Settings callback is missing");
        for (Class<?> type = callback.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    Object candidate = field.get(callback);
                    Activity activity = activityFrom(candidate);
                    if (activity != null) return new Host(candidate, activity);
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                }
            }
        }
        if (callback instanceof Activity) return new Host(callback, (Activity) callback);
        throw new IllegalStateException("Twitch Settings callback did not retain its Fragment");
    }

    private static Activity activityFrom(Object candidate) {
        if (candidate == null) return null;
        if (candidate instanceof Activity) return (Activity) candidate;
        for (Class<?> type = candidate.getClass(); type != null; type = type.getSuperclass()) {
            for (String name : new String[]{"requireActivity", "getActivity"}) {
                try {
                    Method method = type.getDeclaredMethod(name);
                    if (method.getParameterTypes().length == 0
                            && Activity.class.isAssignableFrom(method.getReturnType())) {
                        method.setAccessible(true);
                        Object activity = method.invoke(candidate);
                        if (activity instanceof Activity) return (Activity) activity;
                    }
                } catch (NoSuchMethodException ignored) {
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                }
            }
        }
        return null;
    }

    private static Class<?> findComposeCallbackType(Class<?> callbackClass) {
        for (Class<?> type = callbackClass; type != null; type = type.getSuperclass()) {
            for (Class<?> callbackType : type.getInterfaces()) {
                for (Method method : callbackType.getMethods()) {
                    if ("invoke".equals(method.getName()) && method.getParameterTypes().length == 0
                            && method.getReturnType() == Object.class) return callbackType;
                }
            }
        }
        throw new IllegalStateException("Could not identify Twitch's Compose click callback type");
    }

    private static Object kotlinUnit(ClassLoader loader) {
        try {
            return Class.forName("kotlin.Unit", false, loader).getField("INSTANCE").get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not return Kotlin Unit from Settings callback", e);
        }
    }

    private static LinearLayout.LayoutParams rowParams(int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = bottom;
        return params;
    }

    private static int themeColor(Context context, int attr, int fallback) {
        TypedValue value = new TypedValue();
        if (!context.getTheme().resolveAttribute(attr, value, true)) {
            return fallback;
        }
        if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return value.data;
        }
        if (value.resourceId != 0) {
            return context.getColor(value.resourceId);
        }
        return fallback;
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    private static final class Host {
        final Object fragment;
        final Activity activity;

        Host(Object fragment, Activity activity) {
            this.fragment = fragment;
            this.activity = activity;
        }
    }
}
