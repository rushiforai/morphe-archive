package dev.jason.gboardpatches.extension.customsettings;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.favemoji.FavemojiHelper;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Settings feature for Gboard customization tweaks (swipe selection, favemoji, digit snippets,
 * flag overrides). Backed by {@link CustomSettingsHelper}.
 */
public final class GboardCustomSettingsFeature implements GboardPatchesSettingsContract.Feature {

    private final String entryTitle;
    private final String entrySummary;
    private final String headerBadge;
    private final String sectionTitle;
    private final String swipeTitle;
    private final String swipeSummary;
    private final String favemojiTitle;
    private final String favemojiSummary;
    private final String snippetsTitle;
    private final String snippetsSummary;
    private final String geminiTitle;
    private final String geminiSummary;
    private final String flagTitle;
    private final String flagSummary;

    public GboardCustomSettingsFeature(Context context) {
        this.entryTitle = text(context, R.string.gboard_patches_custom_settings_title);
        this.entrySummary = text(context, R.string.gboard_patches_custom_settings_summary);
        this.headerBadge = text(context, R.string.gboard_patches_header_badge);
        this.sectionTitle = text(context, R.string.gboard_patches_custom_section);
        this.swipeTitle = text(context, R.string.gboard_patches_custom_swipe_selection_title);
        this.swipeSummary = text(context, R.string.gboard_patches_custom_swipe_selection_summary);
        this.favemojiTitle = text(context, R.string.gboard_patches_custom_favemoji_title);
        this.favemojiSummary = text(context, R.string.gboard_patches_custom_favemoji_summary);
        this.snippetsTitle = text(context, R.string.gboard_patches_custom_snippets_title);
        this.snippetsSummary = text(context, R.string.gboard_patches_custom_snippets_summary);
        this.geminiTitle = text(context, R.string.gboard_patches_custom_gemini_title);
        this.geminiSummary = text(context, R.string.gboard_patches_custom_gemini_summary);
        this.flagTitle = text(context, R.string.gboard_patches_custom_flag_overrides_title);
        this.flagSummary = text(context, R.string.gboard_patches_custom_flag_overrides_summary);
    }

    @Override
    public String getEntryTitle() {
        return entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return entrySummary;
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.CUSTOM;
    }

    @Override
    public String getEntryTone() {
        return "slate";
    }

    @Override
    public boolean isAvailable(@NonNull Context context) {
        return true;
            }

