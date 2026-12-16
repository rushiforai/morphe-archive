// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/learning/CopyCodeButtonPatch.kt
package me.toidicakhia.patches.w3schools.learning

import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_LEARNING
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.CssWorkspace
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private val CODE_PANEL_AND_BLOCK_REGEX = Regex(
    """function ($IDENT)\(\{children:($IDENT),label:($IDENT)="CODE",className:($IDENT),bodyClassName:($IDENT)\}\)\{""" +
        """return\(0,($IDENT)\.jsxs\)\("div",\{className:\(0,($IDENT)\.cn\)\("question-code-theme question-code-block ([^"]*)",\4\),""" +
        """children:\[\(0,\6\.jsx\)\("style",\{dangerouslySetInnerHTML:\{__html:($IDENT)\}\}\),""" +
        """\(0,\6\.jsxs\)\("div",\{className:"flex items-center gap-2\.5 bg-\[color:var\(--browser-chrome-bg\)\] px-2\.5 py-1",""" +
        """children:\[\(0,\6\.jsx\)\("div",\{className:"flex-1"\}\),\3&&\(0,\6\.jsx\)\("div",\{className:"rounded-full bg-\[color:var\(--browser-chrome-url-bg\)\] px-2\.5 py-\[2px\]",""" +
        """children:\(0,\6\.jsx\)\("span",\{className:"block truncate font-mono text-\[10px\] leading-4 text-\[color:var\(--browser-chrome-url-text\)\]",children:\3\}\)\}\)\]\}\),""" +
        """\(0,\6\.jsx\)\("div",\{className:\(0,\7\.cn\)\("overflow-auto p-3 font-mono text-sm leading-6 text-\[color:var\(--code-viewer-text\)\]",\5\),children:\2\}\)\]\}\)\}""" +
        """function ($IDENT)\(\{code:($IDENT),label:($IDENT)="CODE",className:($IDENT),pretty:($IDENT)=!0,language:($IDENT),wrap:($IDENT)=!0\}\)\{""" +
        """let ($IDENT)=($IDENT)\(\15\),($IDENT)=\(0,($IDENT)\.useMemo\)\(\(\)=>($IDENT)\(\11,\14,\17\),\[\11,\14,\17\]\);""" +
        """return\(0,\6\.jsx\)\(\1,\{label:\12,className:\13,bodyClassName:"p-0",""",
)

internal val COPY_CODE_BUTTON_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_COPY_CODE_BUTTON,
    title = "Copy code button",
    description = "Add a one-tap Copy pill button to lesson and quiz code blocks",
    category = CATEGORY_LEARNING,
    defaultEnabled = true,
)

