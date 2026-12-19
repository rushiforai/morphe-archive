import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.template.patches.smartlauncher.misc.promotions.configParameterRegisters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "ginlemon.flowerfree"
private const val FIREBASE_ANALYTICS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"

class SmartLauncherSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
    private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
    private fun Instruction.stringRef() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

    private fun Method.params() = parameterTypes.map(CharSequence::toString)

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
            version = "6.6 build 030",
            patchNames = setOf(
                "Disable telemetry",
                "Hide promotions",
                "Spoof signature",
                "Enable Premium",
                "Fix Galaxy Buds3 Pro widget",
                "Hide hidden apps entry",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            versionCode = 660300,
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
        assertEquals(Opcode.INVOKE_DIRECT, init.instructions()[6].opcode, "constructor body does not follow the overwrites")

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
        // The field is the one findViewById(id/action_title) is stored into.
        val titleStore = ctorCode.first { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.type == "Landroid/widget/TextView;" }
        assertEquals(titleStore.fieldRef()?.name, titleLoad.fieldRef()?.name, "the listener is attached to another field")
        assertTrue(
            ctorCode.any { it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == 0x7f0a004e },
            "id/action_title is not loaded by the Drawer constructor",
        )    }
}