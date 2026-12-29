package app.aapam.patches.mygate.plan

import app.aapam.patches.mygate.shared.Constants
import app.aapam.patches.mygate.shared.FlatGetHomePageEnableAdSdkFingerprint
import app.aapam.patches.mygate.shared.FlatGetNotificationEnableAdSdkFingerprint
import app.aapam.patches.mygate.shared.FlatGetProductPackageFingerprint
import app.aapam.patches.mygate.shared.FlatGetSocietyPlanFingerprint
import app.aapam.patches.mygate.shared.FlatGetUnreadNoticesFingerprint
import app.aapam.patches.mygate.shared.FlatNotificationGetUnreadNoticesFingerprint
import app.aapam.patches.mygate.shared.FloatingBannerAdLoadFingerprint
import app.aapam.patches.mygate.shared.FloatingBannerAdShowFingerprint
import app.aapam.patches.mygate.shared.FloatingBannerSetupDataFingerprint
import app.aapam.patches.mygate.shared.MethodChannelHandleUIEventsFingerprint
import app.aapam.patches.mygate.shared.MethodChannelUpdateUserInfoFingerprint
import app.aapam.patches.mygate.shared.MygateAdLoaderGetAdDataFingerprint
import app.aapam.patches.mygate.shared.MygateAdLoaderGetMultiAdDataFingerprint
import app.aapam.patches.mygate.shared.MygateAdLoaderLoadAdFingerprint
import app.aapam.patches.mygate.shared.MygateAdLoaderLoadImageAdFingerprint
import app.aapam.patches.mygate.shared.MygateAdLoaderLoadMastheadFingerprint
import app.aapam.patches.mygate.shared.MygateAdSdkGetBaseUrlFingerprint
import app.aapam.patches.mygate.shared.MygateAdSdkGetMetricBaseUrlFingerprint
import app.aapam.patches.mygate.shared.NotificationEngineGetAdCreativeFingerprint
import app.aapam.patches.mygate.shared.PremiumPlanCheckFingerprint
import app.aapam.patches.mygate.shared.SocietyPlanGetCodeFingerprint
import app.aapam.patches.mygate.shared.SocietyPlanGetNameFingerprint
import app.aapam.patches.mygate.shared.UserInfoParamsHandlerFingerprint
import app.aapam.patches.mygate.shared.UserInfoPojoTempGetAdTierLabelFingerprint
import app.aapam.patches.mygate.shared.UserInfoPojoTempGetHomePageEnableAdSdkFingerprint
import app.aapam.patches.mygate.shared.UserInfoPojoTempGetNotificationEnableAdSdkFingerprint
import app.aapam.patches.mygate.shared.UserInfoPojoTempGetProductPackageFingerprint
import app.aapam.patches.mygate.shared.UserInfoPojoTempGetSocietyHighestPlanFingerprint
import app.aapam.patches.mygate.shared.UserInfoPojoTempGetSocietyPlanFingerprint
import app.aapam.patches.mygate.shared.UserInfoPojoTempGetUserPlanFingerprint
import app.aapam.patches.mygate.shared.UserProfileGetAdTierLabelFingerprint
import app.aapam.patches.mygate.shared.UserProfileGetCombinedPlanFingerprint
import app.aapam.patches.mygate.shared.UserProfileGetSocietyHighestPlanFingerprint
import app.aapam.patches.mygate.shared.UserProfileGetUserPlanFingerprint
import app.aapam.patches.mygate.shared.WebViewClientOnPageFinishedFingerprint
import app.aapam.patches.mygate.shared.WebViewClientOnPageStartedFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

