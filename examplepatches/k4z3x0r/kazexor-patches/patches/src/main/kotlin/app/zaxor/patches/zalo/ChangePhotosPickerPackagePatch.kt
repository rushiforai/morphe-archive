/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val GOOGLE_PHOTOS_PACKAGE = "com.google.android.apps.photos"
private const val GOOGLE_PHOTOS_PROVIDER = "com.google.android.apps.photos.contentprovider"
private const val DEFAULT_MORPHE_PHOTOS_PACKAGE = "app.morphe.android.apps.photos"
private const val QUICK_PICKER_VIEW = "Lcom/zing/zalo/ui/picker/QuickPickerView;"
internal const val PHOTOS_PICKER_REDIRECT = "Lapp/zaxor/extension/zalo/social/PhotosPickerRedirect;"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

@Suppress("unused")
val changePhotosPickerPackagePatch = patch(
    name = "Google Photos Picker Redirect",
    description = "Open your chosen Photos picker from Zalo. Falls back to Zalo's original picker path when unavailable.",
    default = false,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("06 · Ads, Telemetry & System")
    extendWith(ZALO_EXTENSION_FILE)

    val photosPackage by stringOption(
        key = "photosPackage",
        default = DEFAULT_MORPHE_PHOTOS_PACKAGE,
        title = "Photos package name",
        description = "Package name of the Photos app to open. URI authorities and permissions are unchanged.",
        required = true,
    ) { validPhotosPickerPackage(it) }

    execute {
        val newPackage = photosPackage?.trim().orEmpty()
        check(validPhotosPickerPackage(newPackage)) { "Enter a Photos application package name, not a URI or provider authority." }
        registerApplied(PatchId.CHANGE_PHOTOS_PICKER_PACKAGE, mapOf("photosPackage" to newPackage))
        val touchedMethods = installPhotosPickerRedirect(newPackage)
        registerHooks(PatchId.CHANGE_PHOTOS_PICKER_PACKAGE, *touchedMethods.toTypedArray())
    }
}

private fun Instruction.referenceText() = (this as? ReferenceInstruction)?.reference?.toString()
private fun Instruction.stringValue() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun installPhotosPickerRedirect(target: String): List<app.morphe.patcher.util.proxy.mutableTypes.MutableMethod> {
    require(validPhotosPickerPackage(target))
    val quickPicker = mutableClassDefBy(QUICK_PICKER_VIEW)
    val activity = "Landroid/app/Activity;"
    val stockStart = "$activity->startActivityForResult(Landroid/content/Intent;I)V"
    val packageInfo = "Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;"
    val launch = quickPicker.methods.single { method ->
        method.returnType == "V" &&
            method.parameterTypes.map(CharSequence::toString) == listOf(activity) &&
            method.implementation?.instructions?.let { code ->
                val strings = code.mapNotNull { it.stringValue() }.toSet()
                strings.containsAll(setOf(GOOGLE_PHOTOS_PACKAGE, "android.intent.action.GET_CONTENT",
                    "android.intent.category.OPENABLE", "android.intent.extra.ALLOW_MULTIPLE", "*/*")) &&
                    code.any { it.referenceText() == stockStart }
            } == true
    }
    val launchImpl = checkNotNull(launch.implementation)
    val launchCode = launchImpl.instructions.toList()
    val startIndex = launchCode.indices.single { launchCode[it].referenceText() == stockStart }
    val startCall = launchCode[startIndex] as FiveRegisterInstruction
    val codeLiteral = launchCode[startIndex - 1]
    check(startCall.registerCount == 3 && codeLiteral.opcode == Opcode.CONST_16 &&
        (codeLiteral as OneRegisterInstruction).registerA == startCall.registerE)
    val request = (codeLiteral as NarrowLiteralInstruction).narrowLiteral
    val stockEntry = launchCode.first()
    check(stockEntry.stringValue() == GOOGLE_PHOTOS_PACKAGE)
    val scratch = (stockEntry as OneRegisterInstruction).registerA
    val isStaticLaunch = AccessFlags.STATIC.isSet(launch.accessFlags)
    val activityParam = if (isStaticLaunch) "p0" else "p1"
    val paramSlotCount = if (isStaticLaunch) 1 else 2
    val activityRegister = launchImpl.registerCount - 1
    check(startCall.registerC == activityRegister && activityRegister < 16 &&
        scratch < 16 && scratch < launchImpl.registerCount - paramSlotCount && request in 0..32767)

    val menu = quickPicker.methods.single { method ->
        method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) ==
            listOf("Lcom/zing/zalo/zview/actionbar/ActionBarMenu;") &&
            method.implementation?.instructions?.let { code ->
                code.count { it.stringValue() == GOOGLE_PHOTOS_PACKAGE } == 1 &&
                    code.count { it.referenceText() == packageInfo } == 1
            } == true
    }
    val menuCode = checkNotNull(menu.implementation).instructions.toList()
    val lookup = menuCode.indices.single { menuCode[it].referenceText() == packageInfo }
    val menuPackage = menuCode.single { it.stringValue() == GOOGLE_PHOTOS_PACKAGE } as OneRegisterInstruction
    val lookupCall = menuCode[lookup] as FiveRegisterInstruction
    check(lookupCall.registerCount == 3 && lookupCall.registerD == menuPackage.registerA &&
        lookupCall.registerC != lookupCall.registerD)
    check(lookupCall.registerC < 16 && lookupCall.registerD < 16)

    bakeStringStub(PHOTOS_PICKER_REDIRECT, "configuredPackage", target)
    launch.addInstructionsWithLabels(0, """
        const/16 v$scratch, $request
        invoke-static {$activityParam, v$scratch}, $PHOTOS_PICKER_REDIRECT->tryOpen(Landroid/app/Activity;I)Z
        move-result v$scratch
        if-eqz v$scratch, :stock_picker
        return-void
    """.trimIndent(), ExternalLabel("stock_picker", stockEntry))
    menu.addInstructions(lookup, """
        invoke-static {v${lookupCall.registerC}, v${lookupCall.registerD}}, $PHOTOS_PICKER_REDIRECT->menuPackage(Landroid/content/pm/PackageManager;Ljava/lang/String;)Ljava/lang/String;
        move-result-object v${lookupCall.registerD}
    """.trimIndent())
    document("AndroidManifest.xml").use { doc -> addPhotosPickerQuery(doc.documentElement, target) }
    return listOf(launch, menu)
}

internal fun addPhotosPickerQuery(manifest: Element, target: String) {
    require(validPhotosPickerPackage(target))
    if (target == GOOGLE_PHOTOS_PACKAGE) return
    val document = manifest.ownerDocument
    val queries = (0 until manifest.childNodes.length)
        .mapNotNull { manifest.childNodes.item(it) as? Element }
        .firstOrNull { it.tagName == "queries" }
        ?: (manifest.appendChild(document.createElement("queries")) as Element)
    val found = (0 until queries.childNodes.length).any {
        val entry = queries.childNodes.item(it) as? Element
        entry?.tagName == "package" && (entry.getAttributeNS(ANDROID_NS, "name") == target ||
            entry.getAttribute("android:name") == target)
    }
    if (!found) {
        val entry = document.createElement("package")
        entry.setAttributeNS(ANDROID_NS, "android:name", target)
        queries.appendChild(entry)
    }
}

private object PhotosPickerPackageSyntax {
    val pattern = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")
}

internal fun validPhotosPickerPackage(value: String?): Boolean {
    val name = value?.trim() ?: return false
    return PhotosPickerPackageSyntax.pattern.matches(name) && name != GOOGLE_PHOTOS_PROVIDER
}
