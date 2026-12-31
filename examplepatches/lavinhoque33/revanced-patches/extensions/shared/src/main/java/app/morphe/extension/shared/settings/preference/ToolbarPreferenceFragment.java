/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Modified by lavinhoque33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavinhoque33, 2026-11-11.
 */

package app.morphe.extension.shared.settings.preference;

import static app.morphe.extension.shared.patches.PatchStatus.PatchVersion;
import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.shared.utils.Utils.isSDKAbove;
import static app.morphe.extension.shared.utils.Utils.showToastShort;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toolbar;

import androidx.annotation.Nullable;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import app.morphe.extension.shared.patches.BaseAppRefreshRatePatch;
import app.morphe.extension.shared.settings.BaseHostActivity;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.search.BaseSearchViewController;
import app.morphe.extension.shared.settings.search.SettingsSearchNavigation;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.PackageUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

@SuppressWarnings({"deprecation", "NewApi"})
public class ToolbarPreferenceFragment extends AbstractPreferenceFragment
        implements BaseSearchViewController.BasePreferenceFragment {
    protected final int READ_REQUEST_CODE = 42;
    protected final int WRITE_REQUEST_CODE = 43;
    private static final int READ_TEXT_REQUEST_CODE = 44;
    private static final int WRITE_TEXT_REQUEST_CODE = 45;
    private static final String OPEN_PAGE_KEYS = "rvx.settings.open-page-keys";
    private static final String OPEN_PAGE_POSITIONS = "rvx.settings.open-page-positions";
    private static final String OPEN_SEARCH_QUERY = "rvx.settings.open-search-query";

    private String pendingTextToExport;
    private Consumer<Boolean> pendingTextExportResult;
    private Consumer<String> pendingTextImportResult;

    private BaseSearchViewController rootSearchController;
    @Nullable
    private BaseSearchViewController activeSearchController;
    private List<PreferenceScreen> lastPagePath = List.of();

    @Nullable
    protected final BaseSearchViewController getRootSearchController() {
        return rootSearchController;
    }

    public void attachSettingsSearch(Activity activity, Toolbar toolbar) {
        rootSearchController = createSearchController(activity, toolbar, List.of(), null, null);
    }

    @Nullable
    protected BaseSearchViewController createSearchController(Activity activity, Toolbar toolbar,
                                                               List<PreferenceScreen> pagePath,
                                                               @Nullable Dialog dialog,
                                                               @Nullable BaseSearchViewController rootController) {
        return null;
    }

    @Override
    public PreferenceScreen getPreferenceScreenForSearch() {
        return getPreferenceScreen();
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        PreferenceScreen root = getPreferenceScreen();
        if (root == null) return;

        Integer targetSdk = PackageUtils.getTargetSDKVersion(getContext().getPackageName());
        boolean edgeToEdge = isSDKAbove(35) && targetSdk != null && targetSdk >= 35;
        setPreferenceGroupToolbars(root, List.of(), edgeToEdge);
        if (rootSearchController != null && savedInstanceState != null) {
            restoreOpenSettingsPage(savedInstanceState);
        }
    }

    @Override
    public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (rootSearchController == null) return;

        PreferenceScreen parent = getPreferenceScreen();
        ArrayList<String> keys = new ArrayList<>();
        ArrayList<Integer> anonymousPositions = new ArrayList<>();
        for (PreferenceScreen page : lastPagePath) {
            Dialog dialog = page.getDialog();
            if (dialog == null || !dialog.isShowing()) break;

            String key = page.getKey();
            keys.add(key);
            anonymousPositions.add(key == null
                    ? SettingsSearchNavigation.findPosition(parent.getRootAdapter(), page) : -1);
            parent = page;
        }
        state.putStringArrayList(OPEN_PAGE_KEYS, keys);
        state.putIntegerArrayList(OPEN_PAGE_POSITIONS, anonymousPositions);
        if (activeSearchController != null) {
            state.putString(OPEN_SEARCH_QUERY, activeSearchController.getQuery());
        }
    }

    private void restoreOpenSettingsPage(Bundle state) {
        ArrayList<String> keys = state.getStringArrayList(OPEN_PAGE_KEYS);
        ArrayList<Integer> positions = state.getIntegerArrayList(OPEN_PAGE_POSITIONS);
        if (keys == null || positions == null) return;

        List<PreferenceScreen> targetPath = new ArrayList<>(keys.size());
        PreferenceScreen parent = getPreferenceScreen();
        for (int index = 0; index < keys.size(); index++) {
            PreferenceScreen page = findSavedScreen(parent.getRootAdapter(), keys.get(index), positions.get(index));
            if (page == null) break;
            targetPath.add(page);
            parent = page;
        }

        // PreferenceFragment restores keyed dialogs by itself. Reopen the suffix if Android
        // skipped a keyless screen, so descendants are visible in their original stacking order.
        int restoredDepth = 0;
        for (PreferenceScreen page : targetPath) {
            Dialog dialog = page.getDialog();
            if (dialog == null || !dialog.isShowing()) break;
            restoredDepth++;
        }
        if (restoredDepth < targetPath.size()) {
            // Dialog.onDismiss clears PreferenceScreen's cached dialog asynchronously.
            // Open the new stack after any stale descendant dismissals have been delivered.
            for (int index = targetPath.size() - 1; index >= restoredDepth; index--) {
                Dialog dialog = targetPath.get(index).getDialog();
                if (dialog != null && dialog.isShowing()) dialog.dismiss();
            }
            List<PreferenceScreen> restoredPath = targetPath.subList(0, restoredDepth);
            View view = getView();
            view.post(() -> {
                if (view == getView() && openSearchResultPage(restoredPath, targetPath)) {
                    restoreSearchQuery(state, targetPath);
                }
            });
        } else if (state.containsKey(OPEN_SEARCH_QUERY)) {
            // The root index is built onStart, after Android restores the preference tree.
            View view = getView();
            view.post(() -> {
                if (view == getView()) restoreSearchQuery(state, targetPath);
            });
        }
    }

    private void restoreSearchQuery(Bundle state, List<PreferenceScreen> pagePath) {
        String query = state.getString(OPEN_SEARCH_QUERY);
        if (query == null) return;

        BaseSearchViewController controller = rootSearchController;
        if (!pagePath.isEmpty()) {
            Dialog dialog = pagePath.get(pagePath.size() - 1).getDialog();
            if (dialog == null || !dialog.isShowing()) return;
            controller = BaseSearchViewController.getDialogSearchController(dialog);
        }
        if (controller != null) controller.restoreSearch(query);
    }

    @Nullable
    private static PreferenceScreen findSavedScreen(ListAdapter adapter, @Nullable String key, int position) {
        if (key == null) {
            return position >= 0 && position < adapter.getCount()
                    && adapter.getItem(position) instanceof PreferenceScreen screen
                    && screen.getKey() == null ? screen : null;
        }

        for (int index = 0, count = adapter.getCount(); index < count; index++) {
            if (adapter.getItem(index) instanceof PreferenceScreen screen && key.equals(screen.getKey())) {
                return screen;
            }
        }
        return null;
    }

    @Override
    public void onStart() {
        super.onStart();
        onSearchPreferenceVisibilityChanged();
    }

    @Override
    public void onDestroyView() {
        if (activeSearchController != null) activeSearchController.closeSearch();
        super.onDestroyView();
    }

    public boolean handleSettingsSearchBack() {
        return activeSearchController != null && activeSearchController.handleBackPress();
    }

    public void setActiveSettingsSearch(BaseSearchViewController controller) {
        if (activeSearchController != null) activeSearchController.closeSearch();
        activeSearchController = controller;
    }

    public void clearActiveSettingsSearch(BaseSearchViewController controller) {
        if (activeSearchController == controller) activeSearchController = null;
    }

    public void refreshActiveSettingsSearch() {
        if (activeSearchController != null) activeSearchController.refreshSearchResults();
    }

    protected void onSearchPreferenceVisibilityChanged() {
        if (rootSearchController == null) return;

        rootSearchController.initializeSearchData();
        if (activeSearchController != null) activeSearchController.onSearchDataChanged();
    }

    /** Invokes an existing shortcut action through the real owner, even when its page is not displayed. */
    public boolean activateSearchShortcut(List<PreferenceScreen> currentPath, String key) {
        PreferenceScreen root = getPreferenceScreen();
        if (root == null) return false;

        Preference preference = root.findPreference(key);
        if (preference == null || !preference.isEnabled()) return false;

        if (preference instanceof PreferenceScreen screen) {
            List<PreferenceScreen> targetPath = new ArrayList<>();
            for (Preference ancestor = screen; ancestor != root; ancestor = ancestor.getParent()) {
                if (ancestor instanceof PreferenceScreen page) targetPath.add(0, page);
            }
            return openSearchResultPage(currentPath, targetPath);
        }

        PreferenceGroup parent = preference.getParent();
        while (!(parent instanceof PreferenceScreen)) parent = parent.getParent();

        return SettingsSearchNavigation.performPreferenceClick((PreferenceScreen) parent, preference);
    }

    /** Preserve the open stack through the common ancestor, then open each new level normally. */
    public boolean openSearchResultPage(List<PreferenceScreen> currentPath, List<PreferenceScreen> targetPath) {
        int sharedDepth = SettingsSearchNavigation.commonPageDepth(currentPath, targetPath);
        for (int index = currentPath.size() - 1; index >= sharedDepth; index--) {
            Dialog dialog = currentPath.get(index).getDialog();
            if (dialog != null) dialog.dismiss();
        }

        for (int index = sharedDepth; index < targetPath.size(); index++) {
            ListView listView;
            if (index == 0) {
                View fragmentView = getView();
                listView = fragmentView == null ? null : fragmentView.findViewById(android.R.id.list);
            } else {
                Dialog parentDialog = targetPath.get(index - 1).getDialog();
                listView = parentDialog == null ? null : parentDialog.findViewById(android.R.id.list);
            }

            if (!openChildScreen(listView, targetPath.get(index))) return false;
        }
        return true;
    }

    private static boolean openChildScreen(@Nullable ListView listView, PreferenceScreen childScreen) {
        if (listView == null || !childScreen.isEnabled() || !childScreen.isSelectable()) return false;

        ListAdapter adapter = listView.getAdapter();
        if (adapter == null) return false;

        int position = SettingsSearchNavigation.findPosition(adapter, childScreen);
        if (position < 0) return false;

        // The framework accepts an off-screen item here; its PreferenceScreen listener uses the adapter.
        listView.performItemClick(null, position, adapter.getItemId(position));
        Dialog dialog = childScreen.getDialog();
        return dialog != null && dialog.isShowing();
    }

    /** Opens SAF for a preference's own text export. */
    public void exportTextActivity(String fileName, String text, Consumer<Boolean> onResult) {
        pendingTextToExport = text;
        pendingTextExportResult = onResult;
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TITLE, fileName);
            startActivityForResult(intent, WRITE_TEXT_REQUEST_CODE);
        } catch (Exception ex) {
            pendingTextToExport = null;
            pendingTextExportResult = null;
            Logger.printException(() -> "exportTextActivity failure", ex);
            onResult.accept(false);
        }
    }

    /** Opens SAF for a preference's own text import. */
    public void importTextActivity(Consumer<String> onResult) {
        pendingTextImportResult = onResult;
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, READ_TEXT_REQUEST_CODE);
        } catch (Exception ex) {
            pendingTextImportResult = null;
            Logger.printException(() -> "importTextActivity failure", ex);
            onResult.accept(null);
        }
    }

    private void savePreferenceText(Uri uri) {
        String text = pendingTextToExport;
        Consumer<Boolean> onResult = pendingTextExportResult;
        pendingTextToExport = null;
        pendingTextExportResult = null;
        if (text == null || onResult == null) return;

        boolean success = false;
        try (OutputStream out = getContext().getContentResolver().openOutputStream(uri, "rwt")) {
            if (out != null) {
                try (BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(out, StandardCharsets.UTF_8))) {
                    writer.write(text);
                }
                success = true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "savePreferenceText failure", ex);
        }
        onResult.accept(success);
    }

    private void readPreferenceText(Uri uri) {
        Consumer<String> onResult = pendingTextImportResult;
        pendingTextImportResult = null;
        if (onResult == null) return;

        String text = null;
        try (InputStream in = getContext().getContentResolver().openInputStream(uri)) {
            if (in != null) {
                try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    StringBuilder builder = new StringBuilder();
                    char[] buffer = new char[4096];
                    int count;
                    while ((count = reader.read(buffer)) != -1) {
                        builder.append(buffer, 0, count);
                    }
                    text = builder.toString();
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "readPreferenceText failure", ex);
        }
        onResult.accept(text);
    }

    private void setPreferenceGroupToolbars(PreferenceGroup group, List<PreferenceScreen> parentPath,
                                            boolean edgeToEdge) {
        for (int index = 0, count = group.getPreferenceCount(); index < count; index++) {
            Preference preference = group.getPreference(index);
            if (preference instanceof PreferenceScreen screen) {
                List<PreferenceScreen> childPath = new ArrayList<>(parentPath.size() + 1);
                childPath.addAll(parentPath);
                childPath.add(screen);
                List<PreferenceScreen> pagePath = List.copyOf(childPath);
                screen.setOnPreferenceClickListener(child -> {
                    decorateSubPage(screen, pagePath, edgeToEdge);
                    return false;
                });
                // Android restores PreferenceScreen dialogs without firing the click listener.
                decorateSubPage(screen, pagePath, edgeToEdge);
                setPreferenceGroupToolbars(screen, pagePath, edgeToEdge);
            } else if (preference instanceof PreferenceGroup childGroup) {
                setPreferenceGroupToolbars(childGroup, parentPath, edgeToEdge);
            }
        }
    }

    private void decorateSubPage(PreferenceScreen screen, List<PreferenceScreen> pagePath, boolean edgeToEdge) {
        Dialog dialog = screen.getDialog();
        if (dialog == null || !dialog.isShowing()) return;

        // With history turned off, an empty search leaves the underlying preference list usable.
        if (activeSearchController != null) activeSearchController.closeSearch();

        lastPagePath = pagePath;
        attachPreferenceLongClickListener(dialog);
        ViewGroup rootView = (ViewGroup) dialog.findViewById(android.R.id.content).getParent();
        BaseThemeUtils.customizeDialogBackground(rootView);
        BaseThemeUtils.setNavigationBarColor(dialog.getWindow());
        BaseAppRefreshRatePatch.setWindowRefreshRate(screen.getContext(), dialog.getWindow());
        if (edgeToEdge) applySubPageInsets(rootView);

        Toolbar toolbar = new Toolbar(screen.getContext());
        toolbar.setTitle(NewIndicatorSpan.removeFrom(screen.getTitle()));
        toolbar.setNavigationIcon(BaseThemeUtils.getBackButtonDrawable());
        toolbar.setNavigationContentDescription(str("revanced_settings_navigate_up"));
        toolbar.setNavigationOnClickListener(view -> dialog.dismiss());

        final int margin = Utils.dipToPixels(16);
        toolbar.setTitleMargin(margin, 0, margin, 0);
        TextView toolbarTitle = Utils.getChildView(toolbar, true, TextView.class::isInstance);
        if (toolbarTitle != null) {
            toolbarTitle.setTextColor(BaseThemeUtils.getAppForegroundColor());
            toolbarTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        }

        customizeToolbar(toolbar);
        onPostToolbarSetup(toolbar, dialog);
        if (rootSearchController == null) {
            rootView.addView(toolbar, 0);
        } else {
            rootView.addView(BaseSearchViewController.wrapToolbarWithSearchBar(toolbar), 0);
            createSearchController(getActivity(), toolbar, pagePath, dialog, rootSearchController);
        }
    }

    private static void applySubPageInsets(ViewGroup rootView) {
        rootView.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets status = insets.getInsets(WindowInsets.Type.statusBars());
            Insets navigation = insets.getInsets(WindowInsets.Type.navigationBars());
            Insets cutout = insets.getInsets(WindowInsets.Type.displayCutout());
            view.setPadding(cutout.left, Math.max(status.top, cutout.top), cutout.right, navigation.bottom);
            return insets;
        });
    }

    /**
     * Allows subclasses to customize the toolbar.
     */
    protected void customizeToolbar(Toolbar toolbar) {
        BaseHostActivity.setToolbarLayoutParams(toolbar);
    }

    /**
     * Allows subclasses to perform actions after toolbar setup.
     */
    protected void onPostToolbarSetup(Toolbar toolbar, Dialog preferenceScreenDialog) {
    }

    /**
     * Invoke the SAF(Storage Access Framework) to export settings
     */
    @SuppressLint("SimpleDateFormat")
    protected void exportActivity() {
        if (!settingExportInProgress && !BaseSettings.DEBUG.get()) {
            Utils.showToastShort(str("revanced_debug_logs_disabled"));
            return;
        }

        final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        final String appName = PackageUtils.getAppLabel();
        final String versionName = PackageUtils.getAppVersionName();
        final String formatDate = dateFormat.format(new Date(System.currentTimeMillis()));
        final StringBuilder sb = new StringBuilder();
        sb.append(appName);
        sb.append("_v");
        sb.append(versionName);
        String patchVersion = PatchVersion();
        if (!"Unknown".equals(patchVersion)) {
            sb.append("_rvp_v");
            sb.append(patchVersion);
        }
        sb.append("_");
        if (settingExportInProgress) {
            sb.append("settings");
        } else {
            sb.append("log");
        }
        sb.append("_");
        sb.append(formatDate);

        final Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TITLE, sb.toString());

        try {
            startActivityForResult(intent, WRITE_REQUEST_CODE);
        } catch (RuntimeException ex) {
            showExportFailure(ex);
            settingExportInProgress = false;
        }
    }

    /**
     * Invoke the SAF(Storage Access Framework) to import settings
     */
    protected void importActivity() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(isSDKAbove(29) ? "text/plain" : "*/*");
        startActivityForResult(intent, READ_REQUEST_CODE);
    }

    @Override
    protected void initialize() {
        super.initialize();
        CustomFontFilePreference.bind(this);
    }

    /**
     * Activity should be done within the lifecycle of PreferenceFragment
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (CustomFontFilePreference.handleActivityResult(getContext(), requestCode, resultCode, data)) {
            return;
        }
        if (requestCode == WRITE_TEXT_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
                savePreferenceText(data.getData());
            } else {
                pendingTextToExport = null;
                pendingTextExportResult = null;
            }
            return;
        }
        if (requestCode == READ_TEXT_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
                readPreferenceText(data.getData());
            } else {
                pendingTextImportResult = null;
            }
            return;
        }

        if (requestCode == WRITE_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
                exportText(data.getData());
            } else {
                settingExportInProgress = false;
            }
        } else if (requestCode == READ_REQUEST_CODE && resultCode == Activity.RESULT_OK && data != null) {
            importText(data.getData());
        }
    }

    protected void exportText(Uri uri) {
        final Context context = this.getActivity();
        try {
            Collection<String> pendingLinesToExport = settingExportInProgress
                    ? List.of(Setting.exportToJson(context)) : LogBufferManager.exportToLines();
            if (pendingLinesToExport == null) return;

            // Stream the snapshot instead of allocating a joined string and its encoded bytes.
            try (OutputStream out = context.getContentResolver().openOutputStream(uri, "rwt");
                 BufferedWriter writer = out != null
                         ? new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8))
                         : null) {
                if (writer == null) {
                    throw new IOException("Could not open export destination");
                }
                boolean first = true;
                for (String line : pendingLinesToExport) {
                    if (!first) {
                        writer.newLine();
                    }
                    writer.write(line);
                    first = false;
                }
                writer.flush();
            }

            if (settingExportInProgress) {
                showToastShort(str("revanced_settings_export_success"));
            } else {
                showToastShort(str("revanced_debug_logs_export_success"));
            }
        } catch (IOException | RuntimeException ex) {
            showExportFailure(ex);
        } finally {
            settingExportInProgress = false;
        }
    }

    private void showExportFailure(Exception exception) {
        if (settingExportInProgress) {
            showToastShort(str("revanced_settings_export_failed"));
        } else {
            showToastShort(String.format(str("revanced_debug_logs_failed_to_export"), exception.getMessage()));
        }
    }

    protected void importText(Uri uri) {
        final Context context = this.getActivity();
        StringBuilder sb = new StringBuilder();
        String line;

        try {
            settingImportInProgress = true;
            FileReader fileReader =
                    new FileReader(
                            Objects.requireNonNull(context.getApplicationContext()
                                            .getContentResolver()
                                            .openFileDescriptor(uri, "r"))
                                    .getFileDescriptor()
                    );
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            while ((line = bufferedReader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            bufferedReader.close();
            fileReader.close();

            final boolean restartNeeded = Setting.importFromJSON(context, sb.toString());
            if (restartNeeded) {
                setRestartNeeded();
            }
        } catch (IOException e) {
            showToastShort(str("revanced_settings_import_failed"));
            throw new RuntimeException(e);
        } finally {
            settingImportInProgress = false;
        }
    }

    @Override
    public void onDestroy() {
        pendingTextToExport = null;
        pendingTextExportResult = null;
        pendingTextImportResult = null;
        super.onDestroy();
    }
}
