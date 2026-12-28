package app.polishapps.patches.polomarket.home

import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.polomarket.shared.CodeWord
import app.polishapps.patches.polomarket.shared.editDartLibrary
import app.polishapps.patches.polomarket.shared.replaceCode
import app.polishapps.patches.shared.Constants.COMPATIBILITY_POLOMARKET

@Suppress("unused")
val hidePopupsPatch = resourcePatch(
    name = "Hide popups",
    description = "Stops the popups that the server shows at startup, on chosen screens and after chosen actions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_POLOMARKET)

    execute {
        editDartLibrary {
            // PopupsCubit._canPresent(popup), which every downloaded popup has to pass:
            // if (popup.isDismissible) return true; ...
            replaceCode(
                "popup filter",
                listOf(
                    CodeWord(0xa9bf79fd), // stp x29, x30, [x15, #-0x10]!
                    CodeWord(0xaa0f03fd), // mov x29, x15
                    CodeWord(0xd10061ef), // sub x15, x15, #0x18
                    CodeWord(0xaa0103e0), // mov x0, x1
                    CodeWord(0xf81f83a1), // stur x1, [x29, #-0x8]
                    CodeWord(0xf9402750), // ldr x16, [x26, #0x48]
                    CodeWord(0xeb1001ff), // cmp x15, x16
                    CodeWord(0x54000009, 0xff00001f), // b.ls <stack overflow>
                    CodeWord(0xb8423001), // ldur w1, [x0, #0x23]
                    CodeWord(0x8b1c8021), // add x1, x1, x28, lsl #32
                    CodeWord(0x372000a1), // tbnz w1, #4, +0x14
                    CodeWord(0x910082c0), // add x0, x22, #0x20 (true)
                    CodeWord(0xaa1d03ef), // mov x15, x29
                    CodeWord(0xa8c179fd), // ldp x29, x30, [x15], #0x10
                    CodeWord(0xd65f03c0), // ret
                    CodeWord(0xb841f001), // ldur w1, [x0, #0x1f]
                ),
                0x9100c2c0, // add x0, x22, #0x30 (false)
                0xd65f03c0, // ret
            )
        }
    }
}
