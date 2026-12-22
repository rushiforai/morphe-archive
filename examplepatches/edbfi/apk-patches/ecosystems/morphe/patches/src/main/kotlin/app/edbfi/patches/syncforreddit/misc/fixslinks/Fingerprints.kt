// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.fixslinks

import app.edbfi.patches.shared.hasFlags
import app.edbfi.patches.shared.isCallTo
import app.edbfi.patches.syncforreddit.declaredIn
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * `LinkHelper` routes every link the app opens, in-app taps and links from other apps alike (`IntentActivity` hands
 * them over). Its fourth parameter is the URL, which it logs after "Opening link: ".
 */
internal object LinkRouterFingerprint : Fingerprint(
    returnType = "Z",
    parameters =
    listOf(
        "Landroid/content/Context;",
        "[L",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Z",
    ),
    strings = listOf("Link title: "),
    custom = declaredIn("LinkHelper.java") { it.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) },
)

/** `LinkHelper`'s opener for a link alone, which hands it to the [router]: `IntentActivity` opens its links with it. */
internal class LinkOpenerFingerprint(router: MethodReference) :
    Fingerprint(
        returnType = "Z",
        parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
        custom = declaredIn("LinkHelper.java") { method ->
            method.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) &&
                method.implementation?.instructions?.any { isCallTo(it.getReference<MethodReference>(), router) } == true
        },
    )

/** The extension's stand-in for Sync's link opener. */
internal object OpenResolvedFingerprint : Fingerprint(
    definingClass = "$EXTENSION/ShareLinks;",
    name = "openResolved",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    custom = { method, _ -> method.hasFlags(AccessFlags.STATIC) },
)
