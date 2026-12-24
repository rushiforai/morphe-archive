package io.github.wertos97.patches.hudview.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import io.github.wertos97.patches.shared.Constants.COMPATIBILITY_WAZE

private const val HUD = "Lio/github/wertos97/extension/hudview/Hud;"
private const val HUD_PACK = "Lio/github/wertos97/extension/hudview/HudPackButton;"

private fun callback(
    definingClass: String,
    name: String,
    parameters: List<String> = emptyList(),
) = Fingerprint(
    definingClass = definingClass,
    name = name,
    parameters = parameters,
    returnType = "V",
)

private fun invokeCallback(fingerprint: Fingerprint, registers: String, method: String, signature: String) {
    fingerprint.method.addInstructions(
        0,
        "invoke-static {$registers}, $HUD->$method($signature)V\n",
    )
}

private val wazeApplicationOnCreate = Fingerprint(
    definingClass = "Lcom/waze/mobile/WazeMobileApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

private fun injectEarlyRestore(fingerprint: Fingerprint) {
    val method = fingerprint.method
    check(method.implementation != null) { "WazeMobileApplication.onCreate has no implementation" }
    method.addInstructions(
        0,
        "invoke-static {p0}, $HUD->earlyRestore(Landroid/content/Context;)V\n",
    )
}

private val launchActivityOnCreate = Fingerprint(
    definingClass = "Lcom/waze/LaunchActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)


private val resourceLoadSkin = Fingerprint(
    definingClass = "Lcom/waze/resources/ResourcesNativeManagerBase;",
    name = "loadSkinJNI",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "[B",
)

private val settingsViewModelInit = Fingerprint(
    definingClass = "Lcom/waze/settings/gm;",
    name = "<init>",
    returnType = "V",
)

private fun injectHudSettings(fingerprint: Fingerprint) {
    val method = fingerprint.method
    val impl = method.implementation ?: error("Settings ViewModel constructor has no implementation")
    val insns = impl.instructions
    var insertAt = -1
    var rootRegister = -1
    for (i in 0 until insns.size - 1) {
        val insn = insns[i]
        if (insn is ReferenceInstruction && insn.reference.toString().startsWith("Lcom/waze/settings/gf;->G(")) {
            val next = insns[i + 1]
            if (next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                rootRegister = when (next) {
                    is OneRegisterInstruction -> next.registerA
                    is com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11x -> next.registerA
                    else -> -1
                }
                if (rootRegister >= 0) {
                    insertAt = i + 2
                    break
                }
            }
        }
    }
    check(insertAt >= 0 && rootRegister >= 0) { "Settings ViewModel gf.G() result not found" }
    method.addInstructions(
        insertAt,
        "invoke-static {v$rootRegister}, Lio/github/wertos97/extension/hudview/HudSettings;->installWazeSettings(Ljava/lang/Object;)V\n",
    )
}

/**
 * af.j builds the native Button Pack list from the active button state holders.
 * We append our marker item to that list only when it is non-empty, so visibility,
 * ordering and the Button Pack hide/show logic remain Waze's own.
 */
private val buttonPackList = Fingerprint(
    definingClass = "Lcom/waze/main_screen/b/af;",
    name = "j",
    parameters = listOf("Lcom/waze/main_screen/b/af;", "Lcom/waze/main_screen/b/u;"),
    returnType = "Ljava/util/List;",
)

private fun injectHudButtonItem(fingerprint: Fingerprint) {
    val method = fingerprint.method
    val impl = method.implementation ?: error("ButtonPack list builder has no implementation")
    val insns = impl.instructions
    var insertAt = -1
    var listRegister = -1
    for (i in 0 until insns.size - 1) {
        val insn = insns[i]
        if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction &&
            insn.reference.toString() == "Lg/a/i;->a(Ljava/util/List;)Ljava/util/List;"
        ) {
            val next = insns[i + 1]
            if (next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                listRegister = when (next) {
                    is OneRegisterInstruction -> next.registerA
                    else -> -1
                }
                if (listRegister >= 0) {
                    insertAt = i + 2
                    break
                }
            }
        }
    }
    check(insertAt >= 0 && listRegister >= 0) { "ButtonPack native list result not found" }
    method.addInstructions(
        insertAt,
        "invoke-static {v$listRegister}, $HUD_PACK->withHudItem(Ljava/util/List;)Ljava/util/List;\n" +
            "move-result-object v$listRegister\n",
    )
}

/**
 * The renderer for Waze's native ShareDrive Button Pack item. Our marker item is an
 * instance of that native q subtype, so Waze calls this composable with our proxy
 * holder (and the native offset/animation modifier); we render the HUD button there.
 */
private val shareDriveButtonItem = Fingerprint(
    definingClass = "Lcom/waze/main_screen/b/c/e;",
    name = "a",
    parameters = listOf(
        "Lcom/waze/main_screen/b/c/r;",
        "Landroidx/compose/ui/Modifier;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
    returnType = "V",
)

private fun injectShareDriveHook(fingerprint: Fingerprint) {
    fingerprint.method.addInstructions(
        0,
        "invoke-static {p0, p1, p2}, $HUD_PACK->renderItem(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z\n" +
            "move-result v0\n" +
            "if-eqz v0, :hud_not_item\n" +
            "return-void\n" +
            ":hud_not_item\n",
    )
}

@Suppress("unused")
val hudViewPatch = patch(
    name = "HudView",
    description = "Adds a native Button Pack HUD button to Waze. In navigation it restyles the built-in " +
        "Waze map renderer: black map, white route with traffic, dark side-road corridor fade, hidden labels " +
        "and UI, arrival screen. Keeps settings, mirror and brightness options. Built for Waze 5.29.5.0.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Track Waze's main activity (needed for the activity window and native view tree).
        val mainActivity = Fingerprint(
            definingClass = "Lcom/waze/MainActivity;",
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            returnType = "V",
        )
        mainActivity.method.addInstructions(
            0,
            "invoke-static {p0}, $HUD->attach(Landroid/app/Activity;)V\n",
        )

        val mainActivityOnResume = Fingerprint(
            definingClass = "Lcom/waze/MainActivity;",
            name = "onResume",
            parameters = emptyList(),
            returnType = "V",
        )
        mainActivityOnResume.method.addInstructions(
            0,
            "invoke-static {p0}, $HUD->attach(Landroid/app/Activity;)V\n",
        )

        // 2. Restore genuine Waze map skins/settings as early as Application.onCreate()
        // if the previous process died with HUD mode active, before the map loads them.
        injectEarlyRestore(wazeApplicationOnCreate)
        launchActivityOnCreate.method.addInstructions(
            0,
            "invoke-static {p0}, $HUD->launchRestore(Landroid/content/Context;)V\n",
        )

        // 3. Add the HUD entry to Waze's native Button Pack item list / renderer.
        injectHudButtonItem(buttonPackList)
        resourceLoadSkin.method.addInstructions(
            0,
            "invoke-static {p1}, $HUD->logSkinLoad(Ljava/lang/String;)V\n",
        )
        injectShareDriveHook(shareDriveButtonItem)

        // 4. Append the native "HUD View" page to Waze's settings tree.
        injectHudSettings(settingsViewModelInit)

        // 5. Real Waze navigation route/state hooks feeding NavStore and the route HUD.
        val navigationState = callback(
            "Lcom/waze/navigate/NavigationSessionEtaNativeManagerBase;",
            "onNavigationStateChangedJNI",
            listOf("Z", "I"),
        )
        invokeCallback(navigationState, "p1, p2", "onNavigationState", "ZI")

        val route = "Lcom/waze/navigate/ActiveNavigationRouteNativeManagerBase;"
        invokeCallback(
            callback(route, "onRouteGeometryUpdatedJNI", listOf("[B")),
            "p1",
            "onRouteGeometry",
            "[B",
        )
        invokeCallback(
            callback(route, "onNavigationRouteChangedJNI", listOf("[B")),
            "p1",
            "onNavigationRoute",
            "[B",
        )

        // 5a. While HUD is open, rewrite MapContent so report/tile alert pins are
        // limited to the active route; outside HUD the original map content is kept.
        val applyMapContent = Fingerprint(
            definingClass = "Lcom/waze/map/WazeMapNativeManager;",
            name = "a",
            parameters = listOf(
                "Lcom/waze/map/WazeMapNativeManager;",
                "Lcom/waze/jni/protos/map/MapContent;",
                "Lg/d/e;",
            ),
            returnType = "Ljava/lang/Object;",
        )
        applyMapContent.method.addInstructions(
            0,
            "invoke-static {p1}, $HUD->rewriteMapContent(Ljava/lang/Object;)Ljava/lang/Object;\n" +
                "move-result-object p1\n" +
                "check-cast p1, Lcom/waze/jni/protos/map/MapContent;\n",
        )

        // 5b. Native map viewport/projection camera (used for the side-road fade corridor).
        val mapNative = "Lcom/waze/map/WazeMapNativeManagerBase;"
        invokeCallback(
            callback(mapNative, "onMapVisibleAreaChangedJNI", listOf("[B")),
            "p1",
            "onMapVisibleAreaChanged",
            "[B",
        )

    }
}
