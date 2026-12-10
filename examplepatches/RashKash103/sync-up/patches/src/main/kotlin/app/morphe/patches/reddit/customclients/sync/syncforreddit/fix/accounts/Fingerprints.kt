package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.accounts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val CONTENT_RESOLVER = "Landroid/content/ContentResolver;"

/**
 * Where the login flow writes the account it has just signed in down.
 *
 * <p>Both column names are needed to find it, since each on its own appears in half the app, and
 * even together they are held by nine methods — every screen that reads the account list names
 * the same two columns. What tells this one apart is that it is the only one that *writes*: it
 * builds a `ContentValues` out of them and hands it to `ContentResolver.insert`. Reading the
 * answer rather than writing one is what every other match does.
 */
internal val storeAccountFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("account_name", "account_refresh_token"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction.getReference<MethodReference>()?.let { reference ->
                reference.definingClass == CONTENT_RESOLVER && reference.name == "insert"
            } == true
        } == true
    },
)
