/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.capcut

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.string
import app.zaxor.patches.shared.insertSafeReturnVoidHook
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val PACKAGE_NAME = "com.lemon.lvoverseas"
private const val HOOKS = "Lapp/zaxor/extension/capcut/CreatorSettings;"
private val capCut = Compatibility(
    name = "CapCut",
    packageName = PACKAGE_NAME,
    appIconColor = 0x151515,
    targets = listOf(AppTarget(version = "20.8.0", minSdk = 26)),
)

private class Screen(owner: String, anchor: String) : Fingerprint(
    definingClass = "Lcom/vega/$owner;",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(string(anchor)),
)

private object Timeline : Fingerprint(
    definingClass = "Lcom/vega/edit/editpage/fragment/BaseEditTrackFragment;",
    parameters = listOf("Landroid/view/View;"),
    returnType = "V",
    filters = listOf(string("ivPlayHead")),
)

private class Wave(owner: String) : Fingerprint(
    definingClass = "Lcom/vega/audio/library/$owner;",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
    returnType = "V",
    filters = listOf(string("#FFFFFF")),
)

private class Progress(prefix: String) : Fingerprint(
    definingClass = "Lcom/vega/export/edit/view/${prefix}BaseOriginExportMainPanel\$progressTv\$2;",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val creatorAccessibility = patch(
    name = "CapCut Creator Accessibility",
    description = "Highlight timeline and audio playheads, emphasize export progress, warn about low storage on export screens, and keep the export screen awake. Each option starts off.",
    default = true,
) {
    compatibleWith(capCut)
    category("01 · Editing accessibility")
    extendWith("extensions/capcut.mpe")
    execute {
        val screens = listOf(
            Screen("main/MainActivity", "HomeScreenToolWidget_medium"),
            Screen("nativesettings/SettingActivity", "SettingActivity"),
            Screen("edit/editpage/activity/EditActivity", "action.template.enter.edit"),
            Screen("export/edit/view/ExportActivity", "finish_export_activity"),
            Screen("export/edit/view/ImageExportActivity", "finish_export_activity"),
        )
        for (screen in screens) {
            screen.matchAll(1..1)
            val method = screen.method
            if (method.name != "onCreate") throw PatchException("CapCut: unexpected activity entry")
            method.addInstruction(0, "invoke-static/range {p0 .. p0}, $HOOKS->install(Landroid/app/Activity;)V")
        }
        Timeline.matchAll(1..1)
        if (Timeline.method.name != "initView") throw PatchException("CapCut: unexpected track entry")
        // Queue the lookup from the original parameter, before the host reuses its registers.
        Timeline.method.addInstruction(0, "invoke-static/range {p1 .. p1}, $HOOKS->timeline(Landroid/view/View;)V")
        for (owner in listOf("MusicWavePreviewContent", "MusicLiveWavePreviewContent")) {
            val wave = Wave(owner)
            wave.matchAll(1..1)
            if (wave.method.name != "<init>") throw PatchException("CapCut: unexpected waveform entry in $owner")
            val count = insertSafeReturnVoidHook(
                wave.method, "invoke-static/range {p0 .. p0}, $HOOKS->audio(Landroid/view/View;)V", owner, 0,
            )
            if (count == 0) throw PatchException("CapCut: missing constructor exit in $owner")
        }
        for (prefix in listOf("", "Image")) {
            val progress = Progress(prefix)
            progress.matchAll(1..1)
            val method = progress.method
            if (method.name != "invoke") throw PatchException("CapCut: unexpected progress getter")
            val code = method.implementation?.instructions?.toList().orEmpty()
            val index = code.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (index < 1 || index != code.lastIndex || code[index - 1].opcode != Opcode.MOVE_RESULT_OBJECT ||
                code.count { it.opcode == Opcode.RETURN_OBJECT } != 1
            ) throw PatchException("CapCut: unexpected progress label getter")
            val reg = (code[index] as OneRegisterInstruction).registerA
            method.addInstruction(index, "invoke-static/range {v$reg .. v$reg}, $HOOKS->progress(Ljava/lang/Object;)V")
        }
    }
}

@Suppress("unused")
val isolatedWorkspace = patch(
    name = "CapCut Isolated Workspace",
    description = "Install as CapCut X0R with separate app storage beside the original CapCut installation.",
    default = false,
) {
    compatibleWith(capCut)
    category("02 · Packaging")
    execute {
        document("AndroidManifest.xml").use { isolateCapCut(it) }
        val source = "$PACKAGE_NAME.provider"
        val owners = listOf(
            "core/ext/FileProviderUtilsKt", "feedx/information/ConstantsKt", "util/MediaUtil",
            "localdraft/home/ui/HomeDraftManageMenuFragment\$onViewCreated\$2\$4",
        )
        for (owner in owners) {
            val fingerprint = object : Fingerprint(
                definingClass = "Lcom/vega/$owner;",
                filters = listOf(string(source)),
            ) {}
            val method = fingerprint.matchAll(1..1).single().method
            val instructions = method.implementation?.instructions?.toList().orEmpty()
            val hits = instructions.withIndex().filter { (_, insn) ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == source
            }
            if (hits.size != 1) throw PatchException("CapCut: expected one provider reference in $owner")
            for ((index, insn) in hits) {
                val register = (insn as OneRegisterInstruction).registerA
                method.replaceInstruction(index, "const-string/jumbo v$register, \"$PACKAGE_NAME.x0r.provider\"")
            }
        }
    }
}

internal fun isolateCapCut(doc: Document) {
    val root = doc.documentElement
    if (root.getAttribute("package") != PACKAGE_NAME) throw PatchException("CapCut: unexpected input package")
    val target = "$PACKAGE_NAME.x0r"
    val app = root.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("CapCut: application element missing")
    val nodes = root.getElementsByTagName("*")
    val declared = mutableSetOf<String>()
    for (i in 0 until nodes.length) {
        val node = nodes.item(i) as Element
        if (node.tagName in setOf("permission", "permission-group", "permission-tree")) {
            declared.add(node.getAttribute("android:name"))
        }
    }
    for (i in 0 until nodes.length) {
        val node = nodes.item(i) as Element
        if (node !== app && node.parentNode !== app && node.parentNode !== root) continue
        if (node.tagName in setOf("activity", "activity-alias", "application", "provider", "receiver", "service")) {
            for (attr in listOf("android:name", "android:targetActivity", "android:parentActivityName")) {
                val value = node.getAttribute(attr)
                if (value.startsWith('.')) node.setAttribute(attr, PACKAGE_NAME + value)
                else if (value.isNotEmpty() && '.' !in value) node.setAttribute(attr, "$PACKAGE_NAME.$value")
            }
        }
        for (attr in listOf("android:name", "android:permission", "android:readPermission", "android:writePermission", "android:permissionGroup")) {
            val value = node.getAttribute(attr)
            if (value.isNotEmpty() && value in declared) {
                val isolated = if (value.startsWith("$PACKAGE_NAME.")) target + value.removePrefix(PACKAGE_NAME) else "$value.x0r"
                node.setAttribute(attr, isolated)
            }
        }
        for (attr in listOf("android:taskAffinity", "android:process")) {
            val value = node.getAttribute(attr)
            if (value == PACKAGE_NAME || value.startsWith("$PACKAGE_NAME.")) node.setAttribute(attr, target + value.removePrefix(PACKAGE_NAME))
        }
        if (node.tagName == "provider" && node.parentNode === app) {
            val authorities = node.getAttribute("android:authorities").split(';')
            if (authorities.any { it.isBlank() || it.startsWith('@') }) throw PatchException("CapCut: unresolved provider authority")
            node.setAttribute("android:authorities", authorities.joinToString(";") {
                if (it.startsWith("$PACKAGE_NAME.")) target + it.removePrefix(PACKAGE_NAME) else "$it.x0r"
            })
        }
    }
    app.setAttribute("android:label", "CapCut X0R")
    root.setAttribute("package", target)
}
