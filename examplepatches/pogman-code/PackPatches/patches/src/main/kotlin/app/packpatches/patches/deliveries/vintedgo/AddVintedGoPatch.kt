package app.packpatches.patches.deliveries.vintedgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.packpatches.patches.deliveries.shared.Constants.COMPATIBILITY_DELIVERIES
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val EXTENSION_CLASS = "Lapp/packpatches/extension/deliveries/VintedGoPatch;"
internal const val PROVIDER_CLASS = "Lapp/packpatches/extension/deliveries/VintedGoProvider;"
private const val DELIVERY_HELPER = "Lcom/google/android/gms/internal/mlkit_vision_barcode/i0;"
private const val STATUS_HELPER = "Lcom/google/android/gms/internal/mlkit_vision_barcode/k0;"

@Suppress("unused")
val addVintedGoPatch = patch(
    name = "Add Vinted Go",
    description = "Adds the Vinted Go carrier. Its deliveries are not synchronized with the deliveries.orrs.de site, which does not know this carrier.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DELIVERIES)

    extendWith("extensions/extension.mpe")

    execute {
        val public = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)

        VintedGo.classDef.apply {
            setSuperClass("LQ5/i;")
            methods.removeAll { it.name == "<init>" }

            // The app names and colors a carrier from its resources, then caches them in these fields.
            // Filling them avoids adding resources: text color, background color, name (also the stored key),
            // displayed name, short name.
            addMethod("<init>", listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR), "V", emptyList(), """
                invoke-direct { p0 }, LQ5/i;-><init>()V
                const/4 v0, -0x1
                invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
                iput-object v0, p0, LQ5/i;->d:Ljava/lang/Integer;
                const v0, -0xffb9ac
                invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
                iput-object v0, p0, LQ5/i;->e:Ljava/lang/Integer;
                const-string v0, "Vinted Go"
                iput-object v0, p0, LQ5/i;->f:Ljava/lang/String;
                iput-object v0, p0, LQ5/i;->g:Ljava/lang/String;
                const-string v0, "Vinted"
                iput-object v0, p0, LQ5/i;->h:Ljava/lang/String;
                return-void
            """)

            // Carrier id: the name's resource id for the app's carriers, here a value that no resource has.
            addMethod("u", public, "I", emptyList(), """
                const v0, 0x56474f00
                return v0
            """)
            // Text and background color resources (abstract), unused thanks to the fields: white, black.
            addMethod("H", public, "I", emptyList(), """
                const v0, 0x106000b
                return v0
            """)
            addMethod("g", public, "I", emptyList(), """
                const v0, 0x106000c
                return v0
            """)

            // Tracking link.
            addMethod("m", public, "Ljava/lang/String;", listOf("LR5/a;", "I", "Ljava/lang/String;"), """
                const/4 v0, 0x1
                const/4 v1, 0x0
                invoke-static { p1, p2, v0, v1 }, $DELIVERY_HELPER->k(LR5/a;IZZ)Ljava/lang/String;
                move-result-object v0
                invoke-static { v0 }, $EXTENSION_CLASS->link(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """)

            // Recognizes a shared or copied link.
            addMethod("V", public, "V", listOf("LR5/a;", "Ljava/lang/String;"), """
                invoke-static { p2 }, $EXTENSION_CLASS->trackingNumber(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :other
                invoke-virtual { p1, v0 }, LR5/a;->L(Ljava/lang/String;)V
                :other
                return-void
            """)

            // Reads the page: adds each event that is not already there.
            addMethod("o0", public, "V", listOf("Ljava/lang/String;", "LR5/a;", "I", "Ld6/c;"), """
                invoke-static { p1 }, $EXTENSION_CLASS->events(Ljava/lang/String;)[[Ljava/lang/String;
                move-result-object v0
                array-length v1, v0
                const/4 v2, 0x0
                :next
                if-ge v2, v1, :end
                aget-object v3, v0, v2
                invoke-virtual { p2 }, LH5/i;->o()J
                move-result-wide v4
                const/4 v6, 0x0
                aget-object v6, v3, v6
                const/4 v7, 0x1
                aget-object v7, v3, v7
                const/4 v8, 0x2
                aget-object v8, v3, v8
                move v9, p3
                invoke-static/range { v4 .. v9 }, $STATUS_HELPER->i(JLjava/lang/String;Ljava/lang/String;Ljava/lang/String;I)LR5/l;
                move-result-object v4
                const/4 v5, 0x0
                const/4 v6, 0x1
                invoke-static { v4, v5, v6 }, LQ5/i;->b0(LR5/l;ZZ)Z
                add-int/lit8 v2, v2, 0x1
                goto :next
                :end
                return-void
            """)

            addMethod("register", listOf(AccessFlags.PUBLIC, AccessFlags.STATIC), "V", listOf("Ljava/util/ArrayList;"), """
                new-instance v0, $PROVIDER_CLASS
                invoke-direct { v0 }, $PROVIDER_CLASS-><init>()V
                invoke-virtual { p0, v0 }, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                return-void
            """)
        }

        CarrierListFingerprint.method.apply {
            val addAll = instructions.indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/util/Collections;->addAll(Ljava/util/Collection;[Ljava/lang/Object;)Z"
            }
            if (addAll < 0) throw PatchException("Carrier list not found")
            val list = (getInstruction(addAll) as FiveRegisterInstruction).registerC
            addInstruction(addAll + 1, "invoke-static { v$list }, $PROVIDER_CLASS->register(Ljava/util/ArrayList;)V")
        }

        // The drawer reads the name from its resource, which Vinted Go does not have: use the displayed name.
        DrawerMenuFingerprint.method.apply {
            fun indexOf(reference: String, from: Int = 0) = (from until instructions.size)
                .firstOrNull { (instructions[it] as? ReferenceInstruction)?.reference?.toString() == reference }
                ?: throw PatchException("$reference not found")

            val getName = indexOf("LQ5/i;->k()I")
            val carrier = getInstruction<FiveRegisterInstruction>(getName).registerC
            val name = getInstruction<OneRegisterInstruction>(getName + 1).registerA
            replaceInstruction(getName, "invoke-virtual { v$carrier }, LQ5/i;->j()Ljava/lang/String;")
            replaceInstruction(getName + 1, "move-result-object v$name")

            val add = indexOf("Landroid/view/Menu;->add(IIII)Landroid/view/MenuItem;", from = getName)
            val arguments = getInstruction<FiveRegisterInstruction>(add)
                .run { listOf(registerC, registerD, registerE, registerF, registerG) }
            if (arguments.last() != name) throw PatchException("Unexpected drawer entry")
            replaceInstruction(
                add,
                "invoke-interface { ${arguments.joinToString { "v$it" }} }, " +
                    "Landroid/view/Menu;->add(IIILjava/lang/CharSequence;)Landroid/view/MenuItem;"
            )
        }
    }
}
