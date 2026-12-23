package io.github.jordanwoodson.patches.rumble.feed

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_INTERFACE
import io.github.jordanwoodson.patches.rumble.shared.composableFingerprint
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.rumble.shared.singleMethod
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.compose.parameters
import io.github.jordanwoodson.patches.shared.replaceInstruction
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val VIEW_MODEL = "Lcom/rumble/battles/feed/presentation/feedlist/FeedListViewModel;"
private const val CARD = "lurkVideoCard"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"

@Suppress("unused")
val myFeedListPatch = bytecodePatch(
    name = "My Feed list view",
    description = "Can show My Feed as a list of small thumbnails with the titles beside them.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        // My Feed draws each video with MyFeedVideoCard, on phones and on wide screens, and that calls VideoView, the
        // big card. A channel's videos and the other lists with Rumble's list button call VideoCompactView instead
        // while the list is picked. Both are common views that take the video and what a tap, More and the video
        // coming into view do, so the card can call either.
        val card = composableFingerprint("com.rumble.battles.feed.presentation.feedlist.MyFeedVideoCard").single("MyFeedVideoCard")
        val big = composableFingerprint("com.rumble.battles.feed.presentation.views.VideoView").single("VideoView").originalMethod
        val compact = composableFingerprint("com.rumble.battles.feed.presentation.views.VideoCompactView")
            .single("VideoCompactView").originalMethod

        // VideoView(modifier, modifier, video, .., .., player, Z, Z, channel tap, more, seen, tap, F0, F1, F1, .., Z, Z,
        // Integer, F1, Integer, test tag, color, composer, changed x3, default)
        val from = big.parameters()
        // VideoCompactView(modifier, video, Z, Z, style, tap, more, seen, .., Z, Z, F1, test tag, F, F, composer,
        // changed x2, default)
        val to = compact.parameters()
        val modifier = from[0]
        val video = from[2]
        val composer = from.getOrNull(23)
        val tag = from.getOrNull(21)
        val shape = from.size == 28 && from[1] == modifier && from.slice(8..14) ==
            listOf(FUNCTION0, FUNCTION1, FUNCTION1, FUNCTION1, FUNCTION0, FUNCTION1, FUNCTION1) &&
            from[22] == "J" && from.drop(24) == listOf("I", "I", "I", "I") &&
            to.size == 19 && to.take(4) == listOf(modifier, video, "Z", "Z") &&
            to.slice(5..7) == listOf(FUNCTION1, FUNCTION1, FUNCTION1) &&
            to.drop(9) == listOf("Z", "Z", FUNCTION1, tag, "F", "F", composer, "I", "I", "I")
        if (!shape) throw RUMBLE.error("the video cards take other arguments: $from and $to")

        // The two calls differ too much for the registers around them, so the card calls a method with VideoView's own
        // parameters that passes them on to one or the other. The color takes two registers, which moves what follows.
        mutableClassDefBy(card.classDef).methods.add(
            ImmutableMethod(
                card.classDef.type,
                CARD,
                from.map { ImmutableMethodParameter(it, null, null) },
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(19 + 29),
            ).toMutable().apply {
                // Bits of VideoView's default mask: an argument the list needs that the card left out. Never so in
                // 3.26.0; the big card stays then.
                val needed = listOf(0, 2, 9, 10, 11, 21).sumOf { 1 shl it }
                // What the list leaves to VideoCompactView: all but the modifier, video, three functions and test tag.
                val defaults = (0..14).filterNot { it in listOf(0, 1, 5, 6, 7, 12) }.sumOf { 1 shl it }
                addInstructions(
                    0,
                    """
                        invoke-static {}, $RUMBLE_INTERFACE->myFeedList()Z
                        move-result v0
                        if-eqz v0, :card
                        move/from16 v0, p28
                        const v1, $needed
                        and-int/2addr v0, v1
                        if-nez v0, :card
                        move-object/from16 v0, p0
                        move-object/from16 v1, p2
                        const/4 v2, 0x0
                        const/4 v3, 0x0
                        const/4 v4, 0x0
                        move-object/from16 v5, p11
                        move-object/from16 v6, p9
                        move-object/from16 v7, p10
                        const/4 v8, 0x0
                        const/4 v9, 0x0
                        const/4 v10, 0x0
                        const/4 v11, 0x0
                        move-object/from16 v12, p21
                        const/4 v13, 0x0
                        const/4 v14, 0x0
                        move-object/from16 v15, p24
                        const/16 v16, 0x0
                        const/16 v17, 0x0
                        const/16 v18, $defaults
                        invoke-static/range { v0 .. v18 }, $compact
                        return-void
                        :card
                        invoke-static/range { p0 .. p28 }, $big
                        return-void
                    """,
                )
            },
        )
        val calls = card.method.implementation!!.instructions.withIndex().filter { (_, instruction) ->
            (instruction as? ReferenceInstruction)?.reference.let { it is MethodReference && it.toString() == big.toString() }
        }
        val call = calls.singleOrNull()?.takeIf { it.value.opcode == Opcode.INVOKE_STATIC_RANGE }
            ?: throw RUMBLE.error("expected My Feed's card to call VideoView once, found ${calls.size} calls")
        val first = (call.value as Instruction3rc).startRegister
        card.method.replaceInstruction(
            call.index,
            "invoke-static/range { v$first .. v${first + 28} }, ${card.classDef.type}->$CARD(${from.joinToString("")})V",
        )
        Locators.record("rumble.my_feed_list.card", "${card.classDef.type}->$CARD(${from.joinToString("")})V")

        // The list has no player, so no preview may start in it: the view models of the other lists ignore the video in
        // view while the list is picked. This one keeps it in a field and starts its player from there.
        mutableClassDefBy(VIEW_MODEL).singleMethod("My Feed's video in view") { method ->
            val code = method.implementation?.instructions?.toList().orEmpty()
            method.returnType == "V" && method.parameterTypes.size == 1 && code.size < 12 &&
                code.any { it.opcode == Opcode.INSTANCE_OF && ((it as ReferenceInstruction).reference as TypeReference).type == video } &&
                code.any { it.opcode == Opcode.IPUT_OBJECT } && code.none { it.opcode.name.startsWith("invoke") }
        }.apply {
            Locators.record("rumble.my_feed_list.in_view", this)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $RUMBLE_INTERFACE->myFeedList()Z
                    move-result v0
                    if-eqz v0, :cards
                    return-void
                """,
                ExternalLabel("cards", getInstruction(0)),
            )
        }

        rumbleSettings.add(
            SwitchSetting(
                "my_feed_list",
                "My Feed as a list",
                "Small thumbnails with the titles beside them, as Rumble's other lists can show. Previews don't play there.",
                Section.INTERFACE,
                default = false,
                restart = true,
            ),
        )
    }
}
