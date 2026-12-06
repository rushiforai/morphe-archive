/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.translation

import app.mix.patches.reddit.sync.settings.settingsPatch
import app.mix.patches.reddit.sync.settings.strings
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.themePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val TRANSLATION = "Lapp/mix/extension/syncforreddit/translation/Translation;"
private const val POST_MENU = "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/PostMoreBottomSheetFragment;"
private const val TRANSLATE_SHEET = "TranslateAsyncAlertDialogBottomSheet.java"
private const val TRANSLATE_ALL_SHEET = "TranslateAllAsyncAlertDialogBottomSheet.java"
private const val COMMENT_MENU = "CommentMoreDialogBottomSheet.java"

private const val COMMENT_ACTIONS = "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/CommentActionsBottomSheetFragment;"

// The translator's languages, by name and code.
private val LANGUAGES = listOf(
    "Afrikaans" to "af", "Albanian" to "sq", "Arabic" to "ar", "Belarusian" to "be", "Bengali" to "bn",
    "Bulgarian" to "bg", "Catalan" to "ca", "Chinese" to "zh", "Croatian" to "hr", "Czech" to "cs",
    "Danish" to "da", "Dutch" to "nl", "English" to "en", "Esperanto" to "eo", "Estonian" to "et",
    "Finnish" to "fi", "French" to "fr", "Galician" to "gl", "Georgian" to "ka", "German" to "de",
    "Greek" to "el", "Gujarati" to "gu", "Haitian Creole" to "ht", "Hebrew" to "he", "Hindi" to "hi",
    "Hungarian" to "hu", "Icelandic" to "is", "Indonesian" to "id", "Irish" to "ga", "Italian" to "it",
    "Japanese" to "ja", "Kannada" to "kn", "Korean" to "ko", "Latvian" to "lv", "Lithuanian" to "lt",
    "Macedonian" to "mk", "Malay" to "ms", "Maltese" to "mt", "Marathi" to "mr", "Norwegian" to "no",
    "Persian" to "fa", "Polish" to "pl", "Portuguese" to "pt", "Romanian" to "ro", "Russian" to "ru",
    "Slovak" to "sk", "Slovenian" to "sl", "Spanish" to "es", "Swahili" to "sw", "Swedish" to "sv",
    "Tagalog" to "tl", "Tamil" to "ta", "Telugu" to "te", "Thai" to "th", "Turkish" to "tr",
    "Ukrainian" to "uk", "Urdu" to "ur", "Vietnamese" to "vi", "Welsh" to "cy",
)

@Suppress("unused")
val translationPatch = patch(
    name = "Translation",
    description = "Translates posts and comments into any language without Sync Ultra, with optional auto-translate.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(settingsPatch, themePatch)

    execute {
        addSettings()
        val (comment, post) = offerWithoutUltra()
        allowNsfw(comment, post)
        translateIntoChosenLanguage()
        // Reads Sync's download conditions before they are replaced.
        installAutoTranslation(TRANSLATE_SHEET)
        downloadOverChosenNetwork()
        handleDetectedLanguage()
        translateInPlace()
        translateAllInSingleThreads()
    }
}

private fun addSettings() {
    copyResources("reddit/sync/settings", ResourceGroup("xml", "morphe_translation.xml"))
    document("res/xml/morphe_settings.xml").use { document ->
        document.createElement("com.laurencedawson.reddit_sync.ui.preferences.custom.RootPreference").apply {
            setAttribute("android:title", "Translation")
            setAttribute("android:summary", "Translate posts and comments")
            setAttribute("app:custom_icon", "@drawable/outline_translate_24")
            setAttribute("app:preference_ref", "-107")
        }.let(document.getElementsByTagName("PreferenceCategory").item(0)::appendChild)
    }
    // Translation now lives under Morphe Settings.
    document("res/xml/cat_root.xml").use { document ->
        val roots = document.getElementsByTagName("com.laurencedawson.reddit_sync.ui.preferences.custom.RootPreference")
        (0 until roots.length).map { roots.item(it) as org.w3c.dom.Element }
            .single { it.getAttribute("android:title") == "Sync Ultra" }
            .setAttribute("android:summary", "Website previews, cloud backup & more")
    }
    document("res/values/arrays.xml").use { document ->
        listOf(
            "morphe_translate_names" to listOf("Phone language") + LANGUAGES.map { it.first },
            "morphe_translate_codes" to listOf("") + LANGUAGES.map { it.second },
            "morphe_translate_network_names" to listOf("Wi-Fi only", "Wi-Fi and mobile data"),
            "morphe_translate_network_values" to listOf("wifi", "any"),
            "morphe_translate_service_names" to listOf("On-device", "Google Translate"),
            "morphe_translate_service_values" to listOf("device", "google"),
        ).forEach { (name, items) ->
            document.createElement("string-array").apply {
                setAttribute("name", name)
                items.forEach { item -> appendChild(document.createElement("item").also { it.textContent = item }) }
            }.let(document.documentElement::appendChild)
        }
    }
}

