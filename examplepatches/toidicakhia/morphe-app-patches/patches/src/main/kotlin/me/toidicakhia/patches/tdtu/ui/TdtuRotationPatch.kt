package me.toidicakhia.patches.tdtu.ui

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.tdtu.TDTU_MAIN_ACTIVITY_TYPE
import me.toidicakhia.patches.tdtu.getAndroidAttr
import me.toidicakhia.patches.tdtu.removeAndroidAttr
import me.toidicakhia.patches.tdtu.setAndroidAttr
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val TDTU_MAIN_ACTIVITY_NAME = "tdtu.edu.vn.apptdtsinhvien.MainActivity"
private const val TDTU_MAIN_ACTIVITY_RELATIVE = ".MainActivity"

// ActivityInfo.CONFIG_ORIENTATION | CONFIG_SCREEN_LAYOUT | CONFIG_SCREEN_SIZE | CONFIG_SMALLEST_SCREEN_SIZE
private const val REQUIRED_CONFIG_CHANGES_MASK = 0x0080L or 0x0100L or 0x0400L or 0x0800L

private val REQUIRED_CONFIG_CHANGES_FLAGS = listOf(
    "orientation",
    "screenSize",
    "smallestScreenSize",
    "screenLayout",
)

private fun isTdtuMainActivity(name: String?): Boolean =
    name == TDTU_MAIN_ACTIVITY_NAME || name == TDTU_MAIN_ACTIVITY_RELATIVE

private fun mergeRotationConfigChanges(existing: String?): String {
    val trimmed = existing.orEmpty().trim()
    if (trimmed.startsWith("0x", ignoreCase = true)) {
        val parsed = trimmed.substring(2).toLongOrNull(16)
        if (parsed != null) {
            return "0x${(parsed or REQUIRED_CONFIG_CHANGES_MASK).toString(16)}"
        }
    }
    trimmed.toLongOrNull(10)?.let { parsed ->
        return "0x${(parsed or REQUIRED_CONFIG_CHANGES_MASK).toString(16)}"
    }

    val merged = linkedSetOf<String>()
    trimmed.split("|").map { it.trim() }.filter { it.isNotEmpty() }.forEach { merged += it }
    merged += REQUIRED_CONFIG_CHANGES_FLAGS
    return merged.joinToString("|")
}

internal fun applyRotationAndMultiWindowManifest(doc: Document) {
    (doc.getElementsByTagName("application").item(0) as? Element)
        ?.setAndroidAttr("resizeableActivity", "true")

    val activities = doc.getElementsByTagName("activity")
    var updated = false
    for (i in 0 until activities.length) {
        val activity = activities.item(i) as? Element ?: continue
        if (!isTdtuMainActivity(activity.getAndroidAttr("name"))) continue

        activity.setAndroidAttr("screenOrientation", "unspecified")
        activity.setAndroidAttr("resizeableActivity", "true")
        activity.removeAndroidAttr("maxAspectRatio")
        activity.removeAndroidAttr("minAspectRatio")
        activity.setAndroidAttr(
            "configChanges",
            mergeRotationConfigChanges(activity.getAndroidAttr("configChanges")),
        )
        updated = true
    }

    if (!updated) {
        throw PatchException(
            "Could not find TDTU MainActivity ($TDTU_MAIN_ACTIVITY_NAME or $TDTU_MAIN_ACTIVITY_RELATIVE) in AndroidManifest.xml.",
        )
    }
}

internal val tdtuRotationManifestResourcePatch = patch {
    compatibleWith(TDTU_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use(::applyRotationAndMultiWindowManifest)
    }
}

internal fun addNoOpSetRequestedOrientation(mainActivityClass: MutableClass) {
    mainActivityClass.methods.removeAll { candidate ->
        candidate.name == "setRequestedOrientation" &&
            candidate.parameterTypes.size == 1 &&
            candidate.parameterTypes[0].toString() == "I" &&
            candidate.returnType == "V"
    }

    val impl = MutableMethodImplementation(2).apply {
        addInstruction(0, BuilderInstruction10x(Opcode.RETURN_VOID))
    }

    val noOpMethod = ImmutableMethod(
        mainActivityClass.type,
        "setRequestedOrientation",
        listOf(ImmutableMethodParameter("I", null, null)),
        "V",
        AccessFlags.PUBLIC.value,
        null,
        null,
        impl,
    ).toMutable()

    mainActivityClass.methods.add(noOpMethod)
}

@Suppress("unused")
val tdtuRotationPatch = patch(
    name = "Unlock screen rotation and multi-window",
    description = "Unlocks landscape/auto-rotation and split-screen/freeform multi-window mode for TDTU Student by updating AndroidManifest.xml and making MainActivity.setRequestedOrientation a no-op.",
    default = true,
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(tdtuRotationManifestResourcePatch)

    execute {
        addNoOpSetRequestedOrientation(mutableClassDefBy(TDTU_MAIN_ACTIVITY_TYPE))
    }
}
