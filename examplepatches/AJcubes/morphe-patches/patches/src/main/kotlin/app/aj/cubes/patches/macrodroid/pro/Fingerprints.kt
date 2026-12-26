package app.aj.cubes.patches.macrodroid.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

// Lstd;->a()Ljtd; — MacroDroid 6.4.2 Pro-state resolver.
object ProStatusResolverFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljtd;",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/arlosoft/macrodroid/settings/c;",
            name = "v0",
        ),
        opcode(Opcode.SGET_OBJECT),
    ),
)

// Lna9;->c()Z — tamper/superclass check tripped by SignatureHookApp.
object TamperCheckFingerprint : Fingerprint(
    definingClass = "Lna9;",
    name = "c",
    returnType = "Z",
    parameters = listOf(),
)
