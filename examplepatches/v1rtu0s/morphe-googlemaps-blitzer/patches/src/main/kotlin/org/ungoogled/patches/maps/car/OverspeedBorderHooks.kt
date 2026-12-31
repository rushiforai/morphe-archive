package org.ungoogled.patches.maps.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val CAR_DISPLAY_PREF = "Lorg/ungoogled/car/CarDisplayPreference;"
private const val BORDER = "Lorg/ungoogled/car/OverspeedBorder;"

internal fun BytecodePatchContext.bridgeCarDisplayPreference() {
    val preference = mutableClassDefBy(CAR_DISPLAY_PREF)
    // The stock switch model uses a Boolean supplier and a checked-change callback.
    (preference.interfaces as MutableList<String>).addAll(listOf("Lbwhm;", "Luat;"))
    preference.methods.add(
        ImmutableMethod(
            CAR_DISPLAY_PREF, "createRow",
            listOf(ImmutableMethodParameter("Z", null, null)),
            "Ljava/lang/Object;", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null, null, MutableMethodImplementation(6),
        ).toMutable().apply {
            addInstructions(0, """
                new-instance v0, Luau;
                new-instance v1, $CAR_DISPLAY_PREF
                invoke-direct {v1, p0}, $CAR_DISPLAY_PREF-><init>(Z)V
                move-object v2, v1
                const/4 v3, 0x0
                invoke-virtual {v1}, $CAR_DISPLAY_PREF->title()Ljava/lang/CharSequence;
                move-result-object v4
                invoke-direct {v0, v1, v2, v3, v4}, Luau;-><init>(Lbwhm;Luat;Lbxyl;Ljava/lang/CharSequence;)V
                new-instance v1, Lcqsc;
                const/4 v2, 0x1
                invoke-direct {v1, v2, v0}, Lcqsc;-><init>(ILbhhr;)V
                return-object v1
            """)
        },
    )
    preference.methods.add(
        ImmutableMethod(
            CAR_DISPLAY_PREF, "createAlertPositionRow", emptyList(), "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(6),
        ).toMutable().apply {
            addInstructions(0, """
                new-instance v0, Luar;
                invoke-static {}, $CAR_DISPLAY_PREF->alertPositionTitle()Ljava/lang/CharSequence;
                move-result-object v1
                invoke-static {}, $CAR_DISPLAY_PREF->openAlertPositionSettings()Ljava/lang/Runnable;
                move-result-object v2
                const/4 v3, 0x0
                const/4 v4, 0x0
                const/4 v5, 0x0
                invoke-direct/range {v0 .. v5}, Luar;-><init>(Ljava/lang/CharSequence;Ljava/lang/Runnable;Ljava/lang/CharSequence;Lbhoc;Lbxyl;)V
                new-instance v1, Lcqsc;
                const/4 v2, 0x3
                invoke-direct {v1, v2, v0}, Lcqsc;-><init>(ILbhhr;)V
                return-object v1
            """)
        },
    )
}

internal fun BytecodePatchContext.bridgeOverspeedBorder() {
    // The projected speed-limit controller owns the native model for this display.
    val controller = mutableClassDefBy("Lred;")
    if (controller.fields.none { it.name == "f" && it.type == "Laibf;" }) {
        throw PatchException("Maps' projected speedometer model changed")
    }
    for ((name, result, bound) in listOf(Triple("d", "Luvv;", 1), Triple("g", "V", 0))) {
        val method = controller.methods.singleOrNull { it.name == name && it.returnType == result && it.parameterTypes.isEmpty() }
            ?: throw PatchException("Maps' projected speedometer lifecycle changed")
        method.addInstructions(0, """
            iget-object v0, p0, Lred;->f:Laibf;
            const/4 v1, $bound
            invoke-static {v0, v1}, $BORDER->bindNativeSpeedometer(Ljava/lang/Object;Z)V
        """)
    }

    val model = mutableClassDefBy("Laibf;")
    if (!listOf("l", "m").all { name -> model.fields.any { it.name == name && it.type == "I" } }) {
        throw PatchException("Maps' native speed and limit fields changed")
    }
    val border = mutableClassDefBy(BORDER)
    val reader = border.methods.single { it.name == "nativeOverLimit" }
    border.methods.remove(reader)
    border.methods.add(
        ImmutableMethod(
            BORDER, reader.name, reader.parameters, reader.returnType, reader.accessFlags,
            null, null, MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(0, """
                check-cast p0, Laibf;
                iget v0, p0, Laibf;->l:I
                if-lez v0, :under_limit
                iget v1, p0, Laibf;->m:I
                if-le v1, v0, :under_limit
                const/4 v0, 0x1
                return v0
                :under_limit
                const/4 v0, 0x0
                return v0
            """)
        },
    )
}
