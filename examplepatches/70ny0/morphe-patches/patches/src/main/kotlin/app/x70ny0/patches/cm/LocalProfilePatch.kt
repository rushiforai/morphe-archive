package app.x70ny0.patches.cm

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.accessesField
import app.x70ny0.patches.shared.callsMethod
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.Opcode

// Correio da Manha subscription manager, obfuscated in 5.0.4:
//   vj/i  subscription manager, field g is the MutableStateFlow of xj/f subscription states,
//         V(xj/f) sets a status and notifies listeners, v(String) sets Active(true, productId)
//   xj/f$a  Active status (hasEpaperAccess, currentProductId)
//
// The app already has an anonymous entitled path: when the status is Active and there is no
// login token, the header interceptor tags requests with a SubscriptionToken derived on the
// device (md5("NO_SSO_LOGIN_" + yyyyMMdd in Lisbon, NoSsoTokenManager). The live server returns
// the full article body for that token, and the Compose UI reads the same status flow to hide
// the paywall and open the e-paper edition. Forcing the status to Active turns all of that on
// with no account.
private const val MANAGER = "Lvj/i;"
private const val STATUS = "Lxj/f;"
private const val ACTIVE_STATUS = "Lxj/f\$a;"
private const val PRODUCT_ID = "com.cofina.cmjornal.android.1m"

// The two screens that show the subscription card derive it from the active status and the
// account. Return a card with a long validity date so the profile and subscription screens show
// an active subscription with no account.
private const val PROFILE_VM = "Lcom/mobinteg/medialivre/cmjornal/ui/screens/settings/ProfileScreenVM;"
private const val SUBSCRIPTIONS_VM =
    "Lcom/mobinteg/medialivre/cmjornal/ui/screens/settings/screens/SubscriptionsScreenVM;"
private const val SUBSCRIPTION_CARD =
    "Lcom/mobinteg/medialivre/cmjornal/ui/screens/settings/ProfileSubscriptionCardUi\$AccountSubscription;"
private const val PREMIUM_UNTIL = "31/12/2099"
private const val NO_SSO_TOKEN_MANAGER =
    "Lcom/mobinteg/medialivre/core/sdk/modules/subscriptions/nosso/NoSsoTokenManager;"
private const val HEADERS_PROVIDER = "Lhj/b;"
private const val INTERCEPTOR = "Lik/a;"

@Suppress("unused")
val localProfilePatch = patch(
    name = "Local profile",
    description = "Runs the app with a local profile on the device and its anonymous session, so articles open in full and the e-paper edition opens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CM)

    execute {
        // The status flow starts Active instead of Unknown(xj.f.d).
        method(MANAGER, "<init>", "V", "Landroid/content/Context;", "Lwj/q;").apply {
            val index = indexOfOnly("read of xj.f\$d.b") {
                it.opcode == Opcode.SGET_OBJECT && it.accessesField("Lxj/f\$d;", "b")
            }
            removeInstruction(index)
            addInstructions(
                index,
                """
                    new-instance p1, $ACTIVE_STATUS
                    const/4 v0, 0x1
                    const-string v1, "$PRODUCT_ID"
                    invoke-direct {p1, v0, v1}, $ACTIVE_STATUS-><init>(ZLjava/lang/String;)V
                """.trimIndent(),
            )
        }

        // Every status the billing or login checks try to set becomes Active.
        method(MANAGER, "V", "V", STATUS).addInstructions(
            0,
            """
                const-string v0, "$PRODUCT_ID"
                invoke-virtual {p0, v0}, $MANAGER->v(Ljava/lang/String;)V
                return-void
            """.trimIndent(),
        )

        // v(String) writes the Active status straight into the flow and notifies listeners.
        // V now calls v, so v must not call V back.
        method(MANAGER, "v", "V", "Ljava/lang/String;").apply {
            val index = indexOfOnly("call to V") { it.callsMethod("V", MANAGER) }
            removeInstruction(index)
            addInstructions(
                index,
                """
                    iget-object v1, p0, $MANAGER->g:Lkotlinx/coroutines/flow/MutableStateFlow;
                    invoke-interface {v1, v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V
                    invoke-virtual {p0, v0}, $MANAGER->D($STATUS)V
                """.trimIndent(),
            )
        }

        // The profile and subscription screens show an active card with a far future date.
        val activeCard = """
            new-instance v0, $SUBSCRIPTION_CARD
            const-string v1, "$PREMIUM_UNTIL"
            invoke-direct {v0, v1}, $SUBSCRIPTION_CARD-><init>(Ljava/lang/String;)V
            return-object v0
        """.trimIndent()
        method(PROFILE_VM, "deriveSubscriptionCard", "Ljava/lang/Object;", "Loj/g;", "Lxj/f;", "Loo/f;")
            .addInstructions(0, activeCard)
        method(SUBSCRIPTIONS_VM, "deriveSubscriptionCard", "Ljava/lang/Object;", "Loj/g;", "Lxj/f;", "Loo/f;")
            .addInstructions(0, activeCard)

        // Send the anonymous subscription token even when the user is logged in. The interceptor
        // only asks for it when there is no login token, and the provider returns null in that
        // case; make both independent of the login state so a logged-in free account still gets
        // the full article text.
        method(HEADERS_PROVIDER, "b", "Ljava/lang/String;").addInstructions(
            0,
            """
                iget-object v0, p0, $HEADERS_PROVIDER->h:$NO_SSO_TOKEN_MANAGER
                invoke-virtual {v0}, $NO_SSO_TOKEN_MANAGER->todayNoSsoToken()Ljava/lang/String;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
        method(INTERCEPTOR, "intercept", "Lokhttp3/Response;", "Lokhttp3/Interceptor\$Chain;").apply {
            val call = indexOfOnly("call to headersProvider.b()") { it.callsMethod("b", "Ldk/b;") }
            replaceInstruction(call - 3, "nop")
        }
    }
}
