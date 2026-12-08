/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.zaxor.patches.threads.coexist

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.patchLog
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.settingsPatch
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val CHANGE_APP_NAME = "Change app name"

/** The name a renamed Threads shows unless you choose another. */
internal const val DEFAULT_APP_NAME = "Threads X0R"

/** The longest name allowed: a launcher cuts a long one off under the icon anyway. */
internal const val APP_NAME_LIMIT = 30

/**
 * Whether [name] can be the app's name: some text that isn't only spaces, not too long, and not
 * starting with `@` or `?`, which the resource compiler would read as a reference to a resource.
 */
internal fun isAppName(name: String?): Boolean {
    val trimmed = name?.trim() ?: return false
    return trimmed.isNotEmpty() && trimmed.length <= APP_NAME_LIMIT && trimmed[0] != '@' && trimmed[0] != '?'
}

private const val LAUNCHER = "android.intent.category.LAUNCHER"

/**
 * Gives the app [name]: the application's label, which is what Android shows wherever the app has
 * no label of its own, and the label of every activity or alias a launcher lists, which would
 * otherwise win over it. Answers how many labels it set.
 */
internal fun Document.renameApp(name: String): Int {
    val application = elements("application").singleOrNull()
        ?: throw PatchException("$CHANGE_APP_NAME: AndroidManifest.xml doesn't have one <application>")
    application.setAttribute("android:label", name)
    var labels = 1
    for (component in elements("activity") + elements("activity-alias")) {
        val launcher = component.getElementsByTagName("category").let { categories ->
            (0 until categories.length).any { (categories.item(it) as Element).getAttribute("android:name") == LAUNCHER }
        }
        if (!launcher) continue
        component.setAttribute("android:label", name)
        labels++
    }
    return labels
}

/** The name the manifest half sets, from the option when the patch executes. */
private var appName: String = DEFAULT_APP_NAME

private const val X0R_THREADS_APP_NAME_RES = "@string/x0r_threads_app_name"

private fun escapeAndroidXmlString(raw: String): String {
    val sb = StringBuilder(raw.length + 8)
    for (i in raw.indices) {
        when (val ch = raw[i]) {
            '\\' -> sb.append("\\\\")
            '"' -> sb.append("\\\"")
            '\'' -> sb.append("\\'")
            '\n' -> sb.append("\\n")
            '\t' -> sb.append("\\t")
            '@', '?' -> {
                if (i == 0) sb.append('\\')
                sb.append(ch)
            }
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

private val changeAppNameManifestPatch = resourcePatch {
    finalize {
        val escaped = escapeAndroidXmlString(appName)
        document("res/values/strings.xml").use { strings ->
            val resources = strings.getElementsByTagName("resources").item(0) as? Element ?: return@use
            val existing = strings.getElementsByTagName("string")
            var updated = false
            for (i in 0 until existing.length) {
                val el = existing.item(i) as? Element ?: continue
                if (el.getAttribute("name") == "x0r_threads_app_name") {
                    el.setAttribute("formatted", "false")
                    el.textContent = escaped
                    updated = true
                    break
                }
            }
            if (!updated) {
                val el = strings.createElement("string")
                el.setAttribute("name", "x0r_threads_app_name")
                el.setAttribute("formatted", "false")
                el.textContent = escaped
                resources.appendChild(el)
            }
        }
        val labels = document("AndroidManifest.xml").use { it.renameApp(X0R_THREADS_APP_NAME_RES) }
        patchLog.info("$CHANGE_APP_NAME: the app is now called \"$appName\" via $X0R_THREADS_APP_NAME_RES ($labels label(s)).")
    }
}

/**
 * Changes the name Threads shows under its icon and in your recent apps. With Change package name,
 * it tells the patched copy apart from the stock Threads beside it.
 */
@Suppress("unused")
val changeAppNamePatch = bytecodePatch(
    name = "Change app name",
    description = "Changes the name under the app's icon, so a copy you install beside Threads with " +
        "Change package name is easy to tell apart. It isn't selected by default. Works as soon as you " +
        "patch it in, with no switch.",
    default = false,
) {
    category("Interface")
    dependsOn(settingsPatch, threadsExtensionPatch, changeAppNameManifestPatch)
    compatibleWith(*AppCompatibilities.threads())

    val name by stringOption(
        key = "appName",
        default = DEFAULT_APP_NAME,
        title = "App name",
        description = "The name under the app's icon, up to $APP_NAME_LIMIT characters.",
        required = true,
    ) { isAppName(it) }

    execute {
        appName = name!!.trim()
        enableStatus("changeAppName")
    }
}
