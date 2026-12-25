package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import java.util.logging.Logger

private val log = Logger.getLogger("YIHomePatches")
private val compatibility = Compatibility(
    name = "YI Home",
    packageName = "com.ants360.yicamera.international",
    targets = listOf(AppTarget(version = "7.0.4_20261208034542"), AppTarget(version = "7.0.5_20261223112652")),
)
private data class Target(val cls: String, val name: String, val params: String,
    val ret: String, val action: String, val registers: Int, val access: Int) {
    val descriptor get() = "$cls->$name($params)$ret"
}
private val targets = listOf(
    Target("Lcom/ants360/yicamera/activity/SplashActivity;", "E2", "", "V", "splash", 8, 18),
    Target("Lcom/ants360/yicamera/fragment/AdDialogFragment;", "o2", "", "V", "warm", 8, 2),
    Target("Lcom/ants360/yicamera/util/s1;", "M", "Landroid/widget/FrameLayout;", "V", "hide", 6, 17),
    Target("Lcom/ants360/yicamera/util/s1;", "N", "Landroid/widget/FrameLayout;", "V", "hide", 9, 17),
    Target("Lcom/ants360/yicamera/util/s1;", "Q", "Landroid/widget/FrameLayout;", "V", "hide", 9, 17),
    Target("Lcom/ants360/yicamera/util/s1;", "R", "Landroid/widget/FrameLayout;", "V", "hide", 9, 17),
    Target("Lcom/ants360/yicamera/util/s1;", "S", "Landroid/widget/FrameLayout;", "V", "hide", 9, 17),
    Target("Lcom/ants360/yicamera/util/g;", "r", "Landroid/content/Context;", "V", "void", 9, 9),
    Target("Lcom/ants360/yicamera/util/g;", "s", "", "V", "void", 9, 9),
    Target("Lcom/ants360/yicamera/util/g;", "B", "Lcom/ants360/yicamera/activity/MainActivity;Lcom/ants360/yicamera/fragment/DeviceListFragment;", "Z", "false", 4, 9),
    Target("Lcom/ants360/yicamera/util/g;", "D", "Lcom/ants360/yicamera/activity/MainActivity;Lcom/ants360/yicamera/fragment/DeviceListFragment;", "Z", "false", 5, 9),
    Target("Lcom/ants360/yicamera/util/g;", "z", "Lcom/ants360/yicamera/activity/MainActivity;Lcom/ants360/yicamera/fragment/DeviceListFragment;", "Z", "false", 5, 9),
    Target("Lcom/xiaoyi/cloud/newCloud/bean/BannerDetailInfo;", "getScreen", "", "Ljava/util/List;", "empty", 2, 1),
    Target("Lcom/xiaoyi/cloud/newCloud/bean/BannerDetailInfo;", "getTopBanner", "", "Ljava/util/List;", "empty", 2, 1),
    Target("Lcom/xiaoyi/cloud/newCloud/bean/BannerDetailInfo;", "getWindow", "", "Ljava/util/List;", "empty", 2, 1),
    Target("Lcom/ants360/yicamera/base/o0;", "t", "Landroid/app/Activity;I", "V", "void", 7, 18),
    Target("Lcom/ants360/yicamera/fragment/DeviceListFragment;", "a9", "Lcom/xiaoyi/cloud/newCloud/bean/BannerDetailInfo\$BannerDetailBean;", "V", "void", 7, 18),
    Target("Lba/b;", "d", "Lcom/xiaoyi/cloud/newCloud/bean/BannerDetailInfo;", "Ljava/util/List;", "empty", 8, 1),
    Target("Lcom/ants360/yicamera/view/BannerView;", "h", "Ljava/util/List;", "V", "hide_self", 8, 1),
    Target("Lcom/ants360/yicamera/base/h\$a;", "p", "Lcom/xiaoyi/base/ui/BaseActivity;Ljava/lang/Boolean;Lcom/google/android/ump/ConsentForm\$OnConsentFormDismissedListener;", "V", "consent_form", 7, 17),
    Target("Lcom/ants360/yicamera/base/h\$a;", "s", "Landroid/app/Activity;", "V", "consent_refresh", 6, 17),
    Target("Lcom/ants360/yicamera/base/z;", "b", "Landroid/content/Context;", "Z", "false", 5, 18),
    Target("Lcom/ants360/yicamera/bean/User;", "isPersonalizedAdsConsented", "", "Z", "false", 3, 1),
    Target("Lcom/ants360/yicamera/fragment/CameraPlayerFragment;", "i9", "", "V", "void", 8, 2),
    // Suppress only the PhoneCamera resolution sales dialog. The caller still enforces the plan.
    Target("Lcom/ants360/yicamera/fragment/CameraPlayerFragment;", "f9", "", "V", "void", 8, 2),
    // Seasonal server-driven sales popup. Do not remove the PhoneCamera shortcut.
    Target("Lcom/nebula/NebulaDelegate;", "j", "Lcom/nebula/dto/inappmessage/NebulaInAppMessageDto;", "V", "void", 4, 17),
    Target("Lcom/ants360/yicamera/fragment/DeviceListFragment;", "R8", "", "V", "void", 7, 18),
    Target("Lcom/ants360/yicamera/fragment/DeviceListFragment\$a;", "onBindViewData", "Lsp/b\$c;I", "V", "hide_home_ad_row", 22, 1),
)

