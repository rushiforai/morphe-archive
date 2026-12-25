package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

private const val PARAMS_BUILDER = "LX/Rpb;"
private const val ITEM_BUILDER = "LX/MFj;"
private const val TAP_OWNER = "LX/9qR;"
private const val HANDLER = "LX/7He;"
private const val SAVE_ROW_OWNER = "LX/Muc;"
private const val AUDIO_FETCHER = "LX/W81;"
private const val AUDIO_REQUEST = "LX/W85;"
private const val PREFETCHER = "LX/W8a;"
private const val HOLDER = "LX/2zt;"
private const val READER = "LX/4cV;"
private const val CLASSIFIER = "LX/4cW;"
private const val KIND = "LX/50e;"
private const val SHEET = "LX/619;"
private const val SHEET_TAP = "LX/6UH;"
private const val HOLD_TYPE = "LX/ANe;"
private const val ROW_MODEL = "LX/6mm;"
private const val MODEL_GETTER = "$HOLD_TYPE->BK8()$ROW_MODEL"
private const val AUDIO_MESSAGE = "LX/5HS;"
private const val CASTER = "LX/COq;"
private const val LISTENER = "LX/F3N;"
private const val ROW = "LX/DFd;"
private const val OBJECT = "Ljava/lang/Object;"
private const val URI = "Landroid/net/Uri;"
private const val COPY_OF = "Lcom/google/common/collect/ImmutableList;->copyOf(Ljava/util/Collection;)Lcom/google/common/collect/ImmutableList;"
private const val ICON = 0x7f1d011d
private val PUBLIC = AccessFlags.PUBLIC.value
private val PUBLIC_STATIC = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value

/** The synthetic labels for the two hooks, named after the first build they were found in. */
internal const val MENU_ROWS_CTOR = "$MENU_PARAMS-><init>($PARAMS_BUILDER)V"
internal const val MENU_TAP = "$TAP_OWNER->E0b($MENU_ITEM$OBJECT)Z"
internal const val MENU_SHEET = "$SHEET->E0d(LX/1RI;LX/5Fw;$ROW$DRAWER_METADATA$HOLD_TYPE)V"
internal const val MENU_SHEET_TAP = "$SHEET_TAP->E0b($MENU_ITEM$OBJECT)Z"

/** 589's tap hands the row on to the sheet's listener through a range: the sheet's five parameters, the map fourth. */
private const val LISTENER_CALL = "invoke-interface/range {v0 .. v5}, $LISTENER->FA8(LX/1RI;LX/5Fw;$ROW$DRAWER_METADATA$HOLD_TYPE)V"

private val ROWS_BODY = """
    invoke-direct {v5}, $OBJECT-><init>()V
    iget-object v0, v6, $PARAMS_BUILDER->A03:Ljava/util/List;
    invoke-static {v0}, $COPY_OF
    move-result-object v3
    iput-object v3, v5, $MENU_PARAMS->A01:Lcom/google/common/collect/ImmutableList;
    iget-object v0, v6, $PARAMS_BUILDER->A01:$OBJECT
    iput-object v0, v5, $MENU_PARAMS->A02:$OBJECT
    return-void
""".trimIndent()

private val TAP_BODY = """
    move-object/from16 v4, v22
    const/4 v2, 0x0
    move-object/from16 v11, v21
    const-string v0, "$MENU_TAP_NAME"
    move-object/from16 v3, v20
    iget-object v1, v3, $TAP_OWNER->A00:$HANDLER
    instance-of v0, v4, Landroid/os/Bundle;
    if-eqz v0, :other
    check-cast v4, Landroid/os/Bundle;
    const-string v0, "$MENU_ROW_MESSAGE"
    invoke-virtual {v4, v0}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;
    move-result-object v12
    check-cast v12, $MESSAGE
    const/4 v0, 0x1
    return v0
    :other
    const/4 v0, 0x0
    return v0
""".trimIndent()

/** Reads the builder the way MenuDialogItem does: title resource, id, icon, then two more ints. */
private val ITEM_BODY = """
    invoke-direct {v4}, $OBJECT-><init>()V
    iget v3, v5, $ITEM_BUILDER->A04:I
    iget-object v1, v5, $ITEM_BUILDER->A06:Ljava/lang/CharSequence;
    iget v0, v5, $ITEM_BUILDER->A03:I
    iput v0, v4, $MENU_ITEM->A03:I
    iput v3, v4, $MENU_ITEM->A04:I
    iget v0, v5, $ITEM_BUILDER->A02:I
    iput v0, v4, $MENU_ITEM->A02:I
    iget v0, v5, $ITEM_BUILDER->A01:I
    iput v0, v4, $MENU_ITEM->A01:I
    iget v0, v5, $ITEM_BUILDER->A00:I
    iput v0, v4, $MENU_ITEM->A00:I
    iput-object v1, v4, $MENU_ITEM->A07:Ljava/lang/CharSequence;
    iget-object v0, v5, $ITEM_BUILDER->A07:Ljava/lang/String;
    iput-object v0, v4, $MENU_ITEM->A08:Ljava/lang/String;
    return-void
""".trimIndent()

private val SAVE_ROW_BODY = """
    new-instance v1, $ITEM_BUILDER
    invoke-direct {v1}, $OBJECT-><init>()V
    const v0, 0x7f142ad3
    iput v0, v1, $ITEM_BUILDER->A04:I
    const v0, $ICON
    iput v0, v1, $ITEM_BUILDER->A02:I
    const-string v0, "$MENU_SAVE_VIDEO"
    iput-object v0, v1, $ITEM_BUILDER->A07:Ljava/lang/String;
    new-instance v0, $MENU_ITEM
    invoke-direct {v0, v1}, $MENU_ITEM-><init>($ITEM_BUILDER)V
    return-object v0
""".trimIndent()

private val SHEET_BODY = """
    move-object/from16 v5, v20
    move-object/from16 v4, v24
    move-object v0, v4
    invoke-interface {v0}, $MODEL_GETTER
    move-result-object v0
    if-eqz v5, :none
    new-instance v8, $PARAMS_BUILDER
    invoke-direct {v8}, $PARAMS_BUILDER-><init>()V
    new-instance v0, $MENU_PARAMS
    invoke-direct {v0, v8}, $MENU_PARAMS-><init>($PARAMS_BUILDER)V
    new-instance v8, $MENU_FRAGMENT
    new-instance v10, $SHEET_TAP
    invoke-direct {v10}, $SHEET_TAP-><init>()V
    iput-object v10, v8, $MENU_FRAGMENT->A02:LX/9wt;
    iput-object v5, v8, $MENU_FRAGMENT->A01:Landroid/content/DialogInterface${'$'}OnDismissListener;
    const-string v0, "$MORE_SHEET_TAG"
    :none
    return-void
""".trimIndent()

private val SHEET_TAP_BODY = """
    iget v0, v6, $SHEET_TAP->${'$'}t:I
    if-eqz v0, :tap
    iget-object v0, v6, $SHEET_TAP->A03:$OBJECT
    check-cast v0, LX/6W8;
    const/4 v0, 0x0
    return v0
    :tap
    iget-object v0, v6, $SHEET_TAP->A03:$OBJECT
    check-cast v0, $SHEET
    iget v2, v7, $MENU_ITEM->A03:I
    iget-object v5, v6, $SHEET_TAP->A01:$OBJECT
    check-cast v5, $HOLD_TYPE
    $LISTENER_CALL
    const/4 v0, 0x1
    return v0
""".trimIndent()

private val CASTER_BODY = """
    invoke-interface {v10}, $MODEL_GETTER
    move-result-object v9
    const-string v0, "$AUDIO_MESSAGE_CAST"
    invoke-static {v9, v0}, LX/Zkv;->A0n($OBJECT${'L'}java/lang/String;)V
    move-object v8, v9
    check-cast v8, $AUDIO_MESSAGE
    return-void
""".trimIndent()

// One 591 armeabi-v7a build merges a callback that was handed the model earlier into a body with others, cast and all.
private const val MERGED_TAKE = "LX/PZZ;"
private val MERGED_TAKE_BODY = """
    const/4 v4, 0x0
    iget-object v5, v8, $MERGED_TAKE->A01:$OBJECT
    check-cast v5, $ROW_MODEL
    const-string v0, "$AUDIO_MESSAGE_CAST"
    invoke-static {v5, v0}, LX/Zkv;->A0n($OBJECT${'L'}java/lang/String;)V
    check-cast v5, LX/PYl;
    return-void
""".trimIndent()

// 587's reader takes the message and a name, no session, and asks the classifier's static step itself.
private val READ_AUDIO = "$READER->A0A(${MESSAGE}Ljava/lang/String;)$MENU_AUDIO_DATA"
private val CLASSIFY = "$CLASSIFIER->A00($CLASSIFIER$MESSAGE)$KIND"
private val ASK = "$CLASSIFIER->A01($FB_USER_SESSION$MESSAGE)$KIND"

