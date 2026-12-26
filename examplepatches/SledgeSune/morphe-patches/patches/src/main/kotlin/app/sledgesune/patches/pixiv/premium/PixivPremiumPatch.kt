// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.patches.pixiv.premium

import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

val pixivPremiumPatch: BytecodePatch = bytecodePatch(
    name = "Pixiv Premium Features",
    description = "Emulates Premium in the app. New tag and artist mutes are saved per account " +
        "on this device and do not sync to other devices.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXIV)
    dependsOn(muteNoticePatch)

    extendWith("extensions/pixiv.mpe")

    execute {
        // Both premium getters do nothing but read the isPremium field, whose name R8 keeps, so the
        // field finds them even when the method letter changes (m0 in 6.203.0, n0 in 6.207.0).
        fun Method.readsPremiumFlag(): Boolean =
            returnType == "Z" && parameterTypes.isEmpty() &&
                implementation?.instructions?.any { instruction ->
                    (instruction as? ReferenceInstruction)?.reference.let {
                        it is FieldReference && it.name == "isPremium"
                    }
                } == true

        val oauthUserClass = mutableClassDefBy("Ljp/pxv/android/domain/auth/entity/OAuthUser;")
        val isPremiumMethod = oauthUserClass.methods.first { it.readsPremiumFlag() }
        isPremiumMethod.addInstructions(
            1,
            """
            const/4 v0, 0x1
            return v0
            """.trimIndent()
        )

        val profileApiClass = mutableClassDefBy("Ljp/pxv/android/data/userstate/remote/dto/ProfileApiModel;")
        val profileIsPremiumMethod = profileApiClass.methods.first { it.readsPremiumFlag() }
        profileIsPremiumMethod.addInstructions(
            1,
            """
            const/4 v0, 0x1
            return v0
            """.trimIndent()
        )

        // Constructor tail in 6.203.0: (..., isPremium: Z, isUsingCustomProfileImage: Z, Badge);
        // p20 is isPremium, p21 is the profile-image flag.
        val domainProfileClass = mutableClassDefByOrNull("Ljp/pxv/android/domain/commonentity/PixivProfile;")
        domainProfileClass?.let { cls ->
            val ctor = cls.methods.firstOrNull { it.name == "<init>" && it.parameterTypes.size == 22 }
            ctor?.addInstructions(
                1,
                "const/16 p20, 0x1"
            )
        }

        patchLocalMutes()
    }
}