private const val RESULT_SUCCESS_METHOD = "Lio/flutter/plugin/common/MethodChannel\$Result;->success(Ljava/lang/Object;)V"
private val STRING_EQUALS_REF = ImmutableMethodReference(
    "Ljava/lang/String;",
    "equals",
    listOf("Ljava/lang/Object;"),
    "Z",
)
private val EVALUATE_JS_REF = ImmutableMethodReference(
    "Landroid/webkit/WebView;",
    "evaluateJavascript",
    listOf("Ljava/lang/String;", "Landroid/webkit/ValueCallback;"),
    "V",
)
private val WEBVIEW_AD_FILTER_JS = """
(function(){
  if(window.__mg_ab)return;window.__mg_ab=1;
  var NON_AD='SOCIETY,EVENTS,COMMERCIAL,COVID,SOCIETYPAYMENTS,EMERGENCY,ANNOUNCEMENTS';
  function rw(u){
    if(typeof u==='string'&&u.indexOf('/society/v3/notice?')!==-1&&u.indexOf('noticetype=')===-1){
      return u+'&noticetype='+NON_AD;
    }
    return u;
  }
  function isTr(u){return typeof u==='string'&&u.indexOf('trill.mygate.com')!==-1;}
  function setCnt(o,rc){
    if(!o||typeof o!=='object')return;
    Object.keys(o).forEach(function(k){
      var kl=k.toLowerCase();
      if((kl.indexOf('count')!==-1||kl.indexOf('unread')!==-1)&&(typeof o[k]==='number'||(typeof o[k]==='string'&&/^\d+$/.test(o[k])))){
        o[k]=typeof o[k]==='string'?String(rc):rc;
      }
    });
  }
  function countUrl(u){
    var q=u.split('?')[1]||'';
    var sid='';try{sid=localStorage.getItem('societyid')||'';}catch(e){}
    return 'https://app.mygate.in/society/v3/notice?'+q+(sid&&q.indexOf('societyId=')===-1?'&societyId='+sid:'')+'&version=5&is_unread=1&inline_img_enabled=true&noticetype='+NON_AD;
  }
  function parseRealCount(cj){
    return cj&&Array.isArray(cj.notices)?cj.notices.filter(function(x){return x&&x.type!=='MyPulse'&&!(x.metadata&&x.metadata.ad_tag_enabled);}).length:0;
  }
  function patchCntJson(txt,rc){
    try{
      var j=JSON.parse(txt);
      setCnt(j,rc);setCnt(j.data,rc);
      return JSON.stringify(j);
    }catch(e){return txt;}
  }
  var of=window.fetch;
  if(of){
    window.fetch=function(i,n){
      var self=this;
      var u=typeof i==='string'?i:(i&&i.url);
      if(isTr(u))return Promise.resolve(new Response('{}',{status:200,headers:{'Content-Type':'application/json'}}));
      var nu=rw(u);
      if(nu!==u)i=typeof i==='string'?nu:new Request(nu,i);
      var p=of.call(self,i,n);
      if(typeof nu==='string'&&nu.indexOf('/society/v3/notice/category')!==-1){
        return p.then(function(r){return r.clone().json().then(function(j){
          if(Array.isArray(j.categories))j.categories=j.categories.filter(function(c){return c.type!=='MYPULSE';});
          return new Response(JSON.stringify(j),{status:r.status,headers:{'Content-Type':'application/json'}});
        }).catch(function(){return r;});});
      }
      if(typeof nu==='string'&&nu.indexOf('/notice/unreadcount')!==-1){
        return p.then(function(r){
          return r.clone().text().then(function(txt){
            return of.call(self,countUrl(nu),n||{headers:(i&&i.headers)||undefined}).then(function(cr){
              return cr.json().then(function(cj){
                return new Response(patchCntJson(txt,parseRealCount(cj)),{status:r.status,headers:{'Content-Type':'application/json'}});
              });
            }).catch(function(){
              return new Response(patchCntJson(txt,0),{status:r.status,headers:{'Content-Type':'application/json'}});
            });
          }).catch(function(){return r;});
        });
      }
      return p;
    };
  }
  var oo=XMLHttpRequest.prototype.open,oh=XMLHttpRequest.prototype.setRequestHeader,os=XMLHttpRequest.prototype.send;
  XMLHttpRequest.prototype.open=function(m,u){
    this.__mg_hdrs={};this.__mg_blk=0;this.__mg_uc=null;
    if(isTr(u)){this.__mg_blk=1;}
    var nu=rw(u);
    if(typeof nu==='string'&&nu.indexOf('/notice/unreadcount')!==-1){this.__mg_uc=nu;}
    arguments[1]=nu;
    return oo.apply(this,arguments);
  };
  XMLHttpRequest.prototype.setRequestHeader=function(k,v){
    if(this.__mg_hdrs)this.__mg_hdrs[k]=v;
    return oh.apply(this,arguments);
  };
  XMLHttpRequest.prototype.send=function(){
    var self=this,args=arguments;
    if(self.__mg_blk)return;
    if(self.__mg_uc&&of){
      var rc=0;
      var finish=function(){
        try{
          var origTxtDesc=Object.getOwnPropertyDescriptor(XMLHttpRequest.prototype,'responseText');
          var origResDesc=Object.getOwnPropertyDescriptor(XMLHttpRequest.prototype,'response');
          Object.defineProperty(self,'responseText',{configurable:true,get:function(){return patchCntJson(origTxtDesc.get.call(self),rc);}});
          Object.defineProperty(self,'response',{configurable:true,get:function(){
            var v=origResDesc.get.call(self);
            if(typeof v==='string')return patchCntJson(v,rc);
            if(v&&typeof v==='object'){var c=JSON.parse(JSON.stringify(v));setCnt(c,rc);setCnt(c.data,rc);return c;}
            return v;
          }});
        }catch(e){}
        os.apply(self,args);
      };
      of.call(window,countUrl(self.__mg_uc),{headers:self.__mg_hdrs}).then(function(cr){
        return cr.json().then(function(cj){rc=parseRealCount(cj);finish();});
      }).catch(function(){rc=0;finish();});
      return;
    }
    return os.apply(self,args);
  };
  function mount(){
    var root=document.head||document.documentElement;
    if(!root)return;
    if(!document.getElementById('__mg_ab_css')){
      var s=document.createElement('style');
      s.id='__mg_ab_css';
      s.textContent='.notice-card:has(.adLabel),.notice-card:has(img[alt="MyPulse"]),div[id^="notice-"]:has(.adLabel),div[id^="notice-"]:has(img[alt="MyPulse"]),[class*="masthead"],.global-masthead{display:none!important}';
      root.appendChild(s);
    }
    function sw(){
      document.querySelectorAll('.adLabel,img[alt="MyPulse"]').forEach(function(e){
        var c=e.closest('div[id^="notice-"],.notice-card');
        if(c)c.style.setProperty('display','none','important');
      });
    }
    sw();
    if(document.documentElement&&!window.__mg_ab_obs){
      window.__mg_ab_obs=1;
      new MutationObserver(sw).observe(document.documentElement,{childList:true,subtree:true});
    }
  }
  if(document.documentElement){mount();}
  document.addEventListener('DOMContentLoaded',mount);
})();
""".trimIndent()

