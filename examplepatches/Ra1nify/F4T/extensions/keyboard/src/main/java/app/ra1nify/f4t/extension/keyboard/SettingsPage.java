package app.ra1nify.f4t.extension.keyboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** F4T settings page hosted in the borrowed document activity. */
final class SettingsPage {

    private static final String COUI_CARD = "com.coui.appcompat.cardview.COUICardView";
    private static final String COUI_SWITCH = "com.coui.appcompat.couiswitch.COUISwitch";
    private static final String COUI_SEEK_BAR = "com.coui.appcompat.seekbar.COUISeekBar";

    private SettingsPage() {
    }

    static View create(Activity activity) {
        int primary = SettingsEntry.resolveThemeColor(activity, android.R.attr.textColorPrimary, Color.BLACK);
        int secondary = SettingsEntry.resolveThemeColor(activity, android.R.attr.textColorSecondary, Color.GRAY);
        int themeBackground = SettingsEntry.resolveThemeColor(activity,
                android.R.attr.windowBackground, Color.WHITE);
        int pageBackground = resolveColor(activity, "coui_color_background_with_card", themeBackground);
        int cardBackground = resolveColor(activity, "coui_color_card_background", themeBackground);

        String page = null;
        try {
            if (activity.getIntent() != null) {
                page = activity.getIntent().getStringExtra(SettingsEntry.EXTRA_PAGE_TYPE);
            }
        } catch (Throwable ignored) {
        }
        boolean all = page == null || SettingsEntry.PAGE_SETTINGS.equals(page);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(pageBackground);

        EditText imeAnchor = createImeAnchor(activity);
        root.addView(createTopBar(activity, pageBackground, primary,
                statusBarHeight(activity), imeAnchor, pageTitle(activity, page),
                !SettingsEntry.PAGE_ENHANCEMENTS.equals(page)));

        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setFillViewport(true);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int side = dp(activity, 16);
        content.setPadding(side, 0, side, dp(activity, 16) + navigationBarHeight(activity));

        if (all || SettingsEntry.PAGE_LIQUID_GLASS.equals(page)) {
            addLiquidGlassPage(activity, content, primary, secondary, cardBackground, !all);
        }
        if (all || SettingsEntry.PAGE_KEYBOARD_SOUNDS.equals(page)) {
            addSoundsPage(activity, content, primary, secondary, cardBackground);
        }
        if (all || SettingsEntry.PAGE_KEYBOARD_EFFECTS.equals(page)) {
            addEffectsPage(activity, content, primary, secondary, cardBackground, !all);
        }
        if (all || SettingsEntry.PAGE_ENHANCEMENTS.equals(page)) {
            addEnhancementsPage(activity, content, primary, secondary, cardBackground);
        }
        if (all) {
            addBotReference(activity, content, cardBackground, secondary);
        }

        scroll.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        root.addView(scroll);
        root.addView(imeAnchor);
        return root;
    }

    private static String pageTitle(Activity activity, String page) {
        if (SettingsEntry.PAGE_LIQUID_GLASS.equals(page)) {
            return KbStrings.get(activity, "f4t_kb_entry_liquid", "Liquid Glass Settings");
        }
        if (SettingsEntry.PAGE_KEYBOARD_EFFECTS.equals(page)) {
            return KbStrings.get(activity, "f4t_kb_entry_effects", "Keyboard Effects Settings");
        }
        if (SettingsEntry.PAGE_KEYBOARD_SOUNDS.equals(page)) {
            return KbStrings.get(activity, "f4t_kb_entry_sounds", "Keyboard Sound Settings");
        }
        if (SettingsEntry.PAGE_ENHANCEMENTS.equals(page)) {
            return KbStrings.get(activity, "f4t_kb_entry_enhancements", "Feature Enhancements");
        }
        return "F4T Keyboard";
    }

    // ---- COUI scaffold -------------------------------------------------------

    private static EditText createImeAnchor(Activity activity) {
        EditText anchor = new EditText(activity);
        anchor.setLayoutParams(new LinearLayout.LayoutParams(dp(activity, 1), dp(activity, 1)));
        anchor.setAlpha(0f);
        anchor.setBackground(null);
        anchor.setInputType(InputType.TYPE_CLASS_TEXT);
        anchor.setImeOptions(EditorInfo.IME_ACTION_DONE);
        return anchor;
    }

    /**
     * Top bar with the same keyboard show/hide preview action the realOS pages have. The three
     * controls share one horizontal row so the preview button is vertically aligned with the
     * back button.
     */
    private static View createTopBar(Activity activity, int background, int titleColor,
                                     int statusBarHeight, EditText imeAnchor, String title,
                                     boolean showPreview) {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(background);
        bar.setPadding(dp(activity, 4), statusBarHeight, dp(activity, 4), 0);

        ImageView back = new ImageView(activity);
        Drawable backIcon = resolveHomeAsUpIcon(activity);
        if (backIcon != null) back.setImageDrawable(backIcon);
        back.setColorFilter(titleColor);
        back.setContentDescription("Back");
        back.setPadding(dp(activity, 12), dp(activity, 12), dp(activity, 12), dp(activity, 12));
        back.setOnClickListener(v -> activity.finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));

        TextView titleView = new TextView(activity);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(titleColor);
        titleView.setSingleLine(true);
        titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.leftMargin = dp(activity, 4);
        bar.addView(titleView, titleParams);

        if (showPreview) {
            ImageView preview = new ImageView(activity);
            Drawable icon = resolveDrawable(activity, "ic_keyboard_black_24dp");
            if (icon == null) icon = resolveDrawable(activity, "ic_keyboard");
            if (icon != null) preview.setImageDrawable(icon);
            preview.setColorFilter(titleColor);
            preview.setContentDescription("Show or hide the keyboard");
            preview.setPadding(dp(activity, 12), dp(activity, 12), dp(activity, 12), dp(activity, 12));
            preview.setOnClickListener(v -> toggleIme(activity, imeAnchor));
            bar.addView(preview, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
            return bar;
        }
        return bar;
    }

