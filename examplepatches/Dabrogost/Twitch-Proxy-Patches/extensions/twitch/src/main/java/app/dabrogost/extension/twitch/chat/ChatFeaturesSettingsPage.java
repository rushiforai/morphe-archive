package app.dabrogost.extension.twitch.chat;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Native Twitch settings destination for configuring Show Deleted Messages (Mod / Strikethrough /
 * Grey) and Mention Highlighting + Custom Highlight Color live at runtime.
 */
public final class ChatFeaturesSettingsPage {
    private static final String[] PRESET_HEX_COLORS = {
            "#9146FF", // Twitch Purple
            "#E91916", // Red
            "#FF6B00", // Orange
            "#FFB800", // Gold
            "#00AD03", // Green
            "#1F69FF", // Blue
            "#FF4F9A", // Pink
            "#00B8A9", // Teal
    };

    private ChatFeaturesSettingsPage() {
    }

    public static int composeRowIcon(Object twitchCallback) {
        try {
            Activity activity = findHost(twitchCallback).activity;
            for (String resName : new String[]{"ic_chat", "chat", "ic_chat_settings", "settings"}) {
                int id = activity.getResources().getIdentifier(
                        resName, "drawable", activity.getPackageName());
                if (id != 0) {
                    return id;
                }
            }
        } catch (RuntimeException ignored) {
        }
        return android.R.drawable.ic_menu_edit;
    }

