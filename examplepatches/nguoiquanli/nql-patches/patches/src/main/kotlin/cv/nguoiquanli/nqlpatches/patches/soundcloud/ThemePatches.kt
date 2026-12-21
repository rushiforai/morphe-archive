@file:Suppress("unused")
package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val APP_ROOT = "Lcom/soundcloud/android/"
private const val OPTIONS = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/PatchMenu;"
private const val VIEW_TYPE = "Landroid/view/View;"
private const val LIBRARY = "${APP_ROOT}features/library/"

private fun BytecodePatchContext.methodsOf(path: String) =
    mutableClassDefBy("$APP_ROOT$path;").methods

internal fun BytecodePatchContext.installSoundCloudOption(feature: String, keys: Set<String> = emptySet()) {
    val methods = mutableClassDefBy(OPTIONS).methods
    methods.single { it.name == "has$feature" }.addInstructions(0, "const/4 v0, 1\nreturn v0")
    if (keys.isNotEmpty()) {
        val csv = keys.filter { it.matches(Regex("[a-zA-Z0-9_]+")) }.joinToString(",")
        methods.single { it.name == "keys$feature" }.addInstructions(0, "const-string v0, \"$csv\"\nreturn-object v0")
    }
}

private fun MutableMethod.beforeReturn(op: Opcode, code: (Int) -> String) {
    val exits = instructions.toList().mapIndexedNotNull { index, ins ->
        if (ins.opcode == op) index to ((ins as? OneRegisterInstruction)?.registerA ?: 0) else null
    }
    require(exits.isNotEmpty()) { "No $op in $definingClass->$name" }
    exits.asReversed().forEach { (index, reg) -> addInstructions(index, code(reg)) }
}

private fun MutableMethod.guard(test: String) {
    val words = parameterTypes.sumOf { if (it.toString() in listOf("J", "D")) 2L else 1L }
    require(accessFlags and 8 != 0 && implementation!!.registerCount > words && returnType == "V")
    addInstructionsWithLabels(0, """
        $test
        move-result v0
        if-eqz v0, :show
        return-void
    """.trimIndent(), ExternalLabel("show", getInstruction(0)))
}

private fun BytecodePatchContext.screen(owner: String, hook: String) {
    methodsOf(owner).single {
        it.name == "onViewCreated" && it.parameterTypes.firstOrNull()?.toString() == VIEW_TYPE
    }.addInstructions(0, "invoke-static/range {p1 .. p1}, $OPTIONS->$hook($VIEW_TYPE)V")
}

private val soundCloudOptionsPage = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val activity = manifest.createElement("activity")
            activity.setAttribute("android:name", "cv.nguoiquanli.nqlpatches.extension.soundcloud.PatchMenu\$OptionsActivity")
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
            manifest.getElementsByTagName("application").item(0).appendChild(activity)
        }
    }
}

