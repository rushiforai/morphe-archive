package app.crimera.patches.newx.misc.countformat

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.declaredParameterRegister
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val COUNT_FORMAT_HELPER_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/CountFormatHelper;"
private const val FORMAT_IF_ENABLED_DESCRIPTOR =
    "$COUNT_FORMAT_HELPER_DESCRIPTOR->formatIfEnabled(J)$STRING_DESCRIPTOR"

/**
 * Matches NewX's compact count formatter `(J, Integer, Z) -> String`.
 *
 * R8 may merge this top-level Kotlin helper into an unrelated class, so matching stays scoped to
 * its three format-lookup diagnostic keys rather than a fixed defining class.
 */
private object AbbreviateCountFingerprint : Fingerprint(
    returnType = STRING_DESCRIPTOR,
    parameters = listOf("J", "Ljava/lang/Integer;", "Z"),
    filters =
        listOf(
            string("abbreviated0DecimalFormat"),
            string("abbreviated1DecimalFormat"),
            string("numberFormat"),
        ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

@Suppress("unused")
val disableNewXCountAbbreviationPatch =
    patch(
        name = "NewX: Disable count abbreviations",
        description = "Shows exact grouped numbers instead of abbreviated counts like 1.2K or 3.4M.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        newXToggle(
            id = "newx.appearance.disable_count_abbreviations",
            category = Categories.APPEARANCE,
            strings = settingStrings("piko_newx_disable_count_abbreviations"),
            order = 240,
            defaultValue = false,
        )

        execute {
            val match =
                requireExactlyOne(
                    "NewX abbreviated count formatter",
                    AbbreviateCountFingerprint.scopedMatchAll(),
                )
            val method = match.method
            val countLow = declaredParameterRegister(method, 0)

            method.insertHook(
                index = 0,
                relocateBranchTargets = false,
            ) {
                val formattedRegister = scratchRegister(RegisterLimit.BYTE)
                invokeStatic(methodReference(FORMAT_IF_ENABLED_DESCRIPTOR), countLow, countLow + 1)
                moveResult(formattedRegister, STRING_DESCRIPTOR)
                ifEqz(formattedRegister, Target.Original)
                returnObject(formattedRegister)
            }
        }
    }
