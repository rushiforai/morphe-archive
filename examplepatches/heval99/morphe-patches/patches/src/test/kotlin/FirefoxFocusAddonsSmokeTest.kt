import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "org.mozilla.focus"
private const val EXTENSION = "Lapp/template/extension/firefoxfocus/FocusAddons;"
private const val EXTENSION_PACKAGE = "Lapp/template/extension/firefoxfocus/"
private const val CONTROLLER = "Lorg/mozilla/geckoview/WebExtensionController;"
private const val PROMPT_DELEGATE = "Lorg/mozilla/geckoview/WebExtensionController\$PromptDelegate;"
private const val ACTION = "Lorg/mozilla/geckoview/WebExtension\$Action;"
private const val GECKO_RESULT = "Lorg/mozilla/geckoview/GeckoResult;"
private const val FOCUS_APPLICATION = "Lorg/mozilla/focus/FocusApplication;"
private const val BROWSER_MENU = "Lorg/mozilla/focus/menu/browser/BrowserMenu;"
private const val MENU_MIDDLEWARE = "Lorg/mozilla/focus/menu/MenuMiddleware;"
private const val SYMBOLS = "Lapp/template/extension/firefoxfocus/FocusSymbols;"
private const val FOCUS_MENU_ITEM = "Lorg/mozilla/focus/menu/ToolbarMenu\$FocusMenuItem;"
private const val MENU_ITEM_TAPPED = "Lorg/mozilla/focus/menu/MenuItemTapped;"

// Focus 162.0.1 (versionCode 403481955): R8 names of the Android Components classes, read by hand
// from the Play split set (2026-12-17, dexindex: toString labels, menuGroupsFor). The patch must resolve exactly these.
private const val BROWSER_STATE_162 = "Lgg0;"
private val EXPECTED_SYMBOLS_162 = linkedMapOf(
    "browserState" to "gg0",
    "selectedTab.owner" to "x77",
    "selectedTab.name" to "h",
    "tab" to "s08",
    "browserState.extensions" to "f",
    "tab.extensionState" to "f",
    "extensionState" to "ry8",
    "extensionState.id" to "a",
    "extensionState.name" to "c",
    "extensionState.enabled" to "d",
    "extensionState.isBuiltIn" to "f",
    "extensionState.browserAction" to "g",
    "action" to "w5",
    "action.title" to "a",
    "action.enabled" to "b",
    "action.onClick" to "g",
    "action.onClick.invoke" to "invoke",
    "menu.group" to "z45",
    "menu.group.id" to "a",
    "menu.row" to "z45\$b",
    "menu.item" to "wp7",
    "menu.title" to "x45",
    "menu.textString" to "c38\$b",
    "menu.icon" to "qj3",
    "menu.iconDrawable" to "u45",
    "menu.event" to "b45",
    "menu.state" to "w45",
)

class FirefoxFocusAddonsSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
    private fun Instruction.fieldRef(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference
    private fun Method.params(): List<String> = parameterTypes.map(CharSequence::toString)
    private fun MethodReference.params(): List<String> = parameterTypes.map(CharSequence::toString)

    /** First instruction is invoke-static/range {p[first] .. p[first + count - 1]} EXTENSION->name. */
    private fun assertRangeHookAtEntry(method: Method, name: String, firstParam: Int, count: Int, label: String): List<Instruction> {
        val insns = method.instructions()
        val implementation = method.implementation!!
        val ins = method.params().sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt() +
            if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
        val p0 = implementation.registerCount - ins
        val call = insns.firstOrNull()?.methodRef()
        assertTrue(
            insns.firstOrNull()?.opcode == Opcode.INVOKE_STATIC_RANGE && call?.definingClass == EXTENSION && call.name == name,
            "$label does not start with invoke-static/range $EXTENSION->$name: ${insns.firstOrNull()?.opcode} $call",
        )
        val range = insns.first() as RegisterRangeInstruction
        assertEquals(p0 + firstParam, range.startRegister, "$label: $name does not start at p$firstParam (v${p0 + firstParam})")
        assertEquals(count, range.registerCount, "$label: $name register count")
        return insns
    }

    @Test
    fun `Add-on support wraps the prompt delegate, tracks activities, adds the menu entries and hosts popups`() {
        val root = repoRoot()
        val apk = File(root, "apks/firefox-focus/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "162.0.1",
            versionCode = 403481955,
            patchNames = setOf("Add-on support"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        fun classDef(type: String): ClassDef = byType[type] ?: error("$type not found in emitted dexes")

        // The extension is merged: the five public static entry points and its helper classes.
        val extension = classDef(EXTENSION)
        val entryPoints = mapOf(
            "onApplicationCreate" to (listOf("Landroid/app/Application;") to "V"),
            "wrapPromptDelegate" to (listOf(CONTROLLER, PROMPT_DELEGATE) to PROMPT_DELEGATE),
            "addMenuItems" to (listOf("Ljava/util/List;", "Ljava/lang/Object;") to "V"),
            "onMenuAction" to (listOf("Ljava/lang/Object;") to "V"),
            "onOpenPopup" to (listOf(GECKO_RESULT) to "V"),
        )
        for ((name, signature) in entryPoints) {
            val method = extension.methods.singleOrNull { it.name == name } ?: error("$EXTENSION has no single $name")
            assertTrue(
                AccessFlags.STATIC.isSet(method.accessFlags) && AccessFlags.PUBLIC.isSet(method.accessFlags) &&
                    method.params() == signature.first && method.returnType == signature.second,
                "$EXTENSION->$name is not public static ${signature.second}(${signature.first.joinToString("")})",
            )
        }
        val promptDelegate = classDef("${EXTENSION_PACKAGE}AddonPromptDelegate;")
        assertTrue(PROMPT_DELEGATE in promptDelegate.interfaces, "AddonPromptDelegate does not implement PromptDelegate")
        for (name in listOf("onInstallPromptRequest", "onUpdatePrompt", "onOptionalPrompt")) {
            assertTrue(promptDelegate.methods.any { it.name == name && it.implementation != null }, "AddonPromptDelegate has no $name")
        }
        val tap = classDef("${EXTENSION_PACKAGE}AddonsMenu\$Tap;")
        assertTrue("Ljava/lang/reflect/InvocationHandler;" in tap.interfaces, "AddonsMenu\$Tap is not an InvocationHandler")
        for (helper in listOf("AddonsManager;", "GeckoViewDialog;", "AddonsMenu;", "AddonsMenu\$Api;", "FocusSymbols;")) {
            classDef("$EXTENSION_PACKAGE$helper")
        }
        val addonsManagerStrings = classDef("${EXTENSION_PACKAGE}AddonsManager;").methods
            .flatMap { it.instructions() }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? StringReference }
            .map { it.string }
            .toSet()
        for (value in listOf(
            "{c3c10168-4186-445c-9c5b-63f12b8e2c87}", "Cookie-Editor", "cookie-editor",
            "interface/options/options.html",
        )) {
            assertTrue(value in addonsManagerStrings, "AddonsManager does not contain $value")
        }
        // The compile-only stubs are not merged: 162.0 has no kotlin.Unit or Function0 (R8 renamed
        // them), and the patched APK must not gain them either.
        for (stub in listOf("Lkotlin/Unit;", "Lkotlin/jvm/functions/Function0;", "Lkotlin/Function;")) {
            assertTrue(stub !in byType, "$stub was merged into the patched APK (extension stub?)")
        }
        // No extension class references a kotlin class: Focus 162.0 keeps only kotlin.jvm.functions.Function1.
        for (def in classes.filter { it.type.startsWith(EXTENSION_PACKAGE) }) {
            for (insn in def.methods.flatMap { it.instructions() }) {
                val ref = (insn as? ReferenceInstruction)?.reference
                val owner = when (ref) {
                    is MethodReference -> ref.definingClass
                    is FieldReference -> ref.definingClass
                    is TypeReference -> ref.type
                    else -> null
                }
                assertTrue(owner?.startsWith("Lkotlin/") != true, "${def.type} references $owner ($ref)")
            }
        }

        // FocusSymbols.table() returns the table the patch resolved: const-string/jumbo v0; return-object v0.
        val table = classDef(SYMBOLS).methods.single { it.name == "table" && it.params().isEmpty() }
        val tableInsns = table.instructions()
        assertTrue(
            tableInsns.size >= 2 && tableInsns[0].opcode == Opcode.CONST_STRING_JUMBO && tableInsns[1].opcode == Opcode.RETURN_OBJECT &&
                (tableInsns[0] as OneRegisterInstruction).registerA == (tableInsns[1] as OneRegisterInstruction).registerA,
            "FocusSymbols.table() does not start with const-string/jumbo; return-object: ${tableInsns.take(2).map { it.opcode }}",
        )
        val encoded = ((tableInsns[0] as ReferenceInstruction).reference as StringReference).string
        val symbols = encoded.split(";").associate { it.substringBefore("=") to it.substringAfter("=") }
        assertEquals(EXPECTED_SYMBOLS_162.size, encoded.split(";").size, "FocusSymbols.table() entries: $encoded")
        assertEquals(EXPECTED_SYMBOLS_162.toMap(), symbols, "FocusSymbols.table() = $encoded")

        // 1. setPromptDelegate(p1): p1 = wrapPromptDelegate(p0, p1) before the original body.
        val setPromptDelegate = classDef(CONTROLLER).method("setPromptDelegate", listOf(PROMPT_DELEGATE))
        val prompt = assertRangeHookAtEntry(setPromptDelegate, "wrapPromptDelegate", 0, 2, "setPromptDelegate")
        val p1 = setPromptDelegate.implementation!!.registerCount - 1
        assertTrue(
            prompt[1].opcode == Opcode.MOVE_RESULT_OBJECT && (prompt[1] as OneRegisterInstruction).registerA == p1,
            "setPromptDelegate: the wrapped delegate is not moved into p1 (v$p1)",
        )
        assertTrue(
            prompt.drop(2).any { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.name == "mPromptDelegate" },
            "setPromptDelegate no longer stores mPromptDelegate",
        )

        // 2. FocusApplication.onCreate() starts with onApplicationCreate(this).
        val onCreate = classDef(FOCUS_APPLICATION).method("onCreate", emptyList())
        assertRangeHookAtEntry(onCreate, "onApplicationCreate", 0, 1, "FocusApplication.onCreate")

        // 3. BrowserMenu.menuGroupsFor(BrowserState, Drawable): every return-object vR is preceded by
        // move-object/from16 vS, vR; move-object/from16 vS+1, p1; invoke-static/range {vS .. vS+1}
        // addMenuItems, and the hook carries the return's branch labels (the loop exit jumps there).
        val menuGroupsFor = classDef(BROWSER_MENU).methods.single {
            it.name == "menuGroupsFor" && it.params().size == 2 && it.params()[1] == "Landroid/graphics/drawable/Drawable;"
        }
        // 162.0.1: private final ArrayList menuGroupsFor(Lgg0;Drawable), .locals 27, so p1 = v28.
        assertEquals(BROWSER_STATE_162, menuGroupsFor.params()[0], "menuGroupsFor parameter 0 (BrowserState)")
        assertEquals(30, menuGroupsFor.implementation!!.registerCount, "menuGroupsFor register count")
        val menuInsns = menuGroupsFor.instructions()
        val stateRegister = menuGroupsFor.implementation!!.registerCount - 2
        assertEquals(28, stateRegister, "menuGroupsFor p1")
        // The selector the patch resolved is the stock first instruction, on p1.
        val first = menuInsns.first()
        assertTrue(
            first.opcode == Opcode.INVOKE_STATIC_RANGE && (first as RegisterRangeInstruction).startRegister == stateRegister &&
                first.registerCount == 1 && first.methodRef()?.let { "${it.definingClass}->${it.name}(${it.params().joinToString("")})${it.returnType}" } ==
                "Lx77;->h(Lgg0;)Ls08;",
            "menuGroupsFor does not start with invoke-static/range {p1 .. p1} Lx77;->h(Lgg0;)Ls08;: ${first.opcode} ${first.methodRef()}",
        )
        val returns = menuInsns.indices.filter { menuInsns[it].opcode == Opcode.RETURN_OBJECT }
        assertTrue(returns.isNotEmpty(), "BrowserMenu.menuGroupsFor has no return-object")
        for (index in returns) {
            val result = (menuInsns[index] as OneRegisterInstruction).registerA
            val call = menuInsns[index - 1]
            val ref = call.methodRef()
            assertTrue(
                call.opcode == Opcode.INVOKE_STATIC_RANGE && ref?.definingClass == EXTENSION && ref.name == "addMenuItems" &&
                    ref.params() == listOf("Ljava/util/List;", "Ljava/lang/Object;"),
                "menuGroupsFor return $index is not preceded by $EXTENSION->addMenuItems(List, Object): ${call.opcode} $ref",
            )
            val range = call as RegisterRangeInstruction
            assertEquals(2, range.registerCount, "menuGroupsFor: addMenuItems register count")
            val scratch = range.startRegister
            for ((offset, source, what) in listOf(Triple(3, result, "the returned list"), Triple(2, stateRegister, "p1 (the BrowserState)"))) {
                val move = menuInsns[index - offset]
                assertTrue(
                    move.opcode == Opcode.MOVE_OBJECT_FROM16 && (move as TwoRegisterInstruction).registerB == source &&
                        move.registerA == scratch + (3 - offset),
                    "menuGroupsFor: addMenuItems does not get $what in v${scratch + 3 - offset}",
                )
            }
        }
        // p1 is still the BrowserState at the return: nothing in the method writes it.
        for (instruction in menuInsns) {
            if (!instruction.opcode.setsRegister() || instruction !is OneRegisterInstruction) continue
            val wide = instruction.opcode.setsWideRegister() && instruction.registerA + 1 == stateRegister
            assertTrue(
                instruction.registerA != stateRegister && !wide,
                "menuGroupsFor writes p1 (v$stateRegister): ${instruction.opcode}",
            )
        }
        // The entries go in front of the "settings" row.
        assertTrue(
            menuInsns.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "settings" },
            "menuGroupsFor no longer names the \"settings\" row",
        )

        // 4. MenuMiddleware.invoke(store, next, action) starts with onMenuAction(p3).
        val middleware = classDef(MENU_MIDDLEWARE).methods.single {
            it.name == "invoke" && it.params().size == 3 && it.implementation != null
        }
        assertRangeHookAtEntry(middleware, "onMenuAction", 3, 1, "MenuMiddleware.invoke")

        // AddonsMenu.Api reaches the resolved symbols by reflection (getDeclaredField/Method, so
        // visibility does not matter); check that each names a member of the expected shape here.
        fun type(key: String) = "L" + symbols.getValue(key).replace('.', '/') + ";"
        fun fieldOf(owner: String, key: String, fieldType: String?) {
            val field = classDef(type(owner)).fields.singleOrNull { it.name == symbols.getValue(key) && !AccessFlags.STATIC.isSet(it.accessFlags) }
                ?: error("${type(owner)} has no instance field ${symbols[key]} ($key)")
            if (fieldType != null) assertEquals(fieldType, field.type, "$key type")
        }
        fun publicMethod(type: String, name: String, params: List<String>) = assertTrue(
            AccessFlags.PUBLIC.isSet(classDef(type).method(name, params).accessFlags),
            "$type->$name(${params.joinToString("")}) is not public",
        )
        fieldOf("browserState", "browserState.extensions", "Ljava/util/Map;")
        fieldOf("tab", "tab.extensionState", "Ljava/util/Map;")
        fieldOf("extensionState", "extensionState.id", "Ljava/lang/String;")
        fieldOf("extensionState", "extensionState.name", "Ljava/lang/String;")
        fieldOf("extensionState", "extensionState.enabled", "Z")
        fieldOf("extensionState", "extensionState.isBuiltIn", "Z")
        fieldOf("extensionState", "extensionState.browserAction", type("action"))
        fieldOf("action", "action.title", "Ljava/lang/String;")
        fieldOf("action", "action.enabled", "Ljava/lang/Boolean;")
        fieldOf("action", "action.onClick", null)
        val onClickType = classDef(type("action")).fields.single { it.name == symbols.getValue("action.onClick") }.type
        publicMethod(onClickType, symbols.getValue("action.onClick.invoke"), emptyList())
        val selector = classDef(type("selectedTab.owner")).method(symbols.getValue("selectedTab.name"), listOf(type("browserState")))
        assertTrue(AccessFlags.STATIC.isSet(selector.accessFlags) && selector.returnType == type("tab"), "selector is not static ${type("tab")}")
        // Menu data classes: the constructors and members AddonsMenu.Api uses.
        val stateType = type("menu.state")
        assertTrue(AccessFlags.ENUM.isSet(classDef(stateType).accessFlags), "$stateType is not an enum")
        val stateNames = classDef(stateType).method("<clinit>", emptyList()).instructions()
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        assertTrue(stateNames.containsAll(listOf("DEFAULT", "DISABLED")), "$stateType does not name DEFAULT and DISABLED: $stateNames")
        val itemConstructors = classDef(type("menu.item")).methods.filter { it.name == "<init>" && AccessFlags.PUBLIC.isSet(it.accessFlags) }
        assertTrue(
            itemConstructors.any { it.params().containsAll(listOf(type("menu.title"), type("menu.event"), type("menu.icon"), stateType)) },
            "StandardMenuItem has no public constructor taking a title, MenuEvent, MenuItemIcon and MenuItemState",
        )
        assertTrue(type("menu.event") in classDef(MENU_ITEM_TAPPED).interfaces, "MenuItemTapped does not implement ${type("menu.event")}")
        assertEquals(type("menu.icon"), classDef(type("menu.iconDrawable")).superclass, "MenuItemIconDrawable superclass")
        assertEquals(type("menu.group"), classDef(type("menu.row")).superclass, "Row superclass")
        val textInterfaces = classDef(type("menu.textString")).interfaces
        assertTrue(
            classDef(type("menu.title")).methods.count { m ->
                m.name == "<init>" && AccessFlags.PUBLIC.isSet(m.accessFlags) && m.params().size == 1 && m.params()[0] in textInterfaces
            } == 1,
            "MenuItemTitle has no single public constructor taking a Text",
        )
        publicMethod(type("menu.textString"), "<init>", listOf("Ljava/lang/String;"))
        publicMethod(type("menu.iconDrawable"), "<init>", listOf("Landroid/graphics/drawable/Drawable;"))
        publicMethod(type("menu.group"), symbols.getValue("menu.group.id"), emptyList())
        publicMethod(type("menu.row"), "<init>", listOf("Ljava/lang/String;", "Ljava/util/List;"))
        assertTrue(AccessFlags.INTERFACE.isSet(classDef(FOCUS_MENU_ITEM).accessFlags), "$FOCUS_MENU_ITEM is not an interface")
        publicMethod(MENU_ITEM_TAPPED, "<init>", listOf(FOCUS_MENU_ITEM))
        publicMethod(MENU_ITEM_TAPPED, "getItem", emptyList())

        // 5. WebExtension$Action.openPopup(GeckoResult, String) hands p1 to onOpenPopup first and
        // keeps its body (the popup flag + loadUri listener).
        val openPopup = classDef(ACTION).method("openPopup", listOf(GECKO_RESULT, "Ljava/lang/String;"))
        val popup = assertRangeHookAtEntry(openPopup, "onOpenPopup", 1, 1, "Action.openPopup")
        assertTrue(
            popup.drop(1).any { it.methodRef()?.let { ref -> ref.definingClass == GECKO_RESULT && ref.name == "accept" } == true },
            "Action.openPopup no longer attaches its own listener",
        )

        // AddonsManager.openPrivateTab finds these by shape (R8 renames them in 162.0): the
        // TabsUseCases getter whose type has the one static 13-parameter invoke$default, and
        // the AppStore's one public void method accepting the OpenTab action.
        classDef(FOCUS_APPLICATION).method("getComponents", emptyList())
        val components = classDef("Lorg/mozilla/focus/Components;")
        val tabsUseCases = components.method("getTabsUseCases", emptyList()).returnType
        fun addTabDefaults(useCase: String) = byType[useCase]?.methods?.filter { m ->
            val p = m.params()
            AccessFlags.STATIC.isSet(m.accessFlags) && p.size == 13 && p[0] == useCase && p[1] == "Ljava/lang/String;" && p[2] == "Z" &&
                p[9] == "Z" && p[12] == "I" && m.returnType == "Ljava/lang/String;"
        }.orEmpty()
        val addTabGetters = classDef(tabsUseCases).methods.filter {
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) && it.params().isEmpty() &&
                addTabDefaults(it.returnType).size == 1
        }
        assertEquals(1, addTabGetters.size, "TabsUseCases ($tabsUseCases) AddNewTabUseCase getters: ${addTabGetters.map { it.name }}")
        assertEquals(
            listOf("Lh18\$a;", "Ljava/lang/String;", "Z", "Ljava/lang/String;", "Lvi2\$b;", "Ljava/lang/String;", "Lvi2;", "Lnd7\$a;",
                "Ljava/lang/String;", "Z", "Ljava/lang/String;", "Ljava/lang/String;", "I"),
            addTabDefaults(addTabGetters.single().returnType).single().params(),
            "162.0.1 AddNewTabUseCase.invoke\$default signature",
        )
        components.method("getAppStore", emptyList())
        val openTab = classDef("Lorg/mozilla/focus/state/AppAction\$OpenTab;")
        openTab.method("<init>", listOf("Ljava/lang/String;"))
        fun supertypes(type: String): Set<String> {
            val seen = linkedSetOf<String>()
            val queue = ArrayDeque(listOf(type))
            while (queue.isNotEmpty()) {
                val next = queue.removeFirst()
                if (!seen.add(next)) continue
                byType[next]?.let { def -> def.superclass?.let(queue::add); queue.addAll(def.interfaces) }
            }
            return seen
        }
        val openTabTypes = supertypes(openTab.type) - "Ljava/lang/Object;"
        val dispatchers = supertypes("Lorg/mozilla/focus/state/AppStore;").mapNotNull { byType[it] }.flatMap { def ->
            def.methods.filter {
                AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                    it.params().size == 1 && it.params()[0] in openTabTypes
            }
        }
        assertEquals(1, dispatchers.size, "AppStore dispatch(Action) candidates: ${dispatchers.map { "${it.definingClass}->${it.name}${it.params()}" }}")
        assertTrue(
            classDef(CONTROLLER).fields.any { it.name == "mDebuggerDelegate" },
            "WebExtensionController.mDebuggerDelegate is gone",
        )
        assertTrue(
            classDef("Lorg/mozilla/geckoview/GeckoRuntime;").fields.any {
                it.name == "sRuntime" && AccessFlags.STATIC.isSet(it.accessFlags)
            },
            "GeckoRuntime.sRuntime is gone",
        )
        val geckoView = classDef("Lorg/mozilla/geckoview/GeckoView;")
        geckoView.method("<init>", listOf("Landroid/content/Context;"))
        geckoView.method("setSession", listOf("Lorg/mozilla/geckoview/GeckoSession;"))
        geckoView.method("releaseSession", emptyList())

        // The extension is compiled against stubs of GeckoView and kotlin. Every member it names
        // directly must exist in Focus with that exact descriptor (declared on the class or a
        // supertype), or the call fails at runtime with NoSuchMethodError / NoSuchFieldError.
        fun declares(owner: String, matches: (ClassDef) -> Boolean): Boolean {
            val seen = mutableSetOf<String>()
            val queue = ArrayDeque(listOf(owner))
            while (queue.isNotEmpty()) {
                val def = byType[queue.removeFirst()]?.takeIf { seen.add(it.type) } ?: continue
                if (matches(def)) return true
                def.superclass?.let(queue::add)
                queue.addAll(def.interfaces)
            }
            return false
        }
        fun hasMethod(owner: String, name: String, params: List<String>, returnType: String) =
            declares(owner) { def -> def.methods.any { it.name == name && it.params() == params && it.returnType == returnType } }
        fun MethodReference.descriptor() = "$definingClass->$name(${params().joinToString("")})$returnType"
        val stubbed = listOf("Lorg/mozilla/geckoview/", "Lkotlin/")
        fun isStubbed(type: String) = stubbed.any { type.startsWith(it) }
        val extensionClasses = classes.filter { it.type.startsWith(EXTENSION_PACKAGE) }
        val referencedMethods = mutableSetOf<String>()
        for (def in extensionClasses) {
            for (type in listOfNotNull(def.superclass) + def.interfaces) {
                if (isStubbed(type)) classDef(type)
            }
            for (insn in def.methods.flatMap { it.instructions() }) {
                when (val ref = (insn as? ReferenceInstruction)?.reference) {
                    is MethodReference -> if (isStubbed(ref.definingClass)) {
                        referencedMethods += ref.descriptor()
                        assertTrue(
                            hasMethod(ref.definingClass, ref.name, ref.params(), ref.returnType),
                            "${def.type} calls ${ref.descriptor()}, which Focus does not have",
                        )
                    }
                    is FieldReference -> if (isStubbed(ref.definingClass)) {
                        assertTrue(
                            declares(ref.definingClass) { owner -> owner.fields.any { it.name == ref.name && it.type == ref.type } },
                            "${def.type} reads ${ref.definingClass}->${ref.name}:${ref.type}, which Focus does not have",
                        )
                    }
                    is TypeReference -> if (isStubbed(ref.type)) classDef(ref.type)
                    else -> {}
                }
            }
        }
        // The members named in the review, by exact descriptor: the extension calls them and Focus has them.
        val webExtension = "Lorg/mozilla/geckoview/WebExtension;"
        val promptArgs = listOf(webExtension, "[Ljava/lang/String;", "[Ljava/lang/String;", "[Ljava/lang/String;")
        val required = listOf(
            "$CONTROLLER->install(Ljava/lang/String;Ljava/lang/String;)$GECKO_RESULT",
            "$CONTROLLER->enable(${webExtension}I)$GECKO_RESULT",
            "$CONTROLLER->disable(${webExtension}I)$GECKO_RESULT",
            "Lorg/mozilla/geckoview/WebExtension\$PermissionPromptResponse;-><init>" +
                "(Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/lang/Boolean;)V",
        )
        for (descriptor in required) {
            assertTrue(descriptor in referencedMethods, "the extension no longer calls $descriptor")
        }
        // GeckoView calls the prompt delegate through the interface: AddonPromptDelegate must
        // override the three methods (158.0, 159.0.1 and 160.0) with their exact descriptors.
        val focusPromptDelegate = classDef(PROMPT_DELEGATE)
        for (name in listOf("onInstallPromptRequest", "onUpdatePrompt", "onOptionalPrompt")) {
            assertTrue(
                focusPromptDelegate.methods.any { it.name == name && it.params() == promptArgs && it.returnType == GECKO_RESULT },
                "$PROMPT_DELEGATE has no $name(${promptArgs.joinToString("")})$GECKO_RESULT",
            )
            assertTrue(
                promptDelegate.methods.any {
                    it.name == name && it.params() == promptArgs && it.returnType == GECKO_RESULT && it.implementation != null
                },
                "AddonPromptDelegate does not override $name(${promptArgs.joinToString("")})$GECKO_RESULT",
            )
        }
        // javac inlines the stubs' compile-time constants: they must still have the stub's value.
        fun constant(type: String, name: String) =
            classDef(type).fields.singleOrNull { it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) }?.initialValue
        assertEquals(
            "manager",
            (constant(CONTROLLER, "INSTALLATION_METHOD_MANAGER") as? StringEncodedValue)?.value,
            "WebExtensionController.INSTALLATION_METHOD_MANAGER",
        )
        assertEquals(
            1,
            (constant("Lorg/mozilla/geckoview/WebExtensionController\$EnableSource;", "USER") as? IntEncodedValue)?.value,
            "WebExtensionController.EnableSource.USER",
        )
    }
}
