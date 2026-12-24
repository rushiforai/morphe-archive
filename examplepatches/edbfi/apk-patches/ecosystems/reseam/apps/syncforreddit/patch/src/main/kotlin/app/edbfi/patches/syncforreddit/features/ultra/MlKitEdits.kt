// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.behaviour.syncforreddit.ultra.MlKitSheetsCall
import app.edbfi.behaviour.syncforreddit.ultra.TranslationCredit
import app.edbfi.extension.syncforreddit.bindings.MlKit
import app.reseam.patch.BytecodeScope
import app.reseam.patch.MethodTarget
import app.reseam.patch.PatchRuntime
import app.reseam.patch.Type
import app.reseam.patch.addMethod
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.isSet
import app.reseam.patch.dex.opcode
import app.reseam.patch.fieldOfType
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methods
import app.reseam.patch.points
import app.reseam.patch.replace
import app.reseam.patch.skipWhen

private const val TRANSLATE_SOURCE = "TranslateAsyncAlertDialogBottomSheet.java"
private const val VIEW = "android.view.View"
private const val FRAGMENT = "androidx.fragment.app.Fragment"
private const val SHEET_BASE = "com.google.android.material.bottomsheet.BottomSheetDialogFragment"
private const val EXCEPTION = "java.lang.Exception"
private const val CONTENT_VALUES_ARRAY = "[Landroid/content/ContentValues;"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val ON_SUCCESS = "Lcom/google/android/gms/tasks/OnSuccessListener;"
private const val UNDETECTED = "Could not detect language"
private const val EXTRACTION_FAILED = "Error extracting text"
private const val NO_TEXT = "No text found"

/**
 * `CustomBottomSheetDialogFragment.isLive()`, renamed by R8: whether the sheet's dialog shows and it has an activity.
 * Every Sync sheet extends that class; nothing else of it asks whether a dialog shows.
 */
private val isLive = methods("Check that a Sync sheet is live") {
    flags(AccessFlags.PUBLIC)
    params()
    returns(Type.Boolean)
    calls {
        owner("android.app.Dialog")
        name("isShowing")
    }
    custom { classDef.sourceFile == "CustomBottomSheetDialogFragment.java" }
}.single()

private val single = klass("Translate's sheet") { strings("translate_post", "override_language", "Already translated") }
private val bulk = klass("Translate all's sheet") { strings("Translation complete", "Translating pos: ", "No string") }
private val resultSheet = klass("Extract text's sheet") { strings("Extracted text", "Copy text") }

/**
 * Translate and Extract text run Google's ML Kit on the device; detecting a language and recognizing text need Google
 * Play services. These edits keep Sync's own code and fix where it fails without them, or late:
 * - Translations end in plain "Translated by Google": Sync's badge was an image on its server.
 * - A failed language detection names its cause and opens Sync's "Translate from" picker, as Sync does when it
 *   detects no language, instead of ending in "Error detecting language". Neither happens once the sheet is gone.
 * - A translation that finishes after its sheet closed, or was recreated on rotation, is saved without closing it,
 *   which crashed.
 * - Translate all ends with "Translation complete" only when it translated something, else with why it didn't.
 * - Extract text names why recognition failed, closes with "Error extracting text" when the image fails to load
 *   instead of spinning, and drops an image or result that arrives after its sheet closed or was recreated on rotation,
 *   which crashed. It closes once the sheet has settled, which an image held in memory doesn't wait for.
 * Morphe's `MlKit.kt` makes the same changes: change both.
 */
internal fun PatchRuntime.fixMlKit() {
    bytecode.requireMlKitApi()
    listOf(single, bulk, resultSheet).forEach { sheet ->
        check(sheet.classDef.superclassChain.any { it.descriptor == isLive.owner }) { "${sheet.descriptor} isn't a Sync sheet" }
    }
    val currentViews = klass(FRAGMENT).methods("Find the fragment view getter") {
        flags(AccessFlags.PUBLIC)
        params()
        returns(VIEW)
    }.all.filter { candidate ->
        candidate.points("Get the nullable fragment root view") {
            field { owner(FRAGMENT); type(VIEW) }
            opcode(Opcode.IGET_OBJECT)
            then { opcode(Opcode.RETURN_OBJECT) }
        }.all.size == 1
    }
    val currentView = checkNotNull(currentViews.singleOrNull()) { "Expected one fragment view getter, found ${currentViews.size}" }
    MlKit.isLive.implement { returnValue(param(0).cast(isLive.owner).call(isLive)) }

    fixSavedTranslations()
    fixLanguageDetection(currentView)
    fixTranslateAll()
    fixExtractText(currentView)
}

/**
 * Translations end with plain "Translated by Google", in the comment and post formats, and one that finishes late is
 * saved, and closes only a live sheet.
 */
