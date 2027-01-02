/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.OPEN_ISSUE_FORMS
import app.fakh.patches.shared.classesPrinting
import app.fakh.patches.shared.methodsWith
import app.fakh.patches.shared.printingStart
import app.fakh.patches.shared.register
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.instanceOf
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ISSUE_FORM = "Lapp/fakh/extension/github/IssueForm;"
private const val TEMPLATES_ACTIVITY = "Lcom/github/android/templates/IssueTemplatesActivity;"

/** Whether this is the helper `(Context, Uri, String) -> boolean` that opens an address outside the app. */
private fun MethodReference.opensAddress() =
    returnType == "Z" && parameterTypes.map(CharSequence::toString) ==
        listOf("Landroid/content/Context;", "Landroid/net/Uri;", "Ljava/lang/String;")

/** The type an instruction names, for the ones that name a type. */
private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.typeName() =
    ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

/**
 * Lets a text area of an issue form open the app's own comment sheet (toolbar, preview, attachments) on its text. The
 * sheet is given a comment subject that is not a real id, and the app's send of a comment hands the text back to the
 * form instead of posting it.
 */
private val issueFormSheetPatch = bytecodePatch {
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val sheet = "Lcom/github/android/comment/ComposeCommentBottomSheetDialog;"
        val configuration = printingStart("CommentComposerConfiguration(title=").singleOrNull()
            ?: throw PatchException("Issue forms: the comment sheet's configuration class not found")
        val subject = printingStart("NewIssueOrPullRequestComment(").singleOrNull()
            ?: throw PatchException("Issue forms: the new comment subject class not found")
        // The subject is a subclass of a subclass: the send takes the root of the family.
        var subjectBase = subject
        while (true) {
            val parent = mutableClassDefBy(subjectBase).superclass
            if (parent == null || parent == "Ljava/lang/Object;") break
            subjectBase = parent
        }

        // The sheet is made by a static method of its companion, which takes the configuration. Only signatures are
        // read, and nothing but the signature identifies the factory.
        var factory: Method? = null
        classDefForEach { classDef ->
            classDef.methods.filter {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == sheet &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(configuration)
            }.forEach { factory = it }
        }
        val make = factory ?: throw PatchException("Issue forms: the comment sheet's factory not found")

        // The send of a comment: the classes that handle this subject and take (subject base, text).
        val sends = methodsWith(instanceOf(subject)) { method, _ ->
            method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf(subjectBase, "Ljava/lang/String;")
        }
        if (sends.isEmpty()) throw PatchException("Issue forms: the app's send of a comment not found")
        sends.forEach { (classDef, method) ->
            val send = mutableClassDefBy(classDef.type).methods.first {
                it.name == method.name && it.parameterTypes == method.parameterTypes
            }
            // Registers: this, the subject and the text; the hook needs one more.
            if ((send.implementation?.registerCount ?: 0) < 4) throw PatchException("Issue forms: no free register")
            send.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1, p2 }, $ISSUE_FORM->sent(Ljava/lang/Object;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :fakh_post
                    return-void
                    :fakh_post
                    nop
                """,
            )
        }

        // Closing the sheet with back keeps the typed text as a draft in the app. onDismiss compares two strings of the
        // sheet, the text it was opened with and the text now, and shows "Saved" when they differ.
        val dismiss = mutableClassDefBy(sheet).methods.singleOrNull {
            it.name == "onDismiss" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/DialogInterface;")
        } ?: throw PatchException("Issue forms: the comment sheet's onDismiss not found")
        val texts = dismiss.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.definingClass == sheet && it.type == "Ljava/lang/String;" }.distinct()
        if (texts.size < 2) throw PatchException("Issue forms: the comment sheet's texts not found")
        if ((dismiss.implementation?.registerCount ?: 0) < 4) throw PatchException("Issue forms: no free register")
        dismiss.addInstructions(
            0,
            """
                iget-object v0, p0, $sheet->${texts[0].name}:Ljava/lang/String;
                iget-object v1, p0, $sheet->${texts[1].name}:Ljava/lang/String;
                invoke-static { p0, v0, v1 }, $ISSUE_FORM->dismissed(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)V
            """,
        )

        val form = mutableClassDefBy(ISSUE_FORM)
        fun stub(name: String) = form.methods.first { it.name == name }
        stub("sheetConfiguration").addInstructions(0, "const-class v0, $configuration\nreturn-object v0")
        stub("sheetSubject").addInstructions(0, "const-class v0, $subject\nreturn-object v0")
        stub("sheetFor").addInstructions(
            0,
            """
                check-cast p0, $configuration
                invoke-static { p0 }, ${make.definingClass}->${make.name}($configuration)$sheet
                move-result-object v0
                return-object v0
            """,
        )
    }
}

/**
 * The template row draws an icon that says it opens the browser, except for a standard or blank template. The row is
 * given the same treatment for an issue form while forms open in the app.
 */
private val issueFormIconPatch = bytecodePatch {
    dependsOn(githubSettingsPatch)

    execute {
        val form = printingStart("IssueFormLink(name=").singleOrNull()
            ?: throw PatchException("Issue forms: the form template class not found")
        val standard = printingStart("Standard(name=").singleOrNull()
            ?: throw PatchException("Issue forms: the standard template class not found")
        val blank = classesPrinting("Blank").singleOrNull()?.type
            ?: throw PatchException("Issue forms: the blank template class not found")

        // `item instanceof Standard || item instanceof Blank` guards the icon.
        fun check(method: com.android.tools.smali.dexlib2.iface.Method): Int {
            val code = method.implementation?.instructions?.toList() ?: return -1
            return code.indices.firstOrNull { i ->
                i + 3 < code.size && code[i].opcode == Opcode.INSTANCE_OF && code[i].typeName() == standard &&
                    code[i + 1].opcode == Opcode.IF_NEZ && code[i + 2].opcode == Opcode.INSTANCE_OF &&
                    code[i + 2].typeName() == blank
            } ?: -1
        }

        val (classDef, method) = methodsWith(instanceOf(standard)) { candidate, _ -> check(candidate) >= 0 }
            .singleOrNull() ?: throw PatchException("Issue forms: the template row's icon not found")
        val target = mutableClassDefBy(classDef.type).methods.first {
            it.name == method.name && it.parameterTypes == method.parameterTypes
        }
        val at = check(target)
        val test = target.instructions[at] as TwoRegisterInstruction
        val skip = (target.instructions[at + 1] as BuilderOffsetInstruction).target.location.index
        target.addInstructionsWithLabels(
            at,
            """
                instance-of v${test.registerA}, v${test.registerB}, $form
                if-eqz v${test.registerA}, :keep
                invoke-static {}, $ISSUE_FORM->opensInApp()Z
                move-result v${test.registerA}
                if-nez v${test.registerA}, :skip
                :keep
                nop
            """,
            ExternalLabel("skip", target.getInstruction(skip)),
        )
    }
}

@Suppress("unused")
val issueFormsPatch = patch(
    name = "Open issue forms in the app",
    description = "Opens an issue form (a YAML issue template) as a form in the app, instead of in the browser. " +
        "Dropdowns, inputs, text areas and checkboxes are drawn the way the web form has them, and the issue is " +
        "created when you submit.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(
        githubSettingsPatch,
        apiTokenPatch,
        issueFormIconPatch,
        issueFormSheetPatch,
        bytecodePatch {
            extendWith("extensions/extension.mpe")

            execute {
                // The template list sends a form to the browser, and closes itself right after.
                val (classDef, method) = methodsWith(string("template", StringComparisonType.EQUALS)) { _, owner ->
                    owner.type == TEMPLATES_ACTIVITY
                }.singleOrNull() ?: throw PatchException("Issue forms: the template list's click handler not found")
                val target = mutableClassDefBy(classDef.type).methods.first {
                    it.name == method.name && it.parameterTypes == method.parameterTypes
                }
                val opens = target.instructions.withIndex().filter { (_, instruction) ->
                    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.opensAddress() == true
                }.map { it.index }
                if (opens.size != 1) throw PatchException("Issue forms: expected one browser call, found ${opens.size}")
                val open = opens.single()

                val call = target.instructions[open]
                val registers = when (call) {
                    is FiveRegisterInstruction -> "{ v${call.registerC}, v${call.registerD}, v${call.registerE} }"
                    is RegisterRangeInstruction ->
                        "/range { v${call.startRegister} .. v${call.startRegister + call.registerCount - 1} }"
                    else -> throw PatchException("Issue forms: unknown browser call")
                }
                target.replaceInstruction(
                    open,
                    "invoke-static$registers, $ISSUE_FORM->open(Landroid/content/Context;Landroid/net/Uri;" +
                        "Ljava/lang/String;)Z",
                )

                // The form lives in a dialog of this screen, which closes it itself when the form is done.
                val close = target.instructions.withIndex().drop(open + 1).firstOrNull { (_, instruction) ->
                    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                        ?.let { it.name == "finish" && it.parameterTypes.isEmpty() } == true
                }?.index ?: throw PatchException("Issue forms: the screen's finish call not found")
                target.replaceInstruction(close, "nop")
            }
        },
    )

    execute {
        register(OPEN_ISSUE_FORMS)
    }
}
