package app.ezorith.patches.bing.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.patch
import app.ezorith.patches.bing.shared.Constants.COMPATIBILITY_BING
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SETTING_ITEM_TYPE = "Lcom/microsoft/sapphire/features/settings/model/SettingItemType;"

/**
 * Adds the extension that stores the Morphe Settings switches. Patches that can be switched
 * off depend on this. Without [morpheSettingsPatch] there is no way to change the switches,
 * so every patch stays on.
 */
internal val morpheSettingsExtensionPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")
}

/**
 * Adds "Morphe Settings" to Bing's settings, under Advanced. It opens a dialog with an on/off
 * switch for each applied patch.
 */
@Suppress("unused")
val morpheSettingsPatch = patch(
    name = "Morphe Settings",
    description = "Adds Morphe Settings to Bing's settings, under Advanced, " +
        "to switch the other patches on or off without patching again.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BING)

    dependsOn(morpheSettingsExtensionPatch)

    execute {
        // Rows are the settings item class (obfuscated as `j8s`), built by its constructor:
        // (Page, SettingItemType, title, titleResId, subTitle, subTitleResId, hint, settingName,
        //  selected, checked, iconResId, SignState, subscribeInfo, visible, enabled, relatedPages,
        //  canvasExcluded, clickCommand, onClick, defaults mask). A mask bit set uses the default.
        val itemsMethod = SettingsPageItemsFingerprint.method
        val itemsInstructions = itemsMethod.implementation!!.instructions.toList()
        val constructor = itemsInstructions.firstOrNull {
            it.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                it.getReference<MethodReference>()?.let { method ->
                    method.name == "<init>" && method.parameterTypes.size == 20 &&
                        method.parameterTypes[1] == SETTING_ITEM_TYPE
                } == true
        }?.getReference<MethodReference>()
            ?: throw PatchException("Could not find the settings item constructor")
        val itemType = constructor.definingClass
        val constructorSmali = "$itemType-><init>(${constructor.parameterTypes.joinToString("")})V"

        // The row is built where the method returns, when only the list (v0) is still in use.
        // Registers v8 to v28 hold the 21 constructor arguments, as they do in the original code.
        val returnIndex = itemsInstructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        val listRegister = (itemsInstructions[returnIndex] as OneRegisterInstruction).registerA
        if (listRegister != 0 || itemsMethod.implementation!!.registerCount < 30) {
            throw PatchException("Unexpected registers in the settings page")
        }

        // Defaults for every argument except type, title, titleResId, settingName and icon,
        // like Bing's own About row, but with no page so the click reaches the extension.
        val defaultsMask = 0x00fff6f1

        itemsMethod.addInstructions(
            returnIndex,
            """
                new-instance v8, $itemType
                const/4 v9, 0x0
                sget-object v10, $SETTING_ITEM_TYPE->TouchableSettingItem:$SETTING_ITEM_TYPE
                const-string v11, "Morphe Settings"
                const/4 v12, 0x0
                const/4 v13, 0x0
                const/4 v14, 0x0
                const/4 v15, 0x0
                const-string v16, "morphe_settings"
                const/16 v17, 0x0
                const/16 v18, 0x0
                invoke-static {}, $EXTENSION_CLASS->getIconResId()Ljava/lang/Integer;
                move-result-object v19
                const/16 v20, 0x0
                const/16 v21, 0x0
                const/16 v22, 0x0
                const/16 v23, 0x0
                const/16 v24, 0x0
                const/16 v25, 0x0
                const/16 v26, 0x0
                const/16 v27, 0x0
                const v28, $defaultsMask
                invoke-direct/range {v8 .. v28}, $constructorSmali

                # Insert it before the last row, the Mini apps section, so it follows About.
                invoke-virtual {v0}, Ljava/util/ArrayList;->size()I
                move-result v9
                add-int/lit8 v9, v9, -0x1
                if-gez v9, :index_ok
                const/4 v9, 0x0
                :index_ok
                invoke-virtual {v0, v9, v8}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V
            """,
        )

        // The row's settingName field: read just before Bing compares it with "ClearData".
        val buttonClick = SettingsButtonClickFingerprint.method
        val buttonInstructions = buttonClick.implementation!!.instructions.toList()
        val clearDataIndex = buttonInstructions.indexOfFirst {
            it.opcode == Opcode.CONST_STRING && it.getReference<StringReference>()?.string == "ClearData"
        }
        val settingNameField = buttonInstructions.subList(0, clearDataIndex).last {
            it.opcode == Opcode.IGET_OBJECT &&
                it.getReference<FieldReference>()?.let { field ->
                    field.definingClass == itemType && field.type == "Ljava/lang/String;"
                } == true
        }.getReference<FieldReference>()!!
        val settingNameSmali = "$itemType->${settingNameField.name}:Ljava/lang/String;"

        // Let the extension handle clicks on its own row before Bing does.
        listOf(buttonClick, SettingsSwitchClickFingerprint.method).forEach { method ->
            hookSettingClick(method, itemType, settingNameSmali)
        }
    }
}

private fun hookSettingClick(method: MutableMethod, itemType: String, settingNameSmali: String) {
    val itemField = method.implementation!!.instructions.first {
        it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.type == itemType
    }.getReference<FieldReference>()!!
    val itemFieldSmali = "${itemField.definingClass}->${itemField.name}:$itemType"

    if (method.implementation!!.registerCount - 2 < 2) {
        throw PatchException("Not enough registers in ${method.definingClass}->onClick")
    }

    method.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, $itemFieldSmali
            if-eqz v0, :not_handled
            iget-object v0, v0, $settingNameSmali
            move-object/from16 v1, p1
            invoke-static {v1, v0}, $EXTENSION_CLASS->onSettingClick(Landroid/view/View;Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :not_handled
            return-void
            :not_handled
            nop
        """,
    )
}

/**
 * Lists the patch with this key in Morphe Settings. Call it from a patch that depends on
 * [morpheSettingsExtensionPatch].
 */
internal fun registerMorpheSetting(key: String) {
    val method = RegisterPatchesFingerprint.method
    // The method has no parameters, so v0 is a local.
    if (method.implementation!!.registerCount < 1) {
        throw PatchException("No register in ${method.definingClass}->registerPatches")
    }
    method.addInstructions(
        0,
        """
            const-string v0, "$key"
            invoke-static {v0}, $EXTENSION_CLASS->include(Ljava/lang/String;)V
        """,
    )
}

/**
 * Smali that jumps to [skipLabel] when the patch with this key is switched off in Morphe Settings.
 * Uses [register], which must be a free register in v0 to v15.
 */
internal fun skipIfDisabledSmali(key: String, register: Int, skipLabel: String) = """
    const-string v$register, "$key"
    invoke-static {v$register}, $EXTENSION_CLASS->isEnabled(Ljava/lang/String;)Z
    move-result v$register
    if-eqz v$register, :$skipLabel
"""
