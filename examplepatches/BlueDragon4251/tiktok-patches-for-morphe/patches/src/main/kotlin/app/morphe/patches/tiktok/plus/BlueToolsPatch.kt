@file:Suppress("unused")

package app.morphe.patches.tiktok.plus

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tiktok.feedfilter.FollowFeedListGetItemsFingerprint
import app.morphe.patches.tiktok.interaction.seen.PlayerProgressFingerprint
import app.morphe.patches.tiktok.misc.extension.MainActivityOnCreateFingerprint
import app.morphe.patches.tiktok.misc.extension.StoreRegionInitTaskRunFingerprint
import app.morphe.patches.tiktok.misc.settings.settingsPatch
import app.morphe.patches.tiktok.misc.translation.commentCellBindingPatch
import app.morphe.patches.tiktok.shared.discovery.TikTokFingerprint
import app.morphe.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val TOOLS = "Lapp/morphe/extension/tiktok/plus/BlueTools;"
private const val SOCIAL = "Lapp/morphe/extension/tiktok/plus/social/SocialTools;"
private const val ACCOUNT = "Lcom/ss/android/ugc/aweme/IAccountUserService;"
private const val PANEL = "Lcom/ss/android/ugc/aweme/feed/panel/BaseListFragmentPanel;"
private const val CONTACT = "Lcom/ss/android/ugc/aweme/im/contacts/api/model/IMContact;"
private const val SHARE_MODEL = "Lcom/ss/android/ugc/aweme/internalshare/impl/viewmodel/SharePanelViewModel;"
private const val FEED = "Lcom/ss/android/ugc/aweme/feed/model/FeedItemList;"
private val toolsLoad = TikTokFingerprint(definingClass = TOOLS, name = "load", returnType = "V", parameters = emptyList())
private val provider = TikTokFingerprint(
    name = "LJFF", returnType = ACCOUNT, parameters = emptyList(),
    custom = { m, c -> AccessFlags.STATIC.isSet(m.accessFlags) && AccessFlags.PUBLIC.isSet(m.accessFlags) &&
        AccessFlags.PUBLIC.isSet(c.accessFlags) && m.implementation != null },
)
private val accountBridge = TikTokFingerprint(
    definingClass = TOOLS, name = "nativeAccount", returnType = "Ljava/lang/Object;", parameters = emptyList(),
)
private val toolsPatch = bytecodePatch {
    dependsOn(settingsPatch)
    execute {
        val service = provider.method
        accountBridge.method.addInstructions(
            0,
            """
                invoke-static {}, ${service.definingClass}->${service.name}()$ACCOUNT
                move-result-object v0
                return-object v0
            """,
        )
        MainActivityOnCreateFingerprint.method.addInstruction(
            0, "invoke-static/range {p0 .. p0}, $TOOLS->boot(Landroid/content/Context;)V",
        )
        StoreRegionInitTaskRunFingerprint.method.addInstruction(
            0, "invoke-static/range {p1 .. p1}, $TOOLS->boot(Landroid/content/Context;)V",
        )
    }
}

