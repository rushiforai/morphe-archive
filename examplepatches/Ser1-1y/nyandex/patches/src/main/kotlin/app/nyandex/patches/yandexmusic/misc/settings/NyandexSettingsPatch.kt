/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.nyandex.patches.yandexmusic.shared.Constants.COMPATIBILITY_YANDEX_MUSIC
import app.nyandex.patches.yandexmusic.shared.FUNCTION0
import app.nyandex.patches.yandexmusic.shared.STRING
import app.nyandex.patches.yandexmusic.util.fieldReference
import app.nyandex.patches.yandexmusic.util.hasStringConstant
import app.nyandex.patches.yandexmusic.util.instructionsList
import app.nyandex.patches.yandexmusic.util.methodReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexMusicNyandexSettings")

private const val SETTINGS_EXTENSION = "extensions/settings.mpe"
private const val NYANDEX_SETTINGS_CLASS = "Lapp/nyandex/extension/yandexmusic/settings/NyandexSettings;"
private const val SETTINGS_ENTRY_CLASS = "Lapp/nyandex/extension/yandexmusic/settings/SettingsEntry;"
private const val SETTINGS_ACTIVITY_CLASS = "Lapp/nyandex/extension/yandexmusic/settings/NyandexSettingsActivity;"
private const val ACTIVITY_CLASS = "Landroid/app/Activity;"

/**
 * The activity that shows the settings page: an empty debug activity the stock app already
 * declares. A root install mounts the patched APK over the stock one, so the system keeps the
 * stock manifest and never sees an activity a patch adds; this one it knows.
 * Keep in sync with `NyandexSettings.HOST_ACTIVITY`.
 */
private const val HOST_ACTIVITY = "ru.yandex.music.debug.DebugSettingsActivity"
private const val HOST_ACTIVITY_CLASS = "Lru/yandex/music/debug/DebugSettingsActivity;"
private const val SETTINGS_ROW_METHOD = "nyandexSettingsRow"

/** Makes `NyandexSettings.<name>()` return true, so the settings page shows that patch's section. */
internal fun enableSettingsSection(name: String) {
    mutableClassDefBy(NYANDEX_SETTINGS_CLASS).methods
        .single { it.name == name }
        .addInstructions(0, "const/4 v0, 0x1\nreturn v0")
}

/**
 * Compose test tags of settings blocks. The row goes on top of the first block found: "Offline and
 * downloads" opens the settings screen; the Collection block is the fallback.
 */
/** The Collection block draws a link row; its composables are reused for the Nyandex row. */
private const val COLLECTION_BLOCK_TAG = "collection_settings_block"

private val TOP_BLOCK_TAGS = listOf("offline_block", COLLECTION_BLOCK_TAG)

private const val INTEGER = "Ljava/lang/Integer;"

val nyandexSettingsPatch = patch(
    name = "Настройки Nyandex",
    description = "Добавляет страницу «Настройки Nyandex», которая открывается новой строкой вверху " +
        "настроек приложения. Там же показываются параметры патчей.",
) {
    compatibleWith(COMPATIBILITY_YANDEX_MUSIC)
    category("Главные")

    extendWith(SETTINGS_EXTENSION)

    execute {
        hostSettingsPage()
        resourceXml("AndroidManifest.xml").use { manifest ->
            val host = manifest.elements("activity").firstOrNull { it.attribute("android:name") == HOST_ACTIVITY }
                ?: throw PatchException("$HOST_ACTIVITY is not declared in the manifest")
            // Without a root install the manifest applies too: the app opts out of predictive
            // back, the settings page opts in for itself.
            host.setAttribute("android:label", "Nyandex")
            host.setAttribute("android:enableOnBackInvokedCallback", "true")
        }

        addSettingsRow()
        addVersion()
    }
}

/**
 * Turns the host activity into the settings page: the empty activity now extends
 * `NyandexSettingsActivity`, and its constructor calls that class's constructor.
 */
private fun hostSettingsPage() {
    val host = mutableClassDefBy(HOST_ACTIVITY_CLASS)
    if (host.superclass != ACTIVITY_CLASS || host.methods.any { it.name != "<init>" }) {
        throw PatchException("$HOST_ACTIVITY is no longer an empty activity")
    }
    host.setSuperClass(SETTINGS_ACTIVITY_CLASS)
    host.methods.filter { it.name == "<init>" }.forEach { constructor ->
        val index = constructor.instructionsList().indexOfFirst {
            it.opcode == Opcode.INVOKE_DIRECT && it.methodReference()?.let { ref ->
                ref.definingClass == ACTIVITY_CLASS && ref.name == "<init>"
            } == true
        }
        if (index < 0) throw PatchException("$HOST_ACTIVITY constructor does not call Activity()")
        val register = (constructor.instructionsList()[index] as FiveRegisterInstruction).registerC
        constructor.replaceInstruction(index, "invoke-direct {v$register}, $SETTINGS_ACTIVITY_CLASS-><init>()V")
    }
}

