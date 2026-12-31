package io.github.prolauncher.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * Pro Launcher's single Pro-entitlement getter.
 *
 * `app.prolauncher.data.SubscriberInfo.isPro()` is the source of truth behind
 * every premium gate in 2.4.6. Its class and method names are not obfuscated;
 * the body is still matched structurally (a `this` boolean field read followed
 * by a return) so unrelated no-argument boolean helpers cannot match.
 *
 * The class-level guard also checks the stable SubscriberInfo class, its
 * boolean entitlement field, and the three boxed Boolean fields that are part
 * of that model.
 */
object ProEntitlementGetterFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "this",
            type = "Z",
        ),
        opcode(Opcode.RETURN),
    ),
    custom = { method, classDef ->
        classDef.type == "Lapp/prolauncher/data/SubscriberInfo;" &&
            method.name == "isPro" &&
            classDef.fields.any { field -> field.name == "isPro" && field.type == "Z" } &&
            classDef.fields.count { field -> field.type == "Ljava/lang/Boolean;" } == 3
    },
)
