package app.tweakbox.patches.reddit.speed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.registersUsed
import app.tweakbox.patches.reddit.network.enableInterceptor
import app.tweakbox.patches.reddit.network.redditNetworkPatch
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.executeNamed
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SPEED = "Lapp/tweakbox/extension/reddit/ChatSpeed;"
private object SpeedResources

@Suppress("unused")
val chatSpeedPatch = patch(
    name = "Faster chats",
    description = "Speeds up joining, creating and inviting in chats, loads pinned chats sooner and lets you tune chat sync.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch, redditNetworkPatch)

    executeNamed("Faster chats") {
        checkNotNull(SpeedResources::class.java.getResourceAsStream("/reddit/speed/values/strings.xml")).use { source ->
            readXml(source).use { strings ->
                resourceXml("res/values/strings.xml").use { destination ->
                    strings.elements("string").forEach { destination.root.appendCopy(it) }
                }
            }
        }
        enableInterceptor("speedInstalled")
        wireSync()
        val page = ChatsPageFingerprint.match()
        val size = page.instructionMatches[1]
        val value = size.instruction.registersUsed.first()
        page.method.addInstructions(size.index + 1, """
            invoke-static {v$value}, $SPEED->pageSize(I)I
            move-result v$value
        """)
        wireInitialPins()
    }
}

private fun wireSync() {
    val loop = SyncLoopFingerprint.match()
    val steps = loop.instructionMatches
    val join = (steps[5].instruction as ReferenceInstruction).reference as MethodReference
    val job = join.parameterTypes.first().toString()
    val cancel = Fingerprint(
        definingClass = job,
        parameters = listOf("Ljava/util/concurrent/CancellationException;"),
        returnType = "V",
    ).match().method
    replaceSignedOutBridge(SPEED, "cancel", 1) {
        """
            check-cast p0, $job
            const/4 v0, 0x0
            invoke-interface {p0, v0}, $cancel
            return-void
        """
    }
    val launched = steps[4].instruction.registersUsed.first()
    val timeout = steps[0].instruction.registersUsed.first()
    loop.method.addInstruction(steps[6].index + 1, "invoke-static {}, $SPEED->finished()V")
    loop.method.addInstruction(steps[4].index + 1, "invoke-static {v$launched}, $SPEED->started(Ljava/lang/Object;)V")
    // Both the zero and configured branches have reached the logger by this point.
    loop.method.addInstructions(steps[1].index, """
        invoke-static/range {v$timeout .. v${timeout + 1}}, $SPEED->timeout(J)J
        move-result-wide v$timeout
    """)
}
