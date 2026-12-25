package app.mapsvoice.patches.files

import app.mapsvoice.patches.settings.addToBydSettings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

// Two panes (Files): Files' wide-screen layout, home beside a folder, on Android versions without activity embedding
// (Android 12 and older). From Android 12L on Files splits its home screen and its folder screen (two activities) with
// activity embedding; before that, this patch puts the folder screen's fragment in a pane of the home screen itself.
//
// 1. ActivityContext (FilesActivityContext.kt): the home screen gets half its width as its configuration.
// 2. TwoPane.showFolder: written here with the calls Files' folder activity makes in its onCreate (1.13458:
//    FileBrowserRegularActivity: dO() getSupportFragmentManager, d(id) findFragmentById, s a transaction,
//    iwy the folder fragment, vwf.h, rvf.b(fragment, jcs) its folder, s.p replace, s.c commit) and the folder read
//    from the Intent as Files reads it (rda.g: ucu.m(extras, "activity_params", jcs.a, vjh.a())).
// 3. The home screen: TwoPane.attach at the end of onCreate (adds the pane), TwoPane.open at the start of its
//    startActivity (a folder goes to the pane), TwoPane.up at the start of onOptionsItemSelected (the pane's up arrow);
//    AndroidX's Back fallback (of.z, where Back goes to Android when nothing
//    else takes it) asks TwoPane.back first (the pane goes back to Recents).
// 4. The choice: Settings › BYD Settings › Two panes (folders on the right, on the left, or off).

private const val TWO_PANE = "Lapp/mapsvoice/extension/twopane/TwoPane;"
private const val HOME = "Lcom/google/android/apps/nbu/files/home/HomeActivity;"
private const val STORAGE = "Lcom/google/android/apps/nbu/files/advancedbrowsing/browser/AdvancedBrowsingActivity;"
private const val FOLDERS = "Lcom/google/android/apps/nbu/files/documentbrowser/filebrowser/FileBrowserRegularActivity;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val INTENT = "Landroid/content/Intent;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val MENU_ITEM = "Landroid/view/MenuItem;"
private val logger = Logger.getLogger("app.mapsvoice.patches.files.FilesTwoPanesPatch")

/** How Files reads an activity's parameters from its Intent (rda.g). */
internal object ActivityParamsFingerprint : Fingerprint(
    filters = listOf(
        string("activity_params"),
        string("Failed to get provided Intent params."),
    ),
)

@Suppress("unused")
val filesTwoPanesPatch = patch(
    name = "Two panes",
    description = "On Android 12 and older, shows Files' wide-screen layout (home beside a folder) that newer Android " +
        "versions get: folders on the right or the left, in Settings › BYD Settings › Two panes.",
) {
    compatibleWith(COMPATIBILITY_FILES)
    extendWith("extensions/extension.mpe")

    execute {
        writeStorage(writeShowFolder())
        hookHome()
        hookBack()
        hookActivityContexts()
        addToBydSettings(TWO_PANE)
    }
}

private fun Instruction.call() = getReference<MethodReference>()
private fun MethodReference.params() = parameterTypes.map(CharSequence::toString)
private fun MethodReference.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun fail(what: String): Nothing = throw PatchException("Two panes: $what")

/** What the folder screen's code gives for the storage screen too. */
private class Shared(
    val declaring: String,
    val getFragmentManager: String,
    val fragmentManager: String,
    val transactionType: String,
    val transactionInit: MethodReference,
    val replace: MethodReference,
    val registry: MethodReference,
    val parse: MethodReference,
)

