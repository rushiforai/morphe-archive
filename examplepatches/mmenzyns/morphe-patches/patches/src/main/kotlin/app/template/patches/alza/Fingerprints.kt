package app.template.patches.alza

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

object GodFragmentCreateViewFingerprint : Fingerprint(
    definingClass = "Lcz/alza/base/delegate/fragment/GodFragment;",
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;"
    )
)

object ProductDetailParamsWithIdFingerprint : Fingerprint(
    definingClass = "Lcz/alza/base/api/product/detail/api/model/data/ProductDetailParams\$WithId;",
    name = "<init>",
    parameters = listOf(
        "I",
        "Lcz/alza/base/api/product/detail/api/model/data/ProductDetailContinue;",
        "Lcz/alza/base/api/product/detail/api/model/data/ProductDetailParams\$HashedProductIdentifier;",
        "Lcz/alza/base/api/product/detail/api/model/data/ProductDetailParams\$ProductInfo;"
    )
)

object ProductDetailParamsWithMetaFingerprint : Fingerprint(
    definingClass = "Lcz/alza/base/api/product/detail/api/model/data/ProductDetailParams\$WithMeta;",
    name = "<init>",
    parameters = listOf(
        "Lcz/alza/base/utils/navigation/model/data/Meta;",
        "Lcz/alza/base/api/product/detail/api/model/data/ProductDetailContinue;",
        "Lcz/alza/base/api/product/detail/api/model/data/ProductDetailParams\$HashedProductIdentifier;",
        "Lcz/alza/base/api/product/detail/api/model/data/ProductDetailParams\$ProductInfo;"
    )
)

/**
 * Product detail data model, built from the API response once the detail has loaded.
 * Carries the real product id and name regardless of how the screen was opened
 * (deep links use ProductDetailParams$WithMeta whose href has no product id).
 */
object ProductDetailDataInitFingerprint : Fingerprint(
    definingClass = "Lcz/alza/base/lib/product/detail/model/general/data/ProductDetail;",
    name = "<init>",
    parameters = listOf(
        "Lcz/alza/base/utils/action/model/data/Descriptor;",
        "I",
        "Ljava/lang/String;",
        "Lcz/alza/base/lib/product/detail/model/general/data/Gallery;"
    )
)

object AndroidViewFingerprint : Fingerprint(
    returnType = "V",
    isStatic = true,
    custom = { method, _ ->
        if (method.parameterTypes.size != 6) {
            false
        } else {
            val p = method.parameterTypes
            p[4] == "I" && p[5] == "I" && p[0] == p[2] && !p[0].startsWith("Ljava/") && p[1] != "I" && p[3] != "I"
        }
    }
)

object PriceSectionContentFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    custom = { method, _ ->
        method.implementation?.instructions?.any { inst ->
            (inst as? ReferenceInstruction)?.reference?.toString()?.contains("getAlternativePrice") == true
        } == true
    }
)

object ProductPricesGetAlternativePriceFingerprint : Fingerprint(
    definingClass = "Lcz/alza/base/lib/product/detail/model/general/data/ProductPrices;",
    name = "getAlternativePrice",
    returnType = "Lcz/alza/base/lib/product/detail/model/general/data/AlternativePrice;"
)

object ThemeSettingsContentFingerprint : Fingerprint(
    returnType = "V",
    isStatic = true,
    custom = { method, _ ->
        method.parameterTypes.size == 4 &&
            method.parameterTypes[0] == "Lcz/alza/base/api/settings/api/model/ThemeMode;"
    }
)

object SettingsAndSecurityContentFingerprint : Fingerprint(
    returnType = "V",
    isStatic = true,
    custom = { method, _ ->
        method.parameterTypes.size == 15 &&
            method.parameterTypes.any { it == "Lcz/alza/base/lib/settings/model/data/ChatBotMagicButtonSettings;" } &&
            method.parameterTypes.any { it == "Lcz/alza/base/lib/settings/model/data/PasswordInfo;" }
    }
)

