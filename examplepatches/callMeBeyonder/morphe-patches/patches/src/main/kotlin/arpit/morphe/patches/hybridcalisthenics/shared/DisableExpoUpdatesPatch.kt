package arpit.morphe.patches.hybridcalisthenics.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import arpit.morphe.patches.hybridcalisthenics.shared.Constants.COMPATIBILITY_HYBRIDCALISTHENICS
import arpit.morphe.util.addInstructionsAtLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Matches the static expo-updates metadata validator in `classes.dex`.
 *
 * In 3.49.0 R8 merged the Expo shell helpers into `gvc`; the validator is
 * `public static i(Landroid/content/Context;)Lome;` (`classes/gvc.smali:3582`). It
 * reads the `expo.modules.updates.ENABLED` manifest meta-data value with
 * `PackageManager.getApplicationInfo(...).metaData`, then checks the URL and runtime
 * version and returns the `ome` validation enum:
 * `a = VALID`, `b = INVALID_NOT_ENABLED`, `c = INVALID_MISSING_URL`,
 * `d = INVALID_MISSING_RUNTIME_VERSION`.
 *
 * The class, method and enum names are R8-renamed, so the fingerprint uses only the
 * exact `public static (Context)` shape plus the ordered framework call / manifest key
 * / `containsKey` sequence. The literal `"expo.modules.updates.ENABLED"` occurs exactly
 * once in the whole APK (verified with `rg` over all three DEX smali trees).
 */
internal object ExpoUpdatesEnabledValidationFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/pm/PackageManager;",
            name = "getApplicationInfo",
        ),
        string("expo.modules.updates.ENABLED"),
        methodCall(
            definingClass = "Landroid/os/BaseBundle;",
            name = "containsKey",
        ),
    ),
)

/**
 * Switches Expo OTA updates off, the same state the app would run in with
 * `expo.modules.updates.ENABLED=false`.
 *
 * Hybrid Calisthenics 3.49.0 is configured to check for updates on every launch
 * (`EXPO_UPDATES_CHECK_ON_LAUNCH=ALWAYS`, `LAUNCH_WAIT_MS=0`) against
 * `https://u.expo.dev/bbe56338-1a8d-46d8-a06f-e2e365609533` with runtime version
 * `3.49.0`. A downloaded production JS bundle is served instead of
 * `assets/index.android.bundle` on the next launch, silently undoing the Hermes patch.
 *
 * `gvc.i(Context)` is the single place where the manifest ENABLED flag is evaluated.
 * Its callers (`pme.J` / `pme.I`) build the enabled `mme` configuration and controller
 * only for `VALID`; every other result, in particular `INVALID_NOT_ENABLED`, makes
 * `pme.J` construct `sp3`, the disabled updates controller. `sp3` no-ops update checks
 * and throws `"Updates.checkForUpdateAsync() is not supported when expo-updates is not
 * enabled."` for `Updates.checkForUpdateAsync` / `fetchUpdateAsync` (verified in
 * `smali/classes2/sp3.smali:1016,1347`), so the React host keeps loading the embedded
 * asset.
 *
 * In `gvc.i`, the enabled metadata boolean is resolved into `v1`, then
 * `if-nez v1, :cond_78` falls through to `sget-object p0, Lome;->b:Lome; return-object
 * p0` (INVALID_NOT_ENABLED) when the boolean is false. The patch inserts
 * `const/4 v1, 0x0` into the labelled branch location (`:goto_73`) so every path
 * reaches that check with a false boolean, without naming the obfuscated enum/field.
 * The modified method's `:goto_73` branch label stays on the inserted instruction
 * (`addInstructionsAtLabel`), so the earlier `goto :goto_73` also runs it.
 *
 * The manifest flag itself is not edited: a raw resource patch only materialises the
 * APK entries it asks ARSCLib for, and `AndroidManifest.xml` is filtered out of the
 * on-request set, so the binary manifest is not available to that patch type.
 */
@Suppress("unused")
internal val disableExpoUpdatesPatch = bytecodePatch(
    name = "Disable Expo OTA updates",
    description = "Stops expo-updates from downloading a production JavaScript bundle " +
        "over the embedded one. Required by the premium bundle patch so a later Expo " +
        "update cannot replace the patched JavaScript.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HYBRIDCALISTHENICS)

    execute {
        val method = ExpoUpdatesEnabledValidationFingerprint.method
        val instructions = method.instructions

        // The enabled-check result is tested by an `if-nez` whose false path returns the
        // INVALID_NOT_ENABLED enum constant (sget-object + return-object). The method has
        // a second `if-nez` + sget-object + return-object for the missing-URL result
        // (Lome.c), so also require the tested boolean to be the result of
        // Boolean.booleanValue() on the metadata value (the enabled check is resolved as
        // `if-eqz v1 ... booleanValue() -> move-result v1 ... goto -> if-nez v1`). Require
        // exactly one match of that full shape instead of trusting an index.
        val candidates = instructions.withIndex().filter { (index, instruction) ->
            if (instruction.opcode != Opcode.IF_NEZ ||
                index < 4 ||
                index + 2 >= instructions.size ||
                instructions[index + 1].opcode != Opcode.SGET_OBJECT ||
                instructions[index + 2].opcode != Opcode.RETURN_OBJECT
            ) {
                return@filter false
            }
            val branchRegister = (instruction as OneRegisterInstruction).registerA
            val booleanCall = instructions[index - 4]
            val booleanReference =
                (booleanCall as? ReferenceInstruction)?.reference as? MethodReference
            val moveResult = instructions[index - 3]
            booleanCall.opcode == Opcode.INVOKE_VIRTUAL &&
                booleanReference?.definingClass == "Ljava/lang/Boolean;" &&
                booleanReference.name == "booleanValue" &&
                booleanReference.parameterTypes.isEmpty() &&
                booleanReference.returnType == "Z" &&
                moveResult.opcode == Opcode.MOVE_RESULT &&
                (moveResult as OneRegisterInstruction).registerA == branchRegister
        }
        if (candidates.size != 1) {
            throw PatchException(
                "Expected exactly one enabled-check branch in the expo-updates metadata " +
                    "validation method, found ${candidates.size} (version-pinned 3.49.0 patch)."
            )
        }
        val (index, branch) = candidates.single()
        val register = (branch as OneRegisterInstruction).registerA
        method.addInstructionsAtLabel(index, "const/4 v$register, 0x0")
    }
}
