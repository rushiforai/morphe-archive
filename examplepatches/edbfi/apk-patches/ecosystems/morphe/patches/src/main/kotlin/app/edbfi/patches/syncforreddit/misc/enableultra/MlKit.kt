// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.enableultra

import app.edbfi.behaviour.syncforreddit.ultra.MlKitSheetsCall
import app.edbfi.behaviour.syncforreddit.ultra.TranslationCredit
import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.addToClass
import app.edbfi.patches.shared.callee
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.isCallTo
import app.edbfi.patches.shared.localRegisters
import app.edbfi.patches.shared.newMethod
import app.edbfi.patches.shared.one
import app.edbfi.patches.shared.parameterList
import app.edbfi.patches.shared.prototype
import app.edbfi.patches.shared.remove
import app.edbfi.patches.shared.replaceBody
import app.edbfi.patches.shared.rewriteStrings
import app.edbfi.patches.shared.smali
import app.edbfi.patches.shared.string
import app.edbfi.patches.syncforreddit.SourceStringsFingerprint
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val EXTRACT_TEXT_SOURCE = "ExtractTextAsyncAlertDialogBottomSheet.java"
private const val TRANSLATE_SOURCE = "TranslateAsyncAlertDialogBottomSheet.java"
private const val TRANSLATE_ALL_SOURCE = "TranslateAllAsyncAlertDialogBottomSheet.java"
private const val ML_KIT = "$EXTENSION/MlKit;"

private const val STRING = "Ljava/lang/String;"
private const val EXCEPTION = "Ljava/lang/Exception;"
private const val CONTENT_VALUES = "[Landroid/content/ContentValues;"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"

private const val UNDETECTED = "Could not detect language"
private const val DETECTION_FAILED = "Error detecting language"
private const val TRANSLATED_ALL = "Translation complete"
private const val EXTRACTION_FAILED = "Error extracting text"
private const val NO_TEXT = "No text found"

private const val ON_SUCCESS = "Lcom/google/android/gms/tasks/OnSuccessListener;"
private const val FRAGMENT = "Landroidx/fragment/app/Fragment;"

/**
 * Translate and Extract text run Google's ML Kit on the device; detecting a language and recognizing text need Google
 * Play services. These edits keep Sync's own code and fix where it fails without them, or late:
 * - Translations end in plain "Translated by Google": Sync's badge was an image on its server.
 * - A failed language detection names its cause and opens Sync's "Translate from" picker, as Sync does when it
 *   detects no language, instead of ending in "Error detecting language". Neither happens once the sheet is gone.
 * - A translation that finishes after its sheet closed, or was recreated on rotation, is saved without closing the
 *   sheet, which crashed the app.
 * - Translate all ends with "Translation complete" only when it translated something, else with why it didn't.
 * - Extract text names why recognition failed, closes with "Error extracting text" when the image fails to load
 *   instead of spinning, and drops an image or result that arrives after its sheet closed or was recreated on rotation,
 *   which crashed the app. It closes once the sheet has settled, which an image held in memory doesn't wait for.
 * Reseam's `MlKitEdits.kt` makes the same changes: change both.
 */
internal fun mlKitEdits(): List<Edit> {
    checkMlKitApi()
    val isLive = SheetIsLiveFingerprint.matchSingle().originalMethod
    val view = FragmentViewFingerprint.matchSingle().originalMethod
    val fillIsLive = fillStandIn(
        "$ML_KIT->isLive(Ljava/lang/Object;)Z",
        locals = 0,
        """
            check-cast p0, ${isLive.definingClass}
            invoke-virtual { p0 }, ${isLive.smali()}
            move-result p0
            return p0
        """,
    )
    return plainAttribution() + fillIsLive + languageDetectionEdits(isLive, view) + saveTranslationEdits(isLive) +
        translateAllEdit() + extractTextEdits(isLive, view)
}

