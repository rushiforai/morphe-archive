package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val IMM = "Lapp/voidhack/extension/applemusic/immersive/ImmersivePlayerController;"
private const val SETTINGS = "Lapp/voidhack/extension/applemusic/immersive/ImmersiveSettings;"
private const val VIEW = "Landroid/view/View;"
private const val EVENT = "Landroid/view/MotionEvent;"
private const val ART = "Lcom/apple/android/music/player/PlayerTransitionImageView"
private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val FRAGMENT = "Lcom/apple/android/music/player/fragment/"
private const val SONG = "${FRAGMENT}PlayerSongViewFragment;"
private const val BEHAVIOR = "Lcom/google/android/material/bottomsheet/BottomSheetBehavior;"

private object DeliveredBitmap : Fingerprint(
    definingClass = "$ART\$c;", parameters = listOf(BITMAP), returnType = "V",
    filters = listOf(methodCall(definingClass = "$ART\$b;", parameters = listOf(BITMAP), returnType = "V")),
)

private object ImmersiveSlide : Fingerprint(
    parameters = listOf(VIEW, "F"), returnType = "V", strings = listOf("View.NO_ID"),
    custom = { _, owner -> owner.superclass == BEHAVIOR.dropLast(1) + "\$c;" &&
        owner.instanceFields.any { it.type == "${FRAGMENT}PlayerMainFragment;" } },
)

private object SongPlayerEvents : Fingerprint(
    definingClass = "${FRAGMENT}PlayerSongViewFragment\$PlayerListener;", name = "onEvents",
    filters = listOf(methodCall(name = "getPlaybackState"), methodCall(name = "getPlayWhenReady")),
)

// Both optional patches share one Activity override. The outer method observes taps even
// when Glass handles a control drag. The inner method preserves the native dispatch chain.
internal val playerTouchDispatch = bytecodePatch {
    execute {
        val host = MainActivityCreated.classDef
        check(host.methods.none { it.name == "dispatchTouchEvent" && it.parameterTypes == listOf(EVENT) })
        val inner = host.addHelper("voidhackDispatchPlayerTouch", listOf(EVENT), "Z", 3, body = """
            invoke-super {p0, p1}, ${host.superclass}->dispatchTouchEvent($EVENT)Z
            move-result v0
            return v0
        """)
        host.addHelper("dispatchTouchEvent", listOf(EVENT), "Z", 3, AccessFlags.PUBLIC.value, """
            invoke-direct {p0, p1}, $inner
            move-result v0
            return v0
        """)
    }
}

