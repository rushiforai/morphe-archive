package app.template.patches.brave.speeddial

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE_EXPERIMENTAL
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val SPEED_DIAL = "Lapp/template/extension/brave/SpeedDial;"
internal const val SPEED_DIAL_HOST = "Lapp/template/extension/brave/SpeedDialHost;"

private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference

private fun String.width() = if (this == "J" || this == "D") 2 else 1

private fun Method.paramTypes() = parameterTypes.map(CharSequence::toString)

private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

/** Register of parameter [index] (p0 = `this` for instance methods is not counted as a parameter). */
private fun Method.parameterRegister(index: Int): Int {
    val types = paramTypes()
    val ins = types.sumOf { it.width() } + if (isStatic()) 0 else 1
    val first = implementation!!.registerCount - ins + if (isStatic()) 0 else 1
    return first + types.take(index).sumOf { it.width() }
}

/** True when an instruction before [end] may write [register] (one register or a wide pair). */
private fun List<Instruction>.writesBefore(end: Int, register: Int) = (0 until end).any { i ->
    val insn = this[i]
    val a = (insn as? OneRegisterInstruction)?.registerA ?: return@any false
    (insn.opcode.setsRegister() && a == register) || (insn.opcode.setsWideRegister() && a + 1 == register)
}

private fun MethodReference.descriptor() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun FieldReference.descriptor() = "$definingClass->$name:$type"

private fun Method.descriptor() = "$definingClass->$name(${paramTypes().joinToString("")})$returnType"

/**
 * "Bookmark speed dial" (#201): a compact grid of the Mobile bookmarks folder on the new tab page, right
 * below the Most Visited tiles. Taps load the bookmark in the same tab, folders open in place, and a long
 * press offers Open in new tab, Delete and Edit in bookmark manager.
 *
 * The NTP gets one call in onFinishInflate (after the Most Visited stub is inflated). Every renamed Brave
 * member the grid needs is resolved here by kept class names, kept strings and method shape, and written
 * into the extension's SpeedDialHost stubs; a missing or ambiguous anchor fails the patch. Tab loading uses
 * the extension's TabBridge (the kept Tab interface method taking LoadUrlParams, found by parameter type).
 */
