package app.morphe.patches.googlephotos

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val LEGACY_200MB_LIMIT_BYTES: Long = 209_715_200L // 200 MiB (0xC800000L)
internal const val RAISED_BACKUP_LIMIT_BYTES: Long = 10_737_418_240L // 10 GiB

internal val SIZE_LIMIT_EXCLUDED_CLASS_PREFIXES = listOf(
    "Lapp/morphe/extension/",
    "Lkotlin/",
    "Lkotlinx/",
    "Landroidx/",
    "Landroid/",
    "Lcom/google/common/",
    "Lokhttp3/",
    "Lorg/",
    "Ldalvik/",
    "Ljava/",
)

internal data class SizeLimitBypassResult(
    val enabled: Boolean,
    val patchedMethods: Int,
    val patchedInstructions: Int,
    val skippedReason: String?,
)

internal fun Method.referencesString(value: String): Boolean =
    implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    } == true

internal fun Method.callsAndroidFrameworkMethod(definingClass: String, methodName: String): Boolean =
    implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
        ref.definingClass == definingClass && ref.name == methodName
    } == true

internal fun ClassDef.hasMethodReferencingString(value: String): Boolean =
    methods.any { it.referencesString(value) }

internal fun ClassDef.isContentResolverWrapperClass(): Boolean =
    hasMethodReferencingString("ContentResolverWrapper") &&
        (
            hasMethodReferencingString("cannot query without read permission: %s") ||
                methods.any {
                    it.callsAndroidFrameworkMethod("Landroid/content/Context;", "getContentResolver")
                }
            )

/**
 * Matches ContentResolverWrapper.<init>(Context)V using resilient structural predicates
 * (stable constructor signature, framework Context.getContentResolver() call, and log string anchors),
 * with zero hardcoded obfuscated class or method names.
 */
internal fun contentResolverWrapperInitFingerprint() = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    custom = { method, classDef ->
        method.name == "<init>" && classDef.isContentResolverWrapperClass()
    },
)

/**
 * Matches ContentResolverWrapper's local MediaStore read permission guard `(Uri)Z`.
 * Distinguished from write-permission guard by the absence of WRITE_EXTERNAL_STORAGE.
 */
internal fun contentResolverWrapperReadPermissionFingerprint() = Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/net/Uri;"),
    custom = { method, classDef ->
        classDef.isContentResolverWrapperClass() &&
            !method.referencesString("android.permission.WRITE_EXTERNAL_STORAGE")
    },
)

/**
 * Matches HomeActivity.onStart()V (standard Android Activity lifecycle component name).
 */
internal fun googlePhotosHomeActivityOnStartFingerprint() = Fingerprint(
    definingClass = "Lcom/google/android/apps/photos/home/HomeActivity;",
    name = "onStart",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Fallback lifecycle fingerprint if a future Google Photos build omits HomeActivity.onStart()V.
 */
internal fun googlePhotosHomeActivityOnResumeFingerprint() = Fingerprint(
    definingClass = "Lcom/google/android/apps/photos/home/HomeActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

internal fun isEligible200MbSizeLimitClass(classType: String): Boolean =
    SIZE_LIMIT_EXCLUDED_CLASS_PREFIXES.none { classType.startsWith(it) }

/**
 * Identifies Dalvik wide constants equal to 209715200L (200 MiB) inside methods whose structural
 * opcode context involves 64-bit comparison (CMP_LONG), wide return (RETURN_WIDE), or wide field
 * assignment (SPUT_WIDE / IPUT_WIDE), avoiding unrelated numeric literals.
 */
internal fun find200MbWideLiteralIndices(method: Method): List<Pair<Int, Int>> {
    val instructions = method.implementation?.instructions?.toList() ?: return emptyList()
    val hasSizeContextOpcode = instructions.any {
        it.opcode == Opcode.CMP_LONG ||
            it.opcode == Opcode.RETURN_WIDE ||
            it.opcode == Opcode.SPUT_WIDE ||
            it.opcode == Opcode.IPUT_WIDE
    }
    if (!hasSizeContextOpcode) {
        return emptyList()
    }

    val matches = mutableListOf<Pair<Int, Int>>()
    instructions.forEachIndexed { index, insn ->
        if (insn.opcode != Opcode.CONST_WIDE && insn.opcode != Opcode.CONST_WIDE_32) {
            return@forEachIndexed
        }
        val wide = (insn as? WideLiteralInstruction)?.wideLiteral ?: return@forEachIndexed
        if (wide != LEGACY_200MB_LIMIT_BYTES) {
            return@forEachIndexed
        }
        val reg = (insn as? OneRegisterInstruction)?.registerA ?: return@forEachIndexed
        matches += index to reg
    }
    return matches
}

/**
 * Replaces matching 209715200L (200 MiB) wide-literal instructions in a mutable DEX method
 * with RAISED_BACKUP_LIMIT_BYTES (10 GiB) using 64-bit CONST_WIDE (`51l`).
 */
internal fun apply200MbBypassToMutableMethod(method: MutableMethod): Int {
    val matches = find200MbWideLiteralIndices(method)
    if (matches.isEmpty()) {
        return 0
    }
    // Check mutable instructions list matches read-only instruction positions
    if (method.instructionsOrNull == null) {
        return 0
    }
    for ((index, registerA) in matches) {
        method.replaceInstruction(
            index,
            BuilderInstruction51l(Opcode.CONST_WIDE, registerA, RAISED_BACKUP_LIMIT_BYTES),
        )
    }
    return matches.size
}
