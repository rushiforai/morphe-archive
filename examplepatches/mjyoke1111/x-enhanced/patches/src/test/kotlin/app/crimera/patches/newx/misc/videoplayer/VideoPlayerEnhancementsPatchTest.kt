/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.misc.videoplayer

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.toInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.HiddenApiRestriction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderPackedSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class VideoPlayerEnhancementsPatchTest {
    private val settingsClass = "Lapp/morphe/extension/newx/misc/VideoPlayerSettings;"
    private val pipParamsType = "Lcom/x/media/playback/pip/FixtureParams;"
    private val flightType = "Lcom/x/video/tab/FixtureFlight;"
    private val likedEventType = "Lcom/x/video/tab/FixtureLikedEvent;"

    @Test
    fun `overlay auto-hide hook preserves reused seconds register in alpha coroutine`() {
        // Mirrors Lcom/x/media/playback/ui/r;->invokeSuspend where v6 (= 3) is passed to
        // DurationKt.h AND later written back as coroutine suspension state label 3.
        val method =
            mutableMethod(
                owner = "Lcom/x/media/playback/ui/FixtureAlphaTimer;",
                name = "invokeSuspend",
                parameters = listOf("Ljava/lang/Object;"),
                returnType = "Ljava/lang/Object;",
                registers = 13,
            ) {
                addInstruction("const/4 v6, 0x3".toInstruction())
                addInstruction("sget-object v4, Lkotlin/time/DurationUnit;->SECONDS:Lkotlin/time/DurationUnit;".toInstruction())
                addInstruction("invoke-static {v6, v4}, Lkotlin/time/DurationKt;->h(ILkotlin/time/DurationUnit;)J".toInstruction())
                addInstruction("move-result-wide v9".toInstruction())
                addInstruction("invoke-static {v9, v10, v11}, Lkotlinx/coroutines/t0;->c(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;".toInstruction())
                addInstruction("iput-byte v6, v11, Lcom/x/media/playback/ui/FixtureAlphaTimer;->v:B".toInstruction())
                addInstruction("sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;".toInstruction())
                addInstruction("return-object v0".toInstruction())
            }

        val site = resolveOverlayAutoHideSite(method)
        assertEquals(2, site.durationCallIndex)
        assertEquals(6, site.secondsRegister)
        assertEquals(4, site.unitRegister)
        assertEquals(9, site.durationRegister)

        method.insertOverlayAutoHideHook(site)

        val code = method.instructions
        val overrideCallIndex =
            code.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    insn.getReference<MethodReference>()?.toString() ==
                    "$settingsClass->resolveOverlayAutoHideOverrideSeconds(I)I"
            }
        assertEquals(2, overrideCallIndex)
        assertEquals(listOf(6), code[overrideCallIndex].registersUsed)

        val moveOverride = code[overrideCallIndex + 1] as OneRegisterInstruction
        assertEquals(Opcode.MOVE_RESULT, moveOverride.opcode)
        assertNotEquals(6, moveOverride.registerA, "must never overwrite live secondsRegister v6")
        assertNotEquals(4, moveOverride.registerA, "must never overwrite DurationUnit.SECONDS register v4")

        // Verify custom DurationKt.h call + move-result-wide v9 + abort path returning Lkotlin/Unit;->a.
        val ifEqz = code[overrideCallIndex + 2] as BuilderOffsetInstruction
        assertEquals(Opcode.IF_EQZ, ifEqz.opcode)
        assertEquals(overrideCallIndex + 9, ifEqz.target.location.index)
        val ifLtz = code[overrideCallIndex + 3] as BuilderOffsetInstruction
        assertEquals(Opcode.IF_LTZ, ifLtz.opcode)
        assertEquals(overrideCallIndex + 7, ifLtz.target.location.index)
        val customDurationCall = code[overrideCallIndex + 4]
        assertEquals(Opcode.INVOKE_STATIC, customDurationCall.opcode)
        assertEquals(listOf(moveOverride.registerA, 4), customDurationCall.registersUsed)
        assertEquals(Opcode.MOVE_RESULT_WIDE, code[overrideCallIndex + 5].opcode)
        assertEquals(9, (code[overrideCallIndex + 5] as OneRegisterInstruction).registerA)
        val skipOriginal = code[overrideCallIndex + 6] as BuilderOffsetInstruction
        assertEquals(overrideCallIndex + 11, skipOriginal.target.location.index)
        assertEquals(Opcode.SGET_OBJECT, code[overrideCallIndex + 7].opcode)
        assertEquals(
            "Lkotlin/Unit;->a:Lkotlin/Unit;",
            code[overrideCallIndex + 7].getReference<FieldReference>()?.toString(),
        )
        assertEquals(Opcode.RETURN_OBJECT, code[overrideCallIndex + 8].opcode)
    }

    @Test
    fun `overlay auto-hide hook fits tight 7-register visibility coroutine frame`() {
        // Mirrors Lcom/x/media/playback/a1;->invokeSuspend (regs=7: v0..v4 locals, v5=this, v6=param).
        val method =
            mutableMethod(
                owner = "Lcom/x/media/playback/FixtureVisibilityTimer;",
                name = "invokeSuspend",
                parameters = listOf("Ljava/lang/Object;"),
                returnType = "Ljava/lang/Object;",
                registers = 7,
            ) {
                addInstruction("sget-object v0, Lkotlin/coroutines/intrinsics/CoroutineSingletons;->COROUTINE_SUSPENDED:Lkotlin/coroutines/intrinsics/CoroutineSingletons;".toInstruction())
                addInstruction("const/4 v2, 0x1".toInstruction())
                addInstruction("const/4 v6, 0x5".toInstruction())
                addInstruction("sget-object v1, Lkotlin/time/DurationUnit;->SECONDS:Lkotlin/time/DurationUnit;".toInstruction())
                addInstruction("invoke-static {v6, v1}, Lkotlin/time/DurationKt;->h(ILkotlin/time/DurationUnit;)J".toInstruction())
                addInstruction("move-result-wide v3".toInstruction())
                addInstruction("iput-boolean v2, v5, Lcom/x/media/playback/FixtureVisibilityTimer;->t:Z".toInstruction())
                addInstruction("invoke-static {v3, v4, v5}, Lkotlinx/coroutines/t0;->c(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;".toInstruction())
                addInstruction("move-result-object v6".toInstruction())
                addInstruction(BuilderInstruction22t(Opcode.IF_NE, 6, 0, getLabel("done")))
                addInstruction("return-object v0".toInstruction())
                addLabel("done")
                addInstruction("sget-object v5, Lkotlin/Unit;->a:Lkotlin/Unit;".toInstruction())
                addInstruction("return-object v5".toInstruction())
            }

        val site = resolveOverlayAutoHideSite(method)
        assertEquals(4, site.durationCallIndex)
        assertEquals(6, site.secondsRegister)
        assertEquals(1, site.unitRegister)
        assertEquals(3, site.durationRegister)

        method.insertOverlayAutoHideHook(site)
        assertTrue(
            method.instructions.any { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    insn.getReference<MethodReference>()?.toString() ==
                    "$settingsClass->resolveOverlayAutoHideOverrideSeconds(I)I"
            },
        )
    }

    @Test
    fun `double-tap handler hook lands inside merged packed-switch arm after entry cast`() {
        val method =
            mutableMethod(
                owner = "Lcom/x/spaces/ui/room/FixtureMergedLambda;",
                name = "invoke",
                parameters = listOf("Ljava/lang/Object;"),
                returnType = "Ljava/lang/Object;",
                registers = 10,
            ) {
                addInstruction("iget-byte v1, v8, Lcom/x/spaces/ui/room/FixtureMergedLambda;->a:B".toInstruction())
                addInstruction("sget-object v2, Lkotlin/Unit;->a:Lkotlin/Unit;".toInstruction())
                addInstruction("iget-object v0, v8, Lcom/x/spaces/ui/room/FixtureMergedLambda;->c:Ljava/lang/Object;".toInstruction())
                addInstruction(BuilderInstruction31t(Opcode.PACKED_SWITCH, 1, getLabel("payload")))
                // Default fallthrough arm: double-tap-to-like
                addInstruction("check-cast v0, Lcom/x/video/tab/FixtureController;".toInstruction())
                addInstruction("check-cast v9, Landroidx/compose/ui/geometry/a;".toInstruction())
                addInstruction("new-instance v3, $flightType".toInstruction())
                addInstruction("sget-object v4, $likedEventType->a:$likedEventType".toInstruction())
                addInstruction("return-object v2".toInstruction())
                // Unrelated merged arm
                addLabel("otherArm")
                addInstruction("check-cast v0, Ljava/lang/String;".toInstruction())
                addInstruction("return-object v2".toInstruction())
                addLabel("payload")
                addInstruction(BuilderPackedSwitchPayload(0, listOf(getLabel("otherArm"))))
            }

        val site = resolveDoubleTapLikeHandlerHookSite(method, flightType, likedEventType)
        // Switch is at index 3, armStart is 4 (check-cast FixtureController), hook lands at 5.
        assertEquals(5, site.insertIndex)

        method.insertDoubleTapHandlerHook(site)

        val code = method.instructions
        assertEquals(Opcode.CHECK_CAST, code[4].opcode)
        assertEquals(Opcode.INVOKE_STATIC, code[5].opcode)
        assertEquals(
            "$settingsClass->isDisableDoubleTapLikeEnabled()Z",
            code[5].getReference<MethodReference>()?.toString(),
        )
        assertEquals(Opcode.MOVE_RESULT, code[6].opcode)
        assertEquals(Opcode.IF_EQZ, code[7].opcode)
        assertEquals(Opcode.SGET_OBJECT, code[8].opcode)
        assertEquals(Opcode.RETURN_OBJECT, code[9].opcode)
    }

    @Test
    fun `double-tap instance-of hook gates VideoDoubleTapLiked check in place`() {
        val method =
            mutableMethod(
                owner = "Lcom/x/video/tab/FixturePresenter;",
                name = "l",
                parameters = listOf("Ljava/lang/Object;"),
                returnType = "V",
                registers = 4,
            ) {
                addInstruction("instance-of v0, v3, $likedEventType".toInstruction())
                addInstruction(BuilderInstruction21t(Opcode.IF_EQZ, 0, getLabel("skip")))
                addInstruction("return-void".toInstruction())
                addLabel("skip")
                addInstruction("return-void".toInstruction())
            }

        method.insertDoubleTapInstanceOfHooks(likedEventType)

        val code = method.instructions
        assertEquals(Opcode.INSTANCE_OF, code[0].opcode)
        assertEquals(Opcode.INVOKE_STATIC, code[1].opcode)
        assertEquals(
            "$settingsClass->shouldAllowDoubleTapLike(Z)Z",
            code[1].getReference<MethodReference>()?.toString(),
        )
        assertEquals(listOf(0), code[1].registersUsed)
        assertEquals(Opcode.MOVE_RESULT, code[2].opcode)
        assertEquals(0, (code[2] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_EQZ, code[3].opcode)
    }

    @Test
    fun `force PiP resolves direct and outlined setAutoEnterEnabled and relocates branch`() {
        val directBuilder =
            mutableMethod(
                owner = "Lcom/x/media/playback/pip/FixtureDirectController;",
                name = "h",
                parameters = listOf(pipParamsType),
                returnType = "Landroid/app/PictureInPictureParams;",
                registers = 6,
            ) {
                addInstruction("const/4 v0, 0x0".toInstruction())
                addInstruction("const/4 v1, 0x1".toInstruction())
                addInstruction("new-instance v2, Landroid/app/PictureInPictureParams\$Builder;".toInstruction())
                addInstruction("invoke-direct {v2}, Landroid/app/PictureInPictureParams\$Builder;-><init>()V".toInstruction())
                addInstruction(BuilderInstruction21t(Opcode.IF_EQZ, 5, getLabel("applyAutoEnter")))
                addInstruction("move v0, v1".toInstruction())
                addLabel("applyAutoEnter")
                addInstruction("invoke-virtual {v2, v0}, Landroid/app/PictureInPictureParams\$Builder;->setAutoEnterEnabled(Z)Landroid/app/PictureInPictureParams\$Builder;".toInstruction())
                addInstruction("invoke-virtual {v2}, Landroid/app/PictureInPictureParams\$Builder;->build()Landroid/app/PictureInPictureParams;".toInstruction())
                addInstruction("move-result-object v0".toInstruction())
                addInstruction("return-object v0".toInstruction())
            }

        val directSite = resolvePipAutoEnterSite(directBuilder) { false }
        assertEquals(6, directSite.callIndex)
        assertEquals(0, directSite.autoEnterRegister)
        assertEquals(5, directSite.pipParamsRegister)

        directBuilder.insertPipAutoEnterHook(directSite)
        val directBranch = directBuilder.instructions[4] as BuilderOffsetInstruction
        assertEquals(
            6,
            directBranch.target.location.index,
            "null-params branch must land on resolveAutoEnterPip hook",
        )
        assertEquals(
            "$settingsClass->resolveAutoEnterPip(ZLjava/lang/Object;)Z",
            directBuilder.instructions[6].getReference<MethodReference>()?.toString(),
        )
        assertEquals(listOf(0, 5), directBuilder.instructions[6].registersUsed)

        val outlinedBuilder =
            mutableMethod(
                owner = "Lcom/x/media/playback/pip/FixtureOutlinedController;",
                name = "h",
                parameters = listOf(pipParamsType),
                returnType = "Landroid/app/PictureInPictureParams;",
                registers = 6,
            ) {
                addInstruction("const/4 v0, 0x1".toInstruction())
                addInstruction("const/4 v1, 0x0".toInstruction())
                addInstruction("new-instance v2, Landroid/app/PictureInPictureParams\$Builder;".toInstruction())
                addInstruction("invoke-direct {v2}, Landroid/app/PictureInPictureParams\$Builder;-><init>()V".toInstruction())
                addInstruction(BuilderInstruction21t(Opcode.IF_NEZ, 5, getLabel("applyHelper")))
                addInstruction("move v0, v1".toInstruction())
                addLabel("applyHelper")
                addInstruction("invoke-static {v2, v0}, Lai/x/grok/conversation/ui/FixtureHelper;->F(Landroid/app/PictureInPictureParams\$Builder;Z)V".toInstruction())
                addInstruction("invoke-virtual {v2}, Landroid/app/PictureInPictureParams\$Builder;->build()Landroid/app/PictureInPictureParams;".toInstruction())
                addInstruction("move-result-object v0".toInstruction())
                addInstruction("return-object v0".toInstruction())
            }

        val outlinedSite =
            resolvePipAutoEnterSite(outlinedBuilder) { ref ->
                ref.definingClass == "Lai/x/grok/conversation/ui/FixtureHelper;" && ref.name == "F"
            }
        assertEquals(6, outlinedSite.callIndex)
        assertEquals(0, outlinedSite.autoEnterRegister)
        assertEquals(5, outlinedSite.pipParamsRegister)
    }

    @Test
    fun `force PiP user-leave hook requires active media guard before SDK_INT`() {
        val guarded =
            mutableMethod(
                owner = "Lcom/x/media/playback/pip/FixtureController;",
                name = "c",
                parameters = emptyList(),
                returnType = "V",
                registers = 4,
            ) {
                addInstruction("check-cast v0, $pipParamsType".toInstruction())
                addInstruction(BuilderInstruction21t(Opcode.IF_EQZ, 0, getLabel("done")))
                addInstruction("sget v1, Landroid/os/Build\$VERSION;->SDK_INT:I".toInstruction())
                addInstruction("const/16 v2, 0x1f".toInstruction())
                addInstruction(BuilderInstruction22t(Opcode.IF_GE, 1, 2, getLabel("done")))
                addLabel("done")
                addInstruction("return-void".toInstruction())
            }

        val site = resolvePipUserLeaveSdkHookSite(guarded, pipParamsType)
        assertEquals(3, site.insertIndex)
        assertEquals(1, site.sdkRegister)

        guarded.insertPipUserLeaveSdkHook(site)
        assertEquals(
            "$settingsClass->resolvePipUserLeaveSdkInt(I)I",
            guarded.instructions[3].getReference<MethodReference>()?.toString(),
        )
        assertEquals(listOf(1), guarded.instructions[3].registersUsed)
        assertEquals(Opcode.MOVE_RESULT, guarded.instructions[4].opcode)

        val unguarded =
            mutableMethod(
                owner = "Lcom/x/media/playback/pip/FixtureUnguardedController;",
                name = "c",
                parameters = emptyList(),
                returnType = "V",
                registers = 3,
            ) {
                addInstruction("sget v0, Landroid/os/Build\$VERSION;->SDK_INT:I".toInstruction())
                addInstruction("return-void".toInstruction())
            }
        assertFailsWith<PatchException> {
            resolvePipUserLeaveSdkHookSite(unguarded, pipParamsType)
        }
    }

    private fun mutableMethod(
        owner: String,
        name: String,
        parameters: List<String>,
        returnType: String,
        registers: Int,
        body: MethodImplementationBuilder.() -> Unit,
    ): MutableMethod =
        MutableMethod(
            ImmutableMethod(
                owner,
                name,
                parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
                returnType,
                AccessFlags.PUBLIC.value,
                emptySet<ImmutableAnnotation>(),
                emptySet<HiddenApiRestriction>(),
                MethodImplementationBuilder(registers).apply(body).methodImplementation,
            ),
        )
}
