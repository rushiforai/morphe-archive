package app.morphe.patches.antigravity

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import java.util.concurrent.ConcurrentHashMap

private const val original = "com.google.android.apps.antigravity"
private const val originalSha1 = "23508e20330e66922857b7be3ad8a227a147ff11"
private const val originalSha256 = "618fbe3ba053b7bc58d8b0e9899af7074af6f8a4005b4980d91d8ea842813215"
private const val clone = "$original.morphe"
private const val morphe = "app.morphe"
private const val legacy = "app.revanced"
internal const val extensionPrefix = "Lapp/antigravitypatch/"
private const val pushPermission = "com.google.android.c2dm.permission.SEND"
private const val phenotypePermission = "com.google.android.gms.permission.PHENOTYPE_UPDATE_BROADCAST"
private const val pushAction = "com.google.android.c2dm.intent.RECEIVE"
private const val phenotypeAction = "com.google.android.gms.phenotype.UPDATE"
private const val version = "2026.12.18.1048586977"
// 新しい Morphe Manager のアプリカード表示・公式 APK 署名確認・形式案内に使う互換情報。
private val target = Compatibility(
    packageName = original,
    name = "Antigravity",
    description = "Run Antigravity with Morphe MicroG on Android 13 and later.",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x3087FB,
    signatures = setOf(originalSha256),
    targets = listOf(AppTarget(version = version, minSdk = 33)),
    formFactor = FormFactor.MOBILE
)

private val authorities = listOf(
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.settings"
)

private fun microgName(name: String, vendor: String) = vendor + name.removePrefix("com.google")

private val manifestRedirects = setOf(
    "com.google.android.gms",
    "com.google",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
    "com.google.android.c2dm.permission.RECEIVE",
    pushPermission, pushAction, phenotypePermission, phenotypeAction
)

// GetToken のコンポーネント名と auth.service.START は元の名前のまま使う。
private val serviceRedirects = manifestRedirects + authorities + setOf(
    "com.google.android.googleapps.permission.GOOGLE_AUTH",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
    "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.clearcut.service.START",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT_USERTILE",
    "com.google.android.gms.auth.GOOGLE_SIGN_IN"
)

private data class ManifestNames(
    val redirects: Map<String, String>,
    val applicationType: String,
    val receiverClasses: Map<String, String>
)

// パッチ間で GC が走っても、バイトコード側が取り出すまで作業ディレクトリごとに名前を保持する。
private val manifestNames = ConcurrentHashMap<String, ManifestNames>()

@Suppress("DEPRECATION")
private val manifest = rawResourcePatch {
    execute { manifestNames[fileWorkspace.canonicalPath] = patchManifest() }
}

// 相対名は元のパッケージで解決し、クローンでも同じクラスを参照する。
private fun ManifestElement.componentName(): String {
    val name = android("name")
    check(name.isNotBlank()) { "Missing android:name on $tag" }
    val full = when {
        name.startsWith('.') -> original + name
        '.' !in name -> "$original.$name"
        else -> name
    }
    if (full != name) setAndroid("name", full)
    return full
}

private fun ManifestElement.legacyReceiver(name: String, permission: String, action: String, priority: Int? = null) {
    val receiver = addChild("receiver")
    receiver.setAndroid("name", "app.antigravitypatch.$name")
    receiver.setAndroid("permission", microgName(permission, legacy))
    receiver.setAndroidBoolean("exported", true)
    val filter = receiver.addChild("intent-filter")
    if (priority != null) filter.setAndroidInt("priority", priority)
    filter.addChild("action").setAndroid("name", microgName(action, legacy))
}

