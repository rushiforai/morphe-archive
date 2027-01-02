package app.lowmist.patches.telegramx.misc.settings

import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Adds strings to the app, as pairs of a name and a text. Use them in extension code with ResourceUtils.getString().
 */
internal fun addStrings(vararg texts: Pair<String, String>) {
    resourceXml("res/values/strings.xml").use { strings ->
        texts.forEach { (name, value) ->
            strings.root.appendChild("string") {
                setAttribute("name", name)
                // Android removes an apostrophe or quote that is not escaped.
                text = value.replace("'", "\\'").replace("\"", "\\\"")
            }
        }
    }
}

/**
 * Shows a setting in the Low Mist settings. Call this from the execute block of a patch that depends on [settingsPatch].
 *
 * The order of the settings is in LowMistSettingsFragment.java.
 *
 * @param key The same key as in Settings.java.
 */
internal fun addSetting(key: String, title: String, summary: String) {
    addStrings(
        "${key}_title" to title,
        "${key}_summary" to summary
    )

    AddIncludedSettingsExtensionFingerprint.method.addInstructions(
        0,
        """
            const-string t0, "$key"
            invoke-interface { p0, t0 }, Ljava/util/List;->add(Ljava/lang/Object;)Z
        """
    )
}

/**
 * Adds "Low Mist" to the settings of Telegram X.
 */
internal val settingsPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        addStrings(
            "lowmist_settings_title" to "Low Mist",
            "lowmist_category_chats" to "Chats",
            "lowmist_category_archive" to "Archive",
            "lowmist_category_hiding" to "Hiding",
            "lowmist_category_sending" to "Sending",
            "lowmist_category_saving" to "Saving and forwarding",
            "lowmist_category_privacy" to "Privacy",
            "lowmist_category_notifications" to "Notifications",
            "lowmist_category_appearance" to "Appearance",
            "lowmist_category_app" to "App",
            "lowmist_category_backup" to "Backup",
            "lowmist_export_title" to "Export",
            "lowmist_export_summary" to "Save all Low Mist settings, custom names, archived chats, hidden people and hidden words to a file",
            "lowmist_export_done" to "Saved",
            "lowmist_import_title" to "Import",
            "lowmist_import_summary" to "Replace them with the ones of a file",
            "lowmist_import_done" to "Everything was imported. Restart Telegram X to use it.",
            "lowmist_import_wrong_file" to "This file has no Low Mist settings. Nothing was changed.",
            "lowmist_file_failed" to "The file could not be opened",
            "lowmist_no_file_picker" to "There is no app to choose a file",
            "lowmist_restart_message" to "Restart Telegram X to apply this change.",
            "lowmist_restart_now" to "Restart",
            "lowmist_restart_later" to "Later"
        )

        // The id of the new row.
        addId("lowmist_settings")

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.elements("application").first()
            listOf(
                "settings.LowMistSettingsActivity",
                "names.CustomNamesActivity",
                "archive.ArchiveChoicesActivity",
                "hiding.HiddenPeopleActivity"
            ).forEach { name ->
                application.appendChild("activity") {
                    setAttribute("android:name", EXTENSION_PACKAGE.drop(1).replace('/', '.') + ".$name")
                    setAttribute("android:exported", "false")
                }
            }
        }

        CreateSettingsRowsFingerprint.let {
            val (_, rowConstructor, addRow, separatorConstructor) = it.instructionMatches

            // The type of a row is a number. Take it from the code of the app, as it can change.
            fun typeOf(constructorIndex: Int): Int {
                val register = it.method.getInstruction(constructorIndex).registersUsed[1]
                return it.method.instructions.take(constructorIndex).lastOrNull { instruction ->
                    instruction is NarrowLiteralInstruction
                            && (instruction as OneRegisterInstruction).registerA == register
                }?.let { instruction -> (instruction as NarrowLiteralInstruction).narrowLiteral }
                    ?: throw PatchException("Could not find the type of a settings row")
            }

            val rowClass = rowConstructor.methodReference.definingClass

            CreateRowExtensionFingerprint.method.addInstructions(
                0,
                """
                    const/16 t1, ${typeOf(rowConstructor.index)}
                    new-instance t0, $rowClass
                    invoke-direct { t0, t1, p0, p1, p2 }, ${rowConstructor.methodReference}
                    return-object t0
                """
            )

            CreateSeparatorExtensionFingerprint.method.addInstructions(
                0,
                """
                    const/16 t1, ${typeOf(separatorConstructor.index)}
                    new-instance t0, $rowClass
                    invoke-direct { t0, t1 }, ${separatorConstructor.methodReference}
                    return-object t0
                """
            )

            val listRegister = addRow.instruction.registersUsed.first()
            it.method.addInstructions(
                addRow.index + 1,
                "invoke-static/range { v$listRegister .. v$listRegister }, " +
                        "$SETTINGS_EXTENSION_CLASS->addSettingsRow(Ljava/util/List;)V"
            )
        }

        SettingsRowClickedFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $SETTINGS_EXTENSION_CLASS->onRowClicked(Landroid/view/View;)Z
                move-result t0
                if-eqz t0, :original
                return-void
                :original
                nop
            """
        )
    }
}

/**
 * Adds a view id that extension code can find by its name.
 */
internal fun addId(name: String) {
    resourceXml("res/values/ids.xml").use { ids ->
        ids.root.appendChild("item") {
            setAttribute("type", "id")
            setAttribute("name", name)
        }
    }
}