/** TwoPane.showFolder(home, paneId, intent, replace), as Files' folder activity shows its fragment. */
private fun writeShowFolder(): Shared {
    val onCreate = classDefBy(FOLDERS).methods.singleOrNull {
        it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf(BUNDLE)
    } ?: fail("no onCreate in the folder activity")
    val code = onCreate.implementation!!.instructions.toList()

    // fm = this.dO(); if (fm.d(R.id.content) == null) { ... }
    val findAt = code.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL && it.call()?.let { c -> c.params() == listOf("I") && c.returnType.startsWith("L") } == true
    }.takeIf { it >= 0 } ?: fail("no findFragmentById in the folder activity")
    val find = code[findAt].call()!!
    val fragmentManager = find.definingClass
    val getFragmentManager = (findAt - 1 downTo 0).firstNotNullOfOrNull { i ->
        code[i].call()?.takeIf { code[i].opcode == Opcode.INVOKE_VIRTUAL && it.params().isEmpty() && it.returnType == fragmentManager }
    } ?: fail("no getSupportFragmentManager in the folder activity")

    var at = findAt
    fun next(what: String, test: (Instruction) -> Boolean): Int =
        (at + 1 until code.size).firstOrNull { test(code[it]) }?.also { at = it } ?: fail("no $what in the folder activity")

    val transactionType = code[next("transaction") { it.opcode == Opcode.NEW_INSTANCE }].getReference<TypeReference>()!!.type
    val transactionInit = code[next("transaction constructor") {
        it.opcode == Opcode.INVOKE_DIRECT && it.call()?.name == "<init>" && it.call()?.definingClass == transactionType
    }].call()!!
    if (transactionInit.params() != listOf(fragmentManager)) fail("unexpected transaction constructor $transactionInit")
    val fragmentType = code[next("fragment") { it.opcode == Opcode.NEW_INSTANCE }].getReference<TypeReference>()!!.type
    val fragmentInit = code[next("fragment constructor") {
        it.opcode == Opcode.INVOKE_DIRECT && it.call()?.name == "<init>" && it.call()?.definingClass == fragmentType
    }].call()!!
    if (fragmentInit.params().isNotEmpty()) fail("unexpected fragment constructor $fragmentInit")
    val prepare = code[next("fragment setup") { it.opcode == Opcode.INVOKE_STATIC && it.call()?.params()?.size == 1 }].call()!!
    val argumentsAt = next("fragment arguments") { it.opcode == Opcode.INVOKE_STATIC && it.call()?.params()?.size == 2 }
    val arguments = code[argumentsAt].call()!!
    val replace = code[next("replace") {
        it.opcode == Opcode.INVOKE_VIRTUAL && it.call()?.params()?.let { p -> p.size == 3 && p[0] == "I" } == true
    }].call()!!
    val commit = code[next("commit") { it.opcode == Opcode.INVOKE_VIRTUAL && it.call()?.params()?.isEmpty() == true }].call()!!

    // The folder (jcs): the register rvf.b gets, read from the activity's peer.
    val folderRegister = (code[argumentsAt] as FiveRegisterInstruction).registerD
    val folderType = (argumentsAt - 1 downTo findAt).firstNotNullOfOrNull { i ->
        code[i].takeIf { it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerA == folderRegister }
            ?.getReference<FieldReference>()?.type
    } ?: fail("no folder for the fragment")
    val defaults = classDefBy(folderType).fields.filter {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.type == folderType
    }
    val default = (defaults.singleOrNull() ?: defaults.firstOrNull { it.name == "a" }) ?: fail("no default $folderType")

    // Where getSupportFragmentManager is declared (above the folder activity, so the home screen has it too).
    var declaring: String? = null
    var type: String? = classDefBy(FOLDERS).superclass
    while (type != null && declaring == null) {
        val def = classDefByOrNull(type) ?: break
        if (def.methods.any { it.name == getFragmentManager.name && it.parameterTypes.isEmpty() && it.returnType == fragmentManager }) {
            declaring = type
        }
        type = def.superclass
    }
    declaring ?: fail("no class declaring ${getFragmentManager.name}()")
    var homeType: String? = HOME
    var homeHasIt = false
    while (homeType != null) {
        if (homeType == declaring) homeHasIt = true
        homeType = classDefByOrNull(homeType)?.superclass
    }
    if (!homeHasIt) fail("the home screen has no $declaring")

    // The folder from the Intent, as Files reads it.
    val params = ActivityParamsFingerprint.method.implementation!!.instructions.toList()
    val registry = params.firstNotNullOfOrNull { i ->
        i.call()?.takeIf { i.opcode == Opcode.INVOKE_STATIC && it.params().isEmpty() }
    } ?: fail("no extension registry")
    val parse = params.firstNotNullOfOrNull { i ->
        i.call()?.takeIf { i.opcode == Opcode.INVOKE_STATIC && it.params().size == 4 && it.params()[0] == BUNDLE }
    } ?: fail("no parameter parsing")

    val twoPane = mutableClassDefBy(TWO_PANE)
    val stub = twoPane.methods.singleOrNull { it.name == "showFolder" } ?: fail("no TwoPane.showFolder")
    twoPane.methods.remove(stub)
    val method = ImmutableMethod(
        TWO_PANE, "showFolder",
        listOf(ACTIVITY, "I", INTENT, "Z").map { ImmutableMethodParameter(it, null, null) },
        "V", AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null, null, MutableMethodImplementation(9),
    ).toMutable().apply {
        // p0 home, p1 pane id, p2 intent (or null), p3 replace
        addInstructionsWithLabels(
            0,
            """
                check-cast p0, $declaring
                invoke-virtual { p0 }, $declaring->${getFragmentManager.name}()$fragmentManager
                move-result-object v0
                if-nez p3, :build
                invoke-virtual { v0, p1 }, ${find.smali()}
                move-result-object v1
                if-eqz v1, :build
                return-void
                :build
                sget-object v1, ${default.definingClass}->${default.name}:${default.type}
                if-eqz p2, :show
                invoke-virtual { p2 }, $INTENT->getExtras()$BUNDLE
                move-result-object v2
                if-eqz v2, :show
                const-string v3, "activity_params"
                invoke-virtual { v2, v3 }, $BUNDLE->containsKey(Ljava/lang/String;)Z
                move-result v4
                if-eqz v4, :show
                invoke-static { }, ${registry.smali()}
                move-result-object v4
                invoke-static { v2, v3, v1, v4 }, ${parse.smali()}
                move-result-object v1
                check-cast v1, $folderType
                :show
                new-instance v2, $transactionType
                invoke-direct { v2, v0 }, ${transactionInit.smali()}
                new-instance v3, $fragmentType
                invoke-direct { v3 }, ${fragmentInit.smali()}
                invoke-static { v3 }, ${prepare.smali()}
                invoke-static { v3, v1 }, ${arguments.smali()}
                const/4 v4, 0x0
                invoke-virtual { v2, p1, v3, v4 }, ${replace.smali()}
                invoke-virtual { v2 }, ${commit.smali()}
                return-void
            """,
        )
    }
    twoPane.methods.add(method)
    writeStub(
        "paneFilled", 3,
        """
            check-cast p0, $declaring
            invoke-virtual { p0 }, $declaring->${getFragmentManager.name}()$fragmentManager
            move-result-object v0
            invoke-virtual { v0, p1 }, ${find.smali()}
            move-result-object v0
            if-eqz v0, :empty
            const/4 v0, 0x1
            return v0
            :empty
            const/4 v0, 0x0
            return v0
        """,
    )
    val fragmentBase = replace.params()[1]
    writeStub(
        "clearPane", 6,
        """
            check-cast p0, $declaring
            invoke-virtual { p0 }, $declaring->${getFragmentManager.name}()$fragmentManager
            move-result-object v0
            new-instance v1, $transactionType
            invoke-direct { v1, v0 }, ${transactionInit.smali()}
            new-instance v2, $fragmentBase
            invoke-direct { v2 }, $fragmentBase-><init>()V
            const/4 v3, 0x0
            invoke-virtual { v1, p1, v2, v3 }, ${replace.smali()}
            invoke-virtual { v1 }, ${commit.smali()}
            return-void
        """,
    )
    logger.info("Two panes: showFolder with $fragmentType ($folderType) in $declaring's ${getFragmentManager.name}()")
    return Shared(declaring, getFragmentManager.name, fragmentManager, transactionType, transactionInit, replace, registry, parse)
}