    public static Object createComposeClickCallback(Object twitchCallback) {
        if (twitchCallback == null) {
            throw new IllegalArgumentException("Twitch Settings callback is missing");
        }
        Class<?> callbackType = findComposeCallbackType(twitchCallback.getClass());
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "toString": return "TwitchChatFeaturesSettingsCallback";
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
            throw new IllegalStateException("Chat Features settings page is not attached to an Activity");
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
        title.setText("Chat Features");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTypeface(null, Typeface.BOLD);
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

        // ---------------------------------------------------------------------
        // 1. Deleted Messages section
        // ---------------------------------------------------------------------
        if (ChatFeaturesConfig.isShowDeletedPatchEnabled()) {
            sectionHeader(content, activity, "Deleted Messages", secondaryText, gap);

            Switch showDeletedSwitch = addToggle(
                    content, activity,
                    "Show Deleted Messages",
                    "Keep messages deleted by moderators or timeouts visible in chat.",
                    ChatFeaturesConfig.isShowDeletedEnabled(),
                    primaryText, secondaryText, gap
            );

            TextView styleLabel = new TextView(activity);
            styleLabel.setText("Deleted-message style");
            styleLabel.setTextColor(primaryText);
            styleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            styleLabel.setTypeface(null, Typeface.BOLD);
            content.addView(styleLabel, rowParams(dp(activity, 6)));

            RadioGroup styleGroup = new RadioGroup(activity);
            styleGroup.setOrientation(RadioGroup.VERTICAL);
            ChatFeaturesConfig.DeletedMessageStyle currentStyle =
                    ChatFeaturesConfig.getDeletedMessageStyle();

            ChatFeaturesConfig.DeletedMessageStyle[] styles =
                    ChatFeaturesConfig.DeletedMessageStyle.values();
            final RadioButton[] radioButtons = new RadioButton[styles.length];
            for (int i = 0; i < styles.length; i++) {
                final ChatFeaturesConfig.DeletedMessageStyle st = styles[i];
                RadioButton rb = new RadioButton(activity);
                rb.setId(View.generateViewId());
                rb.setText(st.label + "  \u2014  " + st.description);
                rb.setTextColor(primaryText);
                rb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                rb.setPadding(dp(activity, 6), dp(activity, 8), dp(activity, 4), dp(activity, 8));
                rb.setChecked(st == currentStyle);
                rb.setEnabled(showDeletedSwitch.isChecked());
                styleGroup.addView(rb, rowParams(dp(activity, 4)));
                radioButtons[i] = rb;

                rb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        ChatFeaturesConfig.setDeletedMessageStyle(st);
                        ChatViewEnhancer.scheduleRefreshAll();
                    }
                });
            }
            content.addView(styleGroup, rowParams(gap));

            showDeletedSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                ChatFeaturesConfig.setShowDeletedEnabled(isChecked);
                for (RadioButton rb : radioButtons) {
                    rb.setEnabled(isChecked);
                }
                ChatViewEnhancer.scheduleRefreshAll();
            });
        }

        // ---------------------------------------------------------------------
        // 2. Mention Highlighting section
        // ---------------------------------------------------------------------
        if (ChatFeaturesConfig.isMentionHighlightPatchEnabled()) {
            sectionHeader(content, activity, "Mention Highlighting", secondaryText, gap);

            Switch mentionSwitch = addToggle(
                    content, activity,
                    "Highlight Mentions",
                    "Highlight chat messages that mention your username or reply to you.",
                    ChatFeaturesConfig.isMentionHighlightEnabled(),
                    primaryText, secondaryText, gap
            );

            TextView colorLabel = new TextView(activity);
            colorLabel.setText("Mention highlight color");
            colorLabel.setTextColor(primaryText);
            colorLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            colorLabel.setTypeface(null, Typeface.BOLD);
            content.addView(colorLabel, rowParams(dp(activity, 6)));

            // Live sample preview row
            LinearLayout previewRow = new LinearLayout(activity);
            previewRow.setOrientation(LinearLayout.HORIZONTAL);
            previewRow.setGravity(Gravity.CENTER_VERTICAL);
            previewRow.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));

            View previewBar = new View(activity);
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(activity, 4), dp(activity, 20));
            barLp.rightMargin = dp(activity, 10);
            previewRow.addView(previewBar, barLp);

            TextView previewText = new TextView(activity);
            String detectedUser = ChatFeaturesStore.getCurrentUserDisplayName();
            if (detectedUser == null || detectedUser.isEmpty()) {
                detectedUser = ChatFeaturesStore.getCurrentUserLogin();
            }
            String sampleMention = (detectedUser != null && !detectedUser.isEmpty())
                    ? "@" + detectedUser : "@YourName";
            previewText.setText("Chatter: " + sampleMention + " hey check this out!");
            previewText.setTextColor(primaryText);
            previewText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            previewRow.addView(previewText, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            content.addView(previewRow, rowParams(gap));

            // Custom hex input
            EditText hexInput = new EditText(activity);
            hexInput.setSingleLine(true);
            hexInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            hexInput.setHint("#RRGGBB or #AARRGGBB");
            hexInput.setTextColor(primaryText);
            hexInput.setHintTextColor(secondaryText);
            hexInput.setText(ChatFeaturesConfig.getMentionColorHex());

            Runnable updatePreview = () -> {
                String currentHex = ChatFeaturesConfig.getMentionColorHex();
                int fill = ChatFeaturesConfig.deriveRowFillColor(currentHex);
                int accent = ChatFeaturesConfig.deriveAccentBarColor(currentHex);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(fill);
                bg.setCornerRadius(dp(activity, 6));
                previewRow.setBackground(bg);

                GradientDrawable barBg = new GradientDrawable();
                barBg.setColor(accent);
                barBg.setCornerRadius(dp(activity, 2));
                previewBar.setBackground(barBg);
            };
            updatePreview.run();

            // Preset swatches row
            LinearLayout swatchRow = new LinearLayout(activity);
            swatchRow.setOrientation(LinearLayout.HORIZONTAL);
            swatchRow.setGravity(Gravity.CENTER_VERTICAL);
            int swatchSize = dp(activity, 32);
            int swatchGap = dp(activity, 8);
            for (final String presetHex : PRESET_HEX_COLORS) {
                View swatch = new View(activity);
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(ChatFeaturesConfig.parseHexColorOrDefault(
                        presetHex, ChatFeaturesConfig.FALLBACK_MENTION_COLOR_RGB));
                circle.setStroke(dp(activity, 1), 0x66FFFFFF);
                swatch.setBackground(circle);
                swatch.setOnClickListener(v -> {
                    ChatFeaturesConfig.setMentionColorHex(presetHex);
                    hexInput.setText(presetHex);
                    updatePreview.run();
                    ChatViewEnhancer.scheduleRefreshAll();
                });
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(swatchSize, swatchSize);
                slp.rightMargin = swatchGap;
                swatchRow.addView(swatch, slp);
            }
            content.addView(swatchRow, rowParams(gap));

            // Hex input + Apply/Reset row
            content.addView(hexInput, rowParams(dp(activity, 8)));

            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            Button applyBtn = new Button(activity);
            applyBtn.setText("Apply Color");
            applyBtn.setOnClickListener(v -> {
                String raw = hexInput.getText() != null ? hexInput.getText().toString() : "";
                if (ChatFeaturesConfig.setMentionColorHex(raw)) {
                    String norm = ChatFeaturesConfig.getMentionColorHex();
                    hexInput.setText(norm);
                    updatePreview.run();
                    ChatViewEnhancer.scheduleRefreshAll();
                    Toast.makeText(activity, "Mention color set to " + norm, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(activity, "Enter a valid #RRGGBB or #AARRGGBB hex color",
                            Toast.LENGTH_SHORT).show();
                }
            });
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            btnLp.rightMargin = dp(activity, 8);
            actions.addView(applyBtn, btnLp);

            Button resetBtn = new Button(activity);
            resetBtn.setText("Reset Default");
            resetBtn.setOnClickListener(v -> {
                ChatFeaturesConfig.resetMentionColorToDefault();
                hexInput.setText(ChatFeaturesConfig.getMentionColorHex());
                updatePreview.run();
                ChatViewEnhancer.scheduleRefreshAll();
                Toast.makeText(activity, "Mention color reset", Toast.LENGTH_SHORT).show();
            });
            actions.addView(resetBtn, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            content.addView(actions, rowParams(gap));

            mentionSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                ChatFeaturesConfig.setMentionHighlightEnabled(isChecked);
                hexInput.setEnabled(isChecked);
                applyBtn.setEnabled(isChecked);
                resetBtn.setEnabled(isChecked);
                ChatViewEnhancer.scheduleRefreshAll();
            });
            boolean enabled = mentionSwitch.isChecked();
            hexInput.setEnabled(enabled);
            applyBtn.setEnabled(enabled);
            resetBtn.setEnabled(enabled);
        }

        // ---------------------------------------------------------------------
        // 3. Channel Points Auto-Claim section
        // ---------------------------------------------------------------------
        if (ChatFeaturesConfig.isAutoClaimPointsPatchEnabled()) {
            sectionHeader(content, activity, "Channel Points", secondaryText, gap);

            Switch autoClaimSwitch = addToggle(
                    content, activity,
                    "Auto-Claim Bonus Chests",
                    "Automatically claim Channel Points bonus chests in chat, fullscreen, and background playback.",
                    ChatFeaturesConfig.isAutoClaimPointsEnabled(),
                    primaryText, secondaryText, gap
            );
            autoClaimSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                    ChatFeaturesConfig.setAutoClaimPointsEnabled(isChecked));
        }

        return page;
    }

    private static void sectionHeader(
            LinearLayout parent,
            Context ctx,
            String text,
            int color,
            int gap
    ) {
        TextView header = new TextView(ctx);
        header.setText(text);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        header.setTypeface(null, Typeface.BOLD);
        header.setAllCaps(true);
        header.setTextColor(color);
        LinearLayout.LayoutParams lp = rowParams(dp(ctx, 8));
        lp.topMargin = gap;
        parent.addView(header, lp);
    }

    private static Switch addToggle(
            LinearLayout parent,
            Context ctx,
            String titleText,
            String subtitleText,
            boolean initialChecked,
            int primaryColor,
            int secondaryColor,
            int gap
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(ctx, 4), 0, dp(ctx, 4));

        LinearLayout labels = new LinearLayout(ctx);
        labels.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(ctx);
        title.setText(titleText);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTextColor(primaryColor);
        labels.addView(title);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            TextView sub = new TextView(ctx);
            sub.setText(subtitleText);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            sub.setTextColor(secondaryColor);
            labels.addView(sub);
        }

        row.addView(labels, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = new Switch(ctx);
        sw.setChecked(initialChecked);
        row.addView(sw, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        parent.addView(row, rowParams(gap));
        return sw;
    }

    private static void open(Object twitchCallback) {
        Host host = findHost(twitchCallback);
        try {
            ClassLoader loader = host.fragment != null
                    ? host.fragment.getClass().getClassLoader()
                    : host.activity.getClassLoader();
            Class<?> fragmentClass = Class.forName(
                    "app.dabrogost.extension.twitch.chat.ChatFeaturesSettingsPageFragment",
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
            destination.invoke(navigator, (Bundle) null, pageFragment, host.activity, "ChatFeatures");
        } catch (Throwable e) {
            Log.e(ChatFeaturesConfig.TAG, "Could not open Chat Features settings page", e);
            Toast.makeText(
                    host.activity,
                    "Could not open Chat Features settings: " + e.getMessage(),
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
