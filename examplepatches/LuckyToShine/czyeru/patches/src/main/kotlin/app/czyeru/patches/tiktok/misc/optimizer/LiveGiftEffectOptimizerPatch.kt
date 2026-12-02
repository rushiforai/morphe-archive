/*
 * Selectors adapted from kveld9/kveld-morphe-patches at
 * fcb1768620b8f98a6dd31e801074589ce9a63356 (GPL-3.0).
 * https://github.com/kveld9/kveld-morphe-patches/tree/fcb1768620b8f98a6dd31e801074589ce9a63356
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed, GPL-3.0) at b05529fe9, the
 * TikTok 48.0.2 build: the bytecode half of Remove LIVE extras only.
 */
package app.czyeru.patches.tiktok.misc.optimizer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.util.getReference
import app.czyeru.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LIVE_GIFT_EFFECT_WIDGET =
    "Lcom/bytedance/android/livesdk/gift/base/platform/business/effect/LiveGiftEffectWidget;"
private const val LIVE_WIDGET_DESCRIPTOR = "Lcom/bytedance/ies/sdk/widgets/LiveWidget;"

internal object LiveGiftInitViewFingerprint : Fingerprint(
    definingClass = LIVE_GIFT_EFFECT_WIDGET,
    name = "initView",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
)

internal object LiveGiftOnCreateFingerprint : Fingerprint(
    definingClass = LIVE_GIFT_EFFECT_WIDGET,
    name = "onCreate",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
)

/** Bytecode half of Remove LIVE extras. It is selected only through the resource patch. */
internal val liveGiftEffectOptimizerPatch = bytecodePatch {
    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        LiveGiftInitViewFingerprint.method.returnEarly()
        LiveGiftOnCreateFingerprint.method.keepOnlyLiveWidgetCreate()
    }
}

/**
 * Returns right after the gift widget's call to LiveWidget.onCreate, skipping the widget's own
 * setup. That call creates the CompositeDisposable LiveWidget.onDestroy disposes without a null
 * test, so returning before it crashed TikTok on leaving a LIVE room.
 */
private fun MutableMethod.keepOnlyLiveWidgetCreate() {
    val superCreate = liveWidgetCreateIndex()
        ?: throw PatchException("Remove LIVE extras: the gift widget's onCreate doesn't start with LiveWidget.onCreate.")
    addInstruction(superCreate + 1, "return-void")
}

/** The index of the method's opening LiveWidget.onCreate super call, or null when it opens with anything else. */
private fun Method.liveWidgetCreateIndex(): Int? {
    val first = implementation?.instructions?.firstOrNull() ?: return null
    val call = first.getReference<MethodReference>() ?: return null
    // A method with more than 16 registers gets the range form of the same call.
    val superCall = first.opcode == Opcode.INVOKE_SUPER || first.opcode == Opcode.INVOKE_SUPER_RANGE
    val opensWithSuper = superCall && call.definingClass == LIVE_WIDGET_DESCRIPTOR &&
        call.name == "onCreate" && call.parameterTypes.isEmpty() && call.returnType == "V"
    return if (opensWithSuper) 0 else null
}