private fun checkMlKitApi() = MlKitSheetsCall.ALL.forEach { call ->
    val method = classDefByOrNull(call.owner)?.methods?.singleOrNull {
        it.name == call.name && it.prototype == call.prototype
    }
    if (method == null || !AccessFlags.PUBLIC.isSet(method.accessFlags) || AccessFlags.STATIC.isSet(method.accessFlags) != call.isStatic) {
        throw PatchException("Expected $call for the runtime's MlKitSheets")
    }
}

/** Ends a translation with plain "Translated by Google", in TranslationHelper's comment and post formats. */
private fun plainAttribution(): List<Edit> {
    val formats = TranslationAttributionFingerprint.matchAllOrNull().orEmpty().map { it.method }
    if (formats.size != 2) throw PatchException("Expected the comment and post translation formats, found ${formats.size}")
    return formats.map { method ->
        method.rewriteStrings { if (it == TranslationCredit.LINK) TranslationCredit.TEXT else null }.expect(1, "translation badges in ${method.name}")
    }
}

/**
 * Translate's language detection: its success listener's branch for no detected language shows "Could not detect
 * language", opens the "Translate from" picker and closes the sheet. A failed detection now does the same through the
 * extension, which names the cause and runs that branch once the sheet has settled, on a listener without text, for
 * which the branch skips its own message: Sync only detects a language for text, so its own listeners always have some.
 * The branch does nothing once its sheet is no longer live: dismissed, or recreated by a rotation.
 */
private fun languageDetectionEdits(
    isLive: MethodReference,
    view: MethodReference,
): List<Edit> {
    val detected = SourceStringsFingerprint(TRANSLATE_SOURCE, "und", UNDETECTED).matchSingle().method
    val failed = SourceStringsFingerprint(TRANSLATE_SOURCE, DETECTION_FAILED).matchSingle().method
    if (!detected.isInstance(STRING) || !AccessFlags.PUBLIC.isSet(detected.accessFlags) || !failed.isInstance(EXCEPTION)) {
        throw PatchException("Unexpected language detection listeners ${detected.definingClass}->${detected.name}, ${failed.definingClass}->${failed.name}")
    }
    val (notice, register) = toastOf(detected, UNDETECTED)
    val picker = detected.instructions.getOrNull(notice + 2)
    if (picker?.opcode != Opcode.CONST_CLASS || (picker as OneRegisterInstruction).registerA != register) {
        throw PatchException("${detected.definingClass}->${detected.name} doesn't open the language picker after \"$UNDETECTED\"")
    }
    val listener = detected.definingClass
    if (classDefByOrNull(listener)?.interfaces?.contains(ON_SUCCESS) != true) throw PatchException("$listener isn't a $ON_SUCCESS")
    val text = instanceField(listener) { it.type == STRING }
    val sheetField = instanceField(failed.definingClass) { true }
    val sheet = sheetField.type
    val listenerSheet = instanceField(listener) { it.type == sheet }
    requireSheet(sheet, isLive)
    val constructors = classDefByOrNull(listener)!!.methods.filter { it.name == "<init>" && it.parameterList == sheet + STRING }
    val init = constructors.singleOrNull() ?: throw PatchException("$listener has no constructor taking the sheet and the text")
    if (FRAGMENT !in superclasses(sheet)) throw PatchException("$sheet isn't a fragment")

    return listOf(
        detected.insert(
            notice,
            """
                iget-object v$register, p0, ${listenerSheet.smali()}
                invoke-virtual { v$register }, ${isLive.smali()}
                move-result v$register
                if-nez v$register, :live
                return-void
                :live
                iget-object v$register, p0, ${text.smali()}
                invoke-virtual { v$register }, Ljava/lang/String;->isEmpty()Z
                move-result v$register
                if-nez v$register, :picker
            """,
            locals = 0,
            "picker" to notice + 2,
        ),
        failed.replaceBody(
            """
                iget-object v0, p0, ${sheetField.smali()}
                invoke-virtual { v0 }, ${view.smali()}
                move-result-object v1
                new-instance v2, $listener
                const-string v3, ""
                invoke-direct { v2, v0, v3 }, ${init.smali()}
                invoke-static { v0, v1, v2, p1 }, $ML_KIT->languageDetectionFailed(Ljava/lang/Object;Landroid/view/View;$ON_SUCCESS$EXCEPTION)V
                return-void
            """,
            locals = 4,
        ),
    )
}

