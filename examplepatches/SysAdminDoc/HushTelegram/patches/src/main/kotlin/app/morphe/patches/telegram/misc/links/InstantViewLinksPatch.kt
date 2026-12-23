/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.links

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableCapability
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal const val INSTANT_VIEW_LINKS = "$EXTENSION_PACKAGE/misc/InstantViewLinks;"
internal const val INSTANT_VIEW_LOADED = "$INSTANT_VIEW_LINKS->pageLoaded(Ljava/lang/Object;)V"
internal const val ASK_FOR_PAGE = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getWebPage;-><init>()V"
internal const val PAGE_LOADER = "getInstantViewLoader"
private const val WEB_PAGE = "Lorg/telegram/tgnet/TLRPC\$WebPage;"
private const val PAGE = "Lorg/telegram/tgnet/tl/TL_iv\$Page;"
private const val CANCEL_REQUEST = "Lorg/telegram/tgnet/ConnectionsManager;->cancelRequest(IZ)V"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val OBJECT = "Ljava/lang/Object;"
private const val RUNNABLE = "Ljava/lang/Runnable;"
private const val WEB_VIEW = "Landroid/webkit/WebView;"

/** What the extension asks of Telegram's browser, each written over a stub of the same name. */
internal val INSTANT_VIEW_STUBS = listOf(
    Triple("tabOf", listOf(OBJECT), OBJECT),
    Triple("inFront", listOf(OBJECT), "Z"),
    Triple("webOf", listOf(OBJECT), OBJECT),
    Triple("buildHere", listOf(OBJECT, RUNNABLE), "Z"),
    Triple("builtPage", listOf(OBJECT), OBJECT),
    Triple("openBuilt", listOf(OBJECT), "Z"),
    Triple("dropBuilt", listOf(OBJECT), "V"),
)

/**
 * Telegram's in-app browser and the loader behind the Instant View row of its menu, as the build
 * names them. The loader asks Telegram's server for a page and builds one on the phone from what
 * the browser shows, and the menu opens whichever it has. The switch uses only the second half, so
 * the addresses of the pages someone opens aren't sent to Telegram.
 */
internal class InstantViewSite(
    /** Runs each time a page has loaded, on the view the browser keeps the web page in. */
    val loaded: MutableMethod,
    /** The web page's view, the browser tab it's in, and the browser that has the tab. */
    val container: String, val containerTab: String, val tab: String, val tabViewer: String, val front: String, val account: String,
    /** Whether the tab shows a web page, its web view, and Telegram's own open of an Instant View over it. */
    val isWeb: String, val web: String, val open: String,
    /** The loader: where the tab keeps it, whether the server's half is over, who waits for it, and what it does. */
    val loader: String, val kept: String, val answered: String, val listeners: String, val build: String, val built: String, val cancel: String,
) {
    fun applyTo(context: BytecodePatchContext) {
        writeStubs(context, install = true)
        loaded.addInstructions(0, "invoke-static {p0}, $INSTANT_VIEW_LOADED")
    }

    fun writeStubs(context: BytecodePatchContext, install: Boolean) = with(context) {
        fun stub(name: String, registers: Int, smali: String) = writeStub(INSTANT_VIEW_LINKS, name, registers, smali, install)
        stub("tabOf", 2, """
            check-cast p0, $container
            iget-object v0, p0, $containerTab
            return-object v0
        """)
        stub("inFront", 3, """
            check-cast p0, $tab
            iget-object v0, p0, $tabViewer
            iget-object v0, v0, $front
            const/4 v1, 0x0
            aget-object v0, v0, v1
            if-ne v0, p0, :behind
            invoke-virtual {p0}, $isWeb
            move-result v1
            :behind
            return v1
        """)
        stub("webOf", 2, """
            check-cast p0, $tab
            invoke-virtual {p0}, $web
            move-result-object v0
            return-object v0
        """)
        // A loader of the tab's own, marked as if the server had answered, and only the phone's half of it run.
        // A tab that has one already is the menu's.
        stub("buildHere", 5, """
            check-cast p0, $tab
            iget-object v0, p0, $kept
            if-nez v0, :no
            invoke-virtual {p0}, $web
            move-result-object v2
            if-eqz v2, :no
            iget-object v0, p0, $tabViewer
            iget v0, v0, $account
            new-instance v1, $loader
            invoke-direct {v1, v0}, $loader-><init>(I)V
            const/4 v0, 0x1
            iput-boolean v0, v1, $answered
            iget-object v0, v1, $listeners
            invoke-virtual {v0, p1}, $ARRAY_LIST->add($OBJECT)Z
            iput-object v1, p0, $kept
            invoke-virtual {v1, v2}, $build
            const/4 v0, 0x1
            return v0
            :no
            const/4 v0, 0x0
            return v0
        """)
        stub("builtPage", 2, """
            check-cast p0, $tab
            iget-object v0, p0, $kept
            if-nez v0, :has
            const/4 v0, 0x0
            return-object v0
            :has
            invoke-virtual {v0}, $built
            move-result-object v0
            return-object v0
        """)
        stub("openBuilt", 5, """
            check-cast p0, $tab
            iget-object v0, p0, $kept
            if-eqz v0, :no
            invoke-virtual {v0}, $built
            move-result-object v0
            if-eqz v0, :no
            iget-object v1, p0, $tabViewer
            const/4 v2, 0x0
            const/4 v3, 0x1
            invoke-virtual {v1, v0, v2, v3}, $open
            move-result v0
            return v0
            :no
            const/4 v0, 0x0
            return v0
        """)
        stub("dropBuilt", 2, """
            check-cast p0, $tab
            iget-object v0, p0, $kept
            if-eqz v0, :none
            invoke-virtual {v0}, $cancel
            const/4 v0, 0x0
            iput-object v0, p0, $kept
            :none
            return-void
        """)
    }
}

