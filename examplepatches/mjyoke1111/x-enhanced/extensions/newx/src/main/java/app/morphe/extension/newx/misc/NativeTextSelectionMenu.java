/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.app.SearchManager;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.net.Uri;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.UnsupportedEncodingException;
import java.lang.ref.WeakReference;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.crimera.settings.SettingsValueValidator;
import app.morphe.extension.crimera.theme.PikoTheme;
import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.TrayView;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.translation.GoogleProvider;
import app.morphe.extension.newx.translation.TranslationProvider;
import app.morphe.extension.newx.translation.TranslationResult;
import app.morphe.extension.newx.translation.TranslatorConfig;
import app.morphe.extension.newx.utils.NewXUtils;
import app.morphe.extension.shared.StringRef;
import app.morphe.extension.shared.Utils;

/**
 * Enhances Jetpack Compose's native floating {@link ActionMode} text selection menu to match
 * Android's {@code TextView} ({@code android.widget.Editor}):
 * <ul>
 *     <li>Adds the standard {@link android.R.id#shareText} ("Share") action when text is selected.</li>
 *     <li>Populates {@link Intent#ACTION_PROCESS_TEXT} items with {@link Menu#NONE}, order
 *         {@code 100 + i}, {@link MenuItem#setIntent(Intent)}, and
 *         {@link MenuItem#SHOW_AS_ACTION_IF_ROOM} so Android and OEM floating toolbars recognize
 *         them as native text-processing intents instead of plain forced actions.</li>
 *     <li>On Samsung One UI devices that expose {@code SecProcessTextManageAppsFragment}, mirrors
 *         Samsung's {@code Editor} behavior by filtering {@code PROCESS_TEXT} apps through
 *         {@code Settings.Global["process_text_manager_apps"]} and adding the overflow
 *         "Manage apps" action.</li>
 * </ul>
 */
public final class NativeTextSelectionMenu {
    private static final String NATIVE_TEXT_SELECTION_MENU =
            "newx.post_actions_media.native_text_selection_menu";
    private static final String SEARCH_ENGINE_SETTING =
            "newx.post_actions_media.text_selection_search_engine";
    private static final String SEARCH_CUSTOM_URL_SETTING =
            "newx.post_actions_media.text_selection_search_custom_url";
    private static final String TEXT_SELECTION_TRANSLATE_SETTING =
            "newx.post_actions_media.text_selection_translate";

    static final String SEARCH_ENGINE_SYSTEM = "system";
    static final String SEARCH_ENGINE_GOOGLE = "google";
    static final String SEARCH_ENGINE_DUCKDUCKGO = "duckduckgo";
    static final String SEARCH_ENGINE_PERPLEXITY = "perplexity";
    static final String SEARCH_ENGINE_KAGI = "kagi";
    static final String SEARCH_ENGINE_X = "x_search";
    static final String SEARCH_ENGINE_CUSTOM = "custom";

    private static final String TEXT_PLAIN_MIME_TYPE = "text/plain";
    private static final int MENU_ITEM_ORDER_SHARE = 5;
    private static final int MENU_ITEM_ID_WEB_SEARCH = 0x57454253;
    private static final int MENU_ITEM_ORDER_WEB_SEARCH = 6;
    private static final int MENU_ITEM_ID_TRANSLATE = 0x5452414E;
    private static final int MENU_ITEM_ORDER_TRANSLATE = 7;
    private static final int MENU_ITEM_ORDER_SAMSUNG_TRANSLATE = 16;
    private static final int MENU_ITEM_ORDER_PROCESS_TEXT_START = 100;
    private static final int MENU_ITEM_ORDER_MANAGE_APPS = 1000;
    private static final String SAMSUNG_PROCESS_TEXT_MANAGER_SETTING = "process_text_manager_apps";
    private static final String SAMSUNG_INTERPRETER_PACKAGE = "com.samsung.android.app.interpreter";
    private static final String SAMSUNG_TRANSLATOR_PACKAGE = "com.sec.android.app.translator";
    private static final String GOOGLE_TRANSLATE_PACKAGE = "com.google.android.apps.translate";
    private static final String SAMSUNG_MANAGE_APPS_RESOLVE_INFO_EXTRA = "resolveInfo";
    private static final String SAMSUNG_MANAGE_APPS_PACKAGE = "com.android.settings";
    private static final String SAMSUNG_MANAGE_APPS_CLASS =
            "com.samsung.android.settings.display.SecProcessTextManageAppsFragment";

