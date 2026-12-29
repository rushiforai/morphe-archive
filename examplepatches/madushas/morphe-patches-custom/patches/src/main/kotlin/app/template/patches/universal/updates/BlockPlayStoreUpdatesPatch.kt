package app.template.patches.universal.updates

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.clearBody
import app.template.patches.shared.ensureRegisters
import app.template.patches.shared.patchLog
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Attr
import org.w3c.dom.Document
import org.w3c.dom.Element

/*
 * Adapted from kveld's universal patch set (morphe community patches, GPLv3) —
 * `universal/UniversalDisablePlayStoreUpdatesPatch.kt` and its extension
 * `DisablePlayStoreUpdatesPatch.java`. Re-implemented against this repo's DOM,
 * extension and bytecode helpers; the detached-manifest and in-app version-read
 * strategy are kept, with safer already-detached and register handling.
 */

private const val MANIFEST = "AndroidManifest.xml"
private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val PACKAGE_INFO = "Landroid/content/pm/PackageInfo;"
internal const val PLAY_STORE_UPDATES_EXTENSION_CLASS =
    "Lapp/template/extension/shared/updates/PlayStoreUpdatesPatch;"
private const val EXTENSION_PACKAGE_PREFIX = "Lapp/template/extension/"

private const val MAX_RANGE_REGISTER = 0xFFFF - 1
private const val MAX_MOVE_RESULT_REGISTER = 0xFF
private const val MAX_WIDE_RESULT_REGISTER = MAX_MOVE_RESULT_REGISTER - 1

internal const val MAX_VERSION_CODE = Int.MAX_VALUE

/** Run state populated by the manifest resource sub-patch and read by the bytecode finalizer. */
internal var blockPlayStoreUpdatesOriginalVersionCode: Int = 0
internal var blockPlayStoreUpdatesAlreadyDetached: Boolean = false

internal fun resetBlockPlayStoreUpdatesState() {
    blockPlayStoreUpdatesOriginalVersionCode = 0
    blockPlayStoreUpdatesAlreadyDetached = false
}

internal data class ManifestVersionCodeState(
    val originalVersionCode: Int,
    val alreadyDetached: Boolean,
)

/** Reads `android:versionCode` without throwing on namespace/prefix differences. */
internal fun readManifestVersionCode(doc: Document): ManifestVersionCodeState {
    val manifest = doc.documentElement
        ?: throw PatchException("Block Play Store updates: manifest has no root element.")
    val raw = manifest.findVersionCodeAttribute()?.value?.takeIf { it.isNotBlank() }
        ?: manifest.getAttributeNS(ANDROID_NAMESPACE, "versionCode")?.takeIf { it.isNotBlank() }
        ?: manifest.getAttribute("android:versionCode")?.takeIf { it.isNotBlank() }
        ?: manifest.getAttribute("versionCode")?.takeIf { it.isNotBlank() }
        ?: throw PatchException(
            "Block Play Store updates: manifest has no android:versionCode attribute.",
        )
    val parsed = raw.trim().toIntOrNull()
        ?: throw PatchException(
            "Block Play Store updates: manifest android:versionCode '$raw' is not an integer.",
        )
    if (parsed <= 0) {
        throw PatchException(
            "Block Play Store updates: manifest android:versionCode must be positive, got $parsed.",
        )
    }
    return ManifestVersionCodeState(parsed, parsed == MAX_VERSION_CODE)
}

/** Sets the manifest versionCode to [MAX_VERSION_CODE], preserving the existing attribute node. */
internal fun applyMaxManifestVersionCode(doc: Document) {
    val manifest = doc.documentElement
        ?: throw PatchException("Block Play Store updates: manifest has no root element.")
    val attribute = manifest.findVersionCodeAttribute()
    if (attribute != null) {
        attribute.value = MAX_VERSION_CODE.toString()
    } else {
        manifest.setAttributeNS(ANDROID_NAMESPACE, "android:versionCode", MAX_VERSION_CODE.toString())
    }
}

private fun Element.findVersionCodeAttribute(): Attr? {
    val namedAttributes = attributes ?: return null
    for (index in 0 until namedAttributes.length) {
        val attribute = namedAttributes.item(index) as? Attr ?: continue
        val localName = attribute.localName?.takeIf { it.isNotEmpty() } ?: attribute.name.substringAfter(':')
        if (localName != "versionCode") continue
        val matchesNamespace = attribute.namespaceURI == ANDROID_NAMESPACE ||
            attribute.name == "android:versionCode" ||
            attribute.name == "versionCode"
        if (matchesNamespace) return attribute
    }
    return null
}

