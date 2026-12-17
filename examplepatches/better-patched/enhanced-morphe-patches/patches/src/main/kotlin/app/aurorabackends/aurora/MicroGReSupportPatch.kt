package app.aurorabackends.aurora

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private val hasSupportedMicroGVariantFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        "com.google.android.gms",
        "android.permission.FAKE_PACKAGE_SIGNATURE",
        "Failed to check origin for com.google.android.gms",
    ),
)

private val systemGoogleAccountEmailsFingerprint = Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
    strings = listOf(
        "com.google",
        "Failed to enumerate system Google accounts",
    ),
)

private val requestAuthTokenFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf(
        "com.google",
        "overridePackage",
        "overrideCertificate",
        "oauth2:https://www.googleapis.com/auth/googleplay",
        "Failed to fetch auth token",
    ),
)

private val navDisplayMicroGUninstalledFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("com.google.android.gms"),
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/aurora/store/compose/navigation/") &&
            method.parameterTypes.size == 2
    },
)

private val microGReResourcePatch = resourcePatch(
    name = "MicroG-RE & GmsCore manifest queries",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AURORA)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifestRoot = document.documentElement
            val application = document.getElementsByTagName("application").item(0) as Element

            fun element(tag: String, attributes: Map<String, String> = emptyMap()) =
                document.createElement(tag).apply {
                    attributes.forEach { (name, value) -> setAttributeNS(ANDROID_NS, name, value) }
                }

            fun hasNode(tag: String, attrName: String, attrValue: String): Boolean {
                val list = document.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val el = list.item(i) as? Element ?: continue
                    if (el.getAttributeNS(ANDROID_NS, attrName) == attrValue ||
                        el.getAttribute("android:$attrName") == attrValue
                    ) {
                        return true
                    }
                }
                return false
            }

            fun getOrCreateQueries(doc: Document): Element {
                val existing = doc.getElementsByTagName("queries")
                return if (existing.length > 0) {
                    existing.item(0) as Element
                } else {
                    doc.createElement("queries").also { manifestRoot.insertBefore(it, application) }
                }
            }

            val queriesEl = getOrCreateQueries(document)
            listOf(
                "com.google.android.gms",
                "app.revanced.android.gms",
                "app.morphe.android.gms",
                "com.mgoogle.android.gms",
                "org.microg.gms",
            ).forEach { pkg ->
                if (!hasNode("package", "name", pkg)) {
                    queriesEl.appendChild(element("package", mapOf("android:name" to pkg)))
                }
            }
            if (!hasNode("action", "name", "android.accounts.AccountAuthenticator")) {
                queriesEl.appendChild(
                    document.createElement("intent").apply {
                        appendChild(
                            element("action", mapOf("android:name" to "android.accounts.AccountAuthenticator")),
                        )
                    },
                )
            }
            if (!hasNode("activity", "name", "app.aurorabackends.aurora.MicroGRePickerActivity")) {
                application.appendChild(
                    element(
                        "activity",
                        mapOf(
                            "android:name" to "app.aurorabackends.aurora.MicroGRePickerActivity",
                            "android:excludeFromRecents" to "true",
                            "android:exported" to "false",
                            "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        ),
                    ),
                )
            }
        }
    }
}

