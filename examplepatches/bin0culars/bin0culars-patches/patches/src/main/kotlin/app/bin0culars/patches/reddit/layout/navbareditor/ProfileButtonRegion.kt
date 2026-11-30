package app.bin0culars.patches.reddit.layout.navbareditor

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.NAV_BUTTONS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.NAVIGATION
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_NAVIGATION_SCREEN_INTERFACE =
    "Lapp/bin0culars/extension/reddit/NavigationBarEditorPatch\$NavigationScreenInterface;"

internal const val EXTENSION_PROFILE_BUTTON_CLASS =
    "Lapp/bin0culars/extension/reddit/NavigationProfileButtonPatch;"

private data class ButtonTargets(
    val accountSlotClass: MutableClass,
    val accountSlotMethod: MutableMethod,
    val buttonMethod: MethodReference,
    val buttonParameters: List<CharSequence>,
    val plainStyleField: Reference,
    val insertIndex: Int,
    val modifierRegister: Int,
    val composerRegister: Int,
    val loggedOutRegister: Int,
)

private fun findPlainStyleField(accountSlotMatch: Match, buttonSizeIndex: Int): Reference? =
    accountSlotMatch.originalMethod.implementation
        ?.instructions
        ?.toList()
        ?.getOrNull(buttonSizeIndex - 1)
        ?.takeIf { it.opcode == Opcode.SGET_OBJECT }
        ?.let { it as? ReferenceInstruction }
        ?.reference

private fun resolveButtonTargets(accountSlotMatch: Match): ButtonTargets? {
    val loggedOutMatch = accountSlotMatch.instructionMatches[1]
    val buttonMatch = accountSlotMatch.instructionMatches[3]
    val buttonMethod = buttonMatch.methodReference
    val buttonParameters = buttonMethod.parameterTypes

    // Hard-coded Compose flags below only fit this exact DS button signature.
    val signatureMatches = buttonParameters.size == 17 &&
        buttonParameters[10].toString() == "Lcom/reddit/ui/compose/ds/ButtonSize;" &&
        buttonParameters.takeLast(3).all { type -> type.toString() == "I" }

    val plainStyleField = if (signatureMatches) {
        findPlainStyleField(accountSlotMatch, accountSlotMatch.instructionMatches[2].index)
    } else {
        null
    } ?: return null

    val buttonStartRegister = accountSlotMatch.method
        .getInstruction<RegisterRangeInstruction>(buttonMatch.index)
        .startRegister

    return ButtonTargets(
        accountSlotClass = accountSlotMatch.classDef,
        accountSlotMethod = accountSlotMatch.method,
        buttonMethod = buttonMethod,
        buttonParameters = buttonParameters,
        plainStyleField = plainStyleField,
        insertIndex = loggedOutMatch.index + 2,
        modifierRegister = buttonStartRegister + 1,
        composerRegister = buttonStartRegister + 13,
        loggedOutRegister = accountSlotMatch.method
            .getInstruction<OneRegisterInstruction>(loggedOutMatch.index + 1)
            .registerA,
    )
}

