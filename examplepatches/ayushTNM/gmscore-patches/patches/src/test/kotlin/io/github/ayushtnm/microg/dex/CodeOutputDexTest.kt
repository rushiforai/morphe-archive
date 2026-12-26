package io.github.ayushtnm.microg.dex

import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotationElement
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import io.github.ayushtnm.microg.core.StandardInput
import io.github.ayushtnm.microg.core.Version
import io.github.ayushtnm.microg.core.since19
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import io.github.ayushtnm.microg.dex.CodeSites as Release

/**
 * Decoded controls of the DEX stage on the actual written output: every mapped body equals the token stream the
 * contract map predicts from the decoded input, every other method and class equals the input modulo the exact
 * ledger renames, and the logical counts equal the frozen after counts.
 */
class CodeOutputDexTest {
    private val output = DexHarness.output

    private fun out(
        type: String,
        member: String,
    ): Method = output.classes.getValue(type).second.methods.single { memberKey(it) == member }

    private fun input(
        type: String,
        member: String,
    ) = Body.of(DexHarness.inputMethod(type, member))

    private fun assertBody(
        expected: List<String>,
        type: String,
        member: String,
    ) = assertEquals("$type->$member", expected.joinToString("\n"), methodTokens(out(type, member)).joinToString("\n"))

    @Test
    fun theStageSucceedsOnce() {
        assertTrue(output.results.isNotEmpty())
        assertTrue(output.results.all { it.exception == null })
    }

    @Test
    fun historyEndsAfterItsSuperCall() {
        val body = input(Release.HISTORY, Release.HISTORY_MEMBER)
        assertEquals(29, body.lines.size)
        val expected = Composer(body).nops(1 until 27)
        assertBody(expected.tokens(), Release.HISTORY, Release.HISTORY_MEMBER)
        assertTrue(body.tries.isEmpty())
    }

    @Test
    fun sharingEndsAfterItsPrefix() {
        val body = input(Release.SHARING, Release.SHARING_MEMBER)
        assertEquals(39, body.lines.size)
        assertEquals(listOf(Triple(4, 37, listOf("Ljava/lang/Exception;" to 37))), body.tries)
        val expected = Composer(body).nops(11 until 37)
        assertBody(expected.tokens(), Release.SHARING, Release.SHARING_MEMBER)
    }

