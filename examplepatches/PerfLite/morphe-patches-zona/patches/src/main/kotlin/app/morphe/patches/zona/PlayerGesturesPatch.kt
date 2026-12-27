package app.morphe.patches.zona

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val MAIN_ACTIVITY_CLASS = "Lru/zona/app/android/MainActivity;"
private const val EXO_PLAYER_CLASS = "Landroidx/media3/exoplayer/d;"

/**
 * Main movie/series ExoPlayer wrapper (Lr75; in 3.0.82, Le95; in 3.0.83).
 * Distinguished from trailer/ad players by DefaultLoadControl validation call.
 */
private object MainPlayerConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    strings = listOf("ExoPlayer is created, hash:"),
    filters = listOf(
        methodCall(
            definingClass = "Landroidx/media3/exoplayer/c;",
            name = "k",
            parameters = listOf("I", "I", "Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "V",
        ),
    ),
)

/**
 * Player modal controls component (Lcta; in 3.0.83), which tracks open player
 * overlays such as Quality/Voiceover, Subtitles, Settings, Episodes, etc.
 */
private object PlayerModalControlsInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    strings = listOf("bottomChildStack", "childStack"),
)

private fun MutableClass.addPrivateStaticField(name: String, type: String) {
    fields.add(
        ImmutableField(
            this.type,
            name,
            type,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            null,
        ).toMutable(),
    )
}

private fun MutableClass.addMethodHelper(
    name: String,
    accessFlags: Int,
    paramTypes: List<String>,
    returnType: String,
    registerCount: Int,
    smali: String,
) {
    val method = ImmutableMethod(
        type,
        name,
        paramTypes.map { ImmutableMethodParameter(it, null, null) },
        returnType,
        accessFlags,
        null,
        null,
        ImmutableMethodImplementation(registerCount, emptyList(), emptyList(), emptyList()),
    ).toMutable()
    method.addInstructions(0, smali.trimIndent())
    methods.add(method)
}

