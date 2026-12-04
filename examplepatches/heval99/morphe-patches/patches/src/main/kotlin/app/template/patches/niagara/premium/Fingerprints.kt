package app.template.patches.niagara.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Niagara's JWT account parse: a static (String, <obfuscated>) method returning the account record,
 * which reads the JWT claims "pro", "flg", "eml" and "sid" and builds the three-boolean account
 * flags class with `new-instance` + `invoke-direct <init>(Z,Z,Z)V`. The record class, the flags
 * class and the method are R8-renamed (1.16.40), but the claim names are stable strings. The
 * record's constructor changed shape between 1.16.39 (5 params) and 1.16.40 (4 params), so the
 * flags class is taken from the parse method's own constructor call instead.
 */
internal object AccountJwtParseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "L",
    parameters = listOf("Ljava/lang/String;", "L"),
    strings = listOf("pro", "flg", "eml", "sid"),
)
