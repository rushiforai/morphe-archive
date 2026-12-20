package app.polishapps.patches.yanosik.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.polishapps.patches.shared.Constants.COMPATIBILITY_YANOSIK
import app.polishapps.patches.shared.Constants.YANOSIK_26_10_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_11_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_8_1
import app.polishapps.patches.shared.Constants.YANOSIK_26_9_0
import app.polishapps.patches.shared.MethodTarget
import app.polishapps.patches.shared.methodFingerprint
import app.polishapps.patches.shared.replaceBody
import app.polishapps.patches.shared.targetsFor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DASHBOARD_ACTIVITY =
    "Lpl/neptis/yanosik/mobi/android/dashboard/dashboardpack/activity/DashboardPackActivity;"
private const val GAMIFICATION_ACTIVITY = "Lpl/neptis/feature/newgamification/NewGamificationActivity;"
private const val PROFILE_EDIT_ACTIVITY = "Lpl/neptis/features/profile/edit/activities/ProfileEditActivity;"
private const val EXTENSION_CLASS = "Lapp/polishapps/extension/yanosik/DarkHomePatch;"

private data class DarkModeTargets(
    /** Composables that force light mode for their content. */
    val forcedLightMode: List<MethodTarget>,
    /** Home shortcuts tile adapter: creates (`createTile`) and binds (`bindTile`) each tile. */
    val tileAdapter: String,
    val createTile: String,
    val tileViewHolder: String,
    val bindTile: String,
    /** View binding of a tile, inflated in `createTile`. */
    val tileBinding: String,
    /** The binding field (`name:type`) that holds the tile's root view. */
    val tileRoot: String,
    /** Whether achievements forces day mode with `setLocalNightMode`, which has to be dropped. */
    val achievementsSetsNightMode: Boolean = true,
)

