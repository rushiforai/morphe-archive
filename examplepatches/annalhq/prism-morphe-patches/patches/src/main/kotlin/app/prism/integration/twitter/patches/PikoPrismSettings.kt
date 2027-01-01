package app.prism.integration.twitter.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val REGISTRY = "Lapp/morphe/extension/crimera/settings/SettingsRegistry;"
private const val HOST = "Lapp/morphe/extension/crimera/settings/SettingsHost;"
private const val SETTINGS_UI = "Lapp/morphe/extension/crimera/settings/SettingsUi;"
private const val PIKO_ACTIVITY = "app.morphe.extension.newx.settings.NewXSettingsActivity"
private const val PIKO_BUTTON = "Lapp/morphe/extension/crimera/ui/ButtonView;"
private const val SETTINGS_PACKAGE = "Lapp/prism/integration/twitter/settings/"
private const val PRISM_WIDGETS = "${SETTINGS_PACKAGE}PrismSettingsWidgets;"
private const val CONNECTION_FRAGMENT = "${SETTINGS_PACKAGE}PrismSettingsFragment;"
private const val TITLE_FRAGMENT = "${SETTINGS_PACKAGE}PrismTitleTemplateFragment;"
private const val STRING = "Ljava/lang/String;"
private const val CONTEXT = "Landroid/content/Context;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val EDIT_TEXT = "Landroid/widget/EditText;"
private const val REGISTER_CATEGORY = "registerCategory($STRING$STRING$STRING${STRING}I)V"
private const val REGISTER_SCREEN = "registerCustomScreen($STRING$STRING$STRING${STRING}I)V"
private const val CONFIGURE_SCREEN = "configureCustomScreen($STRING$STRING)V"

private const val REGISTER_TOGGLE = "registerToggle($STRING$STRING$STRING${STRING}I)V"
private const val CONFIGURE_TOGGLE = "configureToggle(${STRING}ZZ)V"
private const val READ_TOGGLE = "getBooleanOrDefault(${STRING}Z)Z"

private val logger = Logger.getLogger("PrismSettings")

private data class Widget(
    val name: String,
    val parameters: List<String>,
    val result: String,
    val hostResult: String = result,
) {
    fun signature(returnType: String) = "$name(${parameters.joinToString("")})$returnType"
}

private val widgets = listOf(
    Widget("backgroundColor", listOf(CONTEXT), "I"),
    Widget("titleText", listOf(CONTEXT), TEXT_VIEW),
    Widget("summaryText", listOf(CONTEXT), TEXT_VIEW),
    Widget("textInput", listOf(CONTEXT, CHAR_SEQUENCE, "I"), EDIT_TEXT),
    Widget("sheetButton", listOf(CONTEXT, CHAR_SEQUENCE), TEXT_VIEW, PIKO_BUTTON),
    Widget("dialogButton", listOf(CONTEXT, CHAR_SEQUENCE), TEXT_VIEW, PIKO_BUTTON),
)

