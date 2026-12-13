package app.template.patches.telegram.settings

import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.Telegram1346ProfileActivityCreateViewAndroidFingerprint
import app.template.patches.telegram.Telegram1346ProfileActivityCreateViewWebFingerprint
import app.template.patches.telegram.Telegram1346ProfileActivityUserIdFieldFingerprint
import app.template.patches.telegram.Telegram1346NativeSettingsBuilderAndroidFingerprint
import app.template.patches.telegram.Telegram1346NativeSettingsBuilderWebFingerprint
import app.template.patches.telegram.Telegram1346NativeSettingsClickAndroidFingerprint
import app.template.patches.telegram.Telegram1346NativeSettingsClickWebFingerprint
import app.template.patches.telegram.Telegram1346NativeSettingsRowFactoryAndroidFingerprint
import app.template.patches.telegram.Telegram1346NativeSettingsRowFactoryWebFingerprint
import app.template.patches.telegram.Telegram1346NativeSettingsRowBinderAndroidFingerprint
import app.template.patches.telegram.Telegram1346NativeSettingsRowBinderWebFingerprint
import app.template.patches.telegram.Telegram1346ApplicationOnCreateFingerprint
import app.template.patches.telegram.Telegram1346NotificationCenterAndroidGetInstanceFingerprint
import app.template.patches.telegram.Telegram1346NotificationCenterAndroidAddObserverFingerprint
import app.template.patches.telegram.Telegram1346NotificationCenterAndroidDelegateFingerprint
import app.template.patches.telegram.Telegram1346NotificationCenterAndroidPostFingerprint
import app.template.patches.telegram.Telegram1346NotificationCenterWebGetInstanceFingerprint
import app.template.patches.telegram.Telegram1346NotificationCenterWebAddObserverFingerprint
import app.template.patches.telegram.Telegram1346NotificationCenterWebDelegateFingerprint
import app.template.patches.telegram.Telegram1346NotificationCenterWebPostFingerprint
import app.template.patches.telegram.Telegram1346MessageObjectAndroidOwnerFieldFingerprint
import app.template.patches.telegram.Telegram1346MessageObjectAndroidTextFieldFingerprint
import app.template.patches.telegram.Telegram1346MessageObjectWebOwnerFieldFingerprint
import app.template.patches.telegram.Telegram1346MessageObjectWebTextFieldFingerprint
import app.template.patches.telegram.Telegram1346MessageObjectAndroidCanForwardFingerprint
import app.template.patches.telegram.Telegram1346MessageObjectWebCanForwardFingerprint
import app.template.patches.telegram.Telegram1346AccountInstanceAndroidFactoryFingerprint
import app.template.patches.telegram.Telegram1346AccountInstanceWebFactoryFingerprint
import app.template.patches.telegram.Telegram1346SendHelperAndroidInstanceFingerprint
import app.template.patches.telegram.Telegram1346SendHelperWebInstanceFingerprint
import app.template.patches.telegram.Telegram1346SendHelperAndroidForwardFingerprint
import app.template.patches.telegram.Telegram1346SendHelperWebForwardFingerprint
import app.template.patches.telegram.Telegram1346ForwardOptionsAndroidDefaultFingerprint
import app.template.patches.telegram.Telegram1346ForwardOptionsWebDefaultFingerprint
import app.template.patches.telegram.Telegram1346SendHelperAndroidCopyFingerprint
import app.template.patches.telegram.Telegram1346SendHelperWebCopyFingerprint
import app.template.patches.telegram.Telegram1346SendHelperAndroidCopySendFingerprint
import app.template.patches.telegram.Telegram1346SendHelperWebCopySendFingerprint
import app.template.patches.telegram.Telegram1346SendHelperAndroidTextCopyFingerprint
import app.template.patches.telegram.Telegram1346SendHelperWebTextCopyFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

