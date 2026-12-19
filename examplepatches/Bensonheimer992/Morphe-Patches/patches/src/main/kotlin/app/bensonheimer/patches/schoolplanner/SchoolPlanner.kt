package app.bensonheimer.patches.schoolplanner

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import com.android.tools.smali.dexlib2.Opcode

internal val schoolPlanner = Compatibility(
    name = "School Planner",
    packageName = "daldev.android.gradehelper",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x4285F4,
    signatures = setOf("366adafb64606c2a775fc1136c12b77b5693f2859c0a1e9fb099a1dd1be4ee5f"),
    targets = listOf(AppTarget(version = "9.1.0", versionCode = 720))
)

// Each drawer item has its own enum constant. Skip only the matching add(item)
// call so either promotion can be removed independently, in either patch order.
internal fun drawerItem(field: String): Match = Fingerprint(
    definingClass = "Ljj/e\$a;",
    name = "a",
    parameters = listOf("Z"),
    returnType = "Ljj/e;",
    filters = listOf(
        fieldAccess("Ljj/c;", field, "Ljj/c;", Opcode.SGET_OBJECT),
        opcode(Opcode.CONST, MatchAfterImmediately()),
        methodCall("Ljj/d;", "<init>", listOf("Ljj/c;", "I"), "V", location = MatchAfterImmediately()),
        methodCall("Ljj/f;", "a", listOf("Ljj/d;"), "V", location = MatchAfterImmediately())
    )
).match()

internal fun Match.removeDrawerItem() {
    method.removeInstruction(instructionMatches.last().index)
}
