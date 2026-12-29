package app.agcclean.patches.photos

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TRUSTED_CAMERA = "$EXTENSION_PACKAGE/TrustedCamera;"
private const val PACKAGE_MANAGER = "Landroid/content/pm/PackageManager;"

/** Lists the cameras whose previews Photos shows. It checks that Google or a phone maker signed them. */
private object TrustedCamerasFingerprint : Fingerprint(
    strings = listOf("Authority %s has no trusted hashes", "oem_trusted_authority"),
)

@Suppress("unused")
val agcPreviewPatch = patch(
    name = "Preview of unfinished AGC Clean photos",
    description = "Shows a photo from AGC Clean while the camera is still processing it, instead of a black screen.",
    default = true,
) {
    compatibleWith(GOOGLE_PHOTOS)

    extendWith(EXTENSION)

    execute {
        TrustedCamerasFingerprint.method.apply {
            val listCreated = instructions.indexOfFirst {
                it.getReference<MethodReference>()?.run { definingClass == "Ljava/util/ArrayList;" && name == "<init>" } == true
            }
            val list = (instructions[listCreated] as FiveRegisterInstruction).registerC
            // The next instruction reads a field of this object into a register that is free until then.
            val next = instructions[listCreated + 1] as TwoRegisterInstruction
            val packageManager = TrustedCamerasFingerprint.classDef.fields.single { it.type == PACKAGE_MANAGER }

            addInstructions(
                listCreated + 1,
                """
                    iget-object v${next.registerA}, v${next.registerB}, $packageManager
                    invoke-static { v$list, v${next.registerA} }, $TRUSTED_CAMERA->addTo(Ljava/util/List;$PACKAGE_MANAGER)V
                """,
            )
        }

        // Android hides other apps from Photos unless its manifest names them.
        document("AndroidManifest.xml").use { document ->
            document.getElementsByTagName("queries").item(0).appendChild(
                document.createElement("package").apply { setAttribute("android:name", "com.agc.gcam96clean") },
            )
        }
    }
}