internal fun installPikoPrismSettings(inlineMode: String?) {
    // Finalization sees the extensions and manifest entries installed by the selected patches.
    val registry = classDefByOrNull(REGISTRY) ?: return
    val pikoSettingsEnabled = resourceXml("AndroidManifest.xml").use { manifest ->
        manifest.elements("activity").any { it.attribute("android:name") == PIKO_ACTIVITY }
    }
    if (!pikoSettingsEnabled) return

    val registryMethods = registry.methods.filter { it.isPublicStatic() }.map { it.signature() }.toSet()
    val uiMethods = classDefByOrNull(SETTINGS_UI)?.methods
        ?.filter { it.isPublicStatic() }?.map { it.signature() }?.toSet().orEmpty()
    if (!registryMethods.containsAll(listOf("load()V", REGISTER_CATEGORY, REGISTER_SCREEN, CONFIGURE_SCREEN)) ||
        !uiMethods.containsAll(widgets.map { it.signature(it.hostResult) }) ||
        classDefByOrNull(PIKO_BUTTON)?.superclass != TEXT_VIEW
    ) {
        logger.warning("Prism Connection was skipped because the installed Piko Settings API is unsupported.")
        return
    }

    val load = mutableClassDefBy(registry).methods.single { it.signature() == "load()V" }
    val instructions = load.instructions
    val hostCall = instructions.indices.singleOrNull { index ->
        val instruction = instructions[index]
        instruction.opcode == Opcode.INVOKE_STATIC &&
            instruction.getReference<MethodReference>().toString() == "$HOST->require()$HOST" &&
            instructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
    }
    val freeze = instructions.indices.singleOrNull { index ->
        instructions[index].opcode == Opcode.INVOKE_STATIC &&
            instructions[index].getReference<MethodReference>().toString() == "$REGISTRY->freeze($HOST)V"
    }
    if (hostCall == null || freeze == null || freeze < hostCall + 2) {
        logger.warning("Prism Connection was skipped because the Piko Settings load hook could not be verified.")
        return
    }

    val prismMethods = mutableClassDefBy(PRISM_WIDGETS).methods
    val bindings = widgets.associateWith { widget ->
        prismMethods.singleOrNull { it.signature() == widget.signature(widget.result) }
            ?: throw PatchException("The Prism bundle is missing the ${widget.name} settings widget")
    }
    val labels = object {}.javaClass.getResourceAsStream("/prism/newx/values/prism_settings.xml")
        ?: throw PatchException("The Prism bundle is missing its settings labels")
    labels.use { readXml(it) }.use { source ->
        resourceXml("res/values/strings.xml").use { strings ->
            source.root.children.forEach { strings.root.appendCopy(it) }
        }
    }

    for ((widget, method) in bindings) {
        val oldSize = method.instructions.size
        val result = if (widget.result == "I") "" else "-object"
        method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p${widget.parameters.lastIndex}}, $SETTINGS_UI->${widget.signature(widget.hostResult)}
                move-result$result p0
                return$result p0
            """,
        )
        method.removeInstructions(method.instructions.size - oldSize, oldSize)
    }

    // Snapshot the registered value at startup so Compose never mixes old actions with new icons.
    val toggle = if (inlineMode == null) {
        ""
    } else if (!registryMethods.containsAll(listOf(REGISTER_TOGGLE, CONFIGURE_TOGGLE, READ_TOGGLE))) {
        logger.warning("The installed Piko Settings API does not support the Prism inline toggle.")
        ""
    } else {
        val key = "prism.settings.$inlineMode"
        load.addInstructions(freeze + 1, """
            const-string t0, "$key"
            const/16 t1, 0x1
            invoke-static/range {t0 .. t1}, $REGISTRY->$READ_TOGGLE
            move-result t0
            sput-boolean t0, $PRISM_ACTION->enabled:Z
        """)
        """
            const-string t1, "$key"
            const-string t2, "prism_settings_$inlineMode"
            const-string t3, "prism_settings_${inlineMode}_summary"
            const/16 t4, 0xc8
            invoke-static/range {t0 .. t4}, $REGISTRY->$REGISTER_TOGGLE
            const/16 t2, 0x1
            const/16 t3, 0x1
            invoke-static/range {t1 .. t3}, $REGISTRY->$CONFIGURE_TOGGLE
        """
    }

    // Register once, after the frozen check and before the registry is frozen.
    load.addInstructions(
        hostCall + 2,
        """
            const-string t0, "prism.settings"
            const-string t1, "prism_settings_title"
            const/16 t2, 0x0
            const-string t3, "$PRISM_DRAWABLE"
            const/16 t4, 1000
            invoke-static/range {t0 .. t4}, $REGISTRY->$REGISTER_CATEGORY

            const-string t1, "prism.settings.connection"
            const-string t2, "prism_settings_connection"
            const-string t3, "prism_settings_connection_summary"
            const/16 t4, 0x0
            invoke-static/range {t0 .. t4}, $REGISTRY->$REGISTER_SCREEN

            const-string t2, "$CONNECTION_FRAGMENT"
            invoke-static/range {t1 .. t2}, $REGISTRY->$CONFIGURE_SCREEN

            const-string t1, "prism.settings.title_template"
            const-string t2, "prism_settings_template"
            const-string t3, "prism_settings_template_summary"
            const/16 t4, 0x64
            invoke-static/range {t0 .. t4}, $REGISTRY->$REGISTER_SCREEN

            const-string t2, "$TITLE_FRAGMENT"
            invoke-static/range {t1 .. t2}, $REGISTRY->$CONFIGURE_SCREEN

            $toggle
        """,
    )
    logger.info("Added Prism Connection and Title template to Piko Settings.")
}

private fun MethodReference.signature() = "$name(${parameterTypes.joinToString("")})$returnType"

private fun Method.isPublicStatic() = AccessFlags.PUBLIC.isSet(accessFlags) && AccessFlags.STATIC.isSet(accessFlags)