    private static ComponentName samsungManageAppsComponent() {
        return new ComponentName(SAMSUNG_MANAGE_APPS_PACKAGE, SAMSUNG_MANAGE_APPS_CLASS);
    }

    private static volatile SelectionSnapshot currentSelection;

    private NativeTextSelectionMenu() {
    }

    private static final class SelectionSnapshot {
        final WeakReference<Context> contextRef;
        final String selectedText;
        final boolean editable;

        SelectionSnapshot(Context context, String selectedText, boolean editable) {
            this.contextRef = new WeakReference<>(context);
            this.selectedText = selectedText;
            this.editable = editable;
        }
    }

    private static boolean isEnabled() {
        return SettingsRegistry.getBooleanOrDefault(NATIVE_TEXT_SELECTION_MENU, false);
    }

    /**
     * Captures the active Compose text selection from Compose's {@code ProcessText} context-menu
     * builder. Returns {@code true} when the native menu enhancement is enabled so Compose skips
     * adding its plain {@code SHOW_AS_ACTION_ALWAYS}, intent-less {@code PROCESS_TEXT} items.
     */
    public static boolean recordSelection(
            Context context,
            boolean editable,
            CharSequence text,
            long selection
    ) {
        if (!isEnabled()) {
            currentSelection = null;
            return false;
        }
        String selectedText = extractSelectedText(text, selection);
        if (context == null || selectedText == null || selectedText.isEmpty()) {
            currentSelection = null;
        } else {
            currentSelection = new SelectionSnapshot(context, selectedText, editable);
        }
        return true;
    }

    public static void clearSelection() {
        currentSelection = null;
    }

    public static void onPopulateActionModeMenu(ActionMode mode, Menu menu) {
        if (!isEnabled() || mode == null || menu == null) return;

        SelectionSnapshot snapshot = currentSelection;
        if (snapshot == null || snapshot.selectedText.isEmpty()) return;

        // Only enhance menus that have an active text selection (not empty paste-only cursors).
        if (menu.findItem(android.R.id.copy) == null) return;

        Context context = snapshot.contextRef.get();
        if (context == null) return;

        try {
            PackageManager pm = context.getPackageManager();
            boolean samsungManageApps = pm != null && isSamsungManageAppsSupported(pm);
            addShareMenuItem(context, mode, menu, snapshot.selectedText);
            addWebSearchMenuItem(context, mode, menu, snapshot.selectedText);
            addTranslateMenuItem(context, mode, menu, snapshot.selectedText);
            if (pm != null) {
                addProcessTextMenuItems(
                        context,
                        pm,
                        mode,
                        menu,
                        snapshot.selectedText,
                        snapshot.editable,
                        samsungManageApps
                );
                if (samsungManageApps) {
                    addManageAppsMenuItem(context, pm, mode, menu);
                }
            }
        } catch (Exception exception) {
            NewXLogger.printException(
                    () -> "Failed to populate native text selection menu items",
                    exception
            );
        }
    }

    static String extractSelectedText(CharSequence text, long selection) {
        if (text == null || text.length() == 0) return null;
        int start = (int) (selection >>> 32);
        int end = (int) selection;
        int min = Math.min(start, end);
        int max = Math.max(start, end);
        if (min == max || min < 0 || max > text.length()) return null;
        return text.subSequence(min, max).toString();
    }

    static boolean isAllowedByProcessTextManager(String allowedApps, String activityName) {
        if (allowedApps == null) return true;
        if (activityName == null || activityName.isEmpty()) return false;
        for (String entry : allowedApps.split("#")) {
            if (activityName.equals(entry.trim())) return true;
        }
        return false;
    }

