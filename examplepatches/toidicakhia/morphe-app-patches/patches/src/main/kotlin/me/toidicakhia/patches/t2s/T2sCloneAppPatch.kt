package me.toidicakhia.patches.t2s

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val T2S_PACKAGE_NAME = "hesoft.T2S"

private val packagePattern = Regex("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+")
private val JAVA_RESERVED_KEYWORDS = setOf("abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
    "class", "const", "continue", "default", "do", "double", "else", "enum", "extends", "false", "final", "finally",
    "float", "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native", "new",
    "null", "package", "private", "protected", "public", "return", "short", "static", "strictfp", "super", "switch",
    "synchronized", "this", "throw", "throws", "transient", "true", "try", "void", "volatile", "while")
private const val RECEIVER_PERMISSION_SUFFIX = ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
private const val ANDROID_PACKAGE_HEADER = "X-Android-Package"
private val URL_CONNECTION_TYPES = setOf("Ljava/net/URLConnection;", "Ljava/net/HttpURLConnection;")
private val HEADER_SETTER_METHODS = setOf("setRequestProperty", "addRequestProperty")
private const val HEADER_SEARCH_WINDOW = 12

/**
 * Package-prefixed broadcast action suffixes used by the notification, auto-sleep,
 * web-loader and copy-to-speak helpers. These are dynamically registered in code
 * rather than in the manifest, so every occurrence (sender and receiver map) is
 * rewritten to the clone package; otherwise a cloned app's notification action
 * would also be delivered to the original app's receiver.
 */
internal val T2S_CLONE_BROADCAST_ACTION_SUFFIXES = listOf(
    "PoP",
    "forward",
    "rewind",
    "shutdown",
    "FG_S_R",
    "AutoSleep.delay1",
    "AutoSleep.delay2",
    "WebLoaderCancel",
    "init_close",
    "C2S.OFF",
    "C2S.CHANGE_MODE",
    "C2S10.START_LOAD",
    "C2S10.STOP_LOAD",
    "C2S10.HIDE_SHOW_FSB",
)

/**
 * Literal rewrites applied to the T2S DEX for a cloned package: the cache-manager
 * authority host comparison is hardcoded to the original package, and the
 * package-scoped broadcast actions are rewritten to the clone package so cloned
 * and original notification/receiver actions stay isolated.
 */
internal fun t2sCloneCodeStringMap(clonePackage: String): Map<String, String> {
    val replacements = linkedMapOf(
        "$T2S_PACKAGE_NAME.cache_manager" to "$clonePackage.cache_manager",
    )
    for (suffix in T2S_CLONE_BROADCAST_ACTION_SUFFIXES) {
        replacements["$T2S_PACKAGE_NAME.$suffix"] = "$clonePackage.$suffix"
    }
    return replacements
}

/**
 * Finds the X-Android-Package header write in a Firebase request builder and
 * returns the invoke index and the value register holding the package name.
 */
internal fun findHeaderAddValueRegister(instructions: List<Instruction>,
    keyLiteral: String = ANDROID_PACKAGE_HEADER): Pair<Int, Int>? {
    for (index in instructions.indices) {
        val instruction = instructions[index]
        if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) continue
        val literal = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
        if (literal != keyLiteral) continue
        val keyReg = (instruction as? OneRegisterInstruction)?.registerA ?: continue

        val end = minOf(instructions.lastIndex, index + HEADER_SEARCH_WINDOW)
        for (candidateIndex in (index + 1)..end) {
            val candidate = instructions[candidateIndex]
            if (candidate.opcode == Opcode.INVOKE_VIRTUAL ||
                candidate.opcode == Opcode.INVOKE_VIRTUAL_RANGE ||
                candidate.opcode == Opcode.INVOKE_INTERFACE ||
                candidate.opcode == Opcode.INVOKE_INTERFACE_RANGE
            ) {
                val methodRef = (candidate as? ReferenceInstruction)?.reference as? MethodReference
                if (methodRef != null &&
                    methodRef.definingClass in URL_CONNECTION_TYPES &&
                    methodRef.name in HEADER_SETTER_METHODS &&
                    methodRef.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                    methodRef.returnType == "V"
                ) {
                    val regs = when (candidate) {
                        is FiveRegisterInstruction if candidate.registerCount == 3 ->
                            Triple(candidate.registerC, candidate.registerD, candidate.registerE)
                        is RegisterRangeInstruction if candidate.registerCount == 3 ->
                            Triple(candidate.startRegister, candidate.startRegister + 1, candidate.startRegister + 2)
                        else -> null
                    }
                    if (regs != null && regs.second == keyReg) {
                        val (receiverReg, _, valReg) = regs
                        if (valReg != receiverReg && valReg != keyReg && valReg <= 255) {
                            return candidateIndex to valReg
                        }
                        break
                    }
                }
            }
            if (candidate.opcode.setsRegister() && (candidate as? OneRegisterInstruction)?.registerA == keyReg) {
                break
            }
        }
    }
    return null
}

