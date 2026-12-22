package dev.vtsal.blinkitlit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private fun panelTarget(ins: com.android.tools.smali.dexlib2.iface.instruction.Instruction, decoration:Boolean): String? {
    if(ins.opcode!=Opcode.INVOKE_VIRTUAL && ins.opcode!=Opcode.INVOKE_VIRTUAL_RANGE)return null
    val ref=(ins as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if(ref.returnType!="V" || ref.parameterTypes.map{it.toString()}!=listOf("I"))return null
    return when {
        ref.definingClass=="Landroid/view/View;"&&ref.name=="setBackgroundColor"->"panel"
        ref.definingClass=="Landroid/graphics/drawable/GradientDrawable;"&&ref.name=="setColor"->"panelShape"
        decoration&&ref.definingClass=="Landroid/graphics/Paint;"&&ref.name=="setColor"->"sectionPaint"
        else->null
    }
}
private object PanelCalls: Fingerprint(custom={method,clazz->
    (clazz.type.startsWith("Lcom/blinkit/")||clazz.type.startsWith("Lcom/zomato/ui/"))&&method.implementation?.instructions?.any{panelTarget(it,clazz.type.contains("/cornerBackgroundColorDecoration/"))!=null}==true
})
private fun patchPanels(){
    var count=0
    PanelCalls.matchAll().forEach { match ->
        val method=match.method
        val impl=checkNotNull(method.implementation)
        impl.instructions.toList().forEachIndexed { i,ins ->
            val name=panelTarget(ins,method.definingClass.contains("/cornerBackgroundColorDecoration/")) ?: return@forEachIndexed
            val ref=(ins as ReferenceInstruction).reference as MethodReference
            val target=ImmutableMethodReference(HELPER,name,listOf(ref.definingClass,"I"),"V")
            val replacement=when(ins){
                is FiveRegisterInstruction -> BuilderInstruction35c(Opcode.INVOKE_STATIC,ins.registerCount,ins.registerC,ins.registerD,ins.registerE,ins.registerF,ins.registerG,target)
                is RegisterRangeInstruction -> BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,ins.startRegister,ins.registerCount,target)
                else -> error("Unexpected panel invoke encoding")
            }
            impl.replaceInstruction(i,replacement)
            count++
        }
    }
    check(count>0)
}