private val blockPlayStoreUpdatesResourcePatch = resourcePatch {
    execute {
        resetBlockPlayStoreUpdatesState()
        document(MANIFEST).use { doc ->
            val state = readManifestVersionCode(doc)
            blockPlayStoreUpdatesOriginalVersionCode = state.originalVersionCode
            blockPlayStoreUpdatesAlreadyDetached = state.alreadyDetached
        }
    }

    finalize {
        if (blockPlayStoreUpdatesAlreadyDetached) {
            patchLog(
                "Block Play Store updates: manifest versionCode is already $MAX_VERSION_CODE " +
                    "(Int.MAX_VALUE) — leaving it unchanged.",
            )
            return@finalize
        }

        document(MANIFEST).use { doc ->
            applyMaxManifestVersionCode(doc)
        }
        patchLog(
            "Block Play Store updates: manifest versionCode " +
                "${blockPlayStoreUpdatesOriginalVersionCode} -> $MAX_VERSION_CODE.",
        )
    }
}

internal enum class VersionCodeMutationType {
    FIELD_ACCESS,
    LONG_METHOD_CALL,
}

internal sealed class VersionCodeMutation(val instructionIndex: Int) {
    class FieldAccess(
        index: Int,
        val packageInfoRegister: Int,
        val moveResultRegister: Int,
    ) : VersionCodeMutation(index)

    class LongMethodCall(
        index: Int,
        val receiverRegister: Int,
        val moveResultWideRegister: Int,
    ) : VersionCodeMutation(index)
}

internal fun scanVersionCodeMutations(method: Method): List<VersionCodeMutation> {
    val instructions = method.implementation?.instructions?.toList() ?: return emptyList()
    val mutations = mutableListOf<VersionCodeMutation>()

    for ((index, instruction) in instructions.withIndex()) {
        if (instruction.isPackageInfoVersionCodeRead()) {
            val registers = instruction as? TwoRegisterInstruction ?: continue
            mutations += VersionCodeMutation.FieldAccess(
                index = index,
                packageInfoRegister = registers.registerB,
                moveResultRegister = registers.registerA,
            )
            continue
        }

        if (!instruction.isPackageInfoGetLongVersionCodeCall()) continue
        val next = instructions.getOrNull(index + 1) ?: continue
        if (next.opcode != Opcode.MOVE_RESULT_WIDE) continue

        val receiverRegister = when (instruction) {
            is FiveRegisterInstruction -> {
                if (instruction.registerCount != 1) null else instruction.registerC
            }
            is RegisterRangeInstruction -> {
                if (instruction.registerCount != 1) null else instruction.startRegister
            }
            else -> null
        } ?: continue
        val resultRegister = (next as? OneRegisterInstruction)?.registerA ?: continue
        mutations += VersionCodeMutation.LongMethodCall(
            index = index,
            receiverRegister = receiverRegister,
            moveResultWideRegister = resultRegister,
        )
    }

    return mutations
}

internal data class MutationApplyResult(
    val fieldAccesses: Int,
    val longCalls: Int,
    val skippedUnsupported: Int,
) {
    val applied: Int get() = fieldAccesses + longCalls
}