private val PREFETCH_BODY = """
    iget-object v0, v2, $PREFETCHER->A00:$HOLDER
    invoke-static {v0}, $HOLDER->A0E($HOLDER)$OBJECT
    move-result-object v1
    check-cast v1, $READER
    const/4 v0, 0x0
    invoke-virtual {v1, v4, v0}, $READ_AUDIO
    move-result-object v0
    if-eqz v0, :none
    iget-object v0, v0, $MENU_AUDIO_DATA->A01:$URI
    :none
    return-void
""".trimIndent()

private val READ_BODY = """
    iget-object v0, v3, $READER->A08:$CLASSIFIER
    invoke-static {v0, v4}, $CLASSIFY
    move-result-object v1
    sget-object v0, $KIND->A03:$KIND
    if-ne v1, v0, :other
    :other
    const/4 v0, 0x0
    return-object v0
""".trimIndent()

private fun field(owner: String, name: String, type: String, flags: Int = PUBLIC) = ImmutableField(owner, name, type, flags, null, null, null)
private fun constructor(owner: String, parameters: String = "", registers: Int = 1 + parameters.length.coerceAtMost(1)) =
    fixtureMethod("$owner-><init>($parameters)V", "return-void", registers)

private fun rowsMethod(body: String = ROWS_BODY) = fixtureMethod(MENU_ROWS_CTOR, body, 7)
private fun tapMethod(id: String = MENU_TAP, body: String = TAP_BODY, flags: Int = PUBLIC) = fixtureMethod(id, body, 23, flags)
private fun tapClass(method: Method = tapMethod(), fieldFlags: Int = PUBLIC, flags: Int = PUBLIC, handler: String = HANDLER) =
    fixtureClass(TAP_OWNER, listOf(method), extraFields = listOf(field(TAP_OWNER, "A00", handler, fieldFlags)), flags = flags)
private fun handlerClass(sessionFlags: Int = PUBLIC, flags: Int = PUBLIC, sessions: Int = 1) = fixtureClass(HANDLER, extraFields = (0 until sessions).map {
    field(HANDLER, "A0h$it", FB_USER_SESSION, sessionFlags)
}, flags = flags)
private fun itemClass(body: String = ITEM_BODY) = fixtureClass(MENU_ITEM, listOf(fixtureMethod("$MENU_ITEM-><init>($ITEM_BUILDER)V", body, 6),
    constructor(MENU_ITEM, "Landroid/os/Parcel;", 2)), extraFields = listOf(field(MENU_ITEM, "A03", "I")))
private fun itemBuilderClass(idFlags: Int = PUBLIC, withConstructor: Boolean = true) = fixtureClass(ITEM_BUILDER,
    if (withConstructor) listOf(constructor(ITEM_BUILDER)) else emptyList(), extraFields = listOf(
        field(ITEM_BUILDER, "A00", "I"), field(ITEM_BUILDER, "A01", "I"), field(ITEM_BUILDER, "A02", "I"), field(ITEM_BUILDER, "A03", "I", idFlags),
        field(ITEM_BUILDER, "A04", "I"), field(ITEM_BUILDER, "A06", "Ljava/lang/CharSequence;"), field(ITEM_BUILDER, "A07", "Ljava/lang/String;"),
    ))
private fun saveRowClass(body: String = SAVE_ROW_BODY) = fixtureClass(SAVE_ROW_OWNER, listOf(fixtureMethod("$SAVE_ROW_OWNER->AWT()$MENU_ITEM", body, 3)))
private fun fetcherClass(withConstructor: Boolean = true, fieldFlags: Int = PUBLIC) = fixtureClass(AUDIO_FETCHER,
    saveVoiceFixture().single().methods.toList() + if (withConstructor) listOf(constructor(AUDIO_FETCHER)) else emptyList(),
    extraFields = listOf(field(AUDIO_FETCHER, "A0B", PREFETCHER, fieldFlags)))
private fun requestClass(parameters: String = "Z$URI") = fixtureClass(AUDIO_REQUEST, listOf(constructor(AUDIO_REQUEST, parameters, 3)))
private fun prefetcherClass(body: String = PREFETCH_BODY) = fixtureClass(PREFETCHER,
    listOf(fixtureMethod("$PREFETCHER->A01($FB_USER_SESSION$MESSAGE)V", body, 5)), extraFields = listOf(field(PREFETCHER, "A00", HOLDER)))
private fun holderClass(flags: Int = PUBLIC_STATIC) = fixtureClass(HOLDER, listOf(fixtureMethod("$HOLDER->A0E($HOLDER)$OBJECT", "const/4 v0, 0x0\nreturn-object v0", 2, flags)))
private fun readerClass(body: String = READ_BODY) = fixtureClass(READER, listOf(fixtureMethod(READ_AUDIO, body, 6)), extraFields = listOf(field(READER, "A08", CLASSIFIER)))
private fun classifierClass(withStep: Boolean = true, secondStep: Boolean = false) = fixtureClass(CLASSIFIER,
    (if (withStep) listOf(fixtureMethod(CLASSIFY, "const/4 v0, 0x0\nreturn-object v0", 3, PUBLIC_STATIC)) else emptyList()) +
        (if (secondStep) listOf(fixtureMethod(CLASSIFY.replace("->A00(", "->A04("), "const/4 v0, 0x0\nreturn-object v0", 3, PUBLIC_STATIC)) else emptyList()) +
        fixtureMethod(ASK, "invoke-static {v1, v3}, $CLASSIFY\nmove-result-object v0\nreturn-object v0", 4))
private fun kindClass(fieldType: String = KIND) = fixtureClass(KIND, extraFields = listOf(field(KIND, "A03", fieldType, PUBLIC_STATIC)))
private fun audioDataClass(uriFlags: Int = PUBLIC) = fixtureClass(MENU_AUDIO_DATA, extraFields = listOf(field(MENU_AUDIO_DATA, "A01", URI, uriFlags)))
private fun sheetMethod(body: String = SHEET_BODY, registers: Int = 25, flags: Int = PUBLIC) = fixtureMethod(MENU_SHEET, body, registers, flags)
private fun sheetClass(method: Method = sheetMethod(), sessionFlags: Int = PUBLIC, sessions: Int = 1, flags: Int = PUBLIC) = fixtureClass(SHEET, listOf(method),
    extraFields = (0 until sessions).map { field(SHEET, "A01$it", FB_USER_SESSION, sessionFlags) }, flags = flags)
private fun sheetBuilderClass(addFlags: Int = PUBLIC) = fixtureClass(PARAMS_BUILDER, listOf(constructor(PARAMS_BUILDER),
    fixtureMethod("$PARAMS_BUILDER->A00($MENU_ITEM)V", "return-void", 2, addFlags)))
private fun sheetTapMethod(body: String = SHEET_TAP_BODY, registers: Int = 9) = fixtureMethod(MENU_SHEET_TAP, body, registers)
private fun sheetTapClass(method: Method = sheetTapMethod(), fieldFlags: Int = PUBLIC, flags: Int = PUBLIC) = fixtureClass(SHEET_TAP, listOf(method, constructor(SHEET_TAP)),
    extraFields = listOf(field(SHEET_TAP, "A01", OBJECT, fieldFlags), field(SHEET_TAP, "A03", OBJECT), field(SHEET_TAP, "${'$'}t", "I")), flags = flags)
private fun holdClass(modelFlags: Int = PUBLIC) = fixtureClass(HOLD_TYPE, listOf(fixtureMethod(MODEL_GETTER, "const/4 v0, 0x0\nreturn-object v0", 2, modelFlags)))
private fun audioMessageClass(uriFlags: Int = PUBLIC, uris: Int = 1, flags: Int = PUBLIC, superclass: String = OBJECT) = fixtureClass(AUDIO_MESSAGE,
    extraFields = (0 until uris).map { field(AUDIO_MESSAGE, "A0$it", URI, uriFlags) }, flags = flags, superclass = superclass)
private fun casterClass(body: String = CASTER_BODY) = fixtureClass(CASTER, listOf(fixtureMethod("$CASTER->A00($HOLD_TYPE)V", body, 11, PUBLIC_STATIC)))

