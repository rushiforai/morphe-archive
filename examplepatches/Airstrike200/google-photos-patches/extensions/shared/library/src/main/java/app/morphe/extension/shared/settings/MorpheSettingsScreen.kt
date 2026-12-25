@file:Suppress("MagicNumber") // layout: dp and text sizes

package app.morphe.extension.shared.settings

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.CompoundButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.Toast
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.diagnostics.DiagnosticsDialog
import app.morphe.extension.shared.patches.DeviceSpoofHelper
import app.morphe.extension.shared.patches.FloatingTabBarHelper
import app.morphe.extension.shared.patches.LocalCreationDownloader
import app.morphe.extension.shared.patches.PhenotypeFlagManager
import app.morphe.extension.shared.patches.PhotosModelSeeder
import app.morphe.extension.shared.patches.PhotosOnlyBackupFilter
import app.morphe.extension.shared.patches.PhotosTimelineFilter
import app.morphe.extension.shared.patches.privacy.SharePrivacy
import app.morphe.extension.shared.patches.toolkit.NativeToolkitDialog
import app.morphe.extension.shared.patches.toolkit.NativeWidgets
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings
import app.morphe.extension.shared.patches.toolkit.dedup.DedupPage
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.ListRows

private const val GITHUB_URL = "https://github.com/Airstrike200/google-photos-patches"

/**
 * Morphe's settings: a plain list of what this build's patches offer. Opening it reads nothing but
 * a few preferences; export progress lives on the export queue page.
 */
object MorpheSettingsScreen {

    @JvmStatic
    fun show(activity: Activity?) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            return
        }
        activity.runOnUiThread {
            runCatching {
                    val theme = Theme.get(activity)
                    val dialog =
                        Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar_Fullscreen)
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
                    MorpheUiPrimitives.applyWindowChrome(dialog.window, theme)
                    dialog.setContentView(createRootView(activity, dialog::dismiss))
                    dialog.show()
                }
                .onFailure { Logger.printException({ "Could not open Morphe settings" }, it) }
        }
    }

    @JvmStatic
    fun createRootView(activity: Activity, onBack: Runnable?): View =
        SettingsPage(activity, onBack).view()
}

private class SettingsPage(private val activity: Activity, private val onBack: Runnable?) {
    private val theme = Theme.get(activity)
    private val density = activity.resources.displayMetrics.density
    private val rows = ListRows(activity, theme)
    private val refreshers = mutableListOf<() -> Unit>()