    private static void toggleIme(Activity activity, EditText anchor) {
        InputMethodManager imm = (InputMethodManager)
                activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm == null) return;
        if (!isImeVisible(anchor)) {
            anchor.requestFocus();
            // Posted: the IME only accepts the show request once the anchor has focus.
            anchor.post(() -> imm.showSoftInput(anchor, InputMethodManager.SHOW_IMPLICIT));
        } else {
            imm.hideSoftInputFromWindow(anchor.getWindowToken(), 0);
            anchor.clearFocus();
        }
    }

    private static boolean isImeVisible(View anchor) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsets insets = anchor.getRootWindowInsets();
                return insets != null
                        && insets.isVisible(android.view.WindowInsets.Type.ime());
            }
            android.graphics.Rect visible = new android.graphics.Rect();
            anchor.getWindowVisibleDisplayFrame(visible);
            View root = anchor.getRootView();
            return root.getHeight() - visible.bottom > root.getHeight() / 4;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static View createCouiView(Activity activity, String className) {
        try {
            Class<?> cls = Class.forName(className, false, activity.getClassLoader());
            return (View) cls.getConstructor(android.content.Context.class).newInstance(activity);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void invoke(Object target, String name, Class<?> parameterType, Object argument) {
        try {
            for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    c.getMethod(name, parameterType).invoke(target, argument);
                    return;
                } catch (NoSuchMethodException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static int resolveColor(Activity activity, String name, int fallback) {
        try {
            int id = activity.getResources().getIdentifier(name, "color", activity.getPackageName());
            if (id != 0) return activity.getResources().getColor(id, activity.getTheme());
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static Drawable resolveDrawable(Activity activity, String name) {
        try {
            int id = activity.getResources().getIdentifier(name, "drawable", activity.getPackageName());
            if (id != 0) return activity.getResources().getDrawable(id, activity.getTheme());
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** The same back icon the host's own COUI action bar uses. */
    private static Drawable resolveHomeAsUpIcon(Activity activity) {
        try {
            TypedValue value = new TypedValue();
            if (activity.getTheme().resolveAttribute(android.R.attr.homeAsUpIndicator, value, true)
                    && value.resourceId != 0) {
                return activity.getDrawable(value.resourceId);
            }
        } catch (Throwable ignored) {
        }
        return resolveDrawable(activity, "ic_back_26_symbol");
    }

    private static int statusBarHeight(Activity activity) {
        try {
            int id = activity.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (id != 0) return activity.getResources().getDimensionPixelSize(id);
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static int navigationBarHeight(Activity activity) {
        try {
            int id = activity.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
            if (id != 0) return activity.getResources().getDimensionPixelSize(id);
        } catch (Throwable ignored) {
        }
        return 0;
    }

    /**
     * Adds a COUI-style section: a bold heading (tagged for scroll anchoring) followed by a
     * rounded card. Returns the card's row container.
     */
    private static LinearLayout addSection(Activity activity, LinearLayout content,
                                           String title, String tag, int cardBackground,
                                           int titleColor) {
        TextView heading = new TextView(activity);
        heading.setText(title);
        if (tag != null) heading.setTag(tag);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setTextColor(titleColor);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        headingParams.leftMargin = dp(activity, 8);
        headingParams.topMargin = dp(activity, 16);
        headingParams.bottomMargin = dp(activity, 8);
        content.addView(heading, headingParams);

        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(activity, 18);
        rows.setPadding(padding, padding, padding, padding);

        View card = createCouiView(activity, COUI_CARD);
        if (card instanceof ViewGroup) {
            invokeFloat(card, "setRadius", dp(activity, 24));
            invokeInt(card, "setCardBackgroundColor", cardBackground);
            invokeFloat(card, "setCardElevation", 0f);
            ((ViewGroup) card).addView(rows, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            LinearLayout wrapper = new LinearLayout(activity);
            wrapper.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable background = new GradientDrawable();
            background.setColor(cardBackground);
            background.setCornerRadius(dp(activity, 24));
            wrapper.setBackground(background);
            wrapper.addView(rows);
            card = wrapper;
        }
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(activity, 8);
        content.addView(card, cardParams);
        return rows;
    }

    private static void invokeFloat(Object target, String name, float value) {
        try {
            for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    c.getMethod(name, float.class).invoke(target, value);
                    return;
                } catch (NoSuchMethodException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void invokeInt(Object target, String name, int value) {
        try {
            for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    c.getMethod(name, int.class).invoke(target, value);
                    return;
                } catch (NoSuchMethodException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static CompoundButton createSwitch(Activity activity) {
        View view = createCouiView(activity, COUI_SWITCH);
        if (!(view instanceof CompoundButton)) return new Switch(activity);
        CompoundButton toggle = (CompoundButton) view;
        // COUISwitch flips through its own spring-drag gesture engine, which expects the
        // COUI preference host; standalone it can swallow a plain tap without changing the
        // checked state. Drive the public checked API on tap instead (COUISwitch still
        // animates the change). Drag is disabled, which is fine inside a settings row.
        int touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        float[] down = new float[2];
        toggle.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    down[0] = event.getX();
                    down[1] = event.getY();
                    return true;
                case MotionEvent.ACTION_UP:
                    float dx = event.getX() - down[0];
                    float dy = event.getY() - down[1];
                    if (dx * dx + dy * dy <= touchSlop * touchSlop) {
                        toggle.setChecked(!toggle.isChecked());
                    }
                    return true;
                default:
                    return true;
            }
        });
        return toggle;
    }

    private static void addDivider(Activity activity, LinearLayout card, int color) {
        View divider = new View(activity);
        divider.setBackgroundColor(Color.argb(36, Color.red(color), Color.green(color), Color.blue(color)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1) / 2));
        params.topMargin = dp(activity, 10);
        params.bottomMargin = dp(activity, 10);
        card.addView(divider, params);
    }

    // ---- Dropdown ------------------------------------------------------------

    private interface IndexConsumer {
        void accept(int index);
    }

    /**
     * Single-choice row matching the host's COUI list preference: title, current value and a
     * chevron; tapping opens the themed single-choice dialog.
     */
    private static View addDropdownRow(Activity activity, LinearLayout card, String title,
                                       String[] labels, int selectedIndex, int primary,
                                       int secondary, IndexConsumer onSelected) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 6), dp(activity, 12), dp(activity, 6), dp(activity, 12));

        TextView label = new TextView(activity);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setTextColor(primary);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(label);

        final int[] selected = {Math.max(0, Math.min(selectedIndex, labels.length - 1))};

        TextView value = new TextView(activity);
        value.setText(labels.length > 0 ? labels[selected[0]] : "");
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        value.setTextColor(secondary);
        row.addView(value);

        ImageView chevron = new ImageView(activity);
        Drawable arrow = resolveDrawable(activity, "coui_btn_next");
        if (arrow != null) {
            chevron.setImageDrawable(arrow);
            chevron.setColorFilter(secondary);
        }
        LinearLayout.LayoutParams arrowParams = new LinearLayout.LayoutParams(
                dp(activity, 18), dp(activity, 18));
        arrowParams.leftMargin = dp(activity, 8);
        row.addView(chevron, arrowParams);

        // The dropdown anchors to the finger's press point: a 1px invisible anchor view inside
        // a wrapper frame is moved to the touch position (the COUI window positions itself from
        // the anchor rect; its showAsDropDown offsets are an empty stub in the host). Without a
        // recorded touch (accessibility clicks) the anchor falls back to the row's right edge.
        FrameLayout wrapper = new FrameLayout(activity);
        wrapper.addView(row, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        View anchorPoint = new View(activity);
        anchorPoint.setAlpha(0f);
        FrameLayout.LayoutParams anchorParams = new FrameLayout.LayoutParams(1, 1);
        wrapper.addView(anchorPoint, anchorParams);
        final boolean[] touched = {false};
        row.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN
                    || action == android.view.MotionEvent.ACTION_MOVE
                    || action == android.view.MotionEvent.ACTION_UP) {
                anchorParams.leftMargin = (int) event.getX();
                anchorParams.topMargin = (int) event.getY();
                anchorPoint.setLayoutParams(anchorParams);
                touched[0] = true;
            }
            return false;
        });

        row.setOnClickListener(v -> {
            if (!touched[0]) {
                anchorParams.leftMargin = Math.max(0, wrapper.getWidth() - 1);
                anchorParams.topMargin = Math.max(0, wrapper.getHeight() / 2);
                anchorPoint.setLayoutParams(anchorParams);
            }
            // Force a synchronous layout pass so the popup reads the moved anchor rect now.
            int width = wrapper.getWidth();
            int height = wrapper.getHeight();
            if (width > 0 && height > 0) {
                wrapper.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
                wrapper.layout(wrapper.getLeft(), wrapper.getTop(),
                        wrapper.getRight(), wrapper.getBottom());
            }
            showChoiceDropdown(activity, anchorPoint, title, labels,
                    selected[0], which -> {
                        selected[0] = which;
                        value.setText(labels[which]);
                        onSelected.accept(which);
                    });
        });
        card.addView(wrapper);
        return wrapper;
    }

    /**
     * Anchored single-choice dropdown: the host's COUI popup list when present, the platform
     * popup menu otherwise, and a single-choice dialog only as a last resort. No modal dialog
     * for ordinary choices.
     */
    private static void showChoiceDropdown(Activity activity, View anchor, String title,
                                           String[] labels, int selectedIndex,
                                           IndexConsumer onSelected) {
        if (tryCouiPopupMenu(activity, anchor, labels, selectedIndex, onSelected)) return;
        try {
            PopupMenu popup = new PopupMenu(activity, anchor);
            android.view.Menu menu = popup.getMenu();
            for (int i = 0; i < labels.length; i++) {
                menu.add(0, i, i, labels[i]);
            }
            popup.setOnMenuItemClickListener(item -> {
                onSelected.accept(item.getItemId());
                return true;
            });
            popup.show();
            return;
        } catch (Throwable ignored) {
        }
        try {
            new AlertDialog.Builder(activity)
                    .setTitle(title)
                    .setSingleChoiceItems(labels, selectedIndex, (dialog, which) -> {
                        dialog.dismiss();
                        onSelected.accept(which);
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    /**
     * COUI popup list built the way COUIPopupMenu.inflate builds it internally: PopupListItem
     * objects pushed through setItemList (which creates the adapters), then shown anchored.
     * Going through COUIPopupMenu's menu alone never creates those adapters.
     */
    private static boolean tryCouiPopupMenu(Activity activity, View anchor, String[] labels,
                                            int selectedIndex, IndexConsumer onSelected) {
        try {
            ClassLoader loader = activity.getClassLoader();
            Class<?> windowClass = Class.forName(
                    "com.coui.appcompat.poplist.COUIPopupListWindow", false, loader);
            Class<?> builderClass = Class.forName(
                    "com.coui.appcompat.poplist.PopupListItem$Builder", false, loader);

            Object window = windowClass.getConstructor(Context.class).newInstance(activity);

            java.util.List<Object> items = new ArrayList<>();
            for (int i = 0; i < labels.length; i++) {
                Object builder = builderClass.getConstructor().newInstance();
                builderClass.getMethod("setTitle", String.class).invoke(builder, labels[i]);
                builderClass.getMethod("setId", int.class).invoke(builder, i);
                builderClass.getMethod("setGroupId", int.class).invoke(builder, 0);
                builderClass.getMethod("setIsCheckable", boolean.class).invoke(builder, true);
                builderClass.getMethod("setIsChecked", boolean.class)
                        .invoke(builder, i == selectedIndex);
                items.add(builderClass.getMethod("build").invoke(builder));
            }
            windowClass.getMethod("setItemList", java.util.List.class).invoke(window, items);

            Class<?> listenerInterface = android.widget.AdapterView.OnItemClickListener.class;
            Object listener = Proxy.newProxyInstance(listenerInterface.getClassLoader(),
                    new Class<?>[]{listenerInterface}, (proxy, invoked, args) -> {
                        if ("onItemClick".equals(invoked.getName())
                                && args != null && args.length == 4
                                && args[2] instanceof Integer) {
                            int position = (Integer) args[2];
                            int picked = position;
                            try {
                                Object item = windowClass.getMethod("getMainMenuItem", int.class)
                                        .invoke(window, position);
                                if (item != null) {
                                    Object id = item.getClass().getMethod("getId").invoke(item);
                                    if (id instanceof Integer) picked = (Integer) id;
                                }
                            } catch (Throwable ignored) {
                            }
                            if (picked >= 0 && picked < labels.length) {
                                onSelected.accept(picked);
                            }
                            try {
                                windowClass.getMethod("dismiss").invoke(window);
                            } catch (Throwable ignored) {
                            }
                        }
                        return null;
                    });
            windowClass.getMethod("setOnItemClickListener", listenerInterface)
                    .invoke(window, listener);
            windowClass.getMethod("show", View.class).invoke(window, anchor);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Resolves dropdown option labels from localized resources, falling back to the arrays. */
    private static String[] resolveOptionLabels(Activity activity, String[] keys,
                                                String[] fallbacks, String prefix) {
        String[] resolved = new String[keys.length];
        for (int i = 0; i < keys.length; i++) {
            resolved[i] = KbStrings.get(activity,
                    prefix + keys[i].toLowerCase(Locale.ROOT), fallbacks[i]);
        }
        return resolved;
    }

    private static int indexOf(String[] keys, String key) {
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equalsIgnoreCase(key)) return i;
        }
        return 0;
    }

    // ---- Pages ---------------------------------------------------------------

    private static void addLiquidGlassPage(Activity activity, LinearLayout content,
                                           int primary, int secondary, int cardBackground,
                                           boolean withBot) {
        LinearLayout core = addSection(activity, content, KbStrings.get(activity, "f4t_kb_section_core", "Core & Material"),
                SettingsEntry.PAGE_LIQUID_GLASS, cardBackground, primary);

        // RealOS opluskeyboard hook keeps the whitelist bypass switch in this page.
        CompoundButton bypassSwitch = createSwitch(activity);
        bypassSwitch.setChecked(KeyboardEntry.isBypassAllLimitsEnabled());
        bypassSwitch.setOnCheckedChangeListener((button, checked) -> {
            SharedPreferences prefs = KeyboardEntry.prefs();
            if (prefs != null) {
                prefs.edit().putBoolean(KeyboardEntry.KEY_BYPASS_ALL_LIMITS, checked).apply();
            }
            KeyboardEntry.triggerLiveRefresh();
        });
        core.addView(switchRow(activity, primary, secondary,
                KbStrings.get(activity, "f4t_kb_bypass_title", "Bypass Liquid Glass limits"),
                KbStrings.get(activity, "f4t_kb_bypass_summary", "Whitelist and dark-mode bypass."),
                bypassSwitch));

        addDivider(activity, core, secondary);
        addRangeSlider(activity, core, primary, secondary,
                KbStrings.get(activity, "f4t_kb_slider_blur", "Blur Diffusion Radius"), "px",
                KeyboardEntry.BLUR_RADIUS_MIN, KeyboardEntry.BLUR_RADIUS_MAX,
                KeyboardEntry.getBlurRadius(),
                value -> putInt(activity, KeyboardEntry.KEY_BLUR_RADIUS, value));

        addDivider(activity, core, secondary);
        addPercentSlider(activity, core, primary, secondary,
                KbStrings.get(activity, "f4t_kb_slider_key_opacity", "Key Frost Opacity"), Math.round(KeyboardEntry.keyAlpha() * 100),
                percent -> KeyboardEntry.setKeyAlpha(percent / 100f));

        addDivider(activity, core, secondary);
        addRangeSlider(activity, core, primary, secondary,
                KbStrings.get(activity, "f4t_kb_slider_corner", "Keyboard Corner Radius"), "dp",
                KeyboardEntry.CORNER_RADIUS_MIN_DP, KeyboardEntry.CORNER_RADIUS_MAX_DP,
                KeyboardEntry.getCornerRadiusDp(),
                value -> putInt(activity, KeyboardEntry.KEY_CORNER_RADIUS, value));

        LinearLayout light = addSection(activity, content, KbStrings.get(activity, "f4t_kb_section_light", "Light Mode Customization"),
                null, cardBackground, primary);
        addMaskColorRow(activity, light, primary, secondary,
                KbStrings.get(activity, "f4t_kb_mask_light_color", "Light Mask Color"), KeyboardEntry.getLightMaskColor(), true);
        addDivider(activity, light, secondary);
        addPercentSlider(activity, light, primary, secondary,
                KbStrings.get(activity, "f4t_kb_slider_light_alpha", "Light Mask Opacity"), Math.round(KeyboardEntry.getLightMaskAlpha() * 100),
                percent -> putFloat(activity, KeyboardEntry.KEY_LIGHT_MASK_ALPHA, percent / 100f));

        LinearLayout dark = addSection(activity, content, KbStrings.get(activity, "f4t_kb_section_dark", "Dark Mode Customization"),
                null, cardBackground, primary);
        addMaskColorRow(activity, dark, primary, secondary,
                KbStrings.get(activity, "f4t_kb_mask_dark_color", "Dark Mask Color"), KeyboardEntry.getDarkMaskColor(), false);
        addDivider(activity, dark, secondary);
        addPercentSlider(activity, dark, primary, secondary,
                KbStrings.get(activity, "f4t_kb_slider_dark_alpha", "Dark Mask Opacity"), Math.round(KeyboardEntry.getDarkMaskAlpha() * 100),
                percent -> putFloat(activity, KeyboardEntry.KEY_DARK_MASK_ALPHA, percent / 100f));

        if (withBot) {
            addBotReference(activity, content, cardBackground, secondary);
        }
    }

    private static void addMaskColorRow(Activity activity, LinearLayout card, int primary,
                                        int secondary, String title, String current,
                                        boolean light) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 6), dp(activity, 12), dp(activity, 6), dp(activity, 12));

        TextView label = new TextView(activity);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setTextColor(primary);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(label);

        final int[] color = {parseColor(current, Color.GRAY)};
        View swatch = new View(activity);
        updateSwatch(swatch, color[0]);
        LinearLayout.LayoutParams swatchParams = new LinearLayout.LayoutParams(
                dp(activity, 28), dp(activity, 28));
        swatchParams.rightMargin = dp(activity, 10);
        row.addView(swatch, swatchParams);

        TextView value = new TextView(activity);
        value.setText(String.format(Locale.US, "#%06X", color[0] & 0xFFFFFF));
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        value.setTextColor(secondary);
        row.addView(value);

        row.setOnClickListener(v -> ColorPickerDialog.show(activity, title, color[0], picked -> {
            color[0] = picked;
            String hex = String.format(Locale.US, "#%06X", picked & 0xFFFFFF);
            if (light) {
                KeyboardEntry.setLightMaskColor(hex);
            } else {
                KeyboardEntry.setDarkMaskColor(hex);
            }
            updateSwatch(swatch, picked);
            value.setText(hex);
            KeyboardEntry.reapplyLive();
        }));
        card.addView(row);
    }

    private static void updateSwatch(View swatch, int color) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp((Activity) swatch.getContext(), 8));
        swatch.setBackground(background);
    }

    private static int parseColor(String value, int fallback) {
        try {
            return Color.parseColor(value);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static void addSoundsPage(Activity activity, LinearLayout content,
                                      int primary, int secondary, int cardBackground) {
        LinearLayout features = addSection(activity, content, KbStrings.get(activity, "f4t_kb_section_features", "Features"),
                SettingsEntry.PAGE_KEYBOARD_SOUNDS, cardBackground, primary);

        CompoundButton soundSwitch = createSwitch(activity);
        soundSwitch.setChecked(KeyboardSounds.isEnabled());
        features.addView(switchRow(activity, primary, secondary,
                KbStrings.get(activity, "f4t_kb_sound_switch_title", "Keyboard Sound Switch"),
                KbStrings.get(activity, "f4t_kb_sound_switch_summary", "Key press sounds."),
                soundSwitch));

        final LinearLayout[] styleCard = new LinearLayout[1];
        if (KeyboardSounds.isEnabled()) {
            styleCard[0] = addSoundStyleCard(activity, content, primary, secondary, cardBackground);
        }
        soundSwitch.setOnCheckedChangeListener((button, checked) -> {
            KeyboardSounds.setEnabled(checked);
            if (checked && styleCard[0] == null) {
                styleCard[0] = addSoundStyleCard(activity, content, primary, secondary, cardBackground);
            } else if (!checked && styleCard[0] != null) {
                content.removeView((View) styleCard[0].getParent());
                styleCard[0] = null;
            }
        });
    }

    private static LinearLayout addSoundStyleCard(Activity activity, LinearLayout content,
                                                  int primary, int secondary, int cardBackground) {
        LinearLayout card = addSection(activity, content, KbStrings.get(activity, "f4t_kb_sound_style_title", "Sound Set Style"),
                null, cardBackground, primary);

        final String[] labels = new String[KeyboardSounds.STYLES.length];
        final String[] keys = new String[KeyboardSounds.STYLES.length];
        for (int i = 0; i < KeyboardSounds.STYLES.length; i++) {
            keys[i] = KeyboardSounds.STYLES[i][0];
            labels[i] = KbStrings.get(activity,
                    "f4t_kb_sound_" + keys[i].toLowerCase(Locale.ROOT) + "_title",
                    KeyboardSounds.STYLES[i][1]);
        }
        TextView styleSummary = new TextView(activity);
        styleSummary.setText(KeyboardSounds.styleSummary(activity, KeyboardSounds.styleKey()));
        styleSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        styleSummary.setTextColor(secondary);
        styleSummary.setPadding(dp(activity, 6), 0, dp(activity, 6), dp(activity, 4));
        addDropdownRow(activity, card, KbStrings.get(activity, "f4t_kb_sound_style_title", "Sound Set Style"), labels,
                indexOf(keys, KeyboardSounds.styleKey()), primary, secondary, index -> {
                    KeyboardSounds.setStyle(keys[index]);
                    styleSummary.setText(KeyboardSounds.styleSummary(activity, keys[index]));
                    KeyboardSounds.playPreview(activity.getApplicationContext(), keys[index],
                            KeyboardSounds.volume());
                });
        card.addView(styleSummary);

        addDivider(activity, card, secondary);
        addPercentSlider(activity, card, primary, secondary,
                KbStrings.get(activity, "f4t_kb_sound_volume", "Sound Volume"), Math.round(KeyboardSounds.volume() * 100),
                percent -> KeyboardSounds.setVolume(percent / 100f));
        return card;
    }

    private static void addEffectsPage(Activity activity, LinearLayout content,
                                       int primary, int secondary, int cardBackground,
                                       boolean withBot) {
        LinearLayout effects = addSection(activity, content, KbStrings.get(activity, "f4t_kb_section_effects_title", "Keyboard Effects"),
                SettingsEntry.PAGE_KEYBOARD_EFFECTS, cardBackground, primary);

        Runnable preview = () -> KeyEffects.preview(activity.getWindow().getDecorView());

        addDropdownRow(activity, effects, KbStrings.get(activity, "f4t_kb_row_board", "Board Blending Effects"), resolveOptionLabels(activity, KeyEffects.BOARD_TYPES, KeyEffects.BOARD_LABELS, "f4t_kb_opt_board_"),
                indexOf(KeyEffects.BOARD_TYPES, KeyEffects.boardType()), primary, secondary,
                index -> {
                    KeyEffects.setBoardType(KeyEffects.BOARD_TYPES[index]);
                    preview.run();
                });

        addDivider(activity, effects, secondary);
        final View[] footprintRow = new View[1];
        addDropdownRow(activity, effects, KbStrings.get(activity, "f4t_kb_row_key", "Key Blending Effects"), resolveOptionLabels(activity, KeyEffects.KEY_TYPES, KeyEffects.KEY_LABELS, "f4t_kb_opt_key_"),
                indexOf(KeyEffects.KEY_TYPES, KeyEffects.keyType()), primary, secondary,
                index -> {
                    KeyEffects.setKeyType(KeyEffects.KEY_TYPES[index]);
                    if (footprintRow[0] != null) {
                        footprintRow[0].setVisibility(
                                "FOOT_PRINT".equals(KeyEffects.KEY_TYPES[index])
                                        ? View.VISIBLE : View.GONE);
                    }
                    preview.run();
                });

        addDivider(activity, effects, secondary);
        footprintRow[0] = addDropdownRow(activity, effects, KbStrings.get(activity, "f4t_kb_row_footprint", "Foot Print Icon"),
                resolveOptionLabels(activity, KeyEffects.FOOTPRINT_KEYS, KeyEffects.FOOTPRINT_LABELS, "f4t_kb_opt_foot_"),
                indexOf(KeyEffects.FOOTPRINT_KEYS, KeyEffects.footPrint()), primary, secondary,
                index -> {
                    KeyEffects.setFootPrint(KeyEffects.FOOTPRINT_KEYS[index]);
                    preview.run();
                });
        footprintRow[0].setVisibility("FOOT_PRINT".equals(KeyEffects.keyType())
                ? View.VISIBLE : View.GONE);

        addDivider(activity, effects, secondary);
        addDropdownRow(activity, effects, KbStrings.get(activity, "f4t_kb_row_motion", "Key Motion Effects"), resolveOptionLabels(activity, KeyEffects.MOTION_TYPES, KeyEffects.MOTION_LABELS, "f4t_kb_opt_motion_"),
                indexOf(KeyEffects.MOTION_TYPES, KeyEffects.motionType()), primary, secondary,
                index -> KeyEffects.setMotionType(KeyEffects.MOTION_TYPES[index]));

        addDivider(activity, effects, secondary);
        final View[] paletteRow = new View[1];
        addDropdownRow(activity, effects, KbStrings.get(activity, "f4t_kb_row_color", "Color Palette"), resolveOptionLabels(activity, KeyEffects.COLOR_PRESETS, KeyEffects.COLOR_LABELS, "f4t_kb_opt_color_"),
                indexOf(KeyEffects.COLOR_PRESETS, KeyEffects.colorPreset()), primary, secondary,
                index -> {
                    KeyEffects.setColorPreset(KeyEffects.COLOR_PRESETS[index]);
                    if (paletteRow[0] != null) {
                        paletteRow[0].setVisibility("CUSTOM".equals(KeyEffects.COLOR_PRESETS[index])
                                ? View.VISIBLE : View.GONE);
                    }
                    preview.run();
                });
        paletteRow[0] = addPaletteRow(activity, effects, primary, secondary);
        paletteRow[0].setVisibility("CUSTOM".equals(KeyEffects.colorPreset())
                ? View.VISIBLE : View.GONE);

        LinearLayout tuning = addSection(activity, content, KbStrings.get(activity, "f4t_kb_section_params", "Effect Parameters"),
                null, cardBackground, primary);
        addPercentSlider(activity, tuning, primary, secondary,
                KbStrings.get(activity, "f4t_kb_slider_effect_alpha", "Effect Transparency"), Math.round(KeyEffects.alphaRatio() * 100),
                percent -> KeyEffects.setAlphaRatio(percent / 100f));
        addDivider(activity, tuning, secondary);
        addRangeSlider(activity, tuning, primary, secondary,
                KbStrings.get(activity, "f4t_kb_slider_effect_range", "Spread Range"), "%", 50, 200, Math.round(KeyEffects.rangeRatio() * 100),
                value -> KeyEffects.setRangeRatio(value / 100f));
        addDivider(activity, tuning, secondary);
        addRangeSlider(activity, tuning, primary, secondary,
                KbStrings.get(activity, "f4t_kb_slider_effect_speed", "Spread Speed"), "%", 50, 200, Math.round(KeyEffects.speedRatio() * 100),
                value -> KeyEffects.setSpeedRatio(value / 100f));

        if (withBot) {
            addBotReference(activity, content, cardBackground, secondary);
        }
    }

    /**
     * Custom palette editor matching the realOS page: up to eight swatches, tap a swatch to pick
     * its color, long-press to remove it, and a plus swatch to append one.
     */
    private static View addPaletteRow(Activity activity, LinearLayout card, int primary,
                                      int secondary) {
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(activity, 6), dp(activity, 8), dp(activity, 6), 0);

        TextView label = new TextView(activity);
        label.setText(KbStrings.get(activity, "f4t_kb_palette_title", "Custom Color Palette"));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        label.setTextColor(secondary);
        container.addView(label);

        android.widget.HorizontalScrollView scroll = new android.widget.HorizontalScrollView(activity);
        LinearLayout paletteRow = new LinearLayout(activity);
        paletteRow.setOrientation(LinearLayout.HORIZONTAL);
        scroll.addView(paletteRow);
        container.addView(scroll);

        final Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            paletteRow.removeAllViews();
            int[] palette = KeyEffects.customPalette();
            for (int i = 0; i < palette.length; i++) {
                final int index = i;
                final int color = palette[i];
                TextView slot = createPaletteSwatch(activity, color);
                slot.setOnClickListener(v -> ColorPickerDialog.show(activity,
                        "Palette color", color, picked -> {
                            int[] current = KeyEffects.customPalette();
                            if (index < current.length) current[index] = picked;
                            KeyEffects.setCustomPalette(current);
                            KeyEffects.setColorPreset("CUSTOM");
                            rebuild[0].run();
                        }));
                slot.setOnLongClickListener(v -> {
                    int[] current = KeyEffects.customPalette();
                    if (current.length > 1 && index < current.length) {
                        int[] updated = new int[current.length - 1];
                        System.arraycopy(current, 0, updated, 0, index);
                        System.arraycopy(current, index + 1, updated, index,
                                current.length - index - 1);
                        KeyEffects.setCustomPalette(updated);
                        rebuild[0].run();
                    }
                    return true;
                });
                paletteRow.addView(slot);
            }
            if (palette.length < 8) {
                TextView add = createPaletteSwatch(activity, Color.argb(24,
                        Color.red(primary), Color.green(primary), Color.blue(primary)));
                add.setText("+");
                add.setGravity(Gravity.CENTER);
                add.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                add.setTextColor(primary);
                add.setOnClickListener(v -> {
                    int fallback = resolveColor(activity, "coui_color_primary_blue", primary);
                    ColorPickerDialog.show(activity, "Add Color", fallback, picked -> {
                        int[] current = KeyEffects.customPalette();
                        if (current.length >= 8) return;
                        int[] updated = java.util.Arrays.copyOf(current, current.length + 1);
                        updated[current.length] = picked;
                        KeyEffects.setCustomPalette(updated);
                        KeyEffects.setColorPreset("CUSTOM");
                        rebuild[0].run();
                    });
                });
                paletteRow.addView(add);
            }
        };
        rebuild[0].run();
        card.addView(container);
        return container;
    }

    private static TextView createPaletteSwatch(Activity activity, int color) {
        TextView slot = new TextView(activity);
        slot.setText("  ");
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(activity, 10));
        slot.setBackground(background);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                dp(activity, 44), dp(activity, 38));
        lp.setMargins(dp(activity, 4), dp(activity, 6), dp(activity, 4), dp(activity, 6));
        slot.setLayoutParams(lp);
        return slot;
    }

    private static void addEnhancementsPage(Activity activity, LinearLayout content,
                                            int primary, int secondary, int cardBackground) {
        LinearLayout card = addSection(activity, content, KbStrings.get(activity, "f4t_kb_section_advanced", "Advanced"),
                SettingsEntry.PAGE_ENHANCEMENTS, cardBackground, primary);

        boolean nativeDeclared = AutofillStrip.isNativelyDeclared();
        CompoundButton autofillSwitch = createSwitch(activity);
        autofillSwitch.setChecked(AutofillStrip.isEnabled());
        autofillSwitch.setEnabled(!nativeDeclared);
        autofillSwitch.setOnCheckedChangeListener((button, checked) ->
                AutofillStrip.setEnabled(checked));
        card.addView(switchRow(activity, primary, secondary,
                KbStrings.get(activity, "f4t_kb_autofill_title", "Inline Autofill"),
                (nativeDeclared
                        ? KbStrings.get(activity, "f4t_kb_autofill_native_summary", "Enabled by Morphe-F4T.")
                        : KbStrings.get(activity, "f4t_kb_autofill_summary", "Password manager suggestions.")),
                autofillSwitch));

        addDivider(activity, card, secondary);
        CompoundButton buttonSwitch = createSwitch(activity);
        buttonSwitch.setChecked(AutofillButton.isEnabled());
        buttonSwitch.setOnCheckedChangeListener((button, checked) ->
                AutofillButton.setEnabled(checked));
        card.addView(switchRow(activity, primary, secondary,
                KbStrings.get(activity, "f4t_kb_autofill_button_title", "Toolbar Autofill Button"),
                KbStrings.get(activity, "f4t_kb_autofill_button_summary", "Opens the system autofill picker."),
                buttonSwitch));

        addDivider(activity, card, secondary);
        CompoundButton systemSwitch = createSwitch(activity);
        systemSwitch.setChecked(AutofillStrip.isSystemInlineEnabled());
        systemSwitch.setOnCheckedChangeListener((button, checked) ->
                AutofillStrip.setSystemInlineEnabled(checked));
        card.addView(switchRow(activity, primary, secondary,
                KbStrings.get(activity, "f4t_kb_system_inline_title", "Inline Suggestions Declaration"),
                KbStrings.get(activity, "f4t_kb_system_inline_desc", "Inline autofill suggestions."),
                systemSwitch));

        addDivider(activity, card, secondary);
        CompoundButton diagSwitch = createSwitch(activity);
        diagSwitch.setChecked(KeyboardEntry.isDiagLogging());
        diagSwitch.setOnCheckedChangeListener((button, checked) ->
                KeyboardEntry.setDiagLogging(checked));
        card.addView(switchRow(activity, primary, secondary,
                KbStrings.get(activity, "f4t_kb_diag_title", "Debug logging"),
                KbStrings.get(activity, "f4t_kb_diag_summary", "F4T diagnostic logs in logcat."),
                diagSwitch));
    }

    /** Live material reference: animated robot plus hint and keyboard-covered bottom space. */
    private static void addBotReference(Activity activity, LinearLayout content, int background,
                                        int secondary) {
        View robot = new AndroidBotView(activity, background);
        LinearLayout.LayoutParams robotParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(activity, 160));
        robotParams.topMargin = dp(activity, 24);
        content.addView(robot, robotParams);

        TextView hint = new TextView(activity);
        hint.setText(KbStrings.get(activity, "f4t_kb_bot_hint",
                "Real-time comparison baseline"));
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        hint.setTextColor(secondary);
        hint.setGravity(Gravity.CENTER);
        int horizontal = dp(activity, 24);
        hint.setPadding(horizontal, dp(activity, 8), horizontal, 0);
        content.addView(hint);

        View spacer = new View(activity);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(activity, 180)));
        content.addView(spacer);
    }

    // ---- Rows ----------------------------------------------------------------

    private static LinearLayout switchRow(Activity activity, int primary, int secondary,
                                          String title, String summary, CompoundButton toggle) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 6), dp(activity, 6), dp(activity, 6), dp(activity, 6));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView rowTitle = new TextView(activity);
        rowTitle.setText(title);
        rowTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        rowTitle.setTextColor(primary);
        labels.addView(rowTitle);

        TextView rowSummary = new TextView(activity);
        rowSummary.setText(summary);
        rowSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        rowSummary.setTextColor(secondary);
        labels.addView(rowSummary);

        row.addView(labels);
        row.addView(toggle);
        return row;
    }

    private static void addPercentSlider(Activity activity, LinearLayout container,
                                         int primary, int secondary,
                                         String title, int initialPercent, IndexConsumer onChange) {
        addRangeSlider(activity, container, primary, secondary, title, "%", 0, 100,
                initialPercent, onChange);
    }

    /** COUISeekBar slider row (platform SeekBar fallback). */
    private static void addRangeSlider(Activity activity, LinearLayout container,
                                       int primary, int secondary,
                                       String title, String unit,
                                       int min, int max, int initial, IndexConsumer onChange) {
        LinearLayout sliderContainer = new LinearLayout(activity);
        sliderContainer.setOrientation(LinearLayout.VERTICAL);
        sliderContainer.setPadding(dp(activity, 6), dp(activity, 6), dp(activity, 6), dp(activity, 6));

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView label = new TextView(activity);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        label.setTextColor(primary);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(label);

        TextView value = new TextView(activity);
        value.setText(initial + unit);
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        value.setTextColor(secondary);
        header.addView(value);
        sliderContainer.addView(header);

        View couiBar = createCouiView(activity, COUI_SEEK_BAR);
        if (couiBar != null) {
            invokeInt(couiBar, "setMin", min);
            invokeInt(couiBar, "setMax", max);
            invokeInt(couiBar, "setProgress", initial);
            attachCouiSeekListener(couiBar, (progress, fromUser) -> {
                value.setText(progress + unit);
                if (fromUser) onChange.accept(progress);
            });
            sliderContainer.addView(couiBar);
        } else {
            SeekBar seekBar = new SeekBar(activity);
            seekBar.setMin(min);
            seekBar.setMax(max);
            seekBar.setProgress(initial);
            try {
                int accent = resolveColor(activity, "coui_color_primary_blue", primary);
                seekBar.setProgressTintList(ColorStateList.valueOf(accent));
                seekBar.setThumbTintList(ColorStateList.valueOf(accent));
            } catch (Throwable ignored) {
            }
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                    value.setText(progress + unit);
                    if (fromUser) onChange.accept(progress);
                }

                @Override
                public void onStartTrackingTouch(SeekBar bar) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar bar) {
                }
            });
            sliderContainer.addView(seekBar);
        }
        container.addView(sliderContainer);
    }

    private interface ProgressListener {
        void onProgress(int progress, boolean fromUser);
    }

    private static void attachCouiSeekListener(View bar, ProgressListener listener) {
        for (java.lang.reflect.Method method : bar.getClass().getMethods()) {
            if (!"setOnSeekBarChangeListener".equals(method.getName())
                    || method.getParameterTypes().length != 1) {
                continue;
            }
            Class<?> listenerInterface = method.getParameterTypes()[0];
            ClassLoader loader = listenerInterface.getClassLoader() != null
                    ? listenerInterface.getClassLoader() : bar.getClass().getClassLoader();
            Object proxy = Proxy.newProxyInstance(loader, new Class<?>[]{listenerInterface},
                    (proxyInstance, invoked, args) -> {
                        if ("onProgressChanged".equals(invoked.getName())
                                && args != null && args.length == 3
                                && args[1] instanceof Integer && args[2] instanceof Boolean) {
                            listener.onProgress((Integer) args[1], (Boolean) args[2]);
                        }
                        return null;
                    });
            try {
                method.invoke(bar, proxy);
                return;
            } catch (Throwable ignored) {
            }
        }
    }

    private static void putFloat(Activity activity, String key, float value) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs != null) prefs.edit().putFloat(key, value).apply();
        KeyboardEntry.requestReapplyLive();
    }

    private static void putInt(Activity activity, String key, int value) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs != null) prefs.edit().putInt(key, value).apply();
        KeyboardEntry.requestReapplyLive();
    }

    static View createLoadFailed(Activity activity) {
        TextView text = new TextView(activity);
        text.setText("Failed to load F4T keyboard settings.");
        text.setPadding(dp(activity, 20), dp(activity, 20), dp(activity, 20), dp(activity, 20));
        return text;
    }

    private static int dp(Activity activity, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                activity.getResources().getDisplayMetrics()));
    }
}
