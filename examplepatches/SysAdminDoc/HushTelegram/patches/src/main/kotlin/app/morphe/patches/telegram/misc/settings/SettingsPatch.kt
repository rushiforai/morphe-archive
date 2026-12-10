/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.morphe.patches.telegram.misc.settings

import app.morphe.util.names.loadsInt
import app.morphe.util.names.origRef
import app.morphe.util.names.addInstruction
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.api.passkeyGatePatch
import app.morphe.patches.telegram.misc.api.signInHelpPatch
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.TELEGRAM_APPLICATION
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.theme.appThemePatch
import app.morphe.util.ControlFlow
import app.morphe.util.RegisterLiveness
import app.morphe.util.RegisterKind
import app.morphe.util.RegisterKinds
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.superclassChain
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origInterfaces
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origString
import app.morphe.util.names.origSuperclass
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull

internal const val ENTRY = "$EXTENSION_PACKAGE/settings/SettingsEntry;"

/** The activity Telegram's launcher opens. A manifest name is never obfuscated. */
internal const val MAIN_ACTIVITY = "Lorg/telegram/ui/LaunchActivity;"

/** [MAIN_ACTIVITY] as the manifest writes it. */
internal const val MAIN_ACTIVITY_NAME = "org.telegram.ui.LaunchActivity"

/**
 * The activity alias the settings patch adds for Android's App info page. Its name sits in the
 * extension's package, so it can't meet a component of Telegram's own.
 */
internal const val SETTINGS_ALIAS_NAME = "app.hushtelegram.extension.telegram.settings.OpenSettings"

/** The intent Android's App info page sends to "Additional settings in the app". */
internal const val APPLICATION_PREFERENCES = "android.intent.action.APPLICATION_PREFERENCES"

/**
 * Puts [code] in front of each return-void at the return's own label, so a branch that lands on
 * a return runs it too. The last first, so each earlier index still points at its return. Returns
 * how many there were.
 */
internal fun MutableMethod.beforeEveryReturn(code: String): Int {
    val returns = implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    returns.asReversed().forEach { addInstructionsAtControlFlowLabel(it, code) }
    return returns.size
}

/**
 * The first class in [type]'s hierarchy, as far as the APK carries it, that declares this
 * method with a body.
 */
internal fun BytecodePatchContext.declaredInHierarchy(
    type: String,
    name: String,
    vararg parameters: String,
): MutableMethod = superclassChain(type)
    .mapNotNull { tgMutableClassDefByOrNull(it) }
    .firstNotNullOfOrNull { classDef ->
        classDef.methods.singleOrNull { method ->
            method.origName == name && method.origReturnType == "V" && method.implementation != null &&
                method.parameterTypes.map { it.toString() } == parameters.toList()
        }
    } ?: throw PatchException("No class of $type's hierarchy declares $name(${parameters.joinToString("")})V")

/**
 * Adds an alias of [MAIN_ACTIVITY] that answers [APPLICATION_PREFERENCES], which is what makes
 * Android's App info page for Telegram show "Additional settings in the app". The alias opens
 * Telegram's own launcher activity with that action, and the extension opens the settings from there.
 * The settings extension needs API 28, so the patched APK also declares that floor, preserving any
 * higher minimum Telegram already requires.
 */
internal val settingsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no application element")
            val activities = document.getElementsByTagName("activity")
            val main = (0 until activities.length).map { activities.item(it) as Element }
                .singleOrNull { it.getAttribute("android:name") == MAIN_ACTIVITY_NAME }
                ?: throw PatchException("AndroidManifest.xml doesn't declare $MAIN_ACTIVITY_NAME")
            if (main.getAttribute("android:exported") != "true") {
                throw PatchException("$MAIN_ACTIVITY_NAME isn't exported, so Android's App info page couldn't open it")
            }
            val aliases = document.getElementsByTagName("activity-alias")
            if ((0 until aliases.length).any { (aliases.item(it) as Element).getAttribute("android:name") == SETTINGS_ALIAS_NAME }) {
                throw PatchException("AndroidManifest.xml already has $SETTINGS_ALIAS_NAME")
            }

            val sdkElements = document.getElementsByTagName("uses-sdk")
            if (sdkElements.length > 1) throw PatchException("AndroidManifest.xml has more than one uses-sdk element")
            val sdk = sdkElements.item(0) as? Element ?: document.createElement("uses-sdk").also {
                document.documentElement.insertBefore(it, document.documentElement.firstChild)
            }
            val stockMinSdk = if (!sdk.hasAttribute("android:minSdkVersion")) {
                1 // Android's default when a manifest declares no minimum.
            } else {
                sdk.getAttribute("android:minSdkVersion").toIntOrNull()?.takeIf { it > 0 }
                    ?: throw PatchException("AndroidManifest.xml has an invalid minSdkVersion")
            }
            sdk.setAttribute("android:minSdkVersion", maxOf(stockMinSdk, 28).toString())

            val alias = document.createElement("activity-alias").apply {
                setAttribute("android:name", SETTINGS_ALIAS_NAME)
                setAttribute("android:targetActivity", MAIN_ACTIVITY_NAME)
                setAttribute("android:exported", "true")
            }
            val filter = document.createElement("intent-filter")
            filter.appendChild(document.createElement("action").apply { setAttribute("android:name", APPLICATION_PREFERENCES) })
            filter.appendChild(
                document.createElement("category").apply { setAttribute("android:name", "android.intent.category.DEFAULT") },
            )
            alias.appendChild(filter)
            application.appendChild(alias)
        }
    }
}

internal const val NATIVE_ROW_BRIDGE = "hushTelegramAddSettingsRow"
internal const val NATIVE_ROW_ID = 0x48544753
// Float constants as their bit patterns: nothing here converts a float while patching, since Morphe
// Manager's 32-bit ARM JVM gets floating-point intrinsics wrong (PatchTimeFloatCallsTest).
private const val TITLE_TEXT_SIZE = 0x41800000 // 16f
private const val SUBTITLE_TEXT_SIZE = 0x41500000 // 13f
private const val NATIVE_LIST = "Ljava/util/ArrayList;"
private const val NATIVE_APPEND = "$NATIVE_LIST->add(Ljava/lang/Object;)Z"
private const val NATIVE_LOCALE = "Lorg/telegram/messenger/LocaleController;"
private const val NATIVE_STRING = "$NATIVE_LOCALE->getString(I)Ljava/lang/String;"
private val NATIVE_CALLBACKS = listOf("Lorg/telegram/messenger/Utilities\$Callback2;",
    "Lorg/telegram/messenger/Utilities\$Callback5;", "Lorg/telegram/messenger/Utilities\$Callback5Return;")
private val NATIVE_LITERALS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)
private val NATIVE_ROW_PARAMS = List(4) { "I" } + List(3) { "Ljava/lang/CharSequence;" }
private val NATIVE_ROWS = listOf(
    Triple(1, "Account", "account"), Triple(2, "Chat", "chat"), Triple(3, "PrivacySecurity", "privacy"),
    Triple(5, "Notifications", "sounds"), Triple(6, "Data", "data"), Triple(7, "Folders", "folders"),
    Triple(8, "Devices", "devices"), Triple(9, "PowerSaving", "power"), Triple(10, "Language", "language"),
)
private fun nativeLabel(name: String) = "Lorg/telegram/messenger/R\$string;->Settings$name:I"
private fun nativeIcon(name: String) = "Lorg/telegram/messenger/R\$drawable;->settings_$name:I"
private fun Instruction.nativeRef() = origRef()
private fun Instruction.nativeCall() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.nativeField() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.nativeInt() = (this as? NarrowLiteralInstruction)?.narrowLiteral
private fun Method.nativeBody() = implementation?.instructions?.toList().orEmpty()
private fun Method.nativeFlow(): ControlFlow = try {
    ControlFlow.of(this)
} catch (_: IllegalArgumentException) {
    throw PatchException("HushTelegram settings: native self-settings control flow changed (before editing)")
} catch (_: ClassCastException) {
    throw PatchException("HushTelegram settings: native self-settings switch payload changed (before editing)")
}
private fun MethodReference.nativeShape(parameters: List<String>, result: String) =
    parameterTypes.map { it.toString() } == parameters && returnType == result
