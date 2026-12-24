package app.x70ny0.patches.record

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.indexOfLast
import app.x70ny0.patches.shared.method
import app.x70ny0.patches.shared.returnTrue
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// Record (4.5.13) keeps the subscription in a local Realm profile:
//   ProfileCofina.isPremium()  true when a publication 5 subscription has not expired
//   DbOps.getCofinaProfile()   the profile, or null when nobody logged in (a fresh install)
//
// The live article API returns the complete TextParts body to anonymous clients (only the UI
// checks canSeeContent and the paywall views), so the unlock is purely local: the profile is
// always premium and exists even with no account. The profile token stays null, so the app
// still treats the SSO login as absent, and the e-paper path falls back to its anonymous
// NO_SSO_LOGIN_ token URL.
private const val PROFILE = "Lcom/mobinteg/record/models/ProfileCofina;"
private const val DB_OPS = "Lcom/mobinteg/record/storage/DbOps;"

@Suppress("unused")
val localProfilePatch = patch(
    name = "Local profile",
    description = "Runs the app with a local profile on the device, opens the full article text and lets the e-paper edition open.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RECORD)

    execute {
        // Every profile reports a premium subscription and counts as the app's own Cofina profile.
        returnTrue(PROFILE, "isPremium")
        returnTrue(PROFILE, "isCofina")

        // A profile with no subscriptions still reports one active far-future subscription, so
        // the profile, subscription and account views show an active subscriber.
        method(PROFILE, "getUserSubscriptions", "Lio/realm/RealmList;").addInstructions(
            0,
            """
                iget-object v0, p0, $PROFILE->UserSubscriptions:Lio/realm/RealmList;
                if-eqz v0, :make
                invoke-virtual {v0}, Lio/realm/RealmList;->size()I
                move-result p0
                if-eqz p0, :make
                return-object v0
                :make
                new-instance v0, Lcom/mobinteg/record/models/UserSubscriptions;
                invoke-direct {v0}, Lcom/mobinteg/record/models/UserSubscriptions;-><init>()V
                const/4 p0, 0x5
                invoke-virtual {v0, p0}, Lcom/mobinteg/record/models/UserSubscriptions;->setPublicationID(I)V
                const-string p0, "/Date(4070908800000)/"
                invoke-virtual {v0, p0}, Lcom/mobinteg/record/models/UserSubscriptions;->setDte_End(Ljava/lang/String;)V
                new-instance p0, Lio/realm/RealmList;
                invoke-direct {p0}, Lio/realm/RealmList;-><init>()V
                invoke-virtual {p0, v0}, Lio/realm/RealmList;->add(Ljava/lang/Object;)Z
                return-object p0
            """.trimIndent(),
        )

        // getCofinaProfile() returns a standalone profile when Realm has none. Its token stays
        // null, so the app still sees no SSO login.
        method(DB_OPS, "getCofinaProfile", PROFILE).apply {
            val index = indexOfLast("return-object") { it.opcode == Opcode.RETURN_OBJECT }
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            addInstructions(
                index,
                """
                    if-nez v$register, :synth
                    new-instance v$register, $PROFILE
                    invoke-direct {v$register}, $PROFILE-><init>()V
                    const-string v2, "Assinante"
                    invoke-virtual {v$register, v2}, $PROFILE->setName(Ljava/lang/String;)V
                    const-string v2, "Record"
                    invoke-virtual {v$register, v2}, $PROFILE->setSurname(Ljava/lang/String;)V
                    :synth
                """.trimIndent(),
            )
        }
    }
}
