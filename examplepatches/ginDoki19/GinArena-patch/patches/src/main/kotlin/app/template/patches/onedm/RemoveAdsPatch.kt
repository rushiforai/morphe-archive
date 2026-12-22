package app.template.patches.onedm

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_ONEDM
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private fun FieldReference.toSmali() = "$definingClass->$name:$type"

private fun Instruction.stringOrNull(): String? {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return null
    return getReference<StringReference>()?.string
}

private fun nullRegisterInstruction(register: Int): String {
    val opcode = if (register < 16) "const/4" else "const/16"
    return "$opcode v$register, 0x0"
}

private fun Method.firstFieldReference(
    opcode: Opcode,
    type: String,
    definingClass: String? = null
): FieldReference {
    return instructions.firstNotNullOfOrNull { instruction ->
        if (instruction.opcode != opcode) return@firstNotNullOfOrNull null
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            ?: return@firstNotNullOfOrNull null
        if (reference.type != type) return@firstNotNullOfOrNull null
        if (definingClass != null && reference.definingClass != definingClass) {
            return@firstNotNullOfOrNull null
        }
        reference
    } ?: throw PatchException("Could not find $opcode field of type $type in $this")
}

private fun MutableMethod.tempRegisterAt(index: Int, vararg exclude: Int): Int {
    return if (p0Register > 0) 0 else findFreeRegister(index, p0Register, *exclude)
}

private fun MutableMethod.hideThisAndReturn(callSuperOnFinishInflate: Boolean = false) {
    val tempRegister = tempRegisterAt(0, p0Register)
    val superCall = if (callSuperOnFinishInflate) {
        "invoke-super {p0}, Landroid/view/View;->onFinishInflate()V"
    } else {
        ""
    }

    addInstructions(
        0,
        """
            $superCall
            const/16 v$tempRegister, 0x8
            invoke-virtual {p0, v$tempRegister}, Landroid/view/View;->setVisibility(I)V
            return-void
        """
    )
}

private fun MutableMethod.hideThisBeforeReturn() {
    val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnIndex < 0) throw PatchException("No return-void found in $this")
    val tempRegister = tempRegisterAt(returnIndex, p0Register)

    addInstructions(
        returnIndex,
        """
            const/16 v$tempRegister, 0x8
            invoke-virtual {p0, v$tempRegister}, Landroid/view/View;->setVisibility(I)V
        """
    )
}

private fun MutableMethod.forceSuperVisibilityGoneAndReturn() {
    addInstructions(
        0,
        """
            const/16 p1, 0x8
            invoke-super {p0, p1}, Landroid/view/View;->setVisibility(I)V
            return-void
        """
    )
}

private fun MutableMethod.runRunnableAndReturn(registerName: String, invokeKindAndTarget: String) {
    addInstructions(
        0,
        """
            if-eqz $registerName, :onedm_done
            $invokeKindAndTarget
            :onedm_done
            return-void
        """
    )
}

private object Interstitial21 : app.morphe.patcher.Fingerprint(
    definingClass="Lidm/internet/download/manager/t;", name="ۦۢۚ", isStatic=true,
    returnType="V", parameters=listOf(MYAPP,"Li/ka2;","Li/ra0;")
)
private object PushDispatch21 : app.morphe.patcher.Fingerprint(
    definingClass="Lcom/google/firebase/messaging/DisplayNotification;", name="handleNotification", returnType="Z", parameters=emptyList()
)
private object PushMessage21 : app.morphe.patcher.Fingerprint(
    definingClass="Lidm/internet/download/manager/IDMFirebaseMessagingService;", name="onMessageReceived", returnType="V", parameters=listOf("Lcom/google/firebase/messaging/RemoteMessage;")
)

