package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.jupiter.api.Tag

/** Messenger 591's read manager (348119500's 8Rv), its menu row's check, the home screen (1rh) and the folder (1Cr). */
private const val MANAGER = "LX/8Rv;"
private const val HOME = "LX/1rh;"
private const val FOLDER = "LX/1Cr;"
private const val MARK = "$MANAGER->A03($THREAD_SUMMARY${MANAGER}Z)V"
private const val CHECK = "$MARK_READ_ROW->A00($FB_USER_SESSION$THREAD_SUMMARY)Z"
private const val ACCOUNT = "$HOME->A03($HOME)$FB_USER_SESSION"
private const val FOLDER_FIELD = "$THREAD_SUMMARY->A11:$FOLDER"
private const val ROUTE = "$MARK|$CHECK|$ACCOUNT|$FOLDER_FIELD"

private val STATIC = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value

private fun constructor(parameters: String = FB_USER_SESSION, flags: Int = AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value) =
    fixtureMethod("$MANAGER-><init>($parameters)V", "invoke-direct {p0}, Ljava/lang/Object;-><init>()V\nreturn-void", 3, flags)

private fun mark(id: String = MARK, event: String = MARK_READ_EVENT, flags: Int = AccessFlags.STATIC.value) =
    fixtureMethod(id, "const-string v0, \"$event\"\nreturn-void", 4, flags)

private fun manager(vararg methods: com.android.tools.smali.dexlib2.iface.Method) = fixtureClass(MANAGER, methods.toList())

/** The row's check cut down to what the finder reads: the folder, compared with Archived, then the chat's capabilities. */
private val CHECK_BODY = """
    iget-object v0, p1, $FOLDER_FIELD
    if-eqz v0, :no
    sget-object v1, $FOLDER->A09:$FOLDER
    if-eq v0, v1, :no
    iget-object v1, p1, $THREAD_SUMMARY->A0z:Lcom/facebook/xapp/messaging/capability/vector/Capabilities;
    const/4 v0, 0x1
    return v0
    :no
    const/4 v0, 0x0
    return v0
""".trimIndent()

private fun check(body: String = CHECK_BODY, id: String = CHECK, flags: Int = STATIC) = fixtureMethod(id, body, 4, flags)

private fun row(vararg methods: com.android.tools.smali.dexlib2.iface.Method) = fixtureClass(MARK_READ_ROW, methods.toList())

private fun account(id: String = ACCOUNT, flags: Int = STATIC) =
    fixtureMethod(id, "iget-object v0, p0, $HOME->A18:$FB_USER_SESSION\nreturn-object v0", 2, flags)

private fun home(vararg methods: com.android.tools.smali.dexlib2.iface.Method) = fixtureClass(HOME, methods.toList())

private fun route(candidates: List<ClassDef>, vararg others: ClassDef): String? {
    val classes = (candidates + others).associateBy { it.type }
    return findMarkAllReadRoute(candidates, HOME) { classes[it] }
}

private fun markReadRouteMethod(body: String = "const-string v0, \"\"\nreturn-object v0", flags: Int = AccessFlags.STATIC.value) =
    fixtureMethod(MARK_ALL_READ_ROUTE, body, 1, flags)

class MarkAllReadTest {
    @Test fun theReadManagerTheRowsCheckTheAccountAndTheFolderAreTheRoute() {
        assertEquals(ROUTE, route(listOf(manager(constructor(), mark())), row(check()), home(account())))
        // Another class logging the same event without an account constructor is somebody else's.
        val logger = fixtureClass("LX/2aB;", listOf(mark("LX/2aB;->A03($THREAD_SUMMARY" + "LX/2aB;Z)V")))
        assertEquals(ROUTE, route(listOf(logger, manager(constructor(), mark())), row(check()), home(account())))
    }

