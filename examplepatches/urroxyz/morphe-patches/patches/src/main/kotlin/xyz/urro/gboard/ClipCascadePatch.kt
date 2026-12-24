package xyz.urro.gboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import org.w3c.dom.Element
import java.net.URI

private object Assets
private fun jsonString(value: String): String = buildString {
    append('"')
    for (character in value) when (character) {
        '"' -> append("\\\"")
        '\\' -> append("\\\\")
        else -> if (character.code < 0x20 || character in '\uD800'..'\uDFFF') append("\\u%04x".format(character.code)) else append(character)
    }
    append('"')
}
private const val HOOK = "Lxyz/urro/gboard/ClipboardHooks;"

/** Everything the clipboard hooks need, found by type and use because R8 renames members in every release. */
private class ClipboardApi(context: BytecodePatchContext) {
    val api = GboardNative(context)
    val keyboardType = "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;"
    val recyclerType = "Landroid/support/v7/widget/RecyclerView;"
    val layoutType = "Landroid/support/v7/widget/StaggeredGridLayoutManager;"
    val adapter = api.logged("com/google/android/apps/inputmethod/libs/clipboard/ClipboardAdapter")
    val keyboard = api.type(keyboardType)
    val parent = api.type(adapter.superclass!!)
    val count = adapter.method("clipboard item count") { it.signature("I") && it.calls().any { c -> c.name == "size" && c.definingClass == "Ljava/util/List;" } }
    val type = adapter.method("clipboard item type") { it.signature("I", "I") && it.calls().any { c -> c.name == "get" && c.definingClass == "Ljava/util/List;" } }
    private val itemRef = type.calls().filter { it.returnType == "I" && it.parameterTypes.isEmpty() && it.definingClass != "Ljava/util/List;" }.unique("clipboard item type getter")
    val item = api.type(itemRef.definingClass)
    val builder = api.type(item.method("clipboard item constructor") { it.name == "<init>" && it.parameterTypes.size == 1 && it.parameterTypes.single().toString().startsWith("L") }.parameterTypes.single().toString())
    val paste = keyboard.method("clipboard paste") { it.signature("V", item.type, "Z") }
    val refresh = parent.method("clipboard refresh") { it.name != "<init>" && it.signature("V") && it.calls().size == 1 }
    val sticky = adapter.method("clipboard sticky header update") {
        it.signature("V") && it.calls().any { c -> c.definingClass == layoutType && c.returnType == "[I" }
    }
    val stickyAttach = adapter.method("clipboard sticky header attachment") { it.signature("V", recyclerType) }
    private val positions = sticky.calls().filter { it.definingClass == layoutType && it.returnType == "[I" }.unique("native visible positions call")
    val create = adapter.method("clipboard holder creation") { "onCreateViewHolder" in it.strings() }
    val holderType = create.returnType
    private val parentBind = parent.method("adapter binding contract") { it.signature("V", holderType, "I") }
    val bind = adapter.method("clipboard holder binding") { it.name == parentBind.name && it.signature("V", holderType, "I") }
    private fun factory(predicate: (com.android.tools.smali.dexlib2.iface.ClassDef) -> Boolean, role: String) = adapter.method(role) {
        it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/ViewGroup;") && it.returnType.startsWith("L") &&
            it.returnType != holderType && api.type(it.returnType).let { c -> c.superclass == holderType && predicate(c) }
    }
    val card = factory({ c -> c.fields.any { it.type == CHECKBOX } }, "clipboard card creation")
    val header = factory({ c -> c.fields.none { it.type == CHECKBOX } }, "clipboard header creation")
    private val headerClass = api.type(header.returnType)
    private val textLookup = adapter.method("clipboard text lookup") { it.signature("I", item.type) }
    private fun itemStrings(calls: List<MethodReference>) = calls.filter {
        it.definingClass == item.type && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() && it.name != "toString"
    }.map { it.name }.distinct()
    private val itemText = itemStrings(textLookup.calls()).unique("clipboard item text")
    private val itemUri = itemStrings(adapter.methods.flatMap { it.calls() }).filter { it != itemText }.unique("clipboard item image")
    private val textEdit = item.method("clipboard text edit") { it.signature("V", "Ljava/lang/String;") }
        .calls().filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") }.unique("clipboard text setter")
    val popupClass = api.all { c -> c.fields.any { it.type == item.type } && c.fields.any { it.type == keyboardType } &&
        c.methods.any { it.signature("Landroid/view/View;", "Landroid/view/View;") } }.unique("clipboard item menu")
    val popup = popupClass.method("clipboard menu inflation") { it.signature("Landroid/view/View;", "Landroid/view/View;") }
    val holderOwners = setOf(holderType, card.returnType, header.returnType)
    val positionGetter = adapter.methods.flatMap { it.calls() }.filter {
        it.returnType == "I" && it.parameterTypes.isEmpty() && it.definingClass in holderOwners
    }.distinctBy { it.name }.unique("clipboard holder position")

