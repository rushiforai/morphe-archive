package io.github.slyakotdev.patches.tunein.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

// Arbitrary overflow-menu item id ("SH") for the home-screen shortcut entry. Kept
// within const/16 range: the patcher's smali snippet parser rejects const/32.
private const val ADD_SHORTCUT_ITEM_ID = 0x5348

@Suppress("unused")
val stationShortcutsPatch = patch(
    name = "Station home shortcuts",
    description = "Adds an \"Add to Home screen\" entry to the Now Playing overflow menu that pins " +
        "a home-screen shortcut with the station's artwork icon; tapping it opens TuneIn already " +
        "tuned to that station.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    extendWith("extensions/extension.mpe")

    execute {
        // Hook 1: add the menu entry just before the popup is shown, when a station
        // (primary audio guide id) is loaded. The menu is the popup's menu field.
        NowPlayingMenuShowPopupFingerprint.matchOrNull()?.let { showMatch ->
            val showMethod = showMatch.method
            val instructions = showMethod.implementation!!.instructions.toList()
            val showIndex = instructions.indices.firstOrNull { index ->
                instructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
                    (instructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Lt/M;->show()V"
            } ?: -1
            check(showIndex >= 0) { "Could not locate popup show() call in showPopup" }

            showMethod.addInstructions(
                showIndex,
                """
                    iget-object t0, p1, Lt/M;->b:Landroidx/appcompat/view/menu/e;
                    iget-object t1, p0, LUs/D;->l:Ldk/a;
                    if-eqz t1, :skip_add_shortcut
                    invoke-interface {t1}, Ldk/a;->getPrimaryAudioGuideId()Ljava/lang/String;
                    move-result-object t1
                    if-eqz t1, :skip_add_shortcut
                    invoke-virtual {t1}, Ljava/lang/String;->isEmpty()Z
                    move-result t1
                    if-nez t1, :skip_add_shortcut
                    const/4 t3, 0x0
                    const/16 t2, $ADD_SHORTCUT_ITEM_ID
                    const-string t1, "Add to Home screen"
                    invoke-interface {t0, t3, t2, t3, t1}, Landroid/view/Menu;->add(IIILjava/lang/CharSequence;)Landroid/view/MenuItem;
                    :skip_add_shortcut
                    nop
                """,
            )
        }

        // Hook 2: handle the new menu item by pinning a home-screen shortcut whose
        // intent VIEWs tunein://tune/<guideId> on HomeActivity (its deep-link handler
        // tunes and plays the station on cold and warm start).
        NowPlayingMenuClickFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                const/16 t0, $ADD_SHORTCUT_ITEM_ID
                if-ne p1, t0, :orig_start
                iget-object t0, p0, LUs/D;->l:Ldk/a;
                if-eqz t0, :pin_return_true
                invoke-interface {t0}, Ldk/a;->getPrimaryAudioGuideId()Ljava/lang/String;
                move-result-object t2
                if-eqz t2, :pin_return_true
                invoke-interface {t0}, Ldk/a;->getPrimaryAudioTitle()Ljava/lang/String;
                move-result-object t3
                invoke-interface {t0}, Ldk/a;->getPrimaryAudioArtworkUrl()Ljava/lang/String;
                move-result-object t4
                iget-object t0, p0, LUs/D;->a:Landroidx/fragment/app/FragmentActivity;
                invoke-static {t0, t2, t3, t4}, Lio/github/slyakotdev/extension/tunein/StationShortcutHelper;->pinShortcut(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                :pin_return_true
                const/4 t0, 0x1
                return t0
            """,
            ExternalLabel("orig_start", 0),
        )

        // 43.0.1: Lew7.f(MenuItem) builds the overflow popup inline when its toolbar
        // button is tapped. Add the item right after the popup menu is inflated; the
        // helper attaches the click listener, so no click hook is needed.
        NowPlayingMenuPopupFingerprint43.matchOrNull()?.let { popupMatch ->
            val popupMethod = popupMatch.method
            val instructions = popupMethod.implementation!!.instructions.toList()
            val inflateIndex = instructions.indices.singleOrNull { index ->
                (instructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Lhua;->inflate(ILandroid/view/Menu;)V"
            }
            checkNotNull(inflateIndex) { "Could not locate the popup inflation in 43 Now Playing" }
            val menuRegister =
                (instructions[inflateIndex] as FiveRegisterInstruction).registerE

            // The presenter (Lmw7;) holds the activity and the audio session.
            val presenterIndex = (inflateIndex downTo 0).firstOrNull { index ->
                (instructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Lew7;->v:Lmw7;"
            }
            checkNotNull(presenterIndex) { "Could not locate the presenter in 43 Now Playing" }
            val presenterRegister =
                (instructions[presenterIndex] as TwoRegisterInstruction).registerA

            popupMethod.addInstructions(
                inflateIndex + 1,
                """
                    iget-object t0, v$presenterRegister, Lmw7;->l:Lua0;
                    if-eqz t0, :skip_add_shortcut43
                    iget-object t0, t0, Lua0;->a:Ljava/lang/Object;
                    check-cast t0, Lcom/tunein/player/model/AudioStatus;
                    if-eqz t0, :skip_add_shortcut43
                    iget-object t0, t0, Lcom/tunein/player/model/AudioStatus;->e:Lcom/tunein/player/model/AudioMetadata;
                    if-eqz t0, :skip_add_shortcut43
                    iget-object t1, t0, Lcom/tunein/player/model/AudioMetadata;->a:Ljava/lang/String;
                    iget-object t2, t0, Lcom/tunein/player/model/AudioMetadata;->b:Ljava/lang/String;
                    iget-object t3, t0, Lcom/tunein/player/model/AudioMetadata;->d:Ljava/lang/String;
                    iget-object t0, v$presenterRegister, Lmw7;->a:Landroidx/fragment/app/FragmentActivity;
                    invoke-static {v$menuRegister, t0, t1, t2, t3}, Lio/github/slyakotdev/extension/tunein/StationShortcutHelper;->addMenuItem(Landroid/view/Menu;Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                    :skip_add_shortcut43
                    nop
                """,
            )
        }
    }
}
