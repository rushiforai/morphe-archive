package app.morphe.extension.newx.updates;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.text.format.DateUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.util.Locale;

import app.morphe.extension.crimera.settings.CustomScreenFragment;
import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.DialogView;
import app.morphe.extension.newx.settings.NewXSettingsActivity;
import app.morphe.extension.newx.ui.Theme;
import app.morphe.extension.shared.StringRef;

/**
 * In-app updater settings and download/install UI under {@code X Enhanced -> Advanced -> App updates}.
 */
@SuppressWarnings("deprecation")
public final class AppUpdatesFragment extends CustomScreenFragment implements AppUpdateManager.Listener {
    private static final String[] MORPHE_MANAGER_PACKAGES = {
            "app.morphe.manager",
            "app.morphe.android.manager",
    };

    private TextView installedVersionView;
    private TextView packageLineView;
    private TextView sourceLineView;
    private TextView lastCheckedView;

    private TextView statusHeadlineView;
    private TextView statusDetailView;
    private ProgressBar downloadProgressBar;
    private TextView changelogHeaderView;
    private TextView changelogBodyView;

    private ButtonView checkButton;
    private ButtonView installButton;
    private ButtonView cancelButton;
    private ButtonView permissionButton;
    private ButtonView browserButton;
    private ButtonView morpheButton;
    private ButtonView releaseButton;

    private SettingsUi.SwitchRow autoCheckSwitch;
    private TextView feedUrlValueView;

