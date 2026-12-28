package app.polishapps.patches.polomarket.navigation

import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.polomarket.shared.CodeWord
import app.polishapps.patches.polomarket.shared.anyImmediate
import app.polishapps.patches.polomarket.shared.editDartLibrary
import app.polishapps.patches.polomarket.shared.replaceCode
import app.polishapps.patches.shared.Constants.COMPATIBILITY_POLOMARKET

@Suppress("unused")
val hideOnlineShopTabPatch = resourcePatch(
    name = "Hide online shop tab",
    description = "Removes the online shop (E-zakupy) from the bottom navigation bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_POLOMARKET)

    execute {
        editDartLibrary {
            // The bar builds its tabs with: tab == DashboardTab.poloCard ? const Gap(...) : TabButton(tab).
            // The gap leaves room for the raised POLOkarta button. The online shop (index 3) gets one as well,
            // which keeps that button in the middle.
            replaceCode(
                "bottom bar tab builder",
                listOf(
                    anyImmediate(0x91400370), // add x16, x27, #<page>, lsl #12
                    anyImmediate(0xf9400210), // ldr x16, [x16, #<offset>] (DashboardTab.poloCard)
                    CodeWord(0x6b10001f), // cmp w0, w16
                    CodeWord(0x540000c1), // b.ne +0x18
                    anyImmediate(0x91400360), // add x0, x27, #<page>, lsl #12
                    anyImmediate(0xf9400000), // ldr x0, [x0, #<offset>] (Gap)
                    CodeWord(0xaa1d03ef), // mov x15, x29
                    CodeWord(0xa8c179fd), // ldp x29, x30, [x15], #0x10
                    CodeWord(0xd65f03c0), // ret
                    CodeWord(0xb840f022), // ldur w2, [x1, #0xf]
                    CodeWord(0x8b1c8042), // add x2, x2, x28, lsl #32
                    CodeWord(0xb840b041), // ldur w1, [x2, #0xb]
                ),
                0xf8407010, // ldur x16, [x0, #0x7] (tab.index)
                0xd341fe10, // lsr x16, x16, #1
                0xf100061f, // cmp x16, #1 (poloCard is 2, eShopping is 3)
            )
        }
    }
}