/**
 * Adds Morphe Settings to Telegram 13.4.6's native Settings list using Telegram's own row factory and click dispatcher.
 * The row uses Telegram's own adapter and native settings-cell binding.
 */


@Suppress("unused")
val telegramMorpheSettingsPatch = patch(
    name = "Morphe Settings",
    description = "Adds the native Morphe Settings row and installs the Telegram 13.4.6 automation runtime.",
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    dependsOn(telegramSpoofDependency(), telegramMorpheBackgroundAutomationPatch)

    execute {
        fun registerMorpheSettingsComponents() {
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
                    if (element.tagName == "activity" && element.getAttributeNS(androidNs, "name") == activityName) {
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
                    if (element.tagName == "service" && element.getAttributeNS(androidNs, "name") == serviceName) {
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
                    if (element.tagName == "property" && element.getAttributeNS(androidNs, "name") == "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE") {
                        subtype = element
                        break
                    }
                }
                val property = subtype ?: doc.createElement("property").also { service.appendChild(it) }
                property.setAttributeNS(androidNs, "android:name", "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE")
                property.setAttributeNS(androidNs, "android:value", "User-enabled Telegram message forwarding automation")
            }
        }

        // Register components only when this user-selected patch is applied.
        // This avoids a separately default-disabled manifest dependency being skipped.
        registerMorpheSettingsComponents()

        /**
         * Telegram 13.4.6 uses ProfileActivity.p4() for native Settings row IDs,
         * I2() for clicks, and xo8/ip8 for native row type/binding.
         */
        fun patchTelegram1346NativeSettingsMenu(androidProfile: Boolean) {
            val ownerType = if (androidProfile) "Lh7a;" else "Lg8a;"
            val itemType = if (androidProfile) "Lh3c;" else "Lg4c;"
            val factoryType = if (androidProfile) "Ld7a;" else "Lc8a;"
            val rowId = 0x4d4f5250
            val factoryParameters = listOf(
                "I", "I", "I", "I",
                "Ljava/lang/CharSequence;", "Ljava/lang/CharSequence;", "Ljava/lang/CharSequence;"
            )
            val builderFingerprint = requireNotNull(
                (if (androidProfile) Telegram1346NativeSettingsBuilderAndroidFingerprint
                else Telegram1346NativeSettingsBuilderWebFingerprint).methodOrNull
            ) { "Missing Telegram 13.4.6 native Settings builder $ownerType.b0(ArrayList;)V" }
            val clickFingerprint = requireNotNull(
                (if (androidProfile) Telegram1346NativeSettingsClickAndroidFingerprint
                else Telegram1346NativeSettingsClickWebFingerprint).methodOrNull
            ) { "Missing Telegram 13.4.6 native Settings click dispatcher $ownerType.i0($itemType)V" }
            val factoryFingerprint = requireNotNull(
                (if (androidProfile) Telegram1346NativeSettingsRowFactoryAndroidFingerprint
                else Telegram1346NativeSettingsRowFactoryWebFingerprint).methodOrNull
            ) { "Missing Telegram 13.4.6 native Settings row factory $factoryType.i(...)" }
            val binderFingerprint = requireNotNull(
                (if (androidProfile) Telegram1346NativeSettingsRowBinderAndroidFingerprint
                else Telegram1346NativeSettingsRowBinderWebFingerprint).methodOrNull
            ) { "Missing Telegram 13.4.6 native Settings row binder $factoryType.b(...)" }

            require(builderFingerprint.definingClass == ownerType &&
                builderFingerprint.name == "b0" &&
                builderFingerprint.parameterTypes.map { it.toString() } == listOf("Ljava/util/ArrayList;") &&
                builderFingerprint.returnType == "V") {
                "Telegram 13.4.6 native Settings builder signature changed"
            }
            require(clickFingerprint.definingClass == ownerType &&
                clickFingerprint.name == "i0" &&
                clickFingerprint.parameterTypes.map { it.toString() } == listOf(itemType) &&
                clickFingerprint.returnType == "V") {
                "Telegram 13.4.6 native Settings click signature changed"
            }
            require(factoryFingerprint.definingClass == factoryType &&
                factoryFingerprint.name == "i" &&
                factoryFingerprint.parameterTypes.map { it.toString() } == factoryParameters &&
                factoryFingerprint.returnType == itemType) {
                "Telegram 13.4.6 native Settings row factory signature changed"
            }
            require(binderFingerprint.definingClass == factoryType &&
                binderFingerprint.name == "b" &&
                binderFingerprint.returnType == "V") {
                "Telegram 13.4.6 native Settings row binder signature changed"
            }

            val bridgeName = "morpheAddSettingsRow"
            val bridgeDescriptor = "(Ljava/util/ArrayList;)V"
            val factoryReference = "$factoryType->i(${factoryParameters.joinToString("")})$itemType"
            var ownerPatched = false

            classDefForEach { classDef ->
                if (classDef.type != ownerType) return@classDefForEach
                require(classDef.superclass == "Lorg/telegram/ui/ActionBar/e;") {
                    "Telegram 13.4.6 native Settings owner $ownerType no longer extends ActionBar.BaseFragment"
                }
                val mutableClass = mutableClassDefBy(classDef)
                val builder = mutableClass.methods.singleOrNull {
                    it.name == "b0" &&
                        it.parameterTypes.map { parameter -> parameter.toString() } == listOf("Ljava/util/ArrayList;") &&
                        it.returnType == "V"
                } ?: error("Could not mutate Telegram 13.4.6 native Settings builder $ownerType.b0")
                val click = mutableClass.methods.singleOrNull {
                    it.name == "i0" &&
                        it.parameterTypes.map { parameter -> parameter.toString() } == listOf(itemType) &&
                        it.returnType == "V"
                } ?: error("Could not mutate Telegram 13.4.6 native Settings dispatcher $ownerType.i0")

                val builderImplementation = requireNotNull(builder.implementation) {
                    "Telegram 13.4.6 native Settings builder has no implementation"
                }
                val builderInstructions = requireNotNull(builder.instructionsOrNull)
                require(builderImplementation.registerCount == 24 &&
                    builderInstructions.count { it.opcode == Opcode.RETURN_VOID } == 2 &&
                    builderInstructions.lastOrNull()?.opcode == Opcode.RETURN_VOID) {
                    "Telegram 13.4.6 native Settings builder control-flow/register layout changed"
                }
                val listMove = builderInstructions.getOrNull(1) as? TwoRegisterInstruction
                require(builderInstructions[1].opcode == Opcode.MOVE_OBJECT_FROM16 &&
                    listMove?.registerA == 1 && listMove.registerB == 23) {
                    "Telegram 13.4.6 native Settings builder no longer keeps its ArrayList in v1"
                }

                val factoryCalls = builderInstructions.mapIndexedNotNull { index, instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    index.takeIf {
                        instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                            reference?.definingClass == factoryType &&
                            reference.name == "i" &&
                            reference.parameterTypes.map { it.toString() } == factoryParameters &&
                            reference.returnType == itemType
                    }
                }
                require(factoryCalls.size == 23) {
                    "Telegram 13.4.6 native Settings row-factory count changed: expected 23, found ${factoryCalls.size}"
                }
                val accountFactoryIndices = factoryCalls.filter { callIndex ->
                    val call = builderInstructions[callIndex] as? RegisterRangeInstruction ?: return@filter false
                    val idRegister = call.startRegister
                    val lastIdWrite = builderInstructions.take(callIndex).lastOrNull { instruction ->
                        instruction.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) &&
                            (instruction as? OneRegisterInstruction)?.registerA == idRegister
                    }
                    (lastIdWrite as? NarrowLiteralInstruction)?.narrowLiteral == 1
                }
                require(accountFactoryIndices.size == 1) {
                    "Telegram 13.4.6 native Account row (ID 1) is ambiguous: ${accountFactoryIndices.size} candidates"
                }
                val accountFactoryIndex = accountFactoryIndices.single()
                val accountFactoryCall = builderInstructions[accountFactoryIndex] as? RegisterRangeInstruction
                require(accountFactoryCall?.startRegister == 14 && accountFactoryCall.registerCount == 7) {
                    "Telegram 13.4.6 native Account row factory register range changed"
                }
                fun literalLoadAt(index: Int, register: Int, expected: Int): Boolean {
                    val instruction = builderInstructions.getOrNull(index) ?: return false
                    val destination = instruction as? OneRegisterInstruction ?: return false
                    val literal = instruction as? NarrowLiteralInstruction ?: return false
                    return destination.registerA == register && literal.narrowLiteral == expected
                }
                val iconLoad = builderInstructions.getOrNull(accountFactoryIndex - 1)
                require(literalLoadAt(accountFactoryIndex - 4, 14, 1) &&
                    literalLoadAt(accountFactoryIndex - 3, 15, -0xe35a13) &&
                    literalLoadAt(accountFactoryIndex - 2, 16, -0xeb771f) &&
                    (iconLoad as? OneRegisterInstruction)?.registerA == 17 &&
                    (iconLoad as? NarrowLiteralInstruction)?.narrowLiteral?.let { it > 0 } == true) {
                    "Telegram 13.4.6 native Account row ID/palette/icon register layout changed"
                }
                require(builderInstructions.none {
                    (it as? NarrowLiteralInstruction)?.narrowLiteral == rowId
                }) { "Morphe native Settings row ID already appears in Telegram's builder" }
                require(mutableClass.methods.none {
                    it.name == bridgeName &&
                        it.parameterTypes.map { parameter -> parameter.toString() } == listOf("Ljava/util/ArrayList;")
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

                // The first return belongs to Settings search; the final return is the
                // main Settings list. Inject only at the final exit.
                builder.addInstructions(builderInstructions.lastIndex,
                    "invoke-static {v1}, $ownerType->$bridgeName$bridgeDescriptor")

                val clickImplementation = requireNotNull(click.implementation) {
                    "Telegram 13.4.6 native Settings click dispatcher has no implementation"
                }
                val clickInstructions = requireNotNull(click.instructionsOrNull)
                require(clickImplementation.registerCount == 8) {
                    "Telegram 13.4.6 native Settings click register layout changed: ${clickImplementation.registerCount}"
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
                    "Telegram 13.4.6 native Settings click ID read changed: ${idReadIndices.size} matches"
                }
                val idReadIndex = idReadIndices.single()
                val idRead = clickInstructions[idReadIndex] as? TwoRegisterInstruction
                require(idRead?.registerA == 7 && idRead.registerB == 7) {
                    "Telegram 13.4.6 native Settings click ID is no longer read from p1"
                }
                val clickAt = idReadIndex + 1
                val settingsString = clickInstructions.getOrNull(clickAt) as? ReferenceInstruction
                val settingsStringValue = settingsString?.reference as? StringReference
                require(clickInstructions[clickAt].opcode == Opcode.CONST_STRING &&
                    settingsStringValue?.string == "settings" &&
                    clickInstructions.getOrNull(clickAt + 1)?.opcode == Opcode.PACKED_SWITCH) {
                    "Telegram 13.4.6 native Settings click switch layout changed"
                }
                require(clickInstructions.none {
                    (it as? NarrowLiteralInstruction)?.narrowLiteral == rowId
                }) { "Morphe native Settings row ID already appears in Telegram's click dispatcher" }
                click.addInstructions(clickAt, """
                    const v0, $rowId
                    if-ne p1, v0, :morphe_native_settings_stock_1346
                    invoke-virtual {p0}, Lorg/telegram/ui/ActionBar/e;->getParentActivity()Landroid/app/Activity;
                    move-result-object v0
                    invoke-static {v0}, Lapp/template/extension/telegram/MorpheSettingsEntry;->openFromNative(Landroid/app/Activity;)V
                    return-void
                    :morphe_native_settings_stock_1346
                """.trimIndent())
                ownerPatched = true
            }
            require(ownerPatched) { "Telegram 13.4.6 native Settings builder/click owner $ownerType was not patched" }

            var binderPatched = false
            classDefForEach { classDef ->
                if (classDef.type != factoryType) return@classDefForEach
                val mutableFactory = mutableClassDefBy(classDef)
                val binder = mutableFactory.methods.singleOrNull {
                    it.name == "b" &&
                        it.parameterTypes.map { parameter -> parameter.toString() } ==
                            binderFingerprint.parameterTypes.map { parameter -> parameter.toString() } &&
                        it.returnType == "V"
                } ?: error("Could not mutate Telegram 13.4.6 native Settings row binder $factoryType.b")
                val binderInstructions = requireNotNull(binder.instructionsOrNull)
                require(binder.implementation!!.registerCount == 14) {
                    "Telegram 13.4.6 native Settings row binder register layout changed"
                }
                val imageResourceIndex = binderInstructions.indexOfFirst { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                        reference?.definingClass == "Landroid/widget/ImageView;" &&
                        reference.name == "setImageResource" &&
                        reference.parameterTypes.map { it.toString() } == listOf("I") &&
                        reference.returnType == "V"
                }
                val updateColorsIndices = binderInstructions.mapIndexedNotNull { index, instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    index.takeIf {
                        reference?.name == "updateColors" &&
                            reference.returnType == "V" &&
                            reference.parameterTypes.isEmpty()
                    }
                }
                require(imageResourceIndex >= 0 && updateColorsIndices.size == 1 &&
                    updateColorsIndices.single() > imageResourceIndex) {
                    "Telegram 13.4.6 native Settings icon/updateColors order changed"
                }
                val updateColorsCall = binderInstructions[updateColorsIndices.single()] as? FiveRegisterInstruction
                val rowViewRegister = binder.implementation!!.registerCount - 5
                val rowModelRegister = binder.implementation!!.registerCount - 4
                require(updateColorsCall?.registerCount == 1 &&
                    updateColorsCall.registerC == rowViewRegister &&
                    rowViewRegister == 9 && rowModelRegister == 10) {
                    "Telegram 13.4.6 native Settings row binder view/model registers changed"
                }
                binder.addInstructions(updateColorsIndices.single() + 1, """
                    invoke-static {v$rowViewRegister, v$rowModelRegister}, Lapp/template/extension/telegram/MorpheSettingsEntry;->applyNativeSettingsIconAfterColors(Landroid/view/View;Ljava/lang/Object;)V
                """.trimIndent())
                binderPatched = true
            }
            require(binderPatched) { "Telegram 13.4.6 native Settings row binder $factoryType.b was not patched" }
        }

        val current1346AndroidProfile = Telegram1346ProfileActivityCreateViewAndroidFingerprint.methodOrNull
        val current1346WebProfile = Telegram1346ProfileActivityCreateViewWebFingerprint.methodOrNull
        require((current1346AndroidProfile != null).xor(current1346WebProfile != null)) {
            "Expected exactly one Telegram 13.4.6 ProfileActivity.createView(Context) fingerprint; " +
                "Android=${current1346AndroidProfile != null}, Web=${current1346WebProfile != null}"
        }
        val current1346Profile = current1346AndroidProfile ?: current1346WebProfile!!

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
                // The 13.4.6 Application.onCreate method has a widget-process early return followed by the main-app startup path.
                // Install only before the final/main-process return.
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


        requireNotNull(current1346Profile) {
            "Could not resolve Telegram 13.4.6 ProfileActivity.createView(Context)"
        }

                val androidProfile = Telegram1346NotificationCenterAndroidGetInstanceFingerprint.methodOrNull != null
                val webProfile = Telegram1346NotificationCenterWebGetInstanceFingerprint.methodOrNull != null
                require(androidProfile.xor(webProfile)) {
                    "Could not uniquely identify Telegram Android vs Web 13.4.6 native Settings/runtime profile"
                }

                patchTelegram1346NativeSettingsMenu(androidProfile)

                requireNotNull(Telegram1346ApplicationOnCreateFingerprint.methodOrNull) {
                    "Missing Telegram 13.4.6 Application.onCreate()V"
                }
                val profileUserIdFieldMethod = requireNotNull(
                    Telegram1346ProfileActivityUserIdFieldFingerprint.methodOrNull
                ) { "Missing Telegram 13.4.6 ProfileActivity.e1 user-id field read" }
                require(profileUserIdFieldMethod.definingClass == current1346Profile.definingClass &&
                    profileUserIdFieldMethod.name == current1346Profile.name &&
                    profileUserIdFieldMethod.parameterTypes.map { it.toString() } == current1346Profile.parameterTypes.map { it.toString() } &&
                    profileUserIdFieldMethod.returnType == current1346Profile.returnType) {
                    "Telegram 13.4.6 ProfileActivity.e1 field fingerprint resolved outside createView(Context)"
                }
                val userConfigFieldFingerprint = if (androidProfile) {
                    Telegram1346ProfileActivityCreateViewAndroidFingerprint
                } else Telegram1346ProfileActivityCreateViewWebFingerprint
                val userConfigFieldMethod = requireNotNull(userConfigFieldFingerprint.methodOrNull) {
                    "Missing Telegram 13.4.6 UserConfig.n client-id field read"
                }
                require(userConfigFieldMethod.definingClass == current1346Profile.definingClass &&
                    userConfigFieldMethod.name == current1346Profile.name &&
                    userConfigFieldMethod.parameterTypes.map { it.toString() } == current1346Profile.parameterTypes.map { it.toString() } &&
                    userConfigFieldMethod.returnType == current1346Profile.returnType) {
                    "Telegram 13.4.6 UserConfig.n field fingerprint resolved outside ProfileActivity.createView(Context)"
                }

                val runtimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1346ProfileActivityCreateViewAndroidFingerprint.methodOrNull,
                    Telegram1346NotificationCenterAndroidGetInstanceFingerprint.methodOrNull,
                    Telegram1346NotificationCenterAndroidAddObserverFingerprint.methodOrNull,
                    Telegram1346NotificationCenterAndroidDelegateFingerprint.methodOrNull,
                    Telegram1346NotificationCenterAndroidPostFingerprint.methodOrNull,
                    Telegram1346MessageObjectAndroidCanForwardFingerprint.methodOrNull,
                    Telegram1346AccountInstanceAndroidFactoryFingerprint.methodOrNull,
                    Telegram1346SendHelperAndroidInstanceFingerprint.methodOrNull,
                    Telegram1346SendHelperAndroidForwardFingerprint.methodOrNull,
                    Telegram1346ForwardOptionsAndroidDefaultFingerprint.methodOrNull,
                    Telegram1346SendHelperAndroidCopyFingerprint.methodOrNull,
                    Telegram1346SendHelperAndroidCopySendFingerprint.methodOrNull,
                    Telegram1346SendHelperAndroidTextCopyFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1346ProfileActivityCreateViewWebFingerprint.methodOrNull,
                    Telegram1346NotificationCenterWebGetInstanceFingerprint.methodOrNull,
                    Telegram1346NotificationCenterWebAddObserverFingerprint.methodOrNull,
                    Telegram1346NotificationCenterWebDelegateFingerprint.methodOrNull,
                    Telegram1346NotificationCenterWebPostFingerprint.methodOrNull,
                    Telegram1346MessageObjectWebCanForwardFingerprint.methodOrNull,
                    Telegram1346AccountInstanceWebFactoryFingerprint.methodOrNull,
                    Telegram1346SendHelperWebInstanceFingerprint.methodOrNull,
                    Telegram1346SendHelperWebForwardFingerprint.methodOrNull,
                    Telegram1346ForwardOptionsWebDefaultFingerprint.methodOrNull,
                    Telegram1346SendHelperWebCopyFingerprint.methodOrNull,
                    Telegram1346SendHelperWebCopySendFingerprint.methodOrNull,
                    Telegram1346SendHelperWebTextCopyFingerprint.methodOrNull,
                )
                require(runtimeMethods.size == 13) {
                    "A Telegram 13.4.6 Morphe runtime fingerprint did not resolve: ${runtimeMethods.size}/13"
                }

                val staticRuntimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1346NotificationCenterAndroidGetInstanceFingerprint.methodOrNull,
                    Telegram1346AccountInstanceAndroidFactoryFingerprint.methodOrNull,
                    Telegram1346SendHelperAndroidInstanceFingerprint.methodOrNull,
                    Telegram1346ForwardOptionsAndroidDefaultFingerprint.methodOrNull,
                    Telegram1346SendHelperAndroidTextCopyFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1346NotificationCenterWebGetInstanceFingerprint.methodOrNull,
                    Telegram1346AccountInstanceWebFactoryFingerprint.methodOrNull,
                    Telegram1346SendHelperWebInstanceFingerprint.methodOrNull,
                    Telegram1346ForwardOptionsWebDefaultFingerprint.methodOrNull,
                    Telegram1346SendHelperWebTextCopyFingerprint.methodOrNull,
                )
                require(staticRuntimeMethods.size == 5) {
                    "A Telegram 13.4.6 static runtime fingerprint did not resolve"
                }
                staticRuntimeMethods.forEach { method ->
                    require(method.accessFlags and 0x8 != 0) {
                        "Telegram 13.4.6 runtime factory ${method.definingClass}->${method.name} is not static"
                    }
                }

                val instanceRuntimeMethods = if (androidProfile) listOfNotNull(
                    Telegram1346NotificationCenterAndroidAddObserverFingerprint.methodOrNull,
                    Telegram1346NotificationCenterAndroidPostFingerprint.methodOrNull,
                    Telegram1346MessageObjectAndroidCanForwardFingerprint.methodOrNull,
                    Telegram1346SendHelperAndroidForwardFingerprint.methodOrNull,
                    Telegram1346SendHelperAndroidCopyFingerprint.methodOrNull,
                    Telegram1346SendHelperAndroidCopySendFingerprint.methodOrNull,
                ) else listOfNotNull(
                    Telegram1346NotificationCenterWebAddObserverFingerprint.methodOrNull,
                    Telegram1346NotificationCenterWebPostFingerprint.methodOrNull,
                    Telegram1346MessageObjectWebCanForwardFingerprint.methodOrNull,
                    Telegram1346SendHelperWebForwardFingerprint.methodOrNull,
                    Telegram1346SendHelperWebCopyFingerprint.methodOrNull,
                    Telegram1346SendHelperWebCopySendFingerprint.methodOrNull,
                )
                require(instanceRuntimeMethods.size == 6) {
                    "A Telegram 13.4.6 instance runtime fingerprint did not resolve"
                }
                instanceRuntimeMethods.forEach { method ->
                    require(method.accessFlags and 0x8 == 0) {
                        "Telegram 13.4.6 runtime method ${method.definingClass}->${method.name} unexpectedly static"
                    }
                }

                injectStartup("Lorg/telegram/messenger/a;", "onCreate", """
                    const/16 v0, 0x${if (androidProfile) "c" else "d"}
                    move-object/from16 v1, p0
                    invoke-static {v0, v1}, Lapp/template/extension/telegram/MorpheForwardingRuntime;->install(ILjava/lang/Object;)V
                """.trimIndent(), 2, if (androidProfile) 12 else 13)
            
    }
}
