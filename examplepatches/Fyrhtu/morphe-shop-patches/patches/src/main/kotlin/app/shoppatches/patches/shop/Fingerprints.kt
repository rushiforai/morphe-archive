package app.shoppatches.patches.shop

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * No-arg constructor of the navigation-state default.
 *
 * Shop stores the launch tab as the enum name. This constructor is the only
 * place that hardcodes that default: it builds `("Home", listOf("Home"))`
 * and passes both into the real `(String, List)` constructor. "Home" is the
 * root-tab enum name, not the visible label.
 */
internal object DefaultRootTabFingerprint : Fingerprint(
    name = "<init>",
    parameters = emptyList(),
    filters = listOf(
        string("Home"),
    ),
    custom = { method, classDef ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        val callsOwnStateConstructor = instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null &&
                reference.name == "<init>" &&
                reference.definingClass == classDef.type &&
                reference.parameterTypes.map { it.toString() } == listOf(
                    "Ljava/lang/String;",
                    "Ljava/util/List;",
                )
        }
        instructions.size in 3..8 &&
            classDef.fields.any { it.type == "Ljava/lang/String;" } &&
            classDef.fields.any { it.type == "Ljava/util/List;" } &&
            callsOwnStateConstructor
    },
)

/**
 * Compose function that draws the "Buy again" product rail on the Orders tab.
 * The title resource is only loaded from that function in 3.21.0.
 */
internal object BuyAgainSectionFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "orders_list_buy_again_section_title"),
    ),
)

/**
 * Compose functions that draw "Deals based on your orders".
 * 3.21.0 has two of them (the section and its alternate layout).
 */
internal object OrdersDealsSectionFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "orders_list_deals_based_on_your_orders_section_title"),
    ),
)