    private boolean launchedUnknownSourcesPrompt;
    private boolean handledPermissionPrompt;

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        Context context = requireContext();

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(SettingsUi.backgroundColor(context));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 0, 0, Theme.dpToPx(context, 32f));
        scroll.addView(content, new ViewGroup.LayoutParams(-1, -2));

        // 1. Installed build summary
        content.addView(
                Theme.sectionHeader(context, StringRef.str("piko_newx_app_updates_section_current")),
                new LinearLayout.LayoutParams(-1, -2)
        );
        LinearLayout infoBlock = paddedBlock(context);
        installedVersionView = SettingsUi.titleText(context);
        packageLineView = SettingsUi.summaryText(context);
        sourceLineView = SettingsUi.summaryText(context);
        lastCheckedView = SettingsUi.summaryText(context);
        infoBlock.addView(installedVersionView, new LinearLayout.LayoutParams(-1, -2));
        infoBlock.addView(packageLineView, topMarginParams(context, 4f));
        infoBlock.addView(sourceLineView, topMarginParams(context, 2f));
        infoBlock.addView(lastCheckedView, topMarginParams(context, 2f));
        content.addView(infoBlock, new LinearLayout.LayoutParams(-1, -2));

        content.addView(SettingsUi.divider(context));

        // 2. Status + actions + changelog
        content.addView(
                Theme.sectionHeader(context, StringRef.str("piko_newx_app_updates_section_status")),
                new LinearLayout.LayoutParams(-1, -2)
        );
        LinearLayout statusBlock = paddedBlock(context);
        statusHeadlineView = SettingsUi.titleText(context);
        statusDetailView = SettingsUi.summaryText(context);
        downloadProgressBar = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        downloadProgressBar.setMax(100);
        downloadProgressBar.setVisibility(View.GONE);

        statusBlock.addView(statusHeadlineView, new LinearLayout.LayoutParams(-1, -2));
        statusBlock.addView(statusDetailView, topMarginParams(context, 6f));
        statusBlock.addView(downloadProgressBar, topMarginParams(context, 12f));

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams actionsParams = topMarginParams(context, 14f);

        installButton = new ButtonView(
                context,
                ButtonView.ButtonStyle.FILLED,
                StringRef.str("piko_newx_app_updates_btn_install")
        );
        installButton.setOnClickListener(ignored -> {
            handledPermissionPrompt = false;
            Context ctx = getActivity();
            if (ctx != null) AppUpdateManager.getInstance().startDownloadAndInstall(ctx);
        });
        actions.addView(installButton, fullWidthButtonParams(context));

        permissionButton = new ButtonView(
                context,
                ButtonView.ButtonStyle.FILLED,
                StringRef.str("piko_newx_app_updates_btn_grant_permission")
        );
        permissionButton.setOnClickListener(ignored -> {
            AppUpdateManager.getInstance().markPendingPermissionRequest();
            openUnknownSourcesSettings();
        });
        actions.addView(permissionButton, fullWidthButtonParams(context));

        cancelButton = new ButtonView(
                context,
                ButtonView.ButtonStyle.TONAL,
                StringRef.str("piko_newx_app_updates_btn_cancel")
        );
        cancelButton.setOnClickListener(ignored -> AppUpdateManager.getInstance().cancelDownload());
        actions.addView(cancelButton, fullWidthButtonParams(context));

        checkButton = new ButtonView(
                context,
                ButtonView.ButtonStyle.TONAL,
                StringRef.str("piko_newx_app_updates_btn_check")
        );
        checkButton.setOnClickListener(ignored -> {
            Context ctx = getActivity();
            if (ctx != null) AppUpdateManager.getInstance().checkForUpdates(ctx, true);
        });
        actions.addView(checkButton, fullWidthButtonParams(context));

        browserButton = new ButtonView(
                context,
                ButtonView.ButtonStyle.TONAL,
                StringRef.str("piko_newx_app_updates_btn_download_browser")
        );
        actions.addView(browserButton, fullWidthButtonParams(context));

        morpheButton = new ButtonView(
                context,
                ButtonView.ButtonStyle.TONAL,
                StringRef.str("piko_newx_app_updates_btn_open_morphe")
        );
        actions.addView(morpheButton, fullWidthButtonParams(context));

        releaseButton = new ButtonView(
                context,
                ButtonView.ButtonStyle.TEXT,
                StringRef.str("piko_newx_app_updates_btn_view_release")
        );
        actions.addView(releaseButton, fullWidthButtonParams(context));

        statusBlock.addView(actions, actionsParams);

        changelogHeaderView = Theme.sectionHeader(
                context,
                StringRef.str("piko_newx_app_updates_changelog_header")
        );
        changelogHeaderView.setPadding(0, Theme.dpToPx(context, 16f), 0, Theme.dpToPx(context, 4f));
        changelogHeaderView.setVisibility(View.GONE);
        statusBlock.addView(changelogHeaderView, new LinearLayout.LayoutParams(-1, -2));

        changelogBodyView = SettingsUi.summaryText(context);
        changelogBodyView.setVisibility(View.GONE);
        statusBlock.addView(changelogBodyView, new LinearLayout.LayoutParams(-1, -2));

        content.addView(statusBlock, new LinearLayout.LayoutParams(-1, -2));
        content.addView(SettingsUi.divider(context));

        // 3. Preferences
        content.addView(
                Theme.sectionHeader(context, StringRef.str("piko_newx_app_updates_section_settings")),
                new LinearLayout.LayoutParams(-1, -2)
        );
        autoCheckSwitch = SettingsUi.switchRow(
                context,
                StringRef.str("piko_newx_app_updates_auto_check_title"),
                StringRef.str("piko_newx_app_updates_auto_check_summary"),
                AppUpdateConfig.isAutoCheckEnabled(context)
        );
        autoCheckSwitch.setOnCheckedChangeListener(checked -> {
            Context ctx = getActivity();
            if (ctx != null) AppUpdateConfig.setAutoCheckEnabled(ctx, checked);
        });
        content.addView(autoCheckSwitch, new LinearLayout.LayoutParams(-1, -2));

        content.addView(feedUrlRow(context), new LinearLayout.LayoutParams(-1, -2));

        return scroll;
    }

    @Override
    public void onResume() {
        super.onResume();
        Activity activity = getActivity();
        if (activity instanceof NewXSettingsActivity settingsActivity) {
            settingsActivity.setPageTitle(StringRef.str("piko_newx_app_updates_title"));
        }
        Context context = activity != null ? activity : getContext();
        if (context != null) {
            AppUpdateManager.getInstance().addListener(context, this);
            if (launchedUnknownSourcesPrompt) {
                launchedUnknownSourcesPrompt = false;
                AppUpdateManager.getInstance().resumePendingInstallIfPermitted(context);
            }
        }
        refreshFeedPreferenceRow();
    }

    @Override
    public void onPause() {
        AppUpdateManager.getInstance().removeListener(this);
        super.onPause();
    }

    @Override
    public void onUpdateStateChanged(AppUpdateManager.Snapshot snapshot) {
        Activity activity = getActivity();
        if (activity == null || !isAdded()) return;
        renderSnapshot(activity, snapshot);
    }

    private void renderSnapshot(Context context, AppUpdateManager.Snapshot snapshot) {
        String patchVer = snapshot.installedPatchVersion.isEmpty()
                ? "?"
                : "v" + snapshot.installedPatchVersion;
        String appVer = snapshot.installedAppVersion.isEmpty() ? "?" : snapshot.installedAppVersion;
        installedVersionView.setText(StringRef.str("piko_newx_app_updates_installed_version", patchVer, appVer));
        packageLineView.setText(StringRef.str("piko_newx_app_updates_package_line", snapshot.packageName));
        sourceLineView.setText(StringRef.str(snapshot.directFeedConfigured
                ? "piko_newx_app_updates_source_direct"
                : "piko_newx_app_updates_source_github"));
        String lastChecked = snapshot.lastCheckMs > 0L
                ? DateUtils.getRelativeTimeSpanString(snapshot.lastCheckMs).toString()
                : StringRef.str("piko_newx_app_updates_never_checked");
        lastCheckedView.setText(StringRef.str("piko_newx_app_updates_last_checked", lastChecked));

        UpdateManifest manifest = snapshot.manifest;
        UpdateManifest.ArtifactMatch match = snapshot.match;
        UpdateManifest.Artifact artifact = match != null ? match.artifact : null;
        UpdateManifest.MatchStatus matchStatus = match != null
                ? match.status
                : UpdateManifest.MatchStatus.NO_DIRECT_APK;

        boolean isBusy = snapshot.state == AppUpdateManager.State.CHECKING
                || snapshot.state == AppUpdateManager.State.DOWNLOADING
                || snapshot.state == AppUpdateManager.State.VERIFYING
                || snapshot.state == AppUpdateManager.State.INSTALLING;

        if (snapshot.state == AppUpdateManager.State.NEEDS_INSTALL_PERMISSION) {
            if (!handledPermissionPrompt) {
                handledPermissionPrompt = true;
                openUnknownSourcesSettings();
            }
        } else {
            handledPermissionPrompt = false;
        }

        // Headline & detail
        switch (snapshot.state) {
            case CHECKING -> {
                statusHeadlineView.setText(StringRef.str("piko_newx_app_updates_status_checking"));
                statusDetailView.setText("");
            }
            case UP_TO_DATE -> {
                String currentVer = snapshot.installedPatchVersion.isEmpty()
                        ? (manifest != null ? manifest.patchVersion : "")
                        : snapshot.installedPatchVersion;
                statusHeadlineView.setText(
                        StringRef.str("piko_newx_app_updates_status_up_to_date", currentVer)
                );
                statusDetailView.setText("");
            }
            case DOWNLOADING -> {
                int pct = snapshot.totalBytes > 0
                        ? (int) Math.min(100L, (snapshot.downloadedBytes * 100L) / snapshot.totalBytes)
                        : 0;
                statusHeadlineView.setText(StringRef.str("piko_newx_app_updates_status_downloading", pct));
                statusDetailView.setText(formatProgressSize(snapshot.downloadedBytes, snapshot.totalBytes));
            }
            case VERIFYING -> {
                statusHeadlineView.setText(StringRef.str("piko_newx_app_updates_status_verifying"));
                statusDetailView.setText("");
            }
            case INSTALLING -> {
                statusHeadlineView.setText(StringRef.str("piko_newx_app_updates_status_installing"));
                statusDetailView.setText("");
            }
            case NEEDS_INSTALL_PERMISSION -> {
                statusHeadlineView.setText(StringRef.str("piko_newx_app_updates_status_permission_needed"));
                statusDetailView.setText("");
            }
            case ERROR -> {
                statusHeadlineView.setText(StringRef.str("piko_newx_app_updates_install_failed"));
                statusDetailView.setText(snapshot.errorMessage == null ? "" : snapshot.errorMessage);
            }
            case UPDATE_AVAILABLE -> {
                String latestPatch = manifest != null ? manifest.patchVersion : "";
                if (manifest != null && !manifest.appVersion.isEmpty()) {
                    statusHeadlineView.setText(StringRef.str(
                            "piko_newx_app_updates_status_available_with_app",
                            latestPatch,
                            manifest.appVersion
                    ));
                } else {
                    statusHeadlineView.setText(StringRef.str(
                            "piko_newx_app_updates_status_available",
                            latestPatch
                    ));
                }
                statusDetailView.setText(describeAvailabilityNote(snapshot, matchStatus, artifact));
            }
            default -> {
                statusHeadlineView.setText(StringRef.str("piko_newx_app_updates_status_idle"));
                statusDetailView.setText("");
            }
        }
        statusDetailView.setVisibility(
                statusDetailView.getText().length() > 0 ? View.VISIBLE : View.GONE
        );

        // Progress bar
        if (snapshot.state == AppUpdateManager.State.DOWNLOADING
                || snapshot.state == AppUpdateManager.State.VERIFYING) {
            downloadProgressBar.setVisibility(View.VISIBLE);
            boolean indeterminate = snapshot.state == AppUpdateManager.State.VERIFYING || snapshot.totalBytes <= 0;
            downloadProgressBar.setIndeterminate(indeterminate);
            if (!indeterminate) {
                int pct = (int) Math.min(100L, (snapshot.downloadedBytes * 100L) / snapshot.totalBytes);
                downloadProgressBar.setProgress(pct);
            }
        } else {
            downloadProgressBar.setVisibility(View.GONE);
        }

        // Buttons visibility
        boolean updateReady = snapshot.state == AppUpdateManager.State.UPDATE_AVAILABLE
                || (snapshot.state == AppUpdateManager.State.ERROR && manifest != null
                && manifest.isUpdateAvailable(snapshot.installedPatchVersion, snapshot.installedAppVersion));

        boolean showInstall = updateReady
                && snapshot.canInstallPackages
                && matchStatus == UpdateManifest.MatchStatus.READY_IN_PLACE
                && artifact != null;
        installButton.setVisibility(showInstall ? View.VISIBLE : View.GONE);
        if (showInstall && artifact.sizeBytes > 0) {
            String sizeLabel = StringRef.str(
                    "piko_newx_app_updates_size_mb",
                    artifact.sizeBytes / (1024f * 1024f)
            );
            installButton.setText(
                    StringRef.str("piko_newx_app_updates_btn_install") + " (" + sizeLabel + ")"
            );
        } else {
            installButton.setText(StringRef.str("piko_newx_app_updates_btn_install"));
        }

        permissionButton.setVisibility(
                snapshot.state == AppUpdateManager.State.NEEDS_INSTALL_PERMISSION
                        ? View.VISIBLE
                        : View.GONE
        );
        cancelButton.setVisibility(
                snapshot.state == AppUpdateManager.State.DOWNLOADING ? View.VISIBLE : View.GONE
        );
        checkButton.setVisibility(
                snapshot.state == AppUpdateManager.State.DOWNLOADING ? View.GONE : View.VISIBLE
        );
        checkButton.setEnabled(!isBusy);

        boolean showBrowser = updateReady
                && matchStatus == UpdateManifest.MatchStatus.CERT_MISMATCH
                && artifact != null
                && !artifact.apkUrl.isEmpty();
        browserButton.setVisibility(showBrowser ? View.VISIBLE : View.GONE);
        if (showBrowser) {
            browserButton.setOnClickListener(ignored -> openExternalUrl(context, artifact.apkUrl));
        }

        Intent morpheIntent = findMorpheManagerLaunchIntent(context);
        boolean showMorphe = morpheIntent != null
                && (!snapshot.canInstallPackages
                || (updateReady && matchStatus != UpdateManifest.MatchStatus.READY_IN_PLACE));
        morpheButton.setVisibility(showMorphe ? View.VISIBLE : View.GONE);
        if (showMorphe) {
            morpheButton.setOnClickListener(ignored -> launchIntentSafely(context, morpheIntent));
        }

        String releaseUrl = manifest != null && !manifest.releaseUrl.isEmpty()
                ? manifest.releaseUrl
                : AppUpdateConfig.GITHUB_RELEASES_WEB_URL;
        releaseButton.setVisibility(manifest != null ? View.VISIBLE : View.GONE);
        releaseButton.setOnClickListener(ignored -> openExternalUrl(context, releaseUrl));

        // Changelog
        if (manifest != null && !manifest.changelog.isEmpty()) {
            changelogHeaderView.setVisibility(View.VISIBLE);
            changelogBodyView.setVisibility(View.VISIBLE);
            changelogBodyView.setText(manifest.changelog);
        } else {
            changelogHeaderView.setVisibility(View.GONE);
            changelogBodyView.setVisibility(View.GONE);
        }
    }

    private String describeAvailabilityNote(
            AppUpdateManager.Snapshot snapshot,
            UpdateManifest.MatchStatus matchStatus,
            @Nullable UpdateManifest.Artifact artifact
    ) {
        if (!snapshot.canInstallPackages) {
            return StringRef.str("piko_newx_app_updates_mount_note");
        }
        return switch (matchStatus) {
            case CERT_MISMATCH -> StringRef.str("piko_newx_app_updates_cert_mismatch_note");
            case VERSION_DOWNGRADE -> StringRef.str("piko_newx_app_updates_downgrade_note");
            case NO_DIRECT_APK -> StringRef.str("piko_newx_app_updates_no_direct_note");
            case READY_IN_PLACE -> artifact != null && artifact.sizeBytes > 0
                    ? StringRef.str("piko_newx_app_updates_size_mb", artifact.sizeBytes / (1024f * 1024f))
                    : "";
        };
    }

    private LinearLayout feedUrlRow(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setMinimumHeight(Theme.dpToPx(context, 56f));
        row.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = Theme.dpToPx(context, 24f);
        row.setPadding(hPad, Theme.dpToPx(context, 12f), hPad, Theme.dpToPx(context, 16f));
        SettingsUi.applyRippleBackground(row);
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(ignored -> showFeedUrlDialog());

        TextView title = SettingsUi.titleText(context);
        title.setText(StringRef.str("piko_newx_app_updates_feed_url_title"));
        feedUrlValueView = SettingsUi.summaryText(context);
        row.addView(title, new LinearLayout.LayoutParams(-1, -2));
        row.addView(feedUrlValueView, topMarginParams(context, 2f));
        return row;
    }

    private void refreshFeedPreferenceRow() {
        Context context = getActivity();
        if (context == null || feedUrlValueView == null) return;
        String custom = AppUpdateConfig.getCustomFeedUrl(context);
        if (!custom.isEmpty()) {
            feedUrlValueView.setText(custom);
            return;
        }
        String baked = AppUpdateConfig.normalizeOptionalHttpsUrl(AppUpdateConfig.getBakedFeedUrl());
        if (baked != null && !baked.isEmpty()) {
            feedUrlValueView.setText(StringRef.str("piko_newx_app_updates_feed_url_baked", baked));
        } else {
            feedUrlValueView.setText(StringRef.str("piko_newx_app_updates_feed_url_default"));
        }
    }

    private void showFeedUrlDialog() {
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        DialogView dialog = new DialogView(activity)
                .setTitle(StringRef.str("piko_newx_app_updates_feed_url_title"))
                .setSubtitle(StringRef.str("piko_newx_app_updates_feed_url_message"));

        EditText input = SettingsUi.textInput(
                activity,
                StringRef.str("piko_newx_app_updates_feed_url_hint"),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI
        );
        input.setText(AppUpdateConfig.getCustomFeedUrl(activity));
        dialog.setBodyView(input);

        ButtonView save = new ButtonView(
                activity,
                ButtonView.ButtonStyle.FILLED,
                StringRef.str("piko_newx_app_updates_save")
        );
        save.setOnClickListener(ignored -> {
            String raw = input.getText() == null ? "" : input.getText().toString();
            if (!AppUpdateConfig.setCustomFeedUrl(activity, raw)) {
                Toast.makeText(
                        activity,
                        StringRef.str("piko_newx_app_updates_feed_url_invalid"),
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            dialog.dismiss();
            refreshFeedPreferenceRow();
            AppUpdateManager.getInstance().refreshEnvironmentMetadata(activity);
            Toast.makeText(
                    activity,
                    StringRef.str("piko_newx_app_updates_feed_url_saved"),
                    Toast.LENGTH_SHORT
            ).show();
        });

        ButtonView reset = new ButtonView(
                activity,
                ButtonView.ButtonStyle.TEXT,
                StringRef.str("piko_newx_app_updates_reset")
        );
        reset.setOnClickListener(ignored -> {
            AppUpdateConfig.setCustomFeedUrl(activity, "");
            dialog.dismiss();
            refreshFeedPreferenceRow();
            AppUpdateManager.getInstance().refreshEnvironmentMetadata(activity);
            Toast.makeText(
                    activity,
                    StringRef.str("piko_newx_app_updates_feed_url_saved"),
                    Toast.LENGTH_SHORT
            ).show();
        });

        ButtonView cancel = new ButtonView(
                activity,
                ButtonView.ButtonStyle.TEXT,
                StringRef.str("piko_newx_app_updates_cancel")
        );
        cancel.setOnClickListener(ignored -> dialog.dismiss());

        dialog.addButton(cancel).addButton(reset).addButton(save).show();
    }

    private void openUnknownSourcesSettings() {
        Activity activity = getActivity();
        if (activity == null) return;
        try {
            launchedUnknownSourcesPrompt = true;
            startActivity(ApkInstallerHelper.createUnknownSourcesSettingsIntent(activity));
        } catch (Throwable ignored) {
            launchedUnknownSourcesPrompt = false;
            AppUpdateManager.getInstance().clearPendingPermissionRequest();
        }
    }

    @Nullable
    private static Intent findMorpheManagerLaunchIntent(Context context) {
        PackageManager pm = context.getPackageManager();
        for (String pkg : MORPHE_MANAGER_PACKAGES) {
            Intent launch = pm.getLaunchIntentForPackage(pkg);
            if (launch != null) return launch;
        }
        return null;
    }

    private static void openExternalUrl(Context context, String url) {
        String safe = UpdateManifest.sanitizeHttpsUrl(url);
        if (safe.isEmpty()) return;
        launchIntentSafely(context, new Intent(Intent.ACTION_VIEW, Uri.parse(safe)));
    }

    private static void launchIntentSafely(Context context, Intent intent) {
        try {
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    private Context requireContext() {
        Context context = getActivity();
        if (context == null) throw new IllegalStateException("App updates activity is missing");
        return context;
    }

    private static String formatProgressSize(long downloadedBytes, long totalBytes) {
        float downloadedMb = downloadedBytes / (1024f * 1024f);
        if (totalBytes > 0L) {
            float totalMb = totalBytes / (1024f * 1024f);
            return String.format(Locale.US, "%.1f / %.1f MB", downloadedMb, totalMb);
        }
        return String.format(Locale.US, "%.1f MB", downloadedMb);
    }

    private static LinearLayout paddedBlock(Context context) {
        LinearLayout block = new LinearLayout(context);
        block.setOrientation(LinearLayout.VERTICAL);
        int hPad = Theme.dpToPx(context, 24f);
        block.setPadding(hPad, Theme.dpToPx(context, 8f), hPad, Theme.dpToPx(context, 16f));
        return block;
    }

    private static LinearLayout.LayoutParams topMarginParams(Context context, float topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = Theme.dpToPx(context, topDp);
        return params;
    }

    private static LinearLayout.LayoutParams fullWidthButtonParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = Theme.dpToPx(context, 8f);
        return params;
    }
}
