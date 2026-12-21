// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/settings/W3SchoolsPatchesSettingsPatch.kt
package me.toidicakhia.patches.w3schools.misc.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.shared.option.textOption
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.*
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_ORDER
import me.toidicakhia.patches.w3schools.shared.Constants.CHUNKS_PREFIX
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT

private const val PATCH_NAME = "W3Schools patches menu"
private const val MAX_MENU_TITLE_LENGTH = 32

private val SWITCH_FN_REGEX = Regex(
    """function ($IDENT)\(\{checked:$IDENT=!1,onCheckedChange:""",
)

private val FULL_PAGE_MODAL_REGEX = Regex(
    """($IDENT)\.FullPageModal""",
)

private val SETTINGS_HEADER_REGEX = Regex(
    """(function $IDENT\(\{onOpenModal:$IDENT\}\)\{)(let $IDENT=\(0,$IDENT\.useRouter\)\(\),\{themePreference:$IDENT,setTheme:$IDENT\}=\(0,$IDENT\.useTheme\)\(\),\{stage:$IDENT\}=\(0,$IDENT\.useW3SConfig\)\(\),$IDENT=\(0,$IDENT\.isDebugToolsEnv\)\($IDENT\),\[$IDENT,$IDENT\]=\(0,($IDENT)\.useState\)\(\{\}\),\[$IDENT,$IDENT\]=\(0,\3\.useState\)\(null\),$IDENT=$IDENT\.Capacitor\.isNativePlatform\(\),$IDENT=\(0,\3\.useSyncExternalStore\)\(($IDENT)\.subscribeHaptics,\4\.getHapticsEnabled,\4\.getHapticsEnabled\))""",
)

private val BILLING_BUTTON_REGEX = Regex(
    """(\(0,($IDENT)\.jsxs\)\("button",\{type:"button",onClick:\(\)=>\{\(0,$IDENT\.redirectWebToPathfinderBilling\)\(\)\|\|$IDENT\.push\("/billing/"\)\},className:($IDENT),style:($IDENT),children:\[\(0,\2\.jsx\)\("span",\{className:($IDENT),children:"Billing"\}\),\(0,\2\.jsx\)\(($IDENT)\.ChevronRightIcon,\{\}\)\]\}\))""",
)

private val VERSION_FOOTER_REGEX = Regex(
    """(\(0,$IDENT\.jsx\)\("div",\{className:"w-full pt-2",children:\(0,$IDENT\.jsx\)\($IDENT,\{className:"text-center text-\[color:var\(--profile-settings-helper-text\)\]"\}\)\}\))""",
)

private fun buildSubOptionsJs(subOptions: List<AkiraSubOptionSpec>): String {
    if (subOptions.isEmpty()) return "[]"
    return subOptions.joinToString(prefix = "[", postfix = "]") { sub ->
        val escapedKey = AkiraRuntime.jsEscape(sub.key)
        val escapedTitle = AkiraRuntime.jsEscape(sub.title)
        val reloadJs = if (sub.requiresReload) "!0" else "!1"
        if (sub.choices.isEmpty()) {
            val defJs = if (sub.defaultBoolean != false) "!0" else "!1"
            """{key:"$escapedKey",title:"$escapedTitle",kind:"bool",def:$defJs,reload:$reloadJs}"""
        } else {
            val defVal = AkiraRuntime.jsEscape(sub.defaultValue ?: sub.choices.first().value)
            val optsJs = sub.choices.joinToString(prefix = "[", postfix = "]") { choice ->
                """{l:"${AkiraRuntime.jsEscape(choice.label)}",v:"${AkiraRuntime.jsEscape(choice.value)}"}"""
            }
            """{key:"$escapedKey",title:"$escapedTitle",kind:"choice",def:"$defVal",reload:$reloadJs,opts:$optsJs}"""
        }
    }
}

