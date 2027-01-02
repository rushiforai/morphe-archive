package app.lowmist.extension.telegramx.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.lowmist.extension.telegramx.archive.ArchiveChoicesActivity;
import app.lowmist.extension.telegramx.hiding.HiddenPeopleActivity;
import app.lowmist.extension.telegramx.hiding.HiddenWords;
import app.lowmist.extension.telegramx.names.CustomNamesActivity;
import app.lowmist.extension.telegramx.stickers.StickerAppearancePatch;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.ui.Dim;

/**
 * Lists the settings of the patches that are applied.
 */
@SuppressWarnings("deprecation") // The newer version of this class is not part of Android.
public final class LowMistSettingsFragment extends PreferenceFragment {

    private static final int REQUEST_EXPORT = 1;
    private static final int REQUEST_IMPORT = 2;

    /**
     * Category with its settings, in the order they are shown.
     */
    private static Map<String, Setting<?>[]> getCategories() {
        Map<String, Setting<?>[]> categories = new LinkedHashMap<>();
        categories.put("lowmist_category_chats", new Setting<?>[]{
                Settings.CUSTOM_NAMES,
                Settings.HIDE_PINNED_MESSAGES,
                Settings.HIDE_FOLDER_COUNTERS,
                Settings.HIDE_BIRTHDAY_SUGGESTION,
                Settings.HIDE_SIMILAR_CHATS,
                Settings.HIDE_SPONSORED_MESSAGES,
                Settings.HIDE_PROXY_SPONSOR,
                Settings.KEEP_DELETED_MESSAGES,
                Settings.REVEAL_SPOILERS,
                Settings.PLAY_ONE_VOICE_MESSAGE,
                Settings.HIDE_REACTION_EFFECTS,
                Settings.HIDE_SEND_AS,
                Settings.HIDE_CHANNEL_BUTTON,
                Settings.MESSAGE_SECONDS,
                Settings.STICKER_SIZE,
                Settings.HIDE_STICKER_TIME
        });
        categories.put("lowmist_category_archive", new Setting<?>[]{
                Settings.HIDE_ARCHIVE_ROW,
                Settings.KEEP_ARCHIVED,
                Settings.ARCHIVE_CONTACTS,
                Settings.ARCHIVE_NON_CONTACTS,
                Settings.ARCHIVE_BOTS,
                Settings.ARCHIVE_GROUPS,
                Settings.ARCHIVE_CHANNELS,
                Settings.ARCHIVE_CHOICES
        });
        categories.put("lowmist_category_hiding", new Setting<?>[]{
                Settings.HIDE_BLOCKED_PEOPLE,
                Settings.HIDDEN_PEOPLE,
                Settings.HIDDEN_WORDS
        });
        categories.put("lowmist_category_sending", new Setting<?>[]{
                Settings.CONFIRM_STICKERS,
                Settings.CONFIRM_RECORDINGS
        });
        categories.put("lowmist_category_saving", new Setting<?>[]{
                Settings.UNLOCK_RESTRICTED_CONTENT,
                Settings.RELIABLE_FILE_SAVING
        });
        categories.put("lowmist_category_privacy", new Setting<?>[]{
                Settings.HIDE_READ_RECEIPTS,
                Settings.HIDE_TYPING,
                Settings.STAY_OFFLINE,
                Settings.HIDE_SCREENSHOT_NOTICE,
                Settings.HIDE_LINK_LOOKUPS,
                Settings.REMOVE_LINK_TRACKING,
                Settings.HIDE_PHONE_NUMBER
        });
        categories.put("lowmist_category_notifications", new Setting<?>[]{
                Settings.IGNORE_MUTED_MENTIONS
        });
        categories.put("lowmist_category_appearance", new Setting<?>[]{
                Settings.MONET_THEME,
                Settings.MONET_BLACK_BACKGROUND
        });
        categories.put("lowmist_category_app", new Setting<?>[]{
                Settings.DISABLE_UPDATE_CHECKS,
                Settings.DISABLE_HAPTIC_FEEDBACK
        });
        return categories;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            Context context = getActivity();
            PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
            List<String> includedSettings = SettingsPatch.getIncludedSettings();

            for (Map.Entry<String, Setting<?>[]> entry : getCategories().entrySet()) {
                PreferenceCategory category = new PreferenceCategory(context);
                category.setTitle(ResourceUtils.getString(entry.getKey()));
                // Must be part of the screen before settings are added to it.
                screen.addPreference(category);

                for (Setting<?> setting : entry.getValue()) {
                    if (includedSettings.contains(setting.key)) {
                        category.addPreference(createPreference(context, setting));
                    }
                }

                if (category.getPreferenceCount() == 0) screen.removePreference(category);
            }

            addBackupCategory(context, screen);

            Utils.setPreferenceTitlesToMultiLine(screen);
            setPreferenceScreen(screen);
            updateAvailability();
        } catch (Exception ex) {
            Logger.printException(() -> "onCreate failure", ex);
        }
    }

    private Preference createPreference(Context context, Setting<?> setting) {
        Preference preference = setting instanceof BooleanSetting booleanSetting
                ? createSwitch(context, booleanSetting)
                : new Preference(context);
        preference.setKey(setting.key);
        // The setting saves itself.
        preference.setPersistent(false);
        preference.setTitle(ResourceUtils.getString(setting.key + "_title"));
        preference.setSummary(ResourceUtils.getString(setting.key + "_summary"));

        if (setting == Settings.CUSTOM_NAMES) {
            preference.setIntent(new Intent(context, CustomNamesActivity.class));
        } else if (setting == Settings.ARCHIVE_CHOICES) {
            preference.setIntent(new Intent(context, ArchiveChoicesActivity.class));
        } else if (setting == Settings.HIDDEN_PEOPLE) {
            preference.setIntent(new Intent(context, HiddenPeopleActivity.class));
        } else if (setting == Settings.HIDDEN_WORDS) {
            setOnClick(preference, this::showHiddenWordsDialog);
        } else if (setting == Settings.STICKER_SIZE) {
            setOnClick(preference, this::showStickerSizeDialog);
        }
        return preference;
    }

    private SwitchPreference createSwitch(Context context, BooleanSetting setting) {
        SwitchPreference preference = new SwitchPreference(context);
        preference.setChecked(setting.get());
        preference.setOnPreferenceChangeListener((changed, value) -> {
            setting.save((Boolean) value);
            updateAvailability();
            if (setting.rebootApp) showRestartDialog();
            return true;
        });
        return preference;
    }

    private static void setOnClick(Preference preference, Runnable action) {
        preference.setOnPreferenceClickListener(clicked -> {
            try {
                action.run();
            } catch (Exception ex) {
                Logger.printException(() -> "onPreferenceClick failure", ex);
            }
            return true;
        });
    }

    private void showHiddenWordsDialog() {
        EditText input = new EditText(getActivity());
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setHint(ResourceUtils.getString("lowmist_hidden_words_hint"));
        input.setMinLines(4);
        input.setMaxLines(10);
        input.setGravity(Gravity.TOP | Gravity.START);
        input.setText(Settings.HIDDEN_WORDS.get());

        FrameLayout layout = new FrameLayout(getActivity());
        layout.setPadding(Dim.dp(20), Dim.dp(8), Dim.dp(20), 0);
        layout.addView(input);

        new AlertDialog.Builder(getActivity())
                .setTitle(ResourceUtils.getString("lowmist_hidden_words_title"))
                .setMessage(ResourceUtils.getString("lowmist_hidden_words_message"))
                .setView(layout)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok,
                        (dialog, button) -> HiddenWords.set(input.getText().toString()))
                .show();
    }

    private void showStickerSizeDialog() {
        int[] sizes = StickerAppearancePatch.SIZES;
        String[] names = new String[sizes.length];
        int selected = -1;
        for (int i = 0; i < sizes.length; i++) {
            names[i] = sizes[i] + " %";
            if (sizes[i] == Settings.STICKER_SIZE.get()) selected = i;
        }

        new AlertDialog.Builder(getActivity())
                .setTitle(ResourceUtils.getString("lowmist_sticker_size_title"))
                .setSingleChoiceItems(names, selected, (dialog, index) -> {
                    dialog.dismiss();
                    if (sizes[index] == Settings.STICKER_SIZE.get()) return;
                    Settings.STICKER_SIZE.save(sizes[index]);
                    showRestartDialog();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // region Export and import

    private void addBackupCategory(Context context, PreferenceScreen screen) {
        PreferenceCategory category = new PreferenceCategory(context);
        category.setTitle(ResourceUtils.getString("lowmist_category_backup"));
        screen.addPreference(category);

        category.addPreference(createButton(context, "lowmist_export", () -> openFilePicker(
                new Intent(Intent.ACTION_CREATE_DOCUMENT)
                        .setType(SettingsFile.MIME_TYPE)
                        .putExtra(Intent.EXTRA_TITLE, SettingsFile.DEFAULT_NAME),
                REQUEST_EXPORT
        )));
        category.addPreference(createButton(context, "lowmist_import", () -> openFilePicker(
                // Not every file manager knows the type of a JSON file.
                new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*"),
                REQUEST_IMPORT
        )));
    }

    private static Preference createButton(Context context, String name, Runnable action) {
        Preference preference = new Preference(context);
        preference.setPersistent(false);
        preference.setTitle(ResourceUtils.getString(name + "_title"));
        preference.setSummary(ResourceUtils.getString(name + "_summary"));
        setOnClick(preference, action);
        return preference;
    }

    private void openFilePicker(Intent intent, int requestCode) {
        try {
            startActivityForResult(intent.addCategory(Intent.CATEGORY_OPENABLE), requestCode);
        } catch (ActivityNotFoundException ex) {
            Utils.showToastLong(ResourceUtils.getString("lowmist_no_file_picker"));
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;

        try {
            if (requestCode == REQUEST_EXPORT) {
                SettingsFile.export(getActivity(), data.getData());
                Utils.showToastLong(ResourceUtils.getString("lowmist_export_done"));
            } else if (requestCode == REQUEST_IMPORT) {
                if (SettingsFile.importFrom(getActivity(), data.getData())) {
                    showImportedDialog();
                } else {
                    Utils.showToastLong(ResourceUtils.getString("lowmist_import_wrong_file"));
                }
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "Export or import failure", ex);
            Utils.showToastLong(ResourceUtils.getString("lowmist_file_failed"));
        }
    }

    /**
     * Names and hidden people are in memory, and changing them before the restart would replace what was imported.
     */
    private void showImportedDialog() {
        new AlertDialog.Builder(getActivity())
                .setMessage(ResourceUtils.getString("lowmist_import_done"))
                .setCancelable(false)
                .setPositiveButton(
                        ResourceUtils.getString("lowmist_restart_now"),
                        (dialog, button) -> Utils.restartApp(getActivity())
                )
                .show();
    }

    // endregion

    /**
     * Disables settings that do nothing because another setting is off.
     */
    private void updateAvailability() {
        for (Setting<?>[] settings : getCategories().values()) {
            for (Setting<?> setting : settings) {
                Preference preference = findPreference(setting.key);
                if (preference != null) preference.setEnabled(setting.isAvailable());
            }
        }
    }

    private void showRestartDialog() {
        new AlertDialog.Builder(getActivity())
                .setMessage(ResourceUtils.getString("lowmist_restart_message"))
                .setNegativeButton(ResourceUtils.getString("lowmist_restart_later"), null)
                .setPositiveButton(
                        ResourceUtils.getString("lowmist_restart_now"),
                        (dialog, button) -> Utils.restartApp(getActivity())
                )
                .show();
    }
}
