package app.stylus.patches.vlc.scaling

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val VIDEO_HELPER = "Lorg/videolan/libvlc/VideoHelper;"

internal val subtitleSurfaceRead = fieldAccess(
    opcode = Opcode.IGET_OBJECT,
    definingClass = VIDEO_HELPER,
    name = "mSubtitlesSurface",
    type = "Landroid/view/SurfaceView;",
)
internal val subtitleNullCheck = opcode(Opcode.IF_EQZ)

/** Video uses View.setLayoutParams, while the two subtitle paths call SurfaceView directly. */
internal object UpdateVideoSurfacesFingerprint : Fingerprint(
    definingClass = VIDEO_HELPER,
    name = "updateVideoSurfaces",
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Landroid/view/SurfaceView;",
            name = "setLayoutParams",
            parameters = listOf("Landroid/view/ViewGroup\$LayoutParams;"),
            returnType = "V",
        ),
    ),
)
