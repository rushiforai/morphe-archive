package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.ResourcePatchContext

// Full first campaign ID followed by the eight alternate bytes of the second.
// bundle10fq_v3_RegularModal and bundle5ah_v69_RegularModal
private const val STARTER_OFFER_IDS = "62756e646c65313066715f76335f526567756c61724d6f64616c3561685f7636395f"

internal fun ResourcePatchContext.hidePotterPaidGreetings() {
    // Hogwarts Mystery 7.4.2 (7040200).
    // The first edit bypasses the void queuePurchasableGreetingModal wrapper.
    // The second redirects only tryToDisplay's automatic featured call (the fifth of its five
    // showFeaturedModal calls, unchanged from 7.3.4; the GreetingType values shifted by one).
    // Its trampoline matches the exact 26-byte libc++ string, returns false on a match and
    // otherwise tail-calls the original PLT entry with the original arguments.
    //
    // ARM64: same three padding caves as 7.3.4 (after CRYPTO_memcmp and inside the
    // sha256_block_data_order alignment), so the intra-trampoline branches are unchanged.
    // The IDs move to the zero padding between .eh_frame and .text.
    //
    // x86-64: 7.4.2 has no single cave large enough, so the same instruction sequence is laid
    // out across ten consecutive 15-byte int3 pads after the cocos2d::PUAffector stubs
    // (0x0454c831-0x0454c8de), linked by short jumps. The IDs use the zero padding between
    // .gcc_except_table and .rodata.
    editPotterLibraries(
        arm64 = listOf(
            PotterEdit(0x02cff728, "e20301aa", "c0035fd6"),
            PotterEdit(0x02d06210, "44886b94", "9f8f6794"),
            PotterEdit(
                0x046ea08c,
                "1f2003d5".repeat(13),
                "29004039298d073629a840a93f6900f1c18cff548be1feb06b4124914c6140f86d6140f8" +
                    "6ea141f89f010deb84114efa56000014",
            ),
            PotterEdit(
                0x046ea214,
                "1f2003d5".repeat(11),
                "0181ff544c0140f96d0140f98c010dca9fbd40f24cd140f86dd140f880014dfa4c2141f8" +
                    "6d2141f8fafbff17",
            ),
            PotterEdit(0x046e9224, "00".repeat(20), "80014dfa61000054e0031f2ac0035fd63bfc0314"),
            PotterEdit(0x0231b910, "00".repeat(34), STARTER_OFFER_IDS),
        ),
        x64 = listOf(
            PotterEdit(0x02c6f6d0, "4889f2", "c36690"),
            PotterEdit(0x02c76b7d, "e8ce59ca01", "e8af5c8d01"),
            PotterEdit(0x0454c831, "cc".repeat(11), "f606010f8416fd3c00eb05"),
            PotterEdit(0x0454c841, "cc".repeat(13), "48837e081a0f8504fd3c00eb03"),
            PotterEdit(0x0454c851, "cc".repeat(13), "4c8b4e104c8d153c2125fdeb03"),
            PotterEdit(0x0454c861, "cc".repeat(10), "498b4106493b4206eb06"),
            PotterEdit(0x0454c871, "cc".repeat(12), "0f8410000000493b421aeb04"),
            PotterEdit(0x0454c881, "cc".repeat(14), "0f85c9fc3c00498b01493302eb02"),
            PotterEdit(0x0454c891, "cc".repeat(12), "48c1e0100f85b5fc3c00eb04"),
            PotterEdit(0x0454c8a1, "cc".repeat(10), "498b410d493b420deb06"),
            PotterEdit(0x0454c8b1, "cc".repeat(12), "0f8599fc3c00498b4112eb14"),
            PotterEdit(0x0454c8d1, "cc".repeat(13), "493b42120f8575fc3c0031c0c3"),
            PotterEdit(0x0179e998, "00".repeat(34), STARTER_OFFER_IDS),
        ),
    )
}
