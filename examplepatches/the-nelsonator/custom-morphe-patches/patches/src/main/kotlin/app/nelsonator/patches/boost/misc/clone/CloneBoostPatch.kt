/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original code hard forked from:
 * https://github.com/ReVanced/revanced-patches/blob/724e6d61b2ecd868c1a9a37d465a688e83a74799/patches/src/main/kotlin/app/revanced/patches/all/misc/packagename/ChangePackageNamePatch.kt
 *
 * File-Specific License Notice (GPLv3 Section 7 Terms)
 *
 * This file is part of the Morphe project and is licensed under
 * the GNU General Public License version 3 (GPLv3), with the Additional
 * Terms under Section 7 described in the LICENSE file.
 *
 * https://www.gnu.org/licenses/gpl-3.0.html
 *
 * Section 7b: Notice Preservation
 * -------------------------------
 * This entire comment block must be preserved in all copies,
 * distributions, and derivative works of this file, in both
 * original and modified source forms.
 *
 * Portions of this software are provided "AS IS" by the Morphe software project.
 * Any express or implied warranties, including the implied warranties of
 * merchantability and fitness for a particular purpose, are disclaimed.
 *
 * Modified by the-nelsonator: adapted from Morphe's "Clone app" patch
 * (patches/all/misc/clone/CloneAppPatch.kt) to also fix the places in
 * Boost for Reddit and Patcheddit that hardcode the original package name.
 */

package app.nelsonator.patches.boost.misc.clone

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.nelsonator.patches.shared.Constants.COMPATIBILITY_BOOST
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element
import java.util.logging.Logger

private const val BOOST_PACKAGE = "com.rubenmayayo.reddit"

/**
 * Android package name rules: at least two segments separated by dots,
 * each segment starts with a letter and contains only letters, digits and underscores.
 */
private val VALID_PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private val WHITESPACE_REGEX = Regex("\\s+")
private val INVALID_PACKAGE_NAME_CHARACTER_REGEX = Regex("[^a-zA-Z0-9_]")
private const val FIXED_SEGMENT_PREFIX = "app"
private const val FIXED_PACKAGE_NAME_SUFFIX = "fixedname"

/**
 * How far past a `const-string` to look for the call that consumes it.
 */
private const val CONSUMER_SEARCH_WINDOW = 6

private val logger = Logger.getLogger("CloneBoostPatch")

private lateinit var packageNameOption: Option<String>

/**
 * Same rules as Morphe's "Clone app": whitespace becomes underscores, empty segments are dropped,
 * other invalid characters become underscores, segments not starting with a letter get a prefix,
 * and ".fixedname" is appended when any of those fixes (or a single segment) were needed.
 */
private fun fixPackageName(packageName: String): String {
    if (packageName.matches(VALID_PACKAGE_NAME_REGEX)) return packageName

    var appendSuffix = false

    val segments = packageName.split('.').mapNotNull { segment ->
        var fixedSegment = segment.trim().replace(WHITESPACE_REGEX, "_")
        if (fixedSegment.isEmpty()) return@mapNotNull null

        if (fixedSegment.contains(INVALID_PACKAGE_NAME_CHARACTER_REGEX)) {
            fixedSegment = fixedSegment.replace(INVALID_PACKAGE_NAME_CHARACTER_REGEX, "_")
            appendSuffix = true
        }

        if (!fixedSegment.first().let { it in 'a'..'z' || it in 'A'..'Z' }) {
            fixedSegment = FIXED_SEGMENT_PREFIX + fixedSegment
            appendSuffix = true
        }

        fixedSegment
    }

    if (appendSuffix || segments.size < 2) {
        return (segments + FIXED_PACKAGE_NAME_SUFFIX).joinToString(".")
    }

    return segments.joinToString(".")
}

private fun newPackageName(): String {
    val packageName = packageNameOption.value!!.trim()
    val fixed = fixPackageName(packageName)
    if (fixed != packageName) {
        logger.warning("Package name \"$packageName\" is not a valid Android package name. Using \"$fixed\" instead.")
    }
    if (fixed == BOOST_PACKAGE) {
        logger.warning("Package name is unchanged from the original, so the clone will not install alongside Boost.")
    }
    return fixed
}

/**
 * Finds the call that consumes the string constant loaded into [register] and decides whether that
 * use means "this app's package name" (which must follow the clone) rather than a resource package
 * or a preference file name (which must stay the original).
 */
private fun isPackageNameConsumer(instruction: Instruction, register: Int): Boolean {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    val invoke = instruction as? FiveRegisterInstruction ?: return false
    val parameters = reference.parameterTypes.map { it.toString() }

    return when {
        // "com.rubenmayayo.reddit".equals(context.getPackageName()), used by Patcheddit's
        // OAuthSettings.preferenceKeys() and MorpheSettingsActivity to pick Boost-specific settings.
        reference.definingClass == "Ljava/lang/String;" && reference.name == "equals" ->
            invoke.registerC == register || invoke.registerD == register

        // new ComponentName("com.rubenmayayo.reddit", ...), used by Boost's launcher icon picker.
        reference.definingClass == "Landroid/content/ComponentName;" &&
            reference.name == "<init>" &&
            parameters == listOf("Ljava/lang/String;", "Ljava/lang/String;") ->
            invoke.registerD == register

        // intent.setClassName("com.rubenmayayo.reddit", ...) / intent.setPackage("com.rubenmayayo.reddit").
        reference.definingClass == "Landroid/content/Intent;" &&
            (reference.name == "setClassName" || reference.name == "setPackage") &&
            parameters.firstOrNull() == "Ljava/lang/String;" ->
            invoke.registerD == register

        else -> false
    }
}

