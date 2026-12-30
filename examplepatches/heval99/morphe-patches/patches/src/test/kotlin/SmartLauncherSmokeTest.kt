import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.template.patches.smartlauncher.lock.APP_MENU_WHILE_LOCKED
import app.template.patches.smartlauncher.lock.LOCK_HOME_EDITING_FEATURES
import app.template.patches.smartlauncher.misc.promotions.configParameterRegisters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

private const val PKG = "ginlemon.flowerfree"
private const val EXTENSION = "Lapp/template/extension/smartlauncher"
private const val FIREBASE_ANALYTICS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"

class SmartLauncherSmokeTest {

    @TempDir
    lateinit var workDir: File

    /** Register index of p[n] (p0 = this in an instance method). */
    private fun Method.p(n: Int): Int {
        val ins = params().sumOf { if (it == "J" || it == "D") 2 else 1 } + 1
        return implementation!!.registerCount - ins + n
    }

    @Test
    fun `all Smart Launcher patches apply and hook every site`() {
        val root = repoRoot()
        val apk = File(root, "apks/smartlauncher/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "6.6 build 031",
            patchNames = setOf(
                "Disable telemetry",
                "Hide promotions",
                "Spoof signature",
                "Enable Premium",
                "Fix Galaxy Buds3 Pro widget",
                "Hide hidden apps entry",
                "Longer calendar look-ahead",
                "Shorter random wallpaper interval",
                "Patch settings",
                "App menu while locked",
                "Lock home screen editing again",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            versionCode = 660310,
        )
        // 0. Spoof signature: the extension carries the Play certificate (SHA-1 is the second constant
        //    the app compares against) and no direct getPackageInfo(String, ..) call is left.
        assertSpoofSignature(classes, PKG, "dfaab993de750d7b5430bbd4217472311d94f9d0")
        val methods = classes.flatMap { cls -> cls.methods.map { cls to it } }

        // 1. Analytics switch: no-arg boolean that reads FirebaseAnalytics.a and calls
        //    Boolean.valueOf. False is loaded into valueOf's argument register right before the
        //    call, and that register is the one returned.
        val switches = methods.filter { (_, m) ->
            m.returnType == "Z" && m.params().isEmpty() && m.implementation != null &&
                m.instructions().any { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == FIREBASE_ANALYTICS } &&
                m.instructions().any { it.methodRef()?.let { r -> r.definingClass == "Ljava/lang/Boolean;" && r.name == "valueOf" } == true }
        }
        assertEquals(1, switches.size, "expected exactly one analytics switch, found ${switches.map { it.second.name }}")
        val switch = switches.single().second.instructions()
        val valueOf = switch.indexOfFirst { it.methodRef()?.name == "valueOf" }
        val arg = (switch[valueOf] as FiveRegisterInstruction).registerC
        val load = switch[valueOf - 1]
        assertTrue(
            load.opcode == Opcode.CONST_16 && (load as OneRegisterInstruction).registerA == arg &&
                (load as NarrowLiteralInstruction).narrowLiteral == 0,
            "analytics switch does not load false into valueOf's argument (v$arg) before the call"
        )
        val returned = switch.last { it.opcode == Opcode.RETURN } as OneRegisterInstruction
        assertEquals(arg, returned.registerA, "analytics switch returns a different register than the one forced false")

        // 2. FirebaseAnalytics.logEvent: the (String, Bundle) void returns at once.
        val logEvent = classes.single { it.type == FIREBASE_ANALYTICS }.methods.filter {
            it.returnType == "V" && it.params() == listOf("Ljava/lang/String;", "Landroid/os/Bundle;")
        }.single()
        assertEquals(Opcode.RETURN_VOID, logEvent.instructions().first().opcode, "logEvent does not return at once")

        // 3. Crashlytics setter: (Z)V holding the collection key; its boolean parameter is zeroed first.
        val setters = methods.filter { (_, m) ->
            m.returnType == "V" && m.params() == listOf("Z") && m.implementation != null &&
                m.instructions().any { it.stringRef() == "firebase_crashlytics_collection_enabled" } &&
                m.instructions().any { it.methodRef()?.name == "putBoolean" }
        }
        assertEquals(1, setters.size, "expected exactly one Crashlytics collection setter, found ${setters.size}")
        val setter = setters.single().second
        val zero = setter.instructions().first()
        assertTrue(
            zero.opcode == Opcode.CONST_16 && (zero as OneRegisterInstruction).registerA == setter.p(1) &&
                (zero as NarrowLiteralInstruction).narrowLiteral == 0,
            "Crashlytics setter does not zero its boolean parameter at entry; first is ${zero.opcode}"
        )

        // 4. Remote config class (found by its toString prefix): the constructor starts by zeroing the
        //    rating, scheduled promo, seasonal promo, survey tip and Pro banner booleans (p6, p12,
        //    p13, p25, p28 in this build) and blanking the periodic schedule (p16), then runs the
        //    original body (super constructor next).
        val config: ClassDef = classes.single { cls ->
            cls.methods.any { m ->
                m.name == "toString" && m.instructions().any { it.stringRef()?.startsWith("SLConfig(isDefaultConfig=") == true }
            }
        }
        val init = config.methods.single { it.name == "<init>" }
        val toString = config.methods.single {
            it.name == "toString" && it.instructions().any { insn -> insn.stringRef()?.startsWith("SLConfig(isDefaultConfig=") == true }
        }
        val registers = configParameterRegisters(toString, init)
        val expectedBooleans = listOf(
            "isRatingActivityEnabled",
            "isScheduledPromoEnabled",
            "isSeasonalPromoEnabled",
            "showSurveyTip",
            "enableProBanner",
        ).map { property ->
            val (register, type) = registers[property] ?: error("$property missing from the config")
            assertEquals("Z", type, "$property is not a boolean")
            register
        }.toSet()
        val schedule = registers["periodicPromoSchedule"]?.first
            ?: error("periodicPromoSchedule missing from the config")

        val head = init.instructions().take(6)
        val booleans = head.filter { it.opcode == Opcode.CONST_16 }
            .associate { (it as OneRegisterInstruction).registerA to (it as NarrowLiteralInstruction).narrowLiteral }
        assertEquals(expectedBooleans, booleans.keys, "wrong boolean parameters zeroed")
        assertTrue(booleans.values.all { it == 0 }, "a promotion boolean is not forced to false")
        val blank = head.single { it.opcode == Opcode.CONST_STRING } as OneRegisterInstruction
        assertEquals(schedule, blank.registerA, "periodic promo schedule parameter is not the one blanked")
        assertEquals("", (blank as ReferenceInstruction).reference.let { (it as StringReference).string })
        // The stock body follows the six overwrites unchanged (6.6 build 031 starts it with an
        // invoke-virtual/range, earlier builds with the super constructor).
        val stockInit = StockMethods.find(init) ?: error("stock SLConfig constructor not found")
        assertEquals(stockInit.implementation!!.registerCount, init.implementation!!.registerCount, "SLConfig constructor register count changed")
        assertEquals(
            stockInit.instructions().map { it.opcode },
            init.instructions().drop(6).map { it.opcode },
            "constructor body does not follow the overwrites",
        )

        // The paywall and leaving-premium parameters are not overwritten.
        val paywall = registers["isLeavingPremiumExperienceEnabled"]?.first
        assertTrue(
            paywall == null || init.instructions().take(6).none { (it as? OneRegisterInstruction)?.registerA == paywall },
            "isLeavingPremiumExperienceEnabled must be left alone"
        )

        // 5. Enable Premium: the PurchasableItems initializer sets the lifetime item and fires the
        //    access-changed broadcast; the licence refresh cannot revoke it.
        val premiumCtors = methods.map { it.second }.filter { m ->
            m.name == "<clinit>" &&
                m.instructions().any { it.stringRef() == "unlockpro" } &&
                m.instructions().any { it.stringRef() == "lifetime" }
        }
        val premiumCtor = premiumCtors.singleOrNull()
            ?: error("expected one PurchasableItems initializer, found ${premiumCtors.map { it.definingClass }}")
        val ctorCalls = premiumCtor.instructions().mapNotNull { it.methodRef() }
        assertTrue(
            ctorCalls.any { ref ->
                ref.parameterTypes.isEmpty() && ref.returnType == "Lginlemon/flower/App;"
            },
            "the lifetime item is not set through the app getter"
        )
        assertTrue(
            ctorCalls.any { ref ->
                ref.returnType == "V" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Z")
            },
            "the lifetime item's setter was not called"
        )
        val hasChanged = methods.map { it.second }.filter { m ->
            m.definingClass == premiumCtor.definingClass &&
                m.instructions().any { it.stringRef() == "ginlemon.action.hasPremiumAccessChanged" }
        }.singleOrNull() ?: error("expected one hasPremiumAccessChanged method in ${premiumCtor.definingClass}")
        assertTrue(
            ctorCalls.any { ref ->
                ref.definingClass == hasChanged.definingClass && ref.name == hasChanged.name &&
                    ref.parameterTypes.map(CharSequence::toString) ==
                    hasChanged.params()
            },
            "the premium access-changed broadcast is not fired"
        )

        // Found like the patch finds it: the first parameter is R8-renamed (Lk19; in 026, La79; in 029).
        val refreshes = methods.map { it.second }.filter { m ->
            val p = m.params()
            m.returnType == "V" && p.size == 4 && p[0].startsWith("L") &&
                p.drop(1) == listOf("Ljava/util/ArrayList;", "Z", "Lginlemon/flower/App;") &&
                m.instructions().any { it.stringRef() == "billing_legacy_grants" }
        }
        val refresh = refreshes.singleOrNull()
            ?: error("expected one licence refresh, found ${refreshes.map { "${it.definingClass}->${it.name}" }}")
        val revoke = refresh.instructions().first()
        assertEquals(
            refresh.p(3),
            (revoke as OneRegisterInstruction).registerA,
            "the licence refresh does not zero its revoke flag",
        )
        assertTrue(
            revoke.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16) && (revoke as NarrowLiteralInstruction).narrowLiteral == 0,
            "the licence refresh's revoke flag is not false",
        )

        // 6. Fix Galaxy Buds3 Pro widget: both stock config launches go through the extension, the
        //    size publisher reports only the current measurement and invalidation keeps it.
        val configuration = "Lapp/template/extension/smartlauncher/WidgetConfiguration;"
        val configLaunches = methods.filter { (_, m) ->
            m.instructions().any { insn ->
                insn.methodRef()?.let { ref ->
                    ref.definingClass == configuration && ref.name == "startConfiguration"
                } == true
            }
        }
        assertEquals(2, configLaunches.size, "expected two patched widget config launches, found ${configLaunches.size}")
        for ((cls, method) in configLaunches) {
            assertTrue(
                method.instructions().none { it.methodRef()?.name == "startAppWidgetConfigureActivityForResult" },
                "${cls.type}->${method.name} still calls the stock config launch",
            )
        }

        val sizing = "Lapp/template/extension/smartlauncher/WidgetSizing;"
        // Found like the patch finds them, without R8 names (026: Lhec;/Laac;, 029: Lvpc;/Le8c;).
        val sizeUpdate = methods.map { it.second }.single { m ->
            m.returnType == "V" && m.params().size == 6 &&
                m.instructions().any { it.stringRef() == "Cannot update widget size" }
        }
        val sizeInstructions = sizeUpdate.instructions()
        val updateIndex = sizeInstructions.indexOfFirst { insn ->
            insn.methodRef()?.let { ref ->
                ref.definingClass == sizing && ref.name == "updateBudsSize"
            } == true
        }
        assertTrue(updateIndex >= 0, "the size publisher is not wrapped")
        assertTrue(updateIndex + 3 < sizeInstructions.size, "the size wrapper is truncated")
        assertEquals(Opcode.MOVE_RESULT, sizeInstructions[updateIndex + 1].opcode, "the size wrapper result is not read")
        assertEquals(Opcode.IF_EQZ, sizeInstructions[updateIndex + 2].opcode, "the size wrapper result is not branched on")
        assertEquals(Opcode.RETURN_VOID, sizeInstructions[updateIndex + 3].opcode, "the Buds size path does not return before the stock path")

        val invalidation = methods.map { it.second }.single { m ->
            m.name == "invokeSuspend" && m.params() == listOf("Ljava/lang/Object;") &&
                m.instructions().any { it.stringRef() == "appWidgetSizes" }
        }
        assertTrue(
            invalidation.instructions().any { insn ->
                insn.methodRef()?.let { ref ->
                    ref.definingClass == sizing && ref.name == "invalidateWidgetSize"
                } == true
            },
            "the size invalidation is not wrapped",
        )
        assertTrue(
            invalidation.instructions().none { it.methodRef()?.name == "updateAppWidgetOptions" },
            "the stock size invalidation is still called",
        )

        // 7. Hide hidden apps entry. The old menu builder no longer adds the row built from the
        //    action string; the Compose builder nulls the button unless the list is open and
        //    drops an empty group; the extension opener calls the drawer panel; the Drawer
        //    constructor attaches the title listener.
        val legacyMenu = methods.map { it.second }.filter { m ->
            m.returnType == "Ljava/util/LinkedList;" && m.params() == listOf("I", "Z") &&
                m.instructions().any { it.stringRef() == "ginlemon.flower.action_show_hidden_apps" }
        }.singleOrNull() ?: error("expected one legacy drawer menu builder")
        val legacyCode = legacyMenu.instructions()
        val rowAt = legacyCode.indexOfFirst { it.stringRef() == "ginlemon.flower.action_show_hidden_apps" }
        assertTrue(
            legacyCode.subList(rowAt, rowAt + 3).none { it.methodRef()?.name == "add" },
            "the legacy hidden apps row is still added to the menu",
        )
        // The other rows are still added (the Private Space row right before it).
        assertTrue(
            legacyCode.subList(0, rowAt).any { it.methodRef()?.name == "add" },
            "the legacy menu lost its other rows",
        )

        val menuEnum = methods.map { it.second }.single { m ->
            m.name == "<clinit>" && m.instructions().any { it.stringRef() == "AccessHiddenApps" }
        }
        fun enumField(name: String): FieldReference {
            val at = menuEnum.instructions().indexOfFirst { it.stringRef() == name }
            return menuEnum.instructions().drop(at).first { it.opcode == Opcode.SPUT_OBJECT }.fieldRef()!!
        }
        val access = enumField("AccessHiddenApps")
        val exit = enumField("ExitHiddenApps")
        val builders = methods.map { it.second }.filter { m ->
            m.definingClass != menuEnum.definingClass &&
                m.instructions().any { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.name == access.name && it.fieldRef()?.definingClass == access.definingClass }
        }
        assertEquals(1, builders.size, "expected one Compose menu builder")
        val builderCode = builders.single().instructions()
        val accessAt = builderCode.indexOfFirst { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.name == access.name }
        val buttonCall = (accessAt until builderCode.size).first { builderCode[it].opcode == Opcode.INVOKE_DIRECT_RANGE }
        val buttonRegister = (builderCode[buttonCall] as RegisterRangeInstruction).startRegister
        // Mode check, then the button register is nulled, all before the entry array.
        assertEquals(Opcode.IF_NEZ, builderCode[buttonCall + 1].opcode, "no hidden-mode check before the entry array")
        assertEquals(Opcode.CONST_4, builderCode[buttonCall + 2].opcode)
        assertEquals(buttonRegister, (builderCode[buttonCall + 2] as OneRegisterInstruction).registerA, "the nulled register is not the button")
        assertEquals(0, (builderCode[buttonCall + 2] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.FILLED_NEW_ARRAY, builderCode[buttonCall + 3].opcode, "the entry array does not follow the guard")
        // The guard only skips the null when the mode flag is set: it reads the register the
        // iget-boolean of the mode choice filled, which is the one before the Exit/Access choice.
        val exitAt = builderCode.indexOfFirst { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.name == exit.name }
        assertEquals(Opcode.IGET_BOOLEAN, builderCode[exitAt - 2].opcode)
        assertEquals(
            (builderCode[exitAt - 2] as OneRegisterInstruction).registerA,
            (builderCode[buttonCall + 1] as OneRegisterInstruction).registerA,
            "the guard does not test the hidden-mode flag",
        )
        // An empty group is nulled: List.isEmpty before the group constructor's next instruction.
        val groupAt = (buttonCall + 3 until builderCode.size).first {
            builderCode[it].opcode == Opcode.INVOKE_DIRECT && builderCode[it].methodRef()?.name == "<init>"
        }
        assertEquals("isEmpty", builderCode[groupAt + 1].methodRef()?.name, "the empty-group check is missing")
        assertEquals(Opcode.MOVE_RESULT, builderCode[groupAt + 2].opcode)
        assertEquals(Opcode.IF_EQZ, builderCode[groupAt + 3].opcode)
        assertEquals(Opcode.CONST_4, builderCode[groupAt + 4].opcode)
        assertEquals(
            (builderCode[groupAt] as FiveRegisterInstruction).registerC,
            (builderCode[groupAt + 4] as OneRegisterInstruction).registerA,
            "the nulled register is not the group",
        )

        val ext = "Lapp/template/extension/smartlauncher/HiddenApps;"
        val opener = classes.single { it.type == ext }.methods.single { it.name == "openHiddenApps" }
        val openerCode = opener.instructions()
        assertEquals(Opcode.CHECK_CAST, openerCode[0].opcode, "the opener placeholder is not rewritten")
        val panelGetter = openerCode[1].methodRef() ?: error("the opener does not read the drawer panel")
        assertEquals("Lginlemon/flower/panels/drawer/view/Drawer;", panelGetter.definingClass)
        assertEquals("Lginlemon/flower/panels/drawer/DrawerPanel;", panelGetter.returnType)
        val panelOpener = openerCode[4].methodRef() ?: error("the opener does not call the panel")
        assertEquals("Lginlemon/flower/panels/drawer/DrawerPanel;", panelOpener.definingClass)
        assertEquals("V", panelOpener.returnType)
        // The called method is the one that asks for the PIN: it carries the passwordManager check.
        val panelClass = classes.single { it.type == "Lginlemon/flower/panels/drawer/DrawerPanel;" }
        assertTrue(
            panelClass.methods.single { it.name == panelOpener.name && it.params().isEmpty() }
                .instructions().any { it.stringRef() == "passwordManager" },
            "the opener does not call the PIN-keeping DrawerPanel method",
        )

        val drawerConstructor = classes.single { it.type == "Lginlemon/flower/panels/drawer/view/Drawer;" }
            .methods.single { it.name == "<init>" && it.params() == listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;") }
        val ctorCode = drawerConstructor.instructions()
        val attachAt = ctorCode.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == ext && r.name == "attach" } == true }
        assertTrue(attachAt > 0, "the Drawer constructor does not attach the title listener")
        assertEquals(Opcode.RETURN_VOID, ctorCode[attachAt + 1].opcode, "the listener is not attached at the end of the constructor")
        val titleLoad = ctorCode[attachAt - 1]
        assertEquals(Opcode.IGET_OBJECT, titleLoad.opcode)
        assertEquals("Landroid/widget/TextView;", titleLoad.fieldRef()?.type)
        // 6.6 build 031: the constructor has 19 registers (p0 = v16), so `this` is first copied to v1
        // with move-object/from16; the field read and the call both use that copy.
        val thisCopy = ctorCode[attachAt - 2]
        assertEquals(Opcode.MOVE_OBJECT_FROM16, thisCopy.opcode, "this is not copied before the title read")
        assertEquals(drawerConstructor.p(0), (thisCopy as TwoRegisterInstruction).registerB, "the copied register is not this")
        assertEquals(thisCopy.registerA, (titleLoad as TwoRegisterInstruction).registerB, "the title is not read from the copy of this")
        val attachCall = ctorCode[attachAt] as FiveRegisterInstruction
        assertEquals(listOf(titleLoad.registerA, thisCopy.registerA), listOf(attachCall.registerC, attachCall.registerD), "attach does not get (title, this)")
        // The field is the one findViewById(id/action_title) is stored into.
        val titleStore = ctorCode.first { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.type == "Landroid/widget/TextView;" }
        assertEquals(titleStore.fieldRef()?.name, titleLoad.fieldRef()?.name, "the listener is attached to another field")
        assertTrue(
            ctorCode.any { it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == 0x7f0a004e },
            "id/action_title is not loaded by the Drawer constructor",
        )

        // 8. Settings defaults in the registry's static initializer: each patched constructor call gets its
        //    constant argument set right before it and the stock constant restored right after it.
        val registry = methods.single { (_, m) ->
            m.name == "<clinit>" && m.implementation != null &&
                m.instructions().any { it.stringRef() == "pref_calendar_look_ahead_hours" } &&
                m.instructions().any { it.stringRef() == "feedRssBeakyNewsBannerDismissed" }
        }.second
        val swapped = mutableListOf<Int>()
        fun assertSwap(method: Method, invokeAt: Int, argument: Int, stockValue: Int, newValue: Int, label: String) {
            val code = method.instructions()
            val register = when (val call = code[invokeAt]) {
                is FiveRegisterInstruction -> listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG)[argument]
                is RegisterRangeInstruction -> call.startRegister + argument
                else -> error("$label: not an invoke")
            }
            val before = code[invokeAt - 1]
            val after = code[invokeAt + 1]
            assertEquals(Opcode.CONST, before.opcode, "$label: no const before the call")
            assertEquals(register, (before as OneRegisterInstruction).registerA, "$label: the const sets another register")
            assertEquals(newValue, (before as NarrowLiteralInstruction).narrowLiteral, "$label: wrong value")
            assertEquals(Opcode.CONST, after.opcode, "$label: the stock value is not restored")
            assertEquals(register, (after as OneRegisterInstruction).registerA, "$label: the restore sets another register")
            assertEquals(stockValue, (after as NarrowLiteralInstruction).narrowLiteral, "$label: the restore is not the stock value")
            swapped += invokeAt - 1
            swapped += invokeAt + 1
        }
        fun settingCall(key: String): Int {
            val code = registry.instructions()
            val at = code.indexOfFirst { it.opcode == Opcode.CONST_STRING && it.stringRef() == key }
            assertTrue(at >= 0, "no $key in the registry")
            return (at + 1 until at + 8).first { code[it].opcode == Opcode.INVOKE_DIRECT && code[it].methodRef()?.name == "<init>" }
        }
        // 8. Hide promotions: the Beaky News banner and tip start out dismissed.
        assertSwap(registry, settingCall("feedRssBeakyNewsBannerDismissed"), 2, 0, 1, "Beaky News banner")
        assertSwap(registry, settingCall("feedRssBeakyNewsTipDismissed"), 2, 0, 1, "Beaky News tip")
        // Stock: those arguments really are false at the call (the registers are set once and reused, no backward jump).
        val stockRegistry = StockMethods.find(registry) ?: error("stock registry not found")
        val registryShape = registry.instructions().filterIndexed { i, _ -> i !in swapped }
        assertEquals(stockRegistry.instructions().map { it.opcode }, registryShape.map { it.opcode }, "the registry changed beyond the two swaps")
        run {
            val stockCode = stockRegistry.instructions()
            fun stockArgument(key: String, argument: Int): Int {
                val at = stockCode.indexOfFirst { it.opcode == Opcode.CONST_STRING && it.stringRef() == key }
                val call = (at + 1 until at + 8).first { stockCode[it].opcode == Opcode.INVOKE_DIRECT }
                val register = (stockCode[call] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE)[argument] }
                val writes = stockCode.take(call).filter { (it as? OneRegisterInstruction)?.registerA == register && it.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) }
                return (writes.last() as NarrowLiteralInstruction).narrowLiteral
            }
            assertEquals(0, stockArgument("feedRssBeakyNewsBannerDismissed", 2), "stock Beaky banner default")
            assertEquals(0, stockArgument("feedRssBeakyNewsTipDismissed", 2), "stock Beaky tip default")
        }

        // 10. Longer calendar look-ahead: the calendar widget's look-ahead slider (string/prefCalendarLookaheadDaysTitle,
        //     7..21 days in steps of 7) now ends at 91; its minimum, step and the widget's default stay stock.
        val lookAheadTitle = 0x7f13061d
        val sliders = methods.filter { (_, m) ->
            m.implementation != null && m.instructions().any { it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == lookAheadTitle }
        }.map { it.second }
        assertEquals(1, sliders.size, "methods loading the look-ahead title: ${sliders.map { "${it.definingClass}->${it.name}" }}")
        val slider = sliders.single()
        val sliderCode = slider.instructions()
        val titleAt = sliderCode.indexOfFirst { it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == lookAheadTitle }
        val sliderRow = (titleAt + 1 until titleAt + 10).first { sliderCode[it].opcode == Opcode.INVOKE_DIRECT_RANGE }
        val rowCall = sliderCode[sliderRow] as RegisterRangeInstruction
        assertEquals(8, rowCall.registerCount, "the slider row does not take 7 arguments")
        assertEquals(rowCall.startRegister + 2, (sliderCode[titleAt] as OneRegisterInstruction).registerA, "the title is not the row's title argument")
        swapped.clear()
        assertSwap(slider, sliderRow, 4, 21, 91, "look-ahead maximum")
        fun rangeLiteral(argument: Int) = sliderCode.subList(0, sliderRow - 1)
            .last { (it as? OneRegisterInstruction)?.registerA == rowCall.startRegister + argument }
            .let { (it as NarrowLiteralInstruction).narrowLiteral }
        assertEquals(7, rangeLiteral(3), "the slider minimum changed")
        assertEquals(7, rangeLiteral(5), "the slider step changed")
        val stockSlider = StockMethods.find(slider) ?: error("stock calendar options not found")
        assertEquals(
            stockSlider.instructions().map { it.opcode },
            sliderCode.filterIndexed { i, _ -> i !in swapped }.map { it.opcode },
            "the calendar options changed beyond the slider maximum",
        )

        // 9. Shorter random wallpaper interval: the interval row's minimum (3600 s) becomes 900 s, the maximum stays 30 days.
        val wallpaper = methods.single { (_, m) ->
            m.implementation != null && m.instructions().any { it.stringRef() == "randomWallpaperSection" } &&
                m.instructions().any { it.stringRef() == "wallpaperCaptureNotifications" }
        }.second
        val wallpaperCode = wallpaper.instructions()
        val section = wallpaperCode.indexOfFirst { it.stringRef() == "randomWallpaperSection" }
        val row = (section + 1 until wallpaperCode.size).first {
            wallpaperCode[it].opcode == Opcode.INVOKE_DIRECT && wallpaperCode[it].methodRef()?.let { r ->
                r.name == "<init>" && r.parameterTypes.drop(1).map(CharSequence::toString) == listOf("I", "I", "I")
            } == true
        }
        swapped.clear()
        assertSwap(wallpaper, row, 3, 3600, 900, "random wallpaper minimum")
        val maxRegister = (wallpaperCode[row] as FiveRegisterInstruction).registerG
        val maxWrite = wallpaperCode.subList(0, row).last { (it as? OneRegisterInstruction)?.registerA == maxRegister }
        assertEquals(2592000, (maxWrite as NarrowLiteralInstruction).narrowLiteral, "the row's maximum changed")
        val stockWallpaper = StockMethods.find(wallpaper) ?: error("stock wallpaper settings not found")
        assertEquals(
            stockWallpaper.instructions().map { it.opcode },
            wallpaperCode.filterIndexed { i, _ -> i !in swapped }.map { it.opcode },
            "the wallpaper settings changed beyond the minimum",
        )

        assertPatchSettings(classes)
        assertAppMenuWhileLocked(classes)
        assertLockAgain(classes)
    }

    /** 11. Patch settings: the row after "Version info", its click, the registry and the manifest components. */
    private fun assertPatchSettings(classes: List<ClassDef>) {
        val entry = "$EXTENSION/SettingsEntry;"
        val methods = classes.flatMap { it.methods }.filter { it.implementation != null }
        assertMountHost(classes, "ginlemon.flower.about.info.TeamInfoActivity")

        val versionInfo = 0x7f13089e
        val builder = methods.single { m ->
            m.returnType == "V" && m.params().isEmpty() &&
                m.instructions().any { it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == versionInfo }
        }
        val code = builder.instructions()
        fun constructorAfter(index: Int) = (index until code.size).first { i ->
            code[i].opcode == Opcode.INVOKE_DIRECT && code[i].methodRef()?.params() == listOf("Ljava/lang/String;", "I", "I", "Z")
        }
        val stockRow = constructorAfter(code.indexOfFirst { it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == versionInfo })
        val visible = code.indexOfFirst { it.methodRef()?.definingClass == entry }
        assertEquals("visible", code[visible].methodRef()?.name)
        // Stock row: constructor, position + 1, iput position, add; the new block follows it.
        assertEquals(stockRow + 4, visible, "the row is not added right after the version row")
        assertEquals(Opcode.IF_EQZ, code[visible + 2].opcode)
        assertEquals(visible + 11, branchTargetOf(code, visible + 2), "a hidden row does not go on with the stock code")
        val ours = constructorAfter(visible)
        assertEquals(visible + 7, ours)
        assertEquals(code[stockRow].methodRef().toString(), code[ours].methodRef().toString(), "another row constructor")
        val stockArguments = (code[stockRow] as FiveRegisterInstruction).run { listOf(registerC, registerD, registerE, registerF, registerG) }
        val (row, title, id, icon, last) = (code[ours] as FiveRegisterInstruction).run { listOf(registerC, registerD, registerE, registerF, registerG) }
        assertEquals(stockArguments[4], last, "the row's last argument is not the stock one")
        fun writer(register: Int) = code.subList(visible + 3, ours).single { (it as? OneRegisterInstruction)?.registerA == register }
        val stockType = code.subList(0, stockRow).last { it.opcode == Opcode.NEW_INSTANCE && (it as OneRegisterInstruction).registerA == stockArguments[0] }
        assertEquals((stockType as ReferenceInstruction).reference.toString(), (writer(row) as ReferenceInstruction).reference.toString(), "another row class")
        assertEquals("Patch settings", writer(title).stringRef())
        assertEquals(0x5EE7, (writer(id) as NarrowLiteralInstruction).narrowLiteral, "row id")
        assertEquals(0x7f08024a, (writer(icon) as NarrowLiteralInstruction).narrowLiteral, "row icon")
        // Its position is the version row's plus one, in the same field, and it goes into the same list.
        val stockPosition = code[stockRow + 2] as TwoRegisterInstruction
        val step = code[ours + 1] as TwoRegisterInstruction
        assertEquals(Opcode.ADD_INT_LIT8, code[ours + 1].opcode)
        assertEquals(listOf(stockPosition.registerA, stockPosition.registerA, 1), listOf(step.registerA, step.registerB, (step as NarrowLiteralInstruction).narrowLiteral))
        assertEquals(code[stockRow + 2].fieldRef().toString(), code[ours + 2].fieldRef().toString(), "another position field")
        assertEquals(listOf(stockPosition.registerA, row), (code[ours + 2] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
        assertEquals(code[stockRow + 3].methodRef().toString(), code[ours + 3].methodRef().toString(), "the row is not added to the list")
        assertEquals(
            listOf((code[stockRow + 3] as FiveRegisterInstruction).registerC, row),
            (code[ours + 3] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) },
        )
        val stockBuilder = (StockMethods.find(builder) ?: error("stock settings list not found")).code()
        assertEquals(stockBuilder.size + 11, code.size, "the settings list changed beyond the new row")
        assertEquals(stockBuilder.take(visible), builder.code().take(visible), "the settings list changed before the new row")

        val click = methods.single { m ->
            m.definingClass == "Lginlemon/flower/preferences/prefMenu/PrefMenuActivity;" && m.returnType == "V" && m.params() == listOf("I") &&
                m.instructions().any { it.methodRef()?.definingClass == entry }
        }
        val clickCode = click.instructions()
        assertEquals("handles", clickCode[0].methodRef()?.name)
        assertEquals(listOf(click.p(0), click.p(1)), (clickCode[0] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) }, "handles does not get (activity, id)")
        assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), clickCode.subList(1, 4).map { it.opcode })
        assertEquals(4, branchTargetOf(clickCode, 2), "other rows do not run the stock code")
        assertEquals(
            (StockMethods.find(click) ?: error("stock click handler not found")).code(),
            click.code().drop(4),
            "the stock click handler changed",
        )

        val encoded = classes.single { it.type == "Lapp/template/extension/hevalcontrols/Registry;" }.methods
            .single { it.name == "encoded" }.instructions()[0].stringRef()!!.split('\n')
        val wanted = encodeRegistry(listOf(APP_MENU_WHILE_LOCKED) + LOCK_HOME_EDITING_FEATURES).split('\n')
        assertEquals(wanted.first(), encoded.first())
        assertEquals(wanted.sorted(), encoded.sorted(), "Registry.encoded()")
        assertTrue((LOCK_HOME_EDITING_FEATURES + APP_MENU_WHILE_LOCKED).none { it.default }, "a switch starts on")

        val manifestFile = workDir.walkTopDown().firstOrNull { it.name == "AndroidManifest.xml" && it.readText().contains("hevalcontrols") }
            ?: error("no decoded AndroidManifest.xml with Patch settings under $workDir")
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        fun named(tag: String, name: String) = manifest.getElementsByTagName(tag)
            .let { list -> (0 until list.length).map { list.item(it) as Element } }.single { it.getAttribute("android:name") == name }
        val provider = named("provider", "app.template.extension.hevalcontrols.InitProvider")
        assertEquals(
            listOf("$PKG.hevalcontrols", "false", "1000"),
            listOf("authorities", "exported", "initOrder").map { provider.getAttribute("android:$it") },
        )
        assertEquals("false", named("activity", "app.template.extension.hevalcontrols.ui.HevalControlsActivity").getAttribute("android:exported"))
        // #312: the accessibility service keeps the name and permission Android stored the user's choice under.
        val service = named("service", "ginlemon.flower.library.PanelActionService")
        assertEquals("android.permission.BIND_ACCESSIBILITY_SERVICE", service.getAttribute("android:permission"))
    }

    /** The lock setting's static field, set right after `new Setting("PreventChanges", false)`. */
    private fun lockField(classes: List<ClassDef>): FieldReference {
        val registry = classes.flatMap { it.methods }.single { m -> m.name == "<clinit>" && m.instructions().any { it.stringRef() == "PreventChanges" } }
        val code = registry.instructions()
        val key = code.indexOfFirst { it.stringRef() == "PreventChanges" }
        return code.drop(key).first { it.opcode == Opcode.SPUT_OBJECT }.fieldRef()!!
    }

    /** 12. App menu while locked: both long press gates, the menu's two lists, the placeholders, and the stock drag checks. */
    private fun assertAppMenuWhileLocked(classes: List<ClassDef>) {
        val menu = "$EXTENSION/LockedMenu;"
        val lock = lockField(classes)
        fun List<Instruction>.lockReads() =
            indices.filter { this[it].opcode == Opcode.SGET_OBJECT && this[it].fieldRef().toString() == lock.toString() }
        val methods = classes.filter { !it.type.startsWith("Lapp/template/") }.flatMap { it.methods }.filter { it.implementation != null }

        val gates = methods.filter { m -> m.instructions().any { it.methodRef()?.let { r -> r.definingClass == menu && r.name == "staysLocked" } == true } }
        assertEquals(2, gates.size, "long press handlers: ${gates.map { "${it.definingClass}->${it.name}" }}")
        val home = gates.single { it.name == "invokeSuspend" }
        val drawer = gates.single { it.name != "invokeSuspend" }
        for (gate in gates) {
            val code = gate.instructions()
            val at = code.indexOfFirst { it.methodRef()?.definingClass == menu }
            val call = code[at] as FiveRegisterInstruction
            assertEquals(Opcode.INVOKE_STATIC, code[at].opcode)
            // <lock>.booleanValue(); move-result vL; staysLocked(vL, item); move-result vL; if-eqz vL
            assertEquals("booleanValue", code[at - 2].methodRef()?.name, "${gate.name}: the lock is not read right before")
            assertTrue(at - 7 in code.lockReads(), "${gate.name}: another setting is read")
            assertEquals(
                listOf(call.registerC, call.registerC, call.registerC),
                listOf(at - 1, at + 1, at + 2).map { (code[it] as OneRegisterInstruction).registerA },
                "${gate.name}: the answer is not the tested lock",
            )
            assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ), listOf(code[at + 1].opcode, code[at + 2].opcode))
            assertEquals("SDK_INT", code[at + 3].fieldRef()?.name)
            val stock = StockMethods.find(gate) ?: error("stock ${gate.name} not found")
            assertEquals(stock.implementation!!.registerCount, gate.implementation!!.registerCount)
            val ours = gate.code()
            val inserted = ours.indexOfFirst { menu in it }
            assertEquals(stock.code(), ours.take(inserted) + ours.drop(inserted + 2), "${gate.name} changed beyond the gate")
        }

        // The items: the drawer handler passes the parameter it tests afterwards, the home handler the item whose action it read.
        val drawerCode = drawer.instructions()
        val drawerCall = drawerCode.indexOfFirst { it.methodRef()?.definingClass == menu }
        val drawerTest = drawerCode.drop(drawerCall).first { it.opcode == Opcode.INSTANCE_OF } as TwoRegisterInstruction
        assertEquals(drawerTest.registerB, (drawerCode[drawerCall] as FiveRegisterInstruction).registerD, "drawer item")
        val homeCode = home.instructions()
        val homeCall = homeCode.indexOfFirst { it.methodRef()?.definingClass == menu }
        val appAction = classes.single { c -> c.methods.any { m -> m.name == "toString" && m.instructions().any { it.stringRef() == "Activity(intentUri=" } } }.type
        val homeTest = homeCode.take(homeCall).indexOfLast { it.opcode == Opcode.INSTANCE_OF && (it as ReferenceInstruction).reference.toString() == appAction }
        assertEquals((homeCode[homeTest - 3] as FiveRegisterInstruction).registerC, (homeCode[homeCall] as FiveRegisterInstruction).registerD, "home item")

        // Still blocked: after the menu is open the home handler reads the lock again and returns before it starts the drag.
        val unboxed = (homeCall + 3 until homeCode.size).first { i ->
            homeCode[i].methodRef()?.name == "booleanValue" && homeCode[i + 2].opcode == Opcode.IF_NEZ &&
                homeCode.subList(i, minOf(i + 40, homeCode.size)).any { it.methodRef()?.name == "setOnTouchListener" }
        }
        val lockRegister = (homeCode[homeCall - 7] as OneRegisterInstruction).registerA
        assertEquals(lockRegister, (homeCode[unboxed - 3] as FiveRegisterInstruction).registerC, "the drag guard reads another setting")
        val drag = (unboxed until homeCode.size).first { homeCode[it].methodRef()?.name == "setOnTouchListener" }
        assertTrue(branchTargetOf(homeCode, unboxed + 2) > drag, "a locked icon can still be dragged")
        // The other places that read the lock are there, and the ones that handle a touch are stock (other patches of the app
        // may edit its menus and screens).
        val readers = methods.filter { m -> m.instructions().lockReads().isNotEmpty() && m.name != "<clinit>" && m !in gates }
        assertTrue(readers.any { it.name == "onTouch" }, "the drawer's touch listener no longer reads the lock")
        assertTrue(readers.size >= 15, "readers of the lock: ${readers.size}")
        for (reader in readers.filter { it.name !in setOf("invoke", "onCreate", "onSharedPreferenceChanged") }) {
            assertEquals((StockMethods.find(reader) ?: error("stock ${reader.name} not found")).code(), reader.code(), "${reader.definingClass}->${reader.name} changed")
        }

        // The menu's lists: only the locked branch asks keep(), and falls back to the stock empty list.
        val setters = methods.filter { m -> m.instructions().any { it.methodRef()?.let { r -> r.definingClass == menu && r.name == "keep" } == true } }
        assertEquals(2, setters.size, "menu list setters")
        for (setter in setters) {
            val code = setter.instructions()
            assertEquals(
                listOf(
                    Opcode.IGET_BOOLEAN, Opcode.IF_EQZ, Opcode.GOTO, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT,
                    Opcode.SGET_OBJECT, Opcode.IF_EQZ, Opcode.MOVE_OBJECT,
                ),
                code.take(8).map { it.opcode },
            )
            assertEquals(listOf(3, 8, 8), listOf(1, 2, 6).map { branchTargetOf(code, it) }, "branches of the list setter")
            val list = setter.p(1)
            val answer = (code[4] as OneRegisterInstruction).registerA
            assertEquals("(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;", code[3].methodRef()?.let { "(${it.params().joinToString("")})${it.returnType}" })
            assertEquals(listOf(setter.p(0), list), (code[3] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) }, "keep does not get (menu, rows)")
            assertEquals(list, (code[5] as OneRegisterInstruction).registerA, "the stock empty list is not loaded")
            assertEquals(answer, (code[6] as OneRegisterInstruction).registerA)
            assertEquals(listOf(list, answer), (code[7] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
            assertEquals((StockMethods.find(setter) ?: error("stock setter not found")).code().drop(4), setter.code().drop(8), "the list setter changed")
        }

        // The placeholders.
        fun placeholder(name: String) = classes.single { it.type == menu }.methods.single { it.name == name && it.params().size == 1 }.instructions()
        // The built extension still calls them; an inlined placeholder would only throw, and the menu would stay stock.
        val called = classes.filter { it.type == menu || it.type.startsWith(menu.dropLast(1) + "$") }.flatMap { it.methods }
            .flatMap { it.instructions() }.mapNotNull { it.methodRef() }.filter { it.definingClass == menu }.map { it.name }.toSet()
        assertTrue(called.containsAll(listOf("isApp", "label", "isAllowed")), "the menu calls only $called")
        val isApp = placeholder("isApp")
        val drawerApp = (isApp[0] as ReferenceInstruction).reference.toString()
        assertEquals(Opcode.INSTANCE_OF, isApp[0].opcode)
        assertTrue(drawerCode.any { it.opcode == Opcode.INSTANCE_OF && (it as ReferenceInstruction).reference.toString() == drawerApp }, "$drawerApp is not a drawer item")
        assertEquals(homeCode[homeTest - 3].methodRef().toString(), isApp[5].methodRef().toString(), "isApp reads another action")
        assertEquals(homeCode[homeTest - 1].fieldRef().toString(), isApp[7].fieldRef().toString(), "isApp reads another action field")
        assertEquals(appAction, (isApp[8] as ReferenceInstruction).reference.toString())
        assertEquals(listOf(9, 9), listOf(branchTargetOf(isApp, 1), branchTargetOf(isApp, 3)))
        assertEquals(Opcode.RETURN, isApp[9].opcode)
        val label = placeholder("label")
        val entryType = (label[0] as ReferenceInstruction).reference.toString()
        assertTrue(classes.single { it.type == entryType }.methods.single { it.name == "toString" }.instructions().any { it.stringRef() == "MenuEntry(icon=" })
        assertEquals(listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET, Opcode.RETURN), label.take(5).map { it.opcode })
        assertEquals(entryType, label[3].fieldRef()?.definingClass)
        // string/appdetails, share, rate_on_play_store, uninstall
        val allowed = placeholder("isAllowed")
        assertEquals(
            listOf(0x7f1300b4, 0x7f1307a4, 0x7f13068a, 0x7f13087d),
            allowed.take(8).filter { it.opcode == Opcode.CONST }.map { (it as NarrowLiteralInstruction).narrowLiteral },
        )
        assertEquals(List(4) { 10 }, listOf(1, 3, 5, 7).map { branchTargetOf(allowed, it) })
        assertEquals(listOf(0, 1), listOf(8, 10).map { (allowed[it] as NarrowLiteralInstruction).narrowLiteral })
        assertEquals(listOf(Opcode.RETURN, Opcode.RETURN), listOf(allowed[9].opcode, allowed[11].opcode))
    }

    /** 13. Lock home screen editing again: App.onCreate starts HomeLock right after super, with the application. */
    private fun assertLockAgain(classes: List<ClassDef>) {
        val homeLock = "$EXTENSION/HomeLock;"
        val create = classes.single { it.type == "Lginlemon/flower/App;" }.method("onCreate", emptyList())
        val code = create.instructions()
        val at = code.indexOfFirst { it.methodRef()?.definingClass == homeLock }
        assertEquals("start", code[at].methodRef()?.name)
        assertEquals(1, code.count { it.methodRef()?.definingClass == homeLock })
        assertEquals(Opcode.INVOKE_SUPER, code[at - 1].opcode)
        assertEquals((code[at - 1] as FiveRegisterInstruction).registerC, (code[at] as FiveRegisterInstruction).registerC, "start does not get the application")
        val stock = (StockMethods.find(create) ?: error("stock App.onCreate not found")).instructions().map { it.opcode }
        assertEquals(stock.take(at), code.take(at).map { it.opcode })
        // The extension writes the key the app reads, and its choices are the registered ones.
        val strings = classes.filter { it.type.startsWith(homeLock.removeSuffix(";")) }.flatMap { it.methods }.filter { it.implementation != null }
            .flatMap { it.instructions() }.mapNotNull { it.stringRef() }
        assertTrue("PreventChanges" in strings, "HomeLock does not write the lock setting")
        assertTrue("android.intent.action.SCREEN_OFF" in strings)
        assertTrue("smartlauncher.lock_on_screen_off" in strings && "smartlauncher.lock_after_" in strings)
    }
}