internal fun applyVersionCodeMutations(
    method: MutableMethod,
    mutations: List<VersionCodeMutation>,
): MutationApplyResult {
    var fieldAccesses = 0
    var longCalls = 0
    var skipped = 0
    val registerCount = method.implementation?.registerCount ?: 0

    // Apply from the end so replacing/inserting an instruction cannot shift pending indices.
    for (mutation in mutations.sortedByDescending { it.instructionIndex }) {
        when (mutation) {
            is VersionCodeMutation.FieldAccess -> {
                val supported = mutation.packageInfoRegister in 0..MAX_RANGE_REGISTER &&
                    mutation.packageInfoRegister < registerCount &&
                    mutation.moveResultRegister in 0..MAX_MOVE_RESULT_REGISTER &&
                    mutation.moveResultRegister < registerCount
                if (!supported) {
                    skipped++
                    continue
                }
                method.replaceInstruction(
                    mutation.instructionIndex,
                    "invoke-static/range { v${mutation.packageInfoRegister} .. " +
                        "v${mutation.packageInfoRegister} }, " +
                        "$PLAY_STORE_UPDATES_EXTENSION_CLASS->" +
                        "getVersionCode(Landroid/content/pm/PackageInfo;)I",
                )
                method.addInstruction(
                    mutation.instructionIndex + 1,
                    "move-result v${mutation.moveResultRegister}",
                )
                fieldAccesses++
            }

            is VersionCodeMutation.LongMethodCall -> {
                val supported = mutation.receiverRegister in 0..MAX_RANGE_REGISTER &&
                    mutation.receiverRegister < registerCount &&
                    mutation.moveResultWideRegister in 0..MAX_WIDE_RESULT_REGISTER &&
                    mutation.moveResultWideRegister + 1 < registerCount
                if (!supported) {
                    skipped++
                    continue
                }
                method.replaceInstruction(
                    mutation.instructionIndex,
                    "invoke-static/range { v${mutation.receiverRegister} .. " +
                        "v${mutation.receiverRegister} }, " +
                        "$PLAY_STORE_UPDATES_EXTENSION_CLASS->" +
                        "getVersionCodeLong(Landroid/content/pm/PackageInfo;)J",
                )
                longCalls++
            }
        }
    }

    return MutationApplyResult(fieldAccesses, longCalls, skipped)
}

/** Reads the constant returned by our baked `originalVersionCode()` method, if it has that shape. */
internal fun readBakedVersionCode(method: Method): Int? {
    val instructions = method.implementation?.instructions?.toList() ?: return null
    if (instructions.size != 2) return null
    val constant = instructions[0]
    val returnInstruction = instructions[1]
    if (returnInstruction.opcode != Opcode.RETURN) return null
    val returnRegister = (returnInstruction as? OneRegisterInstruction)?.registerA ?: return null
    val constantRegister = (constant as? OneRegisterInstruction)?.registerA ?: return null
    if (returnRegister != constantRegister) return null
    return when (constant.opcode) {
        Opcode.CONST -> (constant as? WideLiteralInstruction)?.wideLiteral?.toInt()
        Opcode.CONST_4, Opcode.CONST_16 -> (constant as? NarrowLiteralInstruction)?.narrowLiteral
        else -> null
    }
}

