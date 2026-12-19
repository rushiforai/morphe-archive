package app.dabrogost.extension.twitch.proxy;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/** Native Twitch settings destination and multi-protocol proxy configuration form. */
public final class ProxySettingsPage {
    private static final ProxyConfig.ProxyProtocol[] PROTOCOLS =
            ProxyConfig.ProxyProtocol.values();

    private ProxySettingsPage() {
    }

    public static int composeRowIcon(Object twitchCallback) {
        try {
            Activity activity = findHost(twitchCallback).activity;
            int twitchIcon = activity.getResources().getIdentifier(
                    "settings", "drawable", activity.getPackageName());
            if (twitchIcon != 0) {
                return twitchIcon;
            }
        } catch (RuntimeException ignored) {
            // Fall back to a platform icon if Twitch changes its callback structure.
        }
        return android.R.drawable.ic_menu_manage;
    }

    public static Object createComposeClickCallback(Object twitchCallback) {
        if (twitchCallback == null) {
            throw new IllegalArgumentException("Twitch Settings callback is missing");
        }
        Class<?> callbackType = findComposeCallbackType(twitchCallback.getClass());
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "toString": return "TwitchProxySettingsCallback";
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

    /** Called by the patch-injected Fragment subclass when Twitch pushes this destination. */
    public static View createView(Object fragment) {
        Activity activity = activityFrom(fragment);
        if (activity == null) {
            throw new IllegalStateException("Proxy settings page is not attached to an Activity");
        }
        int gap = dp(activity, 12);
        int side = dp(activity, 20);
        int bgColor = themeColor(activity, android.R.attr.colorBackground, 0xFF0E0E10);
        int primaryText = themeColor(activity, android.R.attr.textColorPrimary, 0xFFFFFFFF);
        int secondaryText = themeColor(activity, android.R.attr.textColorSecondary, 0xFFBBBBBB);
        boolean darkTheme = isDarkColor(bgColor);
        // Avoid 0xFF18181B / 0xFF1F1F23 / 0xFF26262C which AmoledBlackPatch rewrites to #000000.
        int dropdownBg = darkTheme ? 0xFF1A1A1E : 0xFFF4F4F6;
        int dropdownBorder = darkTheme ? 0xFF3E3E46 : 0xFFD0D0D8;

        LinearLayout page = new LinearLayout(activity);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setFocusableInTouchMode(true);
        page.setBackgroundColor(bgColor);

        LinearLayout toolbar = new LinearLayout(activity);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(activity, 20), 0, side, 0);
        TextView title = new TextView(activity);
        title.setText("Proxy");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(primaryText);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        toolbar.addView(title, titleParams);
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

        Switch enable = new Switch(activity);
        enable.setText("Enable Split-Tunnel Proxy");
        enable.setTextColor(primaryText);
        enable.setChecked(ProxyConfig.isEnabledFlag());
        content.addView(enable, rowParams(gap));

        label(content, activity, "Protocol", gap, secondaryText);
        Spinner protocolSpinner = new Spinner(activity);
        String[] protocolLabels = new String[PROTOCOLS.length];
        for (int i = 0; i < PROTOCOLS.length; i++) {
            protocolLabels[i] = PROTOCOLS[i].displayName;
        }
        ArrayAdapter<String> protocolAdapter = new ArrayAdapter<String>(
                activity, android.R.layout.simple_spinner_item, protocolLabels) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                if (view instanceof TextView) {
                    TextView tv = (TextView) view;
                    tv.setTextColor(primaryText);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                    tv.setPadding(dp(activity, 4), dp(activity, 10), dp(activity, 4), dp(activity, 10));
                }
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                if (view instanceof TextView) {
                    TextView tv = (TextView) view;
                    tv.setTextColor(primaryText);
                    tv.setBackgroundColor(Color.TRANSPARENT);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                    tv.setPadding(dp(activity, 14), dp(activity, 12), dp(activity, 14), dp(activity, 12));
                }
                return view;
            }
        };
        protocolAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        protocolSpinner.setAdapter(protocolAdapter);
        GradientDrawable popupBg = new GradientDrawable();
        popupBg.setColor(dropdownBg);
        popupBg.setCornerRadius(dp(activity, 8));
        popupBg.setStroke(dp(activity, 1), dropdownBorder);
        protocolSpinner.setPopupBackgroundDrawable(popupBg);
        protocolSpinner.addOnLayoutChangeListener((v, left, top, right, bottom, ol, ot, or_, ob) -> {
            int width = right - left;
            if (width > 0 && protocolSpinner.getDropDownWidth() != width) {
                protocolSpinner.setDropDownWidth(width);
            }
        });
        content.addView(protocolSpinner, rowParams(gap));

        EditText hostInput = field(activity, "proxy.example.com or full proxy URL",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI,
                primaryText, secondaryText);
        EditText portInput = field(activity, "443", InputType.TYPE_CLASS_NUMBER,
                primaryText, secondaryText);
        EditText userInput = field(activity, "Username (optional)",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                primaryText, secondaryText);
        EditText passInput = field(activity, "Password (optional)",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD,
                primaryText, secondaryText);
        passInput.setTransformationMethod(PasswordTransformationMethod.getInstance());

        CheckBox showPass = new CheckBox(activity);
        showPass.setText("Show password");
        showPass.setTextColor(secondaryText);
        showPass.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int selStart = passInput.getSelectionStart();
            int selEnd = passInput.getSelectionEnd();
            passInput.setTransformationMethod(
                    isChecked ? null : PasswordTransformationMethod.getInstance());
            if (selStart >= 0 && selEnd >= 0) {
                passInput.setSelection(selStart, selEnd);
            }
        });

        label(content, activity, "Host (or paste https://, http://, socks5://, socks5h://, socks4a://, socks4:// URL)",
                gap, secondaryText);
        content.addView(hostInput, rowParams(gap));
        label(content, activity, "Port", gap, secondaryText);
        content.addView(portInput, rowParams(gap));
        label(content, activity, "Username (optional)", gap, secondaryText);
        content.addView(userInput, rowParams(gap));
        label(content, activity, "Password (optional)", gap, secondaryText);
        content.addView(passInput, rowParams(dp(activity, 4)));
        content.addView(showPass, rowParams(gap));

        final boolean[] syncingFields = {true};
        ProxyConfig.ParsedProxy saved = ProxyConfig.getConfiguredProxy();
        if (saved != null) {
            protocolSpinner.setSelection(protocolIndex(saved.protocol));
            hostInput.setText(saved.host);
            portInput.setText(String.valueOf(saved.port));
            if (saved.username != null) userInput.setText(saved.username);
            if (saved.password != null) passInput.setText(saved.password);
        } else {
            protocolSpinner.setSelection(protocolIndex(ProxyConfig.ProxyProtocol.HTTPS));
            String raw = ProxyConfig.getConfiguredUrl();
            if (raw != null && !raw.isEmpty()) hostInput.setText(raw);
            portInput.setText(String.valueOf(ProxyConfig.ProxyProtocol.HTTPS.defaultPort));
        }
        updatePasswordFieldForProtocol(
                selectedProtocol(protocolSpinner), passInput, showPass);
        syncingFields[0] = false;

        protocolSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (syncingFields[0]) {
                    return;
                }
                ProxyConfig.ProxyProtocol proto = selectedProtocol(protocolSpinner);
                String currentPort = portInput.getText().toString().trim();
                if (currentPort.isEmpty() || isDefaultProtocolPort(currentPort)) {
                    portInput.setText(String.valueOf(proto.defaultPort));
                }
                portInput.setHint(String.valueOf(proto.defaultPort));
                updatePasswordFieldForProtocol(proto, passInput, showPass);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        hostInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (syncingFields[0] || s == null) {
                    return;
                }
                String text = s.toString().trim();
                if (!text.contains("://")) {
                    return;
                }
                try {
                    ProxyConfig.ParsedProxy parsed = ProxyConfig.parseProxyUrl(text);
                    syncingFields[0] = true;
                    try {
                        protocolSpinner.setSelection(protocolIndex(parsed.protocol));
                        hostInput.setText(parsed.host);
                        hostInput.setSelection(parsed.host.length());
                        portInput.setText(String.valueOf(parsed.port));
                        portInput.setHint(String.valueOf(parsed.protocol.defaultPort));
                        if (parsed.username != null) {
                            userInput.setText(parsed.username);
                        }
                        if (parsed.password != null) {
                            passInput.setText(parsed.password);
                        } else if (parsed.protocol.isSocks4()) {
                            passInput.setText("");
                        }
                        updatePasswordFieldForProtocol(parsed.protocol, passInput, showPass);
                    } finally {
                        syncingFields[0] = false;
                    }
                } catch (IllegalArgumentException ignored) {
                    // User may still be typing the URL; validate on Test or Save.
                }
            }
        });

        TextView status = new TextView(activity);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        status.setTextColor(secondaryText);
        status.setPadding(0, gap, 0, gap);
        status.setText(statusText());
        content.addView(status, rowParams(gap));

        TextView help = new TextView(activity);
        help.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        help.setTextColor(secondaryText);
        help.setText("Supports HTTPS, HTTP, SOCKS5, SOCKS5h, SOCKS4a, and SOCKS4 proxies. "
                + "Only Twitch playback-token and HLS playlist requests use this proxy; "
                + "video CDN segments stay direct. Disable the proxy temporarily for "
                + "subscriber-only streams.");
        content.addView(help, rowParams(gap));

        LinearLayout actions = new LinearLayout(activity);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        actions.setPadding(side, gap, side, gap);
        Button test = new Button(activity);
        test.setText("Test");
        Button save = new Button(activity);
        save.setText("Save");
        actions.addView(test);
        actions.addView(save);
        page.addView(actions, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final AtomicInteger testSeq = new AtomicInteger(0);

        test.setOnClickListener(v -> {
            final ProxyConfig.ProxyProtocol proto = selectedProtocol(protocolSpinner);
            final String candidate;
            try {
                candidate = ProxyConfig.buildProxyUrl(
                        proto,
                        hostInput.getText().toString(),
                        portInput.getText().toString(),
                        userInput.getText().toString(),
                        proto.isSocks4() ? "" : passInput.getText().toString()
                );
            } catch (IllegalArgumentException e) {
                status.setText("Error: " + e.getMessage());
                return;
            }
            if (candidate.isEmpty()) {
                status.setText("Error: Enter a proxy host or URL first");
                return;
            }
            final int runId = testSeq.incrementAndGet();
            test.setEnabled(false);
            status.setText("Testing " + proto.scheme.toUpperCase(Locale.ROOT)
                    + " tunnel to usher.ttvnw.net…");
            Thread worker = new Thread(() -> {
                String result = HttpsProxyTlsHelper.runSelfTest(candidate);
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()
                            && testSeq.get() == runId) {
                        test.setEnabled(true);
                        status.setText(result);
                    }
                });
            }, "morphe-proxy-test");
            worker.setDaemon(true);
            worker.start();
        });

        save.setOnClickListener(v -> {
            testSeq.incrementAndGet();
            try {
                ProxyConfig.ProxyProtocol proto = selectedProtocol(protocolSpinner);
                String candidate = ProxyConfig.buildProxyUrl(
                        proto,
                        hostInput.getText().toString(),
                        portInput.getText().toString(),
                        userInput.getText().toString(),
                        proto.isSocks4() ? "" : passInput.getText().toString()
                );
                ProxyConfig.saveSettings(enable.isChecked(), candidate);
                ProxyConfig.ParsedProxy active = ProxyConfig.getActiveProxy();
                String toastMsg = active != null
                        ? active.protocol.scheme.toUpperCase(Locale.ROOT) + " proxy enabled"
                        : "Proxy disabled";
                Toast.makeText(activity, toastMsg, Toast.LENGTH_SHORT).show();
                navigateBack(activity);
            } catch (IllegalArgumentException | IllegalStateException e) {
                status.setText("Error: " + e.getMessage());
            }
        });
        return page;
    }

    private static ProxyConfig.ProxyProtocol selectedProtocol(Spinner spinner) {
        int pos = spinner.getSelectedItemPosition();
        if (pos >= 0 && pos < PROTOCOLS.length) {
            return PROTOCOLS[pos];
        }
        return ProxyConfig.ProxyProtocol.HTTPS;
    }

    private static int protocolIndex(ProxyConfig.ProxyProtocol protocol) {
        for (int i = 0; i < PROTOCOLS.length; i++) {
            if (PROTOCOLS[i] == protocol) {
                return i;
            }
        }
        return 0;
    }

    private static boolean isDefaultProtocolPort(String portText) {
        for (ProxyConfig.ProxyProtocol p : PROTOCOLS) {
            if (String.valueOf(p.defaultPort).equals(portText)) {
                return true;
            }
        }
        return false;
    }

    private static void updatePasswordFieldForProtocol(
            ProxyConfig.ProxyProtocol proto,
            EditText passInput,
            CheckBox showPass
    ) {
        boolean supportsPassword = !proto.isSocks4();
        passInput.setEnabled(supportsPassword);
        showPass.setEnabled(supportsPassword);
        passInput.setHint(supportsPassword ? "Password (optional)" : "Not used by SOCKS4/SOCKS4a");
        if (!supportsPassword) {
            passInput.setText("");
        }
    }

    private static void navigateBack(Activity activity) {
        try {
            Method getDispatcher = activity.getClass().getMethod("getOnBackPressedDispatcher");
            Object dispatcher = getDispatcher.invoke(activity);
            if (dispatcher != null) {
                Method onBackPressed = dispatcher.getClass().getMethod("onBackPressed");
                onBackPressed.invoke(dispatcher);
                return;
            }
        } catch (Throwable ignored) {
            // Fall through to Activity.onBackPressed() on non-ComponentActivity hosts.
        }
        activity.onBackPressed();
    }

    private static void open(Object twitchCallback) {
        Host host = findHost(twitchCallback);
        try {
            ClassLoader loader = twitchCallback.getClass().getClassLoader();
            Class<?> fragmentClass = Class.forName(
                    "app.dabrogost.extension.twitch.proxy.ProxySettingsPageFragment", true, loader);
            Object navigator = findNavigator(host.fragment, fragmentClass);
            if (navigator == null) {
                throw new IllegalStateException("Twitch settings navigator not found");
            }

            Object pageFragment = fragmentClass.getConstructor().newInstance();
            Method destination = findDestinationMethod(navigator.getClass(), fragmentClass);
            destination.setAccessible(true);
            destination.invoke(navigator, (Bundle) null, pageFragment, host.activity, "Proxy");
        } catch (Throwable e) {
            Log.e(ProxyConfig.TAG, "Could not open the Proxy settings page", e);
            Toast.makeText(
                    host.activity,
                    "Could not open Proxy settings: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    static Object findNavigator(Object hostFragment, Class<?> fragmentClass) {
        if (hostFragment == null) {
            return null;
        }
        // Check direct fields of the settings fragment first (depth 1) and their fields (depth 2,
        // e.g. MainSettingsFragmentV2.router -> router.navigator), avoiding hardcoded obfuscated names.
        for (Class<?> type = hostFragment.getClass(); type != null; type = type.getSuperclass()) {
            String pkg = type.getName();
            if (pkg.startsWith("java.") || pkg.startsWith("android.") || pkg.startsWith("androidx.")) {
                break;
            }
            for (Field field : type.getDeclaredFields()) {
                if (field.getType().isPrimitive()) {
                    continue;
                }
                Object value;
                try {
                    field.setAccessible(true);
                    value = field.get(hostFragment);
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    continue;
                }
                if (value == null) {
                    continue;
                }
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
                if (field.getType().isPrimitive()) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(container);
                    if (value != null && findDestinationMethod(value.getClass(), fragmentClass) != null) {
                        return value;
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // Continue scanning remaining fields.
                }
            }
        }
        return null;
    }

    static Method findDestinationMethod(Class<?> type, Class<?> fragmentClass) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getReturnType() != Void.TYPE) {
                    continue;
                }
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
                    // Try the callback's other captured values.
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
                    // Continue through base fragment classes.
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // This field is not the active Twitch Fragment.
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

    private static void label(
            LinearLayout parent,
            Context context,
            String text,
            int top,
            int textColor
    ) {
        TextView label = new TextView(context);
        label.setText(text);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        label.setTextColor(textColor);
        label.setPadding(0, top, 0, 0);
        parent.addView(label, rowParams(0));
    }

    private static EditText field(
            Context context,
            String hint,
            int inputType,
            int textColor,
            int hintColor
    ) {
        EditText input = new EditText(context);
        input.setHint(hint);
        input.setInputType(inputType);
        input.setSingleLine(true);
        input.setTextColor(textColor);
        input.setHintTextColor(hintColor);
        return input;
    }

    private static String statusText() {
        String notice = ProxyConfig.getStatusNotice();
        if (notice != null && !notice.isEmpty()) {
            return "Notice: " + notice;
        }
        ProxyConfig.ParsedProxy active = ProxyConfig.getActiveProxy();
        return active != null ? "Active: " + active.maskedDescription()
                : "Status: Disabled (direct connection)";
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

    private static boolean isDarkColor(int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        return (r * 299 + g * 587 + b * 114) / 1000 < 128;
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
