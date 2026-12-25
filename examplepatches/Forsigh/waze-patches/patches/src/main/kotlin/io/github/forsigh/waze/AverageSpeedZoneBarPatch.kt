package io.github.forsigh.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

private const val ZBL = "Lio/github/forsigh/waze/extension/audioapps/drive/ZoneBarLive;"

/** The car's widget renderer and the widgets it draws: Waze 5.30, then 5.29. */
private val CAR_WIDGET_RENDERERS = listOf(
    "Lcom/waze/map/isolated/z;" to "Lcom/waze/bs/a/c;",
    "Lcom/waze/map/isolated/WazeMapWidgetNativeRenderer;" to "Lcom/waze/br/a/c;",
)

/** Waze's car surface callback that keeps the map clear of Android Auto's side cards. */
private val CarStableAreaFingerprint = Fingerprint(
    name = "onStableAreaChanged",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Rect;"),
    filters = listOf(string("Stable area changed: top = ")),
)

private fun Method.isWidgetRender(widgets: String) = returnType == "V" && implementation != null &&
    name != "<init>" && parameterTypes.map { it.toString() } == listOf(widgets)

/**
 * Average speed zone bar (new row, ours).
 *
 * Shows a live average-speed zone card with progress bar, limit and distance left on the phone (our
 * Hud) and in Android Auto's bottom pill (our bitmap in Waze's own widget renderer) whenever the car
 * is inside an average-speed zone. Native feeds are hooked, so it does NOT need Radarbot or Driving
 * assistant. Its switch lives in Forsigh Patches -> Driving (pref avg_zone_bar_on, off by default,
 * takes effect live without restart).
 *
 * Hooks are installed and validated at patch time (throwing PatchException when an anchor is absent,
 * never a silent green no-op). Runtime feature switch stays in Forsigh Patches.
 *
 * PROVENANCE: inspired by bearinmindcat/morphe-patches v2.10.6 (GPLv3, WazeZoneBarPatch / ZoneBar)
 * for hook ideas only (legacy zone update/clear, insights segment update, speedometer update, AA
 * car-pill bitmap holder with a public (Bitmap) constructor) and the 6% / 6 km/h default tolerance.
 * Its legacy class NavigationInfoNativeManager is absent on 5.29.5/5.30.0; we re-anchored on
 * AverageSpeedCameraNativeManager (verified on both builds). Every line of our Kotlin and Java,
 * our layout, and our Forsigh Patches integration is ours. See CREDITS.md.
 */
