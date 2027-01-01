package app.hushmessenger.patches.coexist

import app.hushmessenger.patches.stockApksByProfile
import app.hushmessenger.patches.controls.fixtureClass
import app.hushmessenger.patches.controls.fixtureMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import app.hushmessenger.patches.StockFixtureCache

class RestoreTrustShapesTest {
    private val originalSigners = "Lapp/hushmessenger/extension/MessengerSignature;->" +
        "originalSigners(Landroid/content/pm/PackageInfo;)Ljava/util/List;"

    private fun signersMethod(registers: Int, flags: Int = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value): MutableMethod = MutableMethod(
        ImmutableMethod(
            "Lfixture/Trust;",
            "signers",
            emptyList(),
            "Lfixture/Signers;",
            flags,
            null,
            null,
            ImmutableMethodImplementation(registers, emptyList(), null, null),
        ),
    ).apply { addInstructionsWithLabels(0, "const/4 v0, 0x0\nreturn-object v0") }

    private fun MutableMethod.body(): List<Instruction> = implementation!!.instructions.toList()

    private fun MutableMethod.target(index: Int): Int {
        val body = body()
        var address = 0
        val addresses = body.map { instruction -> address.also { address += instruction.codeUnits } }
        return addresses.indexOf(addresses[index] + (body[index] as OffsetInstruction).codeOffset)
    }

    private val Instruction.reference get() = (this as ReferenceInstruction).reference

    @Test
    fun `the answer is read through a copy of this and Messenger's path is kept`() {
        val method = signersMethod(6)
        method.answerOriginalSigners("packageInfo", "Lfixture/Signers;")
        val body = method.body()

        assertEquals(Opcode.MOVE_OBJECT_FROM16, body[0].opcode)
        assertEquals(0, (body[0] as TwoRegisterInstruction).registerA)
        assertEquals(5, (body[0] as TwoRegisterInstruction).registerB, "this")
        assertEquals(Opcode.IGET_OBJECT, body[1].opcode)
        assertEquals(0, (body[1] as TwoRegisterInstruction).registerB)
        assertEquals("packageInfo", (body[1].reference as FieldReference).name)
        assertEquals(originalSigners, (body[2].reference as MethodReference).toString())
        assertEquals(Opcode.IF_EQZ, body[4].opcode)
        assertEquals(9, method.target(4), "null runs Messenger's own code")
        assertEquals(Opcode.RETURN_OBJECT, body[8].opcode)
        assertEquals(Opcode.CONST_4, body[9].opcode)
    }

    @Test
    fun `a method whose this sits above v15 still gets the answer`() {
        val method = signersMethod(20)
        method.answerOriginalSigners("packageInfo", "Lfixture/Signers;")
        val body = method.body()
        assertEquals(Opcode.MOVE_OBJECT_FROM16, body[0].opcode)
        assertEquals(19, (body[0] as TwoRegisterInstruction).registerB)
        assertEquals(Opcode.IGET_OBJECT, body[1].opcode)
        assertEquals(0, (body[1] as TwoRegisterInstruction).registerB)
    }

    @Test
    fun `a method with fewer than three locals stops the patch`() {
        for (registers in 1..3) {
            assertThrows(PatchException::class.java, { signersMethod(registers).answerOriginalSigners("packageInfo", "Lfixture/Signers;") },
                "$registers registers")
        }
    }

