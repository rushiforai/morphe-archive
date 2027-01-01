package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import java.util.Properties
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val DIAGNOSTICS = "Lapp/voidhack/extension/applemusic/diagnostics/PatchDiagnostics;"
private const val SETTINGS = "Lapp/voidhack/extension/applemusic/library/PatchSettings;"

private const val BUILD_INFO = "Lapp/voidhack/extension/applemusic/diagnostics/BuildInfo;"

private object SettingsCreated : Fingerprint(
    definingClass = "Lcom/apple/android/music/settings2/fragment/SettingsFragment;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

private object SettingsItems : Fingerprint(
    definingClass = "Lcom/apple/android/music/settings2/model/SettingsViewModel;",
    name = "getPreferenceItems",
    returnType = "Ljava/util/List;",
)

internal fun settingsStrings(feature: String, file: String) = resourcePatch {
    execute {
        for (directory in listOf("values", "values-ja", "values-vi", "values-ko", "values-zh-rCN", "values-zh-rTW")) {
            val path = "/applemusic/$feature/$directory/$file.xml"
            val stream = SettingsCreated::class.java.getResourceAsStream(path)
            // Only some features ship the other languages.
            if (stream == null && directory !in listOf("values", "values-ja")) continue
            val destination = get("res/$directory/strings.xml", false)
            if (!destination.exists()) {
                destination.parentFile.mkdirs()
                destination.writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources/>")
            }
            checkNotNull(stream).use { input ->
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

private object AppleMusicBuild

private val settingsResources = resourcePatch {
    dependsOn(settingsStrings("settings", "strings"))
    execute {
        for (name in listOf("voidhack_settings_github.png", "voidhack_settings_nich87.webp")) {
            val path = "drawable-nodpi/$name"
            val destination = get("res/$path", false)
            destination.parentFile.mkdirs()
            checkNotNull(SettingsCreated::class.java.getResourceAsStream("/applemusic/settings/$path"))
                .use { input -> destination.outputStream().use { input.copyTo(it) } }
        }
    }
}

internal val appleMusicSettingsPatch = bytecodePatch {
    dependsOn(appleMusicLibraryBindings, settingsResources)

    finalize {
        val onCreate = mutableClassDefBy("Lcom/apple/android/music/AppleMusicApplication;").methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty()
        }
        fun hook(name: String) = "invoke-static/range {p0 .. p0}, $DIAGNOSTICS->$name(Landroid/app/Application;)V"
        checkNotNull(onCreate.implementation).instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .reversed()
            .forEach { (index, _) -> onCreate.addInstruction(index, hook("ensureCrashHandler")) }
        onCreate.addInstruction(0, hook("install"))

        // Finalizers run after every patch has executed, so the list is complete.
        val version = checkNotNull(
            AppleMusicBuild::class.java.getResourceAsStream("/applemusic/settings/build-info.properties"),
        ).bufferedReader().use { reader -> Properties().apply { load(reader) } }
        val json = """{"patchVersion":"${version.getProperty("patchVersion")}","gitCommit":"${version.getProperty("gitCommit")}","appliedPatches":${AppliedPatches.take(packageMetadata)}}"""
        val literal = json.replace("\\", "\\\\").replace("\"", "\\\"")
        mutableClassDefBy(BUILD_INFO).methods.single { it.name == "embedded" }
            .replaceInstruction(0, "const-string v0, \"$literal\"")
    }

    execute {
        SettingsCreated.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $SETTINGS->attach(Ljava/lang/Object;)V",
        )
        SettingsItems.method.apply {
            checkNotNull(implementation).instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .also { check(it.isNotEmpty()) { "No settings preference list return found" } }
                .reversed().forEach { (index, instruction) ->
                    val register = (instruction as OneRegisterInstruction).registerA
                    addInstructions(
                        index,
                        """
                            invoke-static/range {v$register .. v$register}, $SETTINGS->withEntry(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$register
                        """,
                    )
                }
        }
    }
}

internal val thirdPartyLicensesPatch = resourcePatch {
    dependsOn(appleMusicSettingsPatch)

    execute {
        for (name in listOf("LICENSE", "NOTICE", "THIRD_PARTY_LICENSES.md")) {
            val path = "licenses/$name"
            checkNotNull(SettingsCreated::class.java.getResourceAsStream("/$path")) {
                "Missing bundled license document $path"
            }.use { input ->
                get("assets/voidhack/$path", false).outputStream().use { input.copyTo(it) }
            }
        }
    }
}

internal fun BytecodePatchContext.enableSettingsEntry(name: String) {
    val flag = mutableClassDefBy(SETTINGS).methods.single {
        it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z"
    }
    flag.replaceInstruction(0, "const/4 v0, 0x1")
}
