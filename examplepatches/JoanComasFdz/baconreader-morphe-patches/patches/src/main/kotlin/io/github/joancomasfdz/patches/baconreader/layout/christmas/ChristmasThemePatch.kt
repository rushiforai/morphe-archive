// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.layout.christmas

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import io.github.joancomasfdz.patches.baconreader.misc.extension.EXTENSION_PACKAGE
import io.github.joancomasfdz.patches.baconreader.misc.extension.sharedExtensionPatch
import io.github.joancomasfdz.patches.baconreader.misc.settings.markPatchIncluded
import io.github.joancomasfdz.patches.baconreader.misc.settings.settingsPatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

private const val EXTENSION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/christmas/ChristmasThemePatch;"

private val christmasDrawingsPatch = resourcePatch {
    execute {
        listOf(
            "baconreader_patches_santa_hat" to SANTA_HAT,
            "baconreader_patches_sleigh" to SLEIGH,
        ).forEach { (name, drawing) ->
            get("res/drawable/$name.xml", copy = false).apply {
                parentFile?.mkdirs()
                writeText(drawing)
            }
        }
    }
}

// A little homage to the season, for an app that gets no more surprises of its own.
@Suppress("unused")
val christmasThemePatch = bytecodePatch(
    name = "Christmas theme",
    description = "Puts a Santa hat and snow on the toolbars from December 1 to January 6, and Santa's sleigh " +
        "crosses the bottom of the screen every two minutes.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    dependsOn(sharedExtensionPatch, settingsPatch, christmasDrawingsPatch)

    execute {
        markPatchIncluded("christmasTheme")

        ApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->init(Landroid/app/Application;)V",
        )
    }
}

private val SANTA_HAT = """
    <vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="25dp" android:height="20dp" android:viewportWidth="25" android:viewportHeight="20">
        <path android:strokeColor="#FFFFFF" android:strokeWidth="1.6" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M4,16C5,9 9,3 15,3C19,3 22,6 23,12L20.5,12.5C20,10 19,9 17.5,8.8C18,11 18.5,13.5 18.5,16z"/>
        <path android:fillColor="#C62828" android:pathData="M4,16C5,9 9,3 15,3C19,3 22,6 23,12L20.5,12.5C20,10 19,9 17.5,8.8C18,11 18.5,13.5 18.5,16z"/>
        <path android:fillColor="#A31F1F" android:pathData="M17.5,8.8C16.5,8.3 15.5,8.2 14.5,8.4C16,10.5 17,13 17.2,16L18.5,16C18.5,13.5 18,11 17.5,8.8z"/>
        <path android:fillColor="#FFFFFF" android:pathData="M4,14.5L18.5,14.5A2.25,2.25 0 0,1 18.5,19L4,19A2.25,2.25 0 0,1 4,14.5z"/>
        <path android:fillColor="#FFFFFF" android:pathData="M19.6,13.6a2.2,2.2 0 1,0 4.4,0a2.2,2.2 0 1,0 -4.4,0z"/>
    </vector>
""".trimIndent()

