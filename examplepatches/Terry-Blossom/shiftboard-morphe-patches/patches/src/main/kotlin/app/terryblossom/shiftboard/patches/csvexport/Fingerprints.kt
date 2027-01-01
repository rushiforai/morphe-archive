package app.terryblossom.shiftboard.patches.csvexport

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Matches `PrivateSettingActivity.onCreate(Bundle)` (the 設定 tab screen)
 * and its `setContentView(R.layout.activity_private_setting)` call.
 *
 * The patch injects an `invoke-static` right after that call so the
 * extension can add the CSV export row to the settings list.
 *
 * `isStatic = false` is used instead of `accessFlags` because the visibility of
 * this method changed between app versions (protected in 5.96.0, public final in 6.4.1).
 */
object PrivateSettingOnCreateFingerprint : Fingerprint(
    definingClass = "Ljp/co/recruit/shiftboard/activity/setting/PrivateSettingActivity;",
    name = "onCreate",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Ljp/co/recruit/shiftboard/activity/BaseTabFragmentActivity;",
            name = "setContentView",
            parameters = listOf("I"),
            returnType = "V"
        )
    )
)

/**
 * Matches `SalaryCalculatorActivity$c.onSuccess(Object)` — the successful salary API callback.
 *
 * 6.4.1 bytecode: after building the filtered local GroupDto list in `v0`, the callback does
 * `sget-object v1, ShiftboardApplication->h; invoke-virtual {v1}, ArrayList->clear()V`, then
 * (when `v0 != null`) `invoke-virtual {v1, v0}, ArrayList->addAll(Ljava/util/Collection;)Z`.
 * At that point `p0` was overwritten with the outer `SalaryCalculatorActivity` (a Context), so the
 * patch injects `snapshotWorkplaceSettings(Context)` right after the addAll call to persist the
 * salary settings into SharedPreferences.
 *
 * NOTE (v1.0.5): this callback answers `api/sft/goal/targetFigureList/`, which runs in parallel with
 * the group-list request (`Ly6/j;->onSuccess`). When it returns before the group list, `a0` is still
 * null and `h` is left empty, so this hook alone can miss the GroupDto data. The primary hook is
 * therefore {@link SalaryCalculatorGroupListOnSuccessFingerprint}; this one stays as a second chance.
 *
 * The anchor is the addAll call inside this exact callback method.
 */
object SalaryCalculatorOnSuccessFingerprint : Fingerprint(
    definingClass = "Ljp/co/recruit/shiftboard/activity/salary/SalaryCalculatorActivity\$c;",
    name = "onSuccess",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/ArrayList;",
            name = "addAll",
            parameters = listOf("Ljava/util/Collection;"),
            returnType = "Z"
        )
    )
)

/**
 * Matches `Ly6/j;->onSuccess(Object)` — the GroupListDto (api/sft/group/...) callback of
 * `SalaryCalculatorActivity` in 6.4.1.
 *
 * 6.4.1 bytecode: on `statusCd == "000"` it stores a new `ArrayList` into
 * `SalaryCalculatorActivity->a0` (`v1` holds the activity), iterates `GroupListDto.groupList`,
 * skips `groupId == "NOGROUPID"` / `groupType == "2"` / (`groupType == "3"` and `copiedFlag == "1"`)
 * and adds the remaining `GroupDto` objects to `a0`. Right after that loop it calls
 * `Collections.reverse(groupList)`.
 *
 * v1.0.5 injects `snapshotWorkplaceSettings(Context)` right after that `reverse` call, passing `v1`
 * (the `SalaryCalculatorActivity`, still live in `v1` at that point). `a0` is fully populated here,
 * independently of the separate targetFigureList request, so the snapshot no longer depends on
 * callback ordering. In the extension the activity's `a0` list is read first.
 */
object SalaryCalculatorGroupListOnSuccessFingerprint : Fingerprint(
    definingClass = "Ly6/j;",
    name = "onSuccess",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/Collections;",
            name = "reverse",
            parameters = listOf("Ljava/util/List;"),
            returnType = "V"
        )
    )
)