private val t2sSpoofFirebasePackagePatch = patch(
    description = "Spoofs the Android package name to the original T2S package for Firebase Installations requests on cloned builds.",
) {
    execute {
        val method = T2sFirebaseCertHeaderFingerprint.matchSingle().method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("Firebase Installations request builder has no implementation.")
        val (invokeIndex, valueRegister) = findHeaderAddValueRegister(instructions)
            ?: throw PatchException("Could not find X-Android-Package header write in Ll/pu1;->c.")

        // Send the original package in X-Android-Package so Firebase Installations
        // matches the registered Firebase Android app (and the original cert
        // restored by the Spoof Firebase signing certificate patch).
        method.addInstruction(invokeIndex, "const-string v$valueRegister, \"$T2S_PACKAGE_NAME\"")
    }
}

internal fun cloneT2sManifest(manifest: Document, packageName: String, label: String) {
    val root = manifest.documentElement
    if (root.getAttribute("package") != T2S_PACKAGE_NAME) {
        throw PatchException("Expected the original T2S package.")
    }
    val app = root.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Missing T2S application in AndroidManifest.xml.")

    // Every provider uses a single literal package-prefixed authority. Recheck the
    // manifest and the DEX authority lookups when updating the supported version.
    val providers = app.getElementsByTagName("provider")
    val renamedProviders = (0 until providers.length).map { index ->
        val provider = providers.item(index) as Element
        val authority = provider.getAttribute("android:authorities")
        if (!authority.startsWith("$T2S_PACKAGE_NAME.") || ';' in authority) {
            throw PatchException("Unexpected T2S provider: $authority")
        }
        provider to (packageName + authority.removePrefix(T2S_PACKAGE_NAME))
    }

    root.setAttribute("package", packageName)
    app.setAttribute("android:label", label)
    for ((provider, authority) in renamedProviders) provider.setAttribute("android:authorities", authority)

    val originalPermissionPrefix = "$T2S_PACKAGE_NAME."
    val renamedPermissions = mutableSetOf<String>()
    val declaredPermissions = root.getElementsByTagName("permission")
    for (index in 0 until declaredPermissions.length) {
        val permission = declaredPermissions.item(index) as Element
        val name = permission.getAttribute("android:name")
        if (name.startsWith(originalPermissionPrefix)) {
            renamedPermissions.add(name)
            permission.setAttribute("android:name", packageName + name.removePrefix(T2S_PACKAGE_NAME))
        }
    }
    val usesPermissions = root.getElementsByTagName("uses-permission")
    for (index in 0 until usesPermissions.length) {
        val permission = usesPermissions.item(index) as Element
        val name = permission.getAttribute("android:name")
        if (name in renamedPermissions || name == T2S_PACKAGE_NAME + RECEIVER_PERMISSION_SUFFIX) {
            permission.setAttribute("android:name", packageName + name.removePrefix(T2S_PACKAGE_NAME))
        }
    }
}

internal fun cloneT2sShortcuts(shortcuts: Document, packageName: String) {
    val intents = shortcuts.getElementsByTagName("intent")
    var renamed = 0
    for (index in 0 until intents.length) {
        val intent = intents.item(index) as Element
        if (intent.getAttribute("android:targetPackage") == T2S_PACKAGE_NAME) {
            intent.setAttribute("android:targetPackage", packageName)
            renamed++
        }
    }
    if (renamed == 0) {
        throw PatchException("Expected at least one T2S shortcut targeting $T2S_PACKAGE_NAME.")
    }
}

/**
 * T2S's Application.onCreate decides whether the current process is the main
 * app process by comparing the process name's length to the hardcoded length
 * of the original package ("hesoft.T2S" = 10). A clone package has a
 * different length, so the main process would take the background-process
 * branch and skip the Hilt/Flutter engine initializer (crashing AppActivity
 * with a null entitlement/engine). Rewrite that constant to the clone
 * package length.
 */
internal fun patchCloneAppProcessNameLength(clonePackage: String) {
    val originalLength = T2S_PACKAGE_NAME.length
    val cloneLength = clonePackage.length
    if (cloneLength == originalLength) return

    val appClass = mutableClassDefBy("Lhesoft/T2S/App;")
    val onCreate = appClass.methods.firstOrNull { it.name == "onCreate" }
        ?: throw PatchException("Could not find hesoft.T2S.App.onCreate.")
    val patched = rewriteProcessNameLengthConstant(onCreate, originalLength, cloneLength)
    if (patched == 0) {
        throw PatchException("Could not find T2S process-name length check in hesoft.T2S.App.onCreate.")
    }
}

/**
 * Rewrites the CONST_16 that compares String.length() against [originalLength]
 * to [cloneLength], returning the number of rewritten instructions.
 */