            @Override
                        public GboardPatchesSettingsContract.Screen buildScreen(
                                @NonNull GboardPatchesSettingsContract.FeatureHost host) {
                    Context ctx = host.getContext();
                    return new GboardPatchesSettingsContract.Screen(
                            entryTitle,
                            headerBadge,
                            entryTitle,
                            entrySummary,
                            Collections.emptyList(),
                            Arrays.asList(
                                    new GboardPatchesSettingsContract.Section(
                                            sectionTitle,
                                            Arrays.asList(
                                                    new GboardPatchesSettingsContract.NavigationRow(
                                                            swipeTitle,
                                                            swipeSummary,
                                                            true,
                                                            () -> GboardPatchesSettingsContract.openFeature(host, new GboardSwipeSelectionSettingsFeature(ctx, headerBadge))),
                                                    new GboardPatchesSettingsContract.NavigationRow(
                                                            favemojiTitle,
                                                            favemojiSummary,
                                                            true,
                                                            () -> GboardPatchesSettingsContract.openFeature(host, new GboardFavemojiSettingsFeature(ctx, headerBadge))),
                                                    new GboardPatchesSettingsContract.NavigationRow(
                                                            snippetsTitle,
                                                            snippetsSummary,
                                                            true,
                                                            () -> GboardPatchesSettingsContract.openFeature(host, new GboardSnippetsSettingsFeature(ctx, headerBadge))),
                                                    new GboardPatchesSettingsContract.NavigationRow(
                                                            geminiTitle,
                                                            geminiSummary,
                                                            true,
                                                            () -> GboardPatchesSettingsContract.openFeature(host, new GboardGeminiSettingsFeature(ctx, headerBadge))),
                                                    new GboardPatchesSettingsContract.NavigationRow(
                                                            flagTitle,
                                                            flagSummary,
                                                            true,
                                                            () -> GboardPatchesSettingsContract.openFeature(host, new GboardFlagOverridesSettingsFeature(ctx, headerBadge)))))),
                            GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    // Sub-feature classes for each custom setting category
    public static final class GboardSwipeSelectionSettingsFeature implements GboardPatchesSettingsContract.Feature {
        private final Context context;
            private final String headerBadge;

            public GboardSwipeSelectionSettingsFeature(Context context, String headerBadge) {
                this.context = context;
                this.headerBadge = headerBadge;
            }

            @Override public String getEntryTitle() { return text(context, R.string.gboard_patches_custom_swipe_selection_title); }
            @Override public String getEntrySummary() { return text(context, R.string.gboard_patches_custom_swipe_selection_summary); }
            @Override public int getEntryIcon() { return GboardPatchesIcons.SWIPE_SELECTION; }
            @Override public String getEntryTone() { return "slate"; }
            @Override public boolean isAvailable(@NonNull Context context) { return true; }
            @Override public @NonNull List<GboardPatchesSettingsContract.Feature> getNavigationChildren() { return Collections.emptyList(); }

            @Override public GboardPatchesSettingsContract.Screen buildScreen(@NonNull GboardPatchesSettingsContract.FeatureHost host) {
                Context ctx = host.getContext();
                SharedPreferences prefs = CustomSettingsHelper.preferences(ctx);
                boolean enabled = prefs.getBoolean(CustomSettingsHelper.KEY_SWIPE_SELECTION_ENABLED, true);
                float hSens = prefs.getFloat(CustomSettingsHelper.KEY_SWIPE_HORIZONTAL_SENSITIVITY, 1.0f);
                float vSens = prefs.getFloat(CustomSettingsHelper.KEY_SWIPE_VERTICAL_SENSITIVITY, 1.0f);

                GboardPatchesSettingsContract.ToggleRow masterRow = new GboardPatchesSettingsContract.ToggleRow(
                        text(ctx, R.string.gboard_patches_custom_swipe_selection_enabled_title),
                        text(ctx, R.string.gboard_patches_custom_swipe_selection_enabled_summary),
                        true,
                        enabled,
                        value -> {
                            prefs.edit().putBoolean(CustomSettingsHelper.KEY_SWIPE_SELECTION_ENABLED, value).apply();
                            CustomSettingsHelper.invalidateCache();
                            GboardPatchesSettingsContract.refresh(host);
                        });

                GboardPatchesSettingsContract.SliderRow hSensRow = new GboardPatchesSettingsContract.SliderRow(
                        text(ctx, R.string.gboard_patches_custom_swipe_horizontal_sensitivity_title),
                        hSens + "x",
                        50, 200, 5, (int)(hSens * 100), true,
                        value -> value / 100f + "x",
                        value -> {
                            prefs.edit().putFloat(CustomSettingsHelper.KEY_SWIPE_HORIZONTAL_SENSITIVITY, value / 100f).apply();
                            CustomSettingsHelper.invalidateCache();
                            GboardPatchesSettingsContract.refresh(host);
                        });

                GboardPatchesSettingsContract.SliderRow vSensRow = new GboardPatchesSettingsContract.SliderRow(
                        text(ctx, R.string.gboard_patches_custom_swipe_vertical_sensitivity_title),
                        vSens + "x",
                        50, 200, 5, (int)(vSens * 100), true,
                        value -> value / 100f + "x",
                        value -> {
                            prefs.edit().putFloat(CustomSettingsHelper.KEY_SWIPE_VERTICAL_SENSITIVITY, value / 100f).apply();
                            CustomSettingsHelper.invalidateCache();
                            GboardPatchesSettingsContract.refresh(host);
                        });

                return new GboardPatchesSettingsContract.Screen(
                    text(ctx, R.string.gboard_patches_custom_swipe_selection_title),
                        headerBadge,
                        text(ctx, R.string.gboard_patches_custom_swipe_selection_title),
                        text(ctx, R.string.gboard_patches_custom_swipe_selection_summary),
                        Collections.emptyList(),
                        Arrays.asList(
                                new GboardPatchesSettingsContract.Section(
                                        text(ctx, R.string.gboard_patches_custom_swipe_selection_section),
                                                    Arrays.asList(masterRow, hSensRow, vSensRow))),
                        GboardPatchesSettingsContract.RefreshPolicy.none(),
                        GboardPatchesSettingsContract.PanelStyle.FLAT);
            }
        }

    public static final class GboardFavemojiSettingsFeature implements GboardPatchesSettingsContract.Feature {
            private final Context context;
            private final String headerBadge;

            public GboardFavemojiSettingsFeature(Context context, String headerBadge) {
                this.context = context;
                this.headerBadge = headerBadge;
            }

            @Override public String getEntryTitle() { return text(context, R.string.gboard_patches_custom_favemoji_title); }
            @Override public String getEntrySummary() { return text(context, R.string.gboard_patches_custom_favemoji_summary); }
            @Override public int getEntryIcon() { return GboardPatchesIcons.FAVEMOJI; }
            @Override public String getEntryTone() { return "slate"; }
            @Override public boolean isAvailable(@NonNull Context context) { return true; }
            @Override public @NonNull List<GboardPatchesSettingsContract.Feature> getNavigationChildren() { return Collections.emptyList(); }

            @Override public GboardPatchesSettingsContract.Screen buildScreen(@NonNull GboardPatchesSettingsContract.FeatureHost host) {
                Context ctx = host.getContext();
                SharedPreferences prefs = CustomSettingsHelper.preferences(ctx);
                boolean enabled = prefs.getBoolean(CustomSettingsHelper.KEY_FAVEMOJI_ENABLED, false);
                String list = prefs.getString(CustomSettingsHelper.KEY_FAVEMOJI_LIST, "");
                boolean collapse = prefs.getBoolean(CustomSettingsHelper.KEY_COLLAPSE_EMOJI_KITCHEN, false);

                GboardPatchesSettingsContract.ToggleRow enabledRow = new GboardPatchesSettingsContract.ToggleRow(
                        text(ctx, R.string.gboard_patches_custom_favemoji_enabled_title),
                        text(ctx, R.string.gboard_patches_custom_favemoji_enabled_summary),
                        true,
                        enabled,
                        value -> {
                            prefs.edit().putBoolean(CustomSettingsHelper.KEY_FAVEMOJI_ENABLED, value).apply();
                            CustomSettingsHelper.invalidateCache();
                            GboardPatchesSettingsContract.refresh(host);
                        });

                // Tappable row: opens a dialog to edit the pinned emoji list
                GboardPatchesSettingsContract.CommandRow listRow = new GboardPatchesSettingsContract.CommandRow(
                        text(ctx, R.string.gboard_patches_custom_favemoji_list_title),
                        list.isEmpty() ? text(ctx, R.string.gboard_patches_custom_favemoji_list_summary) : list,
                        true,
                        () -> GboardPatchesSettingsContract.showTextInputDialog(
                                host,
                                text(ctx, R.string.gboard_patches_custom_favemoji_list_title),
                                text(ctx, R.string.gboard_patches_custom_favemoji_list_summary),
                                list,
                                value -> {
                                    String normalized = value == null ? "" : value;
                                    CustomSettingsHelper.setFavemojiList(normalized);
                                    boolean favemojiEnabled = prefs.getBoolean(CustomSettingsHelper.KEY_FAVEMOJI_ENABLED, false);
                                    try {
                                        FavemojiHelper.syncFavoritesToDatabase(ctx, favemojiEnabled, normalized);
                                    } catch (Throwable throwable) {
                                        android.util.Log.w("GboardPatches", "Failed to sync the favorite emoji list", throwable);
                                    }
                                    GboardPatchesSettingsContract.refresh(host);
                                }));

                GboardPatchesSettingsContract.ToggleRow collapseRow = new GboardPatchesSettingsContract.ToggleRow(
                        text(ctx, R.string.gboard_patches_custom_collapse_emoji_kitchen_title),
                        text(ctx, R.string.gboard_patches_custom_collapse_emoji_kitchen_summary),
                        true,
                        collapse,
                        value -> {
                            prefs.edit().putBoolean(CustomSettingsHelper.KEY_COLLAPSE_EMOJI_KITCHEN, value).apply();
                            CustomSettingsHelper.invalidateCache();
                            GboardPatchesSettingsContract.refresh(host);
                        });

                return new GboardPatchesSettingsContract.Screen(
                        text(ctx, R.string.gboard_patches_custom_favemoji_title),
                        headerBadge,
                        text(ctx, R.string.gboard_patches_custom_favemoji_title),
                        text(ctx, R.string.gboard_patches_custom_favemoji_summary),
                        Collections.emptyList(),
                        Arrays.asList(
                                new GboardPatchesSettingsContract.Section(
                                        text(ctx, R.string.gboard_patches_custom_favemoji_section),
                                                    Arrays.asList(enabledRow, listRow, collapseRow))),
                        GboardPatchesSettingsContract.RefreshPolicy.none(),
                        GboardPatchesSettingsContract.PanelStyle.FLAT);
            }
        }

    public static final class GboardSnippetsSettingsFeature implements GboardPatchesSettingsContract.Feature {
            private final Context context;
            private final String headerBadge;

            public GboardSnippetsSettingsFeature(Context context, String headerBadge) {
                this.context = context;
                this.headerBadge = headerBadge;
            }

            @Override public String getEntryTitle() { return text(context, R.string.gboard_patches_custom_snippets_title); }
            @Override public String getEntrySummary() { return text(context, R.string.gboard_patches_custom_snippets_summary); }
            @Override public int getEntryIcon() { return GboardPatchesIcons.SNIPPETS; }
            @Override public String getEntryTone() { return "slate"; }
            @Override public boolean isAvailable(@NonNull Context context) { return true; }
            @Override public @NonNull List<GboardPatchesSettingsContract.Feature> getNavigationChildren() { return Collections.emptyList(); }

            @Override public GboardPatchesSettingsContract.Screen buildScreen(@NonNull GboardPatchesSettingsContract.FeatureHost host) {
                Context ctx = host.getContext();
                SharedPreferences prefs = CustomSettingsHelper.preferences(ctx);

                java.util.List<GboardPatchesSettingsContract.Row> rows = new java.util.ArrayList<>();
                for (int i = 0; i < 10; i++) {
                    final int digit = i;
                    String value = prefs.getString(CustomSettingsHelper.KEY_SNIPPET_PREFIX + digit, "");
                    final String currentValue = value;
                    rows.add(new GboardPatchesSettingsContract.CommandRow(
                            text(ctx, R.string.gboard_patches_custom_snippet_title, String.valueOf(digit)),
                            value.isEmpty() ? text(ctx, R.string.gboard_patches_custom_snippet_summary) : value,
                            true,
                            () -> GboardPatchesSettingsContract.showTextInputDialog(
                                    host,
                                    text(ctx, R.string.gboard_patches_custom_snippet_title, String.valueOf(digit)),
                                    text(ctx, R.string.gboard_patches_custom_snippet_summary),
                                    currentValue,
                                    newValue -> {
                                        CustomSettingsHelper.setSnippet(digit, newValue == null ? "" : newValue);
                                        GboardPatchesSettingsContract.refresh(host);
                                    })));
                }

                return new GboardPatchesSettingsContract.Screen(
                        text(ctx, R.string.gboard_patches_custom_snippets_title),
                        headerBadge,
                        text(ctx, R.string.gboard_patches_custom_snippets_title),
                        text(ctx, R.string.gboard_patches_custom_snippets_summary),
                        Collections.emptyList(),
                        Collections.singletonList(new GboardPatchesSettingsContract.Section(
                                text(ctx, R.string.gboard_patches_custom_snippets_section), rows)),
                        GboardPatchesSettingsContract.RefreshPolicy.none(),
                        GboardPatchesSettingsContract.PanelStyle.FLAT);
            }
        }

    public static final class GboardGeminiSettingsFeature implements GboardPatchesSettingsContract.Feature {
        private final Context context;
        private final String headerBadge;

        public GboardGeminiSettingsFeature(Context context, String headerBadge) {
            this.context = context;
            this.headerBadge = headerBadge;
        }

        @Override public String getEntryTitle() { return text(context, R.string.gboard_patches_custom_gemini_title); }
        @Override public String getEntrySummary() { return text(context, R.string.gboard_patches_custom_gemini_summary); }
        @Override public int getEntryIcon() { return GboardPatchesIcons.CUSTOM; }
        @Override public String getEntryTone() { return "slate"; }
        @Override public boolean isAvailable(@NonNull Context context) { return true; }
        @Override public @NonNull List<GboardPatchesSettingsContract.Feature> getNavigationChildren() { return Collections.emptyList(); }

        @Override public GboardPatchesSettingsContract.Screen buildScreen(@NonNull GboardPatchesSettingsContract.FeatureHost host) {
            Context ctx = host.getContext();
            CustomSettingsHelper.ensureInitialized(ctx);
            String apiKey = CustomSettingsHelper.getGeminiApiKey();
            String action1Prompt = CustomSettingsHelper.getGeminiAction1Prompt();
            String action2Prompt = CustomSettingsHelper.getGeminiAction2Prompt();
            String defaultLabel = text(ctx, R.string.gboard_patches_option_default);

            String apiKeyTitle = text(ctx, R.string.gboard_patches_custom_gemini_api_key_title);
            String apiKeySummary = apiKey.isEmpty()
                    ? text(ctx, R.string.gboard_patches_custom_gemini_api_key_summary)
                    : text(ctx, R.string.gboard_patches_custom_gemini_api_key_set);
            String apiKeyHint = text(ctx, R.string.gboard_patches_custom_gemini_api_key_hint);
            GboardPatchesSettingsContract.CommandRow apiKeyRow = new GboardPatchesSettingsContract.CommandRow(
                    apiKeyTitle,
                    apiKeySummary,
                    true,
                    () -> GboardPatchesSettingsContract.showTextInputDialog(
                            host,
                            apiKeyTitle,
                            apiKeyHint,
                            apiKey,
                            value -> {
                                CustomSettingsHelper.ensureInitialized(ctx);
                                CustomSettingsHelper.setGeminiApiKey(value == null ? "" : value.trim());
                                GboardPatchesSettingsContract.refresh(host);
                            }));

            String action1Title = text(ctx, R.string.gboard_patches_custom_gemini_action_1_title);
            String action1Summary = text(ctx, R.string.gboard_patches_custom_gemini_action_1_summary);
            GboardPatchesSettingsContract.CommandRow action1Row = new GboardPatchesSettingsContract.CommandRow(
                    action1Title,
                    action1Prompt.isEmpty() ? defaultLabel : action1Prompt,
                    true,
                    () -> GboardPatchesSettingsContract.showTextInputDialog(
                            host,
                            action1Title,
                            action1Summary,
                            action1Prompt,
                            value -> {
                                CustomSettingsHelper.ensureInitialized(ctx);
                                CustomSettingsHelper.setGeminiAction1Prompt(value == null ? "" : value.trim());
                                GboardPatchesSettingsContract.refresh(host);
                            }));

            String action2Title = text(ctx, R.string.gboard_patches_custom_gemini_action_2_title);
            String action2Summary = text(ctx, R.string.gboard_patches_custom_gemini_action_2_summary);
            GboardPatchesSettingsContract.CommandRow action2Row = new GboardPatchesSettingsContract.CommandRow(
                    action2Title,
                    action2Prompt.isEmpty() ? defaultLabel : action2Prompt,
                    true,
                    () -> GboardPatchesSettingsContract.showTextInputDialog(
                            host,
                            action2Title,
                            action2Summary,
                            action2Prompt,
                            value -> {
                                CustomSettingsHelper.ensureInitialized(ctx);
                                CustomSettingsHelper.setGeminiAction2Prompt(value == null ? "" : value.trim());
                                GboardPatchesSettingsContract.refresh(host);
                            }));

            return new GboardPatchesSettingsContract.Screen(
                    text(ctx, R.string.gboard_patches_custom_gemini_title),
                    headerBadge,
                    text(ctx, R.string.gboard_patches_custom_gemini_title),
                    text(ctx, R.string.gboard_patches_custom_gemini_summary),
                    Collections.emptyList(),
                    Arrays.asList(
                            new GboardPatchesSettingsContract.Section(
                                    text(ctx, R.string.gboard_patches_custom_gemini_section),
                                    Arrays.asList(apiKeyRow, action1Row, action2Row))),
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        }
    }

    public static final class GboardFlagOverridesSettingsFeature implements GboardPatchesSettingsContract.Feature {
        private final Context context;
            private final String headerBadge;

            public GboardFlagOverridesSettingsFeature(Context context, String headerBadge) {
                this.context = context;
                this.headerBadge = headerBadge;
            }

            @Override public String getEntryTitle() { return text(context, R.string.gboard_patches_custom_flag_overrides_title); }
            @Override public String getEntrySummary() { return text(context, R.string.gboard_patches_custom_flag_overrides_summary); }
            @Override public int getEntryIcon() { return GboardPatchesIcons.FLAG_OVERRIDE; }
            @Override public String getEntryTone() { return "slate"; }
            @Override public boolean isAvailable(@NonNull Context context) { return true; }
            @Override public @NonNull List<GboardPatchesSettingsContract.Feature> getNavigationChildren() { return Collections.emptyList(); }

            @Override public GboardPatchesSettingsContract.Screen buildScreen(@NonNull GboardPatchesSettingsContract.FeatureHost host) {
                Context ctx = host.getContext();
                SharedPreferences prefs = CustomSettingsHelper.preferences(ctx);
                boolean hideUndo = prefs.getBoolean(CustomSettingsHelper.KEY_HIDE_UNDO_SUGGESTIONS, false);
                int columns = prefs.getInt(CustomSettingsHelper.KEY_EMOJI_PICKER_COLUMNS, 0);

                GboardPatchesSettingsContract.ToggleRow hideUndoRow = new GboardPatchesSettingsContract.ToggleRow(
                        text(ctx, R.string.gboard_patches_custom_hide_undo_suggestions_title),
                        text(ctx, R.string.gboard_patches_custom_hide_undo_suggestions_summary),
                        true,
                        hideUndo,
                        value -> {
                            prefs.edit().putBoolean(CustomSettingsHelper.KEY_HIDE_UNDO_SUGGESTIONS, value).apply();
                            CustomSettingsHelper.invalidateCache();
                            GboardPatchesSettingsContract.refresh(host);
                        });

                GboardPatchesSettingsContract.SelectorRow columnsRow = new GboardPatchesSettingsContract.SelectorRow(
                        text(ctx, R.string.gboard_patches_custom_emoji_picker_columns_title),
                        text(ctx, R.string.gboard_patches_custom_emoji_picker_columns_summary),
                        columns > 0 ? Integer.toString(columns) : text(ctx, R.string.gboard_patches_option_default),
                        true,
                        () -> GboardPatchesSettingsContract.showPositiveIntegerDialog(
                                host,
                                text(ctx, R.string.gboard_patches_custom_emoji_picker_columns_title),
                                text(ctx, R.string.gboard_patches_custom_emoji_picker_columns_dialog_hint),
                                columns,
                                value -> {
                                    prefs.edit().putInt(CustomSettingsHelper.KEY_EMOJI_PICKER_COLUMNS, Math.max(0, value)).apply();
                                    CustomSettingsHelper.invalidateCache();
                                    GboardPatchesSettingsContract.refresh(host);
                                }));

                return new GboardPatchesSettingsContract.Screen(
                    text(ctx, R.string.gboard_patches_custom_flag_overrides_title),
                        headerBadge,
                        text(ctx, R.string.gboard_patches_custom_flag_overrides_title),
                        text(ctx, R.string.gboard_patches_custom_flag_overrides_summary),
                        Collections.emptyList(),
                        Arrays.asList(
                                new GboardPatchesSettingsContract.Section(
                                        text(ctx, R.string.gboard_patches_custom_flag_overrides_section),
                                        Arrays.asList(hideUndoRow, columnsRow))),
                        GboardPatchesSettingsContract.RefreshPolicy.none(),
                        GboardPatchesSettingsContract.PanelStyle.FLAT);
            }
        }

    private static String text(Context context, int resId, Object... args) {
            if (args == null || args.length == 0) {
                return GboardSettingsText.get(context, resId);
            }
            return GboardSettingsText.format(context, resId, args);
        }

        private static String text(int resId, Object... args) {
            // This overload is used when context is available implicitly
            // But we need a context, so we'll throw an exception to catch misuse
            throw new UnsupportedOperationException("text(int, Object...) requires a Context");
        }
    }
