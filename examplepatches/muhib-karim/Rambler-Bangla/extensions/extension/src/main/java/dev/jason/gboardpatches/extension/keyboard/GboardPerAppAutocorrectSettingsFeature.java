package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches -> Keyboard Tools: Per-App Autocorrect Disable & opt-in automation intent controls.
 *
 * <p>Allows disabling Gboard's auto-correction in chosen apps (ideal for Banglish/bilingual chats
 * and developer terminals) while keeping suggestions, swipe typing, and voice dictation active.</p>
 */
public final class GboardPerAppAutocorrectSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String[][] PRESET_APPS = {
            {"WhatsApp", "com.whatsapp"},
            {"WhatsApp Business", "com.whatsapp.w4b"},
            {"Messenger", "com.facebook.orca"},
            {"Telegram", "org.telegram.messenger"},
            {"Telegram X", "org.thunderdog.challegram"},
            {"Instagram", "com.instagram.android"},
            {"Discord", "com.discord"},
            {"Termux", "com.termux"},
            {"Slack", "com.slack"},
            {"GitHub", "com.github.android"},
            {"X (Twitter)", "com.twitter.android"},
            {"Reddit", "com.reddit.frontpage"},
            {"Signal", "org.thoughtcrime.securesms"},
            {"Snapchat", "com.snapchat.android"}
    };

    private final Context textContext;

    public GboardPerAppAutocorrectSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_per_app_autocorrect_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_per_app_autocorrect_summary);
    }

    @Override
    public String getEntryBadge(Context context) {
        if (context == null || !GboardRamblerKeyboardPrefs.readPerAppAutocorrectEnabled(context)) {
            return null;
        }
        String mode = GboardRamblerKeyboardPrefs.readPerAppAutocorrectMode(context);
        if (GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_FORCE_OFF.equals(mode)) {
            return "All OFF";
        }
        int count = GboardRamblerKeyboardPrefs.readPerAppAutocorrectPackages(context).size();
        return count > 0 ? count + " apps" : "On";
    }

    @Override
    public Boolean isEntryActive(Context context) {
        return context == null
                ? null
                : GboardRamblerKeyboardPrefs.readPerAppAutocorrectEnabled(context);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.CODE;
    }

    @Override
    public String getEntryTone() {
        return "amber";
    }

    @Override
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isPerAppAutocorrectAvailable();
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        String title = text(R.string.gboard_patches_per_app_autocorrect_title);
        String summary = text(R.string.gboard_patches_per_app_autocorrect_summary);
        String badge = text(R.string.gboard_patches_header_badge);

        boolean enabled = GboardRamblerKeyboardPrefs.readPerAppAutocorrectEnabled(ctx);
        String mode = GboardRamblerKeyboardPrefs.readPerAppAutocorrectMode(ctx);
        Set<String> selectedPackages =
                GboardRamblerKeyboardPrefs.readPerAppAutocorrectPackages(ctx);
        boolean intentsEnabled =
                GboardRamblerKeyboardPrefs.readPerAppAutocorrectIntentsEnabled(ctx);

        List<GboardPatchesSettingsContract.Row> coreRows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        coreRows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_per_app_autocorrect_enabled_title),
                text(R.string.gboard_patches_per_app_autocorrect_enabled_summary),
                true,
                enabled,
                value -> {
                    GboardRamblerKeyboardPrefs.writePerAppAutocorrectEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        coreRows.add(new GboardPatchesSettingsContract.SelectorRow(
                text(R.string.gboard_patches_per_app_autocorrect_mode_title),
                text(R.string.gboard_patches_per_app_autocorrect_mode_summary),
                modeLabel(mode),
                enabled,
                () -> showModeDialog(host, ctx, mode)));

        boolean needsAppList = enabled
                && !GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_FORCE_OFF.equals(mode);
        List<GboardPatchesSettingsContract.Row> appRows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        appRows.add(new GboardPatchesSettingsContract.SelectorRow(
                text(R.string.gboard_patches_per_app_autocorrect_apps_title),
                formatAppListSummary(selectedPackages),
                selectedPackages.isEmpty()
                        ? text(R.string.gboard_patches_per_app_autocorrect_apps_none)
                        : selectedPackages.size() + " selected",
                needsAppList,
                () -> showAppPickerDialog(host, ctx, selectedPackages)));
        appRows.add(new GboardPatchesSettingsContract.ActionRow(
                text(R.string.gboard_patches_per_app_autocorrect_add_pkg_title),
                text(R.string.gboard_patches_per_app_autocorrect_add_pkg_summary),
                needsAppList,
                () -> showAddCustomPackageDialog(host, ctx, selectedPackages)));
        appRows.add(new GboardPatchesSettingsContract.ActionRow(
                text(R.string.gboard_patches_per_app_autocorrect_clear_title),
                text(R.string.gboard_patches_per_app_autocorrect_clear_summary),
                needsAppList && !selectedPackages.isEmpty(),
                () -> {
                    GboardRamblerKeyboardPrefs.writePerAppAutocorrectPackages(
                            ctx, Collections.emptySet());
                    GboardPatchesSettingsContract.showMessage(
                            host,
                            text(R.string.gboard_patches_per_app_autocorrect_cleared_toast));
                    GboardPatchesSettingsContract.refresh(host);
                }));

        List<GboardPatchesSettingsContract.Row> automationRows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        automationRows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_per_app_autocorrect_intents_title),
                text(R.string.gboard_patches_per_app_autocorrect_intents_summary),
                true,
                intentsEnabled,
                value -> {
                    GboardRamblerKeyboardPrefs.writePerAppAutocorrectIntentsEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));

        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        text(R.string.gboard_patches_per_app_autocorrect_note_title),
                        text(R.string.gboard_patches_per_app_autocorrect_note_summary),
                        GboardPatchesSettingsContract.StatusTone.INFO)),
                Arrays.asList(
                        new GboardPatchesSettingsContract.Section(
                                text(R.string.gboard_patches_per_app_autocorrect_section_behavior),
                                coreRows),
                        new GboardPatchesSettingsContract.Section(
                                text(R.string.gboard_patches_per_app_autocorrect_section_apps),
                                appRows),
                        new GboardPatchesSettingsContract.Section(
                                text(R.string.gboard_patches_per_app_autocorrect_section_automation),
                                automationRows)));
    }

    private void showModeDialog(
            GboardPatchesSettingsContract.FeatureHost host, Context ctx, String current) {
        String[] labels = {
                text(R.string.gboard_patches_per_app_autocorrect_mode_disable_selected),
                text(R.string.gboard_patches_per_app_autocorrect_mode_allow_only),
                text(R.string.gboard_patches_per_app_autocorrect_mode_force_off)
        };
        String[] values = {
                GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_DISABLE_SELECTED,
                GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_ALLOW_ONLY,
                GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_FORCE_OFF
        };
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                text(R.string.gboard_patches_per_app_autocorrect_mode_title),
                labels,
                values,
                current,
                null,
                null,
                selected -> {
                    GboardRamblerKeyboardPrefs.writePerAppAutocorrectMode(ctx, selected);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private void showAppPickerDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Context ctx,
            Set<String> currentlySelected) {
        Map<String, String> pkgToLabel = new LinkedHashMap<String, String>();
        for (String[] preset : PRESET_APPS) {
            pkgToLabel.put(preset[1], preset[0] + " (" + preset[1] + ")");
        }
        for (String existing : currentlySelected) {
            if (!pkgToLabel.containsKey(existing)) {
                pkgToLabel.put(existing, existing);
            }
        }
        String[] labels = new String[pkgToLabel.size()];
        String[] values = new String[pkgToLabel.size()];
        boolean[] checked = new boolean[pkgToLabel.size()];
        int idx = 0;
        for (Map.Entry<String, String> entry : pkgToLabel.entrySet()) {
            values[idx] = entry.getKey();
            labels[idx] = entry.getValue();
            checked[idx] = currentlySelected.contains(entry.getKey());
            idx++;
        }
        GboardPatchesSettingsContract.showMultiChoiceDialog(
                host,
                text(R.string.gboard_patches_per_app_autocorrect_apps_title),
                labels,
                values,
                checked,
                text(R.string.gboard_patches_per_app_autocorrect_save),
                selectedList -> {
                    LinkedHashSet<String> updated = new LinkedHashSet<String>();
                    if (selectedList != null) {
                        updated.addAll(selectedList);
                    }
                    GboardRamblerKeyboardPrefs.writePerAppAutocorrectPackages(ctx, updated);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private void showAddCustomPackageDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Context ctx,
            Set<String> currentlySelected) {
        GboardPatchesSettingsContract.showTextInputDialog(
                host,
                text(R.string.gboard_patches_per_app_autocorrect_add_pkg_title),
                text(R.string.gboard_patches_per_app_autocorrect_add_pkg_hint),
                "",
                input -> {
                    Set<String> parsed = GboardRamblerKeyboardPrefs.parsePackageNames(input);
                    if (parsed.isEmpty()) {
                        GboardPatchesSettingsContract.showMessage(
                                host,
                                text(R.string.gboard_patches_per_app_autocorrect_invalid_pkg_toast));
                        return;
                    }
                    LinkedHashSet<String> merged = new LinkedHashSet<String>(currentlySelected);
                    merged.addAll(parsed);
                    GboardRamblerKeyboardPrefs.writePerAppAutocorrectPackages(ctx, merged);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private String modeLabel(String mode) {
        if (GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_ALLOW_ONLY.equals(mode)) {
            return text(R.string.gboard_patches_per_app_autocorrect_mode_allow_only);
        }
        if (GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_FORCE_OFF.equals(mode)) {
            return text(R.string.gboard_patches_per_app_autocorrect_mode_force_off);
        }
        return text(R.string.gboard_patches_per_app_autocorrect_mode_disable_selected);
    }

    private String formatAppListSummary(Set<String> packages) {
        if (packages == null || packages.isEmpty()) {
            return text(R.string.gboard_patches_per_app_autocorrect_apps_summary);
        }
        StringBuilder sb = new StringBuilder();
        int shown = 0;
        for (String pkg : packages) {
            if (shown >= 3) {
                sb.append(", +").append(packages.size() - shown).append(" more");
                break;
            }
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(pkg);
            shown++;
        }
        return sb.toString();
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