private fun nativeShape(ok: Boolean, why: String) {
    if (!ok) throw PatchException("HushTelegram settings: native self-settings $why (before editing)")
}
private fun <T> List<T>.nativeSingle(what: String): T {
    nativeShape(size == 1, "$what is missing or ambiguous")
    return single()
}
private fun Method.nativeCallable(static: Boolean) =
    AccessFlags.PUBLIC.isSet(accessFlags) && AccessFlags.STATIC.isSet(accessFlags) == static &&
        !AccessFlags.ABSTRACT.isSet(accessFlags) && !AccessFlags.NATIVE.isSet(accessFlags) && nativeBody().isNotEmpty()

/**
 * The page's row builder and click dispatcher take the page and one argument. Through 13.3 they're
 * static with the page first; 13.4's R8 made them instance methods, the page then being `this`.
 */
private fun Method.nativePageHelper(argument: String) = if (AccessFlags.STATIC.isSet(accessFlags))
    nativeShape(listOf(definingClass, argument), "V") else nativeShape(listOf(argument), "V")
private fun Method.nativeStatic() = AccessFlags.STATIC.isSet(accessFlags)
/** The register holding the page in a [nativePageHelper]. */
internal fun Method.nativePageRegister() = if (nativeStatic()) parameterRegisterNumber(0) else localRegisterCount()
/** The register holding a [nativePageHelper]'s argument (the list or the clicked item). */
internal fun Method.nativeArgumentRegister() = parameterRegisterNumber(if (nativeStatic()) 1 else 0)

/**
 * Where the settings cell's constructor starts its text column, the column helper's call with the
 * context and the orientation: 24 on 13.3, 23 on 13.4, which sets the icon flag in one instruction
 * fewer. The title and subtitle construction follows it at fixed offsets.
 */
internal fun nativeCellColumnAt(built: List<Instruction>) = (2 until minOf(built.size, 40)).firstOrNull {
    built[it].opcode == Opcode.INVOKE_STATIC && built[it].namedRegisters() == listOf(12, 0)
} ?: -1

/** Where a click's ID dispatch sends each ID it names, how many switches it has and how often it loads "settings". */
private class NativeDispatch(val routes: Map<Int, Int>, val switches: Int, val settingsLoads: Int)

/**
 * Walks the ID dispatch that starts at [from]: literal loads into other registers, `if-eq` tests of
 * [id] against a register every path fills with one literal, and switches on [id], up to the first
 * jump or instruction of anything else. An earlier test wins over a later one, as it does when it runs.
 * Null when a test or switch reads anything but those.
 */