@Suppress("DEPRECATION")
private fun ResourcePatchContext.patchManifest(): ManifestNames {
    lateinit var result: ManifestNames
    val permissions = linkedSetOf(
        "android.permission.GET_ACCOUNTS", "$morphe.gms.EXTENDED_ACCESS", "$legacy.gms.EXTENDED_ACCESS"
    )
    val redirects = mutableMapOf<String, String>()
    fun redirect(name: String): String {
        if (name in manifestRedirects) return microgName(name, morphe)
        if (!name.startsWith("$original.")) return name
        return redirects.getOrPut(name) { clone + name.removePrefix(original) }
    }

    renameRawTablePackage(original, clone)
    remapRawTableApi34Colors()
    editManifest { doc ->
        check(doc.root.attribute("package") == original)
        doc.root.setAttribute("package", clone)
        doc.root.removeAttribute("requiredSplitTypes")
        doc.root.removeAttribute("splitTypes")
        val sdk = doc.root.children("uses-sdk").firstOrNull() ?: doc.root.addChild("uses-sdk")
        sdk.setAndroidInt("minSdkVersion", 33)
        val app = doc.elements("application").single()
        val applicationType = descriptor(app.componentName())
        val receivers = app.children("receiver")
        fun receiverName(permission: String) = receivers.single { it.android("permission") == permission }.componentName()
        val receiverClasses = mapOf(
            "pushReceiverClass" to receiverName(pushPermission),
            "phenotypeReceiverClass" to receiverName(phenotypePermission)
        )
        app.setAndroid("label", "Antigravity (Morphe)")
        for (entry in app.children("meta-data")) {
            when (entry.android("name")) {
                "com.android.vending.splits", "com.android.vending.splits.required" -> entry.remove()
            }
        }
        val metadata = app.children("meta-data").associateBy { it.android("name") }
        for (vendor in listOf(morphe, legacy)) {
            val services = "$vendor.android.gms"
            for ((name, value) in listOf(
                "$services.SPOOFED_PACKAGE_NAME" to original,
                "$services.SPOOFED_PACKAGE_SIGNATURE" to originalSha1,
                // Morphe MicroG 8.0 の移行画面で「再パッチが必要」と誤判定されないよう、
                // microG RE 7.x が参照しない旧キーにも 8.0 のパッケージ名を設定する。
                "$vendor.MICROG_PACKAGE_NAME" to "$morphe.android.gms"
            )) {
                val entry = metadata[name] ?: app.addChild("meta-data")
                entry.setAndroid("name", name)
                entry.setAndroid("value", value)
            }
        }
        app.addChild("activity").apply {
            setAndroid("name", "app.antigravitypatch.Picker")
            setAndroidBoolean("exported", false)
        }
        for (node in doc.elements("*")) {
            val name = node.android("name")
            if (node.tag == "uses-permission" && name in manifestRedirects) {
                permissions.add(microgName(name, legacy))
            }
            val replacement = when (node.tag) {
                "permission", "uses-permission" -> redirect(name)
                "action", "package", "category" -> if (name in manifestRedirects) microgName(name, morphe) else null
                else -> null
            }
            if (replacement != null && name != replacement) node.setAndroid("name", replacement)
            val permission = node.android("permission")
            val updated = redirect(permission)
            if (updated != permission) node.setAndroid("permission", updated)
            if (node.tag == "provider") {
                val value = node.android("authorities")
                val names = value.split(';').joinToString(";") { redirect(it.trim()) }
                if (names != value) node.setAndroid("authorities", names)
            }
        }
        for (permission in permissions) {
            if (doc.root.children("uses-permission").none { it.android("name") == permission }) {
                doc.root.addChild("uses-permission").setAndroid("name", permission)
            }
        }
        val queries = doc.elements("queries").firstOrNull() ?: doc.root.addChild("queries")
        for (vendor in listOf(morphe, legacy)) {
            val services = "$vendor.android.gms"
            if (queries.children("package").none { it.android("name") == services }) {
                queries.addChild("package").setAndroid("name", services)
            }
        }
        app.legacyReceiver("LegacyPushReceiver", pushPermission, pushAction, 99)
        app.legacyReceiver("LegacyPhenotypeReceiver", phenotypePermission, phenotypeAction)
        result = ManifestNames(redirects, applicationType, receiverClasses)
    }
    return result
}

private fun descriptor(name: String) = "L" + name.replace('.', '/') + ";"

private fun redirectCloneStrings(names: Map<String, String>) {
    val filters = names.keys.map { string(it) } +
        names.keys.map { string("content://$it", StringComparisonType.STARTS_WITH) }
    replaceStrings(filters) { method, _, value ->
        if (method.definingClass.startsWith(extensionPrefix)) null
        else if (value.startsWith("content://")) {
            val authority = value.removePrefix("content://").takeWhile { it !in "/?#" }
            names[authority]?.let { value.replaceFirst(authority, it) }
        } else names[value]
    }
}

private fun isGmsString(value: String) = value in serviceRedirects ||
    (value.startsWith("content://") && value.removePrefix("content://").takeWhile { it !in "/?#" } in authorities)

private fun checkGmsFields() {
    classDefForEach { owner ->
        if (owner.type.startsWith(extensionPrefix)) return@classDefForEach
        for (field in owner.fields) {
            val value = (field.initialValue as? StringEncodedValue)?.value ?: continue
            check(!isGmsString(value)) { "GMS field requires runtime initialization: $field" }
        }
    }
}

