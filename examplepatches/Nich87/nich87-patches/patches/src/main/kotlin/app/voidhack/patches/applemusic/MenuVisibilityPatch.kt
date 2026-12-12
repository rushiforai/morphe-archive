package app.voidhack.patches.applemusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val menuStrings = resourcePatch {
    execute {
        for (directory in listOf("values", "values-ja")) {
            val path = "/applemusic/menus/$directory/strings.xml"
            checkNotNull(LibrarySettingsCreated::class.java.getResourceAsStream(path)).use { input ->
                document(input).use { source ->
                    document("res/$directory/strings.xml").use { target ->
                        val strings = source.getElementsByTagName("string")
                        for (index in 0 until strings.length) {
                            target.documentElement.appendChild(target.importNode(strings.item(index), true))
                        }
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val bottomBarVisibilityPatch = bytecodePatch(
    name = "Hide bottom bar tabs",
    description = "Choose which tabs appear in the phone bottom bar and tablet navigation in Apple Music settings.",
    default = false,
) {
    compatibleWith(Compatibility(
        name = "Apple Music",
        packageName = "com.apple.android.music",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFA243C,
        targets = listOf(
            AppTarget(version = "7.0.3", versionCode = 1626),
            AppTarget(version = "7.1.0-beta", versionCode = 1629),
        ),
    ))
    dependsOn(appleMusicLibraryBindings, menuStrings, navigationMenuPatch)
    execute {
        AppleMusicAppOnCreate.method.apply {
            val superCall = instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
            check(superCall >= 0) { "Missing AppleMusicApplication super.onCreate." }
            addInstruction(superCall + 1,
                "invoke-static/range {p0 .. p0}, Lapp/voidhack/extension/applemusic/menus/MenuVisibility;->initialize(Landroid/content/Context;)V")
        }
        LibrarySettingsCreated.method.addInstruction(0,
            "invoke-static/range {p0 .. p0}, Lapp/voidhack/extension/applemusic/library/LibrarySettings;->attach(Ljava/lang/Object;)V")
        LibrarySettingsItems.method.apply {
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.reversed().forEach { (index, instruction) ->
                val reg = (instruction as OneRegisterInstruction).registerA
                addInstructions(index, """
                    invoke-static/range {v$reg .. v$reg}, Lapp/voidhack/extension/applemusic/library/MenuSettings;->withMenus(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$reg
                """)
            }
        }
    }
}