@Suppress("unused")
val bookmarkSpeedDialPatch = bytecodePatch(
    name = "Bookmark speed dial",
    description = "Shows your mobile bookmarks as a grid of tiles on the new tab page.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    extendWith("extensions/brave.mpe")

    execute {
        // ── 1. NTP: hand the layout and the inflated Most Visited view to the extension ─────────────
        //  onFinishInflate inflates the tiles ViewStub once and stores the result in a ViewGroup field of
        //  the layout (`iput-object vView, p0, ...`). The call goes in right after that store, where the
        //  store itself proves which register holds the layout and which the inflated view. p0 is not the
        //  layout at the method's end (it is reused for a log string), so the end is not used.
        val inflate = NtpFinishInflateFingerprint.method
        val insns = inflate.instructions.toList()
        val stubCalls = insns.indices.filter {
            val ref = insns[it].ref()
            insns[it].opcode == Opcode.INVOKE_VIRTUAL && ref is MethodReference &&
                ref.definingClass == "Landroid/view/ViewStub;" && ref.name == "inflate"
        }
        if (stubCalls.size != 1) throw PatchException("${inflate.name}: expected one ViewStub.inflate(), found ${stubCalls.size}")
        val call = stubCalls.single()
        val moveResult = insns.getOrNull(call + 1)
        if (moveResult?.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("${inflate.name}: the inflated view is not kept")
        val viewRegister = (moveResult as OneRegisterInstruction).registerA
        val store = (call + 2 until insns.size).firstOrNull {
            val ref = insns[it].ref()
            insns[it].opcode == Opcode.IPUT_OBJECT && ref is FieldReference && ref.definingClass == NTP_LAYOUT &&
                (insns[it] as TwoRegisterInstruction).registerA == viewRegister
        } ?: throw PatchException("${inflate.name}: the inflated view is not stored in a layout field")
        for (i in call + 2 until store) {
            val insn = insns[i]
            if (insn.opcode != Opcode.CHECK_CAST || (insn as OneRegisterInstruction).registerA != viewRegister) {
                throw PatchException("${inflate.name}: unexpected ${insn.opcode} between the inflate and its store")
            }
        }
        val layoutRegister = (insns[store] as TwoRegisterInstruction).registerB
        val thisRegister = inflate.implementation!!.registerCount - 1
        if (layoutRegister != thisRegister || insns.writesBefore(store, thisRegister)) {
            throw PatchException("${inflate.name}: the tiles view is not stored into this layout (v$layoutRegister)")
        }
        if (layoutRegister >= 16 || viewRegister >= 16) {
            throw PatchException("${inflate.name}: v$layoutRegister/v$viewRegister do not fit a non-range invoke")
        }
        // Runtime 2026-11-30: Brave's NTP adapter takes this field's view out of the (hidden)
        // ntp_main_layout and shows it as a RecyclerView item, so a grid added beside it stayed hidden.
        // The extension wraps the tiles view (tiles + grid in one vertical layout) and the field stores
        // the wrapper; Brave uses the field only as a ViewGroup (findViewById, layout listener, item view).
        val tilesField = (insns[store] as ReferenceInstruction).reference as FieldReference
        // The wrapper is a LinearLayout: a narrower field type (say the scroll view) would make the injected
        // check-cast throw in onFinishInflate and crash the NTP, while every offline check still passes.
        if (tilesField.type != "Landroid/view/ViewGroup;" && tilesField.type != "Landroid/view/View;") {
            throw PatchException("${inflate.name}: the tiles field is ${tilesField.type}, which cannot hold the wrapper")
        }
        inflate.requireNoBranchTargetAt(store, "speed dial hook")
        inflate.addInstructionsChecked(
            store,
            """
                invoke-static {v$layoutRegister, v$viewRegister}, $SPEED_DIAL->wrapTiles(Landroid/view/ViewGroup;Landroid/view/View;)Landroid/view/View;
                move-result-object v$viewRegister
                check-cast v$viewRegister, ${tilesField.type}
            """.trimIndent(),
        )

        // ── 1b. "Show top sites" (#201): Brave drops the whole Most Visited item when it is off, and the grid is
        //  inside that item. The NTP's two reads of the setting (setup and pref listener) now give true, so the
        //  item always stays; SpeedDial.Wrapper reads the real setting and hides only the tiles row. The settings
        //  switch and Brave's "Hide top sites" action keep writing the real value.
        for (fingerprint in listOf(NtpSetupTopSitesFingerprint, NtpPrefChangedTopSitesFingerprint)) {
            val method = fingerprint.method
            val moveResult = fingerprint.instructionMatches[1].index + 1
            val result = method.getInstruction(moveResult)
            if (result.opcode != Opcode.MOVE_RESULT) {
                throw PatchException("${method.name}: the $SHOW_TOP_SITES read is not followed by move-result")
            }
            val register = (result as OneRegisterInstruction).registerA
            method.requireNoBranchTargetAt(moveResult + 1, "$SHOW_TOP_SITES override")
            // const/16 takes any 8-bit register; const/4 would be dropped above v15 (rule 11).
            method.addInstructionsChecked(moveResult + 1, "const/16 v$register, 0x1")
        }

        // ── 2. The layout's Profile and TabImpl fields (set before it is attached) ──────────────────
        val ntpClass = NtpFinishInflateFingerprint.originalClassDef
        val profileField = ntpClass.singleInstanceField(PROFILE_TYPE)
        val tabField = ntpClass.singleInstanceField(TAB_IMPL)

        // ── 3. Bookmark model members (kept classes, renamed methods; unique shapes in the class) ───
        val forProfile = BookmarkModelForProfileFingerprint.originalMethod.requirePublic()
        val getItem = BookmarkGetItemFingerprint.originalMethod.requirePublic()
        val childIds = BookmarkChildIdsFingerprint.originalMethod.requirePublic()
        val delete = BookmarkDeleteFingerprint.originalMethod.requirePublic()
        val runAfterLoaded = BookmarkRunAfterLoadedFingerprint.originalMethod.requirePublic()
        listOf(getItem, childIds, delete, runAfterLoaded).forEach {
            if (it.isStatic()) throw PatchException("${it.descriptor()} is static, expected an instance method")
        }

        // ── 4. The Mobile bookmarks folder getters ───────────────────────────────────────────────
        //  BookmarkBridge has ten no-argument BookmarkId getters with the same shape. BookmarkUtils'
        //  static (BookmarkModel, BookmarkId)I folder classifier (in the add-bookmark helper's class) calls
        //  seven of them in a fixed order: bookmarks bar (local, account), other, reading list (local,
        //  account), Mobile (local or syncable), Mobile (account). The sixth is the Mobile folder the
        //  speed dial shows; the seventh is the account Mobile folder, its fallback.
        val utils = AddBookmarkFingerprint.originalClassDef
        val classifier = utils.methods.filter {
            it.isStatic() && it.returnType == "I" && it.implementation != null &&
                it.paramTypes() == listOf(BOOKMARK_MODEL, BOOKMARK_ID)
        }.singleOrNull() ?: throw PatchException("${utils.type}: no single static (BookmarkModel, BookmarkId)I classifier")
        val folderGetters = classifier.implementation!!.instructions.mapNotNull {
            val ref = it.ref()
            if (it.opcode == Opcode.INVOKE_VIRTUAL && ref is MethodReference && ref.returnType == BOOKMARK_ID &&
                ref.parameterTypes.isEmpty()
            ) ref else null
        }
        if (folderGetters.size != 7) {
            throw PatchException("${classifier.descriptor()}: expected 7 folder getter calls, found ${folderGetters.size}")
        }
        if (folderGetters.map { it.name }.toSet().size != 7) {
            throw PatchException("${classifier.descriptor()}: the 7 folder getter calls are not distinct")
        }
        val mobileFolder = folderGetters[5]
        val accountMobileFolder = folderGetters[6]
        // Desktop-synced bookmarks live in the Bookmarks bar (local [0], account [1]) and Other bookmarks ([2]);
        // the top level shows them as folder tiles after Mobile's children.
        val desktopFolder = folderGetters[0]
        val accountDesktopFolder = folderGetters[1]
        val otherFolder = folderGetters[2]
        listOf(mobileFolder, accountMobileFolder, desktopFolder, accountDesktopFolder, otherFolder)
            .forEach { requirePublicMethod(it) }

        // ── 5. BookmarkItem fields, named by the kept createBookmarkItem factory ─────────────────
        //  createBookmarkItem(long id, int type, String title, GURL url, boolean isFolder, ...): the title and
        //  url are the item's only String and GURL fields; isFolder is the field the first boolean
        //  parameter is stored into.
        val create = CreateBookmarkItemFingerprint.originalMethod
        val createInsns = create.implementation!!.instructions.toList()
        fun itemField(type: String) = createInsns.mapNotNull {
            val ref = it.ref()
            if (it.opcode == Opcode.IPUT_OBJECT && ref is FieldReference && ref.definingClass == BOOKMARK_ITEM &&
                ref.type == type
            ) ref else null
        }.distinctBy { it.name }.singleOrNull()
            ?: throw PatchException("${create.name}: no single $type field of $BOOKMARK_ITEM")
        val titleField = itemField("Ljava/lang/String;")
        val urlField = itemField(GURL)
        val folderParam = create.paramTypes().indexOf("Z")
        if (folderParam < 0) throw PatchException("${create.name}: no boolean parameter")
        val folderRegister = create.parameterRegister(folderParam)
        val folderStore = createInsns.indices.filter {
            val ref = createInsns[it].ref()
            createInsns[it].opcode == Opcode.IPUT_BOOLEAN && ref is FieldReference && ref.definingClass == BOOKMARK_ITEM &&
                (createInsns[it] as TwoRegisterInstruction).registerA == folderRegister
        }.singleOrNull() ?: throw PatchException("${create.name}: the isFolder parameter is not stored once")
        if (createInsns.writesBefore(folderStore, folderRegister)) {
            throw PatchException("${create.name}: v$folderRegister is overwritten before the isFolder store")
        }
        val folderField = createInsns[folderStore].ref() as FieldReference
        val itemClass = classDefBy(BOOKMARK_ITEM)
        listOf(titleField, urlField, folderField).forEach { itemClass.requirePublicField(it) }

        // ── 6. GURL spec: the String field GURL.init(String spec, ...) (kept, @CalledByNative) fills ─────
        val gurlInit = GurlInitFingerprint.originalMethod
        val specRegister = gurlInit.parameterRegister(0)
        val gurlInitInsns = gurlInit.implementation!!.instructions.toList()
        val specStore = gurlInitInsns.indices.filter {
            val ref = gurlInitInsns[it].ref()
            gurlInitInsns[it].opcode == Opcode.IPUT_OBJECT && ref is FieldReference && ref.definingClass == GURL &&
                ref.type == "Ljava/lang/String;" && (gurlInitInsns[it] as TwoRegisterInstruction).registerA == specRegister
        }.singleOrNull() ?: throw PatchException("GURL.init: the spec is not stored into one String field")
        if (gurlInitInsns.writesBefore(specStore, specRegister)) throw PatchException("GURL.init: the spec register is reused")
        val specField = gurlInitInsns[specStore].ref() as FieldReference
        classDefBy(GURL).requirePublicField(specField)

        // ── 7. Favicons: LargeIconBridge (renamed class) and its (BrowserContextHandle) constructor ──────
        val largeIcon = LargeIconForUrlFingerprint.originalMethod.requirePublic()
        if (largeIcon.isStatic()) throw PatchException("${largeIcon.descriptor()} is static")
        val iconClass = LargeIconForUrlFingerprint.originalClassDef
        if (!AccessFlags.PUBLIC.isSet(iconClass.accessFlags)) throw PatchException("${iconClass.type} is not public")
        val iconConstructor = iconClass.methods.filter {
            it.name == "<init>" && it.paramTypes() == listOf(BROWSER_CONTEXT_HANDLE_TYPE)
        }.singleOrNull()?.requirePublic()
            ?: throw PatchException("${iconClass.type}: no single (BrowserContextHandle) constructor")

        // ── 8. Members the extension reaches by kept names: check they are there ──────────────────
        TabLoadUrlFingerprint.originalMethod // Tab.loadUrl(LoadUrlParams), used by TabBridge
        classDefByOrNull(BOOKMARK_ACTIVITY) ?: throw PatchException("$BOOKMARK_ACTIVITY is gone")
        classDefByOrNull(LARGE_ICON_CALLBACK) ?: throw PatchException("$LARGE_ICON_CALLBACK is gone")

        // ── 9. Fill the extension's bridge stubs ───────────────────────────────────────────────────
        fillBridge(
            "profile", 0,
            """
                check-cast p0, $NTP_LAYOUT
                iget-object p0, p0, ${profileField.descriptor()}
                return-object p0
            """,
        )
        fillBridge(
            "tab", 0,
            """
                check-cast p0, $NTP_LAYOUT
                iget-object p0, p0, ${tabField.descriptor()}
                return-object p0
            """,
        )
        fillBridge(
            "bookmarkModel", 0,
            """
                check-cast p0, $PROFILE_TYPE
                invoke-static {p0}, ${forProfile.descriptor()}
                move-result-object p0
                return-object p0
            """,
        )
        for ((stub, getter) in listOf(
            "mobileFolder" to mobileFolder,
            "accountMobileFolder" to accountMobileFolder,
            "desktopFolder" to desktopFolder,
            "accountDesktopFolder" to accountDesktopFolder,
            "otherFolder" to otherFolder,
        )) {
            fillBridge(
                stub, 0,
                """
                    check-cast p0, ${getter.definingClass}
                    invoke-virtual {p0}, ${getter.descriptor()}
                    move-result-object p0
                    return-object p0
                """,
            )
        }
        for ((stub, target) in listOf("item" to getItem, "children" to childIds)) {
            fillBridge(
                stub, 0,
                """
                    check-cast p0, ${target.definingClass}
                    check-cast p1, $BOOKMARK_ID
                    invoke-virtual {p0, p1}, ${target.descriptor()}
                    move-result-object p0
                    return-object p0
                """,
            )
        }
        fillBridge(
            "delete", 0,
            """
                check-cast p0, ${delete.definingClass}
                check-cast p1, $BOOKMARK_ID
                invoke-virtual {p0, p1}, ${delete.descriptor()}
                return-void
            """,
        )
        fillBridge(
            "runAfterLoaded", 0,
            """
                check-cast p0, ${runAfterLoaded.definingClass}
                invoke-virtual {p0, p1}, ${runAfterLoaded.descriptor()}
                return-void
            """,
        )
        for ((stub, field) in listOf("itemTitle" to titleField, "itemUrl" to urlField)) {
            fillBridge(
                stub, 0,
                """
                    check-cast p0, $BOOKMARK_ITEM
                    iget-object p0, p0, ${field.descriptor()}
                    return-object p0
                """,
            )
        }
        fillBridge(
            "itemIsFolder", 0,
            """
                check-cast p0, $BOOKMARK_ITEM
                iget-boolean p0, p0, ${folderField.descriptor()}
                return p0
            """,
        )
        fillBridge(
            "gurlSpec", 0,
            """
                check-cast p0, $GURL
                iget-object p0, p0, ${specField.descriptor()}
                return-object p0
            """,
        )
        fillBridge(
            "newLargeIconBridge", 1,
            """
                new-instance v0, ${iconClass.type}
                check-cast p0, $BROWSER_CONTEXT_HANDLE_TYPE
                invoke-direct {v0, p0}, ${iconConstructor.descriptor()}
                return-object v0
            """,
        )
        fillBridge(
            "largeIcon", 0,
            """
                check-cast p0, ${largeIcon.definingClass}
                check-cast p1, $GURL
                check-cast p4, $LARGE_ICON_CALLBACK
                invoke-virtual {p0, p1, p2, p3, p4}, ${largeIcon.descriptor()}
                move-result p0
                return p0
            """,
        )
    }
}

private fun ClassDef.singleInstanceField(type: String): FieldReference {
    val fields = fields.filter { it.type == type && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val field = fields.singleOrNull()
        ?: throw PatchException("${this.type}: expected one $type field, found ${fields.size}")
    if (!AccessFlags.PUBLIC.isSet(field.accessFlags)) throw PatchException("${this.type}->${field.name} is not public")
    return field
}

private fun ClassDef.requirePublicField(ref: FieldReference) {
    val field = fields.singleOrNull { it.name == ref.name && it.type == ref.type }
        ?: throw PatchException("${this.type} has no field ${ref.name}:${ref.type}")
    if (!AccessFlags.PUBLIC.isSet(field.accessFlags) || AccessFlags.STATIC.isSet(field.accessFlags)) {
        throw PatchException("${ref.descriptor()} is not a public instance field")
    }
}

private fun <M : Method> M.requirePublic(): M {
    if (!AccessFlags.PUBLIC.isSet(accessFlags)) throw PatchException("${descriptor()} is not public")
    if (implementation == null && !AccessFlags.ABSTRACT.isSet(accessFlags)) throw PatchException("${descriptor()} has no code")
    return this
}

private fun BytecodePatchContext.requirePublicMethod(ref: MethodReference) {
    val owner = classDefByOrNull(ref.definingClass) ?: throw PatchException("${ref.definingClass} is gone")
    val method = owner.methods.singleOrNull {
        it.name == ref.name && it.paramTypes() == ref.parameterTypes.map(CharSequence::toString) &&
            it.returnType == ref.returnType
    } ?: throw PatchException("${ref.descriptor()} is not declared on ${ref.definingClass}")
    if (!AccessFlags.PUBLIC.isSet(method.accessFlags) || method.isStatic() || method.implementation == null) {
        throw PatchException("${ref.descriptor()} is not a public concrete instance method")
    }
}

/**
 * Replaces the extension stub [name] with a method of the same signature whose body is [body] and which has
 * exactly [locals] v-registers below its parameters (the stub's own register count is whatever d8 chose: a
 * `return null` stub may reuse p0 and have none).
 */
private fun BytecodePatchContext.fillBridge(name: String, locals: Int, body: String) {
    val host = mutableClassDefBy(SPEED_DIAL_HOST)
    val stub = host.methods.singleOrNull { it.name == name }
        ?: throw PatchException("$SPEED_DIAL_HOST has no single $name stub")
    if (!stub.isStatic()) throw PatchException("$SPEED_DIAL_HOST.$name is not static")
    val registers = stub.paramTypes().sumOf { it.width() } + locals
    if (registers > 16) throw PatchException("$SPEED_DIAL_HOST.$name: $registers registers do not fit 4-bit operands")
    val bridge = ImmutableMethod(
        stub.definingClass,
        stub.name,
        stub.parameters,
        stub.returnType,
        stub.accessFlags,
        null,
        null,
        MutableMethodImplementation(registers),
    ).toMutable()
    bridge.addInstructionsChecked(0, body.trimIndent())
    host.methods.remove(stub)
    host.methods.add(bridge)
}