private fun fixSavedTranslations() {
    val saveBody = single.methods("Store a comment's translation") {
        strings("body_raw", "body_processed")
        params(Type.String, Type.String)
    }.single()
    val saveSelfText = single.methods("Store a post's translation") {
        strings("selftext_raw", "selftext_processed")
        params(Type.String, Type.String)
    }.single()
    val formats = listOf("comment" to saveBody, "post" to saveSelfText).map { (kind, save) ->
        methods("Format a $kind translation with an attribution badge") {
            calledBy(save)
            strings(TranslationCredit.LINK, "\n\n-----\n")
            flags(AccessFlags.PUBLIC or AccessFlags.STATIC)
            paramCount(3)
            param(1, Type.String)
            param(2, Type.String)
            returns(Type.String)
        }.single()
    }
    check(formats.map { it.ref }.distinct().size == 2) { "Expected distinct comment and post translation formats" }
    formats.forEach { check(it.method.replaceAllStrings(TranslationCredit.LINK, TranslationCredit.TEXT) == 1) }

    listOf(saveBody, saveSelfText).forEach { save ->
        // A point with `then` is its last instruction: the return.
        val end = save.points("Return once the translation is saved and the sheet closed") {
            invokeVirtual {
                owner(SHEET_BASE)
                params()
                returns(Type.Void)
            }
            then { opcode(Opcode.RETURN_VOID) }
        }.single()
        val close = end.previous {
            invokeVirtual {
                owner(SHEET_BASE)
                params()
                returns(Type.Void)
            }
        }
        check(end.index - close.index == 1) { "Unexpected close of ${save.descriptor}" }
        close.before { whenFalse(thisObject.call(isLive)) { returnVoid() } }
    }
}

/** A failed detection goes where Translate's handler for no detected language does, if the sheet is still live. */
private fun fixLanguageDetection(currentView: MethodTarget) {
    // That handler: "Could not detect language", the "Translate from" picker, close.
    val undetected = methods("Open Sync's Translate from picker") {
        strings("und", UNDETECTED)
        params(Type.String)
        returns(Type.Void)
        flags(AccessFlags.PUBLIC)
    }.single()
    val listener = klass(undetected.owner)
    check(ON_SUCCESS in listener.classDef.interfaces) { "${listener.descriptor} isn't Translate's detection listener" }
    // newInstance below calls it by name.
    listener.method("<init>") {
        params(single.descriptor, Type.String)
        returns(Type.Void)
    }.method
    val text = listener.fieldOfType(Type.String)
    val listenerSheet = listener.fieldOfType(single.descriptor)
    val notice = undetected.points("Show Sync's language detection notice") {
        invokeStatic { params(Type.String); returns(Type.Void) }
        argument(0) { string(UNDETECTED) }
    }.single()
    val detectionFailed = methods("Handle a failed language detection") {
        strings("Error detecting language")
        params(EXCEPTION)
        returns(Type.Void)
        custom { classDef.sourceFile == TRANSLATE_SOURCE }
    }.single()
    val failedSheet = klass(detectionFailed.owner).fieldOfType(single.descriptor)

    // The branch for no detected language does nothing once its sheet is no longer live. Sync only detects a
    // language for text, so its own listeners always have some: one without runs the handler for the failure,
    // which has shown its own message.
    notice.before { whenFalse(thisObject.field(listenerSheet).call(isLive)) { returnVoid() } }
    notice.skipWhen { thisObject.field(text).callVirtual("java.lang.String", "isEmpty", "()Z") }
    detectionFailed.replace {
        val sheet = thisObject.field(failedSheet)
        val handler = newInstance(undetected.owner, "(${single.descriptor}Ljava/lang/String;)V", sheet, string(""))
        MlKit.languageDetectionFailed(sheet, sheet.call(currentView), handler.cast(ON_SUCCESS), param(0))
        returnVoid()
    }
}

/** Translate all's closing message says whether it translated anything. */
private fun fixTranslateAll() {
    val advance = bulk.methods("Advance or complete the discussion translation") {
        strings("Translation complete", "ERROR: (")
        params(Type.Int, Type.String)
    }.single()
    val results = bulk.fieldOfType(CONTENT_VALUES_ARRAY)
    advance.points("Report completion of the discussion translation") {
        invokeStatic {
            params(Type.String)
            returns(Type.Void)
        }
        argument(0) { string("Translation complete") }
    }.single().captureArgumentAs("message", 0)
        .before { capture("message").assign(MlKit.translateAllFinished(thisObject.field(results))) }
}