private val targetsByVersion = mapOf(
    YANOSIK_26_8_1 to DarkModeTargets(
        forcedLightMode = listOf(
            // The starting screen and the report bar composable.
            MethodTarget("Lqnh;", "j", listOf("Lh34;", "Lecb;", "Lmi4;", "Lj03;", "I"), "V"),
            MethodTarget("Lroj;", "g", listOf("Ltjf;", "Lnc7;", "Lecb;", "Lj03;", "I"), "V"),
        ),
        tileAdapter = "Lx38;",
        createTile = "o",
        tileViewHolder = "Lvbf;",
        bindTile = "m",
        tileBinding = "Lbe;",
        tileRoot = "e:Landroid/view/ViewGroup;",
        achievementsSetsNightMode = false,
    ),
    YANOSIK_26_9_0 to DarkModeTargets(
        forcedLightMode = listOf(
            // Starting screen fragment wrapper, the starting screen itself, and the report bar composable.
            MethodTarget("Ldg4;", "invoke", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Ljava/lang/Object;"),
            MethodTarget("Lnhc;", "l", listOf("Lrf4;", "Lu1c;", "Ldw4;", "Ly93;", "I"), "V"),
            MethodTarget("Lhz1;", "f", listOf("Lpgg;", "Llv7;", "Lu1c;", "Ly93;", "I"), "V"),
        ),
        tileAdapter = "Lso8;",
        createTile = "p",
        tileViewHolder = "Ln8g;",
        bindTile = "n",
        tileBinding = "Lpf;",
        tileRoot = "e:Landroid/view/ViewGroup;",
    ),
    YANOSIK_26_10_0 to DarkModeTargets(
        forcedLightMode = listOf(
            // Starting screen fragment wrapper and the report bar composable. The starting screen itself
            // (`nhc.l` in 26.9.0, now `ptf.i`) no longer overrides the mode.
            MethodTarget("Lrh4;", "invoke", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Ljava/lang/Object;"),
            MethodTarget("Lpzc;", "e", listOf("Limg;", "Lix7;", "Lo5c;", "Lpb3;", "I"), "V"),
        ),
        tileAdapter = "Lyr8;",
        createTile = "o",
        tileViewHolder = "Lndg;",
        bindTile = "n",
        tileBinding = "Lpf;",
        tileRoot = "e:Landroid/view/ViewGroup;",
    ),
    YANOSIK_26_11_0 to DarkModeTargets(
        forcedLightMode = listOf(
            // Starting screen fragment wrapper and the report bar composable, as in 26.10.0.
            MethodTarget("Lyz4;", "invoke", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Ljava/lang/Object;"),
            MethodTarget("Lv5o;", "h", listOf("Looh;", "Lmf8;", "Lwvc;", "Lop3;", "I"), "V"),
        ),
        tileAdapter = "Lie9;",
        createTile = "o",
        tileViewHolder = "Lvch;",
        bindTile = "n",
        tileBinding = "Lyg;",
        tileRoot = "b:Landroid/view/View;",
    ),
)

/**
 * Removes a Compose override that hides dark mode from everything inside it.
 *
 * These composables copy the current configuration and run `uiMode = (uiMode & 0x30) | 0x10`. Night
 * (`0x20`) becomes `0x30`, which never counts as dark, so `Ly8;->c` always picks the light half of each
 * `Ll44` colour pair. Deleting the four instructions leaves an unmodified copy of the configuration, so
 * the code around them keeps working.
 */
private fun MutableMethod.removeForcedLightMode() {
    val snapshot = instructions.toList()
    val store = snapshot.indexOfFirst { instruction ->
        instruction.opcode == Opcode.IPUT &&
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.name == "uiMode"
    }
    if (store < 3 ||
        snapshot[store - 3].opcode != Opcode.IGET ||
        snapshot[store - 2].opcode != Opcode.AND_INT_LIT8 ||
        snapshot[store - 1].opcode !in setOf(Opcode.OR_INT_LIT8, Opcode.OR_INT_2ADDR)
    ) {
        throw PatchException("$definingClass->$name: forced light mode pattern not found")
    }
    removeInstructions(store - 3, 4)
}


/**
 * Calls the extension method [extensionMethod] with the activity right after `setContentView`. The
 * activity register is taken from that call's receiver, so it doesn't matter which register holds it.
 */
private fun MutableMethod.hookAfterSetContentView(extensionMethod: String) {
    val snapshot = instructions.toList()
    val index = snapshot.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setContentView"
    }
    if (index < 0) throw PatchException("$definingClass->$name: setContentView not found")
    val activity = (snapshot[index] as FiveRegisterInstruction).registerC
    addInstruction(index + 1, "invoke-static {v$activity}, $EXTENSION_CLASS->$extensionMethod")
}

/**
 * Compose disallows force dark on every `AndroidComposeView` through a one-line helper that calls
 * `View.setForceDarkAllowed(false)`. It is found as the only app method whose body is exactly that call,
 * and is redirected to the extension, which keeps the opt-out except on force dark screens.
 */
private fun BytecodePatchContext.allowComposeForceDark() {
    val found = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/polishapps/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            if (method.parameterTypes.map { it.toString() } == listOf("Landroid/view/View;") &&
                method.returnType == "V" &&
                code.size == 3 &&
                code[0].opcode == Opcode.CONST_4 &&
                ((code[1] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setForceDarkAllowed" &&
                code[2].opcode == Opcode.RETURN_VOID
            ) {
                found += classDef to method
            }
        }
    }
    val (classDef, method) = found.singleOrNull()
        ?: throw PatchException("Expected one Compose force dark opt-out helper, found ${found.size}")
    val viewRegister = if (AccessFlags.STATIC.isSet(method.accessFlags)) "p0" else "p1"
    mutableClassDefBy(classDef).methods.first {
        it.name == method.name && it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/view/View;")
    }.replaceBody(
        """
            invoke-static {$viewRegister}, $EXTENSION_CLASS->allowComposeForceDark(Landroid/view/View;)V
            return-void
        """,
    )
}

/**
 * The achievements header (avatar row and Achievements/Statistics/Tariff tabs) is painted with
 * `Modifier.background(Color.White)`, the one fill force dark leaves white. Its `Color.White` reads are
 * redirected to the extension, which returns the dark window colour while the screen is dark.
 *
 * Found by structure: `Color.White` is the Compose `Color` companion field set from `0xffffffff` (next to
 * `0xff000000` and `0xffff00ff`). The header is any method that calls either the tab row, a composable
 * whose first parameter is the tab enum (`ACHIEVEMENT`, `STATISTICS`, `TARIFF`), or the user header
 * (name, rank, avatar, then points and next-level points: [USER_HEADER_PREFIX]).
 */
private val USER_HEADER_PREFIX =
    listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "I", "I")

private fun BytecodePatchContext.darkenAchievementsHeader() {
    var white: FieldReference? = null
    val tabEnums = mutableSetOf<String>()
    classDefForEach { classDef ->
        val fieldNames = classDef.staticFields.map { it.name }.toSet()
        if (fieldNames.containsAll(listOf("ACHIEVEMENT", "STATISTICS", "TARIFF"))) tabEnums += classDef.type

        val clinit = classDef.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
        val code = clinit.implementation?.instructions?.toList() ?: return@classDefForEach
        val wides = code.mapIndexedNotNull { index, instruction ->
            (instruction as? WideLiteralInstruction)?.wideLiteral?.let { index to it }
        }
        val literals = wides.map { it.second }.toSet()
        if (!literals.containsAll(listOf(0xff000000L, 0xffffffffL, 0xffff00ffL))) return@classDefForEach
        val whiteIndex = wides.first { it.second == 0xffffffffL }.first
        white = code.drop(whiteIndex).firstNotNullOfOrNull { instruction ->
            if (instruction.opcode != Opcode.SPUT_WIDE) return@firstNotNullOfOrNull null
            (instruction as ReferenceInstruction).reference as FieldReference
        }
    }
    val whiteField = white ?: throw PatchException("Compose Color.White not found")
    if (tabEnums.isEmpty()) throw PatchException("Achievements tab enum not found")

    val headers = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions ?: return@forEach
            val showsHeader = code.any { instruction ->
                if (instruction.opcode !in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)) {
                    return@any false
                }
                val called = ((instruction as ReferenceInstruction).reference as? MethodReference)
                    ?: return@any false
                val parameters = called.parameterTypes.map { it.toString() }
                parameters.firstOrNull() in tabEnums || parameters.take(USER_HEADER_PREFIX.size) == USER_HEADER_PREFIX
            }
            val readsWhite = code.any { it.isRead(whiteField) }
            if (showsHeader && readsWhite) headers += classDef to method
        }
    }
    if (headers.isEmpty()) throw PatchException("Achievements header not found")

    headers.forEach { (classDef, method) ->
        val mutable = mutableClassDefBy(classDef).methods.first {
            it.name == method.name && it.returnType == method.returnType &&
                it.parameterTypes.map { type -> type.toString() } == method.parameterTypes.map { type -> type.toString() }
        }
        // Back to front, so earlier indices stay valid.
        mutable.instructions.toList().withIndex().filter { it.value.isRead(whiteField) }.reversed()
            .forEach { (index, instruction) ->
                val register = (instruction as OneRegisterInstruction).registerA
                mutable.replaceInstruction(
                    index,
                    "invoke-static {}, $EXTENSION_CLASS->achievementsHeaderBackground()J",
                )
                mutable.addInstruction(index + 1, "move-result-wide v$register")
            }
    }
}