/**
 * Translate saves a comment's or a post's translation, then closes its sheet. A translation can finish after the sheet
 * was closed or recreated on rotation, when closing it crashed: it is still saved, and only a live sheet is closed.
 */
private fun saveTranslationEdits(isLive: MethodReference): List<Edit> = listOf(
    "body_raw" to "body_processed",
    "selftext_raw" to "selftext_processed",
).map { (raw, processed) ->
    val save = SourceStringsFingerprint(TRANSLATE_SOURCE, raw, processed).matchSingle().method
    requireSheet(save.definingClass, isLive)
    val code = save.instructions
    val close = code.getOrNull(code.size - 2)
    if (AccessFlags.STATIC.isSet(save.accessFlags) || code.last().opcode != Opcode.RETURN_VOID || code.count { it.opcode == Opcode.RETURN_VOID } != 1 ||
        close?.opcode != Opcode.INVOKE_VIRTUAL || (close as FiveRegisterInstruction).registerCount != 1 ||
        close.registerC != save.localRegisters() ||
        close.getReference<MethodReference>()?.let { it.prototype == "()V" && it.definingClass in superclasses(save.definingClass) } != true
    ) {
        throw PatchException("${save.definingClass}->${save.name} doesn't end by closing its sheet")
    }
    save.insert(
        code.lastIndex - 1,
        """
            invoke-virtual { p0 }, ${isLive.smali()}
            move-result v0
            if-eqz v0, :gone
        """,
        locals = 1,
        "gone" to code.lastIndex,
    )
}

/** Makes Translate all's closing message, "Translation complete", say whether it translated anything. */
private fun translateAllEdit(): Edit {
    val finish = SourceStringsFingerprint(TRANSLATE_ALL_SOURCE, TRANSLATED_ALL, "ERROR: (").matchSingle().method
    if (AccessFlags.STATIC.isSet(finish.accessFlags)) throw PatchException("Translate all's ${finish.name} is static")
    val (notice, register) = toastOf(finish, TRANSLATED_ALL)
    val results = instanceField(finish.definingClass) { it.type == CONTENT_VALUES }
    // The code replaces the literal, but more than one instruction can't: it goes in after it, then the literal goes, and
    // a branch to the literal lands on the code.
    val message = finish.insert(
        notice + 1,
        """
            iget-object v$register, p0, ${results.smali()}
            invoke-static { v$register }, $ML_KIT->translateAllFinished($CONTENT_VALUES)$STRING
            move-result-object v$register
        """,
    )
    val literal = finish.remove(notice)
    return Edit {
        message.apply()
        literal.apply()
    }
}

/**
 * Extract text's sheet loads the image with Glide into a target that only handles success, recognizes its text and
 * shows it, or closes with a message. A result now does nothing once the sheet is no longer live: dismissed, or
 * recreated by a rotation, when closing it crashed. Every close, on a failure or no text found, goes through the
 * extension, which waits until the sheet has settled: an image Glide holds in memory is recognized while the sheet still
 * slides in, when closing it left it spinning.
 */