@Suppress("unused")
val microGReSupportPatch = bytecodePatch(
    name = "MicroG-RE & GmsCore support",
    description = "Allows signing in via Morphe MicroG-RE & GmsCore with a native MicroG-RE account picker alongside vanilla microG.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AURORA)
    dependsOn(microGReResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        ensureBridgeInitInAuroraApp()

        // 1. PackageUtil.hasSupportedMicroGVariant(Context) -> AuroraBridge.hasSupportedMicroGVariant(Context)
        hasSupportedMicroGVariantFingerprint.method.apply {
            if (!hasBridgeHook(this)) {
                val impl = requireNotNull(implementation)
                require(impl.registerCount - parameterTypes.size >= 1) {
                    "Expected at least 1 local register in hasSupportedMicroGVariant"
                }
                addInstructions(
                    0,
                    """
                        invoke-static/range {p0 .. p0}, $BRIDGE_CLASS->hasSupportedMicroGVariant(Landroid/content/Context;)Z
                        move-result v0
                        return v0
                    """.trimIndent(),
                )
            }
        }

        // 2. GoogleAccountTokenProvider.systemGoogleAccountEmails() -> query all supported microG/MicroG-RE types
        systemGoogleAccountEmailsFingerprint.method.apply {
            if (!hasBridgeHook(this)) {
                val idx = instructions.indexOfFirst { insn ->
                    val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    mr?.definingClass == "Landroid/accounts/AccountManager;" && mr.name == "getAccountsByType"
                }
                require(idx >= 0) { "AccountManager.getAccountsByType not found in systemGoogleAccountEmails" }
                val getAcctsInsn = instructions[idx]
                val amReg = argRegister(getAcctsInsn, 0)
                val typeReg = argRegister(getAcctsInsn, 1)
                require(amReg < 16 && typeReg < 16) {
                    "Expected low registers for getAccountsByType hook, got v$amReg, v$typeReg"
                }
                replaceInstruction(
                    idx,
                    "invoke-static {v$amReg, v$typeReg}, " +
                        "$BRIDGE_CLASS->getMicroGAccounts(Landroid/accounts/AccountManager;Ljava/lang/String;)[Landroid/accounts/Account;",
                )
            }
        }

        // 3. GoogleAccountTokenProvider.requestAuthToken(...) -> resolve owning accountType for invalidateAuthToken & Account.<init>
        requestAuthTokenFingerprint.method.apply {
            if (!hasBridgeHook(this)) {
                val insns = instructions
                val invTokenIdx = insns.indexOfFirst { insn ->
                    val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    mr?.definingClass == "Landroid/accounts/AccountManager;" && mr.name == "invalidateAuthToken"
                }
                require(invTokenIdx >= 0) { "AccountManager.invalidateAuthToken not found in requestAuthToken" }

                val newAccIdx = insns.indexOfFirst { insn ->
                    val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    mr?.definingClass == "Landroid/accounts/Account;" &&
                        mr.name == "<init>" &&
                        mr.parameterTypes.size == 2
                }
                require(newAccIdx > invTokenIdx) { "Account.<init> not found after invalidateAuthToken" }

                val invInsn = insns[invTokenIdx]
                val accInsn = insns[newAccIdx]
                val amReg = argRegister(invInsn, 0)
                val typeReg = argRegister(invInsn, 1)
                val emailReg = argRegister(accInsn, 1)
                val accTypeReg = argRegister(accInsn, 2)
                require(typeReg == accTypeReg) {
                    "Account type register mismatch between invalidateAuthToken (v$typeReg) and Account.<init> (v$accTypeReg)"
                }
                require(amReg < 16 && emailReg < 16) {
                    "Expected low registers for resolveAccountType, got v$amReg, v$emailReg"
                }

                val typeConstIdx = (invTokenIdx - 1 downTo 0).firstOrNull { idx ->
                    val insn = insns[idx]
                    val sr = (insn as? ReferenceInstruction)?.reference as? StringReference
                    insn.opcode == Opcode.CONST_STRING &&
                        sr?.string == "com.google" &&
                        (insn as? OneRegisterInstruction)?.registerA == typeReg
                } ?: error("const-string \"com.google\" for v$typeReg not found before invalidateAuthToken")

                addInstructions(
                    typeConstIdx + 1,
                    """
                        invoke-static {v$amReg, v$emailReg}, $BRIDGE_CLASS->resolveAccountType(Landroid/accounts/AccountManager;Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$typeReg
                    """.trimIndent(),
                )
            }
        }

        // 4. NavDisplay InstallerEvent.Uninstalled -> treat MicroG-RE package removals consistently
        navDisplayMicroGUninstalledFingerprint.method.apply {
            if (!hasBridgeHook(this)) {
                val insns = instructions
                val strIdx = insns.indexOfFirst { insn ->
                    val sr = (insn as? ReferenceInstruction)?.reference as? StringReference
                    sr?.string == "com.google.android.gms"
                }
                require(strIdx >= 0 && strIdx + 1 < insns.size) {
                    "Could not find GMS package check in NavDisplay"
                }
                val eqInsn = insns[strIdx + 1]
                val eqRef = (eqInsn as? ReferenceInstruction)?.reference as? MethodReference
                require(
                    eqRef != null &&
                        eqRef.parameterTypes.size == 2 &&
                        eqRef.returnType == "Z",
                ) { "Expected string equality check after GMS constant in NavDisplay" }
                val strReg = (insns[strIdx] as OneRegisterInstruction).registerA
                val r0 = argRegister(eqInsn, 0)
                val r1 = argRegister(eqInsn, 1)
                val pkgReg = if (r0 == strReg) r1 else r0
                replaceInstruction(
                    strIdx + 1,
                    "invoke-static/range {v$pkgReg .. v$pkgReg}, $BRIDGE_CLASS->isMicroGPackage(Ljava/lang/String;)Z",
                )
            }
        }

        // 5. AccountManager.newChooseAccountIntent callers (SplashScreen + AccountsScreen)
        //    and authAccount chooser callbacks (to remember exact chosen accountType).
        var chooseAccountHooks = 0
        var chosenResultHooks = 0

        val candidateClasses = (classDefByStrings("com.google") + classDefByStrings("authAccount"))
            .distinctBy { it.type }
        for (classDef in candidateClasses) {
            if (classDef.type.startsWith("Lapp/aurorabackends/")) continue

            for (method in classDef.methods) {
                val impl = method.implementation ?: continue
                val insns = impl.instructions.toList()

                val chooseIndices = insns.indices.filter { idx ->
                    val mr = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                    mr?.definingClass == "Landroid/accounts/AccountManager;" &&
                        mr.name == "newChooseAccountIntent"
                }
                val authExtraIndices = insns.indices.filter { idx ->
                    val mr = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                    if (mr?.definingClass != "Landroid/content/Intent;" ||
                        mr.name != "getStringExtra" ||
                        idx == 0
                    ) {
                        false
                    } else {
                        val keyReg = argRegister(insns[idx], 1)
                        val prev = insns[idx - 1]
                        val prevStr = (prev as? ReferenceInstruction)?.reference as? StringReference
                        prevStr?.string == "authAccount" &&
                            (prev as? OneRegisterInstruction)?.registerA == keyReg
                    }
                }

                if (chooseIndices.isEmpty() && authExtraIndices.isEmpty()) continue

                val mutableMethod = mutableClassDefBy(classDef.type).methods.first {
                    it.name == method.name &&
                        it.parameterTypes == method.parameterTypes &&
                        it.returnType == method.returnType
                }
                if (hasBridgeHook(mutableMethod)) {
                    chooseAccountHooks += chooseIndices.size
                    chosenResultHooks += authExtraIndices.size
                    continue
                }

                // Patch in descending index order so earlier indices stay valid.
                val edits = mutableListOf<Pair<Int, String>>()
                for (idx in chooseIndices) {
                    require(idx + 1 < insns.size && insns[idx + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
                        "Expected move-result-object after newChooseAccountIntent in ${classDef.type}->${method.name}"
                    }
                    val intentReg = (insns[idx + 1] as OneRegisterInstruction).registerA
                    edits += (idx + 2) to """
                        invoke-static/range {v$intentReg .. v$intentReg}, $BRIDGE_CLASS->wrapChooseAccountIntent(Landroid/content/Intent;)Landroid/content/Intent;
                        move-result-object v$intentReg
                    """.trimIndent()
                    val typesReg = argRegister(insns[idx], 2)
                    edits += idx to """
                        invoke-static/range {v$typesReg .. v$typesReg}, $BRIDGE_CLASS->getAllowableMicroGAccountTypes([Ljava/lang/String;)[Ljava/lang/String;
                        move-result-object v$typesReg
                    """.trimIndent()
                    chooseAccountHooks++
                }
                for (idx in authExtraIndices) {
                    val intentReg = argRegister(insns[idx], 0)
                    edits += idx to "invoke-static/range {v$intentReg .. v$intentReg}, $BRIDGE_CLASS->recordChosenAccount(Landroid/content/Intent;)V"
                    chosenResultHooks++
                }

                edits.sortedByDescending { it.first }.forEach { (idx, smali) ->
                    mutableMethod.addInstructions(idx, smali)
                }
            }
        }

        require(chooseAccountHooks >= 2) {
            "Expected at least 2 AccountManager.newChooseAccountIntent call sites, hooked $chooseAccountHooks"
        }
        require(chosenResultHooks >= 2) {
            "Expected at least 2 chooser authAccount result sites, hooked $chosenResultHooks"
        }
    }
}