private fun adapter21(name:String, params:List<String>, result:String) = app.morphe.patcher.Fingerprint(
    definingClass="Li/im;",name=name,returnType=result,parameters=params
)
private val adapterInit21=adapter21("ۦۖۢ",listOf(MYAPP,"Li/qk;"),"V")
private val adapterCache21=adapter21("ۦۖۙ",emptyList(),"V")
private val adapterInterstitial21=adapter21("ۦۖ۠",listOf(MYAPP,"Ljava/lang/Runnable;"),"V")
private val adapterShows21=listOf("ۦۖۛ","ۦۖۧ","ۦۖ۬").map { adapter21(it,listOf(MYAPP),"Z") }

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name="Remove ads and promotions",
    description="Suppresses ads, promotions and server notifications while retaining download notifications.",
    default=true
) {
    compatibleWith(COMPATIBILITY_ONEDM)
    dependsOn(idmSessionPatch)
    execute {
        val marker=onedmOptionGuard("Ads") ?: return@execute
        listOf(MyAppIsShowBannerFingerprint, BrowserIsShowBannerFingerprint, MainIsShowBannerFingerprint, TorrentDetailsIsShowBannerFingerprint,
            AmazonServiceIsInitializedFingerprint, AmazonServiceHasAdFingerprint).forEach { it.matchAll(1..1).single().method.returnEarly(false) }
        val current=MyAppInitializeAdsAndRunFingerprint.originalMethod.firstFieldReference(Opcode.SGET_OBJECT,MYAPP).toSmali()
        val firstInit=MyAppInitializeConsentAndAdsFingerprint.originalMethod.firstFieldReference(Opcode.SGET_OBJECT,"Ljava/util/concurrent/atomic/AtomicBoolean;").toSmali()
        MyAppInitializeConsentAndAdsFingerprint.method.addInstructions(0,"""
            sget-object v0, $firstInit
            invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z
            move-result v1
            const/4 v2, 0x0
            if-eqz v1, :idm_already_initialized
            invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V
            sget-object v0, $current
            if-eqz v0, :idm_set
            invoke-virtual {v0}, $MYAPP->destroyed()Z
            move-result v0
            if-eqz v0, :idm_continue
            :idm_set
            sput-object p0, $current
            :idm_continue
            if-eqz p1, :idm_return_true
            invoke-interface {p1}, Ljava/lang/Runnable;->run()V
            :idm_return_true
            const/4 v0, 0x1
            return v0
            :idm_already_initialized
            return v2
        """)
        MyAppInitializeAdsAndRunFingerprint.method.addInstructions(0,"""
            sget-object v0, $current
            if-eqz v0, :idm_set
            invoke-virtual {v0}, $MYAPP->destroyed()Z
            move-result v0
            if-eqz v0, :idm_continue
            :idm_set
            sput-object p0, $current
            :idm_continue
            if-eqz p1, :idm_done
            invoke-interface {p1}, Ljava/lang/Runnable;->run()V
            :idm_done
            return-void
        """)
        listOf(MyAppLoadBannerAdFingerprint,MyAppStartBannerManagerFingerprint,MyAppShowBannerAdFingerprint,MyAppShowBannerAdIfNecessaryFingerprint,
            BannerManagerLoadFingerprint,BannerManagerResumeFingerprint,BannerManagerPostAdFingerprint,BannerManagerRepostAdFingerprint,
            BannerManagerSetNetworkAdShowingAndNotifyFingerprint,AmazonServiceStartFingerprint,AmazonServiceFetchFingerprint)
            .forEach { it.matchAll(1..1).single().method.returnEarly() }
        BannerManagerGetCurrentAdFingerprint.matchAll(1..1).single().method.returnEarly(null)
        Interstitial21.matchAll(1..1).single().method.addInstructions(0,"""
            if-eqz p2, :idm_no_callback
            invoke-virtual {p2}, Li/ra0;->run()V
            :idm_no_callback
            return-void
        """)
        adapterInit21.matchAll(1..1).single().method.addInstructions(0,"""
            iput-object p2, p0, Li/im;->ۦۗۧ:Li/qk;
            return-void
        """)
        adapterCache21.matchAll(1..1).single().method.returnEarly()
        adapterShows21.forEach { it.matchAll(1..1).single().method.returnEarly(false) }
        adapterInterstitial21.matchAll(1..1).single().method.runRunnableAndReturn("p2", "invoke-interface {p2}, Ljava/lang/Runnable;->run()V")
        MainActivityPromoBarFingerprint.matchAll(1..1).single().method.addInstructions(0,"const/4 p1, 0x1")
        BannerInfoIsTileAdFingerprint.matchAll(1..1).single().method.returnEarly(false)
        val legacy=LegacyStartPageHomepageFingerprint.matchAll(1..1).single()
        val r1=legacy.instructionMatches[0].getInstruction<FiveRegisterInstruction>().registerC
        val r2=legacy.instructionMatches[1].getInstruction<FiveRegisterInstruction>().registerC
        legacy.method.addInstructionsAtControlFlowLabel(legacy.instructionMatches[0].index,"${nullRegisterInstruction(r1)}\n${nullRegisterInstruction(r2)}")
        MaxHeightConstructorTwoArgsFingerprint.matchAll(1..1).single().method.hideThisBeforeReturn()
        MaxHeightConstructorThreeArgsFingerprint.matchAll(1..1).single().method.hideThisBeforeReturn()
        MaxHeightOnMeasureFingerprint.matchAll(1..1).single().method.addInstructions(0,"""
            const/4 p1, 0x0
            const/4 p2, 0x0
            invoke-virtual {p0, p1, p2}, Landroid/view/View;->setMeasuredDimension(II)V
            return-void
        """)
        val nav=MainActivityOnCreateNavUpgradeFingerprint.matchAll(1..1).single()
        val navSite=nav.instructionMatches.last()
        val navReg=navSite.getInstruction<OneRegisterInstruction>().registerA
        val navTmp=nav.method.findFreeRegister(navSite.index+1,navReg,nav.method.p0Register)
        if(navReg>15||navTmp>15) throw PatchException("Cannot safely hide upgrade footer")
        nav.method.addInstructions(navSite.index+1,"const/16 v$navTmp, 0x8\ninvoke-virtual {v$navReg, v$navTmp}, Landroid/view/View;->setVisibility(I)V")
        val title=MainActivityTitleFingerprint.matchAll(1..1).single()
        val reads=title.originalMethod.instructions.withIndex().filter { (_,i) -> i.opcode==Opcode.IGET_BOOLEAN && i.getReference<FieldReference>()?.let { it.definingClass==MAIN_ACTIVITY && it.name=="ۦۘ۟" } == true }
        if(reads.size!=1) throw PatchException("Could not isolate sale label")
        val sale=reads.single(); val saleReg=(sale.value as TwoRegisterInstruction).registerA
        title.method.addInstructions(sale.index+1,"const/4 v$saleReg, 0x0")
        PushDispatch21.matchAll(1..1).single().method.returnEarly(true)
        val push=PushMessage21.matchAll(1..1).single(); val pins=push.originalMethod.instructions.toList()
        val hits=pins.withIndex().filter { it.value.stringOrNull()=="show_notification" }
        if(hits.size!=1) throw PatchException("Could not isolate server notification command")
        val index=hits.single().index
        val next=(index+1 until minOf(index+6,pins.size)).firstOrNull { pins[it].opcode==Opcode.MOVE_RESULT }
            ?: throw PatchException("Missing notification command result")
        val result=(pins[next] as OneRegisterInstruction).registerA
        push.method.addInstructionsAtControlFlowLabel(next+1,"const/4 v$result, 0x0")
        onedmAddOptionMarker(marker)
    }
}
