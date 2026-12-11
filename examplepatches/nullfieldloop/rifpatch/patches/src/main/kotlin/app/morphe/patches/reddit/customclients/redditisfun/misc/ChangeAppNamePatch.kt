/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE and NOTICE).
 */

package app.morphe.patches.reddit.customclients.redditisfun.misc

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableEncodedValue.Companion.toMutable
import app.morphe.patches.reddit.customclients.AppCompatibility
import app.morphe.patches.reddit.customclients.ExtensionPatches
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import org.w3c.dom.Element

private const val RENAME_HELPER = "Lapp/morphe/extension/redditisfun/PackageRenameHelper;"

@Suppress("unused")
val changeAppNamePatch = patch(
    name = "Change app name",
    description = "Changes the app name and optionally the package name for side-by-side installation.",
    default = false,
) {
    compatibleWith(*AppCompatibility.RedditIsFun)
    dependsOn(ExtensionPatches.RIF)

    val appNameOption = stringOption(
        key = "app-name",
        default = "RIF Patched",
        values = mapOf(
            "RIF Patched" to "RIF Patched",
            "Keep original (rif is fun)" to "rif is fun",
        ),
        title = "App name",
        description = "Choose 'RIF Patched', keep the original 'rif is fun', or enter a custom name.",
        required = true,
    )

    val packageNameOption = stringOption(
        key = "package-name",
        default = "com.andrewshu.android.reddit.patched",
        values = mapOf(
            "Side-by-side (com.andrewshu.android.reddit.patched)" to "com.andrewshu.android.reddit.patched",
            "Keep original (update in place)" to "",
        ),
        title = "Package name",
        description = "Set a custom package name to install side-by-side, or leave empty to update the existing app in place.",
        required = false,
    )

    execute {
        val customName = appNameOption.value?.trim().orEmpty()
        if (customName.isEmpty()) {
            throw PatchException("App name option cannot be blank.")
        }

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application> element.")
            application.setAttribute("android:label", customName)
        }

        document("res/values/strings.xml").use { strings ->
            val nodes = strings.getElementsByTagName("string")
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as? Element ?: continue
                if (element.getAttribute("name") == "app_name") {
                    element.textContent = customName
                    break
                }
            }
        }
    }

    // Run package rename in finalize so all other patches still see the original package name during execute.
    finalize {
        val targetPackage = packageNameOption.value?.trim().orEmpty()
        if (targetPackage.isEmpty()) return@finalize
        if (!targetPackage.matches(Regex("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+"))) {
            throw PatchException("Invalid Android package name: $targetPackage")
        }

        val rewrittenStrings = linkedMapOf<String, String>()
        var originalPackage = ""

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            originalPackage = root.getAttribute("package")
            if (originalPackage.isBlank() || originalPackage == targetPackage) return@finalize

            root.setAttribute("package", targetPackage)
            val oldPrefix = "$originalPackage."
            val newPrefix = "$targetPackage."

            fun rewriteAttr(el: Element, attr: String) {
                val value = el.getAttribute(attr)
                if (value.startsWith(oldPrefix)) {
                    val updated = newPrefix + value.removePrefix(oldPrefix)
                    el.setAttribute(attr, updated)
                    rewrittenStrings[value] = updated
                    rewrittenStrings["content://$value"] = "content://$updated"
                }
            }

            for (tag in listOf("provider", "permission", "uses-permission")) {
                val nodes = manifest.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    if (tag == "provider") {
                        rewriteAttr(el, "android:authorities")
                        rewriteAttr(el, "android:permission")
                        rewriteAttr(el, "android:readPermission")
                        rewriteAttr(el, "android:writePermission")
                    } else {
                        rewriteAttr(el, "android:name")
                    }
                }
            }
        }

        if (originalPackage.isBlank() || originalPackage == targetPackage || rewrittenStrings.isEmpty()) {
            return@finalize
        }

        // Update any <intent android:targetPackage="..."> entries in root_preferences.xml (e.g., MorpheSettingsActivity).
        document("res/xml/root_preferences.xml").use { prefs ->
            val intents = prefs.getElementsByTagName("intent")
            for (i in 0 until intents.length) {
                val el = intents.item(i) as? Element ?: continue
                if (el.getAttribute("android:targetPackage") == originalPackage) {
                    el.setAttribute("android:targetPackage", targetPackage)
                }
            }
        }

        val oldContentPrefix = "content://$originalPackage."
        val newContentPrefix = "content://$targetPackage."
        fun rewriteString(str: String): String? =
            rewrittenStrings[str]
                ?: when {
                    str == originalPackage -> targetPackage
                    str.startsWith(oldContentPrefix) -> newContentPrefix + str.removePrefix(oldContentPrefix)
                    else -> null
                }

        // Configure PackageRenameHelper constants for runtime URI/authority rewriting.
        val helperClass = mutableClassDefBy(RENAME_HELPER)
        helperClass.staticFields.first { it.name == "ORIGINAL_PACKAGE" }.initialValue =
            ImmutableStringEncodedValue(originalPackage).toMutable()
        helperClass.staticFields.first { it.name == "TARGET_PACKAGE" }.initialValue =
            ImmutableStringEncodedValue(targetPackage).toMutable()

        val parseUriHook = ImmutableMethodReference(
            RENAME_HELPER, "parseUri", listOf("Ljava/lang/String;"), "Landroid/net/Uri;",
        )
        val authorityHook = ImmutableMethodReference(
            RENAME_HELPER, "authority",
            listOf("Landroid/net/Uri\$Builder;", "Ljava/lang/String;"), "Landroid/net/Uri\$Builder;",
        )
        val addUriHook = ImmutableMethodReference(
            RENAME_HELPER, "addURI",
            listOf("Landroid/content/UriMatcher;", "Ljava/lang/String;", "Ljava/lang/String;", "I"), "V",
        )

        val classes = buildList { classDefForEach(::add) }
        for (classDef in classes) {
            if (classDef.type.startsWith("Lapp/morphe/")) continue
            var mutableClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass? = null

            // Rewrite static final String field initializers (e.g., BuildConfig.APPLICATION_ID, provider AUTHORITY constants).
            for (field in classDef.staticFields) {
                val initial = (field.initialValue as? StringEncodedValue)?.value ?: continue
                val replacement = rewriteString(initial) ?: continue
                val mc = mutableClass ?: mutableClassDefBy(classDef.type).also { mutableClass = it }
                val mf = mc.staticFields.first { it.name == field.name && it.type == field.type }
                mf.initialValue = ImmutableStringEncodedValue(replacement).toMutable()
            }

            // Rewrite const-string instructions and redirect Uri.parse / Uri.Builder.authority calls.
            for (method in classDef.methods) {
                val instructions = method.implementation?.instructions ?: continue
                val stringMatches = mutableListOf<Pair<Int, Pair<Int, String>>>()
                val invokeMatches = mutableListOf<Pair<Int, com.android.tools.smali.dexlib2.builder.BuilderInstruction>>()
                instructions.forEachIndexed { index, instruction ->
                    when (instruction.opcode) {
                        Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                            val str = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                                ?: return@forEachIndexed
                            val replacement = rewriteString(str) ?: return@forEachIndexed
                            val reg = (instruction as OneRegisterInstruction).registerA
                            stringMatches += index to (reg to replacement)
                        }
                        Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE,
                        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> {
                            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                                ?: return@forEachIndexed
                            val targetRef = when {
                                ref.definingClass == "Landroid/net/Uri;" && ref.name == "parse" &&
                                    ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") -> parseUriHook
                                ref.definingClass == "Landroid/net/Uri\$Builder;" && ref.name == "authority" &&
                                    ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") -> authorityHook
                                ref.definingClass == "Landroid/content/UriMatcher;" && ref.name == "addURI" &&
                                    ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;", "I") -> addUriHook
                                else -> null
                            } ?: return@forEachIndexed
                            val replacement = when (instruction) {
                                is Instruction35c -> BuilderInstruction35c(
                                    Opcode.INVOKE_STATIC, instruction.registerCount,
                                    instruction.registerC, instruction.registerD, instruction.registerE,
                                    instruction.registerF, instruction.registerG, targetRef,
                                )
                                is Instruction3rc -> BuilderInstruction3rc(
                                    Opcode.INVOKE_STATIC_RANGE, instruction.startRegister,
                                    instruction.registerCount, targetRef,
                                )
                                else -> null
                            } ?: return@forEachIndexed
                            invokeMatches += index to replacement
                        }
                        else -> Unit
                    }
                }
                if (stringMatches.isNotEmpty() || invokeMatches.isNotEmpty()) {
                    val mc = mutableClass ?: mutableClassDefBy(classDef.type).also { mutableClass = it }
                    val mm = mc.methods.first {
                        it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                    }
                    for ((index, pair) in stringMatches) {
                        val (reg, replacement) = pair
                        val escaped = replacement.replace("\\", "\\\\").replace("\"", "\\\"")
                        mm.replaceInstruction(index, "const-string v$reg, \"$escaped\"")
                    }
                    for ((index, replacement) in invokeMatches) {
                        mm.replaceInstruction(index, replacement)
                    }
                }
            }
        }
    }
}
