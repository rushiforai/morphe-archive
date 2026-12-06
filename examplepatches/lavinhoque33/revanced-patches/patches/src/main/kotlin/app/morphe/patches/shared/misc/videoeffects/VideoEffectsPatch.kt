/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5137
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.patches.shared.misc.videoeffects

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.getFiveRegisters
import app.morphe.util.indexOfFirstInstruction
import app.morphe.util.insertLiteralOverride
import app.morphe.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val VIDEO_EFFECTS_EXTENSION_CLASS =
    "Lapp/morphe/extension/shared/patches/VideoEffectsPatch;"

private const val EXTENSION_EGL_HELPER_INTERFACE =
    "Lapp/morphe/extension/shared/patches/VideoEffectsPatch\$EglHelper;"

private const val EXTENSION_VIDEO_RENDERER_INTERFACE =
    "Lapp/morphe/extension/shared/patches/VideoEffectsPatch\$VideoRenderer;"

private const val GL_VIDEO_RENDERER_METHOD = "$VIDEO_EFFECTS_EXTENSION_CLASS->useGlVideoRenderer(Z)Z"

private const val SECURE_SURFACE_VIEW_METHOD = "$VIDEO_EFFECTS_EXTENSION_CLASS->useSecureSurfaceView(Z)Z"

private const val VIDEO_VIEW_TYPE_METHOD =
    "$VIDEO_EFFECTS_EXTENSION_CLASS->getVideoViewType(Ljava/lang/Enum;)Ljava/lang/Enum;"

private const val VIDEO_FORMAT_METHOD =
    "$VIDEO_EFFECTS_EXTENSION_CLASS->setVideoFormat(Landroid/media/MediaFormat;)V"

private const val UPDATE_OUTPUT_COLOR_SPACE_METHOD =
    "$VIDEO_EFFECTS_EXTENSION_CLASS->updateOutputColorSpace($EXTENSION_VIDEO_RENDERER_INTERFACE)V"

private const val CHOOSE_EGL_CONFIG_METHOD = "$VIDEO_EFFECTS_EXTENSION_CLASS->" +
        "chooseEglConfig(Landroid/opengl/EGLDisplay;[II[Landroid/opengl/EGLConfig;II[II)Z"

/** The highest register an `invoke-static { vN }` instruction can use. */
private const val MAX_INVOKE_REGISTER = 15

/**
 * A part of the video renderer that the app version does not have.
 */
private class MissingRendererPart(part: String) : Exception(part)

private fun <T : Any> T?.orMissing(part: String): T = this ?: throw MissingRendererPart(part)

private fun requireRendererPart(condition: Boolean, part: String) {
    if (!condition) throw MissingRendererPart(part)
}

/**
 * A draw method of a renderer that gets the data space of each video frame, and the field
 * that holds the EGL objects of the renderer.
 */
private class DrawFrameHook(
    val match: Match,
    val setDataSpaceMethod: String
)

/**
 * A place in the method that picks the view type where the view type is read from its enum.
 */
private class ViewTypeHook(
    val index: Int,
    val enumType: String
)

/**
 * All the places in the app that draw videos with the effect shader. Found before the app is changed,
 * as the app is only changed if all of them exist.
 */
private class RendererHooks(
    val glRendererFlags: List<Match>,
    val shaderConstructor: Match,
    val shaderDraw: Match,
    val eglSurface: Match,
    val drawFrames: List<DrawFrameHook>,
    val videoFrameListeners: List<Match>,
    val chooseConfig: Match,
    val secureViewChecks: List<MutableMethod>,
    val viewTypePicker: Match,
    val viewTypeHooks: List<ViewTypeHook>
)

/**
 * Draws the videos of the app with the OpenGL renderer and replaces the passthrough shader of the renderer
 * with the effect shader of the extension.
 *
 * The app is not changed if the app version does not have every part of the renderer.
 *
 * @param hookVideoId Adds a call to a method with the id of the video that is playing.
 * @return Null if the hooks are added, otherwise the part of the renderer that was not found.
 */
