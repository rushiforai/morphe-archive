package app.ray.patches.ricoh.hidersi

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * `ci1.p()`, one of the two functions that build the array of function-menu items shown on the
 * home screen and in the menu lists. It copies `ci1.values()` and sorts it. RICOH Smart
 * Integration is one entry in that array, so dropping it here removes the tile everywhere.
 */
internal object MenuArrayPFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "sort",
            definingClass = "Ljava/util/Arrays;",
            parameters = listOf("[Ljava/lang/Object;", "Ljava/util/Comparator;"),
            returnType = "V",
            opcodes = listOf(Opcode.INVOKE_STATIC),
        ),
    ),
    custom = { method, classDef ->
        classDef.type == "Lci1;" &&
            method.name == "p" &&
            method.returnType == "[Lci1;" &&
            method.parameterTypes.isEmpty()
    },
)

/**
 * `ci1.z()`, the second menu-item array builder (grid layout and the top-menu settings list).
 * Same shape as [MenuArrayPFingerprint], different sort comparator.
 */
internal object MenuArrayZFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "sort",
            definingClass = "Ljava/util/Arrays;",
            parameters = listOf("[Ljava/lang/Object;", "Ljava/util/Comparator;"),
            returnType = "V",
            opcodes = listOf(Opcode.INVOKE_STATIC),
        ),
    ),
    custom = { method, classDef ->
        classDef.type == "Lci1;" &&
            method.name == "z" &&
            method.returnType == "[Lci1;" &&
            method.parameterTypes.isEmpty()
    },
)

/**
 * The method that refreshes the Other settings screen. It hides the "Use RICOH Smart Integration
 * sign-up notification" row only when the device reports no RSI support, so the row appears on
 * MFPs that do support it. Reading the row's visibility observable is unique to this method.
 */
internal object SignUpPromoRowFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            definingClass = "Llw2;",
            name = "bindUseRSISignUpNotificationVisibility",
            type = "Lgueei/binding/observables/IntegerObservable;",
            opcodes = listOf(Opcode.IGET_OBJECT),
        ),
    ),
)
