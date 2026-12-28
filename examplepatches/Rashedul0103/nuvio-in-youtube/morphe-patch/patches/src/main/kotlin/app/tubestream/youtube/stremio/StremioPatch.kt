package app.tubestream.youtube.stremio

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.Document
import java.lang.reflect.Modifier

internal val stremioResourcePatch = resourcePatch(
    description = "Registers Stremio activities while reusing YouTube's existing drawables and theme tokens."
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val appNode = document.getElementsByTagName("application").item(0)
                ?: return@use
            val doc = appNode.ownerDocument

            fun addActivity(
                className: String,
                configChanges: String,
                theme: String,
                pip: Boolean = false,
                exported: Boolean = false,
                excludeFromRecents: Boolean = false,
                noHistory: Boolean = false,
                taskAffinity: String? = null
            ) {
                val exists = (0 until appNode.childNodes.length).any { idx ->
                    val node = appNode.childNodes.item(idx)
                    node.attributes?.getNamedItem("android:name")?.nodeValue == className
                }
                if (exists) return

                val activity = doc.createElement("activity")
                activity.setAttribute("android:name", className)
                activity.setAttribute("android:exported", if (exported) "true" else "false")
                activity.setAttribute("android:hardwareAccelerated", "true")
                activity.setAttribute("android:configChanges", configChanges)
                activity.setAttribute("android:theme", theme)
                if (pip) activity.setAttribute("android:supportsPictureInPicture", "true")
                if (excludeFromRecents) activity.setAttribute("android:excludeFromRecents", "true")
                if (noHistory) activity.setAttribute("android:noHistory", "true")
                if (taskAffinity != null) activity.setAttribute("android:taskAffinity", taskAffinity)
                appNode.appendChild(activity)
            }

            addActivity(
                "app.tubestream.extension.stremio.StremioActivity",
                "orientation|screenSize|keyboardHidden|uiMode",
                "@android:style/Theme.Material.NoActionBar"
            )
            addActivity(
                "app.tubestream.extension.stremio.YouTubeStyledPlayerActivity",
                "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden|uiMode",
                "@android:style/Theme.Black.NoTitleBar.Fullscreen",
                pip = true
            )
            addActivity(
                "app.tubestream.extension.stremio.TubeStreamShortcutActivity",
                "orientation|screenSize|keyboardHidden|uiMode",
                "@android:style/Theme.Translucent.NoTitleBar",
                exported = true,
                excludeFromRecents = true,
                noHistory = true,
                taskAffinity = ""
            )
        }

        document("res/values/strings.xml").use { doc: Document ->
            val resources = doc.getElementsByTagName("resources").item(0) ?: return@use
            fun addString(name: String, value: String) {
                val exists = (0 until resources.childNodes.length).any { idx ->
                    resources.childNodes.item(idx).attributes?.getNamedItem("name")?.nodeValue == name
                }
                if (exists) return
                val el = doc.createElement("string")
                el.setAttribute("name", name)
                el.textContent = value
                resources.appendChild(el)
            }
            addString("tubestream_tab_label", "TubeStream")
            addString("tubestream_addon_error", "Addon unavailable. YouTube playback is unaffected.")
        }
    }
}

