// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.patches.x.settings

import app.mypatches.patches.shared.Constants.X_EXTENSION
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val SETTINGS_PACKAGE = "app.mypatches.extension.x.settings"
private const val SETTINGS_ROW = "Lapp/mypatches/extension/x/settings/SettingsRow;"
private const val INCLUDED_PATCHES = "Lapp/mypatches/extension/x/settings/IncludedPatches;"
private const val LIST = "Ljava/util/List;"
private const val INTENT = "Landroid/content/Intent;"
private const val TITLE = "My Patches"

private object ApplicationOnCreateFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(methodCall(definingClass = "Landroid/app/Application;", name = "onCreate")),
    custom = { _, classDef -> classDef.superclass == "Landroid/app/Application;" },
)

private fun toStringFingerprint(label: String) =
    Fingerprint(
        name = "toString",
        returnType = "Ljava/lang/String;",
        parameters = emptyList(),
        filters = listOf(string(label)),
    )

/** The class whose data class `toString()` starts with [label]. */
private fun classByToString(label: String) = mutableClassDefBy(toStringFingerprint(label).method.definingClass)

private val settingsActivityPatch =
    resourcePatch {
        execute {
            document("AndroidManifest.xml").use { manifest ->
                val application = manifest.getElementsByTagName("application").item(0)
                val activity = manifest.createElement("activity")
                activity.setAttribute("android:name", "$SETTINGS_PACKAGE.SettingsActivity")
                activity.setAttribute("android:label", TITLE)
                activity.setAttribute("android:excludeFromRecents", "true")
                activity.setAttribute("android:exported", "false")
                application.appendChild(activity)
            }
        }
    }

/**
 * Adds a "My Patches" section with one row to X's settings, and the screen it opens. Piko adds its row
 * to X's own section and requires that code to be untouched, so this only extends the returned list.
 *
 * X builds the list as data: `listOf(SettingsListSection(rows = listOfNotNull(SettingsListItem(title,
 * subtitle, icon, ..., onClick, navigationTarget, ...), ...)))`, and opens a tapped row's
 * `NavigateToIntent(intent)` target itself.
 */
internal val settingsPatch =
    bytecodePatch {
        dependsOn(settingsActivityPatch)
        extendWith(X_EXTENSION)

        execute {
            ApplicationOnCreateFingerprint.method.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $SETTINGS_ROW->init(Landroid/content/Context;)V",
            )

            val row = classByToString("SettingsListItem(title=")
            val section = classByToString("SettingsListSection(title=")
            val navigateToIntent = classByToString("NavigateToIntent(intent=")

            // region SettingsRow.createSection(): new SettingsListSection(listOf(new SettingsListItem(...)))

            // The full constructor, not the one with Kotlin's default argument mask.
            val constructor =
                row.methods.filter { method ->
                    method.name == "<init>" && method.parameterTypes.last().toString() != "I"
                }.singleOrNull() ?: throw PatchException("X settings row constructor not found")
            val parameters = constructor.parameterTypes.map { it.toString() }
            val targetType =
                navigateToIntent.interfaces.singleOrNull()
                    ?: throw PatchException("X settings navigation target type not found")
            val iconType =
                parameters.singleOrNull { it.startsWith("Lcom/x/icons/") }
                    ?: throw PatchException("X settings row icon parameter not found")
            // Several unrelated classes print "Literal(text="; this one is a kind of the title's text type.
            val literalText =
                toStringFingerprint("Literal(text=").matchAll()
                    .map { mutableClassDefBy(it.method.definingClass) }
                    .singleOrNull { it.superclass == parameters.first() }
                    ?: throw PatchException("X literal text type not found for ${parameters.first()}")
            if (parameters.count { it == targetType } != 1) {
                throw PatchException("X settings row constructor changed: $constructor")
            }

            val icon = resourceId(ResourceType.DRAWABLE, "ic_vector_settings_slider")
            val rowRegister = 1
            val arguments =
                parameters.mapIndexed { index, type ->
                    val register = "v${rowRegister + 1 + index}"
                    when {
                        index == 0 -> """
                            const-string v0, "$TITLE"
                            new-instance $register, ${literalText.type}
                            invoke-direct {$register, v0}, ${literalText.type}-><init>(Ljava/lang/String;)V
                        """
                        type == iconType -> """
                            const v0, $icon
                            new-instance $register, $iconType
                            invoke-direct {$register, v0}, $iconType-><init>(I)V
                        """
                        type == targetType -> """
                            invoke-static {}, $SETTINGS_ROW->createIntent()$INTENT
                            move-result-object v0
                            new-instance $register, ${navigateToIntent.type}
                            invoke-direct {$register, v0}, ${navigateToIntent.type}-><init>($INTENT)V
                        """
                        type == "Z" || type.startsWith("L") -> "const/4 $register, 0x0"
                        else -> throw PatchException("X settings row constructor changed: $constructor")
                    }.trimIndent()
                }

            // SettingsListSection(title, subtitle, rows, defaultMask): only the rows are given.
            val sectionConstructor =
                section.methods.filter { method ->
                    val types = method.parameterTypes.map { it.toString() }
                    method.name == "<init>" && types.size == 4 && types[2] == LIST && types[3] == "I"
                }.singleOrNull() ?: throw PatchException("X settings section constructor not found")
            val sectionTypes = sectionConstructor.parameterTypes.joinToString("")

            val settingsRow = mutableClassDefBy(SETTINGS_ROW)
            settingsRow.methods.removeIf { it.name == "createSection" }
            settingsRow.methods.add(
                ImmutableMethod(
                    SETTINGS_ROW,
                    "createSection",
                    emptyList(),
                    "Ljava/lang/Object;",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(rowRegister + 1 + parameters.size, emptyList(), null, null),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                        |new-instance v$rowRegister, ${row.type}
                        |${arguments.joinToString("\n")}
                        |invoke-direct/range {v$rowRegister .. v${rowRegister + parameters.size}}, ${row.type}-><init>(${parameters.joinToString("")})V
                        |invoke-static {v$rowRegister}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)$LIST
                        |move-result-object v3
                        |new-instance v0, ${section.type}
                        |const/4 v1, 0x0
                        |const/4 v2, 0x0
                        |const/4 v4, 0x3
                        |invoke-direct {v0, v1, v2, v3, v4}, ${section.type}-><init>($sectionTypes)V
                        |return-object v0
                        """.trimMargin(),
                    )
                },
            )

            // endregion

            // region X's settings list: append the section to the returned list

            val builder =
                Fingerprint(
                    returnType = LIST,
                    parameters = emptyList(),
                    filters = listOf(
                        literal(resourceId(ResourceType.STRING, "settings_additional_resources_item_title")),
                    ),
                ).method
            val returnIndices =
                builder.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
            returnIndices.asReversed().forEach { index ->
                val register = (builder.instructions[index] as OneRegisterInstruction).registerA
                builder.addInstructions(
                    index,
                    """
                    invoke-static/range {v$register .. v$register}, $SETTINGS_ROW->addSection($LIST)$LIST
                    move-result-object v$register
                    """.trimIndent(),
                )
            }

            // endregion
        }
    }

/** Shows the switches of a patch in the settings screen. [method] is a method of IncludedPatches. */
internal fun includeInSettings(method: String) {
    val included =
        mutableClassDefBy(INCLUDED_PATCHES).methods.singleOrNull { it.name == method }
            ?: throw PatchException("IncludedPatches.$method not found")
    included.addInstructions(
        0,
        """
        const/4 v0, 0x1
        return v0
        """.trimIndent(),
    )
}