object AppMenuInfoFingerprint : Fingerprint(
    returnType = "V",
    isStatic = true,
    custom = { method, _ ->
        method.parameterTypes.size == 3 &&
            method.parameterTypes[2] == "I" &&
            method.implementation?.instructions?.any { inst ->
                (inst as? ReferenceInstruction)?.reference?.toString()?.contains("AppMenuInfo;->getAppVersion") == true
            } == true
    }
)

object AlzaApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcz/alza/eshop/app/AlzaEshopApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V"
)

object ShareCommandShareFingerprint : Fingerprint(
    definingClass = "Lcz/alza/base/utils/navigation/command/ShareCommand\$Companion;",
    name = "share",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcz/alza/base/utils/resource/model/data/StringResource;",
        "Landroid/content/Context;"
    ),
    returnType = "V"
)


/**
 * Lazy initializer lambda of Alza's Alzee (chatbot "magic button") settings holder.
 * One switch branch reads SharedPreferences "button_visibility_key", another reads
 * the remote flag "isMagicButtonHideEnabled". The bubble is visible when
 * !flag || visibilityPref.
 */
object AlzeeButtonSettingsFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    custom = { method, _ ->
        val strings = method.implementation?.instructions?.mapNotNull { inst ->
            (inst as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference
        }?.map { it.string } ?: emptyList()
        "button_visibility_key" in strings && "isMagicButtonHideEnabled" in strings
    }
)

private fun com.android.tools.smali.dexlib2.iface.Method.stringLiterals(): List<String> =
    implementation?.instructions?.mapNotNull { inst ->
        ((inst as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
    } ?: emptyList()

/** Splash screen setup: picks the seasonal CustomSplash when remote "isChristmasModeEnabled" is on. */
object ChristmasSplashFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        val strings = method.stringLiterals()
        "isChristmasModeEnabled" in strings && "keepSplashScreen" in strings
    }
)

/** Compose MotionDurationScale.scaleFactor getter (reads system animator_duration_scale). */
object MotionDurationScaleFingerprint : Fingerprint(
    returnType = "F",
    parameters = emptyList(),
    custom = { method, _ ->
        "MotionDurationScale scale factor requested before recomposer loop start" in method.stringLiterals()
    }
)

/** Alza's referral share settings store (key "productDetailReferralShare"), constructor. */
object ReferralSettingsStoreInitFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    custom = { method, _ ->
        method.implementation?.instructions?.any { inst ->
            ((inst as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)
                ?.string == "productDetailReferralShare"
        } == true
    }
)

object ReferralShareParamsGetShareUrlFingerprint : Fingerprint(
    definingClass = "Lcz/alza/base/lib/product/detail/model/referralshare/data/ProductDetailReferralShareParams;",
    name = "getShareUrl",
    returnType = "Ljava/lang/String;",
    parameters = emptyList()
)

/** androidx ComponentActivity.onNewIntent: dispatches new intents to registered listeners. */
object ComponentActivityOnNewIntentFingerprint : Fingerprint(
    definingClass = "Landroidx/activity/ComponentActivity;",
    name = "onNewIntent",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;")
)

const val ALZA_MAIN_ACTIVITY = "Lcz/alza/base/android/setup/ui/activity/MainActivity;"

/**
 * DisposableEffect in MainActivity's main Compose content that registers the listener
 * which navigates to links (MainActivity.addOnNewIntentListener). It runs only once the
 * splash is gone, so a link delivered earlier is never seen.
 */
object MainActivityNewIntentListenerFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, classDef ->
        classDef.fields.any { it.type == ALZA_MAIN_ACTIVITY } &&
            method.implementation?.instructions?.any { inst ->
                ((inst as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                    ?.name == "addOnNewIntentListener"
            } == true
    }
)
