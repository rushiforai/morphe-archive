// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.behaviour.syncforreddit.app.UltraMembers
import app.edbfi.behaviour.syncforreddit.ultra.TranslationCredit
import app.edbfi.extension.syncforreddit.bindings.MlKit
import app.edbfi.patches.shared.target
import app.reseam.patch.MethodTarget
import app.reseam.patch.addMethod
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.opcode
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.points
import app.reseam.patch.replace
import app.reseam.patch.skipWhen

/** Fixes what the `MlKit` facade names, where Translate and Extract text fail without Google Play services, or late. */
internal fun fixMlKit() {
    UltraMembers.ML_KIT_CALLS.forEach { it.target().method }
    val isLive = UltraMembers.IS_LIVE.target()
    MlKit.isLive.implement { returnValue(param(0).cast(isLive.owner).call(isLive)) }
    fixSavedTranslations(isLive)
    fixLanguageDetection(isLive)
    fixTranslateAll()
    fixExtractText(isLive)
}

/**
 * Translations end with plain "Translated by Google", in the comment and post formats, and one that finishes late is
 * saved, and closes only a live sheet.
 */
private fun fixSavedTranslations(isLive: MethodTarget) {
    UltraMembers.TRANSLATION_FORMATS.forEach { check(it.target().method.replaceAllStrings(TranslationCredit.LINK, TranslationCredit.TEXT) == 1) }
    val dismiss = UltraMembers.DISMISS.target()
    UltraMembers.SAVE_TRANSLATION.forEach { save ->
        // A point with `then` is its last instruction: the return.
        val end = save.target().points("Return once the translation is saved and the sheet closed") {
            calls(dismiss)
            then { opcode(Opcode.RETURN_VOID) }
        }.single()
        end.previous { calls(dismiss) }.before { whenFalse(thisObject.call(isLive)) { returnVoid() } }
    }
}

/** A failed detection goes where Translate's handler for no detected language does, if the sheet is still live. */
private fun fixLanguageDetection(isLive: MethodTarget) {
    val notice = UltraMembers.LANGUAGE_DETECTED.target().points("Show Sync's language detection notice") {
        calls(UltraMembers.TOAST.target())
        argument(0) { string("Could not detect language") }
    }.single()
    // The branch for no detected language does nothing once its sheet is no longer live. Sync only detects a
    // language for text, so its own listeners always have some: one without runs the handler for the failure,
    // which has shown its own message.
    notice.before { whenFalse(thisObject.field(UltraMembers.LANGUAGE_LISTENER_SHEET.target()).call(isLive)) { returnVoid() } }
    notice.skipWhen { thisObject.field(UltraMembers.LANGUAGE_LISTENER_TEXT.target()).callVirtual("java.lang.String", "isEmpty", "()Z") }
    // newInstance below calls it by name.
    val listener = UltraMembers.LANGUAGE_LISTENER.target().method
    UltraMembers.LANGUAGE_DETECTION_FAILED.target().replace {
        val sheet = thisObject.field(UltraMembers.LANGUAGE_DETECTION_FAILED_SHEET.target())
        val handler = newInstance(listener.owner, listener.proto, sheet, string(""))
        MlKit.languageDetectionFailed(
            sheet, sheet.call(UltraMembers.GET_VIEW.target()), handler.cast("com.google.android.gms.tasks.OnSuccessListener"), param(0),
        )
        returnVoid()
    }
}

/** Translate all's closing message says whether it translated anything. */
private fun fixTranslateAll() =
    UltraMembers.TRANSLATE_NEXT.target().points("Report completion of the discussion translation") {
        calls(UltraMembers.TOAST.target())
        argument(0) { string("Translation complete") }
    }.single().captureArgumentAs("message", 0)
        .before { capture("message").assign(MlKit.translateAllFinished(thisObject.field(UltraMembers.TRANSLATIONS.target()))) }

/** Extract text's results reach only a live sheet, and every close, on a failure or no text, waits until it settled. */
private fun fixExtractText(isLive: MethodTarget) {
    val currentView = UltraMembers.GET_VIEW.target()
    val close = UltraMembers.CLOSE_ACCESSOR.target()
    // Glide hands over an image it holds in memory at once, while the sheet makes its view and before its dialog
    // shows, so the sheet only needs a view: it has none once dismissed or recreated by a rotation.
    UltraMembers.RECOGNIZE_TEXT.target().before { whenNull(thisObject.call(currentView)) { returnVoid() } }
    UltraMembers.TEXT_RECOGNIZED.target().before {
        whenFalse(thisObject.field(UltraMembers.TEXT_RECOGNIZED_SHEET.target()).call(isLive)) { returnVoid() }
    }
    // Every close waits until the sheet has settled: an image Glide holds in memory is recognized while the sheet still
    // slides in, when closing it left it spinning.
    UltraMembers.CLOSE_EXTRACT_TEXT.target().replace {
        MlKit.closeExtractText(thisObject, thisObject.call(currentView), param(0))
        returnVoid()
    }
    UltraMembers.TEXT_RECOGNITION_FAILED.target().replace {
        call(close, thisObject.field(UltraMembers.TEXT_RECOGNITION_FAILED_SHEET.target()), MlKit.textRecognitionFailed(param(0)))
        returnVoid()
    }
    val loadFailed = UltraMembers.LOAD_FAILED.target()
    val imageTarget = klass(UltraMembers.IMAGE_TARGET_SHEET.owner)
    check(imageTarget.classDef.method(loadFailed.name, loadFailed.proto) == null) { "Glide's load failure is already handled" }
    imageTarget.addMethod(loadFailed.name, loadFailed.proto, AccessFlags.PUBLIC) {
        call(close, thisObject.field(UltraMembers.IMAGE_TARGET_SHEET.target()), string(UltraMembers.EXTRACTION_FAILED))
        returnVoid()
    }
    MlKit.closeSheet.implement {
        call(UltraMembers.TOAST.target(), param(1))
        param(0).cast(close.owner).call(UltraMembers.DISMISS.target())
        returnVoid()
    }
}
