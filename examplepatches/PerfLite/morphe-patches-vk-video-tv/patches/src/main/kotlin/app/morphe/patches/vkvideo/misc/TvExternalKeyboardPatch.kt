package app.morphe.patches.vkvideo.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO

internal object TvSearchOnKeyDownFingerprint : Fingerprint(
    definingClass = "Lcom/vk/tv/features/search/main/presentation/searchview/TvSearchView\$MainScene\$\$inlined\$onKeyDown\$1;",
    name = "a",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Landroid/view/KeyEvent;")
)

internal object TvSearchBackspaceActionFingerprint : Fingerprint(
    definingClass = "Lcom/vk/tv/features/search/main/presentation/i;"
)

internal object TvSearchEnterActionFingerprint : Fingerprint(
    definingClass = "Lcom/vk/tv/features/search/main/presentation/k;"
)

@Suppress("unused")
val tvExternalKeyboardPatch = bytecodePatch(
    name = "Enable external keyboard in TV search",
    description = "Forwards hardware USB/Bluetooth keyboard characters, Backspace, and Enter to the search input in VK Video TV."
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)

    execute {
        val match = TvSearchOnKeyDownFingerprint.match()
        val classDef = match.classDef
        val onActionField = classDef.fields.first { it.type == "Lkotlin/jvm/functions/Function1;" }

        val hClass = TvSearchBackspaceActionFingerprint.classDef
        val hField = hClass.fields.first { it.type == hClass.type }

        val kClass = TvSearchEnterActionFingerprint.classDef
        val kField = kClass.fields.first { it.type == kClass.type }

        match.method.addInstructionsWithLabels(
            0,
            """
                invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I
                move-result v0
                if-nez v0, :fallback

                invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I
                move-result v0

                # KEYCODE_DEL (67 = 0x43) -> Backspace
                add-int/lit8 v0, v0, -0x43
                if-nez v0, :check_enter
                iget-object v0, p0, ${classDef.type}->${onActionField.name}:Lkotlin/jvm/functions/Function1;
                sget-object p1, ${hClass.type}->${hField.name}:${hClass.type}
                invoke-interface {v0, p1}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0

                :check_enter
                # KEYCODE_ENTER (66 = 0x42, now -1) or KEYCODE_NUMPAD_ENTER (160 = 0xa0, now 93) -> Search
                add-int/lit8 v0, v0, 0x1
                if-nez v0, :check_numpad_enter
                goto :do_enter

                :check_numpad_enter
                add-int/lit8 v0, v0, -0x5e
                if-nez v0, :check_unicode

                :do_enter
                iget-object v0, p0, ${classDef.type}->${onActionField.name}:Lkotlin/jvm/functions/Function1;
                sget-object p1, ${kClass.type}->${kField.name}:${kClass.type}
                invoke-interface {v0, p1}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0

                :check_unicode
                invoke-virtual {p1}, Landroid/view/KeyEvent;->getUnicodeChar()I
                move-result v0
                add-int/lit8 v0, v0, -0x20
                if-ltz v0, :fallback
                add-int/lit8 v0, v0, 0x20
                int-to-char v0, v0
                invoke-static {v0}, Ljava/lang/String;->valueOf(C)Ljava/lang/String;
                move-result-object v0
                new-instance p1, Lcom/vk/tv/features/search/main/presentation/g;
                invoke-direct {p1, v0}, Lcom/vk/tv/features/search/main/presentation/g;-><init>(Ljava/lang/String;)V
                iget-object v0, p0, ${classDef.type}->${onActionField.name}:Lkotlin/jvm/functions/Function1;
                invoke-interface {v0, p1}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0

                :fallback
                nop
            """
        )
    }
}