@Suppress("unused")
val averageSpeedZoneBarPatch = bytecodePatch(
    name = "Average speed zone bar",
    description = "Shows live average speed, limit and a progress bar inside average-speed zones, on the phone map and in Android Auto's bottom pill. Switch in Forsigh Patches -> Driving (starts off, live).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Driving & Voice")

    // Extension dex (audio-apps.mpe), panel store, Hud/Drive and uaPresent all come from this patch.
    dependsOn(forsighSettingsPatch)

    val tolerancePercent by intOption(
        "tolerancePercent", 6,
        title = "Speed tolerance (%)",
        description = "Average speed may exceed the limit by this percent before turning red (amber while still over the limit).",
    )
    val toleranceMin by intOption(
        "toleranceMin", 6,
        title = "Minimum tolerance (km/h)",
        description = "Minimum margin above the limit before red; the larger of this and the percent margin is used.",
    )
    val carBar by booleanOption(
        "carBar", true,
        title = "Android Auto bottom pill bar",
        description = "Draws our average-speed bar into Waze's bottom car pill while in a zone (in addition to the phone bar).",
    )

    execute {
        markPresent("average-speed-zone-bar")

        val pct = tolerancePercent ?: 6
        val minTol = toleranceMin ?: 6
        requireRange("averageSpeedZoneBarPatch", "tolerancePercent", pct.toLong(), 0, 50)
        requireRange("averageSpeedZoneBarPatch", "toleranceMin", minTol.toLong(), 0, 50)
        val car = carBar ?: true

        bakeIntStub("defaultTolerancePercent", pct)
        bakeIntStub("defaultToleranceMin", minTol)
        bakeBooleanStub("defaultCarBar", car)

        // 1. MainActivity.onCreate -> ZoneBarLive.startNow(Context)
        val mainActivity = mutableClassDefBy("Lcom/waze/MainActivity;")
        val onCreate = mainActivity.methods.singleOrNull { m ->
            m.name == "onCreate" && m.parameterTypes.map { it.toString() } == listOf("Landroid/os/Bundle;") &&
                m.returnType == "V" && m.implementation != null &&
                !AccessFlags.ABSTRACT.isSet(m.accessFlags)
        } ?: throw PatchException("averageSpeedZoneBarPatch: MainActivity.onCreate(Bundle) not found")
        onCreate.addInstructions(0, "invoke-static/range {p0 .. p0}, $ZBL->startNow(Landroid/content/Context;)V")

        // 2. Legacy zone updates & clear on AverageSpeedCameraNativeManager (5.29 & 5.30).
        val ascClass = mutableClassDefBy("Lcom/waze/navigate/AverageSpeedCameraNativeManager;")
        val updateMethod = ascClass.methods.singleOrNull { m ->
            m.parameterTypes.map { it.toString() } == listOf("Lcom/waze/jni/protos/navigate/AverageSpeedCameraZoneUpdate;") &&
                m.returnType == "V" && m.implementation != null &&
                !AccessFlags.NATIVE.isSet(m.accessFlags)
        } ?: throw PatchException("averageSpeedZoneBarPatch: AverageSpeedCameraNativeManager update(Update) method not unique/found")
        updateMethod.addInstructions(0, "invoke-static/range {p1 .. p1}, $ZBL->onLegacyUpdate(Ljava/lang/Object;)V")

        val clearMethod = ascClass.methods.singleOrNull { m ->
            m.name != "<init>" && m.parameterTypes.isEmpty() && m.returnType == "V" && m.implementation != null &&
                !AccessFlags.NATIVE.isSet(m.accessFlags) && !AccessFlags.ABSTRACT.isSet(m.accessFlags)
        } ?: throw PatchException("averageSpeedZoneBarPatch: AverageSpeedCameraNativeManager 0-arg clear method not unique/found")
        clearMethod.addInstructions(0, "invoke-static {}, $ZBL->onLegacyClear()V")

        // 3. Insights segment updates on InsightsInfraNativeManager.
        val insightsClass = mutableClassDefBy("Lcom/waze/insights_infra/InsightsInfraNativeManager;")
        val insightMethod = insightsClass.methods.singleOrNull { m ->
            m.parameterTypes.map { it.toString() } == listOf("Lcom/waze/jni/protos/insights_infra/SegmentInsightUpdate;") &&
                m.returnType == "V" && m.implementation != null &&
                !AccessFlags.NATIVE.isSet(m.accessFlags)
        } ?: throw PatchException("averageSpeedZoneBarPatch: InsightsInfraNativeManager update(SegmentInsightUpdate) method not unique/found")
        insightMethod.addInstructions(0, "invoke-static/range {p1 .. p1}, $ZBL->onInsightUpdate(Ljava/lang/Object;)V")

        // 4. Speedometer JNI (8 Java params, D takes 2 registers -> p1..p9) for live avg speed & limit.
        val speedoBase = mutableClassDefBy("Lcom/waze/location/LocationSensorNativeManagerBase;")
        val speedoMethod = speedoBase.methods.singleOrNull { m ->
            m.parameterTypes.map { it.toString() } ==
                listOf("I", "Ljava/lang/String;", "Z", "I", "D", "Z", "I", "Z") &&
                m.returnType == "V" && m.implementation != null &&
                !AccessFlags.NATIVE.isSet(m.accessFlags)
        } ?: throw PatchException("averageSpeedZoneBarPatch: updateSpeedometerJNI(ILjava/lang/String;ZIDZIZ)V not found")
        speedoMethod.addInstructions(
            0,
            "invoke-static/range {p1 .. p9}, $ZBL->observeSpeedo(ILjava/lang/String;ZIDZIZ)V",
        )

        // 5. Android Auto bottom pill generator (Context, boolean night, pill): gives the bar the car
        // screen's own context, whose density is not the phone's.
        val pillGen = mutableClassDefBy("Lcom/waze/car_lib/j/c/d;")
        val pillMethod = pillGen.methods.singleOrNull { m ->
            m.parameterTypes.size == 3 &&
                m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                m.parameterTypes[1].toString() == "Z" &&
                m.returnType.startsWith("L") &&
                m.implementation != null
        } ?: throw PatchException("averageSpeedZoneBarPatch: car pill generator (Context,Z,...) method not unique/found")
        pillMethod.addInstructions(0, "invoke-static/range {p1 .. p2}, $ZBL->onCarPillRequest(Landroid/content/Context;Z)V")

        // 6. The stable area Android Auto gives the car map: the bar is placed within it.
        val stableArea = CarStableAreaFingerprint.methodOrNull
            ?: throw PatchException("averageSpeedZoneBarPatch: car stable area callback not found")
        stableArea.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $ZBL->onCarStableArea(Landroid/graphics/Rect;)V",
        )

        // 7. The car's widget renderer: draws Widgets(loader, speedometer, bottomPill). Waze only asks for
        // a new pill when its own one changes (street, traffic), so the bar goes in here, where the
        // extension can also have the same widgets drawn again as the average and the distance move.
        val (rendererType, widgetsType) = CAR_WIDGET_RENDERERS.firstOrNull { (type, widgets) ->
            classDefByOrNull(type)?.methods?.count { it.isWidgetRender(widgets) } == 1
        } ?: throw PatchException("averageSpeedZoneBarPatch: car widget renderer not found")
        mutableClassDefBy(rendererType).methods.single { it.isWidgetRender(widgetsType) }.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $ZBL->onCarWidgets(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n" +
                "move-result-object p1\n" +
                "check-cast p1, $widgetsType",
        )

        patchLog(
            "averageSpeedZoneBarPatch: native legacy + clear + insights + speedometer + car pill ($rendererType) hooked; " +
                "stable area in ${stableArea.definingClass}, tol=${pct}%/${minTol}km/h carBar=$car",
        )
    }
}