private val immersiveResources = resourcePatch {
    execute {
        for (dir in listOf("values", "values-ja")) {
            val path = "/applemusic/immersive/$dir/voidhack_immersive_player.xml"
            checkNotNull(DeliveredBitmap::class.java.getResourceAsStream(path)).use { input ->
                document(input).use { source ->
                    document("res/$dir/strings.xml").use { target ->
                        val strings = source.getElementsByTagName("string")
                        for (i in 0 until strings.length) {
                            target.documentElement.appendChild(target.importNode(strings.item(i), true))
                        }
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val immersivePlayerPatch = bytecodePatch(
    name = "Immersive player",
    description = "Expand Now Playing artwork edge to edge, hide system bars and fade controls after inactivity.",
    default = false,
) {
    compatibleWith(appleMusicCompatibility)
    dependsOn(appleMusicLibraryBindings, immersiveResources, playerTouchDispatch)
    execute {
        DeliveredBitmap.method.apply {
            val outer = instructions.withIndex().single { (_, i) ->
                i.opcode == Opcode.IGET_OBJECT && ((i as ReferenceInstruction).reference as FieldReference).type == "$ART;"
            }
            check(instructions.take(outer.index).any { it.opcode == Opcode.INVOKE_SUPER })
            val image = (outer.value as TwoRegisterInstruction).registerA
            addInstruction(outer.index + 1, "invoke-static {v$image, p1}, $IMM->bitmap($VIEW$BITMAP)V")
        }

        // The native body may already be named glassNativeSlide. Its structural fingerprint survives both orders.
        ImmersiveSlide.method.addInstruction(0, "invoke-static/range {p1 .. p2}, $IMM->slide(${VIEW}F)V")
        ImmersiveSlide.classDef.methods.single { it.parameterTypes == listOf(VIEW, "I") && it.returnType == "V" }
            .addInstruction(0, "invoke-static/range {p1 .. p2}, $IMM->state(${VIEW}I)V")
        val behavior = mutableClassDefBy(BEHAVIOR)
        val stateField = behavior.methods.single { it.name == "N" && it.parameterTypes == listOf("I") }
            .instructions.first { it.opcode == Opcode.IGET }.let { (it as ReferenceInstruction).reference as FieldReference }
        val fromView = behavior.methods.single { it.parameterTypes == listOf(VIEW) && it.returnType == BEHAVIOR }
        mutableClassDefBy(IMM).methods.single { it.name == "sheetState" }.addInstructions(0, """
            invoke-static {p0}, $fromView
            move-result-object p0
            iget p0, p0, $stateField
            return p0
        """)

        val song = mutableClassDefBy(SONG)
        for (name in listOf("onResume", "onHiddenChanged")) {
            val method = song.methods.single { it.name == name }
            val index = method.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
            check(index >= 0)
            method.addInstruction(index + 1, "invoke-static/range {p0 .. p0}, $IMM->syncSong(Ljava/lang/Object;)V")
        }
        song.methods.single { it.name == "onDestroyView" }
            .addInstruction(0, "invoke-static/range {p0 .. p0}, $IMM->leave(Ljava/lang/Object;)V")
        song.addHelper("onPause", emptyList(), "V", 1, AccessFlags.PUBLIC.value, """
            invoke-static {p0}, $IMM->leave(Ljava/lang/Object;)V
            invoke-super {p0}, ${song.superclass}->onPause()V
            return-void
        """)
        for (other in listOf("PlayerLyricsViewFragment", "NewPlayerQueueViewFragment")) {
            mutableClassDefBy("$FRAGMENT$other;").methods.single { it.name == "onResume" }
                .addInstruction(0, "invoke-static/range {p0 .. p0}, $IMM->otherResumed(Ljava/lang/Object;)V")
        }
        SongPlayerEvents.method.apply {
            val ready = instructions.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getPlayWhenReady" }
            val mapping = instructions.withIndex().first { (i, insn) -> i > ready &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes == listOf("I", "Z") }
            val result = (instructions[mapping.index + 1] as OneRegisterInstruction).registerA
            val ownerLoad = instructions.take(ready).single { insn -> insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as ReferenceInstruction).reference as FieldReference).type == SONG }
            val owner = (ownerLoad as TwoRegisterInstruction).registerA
            addInstruction(mapping.index + 2, "invoke-static {v$owner, v$result}, $IMM->playback(Ljava/lang/Object;I)V")
        }
        val dispatch = MainActivityCreated.classDef.methods.single { it.name == "dispatchTouchEvent" }
        dispatch.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $IMM->touch(Landroid/app/Activity;$EVENT)Z
            move-result v0
            if-eqz v0, :pass
            return v0
        """, ExternalLabel("pass", dispatch.getInstruction(0)))

        bindSettingsMutableState(SETTINGS)
        LibrarySettingsCreated.method.addInstruction(0,
            "invoke-static/range {p0 .. p0}, Lapp/voidhack/extension/applemusic/library/LibrarySettings;->attach(Ljava/lang/Object;)V")
        LibrarySettingsItems.method.apply {
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.reversed().forEach { (i, insn) ->
                val r = (insn as OneRegisterInstruction).registerA
                addInstructions(i, """
                    invoke-static/range {v$r .. v$r}, $SETTINGS->withPreferences(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$r
                """)
            }
        }
    }
}