private val playerToolsPatch = bytecodePatch {
    dependsOn(toolsPatch)
    execute {
        PlayerProgressFingerprint.method.addInstruction(
            0, "invoke-static/range {p1 .. p5}, $TOOLS->progress(Ljava/lang/String;JJ)V",
        )
        for (hook in listOf(
            TikTokFingerprint(definingClass = PANEL, name = "onResume", returnType = "V", parameters = emptyList()),
            TikTokFingerprint(definingClass = PANEL, name = "onViewCreated", returnType = "V",
                parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")),
        )) {
            val method = hook.method
            method.addInstruction(0, if (method.name == "onResume")
                "invoke-static/range {p0 .. p0}, $TOOLS->panel(Ljava/lang/Object;)V"
            else
                "invoke-static/range {p0 .. p1}, $TOOLS->panelCreated(Ljava/lang/Object;Landroid/view/View;)V"
            )
        }
    }
}

private val seriesBindingPatch = bytecodePatch {
    dependsOn(playerToolsPatch)
    execute {
        val feed = TikTokFingerprint(
            definingClass = FEED, name = "getItems", returnType = "Ljava/util/List;", parameters = emptyList(),
        )
        for (method in listOf(feed.method, FollowFeedListGetItemsFingerprint.method)) {
            val returns = method.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            if (returns.isEmpty()) throw PatchException("Part finder: no list return in $method")
            for ((index, instruction) in returns.asReversed()) {
                val r = (instruction as OneRegisterInstruction).registerA
                method.addInstruction(index, "invoke-static/range {v$r .. v$r}, $TOOLS->batch(Ljava/lang/Object;)V")
            }
        }
    }
}

private val shareBindingPatch = bytecodePatch {
    dependsOn(playerToolsPatch)
    execute {
        TikTokFingerprint(
            definingClass = CONTACT, name = "setShareSuccess", returnType = "V", parameters = listOf("Z"),
        ).method.addInstruction(0, "invoke-static/range {p0 .. p1}, $SOCIAL->shareResult(Ljava/lang/Object;Z)V")

        // The two supported versions have different class and method names but identical binding shapes.
        val direct = listOf(CONTACT, SHARE_MODEL)
        val indexed = listOf("I", CONTACT, SHARE_MODEL)
        var bindings = 0
        classDefForEach { owner ->
            if (!owner.type.startsWith("LX/") || owner.superclass?.contains("ViewHolder") != true &&
                owner.superclass?.contains("Cell") != true) return@classDefForEach
            for (method in owner.methods) {
                if (method.returnType != "V" || method.implementation == null || method.name.startsWith("<") ||
                    AccessFlags.STATIC.isSet(method.accessFlags)) continue
                val params = method.parameterTypes.map { it.toString() }
                val call = when {
                    params.take(5) == listOf(CONTACT, "I", "Z", "Z", SHARE_MODEL) ->
                        "invoke-static/range {p0 .. p5}, $SOCIAL->bindDetailed(Ljava/lang/Object;Ljava/lang/Object;IZZLjava/lang/Object;)V"
                    params == direct -> "invoke-static/range {p0 .. p2}, $SOCIAL->bindContact(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
                    params == indexed -> "invoke-static/range {p0 .. p3}, $SOCIAL->bindIndexed(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)V"
                    else -> continue
                }
                mutableClassDefBy(owner).findMutableMethodOf(method).addInstruction(0, call)
                bindings++
            }
        }
        if (bindings == 0) throw PatchException("Smart share history: no native recipient bindings")
    }
}

val smartShareHistoryPatch = bytecodePatch(
    name = "Smart share history",
    description = "Shows locally confirmed previous sends for the current video and recipient.",
    default = false,
) {
    dependsOn(shareBindingPatch)
    compatibleWith(*AppCompatibilities.tiktok4643())
    execute {
        toolsLoad.method.addInstruction(0, "invoke-static {}, $TOOLS->installShare()V")
    }
}

val inVideoSearchPatch = bytecodePatch(
    name = "In-video search",
    description = "Finds words in available timed subtitles and seeks to the selected line.",
    default = false,
) {
    dependsOn(playerToolsPatch)
    compatibleWith(*AppCompatibilities.tiktok4643())
    execute {
        toolsLoad.method.addInstruction(0, "invoke-static {}, $TOOLS->installSearch()V")
    }
}

val accountGuardPatch = bytecodePatch(
    name = "Account guard",
    description = "Shows the active identity and asks for a second tap on recognized social actions.",
    default = false,
) {
    dependsOn(shareBindingPatch)
    compatibleWith(*AppCompatibilities.tiktok4643())
    execute {
        toolsLoad.method.addInstruction(0, "invoke-static {}, $TOOLS->installGuard()V")
    }
}

val automaticPartFinderPatch = bytecodePatch(
    name = "Automatic part finder",
    description = "Finds numbered parts by the same creator among loaded posts.",
    default = false,
) {
    dependsOn(seriesBindingPatch)
    compatibleWith(*AppCompatibilities.tiktok4643())
    execute {
        toolsLoad.method.addInstruction(0, "invoke-static {}, $TOOLS->installSeries()V")
    }
}

val commentUpdateTrackerPatch = bytecodePatch(
    name = "Comment update tracker",
    description = "Marks new visible comments and replies since the last visit and saves discussion bookmarks.",
    default = false,
) {
    dependsOn(toolsPatch, commentCellBindingPatch)
    compatibleWith(*AppCompatibilities.tiktok4643())
    execute {
        toolsLoad.method.addInstruction(0, "invoke-static {}, $TOOLS->installComments()V")
    }
}

val interactiveThemeEditorPatch = bytecodePatch(
    name = "Interactive theme editor",
    description = "Picks visible elements to edit colors, contrast, opacity and corners with importable theme rules.",
    default = false,
) {
    dependsOn(toolsPatch)
    compatibleWith(*AppCompatibilities.tiktok4643())
    execute {
        toolsLoad.method.addInstruction(0, "invoke-static {}, $TOOLS->installEditor()V")
    }
}