private fun addOpenTabMethod(listBuilderClass: MutableClass, clickConstructor: Method) {
    val clickType = clickConstructor.definingClass
    listBuilderClass.apply {
        ImmutableMethod(
            type,
            "bin0_openTab",
            listOf(
                ImmutableMethodParameter("Ljava/lang/Object;", null, null),
                ImmutableMethodParameter("Ljava/lang/Object;", null, null),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    new-instance v0, $clickType
                    check-cast p1, ${clickConstructor.parameterTypes[1]}
                    check-cast p2, ${clickConstructor.parameterTypes[2]}
                    invoke-direct { v0, p0, p1, p2 }, $clickConstructor
                    invoke-virtual { v0 }, $clickType->invoke()Ljava/lang/Object;
                    return-void
                """,
            )
        }.also(methods::add)

        interfaces.add(EXTENSION_NAVIGATION_SCREEN_INTERFACE)
    }
}

private fun addDrawProfileButtonMethod(targets: ButtonTargets): MutableMethod =
    ImmutableMethod(
        targets.accountSlotClass.type,
        "bin0_drawProfileButton",
        listOf(
            ImmutableMethodParameter("Ljava/lang/Object;", null, null),
            ImmutableMethodParameter("Ljava/lang/Object;", null, null),
        ),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(20),
    ).toMutable().apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $EXTENSION_PROFILE_BUTTON_CLASS->isEnabled()Z
                move-result v0
                if-eqz v0, :disabled
                invoke-static { }, $EXTENSION_PROFILE_BUTTON_CLASS->getClick()Lkotlin/jvm/functions/Function0;
                move-result-object v1
                move-object/from16 v2, p0
                check-cast v2, ${targets.buttonParameters[1]}
                const/4 v3, 0x0
                invoke-static/range { p1 .. p1 }, $EXTENSION_PROFILE_BUTTON_CLASS->getIcon(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v4
                check-cast v4, ${targets.buttonParameters[3]}
                const/4 v5, 0x0
                const/4 v6, 0x0
                const/4 v7, 0x0
                const/4 v8, 0x0
                const/4 v9, 0x0
                sget-object v10, ${targets.plainStyleField}
                invoke-static { v10 }, $EXTENSION_PROFILE_BUTTON_CLASS->getBrandStyle(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v10
                check-cast v10, ${targets.buttonParameters[9]}
                sget-object v11, Lcom/reddit/ui/compose/ds/ButtonSize;->XSmall:Lcom/reddit/ui/compose/ds/ButtonSize;
                const/4 v12, 0x0
                const/4 v13, 0x0
                move-object/from16 v14, p1
                check-cast v14, ${targets.buttonParameters[13]}
                const/16 v15, 0xc30
                const/16 v16, 0x6
                const/16 v17, 0x19f4
                invoke-static/range { v1 .. v17 }, ${targets.buttonMethod}
                :disabled
                return-void
            """,
        )
    }.also(targets.accountSlotClass.methods::add)

private fun hookAccountSlot(
    targets: ButtonTargets,
    drawProfileButtonMethod: MutableMethod,
) {
    targets.accountSlotMethod.apply {
        val registerProvider = getFreeRegisterProvider(
            targets.insertIndex,
            2,
            targets.modifierRegister,
            targets.composerRegister,
            targets.loggedOutRegister,
        )
        val freeModifierRegister = registerProvider.getFreeRegister4Bit()
        val freeComposerRegister = registerProvider.getFreeRegister4Bit()

        addInstructions(
            targets.insertIndex,
            """
                move-object/from16 v$freeModifierRegister, v${targets.modifierRegister}
                move-object/from16 v$freeComposerRegister, v${targets.composerRegister}
                invoke-static { v$freeModifierRegister, v$freeComposerRegister }, $drawProfileButtonMethod
            """,
        )
    }
}

private fun enableProfileButton() {
    Fingerprint(
        definingClass = EXTENSION_PROFILE_BUTTON_CLASS,
        name = "isPatchIncluded",
    ).method.addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """,
    )

    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "nav_profile_top_bar",
            section = NAVIGATION,
            title = "Profile button in top bar",
            summary = "Removes You from the navigation bar and shows your avatar in the Home top bar. Restart Reddit to apply.",
            default = false,
            group = NAV_BUTTONS,
        ),
    )
}

internal fun applyProfileButtonIfSupported(
    tabModelType: String,
    listBuilderMatch: Match,
    tabClickMatch: Match,
    avatarIconMatch: Match,
    accountSlotMatch: Match,
) {
    val buttonTargets = resolveButtonTargets(accountSlotMatch) ?: return
    val avatarTargets = resolveAvatarTargets(tabModelType, avatarIconMatch) ?: return

    mutableClassDefBy(tabModelType).addInterfaceGetter(
        EXTENSION_NAVIGATION_TAB_INTERFACE,
        "bin0_getIcon",
        avatarTargets.iconField,
        "Ljava/lang/Object;",
    )
    addOpenTabMethod(listBuilderMatch.classDef, tabClickMatch.originalMethod)
    addAvatarIconFactory(avatarTargets)
    val drawProfileButtonMethod = addDrawProfileButtonMethod(buttonTargets)
    hookAccountSlot(buttonTargets, drawProfileButtonMethod)
    enableProfileButton()
}
