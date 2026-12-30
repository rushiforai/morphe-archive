package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.links

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.openLinkFingerprint
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/links/WikiPages;"

private const val FAILED_METHOD =
    "failed(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z"

private const val LOADED_METHOD = "loaded(Ljava/lang/Object;Ljava/lang/String;)V"

private const val OPENS_NEW_WIKI_METHOD =
    "opensNewWiki(Landroid/content/Context;Ljava/lang/String;)Z"

@Suppress("unused")
val wikiPagesPatch = bytecodePatch(
    name = "Open new wiki pages in the browser",
    description = "Opens a subreddit's wiki page in the browser when Sync cannot load it, as " +
            "with pages that are only on Reddit's new wiki, instead of saying Error loading " +
            "wiki. Links to the new wiki open there too, and every wiki page offers the new one.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$FAILED_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$OPENS_NEW_WIKI_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$LOADED_METHOD",
        )

        // A wiki link on sh.reddit.com points at the new wiki, so it goes to the browser before
        // Sync opens the old page in its sheet. Every caller discards the answer, so returning
        // is what consumes the tap.
        openLinkFingerprint.method.addInstructionsWithLabels(
            0,
            """
            invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->$OPENS_NEW_WIKI_METHOD
            move-result v0
            if-eqz v0, :sync_up_not_new_wiki
            const/4 v0, 0x0
            return v0
            """,
            ExternalLabel("sync_up_not_new_wiki", openLinkFingerprint.method.getInstruction(0)),
        )

        val sheet = wikiErrorFingerprint.classDef

        // What the sheet was opened with is read through the base sheet's accessor, which the
        // sheet's own subreddit and page getters both begin by calling.
        val shownWith = sheet.methods.firstNotNullOfOrNull { method ->
            if (method.returnType != "Ljava/lang/String;" || method.parameterTypes.isNotEmpty()) {
                return@firstNotNullOfOrNull null
            }
            val first = method.implementation?.instructions?.firstOrNull() ?: return@firstNotNullOfOrNull null
            if (first.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
            first.getReference<MethodReference>()?.takeIf {
                it.definingClass != sheet.type && it.returnType == "Ljava/lang/String;" &&
                    it.parameterTypes.isEmpty()
            }
        } ?: throw PatchException("The wiki sheet's address could not be found")

        // Once the page is drawn, a chip above it for the same page on the new wiki. Sync has
        // finished with the page's text by the return, so its register carries the link.
        sheet.methods.first {
            it.name == "onResponse" && it.parameterTypes.singleOrNull() == "Ljava/lang/Object;"
        }.let { method ->
            val returns = method.implementation!!.instructions.indexOfLast {
                it.opcode == Opcode.RETURN_VOID
            }
            if (returns < 0 || method.implementation!!.registerCount != 2) {
                throw PatchException("The wiki sheet's answer is not where it was")
            }
            mutableClassDefBy(sheet.type).methods.first {
                it.name == method.name && it.parameterTypes == method.parameterTypes
            }.addInstructions(
                returns,
                """
                invoke-virtual { p0 }, $shownWith
                move-result-object p1
                invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->$LOADED_METHOD
                """,
            )
        }

        wikiErrorFingerprint.method.apply {
            // Sync's own way out closes the sheet: the last call before the return.
            val close = instructions.last { it.opcode == Opcode.INVOKE_VIRTUAL }
                .getReference<MethodReference>()!!
            if (close.returnType != "V" || close.parameterTypes.isNotEmpty()) {
                throw PatchException("The wiki sheet no longer closes itself on an error")
            }

            val registers = implementation!!.registerCount
            // One local, then the sheet and the error.
            if (registers - 2 < 1 || registers > 16) {
                throw PatchException("The wiki sheet's error has no room for a call")
            }
            addInstructionsWithLabels(
                0,
                """
                invoke-virtual { p0 }, $shownWith
                move-result-object v0
                invoke-static { p0, p1, v0 }, $EXTENSION_CLASS_DESCRIPTOR->$FAILED_METHOD
                move-result v0
                if-eqz v0, :sync
                invoke-virtual { p0 }, $close
                return-void
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }
    }
}
