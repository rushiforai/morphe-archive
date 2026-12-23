package app.threadripper.patches.youtube.settings

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

/**
 * Key of the "Playback" group of the official root screen (2.x), which holds the video, player,
 * gestures and captions screens. If it does not exist, the official merge adds the screen to the
 * end of the root screen instead.
 */
private const val PLAYBACK_GROUP_KEY = "morphe_settings_group_playback"

/**
 * Path of the file in which an add-on patch bundle declares its preferences for the settings patch of
 * the official Morphe Patches (`ADD_ON_PREFERENCES_FILE_PATH` of its SettingsPatch, 2.x). The official
 * finalize merges it into `res/xml/morphe_prefs.xml`, `morphe_prefs_icons.xml` and
 * `morphe_prefs_icons_bold.xml`, then deletes it.
 */
private const val ADD_ON_PREFERENCES_FILE_PATH = "morphe_addon_prefs.xml"

/**
 * Adds a "Thread Ripper" screen to the Morphe settings menu of the official Morphe Patches.
 *
 * The screen is declared in the official add-on preference file, written in execute. Every execute
 * runs before any finalize, so the official finalize finds it whatever the order of the patches. The
 * screen goes to the end of the "Playback" group of the root screen, which is not sorted. The add-on
 * file has no icons (the same nodes go into every preference file variant), so the entry has none.
 *
 * Morphe's settings screen leaves preferences without a Morphe Setting alone, and Android stores
 * their values in the same shared preferences ("morphe_prefs"), where the extension's Config reads
 * them. Without the official settings patch the file is not merged and stays in the APK as an
 * unused file outside `res/`; the debug.tr.* properties and defaults still apply.
 *
 * The texts are Traditional Chinese for the maintainer, not string resources.
 */
internal val settingsResourcePatch = patch {
    execute {
        resourceFile(ADD_ON_PREFERENCES_FILE_PATH, false).writeText(ADD_ON_PREFERENCES)
    }
}

private val ADD_ON_PREFERENCES = buildString {
    appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
    appendLine("""<morphe-add-on-preferences xmlns:android="http://schemas.android.com/apk/res/android">""")
    appendLine("""    <screen key="$PLAYBACK_GROUP_KEY">""")
    appendLine("""        <PreferenceScreen android:key="tr_settings" android:title="Thread Ripper">""")
    category("tr_preload_category", "預載緩衝") {
        switch(
            "tr_preload_enabled", true, "預載緩衝",
            "播放器會持續下載，直到緩衝達到下方的目標",
            "使用 App 原本的緩衝上限",
        )
        number(
            "tr_preload_seconds", "900", "tr_preload_enabled",
            "預載目標（影片秒數）",
            "預設 900。持續下載到緩衝這麼多秒的影片，或碰到記憶體上限為止。",
        )
        number(
            "tr_preload_mib", "250", "tr_preload_enabled",
            "預載記憶體上限（MiB）",
            "預設 250，範圍 16–300。App 共有 512 MiB 記憶體，本身會用掉 100–170 MiB。",
        )
    }
    category("tr_download_category", "多線下載") {
        switch(
            "tr_download_enabled", true, "多線下載",
            "1 MiB 以上的影片片段用多條連線同時下載",
            "每個片段由 App 用單一連線下載",
        )
        number("tr_download_threads", "8", "tr_download_enabled", "每個片段的連線數", "預設 8，範圍 1–32。")
    }
    category("tr_rebuffer_category", "卡住後恢復") {
        switch(
            "tr_rebuffer_enabled", false, "卡住後提早恢復播放",
            "緩衝到下方的量就恢復播放，但可能比較快又卡住",
            "卡住後 App 會等緩衝到 5 秒影片才恢復",
        )
        number(
            "tr_rebuffer_ms", "1600", "tr_rebuffer_enabled",
            "恢復門檻（影片毫秒數）",
            "預設 1600，也就是 App 首次開播的門檻。範圍 0–5000。",
        )
    }
    category("tr_warp_category", "Cloudflare WARP") {
        switch(
            "tr_warp_enabled", false, "用 Wi-Fi 開 YouTube 時走 WARP",
            "連 Wi-Fi 且 YouTube 在前景時，只有 YouTube 走 WARP。用行動網路或退到背景時走原本的網路。第一次會詢問 VPN 權限",
            "YouTube 一律走原本的網路",
        )
    }
    appendLine("""        </PreferenceScreen>""")
    appendLine("""    </screen>""")
    appendLine("""</morphe-add-on-preferences>""")
}

private fun StringBuilder.category(key: String, title: String, content: StringBuilder.() -> Unit) {
    appendLine("""            <PreferenceCategory android:key="$key" android:title="${title.xml()}">""")
    content()
    appendLine("""            </PreferenceCategory>""")
}

private fun StringBuilder.switch(key: String, default: Boolean, title: String, summaryOn: String, summaryOff: String) =
    appendLine(
        """                <SwitchPreference android:key="$key" android:defaultValue="$default" """ +
            """android:title="${title.xml()}" android:summaryOn="${summaryOn.xml()}" """ +
            """android:summaryOff="${summaryOff.xml()}" />""",
    )

private fun StringBuilder.number(key: String, default: String, dependency: String, title: String, summary: String) =
    appendLine(
        """                <EditTextPreference android:key="$key" android:defaultValue="$default" """ +
            """android:dependency="$dependency" android:inputType="number" """ +
            """android:title="${title.xml()}" android:summary="${summary.xml()}" />""",
    )

private fun String.xml() = replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