private fun nativeDispatch(body: List<Instruction>, addresses: IntArray, predecessors: List<Set<Int>>, from: Int, id: Int): NativeDispatch? {
    fun target(at: Int, offset: Int) = addresses.indexOf(addresses[at] + offset)
    // The one literal every path into [at] leaves in [register], or null.
    fun literal(register: Int, at: Int): Int? {
        val values = mutableSetOf<Int>()
        val seen = mutableSetOf<Int>()
        val pending = ArrayDeque(predecessors[at])
        if (pending.isEmpty()) return null
        while (pending.isNotEmpty()) {
            val step = pending.removeFirst()
            if (!seen.add(step)) continue
            val instruction = body[step]
            val written = instruction.namedRegisters().firstOrNull()
            if (instruction.opcode.setsRegister() && written != null &&
                (written == register || instruction.opcode.setsWideRegister() && written + 1 == register)) {
                if (instruction.opcode !in NATIVE_LITERALS || written != register) return null
                values += instruction.nativeInt() ?: return null
                continue
            }
            if (predecessors[step].isEmpty()) return null
            pending.addAll(predecessors[step])
        }
        return values.singleOrNull()
    }
    val routes = linkedMapOf<Int, Int>()
    var switches = 0
    var settingsLoads = 0
    var at = from
    while (at < body.size) {
        val instruction = body[at]
        when (instruction.opcode) {
            Opcode.IF_EQ -> {
                val other = instruction.namedRegisters().filter { it != id }
                if (instruction.namedRegisters().size != 2 || other.size != 1) return null
                val key = literal(other.single(), at) ?: return null
                routes.putIfAbsent(key, target(at, (instruction as OffsetInstruction).codeOffset))
            }
            Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH -> {
                if (instruction.namedRegisters() != listOf(id)) return null
                val payload = body.getOrNull(target(at, (instruction as OffsetInstruction).codeOffset)) as? SwitchPayload ?: return null
                payload.switchElements.forEach { routes.putIfAbsent(it.key, target(at, it.offset)) }
                switches++
            }
            Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_STRING -> {
                if (instruction.namedRegisters().single() == id) return null
                if (((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "settings") settingsLoads++
            }
            else -> return NativeDispatch(routes, switches, settingsLoads)
        }
        at++
    }
    return null
}

private fun BytecodePatchContext.requireSettingsEntry() {
    val owner = tgMutableClassDefBy(ENTRY)
    nativeShape(AccessFlags.PUBLIC.isSet(owner.accessFlags), "extension entry is inaccessible")
    for ((name, parameters, result) in listOf(
        Triple("onApplicationStart", listOf("Landroid/content/Context;"), "V"),
        Triple("onApplicationCreate", emptyList(), "V"),
        Triple("onActivityCreate", listOf("Landroid/app/Activity;"), "V"),
        Triple("onNewIntent", listOf("Landroid/app/Activity;", "Landroid/content/Intent;"), "V"),
        Triple("openFromNative", listOf("Landroid/app/Activity;"), "V"),
        Triple("nativeSettingsTitle", emptyList(), "Ljava/lang/String;"),
        Triple("nativeRowShown", emptyList(), "Z"),
    )) {
        val method = owner.methods.filter { it.origName == name }.nativeSingle("extension $name")
        nativeShape(method.nativeShape(parameters, result) && method.nativeCallable(true), "extension $name changed")
    }
}

/** The Settings page's observer set and the account center getter it gets instead of the global one. */
internal data class SettingsObserverFix(val method: MutableMethod, val index: Int, val getter: Method)

/**
 * Issue #76: 13.2's Settings page builds the observer set for profile updates and new suggestions
 * on the global notification center, while Telegram posts those on the account's own center, which
 * the chat list listens on. So a suggestion card ("Is this still your number?") stayed after Yes
 * until Settings was opened again. The page gets its own account's center from the fragment's
 * getter instead. Null when the page already does that or no longer has this shape.
 */
internal fun BytecodePatchContext.resolveSettingsObserverFix(ownerType: String): SettingsObserverFix? {
    val owner = tgMutableClassDefBy(ownerType)
    val create = owner.methods.singleOrNull {
        it.origName == "onFragmentCreate" && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null
    } ?: return null
    val getter = superclassChain(owner.superclass ?: return null).mapNotNull { tgMutableClassDefByOrNull(it) }
        .firstNotNullOfOrNull { type -> type.methods.singleOrNull { it.origName == "getNotificationCenter" && it.parameterTypes.isEmpty() } }
        ?.takeIf { it.nativeCallable(false) } ?: return null
    val center = getter.returnType
    val self = create.implementation!!.registerCount - 1
    val body = create.nativeBody()
    val sites = body.indices.filter { at ->
        val global = body[at].nativeCall()
        body[at].opcode == Opcode.INVOKE_STATIC && global != null && global.definingClass == center &&
            global.parameterTypes.isEmpty() && global.returnType == center &&
            body.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            (at + 2 until minOf(body.size, at + 5)).any { use ->
                val init = body[use].nativeCall()
                body[use].opcode == Opcode.INVOKE_DIRECT && init?.name == "<init>" && init.parameterTypes.size == 2 &&
                    init.parameterTypes.first().toString() == center &&
                    body[use].namedRegisters().drop(1) == listOf(body[at + 1].namedRegisters().single(), self)
            }
    }
    val site = sites.singleOrNull() ?: return null
    // The new call reads the fragment from p0, so nothing before it may have reused that register.
    if (body.take(site).any { it.opcode.setsRegister() && it.namedRegisters().firstOrNull() == self }) return null
    return SettingsObserverFix(create, site, getter)
}

internal data class NativeSettingsPlan(
    val builder: MutableMethod, val rowIndex: Int, val rowsRegister: Int,
    val click: MutableMethod, val clickIndex: Int, val bridge: MutableMethod,
    val patchedBuilder: MutableMethod, val patchedClick: MutableMethod,
)

/**
 * SettingsActivity owns these nine account settings rows and binds their builder and item-ID
 * dispatcher to the same UniversalRecyclerView. Names renamed by R8 are discovered from those
 * bindings, the kept resource pairs and the native factory's actual field stores.
 */
internal fun BytecodePatchContext.resolveNativeSettings(): NativeSettingsPlan? {
    val classes = mutableMapOf<String, ClassDef>()
    classDefForEach { if (!it.origType.startsWith(EXTENSION_ROOT)) classes[it.type] = it }
    val candidates = classes.values.flatMap { it.methods.toList() }.filter { method ->
        method.nativePageHelper(NATIVE_LIST) &&
            NATIVE_ROWS.any { (_, title, _) -> method.nativeBody().any { it.nativeRef() == nativeLabel(title) } }
    }
    val shells = classes.values.filter { type -> type.methods.any { method ->
        method.origName == "createView" && method.nativeBody().any {
            it.nativeRef() == "Lorg/telegram/messenger/R\$string;->Settings:I"
        } && method.nativeBody().any { it.nativeCall()?.origParameterTypes?.drop(1) == NATIVE_CALLBACKS }
    } }
    if (candidates.isEmpty() && shells.isEmpty()) return null
    val found = candidates.nativeSingle("row builder")
    val owner = classes.getValue(found.definingClass)
    nativeShape(shells.size == 1 && shells.single().origType == owner.origType, "view owner is missing or ambiguous")
    nativeShape(AccessFlags.PUBLIC.isSet(owner.accessFlags) && found.nativeCallable(found.nativeStatic()), "row owner is inaccessible")
    nativeShape(owner.methods.none { it.origName == NATIVE_ROW_BRIDGE }, "row bridge already exists")
    val builder = tgMutableClassDefBy(owner.type).methods.filter { it.toString() == found.toString() }.nativeSingle("mutable builder")
    val body = builder.nativeBody()
    val flow = builder.nativeFlow()
    nativeShape(body.none { it.nativeInt() == NATIVE_ROW_ID }, "dedicated row identity collides")
    var factory: MethodReference? = null
    var rows = -1
    var previousEnd = -1
    var first = -1
    var top = 0
    var bottom = 0
    var empty = -1
    var accountIcon: Instruction? = null
    // Telegram 13.2 loads each resource id as a literal and inlines getString(int) into a
    // two-argument lookup whose key is null. A row is read by what each factory operand holds at the
    // call: every operand's last write before it plays a known role, and the row's instructions are
    // exactly those roles, so nothing else runs between them.
    val kinds = RegisterKinds.of(builder)
    fun writes(index: Int, register: Int) = body[index].opcode.setsRegister() &&
        body[index].namedRegisters().firstOrNull()?.let { it == register || body[index].opcode.setsWideRegister() && it + 1 == register } == true
    fun lastWrite(register: Int, from: Int, before: Int) = (before - 1 downTo maxOf(from, 0)).firstOrNull { writes(it, register) }
    fun text(load: Int, name: String, into: Int): Boolean {
        val call = body.getOrNull(load + 1)?.nativeCall() ?: return false
        val operands = body[load + 1].namedRegisters()
        val id = body[load].namedRegisters().singleOrNull() ?: return false
        return body[load].loadsInt() && body[load].nativeRef() == name && body[load + 1].opcode == Opcode.INVOKE_STATIC &&
            (call.origString() == NATIVE_STRING && operands == listOf(id) ||
                call.origDefiningClass == NATIVE_LOCALE && call.origParameterTypes == listOf("I", "Ljava/lang/String;") &&
                call.origReturnType == "Ljava/lang/String;" && operands.size == 2 && operands[0] == id &&
                kinds.at(load + 1)?.getOrNull(operands[1]) == RegisterKind.ZERO) &&
            body.getOrNull(load + 2)?.opcode == Opcode.MOVE_RESULT_OBJECT && body[load + 2].namedRegisters() == listOf(into)
    }
    for ((identity, title, icon) in NATIVE_ROWS) {
        val at = body.indices.filter { body[it].nativeRef() == nativeLabel(title) }.nativeSingle("$title label")
        val language = identity == 10
        val callAt = (at + 3 until minOf(body.size - 2, at + 16)).firstOrNull { body[it].opcode == Opcode.INVOKE_STATIC_RANGE &&
            body[it].nativeCall()?.parameterTypes?.map { p -> p.toString() } == NATIVE_ROW_PARAMS } ?: -1
        nativeShape(callAt > 0, "$title row factory is missing")
        val args = body[callAt].namedRegisters()
        val end = callAt + 2
        nativeShape(args.size == 7 && args == (args.first()..args.last()).toList() &&
            body[callAt + 1].opcode == Opcode.MOVE_RESULT_OBJECT && body[end].opcode == Opcode.INVOKE_VIRTUAL &&
            body[end].nativeRef() == NATIVE_APPEND &&
            body[end].namedRegisters().getOrNull(1) == body[callAt + 1].namedRegisters().singleOrNull(),
            "$title row operands changed")
        val from = if (first < 0) 0 else previousEnd + 1
        val (id, upper, lower, image) = (0..3).map { lastWrite(args[it], from, callAt) ?: -1 }
        val subtitle = lastWrite(args[5], from, callAt) ?: -1
        val zero = lastWrite(args[6], from, callAt)
        nativeShape(lastWrite(args[4], from, callAt) == at + 2 && text(at, nativeLabel(title), args[4]) &&
            id >= 0 && body[id].opcode in NATIVE_LITERALS && body[id].nativeInt() == identity &&
            listOf(upper, lower).all { it >= 0 && body[it].opcode == Opcode.CONST } &&
            image >= 0 && body[image].loadsInt() && body[image].nativeRef() == nativeIcon(icon),
            "$title row operands changed")
        val described = if (language) {
            nativeShape(subtitle >= 1 && body[subtitle].opcode == Opcode.MOVE_RESULT_OBJECT &&
                body[subtitle - 1].opcode == Opcode.INVOKE_STATIC &&
                body[subtitle - 1].nativeRef() == "$NATIVE_LOCALE->getCurrentLanguageName()Ljava/lang/String;",
                "language subtitle changed")
            listOf(subtitle - 1, subtitle)
        } else {
            nativeShape(subtitle >= 2 && text(subtitle - 2, nativeLabel(title + "Info"), args[5]), "$title subtitle changed")
            listOf(subtitle - 2, subtitle - 1, subtitle)
        }
        if (first < 0) {
            // The account row loads the empty value the rows after it reuse.
            nativeShape(zero != null && body[zero].opcode in listOf(Opcode.CONST_4, Opcode.CONST_16) &&
                body[zero].nativeInt() == 0, "account row value changed")
        } else nativeShape(zero == null && args[6] == empty, "$title row value changed")
        val roles = listOf(at, at + 1, at + 2, id, upper, lower, image, callAt, callAt + 1, end) + described + listOfNotNull(zero)
        val start = roles.min()
        nativeShape(roles.toSet() == (start..end).toSet() && (previousEnd < 0 || start == previousEnd + 1),
            "$title row runs something else")
        nativeShape((start until end).all { flow.normal[it] == listOf(it + 1) && flow.exceptional[it].isEmpty() },
            "$title row no longer has one intact path")
        if (first < 0) {
            first = start
            factory = body[callAt].nativeCall()
            rows = body[end].namedRegisters().first()
            top = body[upper].nativeInt()!!
            bottom = body[lower].nativeInt()!!
            empty = args[6]
            accountIcon = body[image]
        } else nativeShape(body[callAt].nativeCall().toString() == factory.toString() &&
            body[end].namedRegisters().first() == rows, "$title row factory or list changed")
        previousEnd = end
    }
    nativeShape(body.indices.none { from -> flow.normal[from].any { it in first + 1..previousEnd && from != it - 1 } ||
        flow.exceptional[from].any { it in first..previousEnd } }, "row block can be bypassed or reentered")
    val alias = body.indices.filter { body[it].opcode == Opcode.MOVE_OBJECT_FROM16 &&
        body[it].namedRegisters() == listOf(rows, builder.nativeArgumentRegister()) }.nativeSingle("rows parameter binding")
    nativeShape(body.indices.none { it != alias && body[it].opcode.setsRegister() &&
        body[it].namedRegisters().firstOrNull()?.let { dest -> dest == rows ||
            (body[it].opcode.setsWideRegister() && dest + 1 == rows) } == true }, "rows parameter is overwritten")
    val rowFactory = factory!!
    val itemType = rowFactory.returnType
    val factoryOwner = classes[rowFactory.definingClass] ?: throw PatchException("HushTelegram settings: native self-settings factory is missing (before editing)")
    val make = factoryOwner.methods.filter { it.toString() == rowFactory.toString() }.nativeSingle("cell factory")
    val makeBody = make.nativeBody()
    nativeShape(AccessFlags.PUBLIC.isSet(factoryOwner.accessFlags) && make.nativeCallable(true) &&
        make.implementation!!.registerCount == 8 && makeBody.map { it.opcode } == listOf(
            Opcode.CONST_CLASS, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.IPUT, Opcode.IPUT,
            Opcode.IPUT_OBJECT, Opcode.IPUT_OBJECT, Opcode.IPUT_OBJECT, Opcode.INT_TO_LONG, Opcode.CONST_16,
            Opcode.SHL_LONG_2ADDR, Opcode.INT_TO_LONG, Opcode.CONST_WIDE, Opcode.AND_LONG_2ADDR,
            Opcode.OR_LONG_2ADDR, Opcode.IPUT_WIDE, Opcode.RETURN_OBJECT,
        ) && makeBody[0].nativeRef() == factoryOwner.origType && makeBody[1].nativeCall()?.let {
            it.origDefiningClass == itemType && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Class;") &&
                it.origReturnType == itemType
        } == true && makeBody.take(14).map { it.namedRegisters() } == listOf(listOf(0), listOf(0), listOf(0),
            listOf(1, 0), listOf(4, 0), listOf(5, 0), listOf(6, 0), listOf(7, 0), listOf(3, 3), listOf(1),
            listOf(3, 1), listOf(1, 2), listOf(5), listOf(1, 5)) &&
        // 13.4 ORs the halves into the upper one's register and stores that instead.
        makeBody.drop(14).map { it.namedRegisters() }.let { it == listOf(listOf(1, 3), listOf(1, 0), listOf(0)) ||
            it == listOf(listOf(3, 1), listOf(3, 0), listOf(0)) } &&
        makeBody[9].nativeInt() == 32 && (makeBody[12] as WideLiteralInstruction).wideLiteral == 0xffffffffL,
        "cell factory changed")
    val item = classes[itemType] ?: throw PatchException("HushTelegram settings: native self-settings item is missing (before editing)")
    nativeShape(AccessFlags.PUBLIC.isSet(item.accessFlags), "item type is inaccessible")
    for (index in listOf(3, 4, 5, 6, 7, 15)) {
        val field = makeBody[index].nativeField()!!
        val declared = item.fields.filter { it.toString() == field.toString() }.nativeSingle("cell field")
        nativeShape(field.origDefiningClass == itemType && AccessFlags.PUBLIC.isSet(declared.accessFlags) &&
            !AccessFlags.STATIC.isSet(declared.accessFlags) && !AccessFlags.FINAL.isSet(declared.accessFlags) &&
            field.origType == if (index in listOf(3, 4)) "I" else if (index == 15) "J" else "Ljava/lang/CharSequence;",
            "cell field type or access changed")
    }
    // 13.2 renamed bindView, so the renderer is the one instance method that takes the view and its item.
    val render = factoryOwner.methods.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
        it.parameterTypes.take(3).map { type -> type.toString() } == listOf("Landroid/view/View;", itemType, "Z") }
        .nativeSingle("cell renderer")
    val painted = render.nativeBody()
    nativeShape(render.nativeCallable(false) && painted.size > 12 &&
        painted.take(10).map { it.opcode } == listOf(Opcode.IGET_WIDE, Opcode.LONG_TO_INT, Opcode.CONST_16,
            Opcode.USHR_LONG_2ADDR, Opcode.LONG_TO_INT, Opcode.CHECK_CAST, Opcode.IGET,
            Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT) &&
        listOf(0 to 15, 6 to 4, 7 to 5, 8 to 6, 9 to 7).all { (read, store) ->
            painted[read].nativeRef() == makeBody[store].nativeRef() &&
                painted[read].namedRegisters().getOrNull(1) == render.parameterRegisterNumber(1)
        } && painted[2].nativeInt() == 32, "cell renderer no longer reads the factory's values")
    val cell = classes[painted[5].nativeRef()]
        ?: throw PatchException("HushTelegram settings: native self-settings cell is missing (before editing)")
    val constructor = cell.methods.filter { it.origName == "<init>" }.nativeSingle("cell constructor")
    val built = constructor.nativeBody()
    // Telegram 13.0 loads the column orientation (1) once at the top, where it also marks the cell
    // as having an icon background, and reuses it for the text column.
    val column = nativeCellColumnAt(built)
    nativeShape(cell.origSuperclass == "Landroid/widget/LinearLayout;" && constructor.nativeCallable(false) &&
        constructor.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Context;" &&
        constructor.implementation!!.registerCount == 14 && column > 1 && built.size > column + 29 &&
        built[1].opcode == Opcode.CONST_4 && built[1].namedRegisters() == listOf(0) && built[1].nativeInt() == 1 &&
        (2 until column).none { built[it].opcode.setsRegister() && built[it].namedRegisters().firstOrNull() == 0 } &&
        built.subList(column, column + 30).map { it.opcode } == listOf(
            Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.NEW_INSTANCE,
            Opcode.INVOKE_DIRECT, Opcode.IPUT_OBJECT, Opcode.CONST_HIGH16, Opcode.INVOKE_VIRTUAL,
            Opcode.CONST_4, Opcode.CONST_4, Opcode.CONST_4, Opcode.CONST_4, Opcode.CONST_4, Opcode.CONST_4,
            Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC,
            Opcode.MOVE_RESULT_OBJECT, Opcode.IPUT_OBJECT, Opcode.CONST_HIGH16, Opcode.INVOKE_VIRTUAL,
            Opcode.CONST_4, Opcode.CONST_HIGH16, Opcode.CONST_4, Opcode.CONST_4, Opcode.INVOKE_STATIC_RANGE,
            Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.IPUT_OBJECT,
            Opcode.INVOKE_VIRTUAL,
        ) && built.subList(column, column + 30).map { it.namedRegisters() } == listOf(
            listOf(12, 0), listOf(1), listOf(2), listOf(2, 12), listOf(2, 11), listOf(3), listOf(2, 0, 3),
            listOf(6), listOf(7), listOf(4), listOf(5), listOf(8), listOf(9), listOf(4, 5, 6, 7, 8, 9), listOf(4),
            listOf(1, 2, 4, 12), listOf(2), listOf(2, 11), listOf(4), listOf(2, 0, 4), listOf(8), listOf(6),
            listOf(9), listOf(10), listOf(5, 6, 7, 8, 9, 10), listOf(4), listOf(1, 2, 4, 12), listOf(12),
            listOf(12, 11), listOf(12, 0, 3),
        ) && built[column + 2].nativeRef() == "Landroid/widget/TextView;" &&
        built[column + 3].nativeRef() == "Landroid/widget/TextView;-><init>(Landroid/content/Context;)V" &&
        listOf(6, 19, 29).all { built[column + it].nativeRef() == "Landroid/widget/TextView;->setTextSize(IF)V" } &&
        built[column + 5].nativeInt() == TITLE_TEXT_SIZE &&
        built[column + 18].nativeInt() == SUBTITLE_TEXT_SIZE &&
        built[column + 15].nativeRef() == built[column + 26].nativeRef(),
        "cell title and subtitle construction changed")
    val constructionFlow = constructor.nativeFlow()
    nativeShape((1..column + 29).all { constructionFlow.normal[it] == listOf(it + 1) && constructionFlow.exceptional[it].isEmpty() } &&
        built.indices.none { from -> constructionFlow.normal[from].any { it in 2..column + 29 && from != it - 1 } },
        "cell text construction can be bypassed")
    // R8 may move these helpers to unrelated packages. Prove their bodies, not their names.
    for (at in listOf(column, column + 15)) {
        val reference = built[at].nativeCall()!!
        val helper = classes[reference.definingClass]?.methods?.filter { it.toString() == reference.origString() }
            ?.nativeSingle("cell construction helper")
            ?: throw PatchException("HushTelegram settings: native self-settings cell helper is missing (before editing)")
        val code = helper.nativeBody()
        val columnHelper = at == column
        nativeShape(helper.nativeCallable(true) && helper.nativeShape(
            if (columnHelper) listOf("Landroid/content/Context;", "I") else listOf("Landroid/widget/LinearLayout;",
                "Landroid/widget/TextView;", "Landroid/widget/LinearLayout\$LayoutParams;", "Landroid/content/Context;"),
            if (columnHelper) "Landroid/widget/LinearLayout;" else "Landroid/widget/TextView;") &&
            helper.implementation!!.registerCount == if (columnHelper) 3 else 4, "cell helper signature changed")
        nativeShape(code.map { it.opcode } == if (columnHelper)
            listOf(Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_OBJECT)
            else listOf(Opcode.INVOKE_VIRTUAL, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.RETURN_OBJECT),
            "cell helper operations changed")
        nativeShape(code.map { it.namedRegisters() } == if (columnHelper)
            listOf(listOf(0), listOf(0, 1), listOf(0, 2), listOf(0))
            else listOf(listOf(0, 1, 2), listOf(0), listOf(0, 3), listOf(0)), "cell helper operands changed")
        nativeShape(if (columnHelper) code[0].nativeRef() == "Landroid/widget/LinearLayout;" &&
            code[1].nativeRef() == "Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V" &&
            code[2].nativeRef() == "Landroid/widget/LinearLayout;->setOrientation(I)V"
            else code[0].nativeRef() == "Landroid/view/ViewGroup;->addView(Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V" &&
                code[1].nativeRef() == "Landroid/widget/TextView;" &&
                code[2].nativeRef() == "Landroid/widget/TextView;-><init>(Landroid/content/Context;)V",
            "cell helper role changed")
    }
    val textFields = listOf(4, 17, 28).map { built[column + it].nativeField() }
    nativeShape(textFields.toSet().size == 3 && textFields.all { reference -> reference != null &&
        reference.origDefiningClass == cell.origType && reference.origType == "Landroid/widget/TextView;" &&
        cell.fields.count { it.toString() == reference.origString() && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            AccessFlags.FINAL.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) } == 1 },
        "cell text fields changed")
    val viewParameter = render.parameterRegisterNumber(0)
    nativeShape(painted[5].namedRegisters() == listOf(viewParameter) && listOf(10, 11).all { index ->
        painted[index].opcode == Opcode.IGET_OBJECT && painted[index].nativeRef() == textFields[index - 10].toString() &&
            painted[index].namedRegisters().getOrNull(1) == viewParameter
    }, "cell title or subtitle receiver changed")
    val renderFlow = render.nativeFlow()
    // Telegram 13.0 also records whether the row has an icon background and refreshes the cell's
    // colors after the text; neither touches the text values. Each value goes to its view in the one
    // call that takes both, and every branch runs forward without skipping a read or one of those
    // calls. 13.4 draws the same in two instructions fewer, so the branches are read, not pinned.
    val bindings = listOf(7 to 10, 8 to 11, 9 to 5).map { (source, receiver) ->
        val operands = listOf(painted[receiver].namedRegisters().first(), painted[source].namedRegisters().first())
        Triple(source, receiver, painted.indices.filter { it > 11 && painted[it].opcode == Opcode.INVOKE_VIRTUAL &&
            painted[it].namedRegisters() == operands }.nativeSingle("cell text binding"))
    }
    val pinned = (0..11) + bindings.map { it.third }
    nativeShape(painted.indices.all { at -> renderFlow.exceptional[at].isEmpty() && if (at == painted.lastIndex)
        painted[at].opcode == Opcode.RETURN_VOID && renderFlow.normal[at].isEmpty()
        else renderFlow.normal[at].isNotEmpty() && renderFlow.normal[at].all { to -> to > at && pinned.none { it in at + 1 until to } }
    }, "cell rendering can bypass its text bindings")
    for ((source, receiver, consumer) in bindings) {
        val value = painted[source].namedRegisters().first()
        val viewRegister = painted[receiver].namedRegisters().first()
        nativeShape(painted[consumer].opcode == Opcode.INVOKE_VIRTUAL &&
            painted[consumer].namedRegisters() == listOf(viewRegister, value) &&
            painted[consumer].nativeCall()?.let { call ->
                call.nativeShape(listOf("Ljava/lang/CharSequence;"), "V") &&
                    if (receiver == 5) call.origName == "setValue" && call.origDefiningClass == painted[5].nativeRef()
                    else call.toString() == "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"
            } == true && (source + 1 until consumer).none { index ->
                painted[index].opcode.setsRegister() && painted[index].namedRegisters().firstOrNull()?.let {
                    it == value || painted[index].opcode.setsWideRegister() && it + 1 == value
                } == true
            } && (receiver + 1 until consumer).none { index ->
                painted[index].opcode.setsRegister() && painted[index].namedRegisters().firstOrNull()?.let {
                    it == viewRegister || painted[index].opcode.setsWideRegister() && it + 1 == viewRegister
                } == true
            }, "cell title subtitle or value binding changed")
    }
    val idField = makeBody[3].nativeField()!!.toString()
    val dispatcher = owner.methods.filter { it.nativePageHelper(itemType) }.nativeSingle("item click dispatcher")
    nativeShape(dispatcher.nativeCallable(dispatcher.nativeStatic()), "click dispatcher is inaccessible")
    val click = tgMutableClassDefBy(owner.type).methods.filter { it.toString() == dispatcher.toString() }.nativeSingle("mutable click dispatcher")
    val clickBody = click.nativeBody()
    val idRead = clickBody.indices.filter { clickBody[it].nativeRef() == idField && clickBody[it].opcode == Opcode.IGET }
        .nativeSingle("click identity read")
    val clickAt = idRead + 1
    val idRegister = clickBody[idRead].namedRegisters().first()
    val string = clickBody.getOrNull(clickAt)?.let { (it as? ReferenceInstruction)?.reference as? StringReference }
    val clickFlow = click.nativeFlow()
    val clickLive = RegisterLiveness.of(click).liveInto(clickAt)
    // Telegram's builds load "settings" and switch on every ID at once, and the guard borrows the
    // string's register. Plus Messenger's R8 tests IDs 1 to 3 one at a time first and spreads the
    // rest, its own block above Telegram's included, over three switches; there the guard takes the
    // lowest register nothing reads before writing it again.
    val telegramDispatch = string?.string == "settings" && clickBody[clickAt].opcode == Opcode.CONST_STRING &&
        clickBody.getOrNull(clickAt + 1)?.opcode == Opcode.PACKED_SWITCH
    val scratch = if (telegramDispatch) clickBody[clickAt].namedRegisters().single()
    else (0 until minOf(16, click.implementation!!.registerCount)).firstOrNull { it !in clickLive } ?: -1
    val inputs = setOf(click.nativePageRegister(), click.nativeArgumentRegister())
    val predecessors = clickBody.indices.map { mutableSetOf<Int>() }
    for (from in clickBody.indices) for (to in clickFlow.normal[from] + clickFlow.exceptional[from]) {
        predecessors[to].add(from)
    }
    val addresses = IntArray(clickBody.size + 1)
    clickBody.indices.forEach { addresses[it + 1] = addresses[it] + clickBody[it].codeUnits }
    val dispatch = nativeDispatch(clickBody, addresses, predecessors, clickAt, idRegister)
    val reaching = mutableSetOf<Int>()
    val pending = ArrayDeque(predecessors[idRead])
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        if (reaching.add(at)) pending.addAll(predecessors[at])
    }
    nativeShape(0 in reaching && idRead !in reaching && reaching.none { at ->
        val instruction = clickBody[at]
        instruction.opcode.setsRegister() && instruction.namedRegisters().firstOrNull()?.let { written ->
            written in inputs || instruction.opcode.setsWideRegister() && written + 1 in inputs
        } == true
    }, "incoming click item or owner can be overwritten")
    nativeShape(clickBody[idRead].namedRegisters().getOrNull(1) == click.nativeArgumentRegister() &&
        dispatch != null && dispatch.settingsLoads == 1 &&
        (!telegramDispatch || clickBody[clickAt + 1].namedRegisters() == listOf(idRegister)) &&
        scratch in 0..15 && scratch !in clickLive &&
        clickFlow.normal[idRead] == listOf(clickAt) && clickFlow.exceptional[clickAt].isEmpty() &&
        clickBody.indices.none { it != idRead && clickAt in clickFlow.normal[it] || clickAt in clickFlow.exceptional[it] },
        "click identity or scratch register changed")
    val keys = dispatch!!.routes.keys
    // Telegram 13.0 added identity 25, the Wallet row, the 13.0.2 beta 26, its audio recorder
    // settings, and 13.2 one more. Plus Messenger keeps Telegram's IDs, sends 4 and 14 (unused)
    // to the default and adds a block of its own above them.
    nativeShape(if (telegramDispatch) clickBody.count { it is SwitchPayload } == 1 && dispatch.switches == 1 &&
            keys.size in 25..27 && keys.toList() == (1..keys.size).toList()
        else keys.containsAll((1..25).toSet() - setOf(4, 14)) && keys.all { it in 1..27 || it in 28..999 },
        "ordinary click identities changed")
    var present: String? = null
    val clickKinds = RegisterKinds.of(click)
    for ((key, type) in mapOf(1 to "UserInfoActivity", 2 to "ThemeActivity", 3 to "PrivacySettingsActivity",
        5 to "NotificationsSettingsActivity", 6 to "DataSettingsActivity", 7 to "FiltersSetupActivity",
        8 to "SessionsActivity", 9 to null, 10 to "LanguageSelectActivity")) {
        val target = dispatch.routes[key] ?: -1
        nativeShape(target >= 0 && target + 3 < clickBody.size, "ordinary click route is truncated")
        val arm = clickBody.subList(target, target + 4)
        val allocation = arm[0].nativeRef()
        val construction = arm[1].nativeCall()
        val display = arm[2].nativeCall()
        nativeShape(arm.map { it.opcode } == listOf(Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT,
            Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID) &&
            (type == null || allocation == "Lorg/telegram/ui/$type;") &&
            arm[0].namedRegisters() == listOf(idRegister) && construction?.origName == "<init>" &&
            construction.origDefiningClass == allocation && construction.origReturnType == "V" &&
            construction.parameterTypes.map { it.toString() } == (if (key == 2 || key == 8) listOf("I") else emptyList()) &&
            display?.origDefiningClass == owner.origType && display.nativeShape(listOf(owner.superclass!!), "V") &&
            arm[2].namedRegisters() == listOf(click.nativePageRegister(), idRegister),
            "ordinary account setting click changed")
        val constructorArguments = arm[1].namedRegisters()
        val constructorKinds = clickKinds.at(target + 1)
        nativeShape(constructorArguments.firstOrNull() == idRegister &&
            constructorArguments.size == if (key == 2 || key == 8) 2 else 1,
            "ordinary setting constructor operands changed")
        nativeShape(constructorKinds?.getOrNull(idRegister) == RegisterKind(RegisterKind.Tag.UNINIT, allocation, target) &&
            (constructorArguments.size == 1 || constructorKinds.getOrNull(constructorArguments[1]) == RegisterKind.ZERO),
            "ordinary setting constructor identity or mode changed")
        if (present == null) present = arm[2].nativeRef()
        else nativeShape(present == arm[2].nativeRef(), "ordinary setting presenter changed")
    }
    validateSettingsCallbacks(classes, owner, builder, click, itemType)
    val base = classes[owner.superclass] ?: throw PatchException("HushTelegram settings: native self-settings parent is missing (before editing)")
    val activityGetter = base.methods.filter { it.origName == "getParentActivity" }.nativeSingle("parent activity reader")
    nativeShape(AccessFlags.PUBLIC.isSet(base.accessFlags) && activityGetter.nativeCallable(false) &&
        activityGetter.nativeShape(emptyList(), "Landroid/app/Activity;"), "parent activity reader changed")
    val activityRegister = click.nativePageRegister()
    nativeShape(activityRegister <= 15 && rows in 0..15, "activity or list operand no longer fits")
    // The account icon loads the way Telegram's own row loads it: 13.2 has no R field left to read.
    val iconLoad = accountIcon!!.let { load ->
        if (load.opcode == Opcode.SGET) "sget v3, ${(load as ReferenceInstruction).reference}" else "const v3, ${load.nativeInt()}"
    }
    val bridge = ImmutableMethod(owner.type, NATIVE_ROW_BRIDGE,
        listOf(ImmutableMethodParameter(NATIVE_LIST, null, null)), "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null, null, MutableMethodImplementation(8)).toMutable().apply {
        // The row's way can be switched off: the page is then Telegram's own, with no row added.
        addInstructionsWithLabels(0, """
            invoke-static {}, $ENTRY->nativeRowShown()Z
            move-result v0
            if-eqz v0, :no_row
            const v0, $NATIVE_ROW_ID
            const v1, $top
            const v2, $bottom
            $iconLoad
            invoke-static {}, $ENTRY->nativeSettingsTitle()Ljava/lang/String;
            move-result-object v4
            const/4 v5, 0x0
            const/4 v6, 0x0
            invoke-static/range {v0 .. v6}, $rowFactory
            move-result-object v0
            invoke-virtual {p0, v0}, $NATIVE_APPEND
            :no_row
            return-void
        """)
    }
    // The row leads the account block, ahead of Account. While Telegram 13.0's Wallet row is new it
    // sits above with its own divider, and its skips land on Account's first instruction (on the Play
    // build, one hoisted constant before it, which runs into it); that label moves to the bridge call,
    // so the row comes first whether Wallet shows or not. Only branches
    // reach that instruction (the block check above refuses throws), and the list register holds
    // its one binding everywhere.
    val rowIndex = first
    val bridgeRef = owner.type + "->$NATIVE_ROW_BRIDGE($NATIVE_LIST)V"
    val patchedBuilder = ImmutableMethod.of(builder).toMutable().apply {
        addInstructionsAtControlFlowLabel(rowIndex, "invoke-static {v$rows}, $bridgeRef")
    }
    val patchedClick = ImmutableMethod.of(click).toMutable().apply {
        val resume = nativeBody()[clickAt]
        // Only the preceding ID read reaches this boundary. Keep the stock instruction's label
        // on that instruction so ordinary IDs resume after the guard, rather than re-enter it.
        addInstructionsWithLabels(clickAt, """
            const v$scratch, $NATIVE_ROW_ID
            if-ne v$idRegister, v$scratch, :stock_settings
            invoke-virtual {v$activityRegister}, $activityGetter
            move-result-object v$scratch
            invoke-static {v$scratch}, $ENTRY->openFromNative(Landroid/app/Activity;)V
            return-void
        """, ExternalLabel("stock_settings", resume))
    }
    return NativeSettingsPlan(builder, rowIndex, rows, click, clickAt, bridge, patchedBuilder, patchedClick)
}

