package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.sort

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/sort/CommentSorts;"

private const val LABEL_METHOD = "label(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"

private const val KEY_METHOD = "sheetKey(Ljava/lang/String;)Ljava/lang/String;"

private const val CHOSEN_METHOD = "chosen(Ljava/lang/String;)Ljava/lang/String;"

private const val STRING = "Ljava/lang/String;"

@Suppress("unused")
val commentSortLabelsPatch = bytecodePatch(
    name = "Name the comment sort a thread is in",
    description = "Names the sort a thread's comments are actually in, and marks the sort the " +
            "post suggests, where Sync showed Top for a thread in Best and put (suggested) on " +
            "whichever sort was picked.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$LABEL_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$KEY_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$CHOSEN_METHOD",
        )

        // The toolbar: the whole decision is answered here, with Sync's own write of the result.
        // The fragment's toolbar field keeps its ButterKnife name, and both it and the call that
        // writes into it are read off the method rather than written down.
        toolbarSortFingerprint.method.apply {
            val all = instructions.toList()
            val toolbar = all.first {
                it.opcode == Opcode.IGET_OBJECT &&
                    it.getReference<FieldReference>()?.definingClass == COMMENTS_FRAGMENT
            }.getReference<FieldReference>()!!
            val writes = all.first {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    it.getReference<MethodReference>()?.let { called ->
                        called.definingClass == toolbar.type &&
                            called.parameterTypes.map { type -> type.toString() } == listOf(STRING)
                    } == true
            }.getReference<MethodReference>()!!
            val registers = implementation!!.registerCount
            // An instance method: `this` then the two strings, at the top of the frame.
            val self = registers - 3
            if (self < 2) throw PatchException("The toolbar's sort has no room for its answer")
            addInstructionsWithLabels(
                0,
                """
                iget-object v0, v$self, $toolbar
                if-eqz v0, :sync_own
                invoke-static { v${self + 1}, v${self + 2} }, $EXTENSION_CLASS_DESCRIPTOR->$LABEL_METHOD
                move-result-object v1
                invoke-virtual { v0, v1 }, $writes
                return-void
                """,
                ExternalLabel("sync_own", getInstruction(0)),
            )
        }

        // The sheet is opened with the sort to select, and where the reader's sort defers and
        // nothing is suggested Sync passes "top". Reddit sorts that by its default, Best.
        sortMenuFingerprint.method.apply {
            val all = instructions.toList()
            val guess = all.indices.firstOrNull { at ->
                all[at].opcode == Opcode.CONST_STRING &&
                    all[at].getReference<StringReference>()?.string == "top" &&
                    (at + 1 until minOf(at + 6, all.size)).any {
                        all[it].opcode == Opcode.CONST_CLASS
                    }
            } ?: throw PatchException("The sort menu no longer guesses Top")
            val into = getInstruction<OneRegisterInstruction>(guess).registerA
            replaceInstruction(guess, "const-string v$into, \"best\"")
        }

        val entries = sortSheetEntriesFingerprint.method
        val sheet = mutableClassDefBy(entries.definingClass)

        // What the sheet is opened with, made the sheet's own spelling: Reddit's `confidence` is
        // the sheet's `best`, and a post suggesting it otherwise has nothing selected.
        sheet.methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Landroid/os/Bundle;" &&
                it.parameterTypes.size == 2 && it.parameterTypes[1].toString() == STRING
        }.apply {
            val sort = implementation!!.registerCount - 1
            addInstructions(
                0,
                """
                invoke-static { v$sort }, $EXTENSION_CLASS_DESCRIPTOR->$KEY_METHOD
                move-result-object v$sort
                """,
            )
        }

        // A tap: the sheet hands back the entry's words as the sort, " (suggested) " and all, so
        // the words are read off the entry and the suffix taken away before they go anywhere.
        sheet.methods.single {
            it.name == "r0" && it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString().endsWith("\$h;")
        }.apply {
            val words = instructions.indexOfFirst {
                it.opcode == Opcode.IGET_OBJECT &&
                    it.getReference<FieldReference>()?.type == STRING
            }
            if (words < 0) throw PatchException("The sort sheet no longer reads the entry's words")
            val into = getInstruction<TwoRegisterInstruction>(words).registerA
            addInstructions(
                words + 1,
                """
                invoke-static { v$into }, $EXTENSION_CLASS_DESCRIPTOR->$CHOSEN_METHOD
                move-result-object v$into
                """,
            )
        }

        // The entries: each compares the sort it is opened with twice, once to choose whether
        // to write " (suggested) " into its words and once to choose whether it is selected. The
        // first of those is answered with what the post suggests instead. A read is the words'
        // where the words are finished being built before the entry is.
        sheet.methods.single { it.name == entries.name && it.parameters.isEmpty() }.apply {
            // Sync writes " (suggested) " where every sort beside it is capitalised and the
            // setting it stands for is called Suggested, so it is written the same way.
            val suffix = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    it.getReference<StringReference>()?.string == " (suggested) "
            }
            val suffixInto = getInstruction<OneRegisterInstruction>(suffix).registerA
            replaceInstruction(suffix, "const-string v$suffixInto, \" (Suggested)\"")

            val all = instructions.toList()
            val post = all.first {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    it.getReference<MethodReference>()?.parameterTypes?.isEmpty() == true &&
                    it.getReference<MethodReference>()?.returnType?.startsWith("Lxa/") == true
            }.getReference<MethodReference>()!!
            val suggestion = all.first {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    it.getReference<MethodReference>()?.definingClass == post.returnType &&
                    it.getReference<MethodReference>()?.returnType == STRING
            }.getReference<MethodReference>()!!
            val self = implementation!!.registerCount - 1

            fun isRead(at: Int) = all[at].opcode == Opcode.IGET_OBJECT &&
                all[at].getReference<FieldReference>()?.let {
                    it.definingClass == sheet.type && it.type == STRING
                } == true
            fun finishesWords(at: Int) = all[at].getReference<MethodReference>()?.let {
                it.definingClass == "Ljava/lang/StringBuilder;" && it.name == "toString"
            } == true
            fun buildsEntry(at: Int) = all[at].opcode == Opcode.INVOKE_DIRECT &&
                all[at].getReference<MethodReference>()?.name == "<init>" &&
                all[at].getReference<MethodReference>()?.definingClass?.endsWith("\$h;") == true

            val wordsReads = all.indices.filter { at ->
                isRead(at) && run {
                    val words = (at + 1 until all.size).firstOrNull { finishesWords(it) }
                    val entry = (at + 1 until all.size).firstOrNull { buildsEntry(it) }
                    words != null && entry != null && words < entry
                }
            }
            if (wordsReads.size < 6) {
                throw PatchException("The sort sheet's entries are not built the way they were")
            }
            // Last first, so the indices of the earlier ones stay where they were.
            wordsReads.reversed().forEach { at ->
                val into = getInstruction<TwoRegisterInstruction>(at).registerA
                replaceInstruction(at, "invoke-virtual { v$self }, $post")
                addInstructions(
                    at + 1,
                    """
                    move-result-object v$into
                    invoke-virtual { v$into }, $suggestion
                    move-result-object v$into
                    invoke-static { v$into }, $EXTENSION_CLASS_DESCRIPTOR->$KEY_METHOD
                    move-result-object v$into
                    """,
                )
            }
        }
    }
}
