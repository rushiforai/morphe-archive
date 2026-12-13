package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Every 590 build names the supplier's static subscribe call A0C, and like 589's it carries the Function0 its observer
 * runs once rows arrive (588: A0B with no Function0, 587: A0A).
 */
private val STOCK_590_INBOX_ROUTE = InboxRefreshRoute("$INBOX_SUPPLIER->A0C(${INBOX_SUPPLIER}Lkotlin/jvm/functions/Function0;Z)V", "$INBOX_SUPPLIER->A00:I")

class InboxRefreshTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    private fun resolve(classes: List<ClassDef>, items: Method = classes.single { it.type == INBOX_SUPPLIER }.methods
        .single { it.name == "A0B" }): InboxRefreshRoute = resolveInboxRefresh(items) { type -> classes.singleOrNull { it.type == type } }

    private fun string(method: Method, index: Int = 0) =
        ((method.implementation!!.instructions.toList()[index] as ReferenceInstruction).reference as StringReference).string

    @Test fun theRouteIsTheSubscribeCallAndTheCountItsObserverSets() {
        val route = resolve(inboxRefreshClasses())
        assertEquals(INBOX_ROUTE, route)
        assertEquals("$INBOX_SUPPLIER->A0A(${INBOX_SUPPLIER}Z)V|$INBOX_SUPPLIER->A00:I", route.toString())
        // The supplier's other static calls and the observer's other methods don't get in the way.
        val other = fixtureMethod("$INBOX_SUPPLIER->A05(${INBOX_SUPPLIER}Z)V", "return-void", 2,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        assertEquals(INBOX_ROUTE, resolve(listOf(inboxSupplierClass(subscribe = listOf(inboxSubscribeMethod(), other)), inboxObserverClass())))
        // Writes to other registers between the early 1 and the check change nothing.
        assertEquals(INBOX_ROUTE, resolve(listOf(inboxSupplierClass(), inboxObserverClass(between = "const/4 v1, 0x0\nconst/4 v3, 0x5"))))
    }

    /** 589's subscribe call and observer carry a Function0 between the supplier and the flag or the generation. */
    @Test fun a589SubscribeCallWithItsCallbackResolvesTheSameWay() {
        val done = "Lkotlin/jvm/functions/Function0;"
        fun subscribe(params: String = "$INBOX_SUPPLIER${done}Z", init: String = "<init>($INBOX_SUPPLIER${done}I)V", args: String = "v1, v2, v3, v4") =
            listOf(inboxSupplierClass(subscribe = listOf(inboxSubscribeMethod(params = params, init = init, args = args))), inboxObserverClass())
        val route = resolve(subscribe())
        assertEquals(InboxRefreshRoute("$INBOX_SUPPLIER->A0A($INBOX_SUPPLIER${done}Z)V", "$INBOX_SUPPLIER->A00:I"), route)
        for ((change, classes) in mapOf(
            "the callback after the flag" to subscribe(params = "${INBOX_SUPPLIER}Z$done"),
            "another callback type" to subscribe(params = "${INBOX_SUPPLIER}Ljava/lang/Runnable;Z"),
            "an observer without the callback" to subscribe(init = "<init>(${INBOX_SUPPLIER}I)V", args = "v1, v2, v4"),
            "a two-argument subscribe building a callback observer" to subscribe(params = "${INBOX_SUPPLIER}Z"),
        )) {
            assertFailsWith<PatchException>(change) { resolve(classes, inboxItemsMethod()) }
        }
    }

    @Test fun anyChangeToTheRouteFailsClosed() {
        val changed = mapOf(
            "supplier missing" to listOf(inboxObserverClass()),
            "supplier not final" to listOf(inboxSupplierClass(flags = AccessFlags.PUBLIC.value), inboxObserverClass()),
            "no subscribe call" to listOf(inboxSupplierClass(subscribe = emptyList()), inboxObserverClass()),
            "warning changed" to listOf(inboxSupplierClass(subscribe = listOf(inboxSubscribeMethod(warning = "folder read"))), inboxObserverClass()),
            "two subscribe calls" to listOf(inboxSupplierClass(subscribe = listOf(inboxSubscribeMethod(), inboxSubscribeMethod(name = "A05"))),
                inboxObserverClass()),
            "observer constructor changed" to listOf(inboxSupplierClass(subscribe = listOf(
                inboxSubscribeMethod(init = "<init>(Ljava/lang/Object;Ljava/lang/Object;)V"))), inboxObserverClass()),
            "a shared lambda class picked by an int" to listOf(inboxSupplierClass(subscribe = listOf(
                inboxSubscribeMethod(init = "<init>(Ljava/lang/Object;I)V", args = "v1, v2, v4"))), inboxObserverClass()),
            "observer constructor given an extra value" to listOf(inboxSupplierClass(subscribe = listOf(
                inboxSubscribeMethod(args = "v1, v2, v4, v3"))), inboxObserverClass()),
            "584's observer built from the supplier alone" to listOf(inboxSupplierClass(subscribe = listOf(
                inboxSubscribeMethod(init = "<init>($INBOX_SUPPLIER)V", args = "v1, v2"))), inboxObserverClass()),
            "584's subscribe call without its flag" to listOf(inboxSupplierClass(subscribe = listOf(
                inboxSubscribeMethod(params = INBOX_SUPPLIER))), inboxObserverClass()),
            "subscribe flag changed" to listOf(inboxSupplierClass(subscribe = listOf(
                inboxSubscribeMethod(params = "${INBOX_SUPPLIER}I"))), inboxObserverClass()),
            "observer created elsewhere" to listOf(inboxSupplierClass(subscribe = listOf(inboxSubscribeMethod(between = "const/4 v3, 0x0"))),
                inboxObserverClass()),
            "observer missing" to listOf(inboxSupplierClass()),
            "two list callbacks" to listOf(inboxSupplierClass(), inboxObserverClass(callbacks = 2)),
            "no list callback" to listOf(inboxSupplierClass(), inboxObserverClass(callbacks = 0)),
            "loaded value changed" to listOf(inboxSupplierClass(), inboxObserverClass(high = 4)),
            "empty value changed" to listOf(inboxSupplierClass(), inboxObserverClass(low = 0)),
            "comparison changed" to listOf(inboxSupplierClass(), inboxObserverClass(branch = "if-lt")),
            "the early 1 overwritten before the check" to listOf(inboxSupplierClass(),
                inboxObserverClass(between = "invoke-interface {p1}, Ljava/util/List;->hashCode()I\nmove-result v2")),
            "a wide value over the early 1" to listOf(inboxSupplierClass(), inboxObserverClass(between = "const-wide/16 v1, 0x0")),
            "a jump lands between the early 1 and the check" to listOf(inboxSupplierClass(),
                inboxObserverClass(between = "if-eqz p1, :mid\n:mid")),
            "no early value at all" to listOf(inboxSupplierClass(), inboxObserverClass(low = 1, between = "move-object v2, p1")),
            "second count write" to listOf(inboxSupplierClass(), inboxObserverClass(secondWrite = true)),
            "count not declared" to listOf(inboxSupplierClass(), inboxObserverClass(field = "A09")),
            "count not read by the list" to listOf(inboxSupplierClass(), inboxObserverClass(field = "A01")),
        )
        for ((change, classes) in changed) {
            assertFailsWith<PatchException>(change) { resolve(classes, inboxItemsMethod()) }
        }
    }

    @Test fun theItemsReadMustStartWithItsTraceOutsideAnyBranch() {
        for ((change, items) in mapOf(
            "trace changed" to inboxItemsMethod(trace = "ThreadListItemSupplierImplementation.getItems"),
            "start is a branch target" to inboxItemsMethod(jumpToStart = true),
            "static" to inboxItemsMethod(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
            "another class" to inboxItemsMethod(id = "LX/34A;->A0B()$IMMUTABLE_LIST"),
            "takes an argument" to inboxItemsMethod(id = "$INBOX_SUPPLIER->A0B(I)$IMMUTABLE_LIST"),
        )) {
            assertFailsWith<PatchException>(change) { items.validateInboxItems() }
            assertFailsWith<PatchException>(change) { resolve(inboxRefreshClasses(), items) }
            assertFailsWith<PatchException>(change) { MutableMethod(items).injectInboxItems() }
        }
    }

    @Test fun discoveryFindsOnlyTheSuppliersTracedItemsRead() {
        assertEquals(listOf(INBOX_ITEMS_HOOK), mirroredControls(inboxRefreshClasses()).getValue(INBOX_REFRESH_HOOK).map { it.hookId() })
        validateControls(mirroredControls(inboxRefreshClasses()), setOf(INBOX_REFRESH_HOOK))
        for (items in listOf(
            inboxItemsMethod(trace = "ThreadListItemSupplierImplementation.getItems"),
            inboxItemsMethod(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
            inboxItemsMethod(id = "LX/34A;->A0B()$IMMUTABLE_LIST"),
        )) {
            val found = mirroredControls(listOf(fixtureClass(items.definingClass, listOf(items))))
            assertTrue(found.getValue(INBOX_REFRESH_HOOK).isEmpty(), items.hookId())
            assertFailsWith<PatchException> { validateControls(found, setOf(INBOX_REFRESH_HOOK)) }
        }
    }

    @Test fun theHookHandsTheSupplierOverBeforeTheStockRead() {
        val items = inboxItemsMethod()
        val before = items.implementation!!.instructions.toList()
        items.injectInboxItems()
        val after = items.implementation!!.instructions.toList()
        assertEquals(before, after.drop(1))
        val call = after.first()
        assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
        assertEquals(INBOX_ITEMS_CALL, (call as ReferenceInstruction).reference.toString())
        assertEquals(1, (call as RegisterRangeInstruction).registerCount)
        assertEquals(items.implementation!!.registerCount - 1, call.startRegister)
    }

    @Test fun theRouteIsWrittenOnlyIntoTheExtensionsEmptyStub() {
        val stub = inboxRefreshRouteMethod()
        stub.validateInboxRefreshStub()
        stub.writeInboxRefreshRoute(INBOX_ROUTE)
        assertEquals(listOf(Opcode.CONST_STRING, Opcode.RETURN_OBJECT), stub.implementation!!.instructions.map { it.opcode })
        assertEquals(INBOX_ROUTE.toString(), string(stub))
        // A second write would mean two runs share one stub.
        assertFailsWith<PatchException> { stub.writeInboxRefreshRoute(INBOX_ROUTE) }
        for (changed in listOf(
            inboxRefreshRouteMethod("const-string v0, \"x\"\nreturn-object v0"),
            inboxRefreshRouteMethod("const/4 v0, 0x0\nreturn-object v0"),
            inboxRefreshRouteMethod("const-string v0, \"\"\nconst-string v0, \"\"\nreturn-object v0"),
            inboxRefreshRouteMethod(flags = AccessFlags.PUBLIC.value),
            fixtureMethod(INBOX_REFRESH_ROUTE.replace("inboxRefreshRoute", "other"), "const-string v0, \"\"\nreturn-object v0", 1,
                AccessFlags.STATIC.value),
        )) {
            assertFailsWith<PatchException> { changed.writeInboxRefreshRoute(INBOX_ROUTE) }
        }
    }

    @Test fun exactStockInputsResolveTheSameRouteAndKeepTheItemsRead() {
        val root = System.getenv("HUSH_NATIVE_FIXTURES")
        assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
        val apks = Files.list(Path.of(root!!)).use { it.filter { p -> p.toString().endsWith(".apk") }.sorted().toList() }
        assertEquals(controlProfiles.size, apks.size)
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val expectedHash = Files.readAllLines(Path.of("../scripts/profiles/$code.txt")).single { it.startsWith("sha256 ") }.substringAfter(' ')
            val digest = MessageDigest.getInstance("SHA-256")
            Files.newInputStream(apk).use { input -> val buffer = ByteArray(1024 * 1024); while (true) { val n = input.read(buffer); if (n < 0) break; digest.update(buffer, 0, n) } }
            assertEquals(expectedHash, digest.digest().joinToString("") { "%02x".format(it) })
            val dex = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
            val byType = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }.associateBy { it.type }
            // Discovery of this hook reads only the supplier's own class. The route resolves against the whole app.
            val discovered = mirroredControls(listOf(byType.getValue(INBOX_SUPPLIER)))
            validateControls(discovered, setOf(INBOX_REFRESH_HOOK))
            val native = discovered.getValue(INBOX_REFRESH_HOOK).single()
            assertEquals(STOCK_590_INBOX_ROUTE, resolveInboxRefresh(native) { byType[it] }, code)
            val items = MutableMethod(native)
            val before = items.implementation!!.instructions.toList()
            val tries = items.implementation!!.tryBlocks.map { it.startCodeAddress to it.codeUnitCount }
            items.injectInboxItems()
            val after = items.implementation!!.instructions.toList()
            // A switch payload has to start on an even code unit, so once the call moves it dexlib2 adds a nop before it, or
            // drops the stock one the 273 family already has. Only a nop right before a payload is that padding, on either side.
            fun List<Instruction>.unpadded() = filterIndexed { i, it ->
                !(it.opcode == Opcode.NOP && getOrNull(i + 1)?.opcode?.format?.isPayloadFormat == true) }
            assertEquals(before.unpadded(), after.drop(1).unpadded(), code)
            assertEquals(tries.map { (start, count) -> start + after.first().codeUnits to count },
                items.implementation!!.tryBlocks.map { it.startCodeAddress to it.codeUnitCount }, code)
        }
    }
}
