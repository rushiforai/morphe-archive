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
// Remote Config snapshot viewer and hidden config editor dialogs.

package me.toidicakhia.extension.locket.extra;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Pattern;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

final class LocketConfigEditorDialog {

    static final long SEARCH_DEBOUNCE_MS = 150L;
    private static final Pattern CONFIG_KEY_PATTERN = Pattern.compile("[A-Za-z0-9_.\\-]{1,128}");

    private LocketConfigEditorDialog() {}

    static String validateConfigKey(String rawKey) {
        String trimmed = rawKey == null ? "" : rawKey.trim();
        if (trimmed.isEmpty()) {
            return "Enter a config key name.";
        }
        if (!CONFIG_KEY_PATTERN.matcher(trimmed).matches()) {
            return "Use 1-128 letters, digits, '.', '_', or '-' characters only.";
        }
        return null;
    }

    static String validateConfigKeyLocalized(String rawKey) {
        String trimmed = rawKey == null ? "" : rawKey.trim();
        if (trimmed.isEmpty()) {
            return LocketStrings.t("locket.enter_a_config_key_name");
        }
        if (!CONFIG_KEY_PATTERN.matcher(trimmed).matches()) {
            return LocketStrings.t("locket.use_1_128_letters_digits_or_characters_only");
        }
        return null;
    }

    static List<String> filterConfigKeys(Collection<String> keys, String rawQuery) {
        List<String> result = new ArrayList<>();
        if (keys == null || keys.isEmpty()) {
            return result;
        }
        String query = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
        for (String key : keys) {
            if (key == null) {
                continue;
            }
            if (query.isEmpty() || key.toLowerCase(Locale.ROOT).contains(query)) {
                result.add(key);
            }
        }
        Collections.sort(result);
        return result;
    }

    static boolean isJsonLikeValue(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        return trimmed.startsWith("{") || trimmed.startsWith("[") || value.indexOf('\n') >= 0 || trimmed.length() > 60;
    }

    static String formatRemoteSnapshotText(Map<String, String> snapshot, String rawQuery) {
        if (snapshot == null || snapshot.isEmpty()) {
            return "";
        }
        List<String> matchedKeys = filterConfigKeys(snapshot.keySet(), rawQuery);
        if (matchedKeys.isEmpty()) {
            return "";
        }
        StringBuilder text = new StringBuilder();
        for (String key : matchedKeys) {
            String value = snapshot.get(key);
            if (value != null && value.length() > 160) {
                value = value.substring(0, 160) + "\u2026";
            }
            text.append(key).append(" = ").append(value).append("\n\n");
        }
        return text.toString().trim();
    }

    static String flipBooleanConfigValue(String value) {
        String trimmed = value == null ? "" : value.trim();
        if ("true".equalsIgnoreCase(trimmed)) {
            return "false";
        }
        if ("false".equalsIgnoreCase(trimmed)) {
            return "true";
        }
        if ("1".equals(trimmed)) {
            return "0";
        }
        if ("0".equals(trimmed)) {
            return "1";
        }
        return null;
    }

    static Dialog showRemoteConfig(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return null;
        }
        Map<String, String> snapshot = LocketSettings.getLastSnapshot();
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout content = createWideDarkCard(activity);

        TextView title = LocketUiKit.createModalTitle(activity, LocketStrings.t("locket.remote_config_snapshot"));
        content.addView(title);

        EditText search = createSearchInput(activity, "locket.search_snapshot_keys");
        LinearLayout.LayoutParams searchLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.topMargin = LocketUiKit.dp(activity, 12);
        content.addView(search, searchLp);

        TextView body = new TextView(activity);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        body.setTypeface(Typeface.MONOSPACE);
        body.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        body.setTextIsSelectable(true);
        body.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        body.setPaddingRelative(LocketUiKit.dp(activity, 12), LocketUiKit.dp(activity, 12),
                LocketUiKit.dp(activity, 12), LocketUiKit.dp(activity, 12));

