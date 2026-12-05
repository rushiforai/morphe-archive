package app.geminipatch.extension;

/**
 * Restores official Gemini (Robin) Mendel/Phenotype boolean flags that default to false when
 * running under microG (which does not sync Google Heterodyne/Phenotype configs).
 *
 * Only restores legitimate UI and server-capability flags present in the official Google app
 * (e.g. locked upsell model indicators, thinking level selector, Chat/Task mode toggle,
 * connector @-mention ghost text, top-bar profile avatar, new left drawer layout/items,
 * Customize Discover/Connectors/Skills screen, and generated GIF/video rendering & sharing).
 * Does NOT unlock paid plans.
 */
public final class MendelFlagOverrides {
    private static final String ROBIN_USER_PKG = "com.google.android.apps.search.assistant.mobile.user";

    private MendelFlagOverrides() {}

    /**
     * Returns 1 for forced true, 0 for forced false, or -1 to fall through to default lookup.
     */
    public static int getBooleanOverride(String pkg, String flagId) {
        if (pkg == null || flagId == null || !pkg.startsWith(ROBIN_USER_PKG)) {
            return -1;
        }
        switch (flagId) {
            // Model picker: locked/upsell mode support (shows lock icon on Carbon for Pro plan)
            case "45848502": // SUPPORT_MODE_PICKER_UPSELL_MODES (Lanqh.aT) & Lajwd.C
            case "45849198": // MULTI_MODE_PICKER, Lajwd.h, ModeSelectorViewModel.l
            case "45878896": // Lajwd.i & ModeSelectorViewModel.B (multi-mode thinking level sync)
            case "45714953": // ENABLE_USER_SUBSCRIPTION_TIER (Lanqh.aG)
            case "45889586": // SELECTIVE_MODE_QUOTA_FALLBACK (Lanqh.dd)

            // Thinking level selector ("사고 수준") & compact header ("Neon 높음")
            case "45850339": // ModeSelectorViewModel.m (showThinkingLevel & thinkingLevelTitle)
            case "45795017": // ModeSelectorViewModel.i (thinking level badge/subtitle)
            case "45872254": // ModeSelectorViewModel.j (thinking level quota check)
            case "45877723": // Lbbze.e (header button typography)
            case "45877583": // Lbbze.f (mode selector dropdown layout with thinking level)
            case "45823444": // TOOL_STATUS_UPDATES_IN_THINKING_PANEL (Lanqh.cm)

            // Zero-state Chat / Task mode toggle ("채팅 / 작업") & Task convergence
            case "45872294": // Lbeib.e & Lanqh.n (ENABLE_CONVERGED_HILLCLIMB / converged toggle)
            case "45865635": // Lbeid.b & Lbeib.d (Chat/Task mode state switching)
            case "45872439": // Lbeid.q (Chat/Task controller switch reset)
            case "45885175": // Lbdrw.p (Chat/Task toggle visibility/keyboard handling)
            case "45840608": // Lbdrw.q (Chat/Task toggle editor focus check)
            case "45815656": // Lxif.ie -> ThreadsIaViewModelV3.r ("전체" filter), Lanqh.br (REMY_AGENT / REMY_CHAT_CONVERGENCE), Laoem.h

            // Input bar "@" connectors ghost text ("더 많은 기능을 보려면 @을 입력하세요.")
            case "45835592": // Lbdme.aa -> Lbdme.aO()

            // Top-right profile avatar disc ("mavatar" / SelectedAccountDisc)
            case "45806438": // Lbbmi.j -> Lbbsf.bo()
            case "45808927": // Laxju.h (bind SelectedAccountDisc on initial compose)

            // Left drawer: new layout, top-right search icon, "... 더보기" overflow, Images, Customize, Videos
            case "45828457": // Lhfkv.J() -> ThreadsIaViewModelV3.B (new sidebar + "... 더보기") & Lcczc.f (header search icon)
            case "45832874": // Lxkm.mj() -> ThreadsIaViewModelV3.aC (pinned chats section in new sidebar)
            case "45753285": // Lxkr.la() -> ThreadsIaViewModelV3.au ("이미지" / DISCOVER)
            case "45778998": // Lxkm.mg() -> ThreadsIaViewModelV3.ay ("이미지" visibility fallback without server token)
            case "45824422": // Lhfkv.as() -> ThreadsIaViewModelV3.ar ("맞춤설정" / CUSTOMIZE) & Lanqh.N
            case "45782579": // Lxkm.mh() -> ThreadsIaViewModelV3.az ("동영상" / VIDEOS)
            case "45807599": // Lxjy.jl() -> ThreadsIaViewModelV3.t ("동영상" upsell fallback)

            // Customize screen ("채팅 맞춤설정하기" -> 디스커버 / 커넥터 / 스킬) & server capabilities
            case "45770026": // Lxkr.jj() -> Lazti.a (CAN_USE_SKILLS check enabling Skills tab & Discover skills)
            case "45843081": // Lhfkv.at() -> Lbnme.f (Discover plugins) & Lbned.e (Connectors catalog)
            case "45883590": // Lxkm.kq() -> CustomizeViewModel.q (Plugin action handling)
            case "45857032": // Lanqh.M -> OPEN_CUSTOMIZE_PAGE_DISCOVERY_ACTION
            case "45756089": // Lanqh.I -> NAVIGATE_TO_SKILLS_PAGE_DISCOVERY_ACTION
            case "45851158": // Lanqh.cK -> SHARED_SKILLS_SUPPORT
            case "45858069": // Lanqh.cL -> MIGRATED_GEMS_AS_SKILLS_SUPPORT

            // Generated GIF & video rendering, sharing, download, and media-gen capabilities
            case "45773888": // Lxkr.ld() -> Lanqh.bl (GENERATED_GIF_RENDERING_SUPPORT; fixes "GIF 보기를 지원하지 않습니다")
            case "45819415": // Lxkr.it() -> Lanqh.bm (MEDIA_GEN_MODULAR_INPUT_SUPPORT) & Lbpbf.M (GIF-aware UI) / Lbird / Lbpby
            case "45771995": // Lxkr.lb() -> Lanqh.bk (VIDEO_GENERATION_WITH_AI_CREDITS)
            case "45748996": // Lxkr.kO() -> Lanqh.aW (VIDEO_GENERATION_TEMPLATE_PICKER)
            case "45755070": // Lxkr.kV() -> Lanqh.bd (VIDEO_GENERATION_TEMPLATES_INPUT_COMPANION)
            case "45755071": // Lxkr.kX() -> Lanqh.bf (KALLO_DOWNLOAD_OPTIONS)
            case "45806994": // Lxkm.lt() -> Lbqmh.ap (video thumbnail share button) & Lbpbf.H
            case "45849928": // Lxjy.jc() -> Lbqov.v & Lbqmh.aq (video player share icon)
            case "45880374": // Lxjy.iU() -> Lbqnq.c & Lbqmv.j (video/media download notification)
                return 1;
            default:
                return -1;
        }
    }
}
