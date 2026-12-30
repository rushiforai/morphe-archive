package app.template.patches.flashscore.misc.news

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.flashscore.spoiler.classByToString
import app.template.patches.flashscore.spoiler.stub
import app.template.patches.fotmob.models.ModelSource
import app.template.patches.fotmob.models.modelSource
import app.template.patches.fotmob.models.toStringField
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val NEWS_WORDS = "Lapp/template/extension/flashscore/NewsWords;"

internal val HIDE_NEWS_WORDS = HevalListFeature(
    id = "flashscore.hide_news_words",
    name = "Hide news with chosen words",
    description = "Hides articles with one of your words in the headline, from the next refresh.",
    category = FlashscoreControlsCategory.NEWS,
    icon = "eye_off",
    keywords = "article headline keyword block",
    kind = HevalFeatureKind.WORDS,
)

private const val LIST = "Ljava/util/List;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val COMPONENTS = "Lflashplatform/components/news/"

/** The generated toString of the News pages' article (26.12.2: gw0). */
internal const val SECTION_ARTICLE = "ArticleListSectionArticleDTO(id="

/** The trending and related blocks' data (26.12.2: jvh, gsh); each holds articles of its own class. */
internal const val TRENDING_ARTICLES = "NewsTrendingsWidgetDTO(articles="
internal const val RELATED_ARTICLES = "NewsRelatedArticlesDTO(articles="
private const val BLOCK_ARTICLE = "Article(id="

/** The match page's news and one item of it (26.12.2: qr7, pr7). */
internal const val MATCH_NEWS = "EventNews(newsItems="
internal const val MATCH_NEWS_ITEM = "EventNewsItem(id="
internal const val MATCH_NEWS_VIEW =
    "Leu/livesport/multiplatform/providers/event/detail/widget/news/EventNewsComponentsViewState\$NewsArticleMedium;"

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference
private fun Instruction.creates(type: String) = opcode == Opcode.NEW_INSTANCE && reference().toString() == type
private fun Method.instructionList() = implementation?.instructions?.toList().orEmpty()
private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

/** Builds the trending block of the News page from its articles (26.12.2: tqh.a). */
internal object TrendingNewsFingerprint : Fingerprint(
    custom = { method, _ -> method.instructionList().any { it.creates("${COMPONENTS}NewsArticleTrendingComponentModel;") } },
)

/** Builds the match page's news (26.12.2: a branch of qs0.j, a class R8 merged from many). */
internal object MatchNewsFingerprint : Fingerprint(
    custom = { method, _ -> method.instructionList().any { it.creates(MATCH_NEWS_VIEW) } },
)

/** The class this method casts one article to: its toString starts with [BLOCK_ARTICLE] and names a title. */
private fun BytecodePatchContext.articleCast(method: Method): ClassDef {
    val found = method.instructionList().filter { it.opcode == Opcode.CHECK_CAST }.map { it.reference().toString() }.distinct()
        .mapNotNull { classDefByOrNull(it) }
        .filter { type ->
            type.methods.any { m ->
                m.name == "toString" && m.instructionList().any { (it.reference() as? StringReference)?.string == BLOCK_ARTICLE }
            }
        }
    return found.singleOrNull() ?: throw PatchException("${method.definingClass}->${method.name} casts to ${found.size} article classes, expected one")
}

/** The getter of a block's articles: the one ()List method of [data], which is only `return this.articles`. */
private fun BytecodePatchContext.articlesGetter(data: ClassDef): MutableMethod {
    val found = mutableClassDefBy(data).methods.filter { it.returnType == LIST && it.parameterTypes.isEmpty() && !it.isStatic() }
    val getter = found.singleOrNull() ?: throw PatchException("${data.type} has ${found.size} list getters, expected one")
    if (getter.instructions.map { it.opcode } != listOf(Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT)) {
        throw PatchException("${data.type}->${getter.name} is no plain getter")
    }
    return getter
}

/** The field the generated toString prints behind "title"; R8 loads the labels first, so their order in the code says nothing. */
private fun ClassDef.titleField(source: ModelSource): FieldReference = toStringField(this, ", title=", source).also {
    if (it.type != "Ljava/lang/String;") throw PatchException("$type: the title is a ${it.type}")
}

private fun keep(register: Int) =
    "invoke-static/range { v$register .. v$register }, $NEWS_WORDS->keep($LIST)$LIST\nmove-result-object v$register"