private fun installWebViewAdFilter() {
    val owner = WebViewClientOnPageFinishedFingerprint.classDef
    val helperImpl = MutableMethodImplementation(3).apply {
        addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        val returnLabel = newLabelForIndex(0)
        addInstruction(0, BuilderInstruction21t(Opcode.IF_EQZ, 2, returnLabel))
        addInstruction(1, BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(WEBVIEW_AD_FILTER_JS)))
        addInstruction(2, BuilderInstruction11n(Opcode.CONST_4, 1, 0))
        addInstruction(3, BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 2, 0, 1, 0, 0, EVALUATE_JS_REF))
    }
    val helperRef = ImmutableMethodReference(
        owner.type,
        "__mg_injectAdFilter",
        listOf("Landroid/webkit/WebView;"),
        "V",
    )
    owner.methods.add(
        MutableMethod(
            ImmutableMethod(
                owner.type,
                helperRef.name,
                listOf(ImmutableMethodParameter("Landroid/webkit/WebView;", null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                helperImpl,
            ),
        ),
    )

    // Hook both onPageStarted (before SPA fetches /society/v3/notice) and onPageFinished.
    listOf(
        WebViewClientOnPageStartedFingerprint.method,
        WebViewClientOnPageFinishedFingerprint.method,
    ).forEach { method ->
        val impl = method.implementation ?: error("$method has no implementation")
        // In Dalvik, ins = parameterTypes.size + 1 (`this`). So p1 (WebView) = registerCount - parameterTypes.size.
        val p1Reg = impl.registerCount - method.parameterTypes.size
        method.addInstructions(
            0,
            listOf(
                BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, p1Reg, 0, 0, 0, 0, helperRef),
            ),
        )
    }
}

