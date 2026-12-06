package app.bin0culars.patches.reddit.layout.navbareditor

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CUSTOM_FEED_EXTENSION_CLASS =
    "Lapp/bin0culars/extension/reddit/CustomFeedShortcut;"

internal fun hookCustomFeedsList() {
    hookCustomFeedsFingerprint(MyCustomFeedsListFingerprint)
    hookCustomFeedsFingerprint(MyAuthoredCustomFeedsListFingerprint)
}

private fun hookCustomFeedsFingerprint(fingerprint: Fingerprint) {
    val match = fingerprint.matchOrNull()?.takeUnless { isHooked(it.method) } ?: return
    val initMatch = match.instructionMatches.last()
    val rangeInst = initMatch.instruction as? RegisterRangeInstruction ?: return
    // First constructor argument after `this` is the List<Multireddit>.
    val listReg = rangeInst.startRegister + 1
    match.method.addInstructions(
        initMatch.index + 1,
        "invoke-static/range { v$listReg .. v$listReg }, $CUSTOM_FEED_EXTENSION_CLASS->rememberFeeds(Ljava/util/List;)V",
    )
}

private fun isHooked(method: MutableMethod): Boolean =
    method.instructions.any { instr ->
        val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
        ref.definingClass == CUSTOM_FEED_EXTENSION_CLASS && ref.name == "rememberFeeds"
    }
