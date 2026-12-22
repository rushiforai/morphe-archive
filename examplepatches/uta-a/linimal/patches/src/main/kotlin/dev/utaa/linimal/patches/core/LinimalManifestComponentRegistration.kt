package dev.utaa.linimal.patches.core

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node

/** AndroidManifest.xml へ Linimal の内部 Activity を安全に登録します。 */
object LinimalManifestComponentRegistration {
    private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
    private const val SETTINGS_ACTIVITY = "dev.utaa.linimal.extension.settings.LinimalSettingsActivity"
    internal const val TUTORIAL_ACTIVITY = "dev.utaa.linimal.extension.settings.LinimalTutorialActivity"
    internal const val UPDATE_ACTIVITY = "dev.utaa.linimal.extension.settings.LinimalUpdateActivity"
    internal const val RESTART_ACTIVITY = "dev.utaa.linimal.extension.settings.LinimalRestartActivity"
    /** 再起動の中継画面は、LINE のプロセスが終了しても残るよう別のプロセスと task で動かします。 */
    internal const val RESTART_PROCESS = ":linimal_restart"
    private const val RESTART_TASK_AFFINITY = "dev.utaa.linimal.restart"
    private const val RESTART_ACTIVITY_THEME = "@android:style/Theme.Translucent.NoTitleBar"

    /** ActionBar なしの公開プラットフォームテーマ。配色は Activity 側の LinimalPalette が決めます。 */
    private const val SETTINGS_ACTIVITY_THEME = "@android:style/Theme.DeviceDefault.Light.NoActionBar"

    fun register(document: Document) {
        val manifest = document.documentElement
            ?: throw ManifestComponentRegistrationException("AndroidManifestRootMissing")
        if (manifest.nodeName != "manifest") {
            throw ManifestComponentRegistrationException("AndroidManifestRootInvalid")
        }
        // Morphe の manifest document は namespace を解決しないため、prefix 付きの属性名で扱います。
        if (manifest.getAttribute("xmlns:android") != ANDROID_NAMESPACE) {
            throw ManifestComponentRegistrationException("AndroidNamespaceMissing")
        }

        val applications = directElements(manifest, "application")
        val application = when (applications.size) {
            1 -> applications.single()
            0 -> throw ManifestComponentRegistrationException("ApplicationMissing")
            else -> throw ManifestComponentRegistrationException("ApplicationMultiple")
        }

        // 中継プロセスだけで Application を分ける前提。既存の LINE コンポーネントを巻き込まないようにします。
        if (application.getAttribute("android:name") != "jp.naver.line.android.LineApplication" ||
            application.getAttribute("android:appComponentFactory") != "androidx.core.app.CoreComponentFactory"
        ) {
            throw ManifestComponentRegistrationException("RestartApplicationFactoryMismatch")
        }
        val restartNames = setOf(RESTART_PROCESS, "jp.naver.line.android$RESTART_PROCESS")
        if ((directElements(application) + application).any { it.getAttribute("android:process") in restartNames }) {
            throw ManifestComponentRegistrationException("RestartProcessAlreadyUsed")
        }

        if (hasComponentNamed(application, SETTINGS_ACTIVITY)) {
            throw ManifestComponentRegistrationException("SettingsActivityAlreadyRegistered")
        }
        if (hasComponentNamed(application, TUTORIAL_ACTIVITY)) {
            throw ManifestComponentRegistrationException("TutorialActivityAlreadyRegistered")
        }
        if (hasComponentNamed(application, UPDATE_ACTIVITY)) {
            throw ManifestComponentRegistrationException("UpdateActivityAlreadyRegistered")
        }
        if (hasComponentNamed(application, RESTART_ACTIVITY)) {
            throw ManifestComponentRegistrationException("RestartActivityAlreadyRegistered")
        }

        val activity = document.createElement("activity")
        activity.setAttribute("android:name", SETTINGS_ACTIVITY)
        activity.setAttribute("android:exported", "false")
        activity.setAttribute("android:excludeFromRecents", "true")
        activity.setAttribute("android:label", "Linimal")
        // 設定画面はヘッダーを自前で描画するため、ActionBar のないテーマで登録します。
        // ActionBar 付きのテーマでは android:label がタイトルとして重なり、ヘッダーを覆います。
        activity.setAttribute("android:theme", SETTINGS_ACTIVITY_THEME)
        application.appendChild(activity)

        val tutorial = document.createElement("activity")
        tutorial.setAttribute("android:name", TUTORIAL_ACTIVITY)
        tutorial.setAttribute("android:exported", "false")
        tutorial.setAttribute("android:excludeFromRecents", "true")
        tutorial.setAttribute("android:label", "Linimal")
        tutorial.setAttribute("android:theme", SETTINGS_ACTIVITY_THEME)
        application.appendChild(tutorial)

        // 通常のガイドと違い、起動時から背後の LINE を表示するダイアログテーマにします。
        val update = document.createElement("activity")
        update.setAttribute("android:name", UPDATE_ACTIVITY)
        update.setAttribute("android:exported", "false")
        update.setAttribute("android:excludeFromRecents", "true")
        update.setAttribute("android:label", "Linimal")
        update.setAttribute("android:theme", "@android:style/Theme.Material.Light.Dialog.NoActionBar")
        application.appendChild(update)

        val restart = document.createElement("activity")
        restart.setAttribute("android:name", RESTART_ACTIVITY)
        restart.setAttribute("android:exported", "false")
        restart.setAttribute("android:excludeFromRecents", "true")
        restart.setAttribute("android:noHistory", "true")
        restart.setAttribute("android:process", RESTART_PROCESS)
        restart.setAttribute("android:taskAffinity", RESTART_TASK_AFFINITY)
        restart.setAttribute("android:theme", RESTART_ACTIVITY_THEME)
        application.appendChild(restart)
    }

    private fun hasComponentNamed(application: Element, componentName: String): Boolean =
        directElements(application)
            .filter { it.nodeName == "activity" || it.nodeName == "activity-alias" }
            .any { it.getAttribute("android:name") == componentName }

    private fun directElements(parent: Element, name: String? = null): List<Element> = buildList {
        val children = parent.childNodes
        for (index in 0 until children.length) {
            val child = children.item(index)
            if (child.nodeType == Node.ELEMENT_NODE && (name == null || child.nodeName == name)) {
                add(child as Element)
            }
        }
    }
}

/** manifest を変更せず mandatory core failure にする安全性違反です。 */
class ManifestComponentRegistrationException(message: String) : IllegalStateException(message)
