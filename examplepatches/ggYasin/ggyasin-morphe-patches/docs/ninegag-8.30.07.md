# 9GAG 8.30.07 compatibility

## Audited input

Official Google Play APK supplied for the December 23, 2026 update:
`com.ninegag.android.app`, version **`8.30.07`**, code **`80300700`**,
minimum SDK 27, target SDK 36.

- APK SHA-256: `beccb650af9a6c0af6ca09eecc3d9b41f2307c957e878f9cb83300349f7422df`.
- Publisher certificate SHA-256:
  `85581f5f4501c97a2c8bfa6f8942cfa829b0fc2d531288d6d77ce16ff30e4219`.
- `apksigner verify --print-certs` verifies the original publisher signature.
  Patched validation APKs use a separate scratch-only signing identity.

The raw DEX was inspected with the official Desktop JAR's dexlib2. Descriptors
below are actual DEX descriptors, not JADX display aliases. Existing 8.26.1 and
8.23.0 targets remain separate; unknown versions fail rather than falling back
to the old Boolean policy.

## Version-specific seams

### Promoted feed filtering

`Lwb4;->j(ILjava/lang/String;Z)Ljava/util/List;` has 10 registers and 30 original
instructions. Prefixing `const/4 p3, 0x1` forces the existing hide-promoted option.
The original option maps true to selector 2, false to 0; `d` receives selector 2
in register v12. At code offsets `0x8c`/`0x8e`, the shared query branches on
selector 1/2. Selector 2 reaches `0x91`, where it constructs `Promoted <> TRUE`
using the existing `<>?` operator and real `Boolean.TRUE`.

`Lwb4;->d(Ljava/lang/String;IIIZ)Ltf8;` has 14 registers and 86 instructions and
is **not modified**. Its original ordering, offset, limit, other selectors and
maintenance callers are preserved. Direct callers include `Lwb4.b`, `Lwb4.e`,
`Lwb4.j` and `Lmm.b`; changing the shared query would affect more than display.
The patch checks the display method's unique identity/shape and the audited
selector-2 SQL branch before inserting its one instruction.

### Dedicated bottom banner

`Ltyc;->l(Landroid/widget/FrameLayout;Ly74;)V` has 11 registers and 54 original
instructions. Its audited identity includes `Lhk8.adview_banner_binding`,
`Lvm0(FrameLayout,Ly74;)`, view attachment and coroutine-launch operations.
The five-instruction prefix hides and clears only the supplied ad frame, then
returns before binding/collector registration; the original body is retained.

There are exactly three direct DEX callers:

- `HomeActivity.onCreate(Bundle)`;
- `StandaloneHomeContainerActivity.onCreate(Bundle)`;
- `SwipeablePostCommentsActivity.onSelectPostEvent(SelectPostEvent)`.

The `adview_adhesion_banner_container` FrameLayout is zero-height and gone in
`activity_home_v2`, `activity_simple_fragment_holder`,
`activity_standalone_swipe` and `activity_swipe_post_comment`. Each layout must
contain exactly one matching container; the rest of each layout is preserved.

### Nullable ad policy — null enables ads

`Lnb;->b(ZLhk7;Lpb;)Lma;` has 3 registers and 22 original instructions.
It is the narrow base ad-policy seam used by startup and the reactive wrapper.
Its prefix returns the real **`Lma;->a:Lma;` NotInitialized singleton**, not null
and not `Boolean.FALSE`. The enum initializer constructs that singleton with
the literal `NotInitialized` and ordinal 0.

`Lnb.a(ZZLhk7;ZLpb;)Lma;` preserves this non-null reason: its NSFW substitution
only applies to null or the Subscription reason `Lma.f`. `Lnb.c()` feeds the
synchronous `Lnb.d()Z` facade, whose null result means ads enabled.
`Lpa.invokeSuspend(Object)` supplies the reactive wrapper. Direct base-policy
callers additionally include `Lb35.invoke`, `Lcm5.invoke` and
`Lqa.invokeSuspend`. These callers, entitlement/paid-access implementations,
billing and cryptographic checks are not patched.

The patch checks unique method signatures, flags, registers, opcodes, enum
identity and wrapper shape. The independent bounded DEX interpreter exercises
96 runtime-policy combinations and 24 startup-policy combinations from the
actual original and patched APKs. Original policies enable 6 and 3 cases
respectively; patched policies return NotInitialized in every case.

### Hosts and optional analytics

The existing finite host list is unchanged. All **175 actual field/instruction
references** to listed hosts are rewritten to `0.0.0.0`; unused original DEX
string-pool entries are not mistaken for executable references.

`Deactivate Firebase Analytics (9GAG)` remains optional and disabled by default.
When selected, it adds exactly one literal-true
`firebase_analytics_collection_deactivated` application metadata entry. Firebase
components and other manifest contents remain intact.

## Verification

Main-only and both-selected builds applied without `--force` or
`--continue-on-error`, using official Desktop 1.19.1/Patcher 2.0.1 with
`--validate --bytecode-mode FULL`. Standalone Kotlin 2.3.21/JDK 21 compilation
and real patch/rebuild/sign operations succeeded. This isolated validation
bundle contains JVM classes; it is not a claim of Android Manager bundle testing.

Both signed 8.30.07 outputs pass **41 verifier checks**:

```sh
python3 scripts/verify_ninegag.py original.apk patched.apk \
  --cli-jar /path/to/morphe-desktop-all.jar --java /path/to/jdk21/bin/java \
  --analytics --work-dir /path/to/verification-cache --report verification.json
# Omit --analytics for main-only builds.

PYTHONDONTWRITEBYTECODE=1 python3 -m unittest discover \
  -s scripts -p test_verify_ninegag.py -v

javac -cp /path/to/morphe-desktop-all.jar -d /path/to/test-classes \
  scripts/NinegagVerifier.java scripts/NinegagVerifierSelfTest.java
java -cp /path/to/test-classes:/path/to/morphe-desktop-all.jar NinegagVerifierSelfTest
```

Verification covers all 43,581 class definitions without duplicates, class
schemas, **222,753 method entries**, exact intended prefixes and preserved
bodies, all other method bodies/control flow except listed-host substitutions,
142 native/asset entries, full manifest/components/permissions, all 3,109
decoded resource files and public resource ID declarations.

Whole-method comparison canonicalizes jumbo string encoding, instruction-boundary
branch/switch/exception targets and payload-alignment padding. It does not
ignore changed branch destinations, switch keys/targets, handlers, registers or
non-host operands. Nine Java self-checks exercise those distinctions; seven
Python unit tests cover version dispatch/fail-closed behavior, unauthorized
method changes and XML text tails. The unpatched original used as output fails
10 patch-effect/semantic checks (RED), not merely a patcher-status test.

Legacy regression: both patches still apply to 8.26.1 and its signed output
passes all 41 checks. Both patches also apply to 8.23.0; focused DEX comparison
preserves all 38,875 classes/schemas and changes only its four intended methods
after host normalization, retaining primitive/boxed-false gates. The nullable
policy verifier deliberately does not pretend to cover 8.23.0's different ABI.

SDK `apksigner verify` and `zipalign -c -P 16 4` pass on signed validation outputs.
**No device/ART execution was performed.** Startup timing, mounted installs,
feed paging, login, displayed ads and live-network behavior still require a
device test; static validation is not a runtime ad-free guarantee.
