# Fingerprints: what survives a YouTube VR update

A fingerprint is how the patcher finds code in an app whose names R8 **reassigns on every
release**. It matches on structure instead of names: literals the method uses, its shape (opcodes,
callers, field accesses), framework references, access flags, parameter/return types.

So a fingerprint survives an update only if it anchors on something R8 cannot rename:

| stable anchor | why |
|---|---|
| **framework / library references** — `Landroid/widget/TextView;->setText`, cronet's `org/chromium/net/…` | outside the app, so R8 cannot rename them |
| **generated proto types** — `com.google.protos.…StreamingDataOuterClass$StreamingData` | protoc's names are not obfuscated |
| **protocol literals** — `"youtubei/v1"`, `"ump"` | server-side paths, not app names |
| **unobfuscated app classes** — the manifest `Application`, `…/media/player/exo2/platypus/…` | usually kept readable |
| **strings the app itself shows/logs** | rewritten only if the feature changes |

What does **not** survive: any `definingClass = "Loqx;"`, `parameters = listOf("Lonu;")` or
`returnType = "Lonm;"` — those are the *current* obfuscation map.

## A green run is NOT proof that the right method was patched

Measured, not theorised: dropping one constraint from the `oqb` predicate made it match the sibling
two-parameter constructor as well, and the patcher attached the injected hook to **that** one while
still reporting `Applied: Extension`, exit 0, and an empty `failedPatches`. Ambiguity is silent, and
it does not necessarily pick the method you meant.

So after any fingerprint change, verify *which* method was modified:

1. Apply the bundle with diagnostics on, so diagnostics-gated fingerprints (the innertube one) are
   exercised too:
   `java -jar morphe-desktop-<version>-all.jar patch --patches patches-<version>.mpp -OenableDiagnostics=true --enable Extension -o out.apk youtube-vr.apk`