private fun resolve(target: Target): MutableMethod {
    val method = mutableClassDefBy(target.cls).methods.singleOrNull {
        it.name == target.name && it.parameterTypes.joinToString("") == target.params &&
            it.returnType == target.ret
    } ?: throw PatchException("Missing target: ${target.descriptor}")
    if (method.implementation?.registerCount != target.registers || method.accessFlags != target.access)
        throw PatchException("Unexpected method shape: ${target.descriptor}")
    return method
}

private fun codeFor(target: Target): String = when (target.action) {
    "splash" -> """
        invoke-direct {p0}, Lcom/ants360/yicamera/activity/SplashActivity;->J2()V
        return-void
    """
    "warm" -> """
        invoke-direct {p0}, Lcom/ants360/yicamera/fragment/AdDialogFragment;->z2()V
        return-void
    """
    "hide" -> """
        invoke-virtual {p1}, Landroid/view/ViewGroup;->removeAllViews()V
        const/16 v0, 0x8
        invoke-virtual {p1, v0}, Landroid/view/View;->setVisibility(I)V
        return-void
    """
    "void" -> "return-void"
    "false" -> "const/4 v0, 0x0\nreturn v0"
    "empty" -> """
        new-instance v0, Ljava/util/ArrayList;
        invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
        return-object v0
    """
    "hide_self" -> """
        const/16 v0, 0x8
        invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
        return-void
    """
    "hide_home_ad_row" -> """
        move-object/from16 v0, p1
        if-eqz v0, :normal
        iget-object v0, v0, Landroidx/recyclerview/widget/RecyclerView${'$'}d0;->itemView:Landroid/view/View;
        sget v1, Lcom/ants360/yicamera/R${'$'}id;->bannerView:I
        invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v1
        if-eqz v1, :normal
        sget v1, Lcom/ants360/yicamera/R${'$'}id;->nebulaContentCardPager:I
        invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v1
        if-eqz v1, :normal
        const/16 v1, 0x8
        invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
        new-instance v1, Landroidx/recyclerview/widget/RecyclerView${'$'}q;
        const/4 v2, 0x0
        invoke-direct {v1, v2, v2}, Landroidx/recyclerview/widget/RecyclerView${'$'}q;-><init>(II)V
        invoke-virtual {v0, v1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
        return-void
        :normal
        nop
    """
    "consent_form" -> """
        if-eqz p1, :done
        invoke-virtual {p0, p1}, Lcom/ants360/yicamera/base/h${'$'}a;->o(Landroid/content/Context;)V
        invoke-static {}, Lmq/r;->g()Lmq/r;
        move-result-object v0
        const-string v1, "USER_PERSONALIZED_ADS"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Lmq/r;->t(Ljava/lang/String;I)V
        invoke-static {v2, p1}, Lcom/applovin/sdk/AppLovinPrivacySettings;->setHasUserConsent(ZLandroid/content/Context;)V
        const/4 v2, 0x1
        invoke-static {v2, p1}, Lcom/applovin/sdk/AppLovinPrivacySettings;->setDoNotSell(ZLandroid/content/Context;)V
        new-instance v0, Lcom/google/android/ump/FormError;
        const-string v1, "Advertising consent disabled locally"
        invoke-direct {v0, v2, v1}, Lcom/google/android/ump/FormError;-><init>(ILjava/lang/String;)V
        invoke-static {p1, p3, v0}, Lcom/ants360/yicamera/base/h${'$'}a;->r(Lcom/xiaoyi/base/ui/BaseActivity;Lcom/google/android/ump/ConsentForm${'$'}OnConsentFormDismissedListener;Lcom/google/android/ump/FormError;)V
        :done
        return-void
    """
    "consent_refresh" -> """
        if-eqz p1, :done
        invoke-virtual {p0, p1}, Lcom/ants360/yicamera/base/h${'$'}a;->o(Landroid/content/Context;)V
        invoke-static {}, Lmq/r;->g()Lmq/r;
        move-result-object v0
        const-string v1, "USER_PERSONALIZED_ADS"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Lmq/r;->t(Ljava/lang/String;I)V
        invoke-static {v2, p1}, Lcom/applovin/sdk/AppLovinPrivacySettings;->setHasUserConsent(ZLandroid/content/Context;)V
        const/4 v2, 0x1
        invoke-static {v2, p1}, Lcom/applovin/sdk/AppLovinPrivacySettings;->setDoNotSell(ZLandroid/content/Context;)V
        invoke-static {p1}, Lcom/ants360/yicamera/base/z;->a(Landroid/content/Context;)V
        :done
        return-void
    """
    else -> throw PatchException("Unknown action ${target.action}")
}

