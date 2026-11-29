package app.brandonp2412.patches.instagram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.smali.SmaliTestUtils
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private val commentRows = Fingerprint(
    definingClass = "LX/03S5;", name = "A06", isStatic = true,
    returnType = "LX/0OBm;",
    parameters = listOf("LX/0408;", "LX/0407;", "LX/0407;", "LX/040O;",
        "LX/041v;", "LX/043r;", "LX/043s;", "LX/043u;", "LX/03U8;",
        "LX/0402;", "LX/042v;", "LX/03S5;", "LX/0OBj;", "LX/0mgq;", "Z", "Z")
)

@Suppress("unused")
val hideReelAuthorCommentsPatch = patch(
    name = "Hide reel author comments",
    description = "Hide comments written by the author of a Reel on their own Reel.",
    default = false
) {
    compatibleWith(Compatibility(name = "Instagram", packageName = "com.instagram.android",
        apkFileType = ApkFileType.APK, targets = listOf(AppTarget(version = "456.0.0.53.78"))))
    execute {
        val method = commentRows.method
        val implementation = requireNotNull(method.implementation)
        val instructions = implementation.instructions.toList()
        // v0 = media UI model, v1 = flattened display rows, v2 = output state.
        require(implementation.registerCount == 85)
        fun isFieldStore(index: Int, field: String, type: String, value: Int): Boolean {
            val insn = instructions.getOrNull(index) ?: return false
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
            return insn.opcode == Opcode.IPUT_OBJECT && insn is TwoRegisterInstruction &&
                insn.registerA == value && insn.registerB == 2 &&
                ref?.definingClass == "LX/045q;" && ref.name == field && ref.type == type
        }
        val index = instructions.indices.single { isFieldStore(it, "A0A", "Ljava/util/List;", 1) }
        require(isFieldStore(index + 1, "A03", "LX/0OBi;", 9) &&
            instructions[index + 2].opcode == Opcode.MOVE_OBJECT_FROM16 &&
            isFieldStore(index + 3, "A0B", "Ljava/util/List;", 1) &&
            isFieldStore(index + 4, "A02", "LX/03U8;", 0))
        // Filter only the presentation list. Keep repository data, reply controls,
        // pagination, ordinary posts and comments from other accounts intact.
        // Compile the control flow as a separate method. Inlining branches into
        // the large A06 method causes invalid relocated labels on Android ART.
        val helpers = SmaliTestUtils.compileSmali("""
            .class public LX/03S5;
            .super Ljava/lang/Object;
            .method private static filterReelAuthorComments(LX/03U8;Ljava/util/List;)Ljava/util/List;
                .locals 5
                if-eqz p0, :original
                iget-object v0, p0, LX/03U8;->A08:Lcom/instagram/model/mediatype/ProductType;
                sget-object v1, Lcom/instagram/model/mediatype/ProductType;->A07:Lcom/instagram/model/mediatype/ProductType;
                if-ne v0, v1, :original
                iget-object v0, p0, LX/03U8;->A0A:Lcom/instagram/user/model/User;
                if-eqz v0, :original
                invoke-virtual {v0}, Lcom/instagram/user/model/User;->A7M()Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :original
                invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
                move-result v2
                if-nez v2, :original
                new-instance v1, Ljava/util/ArrayList;
                invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V
                invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v2
                :next
                invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z
                move-result v3
                if-eqz v3, :done
                invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v3
                const/4 v4, 0x0
                instance-of p0, v3, LX/062s;
                if-eqz p0, :record
                check-cast v3, LX/062s;
                iget-object v3, v3, LX/062s;->A0D:Lcom/instagram/user/model/User;
                if-eqz v3, :record
                invoke-virtual {v3}, Lcom/instagram/user/model/User;->A7M()Ljava/lang/String;
                move-result-object v4
                :record
                invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z
                goto :next
                :done
                invoke-static {v0, p1, v1}, LX/03S5;->filterReelAuthorCommentsById(Ljava/lang/String;Ljava/util/List;Ljava/util/List;)Ljava/util/List;
                move-result-object v0
                return-object v0
                :original
                return-object p1
            .end method
            .method private static filterReelAuthorCommentsById(Ljava/lang/String;Ljava/util/List;Ljava/util/List;)Ljava/util/List;
                .locals 6
                if-eqz p0, :original
                invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z
                move-result v0
                if-nez v0, :original
                if-eqz p1, :original
                if-eqz p2, :original
                invoke-interface {p1}, Ljava/util/List;->size()I
                move-result v0
                invoke-interface {p2}, Ljava/util/List;->size()I
                move-result v1
                if-ne v0, v1, :original
                new-instance v1, Ljava/util/ArrayList;
                invoke-direct {v1, v0}, Ljava/util/ArrayList;-><init>(I)V
                const/4 v2, 0x0
                const/4 v3, 0x0
                :next
                if-ge v2, v0, :done
                invoke-interface {p2, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
                move-result-object v4
                invoke-virtual {p0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v5
                if-eqz v5, :keep
                const/4 v3, 0x1
                goto :advance
                :keep
                invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
                move-result-object v4
                invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z
                :advance
                add-int/lit8 v2, v2, 0x1
                goto :next
                :done
                if-eqz v3, :original
                return-object v1
                :original
                return-object p1
            .end method
        """.trimIndent()).methods.toList()
        val owner = commentRows.classDef
        require(helpers.map { it.name }.toSet() == setOf("filterReelAuthorComments", "filterReelAuthorCommentsById"))
        require(owner.methods.none { method -> helpers.any { it.name == method.name } })
        helpers.forEach { owner.methods.add(MutableMethod(it)) }
        method.addInstructions(index, """
            invoke-static {v0, v1}, LX/03S5;->filterReelAuthorComments(LX/03U8;Ljava/util/List;)Ljava/util/List;
            move-result-object v1
        """)
    }
}
