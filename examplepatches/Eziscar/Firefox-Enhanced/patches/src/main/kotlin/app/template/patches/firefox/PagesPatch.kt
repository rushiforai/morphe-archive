package app.template.patches.firefox

import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXT = "Lapp/template/extension"
private const val FENIX = "Lorg/mozilla/fenix"

private val PAGES_NIGHTLY = Compatibility(
    name = "Firefox Nightly",
    packageName = "org.mozilla.fenix",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF7139,
    targets = listOf(AppTarget(version = null, isExperimental = true)),
)

@Suppress("unused")
val settingsPagesPatch = patch(
    name = "Address bar and Navigation settings pages",
    description = "Moves those settings out of Customize into two pages of their own.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    extendWith("extensions/extension.mpe")

    execute {
        val pages = "$EXT/SettingsPages;"
        val fragment = mutableClassDefBy("$FENIX/settings/CustomizationFragment;")
        fun method(name: String) = fragment.methods.firstOrNull { it.name == name }
            ?: throw PatchException("$name not found.")

        method("onViewCreated").addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $pages->attach(Ljava/lang/Object;Landroid/view/View;)V",
        )

        val resume = method("onResume")
        val resumeCode = resume.instructionsOrNull!!.toList()
        val show = resumeCode.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "showToolbar"
        }
        val title = (resumeCode.getOrNull(show) as? Instruction35c)?.registerD
            ?: throw PatchException("Screen title not found.")
        resume.addInstructions(
            show,
            """
                invoke-static { p0, v$title }, $pages->title(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$title
            """,
        )

        // Open this screen again for a page, the same way it opens the menu editor.
        val click = method("onPreferenceTreeClick")
        val clickCode = click.instructionsOrNull!!.toList()
        val nav = clickCode.map { (it as? ReferenceInstruction)?.reference as? MethodReference }
        val go = nav.firstOrNull { it?.name == "nav\$default" }
            ?: throw PatchException("Navigation call not found.")
        val directions = nav.firstOrNull {
            it?.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == listOf("I")
        } ?: throw PatchException("Navigation target not found.")
        click.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $pages->click(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :usual
                sget v0, $FENIX/R${'$'}id;->customizationFragment:I
                new-instance v1, ${directions.definingClass}
                invoke-direct { v1, v0 }, ${directions.definingClass}-><init>(I)V
                invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
                invoke-static { p0, v0, v1 }, ${go.definingClass}->${go.name}(${go.parameterTypes.joinToString("")})${go.returnType}
                const/4 v0, 0x1
                return v0
            """,
            ExternalLabel("usual", click.getInstruction(0)),
        )

        var packageName = ""
        document("AndroidManifest.xml").use { packageName = it.documentElement.getAttribute("package") }

        document("res/xml/customization_preferences.xml").use { xml ->
            val root = xml.documentElement
            val all = root.getElementsByTagName("*")
            val groups = (0 until all.length).map { all.item(it) as Element }
                .filter { it.tagName.endsWith("PreferenceCategory") }
            fun group(title: String) = groups.firstOrNull { it.getAttribute("android:title").endsWith(title) }
                ?: throw PatchException("Settings group not found: $title")
            group("/preferences_tab_strip").setAttribute("android:key", "fxmods_cat_tabstrip")
            group("/preferences_gestures").setAttribute("android:key", "fxmods_cat_gestures")

            // A switch of the same kind as the page's own, for the "New tab opened" message.
            val switchTag = (0 until all.length).map { (all.item(it) as Element).tagName }
                .firstOrNull { it.contains("SwitchPreference") }
                ?: throw PatchException("No settings switch to copy.")
            val message = xml.createElement(switchTag)
            message.setAttribute("android:key", "fxmods_tab_message")
            message.setAttribute("android:title", "New tab message")
            message.setAttribute("android:defaultValue", "true")
            message.setAppAttribute("iconSpaceReserved", "false")
            group("/preferences_gestures").appendChild(message)

            val after = group("/preferences_theme").nextSibling
            listOf(
                Triple("fxmods_page_address", "Address bar", "Location and design"),
                Triple("fxmods_page_nav", "Navigation", "Toolbar buttons, navigation bar and gestures"),
            ).forEach { (key, name, summary) ->
                val row = xml.createElement("androidx.preference.Preference")
                row.setAttribute("android:key", key)
                row.setAttribute("android:title", name)
                row.setAttribute("android:summary", summary)
                row.setAppAttribute("iconSpaceReserved", "false")
                root.insertBefore(row, after)
            }

            // Sidebar settings, right after Theme. Opens the same screen as the bar options.
            val sidebar = xml.createElement("androidx.preference.Preference")
            sidebar.setAttribute("android:key", "fxmods_sidebar")
            sidebar.setAttribute("android:title", "Sidebar")
            sidebar.setAttribute("android:summary", "On or off, side and messages")
            sidebar.setAppAttribute("iconSpaceReserved", "false")
            val intent = xml.createElement("intent")
            intent.setAttribute("android:action", "sidebar")
            intent.setAttribute("android:targetPackage", packageName)
            intent.setAttribute("android:targetClass", PICKER)
            sidebar.appendChild(intent)
            root.insertBefore(sidebar, group("/preferences_theme").nextSibling)
        }
    }
}

@Suppress("unused")
val menuAndWallpaperPatch = patch(
    name = "Homepage menu, custom wallpapers and loading bar",
    description = "Homepage menu follows your menu choices, a Custom wallpaper section, and an " +
        "optional thin loading bar along the address bar.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    dependsOn(composeViewsPatch, browserStatePatch)

    extendWith("extensions/extension.mpe")

    execute {
        val menu = "$EXT/HomeMenu;"
        val sections = mutableClassDefBy("$FENIX/components/menu/configuration/HomeMenuConfiguration;")
            .methods.firstOrNull { it.name == "sections" } ?: throw PatchException("Homepage menu not found.")
        val code = sections.instructionsOrNull!!.toList()
        code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.reversed().forEach {
            val register = (code[it] as OneRegisterInstruction).registerA
            sections.addInstructions(
                it,
                """
                    invoke-static/range { v$register .. v$register }, $menu->apply(Ljava/util/ArrayList;)Ljava/util/ArrayList;
                    move-result-object v$register
                """,
            )
        }
        sections.addInstructions(0, "invoke-static/range { p1 .. p1 }, $menu->remember(Ljava/util/Map;)V")

        // The "Custom" section goes into the wallpaper page's own scrolling column, right
        // after the space at its top.
        val settings = "$FENIX/settings/wallpaper/WallpaperSettingsKt;"
        var found = false
        mutableClassDefBy(settings).methods.forEach methods@{ method ->
            val body = method.instructionsOrNull?.toList() ?: return@methods
            fun target(index: Int) =
                (body[index] as? ReferenceInstruction)?.reference as? MethodReference
            val list = body.indices.firstOrNull { target(it)?.name == "WallpaperThumbnails" }
                ?: return@methods
            if (method.name == "WallpaperThumbnails") return@methods
            val composer = target(list)!!.parameterTypes[4].toString()
            val space = (0 until list).firstOrNull {
                val call = target(it)
                body[it].opcode == Opcode.INVOKE_STATIC && call != null && call.returnType == "V" &&
                    call.parameterTypes.size == 2 && call.parameterTypes[0].toString() == composer
            } ?: throw PatchException("Wallpaper page layout not found.")
            val register = (body[space] as Instruction35c).registerC
            // The page's "selected" action and current wallpaper are passed in to this method.
            val parameters = method.parameterTypes.map { it.toString() }
            fun parameter(type: String) = parameters.indexOf(type).also {
                if (it < 0) throw PatchException("Wallpaper page parameter not found: $type")
            } + if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
            val onSelect = parameter("Lkotlin/jvm/functions/Function1;")
            val selected = parameter("Lorg/mozilla/fenix/wallpapers/Wallpaper;")
            method.addInstructions(
                space + 1,
                "invoke-static { v$register, p$onSelect, p$selected }, $EXT/Wallpapers;->" +
                    "section(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
            )
            found = true
        }
        if (!found) throw PatchException("Wallpaper page not found.")

        // Firefox's loading line is told its progress here; it gets 0 when ours is drawn.
        var progress = ""
        classDefForEach { if (it.sourceFile == "AnimatedProgressBar.kt" && it.methods.any { m ->
                m.name == "a" && m.parameterTypes.firstOrNull()?.toString() == "I" }) progress = it.type }
        if (progress.isEmpty()) throw PatchException("Loading bar not found.")
        mutableClassDefBy(progress).methods
            .first { it.name == "a" && it.parameterTypes.firstOrNull()?.toString() == "I" }
            .addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $EXT/LoadingBar;->progress(I)I
                    move-result p0
                """,
            )
    }
}
