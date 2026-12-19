package io.github.mohamedbm.googlephone

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import java.util.logging.Logger

private val logger = Logger.getLogger("io.github.mohamedbm.googlephone.Material3InCallButtonsPatch")

/**
 * B. Material 3 in-call buttons and end-call press effect.
 *
 * The visible patch only edits resources. Its bytecode dependency adds pressed scale
 * feedback to in-call buttons; it is unnamed so users do not see a second toggle.
 * Neither part changes package identity, InCallService, telecom registration or providers.
 */
internal val inCallButtonFeedbackPatch = patch(default = false) {
    compatibleWith(GOOGLE_PHONE_COMPATIBILITY)

    execute {
        requireGooglePhone("InCallButtonFeedbackPatch")

        val fingerprint = Fingerprint(
            returnType = "Z",
            parameters = listOf("Landroid/view/MotionEvent;"),
            custom = { method, classDef ->
                method.name == "onTouchEvent" &&
                    method.implementation != null &&
                    !method.isConstructor() &&
                    !method.isStatic() &&
                    (classDef.type.contains("incall", ignoreCase = true) ||
                        classDef.type.contains("endcall", ignoreCase = true) ||
                        classDef.type.contains("button", ignoreCase = true))
            },
        )

        val matches = fingerprint.matchAllOrNull().orEmpty()
            .distinctBy { it.originalMethod.signature() }
            .take(6)
        if (matches.isEmpty()) {
            logger.warning(
                "InCallButtonFeedbackPatch: no in-call onTouchEvent targets found; " +
                    "skipping pressed-scale feedback (build may use obfuscated class names)",
            )
        }
        matches.forEach { match ->
                match.method.addInstructions(
                    0,
                    """
                        invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I
                        move-result t0
                        instance-of t1, p0, Landroid/view/View;
                        if-eqz t1, :feedback_done
                        move-object t4, p0
                        check-cast t4, Landroid/view/View;

                        const/4 t1, 0x0
                        if-eq t0, t1, :feedback_not_down
                        const/high16 t2, 0x3f000000
                        invoke-virtual {t4, t2}, Landroid/view/View;->setScaleX(F)V
                        invoke-virtual {t4, t2}, Landroid/view/View;->setScaleY(F)V
                        goto :feedback_done

                        :feedback_not_down
                        const/4 t1, 0x1
                        if-eq t0, t1, :feedback_restore
                        const/4 t1, 0x3
                        if-eq t0, t1, :feedback_restore
                        goto :feedback_done

                        :feedback_restore
                        const/high16 t2, 0x3f800000
                        invoke-virtual {t4, t2}, Landroid/view/View;->setScaleX(F)V
                        invoke-virtual {t4, t2}, Landroid/view/View;->setScaleY(F)V

                        :feedback_done
                    """.trimIndent(),
                )
            }
    }
}

@Suppress("unused")
val material3InCallButtonsPatch = patch(
    name = "Material 3 in-call buttons and end-call press effect",
    description = "Adds safe ripple, pressed state and touch-target styling to in-call and end-call buttons, with optional pressed scale feedback.",
    default = true,
) {
    compatibleWith(GOOGLE_PHONE_COMPATIBILITY)
    dependsOn(inCallButtonFeedbackPatch)

    execute {
        requireGooglePhone("Material3InCallButtonsPatch")
        applyInCallButtonResources()
    }
}

private fun applyInCallButtonResources() {
    val layouts = listOf(
        "incall_screen",
        "incall_button_grid",
        "frag_incall_voice",
        "incall_dialpad_fragment",
        "dialpad_fragment",
    )

    var foundLayouts = 0
    layouts.forEach { name ->
        resourceXmlOrNull("res/layout/$name.xml")?.use { xml ->
            foundLayouts++
            xml.elements().forEach { element ->
                val id = element.attribute("android:id").orEmpty()
                val background = element.attribute("android:background").orEmpty()
                val isEndCall = id.contains("end_call", ignoreCase = true) ||
                    id.contains("endcall", ignoreCase = true) ||
                    id.contains("hangup", ignoreCase = true) ||
                    id.contains("disconnect", ignoreCase = true) ||
                    background.contains("end_call", ignoreCase = true) ||
                    background.contains("hangup", ignoreCase = true)
                val isInCallButton = id.contains("incall", ignoreCase = true) &&
                    (element.tag.contains("Button", ignoreCase = true) ||
                        element.tag.endsWith("ImageButton", ignoreCase = true) ||
                        element.tag.endsWith("ImageView", ignoreCase = true))
                if (!isEndCall && !isInCallButton) return@forEach

                if (!element.hasAttribute("android:clickable")) {
                    element.setAttribute("android:clickable", "true")
                }
                if (!element.hasAttribute("android:focusable")) {
                    element.setAttribute("android:focusable", "true")
                }
                if (!element.hasAttribute("android:foreground")) {
                    element.setAttribute(
                        "android:foreground",
                        "?android:attr/selectableItemBackgroundBorderless",
                    )
                }
                if (!element.hasAttribute("android:minWidth")) {
                    element.setAttribute("android:minWidth", "48dip")
                }
                if (!element.hasAttribute("android:minHeight")) {
                    element.setAttribute("android:minHeight", "48dip")
                }
            }
        }
    }
    if (foundLayouts == 0) {
        logger.warning(
            "Material3InCallButtonsPatch: no known in-call layouts found in this build; " +
                "skipping resource styling (the APK may use obfuscated resource names, as in " +
                "251.0.1043207106-publicbeta-downloadable)",
        )
    }
}