private const val HELPER = "Ldev/vtsal/blinkitlit/extension/AmoledTheme;"
private const val COLOR = "Landroidx/compose/ui/graphics/u;"
private const val SPEC = "Lcom/blinkit/blink/config/core/color/spec/d;"
private object AddressPickerLifecycle : Fingerprint(
    definingClass = "Lcom/blinkit/consumerapp/ui/base/ViewBindingBottomSheetFragment;",
    name = "m3", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"), returnType = "V")
private object AmoledStartup : Fingerprint(
    definingClass = "Lcom/blinkit/BlinkitApplication;",
    name = "f", parameters = emptyList(), returnType = "V")
private object NativeThemeColor : Fingerprint(
    definingClass = "Lcom/zomato/ui/atomiclib/utils/u0;",
    name = "Q", parameters = listOf("Landroid/content/Context;", "I"), returnType = "I")
private object ComposeThemeColor : Fingerprint(
    definingClass = "Lcom/blinkit/blink/config/compose/theme/context/a;",
    name = "a", parameters = listOf(SPEC), returnType = COLOR)

private fun isNavBasePaint(ins: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Boolean {
    val field=(ins as? ReferenceInstruction)?.reference as? FieldReference
    return ins.opcode==Opcode.IGET_OBJECT&&field?.definingClass=="Lcom/blinkit/consumerapp/ui/bottomnavbar/BottomNavBar;"&&
        field.type=="Landroid/graphics/Paint;"&&field.name!="y"
}
private fun headerBuilder(ins: com.android.tools.smali.dexlib2.iface.instruction.Instruction): MethodReference? {
    val ref=(ins as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return ref.takeIf { ref.definingClass.startsWith("Lcom/blinkit/commons/ui/ui/customdrawable/") &&
        ref.returnType=="V"&&ref.parameterTypes.map { it.toString() }==listOf("Ljava/util/List;") }
}
private const val NAV_OWNER="Lcom/blinkit/consumerapp/ui/bottomnavbar/BottomNavBar;"
private object ThemeBarDraw : Fingerprint(definingClass=NAV_OWNER,name="onDraw",
    parameters=listOf("Landroid/graphics/Canvas;"),returnType="V")
private object NavBackground : Fingerprint(custom={method,clazz ->
    clazz.type.startsWith("Lcom/blinkit/consumerapp/ui/bottomnavbar/")&&
        method.implementation?.instructions?.any { isNavBasePaint(it) }==true&&
        method.implementation?.instructions?.any {
            val ref=(it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass=="Landroid/graphics/Paint;"&&ref.name=="setColor"
        }==true
})
private object HomeHeader : Fingerprint(
    definingClass = "Lcom/blinkit/commons/ui/ui/snippets/typeHeaderV4/HeaderType4View;",
    parameters = emptyList(), returnType = "V", custom={method,_ ->
        method.implementation?.instructions?.any { headerBuilder(it)!=null }==true
    })
private object PageHeader : Fingerprint(
    definingClass = "Lcom/blinkit/commons/ui/ui/snippets/typeHeaderLite/ImageTextSnippetTypeHeaderLiteVH;",
    name = "setData", parameters = listOf("Lcom/blinkit/commons/ui/ui/snippets/typeHeaderLite/ImageTextSnippetDataTypeHeaderLite;"), returnType = "V")

private fun refineHeaderAndNav() {
    val nav=NavBackground.method
    val navCode=checkNotNull(nav.implementation).instructions.toList()
    val paints=navCode.indices.filter { i -> isNavBasePaint(navCode[i]) }
    check(paints.size==1)
    val paint=paints.single()
    val baseField=(navCode[paint] as ReferenceInstruction).reference as FieldReference
    val draw=ThemeBarDraw.method
    check(draw.accessFlags==17 && draw.implementation?.registerCount==13)
    val fields=checkNotNull(draw.implementation).instructions.mapNotNull {
        (it as? ReferenceInstruction)?.reference as? FieldReference
    }.filter { it.definingClass==NAV_OWNER && it.type=="Landroid/graphics/Paint;" }
    check(fields.any { it.name==baseField.name } && fields.any { it.name=="y" })
    draw.addInstructions(0,"""
        iget-object v0, p0, $NAV_OWNER->${baseField.name}:Landroid/graphics/Paint;
        iget-object v1, p0, $NAV_OWNER->y:Landroid/graphics/Paint;
        invoke-static {p0, v0, v1}, $HELPER->syncNav(Landroid/view/View;Landroid/graphics/Paint;Landroid/graphics/Paint;)V
    """.trimIndent())
    val colorIndex=(paint+1..minOf(paint+10,navCode.lastIndex)).first { i ->
        val ref=(navCode[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass=="Landroid/graphics/Paint;"&&ref.name=="setColor"
    }
    val colorReg=(navCode[colorIndex] as FiveRegisterInstruction).registerD
    nav.addInstructions(colorIndex,"""
        invoke-static {v$colorReg}, $HELPER->navBackground(I)I
        move-result v$colorReg
    """.trimIndent())
    // Resolve the Lit builder from the actual header method rather than the regular app obfuscation.
    val homeMethod=HomeHeader.method
    val builder=checkNotNull(homeMethod.implementation).instructions.mapNotNull { headerBuilder(it) }.distinct().single()
    // Mark only background builders from the two known header views, never card or border builders.
    for ((header,home) in listOf(homeMethod to true,PageHeader.method to false)) {
        val code=checkNotNull(header.implementation).instructions.toList()
        val matches=code.indices.filter { i ->
            val ref=(code[i] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass==builder.definingClass&&ref.name==builder.name&&ref.parameterTypes.map { it.toString() }==listOf("Ljava/util/List;")
        }
        check(matches.isNotEmpty())
        val direct=if(home) code.indices.singleOrNull { i ->
            val ref=(code[i] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass=="Lcom/zomato/ui/atomiclib/utils/u0;"&&ref.returnType=="V"&&ref.parameterTypes.map { it.toString() }==listOf("Landroid/view/View;","Lcom/zomato/ui/atomiclib/data/ColorData;","Lcom/zomato/ui/atomiclib/data/GradientColorData;","F","Ljava/lang/Integer;","Ljava/lang/Integer;","Ljava/lang/Integer;","[F","I")
        } ?: -1 else -1
        val edits=mutableListOf<Pair<Int,String>>()
        for(i in matches){
            val receiver=(code[i] as FiveRegisterInstruction).registerC
            val name=if(home)"markHomeHeader" else "markPageHeader"
            edits.add(i to "invoke-static {v$receiver}, $HELPER->$name(Ljava/lang/Object;)V")
        }
        if(direct>=0){
            val range=code[direct] as RegisterRangeInstruction
            edits.add((direct+1) to "invoke-static/range {v${range.startRegister} .. v${range.startRegister}}, $HELPER->fixHomeHeaderView(Landroid/view/View;)V")
        }
        edits.sortedByDescending { it.first }.forEach { (i,smali)->header.addInstructions(i,smali) }
    }
    val gradient=Fingerprint(definingClass=builder.definingClass,name=builder.name,parameters=listOf("Ljava/util/List;"),returnType="V").method
    val code=checkNotNull(gradient.implementation).instructions.toList()
    val linear=code.indices.filter { i ->
        val ref=(code[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass=="Landroid/graphics/LinearGradient;"&&ref.name=="<init>"&&
            ref.parameterTypes.map { it.toString() }==listOf("F","F","F","F","[I","[F","Landroid/graphics/Shader\$TileMode;")
    }
    check(linear.size==2)
    // First gradient is the top_bottom background branch; second is the border path.
    val vertical=linear.first()
    val colors=(code[vertical] as RegisterRangeInstruction).startRegister+5
    val edits=mutableListOf(vertical to "invoke-static/range {v$colors .. v$colors}, $HELPER->headerGradient([I)V")
    code.indices.filter { code[it].opcode==Opcode.RETURN_VOID }.forEach { edits.add(it to "invoke-static {}, $HELPER->leaveGradient()V") }
    edits.sortedByDescending { it.first }.forEach { (i,smali)->gradient.addInstructions(i,smali) }
    gradient.addInstructions(0,"invoke-static/range {p0 .. p0}, $HELPER->enterGradient(Ljava/lang/Object;)V")
}

@Suppress("unused")
val amoledDarkMode = patch(
    name = "AMOLED dark mode (Lit)",
    description = "Adds optional pure-black backgrounds when Dark mode is active. Enable in Patches Settings and reopen the app.",
    default = true
) {
    compatibleWith(Compatibility(name = "Blinkit Lit", packageName = "com.grofers.customerapp.lit",
        apkFileType = ApkFileType.APK, appIconColor = 0xF8CB46,
        targets = listOf(AppTarget(version = "18.45.1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180451), isExperimental = false))))
    dependsOn(inAppIconPicker)
    extendWith("extensions/extension.mpe")
    execute {
        refineHeaderAndNav()
        // Shared lifecycle, but runtime permits only the exact native address picker.
        val address=AddressPickerLifecycle.method
        val addressCode=checkNotNull(address.implementation).instructions.toList()
        check(address.accessFlags==17 && address.implementation?.registerCount==3)
        check(addressCode.map { it.opcode }==listOf(Opcode.INVOKE_VIRTUAL,Opcode.INVOKE_SUPER,Opcode.INVOKE_VIRTUAL,Opcode.RETURN_VOID))
        address.addInstructions(0,"invoke-static {p0, p1}, $HELPER->attachAddressPicker(Ljava/lang/Object;Landroid/view/View;)V")
        val native = NativeThemeColor.method
        val code = checkNotNull(native.implementation).instructions.toList()
        check(native.accessFlags == 25 && native.implementation?.registerCount == 2)
        check(code.map { it.opcode } == listOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN))
        val delegate = (code[1] as? ReferenceInstruction)?.reference as? MethodReference
        check(delegate?.parameterTypes?.map { it.toString() } == listOf("Landroid/content/Context;", "I") && delegate?.returnType == "I")
        check((code[2] as? OneRegisterInstruction)?.registerA == 0 && (code[3] as? OneRegisterInstruction)?.registerA == 0)
        // v1 still contains the semantic attribute, v0 the stock resolved color.
        native.addInstructions(3, """
            invoke-static {v1, v0}, $HELPER->nativeColor(II)I
            move-result v0
        """.trimIndent())

        val compose = ComposeThemeColor.method
        val initial = checkNotNull(compose.implementation).instructions.first()
        val first = (initial as? ReferenceInstruction)?.reference as? MethodReference
        check(compose.accessFlags == 17 && compose.implementation?.registerCount == 9)
        check(initial.opcode == Opcode.INVOKE_VIRTUAL && first?.definingClass == "Ljava/lang/Object;" && first.name == "getClass")
        // v0 is a free local at entry. Unknown, explicit-opacity, and non-dark
        // specs all continue into the original resolver.
        compose.addInstructions(0, """
            invoke-static {p0, p1}, $HELPER->composeColor(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :stock_color
            check-cast v0, $COLOR
            return-object v0
            :stock_color
            nop
        """.trimIndent())
        document("AndroidManifest.xml").use { markInstalled(it, "amoled") }
        // Read the opt-in before the app builds any cached theme palettes.
        // Separate startup method, so existing onCreate callback fingerprints remain unchanged.
        val startup = AmoledStartup.method
        check(startup.accessFlags == 17 && startup.implementation?.registerCount == 20)
        check(checkNotNull(startup.implementation).instructions.first().opcode == Opcode.MOVE_OBJECT_FROM16)
        startup.addInstructions(0, "invoke-static/range {p0 .. p0}, $HELPER->install(Landroid/app/Application;)V")
        patchPanels()
    }
}
