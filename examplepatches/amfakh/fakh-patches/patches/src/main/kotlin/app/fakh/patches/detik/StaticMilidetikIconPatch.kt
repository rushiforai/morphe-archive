/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.detik

import app.fakh.patches.detik.shared.Constants.COMPATIBILITY_DETIK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Element

private const val MILIDETIK_PATH =
    "M2.5,16.5C5.2,16.5 6.0,4.5 8.8,4.5C11.1,4.5 11.4,12.2 12.6,12.2C13.7,12.2 14.0,7.2 16.2,7.2" +
        "C18.5,7.2 19.0,16.5 21.5,16.5C18.8,16.8 17.6,19.2 15.8,19.2C14.1,19.2 13.5,17.2 12.2,17.2" +
        "C10.8,17.2 10.2,19.8 8.5,19.8C6.7,19.8 5.6,16.8 2.5,16.5Z"

/** Global layout listener on MainActivity's navigation bar that positions and starts the Milidetik Lottie view. */
private object MilidetikNavAnimationFingerprint : Fingerprint(
    name = "onGlobalLayout",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/detikcom/rss/ui/main/MainActivity;",
            parameters = listOf(
                "Lcom/airbnb/lottie/LottieAnimationView;",
                "I",
                "Ljava/lang/String;",
                "Ljava/lang/Boolean;",
                "Ljava/lang/Boolean;",
            ),
        ),
    ),
    custom = { _, classDef ->
        classDef.interfaces.contains("Landroid/view/ViewTreeObserver${'$'}OnGlobalLayoutListener;")
    },
)

/** Builds a 24dp monochrome Milidetik vector drawable matching the navigation bar icons. */
private fun milidetikVectorXml(color: String, filled: Boolean): String = buildString {
    appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
    appendLine(
        """<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">""",
    )
    if (filled) {
        appendLine("""    <path android:fillColor="$color" android:pathData="$MILIDETIK_PATH" />""")
    } else {
        appendLine(
            """    <path android:fillColor="#00000000" android:strokeColor="$color" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="$MILIDETIK_PATH" />""",
        )
    }
    appendLine("</vector>")
}

@Suppress("unused")
val staticMilidetikIconPatch = patch(
    name = "Static Milidetik icon",
    description = "Replaces the animated Milidetik navigation bar icon with a static monochrome icon.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DETIK)
    category("Theme")

    execute {
        MilidetikNavAnimationFingerprint.method.addInstruction(0, "return-void")

        decode("res/layout/activity_main.xml", "res/menu/menu_bottom_navigation.xml")

        document("res/layout/activity_main.xml").use { xml ->
            val nodes = xml.getElementsByTagName("com.airbnb.lottie.LottieAnimationView")
            val lottieMili = (0 until nodes.length).map { nodes.item(it) as Element }
                .singleOrNull { it.getAttribute("android:id") == "@id/lottieMili" }
                ?: throw PatchException("detikcom: lottieMili not found in activity_main.xml.")
            lottieMili.setAttribute("android:visibility", "gone")
            lottieMili.setAttribute("app:lottie_autoPlay", "false")
            lottieMili.setAttribute("app:lottie_loop", "false")
        }

        document("res/menu/menu_bottom_navigation.xml").use { xml ->
            val items = xml.getElementsByTagName("item")
            val navMili = (0 until items.length).map { items.item(it) as Element }
                .singleOrNull { it.getAttribute("android:id") == "@id/nav_mili" }
                ?: throw PatchException("detikcom: nav_mili not found in menu_bottom_navigation.xml.")
            navMili.setAttribute("android:icon", "@drawable/ic_nav_rekomendasi")
        }

        mapOf(
            "res/drawable/ic_nav_rekomendasi_off.xml" to milidetikVectorXml("#666666", filled = false),
            "res/drawable/ic_nav_rekomendasi_on.xml" to milidetikVectorXml("#2c5498", filled = true),
            "res/drawable-night/ic_nav_rekomendasi_off.xml" to milidetikVectorXml("#999999", filled = false),
            "res/drawable-night/ic_nav_rekomendasi_on.xml" to milidetikVectorXml("#ffffff", filled = true),
        ).forEach { (path, content) ->
            resourceFile(path).apply {
                parentFile.mkdirs()
                writeText(content)
            }
        }
    }
}
