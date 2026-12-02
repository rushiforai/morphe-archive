package app.morphe.patches.youtube.misc

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.util.addInstructionsWithLabels
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.io.InputStream

internal const val STARTUP_VIEW_DIAGNOSTICS = "Lapp/patchlab/diagnostics/StartupViewDiagnostics;"
private const val ACTIVITY_FIELD = "$STARTUP_VIEW_DIAGNOSTICS->activity:Landroid/app/Activity;"

private fun diagnosticsMethod(
    name: String,
    flags: Int,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    body: String,
): MutableMethod = ImmutableMethod(
    STARTUP_VIEW_DIAGNOSTICS,
    name,
    parameters.map { ImmutableMethodParameter(it, null, null) },
    returnType,
    flags,
    null,
    null,
    MutableMethodImplementation(registers),
).toMutable().apply {
    addInstructionsWithLabels(0, body.trimIndent())
}

// Generate a one-class extension so the delayed samples use the main thread without changing
// MainActivity's interfaces or introducing a build-time Android SDK dependency.
internal fun startupViewDiagnosticsDex(): InputStream {
    val constructor = diagnosticsMethod(
        "<init>", AccessFlags.PRIVATE.value or AccessFlags.CONSTRUCTOR.value,
        listOf("Landroid/app/Activity;"), "V", 2,
        """
            invoke-direct { p0 }, Ljava/lang/Object;-><init>()V
            iput-object p1, p0, $ACTIVITY_FIELD
            return-void
        """,
    )
    val schedule = diagnosticsMethod(
        "schedule", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        listOf("Landroid/app/Activity;"), "V", 5,
        """
            new-instance v0, $STARTUP_VIEW_DIAGNOSTICS
            invoke-direct { v0, p0 }, $STARTUP_VIEW_DIAGNOSTICS-><init>(Landroid/app/Activity;)V
            invoke-static { }, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
            move-result-object v1
            new-instance v3, Landroid/os/Handler;
            invoke-direct { v3, v1 }, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V
            const-wide/16 v1, 2000
            invoke-virtual { v3, v0, v1, v2 }, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
            const-wide/16 v1, 8000
            invoke-virtual { v3, v0, v1, v2 }, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
            return-void
        """,
    )
    val run = diagnosticsMethod(
        "run", AccessFlags.PUBLIC.value, emptyList(), "V", 5,
        """
            iget-object v0, p0, $ACTIVITY_FIELD
            invoke-virtual { v0 }, Landroid/app/Activity;->isDestroyed()Z
            move-result v1
            const-string v2, "$DIAGNOSTIC_LOG_TAG"
            if-eqz v1, :window
            const-string v1, "startup-ui: MainActivity destroyed"
            invoke-static { v2, v1 }, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            return-void
            :window
            invoke-virtual { v0 }, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v0
            invoke-virtual { v0 }, Landroid/view/Window;->peekDecorView()Landroid/view/View;
            move-result-object v0
            const-string v1, "$DIAGNOSTIC_LOG_TAG"
            if-nez v0, :has_decor
            const-string v2, "startup-ui: no decor view"
            invoke-static { v1, v2 }, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            return-void
            :has_decor
            const-string v2, "startup-ui: MainActivity decor has focus"
            invoke-virtual { v0 }, Landroid/view/View;->hasWindowFocus()Z
            move-result v3
            if-nez v3, :log
            const-string v2, "startup-ui: MainActivity decor has no focus"
            :log
            invoke-static { v1, v2 }, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            const/4 v1, 0
            const/16 v2, 48
            invoke-static { v0, v1, v2 }, $STARTUP_VIEW_DIAGNOSTICS->dump(Landroid/view/View;II)I
            return-void
        """,
    )
    val dump = diagnosticsMethod(
        "dump", AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        listOf("Landroid/view/View;", "I", "I"), "I", 11,
        """
            # Log class and geometry only; view text and content descriptions are not read.
            const/16 v0, 0x8
            new-array v0, v0, [Ljava/lang/Object;
            const/4 v1, 0x0
            invoke-static { p1 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x1
            invoke-virtual { p0 }, Ljava/lang/Object;->getClass()Ljava/lang/Class;
            move-result-object v2
            invoke-virtual { v2 }, Ljava/lang/Class;->getName()Ljava/lang/String;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x2
            invoke-virtual { p0 }, Landroid/view/View;->getId()I
            move-result v2
            invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x3
            invoke-virtual { p0 }, Landroid/view/View;->getVisibility()I
            move-result v2
            invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x4
            invoke-virtual { p0 }, Landroid/view/View;->isShown()Z
            move-result v2
            invoke-static { v2 }, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x5
            invoke-virtual { p0 }, Landroid/view/View;->getAlpha()F
            move-result v2
            invoke-static { v2 }, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x6
            new-instance v2, Landroid/graphics/Rect;
            invoke-direct { v2 }, Landroid/graphics/Rect;-><init>()V
            invoke-virtual { p0, v2 }, Landroid/view/View;->getHitRect(Landroid/graphics/Rect;)V
            aput-object v2, v0, v1
            const/4 v1, 0x7
            invoke-virtual { p0 }, Landroid/view/View;->getZ()F
            move-result v2
            invoke-static { v2 }, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;
            move-result-object v2
            aput-object v2, v0, v1
            const-string v1, "startup-ui: depth=%d %s id=0x%x visibility=%d shown=%s alpha=%s parentBounds=%s z=%s"
            invoke-static { v1, v0 }, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v0
            const-string v1, "$DIAGNOSTIC_LOG_TAG"
            invoke-static { v1, v0 }, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

            add-int/lit8 p2, p2, -0x1
            const/4 v0, 0x6
            if-ge p1, v0, :done
            instance-of v0, p0, Landroid/view/ViewGroup;
            if-eqz v0, :done
            check-cast p0, Landroid/view/ViewGroup;
            invoke-virtual { p0 }, Landroid/view/ViewGroup;->getChildCount()I
            move-result v0
            add-int/lit8 p1, p1, 0x1
            # Visit later children first because overlays are often added above the content.
            :next_child
            add-int/lit8 v0, v0, -0x1
            if-ltz v0, :done
            if-lez p2, :done
            invoke-virtual { p0, v0 }, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
            move-result-object v1
            invoke-static { v1, p1, p2 }, $STARTUP_VIEW_DIAGNOSTICS->dump(Landroid/view/View;II)I
            move-result p2
            goto :next_child
            :done
            return p2
        """,
    )
    val activity = ImmutableField(
        STARTUP_VIEW_DIAGNOSTICS, "activity", "Landroid/app/Activity;",
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, null, null, null,
    )
    val diagnosticsClass = ImmutableClassDef(
        STARTUP_VIEW_DIAGNOSTICS, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        "Ljava/lang/Object;", listOf("Ljava/lang/Runnable;"), null, null,
        listOf(activity), listOf(constructor, schedule, run, dump),
    )
    val output = MemoryDataStore()
    val dex = DexPool(Opcodes.getDefault())
    dex.internClass(diagnosticsClass)
    dex.writeTo(output)
    return output.data.inputStream()
}
