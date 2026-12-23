package sofabaton.account

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountFreeTest {
    private fun fixture(name: String, parameter: String, registers: Int, code: String) = ImmutableMethod(
        "LSynthetic;", name, listOf(ImmutableMethodParameter(parameter, null, null)), "V", 0,
        emptySet(), emptySet(), MutableMethodImplementation(registers),
    ).toMutable().apply { addInstructions(0, code) }

    private fun welcome(code: String = """
        const-string p1, "Altas WelcomeActivity initData "
        invoke-static {p1}, LSynthetic;->log(Ljava/lang/String;)V
        return-void
    """) = fixture("initData", "Landroid/os/Bundle;", 6, code)

    private val wipeBlock = """
        invoke-static {p0, v11, v10}, Lwww/thl/com/utils/DataHelper;->setStringSF(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
        invoke-static {p0, v9, v10}, Lwww/thl/com/utils/DataHelper;->setStringSF(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
        invoke-static {p0, v8, v10}, Lwww/thl/com/utils/DataHelper;->setStringSF(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
        invoke-static {p0, v7, v10}, Lwww/thl/com/utils/DataHelper;->setStringSF(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
        invoke-static {p0, v6, v10}, Lwww/thl/com/utils/DataHelper;->setStringSF(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
        invoke-static {p0, v5, v10}, Lwww/thl/com/utils/DataHelper;->setStringSF(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
        invoke-static {p0, v4, v3}, Lwww/thl/com/utils/DataHelper;->setIntergerSF(Landroid/content/Context;Ljava/lang/String;I)V
        new-instance p1, Landroid/content/Intent;
        invoke-direct {p1}, Landroid/content/Intent;-><init>()V
        invoke-virtual {p1, v2}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;
        invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
        move-result-object v0
        invoke-virtual {p1, v0}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;
        invoke-virtual {p0, p1}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
        return-void
    """

    // Only referenced labels survive into the method IR, exactly like branch targets in
    // the stock DEX: the re-setup arm's label is the packed-switch edge.
    private fun error(first: String = wipeBlock, second: String = wipeBlock, edge: String = "if-eqz v0, :pswitch_1") =
        fixture("error", "I", 15, """
            iget v0, p0, LSynthetic;->OooO00o:I
            const-string v1, "rainmaker://www.romateck.com.u1/success"
            const-string v2, "android.intent.action.VIEW"
            const/4 v3, 0x0
            const-string v10, ""
            $edge
            check-cast p0, Lwww/romateck/com/x/ui/activity/net/SetupHubTwoActivity;
            sget p1, Lwww/romateck/com/x/ui/activity/net/SetupHubTwoActivity;->OooO0Oo:I
            $first
            :pswitch_1
            check-cast p0, Lwww/romateck/com/x/ui/activity/net/NetTipActivity;
            sget p1, Lwww/romateck/com/x/ui/activity/net/NetTipActivity;->OooO0OO:I
            $second
        """)

    private fun errorWithStrayEdge() = fixture("error", "I", 15, """
        iget v0, p0, LSynthetic;->OooO00o:I
        const-string v1, "rainmaker://www.romateck.com.u1/success"
        const-string v2, "android.intent.action.VIEW"
        const/4 v3, 0x0
        const-string v10, ""
        if-eqz v0, :stray
        if-eqz v0, :pswitch_1
        check-cast p0, Lwww/romateck/com/x/ui/activity/net/SetupHubTwoActivity;
        sget p1, Lwww/romateck/com/x/ui/activity/net/SetupHubTwoActivity;->OooO0Oo:I
        :stray
        $wipeBlock
        :pswitch_1
        check-cast p0, Lwww/romateck/com/x/ui/activity/net/NetTipActivity;
        sget p1, Lwww/romateck/com/x/ui/activity/net/NetTipActivity;->OooO0OO:I
        $wipeBlock
    """)

    private fun MutableMethod.sites(reference: String) = instructions.indices.filter {
        (instructions[it] as? ReferenceInstruction)?.reference.toString().contains(reference)
    }

    @Test fun seedsOnlyAnEmptySessionAtMethodEntry() {
        val method = welcome()
        method.seedLocalSession()
        method.apply {
            assertEquals("esp_email", (instructions[0] as ReferenceInstruction).reference.toString())
            assertEquals(2, sites("->setStringSF(").size)
            assertEquals(1, sites("->getStringSF(").size)
            val branch = instructions.indices.single { instructions[it].opcode == Opcode.IF_EQZ }
            val target = (instructions[branch] as BuilderOffsetInstruction).target.location.index
            assertEquals("Altas WelcomeActivity initData ",
                (instructions[target] as ReferenceInstruction).reference.toString())
            assertEquals(2, sites("owner@x2.local").size + sites("x2-local-owner").size)
        }
    }

    @Test fun rejectsAChangedWelcomeEntry() {
        for (bad in listOf(
            welcome("const-string p1, \"Altas changed \"\nreturn-void"),
            welcome(":entry\nconst-string p1, \"Altas WelcomeActivity initData \"\nif-eqz v0, :entry\nreturn-void"),
            fixture("initData", "Landroid/os/Bundle;", 7,
                "const-string p1, \"Altas WelcomeActivity initData \"\nreturn-void"),
        )) {
            assertThrows(PatchException::class.java) { bad.seedLocalSession() }
        }
    }

    @Test fun replacesBothWipeArmsAndKeepsTheSwitchTarget() {
        val method = error()
        method.continueSetupOffline()
        method.apply {
            assertEquals(2, sites("NetHubActivity;").size)
            assertEquals(2, sites("Ls00;->OooO0OO(").size)
            assertEquals(1, sites("Ls00;->OooO0o0:I").size)
            assertEquals(0, sites("->setStringSF(").size)
            assertEquals(0, sites("->setIntergerSF(").size)
            assertEquals(0, sites("->startActivity(").size)
            assertEquals(2, sites("->OooO0Oo:I").size + sites("->OooO0OO:I").size)
            val casts = instructions.indices.filter {
                instructions[it].opcode == Opcode.CHECK_CAST &&
                    (instructions[it] as? ReferenceInstruction)?.reference.toString() ==
                        "Lwww/romateck/com/x/ui/activity/net/NetTipActivity;"
            }
            assertEquals(1, casts.size)
            assertTrue(instructions[casts.single()].location.labels.isNotEmpty())
            val marker = instructions.indices.single {
                instructions[it].opcode == Opcode.CONST_16 &&
                    (instructions[it] as? OneRegisterInstruction)?.registerA == 2
            }
            assertEquals("Ls00;->OooO0o0:I",
                (instructions[marker + 1] as ReferenceInstruction).reference.toString())
        }
    }

    @Test fun rejectsStructuralDriftInTheErrorArms() {
        // Duplicate cast candidate.
        assertThrows(PatchException::class.java) {
            fixture("error", "I", 15, """
                check-cast p0, Lwww/romateck/com/x/ui/activity/net/SetupHubTwoActivity;
                check-cast p0, Lwww/romateck/com/x/ui/activity/net/SetupHubTwoActivity;
                return-void
            """).continueSetupOffline()
        }
        // The re-setup arm lost its switch-target label.
        assertThrows(PatchException::class.java) { error(edge = "").continueSetupOffline() }
        // An inbound edge into the removed block would dangle.
        assertThrows(PatchException::class.java) { errorWithStrayEdge().continueSetupOffline() }
        // The stock block changed shape.
        assertThrows(PatchException::class.java) {
            error(first = wipeBlock.replace("setIntergerSF", "setStringSF")).continueSetupOffline()
        }
    }
}
