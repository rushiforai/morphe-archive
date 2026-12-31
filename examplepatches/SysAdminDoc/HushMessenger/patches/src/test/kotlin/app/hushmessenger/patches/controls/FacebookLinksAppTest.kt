package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import org.junit.jupiter.api.Tag

/** The in-app browser strategy's method, as Redex names it on 348119500. */
internal const val SYNTHETIC_IAB_LAUNCH = "$IAB_STRATEGY->AuS(Landroid/content/Context;LX/ifF;LX/RQ1;LX/4GO;)Ljava/lang/Object;"
private const val TARGET_INTENT = "LX/RQ1;->A00:Landroid/content/Intent;"
private const val LAUNCHED = "LX/i00;"
private const val LAUNCHED_FIELD = "$LAUNCHED->A00:$LAUNCHED"

/**
 * The strategy cut down to what the hook reads, in 348119500's registers: the target's Intent read, the web check and
 * the three results it returns from their own singletons.
 */
private fun body(webCheck: Boolean = true, launched: Boolean = true, backToStart: Boolean = false) = buildString {
    if (backToStart) appendLine(":start")
    appendLine("move-object/from16 v8, p2")
    appendLine("const/4 v3, 0x0")
    appendLine("if-eqz v8, :cancel")
    appendLine("move-object/from16 v0, p3")
    appendLine("iget-object v0, v0, $TARGET_INTENT")
    appendLine("invoke-virtual {v0}, Landroid/content/Intent;->getData()Landroid/net/Uri;")
    appendLine("move-result-object v9")
    if (webCheck) appendLine("const-string v0, \"$IAB_WEB_CHECK\"")
    appendLine("if-eqz v3, :failed")
    if (launched) appendLine("sget-object v5, $LAUNCHED_FIELD\nreturn-object v5")
    appendLine(":cancel")
    if (backToStart) appendLine("if-nez v3, :start")
    appendLine("sget-object v5, LX/hzy;->A00:LX/hzy;\nreturn-object v5")
    appendLine(":failed")
    append("sget-object v5, LX/hzz;->A00:LX/hzz;\nreturn-object v5")
}

private fun strategy(body: String = body(), flags: Int = AccessFlags.PUBLIC.value) = fixtureMethod(SYNTHETIC_IAB_LAUNCH, body, 25, flags)

/** A launcher result: a singleton whose String getter answers [value]. */
private fun result(type: String, value: String) =
    fixtureClass(type, listOf(fixtureMethod("$type->getValue()Ljava/lang/String;", "const-string v0, \"$value\"\nreturn-object v0", 1)))

private fun classes(method: MutableMethod = strategy(), launched: String = "LAUNCHED"): List<MutableClass> =
    listOf(fixtureClass(IAB_STRATEGY, listOf(method)), result(LAUNCHED, launched), result("LX/hzy;", "CANCELLED"), result("LX/hzz;", "LAUNCH_FAILED"))

/** The strategy's class and its results, for the complete discovery fixture. */
internal fun facebookLinksAppFixture(): List<MutableClass> = classes()

private fun Method.code() = implementation!!.instructions.toList()
private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference?.toString()
private val HOOK = listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.MOVE_OBJECT_FROM16,
    Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT)

/** Both of the hook's branches skip it to the strategy's own first instruction, right after it. */
private fun assertSkipsToStock(method: MutableMethod, why: String = "") {
    for (at in listOf(1, 6)) {
        val skip = method.implementation!!.instructions[at] as BuilderOffsetInstruction
        assertEquals(HOOK.size, skip.target.location.index, why)
    }
}

