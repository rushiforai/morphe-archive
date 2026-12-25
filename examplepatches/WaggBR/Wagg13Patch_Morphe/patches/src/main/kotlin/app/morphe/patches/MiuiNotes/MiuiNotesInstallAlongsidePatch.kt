package app.morphe.patches.miuinotes

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val ORIGINAL_PACKAGE = "com.miui.notes"
private const val CLONED_PACKAGE = "com.miui.notes.morphe"
private const val ACCESS_NOTE_PERMISSION = "com.miui.notes.permission.ACCESS_NOTE"
private const val NOTES_AUTHORITY = "notes"

/** Maps old names to new names (filled by the manifest step, used by the bytecode step). */
private val renamed = mutableMapOf<String, String>()

/**
 * Installs Miui Notes alongside the original app by renaming the package, its custom permission,
 * and its content provider authority. The cloned package is fixed to "com.miui.notes.morphe"
 * to match the user's manual clone.
 */
@Suppress("unused")
val miuiNotesInstallAlongsidePatch = bytecodePatch(
    name = "Install alongside original (com.miui.notes.morphe)",
    description = "Installs it as a separate cloned app (package com.miui.notes.morphe) so it can sit alongside the original Xiaomi Notes.",
    default = false,
) {
    compatibleWith(MIUI_NOTES_COMPATIBILITY)

    val packageName = stringOption(
        key = "packageName",
        default = CLONED_PACKAGE,
        title = "Cloned package name",
        description = "Must match the package name you used when cloning (e.g., com.miui.notes.morphe).",
        required = true,
    ) {
        it != null && it != ORIGINAL_PACKAGE && it.matches(Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$"))
    }

    dependsOn(
        resourcePatch(description = "Renames package, permission, and content provider authority in manifest.") {
            execute {
                val newPackage = packageName.value!!
                val newPermission = "${newPackage}.permission.ACCESS_NOTE"
                val newAuthority = "${NOTES_AUTHORITY}.morphe"
                renamed.clear()

                document("AndroidManifest.xml").use { manifest ->
                    val root = manifest.documentElement
                    if (root.getAttribute("package") != ORIGINAL_PACKAGE) {
                        throw PatchException("Manifest package is not $ORIGINAL_PACKAGE (found: ${root.getAttribute("package")})")
                    }
                    root.setAttribute("package", newPackage)

                    // Remove original-package elements if present
                    val originalPackages = manifest.getElementsByTagName("original-package")
                    for (i in originalPackages.length - 1 downTo 0) {
                        val elem = originalPackages.item(i) as? Element ?: continue
                        elem.parentNode?.removeChild(elem)
                    }

                    // Rename the custom permission: com.miui.notes.permission.ACCESS_NOTE -> <newPackage>.permission.ACCESS_NOTE
                    renamed[ACCESS_NOTE_PERMISSION] = newPermission

                    // Update permission declaration
                    val permissions = manifest.getElementsByTagName("permission")
                    for (i in 0 until permissions.length) {
                        val perm = permissions.item(i) as? Element ?: continue
                        val name = perm.getAttribute("android:name")
                        if (name == ACCESS_NOTE_PERMISSION) {
                            perm.setAttribute("android:name", newPermission)
                        }
                    }

                    // Update uses-permission references
                    val usesPerms = manifest.getElementsByTagName("uses-permission")
                    for (i in 0 until usesPerms.length) {
                        val usesPerm = usesPerms.item(i) as? Element ?: continue
                        val name = usesPerm.getAttribute("android:name")
                        if (name == ACCESS_NOTE_PERMISSION) {
                            usesPerm.setAttribute("android:name", newPermission)
                        }
                    }

                    // Update provider permission attributes and authorities
                    val providers = manifest.getElementsByTagName("provider")
                    for (i in 0 until providers.length) {
                        val provider = providers.item(i) as? Element ?: continue
                        for (attr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                            val value = provider.getAttribute(attr)
                            if (value == ACCESS_NOTE_PERMISSION) {
                                provider.setAttribute(attr, newPermission)
                            }
                        }

                        // Rename the content provider authority: notes -> notes.morphe (or similar)
                        val authorities = provider.getAttribute("android:authorities").split(';').filter { it.isNotBlank() }
                        val newAuthorities = mutableListOf<String>()
                        for (auth in authorities) {
                            val newAuth = when {
                                auth == NOTES_AUTHORITY -> newAuthority
                                auth.startsWith("$ORIGINAL_PACKAGE.") -> auth.replaceFirst(ORIGINAL_PACKAGE, newPackage)
                                else -> "${newPackage}.$auth"
                            }
                            renamed[auth] = newAuth
                            newAuthorities.add(newAuth)
                        }
                        if (newAuthorities.isNotEmpty()) {
                            provider.setAttribute("android:authorities", newAuthorities.joinToString(";"))
                        }
                    }
                }

                // Update any string resources that contain the authority or permission
                // (e.g., content:// URIs in strings.xml)
                decode("res/**")
                val resDir = get("res")
                val valuesDirs = resDir.listFiles { dir -> dir.isDirectory && dir.name.startsWith("values") } ?: emptyArray()
                for (dir in valuesDirs) {
                    val stringsFile = get("res/${dir.name}/strings.xml")
                    if (stringsFile.exists()) {
                        document("res/${dir.name}/strings.xml").use { xml ->
                            val strings = xml.getElementsByTagName("string")
                            for (i in 0 until strings.length) {
                                val stringElem = strings.item(i) as? Element ?: continue
                                val text = stringElem.textContent
                                if (text.contains(NOTES_AUTHORITY) || text.contains(ACCESS_NOTE_PERMISSION)) {
                                    var newText = text
                                        .replace("content://$NOTES_AUTHORITY/", "content://$newAuthority/")
                                        .replace("content://$NOTES_AUTHORITY", "content://$newAuthority")
                                        .replace(ACCESS_NOTE_PERMISSION, newPermission)
                                    if (newText != text) {
                                        stringElem.textContent = newText
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
    )

    execute {
        val newPackage = packageName.value!!
        val newPermission = "${newPackage}.permission.ACCESS_NOTE"
        val newAuthority = "${NOTES_AUTHORITY}.morphe"

        // Ensure the map has the key mappings for bytecode rewriting
        renamed[ACCESS_NOTE_PERMISSION] = newPermission
        renamed[NOTES_AUTHORITY] = newAuthority
        renamed["content://$NOTES_AUTHORITY/"] = "content://$newAuthority/"
        renamed["content://$NOTES_AUTHORITY"] = "content://$newAuthority"

        // Rewrite string literals in bytecode: permission names, authority names, content:// URIs
        fun rewriteIfMatches(value: String): String? {
            renamed[value]?.let { return it }
            // Handle content:// URIs with paths
            if (value.startsWith("content://")) {
                val rest = value.removePrefix("content://")
                val hit = renamed.keys.filter { rest == it || rest.startsWith("$it/") }.maxByOrNull { it.length }
                    ?: return null
                return "content://" + renamed.getValue(hit) + rest.substring(hit.length)
            }
            return null
        }

        var literalsRewritten = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
            for (method in classDef.methods) {
                val implementation = method.implementation ?: continue
                val edits = mutableListOf<Triple<Int, Int, String>>()

                implementation.instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
                    val value = ((instruction as ReferenceInstruction).reference as? StringReference)?.string ?: return@forEachIndexed
                    val replacement = rewriteIfMatches(value) ?: return@forEachIndexed
                    edits += Triple(index, (instruction as OneRegisterInstruction).registerA, replacement)
                }
                if (edits.isEmpty()) continue

                val mutable = mutableClassDefBy(classDef)
                val signature = method.parameterTypes.map { it.toString() }
                val mutableMethod = mutable.methods.first {
                    it.name == method.name && it.returnType == method.returnType &&
                        it.parameterTypes.map { type -> type.toString() } == signature
                }
                for ((index, register, replacement) in edits) {
                    mutableMethod.replaceInstruction(index, "const-string v$register, \"$replacement\"")
                    literalsRewritten++
                }
            }
        }

        if (literalsRewritten == 0) {
            throw PatchException("No string literals were rewritten - check if the app version matches 3.3.2.3")
        }
    }
}