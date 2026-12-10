package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.accounts

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/fix/accounts/Accounts;"

private const val REPLACE_METHOD =
    "replace(Landroid/content/ContentResolver;Landroid/net/Uri;Landroid/content/ContentValues;)V"

@Suppress("unused")
val replaceAccountPatch = bytecodePatch(
    name = "Sign in again without a duplicate account",
    description = "Signing in to an account Sync already has replaces it rather than adding a " +
            "second copy, so the account list stays as it was and the newer sign-in is the one " +
            "that is used. Without this, signing in again leaves two identical rows in the " +
            "account switcher, one of them holding credentials that have been superseded.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        storeAccountFingerprint.method.apply {
            val stores = indexOfFirstInstructionOrThrow {
                getReference<MethodReference>()?.let { reference ->
                    reference.definingClass == CONTENT_RESOLVER && reference.name == "insert"
                } == true
            }

            // The three registers are read off the call itself rather than worked out from the
            // method's shape, so nothing here depends on which locals this build happened to
            // use, and no register has to be borrowed: what the insert is about to be handed is
            // exactly what the replacement needs.
            val call = getInstruction<Instruction35c>(stores)
            if (call.registerCount != 3) {
                throw PatchException(
                    "The account is stored with ${call.registerCount} registers, not three"
                )
            }
            val resolver = call.registerC
            val uri = call.registerD
            val values = call.registerE

            // In front of the insert rather than after it: the row that is on its way in is the
            // one to keep, so whatever is already there under that name goes first.
            addInstructions(
                stores,
                "invoke-static { v$resolver, v$uri, v$values }, " +
                        "$EXTENSION_CLASS_DESCRIPTOR->$REPLACE_METHOD"
            )
        }
    }
}
