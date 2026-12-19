package app.tweakbox.patches.reddit.dock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.tweakbox.patches.reddit.chat.replaceBridge
import app.tweakbox.patches.reddit.settings.COMPOSE
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DOCK = "Lapp/tweakbox/extension/reddit/Dock;"
private const val ICONS = "Lcom/reddit/ui/compose/icons/IconEnum;"

private object DockResources

@Suppress("unused")
val dockPatch = patch(
    name = "Customize navigation bar",
    description = "Adds options to reorder, hide and add tabs in the bottom navigation bar, including Chat.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch)

    execute {
        checkNotNull(DockResources::class.java.getResourceAsStream("/reddit/dock/values/strings.xml")).use { source ->
            readXml(source).use { strings ->
                resourceXml("res/values/strings.xml").use { destination ->
                    strings.elements("string").forEach { destination.root.appendCopy(it) }
                }
            }
        }
        hookTabList()
        wireIcon()
    }
}

/** Hand the finished list to the extension just before Reddit turns it into its immutable list. */
private fun hookTabList() {
    val method = BottomTabListFingerprint.match().method
    val instructions = method.implementation!!.instructions.toList()
    val add = instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL && ((it as ReferenceInstruction).reference as MethodReference).let { call ->
            call.definingClass == "Ljava/util/ArrayList;" && call.name == "add"
        }
    }
    check(add >= 0) { "Missing ArrayList.add in $method" }
    val list = (instructions[add] as FiveRegisterInstruction).registerC
    val finish = (add until instructions.size).first {
        it > add && instructions[it].opcode == Opcode.INVOKE_STATIC &&
            (instructions[it] as FiveRegisterInstruction).let { call -> call.registerCount == 1 && call.registerC == list }
    }
    // The loop's exit branches to the finishing call, so take over that instruction and put Reddit's call after it.
    val reddit = (instructions[finish] as ReferenceInstruction).reference as MethodReference
    // Remember the builder, which holds Reddit's models for the tabs it left out.
    method.addInstruction(0, "invoke-static {p0}, $DOCK->begin(Ljava/lang/Object;)V")
    method.replaceInstruction(finish + 1, "invoke-static {v$list}, $DOCK->arrange(Ljava/util/List;)V")
    method.addInstruction(finish + 2, "invoke-static {v$list}, $reddit")
}

/** Reddit's Icon composable, found by the icon vector type Reddit's icon enum hands out. */
private fun wireIcon() {
    val icons = Fingerprint(definingClass = ICONS, name = "A").match()
    val vector = icons.method.returnType
    val composer = icons.method.parameterTypes.first().toString()
    val icon = Fingerprint(
        parameters = listOf(vector, "Ljava/lang/String;", "L", "J", "Z", composer, "I", "I"),
        returnType = "V",
    ).originalMethod
    replaceBridge(COMPOSE, "renderIcon", 9) {
        """
            move-object v0, p0
            check-cast v0, $vector
            const/4 v1, 0
            const/4 v2, 0
            const-wide/16 v3, 0
            const/4 v5, 0
            move-object v6, p1
            check-cast v6, $composer
            const/16 v7, 0x30
            const/16 v8, 0x1c
            invoke-static/range {v0 .. v8}, $icon
            return-void
        """
    }
}