internal fun BytecodePatchContext.addVideoEffectsHooks(
    hookVideoId: (methodDescriptor: String) -> Unit
): String? {
    val hooks = try {
        findRendererHooks()
    } catch (missing: MissingRendererPart) {
        return missing.message
    }

    hookVideoId("$VIDEO_EFFECTS_EXTENSION_CLASS->setVideoId(Ljava/lang/String;)V")
    hooks.addGlVideoRendererFlagHook()
    hooks.addShaderHooks()
    hooks.addColorSpaceHooks()
    hooks.addSurfaceViewHooks()

    return null
}

private fun BytecodePatchContext.findRendererHooks(): RendererHooks {
    val glRendererFlags = GlVideoRendererFeatureFlagFingerprint.matchAllOrNull()
        ?.takeIf { it.isNotEmpty() }
        .orMissing("OpenGL video renderer flag")
    glRendererFlags.forEach { match ->
        val literalIndex = match.instructionMatches.first().index
        requireRendererPart(
            match.originalMethod.indexOfFirstInstruction(literalIndex, Opcode.MOVE_RESULT) >= 0,
            "OpenGL video renderer flag result"
        )
    }

    // The constructor is found through the draw method class, so it is matched before anything is changed.
    val shaderConstructor = PassthroughShaderConstructorFingerprint.matchOrNull()
        .orMissing("passthrough shader constructor")
    shaderConstructor.instructionMatches.forEach { match ->
        requireRendererPart(
            (match.instruction as OneRegisterInstruction).registerA <= MAX_INVOKE_REGISTER,
            "passthrough shader constructor registers"
        )
    }

    val shaderDraw = PassthroughShaderDrawFingerprint.matchOrNull().orMissing("passthrough shader draw method")
    requireRendererPart(
        shaderDraw.instructionMatches.take(2).all { it.instruction is FiveRegisterInstruction },
        "passthrough shader draw calls"
    )

    val eglSurface = EglCreateSurfaceFingerprint.matchOrNull().orMissing("EGL surface method")
    val eglHelperType = eglSurface.originalClassDef.type

    val drawFrames = listOf(
        DrawFrameHook(
            imageReaderDrawFrameFingerprint(eglHelperType).matchOrNull().orMissing("image reader draw method"),
            "setVideoDataSpace(Landroid/media/Image;)V"
        ),
        DrawFrameHook(
            surfaceTextureDrawFrameFingerprint(eglHelperType).matchOrNull().orMissing("surface texture draw method"),
            "setVideoDataSpace(Landroid/graphics/SurfaceTexture;)V"
        )
    )
    // Each renderer class gets its own method of the interface.
    requireRendererPart(
        drawFrames.map { it.match.originalClassDef.type }.distinct().size == drawFrames.size,
        "separate renderer classes"
    )
    drawFrames.forEach { hook ->
        requireRendererPart(
            hook.match.instructionMatches.last().instruction is FiveRegisterInstruction,
            "renderer draw frame call"
        )
    }

    val videoFrameListeners = VideoFrameListenerFingerprint.matchAllOrNull()
        ?.takeIf { it.isNotEmpty() }
        .orMissing("video frame listeners")

    val chooseConfig = EglChooseConfigFingerprint.matchOrNull().orMissing("EGL config method")
    requireRendererPart(
        chooseConfig.instructionMatches.first().instruction is RegisterRangeInstruction,
        "EGL config call"
    )

    val viewTypePicker = VideoViewTypeFingerprint.matchOrNull().orMissing("video view type method")
    val secureViewChecks = listOf(viewTypePicker.instructionMatches[2], viewTypePicker.instructionMatches[5])
        .map { match ->
            runCatching { match.getMethodCalled() }.getOrNull().orMissing("secure surface view check")
        }
    secureViewChecks.forEach { check ->
        val returnIndices = check.findInstructionIndicesReversed(Opcode.RETURN)
        requireRendererPart(returnIndices.isNotEmpty(), "secure surface view check return")
        requireRendererPart(
            returnIndices.all { check.getInstruction<OneRegisterInstruction>(it).registerA <= MAX_INVOKE_REGISTER },
            "secure surface view check registers"
        )
    }

    // A/B tests can draw the videos of hardware decoders on a GL or dual surface view.
    // Software decoders pick their view in another method.
    val enumMatches = VideoViewTypeEnumFingerprint.matchOrNull().orMissing("video view type enum").instructionMatches
    val viewTypeHooks = listOf(enumMatches[1], enumMatches[3])
        .flatMap { enumMatch ->
            val viewType = enumMatch.fieldReference
            viewTypePicker.originalMethod.findInstructionIndicesReversed(fieldAccess(viewType, Opcode.SGET_OBJECT))
                .map { index -> ViewTypeHook(index, viewType.type) }
        }
        .sortedByDescending { it.index }
    requireRendererPart(viewTypeHooks.isNotEmpty(), "video view type reads")
    requireRendererPart(
        viewTypeHooks.all { hook ->
            (viewTypePicker.originalMethod.instructionAt(hook.index) as OneRegisterInstruction)
                .registerA <= MAX_INVOKE_REGISTER
        },
        "video view type registers"
    )

    return RendererHooks(
        glRendererFlags,
        shaderConstructor,
        shaderDraw,
        eglSurface,
        drawFrames,
        videoFrameListeners,
        chooseConfig,
        secureViewChecks,
        viewTypePicker,
        viewTypeHooks
    )
}