    @Test
    fun `a static method has no this to read the field from and stops the patch`() {
        val method = signersMethod(6, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        val before = method.body()
        val failure = assertThrows(PatchException::class.java) { method.answerOriginalSigners("packageInfo", "Lfixture/Signers;") }
        assertEquals(true, failure.message.orEmpty().contains("is static"))
        assertEquals(before, method.body())
    }

    /** FBNS's package check as Messenger writes it, cut down: the package in v0, its signers read into v2. */
    private fun fbnsCheck(read: String = "iget-object v2, v0, $SIGNATURES", jump: String = "") = fixtureMethod(
        "LX/09z;->A00(Landroid/content/Context;LX/0CQ;)V",
        """
            $jump
            iget-object v0, v8, LX/0CQ;->A01:$PACKAGE
            $read
            :after_read
            if-eqz v2, :done
            array-length v1, v2
            const-string v1, "PackageInfoUtil"
            const-string v1, "Failed to create SHA-256 hash"
            :done
            return-void
        """.trimIndent(),
        registers = 9,
        flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    )

    /** The call and its result sit right after the read, and nothing stock moves or changes. */
    private fun assertRouted(before: List<Instruction>, after: List<Instruction>, label: String) {
        val readAt = before.indexOfFirst { it.isSignaturesRead() }
        val read = before[readAt] as TwoRegisterInstruction
        assertEquals(before.size + 2, after.size, label)
        assertEquals(before, after.filterIndexed { i, _ -> i != readAt + 1 && i != readAt + 2 }, label)
        val call = after[readAt + 1] as FiveRegisterInstruction
        assertEquals(Opcode.INVOKE_STATIC, call.opcode, label)
        assertEquals(FBNS_SIGNERS, (call as ReferenceInstruction).reference.toString(), label)
        assertEquals(listOf(2, read.registerB, read.registerA), listOf(call.registerCount, call.registerC, call.registerD), label)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, after[readAt + 2].opcode, label)
        assertEquals(read.registerA, (after[readAt + 2] as OneRegisterInstruction).registerA, label)
    }

    private fun Instruction.isSignaturesRead() = opcode == Opcode.IGET_OBJECT &&
        (reference as FieldReference).let { it.definingClass == PACKAGE && it.name == "signatures" }

    @Test
    fun `fbns hashes the signers the extension answers`() {
        val method = fbnsCheck()
        val before = method.body()
        method.routeFbnsSigners()
        assertRouted(before, method.body(), "fixture")
    }

    @Test
    fun `an fbns check the call can't be placed in stops the patch before any edit`() {
        val cases = mapOf(
            "found 2" to fbnsCheck(read = "iget-object v2, v0, $SIGNATURES\niget-object v2, v0, $SIGNATURES"),
            "found 0" to fbnsCheck(read = "const/4 v2, 0x0"),
            "can't name" to fbnsCheck(read = "iget-object v0, v0, $SIGNATURES"),
            "jumps past" to fbnsCheck(jump = "if-eqz v3, :after_read"),
        )
        for ((message, method) in cases) {
            val before = method.body()
            val failure = assertThrows(PatchException::class.java) { method.routeFbnsSigners() }
            assertEquals(true, failure.message.orEmpty().contains(message), "$message: ${failure.message}")
            assertEquals(before, method.body(), message)
        }
    }

    @Test
    fun `an fbns check that refuses leaves the signers method as Messenger wrote it`() {
        val signers = signersMethod(6)
        val fbns = fbnsCheck(read = "iget-object v2, v0, $SIGNATURES\niget-object v2, v0, $SIGNATURES")
        val before = signers.body()
        val fbnsBefore = fbns.body()
        val failure = assertThrows(PatchException::class.java) { signers.restoreSigners("packageInfo", "Lfixture/Signers;", fbns) }
        assertEquals(true, failure.message.orEmpty().contains("found 2"), failure.message)
        assertEquals(before, signers.body())
        assertEquals(fbnsBefore, fbns.body())
    }

