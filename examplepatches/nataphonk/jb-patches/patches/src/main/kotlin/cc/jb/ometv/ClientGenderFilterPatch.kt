package cc.jb.ometv

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private object MainCreate : Fingerprint(
    definingClass = "Lcom/omegle/tv/VideoChatActivity;", name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"), returnType = "V"
)
private object SettingsCreate : Fingerprint(
    definingClass = "Lcom/ometv/shared/features/settings/SettingsActivity;", name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"), returnType = "V"
)
private object MatchReceived : Fingerprint(
    definingClass = "Lz00;", name = "invoke", parameters = emptyList(),
    returnType = "Ljava/lang/Object;"
)
private object SettingsColumn : Fingerprint(
    definingClass = "Lm66;", name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;"
)

@Suppress("unused")
val clientGenderFilterPatch = patch(
    name = "Client-side gender filter",
    description = "Add All, Female and Male choices and optional skip toasts to Settings. " +
        "Automatically skip using reported gender through the normal Next path; " +
        "stop on unknown metadata. Does not provide server-side filtering.",
    default = true
) {
    compatibleWith(Compatibility(
        name = "OmeTV", packageName = "omegle.tv", apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF6C00,
        targets = listOf(AppTarget(version = "605120", minSdk = 32,
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 605120)))
    ))
    extendWith("extensions/extension.mpe")
    execute {
        val match = MatchReceived.method
        val instructions = match.implementation!!.instructions.toList()
        val genderField = instructions.indices.filter {
            (instructions[it] as? ReferenceInstruction)?.reference?.toString() == "Lob0;->b:I"
        }.single()
        val fieldWrite = instructions[genderField] as TwoRegisterInstruction
        check(fieldWrite.registerA == 3 && fieldWrite.registerB == 2)
        check((instructions[genderField - 2] as FiveRegisterInstruction).registerC == 8)
        check(match.implementation!!.registerCount >= 9)
        // This exact build stores getGender() in v3 and the session in v1.
        check((instructions[genderField - 2] as ReferenceInstruction).reference.toString() ==
            "Lcom/chat/api/domain/model/videochat/BeginDialog;->getGender()I")
        val continueAt = instructions[genderField + 1]
        match.addInstructions(genderField + 1, """
            invoke-virtual {v8}, Lcom/chat/api/domain/model/videochat/BeginDialog;->getPairId()J
            move-result-wide v4
            invoke-static {v3, v4, v5}, Lcc/jb/ometv/Filter;->decide(IJ)I
            move-result v2
            if-eqz v2, :accept_match
            const/4 v3, 0x3
            if-eq v2, v3, :consumed
            const/4 v3, 0x2
            if-eq v2, v3, :unknown
            invoke-virtual {v1}, Lis1;->b()V
            goto :consumed
            :unknown
            invoke-virtual {v1}, Lis1;->d()V
            :consumed
            sget-object v0, Lz77;->a:Lz77;
            return-object v0
        """, ExternalLabel("accept_match", continueAt))

        MainCreate.method.addInstructions(0, """
            invoke-static/range {p0 .. p0}, Lcc/jb/ometv/Filter;->initialize(Landroid/content/Context;)V
        """)
        val settings = SettingsCreate.method
        check((settings.implementation!!.instructions.first() as ReferenceInstruction)
            .reference.toString().endsWith("->x(Landroid/os/Bundle;)V"))
        settings.addInstructions(1, """
            invoke-static/range {p0 .. p0}, Lcc/jb/ometv/Filter;->initialize(Landroid/content/Context;)V
        """)
        val column = SettingsColumn.method
        val row = "Lc53;->e(Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/String;ZLdn2;IILj94;Lix0;II)V"
        val rowInstructions = column.implementation!!.instructions.toList()
        val firstRow = rowInstructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString() == row
        }
        check(firstRow >= 0 && column.implementation!!.registerCount >= 18)
        val rowRange = rowInstructions[firstRow] as RegisterRangeInstruction
        check(rowRange.startRegister == 7 && rowRange.registerCount == 11)
        column.addInstructions(firstRow + 1, """
            const-string v7, "Client-side filters"
            const/4 v8, 0x0
            const/4 v9, 0x0
            const/4 v10, 0x0
            new-instance v11, LSettingsClick;
            invoke-direct {v11}, LSettingsClick;-><init>()V
            const/4 v12, 0x0
            const/4 v13, 0x1
            const/4 v14, 0x0
            const/high16 v16, 0x1b0000
            const/16 v17, 0x88
            invoke-static/range {v7 .. v17}, $row
        """)
    }
}