val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Blocks ads, promotional popups and banners; disables advertising consent locally. Does not unlock paid features.",
    default = true,
) {
    category("\u200BAds & Promotions")
    compatibleWith(compatibility)
    execute {
        // Resolve every target before making any modification. No fuzzy fallback.
        val methods = targets.map { it to resolve(it) }
        // Validate original private navigation helpers as well.
        listOf(
            Target("Lcom/ants360/yicamera/activity/SplashActivity;", "J2", "", "V", "", 2, 0x12),
            Target("Lcom/ants360/yicamera/fragment/AdDialogFragment;", "z2", "", "V", "", 2, 0x2),
        Target("Lcom/ants360/yicamera/base/h\$a;", "o", "Landroid/content/Context;", "V", "", 4, 17),
        Target("Lcom/ants360/yicamera/base/h\$a;", "r", "Lcom/xiaoyi/base/ui/BaseActivity;Lcom/google/android/ump/ConsentForm\$OnConsentFormDismissedListener;Lcom/google/android/ump/FormError;", "V", "", 3, 26),
        Target("Lcom/google/android/ump/FormError;", "<init>", "ILjava/lang/String;", "V", "", 3, 65537),
        Target("Lcom/ants360/yicamera/base/z;", "a", "Landroid/content/Context;", "V", "", 7, 25),
        Target("Lmq/r;", "t", "Ljava/lang/String;I", "V", "", 5, 1),
        ).forEach { resolve(it) }
        // Remove only the dedicated AI+ sales dialog show call, not the rest
        // of the large player initialization methods (they have other duties).
        val aiShows = listOf(
            Target("Lcom/ants360/yicamera/fragment/CameraPlayerFragment;", "K8", "", "V", "", 18, 2),
            Target("Lcom/xiaoyi/yiplayer/ui/BallCameraPlayerFragment;", "w9", "", "V", "", 21, 18),
        ).map { target ->
            val method = resolve(target)
            val ins = method.implementation!!.instructions
            val matches = ins.indices.filter { i ->
                val ref = (ins[i] as? ReferenceInstruction)?.reference as? MethodReference
                val tag = ins.getOrNull(i - 1)?.let { (it as? ReferenceInstruction)?.reference as? StringReference }
                ins[i].opcode == Opcode.INVOKE_VIRTUAL &&
                    ref?.definingClass == "Landroidx/fragment/app/DialogFragment;" &&
                    ref.name == "show" && ref.parameterTypes.joinToString("") ==
                    "Landroidx/fragment/app/FragmentManager;Ljava/lang/String;" && ref.returnType == "V" &&
                    tag?.string == "AIServiceDialogFragment"
            }
            if (matches.size != 1) throw PatchException("[YI Ads] AI+ sales dialog site changed: ${target.descriptor}")
            method to matches.single()
        }
        for ((method, index) in aiShows) {
            method.replaceInstruction(index, "nop")
            log.info("[YI Ads] AI+ sales dialog suppressed: ${method.definingClass}->${method.name}")
        }
        // A suppressed exit-times popup must not consume Back; retain Nebula's
        // original pending-message cleanup. Change only the successful show result.
        val exitPopup = resolve(Target("Lcom/nebula/NebulaDelegate;", "i", "Ljava/lang/String;", "Z", "", 6, 17))
        val exitIns = exitPopup.implementation!!.instructions
        val dismiss = (exitIns.getOrNull(21) as? ReferenceInstruction)?.reference as? MethodReference
        if (exitIns.size != 26 || dismiss?.definingClass != "Lij/a;" || dismiss.name != "j" ||
            (exitIns[22] as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)?.narrowLiteral != 1 ||
            (exitIns[22] as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA != 5 ||
            exitIns[23].opcode != Opcode.RETURN)
            throw PatchException("[YI Ads] Nebula exit popup changed")
        exitPopup.replaceInstruction(22, "const/4 v5, 0x0")
        // Preserve the AI player state resets and user-type computation in Q7/V7.
        for (target in listOf(
            Target("Lcom/ants360/yicamera/fragment/CameraPlayerFragment;", "Q7", "", "V", "", 4, 2),
            Target("Lcom/xiaoyi/yiplayer/ui/BallCameraPlayerFragment;", "V7", "", "V", "", 4, 18),
        )) {
            val method = resolve(target)
            val ins = method.implementation!!.instructions
            val sites = ins.indices.filter { i ->
                val ref = (ins[i] as? ReferenceInstruction)?.reference as? MethodReference
                val tag = (ins.getOrNull(i - 1) as? ReferenceInstruction)?.reference as? StringReference
                ref?.name == "show" &&
                    ref.parameterTypes.joinToString("") == "Landroidx/fragment/app/FragmentManager;Ljava/lang/String;" &&
                    ref.returnType == "V" && tag?.string == "showUpdateDialogForAICamera"
            }
            if (sites.size != 1) throw PatchException("[YI Ads] AI update dialog site changed: ${target.descriptor}")
            method.replaceInstruction(sites.single(), "nop")
        }
        // Hide only the innermost promotional content. The native SD button
        // is its SIBLING, not its child; native eligibility, click listeners,
        // overlay state and NoThanks preference remain entirely unchanged.
        document("res/layout/alert_ants_video_new.xml").use { doc ->
            val ns = "http://schemas.android.com/apk/res/android"
            val nodes = doc.getElementsByTagName("*")
            fun view(id: String) = (0 until nodes.length).mapNotNull { nodes.item(it) as? org.w3c.dom.Element }
                .singleOrNull { it.getAttributeNS(ns, "id").substringAfterLast('/') == id }
                ?: throw PatchException("[YI Ads] Missing alert view: $id")
            val wrapper = view("rlCloudRemindWrap")
            val sd = view("rl_upsell_sdcard")
            if (wrapper.parentNode != sd.parentNode || wrapper.parentNode != view("rlCloudRemind"))
                throw PatchException("[YI Ads] Alert sales and native SD entry no longer siblings")
            wrapper.setAttributeNS(ns, "android:visibility", "gone")
        }
        for ((target, method) in methods) {
            if (target.action == "consent_form" || target.action == "consent_refresh" || target.action == "hide_home_ad_row")
                method.addInstructionsWithLabels(0, codeFor(target).trimIndent())
            else method.addInstructions(0, codeFor(target).trimIndent())
            log.info("[YI Ads] ${target.descriptor} -> ${target.action}")
        }
        log.info("[YI Ads] Applied ${methods.size} exact method targets plus ${aiShows.size} call sites; v0.1.16")
    }
}
