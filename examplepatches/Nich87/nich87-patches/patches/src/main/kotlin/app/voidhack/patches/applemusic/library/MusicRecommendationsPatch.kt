package app.voidhack.patches.applemusic.library

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.shared.APPLE_MUSIC_710
import app.voidhack.patches.applemusic.shared.APPLE_MUSIC_710_BETA
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicLibraryBindings
import app.voidhack.patches.applemusic.shared.appleMusicRecommendationsExtension
import app.voidhack.patches.applemusic.shared.settingsStrings
import app.voidhack.patches.applemusic.shared.uses701LibraryBindings
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val SECTION = "Lcom/apple/android/music/library/model/LibrarySections;"
private const val STATE = "Lcom/apple/android/music/library/model/LibraryState;"
private const val LIBRARY = "Lcom/apple/android/music/library3/"
private const val ROW = "Lapp/voidhack/extension/applemusic/recommendations/RecommendationRow;"
private const val OBJECT = "Ljava/lang/Object;"

private object LibrarySectionRow : Fingerprint(
    returnType = "V",
    filters = listOf(methodCall(definingClass = SECTION, name = "getIconResource", returnType = "I")),
    custom = { method, _ -> method.parameterTypes.size == 6 &&
        method.parameterTypes[1] == SECTION && method.parameterTypes[2] == STATE },
)

private object LibraryGrid : Fingerprint(
    name = "invoke",
    parameters = listOf(OBJECT),
    returnType = OBJECT,
    filters = listOf(string("library_tooltip")),
)

private class LibrarySlot(type: String) : Fingerprint(
    definingClass = type,
    name = "invoke",
    parameters = List(3) { OBJECT },
    returnType = OBJECT,
)

internal val libraryPlaybackStrings = settingsStrings("libraryplayback", "strings")

