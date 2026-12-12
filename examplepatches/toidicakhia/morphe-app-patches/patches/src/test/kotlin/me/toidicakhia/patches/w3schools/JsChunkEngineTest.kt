// patches/src/test/kotlin/me/toidicakhia/patches/w3schools/JsChunkEngineTest.kt
package me.toidicakhia.patches.w3schools

import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.w3schools.curriculum.REMEMBER_LESSON_POSITION_TOGGLE
import me.toidicakhia.patches.w3schools.curriculum.UNLOCK_CURRICULUM_TOGGLE
import me.toidicakhia.patches.w3schools.curriculum.rememberLessonPositionRules
import me.toidicakhia.patches.w3schools.curriculum.unlockCurriculumRules
import me.toidicakhia.patches.w3schools.energy.UNLIMITED_ENERGY_TOGGLE
import me.toidicakhia.patches.w3schools.energy.unlimitedEnergyRules
import me.toidicakhia.patches.w3schools.learning.COPY_CODE_BUTTON_TOGGLE
import me.toidicakhia.patches.w3schools.learning.QUIZ_STUDY_HELPER_TOGGLE
import me.toidicakhia.patches.w3schools.learning.SKIP_COMPLETION_SCREENS_TOGGLE
import me.toidicakhia.patches.w3schools.learning.copyCodeButtonRules
import me.toidicakhia.patches.w3schools.learning.quizStudyHelperRules
import me.toidicakhia.patches.w3schools.learning.skipCompletionScreensRules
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
import me.toidicakhia.patches.w3schools.misc.theme.AMOLED_BOOTSTRAP_SNIPPET
import me.toidicakhia.patches.w3schools.misc.theme.AMOLED_DARK_THEME_TOGGLE
import me.toidicakhia.patches.w3schools.misc.theme.CODE_THEME_BOOTSTRAP_SNIPPET
import me.toidicakhia.patches.w3schools.misc.theme.CODE_THEME_TOGGLE
import me.toidicakhia.patches.w3schools.misc.theme.amoledStatusBarRules
import me.toidicakhia.patches.w3schools.misc.ui.CLEAN_TOP_BAR_TOGGLE
import me.toidicakhia.patches.w3schools.misc.ui.CUSTOM_FONT_BOOTSTRAP_SNIPPET
import me.toidicakhia.patches.w3schools.misc.ui.CUSTOM_FONT_TOGGLE
import me.toidicakhia.patches.w3schools.misc.ui.CUSTOM_TEXT_SIZE_TOGGLE
import me.toidicakhia.patches.w3schools.misc.ui.DEFAULT_START_TAB_TOGGLE
import me.toidicakhia.patches.w3schools.misc.ui.DUEL_MUSIC_STORAGE_KEY
import me.toidicakhia.patches.w3schools.misc.ui.ENABLE_PINCH_ZOOM_TOGGLE
import me.toidicakhia.patches.w3schools.misc.ui.FOCUS_NAVIGATION_TOGGLE
import me.toidicakhia.patches.w3schools.misc.ui.HIDE_UPGRADE_PROMPTS_TOGGLE
import me.toidicakhia.patches.w3schools.misc.ui.INSTANT_DIALOGUE_TOGGLE
import me.toidicakhia.patches.w3schools.misc.ui.MUTE_DUEL_MUSIC_TOGGLE
import me.toidicakhia.patches.w3schools.misc.ui.PINCH_ZOOM_BOOTSTRAP_SNIPPET
import me.toidicakhia.patches.w3schools.misc.ui.REDUCE_MOTION_BOOTSTRAP_SNIPPET
import me.toidicakhia.patches.w3schools.misc.ui.REDUCE_MOTION_TOGGLE
import me.toidicakhia.patches.w3schools.misc.ui.SKIP_ONBOARDING_TOURS_TOGGLE
import me.toidicakhia.patches.w3schools.misc.ui.cleanTopBarRules
import me.toidicakhia.patches.w3schools.misc.ui.customTextSizeRules
import me.toidicakhia.patches.w3schools.misc.ui.customizeNavigationBarRules
import me.toidicakhia.patches.w3schools.misc.ui.defaultStartTabRules
import me.toidicakhia.patches.w3schools.misc.ui.hideUpgradePromptsRules
import me.toidicakhia.patches.w3schools.misc.ui.instantDialogueRules
import me.toidicakhia.patches.w3schools.misc.ui.muteDuelMusicRules
import me.toidicakhia.patches.w3schools.misc.ui.reduceMotionRules
import me.toidicakhia.patches.w3schools.misc.ui.skipOnboardingToursRules
import me.toidicakhia.patches.w3schools.misc.update.BYPASS_FORCED_UPDATES_TOGGLE
import me.toidicakhia.patches.w3schools.misc.update.bypassForcedUpdatesRules
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.ChunkPostProcessor
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CHUNKS_PREFIX
import me.toidicakhia.patches.w3schools.shared.JsChunkEngine
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.TaggedPostProcessor
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class JsChunkEngineTest {
    private fun syntheticChunks(): Map<String, String> = mapOf(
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
            """function eT({state:e="disabled",label:t,onClick:i,onLearnWhy:r,showLearnWhy:n=!0,onShowAnswer:O,onSkipTask:s,canSkipTask:a=!1,isSubmitting:o=!1,isAnswerRevealed:l=!1,onToggleCode:c,isCodeShown:h=!1}){return(0,f.jsxs)("div",{children:[("correct"===e||"wrong"===e)&&(0,f.jsx)("p",{children:"Wrong Answer"})]})}""" +
            """function Player(){let e$=(e,t,i=[])=>{g(e?t:null),P(e?i:[]),w([]),_([]),W(null),U(e)};""" +
            """return(0,f.jsx)(eT,{state:tO,label:F?.label??void 0,onClick:()=>{"next"===tO?F?.label?F.next():e7():j?eJ?e7():e0():(()=>{})()},onLearnWhy:()=>B(!0),showLearnWhy:!!e9,onShowAnswer:"fill-in-blank"===ef.type&&0===ef.options.length?()=>{if("fill-in-blank"!==ef.type)return;if(A){_(N.current),E(!1);return}let e=iI(ef);N.current=Z,_(e),E(!0)}:void 0,isAnswerRevealed:A})}""",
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
            """function doors(e,t){return Array.from({length:24},(a,s)=>{var n,l;return{day:s+1,state:(n=s+1,l=e.has(s+1),n>t?"locked":l?"open":n===t?"today":"frozen")}})}""",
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
    )

    @Test
    fun `all production JS rules and settings modal execute in one pass and produce valid JS`() {
        val rules = unlimitedEnergyRules() +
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
                setOf(AkiraRuntime.STORAGE_KEY, DUEL_MUSIC_STORAGE_KEY),
            )

        val toggles = listOf(
            UNLIMITED_ENERGY_TOGGLE,
            UNLOCK_CURRICULUM_TOGGLE,
            REMEMBER_LESSON_POSITION_TOGGLE,
            COPY_CODE_BUTTON_TOGGLE,
            QUIZ_STUDY_HELPER_TOGGLE,
            SKIP_COMPLETION_SCREENS_TOGGLE,
            BYPASS_FORCED_UPDATES_TOGGLE,
            HIDE_UPGRADE_PROMPTS_TOGGLE,
            SKIP_ONBOARDING_TOURS_TOGGLE,
            UNLOCK_ADVENT_CALENDAR_TOGGLE,
            ENABLE_DEV_TOOLS_TOGGLE,
            FAST_STARTUP_TOGGLE,
            DISABLE_PUSH_PROMPTS_TOGGLE,
            AMOLED_DARK_THEME_TOGGLE,
            ENABLE_PINCH_ZOOM_TOGGLE,
            CUSTOM_TEXT_SIZE_TOGGLE,
            CUSTOM_FONT_TOGGLE,
            DEFAULT_START_TAB_TOGGLE,
            CLEAN_TOP_BAR_TOGGLE,
            INSTANT_DIALOGUE_TOGGLE,
            FOCUS_NAVIGATION_TOGGLE,
            MUTE_DUEL_MUSIC_TOGGLE,
            REDUCE_MOTION_TOGGLE,
            CODE_THEME_TOGGLE,
        )

        val bootstrap = AkiraRuntime.bootstrapScript(
            startEnabled = true,
            snippets = listOf(
                AMOLED_BOOTSTRAP_SNIPPET,
                PINCH_ZOOM_BOOTSTRAP_SNIPPET,
                REDUCE_MOTION_BOOTSTRAP_SNIPPET,
                CUSTOM_FONT_BOOTSTRAP_SNIPPET,
                CODE_THEME_BOOTSTRAP_SNIPPET,
            ),
        )

        val report = JsChunkEngine.apply(
            chunks = syntheticChunks(),
            rules = rules,
            registeredToggles = toggles,
            runtimeBootstrap = bootstrap,
            postProcessors = listOf(
                TaggedPostProcessor("W3Schools patches menu", w3schoolsSettingsModalPostProcessor("W3Schools patches")),
            ),
        )

        assertEquals(18, report.modifiedChunks.size)
        assertTrue(report.hitsByRule.values.all { it.isNotEmpty() })

        val settingsOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}settings.js")
        assertTrue(settingsOut.contains("useSyncExternalStore)(__akiraRt.sub,__akiraRt.snap,__akiraRt.snap)"))
        assertTrue(settingsOut.contains("snap:()=>__akiraEmpty"))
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
        assertTrue(startTabOut.contains("""["/home", "/duel", "/daily-quests", "/league", "/profile", "/advent"].includes(__r)"""))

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
        assertTrue(updateOut.contains("disablePushPrompts"))

        val signinOut = report.modifiedChunks.getValue("${CHUNKS_PREFIX}signin.js")
        assertTrue(signinOut.contains("""==="w3s-akira-patches""""))
        assertTrue(signinOut.contains("""==="w3s-duel-music-muted""""))

        verifyWithNodeIfAvailable(report.modifiedChunks)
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
        val completedChunk = mapOf("${CHUNKS_PREFIX}completed.js" to syntheticChunks().getValue("${CHUNKS_PREFIX}completed.js"))
        val leagueRule = skipOnboardingToursRules().filter { it.id == "SkipOnboardingTours.leagueWelcomeRedirect" }
        val orderA = JsChunkEngine.apply(chunks = completedChunk, rules = skipCompletionScreensRules() + leagueRule)
        val orderB = JsChunkEngine.apply(chunks = completedChunk, rules = leagueRule + skipCompletionScreensRules())
        assertEquals(
            orderA.modifiedChunks.getValue("${CHUNKS_PREFIX}completed.js"),
            orderB.modifiedChunks.getValue("${CHUNKS_PREFIX}completed.js"),
        )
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
            var finalizedKeys: Set<String> = emptySet()
            var finalizedSnippets: List<String> = emptyList()
            var finalizedRuleOwners: Set<String?> = emptySet()

            val finalizeThread = Thread {
                JsChunkWorkspace.registerToggle(FAST_STARTUP_TOGGLE)
                finalizedToggles = JsChunkWorkspace.snapshotToggles().map { it.key }
                finalizedKeys = JsChunkWorkspace.snapshotPreservedStorageKeys()
                finalizedSnippets = JsChunkWorkspace.snapshotBootstrapSnippets()
                finalizedRuleOwners = JsChunkWorkspace.snapshotRules().map { it.ownerPatch }.toSet()
            }
            finalizeThread.start()
            finalizeThread.join()

            assertEquals(listOf("unlimitedEnergy", "fastStartup"), finalizedToggles)
            assertEquals(setOf(AkiraRuntime.STORAGE_KEY, DUEL_MUSIC_STORAGE_KEY), finalizedKeys)
            assertEquals(listOf(AMOLED_BOOTSTRAP_SNIPPET), finalizedSnippets)
            assertEquals(setOf("Fast startup", "Akira runtime"), finalizedRuleOwners)
        } finally {
            JsChunkWorkspace.clear()
        }
    }

    private fun verifyWithNodeIfAvailable(modifiedChunks: Map<String, String>) {
        val nodeCmd = if (System.getProperty("os.name").lowercase().contains("win")) "node.exe" else "node"
        val check = runCatching { ProcessBuilder(nodeCmd, "--version").start().waitFor() }.getOrDefault(-1)
        if (check != 0) return

        val tmpDir = Files.createTempDirectory("w3s_js_test_").toFile()
        val verifyScript = Files.createTempFile("w3s_js_verify_", ".cjs").toFile()
        try {
            for ((entry, code) in modifiedChunks) {
                File(tmpDir, entry.substringAfterLast('/')).writeText(code)
            }
            val bootOn = AkiraRuntime.bootstrapScript(
                startEnabled = true,
                snippets = listOf(
                    AMOLED_BOOTSTRAP_SNIPPET,
                    PINCH_ZOOM_BOOTSTRAP_SNIPPET,
                    REDUCE_MOTION_BOOTSTRAP_SNIPPET,
                    CUSTOM_FONT_BOOTSTRAP_SNIPPET,
                    CODE_THEME_BOOTSTRAP_SNIPPET,
                ),
            )
            val bootOff = AkiraRuntime.bootstrapScript(startEnabled = false)
            val navChunk = modifiedChunks.getValue("${CHUNKS_PREFIX}nav.js")
            val statusBarFn = Regex("""function u\(e\)\{.*?u\(a\.dark\)\)\)\}""").find(navChunk)?.value
                ?: error("Missing patched StatusBar function in nav.js")
            val startTabChunk = modifiedChunks.getValue("${CHUNKS_PREFIX}starttab.js")
            val energyChunk = modifiedChunks.getValue("${CHUNKS_PREFIX}energy.js")
            val topBarFn = Regex("""function TopBar\(\{orientation:m="row"\}\)\{.*?return"column"===m\?.*?:T\}""").find(energyChunk)?.value
                ?: error("Missing patched TopBar function in energy.js")
            val script = """
                const assert = require('node:assert');
                const fs = require('node:fs');
                const path = require('node:path');
                const vm = require('node:vm');
                const dir = ${quoteJs(tmpDir.absolutePath)};
                for (const f of fs.readdirSync(dir)) {
                  new vm.Script(fs.readFileSync(path.join(dir, f), 'utf8'), { filename: f });
                }
                let reads = 0, store = {};
                const listeners = {};
                const mkBox = () => {
                  const classes = new Set(['dark']);
                  const meta = { content: 'width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no, viewport-fit=cover' };
                  const box = {
                    localStorage: {
                      getItem: k => { reads++; return k in store ? store[k] : null; },
                      setItem: (k, v) => { store[k] = String(v); },
                    },
                    addEventListener: (ev, fn) => { listeners[ev] = fn; },
                    matchMedia: q => ({ media: q, matches: false, addEventListener: () => {}, removeEventListener: () => {} }),
                    MutationObserver: class { observe() {} },
                    document: {
                      readyState: 'complete',
                      head: {},
                      documentElement: {
                        classList: {
                          add: (...cls) => { for (const c of cls) classes.add(c); },
                          remove: (...cls) => { for (const c of cls) classes.delete(c); },
                          toggle: (cls, force) => { force ? classes.add(cls) : classes.delete(cls); },
                          contains: cls => classes.has(cls),
                        },
                      },
                      addEventListener: () => {},
                      querySelectorAll: () => [meta],
                    },
                  };
                  box.globalThis = box;
                  return { box, classes, meta };
                };
                const { box: b1, classes, meta } = mkBox();
                vm.runInNewContext(${quoteJs(bootOn)}, b1);
                const rt = b1.__w3sAkira;
                assert.strictEqual(rt.g('unlimitedEnergy', true), true);
                assert.strictEqual(rt.g('fastStartup', false), false);
                assert.strictEqual(rt.v('enablePinchZoom.maxScale', '5'), '5');
                assert.strictEqual(reads, 1, 'Expected O(1) cached localStorage read across bootstrap + snippets');
                assert.strictEqual(classes.has('akira-amoled'), true);
                assert.strictEqual(classes.has('akira-ui-sans'), true);
                assert.strictEqual(classes.has('akira-code-dracula'), true);
                assert.strictEqual(classes.has('akira-codesz-13'), true);
                assert.strictEqual(classes.has('akira-reduce-motion'), false);
                assert.strictEqual(b1.matchMedia('(prefers-reduced-motion: reduce)').matches, false);
                assert.strictEqual(b1.matchMedia('(prefers-color-scheme: dark)').matches, false);
                assert.strictEqual(meta.content.includes('maximum-scale=5'), true);

                // Live multi-palette StatusBar sync check
                let sbState = null, sbCalls = 0;
                b1.d = () => { sbCalls++; };
                vm.runInNewContext('var a;' + ${quoteJs(statusBarFn)} + '; globalThis.__callU = u; globalThis.__getA = () => a;', b1);
                b1.__callU(true);
                assert.strictEqual(b1.__getA().color, '#000000');
                rt.s({ 'amoledDarkTheme.palette': 'midnight' });
                assert.strictEqual(classes.has('akira-theme-midnight'), true);
                assert.strictEqual(classes.has('akira-amoled'), false);
                assert.strictEqual(b1.__getA().color, '#0b1120');
                rt.s({ 'amoledDarkTheme.palette': 'nord' });
                assert.strictEqual(classes.has('akira-theme-nord'), true);
                assert.strictEqual(b1.__getA().color, '#2e3440');
                rt.s({ 'amoledDarkTheme.palette': 'catppuccin' });
                assert.strictEqual(classes.has('akira-theme-catppuccin'), true);
                assert.strictEqual(b1.__getA().color, '#1e1e2e');
                rt.s({ 'amoledDarkTheme.palette': 'gruvbox' });
                assert.strictEqual(classes.has('akira-theme-gruvbox'), true);
                assert.strictEqual(b1.__getA().color, '#1d2021');
                rt.s({ amoledDarkTheme: false });
                assert.strictEqual(classes.has('akira-theme-gruvbox'), false);
                assert.strictEqual(b1.__getA().color, '#2c2c2c');
                b1.__callU(false);
                assert.strictEqual(b1.__getA().color, '#ffffff');
                rt.r();

                // Live CustomFont class switching
                rt.s({ 'customFont.ui': 'mono', 'customFont.code': 'sysmono' });
                assert.strictEqual(classes.has('akira-ui-mono'), true);
                assert.strictEqual(classes.has('akira-ui-sans'), false);
                assert.strictEqual(classes.has('akira-code-sysmono'), true);
                rt.s({ 'customFont.ui': 'pixel', 'customFont.code': 'sans' });
                assert.strictEqual(classes.has('akira-ui-mono'), false);
                assert.strictEqual(classes.has('akira-code-sans'), true);
                rt.s({ customFont: false });
                assert.strictEqual(classes.has('akira-code-sans'), false);
                rt.r();

                // DefaultStartTab allowlist + redirect behavior
                vm.runInNewContext(${quoteJs(startTabChunk)} + '; globalThis.__bootRoute = bootRoute;', b1);
                const runStartTab = async () => {
                  let dest = null;
                  await b1.__bootRoute({ fetchAuthSession: () => Promise.resolve({ tokens: { accessToken: 'tok' } }) }, { replace: r => { dest = r; } }, () => {}, false);
                  return dest;
                };
                // Live CodeTheme class switching + corrupt fallback + disable cleanup
                rt.s({ 'codeTheme.palette': 'tokyo-night', 'codeTheme.fontSize': '15' });
                assert.strictEqual(classes.has('akira-code-tokyo-night'), true);
                assert.strictEqual(classes.has('akira-code-dracula'), false);
                assert.strictEqual(classes.has('akira-codesz-15'), true);
                rt.s({ 'codeTheme.palette': 'bogus', 'codeTheme.fontSize': '99' });
                assert.strictEqual(classes.has('akira-code-dracula'), true);
                assert.strictEqual(classes.has('akira-codesz-13'), true);
                rt.s({ codeTheme: false });
                assert.strictEqual(classes.has('akira-code-dracula'), false);
                assert.strictEqual(classes.has('akira-codesz-13'), false);
                rt.r();

                // CleanTopBar live useSyncExternalStore + UnlimitedEnergy filter behavior
                let topSubCalls = 0;
                b1.rt = { useRouter: () => ({}) };
                b1.au = { useAuthenticator: () => ({ authStatus: 'authenticated' }) };
                b1.us = { useUser: () => ({ isFreeUser: true, isLoading: false }) };
                b1.en = { useEnergy: () => ({ energy: { chargeCount: 2, currentEnergy: 2 }, hasLoaded: false }) };
                b1.Rc = { useState: x => [x, () => {}], useSyncExternalStore: (sub, snap) => { topSubCalls++; return snap(); } };
                b1.X = () => 'X'; b1.I = { EnergyTopBarBatteryIcon: 'EB', BatteryIcon: 'B', InfinityIcon: 'INF' };
                b1.j = { jsx: (t, p) => ({ t, p }) };
                vm.runInNewContext(${quoteJs(topBarFn)} + '; globalThis.__topBar = TopBar;', b1);
                assert.deepStrictEqual(Array.from(b1.__topBar({ orientation: 'row' }).map(x => x.key)), ['xp', 'energy']);
                assert.strictEqual(topSubCalls, 1);
                rt.s({ 'cleanTopBar.hideXp': true, 'cleanTopBar.hideStreak': false, 'cleanTopBar.hideEnergy': true });
                assert.deepStrictEqual(Array.from(b1.__topBar({ orientation: 'row' }).map(x => x.key)), ['streak']);
                rt.s({ cleanTopBar: false });
                assert.deepStrictEqual(Array.from(b1.__topBar({ orientation: 'row' }).map(x => x.key)), ['xp', 'streak', 'energy']);
                rt.r();

                const snap1 = rt.snap();
                assert.strictEqual(rt.snap(), snap1, 'useSyncExternalStore requires referential stability');
                let notified = 0;
                const unsub = rt.sub(() => { notified++; });
                rt.s({ unlimitedEnergy: false, amoledDarkTheme: false, reduceMotion: true, 'enablePinchZoom.maxScale': '10' });
                assert.strictEqual(notified, 1);
                assert.strictEqual(classes.has('akira-amoled'), false);
                assert.strictEqual(classes.has('akira-reduce-motion'), true);
                assert.strictEqual(b1.matchMedia('(prefers-reduced-motion: reduce)').matches, true);
                assert.strictEqual(rt.v('enablePinchZoom.maxScale', '5'), '10');
                assert.strictEqual(meta.content.includes('maximum-scale=10'), true);
                rt.s({ enablePinchZoom: false });
                assert.strictEqual(meta.content.includes('user-scalable=no'), true);
                assert.notStrictEqual(rt.snap(), snap1);
                rt.s({ __enabled: false, unlimitedEnergy: true, amoledDarkTheme: true });
                assert.strictEqual(rt.g('unlimitedEnergy', true), false);
                assert.strictEqual(classes.has('akira-amoled'), false);
                rt.r();
                assert.strictEqual(rt.g('unlimitedEnergy', true), true);
                assert.strictEqual(classes.has('akira-amoled'), true);
                assert.strictEqual(classes.has('akira-ui-sans'), true);
                assert.strictEqual(classes.has('akira-reduce-motion'), false);
                assert.strictEqual(b1.matchMedia('(prefers-reduced-motion: reduce)').matches, false);
                assert.strictEqual(meta.content.includes('maximum-scale=5'), true);
                unsub();
                store['w3s-akira-patches'] = '{corrupt';
                listeners.storage({ key: 'w3s-akira-patches' });
                assert.strictEqual(rt.g('unlimitedEnergy', true), true);
                store = {};
                const { box: b2 } = mkBox();
                vm.runInNewContext(${quoteJs(bootOff)}, b2);
                assert.strictEqual(b2.__w3sAkira.def(), false);
                assert.strictEqual(b2.__w3sAkira.g('unlimitedEnergy', true), false);
                b2.__w3sAkira.s({ __enabled: true });
                assert.strictEqual(b2.__w3sAkira.g('unlimitedEnergy', true), true);
                (async () => {
                  rt.s({ 'defaultStartTab.route': '/duel' });
                  assert.strictEqual(await runStartTab(), '/duel');
                  rt.s({ 'defaultStartTab.route': '/evil' });
                  assert.strictEqual(await runStartTab(), '/home');
                  rt.s({ defaultStartTab: false, 'defaultStartTab.route': '/duel' });
                  assert.strictEqual(await runStartTab(), '/home');
                })().catch(err => { console.error(err); process.exit(1); });
            """.trimIndent()

            verifyScript.writeText(script)
            val proc = ProcessBuilder(nodeCmd, verifyScript.absolutePath)
                .redirectErrorStream(true)
                .start()
            val out = proc.inputStream.bufferedReader().readText()
            val exit = proc.waitFor()
            assertEquals(0, exit, "Node JS syntax/runtime verification failed:\n$out")
        } finally {
            verifyScript.delete()
            tmpDir.deleteRecursively()
        }
    }

    private fun quoteJs(value: String): String =
        "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\""
}