    @Test
    fun theClientIsTheComposedFiltersOutput() {
        val body = input(Release.CLIENT, Release.CLIENT_MEMBER)
        val added = Release.CLIENT_ADDED
        assertEquals(237 + added, body.lines.size)
        val composer = Composer(body).renamed(body, Release.CLIENT, Release.CLIENT_MEMBER)
        composer.replace(16, "invoke-static {v14,v2,v1,v8,v4} Lkotlin/text/StringsKt;->startsWith\$default(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z")
        composer.insertBefore(16, "const/4 v1 #1" to null)
        composer.nop(44)
        composer.replace(50, "return v9")
        assertEquals("goto", body.lines[165].first)
        composer.replace(165, "goto/16", Ref.In(body.lines[165].second!!))
        composer.nops(189 + added..193 + added)
        val filter = "Landroid/content/IntentFilter;"
        val text = "Ljava/lang/String;"
        val matcher = ArrayList<Pair<String, Ref?>>()
        matcher += "invoke-virtual {v2} Landroid/net/Uri;->getScheme()$text" to null
        matcher += "move-result-object v3" to null
        val groups =
            listOf(
                Triple(listOf("https", "http"), listOf("*.app.goo.gl"), listOf("/")),
                Triple(listOf("https"), listOf("recaptcha.net", "recaptcha.google.com"), listOf("/qr")),
                Triple(listOf("fido", "FIDO"), listOf(), listOf()),
            )
        groups.forEachIndexed { index, (schemes, authorities, paths) ->
            matcher += "new-instance v0 $filter" to null
            matcher += "invoke-direct {v0} $filter-><init>()V" to null
            schemes.forEach {
                matcher += "const-string/jumbo v11 \"$it\"" to null
                matcher += "invoke-virtual {v0,v11} $filter->addDataScheme($text)V" to null
            }
            authorities.forEach {
                matcher += "const-string/jumbo v11 \"$it\"" to null
                matcher += "invoke-virtual {v0,v11,v4} $filter->addDataAuthority($text$text)V" to null
            }
            paths.forEach {
                matcher += "const-string/jumbo v11 \"$it\"" to null
                matcher += "invoke-virtual {v0,v11,v9} $filter->addDataPath(${text}I)V" to null
            }
            matcher += "invoke-virtual {v0,v4,v3,v2} $filter->matchData($text${text}Landroid/net/Uri;)I" to null
            matcher += "move-result v6" to null
            if (index < 2) matcher += "if-gez v6" to Ref.In(170 + added)
        }
        assertEquals(36, matcher.size)
        composer.insertBefore(170 + added, *matcher.toTypedArray())
        composer.insertBefore(183 + added, "if-gez v6" to Ref.In(204 + added))
        composer.insertBefore(198 + added, "if-gez v6" to Ref.In(204 + added))
        val expected = composer.tokens()
        assertBody(expected, Release.CLIENT, Release.CLIENT_MEMBER)

        // The contract's composed output map and fixed positions.
        val output = Body.parse(methodTokens(out(Release.CLIENT, Release.CLIENT_MEMBER)))
        assertEquals(276 + added, output.lines.size)
        fun m(i: Int) = i + (if (i >= 16) 1 else 0) + (if (i >= 170 + added) 36 else 0) + (if (i >= 183 + added) 1 else 0) + (if (i >= 198 + added) 1 else 0)
        (0..236 + added).filter { it != 16 && it != 44 && it != 50 && it != 165 && it !in 189 + added..193 + added && it != 18 && it != 111 }.forEach {
            assertEquals("input $it", body.lines[it].first, output.lines[m(it)].first)
        }
        assertEquals("goto/16" to 249 + added, output.lines[166])
        assertEquals("return v9", output.lines[51].first)
        assertEquals("nop", output.lines[45].first)
        (227 + added..231 + added).forEach { assertEquals("nop", output.lines[it].first) }
        assertEquals("if-gez v6" to 243 + added, output.lines[220 + added])
        assertEquals("if-gez v6" to 243 + added, output.lines[236 + added])
        assertEquals(listOf(175, 177, 179, 181, 188, 190, 192, 194, 201, 203).map { it + added }, output.lines.indices.filter { output.lines[it].first.startsWith("const-string/jumbo v11") })
        assertEquals(
            listOf(
                Triple(22, 46, listOf("Ljava/lang/Exception;" to 47)),
                Triple(57, 73, listOf("Ljava/lang/Exception;" to 74)),
                Triple(167 + added, 215 + added, listOf("Ljava/lang/Exception;" to 239 + added)),
                Triple(216 + added, 222 + added, listOf("Ljava/lang/Exception;" to 223 + added)),
                Triple(224 + added, 238 + added, listOf("Ljava/lang/Exception;" to 239 + added)),
            ),
            output.tries,
        )
    }

    @Test
    fun producersOfferTheLoginScreen() {
        val offer = { registers: String -> "invoke-static {$registers} ${Release.LOGIN}->${Release.OFFER_LOGIN}" }
        val p1 = input(Release.AUTHENTICATOR, Release.P1)
        assertEquals(35, p1.lines.size)
        val c1 = Composer(p1).renamed(p1, Release.AUTHENTICATOR, Release.P1).nop(6).nops(10..17)
        c1.replace(8, "const/4 v0 #0")
        c1.replace(9, offer("v5,v6,v2,v0,v4"))
        assertEquals("return-object v4", p1.lines[18].first)
        assertBody(c1.tokens(), Release.AUTHENTICATOR, Release.P1)

        val p2 = input(Release.AUTHENTICATOR, Release.P2)
        assertEquals(20, p2.lines.size)
        val c2 = Composer(p2).nop(2).nops(5..18)
        c2.replace(4, offer("v2,v7,v5,v6,v0"))
        assertEquals("return-object v0", p2.lines[19].first)
        assertBody(c2.tokens(), Release.AUTHENTICATOR, Release.P2)
    }

