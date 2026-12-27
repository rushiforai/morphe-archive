package app.template.patches.adguard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val duration = "Lcom/adguard/android/management/protection/PauseDuration;"
private const val home = "Lcom/adguard/android/ui/fragment/HomeFragment"
private const val panel = "${home}${'$'}i;"
private const val itemTitle = "${home}${'$'}i${'$'}w${'$'}a${'$'}a;"
private const val itemClick = "${home}${'$'}i${'$'}w${'$'}a${'$'}b;"
private const val pausedPanel = "${home}${'$'}i${'$'}t;"
private const val pauseFlow = "LT0/g${'$'}h0;"
private const val timerState = "LT0/i${'$'}c${'$'}e;"
private const val foreground = "Lcom/adguard/android/service/protectionstate/ProtectionStateForegroundService;"

private fun match(owner: String, method: String, result: String, vararg args: String) = Fingerprint(
    definingClass = owner, name = method, returnType = result, parameters = args.toList()
)
private fun reference(ins: Any) = (ins as? ReferenceInstruction)?.reference.toString()

@Suppress("unused")
val indefinitePause = patch(
    name = "Indefinite pause duration",
    description = "Adds an indefinite duration to AdGuard's pause menu.",
    default = false
) {
    compatibleWith(Compatibility(name = "AdGuard", packageName = "com.adguard.android", apkFileType = ApkFileType.APK,
        appIconColor = 0x68BC71, targets = listOf(AppTarget(version = "4.16.3", minSdk = 28))))
    execute {
        val init = match(duration, "<clinit>", "V").method
        val values = init.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC && reference(it) == "$duration->${'$'}values()[$duration"
        }
        check(values >= 0)
        init.addInstructions(values + 2, """
            new-instance v1, $duration
            const-string v2, "Indefinite"
            const/4 v3, 0x3
            const/4 v4, 0x3
            const-wide/16 v5, 0x0
            invoke-direct/range {v1 .. v6}, $duration-><init>(Ljava/lang/String;IIJ)V
            const/4 v3, 0x0
            const/4 v4, 0x3
            const/4 v7, 0x4
            new-array v7, v7, [$duration
            invoke-static {v0, v3, v7, v3, v4}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V
            aput-object v1, v7, v4
            move-object v0, v7
        """.trimIndent())

        val label = match(itemTitle, "a", "V", "Lcom/adguard/mobile/multikit/common/ui/view/construct/ConstructRTI;", duration).method
        label.addInstructions(0, """
            invoke-virtual {p2}, Ljava/lang/Enum;->ordinal()I
            move-result v0
            add-int/lit8 v0, v0, -0x3
            if-nez v0, :existing
            const-string v0, "Indefinitely"
            invoke-virtual {p1, v0}, Lcom/adguard/mobile/multikit/common/ui/view/construct/ConstructRTI;->setMiddleTitle(Ljava/lang/String;)V
            return-void
            :existing
            nop
        """.trimIndent())

        val tap = match(itemClick, "a", "V", duration, "Ly4/b;").method
        tap.addInstructions(0, """
            invoke-virtual {p1}, Ljava/lang/Enum;->ordinal()I
            move-result v0
            add-int/lit8 v0, v0, -0x3
            if-nez v0, :existing
            iget-object v0, p0, $itemClick->e:${home};
            invoke-static {v0}, ${home};->K(${home};)LI2/G;
            move-result-object v0
            invoke-virtual {v0, p1}, LI2/G;->G0($duration)V
            invoke-virtual {v0}, LI2/G;->k0()V
            invoke-interface {p2}, Ly4/d;->dismiss()V
            return-void
            :existing
            nop
        """.trimIndent())

        // Leave AdGuard's own paused-state creation and existing cancellation in place.
        val pause = match(pauseFlow, "a", "V", "Lo3/i;").method
        val sum = pause.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.ADD_LONG_2ADDR }
        check(sum >= 0)
        pause.addInstructions(sum + 1, """
            iget-object v3, p0, $pauseFlow->i:$duration
            invoke-virtual {v3}, Ljava/lang/Enum;->ordinal()I
            move-result v3
            add-int/lit8 v3, v3, -0x3
            if-nez v3, :timed
            const-wide v1, 0x7fffffffffffffffL
            :timed
            nop
        """.trimIndent())
        val schedule = pause.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC && reference(it) == "LT0/g;->x(LT0/g;)LT0/c;"
        }
        check(schedule > 0 && reference(pause.implementation!!.instructions.elementAt(schedule - 1)) == "$pauseFlow->e:LT0/g;")
        pause.addInstructions(schedule - 1, """
            iget-object v0, p0, $pauseFlow->i:$duration
            invoke-virtual {v0}, Ljava/lang/Enum;->ordinal()I
            move-result v0
            add-int/lit8 v0, v0, -0x3
            if-nez v0, :timed
            return-void
            :timed
            nop
        """.trimIndent())

        val screen = match(pausedPanel, "invoke", "V", "Ljava/lang/Object;").method
        val counter = screen.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.IGET_OBJECT && reference(it) == "$pausedPanel->j:Landroid/view/View;"
        }
        check(counter >= 0)
        screen.addInstructions(counter, """
            invoke-virtual {p1}, $timerState->b()$duration
            move-result-object v8
            invoke-virtual {v8}, Ljava/lang/Enum;->ordinal()I
            move-result v8
            add-int/lit8 v8, v8, -0x3
            if-nez v8, :timed
            iget-object v8, p0, $pausedPanel->i:$panel
            invoke-static {v8}, $panel->g($panel)Landroid/widget/TextView;
            move-result-object v8
            const-string v9, "Indefinitely"
            invoke-virtual {v8, v9}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
            return-void
            :timed
            nop
        """.trimIndent())

        val notice = match(foreground, "H", "V", "LJ4/a;", "Landroid/content/Context;", "Lcom/adguard/android/service/protectionstate/c;", "Lcom/adguard/android/service/protectionstate/ProtectionStateForegroundService${'$'}b;").method
        val getDuration = notice.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL && reference(it) == "Lcom/adguard/android/service/protectionstate/c${'$'}e;->a()$duration"
        }
        check(getDuration >= 0)
        notice.addInstructions(getDuration + 2, """
            invoke-virtual {p3}, Ljava/lang/Enum;->ordinal()I
            move-result p4
            add-int/lit8 p4, p4, -0x3
            if-nez p4, :timed
            const-string p2, "Protection is paused indefinitely"
            invoke-virtual {p1, p2}, Li5/c;->h(Ljava/lang/CharSequence;)V
            return-void
            :timed
            nop
        """.trimIndent())
    }
}
