package com.inc.eleventh.patches.simpatik

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.inc.eleventh.patches.shared.Constants

@Suppress("unused")
val simpatikPresensiPickerPatch = patch(
    name = "Simpatik Presensi Photo Picker",
    description = "Ganti startCaptureActivity dengan chooser Galeri + Kamera app. " +
        "Hasil galeri dikompresi dan dialirkan ke alur compareFacesWithAPI yang sama.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_SIMPATIK)
    extendWith("extensions/extension.mpe")

    execute {
        val presensiType = "Lid/rafly/simpatikmobile/Activity/PresensiActivity;"
        val picker = Constants.PRESENSI_PICKER_CLASS_DESCRIPTOR

        // ── 1) startCaptureActivity → showPicker ─────────────────────────
        runCatching {
            val clazz = mutableClassDefBy(presensiType)
            val method = clazz.methods.firstOrNull {
                it.name == "startCaptureActivity" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V"
            } ?: error("startCaptureActivity tidak ditemukan")

            val impl = method.implementation
                ?: error("startCaptureActivity tanpa implementation")
            val count = impl.instructions.size

            // Hapus semua instruksi, ganti dengan panggilan helper
            if (count > 0) {
                method.removeInstructions(0, count)
            }
            method.addInstructions(
                0,
                """
                invoke-static {p0}, $picker->showPicker(Landroid/app/Activity;)V
                return-void
                """.trimIndent(),
            )
            println("[PresensiPicker] startCaptureActivity → showPicker")
        }.onFailure {
            println("[PresensiPicker] startCaptureActivity gagal: ${it.message}")
        }

        // ── 2) onActivityResult → handle chooser 0x4e9 + legacy 0x3e9 ───
        runCatching {
            val clazz = mutableClassDefBy(presensiType)
            val method = clazz.methods.firstOrNull {
                it.name == "onActivityResult" &&
                    it.parameterTypes.size == 3 &&
                    it.returnType == "V"
            } ?: error("onActivityResult tidak ditemukan")

            val impl = method.implementation
                ?: error("onActivityResult tanpa implementation")

            val count = impl.instructions.size
            if (count > 0) {
                method.removeInstructions(0, count)
            }

            /*
            * .locals 2 → hanya v0, v1 aman.
            * p0 = this (JANGAN di-overwrite const)
            * p1 = requestCode, p2 = resultCode, p3 = Intent (boleh reuse setelah cek)
            */
            method.addInstructions(
                0,
                """
                invoke-super {p0, p1, p2, p3}, Landroidx/fragment/app/FragmentActivity;->onActivityResult(IILandroid/content/Intent;)V

                # resultCode != RESULT_OK (-1) → return
                const/4 v0, -0x1
                if-ne p2, v0, :end

                # data == null → return
                if-eqz p3, :end

                const/16 v0, 0x4e9
                if-ne p1, v0, :check_legacy

                const-string v0, "bitmap"
                invoke-virtual {p3, v0}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z
                move-result v1
                if-eqz v1, :from_gallery

                # Kamera app (punya extra bitmap) → samakan ke 0x3e9
                const/16 p1, 0x3e9
                goto :check_legacy

                :from_gallery
                invoke-static {p0, p3}, $picker->processGalleryResult(Landroid/content/Context;Landroid/content/Intent;)[B
                move-result-object v0
                if-eqz v0, :end

                new-instance p3, Landroid/content/Intent;
                invoke-direct {p3}, Landroid/content/Intent;-><init>()V
                const-string v1, "bitmap"
                invoke-virtual {p3, v1, v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[B)Landroid/content/Intent;
                const/16 p1, 0x3e9

                :check_legacy
                const/16 v0, 0x3e9
                if-ne p1, v0, :end
                if-eqz p3, :end

                const-string v0, "bitmap"
                invoke-virtual {p3, v0}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z
                move-result v1
                if-eqz v1, :end

                invoke-virtual {p3, v0}, Landroid/content/Intent;->getByteArrayExtra(Ljava/lang/String;)[B
                move-result-object v0
                if-eqz v0, :end

                array-length v1, v0
                const/4 p2, 0x0
                invoke-static {v0, p2, v1}, Landroid/graphics/BitmapFactory;->decodeByteArray([BII)Landroid/graphics/Bitmap;
                move-result-object v0
                if-eqz v0, :end

                iget-object v1, p0, Lid/rafly/simpatikmobile/Activity/PresensiActivity;->v:Lid/rafly/simpatikmobile/databinding/ActivityPresensiBinding;
                iget-object v1, v1, Lid/rafly/simpatikmobile/databinding/ActivityPresensiBinding;->ivFoto3:Landroid/widget/ImageView;
                invoke-virtual {v1, v0}, Landroid/widget/ImageView;->setImageBitmap(Landroid/graphics/Bitmap;)V

                iput-object v0, p0, Lid/rafly/simpatikmobile/Activity/PresensiActivity;->capturedBitmap:Landroid/graphics/Bitmap;

                new-instance p1, Ljava/io/ByteArrayOutputStream;
                invoke-direct {p1}, Ljava/io/ByteArrayOutputStream;-><init>()V
                sget-object v1, Landroid/graphics/Bitmap${'$'}CompressFormat;->JPEG:Landroid/graphics/Bitmap${'$'}CompressFormat;
                const/16 p2, 0x32
                invoke-virtual {v0, v1, p2, p1}, Landroid/graphics/Bitmap;->compress(Landroid/graphics/Bitmap${'$'}CompressFormat;ILjava/io/OutputStream;)Z

                invoke-virtual {p1}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B
                move-result-object v0
                const/4 v1, 0x0
                invoke-static {v0, v1}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;
                move-result-object v0
                iput-object v0, p0, Lid/rafly/simpatikmobile/Activity/PresensiActivity;->encodedImage:Ljava/lang/String;

                invoke-direct {p0}, Lid/rafly/simpatikmobile/Activity/PresensiActivity;->compareFacesWithAPI()V

                :end
                return-void
                """.trimIndent(),
            )
            println("[PresensiPicker] onActivityResult diganti (.locals 2 compatible)")
        }.onFailure {
            println("[PresensiPicker] onActivityResult gagal: ${it.message}")
        }
    }
}