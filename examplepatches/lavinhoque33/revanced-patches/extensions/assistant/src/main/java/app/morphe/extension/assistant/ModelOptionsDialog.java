/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.assistant;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Dialog;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.settings.search.AiSearchAvailability;
import app.morphe.extension.shared.settings.search.AiSearchType;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Utils;

/** Status and deliberate download, cancel, and storage actions for both models. */
final class ModelOptionsDialog {
    private static WeakReference<ModelOptionsDialog> open = new WeakReference<>(null);

    private final Activity activity;
    private final Dialog dialog;
    private final TextView status;
    private final Button download;
    private final Button cancel;
    private final Button delete;
    private final Button nanoStorage;

    static void show(Activity activity) {
        ModelOptionsDialog previous = open.get();
        if (previous != null) {
            if (previous.activity == activity && previous.dialog.isShowing()) {
                return;
            }
            previous.dialog.dismiss();
        }

        ModelOptionsDialog options = new ModelOptionsDialog(activity);
        open = new WeakReference<>(options);
        options.render();
        AssistantDialog.show(activity, options.dialog, options::close);
        SettingsAssistant.probeNano(activity);
    }

    static boolean isOpen() {
        ModelOptionsDialog options = open.get();
        return options != null && options.dialog.isShowing() && SettingsAssistant.canShow(options.activity);
    }

    static boolean isVisible() {
        ModelOptionsDialog options = open.get();
        if (options == null || !options.dialog.isShowing() || !SettingsAssistant.canShow(options.activity)) {
            return false;
        }
        Window window = options.dialog.getWindow();
        return window != null && window.getDecorView().getWindowVisibility() == View.VISIBLE;
    }

    static void refreshOpenDialog() {
        ModelOptionsDialog options = open.get();
        if (options != null && options.dialog.isShowing() && SettingsAssistant.canShow(options.activity)) {
            options.render();
        }
    }

    private ModelOptionsDialog(Activity activity) {
        this.activity = activity;
        var parts = CustomDialog.create(activity, str("morphe_settings_assistant_manage_model"),
                null, null, null, () -> {}, null, null, null, true);
        dialog = parts.first;

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        parts.second.addView(content, parts.second.getChildCount() - 1);

        status = new TextView(activity);
        status.setTextSize(14);
        status.setTextColor(BaseThemeUtils.getAppForegroundColor());
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        content.addView(status);

        download = addButton(content, "morphe_settings_assistant_model_download_confirm",
                () -> showDownloadConfirmation(activity, SettingsAssistant.getActiveType()));
        cancel = addButton(content, "morphe_settings_assistant_model_cancel", SettingsAssistant::cancelDownload);
        delete = addButton(content, "morphe_settings_assistant_delete_local_model", this::confirmDelete);
        nanoStorage = addButton(content, "morphe_settings_assistant_model_nano_delete", this::showNanoStorage);
        addButton(content, "morphe_settings_assistant_licenses", () -> AssistantLicenses.show(activity));
    }