/**
 * Sync offers translation only with Ultra and a remote switch. The Ultra screen's row only links to Google.
 * Returns the comment menu and post menu methods that offer translation.
 */
private fun offerWithoutUltra(): Pair<MutableMethod, MutableMethod> {
    val remote = classDefBy { candidate ->
        candidate.methods.any { it.strings().contains("ultra_translate") && it.parameterTypes.isEmpty() && it.returnType == "Z" }
    }
    val flag = remote.methods.single {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == "Z" &&
            it.strings().contains("ultra_translate")
    }
    fun MutableMethod.flagIndex() = implementation!!.instructions.indexOfFirst {
        it.getReference<MethodReference>()?.let { ref -> ref.definingClass == remote.type && ref.name == flag.name } == true
    }
    val comment = mutableClassDefBy { candidate ->
        candidate.methods.any { it.strings().contains("Translate comment with Google") }
    }.methods.single { it.strings().contains("Translate comment with Google") }
    val post = mutableClassDefBy(POST_MENU).methods.single { it.flagIndex() >= 0 }
    listOf(comment, post).forEach { method ->
        val index = method.flagIndex()
        // The Ultra check sits just before the remote switch.
        val ultra = (index - 1 downTo index - 4).first {
            method.implementation!!.instructions[it].opcode == Opcode.INVOKE_STATIC
        }
        method.replaceInstruction(index, "invoke-static {}, $TRANSLATION->available()Z")
        method.replaceInstruction(ultra, "invoke-static {}, $TRANSLATION->available()Z")
    }
    // The translator may be on the phone rather than Google's.
    comment.implementation!!.instructions.toList().withIndex().filter { (_, instruction) ->
        instruction.getReference<StringReference>()?.string == "Translate comment with Google"
    }.forEach { (index, instruction) ->
        comment.replaceInstruction(index, "const-string v${(instruction as OneRegisterInstruction).registerA}, \"Translate comment\"")
    }
    mutableClassDefBy { it.sourceFile == "PreferencesUltraFragment.java" }.methods
        .single { it.flagIndex() >= 0 }
        .apply { replaceInstruction(flagIndex(), "invoke-static {}, $TRANSLATION->inUltraSettings()Z") }
    return comment to post
}

/** Removes Sync's NSFW checks before translating a comment and before offering to translate a post. */
private fun allowNsfw(comment: MutableMethod, post: MutableMethod) {
    val sheet = classDefBy { it.sourceFile == TRANSLATE_SHEET && !it.type.contains('$') }
    // The comment menu's tap handler opens the sheet after checking for NSFW.
    val comments = comment.let { menu ->
        mutableClassDefBy(menu.definingClass).methods.single { it.strings().contains("Translate is not available on NSFW posts") }
    }
    val open = comments.implementation!!.instructions.indexOfFirst { it.getReference<TypeReference>()?.type == sheet.type }
    val commentCheck = (open downTo 0).first { comments.implementation!!.instructions[it].opcode == Opcode.IF_NEZ }
    comments.replaceInstruction(commentCheck, "nop")

    // The post menu checks for NSFW right before the Ultra check.
    val ultra = post.implementation!!.instructions.indexOfFirst {
        it.getReference<MethodReference>()?.let { ref -> ref.definingClass == TRANSLATION } == true
    }
    val postCheck = ultra - 1
    check(post.implementation!!.instructions[postCheck].opcode == Opcode.IF_NEZ)
    post.replaceInstruction(postCheck, "nop")
}

/**
 * Translate all looks up the thread's comments by the post, but a single comment thread keeps them under
 * the post and that comment, so it found none. Uses the list the comment was saved in instead.
 */
private fun translateAllInSingleThreads() {
    val sheet = classDefBy { it.sourceFile == TRANSLATE_ALL_SHEET && !it.type.contains('$') }.type
    val list = postGetter("lists_id")
    val method = mutableClassDefBy(COMMENT_ACTIONS).methods.single { method ->
        method.implementation?.instructions?.any { it.getReference<TypeReference>()?.type == sheet } == true
    }
    val instructions = method.implementation!!.instructions.toList()
    val open = instructions.indexOfFirst { it.getReference<TypeReference>()?.type == sheet }
    // The post's id, read from the comment right after the sheet is chosen.
    val post = (open + 1 until instructions.size).first {
        val ref = instructions[it].getReference<MethodReference>()
        instructions[it].opcode == Opcode.INVOKE_VIRTUAL && ref?.returnType == "Ljava/lang/String;" && ref.parameterTypes.isEmpty()
    }
    val comment = (instructions[post] as FiveRegisterInstruction).registerC
    val owner = instructions[post].getReference<MethodReference>()!!.definingClass
    method.replaceInstruction(post, "invoke-virtual {v$comment}, $owner->${list.name}()Ljava/lang/String;")
}