    @Test fun anythingElseIsNoRoute() {
        val rest = arrayOf<ClassDef>(row(check()), home(account()))
        for ((case, candidates) in listOf(
            "no account constructor" to listOf(manager(constructor("Landroid/content/Context;"), mark())),
            "a private constructor" to listOf(manager(constructor(flags = AccessFlags.PRIVATE.value or AccessFlags.CONSTRUCTOR.value), mark())),
            "a mark that isn't static" to listOf(manager(constructor(), mark(flags = AccessFlags.PUBLIC.value))),
            "another event" to listOf(manager(constructor(), mark(event = "android_messaging_mark_unread_m_p"))),
            "another shape" to listOf(manager(constructor(), mark(MARK.replace("Z)V", "I)V")))),
            "two marks" to listOf(manager(constructor(), mark(), mark(MARK.replace("A03", "A04")))),
        )) {
            assertNull(route(candidates, *rest), case)
        }
        val managers = listOf(manager(constructor(), mark()))
        for ((case, others) in listOf(
            "no menu row" to listOf(home(account())),
            "a check that isn't static" to listOf(row(check(flags = AccessFlags.PUBLIC.value)), home(account())),
            "no folder compared" to listOf(row(check(CHECK_BODY.replace("sget-object v1, $FOLDER->A09:$FOLDER\nif-eq v0, v1, :no\n", ""))), home(account())),
            "two folders" to listOf(row(check(CHECK_BODY.replace("iget-object v1, p1, $THREAD_SUMMARY->A0z:Lcom/facebook/xapp/messaging/capability/vector/Capabilities;",
                "iget-object v1, p1, $THREAD_SUMMARY->A12:$FOLDER"))), home(account())),
            "no account getter" to listOf(row(check()), home()),
            "two account getters" to listOf(row(check()), home(account(), account(ACCOUNT.replace("A03", "A04")))),
            "an account getter that isn't static" to listOf(row(check()), home(account(flags = AccessFlags.PUBLIC.value))),
        )) {
            assertNull(route(managers, *others.toTypedArray()), case)
        }
    }

    @Test fun theRouteIsWrittenOnlyIntoTheExtensionsEmptyStub() {
        val stub = markAllReadStub(markReadRouteMethod())
        stub.writeMarkAllReadRoute(ROUTE)
        assertEquals(listOf(Opcode.CONST_STRING, Opcode.RETURN_OBJECT), stub.implementation!!.instructions.map { it.opcode })
        assertEquals(ROUTE, ((stub.implementation!!.instructions.first() as ReferenceInstruction).reference as StringReference).string)
        // A second write would mean two runs share one stub.
        assertFailsWith<PatchException> { stub.writeMarkAllReadRoute(ROUTE) }
        assertFailsWith<PatchException> { markAllReadStub(null) }
        for (changed in listOf(
            markReadRouteMethod("const/4 v0, 0x0\nreturn-object v0"),
            markReadRouteMethod(flags = AccessFlags.PUBLIC.value),
            fixtureMethod(MARK_ALL_READ_ROUTE.replace("markReadRoute", "other"), "const-string v0, \"\"\nreturn-object v0", 1, AccessFlags.STATIC.value),
        )) {
            assertFailsWith<PatchException> { markAllReadStub(changed) }
        }
    }

    @Tag("native") @Test fun everySupportedBuildHasTheRoute() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val classes = StockFixtureCache.classes(apk).toList()
            val byType = classes.associateBy { it.type }
            val home = findTabSwipe(classes).single().definingClass
            val route = assertNotNull(findMarkAllReadRoute(classes, home) { byType[it] }, code)
            val (mark, check, account, folder) = route.split('|')
            assertEquals(true, mark.endsWith("($THREAD_SUMMARY${mark.substringBefore("->")}Z)V"), "$code $mark")
            assertEquals(CHECK, check, code)
            assertEquals("$home->A03($home)$FB_USER_SESSION", account, code)
            assertEquals(true, folder.startsWith("$THREAD_SUMMARY->A11:"), "$code $folder")
            if (code == "348119500") assertEquals(ROUTE, route)
        }
    }
}