internal fun copyCodeButtonRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        COPY_CODE_BUTTON_TOGGLE.key,
        COPY_CODE_BUTTON_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "CopyCodeButton.codePanelAndBlock",
            prefilter = {
                it.contains("QUESTION_CODE_BLOCK_CSS") &&
                    it.contains("question-code-theme question-code-block")
            },
            regex = CODE_PANEL_AND_BLOCK_REGEX,
            transform = { match ->
                val panelFn = match.groupValues[1]
                val childrenArg = match.groupValues[2]
                val classNameArg = match.groupValues[4]
                val bodyClassArg = match.groupValues[5]
                val jsxMod = match.groupValues[6]
                val cnMod = match.groupValues[7]
                val panelClasses = match.groupValues[8]
                val cssVar = match.groupValues[9]
                val blockFn = match.groupValues[10]
                val codeArg = match.groupValues[11]
                val blockLabelArg = match.groupValues[12]
                val blockClassArg = match.groupValues[13]
                val prettyArg = match.groupValues[14]
                val langArg = match.groupValues[15]
                val wrapArg = match.groupValues[16]
                val normLangVar = match.groupValues[17]
                val normLangFn = match.groupValues[18]
                val hlVar = match.groupValues[19]
                val reactMod = match.groupValues[20]
                val hlFn = match.groupValues[21]

                // Rename destructured label param to __lbl so it cannot shadow the module-level React import.
                "function $panelFn({children:$childrenArg,label:__lbl=\"CODE\",className:$classNameArg,bodyClassName:$bodyClassArg,copyText:__cp}){" +
                    "let __ref=(0,$reactMod.useRef)(null),__tmRef=(0,$reactMod.useRef)(null),__lastMsgRef=(0,$reactMod.useRef)(\"\"),__aliveRef=(0,$reactMod.useRef)(!0),[__st,__setSt]=(0,$reactMod.useState)(0),[__ann,__setAnn]=(0,$reactMod.useState)(\"\");" +
                    "(0,$reactMod.useEffect)(()=>{__aliveRef.current=!0;return()=>{__aliveRef.current=!1,clearTimeout(__tmRef.current)}},[]);" +
                    "let __copy=()=>{let __t=\"string\"==typeof __cp?__cp:(__ref.current?.querySelector(\"pre,code\")?.innerText||\"\").trim();if(!__t)return;let __done=(__ok)=>{if(!__aliveRef.current)return;clearTimeout(__tmRef.current);let __msg=__ok?\"Copied\":\"Copy failed\";__msg===__lastMsgRef.current&&(__msg+=\"\\u00A0\");__lastMsgRef.current=__msg,__setSt(__ok?1:2),__setAnn(__msg),__tmRef.current=setTimeout(()=>{__aliveRef.current&&(__setSt(0),__setAnn(\"\"))},1600)};${AkiraRuntime.copyCall("__t")}.then(__ok=>__done(!!__ok),()=>__done(!1))}," +
                    "__vis=1===__st?\"COPIED\":2===__st?\"FAILED\":\"COPY\",__ariaLabel=__vis+(__lbl&&\"CODE\"!==__lbl?\" \"+__lbl:\" code\");" +
                    "return(0,$jsxMod.jsxs)(\"div\",{ref:__ref,className:(0,$cnMod.cn)(\"question-code-theme question-code-block $panelClasses\",$classNameArg)," +
                    "children:[(0,$jsxMod.jsx)(\"style\",{dangerouslySetInnerHTML:{__html:$cssVar}})," +
                    "(0,$jsxMod.jsxs)(\"div\",{className:\"flex items-center gap-2.5 bg-[color:var(--browser-chrome-bg)] px-2.5 py-1\"," +
                    "children:[(0,$jsxMod.jsx)(\"div\",{className:\"flex-1\"})," +
                    "__lbl&&(0,$jsxMod.jsx)(\"div\",{className:\"rounded-full bg-[color:var(--browser-chrome-url-bg)] px-2.5 py-[2px]\"," +
                    "children:(0,$jsxMod.jsx)(\"span\",{className:\"block truncate font-mono text-[10px] leading-4 text-[color:var(--browser-chrome-url-text)]\",children:__lbl})})," +
                    "$enabledCheck&&(0,$jsxMod.jsx)(\"button\",{type:\"button\",onClick:__copy,\"aria-label\":__ariaLabel,\"data-copied\":1===__st?\"\":void 0,\"data-failed\":2===__st?\"\":void 0," +
                    "className:\"akira-target akira-focus akira-px-lbl rounded-full bg-[color:var(--browser-chrome-url-bg)] px-2.5 py-[2px] font-mono text-[color:var(--browser-chrome-url-text)] active:opacity-70\"," +
                    "children:__vis})," +
                    "$enabledCheck&&(0,$jsxMod.jsx)(\"span\",{role:\"status\",\"aria-live\":\"polite\",className:\"akira-sr-only\",children:__ann})]})," +
                    "(0,$jsxMod.jsx)(\"div\",{className:(0,$cnMod.cn)(\"overflow-auto p-3 font-mono text-sm leading-6 text-[color:var(--code-viewer-text)]\",$bodyClassArg),children:$childrenArg})]})}" +
                    "function $blockFn({code:$codeArg,label:$blockLabelArg=\"CODE\",className:$blockClassArg,pretty:$prettyArg=!0,language:$langArg,wrap:$wrapArg=!0}){" +
                    "let $normLangVar=$normLangFn($langArg),$hlVar=(0,$reactMod.useMemo)(()=>$hlFn($codeArg,$prettyArg,$normLangVar),[$codeArg,$prettyArg,$normLangVar]);" +
                    "return(0,$jsxMod.jsx)($panelFn,{label:$blockLabelArg,className:$blockClassArg,bodyClassName:\"p-0\",copyText:$codeArg,"
            },
        ),
    )
}

@Suppress("unused")
val copyCodeButtonPatch = rawResourcePatch(
    name = "Copy code button",
    description = "Adds a one-tap Copy button to lesson and quiz code blocks so snippets copy cleanly on mobile. Can be toggled on/off in Settings -> W3Schools patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_LEARNING)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        CssWorkspace.ensureAkiraUiStyles(this)
        JsChunkWorkspace.registerToggle(COPY_CODE_BUTTON_TOGGLE)
        JsChunkWorkspace.registerRules("Copy code button", copyCodeButtonRules())
    }
}
