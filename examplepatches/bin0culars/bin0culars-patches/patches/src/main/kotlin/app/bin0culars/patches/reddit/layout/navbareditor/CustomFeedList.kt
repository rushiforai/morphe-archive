package app.bin0culars.patches.reddit.layout.navbareditor

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val CUSTOM_FEED_EXTENSION_CLASS =
    "Lapp/bin0culars/extension/reddit/CustomFeedShortcut;"

internal fun hookCustomFeedsList() {
    hookCustomFeedsFingerprint(MyCustomFeedsListFingerprint)
    hookCustomFeedsFingerprint(MyAuthoredCustomFeedsListFingerprint)
}

private fun hookCustomFeedsFingerprint(fingerprint: Fingerprint) {
    val match = fingerprint.matchOrNull() ?: return
    val initMatch = match.instructionMatches.last()
    val rangeInst = initMatch.instruction as? RegisterRangeInstruction ?: return
    // First constructor argument after `this` is the List<Multireddit>.
    val listReg = rangeInst.startRegister + 1
    match.method.addInstructions(
        initMatch.index + 1,
        "invoke-static/range { v$listReg .. v$listReg }, $CUSTOM_FEED_EXTENSION_CLASS->rememberFeeds(Ljava/util/List;)V",
    )
}