private val STRING_REPLACE_REF = ImmutableMethodReference(
    "Ljava/lang/String;",
    "replace",
    listOf("Ljava/lang/CharSequence;", "Ljava/lang/CharSequence;"),
    "Ljava/lang/String;",
)

private val USER_INFO_REPLACEMENTS = listOf(
    "Ad-Supported Plan" to "Premium Plan",
    "Ad-Supported" to "Premium",
    "ad-supported" to "premium",
    "SOCIETY_FREE_PLAN" to "SOCIETY_PREMIUM_PLAN",
    "USER_FREE_PLAN" to "USER_PREMIUM_PLAN",
    "SOCIETY_AD_PLAN" to "SOCIETY_PREMIUM_PLAN",
    "USER_AD_PLAN" to "USER_PREMIUM_PLAN",
    "Free Plan" to "Premium Plan",
    "\"home_page_enabled_ad_sdk\":\"1\"" to "\"home_page_enabled_ad_sdk\":\"0\"",
    "\"home_page_enabled_ad_sdk\": \"1\"" to "\"home_page_enabled_ad_sdk\": \"0\"",
    "\"notification_enabled_ad_sdk\":\"1\"" to "\"notification_enabled_ad_sdk\":\"0\"",
    "\"notification_enabled_ad_sdk\": \"1\"" to "\"notification_enabled_ad_sdk\": \"0\"",
    "\"is_premium\":false" to "\"is_premium\":true",
    "\"is_premium\": false" to "\"is_premium\": true",
    "\"isPremium\":false" to "\"isPremium\":true",
    "\"isPremium\": false" to "\"isPremium\": true",
)

private fun MutableMethod.zeroNoticeUnreadUIEvent() {
    val impl = implementation ?: error("$this has no implementation")
    check(impl.registerCount >= 6) {
        "Expected at least 6 registers in $this, found ${impl.registerCount}"
    }
    // Instance method c(String eventName, String param1, String param2)
    val eventReg = impl.registerCount - 3
    val param1Reg = impl.registerCount - 2
    val targetReg = 0
    val eqReg = 1
    val skipLabel = impl.newLabelForIndex(0)

    addInstructions(
        0,
        listOf(
            BuilderInstruction21c(Opcode.CONST_STRING, targetReg, ImmutableStringReference("UPDATE_NOTICE_UNREAD_COUNT")),
            BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, targetReg, eventReg, 0, 0, 0, STRING_EQUALS_REF),
            BuilderInstruction11x(Opcode.MOVE_RESULT, eqReg),
            BuilderInstruction21t(Opcode.IF_EQZ, eqReg, skipLabel),
            BuilderInstruction21c(Opcode.CONST_STRING, param1Reg, ImmutableStringReference("0")),
        ),
    )
}

private fun MutableMethod.sanitizeStringAt(
    insertIndex: Int,
    strReg: Int,
    oldReg: Int,
    newReg: Int,
) {
    val impl = implementation ?: error("$this has no implementation")
    val skipLabel = impl.newLabelForIndex(insertIndex)
    val insns = buildList {
        add(BuilderInstruction21t(Opcode.IF_EQZ, strReg, skipLabel))
        for ((old, new) in USER_INFO_REPLACEMENTS) {
            add(BuilderInstruction21c(Opcode.CONST_STRING, oldReg, ImmutableStringReference(old)))
            add(BuilderInstruction21c(Opcode.CONST_STRING, newReg, ImmutableStringReference(new)))
            add(BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 3, strReg, oldReg, newReg, 0, 0, STRING_REPLACE_REF))
            add(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, strReg))
        }
    }
    addInstructions(insertIndex, insns)
}