    /** Values of the matching NativeApi methods. */
    val names = run {
        check(positions.parameterTypes.isEmpty() || positions.parameterTypes.map(CharSequence::toString) == listOf("[I")) { "Unsupported visible-position API" }
        fun java(type: String) = type.removePrefix("L").removeSuffix(";").replace('/', '.')
        fun stickyField(role: String, owner: String, kind: (String) -> Boolean) =
            sticky.fields().filter { it.definingClass == owner && kind(it.type) }.map { it.name }.distinct().unique(role)
        mapOf(
            "itemClass" to java(item.type), "builderClass" to java(builder.type),
            "itemType" to itemRef.name, "itemText" to itemText, "itemUri" to itemUri,
            "itemPinned" to item.method("clipboard pin setter") { it.signature("V", "Z") }.name,
            "builderId" to api.field(builder, "clipboard builder ID") { it == "J" },
            "builderTime" to api.field(builder, "clipboard builder time") { it.endsWith("/time/Instant;") },
            "builderText" to builder.method("clipboard builder text") {
                it.signature("V", "Ljava/lang/String;") && it.calls().any { c -> c.definingClass == textEdit.definingClass && c.name == textEdit.name }
            }.name,
            "builderUri" to builder.method("clipboard builder image") { it.signature("V", "Landroid/net/Uri;") }.name,
            "adapterContext" to api.field(adapter, "clipboard context") { it == "Landroid/content/Context;" },
            "adapterItems" to api.field(adapter, "clipboard items") { it == "Ljava/util/List;" },
            "adapterBitmaps" to api.field(adapter, "clipboard thumbnails") { it == "Ljava/util/Map;" },
            "adapterRecycler" to api.field(adapter, "clipboard list view") { it == recyclerType },
            "adapterKeyboard" to api.field(adapter, "clipboard keyboard field") { it == keyboardType },
            "recyclerLayout" to stickyField("clipboard layout manager", recyclerType) { it.startsWith("L") },
            "stickyTitle" to stickyField("clipboard sticky title", keyboardType) { it == "Landroid/widget/TextView;" },
            "holderView" to api.field(api.type(holderType), "clipboard row view") { it == "Landroid/view/View;" },
            "cardCheckbox" to api.field(api.type(card.returnType), "clipboard row checkbox") { it == CHECKBOX },
            "headerTitle" to api.field(headerClass, "clipboard header title") { it == "Landroid/widget/TextView;" },
            "headerEdit" to api.field(headerClass, "clipboard header edit button") { it == "Landroid/view/View;" },
            "headerVisibility" to headerClass.method("clipboard header visibility") { it.signature("V", "I") }.name,
            "popupItem" to api.field(popupClass, "clipboard menu item") { it == item.type },
            "paste" to paste.name, "refresh" to refresh.name, "header" to header.name, "holderPosition" to positionGetter.name,
            "visiblePositions" to positions.name + if (positions.parameterTypes.isEmpty()) "" else "[]",
        )
    }

