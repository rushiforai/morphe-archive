package app.voidhack.patches.applemusic.library

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicLibraryToolsExtension
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

private const val SELECT_FRAGMENT =
    "Lcom/apple/android/music/collection/mediaapi/fragment/SelectPlaylistFragment;"
private const val SELECT_CONTROLLER =
    "Lcom/apple/android/music/collection/mediaapi/controller/SelectPlaylistPageController;"
private const val ENTITY = "Lcom/apple/android/music/mediaapi/models/MediaEntity;"
private const val OBJECT = "Ljava/lang/Object;"
private const val BOOLEAN = "Z"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val VIEW = "Landroid/view/View;"
private const val MENU_ITEM = "Landroid/view/MenuItem;"
private const val BASE_FRAGMENT = "Lcom/apple/android/music/common/BaseActivityFragment;"
private const val HOOK = "Lapp/voidhack/extension/applemusic/playlist/MultiplePlaylistAdd;"

private fun StringReference.value() = string

private fun appString(instruction: Any): String? =
    ((instruction as? ReferenceInstruction)
        ?.reference as? StringReference)?.value()

private fun MutableClass.addMethod(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    body: String,
) {
    val method = ImmutableMethod(
        type,
        name,
        parameters.map { com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, null, null) },
        returnType,
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(registers),
    ).toMutable()
    method.addInstructions(0, body)
    methods.add(method)
}

private fun MutableClass.addMethodWithNativeFallback(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    hookBody: String,
    nativeBody: String,
) {
    val method = ImmutableMethod(
        type,
        name,
        parameters.map { com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, null, null) },
        returnType,
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(registers),
    ).toMutable()
    method.addInstructions(0, nativeBody)
    val nativeEntry = method.instructions.first()
    method.addInstructionsWithLabels(0, hookBody, ExternalLabel("native", nativeEntry))
    methods.add(method)
}