    static boolean isSamsungPriorityTranslator(String packageName) {
        if (packageName == null) return false;
        return packageName.contains(SAMSUNG_TRANSLATOR_PACKAGE)
                || packageName.contains(GOOGLE_TRANSLATE_PACKAGE);
    }

    /**
     * Builds the framework-contract {@code PROCESS_TEXT} intent. {@code editable} is the Compose
     * builder's boolean, which callers derive as {@code enabled && !readOnly}; like
     * {@code android.widget.Editor}, {@code EXTRA_PROCESS_TEXT_READONLY} is its negation.
     * Compose's own click handler in Twitter 12.48.1-12.50.0 (the {@code ProcessText} lambda
     * behind {@code androidx.compose.foundation.text.contextmenu.a.b}) passes the flag through
     * unnegated, so it reports editable fields as read-only and vice versa; this intentionally
     * does not mirror that. Results are never read back (plain {@code startActivity}), so the
     * extra only tells the target app whether offering a replacement makes sense.
     */
    static Intent createProcessTextIntent(
            String packageName,
            String activityName,
            String selectedText,
            boolean editable
    ) {
        return new Intent(Intent.ACTION_PROCESS_TEXT)
                .setType(TEXT_PLAIN_MIME_TYPE)
                .putExtra(Intent.EXTRA_PROCESS_TEXT, selectedText)
                .putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, !editable)
                .setClassName(packageName, activityName);
    }

    private static void addShareMenuItem(
            Context context,
            ActionMode mode,
            Menu menu,
            String selectedText
    ) {
        if (menu.findItem(android.R.id.shareText) != null) return;

        CharSequence shareTitle = resolveSystemString(context, "share", "Share");
        MenuItem shareItem = menu.add(
                Menu.NONE,
                android.R.id.shareText,
                MENU_ITEM_ORDER_SHARE,
                shareTitle
        );
        shareItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        shareItem.setOnMenuItemClickListener(item -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND)
                    .setType(TEXT_PLAIN_MIME_TYPE)
                    .putExtra(Intent.EXTRA_TEXT, selectedText);
            startActivitySafely(context, Intent.createChooser(shareIntent, null));
            mode.finish();
            return true;
        });
    }

    static String normalizeWebSearchQuery(String selectedText) {
        if (selectedText == null) return null;
        String trimmed = selectedText.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    static boolean isValidCustomSearchUrl(@Nullable String input) {
        if (input == null) return true;
        String trimmed = input.trim();
        if (trimmed.isEmpty()) return true;
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return false;
        if (!trimmed.contains("%s")) return false;
        try {
            URI uri = new URI(trimmed.replace("%s", "query"));
            return uri.getHost() != null && !uri.getHost().isEmpty();
        } catch (Exception ignored) {
            return false;
        }
    }

    /** Builds the browser search URL for the chosen search engine (or Google fallback). */
    @Nullable
    static String buildSearchUrl(
            @Nullable String engine,
            @Nullable String customUrlTemplate,
            @Nullable String selectedText
    ) {
        String query = normalizeWebSearchQuery(selectedText);
        if (query == null) return null;
        String encoded = encodeQueryParam(query);
        String resolvedEngine = engine == null ? SEARCH_ENGINE_SYSTEM : engine;
        return switch (resolvedEngine) {
            case SEARCH_ENGINE_DUCKDUCKGO -> "https://duckduckgo.com/?q=" + encoded;
            case SEARCH_ENGINE_PERPLEXITY -> "https://www.perplexity.ai/search?q=" + encoded;
            case SEARCH_ENGINE_KAGI -> "https://kagi.com/search?q=" + encoded;
            case SEARCH_ENGINE_X -> "https://x.com/search?q=" + encoded;
            case SEARCH_ENGINE_CUSTOM -> {
                String template = customUrlTemplate == null ? "" : customUrlTemplate.trim();
                if (!template.isEmpty() && isValidCustomSearchUrl(template)) {
                    yield template.replace("%s", encoded);
                }
                yield "https://www.google.com/search?q=" + encoded;
            }
            default -> "https://www.google.com/search?q=" + encoded;
        };
    }

    private static String encodeQueryParam(String query) {
        try {
            return URLEncoder.encode(query, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException impossible) {
            throw new IllegalStateException("UTF-8 is unavailable", impossible);
        }
    }

    static Intent createWebSearchIntent(String selectedText) {
        String query = normalizeWebSearchQuery(selectedText);
        if (query == null) return null;
        return new Intent(Intent.ACTION_WEB_SEARCH)
                .putExtra(SearchManager.QUERY, query);
    }

    @Nullable
    static Intent createWebSearchIntent(
            @Nullable String engine,
            @Nullable String customUrlTemplate,
            @Nullable String selectedText
    ) {
        String query = normalizeWebSearchQuery(selectedText);
        if (query == null) return null;
        if (engine == null || engine.isEmpty() || SEARCH_ENGINE_SYSTEM.equals(engine)) {
            return createWebSearchIntent(query);
        }
        String url = buildSearchUrl(engine, customUrlTemplate, query);
        if (url == null) return null;
        return new Intent(Intent.ACTION_VIEW, Uri.parse(url));
    }

    @Nullable
    static Intent createBrowserSearchFallbackIntent(String selectedText) {
        String url = buildSearchUrl(SEARCH_ENGINE_GOOGLE, "", selectedText);
        if (url == null) return null;
        return new Intent(Intent.ACTION_VIEW, Uri.parse(url));
    }

    private static void launchWebSearch(Context context, String query) {
        String engine = SettingsRegistry.getStringOrDefault(SEARCH_ENGINE_SETTING, SEARCH_ENGINE_SYSTEM);
        String customUrl = SettingsRegistry.getStringOrDefault(SEARCH_CUSTOM_URL_SETTING, "");
        if (engine == null || engine.isEmpty() || SEARCH_ENGINE_SYSTEM.equals(engine)) {
            Intent systemSearch = createWebSearchIntent(query);
            if (systemSearch != null && tryStartActivity(context, systemSearch)) {
                return;
            }
            // De-Googled devices (GrapheneOS/LineageOS) often lack an ACTION_WEB_SEARCH handler.
            Intent browserFallback = createBrowserSearchFallbackIntent(query);
            if (browserFallback != null) {
                startActivitySafely(context, browserFallback);
            }
            return;
        }
        Intent search = createWebSearchIntent(engine, customUrl, query);
        if (search != null) startActivitySafely(context, search);
    }

    private static void addWebSearchMenuItem(
            Context context,
            ActionMode mode,
            Menu menu,
            String selectedText
    ) {
        String query = normalizeWebSearchQuery(selectedText);
        if (query == null || menu.findItem(MENU_ITEM_ID_WEB_SEARCH) != null) return;
        CharSequence title = resolveSystemString(context, "websearch", "Web search");
        for (int index = 0; index < menu.size(); index++) {
            MenuItem existing = menu.getItem(index);
            if (existing != null && TextUtils.equals(title, existing.getTitle())) return;
        }
        MenuItem item = menu.add(
                Menu.NONE,
                MENU_ITEM_ID_WEB_SEARCH,
                MENU_ITEM_ORDER_WEB_SEARCH,
                title
        );
        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        item.setOnMenuItemClickListener(clicked -> {
            launchWebSearch(context, query);
            mode.finish();
            return true;
        });
    }

    private static void addTranslateMenuItem(
            Context context,
            ActionMode mode,
            Menu menu,
            String selectedText
    ) {
        if (!SettingsRegistry.getBooleanOrDefault(TEXT_SELECTION_TRANSLATE_SETTING, true)) return;
        String query = normalizeWebSearchQuery(selectedText);
        if (query == null || menu.findItem(MENU_ITEM_ID_TRANSLATE) != null) return;

        CharSequence title = strOrFallback("piko_newx_text_selection_translate_action", "Translate");
        MenuItem item = menu.add(
                Menu.NONE,
                MENU_ITEM_ID_TRANSLATE,
                MENU_ITEM_ORDER_TRANSLATE,
                title
        );
        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        item.setOnMenuItemClickListener(clicked -> {
            mode.finish();
            Activity activity = NewXUtils.findUsableActivity(context);
            if (activity != null) {
                NewXUtils.runOnUiThread(() -> showSelectionTranslateSheet(activity, query));
            }
            return true;
        });
    }

    private static void showSelectionTranslateSheet(Activity activity, String selectedText) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        TranslationProvider provider = resolveSelectionTextProvider();
        String providerName = provider.displayName();
        String target = TranslatorConfig.shared().resolvedTargetLanguage();

        TrayView sheet = new TrayView(activity);
        sheet.setTitle(strOrFallback("piko_newx_translation_sheet_title", "Translation"));
        sheet.setSubtitle(strOrFallback("piko_newx_translation_sheet_translating", "Translating\u2026"));

        TextView body = SettingsUi.titleText(activity);
        body.setText(selectedText);
        body.setTextIsSelectable(true);
        int inset = PikoTheme.dpToPx(activity, 24f);
        body.setPadding(inset, PikoTheme.dpToPx(activity, 12f), inset, 0);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(body, new LinearLayout.LayoutParams(-1, -2));
        sheet.setScrollableBodyView(content);

        String[] translatedText = new String[1];
        ButtonView copy = SettingsUi.sheetButton(
                activity,
                strOrFallback("piko_newx_translation_sheet_copy", "Copy translation")
        );
        copy.setEnabled(false);
        copy.setOnClickListener(ignored -> {
            String value = translatedText[0];
            if (value == null) return;
            ClipboardManager clipboard =
                    (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) return;
            clipboard.setPrimaryClip(ClipData.newPlainText(
                    strOrFallback("piko_newx_translation_sheet_title", "Translation"),
                    value
            ));
            Utils.showToastShort(strOrFallback("piko_newx_translation_sheet_copied", "Copied translation"));
        });
        sheet.addButton(copy);
        sheet.show();

        Thread worker = new Thread(() -> {
            try {
                TranslationResult result = provider.translateText(selectedText, null, target);
                NewXUtils.runOnUiThread(() -> {
                    if (!sheet.isShowing()) return;
                    translatedText[0] = result.text;
                    body.setText(result.text);
                    sheet.setSubtitle(selectionTranslationSubtitle(providerName, result.sourceLanguage, target));
                    copy.setEnabled(true);
                });
            } catch (Exception exception) {
                NewXLogger.printException(() -> "Selected text translation failed", exception);
                NewXUtils.runOnUiThread(() -> {
                    if (sheet.isShowing()) {
                        sheet.setSubtitle(strOrFallback(
                                "piko_newx_translation_sheet_failed",
                                "Could not translate this text. Check your connection and try again."
                        ));
                    }
                });
            }
        }, "Piko-Selection-Translate");
        worker.setDaemon(true);
        worker.start();
    }

    private static TranslationProvider resolveSelectionTextProvider() {
        TranslationProvider selected = TranslatorConfig.shared().selected();
        if (selected != null && selected.supportsText()) return selected;
        return new GoogleProvider();
    }

    private static String selectionTranslationSubtitle(
            String providerName,
            @Nullable String sourceLanguage,
            String targetLanguage
    ) {
        if (sourceLanguage == null || sourceLanguage.isEmpty()) {
            return strOrFallback("piko_newx_translation_sheet_by", "Translated by %1$s", providerName);
        }
        String srcName = displayLanguageName(sourceLanguage);
        String dstName = displayLanguageName(targetLanguage);
        return srcName + " \u2192 " + dstName + " \u00b7 " + providerName;
    }

    private static String displayLanguageName(String languageTag) {
        String displayName = Locale.forLanguageTag(languageTag).getDisplayLanguage(Locale.getDefault());
        return displayName == null || displayName.isEmpty() ? languageTag : displayName;
    }

    private static String strOrFallback(String key, String fallback, Object... args) {
        try {
            String value = args.length == 0 ? StringRef.str(key) : StringRef.str(key, args);
            if (value != null && !value.isEmpty() && !value.equals(key)) return value;
        } catch (RuntimeException ignored) {
        }
        return args.length == 0 ? fallback : String.format(Locale.getDefault(), fallback, args);
    }

    public static final class CustomSearchUrlValidator implements SettingsValueValidator {
        @Override
        @Nullable
        public String errorMessage(String value) {
            if (isValidCustomSearchUrl(value)) return null;
            return strOrFallback(
                    "piko_newx_text_selection_search_custom_url_invalid",
                    "Enter a valid http(s) URL containing %s"
            );
        }
    }

    private static void addManageAppsMenuItem(
            Context context,
            PackageManager pm,
            ActionMode mode,
            Menu menu
    ) {
        int manageAppsId = resolveSystemId("manage_apps");
        CharSequence manageAppsTitle = resolveSystemString(context, "manage_apps", "Manage apps");
        if (hasManageAppsMenuItem(menu, manageAppsId, manageAppsTitle)) return;

        MenuItem manageItem = menu.add(
                Menu.NONE,
                manageAppsId,
                MENU_ITEM_ORDER_MANAGE_APPS,
                manageAppsTitle
        );
        // Matches Samsung's Editor$TextActionModeCallback (setShowAsAction(8)), which marks the
        // item as requiresOverflow() so FloatingToolbar always places it at the bottom of overflow.
        manageItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_COLLAPSE_ACTION_VIEW);
        manageItem.setOnMenuItemClickListener(item -> {
            Intent processTextQuery = new Intent(Intent.ACTION_PROCESS_TEXT)
                    .setType(TEXT_PLAIN_MIME_TYPE);
            List<ResolveInfo> allHandlers = pm.queryIntentActivities(processTextQuery, 0);
            String resolveInfoStr = allHandlers != null ? allHandlers.toString() : "";
            Intent manageIntent = new Intent()
                    .setComponent(samsungManageAppsComponent())
                    .putExtra(SAMSUNG_MANAGE_APPS_RESOLVE_INFO_EXTRA, resolveInfoStr);
            startActivitySafely(context, manageIntent);
            mode.finish();
            return true;
        });
    }

    private static boolean hasManageAppsMenuItem(Menu menu, int manageAppsId, CharSequence title) {
        if (manageAppsId != Menu.NONE && menu.findItem(manageAppsId) != null) {
            return true;
        }
        int size = menu.size();
        for (int i = 0; i < size; i++) {
            MenuItem item = menu.getItem(i);
            if (item != null && item.getOrder() == MENU_ITEM_ORDER_MANAGE_APPS
                    && TextUtils.equals(title, item.getTitle())) {
                return true;
            }
        }
        return false;
    }

    private static void addProcessTextMenuItems(
            Context context,
            PackageManager pm,
            ActionMode mode,
            Menu menu,
            String selectedText,
            boolean editable,
            boolean samsungManageApps
    ) {
        if (hasProcessTextIntentItem(menu)) return;

        String allowedApps = samsungManageApps ? readManagedProcessTextApps(context) : null;
        List<ResolveInfo> supported = querySupportedProcessTextActivities(context, pm);
        for (int i = 0; i < supported.size(); i++) {
            ResolveInfo info = supported.get(i);
            ActivityInfo ai = info.activityInfo;
            if (ai == null || ai.packageName == null || ai.name == null) continue;
            if (samsungManageApps && ai.packageName.contains(SAMSUNG_INTERPRETER_PACKAGE)) {
                continue;
            }
            if (samsungManageApps && !isAllowedByProcessTextManager(allowedApps, ai.name)) {
                continue;
            }

            CharSequence label = info.loadLabel(pm);
            if (label == null || label.length() == 0) continue;

            int order = samsungManageApps && isSamsungPriorityTranslator(ai.packageName)
                    ? MENU_ITEM_ORDER_SAMSUNG_TRANSLATE
                    : MENU_ITEM_ORDER_PROCESS_TEXT_START + i;

            Intent processTextIntent = createProcessTextIntent(
                    ai.packageName,
                    ai.name,
                    selectedText,
                    editable
            );
            MenuItem item = menu.add(
                    Menu.NONE,
                    Menu.NONE,
                    order,
                    label
            );
            item.setIntent(processTextIntent);
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
            item.setOnMenuItemClickListener(clicked -> {
                startActivitySafely(context, processTextIntent);
                mode.finish();
                return true;
            });
        }
    }

    private static boolean isSamsungManageAppsSupported(PackageManager pm) {
        try {
            ResolveInfo resolved = pm.resolveActivity(
                    new Intent().setComponent(samsungManageAppsComponent()),
                    0
            );
            return resolved != null
                    && resolved.activityInfo != null
                    && resolved.activityInfo.exported;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static String readManagedProcessTextApps(Context context) {
        try {
            return Settings.Global.getString(
                    context.getContentResolver(),
                    SAMSUNG_PROCESS_TEXT_MANAGER_SETTING
            );
        } catch (Exception ignored) {
            return null;
        }
    }

    private static boolean hasProcessTextIntentItem(Menu menu) {
        int size = menu.size();
        for (int i = 0; i < size; i++) {
            MenuItem item = menu.getItem(i);
            Intent intent = item != null ? item.getIntent() : null;
            if (intent != null && Intent.ACTION_PROCESS_TEXT.equals(intent.getAction())) {
                return true;
            }
        }
        return false;
    }

    private static List<ResolveInfo> querySupportedProcessTextActivities(
            Context context,
            PackageManager pm
    ) {
        Intent query = new Intent(Intent.ACTION_PROCESS_TEXT).setType(TEXT_PLAIN_MIME_TYPE);
        List<ResolveInfo> resolved = pm.queryIntentActivities(query, 0);
        if (resolved == null || resolved.isEmpty()) return new ArrayList<>();

        String selfPackage = context.getPackageName();
        List<ResolveInfo> supported = new ArrayList<>(resolved.size());
        for (ResolveInfo info : resolved) {
            ActivityInfo ai = info != null ? info.activityInfo : null;
            if (ai == null) continue;
            if ((selfPackage != null && selfPackage.equals(ai.packageName))
                    || (ai.exported && (ai.permission == null
                    || context.checkSelfPermission(ai.permission)
                    == PackageManager.PERMISSION_GRANTED))) {
                supported.add(info);
            }
        }
        return supported;
    }

    private static int resolveSystemId(String name) {
        try {
            return Resources.getSystem().getIdentifier(name, "id", "android");
        } catch (Exception ignored) {
            return Menu.NONE;
        }
    }

    private static CharSequence resolveSystemString(
            Context context,
            String name,
            String fallback
    ) {
        try {
            int resId = Resources.getSystem().getIdentifier(name, "string", "android");
            if (resId != 0) {
                CharSequence label = context.getText(resId);
                if (label != null && label.length() > 0) return label;
            }
        } catch (Exception ignored) {
            // Fall back to English label if the framework resource is unavailable.
        }
        return fallback;
    }

    private static boolean tryStartActivity(Context context, Intent intent) {
        try {
            PackageManager pm = context.getPackageManager();
            if (pm != null && intent.resolveActivity(pm) == null) {
                return false;
            }
            Activity activity = findActivity(context);
            if (activity != null) {
                activity.startActivity(intent);
            } else {
                Intent taskIntent = new Intent(intent);
                taskIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(taskIntent);
            }
            return true;
        } catch (ActivityNotFoundException | SecurityException exception) {
            return false;
        }
    }

    private static void startActivitySafely(Context context, Intent intent) {
        try {
            Activity activity = findActivity(context);
            if (activity != null) {
                activity.startActivity(intent);
            } else {
                Intent taskIntent = new Intent(intent);
                taskIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(taskIntent);
            }
        } catch (ActivityNotFoundException | SecurityException exception) {
            NewXLogger.printException(
                    () -> "Failed to launch text selection action " + intent.getAction(),
                    exception
            );
        }
    }

    private static Activity findActivity(Context context) {
        return NewXUtils.findActivity(context);
    }
}
