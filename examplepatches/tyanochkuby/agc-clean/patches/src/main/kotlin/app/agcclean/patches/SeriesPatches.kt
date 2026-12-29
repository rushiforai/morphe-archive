package app.agcclean.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

private const val TESTED_ON = "Only tested on a Pixel 9."

@Suppress("unused")
val missingImageFixPatch = patch(
    name = "Fix crash in long series",
    description = "Skips one photo when memory runs out, instead of closing the app and losing every photo in the queue.",
    default = true,
) {
    compatibleWith(AGC)

    execute {
        // AGC added these three instructions to Google's code. They read the raw image without checking that there is one.
        mutableClassDefBy("Lila;").methods.single { it.name == "d" && it.parameterTypes.size == 4 }.apply {
            addInstructions(0, "if-eqz p1, :no_image", ExternalLabel("no_image", instructions[3]))
        }
    }
}

private const val HDR_CAPTURE = "Lldy;"

/** Free frame buffers a new photo needs. Some of them are gone by the time it starts. */
private const val FREE_BUFFERS = 10

@Suppress("unused")
val freeBuffersPatch = patch(
    name = "No lost photos in quick series",
    description = "Starts a photo only when there is room for its frames. Without this, a photo in a quick series can end up without frames and fail.",
    default = true,
) {
    compatibleWith(AGC)

    execute {
        val capture = mutableClassDefBy(HDR_CAPTURE)
        // Google's condition for the shutter, and enough room in the buffers this photo takes its frames from.
        val isReady = ImmutableMethod(
            HDR_CAPTURE, "isReady", emptyList(), "Loyd;", AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, $HDR_CAPTURE->b:Lkuc;
                    invoke-interface { v0 }, Lkuc;->a()Loyd;
                    move-result-object v0
                    iget-object v1, p0, $HDR_CAPTURE->d:Lldx;
                    iget-object v1, v1, Lldx;->b:Lljk;
                    invoke-interface { v1 }, Lljk;->g()Lpgo;
                    move-result-object v1
                    invoke-interface { v1 }, Lpgo;->b()Loyd;
                    move-result-object v1
                    const/16 v2, $FREE_BUFFERS
                    invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                    move-result-object v2
                    invoke-static { v1, v2 }, Loyi;->d(Loyd;Ljava/lang/Comparable;)Loyd;
                    move-result-object v1
                    filled-new-array { v0, v1 }, [Loyd;
                    move-result-object v0
                    invoke-static { v0 }, Loyi;->c([Loyd;)Loyd;
                    move-result-object v0
                    return-object v0
                """,
            )
        }
        capture.methods.add(isReady)
        method(HDR_CAPTURE, "a").addInstructions(
            0,
            """
                invoke-virtual { p0 }, $HDR_CAPTURE->isReady()Loyd;
                move-result-object p0
                return-object p0
            """,
        )
    }
}

@Suppress("unused")
val fastSeriesPatch = patch(
    name = "Faster series",
    description = "Merges 5 frames instead of up to 11 for photos taken within 3 seconds of the last one. Adds slight grain in dark areas. $TESTED_ON",
    default = true,
) {
    compatibleWith(AGC)
    extendWith(EXTENSION)

    execute { addLibrary("seriesframes") }
}

private val gpuLibraryPatch = patch {
    compatibleWith(AGC)
    extendWith(EXTENSION)

    execute {
        addLibrary("gpusteps")
        // Android only lets an app open vendor libraries that its manifest names.
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(
                document.createElement("uses-native-library").apply {
                    setAttribute("android:name", "libOpenCL.so")
                    setAttribute("android:required", "false")
                },
            )
        }
    }
}

@Suppress("unused")
val gpuPatch = patch(
    name = "Finish photos on the GPU",
    description = "Moves the slowest processing steps from the CPU to the graphics chip and reuses image memory between photos. Works best with 1-2 GB of free memory, see the README. Falls back to the CPU if the graphics chip fails. $TESTED_ON",
    default = true,
) {
    compatibleWith(AGC)
    dependsOn(gpuLibraryPatch)
}

@Suppress("unused")
val heicPatch = patch(
    name = "Save photos as HEIC",
    description = "Saves smaller files faster with the phone's video encoder. Portraits stay JPEG. $TESTED_ON",
    default = true,
) {
    compatibleWith(AGC)
    // The library also splits the picture for the encoder.
    dependsOn(gpuLibraryPatch)
    extendWith(EXTENSION)

    execute {
        val heicPhoto = "$EXTENSION_PACKAGE/heic/HeicPhoto;"

        method("Lilx;", "a", "Linl;", "Lilv;").apply {
            val encode = indexOfCall("Lcom/google/googlex/gcam/imageio/JpgHelper;", "encodeRgbToJpegAsByteArrayImpl")
            addInstructions(
                encode,
                """
                    iget-boolean v4, v2, Lilv;->e:Z
                    if-nez v4, :as_jpeg
                    iget-object v4, v2, Lilv;->c:Lj${'$'}/util/Optional;
                    invoke-virtual { v4 }, Lj${'$'}/util/Optional;->isPresent()Z
                    move-result v4
                    if-nez v4, :as_jpeg
                    invoke-static/range { v13 .. v21 }, $heicPhoto->encode(JJIFFFI)[B
                    move-result-object v4
                    goto :encoded
                """,
                ExternalLabel("as_jpeg", instructions[encode]),
                ExternalLabel("encoded", instructions[encode + 2]),
            )
        }

        mutableClassDefBy("Lptb;").methods.single { method ->
            method.implementation?.instructions?.any { it.isCallOf("Lqar;", "e") } == true
        }.apply {
            val setName = indexOfCall("Lqar;", "e") + 1
            addInstructions(
                setName,
                """
                    invoke-static { v7 }, $heicPhoto->isHeic(Ljava/lang/String;)Z
                    move-result v7
                    if-eqz v7, :type_known
                    iget-object v7, p0, Lptb;->b:Lptf;
                    iget-object v7, v7, Lptf;->f:Ljava/lang/String;
                    const-string v8, "image/heic"
                    invoke-virtual { v6, v7, v8 }, Lqar;->e(Ljava/lang/String;Ljava/lang/String;)V
                """,
                ExternalLabel("type_known", instructions[setName]),
            )
            addInstructions(
                indexOfCall("Landroid/content/ContentProviderOperation;", "newUpdate"),
                """
                    iget-object v6, p0, Lptb;->b:Lptf;
                    iget-object v6, v6, Lptf;->b:Landroid/content/ContentResolver;
                    invoke-static { v6, v5, v7 }, $heicPhoto->publish(Landroid/content/ContentResolver;Landroid/net/Uri;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v7
                """,
            )
        }
    }
}