    private companion object { const val CHECKBOX = "Landroid/widget/CheckBox;" }
}

private val clipBytecode = bytecodePatch {
    compatibleWith(gboardCompatibility)
    dependsOn(gboardSettingsHook)
    extendWith("extensions/gboard.mpe")
    // Hooks are installed late, but an unsupported Gboard must fail here: a failure while
    // finalizing would leave an app that installs with this feature silently missing.
    execute { ClipboardApi(this) }
    // Community clipboard patches verify the stock method shape during execute.
    // Add our adapter delegates after those transformations have completed.
    finalize {
        val clipboard = ClipboardApi(this)
        val (adapter, parent) = clipboard.adapter to clipboard.parent
        val adapterType = adapter.type
        val keyboardType = clipboard.keyboardType
        val holderType = clipboard.holderType
        val holderOwners = clipboard.holderOwners
        val positionGetter = clipboard.positionGetter
        for ((name, value) in clipboard.names) nativeString(name, value)
        fun method(owner: String, name: String, returns: String, params: List<String>) = Fingerprint(definingClass = owner, name = name, returnType = returns, parameters = params).match(classDefBy(owner)).method
        val count = method(adapterType, clipboard.count.name, "I", emptyList())
        // Keep the stock method's registers: expanding them moved `this` and broke the verifier.
        count.addInstructions(0, """
            invoke-static {p0}, $HOOK->countOf(Ljava/lang/Object;)I
            move-result v0
            return v0
        """)
        fun wrap(target: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, name: String, registers: Int, body: String) {
            val owner = mutableClassDefBy(target.definingClass)
            check(owner.methods.none { it.name == name }) { "Clipboard hook already installed: $name" }
            val native = ImmutableMethod(target.definingClass, name, target.parameters, target.returnType,
                target.accessFlags, target.annotations, target.hiddenApiRestrictions, target.implementation).toMutable()
            val wrapper = ImmutableMethod(target.definingClass, target.name, target.parameters, target.returnType,
                target.accessFlags, target.annotations, target.hiddenApiRestrictions,
                ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList())).toMutable()
            wrapper.addInstructions(0, body)
            check(owner.methods.remove(target)); owner.methods.add(native); owner.methods.add(wrapper)
        }
        val originalType = method(adapterType, clipboard.type.name, "I", listOf("I"))
        val nativeType = "urroNative_clipboardType"
        wrap(originalType, nativeType, 3, """
            invoke-static {p0, p1}, $HOOK->type(Ljava/lang/Object;I)I
            move-result v0
            if-ltz v0, :native_type
            return v0
            :native_type
            invoke-static {p0, p1}, $HOOK->nativePosition(Ljava/lang/Object;I)I
            move-result v0
            invoke-virtual {p0, v0}, $adapterType->$nativeType(I)I
            move-result v0
            return v0
        """)
        val create = method(adapterType, clipboard.create.name, holderType, listOf("Landroid/view/ViewGroup;", "I"))
        check(create.implementation!!.registerCount >= 4)
        create.addInstructions(0, """
            invoke-static/range {p0 .. p2}, $HOOK->header(Ljava/lang/Object;Landroid/view/ViewGroup;I)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :urro_native_header
            check-cast v0, $holderType
            return-object v0
            :urro_native_header
            nop
        """)
        val bind = method(adapterType, clipboard.bind.name, "V", listOf(holderType, "I"))
        fun holderPosition(ref: MethodReference) = ref.name == positionGetter.name && ref.returnType == "I" &&
            ref.parameterTypes.isEmpty() && ref.definingClass in holderOwners
        val nativeBind = "urroNative_clipboardBind"
        wrap(bind, nativeBind, 4, """
            invoke-static {p0, p1, p2}, $HOOK->bind(Ljava/lang/Object;Ljava/lang/Object;I)Z
            move-result v0
            if-eqz v0, :native_bind
            return-void
            :native_bind
            invoke-static {p0, p2}, $HOOK->nativePosition(Ljava/lang/Object;I)I
            move-result v0
            invoke-virtual {p0, p1, v0}, $adapterType->$nativeBind(${holderType}I)V
            invoke-static {p0, p1, v0}, $HOOK->localBound(Ljava/lang/Object;Ljava/lang/Object;I)V
            return-void
        """)
        // Native selection callbacks expect indices into the unchanged native list.
        // Scope remapping to clipboard callers; RecyclerView must keep display positions.
        val positionSites = mutableListOf<Pair<String, String>>()
        classDefForEach { c -> if (!c.type.startsWith("Lxyz/urro/")) for (m in c.methods) {
            val refs = m.implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference }.orEmpty()
            val clipboardCaller = refs.any { ref -> when (ref) {
                is MethodReference -> ref.definingClass in setOf(adapterType, keyboardType)
                is FieldReference -> ref.definingClass in setOf(adapterType, keyboardType) || ref.type in setOf(adapterType, keyboardType)
                is TypeReference -> ref.type in setOf(adapterType, keyboardType)
                else -> false
            } }
            if (clipboardCaller && m.calls().any { holderPosition(it) }) positionSites += c.type to m.toString()
        } }
        for ((owner, signature) in positionSites) {
            val target = mutableClassDefBy(owner).methods.single { it.toString() == signature }
            for ((index, instruction) in target.implementation!!.instructions.withIndex().toList().asReversed()) {
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (!holderPosition(ref)) continue
                val registers = when (instruction) {
                    is RegisterRangeInstruction -> "{v${instruction.startRegister} .. v${instruction.startRegister}}"
                    is FiveRegisterInstruction -> "{v${instruction.registerC}}"
                    else -> error("Unsupported holder-position invocation")
                }
                target.replaceInstruction(index, "invoke-static${if (instruction is RegisterRangeInstruction) "/range" else ""} $registers, $HOOK->nativeHolderPosition(Ljava/lang/Object;)I")
            }
        }
        // Inserting a section invalidates native incremental-notification coordinates.
        // Only this adapter switches to full refreshes; unrelated adapters pass through.
        for (notification in parent.methods.filter { it.returnType == "V" && it.parameterTypes.firstOrNull()?.toString() == "I" && it.calls().size == 1 }) {
            val target = method(parent.type, notification.name, "V", notification.parameterTypes.map(CharSequence::toString))
            val nativeName = "urroNative_notify_" + notification.name
            val args = (0..notification.parameterTypes.size).joinToString(", ", "{", "}") { "p$it" }
            val descriptor = notification.parameterTypes.joinToString("")
            wrap(target, nativeName, notification.parameterTypes.size + 2, """
                invoke-static {p0}, $HOOK->refreshNative(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :native_notification
                return-void
                :native_notification
                invoke-virtual $args, ${parent.type}->$nativeName($descriptor)V
                return-void
            """)
        }
        for (target in listOf(clipboard.sticky, clipboard.stickyAttach)) {
            val sticky = method(adapterType, target.name, "V", target.parameterTypes.map(CharSequence::toString))
            val nativeName = "urroNative_sticky_" + target.name
            val args = (0..target.parameterTypes.size).joinToString(", ", "{", "}") { "p$it" }
            wrap(sticky, nativeName, target.parameterTypes.size + 1, """
                invoke-virtual $args, $adapterType->$nativeName(${target.parameterTypes.joinToString("")})V
                invoke-static {p0}, $HOOK->sticky(Ljava/lang/Object;)V
                return-void
            """)
        }
        val popup = method(clipboard.popupClass.type, clipboard.popup.name, "Landroid/view/View;", listOf("Landroid/view/View;"))
        // Preserve the popup receiver even if a future compiler reuses p0.
        val owner = mutableClassDefBy(popup.definingClass)
        val nativeName = "urroNative_clipboardPopup"
        check(owner.methods.none { it.name == nativeName }) { "Clipboard popup hook already installed" }
        val native = ImmutableMethod(popup.definingClass, nativeName, popup.parameters, popup.returnType,
            popup.accessFlags, popup.annotations, popup.hiddenApiRestrictions, popup.implementation).toMutable()
        val wrapper = ImmutableMethod(popup.definingClass, popup.name, popup.parameters, popup.returnType,
            popup.accessFlags, popup.annotations, popup.hiddenApiRestrictions,
            ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList())).toMutable()
        wrapper.addInstructions(0, """
            invoke-virtual {p0, p1}, ${popup.definingClass}->$nativeName(Landroid/view/View;)Landroid/view/View;
            move-result-object v0
            invoke-static {p0, v0}, $HOOK->popup(Ljava/lang/Object;Landroid/view/View;)V
            return-object v0
        """)
        check(owner.methods.remove(popup)); owner.methods.add(native); owner.methods.add(wrapper)

    }
}