private fun extractTextEdits(
    isLive: MethodReference,
    view: MethodReference,
): List<Edit> {
    val failed = SourceStringsFingerprint(EXTRACT_TEXT_SOURCE, EXTRACTION_FAILED).matchSingle().method
    val succeeded = SourceStringsFingerprint(EXTRACT_TEXT_SOURCE, NO_TEXT).matchSingle().method
    val recognize = RecognizeBitmapFingerprint.matchSingle().method
    val sheet = recognize.definingClass
    requireSheet(sheet, isLive)
    if (FRAGMENT !in superclasses(sheet)) throw PatchException("$sheet isn't a fragment")
    if (!failed.isInstance(EXCEPTION) || !succeeded.isInstance("Lcom/google/mlkit/vision/text/Text;")) {
        throw PatchException("Unexpected text recognition listeners ${failed.definingClass}->${failed.name}, ${succeeded.definingClass}->${succeeded.name}")
    }
    val failedSheet = instanceField(failed.definingClass) { it.type == sheet }
    val succeededSheet = instanceField(succeeded.definingClass) { it.type == sheet }

    // Both listeners close the sheet with `close(sheet, message)`, its static accessor to its private close.
    val accessor = listOf(failed, succeeded).map { listener ->
        listener.callee("close of $sheet", Opcode.INVOKE_STATIC) { it.definingClass == sheet && it.prototype == "($sheet$STRING)V" }
    }.distinct().one("close of $sheet for a failure and for no text")
    val (close, toast, dismiss) = closeCalls(sheet, accessor)

    // The Glide target the sheet loads its image into: the one class it creates that extends Glide's BaseTarget.
    val loadFailed = GlideLoadFailedFingerprint.matchSingle().originalMethod
    val targets = classDefByOrNull(sheet)!!.methods.flatMap { method ->
        (method.implementation?.instructions?.toList() ?: emptyList()).filter { it.opcode == Opcode.NEW_INSTANCE }
            .mapNotNull { it.getReference<TypeReference>()?.type }
    }.distinct().filter { superclasses(it).contains(loadFailed.definingClass) }
    val target = targets.singleOrNull() ?: throw PatchException("Expected one Glide target in $sheet, found $targets")
    val overrides = superclasses(target).takeWhile { it != loadFailed.definingClass }.filter { type ->
        classDefByOrNull(type)?.methods?.any { it.name == loadFailed.name && it.parameterList == DRAWABLE } == true
    }
    if (overrides.isNotEmpty()) throw PatchException("Glide's load failure is already handled in $overrides")
    val targetSheet = instanceField(target) { it.type == sheet }

    return listOf(
        fillStandIn(
            "$ML_KIT->closeSheet(Ljava/lang/Object;$STRING)V",
            locals = 0,
            """
                check-cast p0, ${dismiss.definingClass}
                invoke-static { p1 }, ${toast.smali()}
                invoke-virtual { p0 }, ${dismiss.smali()}
                return-void
            """,
        ),
        // Glide hands over an image it holds in memory at once, while the sheet makes its view and before its dialog
        // shows, so the sheet only needs a view: it has none once dismissed or recreated by a rotation.
        recognize.insert(
            0,
            """
                invoke-virtual { p0 }, ${view.smali()}
                move-result-object v0
                if-nez v0, :original
                return-void
            """,
            locals = 1,
        ),
        // Nothing happens once the sheet is no longer live.
        succeeded.insert(
            0,
            """
                iget-object v0, p0, ${succeededSheet.smali()}
                invoke-virtual { v0 }, ${isLive.smali()}
                move-result v0
                if-nez v0, :original
                return-void
            """,
            locals = 1,
        ),
        close.replaceBody(
            """
                invoke-virtual { p0 }, ${view.smali()}
                move-result-object v0
                invoke-static { p0, v0, p1 }, $ML_KIT->closeExtractText(Ljava/lang/Object;Landroid/view/View;$STRING)V
                return-void
            """,
            locals = 1,
        ),
        failed.replaceBody(
            """
                iget-object v0, p0, ${failedSheet.smali()}
                invoke-static { p1 }, $ML_KIT->textRecognitionFailed($EXCEPTION)$STRING
                move-result-object v1
                invoke-static { v0, v1 }, ${accessor.smali()}
                return-void
            """,
            locals = 2,
        ),
        newMethod(
            target,
            loadFailed.name,
            listOf(DRAWABLE),
            "V",
            AccessFlags.PUBLIC.value,
            locals = 2,
            """
                iget-object v0, p0, ${targetSheet.smali()}
                const-string v1, "$EXTRACTION_FAILED"
                invoke-static { v0, v1 }, ${accessor.smali()}
                return-void
            """,
        ).addToClass(),
    )
}

