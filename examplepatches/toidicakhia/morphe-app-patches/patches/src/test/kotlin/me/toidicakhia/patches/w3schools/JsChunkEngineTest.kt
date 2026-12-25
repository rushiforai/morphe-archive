// patches/src/test/kotlin/me/toidicakhia/patches/w3schools/JsChunkEngineTest.kt
package me.toidicakhia.patches.w3schools

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import java.io.File
import java.nio.file.Files
import kotlin.test.*
import me.toidicakhia.patches.w3schools.curriculum.REMEMBER_LESSON_POSITION_TOGGLE
import me.toidicakhia.patches.w3schools.curriculum.UNLOCK_CURRICULUM_TOGGLE
import me.toidicakhia.patches.w3schools.curriculum.rememberLessonPositionRules
import me.toidicakhia.patches.w3schools.curriculum.unlockCurriculumRules
import me.toidicakhia.patches.w3schools.energy.UNLIMITED_ENERGY_TOGGLE
import me.toidicakhia.patches.w3schools.energy.unlimitedEnergyRules
import me.toidicakhia.patches.w3schools.learning.*
import me.toidicakhia.patches.w3schools.misc.debug.ENABLE_DEV_TOOLS_TOGGLE
import me.toidicakhia.patches.w3schools.misc.debug.enableDeveloperToolsRules
import me.toidicakhia.patches.w3schools.misc.notifications.DISABLE_PUSH_PROMPTS_TOGGLE
import me.toidicakhia.patches.w3schools.misc.notifications.disablePushPromptsRules
import me.toidicakhia.patches.w3schools.misc.privacy.googleTagManagerBlockRules
import me.toidicakhia.patches.w3schools.misc.seasonal.UNLOCK_ADVENT_CALENDAR_TOGGLE
import me.toidicakhia.patches.w3schools.misc.seasonal.unlockAdventCalendarRules
import me.toidicakhia.patches.w3schools.misc.settings.w3schoolsSettingsModalPostProcessor
import me.toidicakhia.patches.w3schools.misc.startup.FAST_STARTUP_TOGGLE
import me.toidicakhia.patches.w3schools.misc.startup.fastStartupRules
import me.toidicakhia.patches.w3schools.misc.theme.*
import me.toidicakhia.patches.w3schools.misc.ui.*
import me.toidicakhia.patches.w3schools.misc.update.BYPASS_FORCED_UPDATES_TOGGLE
import me.toidicakhia.patches.w3schools.misc.update.bypassForcedUpdatesRules
import me.toidicakhia.patches.w3schools.shared.*
import me.toidicakhia.patches.w3schools.shared.Constants.CHUNKS_PREFIX