private fun MutableMethod.sanitizeUserInfoParam() {
    val impl = implementation ?: error("$this has no implementation")
    check(impl.registerCount >= 4) {
        "Expected at least 4 registers in $this, found ${impl.registerCount}"
    }
    sanitizeStringAt(insertIndex = 0, strReg = impl.registerCount - 1, oldReg = 0, newReg = 1)
}

private fun MutableMethod.sanitizeUserInfoParamsResult(startIndex: Int) {
    val impl = implementation ?: error("$this has no implementation")
    val instructions = impl.instructions
    for (i in startIndex until minOf(startIndex + 25, instructions.size)) {
        val insn = instructions[i]
        if (insn.opcode == Opcode.INVOKE_INTERFACE && insn is Instruction35c) {
            if ((insn as ReferenceInstruction).reference.toString() == RESULT_SUCCESS_METHOD) {
                val resultReg = insn.registerC
                val strReg = insn.registerD
                val free = (0..15).filter { it != resultReg && it != strReg && it < impl.registerCount }
                check(free.size >= 2) { "Not enough scratch registers in $this" }
                sanitizeStringAt(insertIndex = i, strReg = strReg, oldReg = free[0], newReg = free[1])
                return
            }
        }
    }
    error("Could not find MethodChannel.Result.success() after userInfoParams in $this")
}

private const val SOCIETY_PLAN_TYPE = "Lcom/mygate/user/modules/flats/entity/SocietyPlan;"
private val SOCIETY_PLAN_TYPE_REF = ImmutableTypeReference(SOCIETY_PLAN_TYPE)
private val SOCIETY_PLAN_INIT_REF = ImmutableMethodReference(
    SOCIETY_PLAN_TYPE,
    "<init>",
    emptyList(),
    "V",
)

private fun MutableMethod.ensureNonNullSocietyPlan(fieldName: String) {
    val impl = implementation ?: error("$this has no implementation")
    check(impl.registerCount >= 2) {
        "Expected at least 2 registers in $this, found ${impl.registerCount}"
    }
    val thisReg = impl.registerCount - 1
    val valueReg = 0
    val fieldRef = ImmutableFieldReference(definingClass, fieldName, SOCIETY_PLAN_TYPE)

    addInstructions(0, listOf(BuilderInstruction11x(Opcode.RETURN_OBJECT, valueReg)))
    val hasPlanLabel = impl.newLabelForIndex(0)
    addInstructions(
        0,
        listOf(
            BuilderInstruction22c(Opcode.IGET_OBJECT, valueReg, thisReg, fieldRef),
            BuilderInstruction21t(Opcode.IF_NEZ, valueReg, hasPlanLabel),
            BuilderInstruction21c(Opcode.NEW_INSTANCE, valueReg, SOCIETY_PLAN_TYPE_REF),
            BuilderInstruction35c(Opcode.INVOKE_DIRECT, 1, valueReg, 0, 0, 0, 0, SOCIETY_PLAN_INIT_REF),
            BuilderInstruction22c(Opcode.IPUT_OBJECT, valueReg, thisReg, fieldRef),
        ),
    )
}