/** Extract text's results reach only a live sheet, and every close, on a failure or no text, waits until it settled. */
private fun fixExtractText(currentView: MethodTarget) {
    val recognize = resultSheet.methods("Recognize the text of the loaded image") {
        flags(AccessFlags.PRIVATE)
        params("android.graphics.Bitmap")
        returns(Type.Void)
    }.single()
    val recognitionFailed = method("Handle an ML Kit text recognition error") {
        strings(EXTRACTION_FAILED)
        params(EXCEPTION)
        returns(Type.Void)
    }
    val recognized = method("Handle the text recognition result") {
        strings(NO_TEXT)
        params("com.google.mlkit.vision.text.Text")
        returns(Type.Void)
    }
    val failureSheet = klass(recognitionFailed.owner).fieldOfType(resultSheet.descriptor)
    val successSheet = klass(recognized.owner).fieldOfType(resultSheet.descriptor)
    fun closeWith(handler: MethodTarget, message: String) = handler.points("Close the sheet with \"$message\"") {
        invokeStatic {
            owner(resultSheet.descriptor)
            params(resultSheet.descriptor, Type.String)
            returns(Type.Void)
        }
        argument(1) { string(message) }
    }.single().callee()
    val close = closeWith(recognitionFailed, EXTRACTION_FAILED)
    check(closeWith(recognized, NO_TEXT).descriptor == close.descriptor) { "Expected \"$NO_TEXT\" to close the sheet as \"$EXTRACTION_FAILED\" does" }

    // `close` is the sheet's package-private accessor to its private close, which the extension, in another package,
    // can't call: it calls what that close does, Sync's toast and then the sheet's dismiss, both public.
    val privateClose = close.points("Reach the sheet's private close") {
        invokeDirect {
            owner(resultSheet.descriptor)
            params(Type.String)
            returns(Type.Void)
        }
    }.single().callee()
    val toast = privateClose.points("Show Sync's toast") {
        invokeStatic {
            params(Type.String)
            returns(Type.Void)
        }
    }.single().callee()
    val dismiss = privateClose.points("Dismiss the sheet") {
        invokeVirtual {
            owner(SHEET_BASE)
            params()
            returns(Type.Void)
        }
    }.single().callee()
    check(privateClose.method.instructions.map { it.opcode } == listOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID)) {
        "Expected Sync's close of Extract text to show a toast and dismiss the sheet, and nothing else"
    }
    // Also finds both, before the close they are found in gets its new body below.
    check(listOf(toast, dismiss).all { AccessFlags.PUBLIC.isSet(it.method.info.accessFlags) && AccessFlags.PUBLIC.isSet(it.method.classDef.info.accessFlags) }) {
        "Expected Sync's toast and the sheet's dismiss to be public"
    }

    val loadBitmap = resultSheet.methods("Request the image for text recognition") {
        flags(AccessFlags.PUBLIC)
        params()
        returns(Type.Void)
        calls {
            owner("android.widget.TextView")
            name("setTextIsSelectable")
            params(Type.Boolean)
        }
    }.single()
    val bitmapTarget = klass(loadBitmap.points("Create the Glide bitmap target") {
        invokeDirect {
            name("<init>")
            params(resultSheet.descriptor)
            returns(Type.Void)
        }
    }.single().callee().owner)
    val bitmapTargetSheet = bitmapTarget.fieldOfType(resultSheet.descriptor)
    // Glide's onLoadFailed(Drawable) is renamed to f in this APK's BaseTarget.
    val loadFailed = klass("Glide BaseTarget") { sourceFile("BaseTarget.java") }.method("f") {
        params(DRAWABLE)
        returns(Type.Void)
    }
    check(bitmapTarget.classDef.superclassChain.any { it.descriptor == loadFailed.owner }) {
        "Expected the OCR bitmap target to extend ${loadFailed.owner}"
    }
    check((listOf(bitmapTarget.classDef) + bitmapTarget.classDef.superclassChain).takeWhile { it.descriptor != loadFailed.owner }
        .none { it.method(loadFailed.name, loadFailed.proto) != null }) { "Glide's load failure is already handled" }

    // Glide hands over an image it holds in memory at once, while the sheet makes its view and before its dialog
    // shows, so the sheet only needs a view: it has none once dismissed or recreated by a rotation.
    recognize.before { whenNull(thisObject.call(currentView)) { returnVoid() } }
    recognized.before { whenFalse(thisObject.field(successSheet).call(isLive)) { returnVoid() } }
    // Every close waits until the sheet has settled: an image Glide holds in memory is recognized while the sheet still
    // slides in, when closing it left it spinning.
    privateClose.replace {
        MlKit.closeExtractText(thisObject, thisObject.call(currentView), param(0))
        returnVoid()
    }
    recognitionFailed.replace {
        call(close, thisObject.field(failureSheet), MlKit.textRecognitionFailed(param(0)))
        returnVoid()
    }
    bitmapTarget.addMethod(loadFailed.name, loadFailed.proto, AccessFlags.PUBLIC) {
        call(close, thisObject.field(bitmapTargetSheet), string(EXTRACTION_FAILED))
        returnVoid()
    }
    MlKit.closeSheet.implement {
        call(toast, param(1))
        param(0).cast(resultSheet.descriptor).call(dismiss)
        returnVoid()
    }
}

private fun BytecodeScope.requireMlKitApi() = MlKitSheetsCall.ALL.forEach { call ->
    val method = findClass(call.owner)?.methods?.singleOrNull { it.name == call.name && it.proto == call.prototype }
    check(method != null && AccessFlags.PUBLIC.isSet(method.info.accessFlags) && method.isStatic == call.isStatic) {
        "Expected $call for the runtime's MlKitSheets"
    }
}