@Suppress("unused")
val playerGesturesPatch = bytecodePatch(
    name = "Player gestures",
    description = "Adds swipe gestures in the video player: vertical left for brightness, vertical right for volume, horizontal bottom for seeking.",
    default = false,
) {
    compatibleWith(ZONA_COMPATIBILITY)

    val enableBrightnessOption = booleanOption(
        key = "enableBrightness",
        default = true,
        title = "Brightness gesture (left edge vertical swipe)",
        description = "Adjust screen brightness with a vertical swipe on the left edge (25%) of the player.",
    )

    val enableVolumeOption = booleanOption(
        key = "enableVolume",
        default = true,
        title = "Volume gesture (right edge vertical swipe)",
        description = "Adjust media volume with a vertical swipe on the right edge (25%) of the player.",
    )

    val enableSeekOption = booleanOption(
        key = "enableSeek",
        default = true,
        title = "Seek gesture (bottom horizontal swipe)",
        description = "Seek forward or backward with a horizontal swipe along the bottom 30% of the player.",
    )

    val seekStepSecondsOption = stringOption(
        key = "seekStepSeconds",
        default = "",
        title = "Seek step (seconds)",
        description = "Number of seconds to jump per bottom horizontal swipe (5 to 60). Default: 15.",
        required = false,
    )

    execute {
        val enableBrightness = if (enableBrightnessOption.value != false) 1 else 0
        val enableVolume = if (enableVolumeOption.value != false) 1 else 0
        val enableSeek = if (enableSeekOption.value != false) 1 else 0
        val seekStepSec = (seekStepSecondsOption.value?.trim()?.toIntOrNull() ?: 15).coerceIn(5, 60)

        val playerClass = mutableClassDefBy(MainPlayerConstructorFingerprint.classDef)
        val playerType = playerClass.type

        val exoField = playerClass.fields.first { it.type == EXO_PLAYER_CLASS }
        val attachViewMethod = playerClass.methods.firstOrNull {
            it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString().startsWith("Landroidx/media3/ui/") &&
                it.returnType == "V"
        }
        val detachMethod = if (attachViewMethod == null) {
            playerClass.methods.firstOrNull { method ->
                method.parameterTypes.isEmpty() &&
                    method.returnType == "V" &&
                    method.implementation?.instructions?.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == "Landroidx/media3/ui/d;" && ref.name == "setPlayer"
                    } == true
            }
        } else {
            null
        }
        val seekMethod = playerClass.methods.first { method ->
            method.parameterTypes == listOf("J") &&
                method.returnType == "V" &&
                method.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.name == "setPlayWhenReady"
                } == true
        }
        val stopMethod = playerClass.methods.firstOrNull { it.name == "stop" && it.parameterTypes.isEmpty() }
        val releaseMethod = playerClass.methods.firstOrNull { it.name == "release" && it.parameterTypes.isEmpty() }

        val modalMatch = PlayerModalControlsInitFingerprint.matchOrNull()
        val modalClass = modalMatch?.let { mutableClassDefBy(it.classDef) }
        val modalIsOpenMethod = modalClass?.methods?.firstOrNull {
            it.parameterTypes.isEmpty() && it.returnType == "Z" && it.name != "hashCode"
        }

        val mainActivityClass = mutableClassDefBy(MAIN_ACTIVITY_CLASS)
        val superClass = mainActivityClass.superclass ?: "Landroid/app/Activity;"

        val privateStatic = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value
        val publicStatic = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value

        mainActivityClass.addPrivateStaticField("morpheActivePlayer", "Ljava/lang/Object;")
        mainActivityClass.addPrivateStaticField("morpheActiveView", "Ljava/lang/ref/WeakReference;")
        mainActivityClass.addPrivateStaticField("morpheModalControls", "Ljava/lang/ref/WeakReference;")
        mainActivityClass.addPrivateStaticField("morpheGestureMode", "I")
        mainActivityClass.addPrivateStaticField("morpheStartX", "F")
        mainActivityClass.addPrivateStaticField("morpheStartY", "F")
        mainActivityClass.addPrivateStaticField("morpheStartBrightness", "F")
        mainActivityClass.addPrivateStaticField("morpheStartVolume", "F")
        mainActivityClass.addPrivateStaticField("morpheSeekDone", "Z")
        mainActivityClass.addPrivateStaticField("morpheHudPopup", "Landroid/widget/PopupWindow;")
        mainActivityClass.addPrivateStaticField("morpheHudText", "Landroid/widget/TextView;")

        // Public setter called by player attach/stop/release hooks.
        mainActivityClass.addMethodHelper(
            name = "morpheSetPlayer",
            accessFlags = publicStatic,
            paramTypes = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            returnType = "V",
            registerCount = 4,
            smali = """
                sput-object p0, $MAIN_ACTIVITY_CLASS->morpheActivePlayer:Ljava/lang/Object;
                if-eqz p1, :cond_clear_view
                new-instance v0, Ljava/lang/ref/WeakReference;
                invoke-direct {v0, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
                sput-object v0, $MAIN_ACTIVITY_CLASS->morpheActiveView:Ljava/lang/ref/WeakReference;
                goto :cond_check_player
                :cond_clear_view
                const/4 v0, 0x0
                sput-object v0, $MAIN_ACTIVITY_CLASS->morpheActiveView:Ljava/lang/ref/WeakReference;
                :cond_check_player
                if-nez p0, :cond_done
                invoke-static {}, $MAIN_ACTIVITY_CLASS->morpheDismissHud()V
                const/4 v0, 0x0
                sput v0, $MAIN_ACTIVITY_CLASS->morpheGestureMode:I
                sput-boolean v0, $MAIN_ACTIVITY_CLASS->morpheSeekDone:Z
                :cond_done
                return-void
            """,
        )

        // Public clearer called when a player instance stops/releases.
        mainActivityClass.addMethodHelper(
            name = "morpheClearPlayer",
            accessFlags = publicStatic,
            paramTypes = listOf("Ljava/lang/Object;"),
            returnType = "V",
            registerCount = 3,
            smali = """
                sget-object v0, $MAIN_ACTIVITY_CLASS->morpheActivePlayer:Ljava/lang/Object;
                if-ne v0, p0, :cond_done
                const/4 v0, 0x0
                invoke-static {v0, v0}, $MAIN_ACTIVITY_CLASS->morpheSetPlayer(Ljava/lang/Object;Ljava/lang/Object;)V
                :cond_done
                return-void
            """,
        )

        // Public setter called by player modal controls constructor.
        mainActivityClass.addMethodHelper(
            name = "morpheSetModalControls",
            accessFlags = publicStatic,
            paramTypes = listOf("Ljava/lang/Object;"),
            returnType = "V",
            registerCount = 2,
            smali = """
                if-eqz p0, :cond_clear
                new-instance v0, Ljava/lang/ref/WeakReference;
                invoke-direct {v0, p0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
                sput-object v0, $MAIN_ACTIVITY_CLASS->morpheModalControls:Ljava/lang/ref/WeakReference;
                return-void
                :cond_clear
                const/4 v0, 0x0
                sput-object v0, $MAIN_ACTIVITY_CLASS->morpheModalControls:Ljava/lang/ref/WeakReference;
                return-void
            """,
        )

        // Returns true only when the active player's PlayerView is attached, visible, and no player modal is open.
        val modalCheckSmali = if (modalClass != null && modalIsOpenMethod != null) {
            """
                :try_modal_start
                sget-object v0, $MAIN_ACTIVITY_CLASS->morpheModalControls:Ljava/lang/ref/WeakReference;
                if-eqz v0, :cond_visible
                invoke-virtual {v0}, Ljava/lang/ref/Reference;->get()Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :cond_visible
                check-cast v0, ${modalClass.type}
                invoke-virtual {v0}, ${modalClass.type}->${modalIsOpenMethod.name}()Z
                move-result v0
                if-eqz v0, :cond_visible
                goto :cond_not_visible
                :try_modal_end
                .catch Ljava/lang/Throwable; {:try_modal_start .. :try_modal_end} :cond_visible
            """.trimIndent()
        } else {
            ""
        }
        mainActivityClass.addMethodHelper(
            name = "morpheIsPlayerVisible",
            accessFlags = privateStatic,
            paramTypes = emptyList(),
            returnType = "Z",
            registerCount = 2,
            smali = """
                sget-object v0, $MAIN_ACTIVITY_CLASS->morpheActivePlayer:Ljava/lang/Object;
                if-eqz v0, :cond_not_visible
                sget-object v0, $MAIN_ACTIVITY_CLASS->morpheActiveView:Ljava/lang/ref/WeakReference;
                if-eqz v0, :cond_not_visible
                invoke-virtual {v0}, Ljava/lang/ref/Reference;->get()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Landroid/view/View;
                if-eqz v0, :cond_not_visible
                invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z
                move-result v1
                if-eqz v1, :cond_not_visible
                invoke-virtual {v0}, Landroid/view/View;->isShown()Z
                move-result v0
                if-eqz v0, :cond_not_visible
                $modalCheckSmali
                :cond_visible
                const/4 v0, 0x1
                return v0
                :cond_not_visible
                const/4 v0, 0x0
                sput v0, $MAIN_ACTIVITY_CLASS->morpheGestureMode:I
                sput-boolean v0, $MAIN_ACTIVITY_CLASS->morpheSeekDone:Z
                invoke-static {}, $MAIN_ACTIVITY_CLASS->morpheDismissHud()V
                return v0
            """,
        )

        // Dismiss HUD popup safely.
        mainActivityClass.addMethodHelper(
            name = "morpheDismissHud",
            accessFlags = privateStatic,
            paramTypes = emptyList(),
            returnType = "V",
            registerCount = 2,
            smali = """
                :try_start
                sget-object v0, $MAIN_ACTIVITY_CLASS->morpheHudPopup:Landroid/widget/PopupWindow;
                if-eqz v0, :cond_done
                invoke-virtual {v0}, Landroid/widget/PopupWindow;->isShowing()Z
                move-result v1
                if-eqz v1, :cond_done
                invoke-virtual {v0}, Landroid/widget/PopupWindow;->dismiss()V
                :try_end
                .catch Ljava/lang/Throwable; {:try_start .. :try_end} :catch_all
                :cond_done
                return-void
                :catch_all
                return-void
            """,
        )

        // Show or update centered translucent HUD pill.
        mainActivityClass.addMethodHelper(
            name = "morpheShowHud",
            accessFlags = privateStatic,
            paramTypes = listOf("Landroid/app/Activity;", "Ljava/lang/String;"),
            returnType = "V",
            registerCount = 8,
            smali = """
                :try_start
                sget-object v0, $MAIN_ACTIVITY_CLASS->morpheHudPopup:Landroid/widget/PopupWindow;
                sget-object v1, $MAIN_ACTIVITY_CLASS->morpheHudText:Landroid/widget/TextView;
                if-eqz v0, :cond_create
                if-nez v1, :cond_update

                :cond_create
                new-instance v1, Landroid/widget/TextView;
                invoke-direct {v1, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V
                const/4 v2, -0x1
                invoke-virtual {v1, v2}, Landroid/widget/TextView;->setTextColor(I)V
                const/high16 v2, 0x41900000
                invoke-virtual {v1, v2}, Landroid/widget/TextView;->setTextSize(F)V
                const/16 v2, 0x11
                invoke-virtual {v1, v2}, Landroid/widget/TextView;->setGravity(I)V
                const/16 v2, 0x2c
                const/16 v3, 0x18
                invoke-virtual {v1, v2, v3, v2, v3}, Landroid/widget/TextView;->setPadding(IIII)V

                new-instance v2, Landroid/graphics/drawable/GradientDrawable;
                invoke-direct {v2}, Landroid/graphics/drawable/GradientDrawable;-><init>()V
                const v3, -0x34000000
                invoke-virtual {v2, v3}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V
                const/high16 v3, 0x41c00000
                invoke-virtual {v2, v3}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V
                invoke-virtual {v1, v2}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

                new-instance v0, Landroid/widget/PopupWindow;
                const/4 v2, -0x2
                const/4 v3, 0x0
                invoke-direct {v0, v1, v2, v2, v3}, Landroid/widget/PopupWindow;-><init>(Landroid/view/View;IIZ)V
                invoke-virtual {v0, v3}, Landroid/widget/PopupWindow;->setTouchable(Z)V
                sput-object v0, $MAIN_ACTIVITY_CLASS->morpheHudPopup:Landroid/widget/PopupWindow;
                sput-object v1, $MAIN_ACTIVITY_CLASS->morpheHudText:Landroid/widget/TextView;

                :cond_update
                invoke-virtual {v1, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
                invoke-virtual {v0}, Landroid/widget/PopupWindow;->isShowing()Z
                move-result v2
                if-nez v2, :cond_done
                invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v2
                invoke-virtual {v2}, Landroid/view/Window;->getDecorView()Landroid/view/View;
                move-result-object v2
                const/16 v3, 0x11
                const/4 v4, 0x0
                invoke-virtual {v0, v2, v3, v4, v4}, Landroid/widget/PopupWindow;->showAtLocation(Landroid/view/View;III)V
                :try_end
                .catch Ljava/lang/Throwable; {:try_start .. :try_end} :catch_all
                :cond_done
                return-void
                :catch_all
                return-void
            """,
        )

        // Format and show percentage HUD: morpheShowPercent(activity, prefix, ratio0to1).
        mainActivityClass.addMethodHelper(
            name = "morpheShowPercent",
            accessFlags = privateStatic,
            paramTypes = listOf("Landroid/app/Activity;", "Ljava/lang/String;", "F"),
            returnType = "V",
            registerCount = 6,
            smali = """
                const/high16 v0, 0x42c80000
                mul-float/2addr p2, v0
                invoke-static {p2}, Ljava/lang/Math;->round(F)I
                move-result v0
                new-instance v1, Ljava/lang/StringBuilder;
                invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V
                invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;
                const-string v2, "%"
                invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object v1
                invoke-static {p0, v1}, $MAIN_ACTIVITY_CLASS->morpheShowHud(Landroid/app/Activity;Ljava/lang/String;)V
                return-void
            """,
        )

        // Read initial brightness (0.01f..1.0f).
        mainActivityClass.addMethodHelper(
            name = "morpheGetBrightness",
            accessFlags = privateStatic,
            paramTypes = listOf("Landroid/app/Activity;"),
            returnType = "F",
            registerCount = 5,
            smali = """
                invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v0
                invoke-virtual {v0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager${'$'}LayoutParams;
                move-result-object v0
                iget v1, v0, Landroid/view/WindowManager${'$'}LayoutParams;->screenBrightness:F
                const/4 v2, 0x0
                cmpl-float v3, v1, v2
                if-ltz v3, :cond_system
                return v1

                :cond_system
                :try_start
                invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;
                move-result-object v0
                const-string v1, "screen_brightness"
                const/16 v2, 0x80
                invoke-static {v0, v1, v2}, Landroid/provider/Settings${'$'}System;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I
                move-result v0
                int-to-float v0, v0
                const/high16 v1, 0x437f0000
                div-float/2addr v0, v1
                return v0
                :try_end
                .catch Ljava/lang/Throwable; {:try_start .. :try_end} :catch_all
                :catch_all
                const/high16 v0, 0x3f000000
                return v0
            """,
        )

        // Read initial media volume ratio (0.0f..1.0f).
        mainActivityClass.addMethodHelper(
            name = "morpheGetVolumeRatio",
            accessFlags = privateStatic,
            paramTypes = listOf("Landroid/app/Activity;"),
            returnType = "F",
            registerCount = 5,
            smali = """
                const-string v0, "audio"
                invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Landroid/media/AudioManager;
                if-nez v0, :cond_has
                const/4 v0, 0x0
                return v0
                :cond_has
                const/4 v1, 0x3
                invoke-virtual {v0, v1}, Landroid/media/AudioManager;->getStreamMaxVolume(I)I
                move-result v2
                if-gtz v2, :cond_ok
                const/4 v0, 0x0
                return v0
                :cond_ok
                invoke-virtual {v0, v1}, Landroid/media/AudioManager;->getStreamVolume(I)I
                move-result v0
                int-to-float v0, v0
                int-to-float v1, v2
                div-float/2addr v0, v1
                return v0
            """,
        )

        // Apply brightness (clamped 0.01f..1.0f) and show HUD.
        mainActivityClass.addMethodHelper(
            name = "morpheApplyBrightness",
            accessFlags = privateStatic,
            paramTypes = listOf("Landroid/app/Activity;", "F"),
            returnType = "V",
            registerCount = 6,
            smali = """
                const v0, 0x3c23d70a
                cmpg-float v1, p1, v0
                if-gez v1, :cond_check_max
                move p1, v0
                :cond_check_max
                const/high16 v0, 0x3f800000
                cmpl-float v1, p1, v0
                if-lez v1, :cond_apply
                move p1, v0
                :cond_apply
                invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v0
                invoke-virtual {v0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager${'$'}LayoutParams;
                move-result-object v1
                iput p1, v1, Landroid/view/WindowManager${'$'}LayoutParams;->screenBrightness:F
                invoke-virtual {v0, v1}, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager${'$'}LayoutParams;)V
                const-string v0, "\u2600 "
                invoke-static {p0, v0, p1}, $MAIN_ACTIVITY_CLASS->morpheShowPercent(Landroid/app/Activity;Ljava/lang/String;F)V
                return-void
            """,
        )

        // Apply media volume ratio (clamped 0.0f..1.0f) and show HUD.
        mainActivityClass.addMethodHelper(
            name = "morpheApplyVolume",
            accessFlags = privateStatic,
            paramTypes = listOf("Landroid/app/Activity;", "F"),
            returnType = "V",
            registerCount = 7,
            smali = """
                const/4 v0, 0x0
                cmpg-float v1, p1, v0
                if-gez v1, :cond_check_max
                move p1, v0
                :cond_check_max
                const/high16 v0, 0x3f800000
                cmpl-float v1, p1, v0
                if-lez v1, :cond_apply
                move p1, v0
                :cond_apply
                const-string v0, "audio"
                invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Landroid/media/AudioManager;
                if-nez v0, :cond_has
                return-void
                :cond_has
                const/4 v1, 0x3
                invoke-virtual {v0, v1}, Landroid/media/AudioManager;->getStreamMaxVolume(I)I
                move-result v2
                if-gtz v2, :cond_set
                return-void
                :cond_set
                int-to-float v3, v2
                mul-float/2addr v3, p1
                invoke-static {v3}, Ljava/lang/Math;->round(F)I
                move-result v3
                const/4 v4, 0x0
                invoke-virtual {v0, v1, v3, v4}, Landroid/media/AudioManager;->setStreamVolume(III)V
                const-string v0, "\uD83D\uDD0A "
                invoke-static {p0, v0, p1}, $MAIN_ACTIVITY_CLASS->morpheShowPercent(Landroid/app/Activity;Ljava/lang/String;F)V
                return-void
            """,
        )

        // Seek active ExoPlayer by deltaSeconds (+N / -N) and show HUD.
        mainActivityClass.addMethodHelper(
            name = "morpheSeekDelta",
            accessFlags = privateStatic,
            paramTypes = listOf("Landroid/app/Activity;", "I"),
            returnType = "V",
            registerCount = 12,
            smali = """
                :try_start
                sget-object v0, $MAIN_ACTIVITY_CLASS->morpheActivePlayer:Ljava/lang/Object;
                if-nez v0, :cond_has_player
                return-void
                :cond_has_player
                check-cast v0, $playerType
                iget-object v1, v0, $playerType->${exoField.name}:$EXO_PLAYER_CLASS
                if-nez v1, :cond_has_exo
                return-void
                :cond_has_exo
                invoke-virtual {v1}, $EXO_PLAYER_CLASS->getCurrentPosition()J
                move-result-wide v2
                invoke-virtual {v1}, $EXO_PLAYER_CLASS->getDuration()J
                move-result-wide v4
                int-to-long v6, p1
                const-wide/16 v8, 0x3e8
                mul-long/2addr v6, v8
                add-long/2addr v2, v6
                const-wide/16 v6, 0x0
                cmp-long v8, v2, v6
                if-gez v8, :cond_check_dur
                move-wide v2, v6
                :cond_check_dur
                cmp-long v8, v4, v6
                if-lez v8, :cond_do_seek
                cmp-long v8, v2, v4
                if-lez v8, :cond_do_seek
                move-wide v2, v4
                :cond_do_seek
                invoke-virtual {v0, v2, v3}, $playerType->${seekMethod.name}(J)V
                new-instance v0, Ljava/lang/StringBuilder;
                invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V
                if-ltz p1, :cond_back
                const-string v1, "\u23E9 +"
                invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;
                goto :cond_suffix
                :cond_back
                const-string v1, "\u23EA "
                invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;
                :cond_suffix
                const-string v1, "s"
                invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object v0
                invoke-static {p0, v0}, $MAIN_ACTIVITY_CLASS->morpheShowHud(Landroid/app/Activity;Ljava/lang/String;)V
                :try_end
                .catch Ljava/lang/Throwable; {:try_start .. :try_end} :catch_all
                :catch_all
                return-void
            """,
        )

        // Dispatch synthetic ACTION_CANCEL to super without recursion.
        mainActivityClass.addMethodHelper(
            name = "morpheDispatchCancel",
            accessFlags = AccessFlags.PRIVATE.value,
            paramTypes = listOf("Landroid/view/MotionEvent;"),
            returnType = "V",
            registerCount = 4,
            smali = """
                invoke-static {p1}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;
                move-result-object v0
                const/4 v1, 0x3
                invoke-virtual {v0, v1}, Landroid/view/MotionEvent;->setAction(I)V
                invoke-super {p0, v0}, $superClass->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
                invoke-virtual {v0}, Landroid/view/MotionEvent;->recycle()V
                return-void
            """,
        )

        // Main touch state machine. Returns true when a gesture consumes the event.
        mainActivityClass.addMethodHelper(
            name = "morpheHandleTouch",
            accessFlags = privateStatic,
            paramTypes = listOf("Landroid/app/Activity;", "Landroid/view/MotionEvent;"),
            returnType = "Z",
            registerCount = 14,
            smali = """
                invoke-static {}, $MAIN_ACTIVITY_CLASS->morpheIsPlayerVisible()Z
                move-result v0
                const/4 v1, 0x0
                if-nez v0, :cond_has_player
                return v1

                :cond_has_player
                invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I
                move-result v0

                # ACTION_DOWN = 0
                if-nez v0, :cond_not_down
                invoke-virtual {p1}, Landroid/view/MotionEvent;->getRawX()F
                move-result v2
                sput v2, $MAIN_ACTIVITY_CLASS->morpheStartX:F
                invoke-virtual {p1}, Landroid/view/MotionEvent;->getRawY()F
                move-result v2
                sput v2, $MAIN_ACTIVITY_CLASS->morpheStartY:F
                sput v1, $MAIN_ACTIVITY_CLASS->morpheGestureMode:I
                sput-boolean v1, $MAIN_ACTIVITY_CLASS->morpheSeekDone:Z
                invoke-static {p0}, $MAIN_ACTIVITY_CLASS->morpheGetBrightness(Landroid/app/Activity;)F
                move-result v2
                sput v2, $MAIN_ACTIVITY_CLASS->morpheStartBrightness:F
                invoke-static {p0}, $MAIN_ACTIVITY_CLASS->morpheGetVolumeRatio(Landroid/app/Activity;)F
                move-result v2
                sput v2, $MAIN_ACTIVITY_CLASS->morpheStartVolume:F
                return v1

                :cond_not_down
                # ACTION_UP = 1, ACTION_CANCEL = 3
                const/4 v2, 0x1
                if-eq v0, v2, :cond_up
                const/4 v2, 0x3
                if-ne v0, v2, :cond_check_move
                :cond_up
                sget v2, $MAIN_ACTIVITY_CLASS->morpheGestureMode:I
                sput v1, $MAIN_ACTIVITY_CLASS->morpheGestureMode:I
                sput-boolean v1, $MAIN_ACTIVITY_CLASS->morpheSeekDone:Z
                if-eqz v2, :cond_ret_false
                invoke-static {}, $MAIN_ACTIVITY_CLASS->morpheDismissHud()V
                const/4 v0, 0x1
                return v0
                :cond_ret_false
                return v1

                :cond_check_move
                # ACTION_MOVE = 2
                const/4 v2, 0x2
                if-eq v0, v2, :cond_move
                return v1

                :cond_move
                invoke-virtual {p1}, Landroid/view/MotionEvent;->getPointerCount()I
                move-result v0
                const/4 v2, 0x1
                if-le v0, v2, :cond_single_ptr
                return v1

                :cond_single_ptr
                invoke-virtual {p1}, Landroid/view/MotionEvent;->getRawX()F
                move-result v0
                invoke-virtual {p1}, Landroid/view/MotionEvent;->getRawY()F
                move-result v2
                sget v3, $MAIN_ACTIVITY_CLASS->morpheStartX:F
                sget v4, $MAIN_ACTIVITY_CLASS->morpheStartY:F
                sub-float v5, v0, v3
                sub-float v6, v2, v4

                invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v7
                invoke-virtual {v7}, Landroid/view/Window;->getDecorView()Landroid/view/View;
                move-result-object v7
                invoke-virtual {v7}, Landroid/view/View;->getWidth()I
                move-result v8
                invoke-virtual {v7}, Landroid/view/View;->getHeight()I
                move-result v7
                if-lez v8, :cond_ret_false2
                if-gtz v7, :cond_dims_ok
                :cond_ret_false2
                return v1

                :cond_dims_ok
                sget v9, $MAIN_ACTIVITY_CLASS->morpheGestureMode:I
                if-nez v9, :cond_handle_mode

                invoke-static {v5}, Ljava/lang/Math;->abs(F)F
                move-result v0
                invoke-static {v6}, Ljava/lang/Math;->abs(F)F
                move-result v2
                const/high16 v10, 0x42100000

                # Vertical gesture? Only trigger on left 25% or right 25% edges.
                cmpl-float v11, v2, v0
                if-lez v11, :cond_check_horiz
                cmpl-float v11, v2, v10
                if-lez v11, :cond_check_horiz
                int-to-float v0, v8
                const/high16 v2, 0x3e800000
                mul-float/2addr v2, v0
                cmpg-float v2, v3, v2
                if-gez v2, :cond_check_right
                const/4 v0, $enableBrightness
                if-eqz v0, :cond_ret_false3
                const/4 v9, 0x1
                sput v9, $MAIN_ACTIVITY_CLASS->morpheGestureMode:I
                goto :cond_locked

                :cond_check_right
                const/high16 v2, 0x3f400000
                mul-float/2addr v0, v2
                cmpl-float v0, v3, v0
                if-lez v0, :cond_ret_false3
                const/4 v0, $enableVolume
                if-eqz v0, :cond_ret_false3
                const/4 v9, 0x2
                sput v9, $MAIN_ACTIVITY_CLASS->morpheGestureMode:I
                goto :cond_locked

                :cond_check_horiz
                cmpl-float v11, v0, v2
                if-lez v11, :cond_ret_false3
                cmpl-float v11, v0, v10
                if-lez v11, :cond_ret_false3
                const/4 v0, $enableSeek
                if-eqz v0, :cond_ret_false3
                int-to-float v0, v7
                const v2, 0x3f333333
                mul-float/2addr v0, v2
                cmpl-float v0, v4, v0
                if-ltz v0, :cond_ret_false3
                const/4 v9, 0x3
                sput v9, $MAIN_ACTIVITY_CLASS->morpheGestureMode:I

                :cond_locked
                move-object v0, p0
                check-cast v0, $MAIN_ACTIVITY_CLASS
                invoke-direct {v0, p1}, $MAIN_ACTIVITY_CLASS->morpheDispatchCancel(Landroid/view/MotionEvent;)V

                :cond_handle_mode
                const/4 v0, 0x1
                if-ne v9, v0, :cond_not_bright
                neg-float v2, v6
                int-to-float v3, v7
                const v4, 0x3f266666
                mul-float/2addr v3, v4
                div-float/2addr v2, v3
                sget v3, $MAIN_ACTIVITY_CLASS->morpheStartBrightness:F
                add-float/2addr v3, v2
                invoke-static {p0, v3}, $MAIN_ACTIVITY_CLASS->morpheApplyBrightness(Landroid/app/Activity;F)V
                return v0

                :cond_not_bright
                const/4 v2, 0x2
                if-ne v9, v2, :cond_not_vol
                neg-float v2, v6
                int-to-float v3, v7
                const v4, 0x3f266666
                mul-float/2addr v3, v4
                div-float/2addr v2, v3
                sget v3, $MAIN_ACTIVITY_CLASS->morpheStartVolume:F
                add-float/2addr v3, v2
                invoke-static {p0, v3}, $MAIN_ACTIVITY_CLASS->morpheApplyVolume(Landroid/app/Activity;F)V
                return v0

                :cond_not_vol
                const/4 v2, 0x3
                if-ne v9, v2, :cond_ret_false3
                sget-boolean v2, $MAIN_ACTIVITY_CLASS->morpheSeekDone:Z
                if-nez v2, :cond_consume
                invoke-static {v5}, Ljava/lang/Math;->abs(F)F
                move-result v2
                const/high16 v3, 0x42a00000
                cmpl-float v2, v2, v3
                if-ltz v2, :cond_consume
                sput-boolean v0, $MAIN_ACTIVITY_CLASS->morpheSeekDone:Z
                const/4 v2, 0x0
                cmpl-float v2, v5, v2
                if-ltz v2, :cond_seek_back
                const/16 v2, $seekStepSec
                goto :cond_do_delta
                :cond_seek_back
                const/16 v2, -$seekStepSec
                :cond_do_delta
                invoke-static {p0, v2}, $MAIN_ACTIVITY_CLASS->morpheSeekDelta(Landroid/app/Activity;I)V
                :cond_consume
                return v0

                :cond_ret_false3
                return v1
            """,
        )

        // Override dispatchTouchEvent(MotionEvent) on MainActivity.
        mainActivityClass.addMethodHelper(
            name = "dispatchTouchEvent",
            accessFlags = AccessFlags.PUBLIC.value,
            paramTypes = listOf("Landroid/view/MotionEvent;"),
            returnType = "Z",
            registerCount = 3,
            smali = """
                invoke-static {p0, p1}, $MAIN_ACTIVITY_CLASS->morpheHandleTouch(Landroid/app/Activity;Landroid/view/MotionEvent;)Z
                move-result v0
                if-eqz v0, :cond_super
                const/4 v0, 0x1
                return v0
                :cond_super
                invoke-super {p0, p1}, $superClass->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
                move-result v0
                return v0
            """,
        )

        // Hook player view attach / detach.
        if (attachViewMethod != null) {
            attachViewMethod.addInstructions(
                0,
                """
                    if-eqz p1, :cond_detach
                    invoke-static {p0, p1}, $MAIN_ACTIVITY_CLASS->morpheSetPlayer(Ljava/lang/Object;Ljava/lang/Object;)V
                    goto :cond_done
                    :cond_detach
                    invoke-static {p0}, $MAIN_ACTIVITY_CLASS->morpheClearPlayer(Ljava/lang/Object;)V
                    :cond_done
                """.trimIndent(),
            )
        } else {
            // 3.0.83+: PlayerView is attached in a factory lambda (EntityExoPlayerView.kt).
            val attachFingerprint = Fingerprint(
                filters = listOf(
                    methodCall(
                        definingClass = playerType,
                        name = "<init>",
                    ),
                    methodCall(
                        definingClass = "Landroidx/media3/ui/d;",
                        name = "setPlayer",
                        parameters = listOf("Lpqa;"),
                        returnType = "V",
                    ),
                ),
            )
            val attachMatch = attachFingerprint.match()
            attachMatch.method.apply {
                val initIndex = attachMatch.instructionMatches[0].index
                val setPlayerIndex = attachMatch.instructionMatches[1].index
                val insns = implementation!!.instructions

                // Extract player instance register from the <init> call (registerC / startRegister).
                val initInsn = insns[initIndex]
                val playerReg = when (initInsn) {
                    is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction -> initInsn.registerC
                    is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> initInsn.startRegister
                    else -> error("Unexpected <init> instruction format: ${initInsn.opcode}")
                }
                val viewReg = (insns[setPlayerIndex] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction).registerC
                addInstructions(
                    setPlayerIndex + 1,
                    "invoke-static {v$playerReg, v$viewReg}, $MAIN_ACTIVITY_CLASS->morpheSetPlayer(Ljava/lang/Object;Ljava/lang/Object;)V",
                )
            }
            detachMethod?.addInstructions(
                0,
                "invoke-static {p0}, $MAIN_ACTIVITY_CLASS->morpheClearPlayer(Ljava/lang/Object;)V",
            )
        }

        stopMethod?.addInstructions(
            0,
            "invoke-static {p0}, $MAIN_ACTIVITY_CLASS->morpheClearPlayer(Ljava/lang/Object;)V",
        )

        releaseMethod?.addInstructions(
            0,
            "invoke-static {p0}, $MAIN_ACTIVITY_CLASS->morpheClearPlayer(Ljava/lang/Object;)V",
        )

        if (modalClass != null && modalIsOpenMethod != null) {
            val modalInit = modalClass.methods.first {
                it.name == "<init>" && it.parameterTypes == modalMatch.method.parameterTypes
            }
            val lastIdx = modalInit.implementation!!.instructions.lastIndex
            modalInit.addInstructions(
                lastIdx,
                "invoke-static {p0}, $MAIN_ACTIVITY_CLASS->morpheSetModalControls(Ljava/lang/Object;)V",
            )
        }
    }
}
