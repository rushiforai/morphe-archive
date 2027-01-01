package app.voidhack.patches.applemusic.lyrics

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicLyricsExtension
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOOK = "Lapp/voidhack/extension/applemusic/lyrics/LyricsFrameRate;"
private const val HOST = "Lapp/voidhack/extension/applemusic/lyrics/LyricsFrameRate\$Host;"
private const val RECYCLER = "Landroidx/recyclerview/widget/RecyclerView;"
private const val POPUP = "Landroid/widget/PopupWindow;"

@Suppress("unused")
val lyricsFrameRatePatch = appleMusicBytecodePatch(
    name = "Lyrics frame rate limit",
    description = "Caps syllable-synced lyrics at 60 or 90 fps and line-synced lyrics at 60 fps. Off by default in Lyrics settings.",
    default = false,
) {
    category("Lyrics")
    dependsOn(appleMusicLyricsExtension)

    compatibleWith(appleMusicCompatibility)
    dependsOn(lyricsSettingsPatch)

    execute {
        enableLyricsFeature("frameRateLimit")
        val fragment = mutableClassDefBy(LYRICS_FRAGMENT)
        val karaoke = InlinePronunciation.classDef
        val timedAdapter = checkNotNull(karaoke.superclass)
        val recycler = fragment.methods.single {
            it.name == "getRecyclerView" && it.parameterTypes.isEmpty() && it.returnType == RECYCLER
        }
        val adapter = classDefBy(RECYCLER).methods.single { it.name == "getAdapter" && it.parameterTypes.isEmpty() }
        val popup = fragment.fields.single { it.type == POPUP }
        val activity = fragment.methods.flatMap { method ->
            method.implementation?.instructions.orEmpty().mapNotNull {
                (it as? ReferenceInstruction)?.reference as? MethodReference
            }
        }.filter { it.name == "getActivity" && it.definingClass.startsWith("Landroidx/fragment/app/") }
            .distinct().single()

        // Scroll sync may have already wrapped these two lifecycle callbacks.
        val hidden = fragment.methods.singleOrNull { it.name == "voidhackNativeOnHiddenChanged" }
            ?: fragment.methods.single { it.name == "onHiddenChanged" }
        val resume = fragment.methods.singleOrNull { it.name == "voidhackNativeOnResume" }
            ?: fragment.methods.single { it.name == "onResume" }
        // The native lyrics fragment checks the player sheet state against STATE_EXPANDED (3).
        val sheetState = hidden.instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }.filter { it.parameterTypes == listOf("I") && it.returnType == "Z" }.distinct().single()

        fragment.interfaces.add(HOST)
        // Static lyrics use a different adapter even if the last timed song is still cached.
        fragment.addBridge("lyricsFrameRateLimit", listOf("I"), "I", 4, """
            invoke-virtual {p0}, $LYRICS_FRAGMENT->isHidden()Z
            move-result v0
            if-nez v0, :no
            const/4 v0, 0x3
            invoke-virtual {p0, v0}, $sheetState
            move-result v0
            if-eqz v0, :no
            iget-object v0, p0, $popup
            if-eqz v0, :adapter
            invoke-virtual {v0}, $POPUP->isShowing()Z
            move-result v0
            if-nez v0, :no
            :adapter
            invoke-virtual {p0}, $recycler
            move-result-object v0
            invoke-virtual {v0}, $adapter
            move-result-object v0
            instance-of v1, v0, ${karaoke.type}
            if-eqz v1, :line
            return p1
            :line
            instance-of v1, v0, $timedAdapter
            if-eqz v1, :no
            const/16 v0, 0x3c
            return v0
            :no
            const/4 v0, 0x0
            return v0
        """)
        fragment.addBridge("voidhackSyncLyricsFrameRate", emptyList(), "V", 3, """
            invoke-static {p0}, $HOOK->stop($HOST)V
            invoke-virtual {p0}, $LYRICS_FRAGMENT->isResumed()Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $LYRICS_FRAGMENT->isHidden()Z
            move-result v0
            if-nez v0, :done
            invoke-virtual {p0}, $activity
            move-result-object v0
            invoke-virtual {p0}, $recycler
            move-result-object v1
            invoke-static {p0, v0, v1}, $HOOK->start(${HOST}Landroid/app/Activity;Landroid/view/ViewGroup;)V
            :done
            return-void
        """)
        for (callback in listOf(resume, hidden)) {
            callback.addInstruction(0, "invoke-virtual/range {p0 .. p0}, $LYRICS_FRAGMENT->voidhackSyncLyricsFrameRate()V")
        }
        for (name in listOf("onPause", "onDestroyView")) {
            fragment.methods.single { it.name == name && it.parameterTypes.isEmpty() }
                .addInstruction(0, "invoke-static/range {p0 .. p0}, $HOOK->stop($HOST)V")
        }
    }
}