    private Button addButton(LinearLayout layout, String label, Runnable action) {
        Button button = CustomDialog.createButton(activity, null, str(label), action, false, false);
        button.setSingleLine(false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = Dim.dp8;
        layout.addView(button, params);
        return button;
    }

    private void render() {
        AiSearchType type = SettingsAssistant.getActiveType();
        boolean nano = type == AiSearchType.GEMINI_NANO;
        boolean local = type == AiSearchType.GEMMA_EMBEDDINGS;
        boolean installed = AssistantLocalModel.isModelInstalled(activity);
        boolean deleting = AssistantLocalModel.isDeleting();
        boolean downloading = nano ? AssistantModel.isDownloading() : local && AssistantLocalModel.isDownloading();
        boolean canDownload = nano
                ? AiSearchAvailability.isGeminiNanoEligible() && AssistantModel.isDownloadRequired()
                : local && !AssistantLocalModel.isUnsupported() && !deleting && !installed;

        status.setText(switch (type) {
            case NONE -> str(deleting ? "morphe_settings_assistant_model_deleting"
                    : "morphe_settings_ai_search_type_entry_none");
            case GEMINI_NANO -> str("morphe_settings_ai_search_type_entry_gemini_nano") + '\n' + nanoStatus();
            case GEMMA_EMBEDDINGS -> str("morphe_settings_ai_search_type_entry_gemma_embeddings") + '\n'
                    + localStatus(installed, deleting, downloading);
        });
        setVisible(download, canDownload && !downloading);
        setVisible(cancel, nano ? AssistantModel.isDownloadRequested() : downloading);
        setVisible(delete, !deleting && !AssistantLocalModel.isDownloading()
                && (installed || AssistantLocalModel.hasModelFiles(activity)));
        setVisible(nanoStorage, nano && AiSearchAvailability.isGeminiNanoEligible());
    }

    private static String nanoStatus() {
        if (AssistantModel.isReady()) {
            return str("morphe_settings_assistant_model_ready");
        }
        String progress = SettingsAssistant.getGeminiStatus();
        if (progress != null) {
            return progress;
        }
        if (SettingsAssistant.hasNanoDownloadFailed()) {
            return str("morphe_settings_assistant_model_download_failed");
        }
        if (!AiSearchAvailability.isGeminiNanoEligible() || AssistantModel.isUnavailable()) {
            return str("morphe_settings_ai_search_gemini_nano_unavailable");
        }
        if (AssistantModel.isDownloadRequired()) {
            return str("morphe_settings_assistant_model_not_installed");
        }
        return str(AssistantModel.isDownloading() ? "morphe_settings_assistant_downloading_starting"
                : "morphe_settings_assistant_model_loading");
    }

    private static String localStatus(boolean installed, boolean deleting, boolean downloading) {
        if (deleting) {
            return str("morphe_settings_assistant_model_deleting");
        }
        if (AssistantLocalModel.isUnsupported()) {
            return str("morphe_settings_assistant_unavailable");
        }
        if (downloading) {
            return AssistantLocalModel.isDownloadVerifying() ? str("morphe_settings_assistant_model_verifying")
                    : str("morphe_settings_assistant_model_downloading",
                            Math.max(0, AssistantLocalModel.getDownloadPercent()));
        }
        if (installed) {
            if (AssistantLocalModel.isSearchFailed()) {
                return str("morphe_settings_assistant_model_failed");
            }
            int indexPercent = AssistantLocalModel.getSearchPreparePercent();
            if (indexPercent >= 0) {
                return str("morphe_settings_assistant_model_indexing", indexPercent);
            }
            if (AssistantLocalModel.isSearchPreparing()) {
                return str("morphe_settings_assistant_model_loading");
            }
            return str(AssistantLocalModel.isSearchReady() ? "morphe_settings_assistant_model_ready"
                    : "morphe_settings_assistant_model_downloaded");
        }
        String failure = SettingsAssistant.getDownloadError();
        return failure != null ? failure : str("morphe_settings_assistant_model_not_installed");
    }

    private void close() {
        if (open.get() == this) {
            open.clear();
            SettingsAssistant.releaseIdleNano();
        }
    }

    private static void setVisible(View view, boolean visible) {
        view.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    static void showDownloadConfirmation(Activity activity, AiSearchType type) {
        if (!SettingsAssistant.canShow(activity) || type == AiSearchType.NONE) {
            return;
        }
        if (!Utils.isInternetReachable()) {
            Utils.showToastShort(str("morphe_settings_assistant_model_offline"));
            return;
        }

        String message = type == AiSearchType.GEMINI_NANO
                ? str("morphe_settings_assistant_model_nano_download_message")
                : str("morphe_settings_assistant_model_download_message", downloadSize(activity));
        showDialog(activity, "morphe_settings_assistant_model_download_title", message,
                "morphe_settings_assistant_model_download_confirm",
                () -> SettingsAssistant.startConfirmedDownload(activity, type));
    }

    private void confirmDelete() {
        showDialog(activity, "morphe_settings_ai_search_delete_title",
                str("morphe_settings_ai_search_delete_message"),
                "morphe_settings_ai_search_delete_confirm", () -> SettingsAssistant.removeDownload(activity));
    }

    private void showNanoStorage() {
        showDialog(activity, "morphe_settings_assistant_model_nano_delete",
                str("morphe_settings_assistant_model_nano_managed"), null, null);
    }

    private static String downloadSize(Activity activity) {
        return AssistantLocalModel.formatSize(activity, AssistantLocalModel.getDownloadSizeBytes());
    }

    private static void showDialog(Activity activity, String title, String message,
                                   @Nullable String actionLabel, @Nullable Runnable action) {
        Dialog dialog = CustomDialog.create(activity, str(title), message, null,
                actionLabel == null ? null : str(actionLabel), action == null ? () -> {} : action,
                action == null ? null : () -> {}, null, null, true).first;
        AssistantDialog.show(activity, dialog, null);
    }
}
