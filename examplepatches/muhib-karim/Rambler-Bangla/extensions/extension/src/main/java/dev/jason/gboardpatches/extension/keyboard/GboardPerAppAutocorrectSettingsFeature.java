package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardPerAppAutocorrectSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String[][] PRESET_APPS = {
            {"WhatsApp", "com.whatsapp"}, {"WhatsApp Business", "com.whatsapp.w4b"}, {"Messenger", "com.facebook.orca"},
            {"Telegram", "org.telegram.messenger"}, {"Telegram X", "org.thunderdog.challegram"}, {"Instagram", "com.instagram.android"},
            {"Discord", "com.discord"}, {"Termux", "com.termux"}, {"Slack", "com.slack"}, {"GitHub", "com.github.android"},
            {"X (Twitter)", "com.twitter.android"}, {"Reddit", "com.reddit.frontpage"}, {"Signal", "org.thoughtcrime.securesms"}, {"Snapchat", "com.snapchat.android"}
    };
    private final Context textContext;
    public GboardPerAppAutocorrectSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_per_app_autocorrect_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_per_app_autocorrect_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.CODE; }
    @Override public String getEntryTone() { return "amber"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD; }
    @Override public boolean isAvailable(Context context) { return GboardRamblerKeyboardPrefs.isPerAppAutocorrectAvailable(); }

    @Override public String getEntryBadge(Context context) {
        if (context == null || !GboardRamblerKeyboardPrefs.readPerAppAutocorrectEnabled(context)) return null;
        if (GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_FORCE_OFF.equals(GboardRamblerKeyboardPrefs.readPerAppAutocorrectMode(context))) return "All OFF";
        int n = GboardRamblerKeyboardPrefs.readPerAppAutocorrectPackages(context).size(); return n > 0 ? n + " apps" : "On";
    }
    @Override public Boolean isEntryActive(Context c) { return c == null ? null : GboardRamblerKeyboardPrefs.readPerAppAutocorrectEnabled(c); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        boolean en = GboardRamblerKeyboardPrefs.readPerAppAutocorrectEnabled(ctx), needsApps = en && !GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_FORCE_OFF.equals(GboardRamblerKeyboardPrefs.readPerAppAutocorrectMode(ctx));
        String mode = GboardRamblerKeyboardPrefs.readPerAppAutocorrectMode(ctx);
        Set<String> selected = GboardRamblerKeyboardPrefs.readPerAppAutocorrectPackages(ctx);
        return GboardKeyboardFeatureSupport.screen(textContext, R.string.gboard_patches_per_app_autocorrect_title, R.string.gboard_patches_per_app_autocorrect_summary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(t(R.string.gboard_patches_per_app_autocorrect_note_title), t(R.string.gboard_patches_per_app_autocorrect_note_summary), GboardPatchesSettingsContract.StatusTone.INFO)),
                Arrays.asList(
                        new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_per_app_autocorrect_section_behavior), Arrays.asList(
                                GboardKeyboardFeatureSupport.toggle(textContext, host, R.string.gboard_patches_per_app_autocorrect_enabled_title, R.string.gboard_patches_per_app_autocorrect_enabled_summary, true, en, v -> GboardRamblerKeyboardPrefs.writePerAppAutocorrectEnabled(ctx, v)),
                                new GboardPatchesSettingsContract.SelectorRow(t(R.string.gboard_patches_per_app_autocorrect_mode_title), t(R.string.gboard_patches_per_app_autocorrect_mode_summary), modeLabel(mode), en, () -> showModeDialog(host, ctx, mode)))),
                        new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_per_app_autocorrect_section_apps), Arrays.asList(
                                new GboardPatchesSettingsContract.SelectorRow(t(R.string.gboard_patches_per_app_autocorrect_apps_title), formatAppListSummary(selected),
                                        selected.isEmpty() ? t(R.string.gboard_patches_per_app_autocorrect_apps_none) : selected.size() + " selected", needsApps, () -> showAppPickerDialog(host, ctx, selected)),
                                new GboardPatchesSettingsContract.ActionRow(t(R.string.gboard_patches_per_app_autocorrect_add_pkg_title), t(R.string.gboard_patches_per_app_autocorrect_add_pkg_summary), needsApps, () -> showAddCustomPackageDialog(host, ctx, selected)),
                                new GboardPatchesSettingsContract.ActionRow(t(R.string.gboard_patches_per_app_autocorrect_clear_title), t(R.string.gboard_patches_per_app_autocorrect_clear_summary), needsApps && !selected.isEmpty(), () -> {
                                    GboardRamblerKeyboardPrefs.writePerAppAutocorrectPackages(ctx, Collections.emptySet());
                                    GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_per_app_autocorrect_cleared_toast));
                                    GboardPatchesSettingsContract.refresh(host);
                                }))),
                        new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_per_app_autocorrect_section_automation), Collections.singletonList(
                                GboardKeyboardFeatureSupport.toggle(textContext, host, R.string.gboard_patches_per_app_autocorrect_intents_title, R.string.gboard_patches_per_app_autocorrect_intents_summary,
                                        true, GboardRamblerKeyboardPrefs.readPerAppAutocorrectIntentsEnabled(ctx), v -> GboardRamblerKeyboardPrefs.writePerAppAutocorrectIntentsEnabled(ctx, v))))));
    }

    private void showModeDialog(GboardPatchesSettingsContract.FeatureHost host, Context ctx, String current) {
        GboardPatchesSettingsContract.showChoiceDialog(host, t(R.string.gboard_patches_per_app_autocorrect_mode_title),
                new String[] { t(R.string.gboard_patches_per_app_autocorrect_mode_disable_selected), t(R.string.gboard_patches_per_app_autocorrect_mode_allow_only), t(R.string.gboard_patches_per_app_autocorrect_mode_force_off) },
                new String[] { GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_DISABLE_SELECTED, GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_ALLOW_ONLY, GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_FORCE_OFF },
                current, null, null, sel -> { GboardRamblerKeyboardPrefs.writePerAppAutocorrectMode(ctx, sel); GboardPatchesSettingsContract.refresh(host); });
    }

    private void showAppPickerDialog(GboardPatchesSettingsContract.FeatureHost host, Context ctx, Set<String> current) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String[] p : PRESET_APPS) map.put(p[1], p[0] + " (" + p[1] + ")");
        for (String e : current) if (!map.containsKey(e)) map.put(e, e);
        String[] labels = new String[map.size()], values = new String[map.size()]; boolean[] checked = new boolean[map.size()]; int i = 0;
        for (var e : map.entrySet()) { values[i] = e.getKey(); labels[i] = e.getValue(); checked[i] = current.contains(e.getKey()); i++; }
        GboardPatchesSettingsContract.showMultiChoiceDialog(host, t(R.string.gboard_patches_per_app_autocorrect_apps_title), labels, values, checked,
                t(R.string.gboard_patches_per_app_autocorrect_save), sel -> {
                    LinkedHashSet<String> updated = new LinkedHashSet<>(); if (sel != null) updated.addAll(sel);
                    GboardRamblerKeyboardPrefs.writePerAppAutocorrectPackages(ctx, updated); GboardPatchesSettingsContract.refresh(host);
                });
    }

    private void showAddCustomPackageDialog(GboardPatchesSettingsContract.FeatureHost host, Context ctx, Set<String> current) {
        GboardPatchesSettingsContract.showTextInputDialog(host, t(R.string.gboard_patches_per_app_autocorrect_add_pkg_title),
                t(R.string.gboard_patches_per_app_autocorrect_add_pkg_hint), "", input -> {
                    Set<String> parsed = GboardRamblerKeyboardPrefs.parsePackageNames(input);
                    if (parsed.isEmpty()) { GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_per_app_autocorrect_invalid_pkg_toast)); return; }
                    LinkedHashSet<String> merged = new LinkedHashSet<>(current); merged.addAll(parsed);
                    GboardRamblerKeyboardPrefs.writePerAppAutocorrectPackages(ctx, merged); GboardPatchesSettingsContract.refresh(host);
                });
    }

    private String modeLabel(String mode) {
        if (GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_ALLOW_ONLY.equals(mode)) return t(R.string.gboard_patches_per_app_autocorrect_mode_allow_only);
        if (GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_FORCE_OFF.equals(mode)) return t(R.string.gboard_patches_per_app_autocorrect_mode_force_off);
        return t(R.string.gboard_patches_per_app_autocorrect_mode_disable_selected);
    }

    private String formatAppListSummary(Set<String> packages) {
        if (packages == null || packages.isEmpty()) return t(R.string.gboard_patches_per_app_autocorrect_apps_summary);
        StringBuilder sb = new StringBuilder(); int shown = 0;
        for (String pkg : packages) {
            if (shown >= 3) { sb.append(", +").append(packages.size() - shown).append(" more"); break; }
            if (sb.length() > 0) sb.append(", "); sb.append(pkg); shown++;
        }
        return sb.toString();
    }

    private String t(int resId) { return GboardKeyboardFeatureSupport.t(textContext, resId); }
}