private fun buildGroupedSectionsJs(specs: List<AkiraToggleSpec>): String {
    val grouped = LinkedHashMap<String, MutableList<AkiraToggleSpec>>()
    for (category in CATEGORY_ORDER) {
        grouped[category] = mutableListOf()
    }
    for (spec in specs) {
        grouped.getOrPut(spec.category) { mutableListOf() }.add(spec)
    }

    return grouped.entries
        .filter { it.value.isNotEmpty() }
        .joinToString(prefix = "[", postfix = "]") { (cat, items) ->
            val itemsJs = items.joinToString(prefix = "[", postfix = "]") { spec ->
                val defJs = if (spec.defaultEnabled) "!0" else "!1"
                val reloadJs = if (spec.requiresReload) "!0" else "!1"
                val subsJs = buildSubOptionsJs(spec.subOptions)
                """{key:"${AkiraRuntime.jsEscape(spec.key)}",title:"${AkiraRuntime.jsEscape(spec.title)}",desc:"${
                    AkiraRuntime.jsEscape(
                        spec.description,
                    )
                }",def:$defJs,reload:$reloadJs,subs:$subsJs}"""
            }
            """{cat:"${AkiraRuntime.jsEscape(cat)}",items:$itemsJs}"""
        }
}

internal fun isValidMenuTitle(value: String?): Boolean {
    val trimmed = value?.trim() ?: return false
    return trimmed.length in 1..MAX_MENU_TITLE_LENGTH && trimmed.none { it < ' ' }
}