@Suppress("unused")
val clipCascadePatch = resourcePatch(
    name = "ClipCascade sync",
    description = "Adds pooled remote clipboard history, images and Send to all devices. Supports ClipCascade P2S/P2P. Configure the required server/account patch options before patching.",
    default = false,
) {
    dependsOn(gboardIdentity, clipBytecode)
    compatibleWith(gboardCompatibility)
    val server by stringOption(key = "clipCascadeServer", default = "", title = "Server URL", description = "Required. ClipCascade server base URL, including https:// (or http:// on a trusted local network). No /login suffix.", required = true)
    val username by stringOption(key = "clipCascadeUsername", default = "", title = "Username", description = "Required. Your ClipCascade username.", required = true)
    val password by stringOption(key = "clipCascadePassword", default = "", title = "Password", description = "Required. Your original ClipCascade password. Credentials are stored in the patched APK; do not share it.", required = true)
    val maximumBytes by stringOption(key = "clipCascadeMaxBytes", default = "8388608", title = "Maximum clipboard size (bytes)", description = "Local limit for text/images, up to 16777216 bytes. The P2S server's limit also applies. Default: 8 MiB.")
    val encryption by booleanOption(key = "clipCascadeEncryption", default = true, title = "End-to-end encryption", description = "Must match the other clients.")
    val salt by stringOption(key = "clipCascadeSalt", default = "", title = "Encryption salt", description = "Must match the other clients; stock default is empty.")
    val iterations by stringOption(key = "clipCascadeIterations", default = "664937", title = "Key derivation iterations", description = "Must match the other clients. Stock default: 664937.")
    execute {
        val address = server?.trim().orEmpty().trimEnd('/')
        val uri = URI(address)
        check(uri.scheme in setOf("http", "https") && !uri.host.isNullOrEmpty() && uri.userInfo == null && uri.query == null && uri.fragment == null) { "Enter a valid ClipCascade base URL" }
        check(!username.isNullOrBlank() && !password.isNullOrEmpty()) { "ClipCascade username and password are required" }
        val localMaximum = maximumBytes?.toIntOrNull()
        check(localMaximum != null && localMaximum in 1..16777216) { "Clipboard size must be between 1 and 16777216 bytes" }
        val rounds = iterations?.toIntOrNull()
        check(rounds != null && rounds in 1..10000000) { "Encryption iterations must be between 1 and 10000000" }
        val asset = get("assets/urro_clipcascade.json")
        asset.parentFile.mkdirs()
        asset.writeText("{\"server\":${jsonString(address)},\"username\":${jsonString(username!!)}," +
            "\"password\":${jsonString(password!!)},\"encryption\":${encryption == true}," +
            "\"salt\":${jsonString(salt.orEmpty())},\"iterations\":$rounds,\"maxBytes\":$localMaximum}")
        Assets.javaClass.getResourceAsStream("/gboard/clipcascade.js")!!.use { get("assets/urro_clipcascade.js").writeBytes(it.readBytes()) }
        if (uri.scheme == "http") {
            document("AndroidManifest.xml").use { xml ->
                val app = xml.getElementsByTagName("application").item(0) as Element
                val existing = app.getAttributeNS(ANDROID, "networkSecurityConfig")
                if (existing.startsWith("@xml/")) {
                    document("res/xml/${existing.removePrefix("@xml/")}.xml").use { network ->
                        val rule = network.createElement("domain-config"); rule.setAttribute("cleartextTrafficPermitted", "true")
                        val domain = network.createElement("domain"); domain.textContent = uri.host
                        rule.appendChild(domain); network.documentElement.appendChild(rule)
                    }
                } else {
                    check(existing.isBlank()) { "Unsupported network-security config reference" }
                    get("res/xml/urro_clipcascade_network.xml").writeText("<network-security-config><base-config cleartextTrafficPermitted=\"false\"/><domain-config cleartextTrafficPermitted=\"true\"><domain>${uri.host}</domain></domain-config></network-security-config>")
                    app.android("networkSecurityConfig", "@xml/urro_clipcascade_network")
                }
            }
        }
    }
    finalize {
        // Resolve the menu label from the APK's default resources, then use its own
        // localized value at runtime. Resource IDs change between Gboard releases.
        document("res/values/strings.xml").use { xml ->
            val strings = xml.getElementsByTagName("string")
            val labels = (0 until strings.length).map { strings.item(it) as Element }
                .filter { it.textContent == "Delete" }.map { it.getAttribute("name") }
            check(labels.isNotEmpty()) { "Unsupported Gboard clipboard delete label" }
            get("assets/urro_gboard_delete_labels.txt").writeText(labels.joinToString("\n"))
        }
        for (file in listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")) document(file).use(::removeOldSettings)
        document("res/xml/setting_clipboard.xml").use { xml ->
            val section = addSection(xml, "ClipCascade", "urro_clipcascade_section")
            section.preference("Connect to ClipCascade", "urro_clipcascade_enabled", toggle = true)
            section.preference("Allow local network access", "urro_clipcascade_local_network", "Required for nearby P2P devices on Android 17 and newer.")
            section.preference("Show Other devices section", "urro_show_remote_clipboard", toggle = true)
            section.preference("Confirm before sending", "urro_confirm_clipboard_send", toggle = true)
            section.preference("This device section name", "urro_local_section_name")
            section.preference("Other devices section name", "urro_remote_section_name")
            section.preference("Clear received history", "urro_clear_remote_history", "Only removes clips received on this device.")
            section.preference("Connection", "urro_clipcascade_status")
            (section.lastChild as Element).android("selectable", "false")
        }
        document("AndroidManifest.xml").use { xml ->
            val app = xml.getElementsByTagName("application").item(0) as Element
            val activities = app.getElementsByTagName("activity")
            for (i in activities.length - 1 downTo 0) {
                val activity = activities.item(i) as Element
                if (activity.getAttributeNS(ANDROID, "name") in setOf("xyz.urro.gboard.ClipCascadeSettings", "xyz.urro.gboard.TranslationSettings")) app.removeChild(activity)
            }
            val permissionName = "android.permission.ACCESS_LOCAL_NETWORK"
            val permissions = xml.getElementsByTagName("uses-permission")
            if ((0 until permissions.length).none { (permissions.item(it) as Element).getAttributeNS(ANDROID, "name") == permissionName }) {
                val permission = xml.createElement("uses-permission")
                permission.android("name", permissionName)
                xml.documentElement.insertBefore(permission, app)
            }
            val permissionActivity = xml.createElement("activity")
            permissionActivity.android("name", "xyz.urro.gboard.ClipPermissionActivity")
            permissionActivity.android("exported", "false")
            app.appendChild(permissionActivity)
            val provider = xml.createElement("provider")
            provider.android("name", "xyz.urro.gboard.ClipImages"); provider.android("authorities", "xyz.urro.gboard.clipimages." + java.util.UUID.randomUUID().toString().replace("-", ""))
            provider.android("exported", "false"); provider.android("grantUriPermissions", "true"); app.appendChild(provider)
        }
    }
}