private fun Instruction.isOriginalPackageConstant(): Boolean =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
        ((this as ReferenceInstruction).reference as? StringReference)?.string == BOOST_PACKAGE

/**
 * @return The number of instructions changed.
 */
private fun MutableMethod.replacePackageNameConstants(newPackageName: String): Int {
    val instructionList = instructions.toList()
    var replaced = 0

    instructionList.forEachIndexed { index, instruction ->
        if (!instruction.isOriginalPackageConstant()) return@forEachIndexed

        val register = (instruction as OneRegisterInstruction).registerA
        val lastIndex = minOf(index + CONSUMER_SEARCH_WINDOW, instructionList.lastIndex)
        val consumed = (index + 1..lastIndex).any { isPackageNameConsumer(instructionList[it], register) }
        if (!consumed) return@forEachIndexed

        val opcodeName = if (instruction.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
        replaceInstruction(index, "$opcodeName v$register, \"$newPackageName\"")
        replaced++
    }

    return replaced
}

/**
 * Rewrites code that compares against or targets the hardcoded original package name.
 * Runs in finalize so the extension classes merged by Patcheddit are included.
 */
private val fixHardcodedPackageNamePatch = bytecodePatch(
    description = "Replaces hardcoded package name checks with the cloned package name."
) {
    finalize {
        val newPackageName = newPackageName()

        val classesToPatch = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            val usesPackageConstant = classDef.methods.any { method ->
                method.implementation?.instructions?.any { it.isOriginalPackageConstant() } == true
            }
            if (usesPackageConstant) classesToPatch += classDef
        }

        var replaced = 0
        classesToPatch.forEach { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.implementation != null) {
                    replaced += method.replacePackageNameConstants(newPackageName)
                }
            }
        }

        logger.info("Replaced $replaced hardcoded package name reference(s) with \"$newPackageName\".")
    }
}

@Suppress("unused")
val cloneBoostPatch = resourcePatch(
    name = "Clone Boost for Reddit",
    description = "Changes the package name so Boost can be installed alongside another copy. " +
        "Unlike the generic \"Clone app\" patch, this also fixes settings links, the launcher icon " +
        "picker, and Patcheddit's OAuth settings, which all hardcode the original package name. " +
        "Do not use together with \"Clone app\".",
    default = false
) {
    compatibleWith(COMPATIBILITY_BOOST)

    dependsOn(fixHardcodedPackageNamePatch)

    packageNameOption = stringOption(
        key = "packageName",
        default = "$BOOST_PACKAGE.morphe",
        values = mapOf("Default" to "$BOOST_PACKAGE.morphe"),
        title = "Package name",
        description = "Package name to use for the cloned app. Each cloned install must use a unique package name.",
        required = true,
    ) {
        // Invalid package names are fixed during patching. Only reject names with no usable text.
        it!!.split('.').any { segment -> segment.isNotBlank() }
    }

    // finalize runs after every patch's execute block, so Patcheddit's
    // settings entries and manifest changes are already in place.
    finalize {
        val oldPackageName = packageMetadata.packageName
        val newPackageName = newPackageName()

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            root.setAttribute("package", newPackageName)

            fun elements(tag: String): List<Element> = manifest.getElementsByTagName(tag).let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }

            val usesPermissions = elements("uses-permission")
            elements("permission").forEach { permission ->
                val oldName = permission.getAttribute("android:name")
                val newName = when {
                    oldName.isEmpty() || oldName.startsWith('.') -> return@forEach
                    oldName.startsWith("$oldPackageName.") -> oldName.replaceFirst(oldPackageName, newPackageName)
                    else -> "${newPackageName}_$oldName"
                }
                permission.setAttribute("android:name", newName)
                usesPermissions.filter { it.getAttribute("android:name") == oldName }
                    .forEach { it.setAttribute("android:name", newName) }
            }

            elements("provider").forEach { provider ->
                val authorities = provider.getAttribute("android:authorities")
                if (authorities.isEmpty()) return@forEach

                val newAuthorities = authorities.split(';').map {
                    when {
                        // ActiveAndroid registers its provider under exactly the package name and builds
                        // its content URIs from Context.getPackageName(), so it must equal the new name.
                        // The generic "Clone app" patch turns this into "<new>_<old>", which breaks it.
                        it == oldPackageName -> newPackageName
                        it.startsWith("$oldPackageName.") -> it.replaceFirst(oldPackageName, newPackageName)
                        else -> "${newPackageName}_$it"
                    }
                }
                provider.setAttribute("android:authorities", newAuthorities.joinToString(";"))
            }
        }

        // Preference screens and launcher shortcuts launch activities through
        // <intent android:targetPackage="com.rubenmayayo.reddit">. In a clone that package is either
        // missing (crash or nothing happens) or is the original Boost install. This covers Boost's own
        // Backup screen and shortcuts, and Patcheddit's Morphe settings, OAuth and image hosting entries.
        decode("res/xml/*.xml")
        val oldTarget = "android:targetPackage=\"$oldPackageName\""
        val newTarget = "android:targetPackage=\"$newPackageName\""
        var updatedFiles = 0
        get("res/xml", false).listFiles { file -> file.extension == "xml" }?.forEach { file ->
            val text = file.readText()
            if (oldTarget in text) {
                file.writeText(text.replace(oldTarget, newTarget))
                updatedFiles++
            }
        }
        logger.info("Updated intent target package in $updatedFiles resource file(s).")
    }
}