internal fun w3schoolsSettingsModalPostProcessor(menuTitle: String = "W3Schools patches"): ChunkPostProcessor =
    ChunkPostProcessor { chunks, modifiedKeys, registeredToggles, hitsByRule ->
        val targetEntry = chunks.entries.firstOrNull { (_, text) ->
            text.contains("redirectWebToPathfinderBilling") &&
                text.contains("FullPageModal") &&
                SETTINGS_HEADER_REGEX.containsMatchIn(text)
        }?.key ?: throw PatchException("Could not find Profile Settings chunk in $CHUNKS_PREFIX.")

        var content = chunks.getValue(targetEntry)
        val shortName = targetEntry.substringAfterLast('/')
        val escapedTitle = AkiraRuntime.jsEscape(menuTitle)

        val switchFn = SWITCH_FN_REGEX.find(content)?.groupValues?.get(1)
            ?: throw PatchException("Could not find toggle switch component in $targetEntry.")
        val modalMod = FULL_PAGE_MODAL_REGEX.find(content)?.groupValues?.get(1)
            ?: throw PatchException("Could not find FullPageModal import in $targetEntry.")
        val headerMatch = SETTINGS_HEADER_REGEX.find(content)
            ?: throw PatchException("Could not find Settings component header in $targetEntry.")
        val reactMod = headerMatch.groupValues[3]
        val hapticsMod = headerMatch.groupValues[4]

        val stateHookCode =
            """let __akiraFbRef=(0,$reactMod.useRef)(null);__akiraFbRef.current||(__akiraFbRef.current={e:{},g:(k,f)=>f,v:(k,f)=>f,s:()=>{},r:()=>{},snap:()=>__akiraFbRef.current.e,sub:()=>()=>{},def:()=>!0});""" +
                """let __akiraRt=globalThis.${AkiraRuntime.HELPER_GLOBAL}||__akiraFbRef.current,""" +
                """[__akiraOpen,__setAkiraOpen]=(0,$reactMod.useState)(!1),""" +
                """__akiraOpenRef=(0,$reactMod.useRef)(!1),""" +
                """__akiraCopyIdRef=(0,$reactMod.useRef)(0),""" +
                """[__akiraDirty,__setAkiraDirty]=(0,$reactMod.useState)(!1),""" +
                """[__akiraNeedsReload,__setAkiraNeedsReload]=(0,$reactMod.useState)(!1),""" +
                """[__akiraMsg,__setAkiraMsg]=(0,$reactMod.useState)(""),""" +
                """[__akiraImp,__setAkiraImp]=(0,$reactMod.useState)(!1),""" +
                """[__akiraTxt,__setAkiraTxt]=(0,$reactMod.useState)(""),""" +
                """[__akiraQ,__setAkiraQ]=(0,$reactMod.useState)(""),""" +
                """[__akiraCat,__setAkiraCat]=(0,$reactMod.useState)("All"),""" +
                """[__akiraConfirmReset,__setAkiraConfirmReset]=(0,$reactMod.useState)(!1),""" +
                """__akiraCfg=(0,$reactMod.useSyncExternalStore)(__akiraRt.sub,__akiraRt.snap,__akiraRt.snap),""" +
                """__akiraMaster="boolean"==typeof __akiraCfg.__enabled?__akiraCfg.__enabled:__akiraRt.def(),""" +
                """__akiraMeta=(0,$reactMod.useMemo)(()=>{let __s=${buildGroupedSectionsJs(
                    registeredToggles,
                )};return{secs:__s,total:__s.reduce((__n,__x)=>__n+__x.items.length,0),hasReload:__s.some(__x=>__x.items.some(__p=>__p.reload)),cats:["All","Active",...__s.map(__x=>__x.cat)]}},[]),""" +
                """{secs:__akiraSecs,total:__akiraTotal,hasReload:__akiraHasReload,cats:__akiraCats}=__akiraMeta,""" +
                """__akiraActive=__akiraMaster?__akiraSecs.reduce((__n,__s)=>__n+__s.items.filter(__p=>"boolean"==typeof __akiraCfg[__p.key]?__akiraCfg[__p.key]:__p.def).length,0):0,""" +
                """__akiraNormQ=__akiraQ.trim().toLowerCase(),""" +
                """__akiraFiltered=__akiraSecs.map(__sec=>{if("All"!==__akiraCat&&"Active"!==__akiraCat&&__sec.cat!==__akiraCat)return null;let __items=__sec.items.filter(__p=>{let __pOn="boolean"==typeof __akiraCfg[__p.key]?__akiraCfg[__p.key]:__p.def;if("Active"===__akiraCat&&(!__akiraMaster||!__pOn))return!1;if(!__akiraNormQ)return!0;let __hay=(__p.title+" "+__p.desc+" "+__sec.cat+" "+__p.subs.map(__s=>__s.title).join(" ")).toLowerCase();return __hay.includes(__akiraNormQ)});return __items.length?{cat:__sec.cat,items:__items}:null}).filter(Boolean),""" +
                """__akiraShown=__akiraFiltered.reduce((__n,__s)=>__n+__s.items.length,0),""" +
                """__akiraAnn=(__m)=>__setAkiraMsg(__p=>__m&&__p===__m?__m+"\u00A0":__m),""" +
                """__akiraSave=(__next,__reload)=>{__akiraRt.s(__next),__setAkiraDirty(!0),__reload&&__setAkiraNeedsReload(!0),__setAkiraConfirmReset(!1);try{(0,$hapticsMod.getHapticsEnabled)()&&(0,$hapticsMod.selectionHaptic)()}catch{}},""" +
                """__akiraClose=()=>{__akiraOpenRef.current=!1,__akiraCopyIdRef.current++,__setAkiraOpen(!1),__setAkiraMsg(""),__setAkiraConfirmReset(!1),__setAkiraImp(!1),__setAkiraTxt("")},""" +
                """__akiraReset=()=>{Object.keys(__akiraCfg).length>0?__setAkiraConfirmReset(!0):__akiraAnn("Already at build defaults.")},""" +
                """__akiraDoReset=()=>{__akiraSave({},!0),__akiraAnn("Reset to build defaults.")},""" +
                """__akiraCopy=(__t,__okMsg)=>{let __id=++__akiraCopyIdRef.current;${AkiraRuntime.copyCall(
                    "__t",
                )}.then(__ok=>{__akiraOpenRef.current&&__akiraCopyIdRef.current===__id&&__akiraAnn(__ok?__okMsg:"Clipboard unavailable.")},()=>{__akiraOpenRef.current&&__akiraCopyIdRef.current===__id&&__akiraAnn("Clipboard unavailable.")})},""" +
                """__akiraExport=()=>__akiraCopy(JSON.stringify(__akiraCfg,null,2),"Copied settings JSON to clipboard."),""" +
                """__akiraDebug=()=>__akiraCopy(JSON.stringify({bundle:"morphe-app-patches",toggles:${registeredToggles.size},active:__akiraActive,master:__akiraMaster,overrides:__akiraCfg,path:globalThis.location?.pathname||"",ua:globalThis.navigator?.userAgent||""},null,2),"Copied debug info to clipboard."),""" +
                """__akiraDoImp=()=>{try{let __raw=JSON.parse(__akiraTxt);if(!__raw||"object"!=typeof __raw||Array.isArray(__raw))throw 0;let __spec=Object.create(null);for(let __sec of __akiraSecs)for(let __p of __sec.items){__spec[__p.key]="bool";for(let __s of __p.subs)__spec[__s.key]="bool"===__s.kind?"bool":__s.opts.map(__o=>__o.v)}let __out=Object.create(null),__ign=0;for(let __k of Object.keys(__raw)){if("__proto__"===__k||"constructor"===__k||"prototype"===__k){__ign++;continue}let __v=__raw[__k],__t="__enabled"===__k?"bool":Object.prototype.hasOwnProperty.call(__spec,__k)?__spec[__k]:void 0;if("bool"===__t&&"boolean"==typeof __v||Array.isArray(__t)&&"string"==typeof __v&&__t.includes(__v))__out[__k]=__v;else __ign++}let __cnt=Object.keys(__out).length;if(!__cnt){__akiraAnn(__ign?"No valid settings found in JSON ("+__ign+" ignored).":"No settings found in JSON.");return}__akiraSave(__out,!0),__setAkiraImp(!1),__setAkiraTxt(""),__akiraAnn("Imported "+__cnt+" setting(s)"+(__ign?" ("+__ign+" ignored)":"")+". Tap Apply & reload.")}catch{__akiraAnn("Invalid settings JSON.")}};__akiraOpenRef.current=__akiraOpen;"""

        content = content.replaceRange(headerMatch.range,
            "${headerMatch.groupValues[1]}$stateHookCode${headerMatch.groupValues[2]}")

        val billingMatch = BILLING_BUTTON_REGEX.find(content)
            ?: throw PatchException("Could not find Billing button in $targetEntry.")
        val jsxMod = billingMatch.groupValues[2]
        val btnClass = billingMatch.groupValues[3]
        val btnStyle = billingMatch.groupValues[4]
        val titleClass = billingMatch.groupValues[5]
        val iconMod = billingMatch.groupValues[6]

        val akiraButtonJs =
            """,(0,$jsxMod.jsxs)("button",{type:"button",onClick:()=>{__akiraOpenRef.current=!0,__setAkiraOpen(!0)},className:$btnClass,style:$btnStyle,children:[(0,$jsxMod.jsx)("span",{className:$titleClass,children:"$escapedTitle"}),(0,$jsxMod.jsx)($iconMod.ChevronRightIcon,{})]})"""

        content = content.replaceRange(billingMatch.range, "${billingMatch.groupValues[1]}$akiraButtonJs")

        val footerMatch = VERSION_FOOTER_REGEX.find(content)
            ?: throw PatchException("Could not find Settings version footer in $targetEntry.")

        val helperClass =
            "akira-helper max-w-[275px] font-mono text-sm font-normal text-[color:var(--profile-settings-helper-text)]"
        val subRowRenderJs =
            """__p.subs.length>0&&__akiraMaster&&__pOn&&(0,$jsxMod.jsx)("div",{className:"akira-sublist mt-1 flex flex-col gap-3",children:__p.subs.map(__s=>"bool"===__s.kind?(0,$jsxMod.jsxs)("div",{className:"flex w-full items-center justify-between gap-3",children:[(0,$jsxMod.jsx)("span",{className:"font-mono text-xs text-[color:var(--base-text-primary)]",children:__s.title}),(0,$jsxMod.jsx)($switchFn,{checked:"boolean"==typeof __akiraCfg[__s.key]?__akiraCfg[__s.key]:__s.def,onCheckedChange:__v=>__akiraSave({...__akiraCfg,[__s.key]:__v},__s.reload||__p.reload),ariaLabel:__s.title})]},__s.key):(0,$jsxMod.jsxs)("div",{className:"flex w-full flex-col gap-2",children:[(0,$jsxMod.jsx)("span",{className:"font-mono text-xs text-[color:var(--profile-settings-helper-text)]",children:__s.title}),(0,$jsxMod.jsx)("div",{role:"group","aria-label":__s.title,className:"flex flex-wrap gap-2",children:__s.opts.map(__o=>{let __cur="string"==typeof __akiraCfg[__s.key]?__akiraCfg[__s.key]:__s.def,__act=__cur===__o.v;return(0,$jsxMod.jsx)("button",{type:"button","aria-pressed":__act,onClick:()=>__akiraSave({...__akiraCfg,[__s.key]:__o.v},__s.reload||__p.reload),className:"akira-btn-md akira-focus akira-px-lbl border-2 border-[color:var(--profile-settings-option-border)] px-3 font-pixel uppercase "+(__act?"bg-[color:var(--base-text-primary)] text-[color:var(--base-bg-card)]":"bg-[color:var(--base-bg-card)] text-[color:var(--base-text-primary)]"),children:__o.l},__o.v)})})]},__s.key))})"""

        val filterControlsJs =
            """(0,$jsxMod.jsxs)("div",{className:"w-full flex flex-col gap-3",children:[(0,$jsxMod.jsxs)("div",{className:"flex w-full items-center gap-2 border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-3",children:[(0,$jsxMod.jsx)("input",{type:"search",value:__akiraQ,onChange:__e=>__setAkiraQ(__e.target.value),placeholder:"Search patches...","aria-label":"Search patches",autoComplete:"off",spellCheck:!1,enterKeyHint:"search",className:"akira-input-min akira-focus w-full min-w-0 bg-transparent py-2 font-mono text-xs text-[color:var(--base-text-primary)]"}),__akiraQ&&(0,$jsxMod.jsx)("button",{type:"button",onClick:()=>__setAkiraQ(""),"aria-label":"Clear search",className:"akira-target akira-focus akira-px-lbl shrink-0 px-1 font-pixel uppercase text-[color:var(--profile-settings-helper-text)]",children:"Clear"})]}),(0,$jsxMod.jsx)("div",{role:"group","aria-label":"Filter by category",className:"flex w-full items-center gap-2 overflow-x-auto py-1",children:__akiraCats.map(__c=>{let __act=__akiraCat===__c;return(0,$jsxMod.jsx)("button",{type:"button","aria-pressed":__act,onClick:()=>__setAkiraCat(__c),className:"akira-btn-sm akira-focus akira-px-lbl shrink-0 whitespace-nowrap rounded-sm border-2 border-[color:var(--profile-settings-option-border)] px-3 font-pixel uppercase "+(__act?"bg-[color:var(--base-text-primary)] text-[color:var(--base-bg-card)]":"bg-[color:var(--base-bg-card)] text-[color:var(--base-text-primary)]"),children:__c},__c)})}),(0,$jsxMod.jsxs)("div",{className:"flex w-full items-center justify-between gap-2",children:[(0,$jsxMod.jsx)("p",{role:"status","aria-live":"polite",className:"font-mono text-xs text-[color:var(--profile-settings-helper-text)]",children:"Showing "+__akiraShown+" of "+__akiraTotal}),(__akiraNormQ||"All"!==__akiraCat)&&(0,$jsxMod.jsx)("button",{type:"button",onClick:()=>{__setAkiraQ(""),__setAkiraCat("All")},className:"akira-target akira-focus akira-px-lbl shrink-0 px-1 font-pixel uppercase text-[color:var(--base-text-primary)]",children:"Clear filters"})]})]})"""

        val itemsRenderJs = if (registeredToggles.isEmpty()) {
            """(0,$jsxMod.jsx)("p",{className:"$helperClass",children:"No runtime-toggleable JS patches are included in this APK build."})"""
        } else {
            """(0,$jsxMod.jsxs)("div",{className:"w-full flex flex-col gap-5",children:[$filterControlsJs,__akiraFiltered.length>0?(0,$jsxMod.jsx)("div",{className:"w-full flex flex-col gap-6",children:__akiraFiltered.map(__sec=>(0,$jsxMod.jsxs)("div",{className:"w-full flex flex-col gap-4",children:[(0,$jsxMod.jsx)("h3",{className:"akira-px-lbl font-pixel uppercase tracking-[0.28px] text-[color:var(--profile-settings-helper-text)]",children:__sec.cat}),(0,$jsxMod.jsx)("div",{className:"w-full flex flex-col gap-5",children:__sec.items.map(__p=>{let __pOn="boolean"==typeof __akiraCfg[__p.key]?__akiraCfg[__p.key]:__p.def;return(0,$jsxMod.jsxs)("div",{className:"w-full flex flex-col gap-2"+(__akiraMaster?"":" opacity-60"),children:[(0,$jsxMod.jsxs)("div",{className:"w-full flex items-start justify-between gap-4",children:[(0,$jsxMod.jsxs)("div",{className:"flex-1 min-w-0 flex flex-col gap-2",children:[(0,$jsxMod.jsxs)("div",{className:"flex flex-wrap items-center gap-2",children:[(0,$jsxMod.jsx)("span",{className:$titleClass,children:__p.title}),(0,$jsxMod.jsx)("span",{className:"akira-px-lbl inline-flex shrink-0 items-center rounded-sm border border-[color:var(--profile-settings-option-border)] px-1.5 py-0.5 font-pixel uppercase "+(__p.reload?"text-[color:var(--profile-settings-helper-text)]":"bg-[color:var(--base-bg-card)] text-[color:var(--base-text-primary)]"),children:__p.reload?"RELOAD":"LIVE"})]}),(0,$jsxMod.jsx)("p",{className:"$helperClass",children:__p.desc})]}),(0,$jsxMod.jsx)($switchFn,{checked:__pOn,disabled:!__akiraMaster,onCheckedChange:__v=>__akiraSave({...__akiraCfg,[__p.key]:__v},__p.reload),ariaLabel:__p.title})]}),$subRowRenderJs]},__p.key)})})]},__sec.cat))}):(0,$jsxMod.jsxs)("div",{className:"flex w-full flex-col items-start gap-3 border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] p-4",children:[(0,$jsxMod.jsx)("p",{className:"font-mono text-xs leading-5 text-[color:var(--profile-settings-helper-text)]",children:"No patches match your current search or filter."}),(0,$jsxMod.jsx)("button",{type:"button",onClick:()=>{__setAkiraQ(""),__setAkiraCat("All")},className:"akira-btn-md akira-focus akira-px-lbl border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-text-primary)] px-3 font-pixel uppercase text-[color:var(--base-bg-card)]",children:"Clear filters"})]})]})"""
        }

        val confirmResetPanelJs =
            """__akiraConfirmReset&&(0,$jsxMod.jsxs)("div",{className:"flex w-full flex-col gap-2 border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] p-3",children:[(0,$jsxMod.jsx)("p",{role:"status","aria-live":"polite",className:"font-mono text-xs leading-5 text-[color:var(--base-text-primary)]",children:"Reset all saved overrides to build defaults?"}),(0,$jsxMod.jsxs)("div",{className:"grid w-full grid-cols-2 gap-2",children:[(0,$jsxMod.jsx)("button",{type:"button",onClick:()=>__setAkiraConfirmReset(!1),className:"akira-btn-md akira-focus akira-px-lbl w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-2 font-pixel uppercase text-[color:var(--base-text-primary)]",children:"Cancel"}),(0,$jsxMod.jsx)("button",{type:"button",onClick:__akiraDoReset,className:"akira-btn-md akira-focus akira-px-lbl w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-text-primary)] px-2 font-pixel uppercase text-[color:var(--base-bg-card)]",children:"Confirm reset"})]})]})"""

        val importPanelJs =
            """__akiraImp&&(0,$jsxMod.jsxs)("div",{className:"flex w-full flex-col gap-2 border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] p-3",children:[(0,$jsxMod.jsx)("textarea",{value:__akiraTxt,onChange:__e=>__setAkiraTxt(__e.target.value),rows:4,placeholder:"Paste exported JSON settings here...","aria-label":"Settings JSON to import",spellCheck:!1,autoComplete:"off",autoCapitalize:"none",autoCorrect:"off",className:"akira-resize-y akira-focus w-full border border-[color:var(--profile-settings-option-border)] bg-transparent p-2 font-mono text-xs text-[color:var(--base-text-primary)]"}),(0,$jsxMod.jsxs)("div",{className:"grid w-full grid-cols-2 gap-2",children:[(0,$jsxMod.jsx)("button",{type:"button",onClick:()=>{__setAkiraImp(!1),__setAkiraTxt("")},className:"akira-btn-md akira-focus akira-px-lbl w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-2 font-pixel uppercase text-[color:var(--base-text-primary)]",children:"Cancel"}),(0,$jsxMod.jsx)("button",{type:"button",onClick:__akiraDoImp,className:"akira-btn-md akira-focus akira-px-lbl w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-text-primary)] px-2 font-pixel uppercase text-[color:var(--base-bg-card)]",children:"Apply JSON"})]})]})"""

        val modalJs =
            """,__akiraOpen&&(0,$jsxMod.jsx)($modalMod.FullPageModal,{title:"$escapedTitle",onClose:__akiraClose,contentClassName:"overflow-y-hidden pb-0",children:(0,$jsxMod.jsx)("div",{className:"flex h-full min-h-0 flex-1 flex-col",children:(0,$jsxMod.jsx)("div",{className:"flex min-h-0 flex-1 touch-pan-y flex-col overflow-y-auto overscroll-contain px-6 pb-10 pt-6",children:(0,$jsxMod.jsxs)("div",{className:"w-full flex flex-col gap-6",children:[(0,$jsxMod.jsxs)("div",{className:"w-full flex items-start justify-between gap-4 bg-[color:var(--base-bg-card)] p-4",style:$btnStyle,children:[(0,$jsxMod.jsxs)("div",{className:"flex-1 min-w-0 flex flex-col gap-2",children:[(0,$jsxMod.jsxs)("div",{className:"flex flex-wrap items-center gap-2",children:[(0,$jsxMod.jsx)("span",{className:$titleClass,children:"Enable $escapedTitle"}),(0,$jsxMod.jsx)("span",{className:"inline-flex shrink-0 items-center rounded-sm border border-[color:var(--profile-settings-option-border)] px-2 py-0.5 font-mono text-xs text-[color:var(--profile-settings-helper-text)]",children:__akiraActive+"/"+__akiraTotal+" active"})]}),(0,$jsxMod.jsx)("p",{className:"$helperClass",children:"Master switch for all runtime patches"})]}),(0,$jsxMod.jsx)($switchFn,{checked:__akiraMaster,onCheckedChange:__v=>__akiraSave({...__akiraCfg,__enabled:__v},__akiraHasReload),ariaLabel:"Enable $escapedTitle"})]}),$itemsRenderJs,(0,$jsxMod.jsxs)("div",{className:"w-full flex flex-col gap-3 pt-2",children:[(0,$jsxMod.jsxs)("div",{role:"status","aria-live":"polite",className:"flex w-full flex-col gap-2",children:[__akiraNeedsReload?(0,$jsxMod.jsx)("p",{className:"font-mono text-xs font-medium leading-5 text-[color:var(--base-text-primary)]",children:"Changes saved. Tap Apply & reload so cached screens update."}):__akiraDirty&&(0,$jsxMod.jsx)("p",{className:"font-mono text-xs leading-5 text-[color:var(--profile-settings-helper-text)]",children:"Applied live."}),__akiraMsg&&(0,$jsxMod.jsx)("p",{className:"font-mono text-xs leading-5 text-[color:var(--base-text-primary)]",children:__akiraMsg})]}),(0,$jsxMod.jsx)("p",{className:"font-mono text-xs leading-5 text-[color:var(--profile-settings-helper-text)]",children:"APK-level patches (telemetry, MicroG-RE, Pairip) are applied at build time. Settings persist across sign-out."}),(0,$jsxMod.jsxs)("div",{className:"grid w-full grid-cols-2 gap-3",children:[(0,$jsxMod.jsx)("button",{type:"button","aria-expanded":__akiraConfirmReset,onClick:__akiraReset,className:"akira-btn-lg akira-focus akira-px-lbl w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-3 font-pixel uppercase tracking-[0.28px] text-[color:var(--base-text-primary)]",children:"Reset defaults"}),(0,$jsxMod.jsx)("button",{type:"button",onClick:()=>window.location.reload(),className:"akira-btn-lg akira-focus akira-px-lbl w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-text-primary)] px-3 font-pixel uppercase tracking-[0.28px] text-[color:var(--base-bg-card)]",children:"Apply & reload"})]}),$confirmResetPanelJs,(0,$jsxMod.jsxs)("div",{className:"grid w-full grid-cols-3 gap-2",children:[(0,$jsxMod.jsx)("button",{type:"button",onClick:__akiraExport,className:"akira-btn-md akira-focus akira-px-lbl w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-2 font-pixel uppercase text-[color:var(--base-text-primary)]",children:"Export"}),(0,$jsxMod.jsx)("button",{type:"button","aria-expanded":__akiraImp,onClick:()=>{__akiraImp&&__setAkiraTxt(""),__setAkiraImp(!__akiraImp)},className:"akira-btn-md akira-focus akira-px-lbl w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-2 font-pixel uppercase text-[color:var(--base-text-primary)]",children:"Import"}),(0,$jsxMod.jsx)("button",{type:"button",onClick:__akiraDebug,className:"akira-btn-md akira-focus akira-px-lbl w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-2 font-pixel uppercase text-[color:var(--base-text-primary)]",children:"Debug info"})]}),$importPanelJs]})]})})})})"""

        content = content.replaceRange(footerMatch.range, "${footerMatch.groupValues[1]}$modalJs")

        chunks[targetEntry] = content
        modifiedKeys.add(targetEntry)
        hitsByRule["AkiraPatchesSettings.settingsModal"] = mutableListOf(shortName)
    }

@Suppress("unused")
val w3schoolsPatchesSettingsPatch = rawResourcePatch(
    name = PATCH_NAME,
    description = "Adds a \"W3Schools patches\" menu in Profile -> Settings, matching the app UI, to turn installed runtime patches and sub-options on/off grouped by category, plus Export/Import backup and Debug info.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val startEnabled by booleanOption(
        key = "startEnabled",
        default = true,
        title = "Start with patches enabled",
        description = "Initial state of the master switch on first launch. Set to false to boot with runtime patches disabled until turned on inside Settings.",
    )

    val menuTitle by textOption(
        key = "menuTitle",
        default = "W3Schools patches",
        title = "Menu title",
        description = "Label displayed on the Settings row and modal header (1-32 characters).",
        fallback = "W3Schools patches",
        validator = { isValidMenuTitle(it) },
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val initialMaster = startEnabled ?: true
        val resolvedTitle = menuTitle

        CssWorkspace.ensureAkiraUiStyles(this)
        JsChunkWorkspace.configureRuntime(startEnabled = initialMaster)
        JsChunkWorkspace.registerPostProcessor(PATCH_NAME, w3schoolsSettingsModalPostProcessor(resolvedTitle))
    }
}