val soundCloudMenuPatch = bytecodePatch(
    name = "Patch Menu",
    description = "Adds a separate group at the top of Settings for configuring installed SoundCloud patches.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(soundCloudExtension, soundCloudOptionsPage)
    execute {
        // R8 reuses p0 for Composer.Companion near the return. The receiver of
        // super.onCreate() is still an Application immediately after the call.
        val startup = methodsOf("SoundCloudApplication").single {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val (superIndex, receiver) = startup.instructions.toList().mapIndexedNotNull { index, ins ->
            if (ins.opcode != Opcode.INVOKE_SUPER && ins.opcode != Opcode.INVOKE_SUPER_RANGE)
                return@mapIndexedNotNull null
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@mapIndexedNotNull null
            if (ref.name != "onCreate" || ref.parameterTypes.isNotEmpty() || ref.returnType != "V")
                return@mapIndexedNotNull null
            val register = when (ins) {
                is FiveRegisterInstruction -> ins.registerC
                is RegisterRangeInstruction -> ins.startRegister
                else -> return@mapIndexedNotNull null
            }
            index to register
        }.singleOrNull() ?: error("Cannot safely identify SoundCloud Application.super.onCreate()")
        startup.addInstructions(superIndex + 1,
            "invoke-static/range {v$receiver .. v$receiver}, $OPTIONS->startup(Landroid/app/Application;)V")
        methodsOf("settings/main/SettingsFragment").single {
            it.name == "onCreateView" && it.returnType == VIEW_TYPE
        }.beforeReturn(Opcode.RETURN_OBJECT) { r ->
            "invoke-static/range {v$r .. v$r}, $OPTIONS->wrap($VIEW_TYPE)$VIEW_TYPE\nmove-result-object v$r"
        }
        for (bar in listOf("BottomTabBar", "BottomTabBarRestyle")) {
            val methods = runCatching { methodsOf("ui/components/navigations/$bar") }.getOrNull() ?: continue
            methods.filter { it.name == "<init>" }.forEach { method ->
                method.beforeReturn(Opcode.RETURN_VOID) {
                    "invoke-static/range {p0 .. p0}, $OPTIONS->bar($VIEW_TYPE)V"
                }
            }
        }
        methodsOf("ui/components/compose/actionlists/ActionListItemKt").filter {
            it.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;" &&
                it.parameterTypes.any { p -> p.toString().endsWith("/Composer;") } && it.returnType == "V"
        }.forEach { it.guard("invoke-static/range {p0 .. p0}, $OPTIONS->hideRow(Ljava/lang/String;)Z") }
    }
}

// Give each footer fill its own color ID. Its original value remains the default.
private val footerColors = resourcePatch {
    execute {
        document("res/values/colors.xml").use { colors ->
            for (file in listOf("bth_footer_shape", "bth_footer_shape_dark_surfaces")) {
                val path = "res/drawable/$file.xml"
                if (!get(path).isFile) continue
                document(path).use { xml ->
                    for (tag in listOf("solid", "gradient")) {
                        val nodes = xml.getElementsByTagName(tag)
                        for (i in 0 until nodes.length) {
                            val element = nodes.item(i) as org.w3c.dom.Element
                            for (attr in listOf("color", "startColor", "centerColor", "endColor")) {
                                val old = element.getAttribute("android:$attr")
                                if (!old.startsWith("#") && !old.startsWith("@color/")) continue
                                val key = "nql_${file}_${tag}_${i}_${attr.lowercase()}"
                                val entry = colors.createElement("color")
                                entry.setAttribute("name", key)
                                entry.textContent = old
                                colors.documentElement.appendChild(entry)
                                element.setAttribute("android:$attr", "@color/$key")
                            }
                        }
                    }
                }
            }
        }
    }
}

val soundCloudThemePatch = bytecodePatch(
    name = "Theme",
    description = "Choose a dark surface color in Patch Menu, including AMOLED black or a custom hex color.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(soundCloudMenuPatch, footerColors)
    execute {
        for (name in listOf("LargeTitleText", "HeaderTitleText", "MediumTitleText",
                "LargeTitleBar", "HeaderTitleBar")) {
            val titles = runCatching { methodsOf("ui/components/titlebars/$name") }.getOrNull() ?: continue
            titles.filter { it.name == "<init>" }.forEach { method ->
                method.beforeReturn(Opcode.RETURN_VOID) {
                    "invoke-static/range {p0 .. p0}, $OPTIONS->titleView($VIEW_TYPE)V"
                }
            }
        }
        val surfaces = methodsOf("ui/components/compose/Colors").filter { m ->
            m.returnType == "J" && m.instructions.any {
                val field = ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name.orEmpty()
                field == "dark_mode_surface" || field == "dark_surface"
            }
        }
        require(surfaces.isNotEmpty()) { "Cannot identify SoundCloud surface palette" }
        surfaces.forEach { m ->
            m.beforeReturn(Opcode.RETURN_WIDE) { r ->
                "invoke-static/range {v$r .. v${r + 1}}, $OPTIONS->surface(J)J\nmove-result-wide v$r"
            }
        }
        installSoundCloudOption("Theme")
    }
}

val soundCloudHomePatch = bytecodePatch(
    name = "Home title",
    description = "Set a custom Home toolbar title in Patch Menu or use the localized default.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(soundCloudMenuPatch)
    execute {
        screen("home/discovery/MainHomeFragment", "home")
        installSoundCloudOption("Home")
    }
}

val soundCloudMotionPatch = bytecodePatch(
    name = "Reduce UI lag",
    description = "Reduces player and Feed transition work, skips decorative Feed backgrounds and removes the Send to strip and Share heading from track and playlist menus.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(soundCloudExtension)
    execute {
        installSoundCloudOption("Motion")
        // Match command payloads, not the minified method names. A Show or Expand
        // between two Hide requests must never be swallowed.
        val behaviour = runCatching { methodsOf("player/ui/behaviour/DefaultPlayerBehaviour") }.getOrNull()
        val commands = behaviour.orEmpty().mapNotNull { method ->
            if (method.returnType != "V" || method.parameterTypes.isNotEmpty() ||
                method.accessFlags and 8 != 0 || (method.implementation?.registerCount ?: 0) < 2)
                return@mapNotNull null
            val command = method.instructions.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.type
            }.filter { it.startsWith("${APP_ROOT}events/PlayerUICommand\$") }.distinct().singleOrNull()
                ?: return@mapNotNull null
            method to command
        }
        // Observe the commands without dropping retries or changing the host's delay.
        commands.forEach { (method, command) ->
            val event = if (command.endsWith("\$HidePlayer;")) "beginHide" else "resetHide"
            method.addInstructions(0, "invoke-static {}, $OPTIONS->$event()V")
        }
        val callbacks = runCatching { methodsOf("playback/ui/SlidingPlayerController\$1") }.getOrNull()
        callbacks.orEmpty().filter { it.returnType == "V" && it.accessFlags and 8 == 0 }.forEach { method ->
            when (method.parameterTypes.map { it.toString() }) {
                listOf("I", VIEW_TYPE) -> method.addInstructions(0,
                    "invoke-static/range {p1 .. p2}, $OPTIONS->sheetState(I$VIEW_TYPE)V")
                listOf(VIEW_TYPE, "F") -> method.addInstructions(0,
                    "invoke-static/range {p1 .. p2}, $OPTIONS->sheetSlide(${VIEW_TYPE}F)V")
            }
        }
        // During Feed hide, the controller clamps every negative slide to zero
        // before dispatching it to all the PlayerFragment presenters.
        runCatching { methodsOf("playback/visual/ui/PlayerFragment") }.getOrNull()
            ?.singleOrNull { m ->
                m.returnType == "V" && m.accessFlags and 8 == 0 &&
                    m.parameterTypes.map { it.toString() } == listOf("F") &&
                    (m.implementation?.registerCount ?: 0) > 2 &&
                    m.instructions.any {
                        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == "Ljava/lang/Iterable;" && ref.name == "forEach"
                    }
            }?.let { m ->
                m.addInstructionsWithLabels(0, """
                    invoke-static/range {p0 .. p1}, $OPTIONS->repeatCollapsed(Ljava/lang/Object;F)Z
                    move-result v0
                    if-eqz v0, :dispatch
                    return-void
                """.trimIndent(), ExternalLabel("dispatch", m.getInstruction(0)))
            }
        // Only the secondary artwork layer. Keep the actual artwork, pager and actions.
        runCatching { methodsOf("features/feed/ui/components/following/FeedArtworkBackgroundKt") }
            .getOrNull()?.filter { m ->
                m.returnType == "V" && m.accessFlags and 8 != 0 &&
                    m.parameterTypes.map { it.toString() } == listOf("I", "Landroidx/compose/runtime/Composer;",
                        "Landroidx/compose/ui/Modifier;", "Ljava/lang/String;", "Z") &&
                    (m.implementation?.registerCount ?: 0) > 5 &&
                    m.instructions.any {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)
                            ?.definingClass?.endsWith("/SingletonAsyncImageKt;") == true
                    }
            }?.forEach { it.addInstructions(0, "return-void") }
        // R8 merges player and other share sheets into anonymous functions outside
        // the SoundCloud namespace. Find the Compose call instead of guessing owners.
        val recipientBar = "${APP_ROOT}ui/components/compose/social/SendToBarKt;"
        val owners = mutableSetOf<String>()
        classDefForEach { cls ->
            if (cls.methods.any { method ->
                method.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_STATIC_RANGE || ins.opcode == Opcode.INVOKE_STATIC) &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == recipientBar
                } == true
            }) owners += cls.type
        }
        for (owner in owners) {
            for (method in mutableClassDefBy(owner).methods) {
                if (method.implementation == null) continue
                val sheetCode = method.instructions.toList()
                sheetCode.forEachIndexed { index, ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    if ((ins.opcode == Opcode.INVOKE_STATIC_RANGE || ins.opcode == Opcode.INVOKE_STATIC)
                        && ref?.definingClass == recipientBar
                        && ref.returnType == "V" && ref.parameterTypes.firstOrNull()?.toString() == "Ljava/util/List;"
                        && ref.parameterTypes.any { it.toString().endsWith("/Composer;") })
                    {
                        method.replaceInstruction(index, "nop")
                        // The title has its own conditional Compose group after SendToBar.
                        // Use its existing empty branch so Composer bookkeeping stays paired.
                        val empty = (index+1 until minOf(index+6, sheetCode.size)).firstOrNull { pos ->
                            val call = (sheetCode[pos] as? ReferenceInstruction)?.reference as? MethodReference
                            call?.definingClass == "Ljava/util/Collection;" && call.name == "isEmpty"
                        } ?: return@forEachIndexed
                        val result = sheetCode.getOrNull(empty+1) as? OneRegisterInstruction ?: return@forEachIndexed
                        val jump = sheetCode.getOrNull(empty+2) as? OneRegisterInstruction ?: return@forEachIndexed
                        if (result.opcode == Opcode.MOVE_RESULT && jump.opcode == Opcode.IF_NEZ &&
                            result.registerA == jump.registerA &&
                            sheetCode.drop(empty+3).take(4).any {
                                val field = (it as? ReferenceInstruction)?.reference as? FieldReference
                                field?.name == "share" && field.type == "I"
                            }) {
                            method.replaceInstruction(empty+1, "const/16 v${result.registerA}, 0x1")
                        }
                    }
                }
            }
        }
        for (owner in listOf("SlidingPlayerController\$1", "MiniPlayerLargeScreenSlider", "PlayerOverlayBackgroundBehavior")) {
            val slider = runCatching { methodsOf("playback/ui/$owner") }.getOrNull() ?: continue
            for (method in slider) {
                if (method.implementation == null) continue
                val callback = owner.startsWith("Sliding")
                if (callback && (method.returnType != "V" ||
                        method.parameterTypes.map { it.toString() } != listOf(VIEW_TYPE, "F"))) continue
                val code = method.instructions.toList()
                code.forEachIndexed { index, ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL || ins !is FiveRegisterInstruction ||
                        ins.registerCount != 2) return@forEachIndexed
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@forEachIndexed
                    val target = when {
                        owner == "PlayerOverlayBackgroundBehavior" && ref.definingClass == VIEW_TYPE &&
                            ref.name == "setAlpha" && ref.parameterTypes.singleOrNull()?.toString() == "F" ->
                            "slideAlpha(Landroid/view/View;F)V"
                        ref.definingClass == VIEW_TYPE && ref.name == "setLayoutParams" ->
                            "slideLayout(Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V"
                        ref.definingClass.endsWith("/AppCompatActivity;") && ref.name == "findViewById"
                            && ref.returnType == VIEW_TYPE -> "slideView(Landroid/app/Activity;I)Landroid/view/View;"
                        ref.definingClass == "Landroid/view/Window;" && ref.name == "setStatusBarColor" ->
                            "slideStatus(Landroid/view/Window;I)V"
                        else -> return@forEachIndexed
                    }
                    method.replaceInstruction(index, "invoke-static {v${ins.registerC}, v${ins.registerD}}, $OPTIONS->$target")
                }
                if (!callback) continue
                // Keep every native slide callback, including the final collapsed state.
                val clamp = code.indices.singleOrNull { i ->
                    val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Ljava/lang/Math;" && ref.name == "max" && ref.returnType == "F"
                        && code.getOrNull(i+1)?.opcode == Opcode.MOVE_RESULT
                        && code.getOrNull(i+2)?.opcode == Opcode.IGET_OBJECT
                } ?: continue
                val value = (code[clamp+1] as OneRegisterInstruction).registerA
                val field = code[clamp+2] as TwoRegisterInstruction
                val controller = field.registerB
                // The host computes width/margin, then repeatedly builds view collections
                // and writes identical dimensions. Skip only that block, before clamping.
                fun refAt(i: Int) = (code.getOrNull(i) as? ReferenceInstruction)?.reference as? MethodReference
                val start = code.indices.singleOrNull { i ->
                    val ref = refAt(i)
                    ref?.definingClass == "${APP_ROOT}playback/ui/MiniPlayerLargeScreenSlider;" &&
                        ref.parameterTypes.map { it.toString() } == listOf("${APP_ROOT}ui/main/MainActivity;", "I") &&
                        code[i].opcode == Opcode.INVOKE_STATIC && code.getOrNull(i-1)?.opcode == Opcode.SUB_INT_2ADDR
                } ?: continue
                val call = code[start] as? FiveRegisterInstruction ?: continue
                val sub = code[start-1] as TwoRegisterInstruction
                val end = clamp-4
                if (end <= start+3 || code[end].opcode != Opcode.CONST_HIGH16 ||
                    (code[end] as? WideLiteralInstruction)?.wideLiteral != 0x3f800000L ||
                    refAt(end+1)?.name != "min" || refAt(end+1)?.returnType != "F" ||
                    code[start+2].opcode != Opcode.MOVE_RESULT_OBJECT ||
                    code[start+3].opcode != Opcode.INVOKE_STATIC ||
                    call.registerD != sub.registerA) continue
                val temp = (code[start+2] as OneRegisterInstruction).registerA
                // Restrict to the verified register layout. v2 is dead on both edges.
                if (temp != 2 || value != 11 || call.registerC != 9 || sub.registerA != 3 ||
                    sub.registerB != 0 || controller != 10 || (code[end] as OneRegisterInstruction).registerA != 0 ||
                    (code[end+1] as? FiveRegisterInstruction)?.registerC != value) continue
                method.addInstructionsWithLabels(start, """
                    invoke-static {v9, v0, v3, v11}, $OPTIONS->reuseGeometry(Landroid/app/Activity;IIF)Z
                    move-result v2
                    if-nez v2, :dispatchExpansion
                """.trimIndent(), ExternalLabel("dispatchExpansion", method.getInstruction(end)))
            }
        }
    }
}