/** Sync downloads languages over Wi-Fi only. */
private fun downloadOverChosenNetwork() {
    val sheets = mutableListOf<String>()
    classDefForEach { if (it.sourceFile == TRANSLATE_SHEET || it.sourceFile == TRANSLATE_ALL_SHEET) sheets += it.type }
    var found = 0
    sheets.forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.indices.reversed().forEach { index ->
                val ref = instructions[index].getReference<MethodReference>() ?: return@forEach
                if (ref.definingClass != CONDITIONS_BUILDER || ref.returnType != CONDITIONS_BUILDER) return@forEach
                val builder = (instructions[index] as FiveRegisterInstruction).registerC
                val result = (instructions[index + 1] as OneRegisterInstruction).registerA
                method.replaceInstruction(index, "invoke-static {v$builder}, $TRANSLATION->conditions(Ljava/lang/Object;)Ljava/lang/Object;")
                method.addInstruction(index + 2, "check-cast v$result, $CONDITIONS_BUILDER")
                found++
            }
        }
    }
    check(found == 2)
}

/**
 * Translate all asks the translator for whatever language was detected, so romanized text, detected with a
 * script after the language, requests a model that doesn't exist and fails the download. Such a comment is
 * skipped instead. Also logs why a download failed.
 */
private fun handleDetectedLanguage() {
    var detected = 0
    var failures = 0
    classDefForEach { classDef ->
        if (classDef.sourceFile != TRANSLATE_ALL_SHEET) return@classDefForEach
        val strings = classDef.methods.flatMap { it.strings() }
        val isDetection = "und" in strings
        val isFailure = "Error downloading translation model" in strings
        if (!isDetection && !isFailure) return@classDefForEach
        mutableClassDefBy(classDef.type).methods.forEach { method ->
            val parameters = method.parameterTypes.map { it.toString() }
            if (isDetection && "und" in method.strings() && parameters == listOf("Ljava/lang/String;")) {
                method.addInstruction(0, "invoke-static {p1}, $TRANSLATION->detected(Ljava/lang/String;)Ljava/lang/String;")
                method.addInstruction(1, "move-result-object p1")
                detected++
            }
            if (isFailure && parameters == listOf("Ljava/lang/Exception;")) {
                method.addInstruction(0, "invoke-static {p1}, $TRANSLATION->downloadFailed(Ljava/lang/Exception;)V")
                failures++
            }
        }
    }
    check(detected == 1 && failures == 1)
}

/**
 * Sync's translate sheet appends the translation to the stored text. The comment and post menus translate
 * in place instead, the way auto-translate shows it, with the translate icon to switch back.
 */
private fun translateInPlace() {
    val sheet = classDefBy { it.sourceFile == TRANSLATE_SHEET && !it.type.contains('$') }.type
    val menus = mapOf(COMMENT_MENU to COMMENTS, POST_MENU to POSTS)
    var found = 0
    classDefForEach { classDef ->
        val translate = menus[classDef.sourceFile] ?: menus[classDef.type] ?: return@classDefForEach
        mutableClassDefBy(classDef.type).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            // The sheet's arguments, made from the post or comment, then the call opening the sheet.
            val arguments = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_STATIC && it.getReference<MethodReference>()?.let { ref ->
                    ref.definingClass == sheet && ref.returnType == "Landroid/os/Bundle;"
                } == true
            }
            if (arguments < 0) return@forEach
            val open = (arguments + 1 until instructions.size).first { instructions[it].opcode == Opcode.INVOKE_STATIC }
            val model = (instructions[arguments] as FiveRegisterInstruction).registerC
            method.replaceInstruction(open, "nop")
            method.replaceInstruction(arguments + 1, "nop")
            method.replaceInstruction(arguments, "invoke-static {v$model}, $translate->translate(Ljava/lang/Object;)V")
            found++
        }
    }
    check(found == 2)
}

/** Sync translates into English only. */
private fun translateIntoChosenLanguage() {
    val sheets = mutableListOf<String>()
    classDefForEach { if (it.sourceFile == TRANSLATE_SHEET || it.sourceFile == TRANSLATE_ALL_SHEET) sheets += it.type }
    sheets.forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.indices.reversed().forEach { index ->
                val string = instructions[index].getReference<StringReference>()?.string ?: return@forEach
                val register = (instructions[index] as OneRegisterInstruction).registerA
                when (string) {
                    "en" -> {
                        method.replaceInstruction(index, "invoke-static {}, $TRANSLATION->target()Ljava/lang/String;")
                        method.addInstruction(index + 1, "move-result-object v$register")
                    }
                    "Was already English", "Language detected was already English" ->
                        method.replaceInstruction(index, "const-string v$register, \"Already in your language\"")
                }
            }
        }
    }
}