        ScrollView scroll = new ScrollView(activity);
        scroll.setBackground(LocketUiKit.roundedRect(LocketUiKit.COLOR_SURFACE, LocketUiKit.dp(activity, 12),
                LocketUiKit.dp(activity, 1), LocketUiKit.COLOR_STROKE));
        scroll.setClipToOutline(true);
        scroll.addView(body,
                new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollLp.topMargin = LocketUiKit.dp(activity, 12);
        content.addView(scroll, scrollLp);

        final String[] currentText = {""};
        Runnable renderSnapshot = () -> {
            if (snapshot == null || snapshot.isEmpty()) {
                currentText[0] = "";
                body.setText(LocketStrings.t(
                        "locket.no_feature_config_snapshot_captured_yet_restart_locket_once"));
            } else {
                String query = search.getText() == null ? "" : search.getText().toString();
                String formatted = formatRemoteSnapshotText(snapshot, query);
                currentText[0] = formatted;
                body.setText(formatted.isEmpty() ? LocketStrings.t("locket.no_matching_snapshot_keys") : formatted);
            }
        };
        renderSnapshot.run();

        Handler mainHandler = new Handler(Looper.getMainLooper());
        Runnable debouncedRender = renderSnapshot::run;
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mainHandler.removeCallbacks(debouncedRender);
                mainHandler.postDelayed(debouncedRender, SEARCH_DEBOUNCE_MS);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams footerLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = LocketUiKit.dp(activity, 12);
        footer.setLayoutParams(footerLp);

        TextView copyBtn = LocketUiKit.buildModalButton(activity, LocketStrings.t("locket.copy"), LocketUiKit.BUTTON_OUTLINED, () -> {
            String query = search.getText() == null ? "" : search.getText().toString();
            String toCopy = (snapshot == null || snapshot.isEmpty()) ? "" : formatRemoteSnapshotText(snapshot, query);
            currentText[0] = toCopy;
            if (toCopy == null || toCopy.isEmpty()) {
                Toast.makeText(activity, LocketStrings.t("locket.nothing_to_copy"), Toast.LENGTH_SHORT).show();
                return;
            }
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) {
                Toast.makeText(activity, LocketStrings.t("locket.couldn_t_access_the_clipboard"), Toast.LENGTH_SHORT)
                        .show();
                return;
            }
            try {
                String safeText = LocketUiKit.truncateForClipboard(LocketLogger.sanitize(toCopy));
                cm.setPrimaryClip(ClipData.newPlainText(LocketStrings.t("locket.remote_config_snapshot"), safeText));
                if (LocketUiKit.shouldShowClipboardToast()) {
                    Toast.makeText(activity, LocketStrings.t("locket.snapshot_copied"), Toast.LENGTH_SHORT)
                            .show();
                }
            } catch (RuntimeException error) {
                LocketLogger.w("LocketConfigEditor", "Failed to copy Remote Config snapshot", error);
                if (LocketUiKit.isActivityAlive(activity)) {
                    Toast.makeText(activity, LocketStrings.t("locket.couldn_t_copy_to_clipboard"), Toast.LENGTH_SHORT)
                            .show();
                }
            }
        });
        LinearLayout.LayoutParams copyLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        copyLp.setMarginEnd(LocketUiKit.dp(activity, LocketUiKit.BUTTON_GAP_DP));
        footer.addView(copyBtn, copyLp);

        TextView closeBtn =
                LocketUiKit.buildModalButton(activity, LocketStrings.t("locket.close"), LocketUiKit.BUTTON_TEXT_SECONDARY, dialog::dismiss);
        footer.addView(closeBtn);
        content.addView(footer);