2. Extract the last `classes*.dex` from `out.apk` and decompile it (jadx).
3. Confirm the injected calls are in the expected methods **and** that the set of patched classes is
   unchanged. At 1.88.10 that set is:

   ```
   agtm, axe, CronetUrlRequestContext, fna, gtu, mkz, muf, muk, ocn, oqb, oth,
   PlatypusEnablingManager, PlaybackAgnosticUserPreferences, pqy, sfp, tyj, YouTubeVrTikTokRoot_Application
   ```

   plus the extension's own classes. `oqb` is the case to watch: the hook must be at instruction 0
   of the **one-parameter** constructor, not the two-parameter sibling. For `pqy`, the patch's own
   edit must be visible as `this.c = false;` (the `instance-of` replaced by `const/4`).

   At 1.90.05 (re-derived 2026-11-01) the same bundle changes exactly 33 classes, verified two
   ways with a bytecode diff against the stock dex (the `smali-dexlib2` harness described at the
   bottom of this file): the set is role-for-role identical to the same bundle's 1.89.09 set, and
   the method-level dump shows each hook at instruction 0 of the intended method. The 1.90.05 name
   map, where it differs from 1.89.09:

   | 1.89.09 | 1.90.05 | hook |
   |---|---|---|
   | `Lahip;` | `Lahie;` | user-agent spoof |
   | `Laxg;` | `Laxe;` | DataSpec build (method `a()` kept; `Laxe;` is a name reused from an older release) |
   | `Lcfr;` | `Lcfq;` | Extension settings-bridge hook and the settings-panel hide hook (`ModSettingsUi.onSettingsHidden`) |
   | `Lfnf;` | `Lfna;` | skip-ad countdown (method `b(I)` kept; `Lfna;` is a reused name, measured on both dexes) |
   | `Lgan;` | `Lgai;` | SponsorBlock skip-card bridge host (`Lgai;` is a reused name, measured on both dexes) |
   | `Lgum;` | `Lguk;` | skip-Ad-button ctor (the SkipButtonCard anchor; its `b(I)` is a countdown site too in 1.90.05) |
   | `Lguo;` | `Lgum;` | seek-bar binder |
   | `Lmht;` | `Lmit;` | **ad-slot accessors** (see below) |
   | `Lmml;` | `Lmnd;` | PlayerBytes layout bootstrap |
   | `Lmvt;` | `Lmwk;` | PlayerBytes slot detector |
   | `Lmvy;` | `Lmwp;` | ad-break renderer |
   | `Lnqu;` | `Lnrk;` | QUIC engine gate |
   | `Loem;` | `Lofe;` | version spoofs |
   | `Lory;` | `Losz;` | streaming-data ctor (the `oqb` successor; still the **one-parameter** ctor of `Lzlo;`) |
   | `Lovc;` | `Lowe;` | innertube URI builder |
   | `Lpsx;` | `Lpua;` | media-data-source ctor (the `"ump"` literal) |
   | `Lpye;` | `Lpyf;` | events delegator (`onSeeked`/`onPlaying`/…). **`Lpyf;` names the *wrapper* in 1.89.09 and the *delegator* in 1.90.05** — the two names rotate between the roles |
   | `Lpyf;` | `Lpyg;` | player wrapper (SponsorBlock hooks + the three generated bridges; interface now `Lqji;`, enum `Labnu;`) |
   | `Lshw;` | `Lshx;` | playability |
   | `Lubk;` | `Lubp;` | ad-break request |
   | `Lscr;` | unchanged | video-quality ctor (the class name is the same on 1.89.09 and 1.90.05) |

   **The ad-slot accessors moved house in 1.90.05**: the placements field now lives on
   **StreamingData**, not on the player response. The pair is `Lmit;->c(Lzlo;)Lvpn;` /
   `Lmit;->d(Lzlo;Ljava/util/List;)Lvpn;` in the same utility class as the CISA lookup helper the
   hooked detector calls; both read `Lzlo;->n:Lwzv;` (1.88.10 read `Lzjp;->n:Lwxq;` off the player
   response). 1.89.09 still reads `Lzmj;->n:Lxau;` (`Lmht;->k` / `l`). The 1.90.05 caller pattern
   is unchanged: `d` 3x from the neutered bootstrap (`mnd.a`) and 3x from the unhooked reader
   (`mtb.r`), `c` as the shorthand. Measured: exactly one static method app-wide per shape. The
   slot-list singleton the injected early return hands back is `Lvul;->a:Lvpn;`, mined from the
   renderer method and returned with `sget-object`.

   With **SponsorBlock** enabled (it is `default = true`, so default runs include it), the set
   gains exactly three classes. At 1.88.10 those are `pwe` (the loadVideo/seek hooks + the three
   generated bridge methods), `pwd` (the onSeeked hook) and `ablw` (the seek-source enum). The
   1.88.10 bridge bodies read `iget-object Lpwe;->a:Lqhg;` → `invoke-interface Lqhg;->e()J` /
   `->g()J` / `->F(J, Lablw;)V` with `sget-object Lablw;->a:Lablw;`. At 1.90.05 the same three
   roles are `pyg`, `pyf` and `abnu`: `iget-object Lpyg;->a:Lqji;` → `invoke-interface Lqji;->e()J`
   / `->g()J` / `->F(J, Labnu;)V`, and the enum constant is the field `Labnu.<clinit>` stores after
   `SEEK_SOURCE_UNKNOWN`. Read the patched dex back with the `Inspect dump` harness before trusting
   a green run.

   At 1.91.10 (re-derived 2026-11-10) the bundle changes **33** classes with diagnostics on (32
   without — the 33rd is `Loys;`, the diagnostics-gated innertube route log), verified with
   `VerifyPatched` against the same harness discipline: role-for-role identical to the 1.90.05
   set, each hook at instruction 0 of the intended method, and the two injected early returns
   and the three generated bridges read back correct. The 1.91.10 name map, where it differs
   from 1.90.05:

   | 1.90.05 | 1.91.10 | hook |
   |---|---|---|
   | `Lahie;` | `Lahlx;` | user-agent spoof |
   | `Laxe;` | `Laxl;` | DataSpec build (method `a()` kept) |
   | `Lcfq;` | `Lcge;` | the extension settings-bridge hide hook (`h()`); the panel-hide hook lives here too |
   | `Lfna;` | `Lfod;` | skip-ad countdown 1 (`b(I)` kept) |
   | `Lfnk;` | `Lfon;` | parallel settings-stack fragment (`W` relabel + `aD` wiring skip) |
   | `Lfqa;` | `Lfrf;` | parallel settings click handler (`aC`) |
   | `Lfzg;` | `Lgas;` | live-stack holder: the `(Class, Bundle)` swap (`aI`), the view-created callback (`ad(View, Bundle)`, now carrying `onSettingsShown`), and the two generated back bridges |
   | `Lfyq;` | `Lgac;` | live-stack fragment (`W`, added `aC`, `aD`) |
   | `Lgai;` | `Lgbv;` | skip-card bridge host (`YtvrSbMakeSkipCard` / `YtvrSbSkipCardVisible` added) |
   | `Lguk;` | `Lgwe;` | skip-Ad-button ctor + skip-ad countdown 2 |
   | `Lgum;` | `Lgwg;` | seek-bar binder |
   | `Lmit;` | `Lmiq;` | **ad-slot accessors**: `Lmiq;->o(Lzoh;)Lvsm;` / `->p(Lzoh;Ljava/util/List;)Lvsm;`, both reading `Lzoh;->n:Lxcp;` (the StreamingData placements field). Caller pattern as before: `p` 3x from the neutered bootstrap (`Lmow;->a`) and 3x from the unhooked reader (`Lmuw;->r`); `o` is the shorthand. The empty-list singleton the early return hands back is `Lvxk;->a:Lvsm;` |
   | `Lmnd;` | `Lmow;` | PlayerBytes layout bootstrap |
   | `Lmwk;` | `Lmye;` | PlayerBytes slot detector |
   | `Lmwp;` | `Lmyj;` | ad-break renderer (reads placements through the player-response interface, `Lovv;->F()Ljava/util/List;` — the same shape 1.90.05 had as `Lotg;->F()`) |
   | `Lnrk;` | `Lntd;` | QUIC engine gate |
   | `Lofe;` | `Lohk;` | version spoofs |
   | `Losz;` | `Lovo;` | streaming-data ctor (`<init>(Lzoh;)`, the one-parameter `oqb` successor; both hooks verified at instruction 0) |
   | `Lowe;` | `Loys;` | innertube URI builder |
   | `Lpua;` | `Lpwp;` | media-data-source ctor (the `"ump"` literal) |
   | `Lpyf;` | `Lqak;` | events delegator: `x(JLabqq;)` onSeeked, `m()` paused, `z()` stopped — and `r(Lqdx;)` playing, whose log literal grew to **`onPlaying(role=%s)`** (1.90.05: `onPlaying()`). The playing hook's fingerprint matches either literal; the injected call passes no arguments, so it is identical on both shapes |
   | `Lpyg;` | `Lqal;` | player wrapper: `k(Lqdn;)` loadVideo, `p(JLabqq;)` seek — **and the time-info snapshot is now `f(Ljava/lang/String;)Lqov;`, not a no-arg method**: 1.91.10 grew a snapshot *cache* into it (a backend lookup, two `ConcurrentMap.put`s and a comparison read), so the method holds 12 interface calls where 1.90.05 held 8, and its first `iget-object` is the cache's state object rather than the backend field. The mining therefore collects the eight accessors from the window that ends at the TimeInfo factory call instead of scanning the whole method. Backend interface `Lqlo;`, seek-source enum `Labqq;` |
   | `Lscr;` | `Lsff;` | video-quality ctor (`instance-of` → `const/4` rewrite visible in the patched dex) |
   | `Lshx;` | `Lskj;` | playability |
   | `Lubp;` | `Lueg;` | ad-break request |
   | seek-bar ids `0x7f0b0a3b/3c/3d/3e/41/42` | `0x7f0b0a3e/3f/40/41/44/45` | `SEEKBAR_SETS` (public.xml names: seekbar/bg/buffered/container/position/thumb) |
   | settings xml ids `0x7f180013` / `0x7f180011` | **unchanged** | `SETTINGS_PREFS_IDS` |
   | `Lvul;->a:Lvpn;` | `Lvxk;->a:Lvsm;` | the renderer's empty-list singleton (mined, no code change) |

   The 1.89.09 target was dropped in the same change (support policy: the latest two normal
   targets), together with its fingerprint branches: `Lmht;->k/l` (the ad-slot accessors) and
   the `0x7f0b0a39...` seek-bar id set.

   At 1.92.11 (re-derived 2026-11-22) the bundle changes **32** classes with default options
   (33 with diagnostics — the 33rd is `Lowv;`, the diagnostics-gated innertube route log),
   verified with `VerifyPatched` against the same harness discipline: role-for-role identical
   to the 1.91.10 set apart from the seek hook, each hook at instruction 0 of the intended method,
   the two injected early returns and the three generated bridges read back correct, and the full audit clean
   against the generated `tools/dexaudit/roles/1.92.11.json` (29 sites: the 28-site 1.91.10 set plus
   the seek hook). The 1.92.11 name map, where it differs from 1.91.10:

   | 1.91.10 | 1.92.11 | hook |
   |---|---|---|
   | `Lahlx;` | `Lahts;` | user-agent spoof |
   | `Laxl;` | `Laxo;` | DataSpec build (method `a()` kept) |
   | `Lcge;` | `Lcgp;` | the extension settings-bridge hide hook (`h()`); the panel-hide hook lives here too |
   | `Lfod;` | `Lfob;` | skip-ad countdown 1 (`b(I)` kept) |
   | `Lfon;` | `Lfol;` | parallel settings-stack fragment (`W` relabel + `aD` wiring skip) |
   | `Lfrf;` | `Lfrd;` | parallel settings click handler (`aC`) |
   | `Lgao;` | `Lgap;` | live-stack settings click handler (`aC`; its `const-class` opens `Lgad;`, and its holder field `Lgap;->as:Lgas;` supplies the type the Addendum-18 discriminator requires the route target's title method to read — `Lgad;->W` reads `Lgad;->at:Lgas;`, while `Lfol;->W` reads the peer `Lfor;->a:Lfol;` and does not read a `Lgas` field). This row was missing from the 1.92.11 map as first written, and its 1.90.05→1.91.10 predecessor (`fzc`→`gao`) is missing from the 1.91.10 map above for the same reason: the click-handler pair is documented in Addendum 17's tables, and only these two per-version maps need the explicit row |
   | `Lgac;` | `Lgad;` | live-stack fragment (`W`, `aC`, `aD`) |
   | `Lgas;` | unchanged | live-stack holder: the `(Class, Bundle)` swap (`aI`), the view-created callback (`ad(View, Bundle)`, carrying `onSettingsShown`), and the two generated back bridges |
   | `Lgbv;` | unchanged | skip-card bridge host (`YtvrSbMakeSkipCard` / `YtvrSbSkipCardVisible`) |
   | `Lgwe;` | `Lgxj;` | skip-Ad-button ctor + skip-ad countdown 2 |
   | `Lgwg;` | `Lgxl;` | seek-bar binder (`e(JJJJ)` is the timeline; `k(JJJJ)` is the untouched bridge, same shape as every build since 1.88.10) |
   | `Lmiq;` | `Lmhq;` | **ad-slot accessors**: `Lmhq;->i(Lzrq;)Lvue;` / `->j(Lzrq;Ljava/util/List;)Lvue;`, both reading `Lzrq;->n:Lxfh;` (the StreamingData placements field). Caller pattern unchanged a third time: `j` 3x from the neutered bootstrap (`Lmmb;->a`) and 3x from the unhooked reader (`Lmsa;->r`), plus its sibling `m` (the CISA lookup) and one extra reader (`Lmrz;->get`); `i` is the shorthand. Measured (`Probe192b`): exactly one static method app-wide per shape. The empty-list singleton the early return hands back is `Lvyi;->a:Lvue;`, the renderer's one load-and-immediately-return field |
   | `Lmow;` | `Lmmb;` | PlayerBytes layout bootstrap |
   | `Lmye;` | `Lmvj;` | PlayerBytes slot detector |
   | `Lmyj;` | `Lmvo;` | ad-break renderer |
   | `Lntd;` | `Lnqk;` | QUIC engine gate |
   | `Lohk;` | `Loez;` | version spoofs (left cell corrected 2026-12-07, caught by FingerprintsNameMapTest: `Lofe;` was the stale 1.90.05 name; measured: the class holding `pref_override_build_version_name` is `Lohk;` on the 1.91.10 dex and `Loez;` on the 1.92.11 dex) |
   | `Lovo;` | `Lotp;` | streaming-data ctor (`<init>(Lzrq;)`, the one-parameter successor; both hooks verified at instruction 0; a two-parameter overload exists and is not matched) |
   | `Loys;` | `Lowv;` | innertube URI builder (`l()`, diagnostics-gated: the 33rd class) |
   | `Lpwp;` | `Lpuu;` | media-data-source ctor (the `"ump"` literal) |
   | `Lqak;` | `Lpyj;` | events delegator: `x(JLabvg;)` onSeeked, `m()` paused, `z()` stopped, `r(...)` playing |
   | `Lqal;` | `Lpyk;` | player wrapper: `k(Lqbp;)` loadVideo, `p(JLabvg;)` seek — and the time-info snapshot is still `f(Ljava/lang/String;)` with the 1.91.10 cache shape (12 interface calls; the mining window that ends at the TimeInfo factory call is unchanged) |
   | `Lsff;` | `Lsel;` | video-quality ctor (`instance-of` → `const/4` rewrite visible in the patched dex) |
   | `Lskj;` | `Lsjo;` | playability |
   | `Lueg;` | `Lues;` | ad-break request |
   | seek-bar ids `0x7f0b0a3e/3f/40/41/44/45` | `0x7f0b0a1f/20/21/22/25/26` | `SEEKBAR_SETS` (public.xml names: seekbar=0x7f0b0a1f, bg=0x7f0b0a20, buffered=0x7f0b0a21, container=0x7f0b0a22, position=0x7f0b0a25, thumb=0x7f0b0a26; the whole window moved down ~0x1f, so the new set shares no id with either older set) |
   | settings xml ids `0x7f180013` / `0x7f180011` | **unchanged** | `SETTINGS_PREFS_IDS` |
   | `Lvxk;->a:Lvsm;` | `Lvyi;->a:Lvue;` | the renderer's empty-list singleton (mined, no code change) |

   The 1.92.11 target was flipped to a **normal** (verified) target on 2026-11-22, the same day
   it was re-derived: the device check passed on the first install — launch clean with an empty
   crash buffer and no Guardian block, `SponsorBlock: playing` (onPlaying), the spoof accepted
   (`player http=200 bytes=44247` → `ad slots: the app's response carries none (size=0)`), zero
   `skip-ad countdown` lines, the SponsorBlock fetch and seekbar markers working, and the
   on-device seekbar dump naming the new id set (0x7f0b0a22 container / 0x7f0b0a1f track /
   0x7f0b0a25 position / 0x7f0b0a21 buffered / 0x7f0b0a26 thumb, with 0x7f0b0a20 as the played
   bar's first sibling). The flip dropped the 1.90.05 target in the same change, together with
   its fingerprint branches (`Lmit;->c/d`, the ad-slot accessors) and the `0x7f0b0a3b...`
   seek-bar id set.

   At 1.93.10 (re-derived 2026-12-07) the bundle changes **32** classes with default options
   (33 with diagnostics — the 33rd is `Lonh;`, the diagnostics-gated innertube route log),
   verified with `VerifyPatched`: role-for-role identical to the 1.92.11 set, the full audit
   clean against the generated `tools/dexaudit/roles/1.93.10.json` (29 sites since the seek hook;
   same set as 1.92.11), and the bare `check-apk` gate green for both supported APKs. Three anchors
   broke, and one of them is structural:

   - **The ad-slot accessors renamed a fourth time AND moved house**: `Llvb;->f(Lzmk;)Lvon;` /
     `->g(Lzmk;Ljava/util/List;)Lvon;` — `Llvb;` is the Cronet/network utility the CISA detector
     (`Lmkt;->a(Lokf;)Z`) calls now, not a dedicated ad-scheduling class. Both read
     `Lzmk;->n:Lwzu;`. The caller pattern is unchanged a fourth time: `g` 3x from the neutered
     bootstrap (`Lmbi;->a`) and 3x from the unhooked reader (`Lmhi;->r`), plus sibling `j`; `f`
     is the shorthand. Measured (`Probe193b`): exactly one static app-wide per shape. The
     renderer's empty-list singleton is `Lvsr;->a:Lvon;`.
   - **`PlatypusEnablingManager` is gone.** Six releases of readable library class ended: the
     class left the `platypus` package entirely, and its nested `DecisionWithReason` enum became
     the top-level `Lpyp;`. The SABR decision survives as `Lcfv;->Q(Lojv;Loka;):Lpyp;` with the
     documented body structure intact (first a no-arg boolean on parameter 0 — the forced-SABR
     flag this patch neutralises — then `Loka;->C()Z` the premium test, then the disable branch,
     and the same `Optional.isEmpty()`/`Uri.getAuthority()` noise calls). The fingerprint keys
     on `returnType == "Lpyp;"` + two parameters, measured as the app's only `Lpyp;`-returning
     method outside the enum itself (`Probe193e`). The re-derivation recipe, if it moves again:
     the enum holding `DISABLED_BY_SABR_STREAMING_URI` (a stable protocol-constant name), then
     the sole external method returning it.
   - **The seek-bar binder changed shape**: `Lgrq;-><init>(View, Lgqp;, Lipf;, Z, Lgjo;, Lfvz;)`
     — six parameters, down from eight — with the id window moved up ~0x2b (`0x7f0b0a4a`
     seekbar … `0x7f0b0a51` thumb; bg `0x7f0b0a4b` layout-only as always). `e(JJJJ)` remains the
     timeline (setLayoutParams) and `k(JJJJ)` the untouched 2-insn bridge, same as every build
     since 1.88.10.
   - Also moved: the skip-card bridge host (`Lgbv;` → **`Lfuh;`**, the app's `youtubevrjni`
     activity base — `YtvrSbMakeSkipCard`/`YtvrSbSkipCardVisible` live there now, found by
     scanning the patched dex for `Ytvr*` methods in non-extension classes); the two settings
     back bridges stay on the live holder (`Lftf;`, `YtvrSbScreenClass`/`YtvrSbGoBack`).

   The 1.93.10 name map, where it differs from 1.92.11:

   | 1.92.11 | 1.93.10 | hook |
   |---|---|---|
   | `Lahts;` | `Lahsl;` | user-agent spoof |
   | `Laxo;` | `Laur;` | DataSpec build (method `a()` kept) |
   | `Lcgp;` | `Lcbx;` | the extension settings-bridge hide hook (`h()`) |
   | `PlatypusEnablingManager;` | `Lcfv;` | SABR decision (`Q(Lojv;Loka;)` → `Lpyp;`; see above) |
   | `Lfob;` | `Lfhm;` | skip-ad countdown 1 (`b(I)` kept) |
   | `Lfol;` | `Lfhw;` | parallel settings-stack fragment (`W`, `aD`) |
   | `Lfrd;` | `Lfkp;` | parallel settings click handler (`aC`; opens `Lfhw;` through the peer `Lfkr;->c`) |
   | `Lgad;` | `Lfsq;` | live-stack fragment (`W`, `aC`, `aD`; reads holder `Lftf;`) |
   | `Lgas;` | `Lftf;` | live-stack holder (`ad`/`onSettingsShown`) + the two back bridges |
   | `Lgap;` | `Lftc;` | live-stack settings click handler (`aC`; opens `Lfsq;`, reads own holder field `as:Lftf;`) |
   | `Lgbv;` | `Lfuh;` | skip-card bridge host (the `youtubevrjni` activity base) |
   | `Lgxj;` | `Lgrn;` | skip-Ad-button ctor + skip-ad countdown 2 |
   | `Lgxl;` | `Lgrq;` | seek-bar binder (6-param ctor; `e` timeline, `k` bridge) |
   | `Lmiq;`/`Lmhq;` | `Llvb;` | ad-slot accessors `f`/`g` (fourth rename, new host class) |
   | `Lmow;`/`Lmmb;` | `Lmbi;` | PlayerBytes layout bootstrap |
   | `Lmye;`/`Lmvj;` | `Lmkt;` | PlayerBytes slot detector |
   | `Lmyj;`/`Lmvo;` | `Lmkx;` | ad-break renderer |
   | `Lntd;`/`Lnqk;` | `Lngf;` | QUIC engine gate |
   | `Lohk;`/`Loez;` | `Lnva;` | version spoofs |
   | `Lovo;`/`Lotp;` | `Lojy;` | streaming-data ctor (`<init>(Lzmk;)`) |
   | `Loys;`/`Lowv;` | `Lonh;` | innertube URI builder (`l()`, diagnostics-gated) |
   | `Lpwp;`/`Lpuu;` | `Lplr;` | media-data-source ctor (the `"ump"` literal) |
   | `Lqak;`/`Lpyj;` | `Lppj;` | events delegator (`m`/`r`/`x`/`z`) |
   | `Lqal;`/`Lpyk;` | `Lppk;` | player wrapper (`k` loadVideo, `f` snapshot, the three bridges) |
   | `Lsff;`/`Lsel;` | `Lryj;` | video-quality ctor |
   | `Lshx;`/`Lskj;`/`Lsjo;` | `Lsdg;` | playability |
   | `Lubp;`/`Lueg;`/`Lues;` | `Ltyv;` | ad-break request (`q`) |
   | seek-bar ids `0x7f0b0a1f/20/21/22/25/26` | `0x7f0b0a4a/4b/4c/4d/50/51` | `SEEKBAR_SETS` |
   | settings xml ids `0x7f180013` / `0x7f180011` | **unchanged** | `SETTINGS_PREFS_IDS` |
   | `Lvyi;->a:Lvue;` | `Lvsr;->a:Lvon;` | the renderer's empty-list singleton (mined) |

   The 1.93.10 target was flipped to a **normal** (verified) target on 2026-12-14, the same week it
   was re-derived: the device check passed on the first install — launch clean with an empty crash
   buffer and no Guardian block, `SponsorBlock: playing` (onPlaying), the spoof accepted
   (`augment: spoofed streamingData` → `ad slots: the app's response carries none (size=0)`), the
   SponsorBlock fetch and seekbar markers working (`bridges resolved on ppk`), and the on-device
   seekbar dump naming the new id set (0x7f0b0a4d container / 0x7f0b0a4a track / 0x7f0b0a50
   position / 0x7f0b0a4c buffered / 0x7f0b0a51 thumb, with 0x7f0b0a4b as the played bar's first
   sibling). The flip dropped the 1.91.10 target in the same change, together with its fingerprint
   branches (`Lmiq;->o/p`, the ad-slot accessors) and the `0x7f0b0a3e...` seek-bar id set.

   At 1.94.08 (re-derived 2026-12-16) the bundle patches a 29-site set with default options (30
   with diagnostics — the 30th is `Lorz;->l()`, the diagnostics-gated innertube route log),
   verified with the full audit clean against the generated
   `tools/dexaudit/roles/1.94.08.json` (29 sites, same set as 1.93.10), and the bare `check-apk`
   gate green for all three APKs then supported (the flip below drops 1.92.11). The re-derivation
   measured clean with the scratch
   `Probe194` harness (`build/probe`, per-pass convention): every stable literal
   (`MedialibPlayer.*`, `youtubei/v1`, `"ump"`, `developer_settings`, `Developer Settings`,
   `skip-ad-button`, `SEEK_SOURCE_UNKNOWN`, the CISA and PlayerAds and AdBreakResponse log
   templates, the playability logger) still occurs exactly where its fingerprint expects, so only
   the four per-version anchors moved:

   - **The ad-slot accessors renamed a fifth time, in place**: `Lmap;->h(Laaag;)Lwas;` /
     `->i(Laaag;Ljava/util/List;)Lwas;`, both reading `Laaag;->n:Lxmw;`. `Laaag;` is the new
     wrapper holding the generated StreamingData proto (at field `h` — the proto-holding wrapper
     chain is `Lzmk;` → `Laaag;`), the slot-list type is `Lwas;`, and the renderer's empty-list
     singleton is `Lwew;->a:Lwas;`. The caller pattern is unchanged a fifth time: `i` is called by
     the neutered layout bootstrap (`Lmfe;->a`, which holds the `PlayerAds count` literal) and the
     unhooked reader (`Lmle;->r`), plus its own sibling `l` (the CISA lookup, called by the
     detector `Lmoo;->a(Loov;)Z`); `h` is the shorthand. Measured (`Probe194 placements`):
     exactly one static method app-wide per shape. The patched dex carries the injected
     `sget-object Lwew;->a:Lwas;` + `return-object` at instruction 0 of both.
   - **The SABR decision renamed both halves again**: the enum became `Lqhy;` and the decision is
     `Lbb;->ad(Lool;Looq;)Lqhy;` — again the app's only `Lqhy;`-returning method outside the enum
     (measured, `Probe194 sabrenum`), with the documented body intact: `Lool;->as()Z` the
     forced-SABR flag on parameter 0 first, `Looq;->C()Z` the premium test on parameter 1, then
     `Lool;->an()Z` the disable branch, and the same `Optional.isEmpty()`/`Uri.getAuthority()`
     noise calls. `Lbb;` is this release's shortest-name allocation for what `Lcfv;` was.
   - **The seek-bar binder grew a seventh parameter**: `Lguo;-><init>(View, Lgto;, Lisl;, Z,
     Lgmp;, Lfxm;, BooleanSupplier)` — the id window moved up ~0x5f (`0x7f0b0aa9` seekbar …
     `0x7f0b0ab0` thumb; bg `0x7f0b0aaa` layout-only as always) and the ctor now also binds the
     new `seekbar_hover_thumb` (`0x7f0b0aae`). `e(JJJJ)` remains the timeline (three
     `setLayoutParams` calls) and the class no longer has a synthetic `(J J J J)V` bridge at all
     (its `k` is `()V` now) — the layout call is still what separates the timeline, so nothing
     keyed on the bridge. `Lguo;` is a *reused* name (it was the 1.89.09 binder — 1.90.05's
     was `Lgum;`), the same recycling the DataSpec and skip-countdown names have shown.
   - Also moved: the streaming-data ctor is `Looo;-><init>(Laaag;)` (the one-parameter ctor
     writing the proto into its own field; the two-parameter sibling untouched in the patched
     dex), the skip-card bridge host (`Lfuh;` → **`Lfvt;`**, the activity base —
     `YtvrSbMakeSkipCard`/`YtvrSbSkipCardVisible` defined there in the patched dex), and the
     settings stacks renamed wholesale with their roles **crossed relative to their 1.93.10
     names' intuition** (the same trap 1.93.10 noted): the *live* handler is `Lful;` (reads its
     own holder-typed field `ap:Lfur;`, opens `Lfty;`), the *parallel* handler is `Lflk;`
     (reaches its holder through the peer `Lflm;->c:Lflk;`, opens `Lfiq;`). The Addendum-18
     discriminator still picks the live stack by the route target's title method reading a
     holder-typed field (`Lfty;->W` reads `Lfty;->aq:Lfur;`). The two back bridges stay on the
     live holder (`Lfur;`, `YtvrSbScreenClass`/`YtvrSbGoBack`).

   The 1.94.08 name map, where it differs from 1.93.10:

   | 1.93.10 | 1.94.08 | hook |
   |---|---|---|
   | `Lahsl;` | `Laikb;` | user-agent spoof |
   | `Lfhm;` | `Lfid;` | skip-ad countdown 1 (`b(I)` kept) |
   | `Laur;` | `Laux;` | DataSpec build (method `a()` kept) |
   | `Lcbx;` | `Lccg;` | the extension settings-bridge hide hook (`h()`) |
   | `Lcfv;` | `Lbb;` | SABR decision (`Q(Lojv;Loka;)` → `ad(Lool;Looq;)`; enum `Lpyp;` → `Lqhy;`) |
   | `Lfhw;` | `Lfiq;` | parallel settings-stack fragment (`W`, `aD`) |
   | `Lfkp;` | `Lflk;` | parallel settings click handler (`aC`; peer `Lflm;->c:Lflk;`) |
   | `Lfsq;` | `Lfty;` | live-stack fragment (`W` reads own holder field `aq:Lfur;`) |
   | `Lftc;` | `Lful;` | live-stack settings click handler (`aC`; own holder field `ap:Lfur;`) |
   | `Lftf;` | `Lfur;` | live-stack holder (`ad`/`onSettingsShown`) + the two back bridges |
   | `Lfuh;` | `Lfvt;` | skip-card bridge host (the `youtubevrjni` activity base) |
   | `Lgrn;` | `Lgul;` | skip-Ad-button ctor + skip-ad countdown 2 (`b(I)` kept) |
   | `Lgrq;` | `Lguo;` | seek-bar binder (7-param ctor; `e` timeline; no `(J J J J)V` bridge this build) |
   | `Llvb;` | `Lmap;` | ad-slot accessors `f`/`g` → `h`/`i` (fifth rename; wrapper `Laaag;`, list `Lwas;`) |
   | `Lmbi;` | `Lmfe;` | PlayerBytes layout bootstrap |
   | `Lmkt;` | `Lmoo;` | PlayerBytes slot detector |
   | `Lmkx;` | `Lmos;` | ad-break renderer |
   | `Lngf;` | `Lnki;` | QUIC engine gate |
   | `Lnva;` | `Lnzp;` | version spoofs |
   | `Lojy;` | `Looo;` | streaming-data ctor (`<init>(Laaag;)`) |
   | `Lonh;` | `Lorz;` | innertube URI builder (`l()`, diagnostics-gated) |
   | `Lplr;` | `Lpvb;` | media-data-source ctor (the `"ump"` literal) |
   | `Lppj;` | `Lpyu;` | events delegator (`m`→`n` paused, `r`→`s` playing, `x`→`y` seeked, `z`→`A` stopped) |
   | `Lppk;` | `Lpyv;` | player wrapper (`k` loadVideo, `p` seek, `f` snapshot — still `f(Ljava/lang/String;)` with the 12-interface-call cache shape) |
   | `Lryj;` | `Lsie;` | video-quality ctor |
   | `Lsdg;` | `Lsnb;` | playability |
   | `Ltyv;` | `Lukp;` | ad-break request (`q` → `p`) |
   | seek-bar ids `0x7f0b0a4a/4b/4c/4d/50/51` | `0x7f0b0aa9/aa/ab/ac/af/b0` | `SEEKBAR_SETS` |
   | settings xml ids `0x7f180013` / `0x7f180011` | **unchanged** | `SETTINGS_PREFS_IDS` |
   | `Lvsr;->a:Lvon;` | `Lwew;->a:Lwas;` | the renderer's empty-list singleton (mined) |

   The 1.94.08 target was flipped to a **normal** (verified) target on 2026-12-16, the same day it
   was re-derived: the device check passed on the first install of the fixed build — launch clean
   with an empty crash buffer and no Guardian block, `SponsorBlock: playing` (onPlaying), the spoof
   accepted (`player http=200 bytes=43712` → `augment: spoofed streamingData` → `ad slots: the
   app's response carries none (size=0)`), **zero** `skip-ad countdown` lines, the SponsorBlock
   fetch and seekbar markers working (`bridges resolved on pyv`), and the on-device seekbar dump
   naming the new id set (0x7f0b0aac container / 0x7f0b0aa9 track / 0x7f0b0aaf position /
   0x7f0b0aab buffered / 0x7f0b0ab0 thumb, with 0x7f0b0aaa as the played bar's first sibling).
   The flip dropped the 1.92.11 target in the same change, together with its fingerprint
   branches (`Lmhq;->i/j`, the ad-slot accessors; the readable `PlatypusEnablingManager` SABR
   branch; the 8-parameter binder bound) and the `0x7f0b0a1f...` seek-bar id set.

   **One extension-side fix shipped the same evening, for both supported versions**: the first
   1.94.08 install passed every launch/playing/ad check, but a fast-forward looped on buffering --
   the app implements a scrub as `MedialibPlayer.loadVideo(positionMs=…)`, a fresh prepare the
   wrapper-**seek** funnel's cache drop never sees, so each retry re-assigned the cached,
   already-read URL set (342 `loadVideo` retries in one capture). The drop moved to
   `SpoofStreams.onPlaybackRestart()` (retiring the `onSeekTriggered` name) and is injected at
   instruction 0 of BOTH funnels -- the seek method and the one-parameter loadVideo method (the
   literal is now the shared `LOAD_VIDEO_LITERAL`, since SponsorBlockPatch mines the same method).
   The site *count* stays 29 per version (the loadVideo site already carried SponsorBlock's
   video-id capture; the inventory lists the restart drop last, which is what the roles files
   record), and both roles files were regenerated from the fix build: `Lppk;#p` / `Lpyv;#p`
   renamed calls, `Lppk;#k` / `Lpyv;#k` now recording the restart drop. Mechanism and device
   evidence in docs/SPONSORBLOCK-NOTES.md's 403-storm section.

   **One structural change shipped with 1.94.08 that was not a fingerprint**: the first patched
   build **would not open at all** — `VerifyError: Verifier rejected class …Application:
   onCreate(): [0xFFFFFFFF] register index out of range (2 >= 2)`. 1.94.08 slimmed
   `Application.onCreate` to a **two-register frame** (one local + this); 1.93.10 and older
   carried ten registers, which is why the SponsorBlock defaults block — a `const-string v1` and
   five `const v2..v6` seekbar ids feeding two multi-argument invokes — had ever verified. On the
   new frame the block named registers that did not exist *and* `const-string v1` clobbered
   `this` (read two instructions later by the stock body). The fix restructured the emission to
   **single-register instructions only**: eight `const`+`sput` pairs baking the values into
   `SponsorBlockSettings`'s new `patch*` fields (every instruction names only `v0` or `p0`),
   then one `invoke-static {p0}, …->installDefaults(Context)` — the fan-out runs in the
   extension's own Java frame. Two follow-on traps hit on the way: the fields must be **public**
   (the app class sputs into them — `IllegalAccessError` otherwise), and the fields live on
   `SponsorBlockSettings` specifically because Spotless' ratchet is per-file: editing any other
   extension file turns on that file's whole-format check and its committed-but-never-checked
   violations fail the build. Both are recorded in the emission's comment.

   The patcher's other silent traps — `parameters` semantics, comparing opcodes by enum rather than by
   the smali mnemonic, and the rest — are listed in [INTERNALS.md](INTERNALS.md).

## Conversion status (Extension patch)

| fingerprint | matches in 1.88.10 | anchor now | update-proof? |
|---|---|---|---|
| `applicationOnCreate` | `YouTubeVrTikTokRoot_Application.onCreate()` | manifest-declared class name | likely |
| `videoStreamingDataCtor` | `oqb.<init>(zjp)` | ✅ generated `StreamingDataOuterClass$StreamingData` proto + one-parameter field write — 1 match in 146,836 methods | **yes** |
| `platypusEnable` (×2) | `PlatypusEnablingManager.a/b` | readable library class; the method names and param types are not | partly |
| `dataSpecBuild` | `axe.a()` | ✅ no parameters + the class's `Uri`/`byte[]`/`int` fields read by the method itself + the eleven-argument DataSpec constructor (called as `invoke-direct/range`) — 1 match; the naive "no-arg reading a Uri, byte[] and int" anchor matches 5 methods in 3 classes | **yes** |
| `mediaDataSourceCtor` | `pqy.<init>(…)` | ✅ five parameters + the class's `"ump"` literal + `instance-of → final iput-boolean` — 1 match; the literal occurs in exactly one class | **yes** |
| `innertubeUriBuilder` | `oth.l()` | ✅ the `"youtubei/v1"` literal, unique to one class | **yes** |
| `cronetUrlRequestBuilder` | `CronetUrlRequestContext.newUrlRequestBuilder` | ✅ Chromium's own names | **yes** |
| `skipAdCountdown` (×2) | `gtu.b(int)`, `fna.b(int)` | ✅ `void(int)` writing through `TextView.setText` + `setContentDescription` (2 matches of 146,836), pinned per class by a framework call (`ViewPropertyAnimator.translationY` / `View.inflate`) | **yes** |
| SponsorBlock `loadVideo` | `pwe.j(pzj)` | ✅ the full `MedialibPlayer.loadVideo(cpn=%s …)` log literal, 1 match — **the whole string**: `holdsStringLiteral` compares exact equality, and a prefix matches nothing (the scratch harness's `contains` hides this; measured) | **yes** |
| SponsorBlock `seekTo` | `pwe.o(J, Lablw)` | ✅ the `MedialibPlayer.seekTo(positionMillis=%d)` literal (1) + `J` first parameter + the wrapper class literal | **yes** |
| SponsorBlock `onSeeked` | `pwd.u(J, Lablw)` | ✅ the `onSeeked(positionMillis=%d)` literal (1) + `J` first parameter | **yes** |
| SponsorBlock time-info snapshot | `pwe.A()` — **not hooked, mined** | ✅ wrapper class literal + a static call with the exact TimeInfo prototype `(J J J J I J J String) -> reference`: 2 matches app-wide (`pwe.A` and `qkl.<clinit>`), the class literal separates them | **yes** |
| SponsorBlock seek-source enum | `ablw.<clinit>` — **mined** | ✅ the `SEEK_SOURCE_UNKNOWN` const-string, 1 method app-wide; the field stored right after it is the constant the seek bridge loads | **yes** |
| SponsorBlock seek-bar binder | `gtw.<init>(View, …)` in 1.88.10 / `guo.<init>(View, …)` in 1.89.09 / `gum.<init>(…)` in 1.90.05 / `gwg.<init>(…)` in 1.91.10 / `gxl.<init>(…)` in 1.92.11 | ✅ **the five inlined `R.id.seekbar*` ints** (1.88.10: `0x7f0b0a23`/`a25`/`a26`/`a29`/`a2a`; 1.89.09: `0x7f0b0a39`/`a3b`/`a3c`/`a3f`/`a40`; 1.90.05: `0x7f0b0a3b`/`a3d`/`a3e`/`a41`/`a42`; 1.91.10: `0x7f0b0a3e`/`a40`/`a41`/`a44`/`a45`; 1.92.11: `0x7f0b0a1f`/`a21`/`a22`/`a25`/`a26`). The code matches the supported sets; the 1.88.10 ids are the historical anchor and are not in `SEEKBAR_SETS` | **yes** (resource ids are inlined constants; R8 cannot rename them) |
| SponsorBlock seek-bar timeline | `gtw.e(J,J,J,J)V` | ✅ same class + the `(J J J J)V` shape + a `setLayoutParams` call. The class also has a synthetic `(J J J J)V` bridge (`k`) that only forwards to `Lrve;->e`, so the layout call is what separates them — verified in the built dex, where the bridge is untouched | **yes** |
| the seek-bar ids as anchors | — | four ids: 1 method each; `R.id.seekbar` alone: 2 (`gtw.<init>` and `SeekBarPreference.a`) — hence the row above | |
| "is the player-controls view alive during playback?" | — | **Yes, it is built at launch** — an earlier note here claimed otherwise, and that was a *symptom of our own bug*: the first marker build injected `invoke-static {v0, v2, v4, v6}` into `gtw.e(JJJJ)V`, ART rejected the class (`long or double parameter at index 0 is not a pair`), and the whole watch UI failed to build, so the hook never ran. Dex 35c lists *every* register, so four longs need eight entries (it holds five) — **wide arguments require `invoke-*-range`**. Moving them into locals instead is worse: it clobbers the method's own registers and trips the same verifier |
| SponsorBlock settings-panel entry | `fyi.ad(View, Bundle)` — the panel's view-created callback | ✅ the class is the one whose inflate call references the inlined `R.layout.accounts_and_settings_fragment` id (0x7f0e0028, measured: 1 method app-wide) plus the `(Landroid/view/View;Landroid/os/Bundle;)V` shape (1 method in that class) | **yes** |

The fingerprints that were still name-bound have since been re-anchored on structure; the last
section of this file records what each one became and what it measured. What is left name-shaped,
on purpose:

| still name-shaped | why that is fine |
|---|---|
| the two `platypusEnable` method names | the class (`PlatypusEnablingManager`) is a readable library class, and the two methods are pinned by `Z` + parameter count 2 / 3 |
| the DAI URI/break pair (in the removed `StitchedAdsPatch.kt`, see below) | no discriminating shape, and that patch was off by default, so a rename failed it loudly instead of hooking the wrong method (last section) |
| `PlaybackAgnosticUserPreferences`, cronet's `CronetUrlRequestContext`, the manifest `Application` | not obfuscated names at all: library/framework types that R8 keeps |
| `R.id.seekbar_bg` (`SponsorBlockPatch.kt`) | a hand-kept *resource id*, not a name: the line view is referenced by the layout, never by code, so no fingerprint can mine it. It sits beside the five mined ids with that comment, and the overlay falls back to the played bar's parent if it resolves to nothing — so a renumbering costs the exact inset match, never a wrong hook |

To list every matcher that mentions an app type after an update -- and then judge which of them are
obfuscated names rather than framework ones:

```bash
rg -n 'definingClass = "L|parameters = listOf\("L|returnType = "L' patches/src
```

## Variants measured as NOT unique (do not re-try them)

| candidate anchor | matches |
|---|---|
| `StreamingDataOuterClass$StreamingData.getDefaultInstance()` | 7 methods |
| the `instance-of → final iput-boolean` shape alone | 8 constructors |
| `"/videoplayback"` | 48 methods across ≥5 classes |
| `setContentDescription` alone / `setText(CharSequence)` alone | 3 / 4 methods |
| `accessFlags = PUBLIC\|FINAL` filters | useless: the near misses are PUBLIC\|FINAL too |
| `Z(Context)` + the automotive feature literal, without the class fact | 2 (`avv.Y`, `ocn.c`) |
| `"MedialibPlayer.loadVideo(cpn="` (a **prefix**) against `holdsStringLiteral` | 0 — exact equality; the scratch harness's `findstring` uses `contains` and will not warn you |
| a static call returning a reference with prototype `(J,J,J,J,I,J,J,String)` | 2 (`pwe.A`, `qkl.<clinit>`) — hence the class fact |
| `SEEK_SOURCE_UNKNOWN` | 1 class (`ablw.<clinit>`) — the enum field names themselves are obfuscated, only the constant *names* are dex strings |
| the automotive feature literal alone | 9 classes of the app and its bundled libraries |
| `enableQuic` + `enableHttp2` + `setLibraryLoader` in one method | 2 (`npg.a` and `pju.a`, the second engine builder -- see the last section) |
| `List` + `oqi.F()`, the ad-break renderer's old anchor | 3 (`mqx.r`, `muk.a`, `rge.N`) |
| `PriorityQueue(int, Comparator)` alone | 10 methods; exactly one of them returns `List` |
| `Z` + one reference parameter + `Optional.isPresent()` | 12 methods |
| the `ServerStitchedDaiInfo`-returning `(J)` signature alone | 3 (`pzl` interface, `pzk` no-op, `ryi`) |
| `Uri` + `(L,J,J)` / `Z(J)`, the DAI uri and break shapes | 3 / 134 methods |
| `Z`, no parameters, in the class holding the playability logger literal, with no "has a body" check | 2 (`sfp.k` and the abstract `sfp.l`) |

## Residual durability notes

- **`platypusEnable`** — keep the readable `PlatypusEnablingManager` class and match the two
  `Z`-returning methods by parameter *count* (2 and 3) rather than by obfuscated method names and
  parameter types.
- If a `pqy` style shape ever proves brittle, its documented weaker fallback
  (`<init>` + five parameters + the `"ump"` literal) also measures unique.
- **The extension side matters as much as the fingerprint.** A durable fingerprint is useless if the
  injected code then looks up state by obfuscated name: `PotUrls` used to read `"a"`/`"d"`/`"e"` off
  the builder, and `lookup()` returns null on a miss, so after an app update the patch would keep
  applying while `normalise()` silently did nothing. It now resolves those fields **by type**
  (`Uri`, `byte[]`, and the `int` declared immediately before the body field) and logs, rather than
  silently no-ops, when the shape changes. Check the same pattern in any new hook.
- **SponsorBlock pushes this one step further: the patch *generates* the bridge methods.** The
  extension needs to call `qhg.e()` (position), `qhg.g()` (duration) and `qhg.F(J, Lablw;)` (seek)
  at tick time — none of which can be named in a fingerprint *or* resolved reflectively by shape at
  runtime (four no-arg `long` accessors sit side by side on that interface). Instead the patch mines
  the references out of the app's own bytecode at patch time: the backend field and the accessor
  order come from the TimeInfo snapshot (`pwe.A`, whose argument order its `qkl.a` call fixes), the
  seek call from the `seekTo` log literal's method, and the enum constant from the
  `SEEK_SOURCE_UNKNOWN` clinit. Three methods with **our own names** (`YtvrSbGetPositionMs`,
  `YtvrSbGetDurationMs`, `YtvrSbSeekTo`) are added to the wrapper class with those mined references
  as their bodies; the extension reflects on the *names we chose*, which R8 never sees. A rename in
  the next release is absorbed automatically as long as the fingerprints still match; a shape change
  trips the patch's `check`s and fails loudly.
- **The injected code was the last place a name survived, and `Hide ads` no longer has one.**
  Returning the app's empty-list singleton used to mean emitting `sget-object v0, Lvrm;->a:Lvmo;`
  literally: the *fingerprint* was structural, so a rename would have kept the patch applying and
  thrown `NoSuchFieldError` on the device. The patch now reads that field reference out of the
  renderer method itself -- "the static field this method loads and immediately returns", measured
  as exactly one -- so the injected instruction is whatever the app returns for the same case.
  `Collections.emptyList()` is deliberately **not** used instead: the app's own list type is not
  `java.util.List` and a caller may cast the result, which would turn a rename into a
  `ClassCastException` rather than nothing at all.

## The rule that matters when a version is not listed

A patch whose app version is not in `Constants.kt`'s `AppTarget` is **skipped, not failed** — the
patcher prints a skip, exits 0, and the output is an app with none of the fixes. Always check that
the expected patches were *applied*: `scripts/patch-and-install.ps1` asserts this
(`-RequirePatches`, by default every patch that is on by default), and `--result-file` reports the
effective option values and the applied patch list. See [VERSIONING.md](VERSIONING.md).

The step-by-step re-derivation workflow for a new version is in
the per-mechanism anchors recorded while the patches
were written are in the patch sources and their commit history.

## The re-anchoring pass: what each name-bound matcher became

Measured **before** each fingerprint was changed, against the stock 1.88.10 APK's own bytecode (5
dex files, 27,722 classes and their methods) rather than against the decompiled sources (25,093
`.java` files — the two counts differ because the dex also carries the synthetic, anonymous and
desugared classes jadx folds away). The counts come from a small `smali-dexlib2` harness over every
method of every dex, because the anchors that matter are opcode-level conjunctions — a constant
immediately before a call — and the patcher's own matcher cannot report ambiguity at all. The
harness that produced these counts was ~200 lines of `smali-dexlib2` over the dexlib2/guava jars
already in the Gradle cache — hand-written scratch under the gitignored `apk/` tree, since
removed; rewrite it from this description when a measurement needs redoing.

That "ambiguity is silent" failure mode was measured under the 1.x patcher the incident happened
on. The 2.x matcher this bundle now compiles against (`app.morphe:morphe-patcher:2.0.0`) throws on
a multi-match instead — `singleMatchOrNull` raises `PatchException` when a fingerprint resolves to
more than one method — so today an ambiguous fingerprint fails loudly. The incidents above stand
as the reason every fingerprint stays measured-unique anyway: measure the anchor, don't lean on
the throw.

"Matches" is the count for the anchor that is now in the code. Every row was then checked in the
**patched** dex: the last `classesN.dex` was extracted and its patched-class set compared with the
baseline, and the hook's position inside the intended method read at opcode level (cross-read once
with jadx on that dex alone, which agreed):

| target | anchor now | matches | was (app name) |
|---|---|---|---|
| `platypusEnable` ×2 (done earlier) | readable library class + `Z` + parameter count 2 / 3 | 1 each | obfuscated method names |
| `SpoofOsName` automotive (**patch removed 2026-10-12**: measured to propagate but not to block ads, see its KDoc in git history) | `Z(Context)` + the class holds the version-name pref key + the body holds `android.hardware.type.automotive` | 1 | `Locn;` / `c` |
| `SpoofAppVersion` name | `String(Context)` holding the pref key literal | 1 | already durable |
| `SpoofAppVersion` code | `I(Context)` in the class holding that key | 1 | `Locn;` / `a` |
| `SpoofUserAgentPackage` | `String` return + `" (Linux; U; Android "` + the `getPackageName()` call it rewrites | 1 | `Lagtm;` / `a` + full prototype |
| `DisableQuic` | **unchanged**: `Object(Object,Object)` + `youtubei.googleapis.com` + `const 1` → `enableQuic` → `move-result-object` | 1 | already name-free; the proposed conjunction measures 2 and was rejected |
| `StitchedAds` info (**patch removed 2026-10-13**: the ad is stitched into the SABR stream by the server, so no client patch can remove it — the anchors stay here as the re-derivation recipe) | `(J)` returning the generated `ServerStitchedDaiInfo` + the class holds `daistate` + the body *uses* the proto type | 1 | `Lryi;` / `b` |
| `StitchedAds` uri / break (same removal) | **left name-based on purpose** | 3 / 134 without the class name | `Lryi;` / `a` and `c` |
| Hide ads renderer | returns `List` + constructs `java.util.PriorityQueue` | 1 (of 10 such constructor sites) | `List` + `oqi.F()` + a `new-instance` window |
| Hide ads request | the log template alone, plus a "returns a reference" guard for the injected `return-object` | 1 | `Lonm;` / 13 parameters / `tyj.s` |
| Hide ads slot | `Z` + one reference parameter + the class holds the CISA literal + the body calls `isPresent()` | 1 (shape alone: 12) | `Lmuf;` / `a` + the `mgn.g` lookup |
| Ad-slot accessors | **names**, deliberately: 1.88.10: `Lmgn;` `c(Lzjp;)` and `d(Lzjp;Ljava/util/List;)`; 1.89.09: `Lmht;` `k(Lzmj;)` and `l(Lzmj;Ljava/util/List;)`; 1.90.05: `Lmit;` `c(Lzlo;)` and `d(Lzlo;Ljava/util/List;)`; 1.91.10: `Lmiq;` `o(Lzoh;)` and `p(Lzoh;Ljava/util/List;)`; 1.92.11: `Lmhq;` `i(Lzrq;)` and `j(Lzrq;Ljava/util/List;)` — all returning the slot list (`Lvmo;`/`Lvpr;`/`Lvpn;`/`Lvsm;`/`Lvue;`). Since 1.90.05 the parameter is the **StreamingData** proto, not the player response: the placements field moved (1.91.10 reads `Lzoh;->n:Lxcp;`; 1.92.11 reads `Lzrq;->n:Lxfh;`) | 2 | `Lmgn;` (1.88.10) / `Lmht;` (1.89.09) / `Lmit;` (1.90.05) / `Lmiq;` (1.91.10) / `Lmhq;` (1.92.11) |
| Ad cue-point callback | the **unobfuscated** media-interfaces name `CuePointDataProviderWrapper$NativeCallback.onCuepointList([B)` -- the server's statement of where the ad breaks are | 1 | not obfuscated |
| Hide ads layout | unchanged (the `…PlayerAds count: ` string) | 1 | already durable |
| playability adult | boxed `Boolean`, no parameters, the class holds the `…playability/PlayabilityPolicy` logger literal | 1 | `Lsfp;` / `f` |
| playability controversial | `Z`, no parameters, same literal, **and the method has a body** | 1 (without the body check: 2) | `Lsfp;` / `k` |

Two things are deliberately *not* re-anchored:

- **`StitchedAds` uri/break** (its patch was removed 2026-10-13, see the row above). Their shapes do
  not discriminate (`Uri` + `(L,J,J)` matches 3 app-wide, `Z(J)` matches 134). The only facts that
  would pin them are the class's own `daistate`/`acpns` protocol literals — the same fact the info
  hook used — so anchoring all three on one literal would have bought resilience for a patch that was
  off by default, at the cost of hanging every hook off a single string. They were left name-based,
  which made a rename fail that patch loudly (unresolved fingerprint) rather than hook a wrong method
  silently. Kept here as the recipe if the probe is ever wanted again: `Uri+(L,J,J)+daistate` → 1,
  `Z(J)+class holds daistate` → 1.
- **`DisableQuic`'s anchor.** The anchor already in the code is name-free and measures 1; the
  conjunction proposed in the notes (`enableQuic` + `enableHttp2` + `setLibraryLoader` in one
  method) measures **2**, because `phn`'s second engine builder chains the same three calls and
  must *not* be patched. The proposal was therefore dropped, not implemented. `phn` also cannot be
  reached by accident from the shipped anchor: it calls `enableQuic(false)`, and the `literal(1)`
  filter requires the `const 1` that only the real engine passes.

Negative findings, so nobody retries them: `allowAdultContent` / `allowControversialContent` occur in
**2** classes (`sfp`, `ozz`), and `AdBreakRenderer path ad playerResponse cannot be deserialized.`
in **2** classes — neither can anchor alone. `isDone()` alone matches 131 methods. `"pcmp"` occurs in
2 files, so it cannot anchor `PlatypusEnablingManager` by itself. The class-level facts used above
are `pref_override_build_version_name` (1 class), `android.hardware.type.automotive` (9 classes, hence
always paired with the shape), ` (Linux; U; Android ` (1 method), `AdCpn is null or empty for CISA
scheduling` (1 class), `daistate` (1 class) and the `…playability/PlayabilityPolicy` logger (1 class).


## The SponsorBlock sub-screen anchors (Addendum 17)

The sub-screen edits are also name-free. Each was checked against the stock 1.88.10 dexes with the
same harness discipline; "matches" is what the anchor as written measures:

| target | anchor | matches |
|---|---|---|
| the settings click handler(s) | `(Preference)Z` method holding the literal `developer_settings`, enumerated via `classDefByStrings` (the patcher 2.x name of `getAllClassesWithString`; the hidden method delegates to it) (2 stacks: `fzb`, `fqa` in 1.88.10; `fzc`, `fqa` in 1.90.05; `gao`, `frf` in 1.91.10; `gap`, `frd` in 1.92.11; `ftc`, `fkp` in 1.93.10 — measured: both hold the literal, and the live-stack discriminator is how the handler reaches its holder: the live handler reads a holder-typed field of its **own** class (`gap.as:Lgas;` 1.92.11, `ftc.as:Lftf;` 1.93.10), the parallel one through a peer (`frf.c:Lfrd;` 1.92.11, `fkr.c:Lfkp;` 1.93.10). The live handler opens the live fragment (`gap.aC` → `gad`, `ftc.aC` → `fsq`), the parallel one the parallel fragment (`frd.aC` → `fol`, `fkp.aC` → `fhw`) — note 1.93.10's *names* sit crossed to their roles' 1.92.11 intuition: `fsq` is the live fragment, `fkp` the parallel handler; measured, not inferred (`Probe193j`)) | 2, both intended |
| the fragment the branch opens | the `const-class` after that literal, validated by requiring its class to hold the `"Developer Settings"` title literal | 1 per stack (`fyp` / `fnj`; 1.91.10 `gac` / `fon`; 1.92.11 `gad` / `fol`; 1.93.10 `fsq` / `fhw`) |
| the sub-screen's title site | the class's methods holding `"Developer Settings"` | 1 per class (`fyp.W`, `fnj.W`; 1.91.10 `gac.W`, `fon.W`; 1.92.11 `gad.W`, `fol.W`; 1.93.10 `fsq.W`, `fhw.W`) |
| the sub-screen's wiring skip | the class's only `()V` method with exactly one `0x7f1800xx` literal (the `xml` id window), patched after the single-int call that follows it (`o(I)`) | 1 per class (`fyp.aD`, `fnj.aD`; 1.91.10 `gac.aD`, `fon.aD`; 1.92.11 `gad.aD`, `fol.aD`; 1.93.10 `fsq.aD`, `fhw.aD`) |

The `0x7f1800xx` window is this build's `xml` resource-type block — if a future build reorders
resource types, the patch fails loudly at the uniqueness check instead of returning early from the
wrong method.

The `0x7f1800xx` window is this build's `xml` resource-type block — if a future build reorders
resource types, the patch fails loudly at the uniqueness check instead of returning early from the
wrong method.

## The Mod-settings hub anchors (Addendum 18)

Addendum 18 restructures the hub and mines five more pieces, all structural:

| target | anchor | matches |
|---|---|---|
| the live stack | of the two stacks' matching click handlers, the one whose route target's title method reads a **field of the holder's type** (the parallel stack's fragment reaches its holder through a peer lookup, with no such field) | 1 of 2 |
| the fragment-arguments field | the one `Bundle`-typed `iget-object` in the click handler's own class's `()V` setup (`Lav;->q`, R8-renamed — never hand-written) | 1 |
| the setup + title bodies | the `()V` method with exactly one `0x7f1800xx` literal, and the method holding the `"Developer Settings"` literal; both rewritten wholesale from their own mined pieces (manager field/call, single-int inflate, super call, holder field, set-title call, divider call) | 1 each |
| the dead framework XML | `android.preference.PreferenceFragment` subclasses invoking `addPreferencesFromResource`, excluding the languages one (it references the input-method backup type); its xml const is resolved to a file through `res/values/public.xml` | 1 of 2 |
| the same-class swap guard | the single `getClass()` call inside the holder's `(Class, Bundle)` swap, replaced with a generated static bridge that forces recreation only when the arguments carry `ytvr_screen=sb` | 1 |
| the hub entry handler | a `aC(Preference)` override **added** to the sub-screen fragment; its super fallback is rebased onto the ancestor that declares the handler (mined from the inflate reference's defining class) | added |

## The colour-legend anchor, and two paths that look right and are not (Addendum 19)

The category rows carry their seek-bar colour on their own title. The row binder is found by what it
**does**, never by a name, because R8 renames this class's members while its class name survives for
XML inflation:

| target | anchor | matches |
|---|---|---|
| `androidx.preference.Preference` | `classDefByStrings("Preference already has a SummaryProvider set.")` filtered by type, re-resolved via `mutableClassDefBy` (the literal is thrown by that class's own summary setter; `classDefByStrings` is the patcher 2.x name of `getAllClassesWithString`) | 1 |
| the row binder | its one-parameter `V` method whose body calls `Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V` (measured: `a(cgb)`, the method that reads the title field and calls `textView2.setText(charSequence)` on the view it found via `android.R.id.title`) | 1 |

Two anchors that were written, built, installed and measured as **firing for nothing** — recorded so
they are not tried again:

- **the `(CharSequence)V` setters.** They are `L` (title, writes field `q`) and `n` (summary, throws
  the SummaryProvider literal), and hooking both is correctly-shaped but dead: XML inflation never
  calls either. `Preference`'s constructor reads `android:title` straight out of the `TypedArray`
  and assigns the field (`this.q = uz.B(typedArrayObtainStyledAttributes, 34, 4)`). `setTitle` is
  only for programmatic changes.
- **`b(View)`.** It reads like the binder (`onBindView`) and is not: it is a shell whose whole body
  is `D()`, and `androidx.preference.SwitchPreference.b` overrides it as **`final`** without calling
  the base — so for the switch rows this patch actually creates, hooking either one paints nothing.
  The binder is `a(cgb)`, shared by every row type.

The extension side is equally name-free: it is handed the holder, finds the holder's `View` field
whose tree carries `android.R.id.title` (a platform id, and the very id the binder itself uses), and
paints that `TextView`. Verified on the device: the log names each row and its colour, and the
screenshot shows `Sponsor` green, `Unpaid / self-promotion` yellow, `Interaction reminder` purple.

The legend also found a real bug in the overlay's palette: `hook` had no case, so hook segments were
drawn in the fallback grey (`#ff808080` in the log). Upstream's `#395699` is now in the table, which
both the rows and the seek-bar markers share.

## The category rows are a picker, and what it had to work around (Addendum 20)

The rows carry a per-category behaviour picker. Five measured facts shaped it, all verified on the
device rather than assumed:

| fact | how it was measured | consequence |
|---|---|---|
| a `ListPreference` sharing the old switches' key **crashes the screen** | `ClassCastException: Boolean cannot be cast to String` at `ListPreference.h → Preference.t → SharedPreferencesImpl.getString` | the pickers use their own key prefix (`ytvr_mod_sb_behaviour_`), and the switch values are **migrated** into it at start-up -- reading them alone is not enough, because a `ListPreference` persists its own default on first bind and would overwrite the user's old choice |
| the app's own adapter **ignores a `ListPreference` row's tap** | the row renders (with its `%s` summary) and tapping does nothing | the picker must be attached to the row's own view, not left to the framework's `onPreferenceTreeClick` |
| a **dialog window is never composited** into the VR panel | `AlertDialog.Builder(context).show()` runs with no exception and nothing appears, while the row's own click does arrive (`behaviour picker: interaction ... now skip` in the log) | the panel is an Impress-rendered surface; the app's own "dialogs" are views *inside* it, so no picker UI may be a window |
| row taps **do** reach a listener set on the row's view | `row.setOnClickListener` fires on the device for these rows | the picker hooks there, and re-reads the row's title when clicked -- a recycled row would otherwise change the wrong category |
| the hook runs for **every row of every settings screen** | clearing the click listener on rows that were not ours removed the app's own handler, and the "Patch settings" row stopped opening | the hook returns immediately for any row it does not recognise, and only restores a colour it changed itself |
| **views added to the window's decor are not drawn either** | the list was built and attached with no exception (`behaviour list shown: selfpromo ... 4 option(s)`) and nothing appeared | not just dialogs: only the app's own content subtree is rendered, so the picker has to live *inside a row* |
| the row's text column is a **`RelativeLayout`**, not a `LinearLayout` | `preference.xml`: title, then summary with `layout_below="@android:id/title"`; a captured panel showed the list drawn *over* the summary -- "Skip automatically" printed twice, overlapping | the list is added with `RelativeLayout.LayoutParams` and `addRule(BELOW, summary ?: title)`; the summary is hidden while it is open so the current choice is not printed twice |

Two device limitations worth keeping: `adb shell input tap` at panel coordinates is ignored (the panel
is hit-tested in 3D, not at display coordinates), and key events reach the VR shell rather than the
app -- so interaction needs a person even though *capture* does not. To capture without wearing the
headset: `adb shell svc power stayon true`, then a `KEYCODE_WAKEUP`, then `screencap -p /sdcard/x.png`
and `adb pull` (writing on the device avoids any host-side binary mangling).