@Suppress("unused")
val unlockPremiumPlanPatch = patch(
    name = "Disable ads",
    description = "Removes ads, promotional banners, and sponsored notice cards.",
) {
    compatibleWith(Constants.COMPATIBILITY_MYGATE)

    execute {
        // --- Tier 1: Core Gatekeeper ---
        PremiumPlanCheckFingerprint.method.returnEarly(true)

        // --- Tier 2: Plan Code & UserProfile Resolvers ---
        SocietyPlanGetCodeFingerprint.method.returnEarly("SOCIETY_PREMIUM_PLAN")
        SocietyPlanGetNameFingerprint.method.returnEarly("Premium Plan")

        UserProfileGetCombinedPlanFingerprint.method.returnEarly("SOCIETY_PREMIUM_PLAN")
        UserProfileGetAdTierLabelFingerprint.method.returnEarly("Premium")
        UserProfileGetUserPlanFingerprint.method.ensureNonNullSocietyPlan("userPlan")
        UserProfileGetSocietyHighestPlanFingerprint.method.ensureNonNullSocietyPlan("societyHighestPlan")

        FlatGetProductPackageFingerprint.method.returnEarly("PREMIUM")
        FlatGetHomePageEnableAdSdkFingerprint.method.returnEarly("0")
        FlatGetNotificationEnableAdSdkFingerprint.method.returnEarly("0")
        FlatGetSocietyPlanFingerprint.method.ensureNonNullSocietyPlan("societyPlan")
        // Suppress inflated 9+ unread badge on Community tab (server total includes MyPulse ads).
        FlatGetUnreadNoticesFingerprint.method.let { method ->
            val impl = method.implementation ?: error("$method has no implementation")
            check(impl.registerCount >= 3) {
                "Expected at least 3 registers in $method, found ${impl.registerCount}"
            }
            method.addInstructions(
                0,
                listOf(
                    BuilderInstruction51l(Opcode.CONST_WIDE, 0, 0L),
                    BuilderInstruction11x(Opcode.RETURN_WIDE, 0),
                ),
            )
        }
        FlatNotificationGetUnreadNoticesFingerprint.method.returnEarly(null)

        UserInfoPojoTempGetAdTierLabelFingerprint.method.returnEarly("Premium")
        UserInfoPojoTempGetHomePageEnableAdSdkFingerprint.method.returnEarly("0")
        UserInfoPojoTempGetNotificationEnableAdSdkFingerprint.method.returnEarly("0")
        UserInfoPojoTempGetProductPackageFingerprint.method.returnEarly("PREMIUM")
        UserInfoPojoTempGetSocietyPlanFingerprint.method.ensureNonNullSocietyPlan("societyPlan")
        UserInfoPojoTempGetUserPlanFingerprint.method.ensureNonNullSocietyPlan("userPlan")
        UserInfoPojoTempGetSocietyHighestPlanFingerprint.method.ensureNonNullSocietyPlan("societyHighestPlan")

        // Sanitize userInfo JSON passed from Native Android to Flutter (both initial fetch and updates)
        MethodChannelUpdateUserInfoFingerprint.method.sanitizeUserInfoParam()
        MethodChannelHandleUIEventsFingerprint.method.zeroNoticeUnreadUIEvent()
        val userInfoMatchIdx = UserInfoParamsHandlerFingerprint.instructionMatches.first().index
        UserInfoParamsHandlerFingerprint.method.sanitizeUserInfoParamsResult(userInfoMatchIdx)

        // Filter MyPulse ads and masthead banners inside CustomWebviewActivity (Notice Board / Payments)
        installWebViewAdFilter()

        // --- Tier 3: Client-side Ad Suppression ---
        listOf(
            MygateAdSdkGetBaseUrlFingerprint,
            MygateAdSdkGetMetricBaseUrlFingerprint,
        ).forEach { it.method.returnEarly("http://127.0.0.1:9/") }

        listOf(
            MygateAdLoaderGetAdDataFingerprint,
            MygateAdLoaderGetMultiAdDataFingerprint,
            MygateAdLoaderLoadAdFingerprint,
            MygateAdLoaderLoadMastheadFingerprint,
            MygateAdLoaderLoadImageAdFingerprint,
            FloatingBannerAdLoadFingerprint,
            FloatingBannerAdShowFingerprint,
            FloatingBannerSetupDataFingerprint,
            NotificationEngineGetAdCreativeFingerprint,
        ).forEach { it.method.returnEarly() }

        // --- Tier 4: Flutter Feed & Sponsored Notice Ad Suppression ---
        blockFlutterAds()
    }
}
