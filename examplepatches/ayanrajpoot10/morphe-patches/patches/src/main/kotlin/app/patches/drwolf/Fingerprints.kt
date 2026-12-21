package app.patches.drwolf

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

internal object SubscriptionIsSubscribed : Fingerprint(
    definingClass = Constants.SUBSCRIPTION_STATE,
    name = "isSubscribed",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(name = "isSubscribed", type = "Z", opcode = Opcode.IGET_BOOLEAN),
    ),
)

internal object SubscriptionHasProprietarySignature : Fingerprint(
    definingClass = Constants.SUBSCRIPTION_STATE,
    name = "getHasProprietarySignature",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(name = "hasProprietarySignature", type = "Z", opcode = Opcode.IGET_BOOLEAN),
    ),
)