    /** The added methods themselves run in [LoginEntryDexTest]. */
    @Test
    fun loginKeepsUpstreamSignInWithoutTokenImport() {
        val login = Release.LOGIN
        for (member in listOf(Release.A1, Release.A3, Release.A4, Release.A5, Release.A6, Release.A7, "loadLoginPage()V")) {
            assertBody(methodTokens(DexHarness.inputMethod(login, member)), login, member)
        }
        val a2 = input(login, Release.A2)
        val c2 = Composer(a2).renamed(a2, login, Release.A2)
        assertEquals(since19(125, 82), a2.lines.size)
        if (StandardInput.release < Version.V0_3_19) {
            // Without re-authentication, continue after the dropped import.
            a2.lines.forEachIndexed { index, (text, target) -> if (target == 67) c2.replace(index, text, Ref.In(110)) }
            c2.delete(67..109)
        }
        assertTrue(c2.tokens().none { "masterToken" in it })
        val self = "v" + since19(5, 2)
        val guard = c2.insertBefore(
            1,
            "invoke-static {$self} $login->${Release.ADMIT}" to null,
            "move-result v0" to null,
            "if-nez v0" to null,
            "invoke-virtual {$self} $login->finish()V" to null,
            "return-void" to null,
        )
        c2.retarget(guard[2], Ref.In(1))
        assertBody(c2.tokens(), login, Release.A2)
        val added = output.classes.getValue(login).second.methods.filter { memberKey(it) in Release.LOGIN_ENTRY }
        assertEquals(mapOf(Release.ADMIT to 0x1008, Release.LOGIN_TICKET to 0x1008, Release.OFFER_LOGIN to 0x1009), added.associate { memberKey(it) to it.accessFlags })
        val client = input(Release.LOGIN_CLIENT, Release.CLIENT_MEMBER)
        assertBody(Composer(client).renamed(client, Release.LOGIN_CLIENT, Release.CLIENT_MEMBER).nop(39).tokens(), Release.LOGIN_CLIENT, Release.CLIENT_MEMBER)
    }

    @Test
    fun paymentWarningIsConstant() {
        val body = input(Release.PAYMENT, Release.W)
        assertEquals(51, body.lines.size)
        val expected =
            Composer(body)
                .nops(30..35)
                .replace(36, "const-string v0 \"Failed to acquire OAuth token\"", keepDebug = false)
                .replace(38, "invoke-static {v2,v0} Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I", keepDebug = false)
        assertBody(expected.tokens(), Release.PAYMENT, Release.W)
    }