/** Santa and his bag in the sleigh, and two reindeer, the first with a red nose. */
private val SLEIGH = """
    <vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="134dp" android:height="52dp" android:viewportWidth="134" android:viewportHeight="52">
        <path android:fillColor="#8A5A2B" android:pathData="M6,22C3,14 9,9 14,11C20,9 24,15 22,24L20,33L8,33z"/>
        <path android:strokeColor="#6B4220" android:strokeWidth="1.5" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M10,13.5C12,15 16,15 18,13"/>
        <path android:fillColor="#D32F2F" android:pathData="M19,34C18,25 21,20 27,20C33,20 36,25 36,34z"/>
        <path android:strokeColor="#E8EDF2" android:strokeWidth="2.2" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M28,22L29.5,34"/>
        <path android:strokeColor="#D32F2F" android:strokeWidth="4" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M27,25L33,29L38,27"/>
        <path android:fillColor="#E8EDF2" android:pathData="M37.5,26.4a2,2 0 1,0 4,0a2,2 0 1,0 -4,0z"/>
        <path android:fillColor="#F2C6A0" android:pathData="M23.9,15.5a4.6,4.6 0 1,0 9.2,0a4.6,4.6 0 1,0 -9.2,0z"/>
        <path android:fillColor="#E8EDF2" android:pathData="M26,16C28,18 31,17.5 33.3,16C34,20 32,24 29,24C26,24 24.5,20 26,16z"/>
        <path android:fillColor="#222222" android:pathData="M30.3,14a0.7,0.7 0 1,0 1.4,0a0.7,0.7 0 1,0 -1.4,0z"/>
        <path android:fillColor="#E8A27C" android:pathData="M31.9,15.6a1.1,1.1 0 1,0 2.2,0a1.1,1.1 0 1,0 -2.2,0z"/>
        <path android:fillColor="#D32F2F" android:pathData="M23.5,12.5C23,7 26,3.5 29,4.5C32,5.5 33,8.5 33,11.5z"/>
        <path android:strokeColor="#D32F2F" android:strokeWidth="2.4" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M27,6C23,4 20,6 19,9"/>
        <path android:fillColor="#E8EDF2" android:pathData="M16.9,10a1.9,1.9 0 1,0 3.8,0a1.9,1.9 0 1,0 -3.8,0z"/>
        <path android:strokeColor="#E8EDF2" android:strokeWidth="2.6" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M23.7,12.7L33,11.7"/>
        <path android:fillColor="#B71C1C" android:pathData="M3,24C6,24 7,27 9,29C16,32 28,31 36,29C38,28 40,26 43,26C44,33 41,40 35,41L13,41C7,41 3,34 3,24z"/>
        <path android:strokeColor="#FFD54F" android:strokeWidth="1.4" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M3,24C6,24 7,27 9,29C16,32 28,31 36,29C38,28 40,26 43,26"/>
        <path android:strokeColor="#E0A82E" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M14,41L13,47M33,41L34,47M5,47L42,47C47,47 49,43 46,41"/>
        <path android:strokeColor="#C9973A" android:strokeWidth="0.9" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M39.5,26.4C52,31 66,31 78,27M78,27C92,32 108,32 120,27"/>
        <path android:strokeColor="#6B4220" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M57,39L53,45L54,50"/>
        <path android:strokeColor="#6B4220" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M60,39L59,45L55,49"/>
        <path android:strokeColor="#6B4220" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M72,38L77,43L75,48"/>
        <path android:strokeColor="#6B4220" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M74,37L81,40L82,45"/>
        <path android:fillColor="#8D5A2B" android:pathData="M55,33C58,29 68,30 72,29C74,27 75,23 77,20L82,22C81,27 80,33 77,37C73,41 60,42 56,39C54,37 54,35 55,33z"/>
        <path android:fillColor="#F3E3CC" android:pathData="M55,33C53,31 52,31 51.5,32C52,34 53,35.5 54.5,36z"/>
        <path android:fillColor="#8D5A2B" android:pathData="M76,21C75,17 78,14 81,15C84,16 87,18 88,20C88,22 85,23 82,23C80,23.5 77,23.5 76,21z"/>
        <path android:fillColor="#8D5A2B" android:pathData="M77,17L72.5,15.5L76,19.5z"/>
        <path android:strokeColor="#B98B52" android:strokeWidth="1.3" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M79,15C78,11 75,10 74,6M77.6,11.5L73,11M81,15C81,11 83,9 82,5M81.6,11L85,8"/>
        <path android:fillColor="#222222" android:pathData="M81.4,18.3a0.8,0.8 0 1,0 1.6,0a0.8,0.8 0 1,0 -1.6,0z"/>
        <path android:fillColor="#3A2413" android:pathData="M86.8,20a1.2,1.2 0 1,0 2.4,0a1.2,1.2 0 1,0 -2.4,0z"/>
        <path android:strokeColor="#C62828" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M75.5,25L80.5,27"/>
        <path android:fillColor="#FFD54F" android:pathData="M78.3,28.6a1.2,1.2 0 1,0 2.4,0a1.2,1.2 0 1,0 -2.4,0z"/>
        <path android:strokeColor="#6B4220" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M99,39L95,45L96,50"/>
        <path android:strokeColor="#6B4220" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M102,39L101,45L97,49"/>
        <path android:strokeColor="#6B4220" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M114,38L119,43L117,48"/>
        <path android:strokeColor="#6B4220" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M116,37L123,40L124,45"/>
        <path android:fillColor="#8D5A2B" android:pathData="M97,33C100,29 110,30 114,29C116,27 117,23 119,20L124,22C123,27 122,33 119,37C115,41 102,42 98,39C96,37 96,35 97,33z"/>
        <path android:fillColor="#F3E3CC" android:pathData="M97,33C95,31 94,31 93.5,32C94,34 95,35.5 96.5,36z"/>
        <path android:fillColor="#8D5A2B" android:pathData="M118,21C117,17 120,14 123,15C126,16 129,18 130,20C130,22 127,23 124,23C122,23.5 119,23.5 118,21z"/>
        <path android:fillColor="#8D5A2B" android:pathData="M119,17L114.5,15.5L118,19.5z"/>
        <path android:strokeColor="#B98B52" android:strokeWidth="1.3" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M121,15C120,11 117,10 116,6M119.6,11.5L115,11M123,15C123,11 125,9 124,5M123.6,11L127,8"/>
        <path android:fillColor="#222222" android:pathData="M123.4,18.3a0.8,0.8 0 1,0 1.6,0a0.8,0.8 0 1,0 -1.6,0z"/>
        <path android:fillColor="#E53935" android:pathData="M128.1,20a1.9,1.9 0 1,0 3.8,0a1.9,1.9 0 1,0 -3.8,0z"/>
        <path android:strokeColor="#C62828" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M117.5,25L122.5,27"/>
        <path android:fillColor="#FFD54F" android:pathData="M120.3,28.6a1.2,1.2 0 1,0 2.4,0a1.2,1.2 0 1,0 -2.4,0z"/>
    </vector>
""".trimIndent()
