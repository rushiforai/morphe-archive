package app.template.patches.movinglife

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.MOVINGLIFE_COMPATIBILITY
import org.w3c.dom.Element

private const val HC_BRIDGE_CLASS = "Lapp/template/extension/MovingLifeHealthConnectBridge;"

private val HC_CLIENT_CLASSES = setOf(
    "Landroidx/health/connect/client/impl/HealthConnectClientImpl;",
    "Landroidx/health/connect/client/impl/HealthConnectClientUpsideDownImpl;",
)

private val EXTRA_HEALTH_PERMISSIONS = listOf(
    "android.permission.health.WRITE_LEAN_BODY_MASS",
    "android.permission.health.WRITE_BONE_MASS",
    "android.permission.health.WRITE_BODY_WATER_MASS",
    "android.permission.health.WRITE_BASAL_METABOLIC_RATE",
)

/**
 * Declares missing Android Health Connect body-composition permissions AND hooks
 * HealthConnectClient.insertRecords at runtime so MovingLife automatically syncs
 * Lean Body Mass, Bone Mass, Body Water, and BMR alongside every WeightRecord.
 */
@Suppress("unused")
val movingLifeHealthConnectPatch = bytecodePatch(
    name = "Full Health Connect body-comp sync",
    description = "Declares and actively syncs Lean Body Mass, Bone Mass, Body Water, and BMR to Android Health Connect whenever MovingLife uploads a weigh-in.",
    default = true,
) {
    compatibleWith(MOVINGLIFE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    dependsOn(
        resourcePatch {
            execute {
                document("AndroidManifest.xml").use { doc ->
                    val manifestNode = doc.documentElement ?: return@use
                    val existing = doc.getElementsByTagName("uses-permission")
                    val existingNames = (0 until existing.length).mapNotNull { i ->
                        (existing.item(i) as? Element)?.getAttribute("android:name")
                    }.toHashSet()

                    for (perm in EXTRA_HEALTH_PERMISSIONS) {
                        if (perm in existingNames) continue
                        val el = doc.createElement("uses-permission")
                        el.setAttribute("android:name", perm)
                        manifestNode.appendChild(el)
                    }
                }
            }
        },
    )

    execute {
        val targets = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type in HC_CLIENT_CLASSES) {
                targets.add(classDef.type)
            }
        }
        for (type in targets) {
            val mutableClass = mutableClassDefByOrNull(type) ?: continue
            for (method in mutableClass.methods) {
                if (method.name == "insertRecords" &&
                    method.parameterTypes.size == 2 &&
                    method.parameterTypes[0].toString() == "Ljava/util/List;" &&
                    method.implementation != null
                ) {
                    method.addInstructions(
                        0,
                        """
                            invoke-static/range { p1 .. p1 }, $HC_BRIDGE_CLASS->augmentRecords(Ljava/util/List;)Ljava/util/List;
                            move-result-object p1
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}