/** Rewrites a tiny branchless static int stub's body to `return value` (constant-folded options). */
private fun app.morphe.patcher.patch.BytecodePatchContext.bakeIntStub(name: String, value: Int) {
    val cls = mutableClassDefBy(ZBL)
    val method = cls.methods.singleOrNull { m ->
        m.name == name && m.parameterTypes.isEmpty() && m.returnType == "I" && m.implementation != null
    } ?: throw PatchException("averageSpeedZoneBarPatch: $ZBL->${name}()I stub missing")
    val impl = method.implementation ?: throw PatchException("averageSpeedZoneBarPatch: ${name}()I has no body")
    if (impl.registerCount < 1) throw PatchException("averageSpeedZoneBarPatch: ${name}()I has no local register")
    val count = impl.instructions.size
    if (count == 0) throw PatchException("averageSpeedZoneBarPatch: ${name}()I empty body")
    method.removeInstructions(0, count)
    method.addInstructions(0, "const/16 v0, $value\nreturn v0")
}

private fun app.morphe.patcher.patch.BytecodePatchContext.bakeBooleanStub(name: String, value: Boolean) {
    val cls = mutableClassDefBy(ZBL)
    val method = cls.methods.singleOrNull { m ->
        m.name == name && m.parameterTypes.isEmpty() && m.returnType == "Z" && m.implementation != null
    } ?: throw PatchException("averageSpeedZoneBarPatch: $ZBL->${name}()Z stub missing")
    val impl = method.implementation ?: throw PatchException("averageSpeedZoneBarPatch: ${name}()Z has no body")
    if (impl.registerCount < 1) throw PatchException("averageSpeedZoneBarPatch: ${name}()Z has no local register")
    val count = impl.instructions.size
    if (count == 0) throw PatchException("averageSpeedZoneBarPatch: ${name}()Z empty body")
    method.removeInstructions(0, count)
    method.addInstructions(0, "const/4 v0, ${if (value) "0x1" else "0x0"}\nreturn v0")
}