    @Test
    fun gcmLookupStops() {
        val service = Release.SERVICE
        val response = "Lorg/microg/gms/gcm/FetchByIdentifierResponse;"
        val parameters = "Lorg/microg/gms/auth/gcm/GcmReceiverService;Landroid/accounts/AccountManager;Landroid/accounts/Account;Lorg/microg/gms/gcm/NotificationData;"

        // A, R and C are unchanged.
        listOf(Release.GCM_A, Release.GCM_R, Release.GCM_C).forEach {
            assertEquals(methodTokens(DexHarness.inputMethod(service, it)), methodTokens(out(service, it)))
        }

        val k1 = input(Release.LOOKUP, Release.GCM_K1)
        assertEquals(83, k1.lines.size)
        val ck = Composer(k1).replace(36, "invoke-static {v8,v7,v6,v5} $service->lookupIdentifierOrStop($parameters)Ljava/lang/Object;")
        val inserted = ck.insertBefore(38, "if-ne v9,v8" to null, "return-object v8" to null, "check-cast v9 $response" to null)
        ck.retarget(inserted[0], inserted[2])
        assertEquals(38, ck.indexOf(inserted[0]))
        assertEquals(40, ck.indexOf(inserted[2]))
        assertEquals(listOf(Triple(36, 51, listOf("Ljava/lang/Exception;" to 51))), k1.tries)
        val k1Tokens = ck.tokens()
        assertTrue("try [36,54) Ljava/lang/Exception;->54" in k1Tokens)
        assertBody(k1Tokens, Release.LOOKUP, Release.GCM_K1)

        val s1 = input(service, Release.GCM_S1)
        assertEquals(283, s1.lines.size)
        val cs = Composer(s1).renamed(s1, service, Release.GCM_S1)
        assertEquals("return-void", s1.lines[271].first)
        cs.insertBefore(221, "if-eq v14,v13" to Ref.In(271))
        assertBody(cs.tokens(), service, Release.GCM_S1)

        // G: R0, C0–1, the acquisition, C3–29 with v3→v6 and v4→v7, R3–66, then the typed handler.
        val r = input(service, Release.GCM_R)
        val c = input(service, Release.GCM_C)
        val g = Composer(r).clearDebug().delete(1..2)
        val copied = ArrayList<Pair<String, Ref?>>()
        copied += c.lines[0].first to null
        copied += c.lines[1].first to null
        copied += "invoke-virtual {v6,v7,v0,v1} Landroid/accounts/AccountManager;->blockingGetAuthToken(Landroid/accounts/Account;Ljava/lang/String;Z)Ljava/lang/String;" to null
        val register = Regex("(?<=[ {,])v([34])(?=[,} ]|$)")
        (3..29).forEach { index ->
            copied += register.replace(c.lines[index].first) { if (it.groupValues[1] == "3") "v6" else "v7" } to null
        }
        val copiedRefs = g.insertBefore(3, *copied.toTypedArray())
        val handler = g.append("move-exception v0" to null, "return-object v5" to null)
        g.addTry(copiedRefs[2], copiedRefs[3], "Landroid/accounts/OperationCanceledException;", handler[0])
        val header =
            listOf(
                "method $service->${Release.GCM_G} flags=0x1008",
                "parameter 0 Lorg/microg/gms/auth/gcm/GcmReceiverService; -",
                "parameter 1 Landroid/accounts/AccountManager; -",
                "parameter 2 Landroid/accounts/Account; -",
                "parameter 3 Lorg/microg/gms/gcm/NotificationData; -",
            )
        val gTokens = g.tokens(header, 9, 4)
        assertBody(gTokens, service, Release.GCM_G)
        val gBody = Body.parse(gTokens)
        assertEquals(97, gBody.lines.size)
        assertEquals("invoke-virtual {v6,v7,v0,v1} Landroid/accounts/AccountManager;->blockingGetAuthToken(Landroid/accounts/Account;Ljava/lang/String;Z)Ljava/lang/String;", gBody.lines[3].first)
        assertEquals("move-result-object v6", gBody.lines[4].first)
        assertEquals(83, gBody.lines[79].second)
        assertEquals(85, gBody.lines[82].second)
        assertEquals(listOf(Triple(3, 4, listOf("Landroid/accounts/OperationCanceledException;" to 95))), gBody.tries)
    }

    @Test
    fun loginSuccessKeepsTheResultAndReturnsWithoutNotifyingVending() {
        val body = input(Release.LOGIN, Release.LOGIN_SUCCESS)
        assertEquals(30, body.lines.size)
        assertEquals("if-eqz v0" to 20, body.lines[7])
        assertEquals("invoke-virtual {v2,v0} Landroid/accounts/AccountAuthenticatorResponse;->onResult(Landroid/os/Bundle;)V", body.lines[19].first)
        assertEquals("const-string v2 \"com.android.vending\"", body.lines[23].first)
        assertEquals("invoke-virtual {v4,v0,v5} ${Release.LOGIN}->sendBroadcast(Landroid/content/Intent;Ljava/lang/String;)V", body.lines[28].first)
        val expected = Composer(body).replace(7, "if-eqz v0", Ref.In(29)).delete(20..28)
        assertBody(expected.tokens(), Release.LOGIN, Release.LOGIN_SUCCESS)
    }

    @Test
    fun onlyTheDiscardedLegacyVisibilityCallIsRemoved() {
        val body = input(Release.LOGIN_CALLBACK, Release.LOGIN_RESPONSE)
        assertEquals(48, body.lines.size)
        assertEquals(listOf(26), windows(DexHarness.inputMethod(Release.LOGIN_CALLBACK, Release.LOGIN_RESPONSE), Release.GROUP_UNIT))
        assertBody(Composer(body).nop(28).tokens(), Release.LOGIN_CALLBACK, Release.LOGIN_RESPONSE)
    }