// #399: the voice bubble's transcript, as 591 (348119500) keeps it: the audio message's abstract base hands out its plugin
// data by key, and the transcript's data holds its state enum and its words.
private const val AUDIO_BASE = "LX/Tq0;"
private const val TRANSCRIPT_STATE = "LX/Tq1;"
private const val TRANSCRIPT_DATA = "LX/Tq2;"
private const val TRANSCRIPT_KEY = "LX/Tq3;"
private const val TRANSCRIPT_BUBBLE = "LX/Tq4;"
private const val TRANSCRIPT_GETTER = "$AUDIO_BASE->CZl(LX/Tq5;)LX/Tq6;"
private val TRANSCRIPT_NAMES = listOf("READY", "IN_PROGRESS", "ERROR", "SUCCESS", "UNSUPPORTED_LANGUAGE")
private val TRANSCRIPT_BUBBLE_BODY = """
    sget-object v1, $TRANSCRIPT_KEY->A00:$TRANSCRIPT_KEY
    invoke-virtual {v2, v1}, $TRANSCRIPT_GETTER
    move-result-object v0
    check-cast v0, $TRANSCRIPT_DATA
    return-void
""".trimIndent()

private fun transcriptPieces(bubble: String = TRANSCRIPT_BUBBLE_BODY, names: List<String> = TRANSCRIPT_NAMES, dataFlags: Int = PUBLIC,
    keyFlags: Int = PUBLIC_STATIC): List<MutableClass> = listOf(
    fixtureClass(AUDIO_BASE, listOf(fixtureMethod(TRANSCRIPT_GETTER, "const/4 v0, 0x0\nreturn-object v0", 2, PUBLIC or AccessFlags.FINAL.value)),
        flags = PUBLIC or AccessFlags.ABSTRACT.value),
    fixtureClass(TRANSCRIPT_STATE, listOf(fixtureMethod("$TRANSCRIPT_STATE-><clinit>()V", names.joinToString("\n") { "const-string v0, \"$it\"" } + "\nreturn-void", 1,
        AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value)), superclass = "Ljava/lang/Enum;",
        flags = PUBLIC or AccessFlags.FINAL.value or AccessFlags.ENUM.value),
    fixtureClass(TRANSCRIPT_DATA, extraFields = listOf(field(TRANSCRIPT_DATA, "A00", TRANSCRIPT_STATE), field(TRANSCRIPT_DATA, "A01", "Ljava/lang/String;")), flags = dataFlags),
    fixtureClass(TRANSCRIPT_KEY, extraFields = listOf(field(TRANSCRIPT_KEY, "A00", TRANSCRIPT_KEY, keyFlags))),
    fixtureClass(TRANSCRIPT_BUBBLE, listOf(fixtureMethod("$TRANSCRIPT_BUBBLE->A00($AUDIO_BASE)V", bubble, 3, PUBLIC_STATIC))),
)

/** The row's pieces with the transcript's beside them, the audio message extending the base its getter is on. */
private fun transcriptFixture(pieces: List<MutableClass> = transcriptPieces()) =
    saveVoiceMenuFixture(audioMessageClass(superclass = AUDIO_BASE)) + pieces

/** Every piece the row needs, each cut down to what every build shares. A piece passed in takes the place of the one of its type. */
internal fun saveVoiceMenuFixture(vararg changed: MutableClass): List<MutableClass> {
    val swapped = changed.associateBy { it.type }
    return listOf(
        fixtureClass(MENU_PARAMS, listOf(rowsMethod())), tapClass(), handlerClass(), itemClass(), itemBuilderClass(), saveRowClass(), fetcherClass(), requestClass(),
        prefetcherClass(), holderClass(), readerClass(), classifierClass(), kindClass(), audioDataClass(), fixtureClass(MESSAGE),
        sheetClass(), sheetBuilderClass(), sheetTapClass(), holdClass(), audioMessageClass(), casterClass(),
    ).map { swapped[it.type] ?: it }
}

internal fun saveVoiceMenuStub(id: String): MutableMethod {
    val words = if (id == SAVE_VOICE_MENU_ROW || id == SAVE_VOICE_MENU_FETCH || id == SAVE_VOICE_MENU_ADD_ROW || id == SAVE_VOICE_MENU_FETCH_URI) 3 else 2
    val body = if (id == SAVE_VOICE_MENU_ROW_ID || id == SAVE_VOICE_MENU_IS_VOICE || id == SAVE_VOICE_MENU_ADD_ROW) "const/4 v0, 0x0\nreturn v0" else "const/4 v0, 0x0\nreturn-object v0"
    return fixtureMethod(id, body, words, AccessFlags.STATIC.value)
}

private fun Method.code(): List<Instruction> = implementation!!.instructions.toList()
private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference?.toString()
private fun Instruction.arguments() = (this as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount) }

class SaveVoiceMenuTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
        saveVoiceMenuRecipe = null
        activeStringTables = emptyMap()
    }

    private fun found(classes: List<MutableClass>) = findControls(classes).getValue(SAVE_VOICE_MENU).map { it.hookId() }.toSet()

    @Test fun theMenuAndItsTapAreFoundByTheirShape() {
        assertEquals(setOf(MENU_ROWS_CTOR, MENU_TAP, MENU_SHEET, MENU_SHEET_TAP), found(saveVoiceMenuFixture()))
        validateControls(findControls(saveVoiceMenuFixture()), setOf(SAVE_VOICE_MENU))
    }

    @Test fun everyPieceComesFromMessengersOwnCode() {
        val recipe = assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture()))
        assertEquals(ITEM_BUILDER, recipe.builder)
        assertEquals("$ITEM_BUILDER->A03:I", recipe.builderId)
        assertEquals("$ITEM_BUILDER->A06:Ljava/lang/CharSequence;", recipe.builderTitle)
        assertEquals("$ITEM_BUILDER->A02:I", recipe.builderIcon)
        assertEquals("$ITEM_BUILDER->A07:Ljava/lang/String;", recipe.builderTag)
        assertEquals("$MENU_ITEM->A03:I", recipe.itemId)
        assertEquals(ICON, recipe.icon)
        assertEquals("$TAP_OWNER->A00:$HANDLER", recipe.tapHandler)
        assertEquals(HANDLER, recipe.handler)
        assertEquals("$HANDLER->A0h0:$FB_USER_SESSION", recipe.session)
        assertEquals(AUDIO_FETCHER, recipe.fetcher)
        assertEquals("$AUDIO_FETCHER->A0B:$PREFETCHER", recipe.prefetcher)
        assertEquals("$PREFETCHER->A00:$HOLDER", recipe.holder)
        assertEquals("$HOLDER->A0E($HOLDER)$OBJECT", recipe.holderGet)
        assertEquals(READER, recipe.reader)
        assertEquals("$READER->A08:$CLASSIFIER", recipe.classifier)
        assertEquals(CLASSIFY, recipe.classify)
        assertEquals("$KIND->A03:$KIND", recipe.audioKind)
        assertEquals(READ_AUDIO, recipe.readAudio)
        assertEquals("$MENU_AUDIO_DATA->A01:$URI", recipe.audioUri)
        assertEquals(AUDIO_REQUEST, recipe.request)
        assertEquals(VOICE_DOWNLOAD, recipe.download)
        assertEquals(MENU_SHEET, recipe.sheet.hookId())
        assertEquals(MENU_SHEET_TAP, recipe.sheetTap.hookId())
        assertEquals(PARAMS_BUILDER, recipe.sheetBuilder)
        assertEquals("$PARAMS_BUILDER->A00($MENU_ITEM)V", recipe.addRow)
        assertEquals(SHEET_TAP, recipe.sheetTapClass)
        assertEquals("$SHEET_TAP->A03:$OBJECT", recipe.sheetField)
        assertEquals("$SHEET_TAP->A01:$OBJECT", recipe.heldField)
        assertEquals(SHEET, recipe.sheetClass)
        assertEquals("$SHEET->A010:$FB_USER_SESSION", recipe.sheetSession)
        assertEquals(HOLD_TYPE, recipe.holdClass)
        assertEquals(MODEL_GETTER, recipe.rowModel)
        assertEquals(AUDIO_MESSAGE, recipe.audioMessage)
        assertEquals("$AUDIO_MESSAGE->A00:$URI", recipe.audioMessageUri)
    }

    @Test fun lookalikesAndPiecesItCantReachAreNotTheMenu() {
        val privateField = AccessFlags.PRIVATE.value
        val finalField = PUBLIC or AccessFlags.FINAL.value
        val cases = mapOf(
            "another list copied" to saveVoiceMenuFixture(fixtureClass(MENU_PARAMS, listOf(rowsMethod(ROWS_BODY.replace("A03:Ljava/util/List;", "A03:Ljava/util/Collection;"))))),
            "the copy's result in the list's register" to saveVoiceMenuFixture(fixtureClass(MENU_PARAMS, listOf(rowsMethod(ROWS_BODY.replace("move-result-object v3", "move-result-object v0"))))),
            "no extra on the builder" to saveVoiceMenuFixture(fixtureClass(MENU_PARAMS, listOf(rowsMethod(ROWS_BODY.replace("A01:$OBJECT", "A01:Ljava/lang/String;"))))),
            "a static tap" to saveVoiceMenuFixture(tapClass(tapMethod(flags = PUBLIC_STATIC))),
            "a tap that reads no message" to saveVoiceMenuFixture(tapClass(tapMethod(body = TAP_BODY.replace(MENU_ROW_MESSAGE, "row")))),
            "a tap that overwrites its item first" to saveVoiceMenuFixture(tapClass(tapMethod(body = "const/16 v21, 0x0\n$TAP_BODY"))),
            "a tap with no free register" to saveVoiceMenuFixture(tapClass(tapMethod().starved())),
            "a tap that keeps its handler private" to saveVoiceMenuFixture(tapClass(fieldFlags = privateField)),
            "a tap whose handler could be anything" to saveVoiceMenuFixture(tapClass(tapMethod(body = changed(TAP_BODY, "A00:$HANDLER", "A00:$OBJECT")), handler = OBJECT)),
            "a tap in a private class" to saveVoiceMenuFixture(tapClass(flags = 0)),
            "a private account" to saveVoiceMenuFixture(handlerClass(sessionFlags = privateField)),
            "two accounts" to saveVoiceMenuFixture(handlerClass(sessions = 2)),
            "a private handler" to saveVoiceMenuFixture(handlerClass(flags = 0)),
            "an item that reads four ints" to saveVoiceMenuFixture(itemClass(ITEM_BODY.replace("    iget v0, v5, $ITEM_BUILDER->A00:I\n", "").replace("iget v0, v5, $ITEM_BUILDER->A00:I\n", ""))),
            "an item that keeps no id" to saveVoiceMenuFixture(itemClass(ITEM_BODY.replace("iput v0, v4, $MENU_ITEM->A03:I", "iput v0, v4, $MENU_ITEM->A03:Z"))),
            "an item builder with no constructor" to saveVoiceMenuFixture(itemBuilderClass(withConstructor = false)),
            "an id that can't be set" to saveVoiceMenuFixture(itemBuilderClass(idFlags = finalField)),
            "no Save video row" to saveVoiceMenuFixture().filter { it.type != SAVE_ROW_OWNER },
            "an icon that isn't a constant" to saveVoiceMenuFixture(saveRowClass(SAVE_ROW_BODY.replace("const v0, $ICON", "const/4 v2, 0x0\nmove v0, v2"))),
            "a fetcher with no constructor" to saveVoiceMenuFixture(fetcherClass(withConstructor = false)),
            "a private prefetcher" to saveVoiceMenuFixture(fetcherClass(fieldFlags = privateField)),
            "a request with no constructor" to saveVoiceMenuFixture(requestClass("I$URI")),
            "a prefetch in another order" to saveVoiceMenuFixture(prefetcherClass(PREFETCH_BODY.replace("const/4 v0, 0x0\n", "const/4 v0, 0x0\nconst/4 v0, 0x0\n"))),
            "a holder that isn't static" to saveVoiceMenuFixture(holderClass(PUBLIC)),
            "a reader with no classifier" to saveVoiceMenuFixture(readerClass(changed(READ_BODY, "invoke-static {v0, v4}, $CLASSIFY\nmove-result-object v1", "const/4 v1, 0x0"))),
            "a reader that asks the session step" to saveVoiceMenuFixture(readerClass(changed(READ_BODY, "invoke-static {v0, v4}, $CLASSIFY", "invoke-virtual {v0, v4, v4}, $ASK"))),
            "a reader that asks another class's step" to saveVoiceMenuFixture(readerClass(changed(READ_BODY, "invoke-static {v0, v4}, $CLASSIFY",
                "invoke-static {v0, v4}, ${CLASSIFY.replace("$CLASSIFIER->", "LX/Other;->")}"))),
            "a kind it doesn't compare" to saveVoiceMenuFixture(readerClass(READ_BODY.replace("sget-object v0, $KIND->A03:$KIND", "const/4 v0, 0x0"))),
            "another kind's field" to saveVoiceMenuFixture(readerClass(READ_BODY.replace("sget-object v0, $KIND->A03:$KIND", "sget-object v0, $KIND->A03:$OBJECT"))),
            "no session-free step" to saveVoiceMenuFixture(classifierClass(withStep = false)),
            "two session-free steps" to saveVoiceMenuFixture(classifierClass(secondStep = true)),
            "a private kind" to saveVoiceMenuFixture(kindClass().let { fixtureClass(KIND, extraFields = listOf(field(KIND, "A03", KIND, AccessFlags.PRIVATE.value or AccessFlags.STATIC.value))) }),
            "a private Uri" to saveVoiceMenuFixture(audioDataClass(privateField)),
            "no download" to saveVoiceMenuFixture(fixtureClass(AUDIO_FETCHER, listOf(constructor(AUDIO_FETCHER)), extraFields = listOf(field(AUDIO_FETCHER, "A0B", PREFETCHER)))),
            "a sheet with another tag" to saveVoiceMenuFixture(sheetClass(sheetMethod(changed(SHEET_BODY, MORE_SHEET_TAG, "OTHER_TAG")))),
            "a static sheet" to saveVoiceMenuFixture(sheetClass(sheetMethod(flags = PUBLIC_STATIC))),
            "a sheet that overwrites the hold first" to saveVoiceMenuFixture(sheetClass(sheetMethod(changed(SHEET_BODY, "move-object v0, v4", "const/4 v4, 0x0")))),
            "a sheet that overwrites half the hold" to saveVoiceMenuFixture(sheetClass(sheetMethod(changed(SHEET_BODY, "move-object v0, v4", "const-wide/16 v3, 0x0")))),
            "a sheet that copies the hold after making the builder" to saveVoiceMenuFixture(sheetClass(sheetMethod(changed(changed(SHEET_BODY,
                "move-object/from16 v4, v24\n", ""), "invoke-direct {v8}, $PARAMS_BUILDER-><init>()V\n", "invoke-direct {v8}, $PARAMS_BUILDER-><init>()V\nmove-object/from16 v4, v24\n")))),
            "588's sheet of four parameters" to saveVoiceMenuFixture(sheetClass(fixtureMethod(MENU_SHEET.replace(DRAWER_METADATA, ""),
                changed(SHEET_BODY, "move-object/from16 v4, v24", "move-object/from16 v4, v23"), 24))),
            "a sheet with another map fourth" to saveVoiceMenuFixture(sheetClass(fixtureMethod(MENU_SHEET.replace(DRAWER_METADATA, "Ljava/util/Map;"), SHEET_BODY, 25))),
            "a sheet with no local left" to saveVoiceMenuFixture(sheetClass(sheetMethod().starved())),
            "a builder that isn't made just before its constructor" to saveVoiceMenuFixture(sheetClass(sheetMethod(changed(SHEET_BODY,
                "new-instance v8, $PARAMS_BUILDER\n", "new-instance v8, $PARAMS_BUILDER\nconst/4 v0, 0x0\n")))),
            "a second sheet builder" to saveVoiceMenuFixture(sheetClass(sheetMethod(changed(SHEET_BODY, "new-instance v0, $MENU_PARAMS", "new-instance v0, $PARAMS_BUILDER")))),
            "a sheet in a private class" to saveVoiceMenuFixture(sheetClass(flags = 0)),
            "a sheet's private account" to saveVoiceMenuFixture(sheetClass(sessionFlags = AccessFlags.PRIVATE.value)),
            "a sheet with two accounts" to saveVoiceMenuFixture(sheetClass(sessions = 2)),
            "a builder that adds nothing" to saveVoiceMenuFixture(sheetBuilderClass(addFlags = AccessFlags.PRIVATE.value)),
            "a sheet with no tap on its dialog" to saveVoiceMenuFixture(sheetClass(sheetMethod(changed(SHEET_BODY, "iput-object v10, v8, $MENU_FRAGMENT->A02:LX/9wt;\n", "")))),
            "a sheet tap with no local left" to saveVoiceMenuFixture(sheetTapClass(sheetTapMethod().starved())),
            "a sheet tap that reads no row id" to saveVoiceMenuFixture(sheetTapClass(sheetTapMethod(changed(SHEET_TAP_BODY, "iget v2, v7, $MENU_ITEM->A03:I\n", "")))),
            "a sheet tap that hands on to nothing" to saveVoiceMenuFixture(sheetTapClass(sheetTapMethod(changed(SHEET_TAP_BODY, "$LISTENER_CALL\n", "")))),
            "a sheet tap that hands on to 588's four-parameter listener" to saveVoiceMenuFixture(sheetTapClass(sheetTapMethod(changed(SHEET_TAP_BODY, "$LISTENER_CALL\n",
                "invoke-interface {v3, v2, v1, v5, v0}, $LISTENER->E0d(LX/1RI;LX/5Fw;$ROW$HOLD_TYPE)V\n")))),
            "a sheet tap whose listener's fourth isn't the map" to saveVoiceMenuFixture(sheetTapClass(sheetTapMethod(changed(SHEET_TAP_BODY, DRAWER_METADATA, "Ljava/util/Map;")))),
            "a sheet tap that doesn't read the sheet" to saveVoiceMenuFixture(sheetTapClass(sheetTapMethod(changed(SHEET_TAP_BODY, "check-cast v0, $SHEET\n", "")))),
            "a sheet tap that doesn't read the hold" to saveVoiceMenuFixture(sheetTapClass(sheetTapMethod(changed(SHEET_TAP_BODY, "check-cast v5, $HOLD_TYPE\n", "")))),
            "a sheet tap that keeps the hold private" to saveVoiceMenuFixture(sheetTapClass(fieldFlags = privateField)),
            "a sheet tap in a private class" to saveVoiceMenuFixture(sheetTapClass(flags = 0)),
            "no place that takes a voice message" to saveVoiceMenuFixture().filter { it.type != CASTER },
            "a voice message cast with no row model" to saveVoiceMenuFixture(casterClass(changed(CASTER_BODY, "invoke-interface {v10}, $MODEL_GETTER\nmove-result-object v9", "move-object v9, v10"))),
            "a row model read off a field" to saveVoiceMenuFixture(casterClass(changed(CASTER_BODY, "invoke-interface {v10}, $MODEL_GETTER\nmove-result-object v9",
                "iget-object v9, v10, $HOLD_TYPE->A00:$ROW_MODEL"))),
            "a row model the sheet doesn't read" to saveVoiceMenuFixture(sheetClass(sheetMethod(changed(SHEET_BODY, "invoke-interface {v0}, $MODEL_GETTER\nmove-result-object v0\n", "")))),
            "a voice message cast with nothing cast" to saveVoiceMenuFixture(casterClass(changed(CASTER_BODY, "check-cast v8, $AUDIO_MESSAGE\n", ""))),
            "a private row model" to saveVoiceMenuFixture(holdClass(privateField)),
            "a voice message with no Uri" to saveVoiceMenuFixture(audioMessageClass(uris = 0)),
            "a voice message with two Uris" to saveVoiceMenuFixture(audioMessageClass(uris = 2)),
            "a voice message's private Uri" to saveVoiceMenuFixture(audioMessageClass(uriFlags = privateField)),
            "a private voice message" to saveVoiceMenuFixture(audioMessageClass(flags = 0)),
        )
        for ((case, classes) in cases) {
            assertEquals(emptySet(), found(classes), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(classes), setOf(SAVE_VOICE_MENU)) }
        }
    }

    private fun changed(body: String, old: String, new: String): String {
        val replaced = body.replace(old, new)
        assertTrue(replaced != body, "A lookalike that changes nothing proves nothing: $old")
        return replaced
    }

    @Test fun twoSheetsAreTooManyToTrust() {
        val other = "LX/61A;"
        val second = fixtureClass(other, listOf(fixtureMethod(MENU_SHEET.replace(SHEET, other), SHEET_BODY, 25)), extraFields = listOf(field(other, "A01", FB_USER_SESSION)))
        assertEquals(emptySet(), found(saveVoiceMenuFixture() + second))
    }

    @Test fun twoPlacesThatTakeAVoiceMessageAreTooManyToTrust() {
        val other = "LX/COr;"
        val second = fixtureClass(other, listOf(fixtureMethod("$other->A00($HOLD_TYPE)V", CASTER_BODY, 11, PUBLIC_STATIC)))
        assertEquals(emptySet(), found(saveVoiceMenuFixture() + second))
    }

    private fun mergedTake(body: String = MERGED_TAKE_BODY, parameters: String = "${MERGED_TAKE}I", flags: Int = PUBLIC_STATIC) = fixtureClass(MERGED_TAKE,
        listOf(fixtureMethod("$MERGED_TAKE->A04($parameters)V", body, 10, flags)), extraFields = listOf(field(MERGED_TAKE, "A01", OBJECT)))

    @Test fun anArmv7MergedCallbackThatAlsoNamesTheCastDoesntHideTheRealOne() {
        val classes = saveVoiceMenuFixture() + mergedTake()
        assertEquals(setOf(MENU_ROWS_CTOR, MENU_TAP, MENU_SHEET, MENU_SHEET_TAP), found(classes))
        validateControls(findControls(classes), setOf(SAVE_VOICE_MENU))
        // The menu's pieces still come from the method that asks the held message, not from the merged one's own cast.
        val recipe = assertNotNull(saveVoiceMenuRecipe)
        assertEquals(listOf(MODEL_GETTER, HOLD_TYPE, AUDIO_MESSAGE), listOf(recipe.rowModel, recipe.holdClass, recipe.audioMessage))
        val other = "LX/COr;"
        val cases = mapOf(
            "a second place that asks the held message" to classes + fixtureClass(other, listOf(fixtureMethod("$other->A00($HOLD_TYPE)V", CASTER_BODY, 11, PUBLIC_STATIC))),
            "a merged callback alone" to classes.filter { it.type != CASTER },
            "a callback that isn't merged" to saveVoiceMenuFixture() + mergedTake(parameters = MERGED_TAKE),
            "a callback of its own" to saveVoiceMenuFixture() + mergedTake(parameters = "I", flags = PUBLIC),
            "a merged callback handed another type" to saveVoiceMenuFixture() + mergedTake(changed(MERGED_TAKE_BODY, "check-cast v5, $ROW_MODEL\n", "check-cast v5, $ROW\n")),
            "a merged callback that casts something else" to saveVoiceMenuFixture() + mergedTake(changed(MERGED_TAKE_BODY, "check-cast v5, $ROW_MODEL\n", "check-cast v4, $ROW_MODEL\n")),
            "a merged callback that reads another class" to saveVoiceMenuFixture() + mergedTake(changed(MERGED_TAKE_BODY, "$MERGED_TAKE->A01:$OBJECT", "$HOLD_TYPE->A01:$OBJECT")),
            "a merged callback that names the cast twice" to saveVoiceMenuFixture() + mergedTake(changed(MERGED_TAKE_BODY, "return-void", "const-string v0, \"$AUDIO_MESSAGE_CAST\"\nreturn-void")),
        )
        for ((case, refused) in cases) {
            assertEquals(emptySet(), found(refused), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(refused), setOf(SAVE_VOICE_MENU)) }
        }
    }

    @Test fun twoTapsAreTooManyToTrust() {
        val other = "LX/9qS;"
        val second = fixtureClass(other, listOf(tapMethod(MENU_TAP.replace(TAP_OWNER, other), TAP_BODY.replace(TAP_OWNER, other))),
            extraFields = listOf(field(other, "A00", HANDLER)))
        assertEquals(emptySet(), found(saveVoiceMenuFixture() + second))
    }

    @Test fun a588MergedTapNamesItsHandlerByTheCastAfterItsObjectField() {
        val read = "iget-object v1, v3, $TAP_OWNER->A00:$HANDLER"
        val body = changed(TAP_BODY, read, "iget-object v1, v3, $TAP_OWNER->A00:$OBJECT\ncheck-cast v1, $HANDLER")
        val classes = saveVoiceMenuFixture(tapClass(tapMethod(body = body), handler = OBJECT))
        val recipe = assertNotNull(resolveSaveVoiceMenu(classes))
        assertEquals("$TAP_OWNER->A00:$OBJECT", recipe.tapHandler)
        assertEquals(HANDLER, recipe.handler)
        validateControls(findControls(classes), setOf(SAVE_VOICE_MENU))

        // The cast has to be of what was just read, and nothing may come between them.
        val cases = mapOf(
            "a cast of another register" to changed(body, "check-cast v1, $HANDLER", "check-cast v4, $HANDLER"),
            "a cast one step later" to changed(body, "check-cast v1, $HANDLER", "const/4 v2, 0x0\ncheck-cast v1, $HANDLER"),
        )
        for ((case, changedBody) in cases) {
            val refused = saveVoiceMenuFixture(tapClass(tapMethod(body = changedBody), handler = OBJECT))
            assertEquals(emptySet(), found(refused), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(refused), setOf(SAVE_VOICE_MENU)) }
        }
    }

    @Test fun aModelAskedForThroughARangeCallStillCounts() {
        val caster = casterClass(changed(CASTER_BODY, "invoke-interface {v10}, $MODEL_GETTER", "invoke-interface/range {v10 .. v10}, $MODEL_GETTER"))
        assertEquals(MODEL_GETTER, assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture(caster))).rowModel)
    }

    @Test fun anotherMethodThatOnlyLooksLikeTheTapIsLeftAlone() {
        val other = "LX/9qS;"
        val named = fixtureClass(other, listOf(fixtureMethod("$other->E0b($MENU_ITEM$OBJECT)Z", "const-string v0, \"$MENU_TAP_NAME\"\nconst/4 v0, 0x0\nreturn v0", 5)))
        assertEquals(setOf(MENU_ROWS_CTOR, MENU_TAP, MENU_SHEET, MENU_SHEET_TAP), found(saveVoiceMenuFixture() + named))
    }

    /** A Redex string pool like 587's, cut down to the menu Bundle's two keys under 0x26f and 0x270. */
    private val rowPool = "LX/6pu;->A00(I)Ljava/lang/String;"
    private fun rowPoolClass(key: String = MENU_ROW_MESSAGE) = fixtureClass("LX/6pu;", listOf(fixtureMethod(rowPool, """
        packed-switch p0, :keys
        const-string v0, ""
        return-object v0
        :block
        const-string v0, "manageBlockParam"
        return-object v0
        :row
        const-string v0, "$key"
        return-object v0
        :keys
        .packed-switch 0x26f
            :block
            :row
        .end packed-switch
    """.trimIndent(), 1, PUBLIC_STATIC)))

    /** The tap as the pooled builds read its Bundle: the key from the pool, then the message by it. */
    private fun pooledTapBody(key: Int = 0x270) = changed(TAP_BODY, "const-string v0, \"$MENU_ROW_MESSAGE\"", """
        const/16 v0, $key
        invoke-static {v0}, $rowPool
        move-result-object v0
    """.trimIndent())

    @Test fun aTapCanTakeItsBundleKeyFromAStringPool() {
        val tap = tapClass(tapMethod(body = pooledTapBody()))
        assertEquals(setOf(MENU_ROWS_CTOR, MENU_TAP, MENU_SHEET, MENU_SHEET_TAP), found(saveVoiceMenuFixture(tap) + rowPoolClass()))
        validateControls(findControls(saveVoiceMenuFixture(tap) + rowPoolClass()), setOf(SAVE_VOICE_MENU))

        // The hook still goes in ahead of the handler's name, and the pooled read stays as it was.
        val method = tapMethod(body = pooledTapBody())
        val before = method.code()
        injectControl(SAVE_VOICE_MENU, mapOf(SAVE_VOICE_MENU to listOf(method)))
        val code = method.code()
        val at = before.indexOfFirst { it.reference() == MENU_TAP_NAME }
        assertEquals(SAVE_VOICE_MENU_CLICKED, code[at].reference())
        assertEquals(before.map { it.opcode }, code.filterIndexed { i, _ -> i !in at until at + 5 }.map { it.opcode })

        val cases = mapOf(
            "a pool that answers another key" to saveVoiceMenuFixture(tap) + rowPoolClass("row"),
            "a key the pool doesn't have" to saveVoiceMenuFixture(tapClass(tapMethod(body = pooledTapBody(0x271)))) + rowPoolClass(),
            "no pool" to saveVoiceMenuFixture(tap),
            "a pooled key read as something else" to
                saveVoiceMenuFixture(tapClass(tapMethod(body = changed(pooledTapBody(), "check-cast v12, $MESSAGE", "check-cast v12, $OBJECT")))) + rowPoolClass(),
        )
        for ((case, classes) in cases) {
            assertEquals(emptySet(), found(classes), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(classes), setOf(SAVE_VOICE_MENU)) }
        }
    }

    /** 590's string table Save video's row reads its tag from, cut down to two tags under 0x930 and 0x931. */
    private val tagPool = "LX/8Uu;->A00(I)Ljava/lang/String;"
    private fun tagPoolClass() = fixtureClass("LX/8Uu;", listOf(fixtureMethod(tagPool, """
        packed-switch p0, :keys
        const-string v0, ""
        return-object v0
        :image
        const-string v0, "save_image"
        return-object v0
        :video
        const-string v0, "$MENU_SAVE_VIDEO"
        return-object v0
        :keys
        .packed-switch 0x930
            :image
            :video
        .end packed-switch
    """.trimIndent(), 1, PUBLIC_STATIC)))

    private fun pooledSaveRow(key: Int) = saveRowClass(changed(SAVE_ROW_BODY, "const-string v0, \"$MENU_SAVE_VIDEO\"",
        "const/16 v0, $key\ninvoke-static {v0}, $tagPool\nmove-result-object v0"))

    // 590 (LX/V0N;->Ai8) looks Save video's tag up in a string table. A whole scan reads the build's tables only after its
    // shared walk, so the walk's row check can't hang on the tag, or a patch run would find no row on 590.
    @Test fun aSaveVideoRowWhoseTagComesFromAStringTableIsFoundByAWholeScan() {
        assertEquals(setOf(MENU_ROWS_CTOR, MENU_TAP, MENU_SHEET, MENU_SHEET_TAP), found(saveVoiceMenuFixture(pooledSaveRow(0x931)) + tagPoolClass()))
        validateControls(findControls(saveVoiceMenuFixture(pooledSaveRow(0x931)) + tagPoolClass()), setOf(SAVE_VOICE_MENU))
        val cases = mapOf(
            "a key for another tag" to saveVoiceMenuFixture(pooledSaveRow(0x930)) + tagPoolClass(),
            "no table" to saveVoiceMenuFixture(pooledSaveRow(0x931)),
        )
        for ((case, classes) in cases) {
            assertEquals(emptySet(), found(classes), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(classes), setOf(SAVE_VOICE_MENU)) }
        }
    }

    /** 591's string table the voice message cast reads its message from, cut down to two under 0x32b and 0x32c. */
    private val castPool = "LX/000;->A00(I)Ljava/lang/String;"
    private fun castPoolClass() = fixtureClass("LX/000;", listOf(fixtureMethod(castPool, """
        packed-switch p0, :keys
        const-string v0, ""
        return-object v0
        :photo
        const-string v0, "null cannot be cast to non-null type com.facebook.xapp.messaging.threadview.model.photo.PhotoMessage"
        return-object v0
        :audio
        const-string v0, "$AUDIO_MESSAGE_CAST"
        return-object v0
        :keys
        .packed-switch 0x32b
            :photo
            :audio
        .end packed-switch
    """.trimIndent(), 1, PUBLIC_STATIC)))

    private fun pooledCaster(key: Int = 0x32c) = casterClass(changed(CASTER_BODY, "const-string v0, \"$AUDIO_MESSAGE_CAST\"",
        "const/16 v0, $key\ninvoke-static {v0}, $castPool\nmove-result-object v0"))

    @Test fun a591CastWhoseMessageComesFromAStringTableIsFoundByAWholeScan() {
        val classes = saveVoiceMenuFixture(pooledCaster()) + castPoolClass()
        assertEquals(setOf(MENU_ROWS_CTOR, MENU_TAP, MENU_SHEET, MENU_SHEET_TAP), found(classes))
        validateControls(findControls(classes), setOf(SAVE_VOICE_MENU))
        val recipe = assertNotNull(saveVoiceMenuRecipe)
        assertEquals(listOf(MODEL_GETTER, HOLD_TYPE, AUDIO_MESSAGE), listOf(recipe.rowModel, recipe.holdClass, recipe.audioMessage))
        val other = "LX/COr;"
        val cases = mapOf(
            "a key for another cast" to saveVoiceMenuFixture(pooledCaster(0x32b)) + castPoolClass(),
            "no table" to saveVoiceMenuFixture(pooledCaster()),
            "a second place that names the cast itself" to classes + fixtureClass(other, listOf(fixtureMethod("$other->A00($HOLD_TYPE)V", CASTER_BODY, 11, PUBLIC_STATIC))),
            "no row model before the lookup" to saveVoiceMenuFixture(casterClass(changed(
                changed(CASTER_BODY, "const-string v0, \"$AUDIO_MESSAGE_CAST\"", "const/16 v0, 0x32c\ninvoke-static {v0}, $castPool\nmove-result-object v0"),
                "invoke-interface {v10}, $MODEL_GETTER\nmove-result-object v9", "move-object v9, v10"))) + castPoolClass(),
        )
        for ((case, refused) in cases) {
            assertEquals(emptySet(), found(refused), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(refused), setOf(SAVE_VOICE_MENU)) }
        }
    }

    @Test fun aNewMenusRowsPassTheExtensionOnTheirWayIntoTheMenu() {
        val method = rowsMethod()
        val before = method.code()
        injectControl(SAVE_VOICE_MENU, mapOf(SAVE_VOICE_MENU to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 3, code.size)
        val at = before.indexOfFirst { it.reference() == COPY_OF }

        assertEquals(Opcode.IGET_OBJECT, code[at].opcode)
        assertEquals("$PARAMS_BUILDER->A01:$OBJECT", code[at].reference())
        assertEquals(3, (code[at] as TwoRegisterInstruction).registerA, "The copy's result register holds nothing yet")
        assertEquals(6, (code[at] as TwoRegisterInstruction).registerB)
        assertEquals(SAVE_VOICE_MENU_ROWS, code[at + 1].reference())
        assertEquals(listOf(0, 3), code[at + 1].arguments())
        assertEquals(Opcode.MOVE_RESULT_OBJECT, code[at + 2].opcode)
        assertEquals(0, (code[at + 2] as OneRegisterInstruction).registerA)
        assertEquals(COPY_OF, code[at + 3].reference())
        assertEquals(listOf(0), code[at + 3].arguments(), "The menu copies what the extension gave back")
        // Everything else is Messenger's own code, unchanged.
        assertEquals(before.map { it.opcode }, code.filterIndexed { i, _ -> i !in at until at + 3 }.map { it.opcode })
    }

    @Test fun theExtensionHearsAboutATapBeforeMessengerStartsOnIt() {
        val method = tapMethod()
        val before = method.code()
        injectControl(SAVE_VOICE_MENU, mapOf(SAVE_VOICE_MENU to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 5, code.size)
        val at = before.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == MENU_TAP_NAME }

        val call = code[at]
        assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
        assertEquals(SAVE_VOICE_MENU_CLICKED, call.reference())
        assertEquals(20, (call as RegisterRangeInstruction).startRegister, "This, the row and the Bundle")
        assertEquals(3, call.registerCount)
        assertEquals(Opcode.MOVE_RESULT, code[at + 1].opcode)
        assertEquals(0, (code[at + 1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_EQZ, code[at + 2].opcode)
        assertEquals(at + 5, code.branchTarget(at + 2), "Any other row goes on to Messenger's own code")
        assertEquals(Opcode.CONST_4, code[at + 3].opcode)
        assertEquals(1, (code[at + 3] as NarrowLiteralInstruction).narrowLiteral, "Ours counts as handled")
        assertEquals(Opcode.RETURN, code[at + 4].opcode)
        assertEquals(MENU_TAP_NAME, code[at + 5].reference())
        // Messenger's own check that there's a Bundle still goes to its own way out.
        val skip = code.indexOfLast { it.opcode == Opcode.IF_EQZ }
        assertTrue(skip > at + 5)
        assertEquals(code.indexOfLast { it.opcode == Opcode.CONST_4 }, code.branchTarget(skip))
    }

    @Test fun aNewSheetTellsTheExtensionWhileItsStillEmpty() {
        val method = sheetMethod()
        val before = method.code()
        injectControl(SAVE_VOICE_MENU, mapOf(SAVE_VOICE_MENU to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 1, code.size)
        val made = before.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && it.reference() == PARAMS_BUILDER }
        assertEquals("$PARAMS_BUILDER-><init>()V", code[made + 1].reference())
        assertEquals(SAVE_VOICE_MENU_SHEET_ROW, code[made + 2].reference())
        assertEquals(listOf(8, 4), code[made + 2].arguments(), "The builder and the copy of the hold")
        assertEquals(before.map { it.opcode }, code.filterIndexed { i, _ -> i != made + 2 }.map { it.opcode })
    }

    @Test fun theExtensionHearsAboutASheetTapBeforeMessengerLooksAtIt() {
        val method = sheetTapMethod()
        val before = method.code()
        injectControl(SAVE_VOICE_MENU, mapOf(SAVE_VOICE_MENU to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 5, code.size)
        val call = code[0]
        assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
        assertEquals(SAVE_VOICE_MENU_SHEET_CLICKED, call.reference())
        assertEquals(6, (call as RegisterRangeInstruction).startRegister, "This and the row")
        assertEquals(2, call.registerCount)
        assertEquals(Opcode.MOVE_RESULT, code[1].opcode)
        assertEquals(0, (code[1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_EQZ, code[2].opcode)
        assertEquals(5, code.branchTarget(2), "Any other row goes on to Messenger's own code")
        assertEquals(Opcode.CONST_4, code[3].opcode)
        assertEquals(1, (code[3] as NarrowLiteralInstruction).narrowLiteral, "Ours counts as handled")
        assertEquals(Opcode.RETURN, code[4].opcode)
        assertEquals(before.map { it.opcode }, code.drop(5).map { it.opcode })
    }

    @Test fun anUnusableMethodRefusesTheSwitchBeforeAnyEdit() {
        val cases = mapOf(
            "another constructor" to fixtureMethod("$MENU_PARAMS-><init>(Landroid/os/Parcel;)V", "return-void", 2),
            "a tap that reads no message" to tapMethod(body = TAP_BODY.replace(MENU_ROW_MESSAGE, "row")),
            "a sheet tap with no local" to sheetTapMethod(registers = 3),
            "a sheet with no tag" to sheetMethod(SHEET_BODY.replace(MORE_SHEET_TAG, "OTHER_TAG")),
            "the download" to saveVoiceFixture().single().methods.first().let { MutableMethod(it) },
        )
        for ((case, bad) in cases) {
            val before = bad.code()
            assertFailsWith<PatchException>(case) { injectControl(SAVE_VOICE_MENU, mapOf(SAVE_VOICE_MENU to listOf(bad))) }
            assertEquals(before, bad.code(), case)
        }
    }

    private fun built(id: String): List<String> {
        val recipe = assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture()))
        return saveVoiceMenuBuilder(saveVoiceMenuStub(id), recipe).code().mapNotNull { it.reference() }
    }

    @Test fun theRowIsBuiltTheWayMessengerBuildsItsSaveVideoRow() {
        val recipe = assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture()))
        val row = saveVoiceMenuBuilder(saveVoiceMenuStub(SAVE_VOICE_MENU_ROW), recipe)
        assertEquals(listOf(ITEM_BUILDER, "$ITEM_BUILDER-><init>()V", recipe.builderId, recipe.builderTitle, recipe.builderIcon, MENU_SAVE_VIDEO, recipe.builderTag,
            MENU_ITEM, "$MENU_ITEM-><init>($ITEM_BUILDER)V"), row.code().mapNotNull { it.reference() })
        assertEquals(ICON, row.code().firstNotNullOf { it as? NarrowLiteralInstruction }.narrowLiteral)
        assertEquals(4, row.implementation!!.registerCount)
    }

    @Test fun theOtherStubsReadWhatTheRecipeSays() {
        val recipe = assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture()))
        assertEquals(listOf(MENU_ITEM, recipe.itemId), built(SAVE_VOICE_MENU_ROW_ID))
        assertEquals(listOf(TAP_OWNER, recipe.tapHandler, HANDLER, recipe.session), built(SAVE_VOICE_MENU_SESSION))
        assertEquals(listOf(AUDIO_FETCHER, "$AUDIO_FETCHER-><init>()V", recipe.prefetcher, recipe.holder, recipe.holderGet, READER, recipe.classifier, MESSAGE,
            CLASSIFY, recipe.audioKind), built(SAVE_VOICE_MENU_IS_VOICE))
        assertEquals(listOf(AUDIO_FETCHER, "$AUDIO_FETCHER-><init>()V", recipe.prefetcher, recipe.holder, recipe.holderGet, READER, FB_USER_SESSION, MESSAGE, READ_AUDIO,
            recipe.audioUri, AUDIO_REQUEST, "$AUDIO_REQUEST-><init>(Z$URI)V", VOICE_DOWNLOAD), built(SAVE_VOICE_MENU_FETCH))
        assertEquals(listOf(PARAMS_BUILDER, MENU_ITEM, recipe.addRow), built(SAVE_VOICE_MENU_ADD_ROW))
        assertEquals(listOf(SHEET_TAP, recipe.heldField), built(SAVE_VOICE_MENU_HELD))
        assertEquals(listOf(SHEET_TAP, recipe.sheetField, SHEET, recipe.sheetSession), built(SAVE_VOICE_MENU_SHEET_SESSION))
        assertEquals(listOf(HOLD_TYPE, HOLD_TYPE, recipe.rowModel, AUDIO_MESSAGE, AUDIO_MESSAGE, recipe.audioMessageUri), built(SAVE_VOICE_MENU_VOICE_URI))
        assertEquals(listOf(AUDIO_FETCHER, "$AUDIO_FETCHER-><init>()V", FB_USER_SESSION, AUDIO_REQUEST, "$AUDIO_REQUEST-><init>(Z$URI)V", VOICE_DOWNLOAD), built(SAVE_VOICE_MENU_FETCH_URI))
    }

    @Test fun aSheetFetchAsksForTheFileAsAPlayWouldNotAsAPrefetch() {
        val recipe = assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture()))
        val code = saveVoiceMenuBuilder(saveVoiceMenuStub(SAVE_VOICE_MENU_FETCH_URI), recipe).code()
        val make = code.indexOfFirst { it.reference() == "$AUDIO_REQUEST-><init>(Z$URI)V" }
        val flag = code[make - 1] as NarrowLiteralInstruction
        assertEquals(0, flag.narrowLiteral)
        assertEquals((flag as OneRegisterInstruction).registerA, code[make].arguments()[1])
    }

    @Test fun aFetchAsksForTheFileAsAPlayWouldNotAsAPrefetch() {
        val recipe = assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture()))
        val code = saveVoiceMenuBuilder(saveVoiceMenuStub(SAVE_VOICE_MENU_FETCH), recipe).code()
        val make = code.indexOfFirst { it.reference() == "$AUDIO_REQUEST-><init>(Z$URI)V" }
        val flag = code[make - 1] as NarrowLiteralInstruction
        assertEquals(0, flag.narrowLiteral)
        assertEquals((flag as OneRegisterInstruction).registerA, code[make].arguments()[1])
    }

    @Test fun aFetchHandsTheReaderTheMessageAndNoName() {
        val recipe = assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture()))
        val fetch = saveVoiceMenuBuilder(saveVoiceMenuStub(SAVE_VOICE_MENU_FETCH), recipe)
        val code = fetch.code()
        val read = code.indexOfFirst { it.reference() == READ_AUDIO }
        // The reader, the message (p1) and the null name, as many as 587's reader takes with its receiver.
        assertEquals(listOf(1, fetch.implementation!!.registerCount - 1, 2), code[read].arguments())
        assertEquals(0, (code[read - 1] as NarrowLiteralInstruction).narrowLiteral)
    }

    @Test fun aChangedStubStopsThePatch() {
        val recipe = assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture()))
        val flags = AccessFlags.STATIC.value
        val cases = mapOf(
            "a real body" to fixtureMethod(SAVE_VOICE_MENU_ROW, "const/4 v0, 0x1\nreturn-object v0", 3, flags),
            "a longer body" to fixtureMethod(SAVE_VOICE_MENU_ROW_ID, "const/4 v0, 0x0\nconst/4 v0, 0x0\nreturn v0", 2, flags),
            "not static" to fixtureMethod(SAVE_VOICE_MENU_SESSION, "const/4 v0, 0x0\nreturn-object v0", 2, PUBLIC),
            "private" to fixtureMethod(SAVE_VOICE_MENU_FETCH, "const/4 v0, 0x0\nreturn-object v0", 3, flags or AccessFlags.PRIVATE.value),
            "a real body in a sheet stub" to fixtureMethod(SAVE_VOICE_MENU_VOICE_URI, "const/4 v0, 0x1\nreturn-object v0", 2, flags),
            "a method with no stub" to fixtureMethod("$SAVE_VOICE_MENU_HOST->other()Ljava/lang/Object;", "const/4 v0, 0x0\nreturn-object v0", 1, flags),
        )
        for ((case, stub) in cases) assertFailsWith<PatchException>(case) { saveVoiceMenuBuilder(stub, recipe) }
    }

    @Test fun withoutARecipeNothingIsFound() {
        saveVoiceMenuRecipe = assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture()))
        assertTrue(findSaveVoiceMenu(saveVoiceMenuFixture().filter { it.type != READER }).isEmpty())
        assertNull(saveVoiceMenuRecipe, "A build it can't read leaves no recipe behind from an earlier one")
    }

    @Test fun theTranscriptIsReadTheWayTheVoiceBubbleReadsIt() {
        val recipe = assertNotNull(resolveSaveVoiceMenu(transcriptFixture()))
        val transcript = assertNotNull(recipe.transcript)
        assertEquals("$TRANSCRIPT_KEY->A00:$TRANSCRIPT_KEY", transcript.key)
        assertEquals(TRANSCRIPT_GETTER, transcript.getter)
        assertEquals(TRANSCRIPT_DATA, transcript.data)
        assertEquals("$TRANSCRIPT_DATA->A00:$TRANSCRIPT_STATE", transcript.state)
        assertEquals("$TRANSCRIPT_DATA->A01:Ljava/lang/String;", transcript.text)
        val stub = saveVoiceMenuBuilder(saveVoiceMenuStub(SAVE_VOICE_MENU_TRANSCRIPT), recipe)
        assertEquals(listOf(HOLD_TYPE, HOLD_TYPE, recipe.rowModel, AUDIO_MESSAGE, AUDIO_MESSAGE, transcript.key, TRANSCRIPT_GETTER, TRANSCRIPT_DATA, TRANSCRIPT_DATA,
            transcript.state, "Ljava/lang/Enum;->name()Ljava/lang/String;", TRANSCRIPT_SHOWN, "Ljava/lang/String;->equals(Ljava/lang/Object;)Z", transcript.text),
            stub.code().mapNotNull { it.reference() })
        assertEquals(4, stub.implementation!!.registerCount)
        // The getter takes the audio message and the key, in that order, and only a finished transcript's words come back.
        val code = stub.code()
        val get = code.indexOfFirst { it.reference() == TRANSCRIPT_GETTER }
        assertEquals(listOf((code[get - 2] as OneRegisterInstruction).registerA, (code[get - 1] as OneRegisterInstruction).registerA), code[get].arguments())
        assertEquals(Opcode.RETURN_OBJECT, code[code.indexOfFirst { it.reference() == transcript.text } + 1].opcode)
    }

    @Test fun aBuildWithoutTheTranscriptStillGetsTheSaveRowAndAStubThatAnswersNothing() {
        val recipe = assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture()))
        assertNull(recipe.transcript)
        assertEquals(listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), saveVoiceMenuBuilder(saveVoiceMenuStub(SAVE_VOICE_MENU_TRANSCRIPT), recipe).code().map { it.opcode })
    }

    @Test fun lookalikesOfTheTranscriptAreLeftOut() {
        val secondKey = TRANSCRIPT_BUBBLE_BODY.replace("$TRANSCRIPT_KEY->A00:", "$TRANSCRIPT_KEY->A01:")
        val cases = mapOf(
            "an enum missing a state" to transcriptPieces(names = TRANSCRIPT_NAMES.dropLast(1)),
            "data the extension can't reach" to transcriptPieces(dataFlags = 0),
            "a key that isn't static" to transcriptPieces(keyFlags = PUBLIC),
            "a getter on a class the audio message doesn't extend" to transcriptPieces(bubble = TRANSCRIPT_BUBBLE_BODY.replace(AUDIO_BASE, "LX/Tq7;")),
            "the key not handed to the getter" to transcriptPieces(bubble = TRANSCRIPT_BUBBLE_BODY.replace("{v2, v1}", "{v2, v0}")),
            "two keys read into the data" to transcriptPieces() + fixtureClass("LX/Tq8;", listOf(fixtureMethod("LX/Tq8;->A00($AUDIO_BASE)V", secondKey, 3, PUBLIC_STATIC))),
        )
        for ((case, pieces) in cases) {
            val recipe = assertNotNull(resolveSaveVoiceMenu(transcriptFixture(pieces)), case)
            assertNull(recipe.transcript, case)
        }
    }

    @Test fun theSecondOfTheTwoControlsFindsTheHooksAndStubsInPlace() {
        val method = sheetMethod()
        injectControl(SAVE_VOICE_MENU, mapOf(SAVE_VOICE_MENU to listOf(method)))
        val once = method.code()
        injectControl(SAVE_VOICE_MENU, mapOf(SAVE_VOICE_MENU to listOf(method)))
        assertEquals(once.map { it.opcode }, method.code().map { it.opcode })
        assertEquals(1, method.code().count { it.reference() == SAVE_VOICE_MENU_SHEET_ROW })
        val recipe = assertNotNull(resolveSaveVoiceMenu(saveVoiceMenuFixture()))
        val stub = saveVoiceMenuStub(SAVE_VOICE_MENU_ROW)
        assertTrue(!listOf(stub).saveVoiceMenuStubsWritten())
        assertTrue(listOf(saveVoiceMenuBuilder(stub, recipe)).saveVoiceMenuStubsWritten())
    }

    @Tag("native") @Test fun everySupportedBuildReadsItsOwnPieces() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val classes = StockFixtureCache.classes(apk)
            // 590 looks Save video's tag up in a Redex string table, which findControls reads before the finders run.
            activeStringTables = redexStringTables(classes)
            val sites = findSaveVoiceMenu(classes)
            assertEquals(activeProfile.hooks.getValue(SAVE_VOICE_MENU), sites.map { it.hookId() }.toSet(), code)
            validateControls(mapOf(SAVE_VOICE_MENU to sites), setOf(SAVE_VOICE_MENU))
            val recipe = assertNotNull(saveVoiceMenuRecipe, code)
            // #399: every 591 build keeps the transcript where its voice bubble reads it.
            assertNotNull(recipe.transcript, "$code: the voice message's transcript")
            for (id in SAVE_VOICE_MENU_STUBS) saveVoiceMenuBuilder(saveVoiceMenuStub(id), recipe)
            for (site in sites) MutableMethod(site).injectSaveVoiceMenu()
        }
    }
}
