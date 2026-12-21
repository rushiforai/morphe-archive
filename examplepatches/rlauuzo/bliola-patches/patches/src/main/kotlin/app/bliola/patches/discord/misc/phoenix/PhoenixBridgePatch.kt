// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.misc.phoenix

import app.bliola.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val EXTENSION_PACKAGE = "Lapp/bliola/extension/discord/"
private const val GUEST_RUNTIME = "${EXTENSION_PACKAGE}phoenix/GuestRuntime;"

internal fun guestRuntimeMethod(name: String) = Fingerprint(definingClass = GUEST_RUNTIME, name = name)

// The build copies phoenix-runtime's list of the host calls, events and fields it uses.
internal fun runtimeNames() = object {}.javaClass.getResource("/META-INF/phoenix/host-names.txt")!!
    .readText().lines().filter(String::isNotEmpty)

/** Adds the extension to the app. A patch that needs nothing of Phoenix can depend on this alone. */
internal val extensionPatch = patch {
    compatibleWith(COMPATIBILITY_DISCORD)

    extendWith("extensions/discord.mpe")
}

internal val phoenixBridgePatch = patch {
    compatibleWith(COMPATIBILITY_DISCORD)

    dependsOn(alwaysUsePhoenixPatch, extensionPatch)

    execute {
        val bridgeNames = BridgeNamesFingerprint.method.implementation!!.instructions
            .mapNotNull { it.getReference<StringReference>()?.string }
            .flatMap { it.split('\n') }
            .toSet()
        val missing = runtimeNames().filterNot(bridgeNames::contains)
        check(missing.isEmpty()) { "Discord's Phoenix bridge lacks names that phoenix-runtime uses: ${missing.joinToString()}" }

        AttachApplicationFingerprint.method.addInstruction(
            AttachApplicationFingerprint.instructionMatches.first().index + 1,
            "invoke-static { p0 }, $SETTINGS->attach(Landroid/app/Application;)V"
        )

        listOf(
            "bridgeNames" to BridgeNamesFingerprint,
            "viewProps" to ViewPropsFingerprint
        ).forEach { (name, fingerprint) ->
            val table = fingerprint.instructionMatches.last().instruction.getReference<FieldReference>()

            guestRuntimeMethod(name).method.addInstructions(
                0,
                """
                    sget-object v0, $table
                    return-object v0
                """
            )
        }

        listOf(
            "nativeCreateLinked",
            "nativeDestroy",
            "nativeDispatch"
        ).forEach { name ->
            Fingerprint(
                filters = listOf(
                    methodCall(definingClass = "Lcom/discord/nativeapp/leyline/bridge/WasmRuntime;", name = name)
                ),
                // The extension makes the real calls.
                custom = { _, classDef -> !classDef.type.startsWith(EXTENSION_PACKAGE) }
            ).matchAllMethodIndicesForEach { index -> redirectCall(index, GUEST_RUNTIME) }
        }
    }
}

/**
 * Makes the call at [index] call the static method of the same name in [extensionClass] instead. It takes the
 * object first when the call has one.
 */
internal fun MutableMethod.redirectCall(index: Int, extensionClass: String) {
    val call = getInstruction(index)
    val method = call.getReference<MethodReference>()!!
    val receiver = if (call.opcode == Opcode.INVOKE_STATIC) "" else method.definingClass

    replaceInstruction(
        index,
        "invoke-static { ${call.registersUsed.joinToString { "v$it" }} }, " +
                "$extensionClass->${method.name}($receiver${method.parameterTypes.joinToString("")})${method.returnType}"
    )
}

/**
 * A patch that runs [feature] before Phoenix starts. It names a static method of the extension that takes
 * nothing and returns nothing, as `layout/Layout;->hidePhoenixSwitches`. The feature is on while the patch is
 * included.
 */
internal fun phoenixFeaturePatch(
    name: String,
    description: String,
    feature: String,
    default: Boolean = true
) = patch(name = name, description = description, default = default) {
    compatibleWith(COMPATIBILITY_DISCORD)

    dependsOn(phoenixBridgePatch)

    execute {
        guestRuntimeMethod("registerFeatures").method.addInstructions(
            0,
            "invoke-static { }, $EXTENSION_PACKAGE$feature()V"
        )
    }
}

/**
 * A patch that registers [features] under [group] in the Bliola menu before Phoenix starts. Each feature
 * names a static method of the extension that takes its switch and returns nothing, as `layout/Layout;->hideQuests`.
 */
internal fun phoenixFeaturePatch(
    name: String,
    description: String,
    group: String,
    features: List<SwitchedFeature>,
    default: Boolean = true,
    changes: () -> Unit = {}
) = patch(name = name, description = description, default = default) {
    compatibleWith(COMPATIBILITY_DISCORD)

    dependsOn(phoenixBridgePatch, settingsPatch)

    execute {
        features.groupBy { it.early }.forEach { (early, features) ->
            registerMethod(early).method.addInstructions(0, features.joinToString("\n") { switchedFeatureCall(group, it) })
        }

        changes()
    }
}
