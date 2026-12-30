package app.template.patches.firefox

import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SLOTS = "Lapp/template/extension/ToolbarSlots;"
private const val STILL = "Lapp/template/extension/SettingsStill;"
private const val MIDDLEWARE = "Lorg/mozilla/fenix/components/toolbar/BrowserToolbarMiddleware"
private const val HOME_MIDDLEWARE = "Lorg/mozilla/fenix/home/toolbar/BrowserToolbarMiddleware"
private const val HOME_ACTION = "$HOME_MIDDLEWARE\$HomeToolbarAction;"
private const val ACTION = "$MIDDLEWARE\$ToolbarAction;"

private val NIGHTLY_ONLY = Compatibility(
    name = "Firefox Nightly",
    packageName = "org.mozilla.fenix",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF7139,
    targets = listOf(AppTarget(version = null, isExperimental = true)),
)

private object ToolbarHomeOnCreate : Fingerprint(
    definingClass = "Lorg/mozilla/fenix/HomeActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
)

@Suppress("unused")
val toolbarSlotsPatch = patch(
    name = "Change every toolbar button",
    description = "Tap any button on the Toolbar shortcut preview to change it, except the " +
        "menu. Also stops the animation when settings pages open.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    extendWith("extensions/extension.mpe")

    execute {
        ToolbarHomeOnCreate.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $STILL->install(Landroid/app/Activity;)V",
        )

        // Swap the button just before Firefox builds it.
        val middleware = mutableClassDefBy("$MIDDLEWARE;")
        listOf("buildNavigationActions", "buildEndBrowserActions").forEach { name ->
            val method = middleware.methods.firstOrNull { it.name == name }
                ?: throw PatchException("$name not found.")
            val code = method.instructionsOrNull?.toList() ?: throw PatchException("$name is empty.")
            val index = code.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name
                    ?.startsWith("buildAction") == true
            }
            val call = code.getOrNull(index) as? Instruction35c
                ?: throw PatchException("Button builder call not found in $name.")
            val action = call.registerD
            val swap = if (name == "buildNavigationActions") {
                "invoke-static { v$action }, $SLOTS->nav(Ljava/lang/Enum;)Ljava/lang/Enum;"
            } else {
                "invoke-static { v$action, v${call.registerF} }, $SLOTS->bar(Ljava/lang/Enum;Z)Ljava/lang/Enum;"
            }
            method.addInstructions(
                index,
                """
                    $swap
                    move-result-object v$action
                    check-cast v$action, $ACTION
                """,
            )
        }

        // Firefox only redraws these bars on navigation if its own shortcut is Back.
        // Always redraw, so that Back and Forward turn grey and active correctly.
        val observer = mutableClassDefBy("$MIDDLEWARE\$observePageNavigationStatus\$1\$2;")
        var removed = 0
        observer.methods.filter { it.name.startsWith("emit") }.forEach { method ->
            val code = method.instructionsOrNull?.toList() ?: return@forEach
            val checks = code.indices.filter {
                ((code[it] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "fromValue"
            }.mapNotNull { from ->
                (from until code.size).firstOrNull { code[it].opcode == Opcode.IF_NE }
            }
            checks.distinct().sortedDescending().forEach {
                method.removeInstruction(it)
                removed++
            }
        }
        if (removed != 2) throw PatchException("Expected two Back shortcut checks, found $removed.")

        // The same swap for the homepage, which builds its own navigation bar.
        val home = mutableClassDefBy("$HOME_MIDDLEWARE;")
        val build = home.methods.firstOrNull { it.name == "buildNavigationActions" }
            ?: throw PatchException("Homepage navigation bar builder not found.")
        val code = build.instructionsOrNull?.toList() ?: throw PatchException("Homepage builder is empty.")
        val index = code.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name
                ?.startsWith("buildHomeAction") == true
        }
        val action = (code.getOrNull(index) as? Instruction35c)?.registerD
            ?: throw PatchException("Homepage button builder call not found.")
        build.addInstructions(
            index,
            """
                invoke-static { v$action }, $SLOTS->nav(Ljava/lang/Enum;)Ljava/lang/Enum;
                move-result-object v$action
                check-cast v$action, $HOME_ACTION
            """,
        )

        // The preview has its own list for every button, so drop Firefox's list for the first one.
        val options = mutableClassDefBy("Lorg/mozilla/fenix/settings/ToolbarShortcutPreference;")
            .methods.firstOrNull { it.name == "getShortcutOptions" }
            ?: throw PatchException("Shortcut list not found.")
        options.addInstructions(
            0,
            """
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct { v0 }, Ljava/util/ArrayList;-><init>()V
                return-object v0
            """,
        )

        // Replace the pictures in Settings > Customize > Toolbar shortcut with tappable bars.
        mapOf(
            "toolbar_expanded_shortcut_preview" to ("expanded" to "selected_expanded_shortcut_icon"),
            "toolbar_simple_shortcut_preview" to ("simple" to "selected_simple_shortcut_icon"),
            "toolbar_simple_no_shortcut_preview" to ("none" to null),
        ).forEach { (file, info) ->
            val (type, icon) = info
            val layouts = listDecodableFiles("res/**").filter {
                it.startsWith("res/layout") && it.endsWith("/$file.xml")
            }
            if (layouts.isEmpty()) throw PatchException("Toolbar preview not found: $file")
            val child = if (icon == null) "" else
                """<ImageView android:id="@+id/$icon" android:layout_width="24dp" android:layout_height="24dp" />"""
            layouts.forEach {
                resourceFile(it).writeText(
                    """<app.template.extension.ToolbarPreview xmlns:android="http://schemas.android.com/apk/res/android" """ +
                        """android:layout_width="match_parent" android:layout_height="wrap_content" """ +
                        """android:layout_marginTop="16dp" android:tag="$type">$child</app.template.extension.ToolbarPreview>""",
                )
            }
        }
    }
}