    fun view(): View {
        val root =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(theme.surface)
            }
        val topBar = rows.topBar("Morphe", null) { onBack?.run() }
        val list =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 0, 0, dip(24))
            }
        SettingsLayout.sections(features()).forEach { section ->
            list.addView(rows.header(section.title))
            section.items.forEach { list.addView(row(it)) }
        }
        root.addView(topBar)
        root.addView(
            ScrollView(activity).apply { addView(list) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f),
        )
        MorpheUiPrimitives.applyEdgeToEdgeInsets(
            root,
            topBar,
            list,
            0,
            dip(4),
            dip(24),
            MorpheUiPrimitives.resolveFallbackStatusBarHeight(activity, density),
        )
        return root
    }

    private fun features(): Set<SettingsFeature> =
        listOf(
                SettingsFeature.TOOLKIT to ToolkitBindings.isPatchIncluded(),
                SettingsFeature.BACKUP_PROFILE to DeviceSpoofHelper.isPatchIncluded(),
                SettingsFeature.PHOTOS_ONLY_BACKUP to PhotosOnlyBackupFilter.isPatchIncluded(),
                SettingsFeature.SHARE_PRIVACY to SharePrivacy.isPatchIncluded(),
                SettingsFeature.TIMELINE_FOLDERS to PhotosTimelineFilter.isPatchIncluded(),
                SettingsFeature.NAVIGATION_BAR to FloatingTabBarHelper.isPatchIncluded(),
                SettingsFeature.FLAGS to PhenotypeFlagManager.isPatchIncluded(),
                SettingsFeature.AI_MODELS to PhotosModelSeeder.isPatchIncluded(),
                SettingsFeature.CREATION_SAVING to LocalCreationDownloader.isPatchIncluded(),
            )
            .filter { it.second }
            .mapTo(HashSet()) { it.first }

    private fun row(item: SettingsItem): View {
        val setting = item.switch
        val onClick: (() -> Unit)? =
            when {
                setting != null -> null
                item == SettingsItem.VERSION -> null
                else -> {
                    { open(item) }
                }
            }
        val row = rows.row(item.title, detailOf(item), onClick)
        refreshers.add { rows.setSummary(row, detailOf(item)) }
        if (setting != null) {
            val switch = switchFor(item.title, setting)
            row.view.addView(switch)
            row.view.background = rows.themeDrawable(android.R.attr.selectableItemBackground)
            row.view.setOnClickListener { switch.toggle() }
        }
        return row.view
    }

    private fun switchFor(title: String, setting: SwitchSetting): CompoundButton {
        val switch = NativeWidgets.switch(activity, "") ?: Switch(activity)
        switch.isChecked =
            when (setting) {
                SwitchSetting.PHOTOS_ONLY_BACKUP -> PhotosOnlyBackupFilter.isEnabled()
                SwitchSetting.SHARE_PRIVACY -> SharePrivacy.isEnabled()
            }
        switch.setOnCheckedChangeListener { _, on ->
            when (setting) {
                SwitchSetting.PHOTOS_ONLY_BACKUP -> PhotosOnlyBackupFilter.setEnabled(activity, on)
                SwitchSetting.SHARE_PRIVACY -> SharePrivacy.setEnabled(activity, on)
            }
            Toast.makeText(activity, "$title: ${if (on) "on" else "off"}", Toast.LENGTH_SHORT)
                .show()
        }
        return switch
    }

    private fun detailOf(item: SettingsItem): String =
        when (val detail = item.detail) {
            is RowDetail.Fixed -> detail.text
            is RowDetail.Current -> currentValue(detail.value)
        }

    private fun currentValue(value: LiveValue): String =
        when (value) {
            LiveValue.BACKUP_PROFILE -> DeviceSpoofHelper.getProfileDisplayName()
            LiveValue.TIMELINE_FOLDERS -> PhotosTimelineFilter.getModeSummary()
            LiveValue.NAVIGATION_BAR -> FloatingTabBarHelper.getModeDisplayName(activity)
            LiveValue.VERSION -> "v${Utils.getPatchesReleaseVersion()}"
        }

    private fun open(item: SettingsItem) {
        val refreshAll = Runnable { refreshers.forEach { it() } }
        when (item) {
            SettingsItem.TOOLKIT -> NativeToolkitDialog.show(activity)
            SettingsItem.DUPLICATES -> DedupPage.show(activity)
            SettingsItem.BACKUP_PROFILE -> SettingsDialogs.backupProfile(activity, refreshAll)
            SettingsItem.TIMELINE_FOLDERS ->
                PhotosTimelineFilter.showFolderPickerDialog(activity, theme)
            SettingsItem.NAVIGATION_BAR -> SettingsDialogs.navigationBar(activity, refreshAll)
            SettingsItem.FLAG_MANAGER -> PhenotypeFlagManager.showFlagManagerDialog(activity)
            SettingsItem.FLAG_PRESETS ->
                PhenotypeFlagManager.showCuratedPresetsDialog(activity, refreshAll)
            SettingsItem.RESET_FLAGS -> SettingsDialogs.resetFlags(activity)
            SettingsItem.AI_MODELS -> PhotosModelSeeder.showModelManagerDialog(activity)
            SettingsItem.DIAGNOSTICS -> DiagnosticsDialog.show(activity)
            SettingsItem.CLEAR_CACHE -> clearCache()
            SettingsItem.RESET_SAVED_CREATIONS -> SettingsDialogs.resetSavedCreations(activity)
            SettingsItem.RESET_SAVED_STORIES -> SettingsDialogs.resetSavedStories(activity)
            SettingsItem.SOURCE_CODE -> openSource()
            SettingsItem.PHOTOS_ONLY,
            SettingsItem.SHARE_PRIVACY,
            SettingsItem.VERSION -> Unit
        }
    }

    private fun clearCache() {
        DedupPage.clearCache()
        Toast.makeText(activity, "Duplicate previews cleared", Toast.LENGTH_SHORT).show()
    }

    private fun openSource() {
        runCatching { activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL))) }
            .onFailure {
                Toast.makeText(activity, "No app can open $GITHUB_URL", Toast.LENGTH_SHORT).show()
            }
    }

    private fun dip(value: Int): Int = (value * density).toInt()
}
