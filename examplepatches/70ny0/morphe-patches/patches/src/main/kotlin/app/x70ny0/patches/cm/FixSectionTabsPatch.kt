package app.x70ny0.patches.cm

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// The server menu config gives the Multimedia sub-tabs (Vídeos, Podcast, Fotogalerias, ...) the
// id "0", so every tab shares the same id. Tapping a tab then compares equal to the already
// selected "0" and does nothing. When a menu channel's id is empty or "0", use its link as the
// tab id instead, so every tab is unique and tapping it loads its own section.
private const val USE_CASE = "Lcom/mobinteg/medialivre/cmjornal/ui/screens/home/GetFeedLinkSectionTabsUseCase;"
private const val TAB_ITEM = "Ldm/h;"

@Suppress("unused")
val fixSectionTabsPatch = patch(
    name = "Fix section tabs",
    description = "Gives menu tabs without an id a unique id from their link, so tapping a tab " +
        "opens its section.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CM)

    execute {
        method(
            USE_CASE,
            "buildConfigTabs",
            "Ljava/util/List;",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Ljava/util/List;",
            "Lcom/mobinteg/medialivre/domain/models/menu/MenuChannelModel;",
            "Ljava/lang/String;",
        ).apply {
            val index = indexOfOnly("new TopicsTabItem") {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == TAB_ITEM
            }
            addInstructions(
                index,
                """
                    invoke-static {v1}, Lgp/g0;->r0(Ljava/lang/CharSequence;)Z
                    move-result v4
                    if-nez v4, :fallback
                    const-string v4, "0"
                    invoke-virtual {v4, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v4
                    if-eqz v4, :id_ready
                    :fallback
                    move-object v1, v3
                    :id_ready
                """.trimIndent(),
            )
        }
    }
}
