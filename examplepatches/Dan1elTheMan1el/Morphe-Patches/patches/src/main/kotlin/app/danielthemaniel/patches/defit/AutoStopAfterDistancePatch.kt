package app.danielthemaniel.patches.defit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val EXTENSION =
    "Lapp/danielthemaniel/patches/defit/extension/DefitAutoStop;"

/**
 * Adds the auto-stop row (a label + a km target field) to the main screen.
 *
 * The two versions lay the main screen out differently, so instead of
 * hard-coding constraints the label copies adText's own top/start anchors --
 * adText marks where the ad-time block sat in both layouts, so the row lands in
 * that freed space whichever version is targeted. The km field is then chained
 * to the end of the label.
 *
 * There is no enable toggle: a positive value in the km field is what arms
 * auto-stop, read live, so the id (defit_autostop_km) is all the extension
 * needs (resolved at runtime via getIdentifier, so no R reference is required).
 */
private val autoStopUiPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_DEFIT)

    execute {
        document("res/layout/activity_main.xml").use { document ->
            val nodes = document.getElementsByTagName("*")

            var adText: Element? = null
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as? Element ?: continue
                when (element.getAttribute("android:id")) {
                    "@+id/adText", "@id/adText" -> adText = element
                }
            }

            val anchor = adText ?: error(
                "Unable to find DeFit adText to anchor the auto-stop row"
            )
            val parent = anchor.parentNode

            val label = document.createElement("TextView").apply {
                setAttribute("android:id", "@+id/defit_autostop_label")
                setAttribute("android:layout_width", "wrap_content")
                setAttribute("android:layout_height", "wrap_content")
                setAttribute("android:text", "Auto-stop at (km):")

                // Inherit whichever top/start anchor adText used in this layout.
                listOf(
                    "app:layout_constraintTop_toTopOf",
                    "app:layout_constraintTop_toBottomOf",
                    "app:layout_constraintStart_toStartOf",
                    "app:layout_constraintLeft_toLeftOf",
                    "android:layout_marginTop",
                    "android:layout_marginStart",
                ).forEach { attr ->
                    val value = anchor.getAttribute(attr)
                    if (value.isNotEmpty()) setAttribute(attr, value)
                }
            }
            parent.appendChild(label)

            val kmField = document.createElement("EditText").apply {
                setAttribute("android:id", "@+id/defit_autostop_km")
                setAttribute("android:layout_width", "wrap_content")
                setAttribute("android:layout_height", "wrap_content")
                setAttribute("android:inputType", "numberDecimal")
                setAttribute("android:hint", "off")
                setAttribute("android:ems", "4")
                setAttribute("android:maxLength", "6")
                setAttribute(
                    "app:layout_constraintStart_toEndOf",
                    "@id/defit_autostop_label",
                )
                setAttribute(
                    "app:layout_constraintTop_toTopOf",
                    "@id/defit_autostop_label",
                )
                setAttribute(
                    "app:layout_constraintBottom_toBottomOf",
                    "@id/defit_autostop_label",
                )
                setAttribute("android:layout_marginStart", "8dp")
            }
            parent.appendChild(kmField)
        }
    }
}

/**
 * Turns sync off automatically once the current session reaches the distance in
 * the km field.
 *
 * The heavy lifting lives in the DefitAutoStop extension; this patch wires two
 * one-line hooks and depends on Session Distance Notification, which tracks the
 * session distance the extension reads.
 *
 * - setupField : on resume, restore the saved km and attach a live TextWatcher
 *                so any value -- typed before or during a session -- is applied
 *                to the current session immediately
 * - enforce    : on each notification refresh, stop sync if the target is met
 *
 * Both target methods share their signature across versions; only the
 * notification refresh method name differs (0.9.3 update, 0.8.2a b).
 */
@Suppress("unused")
val autoStopDistancePatch = bytecodePatch(
    name = "Auto Stop After Distance",
    description = "Adds a km field to the main screen; entering a distance stops sync automatically once the current session reaches it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DEFIT)
    dependsOn(autoStopUiPatch, sessionDistanceNotificationPatch, defitExtensionPatch)

    execute {
        val mainActivity = mutableClassDefBy(
            "Lcom/googlefit/tester/MainActivity;"
        )

        val is093 = mainActivity.methods.any {
            it.name == "updateUIAdTime"
        }

        // 0.9.3 NotificationService.update(Context); 0.8.2a renamed it to b().
        val notificationUpdateName = if (is093) "update" else "b"

        // Restore the saved km and attach the live watcher when the screen resumes.
        mainActivity.methods
            .first {
                it.name == "onResume" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V"
            }
            .addInstructions(
                0,
                """
                invoke-static {p0}, $EXTENSION->setupField(Landroid/content/Context;)V
                """.trimIndent()
            )

        // Check the target on every notification refresh while syncing.
        mutableClassDefBy("Lcom/googlefit/tester/NotificationService;").methods
            .first {
                it.name == notificationUpdateName &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes[0].toString() ==
                        "Landroid/content/Context;" &&
                    it.returnType == "V"
            }
            .addInstructions(
                0,
                """
                invoke-static {p1}, $EXTENSION->enforce(Landroid/content/Context;)V
                """.trimIndent()
            )
    }
}