/** Replaces the stub TwoPane.[name] (static) with [code], in [registers] registers (the parameters included). */
private fun writeStub(name: String, registers: Int, code: String) {
    val twoPane = mutableClassDefBy(TWO_PANE)
    val stub = twoPane.methods.singleOrNull { it.name == name } ?: fail("no TwoPane.$name")
    twoPane.methods.remove(stub)
    twoPane.methods.add(
        ImmutableMethod(
            TWO_PANE, name,
            stub.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) },
            stub.returnType, stub.accessFlags, null, null, MutableMethodImplementation(registers),
        ).toMutable().apply { addInstructionsWithLabels(0, code) },
    )
}

/**
 * The storage screen (Internal storage, Other storage: 1.13458 AdvancedBrowsingActivity) in the pane: its fragment
 * shown as its activity's peer does (huc.a), its parameters read from the Intent (huc's constructor), and the events
 * its fragment sends to its activity (registered in its onCreate: up, a breadcrumb, a subfolder, the menu) found for
 * TwoPane to take them on the pane.
 */
private fun writeStorage(shared: Shared) {
    val onCreate = classDefBy(STORAGE).methods.singleOrNull {
        it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf(BUNDLE)
    } ?: fail("no onCreate in the storage screen")
    val code = onCreate.implementation!!.instructions.toList()

    // The peer (huc): the class with a constructor taking the storage screen, and its show(params) method (huc.a).
    val peer = code.firstNotNullOfOrNull { i ->
        i.call()?.takeIf { c ->
            i.opcode == Opcode.INVOKE_VIRTUAL && c.params().size == 1 && c.returnType == "V" &&
                classDefByOrNull(c.definingClass)?.methods?.any { m ->
                    m.name == "<init>" && m.parameterTypes.firstOrNull()?.toString() == STORAGE
                } == true
        }
    } ?: fail("no peer in the storage screen")
    val paramsType = peer.params()[0]
    val peerClass = classDefBy(peer.definingClass)
    val show = peerClass.methods.single { it.name == peer.name && it.parameterTypes.map(CharSequence::toString) == listOf(paramsType) }
        .implementation!!.instructions.toList()
    fun showCall(what: String, test: (MethodReference, Instruction) -> Boolean) =
        show.firstNotNullOfOrNull { i -> i.call()?.takeIf { test(it, i) } } ?: fail("no $what in the storage screen")
    val fragmentType = show.first { it.opcode == Opcode.NEW_INSTANCE }.getReference<TypeReference>()!!.type
    val fragmentInit = showCall("fragment constructor") { c, _ -> c.definingClass == fragmentType && c.name == "<init>" }
    val prepare = showCall("fragment setup") { c, i -> i.opcode == Opcode.INVOKE_STATIC && c.params().size == 1 }
    val arguments = showCall("fragment arguments") { c, i -> i.opcode == Opcode.INVOKE_STATIC && c.params().size == 2 }
    val listField = show.firstNotNullOfOrNull { i ->
        i.getReference<FieldReference>()?.takeIf { i.opcode == Opcode.IGET_OBJECT && it.definingClass == paramsType }
    } ?: fail("no folder list in the storage parameters")
    val count = showCall("back stack count") { c, _ -> c.definingClass == shared.fragmentManager && c.params().isEmpty() && c.returnType == "I" }
    val addToBackStack = showCall("back stack") { c, i -> i.opcode == Opcode.INVOKE_VIRTUAL && c.params() == listOf("Ljava/lang/String;") && c.name != "<init>" }
    val commit = showCall("commit") { c, i -> i.opcode == Opcode.INVOKE_VIRTUAL && c.params() == listOf("Z", "Z") }
    val execute = showCall("pending transactions") { c, _ -> c.definingClass == shared.fragmentManager && c.params().isEmpty() && c.returnType == "V" }

    // Its parameters (huc's constructor: rda.g(hvu.a) -> hvu.c, or hvv.a).
    val init = peerClass.methods.single { it.name == "<init>" }.implementation!!.instructions.toList()
    val wrapperDefault = init.firstNotNullOfOrNull { i -> i.getReference<FieldReference>()?.takeIf { i.opcode == Opcode.SGET_OBJECT } }
        ?: fail("no storage parameters' default")
    val wrapperField = init.firstNotNullOfOrNull { i ->
        i.getReference<FieldReference>()?.takeIf { i.opcode == Opcode.IGET_OBJECT && it.definingClass == wrapperDefault.type && it.type == paramsType }
    } ?: fail("no storage parameters")
    val paramsDefault = init.firstNotNullOfOrNull { i ->
        i.getReference<FieldReference>()?.takeIf { i.opcode == Opcode.SGET_OBJECT && it.type == paramsType }
    } ?: fail("no storage parameters' own default")

    // The events: const-class E; ... new peer listener(peer, which) ...; sus.az(activity, E, listener).
    // Followed register by register: Class constants, int constants, and the listeners made with them.
    val events = mutableMapOf<Int, String>()
    var listen: MethodReference? = null
    val classes = mutableMapOf<Int, String>()
    val literals = mutableMapOf<Int, Int>()
    val listeners = mutableMapOf<Int, Int>()
    var made: Int? = null
    for (i in code) {
        if (i.opcode == Opcode.CONST_CLASS) {
            classes[(i as OneRegisterInstruction).registerA] = i.getReference<TypeReference>()!!.type
        }
        if (i is NarrowLiteralInstruction && i is OneRegisterInstruction &&
            (i.opcode == Opcode.CONST_4 || i.opcode == Opcode.CONST_16 || i.opcode == Opcode.CONST)
        ) literals[i.registerA] = i.narrowLiteral
        if (i.opcode == Opcode.NEW_INSTANCE) made = (i as OneRegisterInstruction).registerA
        val c = i.call() ?: continue
        if (i.opcode == Opcode.INVOKE_DIRECT && c.name == "<init>" && c.params() == listOf("Ljava/lang/Object;", "I")) {
            val args = i as FiveRegisterInstruction
            listeners[args.registerC] = literals[args.registerE] ?: continue
        }
        if (i.opcode == Opcode.INVOKE_STATIC && c.params().size == 3 && c.params()[0] == ACTIVITY && c.params()[1] == "Ljava/lang/Class;") {
            val args = i as FiveRegisterInstruction
            listen = c
            val which = listeners[args.registerE] ?: fail("no event listener number")
            events[which] = classes[args.registerD] ?: fail("no event class")
        }
    }
    val activityListen = listen ?: fail("no event listeners in the storage screen")
    if (events.keys != setOf(0, 1, 2, 3)) fail("unexpected storage events $events")
    val listenerType = activityListen.params()[2]
    val viewListen = classDefBy(activityListen.definingClass).methods.firstOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "Ljava/lang/Class;", listenerType)
    } ?: fail("no view event listeners")
    val handled = classDefBy(listenerType).methods.single().returnType
    val handledField = classDefBy(handled).fields.firstOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == handled }
        ?: fail("no event result")
    // (The transaction's calls are named on its superclass, FragmentTransaction: 1.13458 ca.)
    // The breadcrumb event's back stack entry: the int its listener (case 0) passes to Integer.toString.
    val crumb = events.getValue(0)
    val crumbField = classDefBy(crumb).fields.filter { it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val crumbName = crumbField.lastOrNull() ?: fail("no breadcrumb entry")
    val pop = shared.fragmentManager.let { fm ->
        classDefBy(fm).methods.firstOrNull {
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I", "I")
        } ?: fail("no back stack pop")
    }

    val fm = shared.fragmentManager
    val getFm = "${shared.declaring}->${shared.getFragmentManager}()$fm"
    writeStub(
        "showStorage", 9,
        """
            check-cast p0, ${shared.declaring}
            check-cast p2, $paramsType
            new-instance v0, $fragmentType
            invoke-direct { v0 }, ${fragmentInit.smali()}
            invoke-static { v0 }, ${prepare.smali()}
            invoke-static { v0, p2 }, ${arguments.smali()}
            invoke-virtual { p0 }, $getFm
            move-result-object v1
            new-instance v2, ${shared.transactionType}
            invoke-direct { v2, v1 }, ${shared.transactionInit.smali()}
            const/4 v3, 0x0
            invoke-virtual { v2, p1, v0, v3 }, ${shared.replace.smali()}
            if-eqz p3, :commit
            invoke-virtual { v1 }, ${count.smali()}
            move-result v3
            invoke-static { v3 }, Ljava/lang/Integer;->toString(I)Ljava/lang/String;
            move-result-object v3
            invoke-virtual { v2, v3 }, ${addToBackStack.smali()}
            :commit
            const/4 v3, 0x0
            const/4 v4, 0x1
            invoke-virtual { v2, v3, v4 }, ${commit.smali()}
            invoke-virtual { v1 }, ${execute.smali()}
            return-void
        """,
    )
    writeStub(
        "storageParams", 6,
        """
            sget-object v0, ${wrapperDefault.definingClass}->${wrapperDefault.name}:${wrapperDefault.type}
            if-eqz p0, :read
            invoke-virtual { p0 }, $INTENT->getExtras()$BUNDLE
            move-result-object v1
            if-eqz v1, :read
            const-string v2, "activity_params"
            invoke-virtual { v1, v2 }, $BUNDLE->containsKey(Ljava/lang/String;)Z
            move-result v3
            if-eqz v3, :read
            invoke-static { }, ${shared.registry.smali()}
            move-result-object v3
            invoke-static { v1, v2, v0, v3 }, ${shared.parse.smali()}
            move-result-object v0
            :read
            check-cast v0, ${wrapperDefault.type}
            iget-object v0, v0, ${wrapperField.definingClass}->${wrapperField.name}:${wrapperField.type}
            if-nez v0, :done
            sget-object v0, ${paramsDefault.definingClass}->${paramsDefault.name}:${paramsDefault.type}
            :done
            return-object v0
        """,
    )
    writeStub(
        "storageDepth", 2,
        """
            check-cast p0, ${shared.declaring}
            invoke-virtual { p0 }, $getFm
            move-result-object v0
            invoke-virtual { v0 }, ${count.smali()}
            move-result v0
            return v0
        """,
    )
    writeStub(
        "popStorage", 5,
        """
            check-cast p0, ${shared.declaring}
            invoke-virtual { p0 }, $getFm
            move-result-object v0
            const/4 v1, -0x1
            const/4 v2, 0x1
            invoke-virtual { v0, p1, v1, v2 }, $fm->${pop.name}(Ljava/lang/String;II)${pop.returnType}
            return-void
        """,
    )
    writeStub(
        "addListener", 3,
        """
            check-cast p2, $listenerType
            invoke-static { p0, p1, p2 }, ${viewListen.definingClass}->${viewListen.name}(Landroid/view/View;Ljava/lang/Class;$listenerType)V
            return-void
        """,
    )
    writeStub("listenerType", 1, "const-class v0, $listenerType\nreturn-object v0")
    writeStub("handled", 1, "sget-object v0, ${handledField.definingClass}->${handledField.name}:$handled\nreturn-object v0")
    val names = listOf("upEvent" to 1, "crumbEvent" to 0, "openEvent" to 2, "menuEvent" to 3)
    names.forEach { (name, which) -> writeStub(name, 1, "const-class v0, ${events.getValue(which)}\nreturn-object v0") }
    writeStub(
        "crumbName", 2,
        """
            check-cast p0, $crumb
            iget v0, p0, $crumb->${crumbName.name}:I
            return v0
        """,
    )
    logger.info("Two panes: storage screen $fragmentType ($paramsType), events $events, listeners ${viewListen.name}")
}