    @Test
    fun `a signers method that refuses leaves fbns as Messenger wrote it`() {
        val signers = signersMethod(6, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        val fbns = fbnsCheck()
        val fbnsBefore = fbns.body()
        assertThrows(PatchException::class.java) { signers.restoreSigners("packageInfo", "Lfixture/Signers;", fbns) }
        assertEquals(fbnsBefore, fbns.body())
    }

    @Test
    fun `both signer edits land together`() {
        val signers = signersMethod(6)
        val fbns = fbnsCheck()
        val fbnsBefore = fbns.body()
        signers.restoreSigners("packageInfo", "Lfixture/Signers;", fbns)
        assertEquals(originalSigners, (signers.body()[2].reference as MethodReference).toString())
        assertRouted(fbnsBefore, fbns.body(), "together")
    }

    @Test
    fun `the fbns mirror wants the read before both strings`() {
        assertEquals(true, fbnsCheck().isFbnsPackageCheck())
        val tagFirst = fixtureMethod(
            "LX/09z;->A01(Landroid/content/pm/PackageInfo;)V",
            """
                const-string v1, "PackageInfoUtil"
                iget-object v0, p0, $SIGNATURES
                const-string v1, "Failed to create SHA-256 hash"
                return-void
            """.trimIndent(),
            registers = 3,
            flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        )
        assertEquals(false, tagFirst.isFbnsPackageCheck())
    }

    /**
     * Mirrors [FbnsPackageCheckFingerprint], whose filters match in order: a void method that reads
     * PackageInfo.signatures, then names "PackageInfoUtil", then "Failed to create SHA-256 hash".
     */
    private fun Method.isFbnsPackageCheck(): Boolean {
        if (returnType != "V") return false
        val code = implementation?.instructions?.toList() ?: return false
        fun at(index: Int) = ((code[index] as? ReferenceInstruction)?.reference as? StringReference)?.string
        val read = code.indexOfFirst { it.isSignaturesRead() }.takeIf { it >= 0 } ?: return false
        val tag = (read + 1 until code.size).firstOrNull { at(it) == "PackageInfoUtil" } ?: return false
        return (tag + 1 until code.size).any { at(it) == "Failed to create SHA-256 hash" }
    }

    /**
     * Threads' link launcher as Messenger writes it, cut down: the link's intent in v1, the family launcher in v0,
     * and the catch block after the return reusing v1 for its log message.
     */
    private fun threadsLauncher(
        pkg: String = "const-string v2, \"com.instagram.barcelona\"",
        build: String = "invoke-static {p2}, $INTENT_FROM_LINK\nmove-result-object v1",
        before: String = "",
        launch: String = "invoke-virtual {v0, p1, v1}, $FAMILY_LAUNCH",
        after: String = "",
        tail: String = "",
    ) = fixtureMethod(
        "LX/Kbf;->A00(Landroid/content/Context;Landroid/net/Uri;)V",
        """
            $pkg
            $build
            invoke-virtual {v1, v2}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
            $before
            iget-object v0, p0, LX/Kbf;->A01:LX/0LY;
            invoke-interface {v0}, LX/0LY;->get()Ljava/lang/Object;
            move-result-object v0
            check-cast v0, LX/0Ho;
            :launch
            $launch
            $after
            :done
            return-void
            const-string v1, "ThreadsLinkLauncher"
            $tail
            return-void
        """.trimIndent(),
        registers = 7,
        flags = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
    )

    @Test
    fun `a link launcher's dropped answer reaches the extension and nothing stock moves`() {
        val method = threadsLauncher()
        val before = method.body()
        val site = method.linkLaunchSites("Threads").single()
        method.reportLinkLaunches(listOf(site))
        val after = method.body()
        assertEquals(before.size + 2, after.size)
        assertEquals(before, after.filterIndexed { i, _ -> i != site.index + 1 && i != site.index + 2 })
        assertEquals(Opcode.MOVE_RESULT, after[site.index + 1].opcode)
        assertEquals(0, (after[site.index + 1] as OneRegisterInstruction).registerA, "the launcher register takes the answer")
        val call = after[site.index + 2] as FiveRegisterInstruction
        assertEquals(Opcode.INVOKE_STATIC, call.opcode)
        assertEquals(FAMILY_LINK_LAUNCHED, (call as ReferenceInstruction).reference.toString())
        assertEquals(listOf(3, 0, 5, 1), listOf(call.registerCount, call.registerC, call.registerD, call.registerE))
        assertEquals(Opcode.RETURN_VOID, after[site.index + 3].opcode)
    }

    /**
     * Instagram's link launcher since 584, cut down: an installed Instagram gets the link's intent with its
     * package set through one launcher, and without one the intent goes through another. Both drop the answer.
     */
    private fun instagramLauncher(second: String = "invoke-virtual {v0, p1, v1}, $FAMILY_LAUNCH") = fixtureMethod(
        "LX/KUx;->A00(Landroid/content/Context;Landroid/net/Uri;)V",
        """
            const-string v0, "com.instagram.android"
            invoke-static {p2}, $INTENT_FROM_LINK
            move-result-object v1
            if-eqz v0, :none
            invoke-virtual {v1, v0}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
            iget-object v0, p0, LX/KUx;->A01:LX/0Ho;
            invoke-virtual {v0, p1, v1}, $FAMILY_LAUNCH
            return-void
            :none
            iget-object v0, p0, LX/KUx;->A01:LX/0Ho;
            $second
            return-void
            const-string v0, "InstagramLinkLauncher"
            return-void
        """.trimIndent(),
        registers = 7,
        flags = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
    )

    @Test
    fun `both of a link launcher's launches reach the extension`() {
        val method = instagramLauncher()
        val before = method.body()
        val sites = method.linkLaunchSites("Instagram")
        assertEquals(2, sites.size)
        method.reportLinkLaunches(sites)
        val after = method.body()
        assertEquals(before.size + 4, after.size)
        val calls = after.withIndex().filter { (it.value as? ReferenceInstruction)?.reference?.toString() == FAMILY_LINK_LAUNCHED }
        assertEquals(2, calls.size)
        for ((i, call) in calls) {
            assertEquals(FAMILY_LAUNCH, (after[i - 2] as ReferenceInstruction).reference.toString(), "each call follows a launch")
            assertEquals(Opcode.MOVE_RESULT, after[i - 1].opcode)
            assertEquals(listOf(3, 0, 5, 1), (call as FiveRegisterInstruction).let { listOf(it.registerCount, it.registerC, it.registerD, it.registerE) })
            assertEquals(Opcode.RETURN_VOID, after[i + 1].opcode)
        }
        assertEquals(before, after.filterIndexed { i, _ -> calls.none { (c, _) -> i == c || i == c - 1 } })
    }

    @Test
    fun `a link launcher the call can't be placed in stops the patch before any edit`() {
        val cases = listOf(
            "uses its launch's answer" to threadsLauncher(after = "move-result v0"),
            "uses its launch's answer" to threadsLauncher(before = "invoke-virtual {v0, p1, v1}, $FAMILY_LAUNCH"),
            "other than its own" to instagramLauncher(second = "invoke-virtual {v0, v2, v1}, $FAMILY_LAUNCH"),
            "has no launches" to threadsLauncher(launch = "invoke-virtual {v0, p1, v1}, LX/0RU;->A0B(Landroid/content/Context;Landroid/content/Intent;)V"),
            "jumps to the return" to threadsLauncher(before = "if-eqz v2, :done"),
            "other than its own" to threadsLauncher(launch = "invoke-virtual {v0, v2, v1}, $FAMILY_LAUNCH"),
            "can't name" to threadsLauncher(launch = "invoke-virtual {v0, p1, v0}, $FAMILY_LAUNCH"),
            "builds 0 intents" to threadsLauncher(build = "new-instance v1, Landroid/content/Intent;"),
            "other than the one it built" to threadsLauncher(build = "invoke-static {p2}, $INTENT_FROM_LINK\nmove-result-object v3"),
            "writes its intent's register again before its launch" to threadsLauncher(before = "const/4 v1, 0x0"),
            // A wide write to v0 takes v1 as its high half.
            "writes its intent's register again before its launch" to threadsLauncher(before = "const-wide/16 v0, 0x0"),
            "jumps back to its launch from after it" to threadsLauncher(tail = "goto :launch"),
            "launches an intent other than the one it built" to threadsLauncher(
                build = "const/4 v1, 0x0",
                tail = "invoke-static {p2}, $INTENT_FROM_LINK\nmove-result-object v1",
            ),
            "is static" to fixtureMethod("LX/Kbf;->A00(Landroid/content/Context;Landroid/net/Uri;)V", "return-void",
                registers = 7, flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
        )
        for ((message, method) in cases) {
            val before = method.body()
            val failure = assertThrows(PatchException::class.java) { method.linkLaunchSites("Threads") }
            assertEquals(true, failure.message.orEmpty().contains(message), "$message: ${failure.message}")
            assertEquals(before, method.body(), message)
        }
    }

    @Test
    fun `a link launcher's package has to load before its tag`() {
        val method = threadsLauncher()
        method.requireLinkPackage("Threads", "com.instagram.barcelona", THREADS_LINK_TAG)
        assertEquals(1, method.linkLaunchSites("Threads").size)
        val cases = listOf(
            "another app's package" to threadsLauncher(pkg = "const-string v2, \"com.instagram.android\""),
            "no package" to threadsLauncher(pkg = ""),
            "the package after the tag" to threadsLauncher(pkg = "", tail = "const-string v2, \"com.instagram.barcelona\""),
        )
        for ((case, method) in cases) {
            val before = method.body()
            val failure = assertThrows(PatchException::class.java, { method.requireLinkPackage("Threads", "com.instagram.barcelona", THREADS_LINK_TAG) }, case)
            assertEquals(true, failure.message.orEmpty().contains("doesn't load com.instagram.barcelona"), case)
            assertEquals(before, method.body(), case)
        }
    }

    /** 586 armv7's string pool, cut down to the two family apps' packages under 0xc6 and 0xc7. */
    private val linkPool = "LX/000;->A00(I)Ljava/lang/String;"
    private val linkPoolClass = fixtureClass("LX/000;", listOf(fixtureMethod(linkPool, """
        packed-switch p0, :keys
        const-string v0, ""
        return-object v0
        :android
        const-string v0, "com.instagram.android"
        return-object v0
        :barcelona
        const-string v0, "com.instagram.barcelona"
        return-object v0
        :keys
        .packed-switch 0xc6
            :android
            :barcelona
        .end packed-switch
    """.trimIndent(), 1, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)))
    private val pools = { type: String -> linkPoolClass.takeIf { it.type == type } }

    private fun pooled(key: String, register: String = "v2") = "const/16 $register, $key\ninvoke-static {v2}, $linkPool\nmove-result-object v2"

    @Test
    fun `a link launcher's package can come from a string pool by a constant key`() {
        // 586's armv7 Threads launcher asks the pool for its package instead of loading the literal.
        val method = threadsLauncher(pkg = pooled("0xc7"))
        method.requireLinkPackage("Threads", "com.instagram.barcelona", THREADS_LINK_TAG, pools)
        assertEquals(1, method.linkLaunchSites("Threads").size)
        val cases = listOf(
            "the pool unread" to (threadsLauncher(pkg = pooled("0xc7")) to { _: String -> null }),
            "another app's key" to (threadsLauncher(pkg = pooled("0xc6")) to pools),
            "a key the pool lacks" to (threadsLauncher(pkg = pooled("0xc8")) to pools),
            "a key in another register" to (threadsLauncher(pkg = pooled("0xc7", register = "v3")) to pools),
            "a way into the lookup" to (threadsLauncher(pkg = pooled("0xc7").replace("invoke-static", ":lookup\ninvoke-static"),
                tail = "goto :lookup") to pools),
        )
        for ((case, shape) in cases) {
            val (launcher, resolver) = shape
            val before = launcher.body()
            val failure = assertThrows(PatchException::class.java, { launcher.requireLinkPackage("Threads", "com.instagram.barcelona", THREADS_LINK_TAG, resolver) }, case)
            assertEquals(true, failure.message.orEmpty().contains("doesn't load com.instagram.barcelona"), case)
            assertEquals(before, launcher.body(), case)
        }
    }

    /** Mirrors the link launcher fingerprints: `(Context, Uri)V` with the app's log tag. */
    private fun Method.isLinkLauncher(tag: String): Boolean =
        returnType == "V" && parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Landroid/net/Uri;") &&
            implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == tag } == true

    @Tag("native")
    @Test
    fun `every supported build reports both link launchers`() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString()
            val classes = StockFixtureCache.classes(apk)
            val methods = classes.flatMap { it.methods }
            val byType = classes.associateBy { it.type }
            for ((app, tag) in listOf("com.instagram.barcelona" to THREADS_LINK_TAG, "com.instagram.android" to INSTAGRAM_LINK_TAG)) {
                val launchers = methods.filter { it.isLinkLauncher(tag) }
                assertEquals(1, launchers.size, "$code $tag")
                launchers.single().requireLinkPackage(tag, app, tag) { byType[it] }
                val method = MutableMethod(launchers.single())
                val before = method.body()
                val sites = method.linkLaunchSites(tag)
                method.reportLinkLaunches(sites)
                val after = method.body()
                val calls = after.indices.filter { (after[it] as? ReferenceInstruction)?.reference?.toString() == FAMILY_LINK_LAUNCHED }
                assertEquals(sites.size, calls.size, "$code $tag")
                assertEquals(before, after.filterIndexed { i, _ -> calls.none { c -> i == c || i == c - 1 } }, "$code $tag")
            }
        }
    }

    @Tag("native")
    @Test
    fun `every supported build routes its one fbns check`() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString()
            val checks = StockFixtureCache.classes(apk)
                .flatMap { it.methods }.filter { it.isFbnsPackageCheck() }
            assertEquals(1, checks.size, code)
            val method = MutableMethod(checks.single())
            val before = method.body()
            method.routeFbnsSigners()
            assertRouted(before, method.body(), code)
        }
    }

    /** The sign-in read as 591 writes it, cut down: its own app in v1, the app it asks in v0, then the signature check. */
    private fun signInRead(jump: String = "", back: String = "") = fixtureMethod(
        "LX/7Ti;->A03(Landroid/content/ContentResolver;Landroid/content/Context;$SSO_SOURCE)Ljava/util/ArrayList;",
        """
            iget-object v8, p2, $SSO_SOURCE->A03:Ljava/lang/String;
            invoke-virtual {p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
            move-result-object v0
            invoke-static {p1, v0}, $APP_LOOKUP
            move-result-object v1
            invoke-static {p1, v8}, $APP_LOOKUP
            move-result-object v0
            $jump
            const-string v7, "UnifiedSsoLoginUtil"
            if-nez v1, :mine
            const-string v0, "No appinfo found for the current application."
            :none
            new-instance v6, Ljava/util/ArrayList;
            invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V
            return-object v6
            :mine
            if-eqz v0, :none
            $back
            const-string v2, "FirstPartyUserValuesProvider"
            goto :none
        """.trimIndent(),
        registers = 12,
        flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    )

    // D26 on the S22: each facebook.com link sent or tapped started Meta's Facebook Lite to ask it for a sign-in, which it
    // refuses a re-signed Messenger, and Lite crashed on the way. The app it asks now goes through the extension.
    @Test
    fun `the app the sign-in read asks goes through the extension and nothing stock moves`() {
        val method = signInRead()
        val before = method.body()
        method.skipRefusingSignInApps(method.signInAppLookup())
        val after = method.body()
        val call = after.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == SIGN_IN_APP }
        assertEquals(7, call)
        // The lookup's own Context (p1, v10) and the app it found (v0).
        assertEquals(listOf(10, 0), (after[call] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
        assertEquals(Opcode.MOVE_RESULT_OBJECT, after[call + 1].opcode)
        assertEquals(0, (after[call + 1] as OneRegisterInstruction).registerA)
        assertEquals(before, after.filterIndexed { i, _ -> i != call && i != call + 1 })
    }

    @Test
    fun `a sign-in read whose lookup is jumped past stops the patch before any edit`() {
        val method = signInRead(jump = ":again", back = "if-nez v2, :again")
        val before = method.body()
        assertThrows(PatchException::class.java) { method.signInAppLookup() }
        assertEquals(before, method.body())
    }

    @Tag("native")
    @Test
    fun `every supported build sends the app its sign-in read asks through the extension`() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString()
            val reads = StockFixtureCache.classes(apk).flatMap { it.methods }.filter {
                it.returnType == "Ljava/util/ArrayList;" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/ContentResolver;", "Landroid/content/Context;", SSO_SOURCE) &&
                    it.implementation?.instructions?.any { i -> ((i as? ReferenceInstruction)?.reference as? StringReference)?.string == "FirstPartyUserValuesProvider" } == true
            }
            assertEquals(1, reads.size, code)
            val method = MutableMethod(reads.single())
            val before = method.body()
            method.skipRefusingSignInApps(method.signInAppLookup())
            val after = method.body()
            val call = after.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == SIGN_IN_APP }
            assertEquals(before, after.filterIndexed { i, _ -> i != call && i != call + 1 }, code)
        }
    }

    private companion object {
        const val APP_LOOKUP = "LX/7Ti;->A00(Landroid/content/Context;Ljava/lang/String;)Landroid/content/pm/ApplicationInfo;"
        const val PACKAGE = "Landroid/content/pm/PackageInfo;"
        const val SIGNATURES = "$PACKAGE->signatures:[Landroid/content/pm/Signature;"
        const val INTENT_FROM_LINK = "LX/6kf;->A0F(Landroid/net/Uri;)Landroid/content/Intent;"
        const val FAMILY_LAUNCH = "LX/0RU;->A0A(Landroid/content/Context;Landroid/content/Intent;)Z"
    }
}
