package app.zaxor.patches.maps.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val VEHICLE_PERMISSION = "com.bydopenremote.app.permission.READ_VEHICLE"
private const val BYD_PACKAGE = "com.bydopenremote.app"
private const val BYD_EXT = "Lapp/zaxor/extension/maps/MapsBydVehicle;"

private val bydVehiclePermissionPatch = resourcePatch(
    description = "Declares read-only byd-open-remote vehicle permission and package visibility.",
) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement
            val hasPerm = (0 until doc.getElementsByTagName("uses-permission").length)
                .map { doc.getElementsByTagName("uses-permission").item(it) as Element }
                .any { it.getAttributeNS(ANDROID_NS, "name") == VEHICLE_PERMISSION }
            if (!hasPerm) {
                root.appendChild(doc.createElement("uses-permission").apply {
                    setAttributeNS(ANDROID_NS, "android:name", VEHICLE_PERMISSION)
                })
            }
            val queries = (0 until doc.getElementsByTagName("queries").length)
                .map { doc.getElementsByTagName("queries").item(it) as Element }
                .firstOrNull { it.parentNode == root }
                ?: doc.createElement("queries").also { root.appendChild(it) }
            val hasPkg = (0 until queries.getElementsByTagName("package").length)
                .map { (queries.getElementsByTagName("package").item(it) as Element).getAttributeNS(ANDROID_NS, "name") }
                .any { it == BYD_PACKAGE }
            if (!hasPkg) {
                queries.appendChild(doc.createElement("package").apply {
                    setAttributeNS(ANDROID_NS, "android:name", BYD_PACKAGE)
                })
            }
        }
    }
}

/**
 * Appends BYD EV battery state-of-charge & remaining range from `byd-open-remote`'s read-only
 * ContentProvider onto the turn-card navigation status line (both phone and Android Auto).
 * 100% non-root; silent no-op if `byd-open-remote` is not installed. Opt-in (default = false).
 * Based on kennyric/byd-maps-patches (GPL-3.0), structurally ported to 26.47+.
 */
@Suppress("unused")
val bydBatteryRangePatch = bytecodePatch(
    name = "BYD EV battery & range on navigation card",
    description = "Optional: appends your BYD EV's live battery percentage and remaining electric range " +
        "(from byd-open-remote) to the navigation card status line on phone and Android Auto. Toggleable in Customization.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch, bydVehiclePermissionPatch)

    execute {
        // Structurally resolve TurnCardStatus value class (`Lbmaw;` on 26.47, `Lbltz;` on 26.44):
        // 4-arg ctor `(L<enum>;, Ljava/lang/String;, Lj$/util/Optional;, L<other>;)V` with field `b: Ljava/lang/String;`
        // and 4 instance fields total, matching exact parameter types.
        val candidates = mutableListOf<String>()
        classDefForEach { c ->
            if (ownExtensionClass(c.type) || c.superclass != "Ljava/lang/Object;") return@classDefForEach
            val fields = c.instanceFields.toList()
            if (fields.size != 4) return@classDefForEach
            if (fields.none { it.name == "b" && it.type == "Ljava/lang/String;" }) return@classDefForEach
            if (fields.none { it.type == "Lj\$/util/Optional;" }) return@classDefForEach
            val hasCtor = c.methods.any { m ->
                m.name == "<init>" && m.parameterTypes.size == 4 &&
                    m.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                    m.parameterTypes[2].toString() == "Lj\$/util/Optional;" &&
                    m.parameterTypes[0].toString().startsWith("L") &&
                    m.parameterTypes[3].toString().startsWith("L") &&
                    classDefByOrNull(m.parameterTypes[0].toString())?.superclass == "Ljava/lang/Enum;"
            }
            if (hasCtor) candidates += c.type
        }
        val statusType = candidates.singleOrNull()
            ?: throw PatchException("BYD EV battery card: expected 1 TurnCardStatus value class, found $candidates")

        val statusCls = mutableClassDefBy(statusType)
        val ctor = statusCls.methods.single { m ->
            m.name == "<init>" && m.parameterTypes.size == 4 &&
                m.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                m.parameterTypes[2].toString() == "Lj\$/util/Optional;"
        }
        val instructions = ctor.implementation!!.instructions
        val superCall = instructions.indexOfFirst { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_DIRECT &&
                ref?.definingClass == "Ljava/lang/Object;" &&
                ref.name == "<init>" &&
                ref.parameterTypes.isEmpty()
        }
        if (superCall < 0) throw PatchException("BYD EV battery card: $statusType ctor has no Object.<init>")

        ctor.addInstructions(
            superCall + 1,
            """
                invoke-static/range { p2 .. p2 }, $BYD_EXT->decorate(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """,
        )

        markZaxorPatched("bydBatteryPatched")
    }
}
