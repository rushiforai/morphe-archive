package dev.jason.gboardpatches.extension.clipboard;

import android.content.*;
import android.util.Log;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.clipboardcontentlimit.GboardClipboardContentLimitSettingsRow;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.*;

public final class GboardClipboardSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardClipboard";
    private final GboardClipboardMetadataSettingsSection metadataSection = new GboardClipboardMetadataSettingsSection();
    private final GboardClipboardLayoutSettingsSection layoutSection = new GboardClipboardLayoutSettingsSection();
    private final GboardClipboardRetentionSettingsSection retentionSection = new GboardClipboardRetentionSettingsSection();
    private final GboardClipboardContentLimitSettingsRow contentLimitSettingsRow = new GboardClipboardContentLimitSettingsRow();
    private final GboardWebClipboardSettingsFeature webClipboardFeature = new GboardWebClipboardSettingsFeature();

    private String headerBadge = "Rambler Bangla", entryTitle = "Clipboard",
            entrySummary = "Retention, limits, layout columns & Web Clipboard.", errorTitle = "Clipboard settings unavailable",
            errorSummary = "The clipboard settings screen failed to load. Reopen Gboard settings and try again.",
            sectionGeneral = "General", sectionMetadata = "Metadata", sectionLayout = "Layout", sectionRetention = "Retention", sectionExtensions = "Extensions";

    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public int getEntryIcon() { return GboardPatchesIcons.CLIPBOARD; }
    @Override public String getEntryTone() { return "amber"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_CLIPBOARD_SHARING; }
    public GboardPatchesSettingsContract.Feature getWebClipboardFeature() { return webClipboardFeature; }
    @Override public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() { return Collections.singletonList(webClipboardFeature); }

    @Override public String getEntryBadge(Context context) {
        SharedPreferences prefs = GboardPatchesSettings.credentialOnlyPreferencesOrNull(context, GboardClipboardSettings.PREF_FILE);
        return prefs == null ? null : (GboardClipboardSettings.readClipboardEnabled(prefs) ? "On" : "Off");
    }

    @Override public boolean isAvailable(Context context) {
        initializeText(context);
        return GboardPatchesFeatureAvailability.hasAnyFeature(context,
                GboardPatchesFeatureAvailability.FEATURE_CLIPBOARD_ENHANCEMENTS,
                GboardPatchesFeatureAvailability.FEATURE_CLIPBOARD_CONTENT_LIMIT,
                GboardPatchesFeatureAvailability.FEATURE_WEB_CLIPBOARD);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            Context ctx = host.getContext(); initializeText(ctx);
            SharedPreferences prefs = GboardClipboardSettings.preferences(ctx); GboardClipboardSettings.ensureDefaults(prefs);
            boolean canQuery = canQueryFeatureAvailability(ctx);
            boolean hasEnh = !canQuery || GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_CLIPBOARD_ENHANCEMENTS);
            boolean hasLimit = !canQuery || GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_CLIPBOARD_CONTENT_LIMIT);
            boolean hasWeb = !canQuery || webClipboardFeature.isAvailable(ctx);
            List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
            if (hasEnh) {
                boolean on = GboardClipboardSettings.readClipboardEnabled(prefs);
                List<GboardPatchesSettingsContract.Row> general = new ArrayList<>();
                general.add(new GboardPatchesSettingsContract.ToggleRow(entryTitle, entrySummary, true, on, v -> prefs.edit().putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_ENABLED, v).apply()));
                general.add(new GboardPatchesSettingsContract.ToggleRow(GboardSettingsText.get(ctx, R.string.gboard_patches_clipboard_show_sensitive_content_title),
                        GboardSettingsText.get(ctx, R.string.gboard_patches_clipboard_show_sensitive_content_summary), on, GboardClipboardSettings.readClipboardShowSensitiveContent(prefs),
                        v -> prefs.edit().putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_SHOW_SENSITIVE_CONTENT, v).apply(),
                        GboardClipboardSettingsSupport.preview(ctx, R.string.gboard_patches_clipboard_show_sensitive_content_title,
                                GboardPatchesSettingsContract.PreviewLayout.STACKED,
                                "settings-previews/clipboard/show_sensitive_content_enabled.png", R.string.gboard_patches_preview_sensitive_content_enabled_caption,
                                "settings-previews/clipboard/show_sensitive_content_disabled.png", R.string.gboard_patches_preview_sensitive_content_disabled_caption)));
                general.add(new GboardPatchesSettingsContract.ToggleRow(GboardSettingsText.get(ctx, R.string.gboard_patches_clipboard_card_preview_limit_title),
                        GboardSettingsText.get(ctx, R.string.gboard_patches_clipboard_card_preview_limit_summary), on, GboardClipboardSettings.readClipboardCardPreviewLimitEnabled(prefs),
                        v -> prefs.edit().putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_CARD_PREVIEW_LIMIT_ENABLED, v).apply()));
                appendSelectAllRows(general, host, ctx, prefs, on);
                if (GboardRamblerKeyboardPrefs.isClipboardReorderAvailable()) {
                    general.add(new GboardPatchesSettingsContract.ToggleRow(GboardSettingsText.get(ctx, R.string.gboard_patches_clipboard_drag_reorder_title),
                            GboardSettingsText.get(ctx, R.string.gboard_patches_clipboard_drag_reorder_summary), true, GboardRamblerKeyboardPrefs.readClipboardDragReorderEnabled(ctx),
                            v -> { GboardRamblerKeyboardPrefs.writeClipboardDragReorderEnabled(ctx, v); GboardPatchesSettingsContract.refresh(host); }));
                }
                if (GboardRamblerKeyboardPrefs.isHiddenFlagsAvailable()) {
                    general.add(new GboardPatchesSettingsContract.ToggleRow(GboardSettingsText.get(ctx, R.string.gboard_patches_clipboard_quick_paste_title),
                            GboardSettingsText.get(ctx, R.string.gboard_patches_clipboard_quick_paste_summary), true,
                            GboardRamblerKeyboardPrefs.readHiddenFlagOverride(ctx, GboardRamblerKeyboardPrefs.FLAG_QUICK_PASTE_DIRECT_CHIP, true),
                            v -> { GboardRamblerKeyboardPrefs.writeHiddenFlagOverride(ctx, GboardRamblerKeyboardPrefs.FLAG_QUICK_PASTE_DIRECT_CHIP, v); GboardPatchesSettingsContract.refresh(host); }));
                }
                List<GboardPatchesSettingsContract.Row> meta = new ArrayList<>(), layout = new ArrayList<>(), ret = new ArrayList<>();
                metadataSection.appendRows(meta, host, prefs, on); layoutSection.appendRows(layout, host, prefs, on); retentionSection.appendRows(ret, host, prefs, on);
                sections.add(new GboardPatchesSettingsContract.Section(sectionGeneral, general));
                sections.add(new GboardPatchesSettingsContract.Section(sectionMetadata, meta));
                sections.add(new GboardPatchesSettingsContract.Section(sectionLayout, layout));
                if (hasLimit) contentLimitSettingsRow.appendRow(ret, host);
                sections.add(new GboardPatchesSettingsContract.Section(sectionRetention, ret));
            } else if (hasLimit) {
                List<GboardPatchesSettingsContract.Row> ret = new ArrayList<>(); contentLimitSettingsRow.appendRow(ret, host);
                sections.add(new GboardPatchesSettingsContract.Section(sectionRetention, ret));
            }
            if (hasWeb) {
                sections.add(new GboardPatchesSettingsContract.Section(sectionExtensions, Collections.singletonList(
                        new GboardPatchesSettingsContract.NavigationRow(webClipboardFeature.getEntryTitle(), webClipboardFeature.getHostedEntrySummary(ctx, prefs), true,
                                () -> GboardPatchesSettingsContract.openFeature(host, webClipboardFeature)))));
            }
            return sections.isEmpty() ? buildErrorScreen() : new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, entrySummary,
                    Collections.emptyList(), sections, GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable t) { Log.w(TAG, "Failed to render clipboard settings screen", t); return buildErrorScreen(); }
    }

    private void appendSelectAllRows(List<GboardPatchesSettingsContract.Row> rows, GboardPatchesSettingsContract.FeatureHost host, Context ctx, SharedPreferences prefs, boolean cbOn) {
        String title = GboardSettingsText.get(ctx, R.string.gboard_clipboard_select_all_toggle); boolean en = GboardClipboardSettings.readSelectAll(prefs);
        rows.add(new GboardPatchesSettingsContract.ToggleRow(title, GboardSettingsText.get(ctx, R.string.gboard_clipboard_select_all_summary), cbOn, en,
                v -> { prefs.edit().putBoolean(GboardClipboardSettings.PREF_KEY_SELECT_ALL, v).apply(); GboardPatchesSettingsContract.refresh(host); },
                new GboardPatchesSettingsContract.PreviewSpec(title, "", GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        new GboardPatchesSettingsContract.PreviewImage("settings-previews/clipboard/select_all_in_edit_mode.png", ""))));
        if (en) rows.add(new GboardPatchesSettingsContract.ToggleRow(GboardSettingsText.get(ctx, R.string.gboard_clipboard_exclude_pinned), "", cbOn,
                GboardClipboardSettings.readExcludePinned(prefs), v -> prefs.edit().putBoolean(GboardClipboardSettings.PREF_KEY_EXCLUDE_PINNED, v).apply()));
    }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, entrySummary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(errorTitle, errorSummary, GboardPatchesSettingsContract.StatusTone.WARNING)), Collections.emptyList());
    }

    private void initializeText(Context c) {
        headerBadge = GboardSettingsText.get(c, R.string.gboard_patches_header_badge); entryTitle = GboardSettingsText.get(c, R.string.gboard_patches_clipboard_title);
        entrySummary = GboardSettingsText.get(c, R.string.gboard_patches_clipboard_summary); errorTitle = GboardSettingsText.get(c, R.string.gboard_patches_clipboard_error_title);
        errorSummary = GboardSettingsText.get(c, R.string.gboard_patches_clipboard_error_summary); sectionGeneral = GboardSettingsText.get(c, R.string.gboard_patches_clipboard_section_general);
        sectionMetadata = GboardSettingsText.get(c, R.string.gboard_patches_clipboard_section_metadata); sectionLayout = GboardSettingsText.get(c, R.string.gboard_patches_clipboard_section_layout);
        sectionRetention = GboardSettingsText.get(c, R.string.gboard_patches_clipboard_section_retention); sectionExtensions = GboardSettingsText.get(c, R.string.gboard_patches_clipboard_section_extensions);
    }

    private boolean canQueryFeatureAvailability(Context ctx) {
        if (ctx == null) return false;
        Context app = ctx.getApplicationContext(), lookup = app != null ? app : ctx;
        try { return lookup.getPackageManager() != null && lookup.getPackageName() != null; } catch (Throwable ignored) { return false; }
    }
}