private fun Method.instructionAt(index: Int) = implementation!!.instructions.elementAt(index)

/**
 * Draws videos with the OpenGL renderer, even if the server sends no video effects for the video.
 */
private fun RendererHooks.addGlVideoRendererFlagHook() {
    glRendererFlags.forEach { match ->
        match.method.insertLiteralOverride(match.instructionMatches.first().index, GL_VIDEO_RENDERER_METHOD)
    }
}

/**
 * Replaces the passthrough shader of the renderer, and draws with the program of the selected effect.
 */
private fun RendererHooks.addShaderHooks() {
    shaderConstructor.method.apply {
        // Last shader first, so the index of the first one stays the same.
        listOf(
            shaderConstructor.instructionMatches[1].index to "getFragmentShader",
            shaderConstructor.instructionMatches[0].index to "getVertexShader"
        ).forEach { (index, methodName) ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA

            addInstructions(
                index + 1,
                """
                    invoke-static { v$register }, $VIDEO_EFFECTS_EXTENSION_CLASS->$methodName(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """
            )
        }
    }

    shaderDraw.method.apply {
        listOf(
            shaderDraw.instructionMatches[0].index to "useProgram(I)V",
            shaderDraw.instructionMatches[1].index to "setTextureTransform(IIZ[FI)V"
        ).forEach { (index, method) ->
            val registers = getFiveRegisters(index)

            replaceInstruction(index, "invoke-static { $registers }, $VIDEO_EFFECTS_EXTENSION_CLASS->$method")
        }
    }
}

/**
 * The renderer draws on an 8 bit surface without a color space, which dims HDR videos.
 */
