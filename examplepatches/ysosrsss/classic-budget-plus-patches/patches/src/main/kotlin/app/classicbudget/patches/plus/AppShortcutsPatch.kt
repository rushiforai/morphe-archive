package app.classicbudget.patches.plus

import app.classicbudget.patches.shared.Constants.COMPATIBILITY_YNAB_CLASSIC
import app.classicbudget.patches.shared.PlusResources.addActivity
import app.classicbudget.patches.shared.PlusResources.addString
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode

private const val SHORTCUTS = "Lorg/classicbudget/patch/AppShortcuts;"

// Material icons (Apache 2.0) on the app's teal circle: add, inbox, account_balance.
private val ICONS = mapOf(
    "cb_shortcut_add" to "M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z",
    "cb_shortcut_review" to "M19,3H4.99C3.88,3 3.01,3.89 3.01,5L3,19c0,1.1 0.88,2 1.99,2H19c1.1,0 2,-0.9 2,-2V5" +
        "C21,3.89 20.1,3 19,3zM19,15h-4c0,1.66 -1.35,3 -3,3s-3,-1.34 -3,-3H4.99V5H19v10z",
    "cb_shortcut_bank" to "M4,10v7h3v-7H4zM10,10v7h3v-7h-3zM2,22h19v-3H2v3zM16,10v7h3v-7h-3zM11.5,1L2,6v2h19V6l-9.5,-5z",
)

private val shortcutResources = resourcePatch {
    execute {
        addActivity(
            "org.classicbudget.patch.AppShortcuts\$OpenActivity",
            addString("cb_shortcut_open_label", "YNAB shortcut", "Skrót YNAB"),
            mapOf(
                "android:theme" to "@android:style/Theme.NoDisplay",
                "android:relinquishTaskIdentity" to "true",
            ),
        )
        for ((name, glyph) in ICONS) {
            // Vector drawables need Android 5; shortcuts exist from Android 7.1, so a v21 folder is enough.
            get("res/drawable-v21/$name.xml", false).apply {
                parentFile.mkdirs()
                writeText("""
                    <vector xmlns:android="http://schemas.android.com/apk/res/android"
                        android:width="48dp" android:height="48dp" android:viewportWidth="48" android:viewportHeight="48">
                        <path android:fillColor="#096A80" android:pathData="M24,0A24,24 0,1 1,24 48A24,24 0,1 1,24 0z" />
                        <group android:translateX="12" android:translateY="12">
                            <path android:fillColor="#FFFFFF" android:pathData="$glyph" />
                        </group>
                    </vector>
                """.trimIndent())
            }
            // Android 8+: adaptive icons fill the launcher's tile like app icons (a plain vector is shrunk onto a
            // white tile). Glyph scaled x2 into the 66dp safe zone of the 108dp layer.
            get("res/drawable-v21/${name}_fg.xml", false).apply {
                parentFile.mkdirs()
                writeText("""
                    <vector xmlns:android="http://schemas.android.com/apk/res/android"
                        android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
                        <group android:translateX="30" android:translateY="30" android:scaleX="2" android:scaleY="2">
                            <path android:fillColor="#FFFFFF" android:pathData="$glyph" />
                        </group>
                    </vector>
                """.trimIndent())
            }
            get("res/drawable-anydpi-v26/$name.xml", false).apply {
                parentFile.mkdirs()
                writeText("""
                    <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                        <background android:drawable="@drawable/cb_shortcut_background" />
                        <foreground android:drawable="@drawable/${name}_fg" />
                    </adaptive-icon>
                """.trimIndent())
            }
        }
        get("res/drawable/cb_shortcut_background.xml", false).apply {
            parentFile.mkdirs()
            writeText("""
                <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
                    <solid android:color="#096A80" />
                </shape>
            """.trimIndent())
        }
    }
}

@Suppress("unused")
val appShortcutsPatch = bytecodePatch(
    name = "App shortcuts",
    description = "Long press on the app icon offers New transaction, To review and From bank (the last two with " +
        "Notification profiles; From bank once a bank is connected). Each opens the budget and the passcode first.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YNAB_CLASSIC)
    dependsOn(shortcutResources, launchRoutingPatch)
    extendWith("extensions/extension.mpe")
    execute {
        // Application.onCreate: publish (or update) the shortcuts at each app start, after the original setup.
        AppOnCreateFingerprint.method.let { method ->
            val last = method.implementation!!.instructions.toList().indexOfLast { it.opcode == Opcode.RETURN_VOID }
            method.addInstruction(last, "invoke-static { p0 }, $SHORTCUTS->publish(Landroid/content/Context;)V")
        }
    }
}
