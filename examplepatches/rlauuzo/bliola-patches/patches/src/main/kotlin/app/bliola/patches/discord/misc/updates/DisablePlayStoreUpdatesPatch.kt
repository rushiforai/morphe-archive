/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/2470
 *
 * Original code hard forked from:
 * https://github.com/ReVanced/revanced-patches/blob/724e6d61b2ecd868c1a9a37d465a688e83a74799/patches/src/main/kotlin/app/revanced/patches/all/misc/versioncode/ChangeVersionCodePatch.kt
 *
 * File-Specific License Notice (GPLv3 Section 7 Terms)
 *
 * This file is part of the Morphe project and is licensed under
 * the GNU General Public License version 3 (GPLv3), with the Additional
 * Terms under Section 7 described in the LICENSE file.
 *
 * https://www.gnu.org/licenses/gpl-3.0.html
 *
 * Section 7b: Notice Preservation
 * -------------------------------
 * This entire comment block must be preserved in all copies,
 * distributions, and derivative works of this file, in both
 * original and modified source forms.
 *
 * Portions of this software are provided "AS IS" by the Morphe software project.
 * Any express or implied warranties, including the implied warranties of
 * merchantability and fitness for a particular purpose, are disclaimed.
 */

package app.bliola.patches.discord.misc.updates

import app.bliola.patches.discord.misc.phoenix.EXTENSION_PACKAGE
import app.bliola.patches.discord.misc.phoenix.extensionPatch
import app.bliola.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode

private const val VERSION_CODE = "${EXTENSION_PACKAGE}updates/VersionCode;"
private const val PACKAGE_INFO = "Landroid/content/pm/PackageInfo;"

private fun readsOutsideExtension(read: InstructionFilter) = Fingerprint(
    filters = listOf(read),
    custom = { _, classDef -> !classDef.type.startsWith(EXTENSION_PACKAGE) }
)

@Suppress("unused")
val disablePlayStoreUpdatesPatch = patch(
    name = "Disable Play Store updates",
    description = "Keeps the Play Store from offering updates, and lets you install an older version of Discord " +
            "over a newer one. To go back to an app without this patch, uninstall this one first."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    dependsOn(extensionPatch)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val versionCode = manifest.root.attribute("android:versionCode")!!.toInt()
            Fingerprint(definingClass = VERSION_CODE, name = "original").method.returnEarly(versionCode)

            manifest.root.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }

        // Libraries compare the version code to the last one they saw to notice an update of the app.
        readsOutsideExtension(
            fieldAccess(opcode = Opcode.IGET, smali = "$PACKAGE_INFO->versionCode:I")
        ).matchAllMethodIndicesForEach { index ->
            val (result, packageInfo) = getInstruction(index).registersUsed

            addInstruction(index + 1, "move-result v$result")
            replaceInstruction(index, "invoke-static { v$packageInfo }, $VERSION_CODE->get($PACKAGE_INFO)I")
        }

        readsOutsideExtension(
            methodCall(smali = "$PACKAGE_INFO->getLongVersionCode()J")
        ).matchAllMethodIndicesForEach { index ->
            val packageInfo = getInstruction(index).registersUsed.single()

            replaceInstruction(index, "invoke-static/range { v$packageInfo .. v$packageInfo }, $VERSION_CODE->getLong($PACKAGE_INFO)J")
        }
    }
}
