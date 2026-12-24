package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

/** Messenger 584.1's account switcher Log out (346816973's KEQ.A00), the shape every supported build has. */
private const val LAUNCHER = "LX/KEQ;->A00(Landroid/content/Context;)V"
private val LAUNCHER_BODY = """
    sget-object v1, LX/KbH;->A01:LX/KbH;
    sget-object v0, LX/0OS;->A0N:Ljava/lang/Integer;
    invoke-virtual {v1, v0}, LX/KbH;->A00(Ljava/lang/Integer;)V
    const-string v1, "entry_point_logout"
    const-string v0, "ACCOUNT_SWITCHER"
    invoke-static {p0, v1, v0}, $ACCOUNT_LOGIN_ACTIVITY->A1F(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
    move-result-object v0
    invoke-static {p0, v0}, LX/0cO;->A09(Landroid/content/Context;Landroid/content/Intent;)Z
    return-void
""".trimIndent()

/** 590's launcher (348023523's XSI.A00): the builder takes a third String and a flag, passed as null and false. */
private const val LAUNCHER_590 = "LX/XSI;->A00(Landroid/content/Context;)V"
private val LAUNCHER_BODY_590 = """
    const/4 v3, 0x0
    sget-object v1, LX/Lda;->A01:LX/Lda;
    sget-object v0, LX/0PP;->A0N:Ljava/lang/Integer;
    invoke-virtual {v1, v0}, LX/Lda;->A00(Ljava/lang/Integer;)V
    const/4 v2, 0x0
    const-string v1, "entry_point_logout"
    const-string v0, "ACCOUNT_SWITCHER"
    invoke-static {p0, v1, v0, v2, v3}, $ACCOUNT_LOGIN_ACTIVITY->A1K(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Landroid/content/Intent;
    move-result-object v0
    invoke-static {p0, v0}, LX/0Yb;->A09(Landroid/content/Context;Landroid/content/Intent;)Z
    return-void
""".trimIndent()

/** 591's launcher (348119500's Qxo.A00): the builder takes an enum and no source, which goes on the intent after. */
private const val LAUNCHER_591 = "LX/Qxo;->A00(Landroid/content/Context;)V"
private val LAUNCHER_BODY_591 = """
    sget-object v1, LX/ROL;->A01:LX/ROL;
    sget-object v0, LX/0PC;->A0N:Ljava/lang/Integer;
    invoke-virtual {v1, v0}, LX/ROL;->A00(Ljava/lang/Integer;)V
    const/4 v6, 0x0
    const-string v5, "entry_point_logout"
    const-string v2, "ACCOUNT_SWITCHER"
    const/4 v8, 0x0
    sget-object v4, LX/QiO;->A02:LX/QiO;
    move-object v3, v9
    move-object v7, v6
    invoke-static/range {v3 .. v8}, $ACCOUNT_LOGIN_ACTIVITY->A0N(Landroid/content/Context;LX/QiO;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Landroid/content/Intent;
    move-result-object v1
    const-string v0, "logout_source"
    invoke-virtual {v1, v0, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
    invoke-static {v9, v1}, LX/0nY;->A0A(Landroid/content/Context;Landroid/content/Intent;)Z
    return-void
""".trimIndent()

private fun launcher590(body: String = LAUNCHER_BODY_590) =
    fixtureMethod(LAUNCHER_590, body, 5, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value)

private fun launcher(body: String = LAUNCHER_BODY, id: String = LAUNCHER,
    flags: Int = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value) = fixtureMethod(id, body, 3, flags)

class LogoutTest {
    private fun string(stub: com.android.tools.smali.dexlib2.iface.Method) =
        ((stub.implementation!!.instructions.first() as ReferenceInstruction).reference as StringReference).string

    @Test fun messengersOwnLogOutIsTheRoute() {
        assertEquals(LAUNCHER, findLogoutRoute(listOf(fixtureClass("LX/KEQ;", listOf(launcher())))))
        // The session-expired path and the launch screen read the same string but aren't the account switcher's call.
        val expired = fixtureMethod("LX/JlY;->A02(LX/JlY;)V", """
            const-string v0, "entry_point_logout"
            const-string v1, "entry_point_logout_session_expired"
            return-void
        """.trimIndent(), 2, AccessFlags.STATIC.value)
        assertEquals(LAUNCHER, findLogoutRoute(listOf(fixtureClass("LX/JlY;", listOf(expired)), fixtureClass("LX/KEQ;", listOf(launcher())))))
    }

    @Test fun the590LauncherPassesNullAndFalseForItsNewArguments() {
        assertEquals(LAUNCHER_590, findLogoutRoute(listOf(fixtureClass("LX/XSI;", listOf(launcher590())))))
        for ((case, body) in listOf(
            "a third String that isn't null" to LAUNCHER_BODY_590.replace("const/4 v2, 0x0", "const-string v2, \"SETTINGS\""),
            "the flag on" to LAUNCHER_BODY_590.replace("const/4 v3, 0x0", "const/4 v3, 0x1"),
            "the flag read from a field" to LAUNCHER_BODY_590.replace("const/4 v2, 0x0", "const/4 v2, 0x0\nsget-boolean v3, LX/Lda;->A02:Z"),
        )) {
            assertTrue(body != LAUNCHER_BODY_590, case)
            assertNull(findLogoutRoute(listOf(fixtureClass("LX/XSI;", listOf(launcher590(body))))), case)
        }
    }