private fun Instruction.loadsGmsString() =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) && isGmsString((ref as StringReference).string)

private fun redirectGmsStrings() {
    val rewrite = ImmutableMethodReference("Lapp/antigravitypatch/Accounts;", "rewriteGmsString", listOf(STRING), STRING)
    var count = 0
    classDefForEach { owner ->
        if (owner.type.startsWith(extensionPrefix)) return@classDefForEach
        for (method in owner.methods) {
            val body = method.implementation ?: continue
            if (body.instructions.none { it.loadsGmsString() }) continue
            val target = mutable(method)
            val instructions = target.code
            // 次の命令の分岐ラベル・try 境界はその命令に残し、定数を通る経路だけで変換する。
            for (index in instructions.indices.reversed()) {
                val insn = instructions[index]
                if (!insn.loadsGmsString()) continue
                val reg = (insn as OneRegisterInstruction).registerA
                check(reg in 0..255 && reg < body.registerCount) { method }
                val invoke = if (reg < 16) {
                    BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, reg, 0, 0, 0, 0, rewrite)
                } else {
                    BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, reg, 1, rewrite)
                }
                val code = listOf(invoke, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, reg))
                if (index + 1 == instructions.size) target.addInstructions(code) else target.addInstructions(index + 1, code)
                count++
            }
        }
    }
    check(count > 0) { "No GMS string loads found" }
}

private fun hookApplication(type: String) {
    val app = mutableClassDefBy(type)
    val existing = app.methods.firstOrNull { it.name == "attachBaseContext" && it.signature("V", CONTEXT) }
    val initialize = "Lapp/antigravitypatch/Accounts;->initialize($CONTEXT)V"
    if (existing != null) {
        check(!existing.isStatic && existing.implementation != null) { existing }
        existing.addInstructions(0, "invoke-static/range {p1 .. p1}, $initialize")
        return
    }
    val parent = checkNotNull(app.superclass)
    val method = ImmutableMethod(
        type, "attachBaseContext", listOf(ImmutableMethodParameter(CONTEXT, emptySet(), "base")),
        "V", AccessFlags.PROTECTED.value, emptySet(), emptySet(),
        ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList())
    ).toMutable()
    method.addInstructions(0, """
        invoke-super {p0, p1}, $parent->attachBaseContext($CONTEXT)V
        invoke-static {p1}, $initialize
        return-void
    """.trimIndent())
    check(app.methods.add(method))
}

private fun resolveOnReceive(name: String): Method {
    var owner = classDefBy(descriptor(name))
    owner.constructor()
    while (true) {
        owner.methods.firstOrNull {
            it.name == "onReceive" && it.signature("V", CONTEXT, "Landroid/content/Intent;")
        }?.let { return it.checkedInstance() }
        owner = classDefBy(checkNotNull(owner.superclass))
    }
}

// リフレクションで生成したレシーバーには Android の PendingResult が付かない。
// onReceive（継承元を含む）の受信状態を扱う呼び出しだけを、同じ引数配置で中継する。
private fun hookReceiverState(classes: Collection<String>) {
    val receiver = "Landroid/content/BroadcastReceiver;"
    for (method in classes.map(::resolveOnReceive).distinct()) {
        val target = mutable(method)
        for ((index, insn) in target.code.withIndex()) {
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
            val ref = insn.ref as MethodReference
            if (ref.definingClass != method.definingClass && ref.definingClass != receiver) continue
            val match = when (ref.name) {
                "goAsync" -> ref.signature("Landroid/content/BroadcastReceiver\$PendingResult;")
                "isOrderedBroadcast" -> ref.signature("Z")
                "setResultCode" -> ref.signature("V", "I")
                else -> false
            }
            if (!match) continue
            val bridge = "Lapp/antigravitypatch/LegacyReceivers;->" + ref.name +
                "(" + receiver + ref.params.joinToString("") + ")" + ref.returnType
            val args = insn.arguments()
            val call = if (insn is RegisterRangeInstruction) {
                "invoke-static/range {v${args.first()} .. v${args.last()}}"
            } else {
                "invoke-static {" + args.joinToString { "v$it" } + "}"
            }
            target.replaceInstruction(index, "$call, $bridge")
        }
    }
}