@Suppress("unused")
val stremioIntegrationPatch = bytecodePatch(
    name = "TubeStream inside YouTube",
    description = "Stremio addon browser with TubeStream UI, Media3 ExoPlayer, caching, and backup/restore.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "YouTube",
            packageName = "com.google.android.youtube",
            apkFileType = ApkFileType.APK,
            appIconColor = 0xFF0033,
            targets = listOf(
                AppTarget(version = "21.35.448")
            )
        )
    )

    dependsOn(stremioResourcePatch)
    extendWith("extensions/stremio.mpe")

    execute {
        // Strategy: LOGO-SLOT via unobfuscated MainActivity lifecycle hook.
        // Never fails silently — works for YouTube, Premium, Music, and any custom Morphe logo.
        val hostClassDef = MainActivityTargets.ACTIVITY_DESCRIPTORS
            .firstNotNullOfOrNull { descriptor -> classDefByOrNull(descriptor) }
            ?: throw PatchException(
                "Could not locate YouTube MainActivity/WatchWhileActivity in APK."
            )

        // Walk up the in-APK superclass chain in case MainActivity inherits its lifecycle method
        // from an intermediate base class in YouTube 21.35.448 (stopping before framework classes).
        var currentClass = hostClassDef
        var resolvedClassType: String? = null
        var resolvedMethodTriple: Triple<String, List<String>, String>? = null
        val visited = mutableSetOf<String>()

        while (visited.add(currentClass.type)) {
            if (currentClass.type.startsWith("Landroid/")) break
            val match = MainActivityTargets.LIFECYCLE_METHODS.firstOrNull { (methodName, params, ret) ->
                currentClass.methods.any { m ->
                    m.name == methodName &&
                        m.returnType == ret &&
                        m.parameterTypes.map { it.toString() } == params &&
                        !Modifier.isStatic(m.accessFlags) &&
                        !Modifier.isAbstract(m.accessFlags) &&
                        !Modifier.isNative(m.accessFlags) &&
                        m.implementation != null &&
                        m.implementation!!.registerCount >= 1 + m.parameterTypes.size
                }
            }
            if (match != null) {
                resolvedClassType = currentClass.type
                resolvedMethodTriple = match
                break
            }
            val superType = currentClass.superclass ?: break
            currentClass = classDefByOrNull(superType) ?: break
        }

        val targetType = resolvedClassType
            ?: throw PatchException(
                "Could not locate onResume/onPostCreate/onStart/onCreate on ${hostClassDef.type} or its YouTube superclasses."
            )
        val (methodName, params, ret) = resolvedMethodTriple!!
        val targetClass = mutableClassDefBy(targetType)
        val targetMethod = targetClass.methods.first { m ->
            m.name == methodName &&
                m.returnType == ret &&
                m.parameterTypes.map { it.toString() } == params &&
                !Modifier.isStatic(m.accessFlags) &&
                m.implementation != null
        }

        // Verified non-static instance method returning V: p0 is the Activity instance.
        // Use invoke-static/range so p0 works even when registerCount > 16 (p0 >= v16).
        val hookInstruction =
            "invoke-static/range {p0 .. p0}, Lapp/tubestream/extension/stremio/StremioExtension;->onHostActivityResume(Landroid/app/Activity;)V"

        if (methodName == "onResume" || methodName == "onPostCreate" || methodName == "onStart") {
            // Inject at method entry where p0 is guaranteed to be `this` (never clobbered by R8)
            // and runs regardless of early returns or branch labels.
            targetMethod.addInstruction(0, hookInstruction)
        } else {
            // Fallback (onCreate): inject before every return instruction so super.onCreate runs first.
            // Note: dexlib2's Opcode.name field is lowercase (e.g. "return-void"), not "RETURN_VOID".
            val returnIndices = targetMethod.implementation!!.instructions
                .toList()
                .mapIndexedNotNull { index, instruction ->
                    if (instruction.opcode.name.equals("return-void", ignoreCase = true) ||
                        instruction.opcode.name.startsWith("return", ignoreCase = true)
                    ) {
                        index
                    } else {
                        null
                    }
                }
                .asReversed()

            if (returnIndices.isEmpty()) {
                throw PatchException("No return instruction found in $targetType->$methodName.")
            }

            // Replace each return-void with the hook and append return-void so branch labels targeting
            // the original return instruction execute our hook before returning.
            for (returnIndex in returnIndices) {
                targetMethod.replaceInstruction(returnIndex, hookInstruction)
                targetMethod.addInstruction(returnIndex + 1, "return-void")
            }
        }
    }
}

