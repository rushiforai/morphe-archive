package app.template.patches.letterboxd

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val APP = "Lcom/letterboxd/letterboxd/"
private const val HOOK = "Lapp/template/extension/translation/AutoTranslation;"
private const val SET_TEXT = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"
private const val PROCESS = "processString(Landroid/text/SpannableString;)Ljava/lang/CharSequence;"

private fun MutableMethod.replaceText(after: String, hook: String) {
    val instructions = implementation!!.instructions.toList()
    val matches = instructions.indices.filter { i ->
        (instructions[i] as? ReferenceInstruction)?.reference?.toString() == SET_TEXT &&
            (maxOf(0, i - 5) until i).any { j ->
                (instructions[j] as? ReferenceInstruction)?.reference?.toString()?.contains(after) == true
            }
    }
    check(matches.size == 1) { "Expected one translation text bind in $definingClass->$name, found ${matches.size}" }
    val index = matches.single()
    val call = instructions[index] as FiveRegisterInstruction
    replaceInstruction(index, "invoke-static {v${call.registerC}, v${call.registerD}}, $HOOK->$hook(Landroid/widget/TextView;Ljava/lang/CharSequence;)V")
}

@Suppress("unused")
val autoTranslationPatch = bytecodePatch(
    name = "Automatic translation",
    description = "Translate reviews and comments into your language, manually or as you scroll.",
    default = false,
) {
    compatibleWith(Compatibility(
        name = "Letterboxd", packageName = "com.letterboxd.letterboxd", apkFileType = ApkFileType.APK,
        targets = listOf(AppTarget(version = "3.6.14"), AppTarget(version = "3.6.15")),
    ))
    dependsOn(modSettingsPatch)
    execute {
        Fingerprint(definingClass = "${APP}ui/item/CommentsListAdapter;", name = "configure", returnType = "V")
            .method.replaceText("access\$labelFor(", "commentText")
        Fingerprint(definingClass = "${APP}ui/item/FilmReviewSummariesRecyclerViewAdapter;", name = "bindViewHolderToItem",
            returnType = "V", parameters = listOf("${APP}ui/item/FilmReviewSummariesRecyclerViewAdapter\$ViewHolder;", "Lcom/letterboxd/api/model/FilmLogEntry;", "I"))
            .method.replaceText(PROCESS, "reviewText")
        Fingerprint(definingClass = "${APP}ui/fragments/logentries/LogEntrySummaryViewHolder;", name = "bind", returnType = "V")
            .method.replaceText(PROCESS, "reviewText")
        Fingerprint(definingClass = "${APP}ui/fragments/film/Adapter;", name = "onBindViewHolder", returnType = "V",
            parameters = listOf("Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;", "I"))
            .method.replaceText(PROCESS, "reviewText")
        Fingerprint(definingClass = "${APP}ui/item/ReviewViewHolder;", name = "setLogEntry", returnType = "V")
            .method.replaceText(PROCESS, "reviewText")
        for ((screen, handler) in listOf(
            "comments/CommentsListFragment" to "commentsScreen",
            "film/FilmReviewsFragment" to "reviewsScreen",
            "film/FilmReviewsWithTabsFragment" to "reviewsScreen",
            "member/MemberReviewsFragment" to "reviewsScreen",
            "popular/PopularReviewsFragment" to "reviewsScreen",
        )) {
            Fingerprint(definingClass = "${APP}ui/fragments/$screen;", name = "onViewCreated", returnType = "V",
                parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
                .method.addInstruction(0, "invoke-static {p1}, $HOOK->$handler(Landroid/view/View;)V")
        }
        LetterboxdApplicationOnCreateFingerprint.method.addInstruction(0, "invoke-static {}, $HOOK->enable()V")
    }
}