private fun resolveAccountClick(): () -> Unit {
    val listener = anchoredClass("onegoogle_add_account_click")
    val click = listener.methods.single {
        it.name == "onClick" && it.signature("V", "Landroid/view/View;")
    }.checkedInstance()
    val body = click.code
    val index = body.indices.single { i ->
        val ref = body[i].ref as? MethodReference ?: return@single false
        ref.definingClass == "Landroid/accounts/AccountManager;" && ref.name == "addAccount" &&
            ref.signature("Landroid/accounts/AccountManagerFuture;", STRING, STRING, "[$STRING",
                "Landroid/os/Bundle;", "Landroid/app/Activity;", "Landroid/accounts/AccountManagerCallback;",
                "Landroid/os/Handler;")
    }
    check(body[index].opcode == Opcode.INVOKE_VIRTUAL_RANGE && body[index + 1].opcode == Opcode.RETURN_VOID)
    val call = body[index] as RegisterRangeInstruction
    check(call.registerCount == 8)
    val parent = call.startRegister + 5
    val callback = call.startRegister + 6
    // 共用リスナーのアカウント追加だけを置き換え、直後の return-void を再利用する。
    return {
        mutable(click).replaceInstruction(index,
            "invoke-static/range {v$parent .. v$callback}, Lapp/antigravitypatch/Accounts;->choose(Landroid/app/Activity;Landroid/accounts/AccountManagerCallback;)V")
    }
}

private fun resolveServices(): () -> Unit {
    val availability = anchoredMethod("gms_availability") { it.signature("I", CONTEXT, "I") }
    val verify = anchoredMethod("gms_certificate_verifier") { it.signature("Z", "Landroid/content/pm/PackageInfo;", "Z") }
    check(availability.isPublic && availability.isStatic && verify.isStatic)
    val verifier = classDefBy(verify.definingClass)
    val trusted = verifier.methods.single { it.signature("Z", STRING) }.checkedInstance()
    val remote = verifier.methods.single {
        it.params == listOf(STRING) && it.returnType.startsWith('L') &&
            it.hasString("Failed to get Google certificates from remote")
    }.checkedInstance()
    val success = classDefBy(remote.returnType).singletonField()
    for (method in listOf(availability, verify, trusted, remote)) {
        check(checkNotNull(method.implementation).registerCount >= 1) { method }
    }
    return {
        mutable(availability).addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        mutable(verify).addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        mutable(trusted).addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        mutable(remote).addInstructions(0, "sget-object v0, $success\nreturn-object v0")
    }
}

@Suppress("DEPRECATION")
val microg = bytecodePatch(
    name = "Antigravity microG support",
    description = "Sign in to Antigravity on Android 13 and later with Morphe MicroG 8.0+ or legacy microG RE 7.x automatically, with faster startup and update notifications.",
    default = true
) {
    compatibleWith(target)
    dependsOn(manifest)
    extendWith(java.util.function.Supplier { extensionResource("accounts.bin") })
    execute {
        check(packageMetadata.packageName == original)

        val names = checkNotNull(manifestNames.remove(fileWorkspace.canonicalPath))
        // 本体側の探索を済ませてから DEX を書き換える。
        val activity = classDefBy("Lcom/google/android/apps/antigravity/mobile/MobileMainActivity;")
        val onCreate = activity.methods.single { it.name == "onCreate" && it.signature("V", "Landroid/os/Bundle;") }
        check(!onCreate.isStatic && onCreate.implementation != null)
        val installServices = resolveServices()
        val aang = resolveAang()
        val installAccountClick = resolveAccountClick()
        val runtime = resolveRuntime()

        checkGmsFields()
        injectSymbols(aang.symbols + runtime.symbols + names.receiverClasses)
        hookApplication(names.applicationType)
        hookReceiverState(names.receiverClasses.values)
        mutable(onCreate).addInstructions(0, """
            invoke-static/range {p0 .. p0}, Lapp/antigravitypatch/Accounts;->initialize(Landroid/content/Context;)V
            invoke-static/range {p0 .. p0}, Lapp/antigravitypatch/MicrogPermissions;->onCreate(Landroid/app/Activity;)V
            invoke-static/range {p0 .. p0}, Lapp/antigravitypatch/MicrogUpdateNotifier;->onCreate(Landroid/app/Activity;)V
        """.trimIndent())
        installServices()
        aang.install()
        installAccountClick()
        runtime.install()
        redirectCloneStrings(names.redirects)
        redirectGmsStrings()
        patchApi33Compat()
    }
}

private object PatchResources

internal fun extensionResource(name: String) =
    checkNotNull(PatchResources::class.java.classLoader.getResourceAsStream("extensions/$name")) { name }
