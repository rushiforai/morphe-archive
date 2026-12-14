package io.github.jordanwoodson.patches.twitch.fold

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import io.github.jordanwoodson.patches.twitch.layout.LANDING_ACTIVITY

/** Smali descriptor of the extension's tabletop class. */
internal const val TWITCH_FOLD = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchFold;"

/** The main screen, which shows the theatre. Named in the manifest. */
internal object MainScreenCreateFingerprint : Fingerprint(
    definingClass = LANDING_ACTIVITY, name = "onCreate", returnType = "V", parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * Twitch's "is the device upright" helper: true unless the context's configuration says another orientation
 * (and true without a context). Its "is it on its side" twin calls it. The theatre, its container, chat's
 * settings and the subscription sheets all lay themselves out by these two.
 */
internal object IsPortraitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/Context;", name = "getResources"),
        methodCall(definingClass = "Landroid/content/res/Resources;", name = "getConfiguration"),
        fieldAccess(definingClass = "Landroid/content/res/Configuration;", name = "orientation", opcode = Opcode.IGET),
    ),
    // Nothing else is called or read (a helper that also asks for the screen's size is another one), and the
    // context, its resources and their configuration may each be missing, which AppCompat's own landscape test
    // in SearchView doesn't allow for.
    custom = { method, _ ->
        val code = method.implementation?.instructions?.toList().orEmpty()
        code.count { it is ReferenceInstruction } == 3 && code.count { it.opcode == Opcode.IF_EQZ } == 3
    },
)