    @Test fun the591LauncherPutsItsSourceOnTheIntent() {
        fun route(body: String) = findLogoutRoute(listOf(fixtureClass("LX/Qxo;", listOf(fixtureMethod(LAUNCHER_591, body, 10,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value)))))
        assertEquals(LAUNCHER_591, route(LAUNCHER_BODY_591))
        assertNull(route(LAUNCHER_BODY_591.replace("const/4 v8, 0x0", "const/4 v8, 0x1")))
        assertNull(route(LAUNCHER_BODY_591.replace("{v9, v1}, LX/0nY", "{v9, v4}, LX/0nY")))
    }

    @Test fun aLauncherThatMovedIsNoRoute() {
        val swapped = LAUNCHER_BODY.replace("invoke-static {p0, v1, v0}, $ACCOUNT_LOGIN_ACTIVITY", "invoke-static {p0, v0, v1}, $ACCOUNT_LOGIN_ACTIVITY")
        for ((case, method) in listOf(
            "instance method" to launcher(flags = AccessFlags.PUBLIC.value),
            "another parameter" to launcher(id = LAUNCHER.replace("Context;", "Context;I")),
            "returns a value" to launcher(LAUNCHER_BODY.replace("return-void", "const/4 v0, 0x0\nreturn v0"), LAUNCHER.replace(")V", ")Z")),
            "other entry point" to launcher(LAUNCHER_BODY.replace("\"ACCOUNT_SWITCHER\"", "\"SETTINGS\"")),
            "arguments swapped" to launcher(swapped),
            "another activity" to launcher(LAUNCHER_BODY.replace("$ACCOUNT_LOGIN_ACTIVITY->A1F", "LX/Other;->A1F")),
            "intent never started" to launcher(LAUNCHER_BODY.replace("invoke-static {p0, v0}, LX/0cO;->A09(Landroid/content/Context;Landroid/content/Intent;)Z\n", "")),
            "started from elsewhere" to launcher(LAUNCHER_BODY.replace("invoke-static {p0, v0}, LX/0cO", "invoke-static {v1, v0}, LX/0cO")),
            "branches" to launcher(LAUNCHER_BODY.replace("const-string v1, \"entry_point_logout\"", "if-eqz p0, :done\nconst-string v1, \"entry_point_logout\"")
                .replace("return-void", ":done\nreturn-void")),
        )) {
            assertNull(findLogoutRoute(listOf(fixtureClass("LX/KEQ;", listOf(method)))), case)
        }
        // Two launchers can't say which one is Messenger's.
        assertNull(findLogoutRoute(listOf(fixtureClass("LX/KEQ;", listOf(launcher())),
            fixtureClass("LX/KER;", listOf(launcher(id = LAUNCHER.replace("KEQ", "KER")))))))
    }

    @Test fun theRouteIsWrittenOnlyIntoTheExtensionsEmptyStub() {
        val stub = logoutRouteMethod()
        stub.writeLogoutRoute(LAUNCHER)
        assertEquals(listOf(Opcode.CONST_STRING, Opcode.RETURN_OBJECT), stub.implementation!!.instructions.map { it.opcode })
        assertEquals(LAUNCHER, string(stub))
        // A second write would mean two runs share one stub.
        assertFailsWith<PatchException> { stub.writeLogoutRoute(LAUNCHER) }
        for (changed in listOf(
            logoutRouteMethod("const/4 v0, 0x0\nreturn-object v0"),
            logoutRouteMethod("const-string v0, \"\"\nconst-string v0, \"\"\nreturn-object v0"),
            logoutRouteMethod(flags = AccessFlags.PUBLIC.value),
            fixtureMethod(LOGOUT_ROUTE.replace("logoutRoute", "other"), "const-string v0, \"\"\nreturn-object v0", 1, AccessFlags.STATIC.value),
        )) {
            assertFailsWith<PatchException> { changed.writeLogoutRoute(LAUNCHER) }
        }
    }

    @Test fun noLauncherLeavesTheStubEmptyAndAMissingStubStops() {
        val stub = logoutRouteMethod()
        resolveLogoutRoute(listOf(fixtureClass("LX/KEQ;", listOf(launcher(flags = AccessFlags.PUBLIC.value)))), stub)
        assertEquals("", string(stub))
        resolveLogoutRoute(listOf(fixtureClass("LX/KEQ;", listOf(launcher()))), stub)
        assertEquals(LAUNCHER, string(stub))
        assertFailsWith<PatchException> { resolveLogoutRoute(listOf(fixtureClass("LX/KEQ;", listOf(launcher()))), null) }
    }

    @Tag("native") @Test fun everySupportedBuildHasMessengersOwnLogOut() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val classes = StockFixtureCache.classes(apk)
            val route = findLogoutRoute(classes)
            val launcher = classes.flatMap { it.methods }.single { it.hookId() == route }
            val built = launcher.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .single { it.definingClass == ACCOUNT_LOGIN_ACTIVITY }
            // Redex names the login screen's intent builder differently from build to build, so its shape is what's pinned.
            // 591 takes an enum, whose name Redex picks, then three Strings and a flag.
            val shape = built.parameterTypes.map { it.toString() }
            assertEquals(listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Z"),
                shape.filterIndexed { i, _ -> i != 1 }, code)
            assertEquals("Landroid/content/Intent;", built.returnType, code)
            val defined = classes.single { it.type == ACCOUNT_LOGIN_ACTIVITY }.methods
                .single { it.name == built.name && it.parameterTypes.map { p -> p.toString() } == shape }
            assertEquals(true, AccessFlags.STATIC.isSet(defined.accessFlags), code)
            val stub = logoutRouteMethod()
            stub.writeLogoutRoute(route!!)
            assertEquals(route, string(stub), code)
        }
    }
}