/**
 * The private close of Extract text's [sheet], behind its static [accessor], and the two calls that are all it does: a
 * public static toast of the message, then the sheet's public dismiss. The extension makes both itself once the sheet has
 * settled.
 */
private fun closeCalls(
    sheet: String,
    accessor: MethodReference,
): Triple<MutableMethod, MethodReference, MethodReference> {
    fun method(reference: MethodReference?) = classDefByOrNull(reference?.definingClass ?: "")?.methods?.singleOrNull { isCallTo(reference, it) }
    fun isPublic(
        reference: MethodReference,
        static: Boolean,
    ): Boolean {
        val flags = method(reference)?.accessFlags ?: return false
        return AccessFlags.PUBLIC.isSet(classDefByOrNull(reference.definingClass)!!.accessFlags) && AccessFlags.PUBLIC.isSet(flags) && AccessFlags.STATIC.isSet(flags) == static
    }
    val reach = method(accessor)?.implementation?.instructions?.toList().orEmpty()
    val close = method(reach.firstOrNull()?.takeIf { it.opcode == Opcode.INVOKE_DIRECT && reach.size == 2 }?.getReference<MethodReference>())
    val code = close?.implementation?.instructions?.toList().orEmpty()
    val toast = code.getOrNull(0)?.getReference<MethodReference>()
    val dismiss = code.getOrNull(1)?.getReference<MethodReference>()
    if (close?.definingClass != sheet || code.map { it.opcode } != listOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID) ||
        toast?.prototype != "($STRING)V" || !isPublic(toast, static = true) ||
        dismiss?.prototype != "()V" || !isPublic(dismiss, static = false) || dismiss.definingClass !in superclasses(sheet)
    ) {
        throw PatchException("$sheet doesn't close with a public toast and dismiss through ${accessor.name}")
    }
    return Triple(close.getMutableMethod(), toast, dismiss)
}

/** The `const-string` of [literal] in [method] and its register, which the next instruction passes to a toast. */
private fun toastOf(
    method: MutableMethod,
    literal: String,
): Pair<Int, Int> {
    val code = method.instructions
    val notice = code.indices.filter { code[it].string == literal }.one("\"$literal\" in ${method.definingClass}->${method.name}")
    val register = (code[notice] as OneRegisterInstruction).registerA
    val call = code.getOrNull(notice + 1)
    val toast = call?.getReference<MethodReference>()
    if (call?.opcode != Opcode.INVOKE_STATIC || (call as FiveRegisterInstruction).registerCount != 1 || call.registerC != register ||
        toast?.prototype != "($STRING)V"
    ) {
        throw PatchException("${method.definingClass}->${method.name} doesn't show \"$literal\" as expected")
    }
    return notice to register
}

/** The one instance field of [type] that [matches]. */
private fun instanceField(
    type: String,
    matches: (Field) -> Boolean,
): Field {
    val fields = (classDefByOrNull(type)?.fields?.toList() ?: emptyList()).filter { !AccessFlags.STATIC.isSet(it.accessFlags) && matches(it) }
    return fields.one("such field in $type")
}

/** [type] and its superclasses, nearest first, as far as the app holds them. */
private fun superclasses(type: String): List<String> = generateSequence(type) { classDefByOrNull(it)?.superclass }.toList()

/** Checks that [sheet] is a Sync sheet, whose [isLive] the edits call. */
private fun requireSheet(
    sheet: String,
    isLive: MethodReference,
) {
    if (isLive.definingClass !in superclasses(sheet)) throw PatchException("$sheet doesn't extend ${isLive.definingClass}")
}

/** Whether [this] is an instance method taking a [parameter] and returning void. */
private fun Method.isInstance(parameter: String) = !AccessFlags.STATIC.isSet(accessFlags) && prototype == "($parameter)V"