    @Test
    fun automaticVisibilityCutsPreserveChecksAndNeverReportAGrant() {
        for (member in listOf(Release.SET_TOKEN, Release.SET_PERMITTED)) {
            val body = input(Release.AUTH_MANAGER, member)
            assertBody(Composer(body).nop(18).tokens(), Release.AUTH_MANAGER, member)
        }
        val service = input(Release.AUTH_SERVICE, Release.REQUEST_ACCESS)
        val unsupported = Composer(service).renamed(service, Release.AUTH_SERVICE, Release.REQUEST_ACCESS)
            .replace(2, "invoke-static {v0,v1} ${Release.AUTH_MANAGER}->${Release.ASSERT_ACCESS}")
            .nop(32).replace(35, "iget-object v8,v7 ${Release.AUTH_SERVICE}->context:Landroid/content/Context;")
            .replace(36, "invoke-static {v8} ${Release.AUTH_MANAGER}->${Release.ACCESS_RESULT}")
            .replace(37, "move-result-object v8").nops(38..39)
        assertBody(unsupported.tokens(), Release.AUTH_SERVICE, Release.REQUEST_ACCESS)
    }

    @Test
    fun providerFiltersOnlyTheListUsingTheUidFromBeforeIdentityClear() {
        val provider = input(Release.ACCOUNT_PROVIDER, Release.PROVIDER_CALL)
        val expected = Composer(provider).renamed(provider, Release.ACCOUNT_PROVIDER, Release.PROVIDER_CALL).nops(104..115)
        expected.insertBefore(21, "invoke-static {} Landroid/os/Binder;->getCallingUid()I" to null, "move-result v11" to null)
        expected.replace(55, "if-eqz v7", Ref.In(61)).nop(56)
        expected.insertBefore(
            57,
            "invoke-static {} Landroid/os/Process;->myUid()I" to null,
            "move-result v8" to null,
            "if-eq v11,v8" to Ref.In(57),
            "const-string/jumbo v8 \"get_accounts\"" to null,
            "invoke-virtual {v8,v13} Ljava/lang/String;->equals(Ljava/lang/Object;)Z" to null,
            "move-result v8" to null,
            "if-nez v8" to Ref.In(61),
        )
        expected.insertBefore(
            70,
            "invoke-static {} Landroid/os/Process;->myUid()I" to null,
            "move-result v9" to null, "if-eq v11,v9" to Ref.In(70),
            "invoke-virtual {v12} ${Release.ACCOUNT_PROVIDER}->getContext()Landroid/content/Context;" to null,
            "move-result-object v9" to null,
            "invoke-static {v9,v2} ${Release.AUTH_MANAGER}->${Release.ACCOUNT_CLIENT}" to null,
            "move-result-object v9" to null,
            "if-eqz v9" to Ref.In(119),
        )
        assertBody(expected.tokens(), Release.ACCOUNT_PROVIDER, Release.PROVIDER_CALL)

        val result = Body.of(out(Release.ACCOUNT_PROVIDER, Release.PROVIDER_CALL))
        assertEquals("const/4 v6 #0", result.lines[20].first)
        assertEquals("if-nez v3" to 70, result.lines[23])
        assertEquals("if-eqz v7" to 70, result.lines[57])
        assertEquals("if-eq v11,v8" to 66, result.lines[61]) // Our own UID keeps the original denial.
        assertEquals("if-nez v8" to 70, result.lines[65])
        assertEquals("throw v13", result.lines[69].first)
        assertEquals("invoke-static {} Landroid/os/Binder;->clearCallingIdentity()J", result.lines[70].first)
        assertEquals("if-eqz v9" to 141, result.lines[76]) // All other commands skip the filter.
        assertEquals("if-eq v11,v9" to 87, result.lines[81])
        assertEquals("if-eqz v9" to 136, result.lines[86]) // An untrusted client gets the empty array.
        assertEquals("new-array v4,v6 [Landroid/accounts/Account;", result.lines[136].first)
        assertEquals("invoke-static {v7,v8} Landroid/os/Binder;->restoreCallingIdentity(J)V", result.lines[139].first)
    }

