package app.template.patches.barebrowser.payments

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import org.w3c.dom.Element

private val PAYMENT_ACTIONS = setOf(
    "org.chromium.intent.action.PAY",
    "org.chromium.intent.action.IS_READY_TO_PAY",
    "org.chromium.intent.action.UPDATE_PAYMENT_DETAILS",
)

@Suppress("unused")
val forceWebGooglePayPatch = patch(
    name = "Force web Google Pay",
    description = "Disables Android payment app lookup so Google Pay falls back to web checkout instead of failing with OR_BIBED_11.",
) {
    compatibleWith(
        Compatibility(
            name = "Bare Browser",
            packageName = "org.barebrowser",
        ),
    )

    execute {
        replaceStrings(
            string("org.chromium.intent.action.PAY") to "org.chromium.intent.action.PAY_DISABLED",
            string("org.chromium.intent.action.IS_READY_TO_PAY") to "org.chromium.intent.action.IS_READY_TO_PAY_DISABLED",
            string("org.chromium.intent.action.UPDATE_PAYMENT_DETAILS") to "org.chromium.intent.action.UPDATE_PAYMENT_DETAILS_DISABLED",
        )

        document("AndroidManifest.xml").use { doc ->
            val intents = doc.getElementsByTagName("intent")
            val toRemove = mutableListOf<Element>()

            for (i in 0 until intents.length) {
                val intent = intents.item(i) as? Element ?: continue
                if (intent.parentNode?.nodeName != "queries") continue

                val actions = intent.getElementsByTagName("action")
                for (j in 0 until actions.length) {
                    val action = actions.item(j) as? Element ?: continue
                    if (action.getAttribute("android:name") in PAYMENT_ACTIONS) {
                        toRemove += intent
                        break
                    }
                }
            }

            toRemove.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