class JsChunkEngineTest {
    companion object {
        internal fun syntheticChunks(): Map<String, String> = mapOf(
            "${CHUNKS_PREFIX}turbopack-test.js" to
                """(globalThis.TURBOPACK||(globalThis.TURBOPACK=[])).push([void 0,{otherChunks:[]}]);""",
            "${CHUNKS_PREFIX}energy.js" to
                """const U="/competency-api/user-energy";""" +
                """async function a(){return s(n((await (0,i.apiRequest)(u())).userEnergy))}""" +
                """async function b(){try{let e=await (0,i.apiRequest)(`${'$'}{u()}/decrement`,{method:"POST"}),t=s(n(e.userEnergy));return{success:!0,snapshot:t}}catch(e){return{success:!1,snapshot:null}}}""" +
                """function P(){let{isFreeUser:r}=(0,a.useUser)(),{energy:n}=(0,b.useEnergy)({enabled:r&&!l});return r?(0,j.jsx)("div",{children:"Get unlimited energy!"}):null}""" +
                """function TopBar({orientation:m="row"}){let y=(0,rt.useRouter)(),{authStatus:as}=(0,au.useAuthenticator)(e=>[e.authStatus]),{isFreeUser:r,isLoading:k}=(0,us.useUser)(),{energy:e,hasLoaded:o}=(0,en.useEnergy)({enabled:r&&!k}),[S,R]=Rc.useState(null);let T=[{key:"xp",label:"XP",href:"/xp"},{key:"streak",label:"Streak",href:"/streak"},{key:"energy",label:"Energy",href:"/energy",icon:r&&!o?(0,j.jsx)(X,{}):r?(0,j.jsx)(I.EnergyTopBarBatteryIcon,{chargeCount:e.chargeCount}):(0,j.jsx)(I.BatteryIcon,{}),value:r&&!o?(0,j.jsx)("span",{className:"a"}):r?e.currentEnergy:(0,j.jsx)(I.InfinityIcon,{})}];return"column"===m?(0,j.jsx)("div",{className:"flex w-full flex-col gap-1",children:T.map(x=>x.key)}):T}""" +
                """const H=a?b?(0,j.jsxs)(j.Fragment,{children:[(0,j.jsx)("div",{className:"c",children:(0,j.jsx)(I.EnergyTopBarBatteryIcon,{chargeCount:e.chargeCount})}),(0,j.jsx)("p",{className:"p",children:e.currentEnergy})]}):(0,j.jsx)(S,{}):(0,j.jsxs)(j.Fragment,{children:[(0,j.jsx)("div",{className:"c",children:(0,j.jsx)(I.BatteryIcon,{})}),(0,j.jsx)("p",{className:"p",children:(0,j.jsx)(I.InfinityIcon,{})})]});""" +
                """const R=(0,j.jsx)("div",{title:"Energy charges",children:r?e?e.currentEnergy:(0,j.jsx)(I.InfinityIcon,{}):null});""",
            "${CHUNKS_PREFIX}codeblock.js" to
                """const QUESTION_CODE_BLOCK_CSS="";""" +
                """function d({children:e,label:n="CODE",className:a,bodyClassName:r}){return(0,t.jsxs)("div",{className:(0,s.cn)("question-code-theme question-code-block flex w-full",a),children:[(0,t.jsx)("style",{dangerouslySetInnerHTML:{__html:o}}),(0,t.jsxs)("div",{className:"flex items-center gap-2.5 bg-[color:var(--browser-chrome-bg)] px-2.5 py-1",children:[(0,t.jsx)("div",{className:"flex-1"}),n&&(0,t.jsx)("div",{className:"rounded-full bg-[color:var(--browser-chrome-url-bg)] px-2.5 py-[2px]",children:(0,t.jsx)("span",{className:"block truncate font-mono text-[10px] leading-4 text-[color:var(--browser-chrome-url-text)]",children:n})})]}),(0,t.jsx)("div",{className:(0,s.cn)("overflow-auto p-3 font-mono text-sm leading-6 text-[color:var(--code-viewer-text)]",r),children:e})]})}""" +
                """function g({code:e,label:a="CODE",className:r,pretty:i=!0,language:s,wrap:o=!0}){let g=l(s),u=(0,n.useMemo)(()=>c(e,i,g),[e,i,g]);return(0,t.jsx)(d,{label:a,className:r,bodyClassName:"p-0",children:u})}""",
            "${CHUNKS_PREFIX}quiz.js" to
                """function eT({state:e="disabled",label:t,onClick:i,onLearnWhy:r,showLearnWhy:n=!0,onShowAnswer:O,onSkipTask:s,canSkipTask:a=!1,isSubmitting:o=!1,isAnswerRevealed:l=!1,onToggleCode:c,isCodeShown:h=!1}){return(0,f.jsxs)("div",{children:[("correct"===e||"wrong"===e)&&(0,f.jsx)("p",{children:"Wrong Answer"}),"wrong"===e&&O&&(0,f.jsx)("button",{type:"button",onClick:O,children:"Show answer"})]})}""" +
                """function Player(){let e$=(e,t,i=[])=>{g(e?t:null),P(e?i:[]),w([]),_([]),W(null),U(e)};""" +
                """return(0,f.jsx)(eT,{state:tO,label:F?.label??void 0,onClick:()=>{"next"===tO?F?.label?F.next():e7():j?eJ?e7():e0():(()=>{})()},onLearnWhy:()=>B(!0),showLearnWhy:!!e9,onShowAnswer:"fill-in-blank"===ef.type&&0===ef.options.length?()=>{if("fill-in-blank"!==ef.type)return;if(A){_(N.current),E(!1);return}let e=iI(ef);N.current=Z,_(e),E(!0)}:void 0,isAnswerRevealed:A})}""" +
                """function Qi({h,r,d,b,u,p,s,g,A,X,J,q,U,I,L,k,Z,$,G,N,H,D,e}){return(0,f.jsxs)("div",{children:[(0,f.jsx)("div",{children:(0,f.jsx)("div",{children:h?(0,f.jsxs)(f.Fragment,{children:[(0,f.jsx)(Qe,{task:h,activitySelector:r.selector,answer:d,onAnswerChange:b,status:u,hasSubmitted:p||s,disabled:g||s,onRetryBeforeChange:()=>{A(!1),X()},showHelp:J,isHelpLoading:q,onHelp:()=>void U()})]}):null})}),(0,f.jsx)(eY.FixedFooter,{zIndex:20,noBorder:!0,children:(0,f.jsx)("div",{className:"flex w-full flex-col items-center bg-background",children:(0,f.jsx)(eT,{state:I,onClick:()=>{if(!g){if("SUCCEEDED"===u||"SKIPPED"===u||s)return void L();if("FAILED"===u){A(!1),X();return}k()}},onLearnWhy:()=>A(!0),onSkipTask:()=>void Z(),canSkipTask:$,isSubmitting:g})})}),(0,f.jsx)(e_.ExplanationDrawer,{isOpen:G,onClose:()=>A(!1),type:"SUCCEEDED"===u||s?"correct":"wrong",explanation:N,correctedCode:h?.taskType==="refactor_code"?h.suggestedSolution:void 0,correctedCodeLanguage:H,xpGained:"SUCCEEDED"===u&&"practice"!==e.mode?D:void 0})]})}""",
            "${CHUNKS_PREFIX}curriculum.js" to
                """// resolveCurriculumAvailability UNLOCK ALL ACTIVITIES""" + "\n" +
                """function f(e,t,r){let n=Math.max(0,Math.floor(t));if(!r)return{sequentialBoundaryIndex:n,bonusUnlockedIndex:null,isLocked:()=>!1,isAccessible:()=>!0};return null}""" +
                """const C=[(0,j.jsx)(B,{percent:p}),u&&(0,j.jsx)(U,{})];""",
            "${CHUNKS_PREFIX}update.js" to
                """// W3SAppUpdateProvider prepareChapterReview syncReminders cancelLocalNotifications""" + "\n" +
                """const g=!u.bypass&&c.Capacitor.isNativePlatform()&&s?.currentBuild&&o.versionConfig?.minimumClientBuild;""" +
                """async function q(e,t){if((0,m.isNativeReviewAvailable)()&&!d)try{let r=await z(e)}catch{}}""" +
                """let P=[h.HAPTICS_ENABLED_PREFIX];async function out(){await (0,a.signOut)();localStorage.clear()}""" +
                """async function U(){if(!r.Capacitor.isNativePlatform())return;let{userId:g}=h;if(!g)return void await K();}""",
            "${CHUNKS_PREFIX}advent.js" to
                """// isAdventVisible getAdventDecemberDay ADVENT_DAYS""" + "\n" +
                """let n="w3s-advent-dev-date";function r(){if("dev"!==(0,t.getEnv)())return null;try{let e=window.localStorage.getItem(n);return e}catch{return null}}""" +
                """function o(e){return 2026!==e.getFullYear()||11!==e.getMonth()?null:e.getDate()}""" +
                """function doors(e,t){return Array.from({length:24},(a,s)=>{var n,l;return{day:s+1,state:(n=s+1,l=e.has(s+1),n>t?"locked":l?"open":n===t?"today":"frozen")}})}""" +
                """function AdventTour({userId:e,ready:t}){(0,r.useEffect)(()=>{if(!t||!e)return void o(!1);let a=!1;return(async()=>{try{let n=await l.storage.getItem(f(e))}catch{}})()},[e,t]);}""",
            "${CHUNKS_PREFIX}tours.js" to
                """function Tour({userId:e,ready:t}){(0,r.useEffect)(()=>{if(!t||!e)return void o(null);let r=!1;return(async()=>{try{let a=l.storage.getItem(`${'$'}{s.HOME_TOUR_SEEN_PREFIX}${'$'}{e}`)}catch{}})()},[e,t]);""" +
                """(async()=>{let e=`${'$'}{s.CHEST_DIALOG_SEEN_PREFIX}${'$'}{y}-${'$'}{i}`,r=`${'$'}{s.WELCOME_CHEST_SEEN_PREFIX}${'$'}{y}-${'$'}{o}`;return e+r})()}""",
            "${CHUNKS_PREFIX}signin.js" to
                """function clean(){Object.keys(localStorage).filter(e=>e.startsWith(h.HAPTICS_ENABLED_PREFIX));localStorage.clear()}""",
            "${CHUNKS_PREFIX}prompts.js" to
                """// StreakDayCounter freezeAvailable""" + "\n" +
                """const S=[0,!u&&!v?null:(0,j.jsx)(C,{freezesAvailable:s.freezeAvailable}),r&&(0,j.jsx)("button",{type:"button",onClick:o,className:"btn",children:"Go unlimited"}),(0,j.jsx)("button",{type:"button",onClick:h,className:"btn2",children:"Unlock quests"})];""" +
                """async function duel(e){if(!await u.storage.getItem(h.STORAGE_KEYS.duelIntroSeen)){A(e),y("battle");return}v.findRival(e);""" +
                """u.storage.getItem(h.STORAGE_KEYS.duelMusicMuted).then(e=>em("true"===e),()=>em(!1))}""",
            "${CHUNKS_PREFIX}config.js" to
                """// isDebugToolsEnv""" + "\n" +
                """function isDebugToolsEnv(e){return"develop"===e||"staging"===e}""" +
                """async function load(){(0,l.w3sConsoleInfo)("Fetching initial W3SConfig");let e=await base();(0,l.w3sConsoleInfo)("Loading W3SConfig from API");let t=await api(e);if(t)return(0,l.w3sConsoleInfo)("Loaded W3SConfig from API"),t;let r=await cache();return r?((0,l.w3sConsoleInfo)("Using cached config due to API failure"),r):((0,l.w3sConsoleWarn)("Using base config as fallback"),e)}""",
            "${CHUNKS_PREFIX}push.js" to
                """function Push(){(0,r.useEffect)(()=>{if(!a||!c.Capacitor.isNativePlatform()||d)return;let e=!1;return(async()=>{(0,l.w3sConsoleLog)("Requesting push notification permissions")})()},[])}""",
            "${CHUNKS_PREFIX}nav.js" to
                """// StatusBar""" + "\n" +
                """function u(e){a={dark:e,color:e?"#2c2c2c":"#ffffff"},d()}""" +
                """function Bar(){return(0,t.jsxs)("nav",{role:"tablist",children:[(0,t.jsx)(d,{href:"/home",icon:"home",label:"Home / Learning path"}),a?(0,t.jsx)(d,{href:"/duel",icon:"clash",label:"Code Clash"}):(0,t.jsx)(d,{href:"/weekly-quests",icon:"quests",label:"Weekly quests"}),n?(0,t.jsx)(d,{href:"/advent",icon:"advent",label:"Advent calendar",showDot:i}):null,e||r?null:(0,t.jsx)(d,{href:"/league",icon:"leaderboard",label:"Leaderboard",alsoSelectedOn:a?["/weekly-quests"]:void 0}),(0,t.jsx)(d,{href:"/profile",icon:"profile",label:"Profile"})]})}""" +
                """function Root(){let tz=function(){if(!a.Capacitor.isNativePlatform()||"ios"!==a.Capacitor.getPlatform())return()=>{};let e=async()=>{try{let{value:e}=await d.getPreferred();await d.set({value:Math.min(e,1.2)})}catch(e){console.warn("[TextZoom] failed to apply cap",e)}};e();let t=()=>{"visible"===document.visibilityState&&e()};return document.addEventListener("visibilitychange",t),()=>{document.removeEventListener("visibilitychange",t)}}();""" +
                """e.current||(e.current=!0,g.default.initialize({gtmId:"dev"===(0,c.getEnv)()?"GTM-NRVTS9TF":"GTM-KTCFC3S"}));""" +
                """return[(0,t.jsx)(H,{href:"/home",icon:(0,t.jsx)(y.HomeTabIcon,{}),label:"Adventure"}),i?(0,t.jsx)(H,{href:"/duel",icon:(0,t.jsx)(j.ClashTabIcon,{}),label:"Code Clash"}):null,o||n?null:(0,t.jsx)(H,{href:"/league",icon:(0,t.jsx)(N.LeaderboardTabIcon,{}),label:"League"}),(0,t.jsx)(H,{href:"/weekly-quests",icon:(0,t.jsx)(b.QuestsTabIcon,{}),label:"Weekly Quests"}),s?(0,t.jsx)(H,{href:"/advent",icon:(0,t.jsx)(A.AdventTabIcon,{}),label:"Advent",showDot:m}):null,(0,t.jsx)(H,{href:(0,x.getPathfinderExamsUrl)(),icon:(0,t.jsx)(L,{}),label:"Certificates"})]}""",
            "${CHUNKS_PREFIX}map.js" to
                """// LAST_VISITED_LESSON_PREFIX "w3s-map-debug" """ + "\n" +
                """const M={debugMap:"true"===n,isReturningFromCurriculum:f,sceneBridge:{autoMoveToLesson:t=>this.autoMoveToLesson(t),snapLynxToLesson:t=>this.snapLynxToLesson(t)},onLessonStartRequest:({lessonIndex:e})=>{tt.current?.autoMoveToLesson(e),U(e),ej.current||ea(eN.current,eR.current,e)},onDemoChestRequest:({lessonIndex:e,anchor:t})=>{tt.current?.autoMoveToLesson(e),U(null),G({lessonIndex:e,gateType:t.hasCheckpoint?"checkpoint":"milestone"}),ej.current||ea(eN.current,eR.current,e)},onSceneReady:async(e)=>{if(!ej.current&&!eE.current){let r=await en(eN.current,eR.current),n=e.getLessonCount();e.snapLynxToLesson(r)}}};""",
            "${CHUNKS_PREFIX}completed.js" to
                """function D(){let tt=async t=>{r.push(t)},te=async()=>{if(W)return;if(null===G)return void r.push(I??"/home");if(S)return;await o.storage.setItem(w.STORAGE_KEYS.returningFromCurriculumAutoWalk,"true");let t=await A();await tt(t?"/home":"/curriculum/league-welcome")};return(0,h.useEffect)(()=>{let t=0,e=0,i=-1,f=l=>{e||(e=l);let r=Math.min((l-e)/800,1);P(Math.round(100*(1-Math.pow(1-r,3))));r<1?t=requestAnimationFrame(f):((0,E.heavyHaptic)(),$(!0))};return t=requestAnimationFrame(f),()=>cancelAnimationFrame(t)},[]),(0,h.useEffect)(()=>{if(!Y||Z<=0||Q.current)return;Q.current=!0;let t=0,e=-1,i=f=>{t||(t=f);let l=Math.min((f-t)/800,1);X(Math.round((1-Math.pow(1-l,3))*Z));l<1?V.current=requestAnimationFrame(i):((0,E.heavyHaptic)(),z(!0))};V.current=requestAnimationFrame(i)},[Y,Z]),(0,e.jsx)("button",{onClick:te,children:"Collect XP"})}""",
            "${CHUNKS_PREFIX}dialogue.js" to
                """// TypewriterDialog""" + "\n" +
                """function dlg(l){return hook(l,{speedMs:c,startDelayMs:d,enabled:o&&s,punctuationPauseMs:u})}""",
            "${CHUNKS_PREFIX}starttab.js" to
                """function bootRoute(c,e,f,t){return(0,c.fetchAuthSession)().then(s=>{t||(s.tokens?.accessToken?e.replace("/home"):f(!1))})}""",
            "${CHUNKS_PREFIX}settings.js" to
                """function Sw({checked:e=!1,onCheckedChange:t}){return null}""" +
                """function K({onOpenModal:e}){let t=(0,a.useRouter)(),{themePreference:n,setTheme:r}=(0,b.useTheme)(),{stage:o}=(0,c.useW3SConfig)(),i=(0,d.isDebugToolsEnv)(o),[u,s]=(0,R.useState)({}),[p,l]=(0,R.useState)(null),m=C.Capacitor.isNativePlatform(),h=(0,R.useSyncExternalStore)(H.subscribeHaptics,H.getHapticsEnabled,H.getHapticsEnabled);""" +
                """return(0,j.jsxs)("div",{children:[(0,j.jsxs)("button",{type:"button",onClick:()=>{(0,B.redirectWebToPathfinderBilling)()||t.push("/billing/")},className:cls,style:st,children:[(0,j.jsx)("span",{className:tcls,children:"Billing"}),(0,j.jsx)(I.ChevronRightIcon,{})]}),(0,j.jsx)("div",{className:"w-full pt-2",children:(0,j.jsx)(V,{className:"text-center text-[color:var(--profile-settings-helper-text)]"})}),(0,j.jsx)(M.FullPageModal,{})]})}""",
            "${CHUNKS_PREFIX}duel.js" to
                """let eD=(0,l.memo)(function({question:e,picked:t,answered:l,busy:s,onPick:r}){let n=e=>l?e===l.correctIndex?"correct":e===l.picked?"wrong":"default":t===e?"selected":"default",o=!!l||s,i=e.language?.toUpperCase(),c=l?l.correctIndex:t,d=!1,m="drag-drop"===e.type&&null!==c?e.code?.replace("___",e.options?.[c]??"___"):e.code;return(0,a.jsxs)("div",{className:"clash-question-in flex flex-col gap-6",children:[(0,a.jsx)("div",{className:"border-2 border-[color:var(--clash-line)] p-1.5",children:(0,a.jsx)("h2",{className:"px-4 py-3 font-mono text-sm leading-5 text-[color:var(--clash-text)]",children:e.prompt})}),"locate-error-line"===e.type&&e.code?(0,a.jsx)(eL,{code:e.code,language:e.language,stateOf:n,disabled:o,onPick:r}):(0,a.jsxs)(a.Fragment,{children:[m&&e.language&&(0,a.jsx)(eI.QuestionCodeBlock,{code:m,language:e.language,label:i,pretty:!1}),m&&!e.language&&(0,a.jsx)("p",{className:"font-mono text-sm leading-6",children:m}),(0,a.jsx)("div",{className:(0,x.cn)("pb-1",d?"grid grid-cols-2 gap-3":"space-y-3"),children:e.options?.map((t,l)=>(0,a.jsx)(ek.OptionCard,{state:n(l),disabled:o,onClick:()=>r(l),children:t},l))})]})]})});""" +
                """function e$({t,n,o,d,p,w,I,E,v,j,A}){return(0,a.jsxs)("div",{className:"flex h-full flex-col",children:[(0,a.jsxs)("main",{children:[t?(0,a.jsx)(eD,{question:t,picked:n,answered:o,busy:d,onPick:p}):(0,a.jsx)("p",{className:"font-mono text-sm text-[color:var(--clash-label)]",children:"Loading question…"}),(0,a.jsx)("p",{className:"sr-only","aria-live":"polite",children:o?o.correct?`Correct, plus ${'$'}{o.xp} XP`:w?"Time's up":"Not quite":""})]}),I&&o&&(0,a.jsxs)("footer",{className:"clash-fade-in shrink-0 border-t-2 border-[color:var(--clash-line)] bg-[color:var(--clash-bg)] pb-[var(--safe-area-bottom-full)] pt-3",children:[(0,a.jsx)(eN.ExplanationDrawer,{isOpen:A,onClose:()=>E(!1),type:"wrong",explanation:o.explanation})]})]})}""" +
                """async function ei(t){B(!0);try{let a=await e.submitAnswer(C.matchId,z,A.qId,t);a.correct?(0,W.successHaptic)():(0,W.errorHaptic)(),$(e=>{let l=[...e];return l[z]={...a,qIndex:z,picked:t},l}),B(!1)}catch(e){es(e,"Couldn't send your answer")}}""",
        )

        internal fun allProductionRules(): List<ChunkRule> = unlimitedEnergyRules() +
            unlockCurriculumRules() +
            copyCodeButtonRules() +
            quizStudyHelperRules() +
            bypassForcedUpdatesRules() +
            googleTagManagerBlockRules() +
            hideUpgradePromptsRules() +
            skipOnboardingToursRules() +
            unlockAdventCalendarRules() +
            enableDeveloperToolsRules() +
            fastStartupRules() +
            disablePushPromptsRules() +
            amoledStatusBarRules() +
            instantDialogueRules() +
            customizeNavigationBarRules() +
            muteDuelMusicRules() +
            rememberLessonPositionRules() +
            skipCompletionScreensRules() +
            customTextSizeRules() +
            defaultStartTabRules() +
            cleanTopBarRules() +
            reduceMotionRules() +
            JsChunkEngine.preservedStorageKeyRules(
                setOf(
                    AkiraRuntime.STORAGE_KEY,
                    DUEL_MUSIC_STORAGE_KEY,
                    DUEL_CACHE_STORAGE_KEY,
                ),
            )

        internal fun allProductionToggles(): List<AkiraToggleSpec> = listOf(UNLIMITED_ENERGY_TOGGLE,
            UNLOCK_CURRICULUM_TOGGLE, REMEMBER_LESSON_POSITION_TOGGLE, COPY_CODE_BUTTON_TOGGLE,
            QUIZ_STUDY_HELPER_TOGGLE, SKIP_COMPLETION_SCREENS_TOGGLE, BYPASS_FORCED_UPDATES_TOGGLE,
            HIDE_UPGRADE_PROMPTS_TOGGLE, SKIP_ONBOARDING_TOURS_TOGGLE, UNLOCK_ADVENT_CALENDAR_TOGGLE,
            ENABLE_DEV_TOOLS_TOGGLE, FAST_STARTUP_TOGGLE, DISABLE_PUSH_PROMPTS_TOGGLE, AMOLED_DARK_THEME_TOGGLE,
            ENABLE_PINCH_ZOOM_TOGGLE, CUSTOM_TEXT_SIZE_TOGGLE, CUSTOM_FONT_TOGGLE, DEFAULT_START_TAB_TOGGLE,
            CLEAN_TOP_BAR_TOGGLE, INSTANT_DIALOGUE_TOGGLE, FOCUS_NAVIGATION_TOGGLE, MUTE_DUEL_MUSIC_TOGGLE,
            REDUCE_MOTION_TOGGLE, CODE_THEME_TOGGLE)

        internal fun fullBootstrapScript(startEnabled: Boolean = true): String = AkiraRuntime.bootstrapScript(
            startEnabled = startEnabled,
            snippets = listOf(
                AMOLED_BOOTSTRAP_SNIPPET,
                pinchZoomBootstrapSnippet("5"),
                REDUCE_MOTION_BOOTSTRAP_SNIPPET,
                customFontBootstrapSnippet(),
                codeThemeBootstrapSnippet(),
                quizStudyHelperBootstrapSnippet(),
            ),
        )

        internal fun applyAllProductionRules(): ChunkTransformReport = JsChunkEngine.apply(
            chunks = syntheticChunks(),
            rules = allProductionRules(),
            registeredToggles = allProductionToggles(),
            runtimeBootstrap = fullBootstrapScript(startEnabled = true),
            postProcessors = listOf(
                TaggedPostProcessor("W3Schools patches menu", w3schoolsSettingsModalPostProcessor("W3Schools patches")),
            ),
        )
    }

