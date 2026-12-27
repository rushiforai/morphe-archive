@file:Suppress("unused")

package io.github.slyakotdev.patches.unolingo.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.slyakotdev.patches.unolingo.shared.Constants.COMPATIBILITY_UNOLINGO

val hideShopPatch = patch(
    name = "Hide shop and purchase prompts",
    description = "Hides Shop and Get more puzzles buttons and removes the store prompt at the end of the puzzle list.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    execute {
        for ((layout, tag, id) in listOf(
            Triple("home", "android.widget.Button", "home_shop"),
            Triple("difficulty_list", "Button", "get_more_puzzles"),
            Triple("puzzle_list", "LinearLayout", "puzzles_button"),
            Triple("stats", "LinearLayout", "stats_footer"),
        )) {
            resourceXml("res/layout/$layout.xml").use { xml ->
                xml.elements(tag).single { it.attribute("android:id") == "@id/$id" }
                    .setAttribute("android:visibility", "gone")
            }
        }
        resourceXml("res/values/strings.xml").use { xml ->
            xml.elements("string").single { it.attribute("name") == "puzzles_empty" }.text =
                "No puzzles match this selection."
        }
        // Dialog 8 is the end-of-list upsell. Leave actual solve/reset dialogs alone.
        mutableClassDefBy("${UI}UnolingoPlayActivity;").methods.single { it.name == "showAlertDialog" }
            .addInstructions(0, """
                const/16 v0, 0x8
                if-ne p1, v0, :normal
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
                :normal
                nop
            """)
    }
}

val removePromotionsPatch = patch(
    name = "Remove promotional content",
    description = "Hides the Facebook and referral buttons, Other applications in Settings, and automatic rating reminders.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    execute {
        mutableClassDefBy("Lcom/equazi/util/RatingReminder;").methods.single { it.name == "onAppStartup" }.returnEarly()
        resourceXml("res/xml/settings.xml").use { xml ->
            xml.elements("androidx.preference.Preference").single { it.attribute("app:key") == "other_apps" }.remove()
        }
        resourceXml("res/layout/home.xml").use { xml ->
            xml.elements("android.widget.Button").single { it.attribute("android:id") == "@id/home_tell_a_friend" }
                .setAttribute("android:visibility", "gone")
        }
        // HomeActivity makes Facebook visible again on each resume on larger screens.
        val resume = mutableClassDefBy("${UI}HomeActivity;").methods.single { it.name == "onResume" }
        val result = resume.referenceIndex("->isSmall(") + 1
        val register = (resume.implementation!!.instructions[result] as OneRegisterInstruction).registerA
        resume.addInstructions(result + 1, "const/4 v$register, 0x1")
    }
}

val skipIntroPatch = patch(
    name = "Skip introductory screens",
    description = "Skips release announcements and the difficulty, gameplay and shop tutorials. Manual help stays available.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    execute {
        mutableClassDefBy("Lcom/equazi/util/Helpers;").methods.single { it.name == "showWhatsNew" }.returnEarly()
        val settings = mutableClassDefBy("${UI}SettingsFragment;")
        for (page in listOf("Play", "Difficulty", "Shop")) {
            settings.methods.single { it.name == "getDisplay${page}Help" }
                .addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
    }
}

val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables Firebase Analytics, Crashlytics and Performance Monitoring initialization and Unolingo event reporting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    execute {
        val analytics = mutableClassDefBy("Lcom/equazi/util/AnalyticsUtils;")
        for (name in listOf("trackScreen", "trackEvent", "trackButtonClick", "trackPurchase")) {
            analytics.methods.single { it.name == name }.returnEarly()
        }
        val init = mutableClassDefBy("Lcom/equazi/unolingo/UnolingoApp;").methods.single { it.name == "onCreate" }
        val start = init.referenceIndex("FirebaseAnalytics;->getInstance(")
        val end = init.referenceIndex("FirebaseAnalytics;->setSessionTimeoutDuration(")
        init.removeInstructions(start, end - start + 1)
        resourceXml("AndroidManifest.xml").use { xml ->
            for (tag in listOf("provider", "service", "receiver")) {
                for (node in xml.elements(tag)) {
                    val name = node.attribute("android:name") ?: continue
                    if (name.startsWith("com.google.firebase.") ||
                        name.startsWith("com.google.android.gms.measurement.") ||
                        name.startsWith("com.google.android.datatransport.")
                    ) node.setAttribute("android:enabled", "false")
                }
            }
            xml.elements("meta-data").filter { it.attribute("android:name")?.startsWith("firebase_") == true }
                .forEach { it.setAttribute("android:value", "false") }
        }
    }
}
