package app.hexain99.patches.newx.composer.accountselector

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * The app-wide account store (`com.x.account.selection.g` in 12.53.0), whose account list feeds
 * both the drawer account switcher and the composer's "Accounts" dialog. It is the only class of
 * `com.x.account.selection` (not its `api` subpackage) that the composer's selector code takes.
 */
private val accountStoreTypeRegex = Regex("Lcom/x/account/selection/[^/]+;")

/**
 * Constructor of the composer's account selector component (`com.x.composer.accountselector.c`
 * in 12.53.0), the only constructor in its package that takes the account store.
 * It seeds its state from the store and then only collects it; it never loads the store.
 */
internal object ComposerAccountSelectorConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/x/composer/accountselector/") &&
            method.parameterTypes.any { accountStoreTypeRegex.matches(it) }
    },
)

/** The account store type, read from the selector constructor's parameters. */
internal val accountStoreType: String
    get() = ComposerAccountSelectorConstructorFingerprint.originalMethod.parameterTypes
        .single { accountStoreTypeRegex.matches(it) }.toString()

/**
 * The store's own "reload accounts" method (`com.x.account.selection.g.a()` in 12.53.0), which the
 * drawer account switcher calls when it is created and the home shell calls once:
 *
 * ```
 * iget-object  job, this, loaderJob
 * const/4      null, 0x0
 * if-eqz       job, :launch
 * invoke-*     {job, null}, cancel(CancellationException)
 * :launch
 * new-instance loader, <SuspendLambda>
 * ...
 * invoke-static {scope, null, null, loader, 3}, launch$default(...)Job
 * move-result-object job
 * iput-object  job, this, loaderJob
 * ```
 */
internal object AccountStoreReloadFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(definingClass = { accountStoreType }, opcode = Opcode.IGET_OBJECT),
        opcode(Opcode.IF_EQZ, MatchAfterWithin(1)),
        methodCall(
            parameters = listOf("Ljava/util/concurrent/CancellationException;"),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
        methodCall(opcode = Opcode.INVOKE_STATIC, location = MatchAfterWithin(8)),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(definingClass = { accountStoreType }, opcode = Opcode.IPUT_OBJECT, location = MatchAfterImmediately()),
    ),
    custom = { _, classDef -> classDef.type == accountStoreType },
)