private fun validateSettingsCallbacks(classes: Map<String, ClassDef>, owner: ClassDef, builder: Method, click: Method, item: String) {
    val view = owner.methods.filter { it.origName == "createView" }.nativeSingle("self-settings view")
    nativeShape(view.nativeCallable(false) && view.nativeShape(listOf("Landroid/content/Context;"), "Landroid/view/View;") &&
        view.nativeBody().count { it.nativeRef() == "Lorg/telegram/messenger/R\$string;->Settings:I" } == 1,
        "self-settings view ownership changed")
    val body = view.nativeBody()
    val at = body.indices.filter { body[it].nativeCall()?.let { call -> call.origName == "<init>" &&
        call.origParameterTypes.drop(1) == NATIVE_CALLBACKS } == true }.nativeSingle("native list callback binding")
    // 13.2 hoists the fill callback's route out of the binding when an earlier callback already
    // loaded the same number into that register; it's then that earlier literal.
    val inline = body.getOrNull(at - 6)?.opcode == Opcode.CONST_16
    val from = at - if (inline) 8 else 7
    nativeShape(from >= 1, "native list callback binding is truncated")
    val segment = body.subList(from, at + 1).filterIndexed { index, _ -> !inline || from + index != at - 6 }
    val fillInit = from + if (inline) 3 else 2
    val routeRegister = body[fillInit].namedRegisters().getOrNull(2) ?: -1
    val routeAt = (fillInit - 1 downTo 1).firstOrNull { body[it].opcode.setsRegister() &&
        body[it].namedRegisters().firstOrNull()?.let { written -> written == routeRegister ||
            body[it].opcode.setsWideRegister() && written + 1 == routeRegister } == true } ?: -1
    val args = body[at].namedRegisters()
    val viewFlow = view.nativeFlow()
    nativeShape(segment.map { it.opcode } == listOf(Opcode.NEW_INSTANCE, Opcode.NEW_INSTANCE,
        Opcode.INVOKE_DIRECT, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.NEW_INSTANCE,
        Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT) && args.size == 5 &&
        routeAt >= 1 && body[routeAt].opcode in NATIVE_LITERALS && (!inline || routeAt == at - 6) &&
        segment[0].namedRegisters() == listOf(args[0]) && segment[0].nativeRef() == body[at].nativeCall()!!.definingClass &&
        segment[1].namedRegisters() == listOf(args[2]) &&
        segment[2].namedRegisters() == listOf(args[2], args[1], routeRegister) &&
        segment[3].namedRegisters() == listOf(args[3]) && segment[4].namedRegisters() == listOf(args[3], args[1]) &&
        segment[5].namedRegisters() == listOf(args[4]) && segment[6].namedRegisters() == listOf(args[4], args[1]) &&
        segment[3].nativeRef() == segment[5].nativeRef() && args[1] == 0 &&
        body[0].opcode == Opcode.MOVE_OBJECT_FROM16 && body[0].namedRegisters() ==
            listOf(0, view.implementation!!.registerCount - 2) &&
        (1 until at).none { body[it].opcode.setsRegister() && body[it].namedRegisters().firstOrNull() == 0 } &&
        (0 until at).all { viewFlow.normal[it] == listOf(it + 1) && viewFlow.exceptional[it].isEmpty() },
        "native row and click callbacks are no longer paired")
    val routeKey = body[routeAt].nativeInt()
    val fillType = segment[1].nativeRef()!!
    val clickType = segment[3].nativeRef()!!
    val fill = classes[fillType] ?: throw PatchException("HushTelegram settings: native self-settings fill callback missing (before editing)")
    val tap = classes[clickType] ?: throw PatchException("HushTelegram settings: native self-settings click callback missing (before editing)")
    nativeShape("Lorg/telegram/messenger/Utilities\$Callback2;" in fill.origInterfaces &&
        "Lorg/telegram/messenger/Utilities\$Callback5;" in tap.origInterfaces &&
        // 13.4's R8 passes the merged callback's case as a byte.
        segment[2].nativeRef() in listOf("I", "B").map { "$fillType-><init>(Ljava/lang/Object;$it)V" } &&
        segment[4].nativeRef() == "$clickType-><init>(" + owner.type + ")V" &&
        segment[6].nativeRef() == segment[4].nativeRef(), "native callback interface or constructor changed")
    val fillConstructor = fill.methods.filter { it.toString() == segment[2].nativeRef() }.nativeSingle("fill constructor")
    val constructor = fillConstructor.nativeBody()
    nativeShape(constructor.map { it.opcode } == listOf(if (segment[2].nativeRef()!!.endsWith("B)V")) Opcode.IPUT_BYTE else Opcode.IPUT,
        Opcode.IPUT_OBJECT, Opcode.INVOKE_DIRECT, Opcode.RETURN_VOID) &&
        AccessFlags.PUBLIC.isSet(fill.accessFlags) && fillConstructor.nativeCallable(false) &&
        constructor.map { it.namedRegisters() } == listOf(listOf(2, 0), listOf(1, 0), listOf(0), emptyList()) &&
        constructor[2].nativeRef() == "Ljava/lang/Object;-><init>()V", "fill callback capture changed")
    // 13.2 renames the callbacks' run methods and keeps private helpers of the same shape beside them.
    val fillRun = fill.methods.filter { it.origName != "<init>" && it.nativeCallable(false) &&
        it.nativeShape(List(2) { "Ljava/lang/Object;" }, "V") }.nativeSingle("fill callback")
    val ops = fillRun.nativeBody()
    nativeShape(fillRun.nativeCallable(false), "fill callback is inaccessible")
    val switchAt = ops.indices.filter { ops[it].opcode == Opcode.PACKED_SWITCH }.nativeSingle("fill callback dispatch")
    fun writes(at: Int, register: Int) = ops[at].opcode.setsRegister() && ops[at].namedRegisters().firstOrNull()?.let {
        it == register || ops[at].opcode.setsWideRegister() && it + 1 == register } == true
    // 13.4 reads the captured page once above the switch, into a register each arm then casts;
    // 13.3 reads it at the top of each arm.
    val hoist = (2 until switchAt).filter { ops[it].nativeInt() == null }.let { reads ->
        nativeShape(reads.size <= 1, "fill dispatch value changed")
        reads.singleOrNull()
    }
    val page = hoist?.let { ops[it].namedRegisters().first() } ?: 1
    nativeShape(ops[0].opcode == Opcode.MOVE_OBJECT_FROM16 && ops[0].namedRegisters() ==
        listOf(0, fillRun.implementation!!.registerCount - 3) && ops[1].opcode == constructor[0].opcode.let {
            if (it == Opcode.IPUT_BYTE) Opcode.IGET_BYTE else Opcode.IGET } &&
        ops[1].nativeRef() == constructor[0].nativeRef() && ops[1].namedRegisters() == listOf(1, 0) &&
        (2 until switchAt).none { writes(it, 0) || writes(it, 1) } &&
        (hoist == null || page !in 0..1 && ops[hoist].opcode == Opcode.IGET_OBJECT && ops[hoist].nativeRef() == constructor[1].nativeRef() &&
            ops[hoist].namedRegisters() == listOf(page, 0) && (hoist + 1 until switchAt).none { writes(it, page) }) &&
        ops[switchAt].namedRegisters() == listOf(1), "fill dispatch value changed")
    val offsets = IntArray(ops.size + 1)
    ops.indices.forEach { offsets[it + 1] = offsets[it] + ops[it].codeUnits }
    val table = ops[offsets.indexOf(offsets[switchAt] + (ops[switchAt] as OffsetInstruction).codeOffset)] as SwitchPayload
    val routes = table.switchElements.filter { it.key == routeKey }
    // Plus Messenger's R8 leaves the last route out of a table that holds every one below it, so
    // that route runs on the switch's fall-through.
    val fallsThrough = routes.isEmpty() && routeKey != null && table.switchElements.map { it.key } == (0 until routeKey).toList()
    val target = if (fallsThrough) switchAt + 1
    else offsets.indexOf(offsets[switchAt] + routes.nativeSingle("fill callback route").offset)
    nativeShape(target >= 0 && target < ops.size, "fill callback route is truncated")
    val outline = ops[target].takeIf { it.opcode == Opcode.INVOKE_DIRECT_RANGE }?.nativeCall()
    if (outline != null) {
        // Plus Messenger 13.4.3's R8 moves each route into a private method of the callback that
        // takes the same two arguments: the route hands it the callback and both, then returns.
        val count = fillRun.implementation!!.registerCount
        val own = (count - 3 until count).toList()
        val route = fill.methods.filter { it.toString() == outline.toString() }.nativeSingle("fill callback route")
        val steps = route.nativeBody()
        val routePage = steps.firstOrNull()?.namedRegisters()?.firstOrNull() ?: -1
        val routeList = route.parameterRegisterNumber(0)
        nativeShape(ops[target].namedRegisters() == own && ops.getOrNull(target + 1)?.opcode == Opcode.RETURN_VOID &&
            (0 until switchAt).none { at -> own.any { writes(at, it) } } &&
            AccessFlags.PRIVATE.isSet(route.accessFlags) && !route.nativeStatic() &&
            route.nativeShape(List(2) { "Ljava/lang/Object;" }, "V") &&
            steps.map { it.opcode } == listOf(Opcode.IGET_OBJECT, Opcode.CHECK_CAST, Opcode.CHECK_CAST, Opcode.CHECK_CAST,
                if (builder.nativeStatic()) Opcode.INVOKE_STATIC else Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID) &&
            steps[0].nativeRef() == constructor[1].nativeRef() && steps[0].namedRegisters() == listOf(routePage, route.localRegisterCount()) &&
            routePage != routeList && steps[1].nativeRef() == owner.origType && steps[1].namedRegisters() == listOf(routePage) &&
            steps[2].nativeRef() == NATIVE_LIST && steps[2].namedRegisters() == listOf(routeList) &&
            steps[3].namedRegisters() == listOf(route.parameterRegisterNumber(1)) &&
            steps[4].nativeRef() == builder.toString() && steps[4].namedRegisters() == listOf(routePage, routeList),
            "fill callback no longer calls this builder")
    } else {
        val castAt = if (hoist == null) target + 1 else target
        nativeShape(target >= 0 && castAt + 7 <= ops.size, "fill callback route is truncated")
        val arm = ops.subList(castAt, castAt + 7)
        val list = arm[1].namedRegisters().first()
        val parent = arm[3].namedRegisters().first()
        nativeShape((hoist != null || ops[target].opcode == Opcode.IGET_OBJECT && ops[target].nativeRef() == constructor[1].nativeRef() &&
                ops[target].namedRegisters() == listOf(page, 0)) &&
            arm.map { it.opcode } == listOf(Opcode.CHECK_CAST, Opcode.MOVE_OBJECT_FROM16, Opcode.CHECK_CAST, Opcode.MOVE_OBJECT_FROM16,
                Opcode.CHECK_CAST, if (builder.nativeStatic()) Opcode.INVOKE_STATIC else Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID) &&
            setOf(page, list, parent).size == 3 &&
            arm[0].nativeRef() == owner.origType && arm[0].namedRegisters() == listOf(page) &&
            arm[1].namedRegisters() == listOf(list, fillRun.parameterRegisterNumber(0)) &&
            arm[2].nativeRef() == NATIVE_LIST && arm[2].namedRegisters() == listOf(list) &&
            arm[3].namedRegisters() == listOf(parent, fillRun.parameterRegisterNumber(1)) &&
            arm[5].nativeRef() == builder.toString() && arm[5].namedRegisters() == listOf(page, list), "fill callback no longer calls this builder")
    }
    // 13.2 also narrows the interface method's parameter types (Number, Serializable).
    val tapRun = tap.methods.filter { it.origName != "<init>" && it.nativeCallable(false) &&
        it.parameterTypes.size == 5 && it.returnType == "V" }.nativeSingle("click callback")
    val taps = tapRun.nativeBody()
    val tapConstructor = tap.methods.filter { it.toString() == segment[4].nativeRef() }.nativeSingle("click constructor")
    val captured = tapConstructor.nativeBody()
    nativeShape(tapRun.implementation!!.registerCount == 6 &&
        AccessFlags.PUBLIC.isSet(tap.accessFlags) && tapConstructor.nativeCallable(false) &&
        captured.map { it.opcode } == listOf(Opcode.IPUT_OBJECT, Opcode.INVOKE_DIRECT, Opcode.RETURN_VOID) &&
        captured.map { it.namedRegisters() } == listOf(listOf(1, 0), listOf(0), emptyList()) &&
        captured[1].nativeRef() == "Ljava/lang/Object;-><init>()V" &&
        taps.map { it.opcode } == List(5) { Opcode.CHECK_CAST } + listOf(Opcode.IGET_OBJECT,
            if (click.nativeStatic()) Opcode.INVOKE_STATIC else Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID) &&
        listOf(item, "Landroid/view/View;", "Ljava/lang/Integer;", "Ljava/lang/Float;", "Ljava/lang/Float;")
            .withIndex().all { (at, type) -> taps[at].nativeRef() == type && taps[at].namedRegisters() == listOf(at + 1) } &&
        captured[0].nativeRef() == taps[5].nativeRef() &&
        // 13.4 reads the page over the callback's own register; 13.3 into the view's.
        taps[5].nativeField()?.origType == owner.origType && taps[5].namedRegisters().let { it.size == 2 && it[0] != 1 && it[1] == 0 } &&
        taps[6].nativeRef() == click.toString() && taps[6].namedRegisters() == listOf(taps[5].namedRegisters().first(), 1),
        "click callback no longer calls this dispatcher")
}