// 2026-12-27. Every list goes through NewsWords.keep where the app is done collecting its articles, and stays the same
// object while the list of words is empty:
//  - the News tab and the news pages of teams and competitions: one method makes each section, right before it is stored;
//    the app drops a section without articles itself;
//  - the trending block and the related articles under an article: the getter of their articles; the app shows neither
//    block when it gets no article;
//  - the news on a match page: the list the page's items are made from.
// Alerts are not covered: the server sends them ready made.
@Suppress("unused")
val hideNewsWordsPatch = flashscoreControls.featurePatch(
    HIDE_NEWS_WORDS,
    description = "Hides articles whose headline has one of your words.",
    default = true,
) {
    val article = classByToString(SECTION_ARTICLE)
    // The one static method that makes a section: it fills an ArrayList with new articles and hands it to the section.
    val makers = mutableListOf<Method>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.isStatic() && method.returnType.startsWith("L") && method.parameterTypes.lastOrNull()?.toString() == LIST &&
                method.instructionList().any { it.creates(article.type) }
            ) makers += method
        }
    }
    val made = makers.singleOrNull() ?: throw PatchException("${makers.size} methods make a news section, expected one")
    val section = mutableClassDefBy(made.definingClass).methods.single {
        it.name == made.name && it.returnType == made.returnType && it.parameterTypes.map(CharSequence::toString) == made.parameterTypes.map(CharSequence::toString)
    }
    val store = section.instructions.indices.filter { index ->
        (section.instructions[index].reference() as? MethodReference)?.let {
            it.name == "<init>" && it.definingClass == made.returnType &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", ARRAY_LIST)
        } == true
    }.singleOrNull() ?: throw PatchException("${made.definingClass}->${made.name} does not store its section once")
    val articles = (section.instructions[store] as? FiveRegisterInstruction)?.registerE
        ?: throw PatchException("the news section's constructor call has another form")
    section.requireNoBranchTargetAt(store, "News section")

    val trendingBuilder = TrendingNewsFingerprint.originalMethod
    val trending = articlesGetter(classByToString(TRENDING_ARTICLES))
    val trendingArticle = articleCast(trendingBuilder)
    val related = articlesGetter(classByToString(RELATED_ARTICLES))
    val relatedBuilders = mutableListOf<Method>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.instructionList().any { insn ->
                    (insn.reference() as? MethodReference)?.let { it.definingClass == related.definingClass && it.name == related.name } == true
                }
            ) relatedBuilders += method
        }
    }
    val relatedArticle = articleCast(relatedBuilders.singleOrNull() ?: throw PatchException("${relatedBuilders.size} methods read the related articles, expected one"))

    val matchNews = classByToString(MATCH_NEWS)
    val matchArticle = classByToString(MATCH_NEWS_ITEM)
    val matchBuilder = MatchNewsFingerprint.method
    val read = matchBuilder.instructions.indices.filter { index ->
        matchBuilder.instructions[index].opcode == Opcode.IGET_OBJECT &&
            (matchBuilder.instructions[index].reference() as FieldReference).let { it.definingClass == matchNews.type && it.type == LIST }
    }.singleOrNull() ?: throw PatchException("the match page's news does not read its articles once")
    val news = (matchBuilder.instructions[read] as TwoRegisterInstruction).registerA
    matchBuilder.requireNoBranchTargetAt(read + 1, "Match page news")

    // title(article, scratch): the four article classes have nothing in common but a title.
    val source = modelSource()
    val titles = listOf(article, trendingArticle, relatedArticle, matchArticle).distinctBy { it.type }.map { it.type to it.titleField(source) }
    mutableClassDefBy(NEWS_WORDS).methods.stub(NEWS_WORDS, "title").addInstructionsWithLabelsChecked(
        0,
        titles.withIndex().joinToString("\n", postfix = "\nconst/4 p0, 0x0\nreturn-object p0") { (index, title) ->
            val (type, field) = title
            """
                instance-of p1, p0, $type
                if-eqz p1, :other$index
                check-cast p0, $type
                iget-object p0, p0, $type->${field.name}:Ljava/lang/String;
                return-object p0
                :other$index
            """.trimIndent()
        },
    )

    section.addInstructionsChecked(store, "${keep(articles)}\ncheck-cast v$articles, $ARRAY_LIST")
    listOf(trending, related).forEach { getter ->
        getter.addInstructionsChecked(1, keep((getter.instructions[0] as TwoRegisterInstruction).registerA))
    }
    matchBuilder.addInstructionsChecked(read + 1, keep(news))
}
