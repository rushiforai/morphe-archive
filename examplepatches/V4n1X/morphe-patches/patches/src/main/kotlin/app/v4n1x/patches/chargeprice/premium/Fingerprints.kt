package app.v4n1x.patches.chargeprice.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val USER_SETTINGS_PRODUCT_COMPANION =
    "Lfr/chargeprice/core/internal/model/local/user/UserSettings\$Product\$Companion;"
private const val USER_PREFERENCES_KEYS =
    "Lfr/chargeprice/core/internal/persistence/shared/keys/UserPreferencesKeys;"
private const val PREMIUM_PREFERENCES_KEYS =
    "Lfr/chargeprice/core/internal/persistence/shared/keys/PremiumPreferencesKeys;"

private fun referencesInstruction(method: com.android.tools.smali.dexlib2.iface.Method) =
    method.implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference }.orEmpty()

/**
 * Matches `ke7.h(): ArrayList` in Chargeprice 4.5.1, the obfuscated persistence getter that
 * reads `UserPreferencesKeys.SettingsProducts` and maps every value through
 * `UserSettings.Product.Companion.invoke$core`. The class and method names change between
 * obfuscated builds, so they are not part of the fingerprint.
 */
internal object PremiumProductsFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = emptyList(),
    custom = { method, _ ->
        val references = referencesInstruction(method)
        references.any { reference ->
            reference is MethodReference &&
                reference.definingClass == USER_SETTINGS_PRODUCT_COMPANION &&
                reference.name == "invoke\$core"
        } && references.any { reference ->
            when (reference) {
                is MethodReference -> reference.definingClass == USER_PREFERENCES_KEYS
                is FieldReference -> reference.definingClass == USER_PREFERENCES_KEYS
                else -> false
            }
        }
    },
)

/**
 * Matches `ke7.n(): Boolean` in Chargeprice 4.5.1, which reads
 * `PremiumPreferencesKeys.IsPremium` through `SharedPreferences.getBoolean(String, boolean)`.
 */
internal object LocalPremiumFlagFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, _ ->
        val references = referencesInstruction(method)
        references.any { reference ->
            (reference is MethodReference && reference.definingClass == PREMIUM_PREFERENCES_KEYS) ||
                (reference is FieldReference && reference.definingClass == PREMIUM_PREFERENCES_KEYS)
        } && references.any { reference ->
            reference is MethodReference &&
                reference.name == "getBoolean" &&
                reference.returnType == "Z" &&
                reference.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z")
        }
    },
)
