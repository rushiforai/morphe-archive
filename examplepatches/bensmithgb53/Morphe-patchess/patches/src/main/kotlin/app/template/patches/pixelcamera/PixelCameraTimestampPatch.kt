package app.template.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val HELPER_CLASS = "Lapp/template/extension/PixelCamTimestampHelper;"

@Suppress("unused")
val pixelCameraTimestampPatch = patch(
    name = "Photo date & time stamp",
    description = "Adds a customizable date/time stamp to captured photos with settings in Camera Settings (e.g. 23 Dec 26 or 23/12/26).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Initialize application context on app startup.
        // CameraApp.onCreate() has 20 registers so p0 is v19 (> v15); must use /range.
        CameraAppOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $HELPER_CLASS->init(Landroid/content/Context;)V
            """
        )

        // 2. Inject Timestamp settings category into CameraGm3SettingsActivity (Lndi;.aq()V)
        // right after addPreferencesFromResource(0x7f160008) and Context retrieval (Laz.t()),
        // while p0 is still typed as Lndi; (before the trailing check-cast to Laz;).
        val settingsMethod = CameraSettingsFragmentCreateFingerprint.method
        val settingsInsns = settingsMethod.implementation!!.instructions
        val ctxCallIndex = settingsInsns.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                (it as ReferenceInstruction).reference.toString() == "Laz;->t()Landroid/content/Context;"
        }
        require(ctxCallIndex >= 0) { "Could not locate Laz.t() in CameraSettingsFragmentCreateFingerprint" }
        val ctxMove = settingsInsns[ctxCallIndex + 1] as OneRegisterInstruction
        val ctxReg = ctxMove.registerA

        settingsMethod.addInstructions(
            ctxCallIndex + 2,
            """
                if-eqz v$ctxReg, :skip_timestamp_settings
                invoke-virtual {p0}, Ldjn;->m()Landroidx/preference/PreferenceScreen;
                move-result-object v1
                invoke-static {v1, v$ctxReg}, $HELPER_CLASS->injectSettings(Ljava/lang/Object;Landroid/content/Context;)V
                :skip_timestamp_settings
            """
        )

        // 3. Hook Lrfa;.g(InputStream, ExifInterface, Lrci;)J at entry.
        MediaSaverSaveStreamFingerprint.method.addInstructions(
            0,
            """
                if-eqz p2, :skip_timestamp_stream
                invoke-interface {p2}, Lrci;->f()Ljava/lang/String;
                move-result-object v0
                invoke-static {p0, p1, v0}, $HELPER_CLASS->processStream(Ljava/io/InputStream;Ljava/lang/Object;Ljava/lang/String;)Ljava/io/InputStream;
                move-result-object p0
                :skip_timestamp_stream
            """
        )

        // 4. Hook Lrfa;.j([B, ExifInterface, Lrci;)J right before Lrci;.e() (where p2 is still Lrci;
        // and p1 is already guaranteed non-null).
        val saveBytesMethod = MediaSaverSaveBytesWithExifFingerprint.method
        val saveBytesInsns = saveBytesMethod.implementation!!.instructions
        val rciEIndex = saveBytesInsns.indexOfFirst {
            it.opcode == Opcode.INVOKE_INTERFACE &&
                (it as ReferenceInstruction).reference.toString() ==
                "Lrci;->e()Ljava/io/FileOutputStream;"
        }
        require(rciEIndex >= 0) { "Could not locate Lrci.e() in MediaSaverSaveBytesWithExifFingerprint" }

        saveBytesMethod.addInstructions(
            rciEIndex,
            """
                invoke-interface {p2}, Lrci;->f()Ljava/lang/String;
                move-result-object v0
                invoke-static {p0, p1, v0}, $HELPER_CLASS->processBytes([BLjava/lang/Object;Ljava/lang/String;)[B
                move-result-object p0
            """
        )

        // 5. Hook Lmym;.b(...) right after iget-object v3, v1, Lmym;.h:[B (HDR+ / DynamicDepth / UltraHDR).
        val hdrPlusMethod = HdrPlusJpegWriteFingerprint.method
        val hdrPlusInsns = hdrPlusMethod.implementation!!.instructions
        val hFieldIndex = hdrPlusInsns.indexOfFirst {
            it.opcode == Opcode.IGET_OBJECT &&
                (it as ReferenceInstruction).reference.toString() == "Lmym;->h:[B"
        }
        require(hFieldIndex >= 0) { "Could not locate Lmym;->h:[B read in HdrPlusJpegWriteFingerprint" }
        val hRead = hdrPlusInsns[hFieldIndex] as TwoRegisterInstruction
        val bytesReg = hRead.registerA
        val exifReg = (hdrPlusInsns.first {
            it.opcode == Opcode.IGET_OBJECT &&
                (it as ReferenceInstruction).reference.toString() ==
                "Lmym;->i:Lcom/google/android/libraries/camera/exif/ExifInterface;"
        } as TwoRegisterInstruction).registerA

        hdrPlusMethod.addInstructions(
            hFieldIndex + 1,
            """
                invoke-static {v$bytesReg, v$exifReg}, $HELPER_CLASS->processJpegBytes([BLjava/lang/Object;)[B
                move-result-object v$bytesReg
            """
        )

        // 6. Hook Lkjj;.b(Object)V right after iget-object v13, v6, Lkjl;.d:[B (Motion Photo).
        val motionMethod = MotionPhotoJpegWriteFingerprint.method
        val motionInsns = motionMethod.implementation!!.instructions
        val dFieldIndex = motionInsns.indexOfFirst {
            it.opcode == Opcode.IGET_OBJECT &&
                (it as ReferenceInstruction).reference.toString() == "Lkjl;->d:[B"
        }
        require(dFieldIndex >= 0) { "Could not locate Lkjl;->d:[B read in MotionPhotoJpegWriteFingerprint" }
        val dRead = motionInsns[dFieldIndex] as TwoRegisterInstruction
        val motionBytesReg = dRead.registerA
        // Note: v8 in Lkjj.b holds ExifInterface if present, or we can pass null and let Android ExifInterface read orientation.
        // Using a 1-arg or 2-arg call with null is completely register-safe regardless of v8 state.
        motionMethod.addInstructions(
            dFieldIndex + 1,
            """
                invoke-static {v$motionBytesReg}, $HELPER_CLASS->processJpegBytes([B)[B
                move-result-object v$motionBytesReg
            """
        )

        // 7. Hook Lkia;.a([BJLkhz;)Ljava/io/InputStream; at entry (main HDR+/Photo XMP & save funnel).
        MetadataApplierProcessFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $HELPER_CLASS->processJpegBytes([B)[B
                move-result-object p0
            """
        )
    }
}