class FacebookLinksAppTest {
    @BeforeTest @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
        iabLaunchedResult = null
    }

    @Test fun theStrategyIsFoundByItsShapeAndTheLaunchedResultByItsName() {
        assertEquals(listOf(SYNTHETIC_IAB_LAUNCH), findFacebookLinksApp(classes()).map { it.hookId() })
        assertEquals(LAUNCHED_FIELD, iabLaunchedResult)
        assertEquals(listOf(SYNTHETIC_IAB_LAUNCH), findControls(facebookLinksAppFixture()).getValue(FACEBOOK_LINKS_APP).map { it.hookId() })
        assertEquals(setOf(SYNTHETIC_IAB_LAUNCH), SYNTHETIC_PROFILE.hooks.getValue(FACEBOOK_LINKS_APP))
        assertEquals(setOf(FACEBOOK_LINKS_APP), controlHooks.getValue("facebook_links_app"))
        val site = strategy().iabLaunchSite()!!
        assertEquals(listOf(TARGET_INTENT, LAUNCHED_FIELD), listOf(site.intent, site.launched))
    }

    @Test fun theTargetGoesToTheExtensionFirstAndAnOpenedAppAnswersLaunched() {
        val method = strategy()
        findFacebookLinksApp(classes(method))
        val before = method.code()
        injectControl("facebook_links_app", mapOf(FACEBOOK_LINKS_APP to listOf(method)))
        val after = method.code()
        assertEquals(HOOK, after.take(HOOK.size).map { it.opcode })
        assertEquals(TARGET_INTENT, after[2].ref())
        assertEquals(FACEBOOK_LINKS_APP_CALL, after[4].ref())
        assertEquals(LAUNCHED_FIELD, after[7].ref())
        assertEquals(before.map { it.opcode to it.ref() }, after.drop(HOOK.size).map { it.opcode to it.ref() })
        assertSkipsToStock(method)
        // A second run adds nothing.
        method.injectFacebookLinksApp()
        assertEquals(after.map { it.opcode to it.ref() }, method.code().map { it.opcode to it.ref() })
    }

    @Test fun aStrategyOfAnotherShapeIsRefusedBeforeAnyEdit() {
        val shapes = mapOf(
            "no web check" to classes(strategy(body(webCheck = false))),
            "no launched result returned" to classes(strategy(body(launched = false))),
            "a jump back to the first instruction" to classes(strategy(body(backToStart = true))),
            "a static method" to classes(strategy(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)),
            "no result named LAUNCHED" to classes(launched = "OPENED"),
        )
        for ((why, fixture) in shapes) {
            assertEquals(emptyList(), findFacebookLinksApp(fixture), why)
            assertNull(iabLaunchedResult, why)
            val method = fixture.first { it.type == IAB_STRATEGY }.methods.single()
            val before = method.code()
            iabLaunchedResult = if (why == "no result named LAUNCHED") null else LAUNCHED_FIELD
            assertFailsWith<PatchException>(why) { injectControl("facebook_links_app", mapOf(FACEBOOK_LINKS_APP to listOf(method))) }
            assertEquals(before, method.code(), why)
        }
    }

    @Tag("native") @Test fun everySupportedBuildTakesTheStrategy() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val found = findFacebookLinksApp(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(FACEBOOK_LINKS_APP), found.map { it.hookId() }.toSet(), code)
            val stock = found.single()
            val launched = iabLaunchedResult!!
            val method = MutableMethod(stock)
            method.injectFacebookLinksApp()
            val after = method.code()
            assertEquals(HOOK, after.take(HOOK.size).map { it.opcode }, code)
            val intent = (after[2] as ReferenceInstruction).reference as FieldReference
            assertEquals(stock.parameterTypes[2].toString(), intent.definingClass, code)
            assertEquals("Landroid/content/Intent;", intent.type, code)
            assertEquals(FACEBOOK_LINKS_APP_CALL, after[4].ref(), code)
            assertEquals(launched, after[7].ref(), code)
            assertEquals(stock.code().first().opcode, after[HOOK.size].opcode, code)
            assertSkipsToStock(method, code)
            // The launched result is the one of the three the strategy returns whose getter names it LAUNCHED.
            val owner = StockFixtureCache.classesByType(apk).getValue(launched.substringBefore("->"))
            assertEquals(true, APP_LAUNCHED in owner.methods.filter { it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() }
                .mapNotNull { getter -> (getter.code().firstOrNull() as? ReferenceInstruction)?.reference as? StringReference }.map { it.string }, code)
        }
    }
}
