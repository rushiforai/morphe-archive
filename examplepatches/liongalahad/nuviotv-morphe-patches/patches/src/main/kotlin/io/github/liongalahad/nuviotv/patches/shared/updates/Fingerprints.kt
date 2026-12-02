package io.github.liongalahad.nuviotv.patches.shared.updates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags

/** Full-build UpdateViewModel constructor, identified by its injected services and flow state. */
internal object UpdateViewModelConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    strings = listOf("context", "updateRepository", "updatePreferences", "downloadStore"),
    custom = { method, classDef ->
        method.name == "<init>" &&
            method.parameterTypes.size == 4 &&
            method.parameterTypes.first().toString() == "Landroid/content/Context;" &&
            classDef.fields.count { it.type == "Lkotlinx/coroutines/flow/MutableStateFlow;" } == 1 &&
            classDef.fields.count { it.type == "Lkotlinx/coroutines/flow/StateFlow;" } == 1
    }
)

/** Automatic and manual release check entry point on the resolved UpdateViewModel. */
internal object CheckForUpdatesFingerprint : Fingerprint(
    classFingerprint = UpdateViewModelConstructorFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z", "Z")
)

/** 1.1.1 isolates the channel, banner and manual check in one native Composable. */
internal object AboutUpdateControlsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        literal(0x7f11002dL), // Update channel
        literal(0x7f11002cL),
        literal(0x7f11002bL), // Automatic update banner
        literal(0x7f11002aL),
        literal(0x7f11001bL), // Check for updates
        literal(0x7f11001cL)
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 4 &&
            method.parameterTypes.take(3).all { it.toString().startsWith("L") } &&
            method.parameterTypes.last().toString() == "I"
    }
)

/** The ViewModel bridge schedules or cancels background APK jobs after initialization. */
internal object SyncUpdateJobsFingerprint : Fingerprint(
    classFingerprint = UpdateViewModelConstructorFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, owner ->
        method.parameterTypes.map(CharSequence::toString) == listOf(owner.type) &&
            method.implementation?.instructions?.any {
                ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                    as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)?.definingClass ==
                    "Lcom/nuvio/tv/updater/UpdateJobService;"
            } == true
    }
)