/** The home screen: the pane after onCreate, folders into it from startActivity. */
private fun hookHome() {
    val home = mutableClassDefBy(HOME)

    val onCreate = home.methods.singleOrNull {
        it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf(BUNDLE)
    } ?: fail("no onCreate in the home screen")
    val returns = onCreate.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    if (returns.isEmpty()) fail("the home screen's onCreate never returns")
    returns.reversed().forEach {
        onCreate.addInstructionsAtControlFlowLabel(it, "invoke-static/range { p0 .. p0 }, $TWO_PANE->attach($ACTIVITY)V")
    }

    val starts = home.methods.filter {
        it.name == "startActivity" && it.returnType == "V" && it.parameterTypes.firstOrNull()?.toString() == INTENT &&
            it.implementation != null
    }
    if (starts.isEmpty()) fail("no startActivity in the home screen")
    starts.forEach { start ->
        start.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p1 }, $TWO_PANE->open($ACTIVITY$INTENT)$INTENT
                move-result-object p1
                if-nez p1, :start
                return-void
            """,
            ExternalLabel("start", start.getInstruction(0)),
        )
    }
    // The up arrow of the pane's toolbar (the home screen's action bar), before the home screen's drawer takes it.
    val options = home.methods.singleOrNull {
        it.name == "onOptionsItemSelected" && it.returnType == "Z" &&
            it.parameterTypes.map(CharSequence::toString) == listOf(MENU_ITEM) && it.implementation != null
    } ?: fail("no onOptionsItemSelected in the home screen")
    if (options.implementation!!.registerCount < 3) fail("no free register in onOptionsItemSelected")
    options.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p0 .. p1 }, $TWO_PANE->up($ACTIVITY$MENU_ITEM)Z
            move-result v0
            if-eqz v0, :options
            return v0
        """,
        ExternalLabel("options", options.getInstruction(0)),
    )
    logger.info("Two panes: home screen hooked (onCreate, ${starts.size} startActivity, onOptionsItemSelected)")
}

