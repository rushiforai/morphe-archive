/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.misc.offline

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO_AN1
import app.smtgpm.patches.balatro.shared.Constants.PACKAGE_NAME
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ACTIVITY = "Lorg/love2d/android/PlatformActivity;"

/** Play Games clients that are never created: the SDK is never started, so none can exist. */
private val CLIENT_FIELDS = setOf("_gamesSignInClient", "_playersClient", "_snapshotsClient", "_achievementsClient")

private const val OFFLINE_CHECK = "if not G.offline_warned and love.platform and love.platform.isOffline then"

/**
 * `Game:main_menu` (assets/game.lua) shows "This device is offline. The current save may be out
 * of date." with Continue/Retry at every launch without network. Without cloud saves the warning
 * means nothing, so the check is turned off.
 */
private val hideOfflineWarningPatch = rawResourcePatch {
    execute {
        if (packageMetadata.packageName != PACKAGE_NAME) throw PatchException("Not Balatro")
        val file = get("assets/game.lua")
        val lua = file.readText()
        if (lua.split(OFFLINE_CHECK).size != 2) throw PatchException("Offline warning check not found in game.lua")
        file.writeText(lua.replace(OFFLINE_CHECK, "if false then -- Morphe: no offline warning"))
    }
}

private fun ClassDef.storesClient() = methods.any { method ->
    method.implementation?.instructions?.any { it.isClientStore() } == true
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isClientStore(): Boolean {
    if (opcode != Opcode.IPUT_OBJECT) return false
    val field = (this as ReferenceInstruction).reference as FieldReference
    return field.definingClass == ACTIVITY && field.name in CLIENT_FIELDS
}

/**
 * Lets Balatro run without Google Play Games:
 *
 * - The Play Games SDK never starts: its `initialize` (called from `PlayGamesInitProvider` and
 *   from `onCreate`) returns at once. Started, the SDK signs the player in automatically when the
 *   game opens, which shows a Google account picker when the sign-in fails (always, for a
 *   re-signed APK), and Play services sends the account's sign-in request to Google.
 * - `onCreate` no longer creates the sign-in, players, snapshots (cloud save) and achievements
 *   clients; they stay null. `loadSaveGame` and `saveGame` then use the game's own local storage
 *   path ("Loaded from local storage (offline)"), and achievement calls are skipped (both methods
 *   already check for null).
 * - `PlatformActivity.platformInitialize()` (called by the engine at startup) no longer asks
 *   `GamesSignInClient.isAuthenticated()`.
 * - The "This device is offline" warning in the main menu is removed.
 *
 * Saves only live on the device: cloud saves are neither read nor written.
 */
@Suppress("unused")
val playOfflinePatch = bytecodePatch(
    name = "Play offline without Google sign-in",
    description = "Turns off Google Play Games: no sign-in or Google account prompt at launch, no cloud " +
        "saves (saves stay on the device). Also removes the offline warning shown at launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALATRO_AN1)

    dependsOn(hideOfflineWarningPatch)

    execute {
        val activity = mutableClassDefBy(ACTIVITY)
        val initialize = activity.methods.singleOrNull { it.name == "platformInitialize" && it.parameterTypes.isEmpty() }
            ?: throw PatchException("platformInitialize not found")
        val nativeReady = initialize.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                    .name == "onNativeReady"
        }
        if (nativeReady < 0) throw PatchException("onNativeReady call not found in platformInitialize")
        initialize.addInstruction(nativeReady + 1, "return-void")

        // onCreate's body (moved to PlatformActivity$c… by the PairIP removal) stores the clients.
        val owners = mutableListOf<ClassDef>()
        classDefForEach { if (it.type.startsWith("Lorg/love2d/android/PlatformActivity") && it.storesClient()) owners += it }
        // Each client comes from a static getter (PlayGames.getXClient(activity)) that throws when
        // the SDK is not started: the getter call and its move-result become a null constant.
        var stores = 0
        owners.forEach { classDef ->
            mutableClassDefBy(classDef).methods.filter { it.implementation != null }.forEach { method ->
                method.instructions.withIndex().filter { it.value.isClientStore() }.map { it.index }
                    .sortedDescending()
                    .forEach { index ->
                        val value = (method.instructions[index] as TwoRegisterInstruction).registerA
                        val result = (index - 1 downTo 0).firstOrNull {
                            val instruction = method.instructions[it]
                            instruction.opcode == Opcode.MOVE_RESULT_OBJECT &&
                                (instruction as OneRegisterInstruction).registerA == value
                        } ?: throw PatchException("Play Games client getter not found in ${method.name}")
                        val getter = method.instructions[result - 1]
                        val reference = (getter as? ReferenceInstruction)?.reference as? MethodReference
                        if (getter.opcode != Opcode.INVOKE_STATIC ||
                            reference?.parameterTypes?.map { it.toString() } != listOf("Landroid/app/Activity;")
                        ) {
                            throw PatchException("Unexpected Play Games client getter in ${method.name}")
                        }
                        method.removeInstruction(result)
                        method.replaceInstruction(result - 1, "const/4 v$value, 0x0")
                        stores++
                    }
            }
        }
        if (stores != CLIENT_FIELDS.size) throw PatchException("Play Games client setup not found ($stores stores)")

        // PlayGamesSdk.initialize: the first static (Context)V call after the provider's message.
        val provider = PlayGamesInitProviderFingerprint.method
        val message = provider.instructions.indexOfFirst {
            it.opcode == Opcode.CONST_STRING && (it as ReferenceInstruction).reference.toString().startsWith("No Context")
        }
        val sdkInitialize = provider.instructions.drop(message + 1).firstNotNullOfOrNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { reference ->
                it.opcode == Opcode.INVOKE_STATIC && reference.returnType == "V" &&
                    reference.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
            }
        } ?: throw PatchException("PlayGamesSdk.initialize call not found")
        val initializeMethod = mutableClassDefBy(sdkInitialize.definingClass).methods.single {
            it.name == sdkInitialize.name && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
                it.returnType == "V"
        }
        initializeMethod.addInstruction(0, "return-void")
    }
}
