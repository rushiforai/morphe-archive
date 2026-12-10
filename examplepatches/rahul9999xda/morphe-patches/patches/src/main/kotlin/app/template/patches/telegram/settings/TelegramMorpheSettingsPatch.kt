package app.template.patches.telegram.settings

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.Telegram1340ApplicationOnCreateFingerprint
import app.template.patches.telegram.Telegram1344ProfileActivityCreateViewAndroidFingerprint
import app.template.patches.telegram.Telegram1344ProfileActivityCreateViewWebFingerprint
import app.template.patches.telegram.Telegram1344ProfileActivityUserIdFieldFingerprint
import app.template.patches.telegram.Telegram1344UserConfigClientIdAndroidFieldFingerprint
import app.template.patches.telegram.Telegram1344UserConfigClientIdWebFieldFingerprint
import app.template.patches.telegram.Telegram1344NativeSettingsBuilderAndroidFingerprint
import app.template.patches.telegram.Telegram1344NativeSettingsBuilderWebFingerprint
import app.template.patches.telegram.Telegram1344NativeSettingsClickAndroidFingerprint
import app.template.patches.telegram.Telegram1344NativeSettingsClickWebFingerprint
import app.template.patches.telegram.Telegram1344SettingsRowBindWebFingerprint
import app.template.patches.telegram.Telegram1344SettingsRowBindAndroidFingerprint
import app.template.patches.telegram.Telegram1344ProcessUpdateArrayAndroidFingerprint
import app.template.patches.telegram.Telegram1344ProcessUpdateArrayWebFingerprint
import app.template.patches.telegram.Telegram1344MessageObjectAndroidCanForwardFingerprint
import app.template.patches.telegram.Telegram1344MessageObjectWebCanForwardFingerprint
import app.template.patches.telegram.Telegram1344AccountInstanceAndroidFactoryFingerprint
import app.template.patches.telegram.Telegram1344AccountInstanceWebFactoryFingerprint
import app.template.patches.telegram.Telegram1344SendHelperAndroidInstanceFingerprint
import app.template.patches.telegram.Telegram1344SendHelperWebInstanceFingerprint
import app.template.patches.telegram.Telegram1344SendHelperAndroidForwardFingerprint
import app.template.patches.telegram.Telegram1344SendHelperWebForwardFingerprint
import app.template.patches.telegram.Telegram1344ForwardOptionsAndroidDefaultFingerprint
import app.template.patches.telegram.Telegram1344ForwardOptionsWebDefaultFingerprint
import app.template.patches.telegram.Telegram1344SendHelperAndroidCopyFingerprint
import app.template.patches.telegram.Telegram1344SendHelperWebCopyFingerprint
import app.template.patches.telegram.Telegram1344SendHelperAndroidCopySendFingerprint
import app.template.patches.telegram.Telegram1344SendHelperWebCopySendFingerprint
import app.template.patches.telegram.Telegram1344SendHelperAndroidTextCopyFingerprint
import app.template.patches.telegram.Telegram1344SendHelperWebTextCopyFingerprint
import app.template.patches.telegram.Telegram1344ApplicationOnCreateFingerprint
import app.template.patches.telegram.Telegram1343ProfileActivityCreateViewAndroidFingerprint
import app.template.patches.telegram.Telegram1343ProfileActivityCreateViewWebFingerprint
import app.template.patches.telegram.Telegram1343SettingsRowsWebFingerprint
import app.template.patches.telegram.Telegram1343SettingsAdapterRebuildAndroidFingerprint
import app.template.patches.telegram.Telegram1343SettingsRowClickWebFingerprint
import app.template.patches.telegram.Telegram1343SettingsRowBindWebFingerprint
import app.template.patches.telegram.Telegram1343SettingsRowFactoryWebFingerprint
import app.template.patches.telegram.Telegram1343ProfileActivityUserIdFieldFingerprint
import app.template.patches.telegram.Telegram1343UserConfigClientIdAndroidFieldFingerprint
import app.template.patches.telegram.Telegram1343UserConfigClientIdWebFieldFingerprint
import app.template.patches.telegram.Telegram1343ApplicationOnCreateFingerprint
import app.template.patches.telegram.Telegram1343NotificationCenterAndroidGetInstanceFingerprint
import app.template.patches.telegram.Telegram1343NotificationCenterAndroidAddObserverFingerprint
import app.template.patches.telegram.Telegram1343NotificationCenterAndroidDelegateFingerprint
import app.template.patches.telegram.Telegram1343NotificationCenterAndroidPostFingerprint
import app.template.patches.telegram.Telegram1343NotificationCenterWebGetInstanceFingerprint
import app.template.patches.telegram.Telegram1343NotificationCenterWebAddObserverFingerprint
import app.template.patches.telegram.Telegram1343NotificationCenterWebDelegateFingerprint
import app.template.patches.telegram.Telegram1343NotificationCenterWebPostFingerprint
import app.template.patches.telegram.Telegram1343MessageNotificationAndroidFingerprint
import app.template.patches.telegram.Telegram1343MessageNotificationWebFingerprint
import app.template.patches.telegram.Telegram1343MessageObjectAndroidOwnerFieldFingerprint
import app.template.patches.telegram.Telegram1343MessageObjectAndroidTextFieldFingerprint
import app.template.patches.telegram.Telegram1343MessageObjectWebOwnerFieldFingerprint
import app.template.patches.telegram.Telegram1343MessageObjectWebTextFieldFingerprint
import app.template.patches.telegram.Telegram1343MessageObjectAndroidCanForwardFingerprint
import app.template.patches.telegram.Telegram1343MessageObjectWebCanForwardFingerprint
import app.template.patches.telegram.Telegram1343AccountInstanceAndroidFactoryFingerprint
import app.template.patches.telegram.Telegram1343AccountInstanceWebFactoryFingerprint
import app.template.patches.telegram.Telegram1343SendHelperAndroidInstanceFingerprint
import app.template.patches.telegram.Telegram1343SendHelperWebInstanceFingerprint
import app.template.patches.telegram.Telegram1343SendHelperAndroidForwardFingerprint
import app.template.patches.telegram.Telegram1343SendHelperWebForwardFingerprint
import app.template.patches.telegram.Telegram1343ForwardOptionsAndroidDefaultFingerprint
import app.template.patches.telegram.Telegram1343ForwardOptionsWebDefaultFingerprint
import app.template.patches.telegram.Telegram1343SendHelperAndroidCopyFingerprint
import app.template.patches.telegram.Telegram1343SendHelperWebCopyFingerprint
import app.template.patches.telegram.Telegram1343SendHelperAndroidCopySendFingerprint
import app.template.patches.telegram.Telegram1343SendHelperWebCopySendFingerprint
import app.template.patches.telegram.Telegram1343SendHelperAndroidTextCopyFingerprint
import app.template.patches.telegram.Telegram1343SendHelperWebTextCopyFingerprint
import app.template.patches.telegram.Telegram1342ProfileActivityCreateViewAndroidFingerprint
import app.template.patches.telegram.Telegram1342ProfileActivityCreateViewWebFingerprint
import app.template.patches.telegram.Telegram1342ProfileActivityUserIdFieldFingerprint
import app.template.patches.telegram.Telegram1342UserConfigClientIdAndroidFieldFingerprint
import app.template.patches.telegram.Telegram1342UserConfigClientIdWebFieldFingerprint
import app.template.patches.telegram.Telegram1342ApplicationOnCreateFingerprint
import app.template.patches.telegram.Telegram1342NotificationCenterAndroidGetInstanceFingerprint
import app.template.patches.telegram.Telegram1342NotificationCenterAndroidAddObserverFingerprint
import app.template.patches.telegram.Telegram1342NotificationCenterAndroidDelegateFingerprint
import app.template.patches.telegram.Telegram1342NotificationCenterAndroidPostFingerprint
import app.template.patches.telegram.Telegram1342NotificationCenterWebGetInstanceFingerprint
import app.template.patches.telegram.Telegram1342NotificationCenterWebAddObserverFingerprint
import app.template.patches.telegram.Telegram1342NotificationCenterWebDelegateFingerprint
import app.template.patches.telegram.Telegram1342NotificationCenterWebPostFingerprint
import app.template.patches.telegram.Telegram1342MessageNotificationAndroidFingerprint
import app.template.patches.telegram.Telegram1342MessageNotificationWebFingerprint
import app.template.patches.telegram.Telegram1342MessageObjectAndroidOwnerFieldFingerprint
import app.template.patches.telegram.Telegram1342MessageObjectAndroidTextFieldFingerprint
import app.template.patches.telegram.Telegram1342MessageObjectWebOwnerFieldFingerprint
import app.template.patches.telegram.Telegram1342MessageObjectWebTextFieldFingerprint
import app.template.patches.telegram.Telegram1342MessageObjectAndroidCanForwardFingerprint
import app.template.patches.telegram.Telegram1342MessageObjectWebCanForwardFingerprint
import app.template.patches.telegram.Telegram1342AccountInstanceAndroidFactoryFingerprint
import app.template.patches.telegram.Telegram1342AccountInstanceWebFactoryFingerprint
import app.template.patches.telegram.Telegram1342SendHelperAndroidInstanceFingerprint
import app.template.patches.telegram.Telegram1342SendHelperWebInstanceFingerprint
import app.template.patches.telegram.Telegram1342SendHelperAndroidForwardFingerprint
import app.template.patches.telegram.Telegram1342SendHelperWebForwardFingerprint
import app.template.patches.telegram.Telegram1342ForwardOptionsAndroidDefaultFingerprint
import app.template.patches.telegram.Telegram1342ForwardOptionsWebDefaultFingerprint
import app.template.patches.telegram.Telegram1342SendHelperAndroidCopyFingerprint
import app.template.patches.telegram.Telegram1342SendHelperWebCopyFingerprint
import app.template.patches.telegram.Telegram1342SendHelperAndroidCopySendFingerprint
import app.template.patches.telegram.Telegram1342SendHelperWebCopySendFingerprint
import app.template.patches.telegram.Telegram1342SendHelperAndroidTextCopyFingerprint
import app.template.patches.telegram.Telegram1342SendHelperWebTextCopyFingerprint
import app.template.patches.telegram.Telegram1341ProfileActivityCreateViewFingerprint
import app.template.patches.telegram.Telegram1341ProfileActivityUserIdFieldFingerprint
import app.template.patches.telegram.Telegram1341UserConfigClientIdAndroidFieldFingerprint
import app.template.patches.telegram.Telegram1341UserConfigClientIdWebFieldFingerprint
import app.template.patches.telegram.Telegram1341ApplicationOnCreateFingerprint
import app.template.patches.telegram.Telegram1341NotificationCenterAndroidGetInstanceFingerprint
import app.template.patches.telegram.Telegram1341NotificationCenterAndroidAddObserverFingerprint
import app.template.patches.telegram.Telegram1341NotificationCenterAndroidDelegateFingerprint
import app.template.patches.telegram.Telegram1341NotificationCenterAndroidPostFingerprint
import app.template.patches.telegram.Telegram1341NotificationCenterWebGetInstanceFingerprint
import app.template.patches.telegram.Telegram1341NotificationCenterWebAddObserverFingerprint
import app.template.patches.telegram.Telegram1341NotificationCenterWebDelegateFingerprint
import app.template.patches.telegram.Telegram1341NotificationCenterWebPostFingerprint
import app.template.patches.telegram.Telegram1341MessageNotificationAndroidFingerprint
import app.template.patches.telegram.Telegram1341MessageNotificationWebFingerprint
import app.template.patches.telegram.Telegram1341MessageObjectAndroidOwnerFieldFingerprint
import app.template.patches.telegram.Telegram1341MessageObjectAndroidTextFieldFingerprint
import app.template.patches.telegram.Telegram1341MessageObjectWebOwnerFieldFingerprint
import app.template.patches.telegram.Telegram1341MessageObjectWebTextFieldFingerprint
import app.template.patches.telegram.Telegram1341MessageObjectAndroidCanForwardFingerprint
import app.template.patches.telegram.Telegram1341MessageObjectWebCanForwardFingerprint
import app.template.patches.telegram.Telegram1341AccountInstanceAndroidFactoryFingerprint
import app.template.patches.telegram.Telegram1341AccountInstanceWebFactoryFingerprint
import app.template.patches.telegram.Telegram1341SendHelperAndroidInstanceFingerprint
import app.template.patches.telegram.Telegram1341SendHelperWebInstanceFingerprint
import app.template.patches.telegram.Telegram1341SendHelperAndroidForwardFingerprint
import app.template.patches.telegram.Telegram1341SendHelperWebForwardFingerprint
import app.template.patches.telegram.Telegram1341ForwardOptionsAndroidDefaultFingerprint
import app.template.patches.telegram.Telegram1341ForwardOptionsWebDefaultFingerprint
import app.template.patches.telegram.Telegram1341SendHelperAndroidCopyFingerprint
import app.template.patches.telegram.Telegram1341SendHelperWebCopyFingerprint
import app.template.patches.telegram.Telegram1341SendHelperAndroidCopySendFingerprint
import app.template.patches.telegram.Telegram1341SendHelperWebCopySendFingerprint
import app.template.patches.telegram.Telegram1341SendHelperAndroidTextCopyFingerprint
import app.template.patches.telegram.Telegram1341SendHelperWebTextCopyFingerprint
import app.template.patches.telegram.Telegram1340MorpheSettingsRowsNormalFingerprint
import app.template.patches.telegram.Telegram1340MorpheSettingsRowsWebFingerprint
import app.template.patches.telegram.TelegramR8ApplicationOnCreateNormalFingerprint
import app.template.patches.telegram.TelegramR8ApplicationOnCreateWebFingerprint
import app.template.patches.telegram.TelegramR8MorpheSettingsRowsNormalFingerprint
import app.template.patches.telegram.TelegramR8MorpheSettingsRowsWebFingerprint
import app.template.patches.telegram.Telegram1340AccountInstanceAndroidFactoryFingerprint
import app.template.patches.telegram.Telegram1340AccountInstanceWebFactoryFingerprint
import app.template.patches.telegram.Telegram1340MessageNotificationAndroidFingerprint
import app.template.patches.telegram.Telegram1340MessageNotificationWebFingerprint
import app.template.patches.telegram.Telegram1340MessageObjectAndroidCanForwardFingerprint
import app.template.patches.telegram.Telegram1340MessageObjectWebCanForwardFingerprint
import app.template.patches.telegram.Telegram1340NotificationCenterAndroidAddObserverFingerprint
import app.template.patches.telegram.Telegram1340NotificationCenterAndroidDelegateFingerprint
import app.template.patches.telegram.Telegram1340NotificationCenterAndroidGetInstanceFingerprint
import app.template.patches.telegram.Telegram1340NotificationCenterAndroidPostFingerprint
import app.template.patches.telegram.Telegram1340NotificationCenterWebAddObserverFingerprint
import app.template.patches.telegram.Telegram1340NotificationCenterWebDelegateFingerprint
import app.template.patches.telegram.Telegram1340NotificationCenterWebGetInstanceFingerprint
import app.template.patches.telegram.Telegram1340NotificationCenterWebPostFingerprint
import app.template.patches.telegram.Telegram1340ForwardOptionsAndroidDefaultFingerprint
import app.template.patches.telegram.Telegram1340ForwardOptionsWebDefaultFingerprint
import app.template.patches.telegram.Telegram1340SendHelperAndroidCopyFingerprint
import app.template.patches.telegram.Telegram1340SendHelperAndroidCopySendFingerprint
import app.template.patches.telegram.Telegram1340SendHelperAndroidForwardFingerprint
import app.template.patches.telegram.Telegram1340SendHelperAndroidInstanceFingerprint
import app.template.patches.telegram.Telegram1340SendHelperAndroidTextCopyFingerprint
import app.template.patches.telegram.Telegram1340SendHelperWebCopyFingerprint
import app.template.patches.telegram.Telegram1340SendHelperWebCopySendFingerprint
import app.template.patches.telegram.Telegram1340SendHelperWebForwardFingerprint
import app.template.patches.telegram.Telegram1340SendHelperWebInstanceFingerprint
import app.template.patches.telegram.Telegram1340SendHelperWebTextCopyFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

