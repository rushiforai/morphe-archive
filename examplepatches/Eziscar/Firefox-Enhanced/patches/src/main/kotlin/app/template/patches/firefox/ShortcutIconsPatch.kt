package app.template.patches.firefox

import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MODS = "Lapp/template/extension/FirefoxMods;"
private const val SHORTCUTS = "Lapp/template/extension/Shortcuts;"
private const val TOP_SITES = "Lorg/mozilla/fenix/home/topsites/TopSitesKt;"

private val FIREFOX_ICONS = Compatibility(
    name = "Firefox",
    packageName = "org.mozilla.firefox",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF7139,
    targets = listOf(
        AppTarget(version = "162.0.3", isExperimental = true),
        AppTarget(version = "161.0.1", isExperimental = true),
    ),
)

@Suppress("unused")
val shortcutIconsPatch = patch(
    name = "Load shortcut icons",
    description = "Sharp shortcut icons that show at once from a saved copy and stay " +
        "visible in light and dark mode.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    dependsOn(composeViewsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // Class names change every build, so find them by the text they print.
        fun classWith(text: String) = classDefByStrings(text).map { it.type }.singleOrNull()
            ?: throw PatchException("Expected one class with \"$text\"")

        val request = classWith("IconRequest(url=")
        val resource = classWith("Resource(url=")

        // The function that downloads icons: (Context, IconRequest, List, List, size).
        val loaders = mutableListOf<String>()
        classDefForEach { classDef ->
            val found = classDef.methods.any { method ->
                val types = method.parameterTypes.map { it.toString() }
                types.size == 5 && types[0] == "Landroid/content/Context;" && types[1] == request &&
                    types[2] == "Ljava/util/List;" && types[3] == "Ljava/util/List;"
            }
            if (found) loaders += classDef.type
        }
        val loader = loaders.singleOrNull()
            ?: throw PatchException("Expected one icon loader, found $loaders")

        mutableClassDefBy(loader).methods.single { method ->
            val types = method.parameterTypes.map { it.toString() }
            types.size == 5 && types[1] == request
        }.addInstructions(
            0,
            """
                const-class v0, $resource
                invoke-static { p1, v0 }, $MODS->icons(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;
                move-result-object p1
                check-cast p1, $request
            """,
        )

        val topSites = mutableClassDefBy(TOP_SITES).methods
        fun topSite(name: String) = topSites.firstOrNull { it.name.startsWith(name) }
            ?: throw PatchException("$name not found.")

        // Our own view draws the icon, from the saved copy when there is one.
        val favicon = topSite("TopSiteFavicon-")
        val code = favicon.instructionsOrNull!!.toList()
        val index = code.indexOfFirst {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            val types = call?.parameterTypes?.map { type -> type.toString() }
            types != null && types.size == 9 && types[0] == "Ljava/lang/String;" &&
                types[2] == "F" && types[3] == "Z" && types[4] == "Ljava/lang/String;"
        }
        val draw = code.getOrNull(index) as? Instruction3rc
            ?: throw PatchException("Shortcut icon drawing not found.")
        // Arguments: address, modifier, size, private, image, shape, composer, flags, defaults.
        val address = draw.startRegister
        if (address + 6 > 15) throw PatchException("Shortcut icon registers changed.")
        favicon.replaceInstruction(
            index,
            "invoke-static { v$address, v${address + 2}, v${address + 6} }, " +
                "$SHORTCUTS->icon(Ljava/lang/String;FLjava/lang/Object;)V",
        )

        val card = topSite("TopSiteFaviconCard-")

        // The card remembers a value itself; use the same two composer methods.
        val calls = card.instructionsOrNull!!.toList().mapNotNull {
            if (it.opcode != Opcode.INVOKE_INTERFACE) null
            else (it as ReferenceInstruction).reference as MethodReference
        }
        val read = calls.firstOrNull {
            it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("Composer read method not found.")
        val write = calls.firstOrNull {
            it.definingClass == read.definingClass && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/Object;")
        } ?: throw PatchException("Composer write method not found.")
        val extension = mutableClassDefBy(SHORTCUTS).methods
        mapOf("composerRead" to read.name, "composerWrite" to write.name).forEach { (name, value) ->
            extension.first { it.name == name }.addInstructions(
                0,
                """
                    const-string v0, "$value"
                    return-object v0
                """,
            )
        }

    }
}
