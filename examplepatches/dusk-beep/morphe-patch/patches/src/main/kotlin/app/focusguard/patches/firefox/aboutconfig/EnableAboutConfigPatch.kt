package app.focusguard.patches.firefox.aboutconfig

import app.focusguard.patches.shared.Constants.FIREFOX_COMPATIBILITY
import app.focusguard.patches.shared.constIntInstruction
import app.focusguard.patches.shared.matchEachOrThrow
import app.focusguard.patches.shared.parameterVRegister
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Enables the about:config page in Firefox for Android.
 *
 * Firefox decides in `GeckoProvider` whether the about:config page may be opened, and the release
 * channel check it makes there is compiled into the boolean it hands to the GeckoView builder. The
 * builder method `aboutConfigEnabled(boolean)` stores that value in the `general.aboutConfig.enable`
 * pref, which Gecko enforces whenever a page is loaded.
 *
 * The patch forces the parameter of the builder method to `true` at its entry, so the stored pref
 * is true whatever the channel check computed. The builder is the single point every Firefox build
 * passes through when it creates its runtime settings, so one injection covers every channel and
 * every way Fenix assembles its settings; the release channel itself is not changed.
 *
 * The method reference and the register number of the parameter are derived at patch time from the
 * matched method. `aboutConfigEnabled` is a public GeckoView API kept readable in every build, so a
 * signature change fails the patch with an error instead of patching a method the patch does not
 * understand.
 */
@Suppress("unused")
val enableAboutConfigPatch =
    patch(
        name = "Enable about:config",
        description = "Enables the about:config page.",
        default = false,
    ) {
      compatibleWith(FIREFOX_COMPATIBILITY)

      execute {
        val aboutConfigEnabled = matchEachOrThrow(AboutConfigEnabledFingerprint)[0]

        // The builder method is an instance method called on the Builder; the injected
        // const writes its parameter register, so anything else is a contract change.
        if (AccessFlags.STATIC.isSet(aboutConfigEnabled.accessFlags)) {
          throw PatchException(
              "aboutConfigEnabled is static, expected an instance method of " +
                  "GeckoRuntimeSettings.Builder. Firefox changed; nothing was patched.",
          )
        }

        // Force the enabled parameter to true whatever GeckoProvider passed. The parameter
        // register is derived from the matched method, and constIntInstruction picks the
        // narrowest opcode that can address it.
        aboutConfigEnabled.addInstructionsAtControlFlowLabel(
            0,
            constIntInstruction(aboutConfigEnabled.parameterVRegister(0), 1),
        )
      }
    }
