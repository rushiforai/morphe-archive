package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// `ShareView.O7()` rebuilds the flat row list of the in-app share / forward sheet (section header rows are
// ContactProfiles with M1 set, divider rows have uid "-8", the shortcut strip "-11"), then hands a copy to
// the adapter: `adapter.d = new ArrayList(this.C2)`. The hook runs right before that copy, so the added
// Pinned section reaches the list like any other section.
// Evidence: analysis/zalo-26.11.01/notes/issue-85-spec.md, ShareView.O7 (Zalo 26.11.01).
private object ShareSheetRowsFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/zviews/share/ShareView;",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        // Row uids of the shortcut strip, the divider and the "show more" rows of each section.
        string("-11"),
        string("-12"),
        string("-8"),
        string("-4"),
        string("-5"),
        string("-6"),
        string("-7"),
        newInstance("Ljava/util/ArrayList;"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "<init>", parameters = listOf("Ljava/util/Collection;"),
            location = MatchAfterImmediately()),
    ),
)

@Suppress("unused")
val shareSheetPinnedChatsPatch = patch(
    name = "Share sheet pinned chats",
    description = "Adds a Pinned section at the top of the share and forward sheet with your pinned chats " +
        "(Zalo's own pins plus chats you pin by hand). Adds a Pin to share sheet switch to chat info.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.11.01")),
    ))

    dependsOn(chatInfoRowsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.SHARE_SHEET_PINNED_CHATS)
        check(ShareSheetRowsFingerprint.matchAll(1..1).size == 1)

        val rows = ShareSheetRowsFingerprint.method
        val matches = ShareSheetRowsFingerprint.instructionMatches
        val create = matches[matches.size - 2]
        val copy = matches[matches.size - 1].instruction as FiveRegisterInstruction
        // `new-instance vN, ArrayList; invoke-direct {vN, vSource}, ArrayList.<init>(Collection)`.
        val copyRegister = (create.instruction as OneRegisterInstruction).registerA
        val sourceRegister = copy.registerD
        check(copy.registerCount == 2 && copy.registerC == copyRegister && copyRegister != sourceRegister) {
            "ShareView row list copy changed"
        }
        // The new-instance register is overwritten right here, so it holds `this` for the call; `this` is the
        // last parameter register (p0) and may be out of reach of a 4-bit operand, hence the /from16 move.
        check(copyRegister < 16 && sourceRegister < 16)
        rows.addInstructions(create.index, """
            move-object/from16 v$copyRegister, p0
            invoke-static {v$copyRegister, v$sourceRegister}, $SHARE_SHEET_PINNED->addSection(Ljava/lang/Object;Ljava/util/ArrayList;)V
        """.trimIndent())
        registerHooks(PatchId.SHARE_SHEET_PINNED_CHATS, rows)

        // "Pin to share sheet" switch in the conversation's ChatInfo list (shared rows hook).
        registerChatInfoRowFeature(PatchId.SHARE_SHEET_PINNED_CHATS, PINNED_CHAT_ROW)
    }
}