/**
 * Adds the native Settings row and retains both external entries. The launcher shortcut sends an
 * extra and Android's App info entry sends [APPLICATION_PREFERENCES]. Native rows and callbacks are
 * resolved structurally before any lifecycle hook is changed.
 */
@Suppress("unused")
val settingsPatch = bytecodePatch(
    name = "HushTelegram settings",
    description = "Adds a HushTelegram row to Telegram's Settings, where you turn features on or off, pause " +
        "HushTelegram, save your choices and export a report. You can also press and hold Telegram's app " +
        "icon or the Telegram title at the top of the chat list. Works as soon as you patch it in, with no switch.",
    default = true,
) {
    category("Settings")
    // Sign-in help, the passkey gate and the dialogs' theme ride along here because every selection
    // carries this patch, the default one that issue #11 patched with included. The chat list
    // title's long press is optional and says so itself when Telegram's chat list changes shape.
    dependsOn(telegramExtensionPatch, settingsManifestPatch, signInHelpPatch, passkeyGatePatch, appThemePatch,
        chatListTitlePressPatch)
    compatibleWith(*AppCompatibilities.telegram())

    execute {
        requireSettingsEntry()
        // Resolve and compile native edits first. A changed row or callback never leaves lifecycle
        // hooks behind, and an absent native surface retains both external ways into settings.
        val native = resolveNativeSettings()
        val observers = native?.let { resolveSettingsObserverFix(it.builder.definingClass) }
        val activityCreate = declaredInHierarchy(MAIN_ACTIVITY, "onCreate", "Landroid/os/Bundle;")
        val newIntent = declaredInHierarchy(MAIN_ACTIVITY, "onNewIntent", "Landroid/content/Intent;")
        // Before each return of the application's onCreate, after Telegram's own startup: the
        // extension registers activity lifecycle callbacks there, and that's only safe once Telegram
        // has set itself up. 13.2.2 also returns early in its isolated :widgets process, before any
        // of that startup, and the extension's main-process check leaves that start alone. 13.4's R8
        // reuses `this`'s register before the returns (an xs8 reached the hook on web 74079 and the
        // whole class failed to verify), so `this` is read only before any of Telegram's own code,
        // after the extension's setContext when that's first, and the return hooks name no register.
        val applicationOnCreate = declaredInHierarchy(TELEGRAM_APPLICATION, "onCreate")
        val first = applicationOnCreate.implementation!!.instructions.firstOrNull() as? ReferenceInstruction
        val afterSetContext = first?.reference?.origString()?.endsWith("->setContext(Landroid/content/Context;)V") == true
        applicationOnCreate.addInstruction(
            if (afterSetContext) 1 else 0,
            "invoke-static/range { p0 .. p0 }, $ENTRY->onApplicationStart(Landroid/content/Context;)V",
        )
        val hooked = applicationOnCreate.beforeEveryReturn("invoke-static {}, $ENTRY->onApplicationCreate()V")
        if (hooked == 0) throw PatchException("$TELEGRAM_APPLICATION.onCreate never returns")

        activityCreate.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $ENTRY->onActivityCreate(Landroid/app/Activity;)V",
        )
        newIntent.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $ENTRY->onNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
        )

        // Telegram pushes its own shortcuts at rank 0, and the newest push goes first, so the
        // shortcut above could end up last, where a launcher that shows only a few cuts it off.
        // Each of those calls now goes through the extension, which puts it back in front
        // afterwards. Framework names only, which the obfuscator keeps.
        rerouteShortcutCalls()
        if (native == null) {
            patchLog.warning("HushTelegram settings: native self-settings row is unavailable. " +
                "The launcher shortcut and Android App info entry remain available.")
        } else {
            val owner = tgMutableClassDefBy(native.builder.definingClass)
            owner.methods.remove(native.builder)
            owner.methods.remove(native.click)
            owner.methods.add(native.patchedBuilder)
            owner.methods.add(native.patchedClick)
            owner.methods.add(native.bridge)
            // Same length as the static call it replaces, so no branch or try range moves.
            observers?.let { it.method.replaceInstruction(it.index, "invoke-virtual/range { p0 .. p0 }, ${it.getter.origString()}") }
        }
    }
}