val soundCloudPlayerMenuPatch = bytecodePatch(
    name = "Hide player menu items",
    description = "Choose which track actions to hide in Patch Menu.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(soundCloudMenuPatch)
    execute {
        val ctor = methodsOf("features/bottomsheet/base/BottomSheetViewModel\$MenuData").single {
            it.name == "<init>" && it.parameterTypes.size == 6 &&
                it.parameterTypes.takeLast(2).map { type -> type.toString() } == listOf("Ljava/util/List;", "Z") &&
                it.parameterTypes.first().toString().endsWith("/BottomSheetHeader;")
        }
        ctor.addInstructions(0, """
            invoke-static/range {p5 .. p5}, $OPTIONS->filterActions(Ljava/util/List;)Ljava/util/List;
            move-result-object p5
        """.trimIndent())
        installSoundCloudOption("PlayerMenu")
    }
}

val soundCloudLibraryPatch = bytecodePatch(
    name = "Hide library items",
    description = "Choose which Library links and sections to hide in Patch Menu.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(soundCloudMenuPatch)
    execute {
        val keys = linkedSetOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith("${LIBRARY}LibraryLinkItem") || cls.type == "${LIBRARY}LibraryHeaderItem;") {
                for (method in cls.methods) for (ins in method.implementation?.instructions ?: continue) {
                    val field = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (field.name.startsWith("library_preview_") && !field.name.endsWith("_label")) keys.add(field.name)
                }
            }
        }
        val sections = mapOf(
            "playlistimport/PlaylistImportBannerMiniKt" to "Transfer",
            "playlistimport/PlaylistImportBannerKt" to "Transfer",
            "main/ui/LibraryPlayHistorySectionKt" to "History",
            "main/ui/LibraryRecentlyPlayedSectionKt" to "Recent",
        )
        for ((owner, key) in sections) {
            val methods = runCatching { methodsOf("features/library/$owner") }.getOrNull() ?: continue
            methods.filter { m -> m.returnType == "V" && m.parameterTypes.any { it.toString().endsWith("/Composer;") } }
                .forEach { it.guard("invoke-static {}, $OPTIONS->hide$key()Z") }
        }
        val legacy = runCatching { methodsOf("features/library/LibraryHeaderItem") }.getOrNull()
        legacy?.filter { it.name == "<init>" }?.forEach { m ->
            m.beforeReturn(Opcode.RETURN_VOID) {
                "invoke-static/range {p0 .. p0}, $OPTIONS->legacy($VIEW_TYPE)V"
            }
        }
        for ((owner, key) in mapOf("PlaylistImportMiniBannerRenderer" to "Transfer",
            "PlaylistImportRenderer" to "Transfer", "playhistory/PlayHistoryBucketRenderer" to "History")) {
            val methods = runCatching { methodsOf("features/library/$owner") }.getOrNull() ?: continue
            methods.filter { it.returnType.endsWith("/ScViewHolder;") }.forEach { m ->
                m.beforeReturn(Opcode.RETURN_OBJECT) { r ->
                    "invoke-static/range {v$r .. v$r}, $OPTIONS->legacy$key(Ljava/lang/Object;)V"
                }
            }
        }
        require(keys.isNotEmpty()) { "No SoundCloud library links found" }
        installSoundCloudOption("Library", keys)
    }
}

val soundCloudSettingsPatch = bytecodePatch(
    name = "Hide settings items",
    description = "Choose which rows to hide in SoundCloud Settings from Patch Menu.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(soundCloudMenuPatch)
    execute {
        val keys = linkedSetOf("more_subscription")
        methodsOf("settings/main/SettingsScreenKt").filter { it.implementation != null }.forEach { m ->
            for (ins in m.instructions) {
                val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (ref.definingClass.endsWith("/R\$string;")) keys.add(ref.name)
            }
        }
        methodsOf("settings/main/components/SubscriptionRowKt").filter { m ->
            m.returnType == "V" && m.parameterTypes.any { it.toString().endsWith("/Composer;") }
        }.forEach { it.guard("invoke-static {}, $OPTIONS->hideSubscription()Z") }
        keys.removeAll(setOf("display_force_ad_testing", "force_ad_testing", "settings_dev_drawer"))
        installSoundCloudOption("Settings", keys)
    }
}

val soundCloudTabsPatch = bytecodePatch(
    name = "Hide navigation tabs",
    description = "Choose which bottom navigation items to hide in Patch Menu. Home remains accessible.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(soundCloudMenuPatch)
    execute {
        installSoundCloudOption("Tabs")
    }
}
