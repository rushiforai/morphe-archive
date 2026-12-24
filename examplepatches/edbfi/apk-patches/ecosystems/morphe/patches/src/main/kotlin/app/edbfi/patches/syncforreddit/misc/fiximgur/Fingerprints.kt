// SPDX-License-Identifier: AGPL-3.0-or-later
// Named like every patch's fingerprint file, however many it holds.
@file:Suppress("ktlint:standard:filename")

package app.edbfi.patches.syncforreddit.misc.fiximgur

import app.edbfi.behaviour.syncforreddit.media.MediaLiteral
import app.edbfi.patches.shared.hasFlags
import app.edbfi.patches.syncforreddit.declaredIn
import app.edbfi.patches.syncforreddit.mediaFingerprints
import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal val imgurRequestFingerprints = mediaFingerprints(MediaLiteral.IMGUR)

/**
 * `ImgurImageHelper` turns one path segment of an Imgur link into the ID: it cuts at `#`, `?`, `&`, `.` and `-`, and
 * logs "Error: " if that fails.
 */
internal object ImgurIdFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("Error: "),
    custom = declaredIn("ImgurImageHelper.java") { it.hasFlags(AccessFlags.PRIVATE, AccessFlags.STATIC) },
)