private fun Instruction.isPackageInfoVersionCodeRead(): Boolean {
    if (opcode != Opcode.IGET) return false
    val field = (this as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return field.definingClass == PACKAGE_INFO && field.name == "versionCode" && field.type == "I"
}

private fun Instruction.isPackageInfoGetLongVersionCodeCall(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val method = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return method.definingClass == PACKAGE_INFO &&
        method.name == "getLongVersionCode" &&
        method.returnType == "J" &&
        method.parameterTypes.isEmpty()
}

private data class VersionCodeTarget(
    val method: Method,
    val mutations: List<VersionCodeMutation>,
)

private fun sameSignature(first: Method, second: Method): Boolean =
    first.name == second.name &&
        first.returnType == second.returnType &&
        first.parameterTypes == second.parameterTypes

/**
 * Universal opt-in "Block Play Store updates" patch — available to **any** app.
 *
 * The manifest `android:versionCode` is set to `Int.MAX_VALUE` (2147483647) so the Play Store
 * considers the installed build newer than every store release and stops offering updates.
 * Every in-app `PackageInfo.versionCode` field read and `PackageInfo.getLongVersionCode()` call
 * is rewritten to the bundled extension helper, which returns the original version code that was
 * baked into the extension at patch time (preserving the upper 32 bits of `versionCodeMajor` for
 * long reads).
 *
 * Deliberately **off by default**: it changes install/update behaviour. It is incompatible with
 * later downgrades or stock updates (the raised versionCode cannot be replaced without
 * uninstalling) and with root-mounted setups where the mounted/base package manifest is not the
 * patched one. An APK whose manifest is already at `Int.MAX_VALUE` is handled idempotently;
 * if no baked original version code is present, bytecode hooking is skipped rather than returning
 * zero from in-app version checks.
 */
@Suppress("unused")
val blockPlayStoreUpdatesPatch = bytecodePatch(
    name = "Block Play Store updates",
    description = "Detaches the app from Play Store updates by setting the manifest " +
        "versionCode to Int.MAX_VALUE (2147483647). Rewrites in-app PackageInfo.versionCode " +
        "field reads and getLongVersionCode() calls to return the original version code " +
        "(preserving versionCodeMajor in the upper 32 bits of long reads) so in-app version " +
        "checks keep working. Incompatible with later downgrades or stock updates and with " +
        "root-mount setups; off by default because it changes install/update behaviour.",
    default = false,
) {
    category("Quality of life")
    dependsOn(blockPlayStoreUpdatesResourcePatch)
    extendWith("extensions/extension.mpe")

    finalize {
        val alreadyDetached = blockPlayStoreUpdatesAlreadyDetached
        val manifestOriginal = blockPlayStoreUpdatesOriginalVersionCode

        var extensionClassDef: ClassDef? = null
        classDefForEach { classDef ->
            if (classDef.type == PLAY_STORE_UPDATES_EXTENSION_CLASS) {
                extensionClassDef = classDef
            }
        }
        val extensionClass = extensionClassDef?.let { mutableClassDefBy(it) }
            ?: throw PatchException(
                "Block Play Store updates: $PLAY_STORE_UPDATES_EXTENSION_CLASS is missing from " +
                    "the extension payload — re-audit.",
            )
        val originalVersionMethod = extensionClass.methods.firstOrNull {
            it.name == "originalVersionCode" &&
                it.returnType == "I" &&
                it.parameterTypes.isEmpty() &&
                AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException(
            "Block Play Store updates: originalVersionCode() is missing from the extension — " +
                "re-audit.",
        )

        val bakedOriginal = readBakedVersionCode(originalVersionMethod)
        val originalVersionCode = when {
            !alreadyDetached -> manifestOriginal
            bakedOriginal != null && bakedOriginal > 0 -> bakedOriginal
            else -> null
        }

        if (originalVersionCode == null) {
            patchLog(
                "Block Play Store updates: manifest versionCode is already $MAX_VERSION_CODE " +
                    "and the extension has no baked original version code — skipping " +
                    "PackageInfo hooks so in-app version checks keep the stock value.",
            )
            return@finalize
        }

        if (!alreadyDetached) {
            originalVersionMethod.ensureRegisters(1)
            originalVersionMethod.clearBody()
            originalVersionMethod.addInstructions(
                0,
                "const v0, $originalVersionCode\nreturn v0",
            )
        }

        val targetsByClass = LinkedHashMap<ClassDef, MutableList<VersionCodeTarget>>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_PACKAGE_PREFIX)) return@classDefForEach
            for (method in classDef.methods) {
                val mutations = scanVersionCodeMutations(method)
                if (mutations.isNotEmpty()) {
                    targetsByClass.getOrPut(classDef) { mutableListOf() }
                        .add(VersionCodeTarget(method, mutations))
                }
            }
        }

        var fieldHooks = 0
        var longHooks = 0
        var skippedUnsupported = 0
        var skippedMissing = 0
        var touchedClasses = 0
        var candidates = 0

        for ((classDef, targets) in targetsByClass) {
            val mutableClass = mutableClassDefBy(classDef)
            var classTouched = false
            for (target in targets) {
                candidates += target.mutations.size
                val mutableMethod = mutableClass.methods.firstOrNull {
                    sameSignature(it, target.method)
                }
                if (mutableMethod == null) {
                    skippedMissing += target.mutations.size
                    continue
                }
                val result = applyVersionCodeMutations(mutableMethod, target.mutations)
                fieldHooks += result.fieldAccesses
                longHooks += result.longCalls
                skippedUnsupported += result.skippedUnsupported
                if (result.applied > 0) classTouched = true
            }
            if (classTouched) touchedClasses++
        }

        val hooks = fieldHooks + longHooks
        val skipped = skippedUnsupported + skippedMissing
        val skippedDetail = if (skipped > 0) {
            " Skipped $skipped unsupported/missing call site(s)."
        } else {
            ""
        }
        val status = if (alreadyDetached) {
            "Manifest versionCode was already $MAX_VERSION_CODE (baked original " +
                "$originalVersionCode)"
        } else {
            "Manifest versionCode $originalVersionCode -> $MAX_VERSION_CODE"
        }
        if (hooks == 0) {
            patchLog(
                "Block Play Store updates: $status; no in-app PackageInfo version checks " +
                    "needed rewriting.$skippedDetail",
            )
            return@finalize
        }
        patchLog(
            "Block Play Store updates: $status; rewrote $hooks in-app version check hook(s) " +
                "across $touchedClasses class(es) ($fieldHooks PackageInfo.versionCode read(s), " +
                "$longHooks getLongVersionCode() call(s) from $candidates candidate(s)).$skippedDetail",
        )
    }
}