    @Test
    fun accountAccessGoesThroughTheSameKeyCheck() {
        val accounts = input(Release.AUTH_SERVICE, Release.GET_ACCOUNTS)
        assertEquals(accounts.lines[2].first, "invoke-static {v0,v1} Lorg/microg/gms/common/PackageUtils;->assertGooglePackagePermission(Landroid/content/Context;Lorg/microg/gms/common/GooglePackagePermission;)V")
        assertBody(
            Composer(accounts).replace(2, "invoke-static {v0,v1} ${Release.AUTH_MANAGER}->${Release.ASSERT_ACCESS}").tokens(),
            Release.AUTH_SERVICE,
            Release.GET_ACCOUNTS,
        )
        val request = input(Release.AUTH_MANAGER, Release.REQUEST_AUTH)
        assertEquals("invoke-virtual {v0,v1,v2} Lorg/microg/gms/auth/AuthRequest;->app(Ljava/lang/String;Ljava/lang/String;)Lorg/microg/gms/auth/AuthRequest;", request.lines[59].first)
        assertBody(
            Composer(request).replace(59, "invoke-static {v0,v3,v1,v2} ${Release.AUTH_MANAGER}->${Release.CLIENT_REQUEST}").tokens(),
            Release.AUTH_MANAGER,
            Release.REQUEST_AUTH,
        )
    }

    @Test
    fun onlyARejectedCastApiRequestOnTheControllerGetsTheDisabledCallback() {
        val service = "Lorg/microg/gms/common/GmsService;"
        val callbacks = "Lcom/google/android/gms/common/internal/IGmsCallbacks;"
        val original = input(Release.BROKER, Release.GET_SERVICE)
        assertEquals(32, original.lines.size)
        assertEquals("if-eqz v1" to 13, original.lines[11])
        val expected = Composer(original)
        val failure = expected.append(
            "sget-object v1 $service->CAST_API:$service" to null,
            "if-ne v0,v1" to Ref.In(13),
            "if-eqz v4" to Ref.In(13),
            original.lines[7].first to null, // supportedServices
            "sget-object v2 $service->CAST:$service" to null,
            original.lines[9].first to null, // contains
            "move-result v1" to null,
            "if-eqz v1" to Ref.In(13),
            "const/16 v1 #23" to null,
            "const/4 v2 #0" to null,
            "invoke-interface {v4,v1,v2,v2} $callbacks->onPostInitComplete(ILandroid/os/IBinder;Landroid/os/Bundle;)V" to null,
            "return-void" to null,
        )
        expected.replace(11, "if-eqz v1", failure.first())
        assertBody(expected.tokens(), Release.BROKER, Release.GET_SERVICE)
    }

    @Test
    fun settingsAndAboutDisplayTheVerifiedMicrogVersion() {
        val body = input(Release.ABOUT, Release.SELF_VERSION)
        val expected = Composer(body).replace(0, "const-string/jumbo v0 \"${StandardInput.release.versionName}\"").delete(1..3)
        assertBody(expected.tokens(), Release.ABOUT, Release.SELF_VERSION)
    }

    @Test
    fun theSplitInsertsOneLoad() {
        val site = Release.SITES.single { it.kind == "split" }
        val body = input(site.type, site.member)
        val source = body.lines[21].first
        assertEquals("const-string v6 \"com.google.android.gms\"", source)
        val composer = Composer(body).renamed(body, site.type, site.member)
        composer.insertBefore(141, "const-string v6 \"${site.after}\"" to null)
        assertBody(composer.tokens(), site.type, site.member)
    }

