package app.mcpengu.patches.sbrowser

import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

private const val QUICK_ACCESS_REPOSITORY_CLASS =
    "Lcom/sec/android/app/sbrowser/quickaccess/model/QuickAccessRepository;"

private val quickAccessRequestItemsFingerprint = Fingerprint(
    definingClass = QUICK_ACCESS_REPOSITORY_CLASS,
    name = "requestItems",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf()
)

private val quickAccessNeedToUpdateItemsFingerprint = Fingerprint(
    definingClass = QUICK_ACCESS_REPOSITORY_CLASS,
    name = "needToUpdateItems",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "Z",
    parameters = listOf("J")
)

private val quickAccessApplyServerItemsFingerprint = Fingerprint(
    definingClass = QUICK_ACCESS_REPOSITORY_CLASS,
    name = "applyServerItems",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(
        "Ljava/util/List;",
        "Lcom/sec/android/app/sbrowser/common/model/quickaccess/Callback;"
    )
)

private val quickAccessInitFingerprint = Fingerprint(
    definingClass = QUICK_ACCESS_REPOSITORY_CLASS,
    name = "init",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf()
)

/**
 * Removes Samsung Internet's online default Quick Access shortcuts while keeping the Add shortcut
 * (`+`) button and any user-added shortcuts intact.
 */
@Suppress("unused")
val samsungRemoveDefaultShortcutsPatch = bytecodePatch(
    name = "Remove default shortcuts",
    description =
        "Removes Samsung Browser's online default Quick Access shortcuts while keeping the " +
            "Add shortcut (+) button and any user-added shortcuts.",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)

    execute {
        quickAccessRequestItemsFingerprint.match().method.addInstructions(
            0,
            "return-void"
        )

        quickAccessNeedToUpdateItemsFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        quickAccessApplyServerItemsFingerprint.match().method.addInstructions(
            0,
            "return-void"
        )

        quickAccessInitFingerprint.match().method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/sec/android/app/sbrowser/quickaccess/model/QuickAccessRepository;->mModel:Lcom/sec/android/app/sbrowser/quickaccess/model/QuickAccessModelV2;
                sget-object v1, Lcom/sec/android/app/sbrowser/common/model/quickaccess/QuickAccessIconItem${'$'}Type;->USER:Lcom/sec/android/app/sbrowser/common/model/quickaccess/QuickAccessIconItem${'$'}Type;
                invoke-virtual {v0, v1}, Lcom/sec/android/app/sbrowser/quickaccess/model/QuickAccessModelV2;->deleteByTypeNot(Lcom/sec/android/app/sbrowser/common/model/quickaccess/QuickAccessIconItem${'$'}Type;)V
            """.trimIndent()
        )
    }
}
