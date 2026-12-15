package app.ray.patches.ricoh.filebackup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * The table that maps the Backup Settings and Restore Settings rows of the RICOH Smart
 * Integration page to the cloud activities. It is the only place those two activities are ever
 * launched, and the class that builds it references them as `const-class` instructions.
 */
internal object RsiBackupRestoreMapFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "put",
            definingClass = "Ljava/util/EnumMap;",
            parameters = listOf("Ljava/lang/Enum;", "Ljava/lang/Object;"),
            returnType = "Ljava/lang/Object;",
            opcodes = listOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE),
        ),
    ),
    custom = { _, classDef ->
        classDef.type == "Lfd4\$a;"
    },
)