/** The switch's place in this build, or why it can't go in. Nothing changes here: the stubs are only rehearsed. */
internal fun BytecodePatchContext.resolveInstantViewLinks(): Pair<InstantViewSite?, String?> = try {
    Pair(instantViewSite().also { it.writeStubs(this, install = false) }, null)
} catch (missing: PatchException) {
    Pair(null, missing.message)
}

private fun BytecodePatchContext.instantViewSite(): InstantViewSite {
    requireStatusMethod("instantViewLinks")
    controlHook(INSTANT_VIEW_LINKS, "pageLoaded", listOf(OBJECT), "V")
    for ((name, parameters, result) in INSTANT_VIEW_STUBS) controlHook(INSTANT_VIEW_LINKS, name, parameters, result)
    controlMembers(WEB_PAGE, "cached_page:$PAGE")
    controlMembers(PAGE, "blocks:$ARRAY_LIST")

    // The menu's loader, which makes one for the tab in front, keeps it there and asks the server.
    val menu = classDefsMentioning(Mention.reference(ASK_FOR_PAGE)).flatMap { it.methods }.filter { method ->
        method.origName == PAGE_LOADER && method.parameterTypes.isEmpty() && method.controlBody().any { it.controlRef() == ASK_FOR_PAGE }
    }.controlSingle("the in-app browser's Instant View loader")
    val body = menu.controlBody()
    val loader = menu.returnType
    val made = body.indices.filter { body[it].opcode == Opcode.NEW_INSTANCE && body[it].named() == loader }.controlSingle("the loader the browser's menu makes")
    controlShape(body.drop(made).take(5).map { it.opcode } == listOf(Opcode.NEW_INSTANCE, Opcode.IGET_OBJECT, Opcode.IGET, Opcode.INVOKE_DIRECT, Opcode.IPUT_OBJECT) &&
        body[made + 3].named() == "$loader-><init>(I)V" && body[made + 3].namedRegisters() == body[made].namedRegisters() + body[made + 2].namedRegisters()[0] &&
        body[made + 4].namedRegisters() == body[made].namedRegisters() + body[made + 1].namedRegisters()[1],
        "the browser's menu no longer makes its loader for the tab's account and keeps it on the tab")
    val viewerOfTab = body[made + 1].controlField()!!
    val account = body[made + 2].controlField()!!
    val kept = body[made + 4].controlField()!!
    val tab = kept.definingClass
    val viewer = viewerOfTab.type
    controlShape(viewerOfTab.definingClass == tab && account.definingClass == viewer && kept.type == loader, "the tab no longer keeps its browser and its loader")
    val front = body.filter { it.opcode == Opcode.IGET_OBJECT && it.controlField()?.let { f -> f.definingClass == viewer && f.type == "[$tab" } == true }
        .map { it.controlField()!! }.distinctBy { it.toString() }.controlSingle("the browser's tabs")

    val calls = body.mapNotNull { it.call() }.distinctBy { it.toString() }
    val isWeb = calls.filter { it.definingClass == tab && it.parameterTypes.isEmpty() && it.returnType == "Z" }.controlSingle("whether a tab shows a web page")
    val web = calls.filter { it.definingClass == tab && it.name == "getWebView" && it.parameterTypes.isEmpty() }.controlSingle("a tab's web view")
    controlShape(tgClassDefByOrNull(web.returnType)?.superclass == WEB_VIEW, "a tab's web view is no longer Android's")
    val build = calls.filter { it.definingClass == loader && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(web.returnType) }
        .controlSingle("the loader's build of a page on the phone")
    val cancel = calls.filter { it.definingClass == loader && it.returnType == "V" && it.name != "<init>" && it.parameterTypes.isEmpty() }
        .controlSingle("the loader's cancel")

    val its = tgClassDefByOrNull(loader)?.takeIf { AccessFlags.PUBLIC.isSet(it.accessFlags) }
    controlShape(its != null, "the Instant View loader is missing or inaccessible")
    val built = its!!.methods.filter { it.parameterTypes.isEmpty() && it.returnType == WEB_PAGE }.controlSingle("the page the loader has")
    val listeners = its.fields.filter { it.type == ARRAY_LIST }.controlSingle("who waits for the loader")
    // Cancel gives up the server's request unless its answer is in, then the phone's half unless that's done.
    val ends = its.methods.filter { "${it.definingClass}->${it.name}()V" == cancel.toString() && it.parameterTypes.isEmpty() }.controlSingle("the loader's cancel")
    val steps = ends.controlBody()
    val request = steps.indices.filter { steps[it].controlRef() == CANCEL_REQUEST }.controlSingle("the loader's request to Telegram's server")
    val flags = steps.indices.filter { steps[it].opcode == Opcode.IGET_BOOLEAN && steps[it].controlField()?.definingClass == loader }
    val asked = flags.lastOrNull { it < request }
    controlShape(asked != null && flags.count { it < request } == 2 && flags.count { it > request } == 1 && steps[asked + 1].opcode == Opcode.IF_NEZ &&
        steps[asked + 1].namedRegisters()[0] == steps[asked].namedRegisters()[0] && ControlFlow.of(ends).normal[asked + 1].any { it > request },
        "the loader no longer keeps whether Telegram's server answered")
    val answered = steps[asked!!].controlField()!!

    val open = tgClassDefByOrNull(viewer)?.takeIf { AccessFlags.PUBLIC.isSet(it.accessFlags) }?.methods?.toList().orEmpty().filter {
        it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf(WEB_PAGE, "Ljava/lang/String;", "I") && !AccessFlags.STATIC.isSet(it.accessFlags)
    }.controlSingle("Telegram's own open of an Instant View")

    // Outside the menu, a loader builds again in one place: where the browser hears that the tab's page has loaded.
    val (host, stock) = classDefsMentioning(Mention.reference(build.toString())).filter { it.type != loader && it.type != menu.definingClass }
        .flatMap { cls -> cls.methods.filter { m -> m.controlBody().any { it.call()?.toString() == build.toString() } }.map { cls to it } }
        .controlSingle("where the browser hears that a page has loaded")
    controlShape(stock.returnType == "V" && stock.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z") && !AccessFlags.STATIC.isSet(stock.accessFlags),
        "the browser hears that a page has loaded another way")
    val tabOfHost = host.fields.filter { it.type == tab }.controlSingle("the tab a web page is in")
    val classes = listOf(host.type, tab, web.returnType).map { tgClassDefByOrNull(it) }
    val fields = listOf<Field?>(tabOfHost, its.fields.find { it.name == answered.name && it.type == answered.type }, listeners) +
        listOf(viewerOfTab, account, kept, front).map { ref -> tgClassDefByOrNull(ref.definingClass)?.fields?.find { it.name == ref.name && it.type == ref.type } }
    val methods = listOf<Method?>(built, ends, open) +
        listOf(isWeb, web, build).map { ref -> tgClassDefByOrNull(ref.definingClass)?.methods?.find { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == ref.toString() } }
    controlShape(classes.all { it != null && AccessFlags.PUBLIC.isSet(it.accessFlags) } &&
        fields.all { it != null && AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) } &&
        methods.all { it != null && AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) },
        "part of the in-app browser is inaccessible")
    val flow = ControlFlow.of(stock)
    controlShape(flow.normal.none { 0 in it } && flow.exceptional.none { 0 in it }, "something jumps back to where the browser hears that a page has loaded")
    val loaded = tgMutableClassDefBy(host.type).methods.single { it.name == stock.name && it.parameterTypes == stock.parameterTypes && it.returnType == stock.returnType }
    return InstantViewSite(
        loaded, host.type, tabOfHost.named(), tab, viewerOfTab.toString(), front.toString(), account.toString(),
        isWeb.toString(), web.toString(), "${open.definingClass}->${open.name}(${open.parameterTypes.joinToString("")})${open.returnType}",
        loader, kept.toString(), answered.toString(), listeners.named(), build.toString(), "$loader->${built.name}()$WEB_PAGE", cancel.toString(),
    )
}

private fun Instruction.named(): String? = (this as? ReferenceInstruction)?.reference?.toString()
private fun Field.named() = "$definingClass->$name:$type"

/**
 * Open links in Instant View, inside Open links externally: optional, so a build whose browser
 * changed keeps the rest of the patch and says what it left out.
 */
internal val instantViewLinksPatch = bytecodePatch {
    dependsOn(telegramExtensionPatch)
    execute {
        val (site, missing) = resolveInstantViewLinks()
        if (site != null) {
            site.applyTo(this)
            enableCapability("instantViewLinks")
        } else {
            patchLog.warning("Open links externally: $missing. The patch goes on without opening links in Instant View.")
        }
    }
}
