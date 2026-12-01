package app.eviepatches.patches.compatibility

import app.eviepatches.shared.ANDROID
import app.eviepatches.shared.EvieResources
import app.eviepatches.shared.evieCompatibility
import app.eviepatches.shared.evieExtensionPatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.rewriter.DexRewriter
import com.android.tools.smali.dexlib2.rewriter.Rewriter
import com.android.tools.smali.dexlib2.rewriter.RewriterModule
import com.android.tools.smali.dexlib2.rewriter.Rewriters
import org.w3c.dom.Element
import java.security.MessageDigest

internal const val OLD_PREDICATE = "Lcom/android/internal/util/Predicate;"
internal const val NEW_PREDICATE = "Lapp/eviepatches/extension/Predicate;"

private val frescoCompatibilityPatch = bytecodePatch {
    dependsOn(evieExtensionPatch)
    execute {
        val rewriter = DexRewriter(object : RewriterModule() {
            override fun getTypeRewriter(rewriters: Rewriters): Rewriter<String> =
                Rewriter { if (it == OLD_PREDICATE) NEW_PREDICATE else it }
        })
        var changed = 0
        classDefForEach { original ->
            if (original.type.startsWith("Lcom/facebook/") && (
                OLD_PREDICATE in original.interfaces ||
                    original.fields.any { it.type == OLD_PREDICATE } ||
                    original.methods.any { method ->
                        method.returnType == OLD_PREDICATE || OLD_PREDICATE in method.parameterTypes ||
                            method.implementation?.instructions?.any {
                                it is ReferenceInstruction && it.reference.toString().contains(OLD_PREDICATE)
                            } == true
                    }
                )) {
                val rewritten = rewriter.classDefRewriter.rewrite(original)
                val methods = rewritten.methods.map(::MutableMethod)
                val fields = rewritten.fields.map(::MutableField)
                val interfaces = rewritten.interfaces.toList()
                mutableClassDefBy(original).apply {
                    this.methods.clear()
                    this.methods.addAll(methods)
                    this.fields.clear()
                    this.fields.addAll(fields)
                    this.interfaces.clear()
                    this.interfaces.addAll(interfaces)
                }
                changed++
            }
        }
        if (changed == 0) throw PatchException("Evie's original Fresco predicate references were not found.")
    }
}

@Suppress("unused")
val compatibilityPatch = resourcePatch(
    name = "64-bit compatibility",
    description = "Adds matching official 64-bit native libraries and fixes obsolete permission and image-cache references.",
    default = false,
) {
    category("Compatibility")
    compatibleWith(evieCompatibility)
    dependsOn(frescoCompatibilityPatch)
    execute {
        val originals = mapOf(
            "libduktape.so" to "5fc9fab8cc0a9546db026accf6ca602c7bcdc8d4eab2bb7b646c1b7a529c72f0",
            "libimagepipeline.so" to "3407a306dd7cd3d0925f8dd734a441072954fb9e13770e7404158cc861d9e2a9",
            "libgifimage.so" to "dd8013b35e5b54ab6917a66a177d051660b6108ea58b936a08f3da9ba3169964",
        )
        for ((library, expected) in originals) {
            val original = get("lib/armeabi-v7a/$library")
            val hash = MessageDigest.getInstance("SHA-256").digest(original.readBytes())
                .joinToString("") { "%02x".format(it) }
            if (hash != expected) throw PatchException("Unsupported Evie native library: $library")
            for (abi in listOf("arm64-v8a", "x86_64")) {
                val target = get("lib/$abi/$library")
                if (!target.parentFile.isDirectory && !target.parentFile.mkdirs()) {
                    throw PatchException("Cannot create Evie native library directory.")
                }
                target.writeBytes(EvieResources.read("evie-native/$abi/$library"))
            }
        }
        document("AndroidManifest.xml").use { manifest ->
            val activities = manifest.getElementsByTagName("activity")
            val launcher = (0 until activities.length).map { activities.item(it) as Element }
                .single { it.getAttributeNS(ANDROID, "name") == "com.voxel.launcher3.Launcher" }
            launcher.setAttributeNS(ANDROID, "android:excludeFromRecents", "true")
            val obsoleteRecents = (0 until activities.length).map { activities.item(it) as Element }
                .single { it.getAttributeNS(ANDROID, "name") ==
                    "com.voxel.simplesearchlauncher.activity.IncludeRecentsActivity" }
            obsoleteRecents.parentNode.removeChild(obsoleteRecents)
            val permissions = manifest.getElementsByTagName("permission")
            for (index in 0 until permissions.length) {
                val permission = permissions.item(index) as Element
                if (permission.getAttributeNS(ANDROID, "permissionGroup") == "android.permission-group.SYSTEM_TOOLS") {
                    permission.removeAttributeNS(ANDROID, "permissionGroup")
                }
            }
        }
        val notice = get("assets/load-patches/evie-native-NOTICE.txt")
        if (!notice.parentFile.isDirectory && !notice.parentFile.mkdirs()) {
            throw PatchException("Cannot create Evie native notice directory.")
        }
        notice.writeBytes(EvieResources.read("evie-native/NOTICE.txt"))
    }
}