/** AndroidX's Back fallback (of.z: super.onBackPressed() when nothing else takes Back) asks TwoPane.back first. */
private fun hookBack() {
    var type: String? = HOME
    while (type != null) {
        val def = classDefByOrNull(type) ?: break
        // The method (other than onBackPressed itself) that calls Activity.onBackPressed: an instance method, or a
        // static one taking the activity; its first register (p0) is the activity either way.
        val fallback = def.methods.firstOrNull { method ->
            val static = AccessFlags.STATIC.isSet(method.accessFlags)
            method.name != "onBackPressed" && method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == (if (static) listOf(type) else emptyList()) &&
                method.implementation?.instructions?.any {
                    // super.onBackPressed(): named on the superclass (1.13458: ck), so Activity's in the end.
                    it.call()?.let { c ->
                        c.name == "onBackPressed" && c.parameterTypes.isEmpty() && c.definingClass == def.superclass
                    } == true
                } == true
        }
        if (fallback != null) {
            val method = mutableClassDefBy(type).methods.first { it.name == fallback.name && it.parameterTypes == fallback.parameterTypes }
            // One parameter register (the activity), so v0 is a free local at the start.
            if (method.implementation!!.registerCount < 2) fail("no free register in $type->${method.name}")
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $TWO_PANE->back($ACTIVITY)Z
                    move-result v0
                    if-eqz v0, :fallback
                    return-void
                """,
                ExternalLabel("fallback", method.getInstruction(0)),
            )
            logger.info("Two panes: Back fallback $type->${method.name}")
            return
        }
        type = def.superclass
    }
    fail("no Back fallback above the home screen")
}
