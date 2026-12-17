package app.template.patches.movinglife

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.MOVINGLIFE_COMPATIBILITY
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

private const val CHART_BRIDGE_CLASS = "Lapp/template/extension/MovingLifeChartBridge;"

private val ChartSetDataFingerprint = Fingerprint(
    definingClass = "Lcom/github/mikephil/charting/charts/Chart;",
    name = "setData",
    returnType = "V",
)

private fun chartGetterFingerprint(methodName: String) = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        classDef.type == CHART_BRIDGE_CLASS && method.name == methodName
    },
)

/**
 * Enhances MovingLife's MPAndroidChart line charts with a 7-day EMA trend overlay,
 * smooth bezier curves, smart Y-axis auto-scaling, and unlocked pinch-to-zoom/pan.
 */
@Suppress("unused")
val movingLifeBetterChartsPatch = bytecodePatch(
    name = "Better charts",
    description = "Adds a 7-day EMA trend line overlay, smooth bezier curves, smart Y-axis auto-scaling, and pinch-to-zoom/drag on MovingLife charts.",
    default = true,
) {
    compatibleWith(MOVINGLIFE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    val showTrendLine by booleanOption(
        key = "showTrendLine",
        default = true,
        title = "7-day EMA trend overlay",
        description = "Overlay a smoothed 7-day exponential moving average line to filter out daily water fluctuations.",
        required = true,
    )

    val smoothCurves by booleanOption(
        key = "smoothCurves",
        default = true,
        title = "Smooth bezier curves",
        description = "Render line charts with smooth horizontal bezier curves.",
        required = true,
    )

    val unlockZoom by booleanOption(
        key = "unlockZoom",
        default = true,
        title = "Pinch-to-zoom & smart Y-axis",
        description = "Enable pinch zoom, double-tap zoom, drag panning, and automatic Y-axis range scaling.",
        required = true,
    )

    execute {
        mapOf(
            "readShowTrend" to (showTrendLine != false).toString(),
            "readSmoothCurves" to (smoothCurves != false).toString(),
            "readUnlockZoom" to (unlockZoom != false).toString(),
        ).forEach { (methodName, value) ->
            chartGetterFingerprint(methodName).methodOrNull?.addInstructions(
                0,
                """
                    const-string v0, "$value"
                    return-object v0
                """.trimIndent(),
            )
        }

        ChartSetDataFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $CHART_BRIDGE_CLASS->enhanceChart(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}