private fun RendererHooks.addColorSpaceHooks() {
    eglSurface.classDef.apply {
        addFieldGetter(
            EXTENSION_EGL_HELPER_INTERFACE,
            "patch_getEglConfig",
            "Landroid/opengl/EGLConfig;",
            eglSurface.instructionMatches[0].fieldReference
        )
        addFieldSetter(
            EXTENSION_EGL_HELPER_INTERFACE,
            "patch_setEglSurface",
            "Landroid/opengl/EGLSurface;",
            eglSurface.instructionMatches[2].fieldReference
        )
        addFieldGetter(
            EXTENSION_EGL_HELPER_INTERFACE,
            "patch_getSurface",
            "Landroid/view/Surface;",
            eglSurface.instructionMatches[3].fieldReference
        )
    }

    drawFrames.forEach { hook ->
        val match = hook.match

        match.classDef.addFieldGetter(
            EXTENSION_VIDEO_RENDERER_INTERFACE,
            "patch_getEglHelper",
            EXTENSION_EGL_HELPER_INTERFACE,
            match.instructionMatches.first().fieldReference
        )

        match.method.apply {
            val index = match.instructionMatches.last().index
            val register = getInstruction<FiveRegisterInstruction>(index).registerC

            addInstructions(
                index,
                """
                    invoke-static { v$register }, $VIDEO_EFFECTS_EXTENSION_CLASS->${hook.setDataSpaceMethod}
                    invoke-static/range { p0 .. p0 }, $UPDATE_OUTPUT_COLOR_SPACE_METHOD
                """
            )
        }
    }

    videoFrameListeners.forEach { match ->
        match.method.addInstruction(0, "invoke-static/range { p6 .. p6 }, $VIDEO_FORMAT_METHOD")
    }

    chooseConfig.method.apply {
        val index = chooseConfig.instructionMatches.first().index
        val instruction = getInstruction<RegisterRangeInstruction>(index)
        val startRegister = instruction.startRegister
        val endRegister = startRegister + instruction.registerCount - 1

        replaceInstruction(
            index,
            "invoke-static/range { v$startRegister .. v$endRegister }, $CHOOSE_EGL_CONFIG_METHOD"
        )
    }
}

/**
 * The renderer draws only on a surface view.
 */
private fun RendererHooks.addSurfaceViewHooks() {
    // Videos with DRM get a secure surface view before these checks. The checks are hooked
    // where they are declared, so the other code that uses them also sees the surface view.
    secureViewChecks.forEach { check ->
        check.findInstructionIndicesReversed(Opcode.RETURN).forEach { index ->
            val register = check.getInstruction<OneRegisterInstruction>(index).registerA

            check.addInstructionsAtControlFlowLabel(
                index,
                """
                    invoke-static { v$register }, $SECURE_SURFACE_VIEW_METHOD
                    move-result v$register
                """
            )
        }
    }

    // Highest index first, so the indices of the others stay the same.
    viewTypePicker.method.apply {
        viewTypeHooks.forEach { hook ->
            val register = getInstruction<OneRegisterInstruction>(hook.index).registerA

            addInstructions(
                hook.index + 1,
                """
                    invoke-static { v$register }, $VIDEO_VIEW_TYPE_METHOD
                    move-result-object v$register
                    check-cast v$register, ${hook.enumType}
                """
            )
        }
    }
}

private fun MutableClass.addInterface(interfaceType: String) {
    if (!interfaces.contains(interfaceType)) interfaces.add(interfaceType)
}

/**
 * Adds an interface of the extension to the class, with a method that returns a field of the class.
 * The extension calls the method, as it cannot name the fields of the app.
 */
private fun MutableClass.addFieldGetter(
    interfaceType: String,
    methodName: String,
    returnType: String,
    field: FieldReference
) {
    addInterface(interfaceType)

    methods.add(
        ImmutableMethod(
            type,
            methodName,
            listOf(),
            returnType,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, $field
                    return-object v0
                """
            )
        }
    )
}

/**
 * Adds an interface of the extension to the class, with a method that sets a field of the class.
 * The extension calls the method, as it cannot name the fields of the app.
 */
private fun MutableClass.addFieldSetter(
    interfaceType: String,
    methodName: String,
    parameterType: String,
    field: FieldReference
) {
    addInterface(interfaceType)

    methods.add(
        ImmutableMethod(
            type,
            methodName,
            listOf(ImmutableMethodParameter(parameterType, null, null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iput-object p1, p0, $field
                    return-void
                """
            )
        }
    )
}