internal fun rewriteProcessNameLengthConstant(
    method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    originalLength: Int,
    cloneLength: Int,
): Int {
    val instructions = method.implementation?.instructions ?: return 0
    var patched = 0
    val list = instructions.toList()
    for (index in list.indices) {
        val instruction = list[index]
        if (instruction.opcode != Opcode.CONST_16) continue
        val literal = (instruction as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
        if (literal != originalLength) continue
        val isProcessNameLengthCheck = (maxOf(0, index - 5) until index).any { earlier ->
            val lengthCall = ((list[earlier] as? ReferenceInstruction)?.reference as? MethodReference)
                ?: return@any false
            lengthCall.definingClass == "Ljava/lang/String;" &&
                lengthCall.name == "length" &&
                lengthCall.returnType == "I"
        }
        if (!isProcessNameLengthCheck) continue
        val register = (instruction as OneRegisterInstruction).registerA
        method.replaceInstruction(index, BuilderInstruction21s(Opcode.CONST_16, register, cloneLength))
        patched++
    }
    return patched
}

private fun rewriteT2sCloneStrings(clonePackage: String) {
    val replacements = t2sCloneCodeStringMap(clonePackage)
    val remaining = replacements.keys.toMutableSet()

    classDefForEach { classDef ->
        val hitsByMethod = ArrayList<Pair<Method, List<Pair<Int, String>>>>()
        for (method in classDef.methods) {
            val instructions = method.implementation?.instructions ?: continue
            var methodHits: ArrayList<Pair<Int, String>>? = null
            instructions.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.CONST_STRING &&
                    instruction.opcode != Opcode.CONST_STRING_JUMBO
                ) {
                    return@forEachIndexed
                }
                val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                    ?: return@forEachIndexed
                val replacement = replacements[value] ?: return@forEachIndexed
                val hits = methodHits ?: ArrayList<Pair<Int, String>>().also { methodHits = it }
                hits.add(index to replacement)
            }
            methodHits?.let { hitsByMethod.add(method to it) }
        }
        if (hitsByMethod.isEmpty()) return@classDefForEach

        val mutableClass = mutableClassDefBy(classDef.type)
        for ((originalMethod, hits) in hitsByMethod) {
            val mutableMethod = mutableClass.findMutableMethodOf(originalMethod)
            val instructions = mutableMethod.implementation?.instructions ?: continue
            for ((index, replacement) in hits) {
                val instruction = instructions[index]
                val register = (instruction as OneRegisterInstruction).registerA
                val replacementInstruction = if (instruction.opcode == Opcode.CONST_STRING_JUMBO) {
                    BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, register, ImmutableStringReference(replacement))
                } else {
                    BuilderInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference(replacement))
                }
                val original = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                mutableMethod.replaceInstruction(index, replacementInstruction)
                if (original != null) remaining.remove(original)
            }
        }
    }

    if (remaining.isNotEmpty()) {
        throw PatchException(
            "Could not find T2S clone string(s) to rename: ${remaining.sorted().joinToString()}.",
        )
    }
}

@Suppress("unused")
val t2sCloneAppPatch = patch(
    name = "Clone app",
    description = "Install T2S alongside the original with separate app data. Use a unique package name " +
        "for each clone. Play Store purchases, deep links and TTS engine selection may not work as expected.",
    default = false,
) {
    compatibleWith(T2S_COMPATIBILITY)
    dependsOn(t2sSpoofFirebasePackagePatch, t2sSpoofFirebaseCertPatch)

    val clonePackage by stringOption(
        key = "packageName",
        title = "Package name",
        description = "Use a unique Android package name. Keep it unchanged to update an existing clone.",
        default = "$T2S_PACKAGE_NAME.morphe",
        required = true,
        validator = {
            it != null &&
                it != T2S_PACKAGE_NAME &&
                it.length <= 223 &&
                packagePattern.matches(it) &&
                it.split('.').none { segment -> segment in JAVA_RESERVED_KEYWORDS }
        },
    )
    val appName by stringOption(
        key = "appName",
        title = "App name",
        description = "Name shown in the launcher for the cloned T2S app.",
        default = "T2S Clone",
        required = true,
        validator = { name ->
            !name.isNullOrBlank() && name == name.trim() && name.first() !in "@?" && name.none { it.isISOControl() }
        },
    )

    execute {
        val targetPackage = clonePackage
            ?: throw PatchException("Enter a clone package name.")
        val targetLabel = appName
            ?: throw PatchException("Enter a clone app name.")

        document("AndroidManifest.xml").use { manifest ->
            cloneT2sManifest(manifest, targetPackage, targetLabel)
        }
        document("res/xml/shortcuts.xml").use { shortcuts ->
            cloneT2sShortcuts(shortcuts, targetPackage)
        }
        rewriteT2sCloneStrings(targetPackage)
        patchCloneAppProcessNameLength(targetPackage)
    }
}