        dialog.setOnDismissListener(d -> mainHandler.removeCallbacks(debouncedRender));
        attachWideDarkDialogContent(activity, dialog, content);
        return LocketUiKit.showIfAlive(activity, dialog) ? dialog : null;
    }

    static Dialog showEditor(Activity activity, Runnable onOverridesChanged) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return null;
        }
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout content = createWideDarkCard(activity);

        TextView title = LocketUiKit.createModalTitle(activity, LocketStrings.t("locket.config_editor"));
        content.addView(title);

        TextView hint = new TextView(activity);
        hint.setText(LocketStrings.t(
                "locket.every_hidden_feature_config_key_from_the_last_snapshot_tap_a"));
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        hint.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
        hint.setTypeface(LocketFonts.brandRegular(activity));
        hint.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        hint.setPaddingRelative(0, LocketUiKit.dp(activity, 6), 0, LocketUiKit.dp(activity, 12));
        content.addView(hint);

        EditText search = createSearchInput(activity, "locket.search_keys");
        content.addView(
                search,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout listHost = new FrameLayout(activity);
        LinearLayout.LayoutParams listHostLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        listHostLp.topMargin = LocketUiKit.dp(activity, 12);
        content.addView(listHost, listHostLp);

        ListView listView = new ListView(activity);
        listView.setDivider(new ColorDrawable(Color.TRANSPARENT));
        listView.setDividerHeight(LocketUiKit.dp(activity, 6));
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        listView.setClipToPadding(false);
        listView.setPaddingRelative(0, 0, 0, LocketUiKit.dp(activity, 4));
        listHost.addView(listView,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView emptyView = new TextView(activity);
        emptyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        emptyView.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
        emptyView.setTypeface(LocketFonts.brandRegular(activity));
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setPaddingRelative(LocketUiKit.dp(activity, 16), LocketUiKit.dp(activity, 20),
                LocketUiKit.dp(activity, 16), LocketUiKit.dp(activity, 20));
        emptyView.setVisibility(View.GONE);
        listHost.addView(
                emptyView,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        final boolean[] modified = {false};
        final List<WeakReference<Dialog>> nestedDialogs = new ArrayList<>();
        final ConfigListAdapter adapter = new ConfigListAdapter(activity);
        listView.setAdapter(adapter);

        Runnable reloadList = () -> {
            Map<String, String> snapshot = LocketSettings.getLastSnapshot();
            Map<String, String> overrides = LocketSettings.getConfigOverrides();
            TreeSet<String> allKeys = new TreeSet<>();
            if (snapshot != null) {
                allKeys.addAll(snapshot.keySet());
            }
            allKeys.addAll(overrides.keySet());
            String query = search.getText() == null ? "" : search.getText().toString();
            List<String> filtered = filterConfigKeys(allKeys, query);
            adapter.updateData(filtered, snapshot, overrides);
            if (filtered.isEmpty()) {
                emptyView.setText(
                        allKeys.isEmpty()
                                ? LocketStrings.t("locket.no_keys_yet_restart_locket_once_so_a_config_snapshot_is_capt")
                                : LocketStrings.t("locket.no_keys_match_s", query.trim()));
                emptyView.setVisibility(View.VISIBLE);
                listView.setVisibility(View.GONE);
            } else {
                emptyView.setVisibility(View.GONE);
                listView.setVisibility(View.VISIBLE);
            }
        };

        Runnable onEntryChanged = () -> {
            modified[0] = true;
            reloadList.run();
        };

        listView.setOnItemClickListener((parent, view, position, id) -> {
            String key = adapter.getItem(position);
            if (key != null) {
                trackNestedDialog(nestedDialogs, showConfigValueEditor(activity, key, onEntryChanged));
            }
        });

        Handler mainHandler = new Handler(Looper.getMainLooper());
        Runnable debouncedReload = reloadList::run;
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mainHandler.removeCallbacks(debouncedReload);
                mainHandler.postDelayed(debouncedReload, SEARCH_DEBOUNCE_MS);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        reloadList.run();

        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams footerLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = LocketUiKit.dp(activity, 12);
        footer.setLayoutParams(footerLp);

        int gapPx = LocketUiKit.dp(activity, LocketUiKit.BUTTON_GAP_DP);
        TextView addKeyBtn = LocketUiKit.buildModalButton(
                activity,
                LocketStrings.t("locket.add_key"),
                LocketUiKit.BUTTON_OUTLINED,
                () -> trackNestedDialog(
                        nestedDialogs,
                        LocketUiKit.showTextInputDialog(
                                activity,
                                LocketStrings.t("locket.new_config_key"),
                                LocketStrings.t("locket.letters_digits_and_up_to_128_characters"),
                                "",
                                "android_some_feature_enabled",
                                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                                LocketStrings.t("locket.next"),
                                LocketConfigEditorDialog::validateConfigKeyLocalized,
                                validKey -> trackNestedDialog(
                                        nestedDialogs,
                                        showConfigValueEditor(activity, validKey.trim(), onEntryChanged)))));
        LinearLayout.LayoutParams addLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        addLp.setMarginEnd(gapPx);
        footer.addView(addKeyBtn, addLp);

        TextView clearAllBtn = LocketUiKit.buildModalButton(
                activity,
                LocketStrings.t("locket.clear_all"),
                LocketUiKit.BUTTON_DANGER,
                () -> trackNestedDialog(
                        nestedDialogs,
                        LocketUiKit.showConfirmDialog(
                                activity,
                                LocketStrings.t("locket.clear_all_overrides"),
                                LocketStrings.t("locket.removes_every_edited_config_value_stock_values_apply_again_a"),
                                LocketStrings.t("locket.clear"),
                                true,
                                () -> {
                                    LocketSettings.clearConfigOverrides(activity);
                                    LocketPreferences.flush(activity);
                                    onEntryChanged.run();
                                    Toast.makeText(
                                                    activity,
                                                    LocketStrings.t("locket.overrides_cleared_restart_locket_to_apply"),
                                                    Toast.LENGTH_SHORT)
                                            .show();
                                })));
        clearAllBtn.setContentDescription(LocketStrings.t("locket.clear_all_config_overrides"));
        LinearLayout.LayoutParams clearLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clearLp.setMarginEnd(gapPx);
        footer.addView(clearAllBtn, clearLp);

        TextView closeBtn =
                LocketUiKit.buildModalButton(activity, LocketStrings.t("locket.close"), LocketUiKit.BUTTON_TEXT_SECONDARY, dialog::dismiss);
        footer.addView(closeBtn);
        content.addView(footer);

        dialog.setOnDismissListener(d -> {
            mainHandler.removeCallbacks(debouncedReload);
            dismissAllNestedDialogs(nestedDialogs);
            if (modified[0] && onOverridesChanged != null && LocketUiKit.isActivityAlive(activity)) {
                onOverridesChanged.run();
            }
        });

        attachWideDarkDialogContent(activity, dialog, content);
        return LocketUiKit.showIfAlive(activity, dialog) ? dialog : null;
    }

    private static void trackNestedDialog(List<WeakReference<Dialog>> tracked, Dialog child) {
        if (child == null) {
            return;
        }
        Iterator<WeakReference<Dialog>> it = tracked.iterator();
        while (it.hasNext()) {
            Dialog existing = it.next().get();
            if (existing == null || !existing.isShowing()) {
                it.remove();
            }
        }
        tracked.add(new WeakReference<>(child));
    }

    private static void dismissAllNestedDialogs(List<WeakReference<Dialog>> tracked) {
        for (WeakReference<Dialog> ref : tracked) {
            Dialog child = ref.get();
            if (child != null) {
                try {
                    if (child.isShowing()) {
                        child.dismiss();
                    }
                } catch (RuntimeException ignored) {
                }
            }
        }
        tracked.clear();
    }

    private static LinearLayout createWideDarkCard(Activity activity) {
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPaddingRelative(LocketUiKit.dp(activity, 20), LocketUiKit.dp(activity, 20),
                LocketUiKit.dp(activity, 20), LocketUiKit.dp(activity, 16));
        content.setBackground(LocketUiKit.roundedRect(LocketUiKit.COLOR_CARD,
                LocketUiKit.dp(activity, LocketUiKit.MODAL_CORNER_RADIUS_DP),
                LocketUiKit.dp(activity, 1), LocketUiKit.COLOR_STROKE));
        content.setClipToOutline(true);
        return content;
    }

    private static EditText createSearchInput(Activity activity, String hint) {
        EditText search = new EditText(activity);
        search.setHint(LocketStrings.t(hint));
        search.setContentDescription(LocketStrings.t(hint));
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        search.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        search.setHintTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        search.setTypeface(LocketFonts.brandRegular(activity));
        search.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        search.setMinimumHeight(LocketUiKit.dp(activity, LocketUiKit.TOUCH_TARGET_DP));
        search.setBackground(LocketUiKit.roundedRect(LocketUiKit.COLOR_CARD_ELEVATED, LocketUiKit.dp(activity, 12),
                LocketUiKit.dp(activity, 1), LocketUiKit.COLOR_STROKE));
        search.setPaddingRelative(LocketUiKit.dp(activity, 14), LocketUiKit.dp(activity, 10),
                LocketUiKit.dp(activity, 14), LocketUiKit.dp(activity, 10));
        return search;
    }

    private static void attachWideDarkDialogContent(Activity activity, Dialog dialog, View cardContent) {
        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(Color.TRANSPARENT);
        int basePad = LocketUiKit.dp(activity, 12);
        root.setPadding(basePad, basePad, basePad, basePad);
        root.setOnClickListener(v -> dialog.dismiss());

        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int maxWidthPx = LocketUiKit.computeSheetMaxWidthPx(dm.widthPixels, dm.density);
        int desiredWidth = Math.min(Math.round(dm.widthPixels * 0.94f), maxWidthPx);
        int desiredHeight = Math.round(dm.heightPixels * 0.82f);

        cardContent.setClickable(true);
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(desiredWidth, desiredHeight, Gravity.CENTER);
        root.addView(cardContent, cardLp);
        dialog.setContentView(root,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.68f);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            applyModalInsets(window, root, basePad);
        }
    }

    private static void applyModalInsets(Window window, View root, int basePad) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            ModernModalInsets.apply(window, root, basePad);
        } else {
            applyLegacyModalInsets(root, basePad);
        }
    }

    @SuppressWarnings("deprecation")
    private static void applyLegacyModalInsets(View root, int basePad) {
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            if (insets == null) {
                return null;
            }
            v.setPadding(basePad + insets.getSystemWindowInsetLeft(), basePad + insets.getSystemWindowInsetTop(),
                    basePad + insets.getSystemWindowInsetRight(), basePad + insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        root.requestApplyInsets();
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class ModernModalInsets {
        private ModernModalInsets() {}

        static void apply(Window window, View root, int basePad) {
            window.setDecorFitsSystemWindows(false);
            final int types =
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime();
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                Insets bars = insets.getInsets(types);
                v.setPadding(basePad + bars.left, basePad + bars.top, basePad + bars.right, basePad + bars.bottom);
                return WindowInsets.CONSUMED;
            });
            root.requestApplyInsets();
        }
    }

    private static String configValuePreview(String value) {
        if (value == null || value.isEmpty()) {
            return LocketStrings.t("locket.empty_value");
        }
        String flat = value.replace('\n', ' ');
        return flat.length() > 90 ? flat.substring(0, 90) + "\u2026" : flat;
    }

    private static final class ConfigListAdapter extends BaseAdapter {
        private final Context context;
        private List<String> keys = Collections.emptyList();
        private Map<String, String> snapshot = Collections.emptyMap();
        private Map<String, String> overrides = Collections.emptyMap();

        ConfigListAdapter(Context context) {
            this.context = context;
        }

        void updateData(List<String> newKeys, Map<String, String> newSnapshot, Map<String, String> newOverrides) {
            this.keys = newKeys != null ? newKeys : Collections.emptyList();
            this.snapshot = newSnapshot != null ? newSnapshot : Collections.emptyMap();
            this.overrides = newOverrides != null ? newOverrides : Collections.emptyMap();
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return keys.size();
        }

        @Override
        public String getItem(int position) {
            return position >= 0 && position < keys.size() ? keys.get(position) : null;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        private static final class ViewHolder {
            final LinearLayout root;
            final TextView keyView;
            final TextView valueView;
            Boolean lastOverridden;

            ViewHolder(LinearLayout root, TextView keyView, TextView valueView) {
                this.root = root;
                this.keyView = keyView;
                this.valueView = valueView;
            }
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setMinimumHeight(LocketUiKit.dp(context, LocketUiKit.TOUCH_TARGET_DP));
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPaddingRelative(LocketUiKit.dp(context, 12), LocketUiKit.dp(context, 10),
                        LocketUiKit.dp(context, 12), LocketUiKit.dp(context, 10));

                TextView keyView = new TextView(context);
                keyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                keyView.setTypeface(LocketFonts.brandSemiBold(context));
                keyView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                keyView.setMaxLines(2);
                keyView.setEllipsize(TextUtils.TruncateAt.END);
                row.addView(keyView);

                TextView valueView = new TextView(context);
                valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                valueView.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
                valueView.setTypeface(LocketFonts.brandRegular(context));
                valueView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                valueView.setSingleLine(true);
                valueView.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams valLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                valLp.topMargin = LocketUiKit.dp(context, 2);
                row.addView(valueView, valLp);

                holder = new ViewHolder(row, keyView, valueView);
                row.setTag(holder);
                convertView = row;
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            String key = keys.get(position);
            boolean overridden = overrides.containsKey(key);
            String effective = overridden ? overrides.get(key) : snapshot.get(key);
            if (holder.lastOverridden == null || holder.lastOverridden != overridden) {
                holder.lastOverridden = overridden;
                int radius = LocketUiKit.dp(context, 12);
                Drawable fill = overridden
                        ? LocketUiKit.roundedRect(LocketUiKit.COLOR_ACCENT_TINT, radius,
                                LocketUiKit.dp(context, 1), LocketUiKit.COLOR_ACCENT_STROKE)
                        : LocketUiKit.roundedRect(LocketUiKit.COLOR_SURFACE, radius);
                holder.root.setBackground(LocketUiKit.rippleBackground(fill, radius, LocketUiKit.COLOR_RIPPLE));
                holder.keyView.setTextColor(overridden ? LocketUiKit.COLOR_ACCENT : LocketUiKit.COLOR_TEXT_PRIMARY);
            }
            holder.keyView.setText(key);
            holder.valueView.setText(configValuePreview(effective) + (overridden ? "  \u2022 " + LocketStrings.t("locket.overridden") : ""));
            return convertView;
        }
    }

    private static Dialog showConfigValueEditor(Activity activity, String key, Runnable onChanged) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return null;
        }
        Map<String, String> snapshot = LocketSettings.getLastSnapshot();
        Map<String, String> overrides = LocketSettings.getConfigOverrides();
        String snapshotValue = snapshot == null ? null : snapshot.get(key);
        boolean wasOverridden = overrides.containsKey(key);
        String current = wasOverridden ? overrides.get(key) : snapshotValue;
        boolean multiline = isJsonLikeValue(current);

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPaddingRelative(LocketUiKit.dp(activity, 20), LocketUiKit.dp(activity, 22),
                LocketUiKit.dp(activity, 20), LocketUiKit.dp(activity, 16));

        TextView title = new TextView(activity);
        title.setText(key);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        title.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        title.setTypeface(LocketFonts.brandBold(activity));
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LocketUiKit.setHeadingRole(title);
        body.addView(title);

        String message = snapshotValue == null
                ? LocketStrings.t("locket.not_present_in_the_last_snapshot_saving_creates_an_override")
                : LocketStrings.t("locket.stock_value_s", configValuePreview(snapshotValue))
                        + (wasOverridden ? "\n" + LocketStrings.t("locket.currently_overridden") : "");
        TextView subtitle = new TextView(activity);
        subtitle.setText(message);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        subtitle.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
        subtitle.setTypeface(LocketFonts.brandRegular(activity));
        subtitle.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        subtitle.setPaddingRelative(0, LocketUiKit.dp(activity, 8), 0, LocketUiKit.dp(activity, 12));
        body.addView(subtitle);

        EditText input = new EditText(activity);
        input.setText(current == null ? "" : current);
        input.setHint(LocketStrings.t("locket.config_value"));
        input.setContentDescription(LocketStrings.t("locket.value_for_s", key));
        input.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        input.setHintTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
        input.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        input.setMinimumHeight(LocketUiKit.dp(activity, LocketUiKit.TOUCH_TARGET_DP));
        input.setPaddingRelative(LocketUiKit.dp(activity, 14), LocketUiKit.dp(activity, 12),
                LocketUiKit.dp(activity, 14), LocketUiKit.dp(activity, 12));
        input.setBackground(LocketUiKit.roundedRect(LocketUiKit.COLOR_CARD_ELEVATED, LocketUiKit.dp(activity, 12),
                LocketUiKit.dp(activity, 1), LocketUiKit.COLOR_STROKE));
        if (multiline) {
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            input.setTypeface(Typeface.MONOSPACE);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            input.setGravity(Gravity.TOP | Gravity.START);
            input.setMinLines(3);
            input.setMaxLines(8);
            input.setHorizontallyScrolling(false);
        } else {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            input.setTypeface(LocketFonts.brandRegular(activity));
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            input.setSingleLine(true);
            input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        }
        if (current != null && !current.isEmpty()) {
            input.setSelection(current.length());
        }
        body.addView(
                input,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView errorView = new TextView(activity);
        errorView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        errorView.setTextColor(LocketUiKit.COLOR_DANGER);
        errorView.setTypeface(LocketFonts.brandRegular(activity));
        errorView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        errorView.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        errorView.setVisibility(View.GONE);
        LinearLayout.LayoutParams errorLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        errorLp.topMargin = LocketUiKit.dp(activity, 6);
        body.addView(errorView, errorLp);

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (errorView.getVisibility() == View.VISIBLE) {
                    errorView.setText("");
                    errorView.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        final Dialog[] dialogRef = new Dialog[1];
        int gapPx = LocketUiKit.dp(activity, LocketUiKit.BUTTON_GAP_DP);

        boolean canToggle = flipBooleanConfigValue(current) != null;
        if (canToggle || wasOverridden) {
            LinearLayout helperActions = new LinearLayout(activity);
            helperActions.setOrientation(LinearLayout.HORIZONTAL);
            helperActions.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams helperLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            helperLp.topMargin = LocketUiKit.dp(activity, 12);
            helperActions.setLayoutParams(helperLp);

            if (canToggle) {
                // Local pending flip only; Cancel genuinely discards without persisting.
                TextView toggleBtn =
                        LocketUiKit.buildModalButton(activity, LocketStrings.t("locket.toggle"), LocketUiKit.BUTTON_OUTLINED, () -> {
                            String flipped = flipBooleanConfigValue(
                                    input.getText() == null ? "" : input.getText().toString());
                            if (flipped != null) {
                                input.setText(flipped);
                                input.setSelection(flipped.length());
                            }
                        });
                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                tLp.setMarginEnd(gapPx);
                helperActions.addView(toggleBtn, tLp);
            }
            if (wasOverridden) {
                TextView removeBtn =
                        LocketUiKit.buildModalButton(activity, LocketStrings.t("locket.remove_override"), LocketUiKit.BUTTON_DANGER, () -> {
                            LocketSettings.setConfigOverride(activity, key, null);
                            LocketPreferences.flush(activity);
                            onChanged.run();
                            if (dialogRef[0] != null) {
                                dialogRef[0].dismiss();
                            }
                            Toast.makeText(activity, LocketStrings.t("locket.override_removed_restart_locket_to_apply"), Toast.LENGTH_SHORT)
                                    .show();
                        });
                helperActions.addView(removeBtn);
            }
            body.addView(helperActions);
        }

        LinearLayout actionBar = new LinearLayout(activity);
        actionBar.setOrientation(LinearLayout.HORIZONTAL);
        actionBar.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams barLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.topMargin = LocketUiKit.dp(activity, 18);
        actionBar.setLayoutParams(barLp);

        TextView cancelBtn = LocketUiKit.buildModalButton(activity, LocketStrings.t("locket.cancel"), LocketUiKit.BUTTON_TEXT_SECONDARY, () -> {
            if (dialogRef[0] != null) {
                dialogRef[0].dismiss();
            }
        });
        LinearLayout.LayoutParams cancelLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelLp.setMarginEnd(gapPx);
        actionBar.addView(cancelBtn, cancelLp);

        TextView saveBtn = LocketUiKit.buildModalButton(activity, LocketStrings.t("locket.save_override"), LocketUiKit.BUTTON_PRIMARY, () -> {
            String rawValue = input.getText() == null ? "" : input.getText().toString();
            String validationError = validateConfigOverrideValue(rawValue);
            if (validationError != null) {
                String errorText = rawValue.indexOf('\n') >= 0 || rawValue.indexOf('\r') >= 0
                        ? LocketStrings.t("locket.config_overrides_cannot_contain_line_breaks_remove_newlines_before")
                        : LocketStrings.t("locket.config_override_exceeds_d_characters_d",
                                MAX_CONFIG_OVERRIDE_LENGTH, rawValue.length());
                errorView.setText(errorText);
                errorView.setVisibility(View.VISIBLE);
                return;
            }
            LocketSettings.setConfigOverride(activity, key, rawValue);
            LocketPreferences.flush(activity);
            onChanged.run();
            if (dialogRef[0] != null) {
                dialogRef[0].dismiss();
            }
            Toast.makeText(activity, LocketStrings.t("locket.saved_restart_locket_to_apply"), Toast.LENGTH_SHORT)
                    .show();
        });
        actionBar.addView(saveBtn);
        body.addView(actionBar);

        Dialog editorDialog = LocketUiKit.createDarkDialog(activity, body, true);
        dialogRef[0] = editorDialog;
        return LocketUiKit.showIfAlive(activity, editorDialog) ? editorDialog : null;
    }

    static final int MAX_CONFIG_OVERRIDE_LENGTH = 8192;

    static String validateConfigOverrideValue(String raw) {
        if (raw == null) {
            return null;
        }
        if (raw.indexOf('\n') >= 0 || raw.indexOf('\r') >= 0) {
            return "Config overrides cannot contain line breaks. Remove newlines before saving.";
        }
        if (raw.length() > MAX_CONFIG_OVERRIDE_LENGTH) {
            return "Config override exceeds " + MAX_CONFIG_OVERRIDE_LENGTH + " characters (" + raw.length() + ").";
        }
        return null;
    }
}