// Pre-R8 / earlier named ApplicationLoader startup remains a separate fallback.
private val postInitApplicationFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/ApplicationLoader;",
    name = "postInitApplication",
    returnType = "V",
    parameters = emptyList(),
)

// Older named-class row builders retained independently of the 13.3.1 R8 v41/y41
// and 13.4.0 instance-method d0a/b1a fingerprints.
private val telegramSettingsRowsLegacyFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/p91;", name = "b0", returnType = "V",
    parameters = listOf("Lorg/telegram/ui/p91;", "Ljava/util/ArrayList;"),
)
private val telegramWebSettingsRowsLegacyFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/t91;", name = "b0", returnType = "V",
    parameters = listOf("Lorg/telegram/ui/t91;", "Ljava/util/ArrayList;"),
)


private const val MORPHE_NATIVE_SETTINGS_ROW_ID = 0x4d4f5250

/**
 * Adds Morphe Settings to Telegram's actual 13.4.4 Settings page, not the separate
 * settings-search catalogue. The row is made by Telegram's native h1c/g2c factory
 * and its dedicated ID is intercepted in the native Settings click dispatcher.
 */
private fun BytecodePatchContext.patchTelegram1344NativeSettingsMenu(androidProfile: Boolean) {
    val ownerType = if (androidProfile) "Lk5a;" else "Lj6a;"
    val builderName = if (androidProfile) "b0" else "a0"
    val itemType = if (androidProfile) "Lh1c;" else "Lg2c;"
    val factoryClass = if (androidProfile) "Lg5a;" else "Lf6a;"
    val iconResource = if (androidProfile) 0x7f0807cc else 0x7f0807d2
    val builderFingerprint = requireNotNull(
        (if (androidProfile) Telegram1344NativeSettingsBuilderAndroidFingerprint
        else Telegram1344NativeSettingsBuilderWebFingerprint).methodOrNull
    ) { "Missing Telegram 13.4.4 native Settings row builder" }
    val clickFingerprint = requireNotNull(
        (if (androidProfile) Telegram1344NativeSettingsClickAndroidFingerprint
        else Telegram1344NativeSettingsClickWebFingerprint).methodOrNull
    ) { "Missing Telegram 13.4.4 native Settings click dispatcher" }

    require(builderFingerprint.definingClass == ownerType &&
        builderFingerprint.name == builderName &&
        builderFingerprint.returnType == "V" &&
        builderFingerprint.parameterTypes.map { it.toString() } == listOf("Ljava/util/ArrayList;")) {
        "Telegram 13.4.4 native Settings builder signature changed"
    }
    require(clickFingerprint.definingClass == ownerType &&
        clickFingerprint.name == "i0" &&
        clickFingerprint.returnType == "V" &&
        clickFingerprint.parameterTypes.map { it.toString() } == listOf(itemType)) {
        "Telegram 13.4.4 native Settings click dispatcher signature changed"
    }

    val factoryParameters = listOf(
        "I", "I", "I", "I",
        "Ljava/lang/CharSequence;", "Ljava/lang/CharSequence;", "Ljava/lang/CharSequence;",
    )
    val factoryReturn = itemType
    val factoryReference = "$factoryClass->i(${factoryParameters.joinToString("")})$factoryReturn"
    val bridgeName = "morpheAddSettingsRow"
    val bridgeDescriptor = "(Ljava/util/ArrayList;)V"
    var patched = false

    classDefForEach { classDef ->
        if (classDef.type != ownerType) return@classDefForEach
        require(classDef.superclass == "Lorg/telegram/ui/ActionBar/e;") {
            "Telegram 13.4.4 native Settings owner no longer extends ActionBar.BaseFragment"
        }
        val mutableClass = mutableClassDefBy(classDef)
        val builder = mutableClass.methods.singleOrNull {
            it.name == builderName &&
                it.parameterTypes.map { parameter -> parameter.toString() } == listOf("Ljava/util/ArrayList;") &&
                it.returnType == "V"
        } ?: error("Could not mutate Telegram 13.4.4 native Settings builder $ownerType->$builderName")
        val click = mutableClass.methods.singleOrNull {
            it.name == "i0" &&
                it.parameterTypes.map { parameter -> parameter.toString() } == listOf(itemType) &&
                it.returnType == "V"
        } ?: error("Could not mutate Telegram 13.4.4 native Settings dispatcher $ownerType->i0")

        val builderImplementation = requireNotNull(builder.implementation) {
            "Telegram 13.4.4 native Settings builder has no implementation"
        }
        val builderInstructions = requireNotNull(builder.instructionsOrNull)
        require(builderImplementation.registerCount == 24) {
            "Telegram 13.4.4 native Settings builder register layout changed: ${builderImplementation.registerCount}"
        }
        require(builderInstructions.count { it.opcode == Opcode.RETURN_VOID } == 2 &&
            builderInstructions.lastOrNull()?.opcode == Opcode.RETURN_VOID) {
            "Telegram 13.4.4 native Settings builder no longer has the verified search-return/main-list-return layout"
        }
        val listMove = builderInstructions.getOrNull(1) as? TwoRegisterInstruction
        require(builderInstructions[1].opcode == Opcode.MOVE_OBJECT_FROM16 &&
            listMove?.registerA == 1 && listMove.registerB == 23) {
            "Telegram 13.4.4 native Settings builder no longer keeps its ArrayList in v1"
        }

        // Verify the native Account row factory call and reuse its exact palette; the Morphe icon is supplied separately.
        val accountTitleIndices = builderInstructions.mapIndexedNotNull { index, instruction ->
            index.takeIf {
                (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0x7f0fd9b6
            }
        }
        require(accountTitleIndices.size == 1) {
            "Telegram 13.4.4 native Settings Account row anchor changed: ${accountTitleIndices.size} matches"
        }
        val accountTitleIndex = accountTitleIndices.single()
        val accountFactoryIndex = (accountTitleIndex until builderInstructions.size).firstOrNull { index ->
            val reference = (builderInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == factoryClass &&
                reference.name == "i" &&
                reference.parameterTypes.map { it.toString() } == factoryParameters &&
                reference.returnType == factoryReturn
        } ?: error("Telegram 13.4.4 native Account row factory call was not found")
        val accountFactoryCall = builderInstructions[accountFactoryIndex] as? RegisterRangeInstruction
        require(accountFactoryCall?.startRegister == 14 && accountFactoryCall.registerCount == 7) {
            "Telegram 13.4.4 native Account row factory register range changed"
        }

        fun literalLoadAt(index: Int, register: Int, expected: Int): Boolean {
            val instruction = builderInstructions.getOrNull(index) ?: return false
            val destination = instruction as? OneRegisterInstruction ?: return false
            val literal = instruction as? NarrowLiteralInstruction ?: return false
            return destination.registerA == register && literal.narrowLiteral == expected
        }
        require(literalLoadAt(accountFactoryIndex - 4, 14, 1) &&
            literalLoadAt(accountFactoryIndex - 3, 15, -0xe35a13) &&
            literalLoadAt(accountFactoryIndex - 2, 16, -0xeb771f) &&
            literalLoadAt(accountFactoryIndex - 1, 17, iconResource)) {
            "Telegram 13.4.4 native Account row ID, palette, or icon changed"
        }
        require(builderInstructions.none {
            (it as? NarrowLiteralInstruction)?.narrowLiteral == MORPHE_NATIVE_SETTINGS_ROW_ID
        }) { "Morphe native Settings row ID already appears in Telegram's builder" }

        require(mutableClass.methods.none {
            it.name == bridgeName && it.parameterTypes.map { parameter -> parameter.toString() } == listOf("Ljava/util/ArrayList;")
        }) { "Morphe native Settings bridge already exists in $ownerType" }

        val bridge = ImmutableMethod(
            ownerType,
            bridgeName,
            listOf(ImmutableMethodParameter("Ljava/util/ArrayList;", null, null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(8),
        ).toMutable().apply {
            addInstructions(0, """
                invoke-static {}, Lapp/template/extension/telegram/MorpheSettingsEntry;->nativeSettingsRowId()I
                move-result v0
                const v1, -0xe35a13
                const v2, -0xeb771f
                invoke-static {}, Lapp/template/extension/telegram/MorpheSettingsEntry;->nativeSettingsIconResourceId()I
                move-result v3
                invoke-static {}, Lapp/template/extension/telegram/MorpheSettingsEntry;->nativeSettingsTitle()Ljava/lang/String;
                move-result-object v4
                invoke-static {}, Lapp/template/extension/telegram/MorpheSettingsEntry;->nativeSettingsSubtitle()Ljava/lang/String;
                move-result-object v5
                const/4 v6, 0x0
                invoke-static/range {v0 .. v6}, $factoryReference
                move-result-object v0
                invoke-static {p0, v0}, Lapp/template/extension/telegram/MorpheSettingsEntry;->insertBeforeAccountSettingsRow(Ljava/util/ArrayList;Ljava/lang/Object;)V
                return-void
            """.trimIndent())
        }
        mutableClass.methods.add(bridge)

        // The first return belongs to Settings search. The final return belongs to the
        // main Settings list, so this hook cannot leak the row into search-only results.
        val mainListReturn = builderInstructions.lastIndex
        builder.addInstructions(mainListReturn,
            "invoke-static {v1}, $ownerType->$bridgeName$bridgeDescriptor")

        val clickImplementation = requireNotNull(click.implementation) {
            "Telegram 13.4.4 native Settings click dispatcher has no implementation"
        }
        val clickInstructions = requireNotNull(click.instructionsOrNull)
        require(clickImplementation.registerCount == 8) {
            "Telegram 13.4.4 native Settings click register layout changed: ${clickImplementation.registerCount}"
        }
        val idReadIndices = clickInstructions.mapIndexedNotNull { index, instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            index.takeIf {
                instruction.opcode == Opcode.IGET &&
                    reference?.definingClass == itemType &&
                    reference.name == "d" &&
                    reference.type == "I"
            }
        }
        require(idReadIndices.size == 1) {
            "Telegram 13.4.4 native Settings click ID read changed: ${idReadIndices.size} matches"
        }
        val idReadIndex = idReadIndices.single()
        val idRead = clickInstructions[idReadIndex] as? TwoRegisterInstruction
        require(idRead?.registerA == 7 && idRead.registerB == 7) {
            "Telegram 13.4.4 native Settings click ID is no longer read from p1"
        }
        val clickAt = idReadIndex + 1
        val settingsString = clickInstructions.getOrNull(clickAt) as? ReferenceInstruction
        val settingsStringValue = settingsString?.reference as? StringReference
        require(clickInstructions[clickAt].opcode == Opcode.CONST_STRING &&
            settingsStringValue?.string == "settings" &&
            clickInstructions.getOrNull(clickAt + 1)?.opcode == Opcode.PACKED_SWITCH) {
            "Telegram 13.4.4 native Settings click switch layout changed"
        }
        require(clickInstructions.none {
            (it as? NarrowLiteralInstruction)?.narrowLiteral == MORPHE_NATIVE_SETTINGS_ROW_ID
        }) { "Morphe native Settings row ID already appears in Telegram's click dispatcher" }

        click.addInstructions(clickAt, """
            const v0, $MORPHE_NATIVE_SETTINGS_ROW_ID
            if-ne p1, v0, :morphe_native_settings_stock_1344
            invoke-virtual {p0}, Lorg/telegram/ui/ActionBar/e;->getParentActivity()Landroid/app/Activity;
            move-result-object v0
            invoke-static {v0}, Lapp/template/extension/telegram/MorpheSettingsEntry;->openFromNative(Landroid/app/Activity;)V
            return-void
            :morphe_native_settings_stock_1344
        """.trimIndent())

        patched = true
    }
    require(patched) { "Telegram 13.4.4 native Settings builder/dispatcher owner $ownerType was not patched" }

    // Android 13.4.4's native row binder applies the themed ImageView tint after
    // the row model's drawable is selected. The Web binder already clears this;
    // mirror that exact behavior for the Android h5a icon slot.
    if (androidProfile) {
        var nativeIconBinderPatched = false
        classDefForEach { classDef ->
            if (classDef.type != factoryClass) return@classDefForEach
            val mutableFactory = mutableClassDefBy(classDef)
            val binder = mutableFactory.methods.singleOrNull {
                it.name == "b" &&
                    it.parameterTypes.map { parameter -> parameter.toString() } == listOf(
                        "Landroid/view/View;", "Lh1c;", "Z", "Lq2c;", "Lv2c;"
                    ) && it.returnType == "V"
            } ?: error("Could not resolve Telegram Android 13.4.4 native Settings icon binder Lg5a.b")
            val binderImplementation = requireNotNull(binder.implementation) {
                "Telegram Android 13.4.4 native Settings icon binder has no implementation"
            }
            val binderInstructions = requireNotNull(binder.instructionsOrNull)
            require(binderImplementation.registerCount == 14) {
                "Telegram Android 13.4.4 native Settings icon binder register layout changed: ${binderImplementation.registerCount}"
            }
            val imageIndexes = binderInstructions.mapIndexedNotNull { index, instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                index.takeIf {
                    instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                        reference?.definingClass == "Landroid/widget/ImageView;" &&
                        reference.name == "setImageResource" &&
                        reference.parameterTypes.map { it.toString() } == listOf("I") &&
                        reference.returnType == "V"
                }
            }
            require(imageIndexes.size == 1) {
                "Telegram Android 13.4.4 native Settings icon binder setImageResource count changed: ${imageIndexes.size}"
            }
            val imageIndex = imageIndexes.single()
            val imageInvoke = binderInstructions[imageIndex] as? FiveRegisterInstruction
                ?: error("Could not resolve native Settings ImageView register layout")
            require(imageInvoke.registerCount == 2 &&
                imageInvoke.registerC == 8 && imageInvoke.registerD == 12) {
                "Telegram Android 13.4.4 native Settings icon receiver/resource registers changed"
            }
            val titleInvoke = binderInstructions.getOrNull(imageIndex + 1) as? FiveRegisterInstruction
                ?: error("Native Settings title bind no longer immediately follows the icon bind")
            val titleReference = (binderInstructions[imageIndex + 1] as? ReferenceInstruction)
                ?.reference as? MethodReference
            require(titleReference?.definingClass == "Landroid/widget/TextView;" &&
                titleReference.name == "setText" &&
                titleReference.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;") &&
                titleInvoke.registerCount == 2 &&
                titleInvoke.registerC == 1 && titleInvoke.registerD == 13) {
                "Telegram Android 13.4.4 native Settings title register changed"
            }
            binder.addInstructions(imageIndex + 1, """
                invoke-static {v8, v13}, Lapp/template/extension/telegram/MorpheSettingsEntry;->applyWebSettingsIconIfMorphe(Landroid/view/View;Ljava/lang/CharSequence;)V
            """.trimIndent())
            nativeIconBinderPatched = true
        }
        require(nativeIconBinderPatched) { "Telegram Android 13.4.4 native Settings icon binder Lg5a.b was not patched" }
    }
}


private val morpheSettingsActivityManifestPatch = resourcePatch(
    name = "Register Morphe Settings Activity",
    description = "Registers the in-app Morphe settings Activity in the target Telegram manifest.",
) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val applications = doc.getElementsByTagName("application")
            require(applications.length > 0) { "AndroidManifest.xml has no application element" }
            val application = applications.item(0) as Element
            val androidNs = "http://schemas.android.com/apk/res/android"
            val manifest = doc.documentElement
            fun ensurePermission(name: String) {
                val permissions = doc.getElementsByTagName("uses-permission")
                for (i in 0 until permissions.length) {
                    val permission = permissions.item(i) as? Element ?: continue
                    if (permission.getAttributeNS(androidNs, "name") == name) return
                }
                val permission = doc.createElement("uses-permission")
                permission.setAttributeNS(androidNs, "android:name", name)
                manifest.insertBefore(permission, application)
            }
            ensurePermission("android.permission.FOREGROUND_SERVICE")
            ensurePermission("android.permission.FOREGROUND_SERVICE_SPECIAL_USE")
            ensurePermission("android.permission.POST_NOTIFICATIONS")

            val activityName = "app.template.extension.telegram.MorpheSettingsActivity"
            var foundActivity = false
            val children = application.childNodes
            for (i in 0 until children.length) {
                val element = children.item(i) as? Element ?: continue
                if (element.tagName == "activity" &&
                    element.getAttributeNS(androidNs, "name") == activityName) {
                    element.setAttributeNS(androidNs, "android:exported", "false")
                    element.setAttributeNS(androidNs, "android:launchMode", "singleTop")
                    foundActivity = true
                    break
                }
            }
            if (!foundActivity) {
                val activity = doc.createElement("activity")
                activity.setAttributeNS(androidNs, "android:name", activityName)
                activity.setAttributeNS(androidNs, "android:exported", "false")
                activity.setAttributeNS(androidNs, "android:launchMode", "singleTop")
                application.appendChild(activity)
            }

            val serviceName = "app.template.extension.telegram.MorpheForwardingKeepAliveService"
            var keepAliveService: Element? = null
            val applicationChildren = application.childNodes
            for (i in 0 until applicationChildren.length) {
                val element = applicationChildren.item(i) as? Element ?: continue
                if (element.tagName == "service" &&
                    element.getAttributeNS(androidNs, "name") == serviceName) {
                    keepAliveService = element
                    break
                }
            }
            val service = keepAliveService ?: doc.createElement("service").also {
                it.setAttributeNS(androidNs, "android:name", serviceName)
                application.appendChild(it)
            }
            service.setAttributeNS(androidNs, "android:enabled", "true")
            service.setAttributeNS(androidNs, "android:exported", "false")
            service.setAttributeNS(androidNs, "android:stopWithTask", "false")
            service.setAttributeNS(androidNs, "android:foregroundServiceType", "specialUse")
            var subtype: Element? = null
            val serviceChildren = service.childNodes
            for (i in 0 until serviceChildren.length) {
                val element = serviceChildren.item(i) as? Element ?: continue
                if (element.tagName == "property" &&
                    element.getAttributeNS(androidNs, "name") == "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE") {
                    subtype = element
                    break
                }
            }
            val property = subtype ?: doc.createElement("property").also { service.appendChild(it) }
            property.setAttributeNS(androidNs, "android:name", "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE")
            property.setAttributeNS(androidNs, "android:value", "User-enabled Telegram message forwarding automation")
        }
    }
}

private fun settingsRowInstructions(
    componentDescriptor: String,
    factoryMethod: String,
    contextField: String?,
): String {
    val contextLoad = if (contextField == null) {
        "const/4 v4, 0x0"
    } else {
        "sget-object v4, $contextField:Landroid/content/Context;"
    }
    return """
        # p0 is the Fragment (or the explicit Fragment parameter in legacy static helpers).
        # p1 is the existing row ArrayList. Never reuse the builder's stale v0 as context.
        move-object/from16 v0, p0
        move-object/from16 v1, p1
        $contextLoad
        invoke-static {v0, v4}, Lapp/template/extension/telegram/MorpheSettingsEntry;->createSettingsRow(Ljava/lang/Object;Landroid/content/Context;)Landroid/view/View;
        move-result-object v0
        invoke-static {v0}, $componentDescriptor->$factoryMethod(Landroid/view/View;)$componentDescriptor
        move-result-object v2
        const/4 v3, 0x0
        invoke-virtual {v1, v3, v2}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V
    """.trimIndent()
}

/**
 * Patch every exit because each early/normal branch returns its own row list.
 * Current 13.4.0 instance builders have three exits; the retained legacy builders
 * have two. Insert in reverse index order so earlier instruction indices stay stable.
 */
@Suppress("unused")
val telegramMorpheSettingsPatch = bytecodePatch(
    name = "Morphe Settings",
    description = "Adds the Morphe Settings entry while preserving the legacy startup hooks.",
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    // Morphe COPY uses Telegram's native copy/drop-author send path. It must receive
    // the same narrow noforwards bypass implementation as the standalone patch.
    dependsOn(telegramSpoofDependency(), morpheSettingsActivityManifestPatch, telegramMorpheBackgroundAutomationPatch)

    execute {
        /** Resolve the editable method through the patcher's mutable class API. */
        fun patchSettingsBuilder(
            targetClass: String,
            targetMethod: String,
            expectedParameters: List<String>,
            componentDescriptor: String,
            factoryMethod: String,
            contextField: String?,
            minRegisters: Int,
            expectedReturnCount: Int,
        ) {
            var targetFound = false
            classDefForEach { classDef ->
                if (classDef.type != targetClass) return@classDefForEach
                targetFound = true
                val mutableMethod = mutableClassDefBy(classDef).methods.firstOrNull { method ->
                    method.name == targetMethod &&
                        method.parameterTypes.map { it.toString() } == expectedParameters &&
                        method.returnType == "V"
                } ?: error("Could not resolve editable settings builder $targetClass->$targetMethod")

                val implementation = requireNotNull(mutableMethod.instructionsOrNull) {
                    "Settings builder $targetClass->$targetMethod has no implementation"
                }
                val returnIndexes = implementation.mapIndexedNotNull { index, instruction ->
                    index.takeIf { instruction.opcode == Opcode.RETURN_VOID }
                }
                if (expectedReturnCount > 0) {
                    require(returnIndexes.size == expectedReturnCount) {
                        "Unexpected $targetClass->$targetMethod control flow: expected $expectedReturnCount RETURN_VOID sites, found ${returnIndexes.size}"
                    }
                } else {
                    require(returnIndexes.isNotEmpty()) {
                        "Settings builder $targetClass->$targetMethod has no RETURN_VOID exit"
                    }
                }
                require(mutableMethod.implementation!!.registerCount >= minRegisters) {
                    "Unexpected $targetClass->$targetMethod register layout: expected at least $minRegisters registers, found ${mutableMethod.implementation!!.registerCount}"
                }
                val instructions = settingsRowInstructions(componentDescriptor, factoryMethod, contextField)
                returnIndexes.asReversed().forEach { index -> mutableMethod.addInstructions(index, instructions) }
            }
            require(targetFound) { "Could not find Settings builder class $targetClass in the target APK" }
        }

        val current1344Profile = Telegram1344ProfileActivityCreateViewAndroidFingerprint.methodOrNull
            ?: Telegram1344ProfileActivityCreateViewWebFingerprint.methodOrNull
        val current1343Profile = if (current1344Profile == null) {
            Telegram1343ProfileActivityCreateViewAndroidFingerprint.methodOrNull
                ?: Telegram1343ProfileActivityCreateViewWebFingerprint.methodOrNull
        } else null
        val current1342Profile = if (current1344Profile == null && current1343Profile == null) {
            Telegram1342ProfileActivityCreateViewAndroidFingerprint.methodOrNull
                ?: Telegram1342ProfileActivityCreateViewWebFingerprint.methodOrNull
        } else null
        val current1341Profile = Telegram1341ProfileActivityCreateViewFingerprint.methodOrNull
        val currentAndroid = Telegram1340MorpheSettingsRowsNormalFingerprint.methodOrNull
        val currentWeb = Telegram1340MorpheSettingsRowsWebFingerprint.methodOrNull
        val legacyR8Android = TelegramR8MorpheSettingsRowsNormalFingerprint.methodOrNull
        val legacyR8Web = TelegramR8MorpheSettingsRowsWebFingerprint.methodOrNull
        val legacyAndroid = telegramSettingsRowsLegacyFingerprint.methodOrNull
        val legacyWeb = telegramWebSettingsRowsLegacyFingerprint.methodOrNull

        fun injectStartup(
            startupClass: String,
            startupName: String,
            runtimeInstallInstructions: String,
            expectedReturnCount: Int,
            expectedProfileId: Int? = null
        ) {
            var startupFound = false
            classDefForEach { classDef ->
                if (classDef.type != startupClass) return@classDefForEach
                startupFound = true
                val startupMethod = mutableClassDefBy(classDef).methods.firstOrNull {
                    it.name == startupName && it.parameterTypes.isEmpty() && it.returnType == "V"
                } ?: error("Could not resolve editable startup method $startupClass->$startupName()V")
                val startupInstructions = requireNotNull(startupMethod.instructionsOrNull) {
                    "Startup method $startupClass->$startupName()V has no implementation"
                }
                val returnIndexes = startupInstructions.mapIndexedNotNull { index, instruction ->
                    index.takeIf { instruction.opcode == Opcode.RETURN_VOID }
                }
                if (expectedReturnCount > 0) {
                    require(returnIndexes.size == expectedReturnCount) {
                        "Unexpected startup control flow for $startupClass->$startupName()V: expected $expectedReturnCount RETURN_VOID sites, found ${returnIndexes.size}"
                    }
                } else {
                    require(returnIndexes.isNotEmpty()) {
                        "Startup method $startupClass->$startupName()V has no RETURN_VOID exit"
                    }
                }
                require(startupMethod.implementation!!.registerCount > 0) {
                    "Startup method $startupClass->$startupName()V has no register available for the profile argument"
                }
                if (runtimeInstallInstructions.contains("install(ILjava/lang/Object;)V")) {
                    require(startupMethod.implementation!!.registerCount > 1 && startupMethod.accessFlags and 0x8 == 0) {
                        "Startup method $startupClass->$startupName()V cannot pass its Application instance to MorpheForwardingRuntime"
                    }
                }
                // Telegram 13.4.2/13.4.1/13.4.0 and the retained legacy R8 Application.onCreate methods
                // have a widget-process early return followed by the main-app startup path.
                // Install only before the final/main-process return. ApplicationLoader has
                // one return and remains a separate legacy fallback.
                startupMethod.addInstructions(returnIndexes.last(), runtimeInstallInstructions)

                // Validate the emitted DEX, not only the source string. R8 Application.onCreate
                // methods pass their actual Application instance to the runtime; const/4 cannot
                // encode positive profile IDs 8 and 9, so use const/16 for those profiles.
                if (expectedProfileId != null) {
                    val patchedInstructions = requireNotNull(startupMethod.instructionsOrNull) {
                        "Startup method $startupClass->$startupName()V lost its instructions after injection"
                    }
                    val passesApplicationInstance = runtimeInstallInstructions.contains("install(ILjava/lang/Object;)V")
                    val expectedInstallParameters = if (passesApplicationInstance) {
                        listOf("I", "Ljava/lang/Object;")
                    } else {
                        listOf("I")
                    }
                    val installIndexes = patchedInstructions.mapIndexedNotNull { index, instruction ->
                        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        index.takeIf {
                            reference?.definingClass == "Lapp/template/extension/telegram/MorpheForwardingRuntime;" &&
                                reference.name == "install" && reference.returnType == "V" &&
                                reference.parameterTypes == expectedInstallParameters
                        }
                    }
                    require(installIndexes.size == 1) {
                        "Expected exactly one MorpheForwardingRuntime.install$expectedInstallParameters call in $startupClass->$startupName()V; found $installIndexes"
                    }
                    val installIndex = installIndexes.single()
                    require(installIndex > if (passesApplicationInstance) 1 else 0) {
                        "Morphe startup install call has no profile constant/context setup"
                    }
                    val invoke = patchedInstructions[installIndex]
                    val invokeRegisters = when (invoke) {
                        is FiveRegisterInstruction -> when (invoke.registerCount) {
                            1 -> listOf(invoke.registerC)
                            2 -> listOf(invoke.registerC, invoke.registerD)
                            3 -> listOf(invoke.registerC, invoke.registerD, invoke.registerE)
                            4 -> listOf(invoke.registerC, invoke.registerD, invoke.registerE, invoke.registerF)
                            5 -> listOf(invoke.registerC, invoke.registerD, invoke.registerE, invoke.registerF, invoke.registerG)
                            else -> emptyList()
                        }
                        is RegisterRangeInstruction -> (0 until invoke.registerCount)
                            .map { invoke.startRegister + it }
                        else -> emptyList()
                    }
                    val expectedRegisterCount = if (passesApplicationInstance) 2 else 1
                    require(invoke.opcode == Opcode.INVOKE_STATIC && invokeRegisters.size == expectedRegisterCount) {
                        "Morphe startup install must be invoke-static with $expectedRegisterCount register(s); found $invokeRegisters"
                    }
                    val profileRegister = invokeRegisters.first()
                    val constantIndex = installIndex - if (passesApplicationInstance) 2 else 1
                    val constant = patchedInstructions[constantIndex]
                    val constantRegister = constant as? OneRegisterInstruction
                    val constantLiteral = constant as? NarrowLiteralInstruction
                    require(
                        constant.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16) &&
                            constantRegister?.registerA == profileRegister &&
                            constantLiteral?.narrowLiteral == expectedProfileId
                    ) {
                        "Invalid Morphe startup profile injection: expected const profile $expectedProfileId " +
                            "into v$profileRegister before install; found $constant"
                    }
                    if (passesApplicationInstance) {
                        val applicationRegister = invokeRegisters[1]
                        val move = patchedInstructions[installIndex - 1] as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
                        val expectedP0Register = startupMethod.implementation!!.registerCount - 1
                        require(
                            applicationRegister == 1 && move?.opcode == Opcode.MOVE_OBJECT_FROM16 &&
                                move.registerA == applicationRegister && move.registerB == expectedP0Register &&
                                startupMethod.accessFlags and 0x8 == 0
                        ) {
                            "Morphe startup must pass Application instance p0 through v1 to install(ILjava/lang/Object;); " +
                                "registers=${invokeRegisters}, move=${move}, p0=v${expectedP0Register}"
                        }
                    }
                }
            }
            require(startupFound) { "Could not find Telegram Application startup class $startupClass" }
        }


        val legacyRowBuilderMatches = listOf(
            currentAndroid, currentWeb, legacyR8Android, legacyR8Web, legacyAndroid, legacyWeb,
        ).count { it != null }
        require(legacyRowBuilderMatches <= 1 && (legacyRowBuilderMatches == 1 || current1341Profile != null || current1342Profile != null || current1343Profile != null || current1344Profile != null)) {
            "Expected one legacy/current Settings row builder or the Telegram 13.4.1 self-profile hook; " +
                "rowBuilders=$legacyRowBuilderMatches, profile=${current1341Profile != null}"
        }

        when {
            currentAndroid != null -> patchSettingsBuilder(
                "Ld0a;", "a0", listOf("Ljava/util/ArrayList;"), "Lnvb;", "m", null, 24, 0,
            )
            currentWeb != null -> patchSettingsBuilder(
                "Lb1a;", "b0", listOf("Ljava/util/ArrayList;"), "Lkwb;", "m", null, 24, 0,
            )
            legacyR8Android != null -> patchSettingsBuilder(
                "Lorg/telegram/ui/v41;", "f0",
                listOf("Lorg/telegram/ui/v41;", "Ljava/util/ArrayList;"),
                "Lorg/telegram/ui/Components/k51;", "m", "Lorg/telegram/messenger/t0;->b", 24, 2,
            )
            legacyR8Web != null -> patchSettingsBuilder(
                "Lorg/telegram/ui/y41;", "f0",
                listOf("Lorg/telegram/ui/y41;", "Ljava/util/ArrayList;"),
                "Lorg/telegram/ui/Components/j51;", "m", "Lorg/telegram/messenger/s0;->b", 24, 2,
            )
            legacyAndroid != null -> patchSettingsBuilder(
                "Lorg/telegram/ui/p91;", "b0",
                listOf("Lorg/telegram/ui/p91;", "Ljava/util/ArrayList;"),
                "Lorg/telegram/ui/Components/r71;", "l", "Lorg/telegram/messenger/ApplicationLoader;->applicationContext", 22, 2,
            )
            legacyWeb != null -> patchSettingsBuilder(
                "Lorg/telegram/ui/t91;", "b0",
                listOf("Lorg/telegram/ui/t91;", "Ljava/util/ArrayList;"),
                "Lorg/telegram/ui/Components/g71;", "l", "Lorg/telegram/messenger/ApplicationLoader;->applicationContext", 22, 2,
            )
            current1344Profile != null -> {
                val androidProfile = Telegram1344ProcessUpdateArrayAndroidFingerprint.methodOrNull != null
                val webProfile = Telegram1344ProcessUpdateArrayWebFingerprint.methodOrNull != null
                require(androidProfile.xor(webProfile)) {
                    "Could not uniquely identify Telegram Android vs Web 13.4.4 Morphe runtime profile"
                }

                patchTelegram1344NativeSettingsMenu(androidProfile)

                // Both Telegram 13.4.4 APKs bind the same native Settings-row model
                // shape and call updateColors() after setImageResource(). Reapply the
                // official drawable after that tinting call in both variants.
                val bindFp = requireNotNull(
                    if (androidProfile) Telegram1344SettingsRowBindAndroidFingerprint
                    else Telegram1344SettingsRowBindWebFingerprint
                ) {
                    "Missing Telegram 13.4.4 native Settings row binder"
                }
                val rowRootClass = if (androidProfile) "Lh5a;" else "Lg6a;"
                val expectedBindParameters = if (androidProfile) {
                    listOf("Landroid/view/View;", "Lh1c;", "Z", "Lq2c;", "Lv2c;")
                } else {
                    listOf("Landroid/view/View;", "Lg2c;", "Z", "Lp3c;", "Lu3c;")
                }
                var bindPatched = false
                classDefForEach { classDef ->
                    if (classDef.type != bindFp.definingClass) return@classDefForEach
                    val method = mutableClassDefBy(classDef).methods.singleOrNull {
                        it.name == bindFp.name &&
                            it.parameterTypes.map { parameter -> parameter.toString() } == expectedBindParameters &&
                            it.returnType == bindFp.returnType
                    } ?: error("Could not mutate Telegram 13.4.4 Settings row binder")
                    val implementation = requireNotNull(method.implementation) {
                        "Telegram 13.4.4 Settings row binder has no implementation"
                    }
                    val instructions = requireNotNull(method.instructionsOrNull)
                    require(method.accessFlags and 0x8 == 0 && implementation.registerCount == 14) {
                        "Telegram 13.4.4 Settings row binder instance/register layout changed"
                    }
                    val colorCalls = instructions.mapIndexedNotNull { index, instruction ->
                        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        index.takeIf {
                            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                                reference?.definingClass == rowRootClass &&
                                reference.name == "updateColors" &&
                                reference.parameterTypes.isEmpty() &&
                                reference.returnType == "V"
                        }
                    }
                    require(colorCalls.size == 1) {
                        "Telegram 13.4.4 Settings row updateColors() call count changed: ${colorCalls.size}"
                    }
                    val colorsInvoke = instructions[colorCalls.single()] as? FiveRegisterInstruction
                        ?: error("Could not resolve Telegram 13.4.4 updateColors receiver")
                    require(colorsInvoke.registerCount == 1 && colorsInvoke.registerC == 9) {
                        "Telegram 13.4.4 updateColors receiver changed: ${colorsInvoke.registerC}"
                    }
                    method.addInstructions(colorCalls.single() + 1, """
                        invoke-static {v9, v10}, Lapp/template/extension/telegram/MorpheSettingsEntry;->applyNativeSettingsIconAfterColors(Landroid/view/View;Ljava/lang/Object;)V
                    """.trimIndent())
                    bindPatched = true
                }
                require(bindPatched) {
                    "Telegram 13.4.4 native Settings row binder ${bindFp.definingClass}->${bindFp.name} was not patched"
                }

                requireNotNull(Telegram1344ApplicationOnCreateFingerprint.methodOrNull) {
                    "Missing Telegram 13.4.4 Application.onCreate()V"
                }
                val profileUserIdFieldMethod = requireNotNull(
                    Telegram1344ProfileActivityUserIdFieldFingerprint.methodOrNull
                ) { "Missing Telegram 13.4.4 ProfileActivity.e1 user-id field read" }
                require(profileUserIdFieldMethod.definingClass == current1344Profile.definingClass &&
                    profileUserIdFieldMethod.name == current1344Profile.name &&
                    profileUserIdFieldMethod.parameterTypes.map { it.toString() } == current1344Profile.parameterTypes.map { it.toString() } &&
                    profileUserIdFieldMethod.returnType == current1344Profile.returnType) {
                    "Telegram 13.4.4 ProfileActivity.e1 field fingerprint resolved outside createView(Context)"
                }
                val userConfigFieldMethod = requireNotNull(
                    (if (androidProfile) Telegram1344UserConfigClientIdAndroidFieldFingerprint
                    else Telegram1344UserConfigClientIdWebFieldFingerprint).methodOrNull
                ) { "Missing Telegram 13.4.4 UserConfig.n client-id field read" }
                require(userConfigFieldMethod.definingClass == current1344Profile.definingClass &&
                    userConfigFieldMethod.name == current1344Profile.name &&
                    userConfigFieldMethod.parameterTypes.map { it.toString() } == current1344Profile.parameterTypes.map { it.toString() } &&
                    userConfigFieldMethod.returnType == current1344Profile.returnType) {
                    "Telegram 13.4.4 UserConfig.n field fingerprint resolved outside ProfileActivity.createView(Context)"
                }
                val runtimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1344UserConfigClientIdAndroidFieldFingerprint.methodOrNull,
                    Telegram1343NotificationCenterAndroidGetInstanceFingerprint.methodOrNull,
                    Telegram1343NotificationCenterAndroidAddObserverFingerprint.methodOrNull,
                    Telegram1343NotificationCenterAndroidDelegateFingerprint.methodOrNull,
                    Telegram1343NotificationCenterAndroidPostFingerprint.methodOrNull,
                    Telegram1344ProcessUpdateArrayAndroidFingerprint.methodOrNull,
                    Telegram1344MessageObjectAndroidCanForwardFingerprint.methodOrNull,
                    Telegram1344AccountInstanceAndroidFactoryFingerprint.methodOrNull,
                    Telegram1344SendHelperAndroidInstanceFingerprint.methodOrNull,
                    Telegram1344SendHelperAndroidForwardFingerprint.methodOrNull,
                    Telegram1344ForwardOptionsAndroidDefaultFingerprint.methodOrNull,
                    Telegram1344SendHelperAndroidCopyFingerprint.methodOrNull,
                    Telegram1344SendHelperAndroidCopySendFingerprint.methodOrNull,
                    Telegram1344SendHelperAndroidTextCopyFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1344UserConfigClientIdWebFieldFingerprint.methodOrNull,
                    Telegram1343NotificationCenterWebGetInstanceFingerprint.methodOrNull,
                    Telegram1343NotificationCenterWebAddObserverFingerprint.methodOrNull,
                    Telegram1343NotificationCenterWebDelegateFingerprint.methodOrNull,
                    Telegram1343NotificationCenterWebPostFingerprint.methodOrNull,
                    Telegram1344ProcessUpdateArrayWebFingerprint.methodOrNull,
                    Telegram1344MessageObjectWebCanForwardFingerprint.methodOrNull,
                    Telegram1344AccountInstanceWebFactoryFingerprint.methodOrNull,
                    Telegram1344SendHelperWebInstanceFingerprint.methodOrNull,
                    Telegram1344SendHelperWebForwardFingerprint.methodOrNull,
                    Telegram1344ForwardOptionsWebDefaultFingerprint.methodOrNull,
                    Telegram1344SendHelperWebCopyFingerprint.methodOrNull,
                    Telegram1344SendHelperWebCopySendFingerprint.methodOrNull,
                    Telegram1344SendHelperWebTextCopyFingerprint.methodOrNull,
                )
                require(runtimeMethods.size == 14) { "A Telegram 13.4.4 Morphe runtime fingerprint did not resolve" }
                val staticRuntimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1343NotificationCenterAndroidGetInstanceFingerprint.methodOrNull,
                    Telegram1344AccountInstanceAndroidFactoryFingerprint.methodOrNull,
                    Telegram1344SendHelperAndroidInstanceFingerprint.methodOrNull,
                    Telegram1344ForwardOptionsAndroidDefaultFingerprint.methodOrNull,
                    Telegram1344SendHelperAndroidTextCopyFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1343NotificationCenterWebGetInstanceFingerprint.methodOrNull,
                    Telegram1344AccountInstanceWebFactoryFingerprint.methodOrNull,
                    Telegram1344SendHelperWebInstanceFingerprint.methodOrNull,
                    Telegram1344ForwardOptionsWebDefaultFingerprint.methodOrNull,
                    Telegram1344SendHelperWebTextCopyFingerprint.methodOrNull,
                )
                require(staticRuntimeMethods.size == 5) { "A Telegram 13.4.4 static runtime fingerprint did not resolve" }
                staticRuntimeMethods.forEach { method ->
                    require(method.accessFlags and 0x8 != 0) {
                        "Telegram 13.4.4 runtime factory ${method.definingClass}->${method.name} is not static"
                    }
                }
                val instanceRuntimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1343NotificationCenterAndroidAddObserverFingerprint.methodOrNull,
                    Telegram1343NotificationCenterAndroidPostFingerprint.methodOrNull,
                    Telegram1344MessageObjectAndroidCanForwardFingerprint.methodOrNull,
                    Telegram1344SendHelperAndroidForwardFingerprint.methodOrNull,
                    Telegram1344SendHelperAndroidCopyFingerprint.methodOrNull,
                    Telegram1344SendHelperAndroidCopySendFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1343NotificationCenterWebAddObserverFingerprint.methodOrNull,
                    Telegram1343NotificationCenterWebPostFingerprint.methodOrNull,
                    Telegram1344MessageObjectWebCanForwardFingerprint.methodOrNull,
                    Telegram1344SendHelperWebForwardFingerprint.methodOrNull,
                    Telegram1344SendHelperWebCopyFingerprint.methodOrNull,
                    Telegram1344SendHelperWebCopySendFingerprint.methodOrNull,
                )
                require(instanceRuntimeMethods.size == 6) { "A Telegram 13.4.4 instance runtime fingerprint did not resolve" }
                instanceRuntimeMethods.forEach { method ->
                    require(method.accessFlags and 0x8 == 0) {
                        "Telegram 13.4.4 runtime method ${method.definingClass}->${method.name} unexpectedly static"
                    }
                }
                injectStartup("Lorg/telegram/messenger/a;", "onCreate", """
                    const/16 v0, 0x${if (androidProfile) "a" else "b"}
                    move-object/from16 v1, p0
                invoke-static {v0, v1}, Lapp/template/extension/telegram/MorpheForwardingRuntime;->install(ILjava/lang/Object;)V
                """.trimIndent(), 2, if (androidProfile) 10 else 11)
            }
            current1343Profile != null -> {
                // ProfileActivity.createView(Context) remains the Android/Web discriminator
                // and automation startup hook. The entry itself is inserted into the native
                // Settings-list model above, not into the root view or profile overlay.
                val androidProfile = Telegram1343MessageNotificationAndroidFingerprint.methodOrNull != null
                val webProfile = Telegram1343MessageNotificationWebFingerprint.methodOrNull != null
                require(androidProfile.xor(webProfile)) {
                    "Could not uniquely identify Telegram Android vs Web 13.4.3 Morphe runtime profile"
                }

                // Add Morphe into the native Settings-list data model, never the profile overlay.
                if (androidProfile) {
                    // Lkn8.H supplies source rows, but the adapter displays the lists
                    // rebuilt by Lkn8.J. Inject after that rebuild into its actual
                    // display list (field w), rather than relying on a source-array
                    // append that may never be reflected in the adapter.
                    val fp = requireNotNull(Telegram1343SettingsAdapterRebuildAndroidFingerprint.methodOrNull) {
                        "Missing Telegram 13.4.3 Android Settings adapter rebuild Lkn8.J()V"
                    }
                    require(fp.accessFlags and 0x8 == 0 && fp.parameterTypes.isEmpty()) {
                        "Telegram 13.4.3 Android Settings adapter rebuild must be an instance no-arg method"
                    }
                    var patched = false
                    classDefForEach { classDef ->
                        if (classDef.type != fp.definingClass) return@classDefForEach
                        val method = mutableClassDefBy(classDef).methods.firstOrNull {
                            it.name == fp.name && it.parameterTypes.isEmpty() && it.returnType == "V"
                        } ?: error("Could not mutate Android Settings adapter rebuild")
                        val implementation = requireNotNull(method.implementation) {
                            "Android Settings adapter rebuild has no implementation"
                        }
                        require(implementation.registerCount == 13) {
                            "Android Settings adapter rebuild register layout changed: ${implementation.registerCount} registers"
                        }
                        val instructions = requireNotNull(method.instructionsOrNull)
                        val returns = instructions.mapIndexedNotNull { i, ins ->
                            i.takeIf { ins.opcode == Opcode.RETURN_VOID }
                        }
                        require(returns.isNotEmpty()) {
                            "Android Settings adapter rebuild has no RETURN_VOID exit"
                        }
                        returns.asReversed().forEach { i ->
                            method.addInstructions(i, """
                                invoke-static {p0}, Lapp/template/extension/telegram/MorpheSettingsEntry;->appendAndroidSettingsAdapterItem(Ljava/lang/Object;)V
                            """.trimIndent())
                        }
                        val emittedInstructions = requireNotNull(method.instructionsOrNull) {
                            "Android Settings adapter rebuild lost its instructions after injection"
                        }
                        val appendCalls = emittedInstructions.count { instruction ->
                            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                            reference?.definingClass == "Lapp/template/extension/telegram/MorpheSettingsEntry;" &&
                                reference.name == "appendAndroidSettingsAdapterItem" &&
                                reference.parameterTypes == listOf("Ljava/lang/Object;") &&
                                reference.returnType == "V"
                        }
                        require(appendCalls == returns.size) {
                            "Android Settings adapter hook was not emitted at every exit: expected ${returns.size}, found $appendCalls"
                        }
                        patched = true
                    }
                    require(patched) { "Android Settings adapter rebuild Lkn8.J was not patched" }
                } else {
                    val fp = requireNotNull(Telegram1343SettingsRowsWebFingerprint.methodOrNull) {
                        "Missing Telegram 13.4.3 Web Settings row-list builder Lj6a.a0"
                    }
                    val rowFactory = requireNotNull(Telegram1343SettingsRowFactoryWebFingerprint.methodOrNull) {
                        "Missing Telegram 13.4.3 Web Settings row factory Lf6a.i"
                    }
                    require(rowFactory.accessFlags and 0x8 != 0) {
                        "Telegram 13.4.3 Web Settings row factory unexpectedly became an instance method"
                    }
                    var patched = false
                    classDefForEach { classDef ->
                        if (classDef.type != fp.definingClass) return@classDefForEach
                        val method = mutableClassDefBy(classDef).methods.firstOrNull {
                            it.name == fp.name && it.parameterTypes.map { t -> t.toString() } == fp.parameterTypes.map { t -> t.toString() } && it.returnType == fp.returnType
                        } ?: error("Could not mutate Web Settings row-list builder")
                        val instructions = requireNotNull(method.instructionsOrNull)
                        val returns = instructions.mapIndexedNotNull { i, ins -> i.takeIf { ins.opcode == Opcode.RETURN_VOID } }
                        require(returns.size == 2) { "Web Settings row-list control flow changed: expected 2 returns, found ${returns.size}" }
                        returns.asReversed().forEach { i ->
                            method.addInstructions(i, """
                                move-object/from16 v0, p0
                                move-object/from16 v1, p1
                                invoke-static {v0, v1}, Lapp/template/extension/telegram/MorpheSettingsEntry;->appendWebSettingsRow(Ljava/lang/Object;Ljava/util/ArrayList;)V
                            """.trimIndent())
                        }
                        patched = true
                    }
                    require(patched) { "Web Settings row-list builder Lj6a.a0 was not patched" }

                    val clickFp = requireNotNull(Telegram1343SettingsRowClickWebFingerprint.methodOrNull) {
                        "Missing Web Settings row click handler Lj6a.i0"
                    }
                    var clickPatched = false
                    classDefForEach { classDef ->
                        if (classDef.type != clickFp.definingClass) return@classDefForEach
                        val method = mutableClassDefBy(classDef).methods.firstOrNull {
                            it.name == clickFp.name && it.parameterTypes.map { t -> t.toString() } == clickFp.parameterTypes.map { t -> t.toString() } && it.returnType == clickFp.returnType
                        } ?: error("Could not mutate Web Settings row click handler")
                        require(method.accessFlags and 0x8 == 0 && method.implementation!!.registerCount == 8) {
                            "Web Settings click handler instance/register layout changed"
                        }
                        method.addInstructions(0, """
                            move-object/from16 v0, p1
                            iget v1, v0, Lg2c;->d:I
                            const v2, 0x4d4f5250
                            if-ne v1, v2, :morphe_settings_click_continue
                            invoke-static/range {p0 .. p0}, Lapp/template/extension/telegram/MorpheSettingsEntry;->openSettings(Ljava/lang/Object;)V
                            return-void
                            :morphe_settings_click_continue
                        """.trimIndent())
                        clickPatched = true
                    }
                    require(clickPatched) { "Web Settings row click handler Lj6a.i0 was not patched" }

                    // Web 13.4.4 calls Lg6a.updateColors() after binding the native
                    // ImageView and that method reapplies Telegram's blue tint. Apply the
                    // Morphe drawable only after updateColors() returns. Identify the row
                    // by Lg2c.d == 0x4d4f5250, the same stable marker used by the click hook.
                    // In this verified 14-register instance method, p1/v9 is the row root
                    // (Lg6a) and p2/v10 is the row model (Lg2c).
                    val bindFp = requireNotNull(Telegram1343SettingsRowBindWebFingerprint.methodOrNull) {
                        "Missing Web Settings row binder Lf6a.b"
                    }
                    var bindPatched = false
                    classDefForEach { classDef ->
                        if (classDef.type != bindFp.definingClass) return@classDefForEach
                        val method = mutableClassDefBy(classDef).methods.firstOrNull {
                            it.name == bindFp.name &&
                                it.parameterTypes.map { t -> t.toString() } == bindFp.parameterTypes.map { t -> t.toString() } &&
                                it.returnType == bindFp.returnType
                        } ?: error("Could not mutate Web Settings row binder")
                        val implementation = requireNotNull(method.implementation) {
                            "Web Settings row binder has no implementation"
                        }
                        val instructions = requireNotNull(method.instructionsOrNull)
                        require(method.accessFlags and 0x8 == 0 && implementation.registerCount == 14) {
                            "Web Settings row binder instance/register layout changed"
                        }
                        val imageCalls = instructions.mapIndexedNotNull { index, instruction ->
                            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                            index.takeIf {
                                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                                    reference?.definingClass == "Landroid/widget/ImageView;" &&
                                    reference.name == "setImageResource" &&
                                    reference.parameterTypes.map { it.toString() } == listOf("I") &&
                                    reference.returnType == "V"
                            }
                        }
                        require(imageCalls.size == 1) {
                            "Web Settings row binder ImageView call count changed: ${imageCalls.size}"
                        }
                        val imageInvoke = instructions[imageCalls.single()] as? FiveRegisterInstruction
                            ?: error("Could not resolve Web Settings ImageView receiver register")
                        require(imageInvoke.registerCount == 2 &&
                            imageInvoke.registerC == 8 && imageInvoke.registerD == 12) {
                            "Web Settings ImageView/resource registers changed: ${imageInvoke.registerC}/${imageInvoke.registerD}"
                        }
                        val colorCalls = instructions.mapIndexedNotNull { index, instruction ->
                            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                            index.takeIf {
                                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                                    reference?.definingClass == "Lg6a;" &&
                                    reference.name == "updateColors" &&
                                    reference.parameterTypes.isEmpty() &&
                                    reference.returnType == "V"
                            }
                        }
                        require(colorCalls.size == 1) {
                            "Web Settings row updateColors() call count changed: ${colorCalls.size}"
                        }
                        val colorsInvoke = instructions[colorCalls.single()] as? FiveRegisterInstruction
                            ?: error("Could not resolve Web Settings updateColors receiver")
                        require(colorsInvoke.registerCount == 1 && colorsInvoke.registerC == 9) {
                            "Web Settings updateColors receiver changed: ${colorsInvoke.registerC}"
                        }
                        method.addInstructions(colorCalls.single() + 1, """
                            invoke-static {v9, v10}, Lapp/template/extension/telegram/MorpheSettingsEntry;->applyWebSettingsIconAfterColors(Landroid/view/View;Ljava/lang/Object;)V
                        """.trimIndent())
                        bindPatched = true
                    }
                    require(bindPatched) { "Web Settings row binder Lf6a.b was not patched" }
                }
                requireNotNull(Telegram1343ApplicationOnCreateFingerprint.methodOrNull) {
                    "Missing Telegram 13.4.3 Application.onCreate()V"
                }
                val profileUserIdFieldMethod = requireNotNull(
                    Telegram1343ProfileActivityUserIdFieldFingerprint.methodOrNull
                ) { "Missing Telegram 13.4.3 ProfileActivity.e1 user-id field read" }
                require(
                    profileUserIdFieldMethod.definingClass == current1343Profile.definingClass &&
                        profileUserIdFieldMethod.name == current1343Profile.name &&
                        profileUserIdFieldMethod.parameterTypes.map { it.toString() } == current1343Profile.parameterTypes.map { it.toString() } &&
                        profileUserIdFieldMethod.returnType == current1343Profile.returnType
                ) { "ProfileActivity.e1 field fingerprint resolved outside createView(Context)" }
                val userConfigFieldMethod = requireNotNull(
                    (if (androidProfile) Telegram1343UserConfigClientIdAndroidFieldFingerprint
                    else Telegram1343UserConfigClientIdWebFieldFingerprint).methodOrNull
                ) { "Missing Telegram 13.4.3 UserConfig.n client-id field read" }
                require(
                    userConfigFieldMethod.definingClass == current1343Profile.definingClass &&
                        userConfigFieldMethod.name == current1343Profile.name &&
                        userConfigFieldMethod.parameterTypes.map { it.toString() } == current1343Profile.parameterTypes.map { it.toString() } &&
                        userConfigFieldMethod.returnType == current1343Profile.returnType
                ) { "UserConfig.n field fingerprint resolved outside ProfileActivity.createView(Context)" }
                val runtimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1343UserConfigClientIdAndroidFieldFingerprint.methodOrNull,
                    Telegram1343NotificationCenterAndroidGetInstanceFingerprint.methodOrNull,
                    Telegram1343NotificationCenterAndroidAddObserverFingerprint.methodOrNull,
                    Telegram1343NotificationCenterAndroidDelegateFingerprint.methodOrNull,
                    Telegram1343NotificationCenterAndroidPostFingerprint.methodOrNull,
                    Telegram1343MessageNotificationAndroidFingerprint.methodOrNull,
                    
                    
                    Telegram1343MessageObjectAndroidCanForwardFingerprint.methodOrNull,
                    Telegram1343AccountInstanceAndroidFactoryFingerprint.methodOrNull,
                    Telegram1343SendHelperAndroidInstanceFingerprint.methodOrNull,
                    Telegram1343SendHelperAndroidForwardFingerprint.methodOrNull,
                    Telegram1343ForwardOptionsAndroidDefaultFingerprint.methodOrNull,
                    Telegram1343SendHelperAndroidCopyFingerprint.methodOrNull,
                    Telegram1343SendHelperAndroidCopySendFingerprint.methodOrNull,
                    Telegram1343SendHelperAndroidTextCopyFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1343UserConfigClientIdWebFieldFingerprint.methodOrNull,
                    Telegram1343NotificationCenterWebGetInstanceFingerprint.methodOrNull,
                    Telegram1343NotificationCenterWebAddObserverFingerprint.methodOrNull,
                    Telegram1343NotificationCenterWebDelegateFingerprint.methodOrNull,
                    Telegram1343NotificationCenterWebPostFingerprint.methodOrNull,
                    Telegram1343MessageNotificationWebFingerprint.methodOrNull,
                    
                    
                    Telegram1343MessageObjectWebCanForwardFingerprint.methodOrNull,
                    Telegram1343AccountInstanceWebFactoryFingerprint.methodOrNull,
                    Telegram1343SendHelperWebInstanceFingerprint.methodOrNull,
                    Telegram1343SendHelperWebForwardFingerprint.methodOrNull,
                    Telegram1343ForwardOptionsWebDefaultFingerprint.methodOrNull,
                    Telegram1343SendHelperWebCopyFingerprint.methodOrNull,
                    Telegram1343SendHelperWebCopySendFingerprint.methodOrNull,
                    Telegram1343SendHelperWebTextCopyFingerprint.methodOrNull,
                )
                require(runtimeMethods.size == 14) {
                    "A Telegram 13.4.3 Morphe runtime fingerprint did not resolve"
                }
                val staticRuntimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1343NotificationCenterAndroidGetInstanceFingerprint.methodOrNull,
                    Telegram1343AccountInstanceAndroidFactoryFingerprint.methodOrNull,
                    Telegram1343SendHelperAndroidInstanceFingerprint.methodOrNull,
                    Telegram1343ForwardOptionsAndroidDefaultFingerprint.methodOrNull,
                    Telegram1343SendHelperAndroidTextCopyFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1343NotificationCenterWebGetInstanceFingerprint.methodOrNull,
                    Telegram1343AccountInstanceWebFactoryFingerprint.methodOrNull,
                    Telegram1343SendHelperWebInstanceFingerprint.methodOrNull,
                    Telegram1343ForwardOptionsWebDefaultFingerprint.methodOrNull,
                    Telegram1343SendHelperWebTextCopyFingerprint.methodOrNull,
                )
                require(staticRuntimeMethods.size == 5) { "A Telegram 13.4.3 static runtime fingerprint did not resolve" }
                staticRuntimeMethods.forEach { method ->
                    require(method.accessFlags and 0x8 != 0) {
                        "Telegram 13.4.3 runtime factory ${method.definingClass}->${method.name} is not static"
                    }
                }
                val instanceRuntimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1343NotificationCenterAndroidAddObserverFingerprint.methodOrNull,
                    Telegram1343NotificationCenterAndroidPostFingerprint.methodOrNull,
                    Telegram1343MessageObjectAndroidCanForwardFingerprint.methodOrNull,
                    Telegram1343SendHelperAndroidForwardFingerprint.methodOrNull,
                    Telegram1343SendHelperAndroidCopyFingerprint.methodOrNull,
                    Telegram1343SendHelperAndroidCopySendFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1343NotificationCenterWebAddObserverFingerprint.methodOrNull,
                    Telegram1343NotificationCenterWebPostFingerprint.methodOrNull,
                    Telegram1343MessageObjectWebCanForwardFingerprint.methodOrNull,
                    Telegram1343SendHelperWebForwardFingerprint.methodOrNull,
                    Telegram1343SendHelperWebCopyFingerprint.methodOrNull,
                    Telegram1343SendHelperWebCopySendFingerprint.methodOrNull,
                )
                require(instanceRuntimeMethods.size == 6) { "A Telegram 13.4.3 instance runtime fingerprint did not resolve" }
                instanceRuntimeMethods.forEach { method ->
                    require(method.accessFlags and 0x8 == 0) {
                        "Telegram 13.4.3 runtime method ${method.definingClass}->${method.name} unexpectedly static"
                    }
                }
                injectStartup("Lorg/telegram/messenger/a;", "onCreate", """
                    const/16 v0, 0x${if (androidProfile) "8" else "9"}
                    move-object/from16 v1, p0
                invoke-static {v0, v1}, Lapp/template/extension/telegram/MorpheForwardingRuntime;->install(ILjava/lang/Object;)V
                """.trimIndent(), 2, if (androidProfile) 8 else 9)
            }
            current1342Profile != null -> {
                // ProfileActivity is not the root Settings list. Keep its
                // fingerprint only for Android/Web runtime profile selection.
                val androidProfile = Telegram1342MessageNotificationAndroidFingerprint.methodOrNull != null
                val webProfile = Telegram1342MessageNotificationWebFingerprint.methodOrNull != null
                require(androidProfile.xor(webProfile)) {
                    "Could not uniquely identify Telegram Android vs Web 13.4.2 Morphe runtime profile"
                }
                requireNotNull(Telegram1342ApplicationOnCreateFingerprint.methodOrNull) {
                    "Missing Telegram 13.4.2 Application.onCreate()V"
                }
                val profileUserIdFieldMethod = requireNotNull(
                    Telegram1342ProfileActivityUserIdFieldFingerprint.methodOrNull
                ) { "Missing Telegram 13.4.2 ProfileActivity.e1 user-id field read" }
                require(
                    profileUserIdFieldMethod.definingClass == current1342Profile.definingClass &&
                        profileUserIdFieldMethod.name == current1342Profile.name &&
                        profileUserIdFieldMethod.parameterTypes.map { it.toString() } == current1342Profile.parameterTypes.map { it.toString() } &&
                        profileUserIdFieldMethod.returnType == current1342Profile.returnType
                ) { "ProfileActivity.e1 field fingerprint resolved outside createView(Context)" }
                val userConfigFieldMethod = requireNotNull(
                    (if (androidProfile) Telegram1342UserConfigClientIdAndroidFieldFingerprint
                    else Telegram1342UserConfigClientIdWebFieldFingerprint).methodOrNull
                ) { "Missing Telegram 13.4.2 UserConfig.n client-id field read" }
                require(
                    userConfigFieldMethod.definingClass == current1342Profile.definingClass &&
                        userConfigFieldMethod.name == current1342Profile.name &&
                        userConfigFieldMethod.parameterTypes.map { it.toString() } == current1342Profile.parameterTypes.map { it.toString() } &&
                        userConfigFieldMethod.returnType == current1342Profile.returnType
                ) { "UserConfig.n field fingerprint resolved outside ProfileActivity.createView(Context)" }
                val runtimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1342UserConfigClientIdAndroidFieldFingerprint.methodOrNull,
                    Telegram1342NotificationCenterAndroidGetInstanceFingerprint.methodOrNull,
                    Telegram1342NotificationCenterAndroidAddObserverFingerprint.methodOrNull,
                    Telegram1342NotificationCenterAndroidDelegateFingerprint.methodOrNull,
                    Telegram1342NotificationCenterAndroidPostFingerprint.methodOrNull,
                    Telegram1342MessageNotificationAndroidFingerprint.methodOrNull,
                    
                    
                    Telegram1342MessageObjectAndroidCanForwardFingerprint.methodOrNull,
                    Telegram1342AccountInstanceAndroidFactoryFingerprint.methodOrNull,
                    Telegram1342SendHelperAndroidInstanceFingerprint.methodOrNull,
                    Telegram1342SendHelperAndroidForwardFingerprint.methodOrNull,
                    Telegram1342ForwardOptionsAndroidDefaultFingerprint.methodOrNull,
                    Telegram1342SendHelperAndroidCopyFingerprint.methodOrNull,
                    Telegram1342SendHelperAndroidCopySendFingerprint.methodOrNull,
                    Telegram1342SendHelperAndroidTextCopyFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1342UserConfigClientIdWebFieldFingerprint.methodOrNull,
                    Telegram1342NotificationCenterWebGetInstanceFingerprint.methodOrNull,
                    Telegram1342NotificationCenterWebAddObserverFingerprint.methodOrNull,
                    Telegram1342NotificationCenterWebDelegateFingerprint.methodOrNull,
                    Telegram1342NotificationCenterWebPostFingerprint.methodOrNull,
                    Telegram1342MessageNotificationWebFingerprint.methodOrNull,
                    
                    
                    Telegram1342MessageObjectWebCanForwardFingerprint.methodOrNull,
                    Telegram1342AccountInstanceWebFactoryFingerprint.methodOrNull,
                    Telegram1342SendHelperWebInstanceFingerprint.methodOrNull,
                    Telegram1342SendHelperWebForwardFingerprint.methodOrNull,
                    Telegram1342ForwardOptionsWebDefaultFingerprint.methodOrNull,
                    Telegram1342SendHelperWebCopyFingerprint.methodOrNull,
                    Telegram1342SendHelperWebCopySendFingerprint.methodOrNull,
                    Telegram1342SendHelperWebTextCopyFingerprint.methodOrNull,
                )
                require(runtimeMethods.size == 14) {
                    "A Telegram 13.4.2 Morphe runtime fingerprint did not resolve"
                }
                val staticRuntimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1342NotificationCenterAndroidGetInstanceFingerprint.methodOrNull,
                    Telegram1342AccountInstanceAndroidFactoryFingerprint.methodOrNull,
                    Telegram1342SendHelperAndroidInstanceFingerprint.methodOrNull,
                    Telegram1342ForwardOptionsAndroidDefaultFingerprint.methodOrNull,
                    Telegram1342SendHelperAndroidTextCopyFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1342NotificationCenterWebGetInstanceFingerprint.methodOrNull,
                    Telegram1342AccountInstanceWebFactoryFingerprint.methodOrNull,
                    Telegram1342SendHelperWebInstanceFingerprint.methodOrNull,
                    Telegram1342ForwardOptionsWebDefaultFingerprint.methodOrNull,
                    Telegram1342SendHelperWebTextCopyFingerprint.methodOrNull,
                )
                require(staticRuntimeMethods.size == 5) { "A Telegram 13.4.2 static runtime fingerprint did not resolve" }
                staticRuntimeMethods.forEach { method ->
                    require(method.accessFlags and 0x8 != 0) {
                        "Telegram 13.4.2 runtime factory ${method.definingClass}->${method.name} is not static"
                    }
                }
                val instanceRuntimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1342NotificationCenterAndroidAddObserverFingerprint.methodOrNull,
                    Telegram1342NotificationCenterAndroidPostFingerprint.methodOrNull,
                    Telegram1342MessageObjectAndroidCanForwardFingerprint.methodOrNull,
                    Telegram1342SendHelperAndroidForwardFingerprint.methodOrNull,
                    Telegram1342SendHelperAndroidCopyFingerprint.methodOrNull,
                    Telegram1342SendHelperAndroidCopySendFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1342NotificationCenterWebAddObserverFingerprint.methodOrNull,
                    Telegram1342NotificationCenterWebPostFingerprint.methodOrNull,
                    Telegram1342MessageObjectWebCanForwardFingerprint.methodOrNull,
                    Telegram1342SendHelperWebForwardFingerprint.methodOrNull,
                    Telegram1342SendHelperWebCopyFingerprint.methodOrNull,
                    Telegram1342SendHelperWebCopySendFingerprint.methodOrNull,
                )
                require(instanceRuntimeMethods.size == 6) { "A Telegram 13.4.2 instance runtime fingerprint did not resolve" }
                instanceRuntimeMethods.forEach { method ->
                    require(method.accessFlags and 0x8 == 0) {
                        "Telegram 13.4.2 runtime method ${method.definingClass}->${method.name} unexpectedly static"
                    }
                }
                injectStartup("Lorg/telegram/messenger/a;", "onCreate", """
                    const/4 v0, 0x${if (androidProfile) "6" else "7"}
                    move-object/from16 v1, p0
                invoke-static {v0, v1}, Lapp/template/extension/telegram/MorpheForwardingRuntime;->install(ILjava/lang/Object;)V
                """.trimIndent(), 2, if (androidProfile) 6 else 7)
            }
            current1341Profile != null -> {
                // ProfileActivity is not the root Settings list. Keep its
                // fingerprint only for Android/Web runtime profile selection.
                val androidProfile = Telegram1341MessageNotificationAndroidFingerprint.methodOrNull != null
                val webProfile = Telegram1341MessageNotificationWebFingerprint.methodOrNull != null
                require(androidProfile.xor(webProfile)) {
                    "Could not uniquely identify Telegram Android vs Web 13.4.1 Morphe runtime profile"
                }
                requireNotNull(Telegram1341ApplicationOnCreateFingerprint.methodOrNull) {
                    "Missing Telegram 13.4.1 Application.onCreate()V"
                }
                val profileUserIdFieldMethod = requireNotNull(
                    Telegram1341ProfileActivityUserIdFieldFingerprint.methodOrNull
                ) { "Missing Telegram 13.4.1 ProfileActivity.e1 user-id field read" }
                require(
                    profileUserIdFieldMethod.definingClass == current1341Profile.definingClass &&
                        profileUserIdFieldMethod.name == current1341Profile.name &&
                        profileUserIdFieldMethod.parameterTypes.map { it.toString() } == current1341Profile.parameterTypes.map { it.toString() } &&
                        profileUserIdFieldMethod.returnType == current1341Profile.returnType
                ) { "ProfileActivity.e1 field fingerprint resolved outside createView(Context)" }
                val userConfigFieldMethod = requireNotNull(
                    (if (androidProfile) Telegram1341UserConfigClientIdAndroidFieldFingerprint
                    else Telegram1341UserConfigClientIdWebFieldFingerprint).methodOrNull
                ) { "Missing Telegram 13.4.1 UserConfig.n client-id field read" }
                require(
                    userConfigFieldMethod.definingClass == current1341Profile.definingClass &&
                        userConfigFieldMethod.name == current1341Profile.name &&
                        userConfigFieldMethod.parameterTypes.map { it.toString() } == current1341Profile.parameterTypes.map { it.toString() } &&
                        userConfigFieldMethod.returnType == current1341Profile.returnType
                ) { "UserConfig.n field fingerprint resolved outside ProfileActivity.createView(Context)" }
                val runtimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1341UserConfigClientIdAndroidFieldFingerprint.methodOrNull,
                    Telegram1341NotificationCenterAndroidGetInstanceFingerprint.methodOrNull,
                    Telegram1341NotificationCenterAndroidAddObserverFingerprint.methodOrNull,
                    Telegram1341NotificationCenterAndroidDelegateFingerprint.methodOrNull,
                    Telegram1341NotificationCenterAndroidPostFingerprint.methodOrNull,
                    Telegram1341MessageNotificationAndroidFingerprint.methodOrNull,
                    
                    
                    Telegram1341MessageObjectAndroidCanForwardFingerprint.methodOrNull,
                    Telegram1341AccountInstanceAndroidFactoryFingerprint.methodOrNull,
                    Telegram1341SendHelperAndroidInstanceFingerprint.methodOrNull,
                    Telegram1341SendHelperAndroidForwardFingerprint.methodOrNull,
                    Telegram1341ForwardOptionsAndroidDefaultFingerprint.methodOrNull,
                    Telegram1341SendHelperAndroidCopyFingerprint.methodOrNull,
                    Telegram1341SendHelperAndroidCopySendFingerprint.methodOrNull,
                    Telegram1341SendHelperAndroidTextCopyFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1341UserConfigClientIdWebFieldFingerprint.methodOrNull,
                    Telegram1341NotificationCenterWebGetInstanceFingerprint.methodOrNull,
                    Telegram1341NotificationCenterWebAddObserverFingerprint.methodOrNull,
                    Telegram1341NotificationCenterWebDelegateFingerprint.methodOrNull,
                    Telegram1341NotificationCenterWebPostFingerprint.methodOrNull,
                    Telegram1341MessageNotificationWebFingerprint.methodOrNull,
                    
                    
                    Telegram1341MessageObjectWebCanForwardFingerprint.methodOrNull,
                    Telegram1341AccountInstanceWebFactoryFingerprint.methodOrNull,
                    Telegram1341SendHelperWebInstanceFingerprint.methodOrNull,
                    Telegram1341SendHelperWebForwardFingerprint.methodOrNull,
                    Telegram1341ForwardOptionsWebDefaultFingerprint.methodOrNull,
                    Telegram1341SendHelperWebCopyFingerprint.methodOrNull,
                    Telegram1341SendHelperWebCopySendFingerprint.methodOrNull,
                    Telegram1341SendHelperWebTextCopyFingerprint.methodOrNull,
                )
                require(runtimeMethods.size == 14) { "A Telegram 13.4.1 Morphe runtime fingerprint did not resolve" }
                val staticRuntimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1341NotificationCenterAndroidGetInstanceFingerprint.methodOrNull,
                    Telegram1341AccountInstanceAndroidFactoryFingerprint.methodOrNull,
                    Telegram1341SendHelperAndroidInstanceFingerprint.methodOrNull,
                    Telegram1341ForwardOptionsAndroidDefaultFingerprint.methodOrNull,
                    Telegram1341SendHelperAndroidTextCopyFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1341NotificationCenterWebGetInstanceFingerprint.methodOrNull,
                    Telegram1341AccountInstanceWebFactoryFingerprint.methodOrNull,
                    Telegram1341SendHelperWebInstanceFingerprint.methodOrNull,
                    Telegram1341ForwardOptionsWebDefaultFingerprint.methodOrNull,
                    Telegram1341SendHelperWebTextCopyFingerprint.methodOrNull,
                )
                require(staticRuntimeMethods.size == 5) { "A Telegram 13.4.1 static runtime fingerprint did not resolve" }
                staticRuntimeMethods.forEach { method ->
                    require(method.accessFlags and 0x8 != 0) {
                        "Telegram 13.4.1 runtime factory ${method.definingClass}->${method.name} is not static"
                    }
                }
                val instanceRuntimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1341NotificationCenterAndroidAddObserverFingerprint.methodOrNull,
                    Telegram1341NotificationCenterAndroidPostFingerprint.methodOrNull,
                    Telegram1341MessageObjectAndroidCanForwardFingerprint.methodOrNull,
                    Telegram1341SendHelperAndroidForwardFingerprint.methodOrNull,
                    Telegram1341SendHelperAndroidCopyFingerprint.methodOrNull,
                    Telegram1341SendHelperAndroidCopySendFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1341NotificationCenterWebAddObserverFingerprint.methodOrNull,
                    Telegram1341NotificationCenterWebPostFingerprint.methodOrNull,
                    Telegram1341MessageObjectWebCanForwardFingerprint.methodOrNull,
                    Telegram1341SendHelperWebForwardFingerprint.methodOrNull,
                    Telegram1341SendHelperWebCopyFingerprint.methodOrNull,
                    Telegram1341SendHelperWebCopySendFingerprint.methodOrNull,
                )
                require(instanceRuntimeMethods.size == 6) { "A Telegram 13.4.1 instance runtime fingerprint did not resolve" }
                instanceRuntimeMethods.forEach { method ->
                    require(method.accessFlags and 0x8 == 0) {
                        "Telegram 13.4.1 runtime method ${method.definingClass}->${method.name} unexpectedly static"
                    }
                }
                injectStartup("Lorg/telegram/messenger/a;", "onCreate", """
                    const/4 v0, 0x${if (androidProfile) "4" else "5"}
                    move-object/from16 v1, p0
                invoke-static {v0, v1}, Lapp/template/extension/telegram/MorpheForwardingRuntime;->install(ILjava/lang/Object;)V
                """.trimIndent(), 2, if (androidProfile) 4 else 5)
            }
            else -> error("Could not uniquely resolve the Telegram Android or Telegram Web Morphe Settings row builder")
        }


        when {
            // The 13.4.3, 13.4.2 and 13.4.1 branches above already validate their own
            // Application.onCreate fingerprint and inject MorpheForwardingRuntime.
            // Do not fall through to the pre-R8 ApplicationLoader fallback here:
            // modern Telegram builds do not contain postInitApplication().
            current1344Profile != null || current1343Profile != null -> Unit
            current1342Profile != null -> Unit
            current1341Profile != null -> Unit
            currentAndroid != null -> {
                requireNotNull(Telegram1340ApplicationOnCreateFingerprint.methodOrNull) {
                    "Missing Telegram 13.4.0 Application.onCreate()V"
                }
                listOf(
                    Telegram1340NotificationCenterAndroidGetInstanceFingerprint,
                    Telegram1340NotificationCenterAndroidAddObserverFingerprint,
                    Telegram1340NotificationCenterAndroidDelegateFingerprint,
                    Telegram1340NotificationCenterAndroidPostFingerprint,
                    Telegram1340MessageNotificationAndroidFingerprint,
                    Telegram1340MessageObjectAndroidCanForwardFingerprint,
                    Telegram1340AccountInstanceAndroidFactoryFingerprint,
                    Telegram1340SendHelperAndroidInstanceFingerprint,
                    Telegram1340SendHelperAndroidForwardFingerprint,
                    Telegram1340ForwardOptionsAndroidDefaultFingerprint,
                    Telegram1340SendHelperAndroidCopyFingerprint,
                    Telegram1340SendHelperAndroidCopySendFingerprint,
                    Telegram1340SendHelperAndroidTextCopyFingerprint,
                ).forEach { fingerprint -> requireNotNull(fingerprint.methodOrNull) {
                    "Missing a verified Telegram 13.4.0 Android Morphe runtime fingerprint"
                } }
                injectStartup("Lorg/telegram/messenger/a;", "onCreate", """
                    const/4 v0, 0x2
                    move-object/from16 v1, p0
                invoke-static {v0, v1}, Lapp/template/extension/telegram/MorpheForwardingRuntime;->install(ILjava/lang/Object;)V
                """.trimIndent(), 0, 2)
            }
            currentWeb != null -> {
                requireNotNull(Telegram1340ApplicationOnCreateFingerprint.methodOrNull) {
                    "Missing Telegram 13.4.0 Application.onCreate()V"
                }
                listOf(
                    Telegram1340NotificationCenterWebGetInstanceFingerprint,
                    Telegram1340NotificationCenterWebAddObserverFingerprint,
                    Telegram1340NotificationCenterWebDelegateFingerprint,
                    Telegram1340NotificationCenterWebPostFingerprint,
                    Telegram1340MessageNotificationWebFingerprint,
                    Telegram1340MessageObjectWebCanForwardFingerprint,
                    Telegram1340AccountInstanceWebFactoryFingerprint,
                    Telegram1340SendHelperWebInstanceFingerprint,
                    Telegram1340SendHelperWebForwardFingerprint,
                    Telegram1340ForwardOptionsWebDefaultFingerprint,
                    Telegram1340SendHelperWebCopyFingerprint,
                    Telegram1340SendHelperWebCopySendFingerprint,
                    Telegram1340SendHelperWebTextCopyFingerprint,
                ).forEach { fingerprint -> requireNotNull(fingerprint.methodOrNull) {
                    "Missing a verified Telegram 13.4.0 Web Morphe runtime fingerprint"
                } }
                injectStartup("Lorg/telegram/messenger/a;", "onCreate", """
                    const/4 v0, 0x3
                    move-object/from16 v1, p0
                invoke-static {v0, v1}, Lapp/template/extension/telegram/MorpheForwardingRuntime;->install(ILjava/lang/Object;)V
                """.trimIndent(), 0, 3)
            }
            legacyR8Android != null -> {
                requireNotNull(TelegramR8ApplicationOnCreateNormalFingerprint.methodOrNull) {
                    "Missing Telegram Android legacy R8 Application.onCreate()V"
                }
                val startupClass = "Lorg/telegram/messenger/t0;"
                injectStartup(startupClass, "onCreate", """
                    const/4 v0, 0x0
                    move-object/from16 v1, p0
                invoke-static {v0, v1}, Lapp/template/extension/telegram/MorpheForwardingRuntime;->install(ILjava/lang/Object;)V
                """.trimIndent(), 2, 0)
            }
            legacyR8Web != null -> {
                requireNotNull(TelegramR8ApplicationOnCreateWebFingerprint.methodOrNull) {
                    "Missing Telegram Web legacy R8 Application.onCreate()V"
                }
                val startupClass = "Lorg/telegram/messenger/s0;"
                injectStartup(startupClass, "onCreate", """
                    const/4 v0, 0x1
                    move-object/from16 v1, p0
                invoke-static {v0, v1}, Lapp/template/extension/telegram/MorpheForwardingRuntime;->install(ILjava/lang/Object;)V
                """.trimIndent(), 2, 1)
            }
            else -> {
                requireNotNull(postInitApplicationFingerprint.methodOrNull) {
                    "Missing legacy ApplicationLoader.postInitApplication()V"
                }
                injectStartup(
                    "Lorg/telegram/messenger/ApplicationLoader;", "postInitApplication",
                    "invoke-static {}, Lapp/template/extension/telegram/MorpheForwardingRuntime;->install()V", 1,
                )
            }
        }
    }
}