private val multiplePlaylistAddResources = resourcePatch {
    execute {
        val layouts = decode("res/layout/*select_playlist_list_item.xml").filter {
            it == "res/layout/select_playlist_list_item.xml" || it == "res/layout/ep_select_playlist_list_item.xml"
        }
        check(layouts.isNotEmpty()) { "SelectPlaylist row layout was not found" }
        for (path in layouts) {
            document(path).use { layout ->
                val root = layout.documentElement
                val children = (0 until root.childNodes.length)
                    .mapNotNull { root.childNodes.item(it) as? Element }
                    .associateBy { it.getAttribute("android:id").substringAfter('/') }

                // Keep Apple's binding tags, favorite star and artwork intact. The row
                // already supplies the trailing inset and owns clicks and accessibility.
                val checkBox = layout.createElement("com.apple.android.music.common.views.CustomCheckBox")
                checkBox.setAttribute("android:id", "@id/edit_mode_item_check")
                checkBox.setAttribute("android:visibility", "gone")
                checkBox.setAttribute("android:layout_width", "@dimen/addtoplaylist_checkbox_width")
                checkBox.setAttribute("android:layout_height", "wrap_content")
                checkBox.setAttribute("android:button", "@drawable/addtomusic_checkbox")
                checkBox.setAttribute("android:buttonTint", "@color/selector_add_music_icon_color")
                checkBox.setAttribute("android:buttonTintMode", "src_in")
                checkBox.setAttribute("android:background", "@null")
                checkBox.setAttribute("android:clickable", "false")
                checkBox.setAttribute("android:focusable", "false")
                checkBox.setAttribute("android:longClickable", "false")
                checkBox.setAttribute("android:importantForAccessibility", "no")
                checkBox.setAttribute("app:layout_constraintTop_toTopOf", "parent")
                checkBox.setAttribute("app:layout_constraintBottom_toBottomOf", "parent")
                checkBox.setAttribute("app:layout_constraintEnd_toEndOf", "parent")
                root.appendChild(checkBox)

                val collab = children["collab_glyph"]
                collab?.apply {
                    removeAttribute("app:layout_constraintStart_toEndOf")
                    removeAttribute("app:layout_constraintEnd_toEndOf")
                    setAttribute("app:layout_constraintEnd_toStartOf", "@id/edit_mode_item_check")
                    setAttribute("app:layout_goneMarginEnd", "0dp")
                }
                val barrier = layout.createElement("androidx.constraintlayout.widget.Barrier")
                barrier.setAttribute("android:id", "@id/end_barrier")
                barrier.setAttribute("android:layout_width", "wrap_content")
                barrier.setAttribute("android:layout_height", "wrap_content")
                barrier.setAttribute("app:barrierDirection", "start")
                barrier.setAttribute("app:constraint_referenced_ids",
                    if (collab == null) "edit_mode_item_check" else "collab_glyph,edit_mode_item_check")
                root.appendChild(barrier)

                for (id in listOf("title", "subtitle")) {
                    val text = children.getValue(id)
                    text.setAttribute("app:layout_constraintEnd_toStartOf", "@id/end_barrier")
                    text.setAttribute("android:layout_marginEnd", "@dimen/smaller_margin_8")
                    text.setAttribute("app:layout_goneMarginEnd", "0dp")
                    if (id == "title" && !text.hasAttribute("android:ellipsize")) {
                        text.setAttribute("android:ellipsize", "end")
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val multiplePlaylistAddPatch = appleMusicBytecodePatch(
    name = "Add a song to multiple playlists",
    description = "Select multiple playlists in Apple's Add to Playlist screen and add the song to all selected playlists in order.",
    default = false,
) {
    category("Library & Playlists")
    dependsOn(appleMusicLibraryToolsExtension)

    compatibleWith(appleMusicCompatibility)
    dependsOn(multiplePlaylistAddResources)

    execute {
        val fragment = mutableClassDefBy(SELECT_FRAGMENT)
        val select = fragment.methods.single { method ->
            method.parameterTypes == listOf(ENTITY) && method.returnType == "V" &&
                method.instructions.any { appString(it) == "intent_key_fragments_to_pop" }
        }
        val nativeSelectName = "voidhackNativeSelectPlaylist"
        check(fragment.methods.none { it.name == nativeSelectName })
        val originalSelectName = select.name
        select.name = nativeSelectName

        // Keep the native method available for unsupported add flows, folders and the
        // next item in a multi-playlist queue. The extension decides whether a row is
        // handled by the new picker and delegates everything else back here.
        fragment.addMethod(
            originalSelectName,
            listOf(ENTITY),
            "V",
            3,
            """
                invoke-static {p0, p1}, $HOOK->onPlaylistClicked($OBJECT$OBJECT)V
                return-void
            """,
        )

        // DialogHostFragment normally dispatches its check button through this
        // inherited callback. Keep the superclass path for unsupported add flows and
        // consume the button only while our single-song multi-selection is active.
        check(fragment.methods.none {
            it.name == "onOptionsItemSelected" && it.parameterTypes == listOf(MENU_ITEM)
        })
        fragment.addMethodWithNativeFallback(
            "onOptionsItemSelected",
            listOf(MENU_ITEM),
            BOOLEAN,
            3,
            """
                invoke-static {p0, p1}, $HOOK->onPositiveOptionClicked($OBJECT$OBJECT)$BOOLEAN
                move-result v0
                if-eqz v0, :native
                const/4 v0, 0x1
                return v0
            """,
            """
                invoke-super {p0, p1}, $BASE_FRAGMENT->onOptionsItemSelected($MENU_ITEM)$BOOLEAN
                move-result v0
                return v0
            """,
        )

        val onViewCreated = fragment.methods.single {
            it.name == "onViewCreated" && it.parameterTypes == listOf(VIEW, BUNDLE) && it.returnType == "V"
        }
        // All supported builds overwrite p0 with the parent and then the dialog
        // view model. v0 is dead from getParentFragment through the common exit.
        val parentCall = onViewCreated.instructions.indexOfLast {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getParentFragment"
        }
        val reset = onViewCreated.instructions.indexOfLast {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "notifyPositiveOptionEnabled"
        }
        val exits = onViewCreated.instructions.indices.filter {
            onViewCreated.instructions[it].opcode == Opcode.RETURN_VOID
        }
        check(parentCall >= 0 && reset > parentCall && exits.isNotEmpty() && exits.first() > reset) {
            "SelectPlaylist dialog initialization was not found"
        }
        for (exit in exits.asReversed()) {
            // Replace the branch target itself so early jumps also run the hook.
            onViewCreated.replaceInstruction(exit, "invoke-static {v0}, $HOOK->onViewCreated($OBJECT)V")
            onViewCreated.addInstruction(exit + 1, "return-void")
        }
        onViewCreated.addInstruction(parentCall, "move-object v0, p0")
        fragment.methods.single {
            it.name == "onDestroyView" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.addInstruction(0, "invoke-static {p0}, $HOOK->onDestroyView($OBJECT)V")

        // The row binding lambda runs for visible, recycled and searched rows. Updating
        // the indicator here keeps the selection state correct when RecyclerView reuses
        // a row or when the same playlist appears in Recents and All Playlists.
        val controller = mutableClassDefBy(SELECT_CONTROLLER)
        val bind = controller.methods.single { method ->
            method.returnType == "V" && method.parameterTypes.size == 6 &&
                method.parameterTypes[0] == ENTITY && method.parameterTypes[1] == SELECT_CONTROLLER &&
                method.parameterTypes[2] == "Landroidx/lifecycle/MutableLiveData;" &&
                method.parameterTypes.last() == "I" &&
                method.instructions.any {
                    val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                    reference?.name == "getPersistentId"
                }
        }
        check(bind.implementation!!.registerCount > bind.parameterTypes.size)
        val bindingFieldIndex = bind.instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            reference?.type == "Landroidx/databinding/ViewDataBinding;" && reference.name == "a"
        }
        check(bindingFieldIndex >= 0) { "SelectPlaylist row binding field was not found" }
        val bindingRegister = (bind.instructions[bindingFieldIndex] as? TwoRegisterInstruction)
            ?.registerA ?: error("SelectPlaylist row binding register was not found")
        // Use the controller's own fragment, including when different pickers
        // overlap during navigation. v0 is unused before the binding type check.
        val callback = controller.fields.single { it.name == "viewCallback" }
        bind.addInstructions(
            bindingFieldIndex + 1,
            """
                iget-object v0, p1, $SELECT_CONTROLLER->viewCallback:${callback.type}
                invoke-static {v0, p0, v$bindingRegister}, $HOOK->onRowBound($OBJECT$OBJECT$OBJECT)V
            """,
        )

        // SelectPlaylistFragment's add coroutine owns the native save operation. On an
        // intermediate success, start the next selected playlist and return Unit without
        // popping the picker. The final success follows Apple's original pop path.
        val coroutineType = select.instructions.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)
                ?.reference as? MethodReference
        }.firstOrNull { reference ->
            reference.name == "<init>" && reference.parameterTypes.contains(ENTITY) &&
                reference.definingClass.startsWith(SELECT_FRAGMENT.dropLast(1) + "$")
        }?.definingClass ?: error("SelectPlaylist add coroutine was not found")
        val coroutine = mutableClassDefBy(coroutineType)
        val resume = coroutine.methods.single { method ->
            method.name == "invokeSuspend" && method.returnType == OBJECT && method.instructions.any {
                val reference = (it as? ReferenceInstruction)?.reference
                    as? MethodReference
                reference?.name == "popFragmentsInAddToPlaylist"
            }
        }
        val popIndex = resume.instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
                as? MethodReference
            reference?.name == "popFragmentsInAddToPlaylist"
        }
        check(popIndex >= 0) { "SelectPlaylist pop operation was not found" }
        val pop = resume.instructions[popIndex]
        val fragmentRegister = when (pop) {
            is FiveRegisterInstruction -> pop.registerC
            is RegisterRangeInstruction -> pop.startRegister
            else -> error("Unsupported popFragmentsInAddToPlaylist invoke format")
        }
        val booleanValueIndex = resume.instructions.indexOfLast { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
                as? MethodReference
            reference?.definingClass == "Ljava/lang/Boolean;" && reference.name == "booleanValue" &&
                resume.instructions.indexOf(instruction) < popIndex
        }
        check(booleanValueIndex >= 0) { "SelectPlaylist add result was not found" }
        val resultMove = resume.instructions[booleanValueIndex + 1] as? OneRegisterInstruction
        check(resultMove?.opcode == Opcode.MOVE_RESULT) { "SelectPlaylist add result register was not found" }
        val resultRegister = resultMove.registerA
        val branchIndex = (booleanValueIndex + 2 until popIndex).firstOrNull { index ->
            val instruction = resume.instructions[index]
            instruction.opcode == Opcode.IF_EQZ &&
                (instruction as OneRegisterInstruction).registerA == resultRegister
        }
        check(branchIndex != null) { "SelectPlaylist add result branch was not found" }
        // Handle both successful and failed native saves before Apple's existing branch.
        // Intermediate successes are consumed by the extension, while the final success
        // keeps the original pop path and failures leave only unfinished destinations
        // selected for a retry.
        resume.addInstructions(
            branchIndex,
            """
                invoke-static {v$fragmentRegister, v$resultRegister}, $HOOK->onNativeAddResult($OBJECT$BOOLEAN)$BOOLEAN
                move-result v$resultRegister
            """,
        )
    }
}
