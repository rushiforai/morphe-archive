package app.southstar21.patches.youtubemusic.layout.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.southstar21.patches.youtubemusic.misc.extension.markYouTubeMusicPatchIncluded
import app.southstar21.patches.youtubemusic.misc.extension.requireGmsCoreSupport
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.patches.youtubemusic.misc.litho.ElementEncodeFingerprint
import app.southstar21.patches.youtubemusic.misc.litho.youTubeMusicComponentFilterPatch
import app.southstar21.patches.youtubemusic.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/player/PlayerTweaksPatch;"
private const val BUTTONS_CLASS =
    "Lapp/southstar21/extension/youtubemusic/player/ButtonOrder;"
private const val FADE_CLASS =
    "Lapp/southstar21/extension/youtubemusic/player/PlayerFade;"

@Suppress("unused")
val youTubeMusicPlayerTweaksPatch = bytecodePatch(
    name = "Player tweaks",
    description = "Adds player options to the southstar21 Patches menu in the top bar: the buttons under the " +
        "song with only their icons, without dislike or in your own order, hiding or resizing the album art in the player and the mini player, " +
        "a thicker seek bar with bigger or bold times under it, fading songs in and out, the player staying open when you start " +
        "a mix from it, and " +
        "seeking from the mini player. " +
        "Requires Morphe Patches with GmsCore support, applied together in Expert mode.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    // The component filter hides the dislike button.
    dependsOn(youTubeMusicSharedExtensionPatch, youTubeMusicComponentFilterPatch)

    execute {
        // The times' text size, once YouTube Music has set up the paint.
        TimeBarTextPaintFingerprint.method.apply {
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                .asReversed().forEach { index ->
                    addInstructions(
                        index,
                        "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->timeTextPaint(Landroid/graphics/Paint;)V",
                    )
                }
        }

        // The seek bar's thickness. In its newer style the bar itself grows while dragged, between
        // two heights its setup hands to an animator: both go through the extension, which leaves
        // them alone in the plain style, where they're the round handle's sizes instead.
        val heights = TimeBarHeightsFingerprint.method
        val grows = heights.instructions.first { it.opcode == Opcode.IGET_BOOLEAN }
            .let { (it as ReferenceInstruction).reference }
        heights.apply {
            val index = instructions.indexOfFirst { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                instruction.opcode == Opcode.INVOKE_DIRECT && reference?.name == "<init>" &&
                    reference.parameterTypes.size == 4
            }
            val init = getInstruction<Instruction35c>(index)
            val resting = init.registerE
            val dragging = init.registerF
            addInstructions(
                index,
                """
                    invoke-static { p0, v$resting }, $EXTENSION_CLASS->seekBarResting(Landroid/view/View;I)I
                    move-result v$resting
                    invoke-static { p0, v$dragging }, $EXTENSION_CLASS->seekBarDragging(Landroid/view/View;I)I
                    move-result v$dragging
                """,
            )
        }
        // In the plain style the bar is laid out 2 dp high (twice the density) in onMeasure.
        TimeBarMeasureFingerprint.method.apply {
            val index = instructions.indexOfFirst { it.opcode == Opcode.FLOAT_TO_INT }
            if (index < 0 || instructions[index - 1].opcode != Opcode.ADD_FLOAT_2ADDR) {
                throw PatchException("Couldn't find the plain seek bar's height")
            }
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            addInstructions(
                index + 1,
                """
                    invoke-static { p0, v$register }, $EXTENSION_CLASS->seekBarPlain(Landroid/view/View;I)I
                    move-result v$register
                """,
            )
        }
        // Bridges: whether the bar is in its newer style, and setting it up again (the setup and
        // the step after it, as the player's controls do when its style changes).
        val heightsReference = "$TIME_BAR->${heights.name}()V"
        val after = mutableClassDefBy(
            "Lcom/google/android/apps/youtube/music/watchpage/MusicPlaybackControls;",
        ).methods.firstNotNullOfOrNull { method ->
            val list = method.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
            val at = list.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == TIME_BAR && ref.name == heights.name && ref.parameterTypes.isEmpty()
                } == true
            }
            if (at < 0 || at + 1 >= list.size) return@firstNotNullOfOrNull null
            ((list[at + 1] as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { it.definingClass == TIME_BAR && it.parameterTypes.isEmpty() }
        } ?: throw PatchException("Couldn't find the seek bar's setup")
        fun timeBarBridge(name: String, parameters: List<String>, returnType: String, body: String) = Fingerprint(
            definingClass = EXTENSION_CLASS,
            name = name,
            returnType = returnType,
            parameters = parameters,
        ).method.addInstructions(0, body)
        timeBarBridge(
            "seekBarGrows",
            listOf("Landroid/view/View;"),
            "Z",
            """
                check-cast p0, $TIME_BAR
                iget-boolean p0, p0, $grows
                return p0
            """,
        )
        timeBarBridge(
            "seekBarSetUp",
            listOf("Landroid/view/View;"),
            "V",
            """
                check-cast p0, $TIME_BAR
                invoke-virtual { p0 }, $heightsReference
                invoke-virtual { p0 }, $TIME_BAR->${after.name}()V
                return-void
            """,
        )

        // Every player state change asks the extension first; it may keep the player open.
        PlayerStateFingerprint.method.apply {
            val first = implementation!!.instructions.first()
            addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->allowPlayerState(Ljava/lang/Object;)Z
                    move-result v0
                    if-nez v0, :allowed
                    return-void
                """,
                ExternalLabel("allowed", first),
            )
        }

        // Touches on the main layout, to notice taps on the buttons under the song, and to
        // seek with a drag along the mini player's progress line (those touches the extension
        // keeps: the layout reports them handled without passing them on).
        WatchWhileLayoutTouchFingerprint.method.apply {
            val first = implementation!!.instructions.first()
            addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->onPlayerTouch(Landroid/view/MotionEvent;)Z
                    move-result v0
                    if-eqz v0, :pass
                    return v0
                """,
                ExternalLabel("pass", first),
            )
        }

        // The labels of the buttons under the song: every text a Litho text component builds
        // goes through the extension, with the component's context set just before.
        var textCalls = 0
        mutableClassDefBy(TextComponentFingerprint.originalClassDef).methods.forEach { method ->
            val calls = method.instructions.withIndex().filter { (_, instruction) ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    ref != null && ref.returnType == "Ljava/lang/CharSequence;" && ref.parameterTypes.size >= 10
            }.map { it.index }
            calls.asReversed().forEach { index ->
                val call = method.instructions[index]
                val moveResult = method.instructions.getOrNull(index + 1)
                if (moveResult?.opcode != Opcode.MOVE_RESULT_OBJECT) return@forEach
                val context = when (call) {
                    is RegisterRangeInstruction -> call.startRegister
                    is Instruction35c -> call.registerC
                    else -> return@forEach
                }
                val text = (moveResult as OneRegisterInstruction).registerA
                method.addInstructions(
                    index + 2,
                    """
                        invoke-static/range { v$text .. v$text }, $EXTENSION_CLASS->lithoText(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                        move-result-object v$text
                    """,
                )
                method.addInstructions(
                    index,
                    "invoke-static/range { v$context .. v$context }, $EXTENSION_CLASS->lithoTextContext(Ljava/lang/Object;)V",
                )
                textCalls++
            }
        }
        if (textCalls == 0) throw PatchException("Couldn't find where Litho texts are built")

        // The buttons' layout from the server: the extension leaves out the labels' style (their
        // margin) and the buttons' minimum width, and gives the like button's animation the
        // other icons' size. The style's getters are obfuscated, but read in a fixed order: a
        // check then its size, for the flex basis, the width, the height, the maximum width and
        // height, then the minimum width.
        LayoutStyleFingerprint.method.apply {
            val getters = instructions.mapNotNull { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                    ?.takeIf { instruction.opcode == Opcode.INVOKE_INTERFACE && it.parameterTypes.isEmpty() }
            }.distinctBy { it.name }
            val sizeType = getters.firstOrNull { it.returnType.startsWith("L") }?.returnType
            val sizes = getters.zipWithNext().filter { (check, size) ->
                check.returnType == "Z" && size.returnType == sizeType
            }
            // Without the expected layout, the labels still go and the buttons keep their sizes.
            val names = if (sizes.size >= 6) {
                listOf(sizes[1].first, sizes[1].second, sizes[2].first, sizes[2].second, sizes[5].first)
                    .joinToString(",") { it.name }
            } else {
                ""
            }
            Fingerprint(
                definingClass = EXTENSION_CLASS,
                name = "layoutStyleGetters",
                returnType = "Ljava/lang/String;",
                parameters = listOf(),
            ).method.addInstructions(
                0,
                """
                    const-string v0, "$names"
                    return-object v0
                """,
            )

            // The button order sets a moved button's start and end margins once its style is
            // applied: through the node the style is applied to, and its method setting a margin
            // in dp at an edge (the one of its two (int, float) methods that calls its own
            // (int, int) one).
            val nodeHolder = parameterTypes[4].toString()
            val nodeGetter = classDefBy(nodeHolder).methods.single {
                it.parameterTypes.isEmpty() && it.returnType.startsWith("L") &&
                    it.returnType != "Ljava/lang/Object;"
            }
            val nodeType = nodeGetter.returnType
            val marginDp = classDefBy(nodeType).methods.single { method ->
                method.parameterTypes.map { it.toString() } == listOf("I", "F") && method.returnType == "V" &&
                    method.implementation?.instructions?.any {
                        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                        ref != null && ref.definingClass == nodeType &&
                            ref.parameterTypes.map { type -> type.toString() } == listOf("I", "I")
                    } == true
            }
            Fingerprint(
                definingClass = BUTTONS_CLASS,
                name = "margin",
                returnType = "V",
                parameters = listOf("Ljava/lang/Object;", "I", "F"),
            ).method.addInstructions(
                0,
                """
                    check-cast p0, $nodeHolder
                    invoke-interface { p0 }, $nodeGetter
                    move-result-object p0
                    invoke-virtual { p0, p1, p2 }, $marginDp
                    return-void
                """,
            )
            val end = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (end < 0) throw PatchException("Couldn't find where the layout style is done")
            // Jumps to the return land on the new first instruction.
            replaceInstruction(end, "invoke-static { }, $BUTTONS_CLASS->styled()V")
            addInstruction(end + 1, "return-void")

            val first = implementation!!.instructions.first()
            addInstructions(
                0,
                """
                    invoke-static/range { p2 .. p2 }, $EXTENSION_CLASS->lithoTextContext(Ljava/lang/Object;)V
                    invoke-static/range { p4 .. p5 }, $EXTENSION_CLASS->layoutStyle(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p4
                    if-nez p4, :apply
                    return-void
                """,
                ExternalLabel("apply", first),
            )
        }

        // The buttons' order: as Elements converts the bar's children, each one it reads by index
        // goes through the extension, which may hand it another child's index. The slot the
        // result goes in doesn't change, so the bar shows them in the extension's order.
        ChildrenConverterFingerprint.method.apply {
            val elementType = parameterTypes[2].toString()
            val element = classDefBy(elementType)
            val count = element.methods.single { it.parameterTypes.isEmpty() && it.returnType == "I" }
            val childAt = element.methods.single {
                it.parameterTypes.map { type -> type.toString() } == listOf("I") && it.returnType == elementType
            }
            val index = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_INTERFACE &&
                    ((it as ReferenceInstruction).reference as MethodReference).name == childAt.name &&
                    (it.reference as MethodReference).definingClass == elementType
            }
            if (index < 0) throw PatchException("Couldn't find where children are read")
            val call = instructions[index] as Instruction35c
            if (call.registerC > 15 || call.registerD > 15) throw PatchException("Unexpected registers for children")
            // Once it's read, the index goes back to the slot's, so the child is converted as the
            // one in that slot.
            val result = instructions[index + 1]
            if (result.opcode != Opcode.MOVE_RESULT_OBJECT ||
                (result as OneRegisterInstruction).registerA in listOf(call.registerC, call.registerD)
            ) {
                throw PatchException("Unexpected read of children")
            }
            addInstructions(
                index + 2,
                """
                    invoke-static { v${call.registerC}, v${call.registerD} }, $BUTTONS_CLASS->slotIndex(Ljava/lang/Object;I)I
                    move-result v${call.registerD}
                """,
            )
            addInstructions(
                index,
                """
                    invoke-static { v${call.registerC}, v${call.registerD} }, $BUTTONS_CLASS->childIndex(Ljava/lang/Object;I)I
                    move-result v${call.registerD}
                """,
            )
            addInstructions(
                0,
                "invoke-static/range { p2 .. p3 }, $BUTTONS_CLASS->prepare(Ljava/lang/Object;Ljava/lang/Object;)V",
            )

            // The step converting each child: notes which slot a bar button is converted for.
            val convert = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .firstOrNull {
                    it.definingClass == definingClass && it.parameterTypes.size == 8 &&
                        it.parameterTypes[2].toString() == elementType
                } ?: throw PatchException("Couldn't find the child conversion")
            mutableClassDefBy(definingClass).methods.single {
                it.name == convert.name && it.parameterTypes == convert.parameterTypes
            }.addInstructions(0, "invoke-static/range { p3 .. p3 }, $BUTTONS_CLASS->converting(Ljava/lang/Object;)V")

            // Bridges for the extension to read an element's children and their data.
            val encode = ElementEncodeFingerprint.method
            fun bridge(name: String, parameters: List<String>, returnType: String, body: String) = Fingerprint(
                definingClass = BUTTONS_CLASS,
                name = name,
                returnType = returnType,
                parameters = parameters,
            ).method.addInstructions(0, body)
            bridge(
                "childCount",
                listOf("Ljava/lang/Object;"),
                "I",
                """
                    check-cast p0, $elementType
                    invoke-interface { p0 }, $count
                    move-result p0
                    return p0
                """,
            )
            bridge(
                "child",
                listOf("Ljava/lang/Object;", "I"),
                "Ljava/lang/Object;",
                """
                    check-cast p0, $elementType
                    invoke-interface { p0, p1 }, $childAt
                    move-result-object p0
                    return-object p0
                """,
            )
            bridge(
                "bytes",
                listOf("Ljava/lang/Object;"),
                "[B",
                """
                    check-cast p0, ${encode.definingClass}
                    invoke-virtual { p0 }, $encode
                    move-result-object p0
                    return-object p0
                """,
            )
        }

        // The fades: the volume the audio output gives its track, scaled by the extension.
        AudioSinkVolumeFingerprint.method.apply {
            val index = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                    reference.definingClass == "Landroid/media/AudioTrack;" && reference.name == "setVolume"
                } == true
            }
            val call = instructions[index] as Instruction35c
            if (call.registerC > 15 || call.registerD > 15) throw PatchException("Unexpected registers for the volume")
            addInstructions(
                index,
                """
                    invoke-static { v${call.registerC}, v${call.registerD} }, $FADE_CLASS->volume(Landroid/media/AudioTrack;F)F
                    move-result v${call.registerD}
                """,
            )
        }

        markYouTubeMusicPatchIncluded(EXTENSION_CLASS)
    }

    // Stops the build without Morphe Patches' GmsCore support (see requireGmsCoreSupport).
    finalize {
        requireGmsCoreSupport()
    }
}
