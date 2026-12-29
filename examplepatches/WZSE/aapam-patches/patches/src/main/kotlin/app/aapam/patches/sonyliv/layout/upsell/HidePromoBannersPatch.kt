package app.aapam.patches.sonyliv.layout.upsell

import app.aapam.patches.sonyliv.shared.Constants.COMPATIBILITY_SONYLIV
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

@Suppress("unused")
val hidePromoBannersPatch = patch(
    name = "Hide promo banners",
    description = "Hides the CleverTap-driven subscribe/premium promo banners and promo trays on " +
        "the home screen. Content rows and CleverTap pop-ups/overlays are not affected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SONYLIV)

    execute {
        // 6.23.1 support: Force the home-screen getters to return null
        GetCTListRowDataFingerprint.methodOrNull?.returnEarly(null)
        GetCTBannerRowDataFingerprint.methodOrNull?.returnEarly(null)

        // 6.29.11+ support: Force empty banner model so isEmpty flag is set true
        GetCTBannerDataV2Fingerprint.methodOrNull?.let { method ->
            val bannerClass = method.returnType
            method.addInstructions(
                0,
                listOf(
                    BuilderInstruction21c(
                        Opcode.NEW_INSTANCE,
                        0,
                        ImmutableTypeReference(bannerClass),
                    ),
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        1,
                        ImmutableStringReference(""),
                    ),
                    BuilderInstruction35c(
                        Opcode.INVOKE_DIRECT,
                        4,
                        0,
                        1,
                        1,
                        1,
                        0,
                        ImmutableMethodReference(
                            bannerClass,
                            "<init>",
                            listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
                            "V",
                        ),
                    ),
                    BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
            )
        }

        // 6.29.11+ support: Immediately hide the CleverTap list row tray
        PopulateCTListTrayV2Fingerprint.methodOrNull?.let { method ->
            val p0 = method.p0Register
            method.addInstructions(
                0,
                listOf(
                    BuilderInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        1,
                        p0,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            method.definingClass,
                            "h",
                            emptyList(),
                            "V",
                        ),
                    ),
                    BuilderInstruction10x(Opcode.RETURN_VOID),
                ),
            )
        }
    }
}