/**
 * The bundle's version, from the `Version` attribute of its manifest (`Name: Nyandex`), which
 * the build writes into the .mpp.
 */
private fun nyandexVersion(): String? {
    val manifests = object {}.javaClass.classLoader?.getResources("META-INF/MANIFEST.MF") ?: return null
    for (url in manifests) {
        val attributes = url.openStream().use { java.util.jar.Manifest(it).mainAttributes }
        if (attributes.getValue("Name") == "Nyandex") return attributes.getValue("Version")
    }
    return null
}

private val ABOUT_VERSION_STRINGS = setOf("about_version", "about_app_description")
private val ABOUT_STRING = Regex("""(<string name="([^"]+)"[^>]*>)(.*?)(</string>)""", RegexOption.DOT_MATCHES_ALL)
private val FIRST_ARGUMENT = Regex("""%(1\$)?s""")

/**
 * The settings page shows the bundle version under its title (`NyandexSettings.version()`), and
 * the app's About screen adds it after its own version: «Версия 2026.11.1 (Nyandex 1.13.0)».
 */
private fun addVersion() {
    val version = nyandexVersion()
    if (version == null) {
        logger.warning("The bundle version is unknown")
        return
    }
    mutableClassDefBy(NYANDEX_SETTINGS_CLASS).methods
        .single { it.name == "version" }
        .addInstructions(0, "const-string/jumbo v0, \"$version\"\nreturn-object v0")

    var changed = 0
    listDecodableFiles("res/values*/strings.xml").forEach { path ->
        val file = resourceFile(path)
        val text = file.readText()
        val updated = ABOUT_STRING.replace(text) { match ->
            val (open, name, value, close) = match.destructured
            if (name !in ABOUT_VERSION_STRINGS) return@replace match.value
            val argument = FIRST_ARGUMENT.find(value) ?: return@replace match.value
            changed++
            open + value.replaceRange(argument.range.last + 1, argument.range.last + 1, " (Nyandex $version)") + close
        }
        if (updated != text) file.writeText(updated)
    }
    logger.info("Nyandex $version: settings page and $changed About string(s)")
}

/** The app's settings composables the Nyandex row is drawn with. */
private class SettingsComposables(
    val composerType: String,
    val header: MethodReference,
    val row: MethodReference,
    val modifier: FieldReference,
    val icon: Int,
)

/**
 * The settings screen is a list of Compose blocks. Each block draws a section header with
 * `header(changed, composer, modifier, title)` and rows such as the link row
 * `row(title, subtitle, onClick, modifier, icon, composer, changed, default)`.
 *
 * A new static helper `nyandexSettingsRow(composer)` in the top block's class draws a "Nyandex"
 * header and a link row that opens the Nyandex settings page, with the app's own composables and
 * its own registers. The top block calls it right before drawing its own header, so the row is
 * the first item of the settings screen. The call only reads the composer register.
 */
private fun addSettingsRow() {
    val composables = findSettingsComposables()

    val (blockType, tag) = TOP_BLOCK_TAGS.firstNotNullOfOrNull { tag ->
        classDefByStrings(tag).singleOrNull()?.let { it.type to tag }
    } ?: throw PatchException("No settings block was found")

    val blockClass = mutableClassDefBy(blockType)
    val block = blockClass.methods.singleOrNull { it.hasStringConstant(tag) }
        ?: throw PatchException("Settings block method for $tag was not found")
    val instructions = block.instructionsList()

    val headerIndex = instructions.indexOfFirst { it.methodReference() == composables.header }
    if (headerIndex < 0) throw PatchException("The $tag settings block draws no section header")
    val composerRegister = (instructions[headerIndex] as? FiveRegisterInstruction)?.registerD
        ?: throw PatchException("The $tag settings block header call does not use five-register form")

    blockClass.methods.add(createRowHelper(blockType, composables))
    block.addInstructions(
        headerIndex,
        "invoke-static/range {v$composerRegister .. v$composerRegister}, " +
            "$blockType->$SETTINGS_ROW_METHOD(${composables.composerType})V",
    )

    logger.info("Added the Nyandex settings row to $blockType.${block.name} ($tag)")
}