    @Test
    fun `all production JS rules and settings modal execute in one pass and produce valid JS`() {
        val report = applyAllProductionRules()

        assertEquals(19, report.modifiedChunks.size)
        assertTrue(report.hitsByRule.values.all { it.isNotEmpty() })

        val settingsOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}settings.js")
        assertTrue(settingsOut.contains("useSyncExternalStore)(__akiraRt.sub,__akiraRt.snap,__akiraRt.snap)"))
        assertTrue(settingsOut.contains("__akiraFbRef"))
        assertTrue(settingsOut.contains("__akiraOpenRef"))
        assertTrue(settingsOut.contains("snap:()=>__akiraFbRef.current.e"))
        assertTrue(settingsOut.contains("""globalThis.__w3sAkira?.cp"""))
        assertFalse(settingsOut.contains("""createElement("textarea")"""))
        assertFalse(settingsOut.contains("__fb="))
        assertTrue(settingsOut.contains(""""__proto__"===__k||"constructor"===__k||"prototype"===__k"""))
        assertTrue(settingsOut.contains("Object.prototype.hasOwnProperty.call(__spec,__k)"))
        assertTrue(settingsOut.contains("akira-focus"))
        assertFalse(settingsOut.contains("outline-none"))
        assertTrue(settingsOut.contains(""""aria-label":"Settings JSON to import""""))
        assertTrue(settingsOut.contains("spellCheck:!1"))
        assertTrue(settingsOut.contains("""autoComplete:"off""""))
        assertTrue(settingsOut.contains("""autoCapitalize:"none",autoCorrect:"off""""))
        assertTrue(settingsOut.contains("""enterKeyHint:"search""""))
        assertTrue(settingsOut.contains("""role:"group","aria-label":"Filter by category""""))
        assertTrue(settingsOut.contains(""""aria-expanded":__akiraConfirmReset"""))
        assertTrue(settingsOut.contains("akira-sublist"))
        assertTrue(settingsOut.contains("akira-helper"))
        assertFalse(settingsOut.contains("-webkit-overflow-scrolling"))
        assertFalse(settingsOut.contains("leading-[19.6px]"))
        assertFalse(settingsOut.contains("border-l-2"))
        assertTrue(settingsOut.contains("akira-resize-y"))
        assertFalse(settingsOut.contains("resize-none"))
        assertTrue(settingsOut.contains("""(0,j.jsx)("h3","""))
        assertTrue(settingsOut.contains("""role:"group","aria-label":__s.title"""))
        assertTrue(settingsOut.contains(""""aria-pressed":__act"""))
        assertTrue(settingsOut.contains(""""aria-expanded":__akiraImp"""))
        assertTrue(settingsOut.contains(""""aria-label":"Clear search""""))
        assertTrue(settingsOut.contains("akira-btn-md"))
        assertTrue(settingsOut.contains("akira-btn-sm"))
        assertTrue(settingsOut.contains("akira-btn-lg"))
        assertTrue(settingsOut.contains("akira-input-min"))
        assertTrue(settingsOut.contains("akira-target"))
        assertTrue(settingsOut.contains("akira-px-lbl"))
        assertTrue(settingsOut.contains("""cat:"Learning""""))
        assertTrue(settingsOut.contains("""cat:"Interface""""))
        assertTrue(settingsOut.contains("""cat:"System""""))
        assertTrue(settingsOut.contains("onClick:__akiraReset"))
        assertTrue(settingsOut.contains("onClick:__akiraDoReset"))
        assertTrue(settingsOut.contains("onClick:__akiraExport"))
        assertTrue(settingsOut.contains("onClick:__akiraDebug"))
        assertTrue(settingsOut.contains("onClick:__akiraDoImp"))
        assertTrue(settingsOut.contains("onClose:__akiraClose"))
        assertTrue(settingsOut.contains("Object.create(null)"))
        assertTrue(settingsOut.contains("""key:"codeTheme.palette""""))
        assertTrue(settingsOut.contains("""key:"codeTheme.fontSize""""))
        assertTrue(settingsOut.contains("""key:"reduceMotion.instantMapSnap""""))
        assertTrue(settingsOut.contains("""key:"skipOnboardingTours.skipLeagueWelcome""""))
        assertTrue(settingsOut.contains("""key:"enableDevTools.mapDebug""""))
        assertTrue(settingsOut.contains("__akiraQ"))
        assertTrue(settingsOut.contains("__akiraCat"))
        assertTrue(settingsOut.contains("__akiraConfirmReset"))
        assertTrue(settingsOut.contains("__akiraNeedsReload"))
        assertTrue(settingsOut.contains("""children:"Clear filters""""))
        assertTrue(settingsOut.contains("""children:"Confirm reset""""))
        assertTrue(settingsOut.contains("""children:"Applied live.""""))
        assertTrue(settingsOut.contains("""children:__p.reload?"RELOAD":"LIVE""""))
        assertTrue(settingsOut.contains("""key:"amoledDarkTheme.palette""""))
        assertTrue(settingsOut.contains("""key:"customFont.ui""""))
        assertTrue(settingsOut.contains("""key:"customFont.code""""))
        assertTrue(settingsOut.contains("""key:"defaultStartTab.route""""))
        assertTrue(settingsOut.contains("""key:"cleanTopBar.hideXp""""))
        assertTrue(settingsOut.contains("""key:"cleanTopBar.hideStreak""""))
        assertTrue(settingsOut.contains("""key:"cleanTopBar.hideEnergy""""))
        assertTrue(settingsOut.contains("""key:"focusNav.clash""""))
        assertTrue(settingsOut.contains("""key:"enablePinchZoom.maxScale""""))
        assertTrue(settingsOut.contains("""children:"Billing""""))
        assertTrue(settingsOut.contains("""children:"W3Schools patches""""))
        assertTrue(settingsOut.contains("""bundle:"morphe-app-patches""""))

        val navOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}nav.js")
        assertFalse(navOut.contains("GTM-KTCFC3S"))
        assertTrue(navOut.contains("""amoled:"#000000""""))
        assertTrue(navOut.contains("""midnight:"#0b1120""""))
        assertTrue(navOut.contains("""nord:"#2e3440""""))
        assertTrue(navOut.contains("""catppuccin:"#1e1e2e""""))
        assertTrue(navOut.contains("""gruvbox:"#1d2021""""))
        assertTrue(navOut.contains("amoledDarkTheme.palette"))
        assertTrue(navOut.contains("__w3sAkira.sub"))
        assertTrue(navOut.contains("focusNavigation"))
        assertTrue(navOut.contains("focusNav.clash"))
        assertTrue(navOut.contains("focusNav.league"))
        assertTrue(navOut.contains("focusNav.certs"))
        assertTrue(navOut.contains("customTextSize.scale"))

        val energyOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}energy.js")
        assertTrue(energyOut.contains("unlimitedEnergy"))
        assertTrue(energyOut.contains("cleanTopBar"))
        assertTrue(energyOut.contains("cleanTopBar.hideStreak"))
        assertTrue(energyOut.contains("useSyncExternalStore"))
        assertTrue(energyOut.contains(".filter(__i=>!"))

        val startTabOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}starttab.js")
        assertTrue(startTabOut.contains("defaultStartTab"))
        assertTrue(startTabOut.contains("defaultStartTab.route"))
        assertTrue(
            startTabOut.contains(
                """["/home", "/duel", "/daily-quests", "/league", "/profile", "/advent"].includes(__r)""",
            ),
        )

        val mapOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}map.js")
        assertTrue(mapOut.contains("rememberLessonPosition"))
        assertTrue(mapOut.contains("reduceMotion.instantMapSnap"))
        assertTrue(mapOut.contains("this.snapLynxToLesson(t)"))
        assertTrue(mapOut.contains("enableDevTools.mapDebug"))

        val completedOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}completed.js")
        assertTrue(completedOut.contains("__akiraAuto"))
        assertTrue(completedOut.contains("skipCompletionScreens"))
        assertTrue(completedOut.contains("skipOnboardingTours.skipLeagueWelcome"))

        val dialogueOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}dialogue.js")
        assertTrue(dialogueOut.contains("instantDialogue"))

        val promptsOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}prompts.js")
        assertTrue(promptsOut.contains("muteDuelMusic"))

        val updateOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}update.js")
        assertTrue(updateOut.contains(""""w3s-akira-patches","w3s-duel-music-muted""""))
        assertTrue(updateOut.contains(""""w3s-akira-duel-cache""""))
        assertTrue(updateOut.contains("disablePushPrompts"))

        val codeblockOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}codeblock.js")
        assertTrue(codeblockOut.contains("""globalThis.__w3sAkira?.cp"""))
        assertFalse(codeblockOut.contains("""createElement("textarea")"""))
        assertFalse(codeblockOut.contains("__fb="))
        assertTrue(codeblockOut.contains("clearTimeout(__tmRef.current)"))
        assertTrue(codeblockOut.contains(""""data-copied":1===__st?"":void 0"""))
        assertTrue(codeblockOut.contains(""""data-failed":2===__st?"":void 0"""))
        assertTrue(codeblockOut.contains("""1===__st?"COPIED":2===__st?"FAILED":"COPY""""))
        assertTrue(
            codeblockOut.contains("""role:"status","aria-live":"polite",className:"akira-sr-only",children:__ann"""),
        )
        assertTrue(codeblockOut.contains("akira-target akira-focus akira-px-lbl"))
        assertTrue(codeblockOut.contains("""__vis+(__lbl&&"CODE"!==__lbl?" "+__lbl:" code")"""))

        val quizOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}quiz.js")
        assertTrue(report.hitsByRule.getValue("QuizStudyHelper.activityPlayerAutofill").isNotEmpty())
        assertTrue(
            quizOut.contains(
                """(0,f.jsx)("span",{className:"font-mono text-sm font-normal leading-5 text-[color:var(--base-text-muted)]",children:"Fill answer"}""",
            ),
        )
        assertTrue(
            quizOut.contains(
                """(0,f.jsx)("span",{className:"font-mono text-sm font-normal leading-5 text-[color:var(--base-text-muted)]",children:"Learn why"}""",
            ),
        )
        assertFalse(
            quizOut.contains(
                """(0,f.jsx)("p",{className:"font-mono text-sm font-normal leading-5 text-[color:var(--base-text-muted)]",children:"Fill answer"}""",
            ),
        )
        assertFalse(
            quizOut.contains(
                """(0,f.jsx)("p",{className:"font-mono text-sm font-normal leading-5 text-[color:var(--base-text-muted)]",children:"Learn why"}""",
            ),
        )
        assertTrue(quizOut.contains("akira-target akira-focus"))
        assertTrue(quizOut.contains("actAns"))
        assertTrue(quizOut.contains("showLearnWhy:"))

        val duelOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}duel.js")
        assertTrue(report.hitsByRule.getValue("QuizStudyHelper.duelRecordAnswer").contains("duel.js"))
        assertTrue(report.hitsByRule.getValue("QuizStudyHelper.duelHighlightKnown").contains("duel.js"))
        assertTrue(report.hitsByRule.getValue("QuizStudyHelper.duelFillKnownBar").contains("duel.js"))
        assertTrue(duelOut.contains("Fill known answer"))
        assertTrue(duelOut.contains("duel?.set"))
        assertTrue(duelOut.contains("duel?.get"))
        assertTrue(duelOut.contains("akira-target akira-focus"))

        val signinOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}signin.js")
        assertTrue(signinOut.contains("""==="w3s-akira-patches""""))
        assertTrue(signinOut.contains("""==="w3s-duel-music-muted""""))
        assertTrue(signinOut.contains("""==="w3s-akira-duel-cache""""))

        assertEquals(listOf("tours.js"), report.hitsByRule.getValue("SkipOnboardingTours.homeTour"))
        assertEquals(listOf("advent.js"), report.hitsByRule.getValue("SkipOnboardingTours.adventTour"))
        assertTrue(report.modifiedChunks.getValue("${CHUNKS_PREFIX}advent.js").contains("skipOnboardingTours"))

        verifySyntaxWithNodeIfAvailable(report.modifiedChunks)
    }

    @Test
    fun `UnlimitedEnergy and CleanTopBar compose identically in both rule orders`() {
        val topBarChunk = mapOf("${CHUNKS_PREFIX}energy.js" to syntheticChunks().getValue("${CHUNKS_PREFIX}energy.js"))
        val orderA = JsChunkEngine.apply(
            chunks = topBarChunk,
            rules = unlimitedEnergyRules() + cleanTopBarRules(),
        )
        val orderB = JsChunkEngine.apply(
            chunks = topBarChunk,
            rules = cleanTopBarRules() + unlimitedEnergyRules(),
        )
        val outA = orderA.modifiedChunks.getValue("${CHUNKS_PREFIX}energy.js")
        val outB = orderB.modifiedChunks.getValue("${CHUNKS_PREFIX}energy.js")
        assertEquals(outA, outB, "UnlimitedEnergy and CleanTopBar must compose identically regardless of order")
        assertTrue(orderA.hitsByRule.getValue("UnlimitedEnergy.topBarEnergy").isNotEmpty())
        assertTrue(orderA.hitsByRule.getValue("CleanTopBar.subscribeLive").isNotEmpty())
        assertTrue(orderA.hitsByRule.getValue("CleanTopBar.filterStats").isNotEmpty())
        assertTrue(orderB.hitsByRule.getValue("UnlimitedEnergy.topBarEnergy").isNotEmpty())
        assertTrue(orderB.hitsByRule.getValue("CleanTopBar.subscribeLive").isNotEmpty())
        assertTrue(orderB.hitsByRule.getValue("CleanTopBar.filterStats").isNotEmpty())
    }

    @Test
    fun `SkipCompletionScreens and SkipOnboardingTours compose identically in both rule orders`() {
        val completedChunk =
            mapOf("${CHUNKS_PREFIX}completed.js" to syntheticChunks().getValue("${CHUNKS_PREFIX}completed.js"))
        val leagueRule = skipOnboardingToursRules().filter { it.id == "SkipOnboardingTours.leagueWelcomeRedirect" }
        val orderA = JsChunkEngine.apply(chunks = completedChunk, rules = skipCompletionScreensRules() + leagueRule)
        val orderB = JsChunkEngine.apply(chunks = completedChunk, rules = leagueRule + skipCompletionScreensRules())
        assertEquals(
            orderA.modifiedChunks.getValue("${CHUNKS_PREFIX}completed.js"),
            orderB.modifiedChunks.getValue("${CHUNKS_PREFIX}completed.js"),
        )
    }

    @Test
    fun `QuizStudyHelper, HideUpgradePrompts, MuteDuelMusic, and SkipOnboardingTours compose identically on the duel chunk`() {
        val combinedDuelChunk = mapOf(
            "${CHUNKS_PREFIX}duel_combined.js" to (
                syntheticChunks().getValue("${CHUNKS_PREFIX}duel.js") +
                    "\n" +
                    syntheticChunks().getValue("${CHUNKS_PREFIX}prompts.js")
                ),
        )
        val duelHelperRules = quizStudyHelperRules().filter { it.id.startsWith("QuizStudyHelper.duel") }
        val otherDuelRules =
            hideUpgradePromptsRules().filter { it.id == "HideUpgradePrompts.duelGoUnlimited" } +
                muteDuelMusicRules() +
                skipOnboardingToursRules().filter { it.id == "SkipOnboardingTours.duelIntroModal" }

        assertEquals(3, duelHelperRules.size)
        val orderA = JsChunkEngine.apply(chunks = combinedDuelChunk, rules = duelHelperRules + otherDuelRules)
        val orderB = JsChunkEngine.apply(
            chunks = combinedDuelChunk,
            rules =
            otherDuelRules.reversed() + duelHelperRules.reversed(),
        )
        val outA = orderA.modifiedChunks.getValue("${CHUNKS_PREFIX}duel_combined.js")
        val outB = orderB.modifiedChunks.getValue("${CHUNKS_PREFIX}duel_combined.js")
        assertEquals(outA, outB, "Duel chunk rules must compose identically regardless of order")
        for (rule in duelHelperRules + otherDuelRules) {
            assertTrue(orderA.hitsByRule.getValue(rule.id).isNotEmpty(), "Expected hit for ${rule.id}")
        }

        // Verify 1.0.12 Fragment-wrapped eD shape inside e$ also matches and produces valid JS
        val duel1012 = syntheticChunks().getValue("${CHUNKS_PREFIX}duel.js").replace(
            "t?(0,a.jsx)(eD,{question:t,picked:n,answered:o,busy:d,onPick:p}):",
            "t?(0,a.jsx)(a.Fragment,{children:(0,a.jsx)(eD,{question:t,picked:n,answered:o,busy:d,onPick:p})}):",
        )
        assertTrue(duel1012.contains("a.Fragment,{children:(0,a.jsx)(eD,"))
        val report1012 = JsChunkEngine.apply(
            chunks = mapOf("${CHUNKS_PREFIX}duel_1012.js" to duel1012),
            rules = duelHelperRules,
        )
        assertTrue(report1012.hitsByRule.getValue("QuizStudyHelper.duelFillKnownBar").contains("duel_1012.js"))
        assertTrue(report1012.modifiedChunks.getValue("${CHUNKS_PREFIX}duel_1012.js").contains("Fill known answer"))
        verifySyntaxWithNodeIfAvailable(report1012.modifiedChunks)
    }

    @Test
    fun `SkipOnboardingTours patches Home and Advent tours independently across separate chunks`() {
        val chunks = mapOf(
            "${CHUNKS_PREFIX}home-tour.js" to
                """function HomeTour({userId:e,ready:t}){(0,r.useEffect)(()=>{if(!t||!e)return void o(null);let r=!1;return(async()=>{try{let a=l.storage.getItem(`${'$'}{s.HOME_TOUR_SEEN_PREFIX}${'$'}{e}`)}catch{}})()},[e,t]);}""",
            "${CHUNKS_PREFIX}advent-tour.js" to
                """function AdventTour({userId:e,ready:t}){(0,r.useEffect)(()=>{if(!t||!e)return void o(!1);let a=!1;return(async()=>{try{let n=await l.storage.getItem(f(e))}catch{}})()},[e,t]);}""",
        )
        val tourRules = skipOnboardingToursRules().filter {
            it.id == "SkipOnboardingTours.homeTour" || it.id == "SkipOnboardingTours.adventTour"
        }
        assertEquals(2, tourRules.size)

        val report = JsChunkEngine.apply(chunks = chunks, rules = tourRules)
        assertEquals(listOf("home-tour.js"), report.hitsByRule.getValue("SkipOnboardingTours.homeTour"))
        assertEquals(listOf("advent-tour.js"), report.hitsByRule.getValue("SkipOnboardingTours.adventTour"))

        val homeOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}home-tour.js")
        val adventOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}advent-tour.js")
        assertTrue(homeOut.contains("skipOnboardingTours"))
        assertTrue(adventOut.contains("skipOnboardingTours"))
    }

    @Test
    fun `SkipOnboardingTours succeeds on combined Home and Advent tour useEffect without standalone adventTour chunk`() {
        val combinedChunk =
            """function Tours({userId:e,ready:t}){let n=!0,[a,o]=(0,r.useState)(null);(0,r.useEffect)(()=>{if(!t||!e)return void o(null);let r=!1;return(async()=>{try{let[t,a]=await Promise.all([l.storage.getItem(`${'$'}{s.HOME_TOUR_SEEN_PREFIX}${'$'}{e}`),l.storage.getItem(`${'$'}{s.ADVENT_TOUR_SEEN_PREFIX}${'$'}{e}`)]);if(r)return;"true"!==t?o("full"):o(n&&"true"!==a?"advent":null)}catch{r||o(null)}})(),()=>{r=!0}},[e,t,n]);}"""
        val tourRules = skipOnboardingToursRules().filter {
            it.id == "SkipOnboardingTours.homeTour" || it.id == "SkipOnboardingTours.adventTour"
        }
        assertEquals(2, tourRules.size)

        val report = JsChunkEngine.apply(
            chunks = mapOf("${CHUNKS_PREFIX}tours-combined.js" to combinedChunk),
            rules = tourRules,
        )
        assertEquals(listOf("tours-combined.js"), report.hitsByRule.getValue("SkipOnboardingTours.homeTour"))
        assertEquals(emptyList(), report.hitsByRule["SkipOnboardingTours.adventTour"].orEmpty())
        assertTrue(report.modifiedChunks.getValue("${CHUNKS_PREFIX}tours-combined.js").contains("skipOnboardingTours"))
    }

    @Test
    fun `engine fails fast with ownerPatch and candidate chunk diagnostics`() {
        val ownedRule = fastStartupRules().map { it.copy(ownerPatch = "Fast startup") }

        val zeroPrefilterErr = assertFailsWith<PatchException> {
            JsChunkEngine.apply(
                chunks = mapOf("${CHUNKS_PREFIX}empty.js" to "console.log(1);"),
                rules = ownedRule,
            )
        }
        assertTrue(zeroPrefilterErr.message.orEmpty().startsWith("Patch 'Fast startup': "))
        assertTrue(zeroPrefilterErr.message.orEmpty().contains("prefilter matched 0 chunks"))

        val regexMissErr = assertFailsWith<PatchException> {
            JsChunkEngine.apply(
                chunks = mapOf("${CHUNKS_PREFIX}config.js" to "// Fetching initial W3SConfig"),
                rules = ownedRule,
            )
        }
        assertTrue(regexMissErr.message.orEmpty().startsWith("Patch 'Fast startup': "))
        assertTrue(regexMissErr.message.orEmpty().contains("prefilter matched [config.js] but regex did not"))

        val explodingRule = ChunkRule("boom.id", { true }, Regex("a"), ownerPatch = "Broken patch") {
            throw IllegalStateException("unexpected crash")
        }
        val transformErr = assertFailsWith<PatchException> {
            JsChunkEngine.apply(
                chunks = mapOf("${CHUNKS_PREFIX}a.js" to "a"),
                rules = listOf(explodingRule),
            )
        }
        assertTrue(transformErr.message.orEmpty().startsWith("Patch 'Broken patch': "))
        assertTrue(transformErr.message.orEmpty().contains("unexpected crash"))

        val postErr = assertFailsWith<PatchException> {
            JsChunkEngine.apply(
                chunks = mapOf("${CHUNKS_PREFIX}a.js" to "a"),
                rules = emptyList(),
                postProcessors = listOf(
                    TaggedPostProcessor(
                        "W3Schools patches menu",
                        ChunkPostProcessor { _, _, _, _ -> throw IllegalArgumentException("missing anchor") },
                    ),
                ),
            )
        }
        assertTrue(postErr.message.orEmpty().startsWith("Patch 'W3Schools patches menu': "))
        assertTrue(postErr.message.orEmpty().contains("missing anchor"))

        assertFailsWith<PatchException> {
            JsChunkEngine.apply(
                chunks = mapOf("${CHUNKS_PREFIX}not-turbopack.js" to "console.log(1);"),
                rules = emptyList(),
                runtimeBootstrap = AkiraRuntime.bootstrapScript(),
            )
        }

        val dupRule = ChunkRule("dup.id", { true }, Regex("a"), ownerPatch = "Dup patch") { "b" }
        val dupErr = assertFailsWith<PatchException> {
            JsChunkEngine.apply(
                chunks = mapOf("${CHUNKS_PREFIX}a.js" to "a"),
                rules = listOf(dupRule, dupRule),
            )
        }
        assertTrue(dupErr.message.orEmpty().startsWith("Patch 'Dup patch': "))

        val firstPass = JsChunkEngine.apply(
            chunks = mapOf("${CHUNKS_PREFIX}turbopack-a.js" to "console.log(1);"),
            rules = emptyList(),
            runtimeBootstrap = AkiraRuntime.bootstrapScript(startEnabled = true),
        )
        val secondPass = JsChunkEngine.apply(
            chunks = firstPass.modifiedChunks,
            rules = emptyList(),
            runtimeBootstrap = AkiraRuntime.bootstrapScript(startEnabled = false),
        )
        assertTrue(secondPass.modifiedChunks.isEmpty())

        val cappedRule = ChunkRule(
            id = "cap.id",
            prefilter = { it.contains("hit") },
            regex = Regex("hit"),
            minHits = 1,
            maxHits = 1,
            mode = MatchMode.ALL,
            ownerPatch = "Cap patch",
        ) { "HIT" }
        val maxHitsErr = assertFailsWith<PatchException> {
            JsChunkEngine.apply(
                chunks = mapOf(
                    "${CHUNKS_PREFIX}a.js" to "hit",
                    "${CHUNKS_PREFIX}b.js" to "hit",
                ),
                rules = listOf(cappedRule),
            )
        }
        assertEquals(
            "Patch 'Cap patch': JS rule 'cap.id' matched 2 time(s) across [a.js, b.js] (expected <= 1).",
            maxHitsErr.message,
        )
    }

    @Test
    fun `CopyCodeButton avoids shadowing React import when children, className, or bodyClassName equals reactMod`() {
        val cases = listOf(
            "children" to Triple("n", "a", "r"),
            "className" to Triple("e", "n", "r"),
            "bodyClassName" to Triple("e", "a", "n"),
        )
        for ((paramName, args) in cases) {
            val (ch, cls, bcls) = args
            val chunk = """const QUESTION_CODE_BLOCK_CSS="";""" +
                """function d({children:$ch,label:l="CODE",className:$cls,bodyClassName:$bcls}){return(0,t.jsxs)("div",{className:(0,s.cn)("question-code-theme question-code-block flex w-full",$cls),children:[(0,t.jsx)("style",{dangerouslySetInnerHTML:{__html:o}}),(0,t.jsxs)("div",{className:"flex items-center gap-2.5 bg-[color:var(--browser-chrome-bg)] px-2.5 py-1",children:[(0,t.jsx)("div",{className:"flex-1"}),l&&(0,t.jsx)("div",{className:"rounded-full bg-[color:var(--browser-chrome-url-bg)] px-2.5 py-[2px]",children:(0,t.jsx)("span",{className:"block truncate font-mono text-[10px] leading-4 text-[color:var(--browser-chrome-url-text)]",children:l})})]}),(0,t.jsx)("div",{className:(0,s.cn)("overflow-auto p-3 font-mono text-sm leading-6 text-[color:var(--code-viewer-text)]",$bcls),children:$ch})]})}""" +
                """function g({code:e,label:a="CODE",className:r,pretty:i=!0,language:s,wrap:o=!0}){let g=l(s),u=(0,n.useMemo)(()=>c(e,i,g),[e,i,g]);return(0,t.jsx)(d,{label:a,className:r,bodyClassName:"p-0",children:u})}"""

            val report = JsChunkEngine.apply(
                chunks = mapOf("${CHUNKS_PREFIX}cb_$paramName.js" to chunk),
                rules = copyCodeButtonRules(),
            )
            val transformed = report.modifiedChunks.getValue("${CHUNKS_PREFIX}cb_$paramName.js")
            val panelFn = transformed.substring(transformed.indexOf("function d("), transformed.indexOf("function g("))
            W3SchoolsRuntimeVmHarness.runNodeVmTest(
                """
                const hooks = [];
                let idx = 0;
                const box = {
                  __w3sAkira: { g: () => true, cp: async () => true },
                  o: '',
                  t: { jsx: (t, p) => ({ t, p }), jsxs: (t, p) => ({ t, p }) },
                  s: { cn: (...xs) => xs.filter(Boolean).join(' ') },
                  n: {
                    useRef: v => (hooks[idx] ??= { current: v }, hooks[idx++]),
                    useState: v => (hooks[idx] ??= [v, () => {}], hooks[idx++]),
                    useEffect: () => {},
                  },
                };
                box.globalThis = box;
                vm.runInNewContext(${W3SchoolsRuntimeVmHarness.quoteJs(panelFn)} + '; globalThis.__d = d;', box);
                const tree = box.__d({ children: 'BODY_NODE', label: 'JS', className: 'OUTER_CLS', bodyClassName: 'BODY_CLS' });
                assert.ok(tree.p.className.includes('OUTER_CLS'), 'className prop lost when $paramName equals reactMod');
                const bodyDiv = findNodes(tree, node => node.t === 'div' && node.p?.children === 'BODY_NODE')[0];
                assert.ok(bodyDiv, 'children prop lost when $paramName equals reactMod');
                assert.ok(bodyDiv.p.className.includes('BODY_CLS'), 'bodyClassName prop lost when $paramName equals reactMod');
                """.trimIndent(),
            )
        }
    }

    @Test
    fun `workspace survives coroutine thread hops between execute and finalize and fails fast when uninitialized`() {
        JsChunkWorkspace.clear()
        assertFailsWith<PatchException> {
            JsChunkWorkspace.snapshotToggles()
        }

        JsChunkWorkspace.reset()
        try {
            JsChunkWorkspace.registerToggle(UNLIMITED_ENERGY_TOGGLE)
            JsChunkWorkspace.registerRules("Fast startup", fastStartupRules())
            JsChunkWorkspace.registerBootstrapSnippet("amoled", AMOLED_BOOTSTRAP_SNIPPET)
            JsChunkWorkspace.registerBootstrapSnippet("amoled", AMOLED_BOOTSTRAP_SNIPPET)
            JsChunkWorkspace.registerPreservedStorageKey(DUEL_MUSIC_STORAGE_KEY)

            assertFailsWith<PatchException> {
                JsChunkWorkspace.registerBootstrapSnippet("amoled", "different()")
            }
            assertFailsWith<PatchException> {
                JsChunkWorkspace.registerRules("   ", fastStartupRules())
            }

            var finalizedToggles: List<String> = emptyList()
            var finalizedSnippets: List<String> = emptyList()
            var finalizedRuleOwners: Set<String?> = emptySet()
            var finalizedPreserveSample = ""

            val finalizeThread = Thread {
                JsChunkWorkspace.registerToggle(FAST_STARTUP_TOGGLE)
                finalizedToggles = JsChunkWorkspace.snapshotToggles().map { it.key }
                finalizedSnippets = JsChunkWorkspace.snapshotBootstrapSnippets()
                val rules = JsChunkWorkspace.snapshotRules()
                finalizedRuleOwners = rules.map { it.ownerPatch }.toSet()
                val preserveRule = rules.first { it.id == "JsChunkWorkspace.logoutPreserveArray" }
                val sample = "let p=[h.HAPTICS_ENABLED_PREFIX];async function out(){await (0,a.signOut)();localStorage.clear()}"
                finalizedPreserveSample = preserveRule.regex.replace(sample, preserveRule.transform)
            }
            finalizeThread.start()
            finalizeThread.join()

            assertEquals(listOf("unlimitedEnergy", "fastStartup"), finalizedToggles)
            assertTrue(finalizedPreserveSample.contains(""""${AkiraRuntime.STORAGE_KEY}""""))
            assertTrue(finalizedPreserveSample.contains(""""$DUEL_MUSIC_STORAGE_KEY""""))
            assertEquals(listOf(AMOLED_BOOTSTRAP_SNIPPET), finalizedSnippets)
            assertEquals(setOf("Fast startup", "Akira runtime"), finalizedRuleOwners)
        } finally {
            JsChunkWorkspace.clear()
        }
    }

    private fun verifySyntaxWithNodeIfAvailable(modifiedChunks: Map<String, String>) {
        val nodeCmd = W3SchoolsRuntimeVmHarness.resolveNodeCommand() ?: return
        val tmpDir = Files.createTempDirectory("w3s_js_syntax_").toFile()
        val verifyScript = Files.createTempFile("w3s_js_syntax_", ".cjs").toFile()
        try {
            for ((entry, code) in modifiedChunks) {
                File(tmpDir, entry.substringAfterLast('/')).writeText(code)
            }
            verifyScript.writeText(
                """
                const fs = require('node:fs');
                const path = require('node:path');
                const vm = require('node:vm');
                const dir = ${W3SchoolsRuntimeVmHarness.quoteJs(tmpDir.absolutePath)};
                for (const f of fs.readdirSync(dir)) {
                  new vm.Script(fs.readFileSync(path.join(dir, f), 'utf8'), { filename: f });
                }
                """.trimIndent(),
            )
            val proc = ProcessBuilder(nodeCmd, verifyScript.absolutePath)
                .redirectErrorStream(true)
                .start()
            val out = proc.inputStream.bufferedReader().readText()
            assertEquals(0, proc.waitFor(), "Node JS syntax verification failed:\n$out")
        } finally {
            verifyScript.delete()
            tmpDir.deleteRecursively()
        }
    }
}