private val libraryRowsPatch = bytecodePatch {
    dependsOn(appleMusicRecommendationsExtension)

    dependsOn(appleMusicLibraryBindings)

    execute {
        val row = LibrarySectionRow.method
        val callback = row.parameterTypes[3]
        val composer = row.parameterTypes[4]
        val fragment = mutableClassDefBy("${LIBRARY}LibraryComposeContentFragment;")
        fragment.methods.single { it.name == "PageContent" && it.parameterTypes.first() == composer }
            .addInstruction(0, "invoke-static/range {p0 .. p0}, $ROW->attach($OBJECT)V")

        // Render a standalone section using Apple's row. Keep it out of the serialized
        // category order, drag indices, download filters and playlist picker.
        val sections = mutableClassDefBy(SECTION)
        check(sections.methods.any { it.name == "<init>" &&
            it.parameterTypes.joinToString("") == "Ljava/lang/String;IIILjava/lang/String;I" })
        val render = ImmutableMethod(SECTION, "voidhackLibraryRow",
            listOf(OBJECT, ROW).map { ImmutableMethodParameter(it, null, null) }, "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
            MutableMethodImplementation(9)).toMutable()
        render.addInstructions(0, """
            if-eqz p1, :done
            new-instance v0, $SECTION
            iget-object v1, p1, $ROW->key:Ljava/lang/String;
            const/4 v2, 0x0
            iget v3, p1, $ROW->title:I
            const/4 v4, -0x1
            move-object v5, v1
            iget v6, p1, $ROW->icon:I
            invoke-direct/range {v0 .. v6}, $SECTION-><init>(Ljava/lang/String;IIILjava/lang/String;I)V
            move-object v1, v0
            const/4 v0, 0x0
            sget-object v2, $STATE->NORMAL:$STATE
            iget-object v3, p1, $ROW->action:$OBJECT
            check-cast v3, $callback
            move-object v4, p0
            check-cast v4, $composer
            const/4 v5, 0x0
            invoke-static/range {v0 .. v5}, $row
            :done
            return-void
        """)
        sections.methods.add(render)

        // LazyVerticalGrid overlays siblings in the same item. Give each enabled row
        // a full span and include it in Apple's count of headers before editable items.
        val grid = LibraryGrid.method
        val code = grid.instructions
        val key = code.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "library_tooltip"
        }
        fun methodAt(index: Int) = (code[index] as ReferenceInstruction).reference as MethodReference
        fun callAt(index: Int) = code[index] as FiveRegisterInstruction
        val register = (key + 1..key + 2).first { code[it] is FiveRegisterInstruction }
        val add = callAt(register)
        val wrapper = methodAt(key - 1)
        val count = methodAt(key - 12)
        val increment = methodAt(key - 9)
        val state = methodAt(register + 1)
        check(wrapper.name == "<init>" && wrapper.parameterTypes.joinToString("") == "ILjava/lang/Object;Z")
        check(count.returnType == "I" && increment.parameterTypes == listOf("I") &&
            increment.definingClass == count.definingClass && state.name == "getValue")
        check(methodAt(register).parameterTypes[3] == wrapper.definingClass)
        val slot = methodAt(key - 4).definingClass
        val content = mutableClassDefBy(ROW)
        content.interfaces.add(mutableClassDefBy(slot).interfaces.single())
        val invoke = ImmutableMethod(ROW, "invoke", List(3) { ImmutableMethodParameter(OBJECT, null, null) },
            OBJECT, AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(4)).toMutable()
        invoke.addInstructions(0, """
            invoke-static {p2, p0}, $render
            sget-object p0, Lkotlin/Unit;->a:Lkotlin/Unit;
            return-object p0
        """)
        content.methods.add(invoke)

        val item = "v${add.registerD}"
        val lambda = "v${add.registerF}"
        val flags = "v${add.registerG}"
        val headers = "v${callAt(key - 12).registerC}"
        val addItem = methodAt(register)
        fun gridRow(name: String, group: Int) = """
            sget-object $item, $ROW->$name:$ROW
            if-eqz $item, :skip_$name
            new-instance $lambda, ${wrapper.definingClass}
            const $flags, $group
            invoke-direct {$lambda, $flags, $item, v${callAt(key - 1).registerF}}, $wrapper
            const/4 $flags, 0x4
            const-string $item, "voidhack_$name"
            invoke-static {v${add.registerC}, $item, v${add.registerE}, $lambda, $flags}, $addItem
            invoke-interface {$headers}, $count
            move-result $item
            add-int/lit8 $item, $item, 0x1
            invoke-interface {$headers, $item}, $increment
            :skip_$name
        """
        grid.addInstructionsWithLabels(register + 1, """
            invoke-interface {v${callAt(register + 1).registerC}}, $state
            move-result-object $item
            sget-object $lambda, $STATE->NORMAL:$STATE
            if-ne $item, $lambda, :done
            ${gridRow("recommendations", 0x7014ff01)}
            ${gridRow("history", 0x7014ff02)}
        """, ExternalLabel("done", code[register + 1]))

        // Apple uses a separate LazyColumn when a subscription is unavailable.
        val guest = when {
            packageMetadata.versionName == APPLE_MUSIC_710 -> "Lvlb;"
            packageMetadata.versionName == APPLE_MUSIC_710_BETA -> "Lklb;"
            uses701LibraryBindings(packageMetadata.versionName) -> "${LIBRARY}g1;"
            else -> "${LIBRARY}Z0;"
        }
        // The guest lambda only captures the upsell text, so read state from its fragment.
        val guestSlot = LibrarySlot(guest).method
        guestSlot.addInstructionsWithLabels(0, """
            invoke-static {}, $ROW->fragment()$OBJECT
            move-result-object v0
            if-eqz v0, :skip
            check-cast v0, ${fragment.type}
            invoke-virtual {v0}, ${fragment.type}->getCurrentLibraryState()$STATE
            move-result-object v0
            sget-object v1, $STATE->NORMAL:$STATE
            if-ne v0, v1, :skip
            move-object/from16 v0, p2
            sget-object v1, $ROW->recommendations:$ROW
            invoke-static {v0, v1}, $render
            sget-object v1, $ROW->history:$ROW
            invoke-static {v0, v1}, $render
        """, ExternalLabel("skip", guestSlot.instructions.first()))
    }
}

@Suppress("unused")
val musicRecommendationsPatch = appleMusicBytecodePatch(
    name = "Music recommendations",
    description = "Adds a Library section with Apple Music songs picked from listening history, favorite genres and related artists.",
    default = false,
) {
    category("Library & Playlists")
    dependsOn(appleMusicRecommendationsExtension)

    dependsOn(libraryRowsPatch, libraryPlaybackStrings, settingsStrings("recommendations", "strings"))
    compatibleWith(appleMusicCompatibility)
}

@Suppress("unused")
val playbackHistoryPatch = appleMusicBytecodePatch(
    name = "Playback history",
    description = "Adds a Library section for browsing and playing recently played Apple Music tracks.",
    default = false,
) {
    category("Library & Playlists")
    dependsOn(appleMusicRecommendationsExtension)

    dependsOn(libraryRowsPatch, libraryPlaybackStrings, settingsStrings("history", "strings"))
    compatibleWith(appleMusicCompatibility)
}