    /** Every class equals the input except the edited classes, whose unmapped methods equal the input modulo renames. */
    @Test
    fun everythingElseIsUnchanged() {
        val mapped =
            setOf(
                Release.BROKER to Release.GET_SERVICE,
                Release.ABOUT to Release.SELF_VERSION,
                Release.LOGIN_CALLBACK to Release.LOGIN_RESPONSE,
                Release.LOGIN to Release.LOGIN_SUCCESS,
                Release.AUTH_MANAGER to Release.SET_TOKEN,
                Release.AUTH_MANAGER to Release.SET_PERMITTED,
                Release.AUTH_SERVICE to Release.REQUEST_ACCESS,
                Release.AUTH_SERVICE to Release.GET_ACCOUNTS,
                Release.AUTH_MANAGER to Release.REQUEST_AUTH,
                Release.ACCOUNT_PROVIDER to Release.PROVIDER_CALL,
                Release.HISTORY to Release.HISTORY_MEMBER,
                Release.CLIENT to Release.CLIENT_MEMBER,
                Release.SHARING to Release.SHARING_MEMBER,
                Release.AUTHENTICATOR to Release.P1,
                Release.AUTHENTICATOR to Release.P2,
                Release.PAYMENT to Release.W,
                Release.LOOKUP to Release.GCM_K1,
                Release.SERVICE to Release.GCM_S1,
                Release.SERVICE to Release.GCM_G,
                Release.SITES.single { it.kind == "split" }.let { it.type to it.member },
                Release.LOGIN to Release.A2,
                Release.LOGIN_CLIENT to Release.CLIENT_MEMBER,
            ) + Release.CLIENT_TRUST.map { Release.AUTH_MANAGER to it } + Release.LOGIN_ENTRY.map { Release.LOGIN to it } +
                Release.PUSH.map { it.first to it.second } + Release.PUSH_ADDED
        assertEquals(DexHarness.input.keys, output.classes.keys)
        var compared = 0
        DexHarness.input.forEach { (type, source) ->
            val actual = output.classes.getValue(type).second
            var expectedClass =
                classTokens(source.second, mapped) { method ->
                    if (method.implementation == null) {
                        methodTokens(method)
                    } else {
                        val body = Body.of(method)
                        Composer(body).renamed(body, type, memberKey(method)).tokens()
                    }
                }
            Release.SITES.filter { it.type == type && it.kind == "annotation" }.forEach { site ->
                val name = site.locator.substringAfterLast("/")
                expectedClass = expectedClass.replace("$name=\"${site.before}\"", "$name=\"${site.after}\"")
            }
            if (type == Release.PUSH_REQUEST) {
                // The two form annotations of `app` move to `sentApp`, see [PushDexTest].
                val lines = expectedClass.lines().toMutableList()
                val app = lines.indexOfFirst { it.startsWith("field app:") }
                lines.add(lines.indexOfFirst { it.startsWith("field sender:") } + 1, lines[app].replace("field app:", "field sentApp:"))
                lines[app] = lines[app].substringBefore(" [") + " []"
                expectedClass = lines.joinToString("\n")
            }
            assertEquals(type, expectedClass, classTokens(actual, mapped) { methodTokens(it) })
            compared++
        }
        assertTrue(compared > 1000)
    }

    /** Field annotations are compared element by element: a changed element value of one field annotation is detected. */
    @Test
    fun fieldAnnotationElementsAreCompared() {
        val (classDef, field, annotation) =
            // Immutable copies, because the DEX-backed views yield fresh element objects on every iteration.
            DexHarness.input.toSortedMap().values.asSequence().map { ImmutableClassDef.of(it.second) }
                .flatMap { c -> c.fields.asSequence().flatMap { f -> f.annotations.asSequence().filter { it.elements.isNotEmpty() }.map { Triple(c, f, it) } } }
                .first()
        val element = annotation.elements.minByOrNull { it.name }!!
        val value = ImmutableStringEncodedValue("changed-" + valueText(element.value))
        val elements = annotation.elements.map { if (it === element) ImmutableAnnotationElement(it.name, value) else it }
        val changedAnnotation = ImmutableAnnotation(annotation.visibility, annotation.type, elements)
        val fields =
            classDef.fields.map { f ->
                val annotations = if (f === field) f.annotations.map { if (it === annotation) changedAnnotation else it } else f.annotations
                ImmutableField(f.definingClass, f.name, f.type, f.accessFlags, f.initialValue, annotations, f.hiddenApiRestrictions)
            }
        val changed = ImmutableClassDef(classDef.type, classDef.accessFlags, classDef.superclass, classDef.interfaces, classDef.sourceFile, classDef.annotations, fields, classDef.methods)
        val before = classTokens(classDef, emptySet()) { methodTokens(it) }.lines()
        val after = classTokens(changed, emptySet()) { methodTokens(it) }.lines()
        assertEquals(before.size, after.size)
        val differing = before.indices.filter { before[it] != after[it] }
        assertEquals(1, differing.size)
        assertTrue(before[differing.single()], before[differing.single()].startsWith("field ${field.name}:${field.type} "))
        assertTrue(after[differing.single()], after[differing.single()].contains(element.name + "=" + valueText(value)))
        println("FIELD-ANNOTATION-CONTROL ${classDef.type} ${field.name} ${annotation.type} ${element.name}")
    }
}