private fun Instruction.isRead(field: FieldReference) =
    opcode == Opcode.SGET_WIDE && ((this as ReferenceInstruction).reference as FieldReference).let {
        it.definingClass == field.definingClass && it.name == field.name
    }

/**
 * Makes the home screen follow the system theme.
 *
 * Despite parts of the app using Flutter, the home screen (`DashboardPackActivity`) is Jetpack Compose
 * plus XML layouts. The Flutter module only contains the car marketplace, garage and debug screens, so
 * those stay light. `AppTheme` is already `DayNight` and the night mode default is "follow system",
 * which is why no setting needs changing here. Only the two things that block dark mode are patched.
 *
 * Obfuscated names change per release; see [targetsByVersion].
 */
@Suppress("unused")
val homeScreenDarkModePatch = bytecodePatch(
    name = "Home screen dark mode",
    description = "Makes the home screen, user profile settings and achievements follow the system light or dark theme.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YANOSIK)

    extendWith("extensions/extension.mpe")

    execute {
        val targets = targetsFor(targetsByVersion)

        targets.forcedLightMode.forEach { target -> target.fingerprint().method.removeForcedLightMode() }

        // Profile settings and achievements use the always-light `AppTheme.Light` manifest theme.
        // Profile settings: switch to the DayNight `AppTheme`, then recolour what its XML hardcodes
        // (the input icons are tinted `@color/black` by `EditTextStyle`).
        val profileOnCreate = methodFingerprint(
            PROFILE_EDIT_ACTIVITY,
            "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            returnType = "V",
        ).method
        profileOnCreate.addInstruction(
            0,
            "invoke-static {p0}, $EXTENSION_CLASS->followSystemTheme(Landroid/app/Activity;)V",
        )
        profileOnCreate.hookAfterSetContentView("apply(Landroid/app/Activity;)V")

        // Achievements: its Compose content is designed light only (`Color.White`, colour resources without
        // night values, and its own `uiMode` light override, which is left in place on purpose so the
        // content stays uniformly light). Let Android's force dark darken it, as the app's settings screen
        // does: a light theme with `android:forceDarkAllowed`, and Compose's own opt-out lifted here.
        methodFingerprint(
            GAMIFICATION_ACTIVITY,
            "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            returnType = "V",
        ).method.addInstruction(
            0,
            "invoke-static {p0}, $EXTENSION_CLASS->forceDarkTheme(Landroid/app/Activity;)V",
        )
        allowComposeForceDark()
        darkenAchievementsHeader()

        if (targets.achievementsSetsNightMode) {
            // The real blocker: achievements calls `getDelegate().setLocalNightMode(MODE_NIGHT_NO)`, which
            // makes the whole activity (theme, resources, Compose) day mode. Drop that call.
            val gamificationCreate = methodFingerprint(
                GAMIFICATION_ACTIVITY,
                "onCreate",
                parameters = listOf("Landroid/os/Bundle;"),
                returnType = "V",
            ).method
            val createCode = gamificationCreate.instructions.toList()
            val delegateType = createCode.firstNotNullOfOrNull { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                    ?.takeIf { it.name == "getDelegate" }?.returnType
            } ?: throw PatchException("NewGamificationActivity.onCreate: getDelegate not found")
            val setLocalNightMode = createCode.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == delegateType && it.returnType == "V" &&
                            it.parameterTypes.map { type -> type.toString() } == listOf("I")
                    } == true
            }
            if (setLocalNightMode < 0) {
                throw PatchException("NewGamificationActivity.onCreate: setLocalNightMode call not found")
            }
            gamificationCreate.removeInstruction(setLocalNightMode)
        }

        // XML sections hardcode light colours with no night resource, so recolour them at runtime.
        methodFingerprint(
            DASHBOARD_ACTIVITY,
            "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            returnType = "V",
        ).method.hookAfterSetContentView("apply(Landroid/app/Activity;)V")

        // Home shortcuts grid: the card and tiles are created after the hook above, so recolour them
        // where they are created. `p1` is the fragment's root view.
        methodFingerprint(
            "Lpl/neptis/features/servicesgrid/presentation/GridServicesFragment;",
            "onViewCreated",
            parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
            returnType = "V",
        ).method.addInstruction(
            0,
            "invoke-static {p1}, $EXTENSION_CLASS->applyToView(Landroid/view/View;)V",
        )

        // Profile header: same timing as the grid. This covers the menu button and username arrow.
        methodFingerprint(
            "Lpl/neptis/features/dashboard_userprofile/MainFragment;",
            "onViewCreated",
            parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
            returnType = "V",
        ).method.addInstruction(
            0,
            "invoke-static {p1}, $EXTENSION_CLASS->applyToView(Landroid/view/View;)V",
        )

        // Tile creation: `p1` holds the binding after the inflate call and `p2` is overwritten next.
        // `tileRoot` is the binding's root view, the same field the view holder (`Lro8;` in 26.9.0)
        // passes on as its item view.
        val binding = targets.tileBinding
        val createTile = methodFingerprint(
            targets.tileAdapter,
            targets.createTile,
            parameters = listOf("Landroid/view/ViewGroup;", "I"),
            returnType = targets.tileViewHolder,
        ).method
        val inflate = createTile.instructions.toList().indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == binding
        }
        if (inflate < 0) {
            throw PatchException("${targets.tileAdapter}.${targets.createTile}: tile inflate call not found")
        }
        createTile.addInstructions(
            inflate + 2,
            """
                iget-object p2, p1, $binding->${targets.tileRoot}
                invoke-static {p2}, $EXTENSION_CLASS->applyToView(Landroid/view/View;)V
            """,
        )

        // Tile binding sets each label's colour from the model on every bind.
        val bindTile = methodFingerprint(
            targets.tileAdapter,
            targets.bindTile,
            parameters = listOf(targets.tileViewHolder, "I"),
            returnType = "V",
        ).method
        val labelColours = bindTile.instructions.toList().withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setTextColor"
        }
        if (labelColours.isEmpty()) {
            throw PatchException("${targets.tileAdapter}.${targets.bindTile}: setTextColor not found")
        }
        labelColours.forEach { (index, instruction) ->
            val call = instruction as FiveRegisterInstruction
            bindTile.replaceInstruction(
                index,
                "invoke-static {v${call.registerC}, v${call.registerD}}, " +
                    "$EXTENSION_CLASS->setTextColor(Landroid/widget/TextView;I)V",
            )
        }
    }
}
