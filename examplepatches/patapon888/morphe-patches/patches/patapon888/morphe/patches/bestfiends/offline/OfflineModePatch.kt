package patapon888.morphe.patches.bestfiends.offline

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import patapon888.morphe.patches.bestfiends.BEST_FIENDS

/** A small class without a static initializer that is always in the primary dex file. */
private const val HELPER_CLASS = "Landroidx/multidex/MultiDexApplication;"

/** A Java API that opens a connection, whose calls are replaced by calls that throw an [IOException][exception]. */
private class NetworkCall(
    val definingClass: String,
    val name: String,
    val parameters: List<String>,
    val returnType: String,
    val exception: String,
    val isStatic: Boolean = false,
    val excludedClasses: Set<String> = emptySet(),
)

private const val IO_EXCEPTION = "Ljava/io/IOException;"
private const val UNKNOWN_HOST = "Ljava/net/UnknownHostException;"

private val NETWORK_CALLS = listOf(
    NetworkCall(
        "Ljava/net/URL;", "openConnection", emptyList(), "Ljava/net/URLConnection;", IO_EXCEPTION,
    ),
    NetworkCall(
        "Ljava/net/URL;", "openStream", emptyList(), "Ljava/io/InputStream;", IO_EXCEPTION,
        // Reads service files inside the APK, not the network.
        excludedClasses = setOf("Lkotlinx/coroutines/internal/FastServiceLoader;"),
    ),
    NetworkCall(
        "Ljava/net/InetAddress;", "getByName", listOf("Ljava/lang/String;"), "Ljava/net/InetAddress;",
        UNKNOWN_HOST, isStatic = true,
    ),
    NetworkCall(
        "Ljava/net/InetAddress;", "getAllByName", listOf("Ljava/lang/String;"), "[Ljava/net/InetAddress;",
        UNKNOWN_HOST, isStatic = true,
    ),
    NetworkCall(
        "Ljava/net/Socket;", "connect", listOf("Ljava/net/SocketAddress;", "I"), "V", IO_EXCEPTION,
    ),
)

@Suppress("unused")
val offlineModePatch = patch(
    name = "Offline mode",
    description = "Stops the game from ever using the network. Levels, local progress and a local " +
        "schedule of solo events stay available, the gold shop is free and the fortune wheel has a free spin " +
        "every day. Ads, purchases, accounts, tournaments and team events do not work.",
    default = true,
) {
    compatibleWith(BEST_FIENDS)

    execute {
        // 1. Without this permission Android refuses every network connection of the app,
        //    whichever library or language tries to open it.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val permissions = manifest.elements()
                .filter { it.tag.startsWith("uses-permission") }
                .filter { it.attribute("android:name") == "android.permission.INTERNET" }
                .toList()
            if (permissions.isEmpty()) throw PatchException("The app does not request the INTERNET permission")
            permissions.forEach { it.remove() }
        }

        // 2. Tell the game it is offline, so it does not wait for servers, hide the buttons that need
        //    an account, and schedule events locally.
        val libraries = listApkEntries("lib/").toSet()
        val present = NATIVE_PATCHES.filter { it.path in libraries }
        // Morphe can strip architectures, so one library is enough.
        if (present.isEmpty()) throw PatchException("The APK has no libil2cpp.so of a supported architecture")
        present.groupBy { it.path }.forEach { (path, patches) ->
            val library = resourceFile(path)
            patches.forEach { it.apply(library) }
        }

        // 3. Android throws a SecurityException when the permission is missing, which the bundled SDKs
        //    do not expect. Throw the exception of a normal connection failure instead.
        val helperClass = mutableClassDefBy(HELPER_CLASS)
        NETWORK_CALLS.forEachIndexed { index, call ->
            val helper = helperClass.addMethod(
                name = "patch_offline$index",
                accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
                returnType = call.returnType,
                // The object of a virtual call becomes the first parameter, so registers stay the same.
                parameters = if (call.isStatic) call.parameters else listOf(call.definingClass) + call.parameters,
                smali = """
                    new-instance v0, ${call.exception}
                    const-string v1, "Offline mode"
                    invoke-direct { v0, v1 }, ${call.exception}-><init>(Ljava/lang/String;)V
                    throw v0
                """,
            )

            methodCall(
                definingClass = call.definingClass,
                name = call.name,
                parameters = call.parameters,
                returnType = call.returnType,
            ).matchAllMethodIndicesForEach { instructionIndex ->
                if (definingClass in call.excludedClasses) return@matchAllMethodIndicesForEach

                when (val instruction = getInstruction(instructionIndex)) {
                    is FiveRegisterInstruction -> {
                        val registers = listOf(
                            instruction.registerC, instruction.registerD, instruction.registerE,
                            instruction.registerF, instruction.registerG,
                        ).take(instruction.registerCount).joinToString { "v$it" }
                        replaceInstruction(instructionIndex, "invoke-static { $registers }, $helper")
                    }

                    is RegisterRangeInstruction -> {
                        val first = instruction.startRegister
                        val last = first + instruction.registerCount - 1
                        replaceInstruction(instructionIndex, "invoke-static/range { v$first .. v$last }, $helper")
                    }
                }
            }
        }
    }
}
