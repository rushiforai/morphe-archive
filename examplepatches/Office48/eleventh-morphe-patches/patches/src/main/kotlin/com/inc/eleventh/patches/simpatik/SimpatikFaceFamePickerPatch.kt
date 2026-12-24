package com.inc.eleventh.patches.simpatik

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.inc.eleventh.patches.shared.Constants

// DataBean adalah inner class. Di Kotlin raw string ("""...""") karakter '$'
// memicu interpolasi dan '\$' TIDAK dianggap escape. Deklarasikan descriptor
// di regular string (di mana '\$' → '$' benar-benar terjadi), lalu
// gunakan lewat interpolasi di raw string.
private const val LOGIN_MODEL_DESC =
    "Lid/rafly/simpatikmobile/Model/LoginResponseModel;"
private const val DATA_BEAN_DESC =
    "Lid/rafly/simpatikmobile/Model/LoginResponseModel\$DataBean;"

@Suppress("unused")
val simpatikFaceFamePickerPatch = patch(
    name = "Simpatik Face Fame Photo Picker",
    description = "Ganti kamera bawaan PengenalanWajahFameActivity dengan " +
        "chooser Galeri + Kamera app. Hasil galeri dikompresi lalu " +
        "diteruskan ke handleCaptureResult / handleVerifyResult.",
    default = false
) {
    compatibleWith(Constants.COMPATIBILITY_SIMPATIK)
    extendWith("extensions/extension.mpe")

    execute {
        val faceFameType =
            "Lid/rafly/simpatikmobile/Activity/FaceFame/PengenalanWajahFameActivity;"
        val picker = Constants.PRESENSI_PICKER_CLASS_DESCRIPTOR

        // ── 1) startCameraCapture → showPicker(nip, true) ─────────────
        runCatching {
            val clazz = mutableClassDefBy(faceFameType)
            val method = clazz.methods.firstOrNull {
                it.name == "startCameraCapture" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V"
            } ?: error("startCameraCapture tidak ditemukan")

            val impl = method.implementation
                ?: error("startCameraCapture tanpa implementation")
            val count = impl.instructions.size
            if (count > 0) method.removeInstructions(0, count)

            method.addInstructions(
                0,
                """
                iget-object v0, p0, Lid/rafly/simpatikmobile/Core/CoreActivity;->preferenceManager:Lid/rafly/simpatikmobile/Helper/PreferenceManager;
                invoke-virtual {v0}, Lid/rafly/simpatikmobile/Helper/PreferenceManager;->getCredential()$LOGIN_MODEL_DESC
                move-result-object v0
                invoke-virtual {v0}, $LOGIN_MODEL_DESC->getData()$DATA_BEAN_DESC
                move-result-object v0
                invoke-virtual {v0}, $DATA_BEAN_DESC->getNip()Ljava/lang/String;
                move-result-object v0
                const/4 v1, 0x1
                invoke-static {p0, v0, v1}, $picker->showPicker(Landroid/app/Activity;Ljava/lang/String;Z)V
                return-void
                """.trimIndent()
            )
            println("[FaceFamePicker] startCameraCapture → showPicker(nip, true)")
        }.onFailure {
            println("[FaceFamePicker] startCameraCapture gagal: ${it.message}")
        }

        // ── 2) startCameraVerification → showPicker(nip, false) ──────
        runCatching {
            val clazz = mutableClassDefBy(faceFameType)
            val method = clazz.methods.firstOrNull {
                it.name == "startCameraVerification" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V"
            } ?: error("startCameraVerification tidak ditemukan")

            val impl = method.implementation
                ?: error("startCameraVerification tanpa implementation")
            val count = impl.instructions.size
            if (count > 0) method.removeInstructions(0, count)

            method.addInstructions(
                0,
                """
                iget-object v0, p0, Lid/rafly/simpatikmobile/Core/CoreActivity;->preferenceManager:Lid/rafly/simpatikmobile/Helper/PreferenceManager;
                invoke-virtual {v0}, Lid/rafly/simpatikmobile/Helper/PreferenceManager;->getCredential()$LOGIN_MODEL_DESC
                move-result-object v0
                invoke-virtual {v0}, $LOGIN_MODEL_DESC->getData()$DATA_BEAN_DESC
                move-result-object v0
                invoke-virtual {v0}, $DATA_BEAN_DESC->getNip()Ljava/lang/String;
                move-result-object v0
                const/4 v1, 0x0
                invoke-static {p0, v0, v1}, $picker->showPicker(Landroid/app/Activity;Ljava/lang/String;Z)V
                return-void
                """.trimIndent()
            )
            println("[FaceFamePicker] startCameraVerification → showPicker(nip, false)")
        }.onFailure {
            println("[FaceFamePicker] startCameraVerification gagal: ${it.message}")
        }

        // ── 3) onActivityResult → handle chooser 0x4e9/0x4ea ─────────
        runCatching {
            val clazz = mutableClassDefBy(faceFameType)
            val method = clazz.methods.firstOrNull {
                it.name == "onActivityResult" &&
                    it.parameterTypes.size == 3 &&
                    it.returnType == "V"
            } ?: error("onActivityResult tidak ditemukan")

            val impl = method.implementation
                ?: error("onActivityResult tanpa implementation")
            val count = impl.instructions.size
            if (count > 0) method.removeInstructions(0, count)

            method.addInstructions(
                0,
                """
                invoke-super {p0, p1, p2, p3}, Landroidx/fragment/app/FragmentActivity;->onActivityResult(IILandroid/content/Intent;)V
                const/4 v0, -0x1
                if-ne p2, v0, :end
                if-eqz p3, :end
                const/16 v0, 0x4e9
                if-ne p1, v0, :check_verify
                const-string v0, "bitmap"
                invoke-virtual {p3, v0}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :capture_gallery
                invoke-direct {p0, p3}, $faceFameType->handleCaptureResult(Landroid/content/Intent;)V
                return-void
                :capture_gallery
                invoke-static {p0, p3}, $picker->processGalleryResult(Landroid/content/Context;Landroid/content/Intent;)[B
                move-result-object v0
                if-eqz v0, :end
                new-instance p3, Landroid/content/Intent;
                invoke-direct {p3}, Landroid/content/Intent;-><init>()V
                const-string p2, "bitmap"
                invoke-virtual {p3, p2, v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[B)Landroid/content/Intent;
                invoke-direct {p0, p3}, $faceFameType->handleCaptureResult(Landroid/content/Intent;)V
                return-void
                :check_verify
                const/16 v0, 0x4ea
                if-ne p1, v0, :end
                const-string v0, "bitmap"
                invoke-virtual {p3, v0}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :verify_gallery
                invoke-direct {p0, p3}, $faceFameType->handleVerifyResult(Landroid/content/Intent;)V
                return-void
                :verify_gallery
                invoke-static {p0, p3}, $picker->processGalleryResult(Landroid/content/Context;Landroid/content/Intent;)[B
                move-result-object v0
                if-eqz v0, :end
                new-instance p3, Landroid/content/Intent;
                invoke-direct {p3}, Landroid/content/Intent;-><init>()V
                const-string p2, "bitmap"
                invoke-virtual {p3, p2, v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[B)Landroid/content/Intent;
                invoke-direct {p0, p3}, $faceFameType->handleVerifyResult(Landroid/content/Intent;)V
                :end
                return-void
                """.trimIndent()
            )
            println("[FaceFamePicker] onActivityResult diganti")
        }.onFailure {
            println("[FaceFamePicker] onActivityResult gagal: ${it.message}")
        }
    }
}