private fun createRowHelper(owner: String, composables: SettingsComposables): MutableMethod {
    val helper = ImmutableMethod(
        owner,
        SETTINGS_ROW_METHOD,
        listOf(ImmutableMethodParameter(composables.composerType, null, null)),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(9),
    ).toMutable()

    // p0 (v8) is the composer. A new method starts at offset 0, so its own labels are safe.
    helper.addInstructions(
        0,
        """
            invoke-static {}, $SETTINGS_ENTRY_CLASS->header()$STRING
            move-result-object v0
            const/4 v1, 0x0
            const/4 v2, 0x0
            invoke-static {v1, p0, v2, v0}, ${composables.header}
            invoke-static {}, $SETTINGS_ENTRY_CLASS->onClick()Ljava/lang/Object;
            move-result-object v2
            if-eqz v2, :no_row
            check-cast v2, $FUNCTION0
            invoke-static {}, $SETTINGS_ENTRY_CLASS->title()$STRING
            move-result-object v0
            invoke-static {}, $SETTINGS_ENTRY_CLASS->subtitle()$STRING
            move-result-object v1
            sget-object v3, ${composables.modifier}
            const v4, ${composables.icon}
            invoke-static {v4}, $INTEGER->valueOf(I)$INTEGER
            move-result-object v4
            move-object v5, p0
            const/4 v6, 0x0
            const/4 v7, 0x0
            invoke-static/range {v0 .. v7}, ${composables.row}
            :no_row
            return-void
        """,
    )
    return helper
}

/** Resolve the header and link row composables, the empty modifier and the link icon. */
private fun findSettingsComposables(): SettingsComposables {
    val blockClass = classDefByStrings(COLLECTION_BLOCK_TAG).singleOrNull()
        ?: throw PatchException("Settings collection block was not found")
    val method = blockClass.methods.singleOrNull { it.hasStringConstant(COLLECTION_BLOCK_TAG) }
        ?: throw PatchException("Settings collection block method was not found")
    val instructions = method.instructionsList()

    // The composer is the fourth parameter of a block composable.
    val composerType = method.parameterTypes.getOrNull(3)?.toString()
        ?: throw PatchException("Unexpected settings block signature")

    val header = instructions.firstNotNullOfOrNull { instruction ->
        instruction.methodReference()?.takeIf { reference ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                reference.parameterTypes.map(Any::toString).let {
                    it.size == 4 && it[0] == "I" && it[1] == composerType && it[3] == STRING
                }
        }
    } ?: throw PatchException("Settings section header composable was not found")

    val rowIndex = instructions.indexOfFirst { instruction ->
        instruction.methodReference()?.parameterTypes?.map(Any::toString)?.let {
            it.size == 8 && it[0] == STRING && it[1] == STRING && it[2] == FUNCTION0 &&
                it[4] == INTEGER && it[5] == composerType && it[6] == "I" && it[7] == "I"
        } == true
    }
    if (rowIndex < 0) throw PatchException("Settings link row composable was not found")
    val row = instructions[rowIndex].methodReference()!!
    val modifierType = row.parameterTypes[3].toString()

    // The icon of the existing link row: `const vX, icon` + `Integer.valueOf(vX)` before it.
    val valueOfIndex = (rowIndex - 1 downTo 0).firstOrNull { index ->
        instructions[index].methodReference()?.let { it.definingClass == INTEGER && it.name == "valueOf" } == true
    } ?: throw PatchException("Integer.valueOf of the settings row icon was not found")
    val iconRegister = (instructions[valueOfIndex] as? FiveRegisterInstruction)?.registerC
        ?: throw PatchException("Integer.valueOf of the settings row icon does not use five-register form")
    val icon = (valueOfIndex - 1 downTo 0).firstNotNullOfOrNull { index ->
        val instruction = instructions[index]
        if (instruction is NarrowLiteralInstruction &&
            (instruction as OneRegisterInstruction).registerA == iconRegister
        ) {
            instruction.narrowLiteral
        } else {
            null
        }
    } ?: throw PatchException("Settings row icon was not found")

    // The empty modifier: a singleton object `sget-object Lxpk;->a:Lxpk;` that implements it.
    val modifier = instructions.mapNotNull { instruction ->
        if (instruction.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
        instruction.fieldReference()
    }.firstOrNull { field ->
        field.definingClass == field.type && classDefBy(field.type).interfaces.contains(modifierType)
    } ?: throw PatchException("Empty Compose modifier was not found")

    return SettingsComposables(composerType, header, row, modifier, icon)
}
