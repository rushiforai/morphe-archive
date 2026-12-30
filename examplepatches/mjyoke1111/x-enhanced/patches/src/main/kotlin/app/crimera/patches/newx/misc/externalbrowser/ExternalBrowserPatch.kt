/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.misc.externalbrowser

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.featureflags.featureFlagPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.settings.newXSettingsPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.Constants.FEATURE_SWITCH_STORE_DESCRIPTOR
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.settings.toggle
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val EXTERNAL_BROWSER_HELPER_DESCRIPTOR =
    "$EXTENSION_PACKAGE/misc/ExternalBrowserHelper;"
private const val SHOULD_ALWAYS_OPEN_EXTERNALLY_METHOD =
    "$EXTERNAL_BROWSER_HELPER_DESCRIPTOR->shouldAlwaysOpenExternally()Z"
private const val RESOLVE_BOOLEAN_FLAG_METHOD =
    "$EXTERNAL_BROWSER_HELPER_DESCRIPTOR->resolveBooleanFlag(${STRING_DESCRIPTOR}Z)Z"

private object LinkOpeningModeGetterFingerprint : Fingerprint(
    definingClass = "Lcom/x/settings/accessibility/navigation/",
    parameters = emptyList(),
    filters =
        listOf(
            string("navigation_link_opening_mode"),
            string("external_browser"),
        ),
)

private object HookedBooleanFeatureSwitchAccessorFingerprint : Fingerprint(
    definingClass = "Lcom/x/featureswitches/",
    returnType = "Z",
    parameters = listOf(STRING_DESCRIPTOR, "Z"),
    filters =
        listOf(
            methodCall(
                opcode = Opcode.INVOKE_STATIC,
                definingClass = FEATURE_SWITCH_STORE_DESCRIPTOR,
                name = "resolveBoolean",
                parameters = listOf(STRING_DESCRIPTOR, "Z"),
                returnType = "Z",
            ),
        ),
)

@Suppress("unused")
val newXExternalBrowserPatch =
    patch(
        name = "NewX: External browser & link hygiene",
        description =
            "Adds options to always open web links in your default external browser, disable the " +
                "in-app link bottom sheet, and disable WebView preloading and link attribution.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXSettingsPatch, newXExtensionPatch, featureFlagPatch)

        newXSettings {
            category(Categories.LINKS) {
                toggle(
                    id = "newx.links.always_external_browser",
                    strings = settingStrings("piko_newx_always_external_browser"),
                    order = 555,
                    defaultValue = false,
                )
                toggle(
                    id = "newx.links.disable_link_sheet",
                    strings = settingStrings("piko_newx_disable_link_sheet"),
                    order = 560,
                    defaultValue = false,
                )
                toggle(
                    id = "newx.links.disable_webview_prefetch",
                    strings = settingStrings("piko_newx_disable_webview_prefetch"),
                    order = 565,
                    defaultValue = false,
                )
            }
        }

        execute {
            val modeGetterMethod =
                requireExactlyOne(
                    "NewX navigation link opening mode getter",
                    LinkOpeningModeGetterFingerprint.scopedMatchAllOrNull().orEmpty(),
                ).method

            val externalBrowserFieldCandidates =
                buildList {
                    modeGetterMethod.instructions.forEach { instruction ->
                        if (instruction.opcode != Opcode.SGET_OBJECT) return@forEach
                        val field = instruction.getReference<FieldReference>() ?: return@forEach
                        if (field.name == "EXTERNAL_BROWSER" && field.type == modeGetterMethod.returnType) {
                            add(field)
                        }
                    }
                }.distinctBy(FieldReference::toString)

            val externalBrowserField =
                requireExactlyOne(
                    "NewX EXTERNAL_BROWSER link opening mode enum field in $modeGetterMethod",
                    externalBrowserFieldCandidates,
                )

            modeGetterMethod.insertHook(
                index = 0,
                relocateBranchTargets = false,
            ) {
                val enabledRegister = scratchRegister(RegisterLimit.BYTE)
                invokeStatic(methodReference(SHOULD_ALWAYS_OPEN_EXTERNALLY_METHOD))
                moveResult(enabledRegister, "Z")
                ifEqz(enabledRegister, Target.Original)
                sget(enabledRegister, externalBrowserField)
                returnObject(enabledRegister)
            }

            val booleanAccessors =
                HookedBooleanFeatureSwitchAccessorFingerprint.scopedMatchAllOrNull().orEmpty()
            if (booleanAccessors.isEmpty()) {
                throw PatchException(
                    "Expected at least one hooked NewX boolean feature-switch accessor",
                )
            }
            booleanAccessors.forEach { match ->
                val accessorMethod = match.method
                val callIndices =
                    accessorMethod.instructions.indices
                        .filter { index ->
                            val instruction = accessorMethod.instructions[index]
                            instruction.opcode == Opcode.INVOKE_STATIC &&
                                instruction.getReference<MethodReference>()?.let { ref ->
                                    ref.definingClass == FEATURE_SWITCH_STORE_DESCRIPTOR &&
                                        ref.name == "resolveBoolean" &&
                                        ref.returnType == "Z" &&
                                        ref.parameterTypes.map(CharSequence::toString) ==
                                        listOf(STRING_DESCRIPTOR, "Z")
                                } == true
                        }
                        .asReversed()
                if (callIndices.isEmpty()) {
                    throw PatchException(
                        "No FeatureSwitchStore.resolveBoolean calls found in $accessorMethod",
                    )
                }
                callIndices.forEach { callIndex ->
                    val call =
                        accessorMethod.instructions[callIndex] as? FiveRegisterInstruction
                            ?: throw PatchException(
                                "Unexpected FeatureSwitchStore.resolveBoolean invoke format at " +
                                    "$callIndex in $accessorMethod",
                            )
                    val keyRegister = call.registerC
                    val valueRegister = call.registerD
                    accessorMethod.insertHook(
                        index = callIndex,
                        relocateBranchTargets = true,
                    ) {
                        invokeStatic(
                            methodReference(RESOLVE_BOOLEAN_FLAG_METHOD),
                            keyRegister,
                            valueRegister,
                        )
                        moveResult(valueRegister, "Z")
                    }
                }
            }
        }
    }
