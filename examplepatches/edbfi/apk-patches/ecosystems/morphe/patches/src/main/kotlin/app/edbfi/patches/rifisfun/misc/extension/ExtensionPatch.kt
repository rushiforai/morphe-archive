// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.misc.extension

import app.morphe.patcher.patch.patch

/** The package of the Java the extension adds to the app, as a type descriptor prefix. */
internal const val EXTENSION = "Lapp/edbfi/extension/rifisfun"

/** Adds the extension's classes to the app. Patches that call into it depend on this one. */
internal val extensionPatch =
    patch {
        // As named in extensions/rifisfun/build.gradle.kts.
        extendWith("extensions/edbfi/rifisfun.mpe")
    }
