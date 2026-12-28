# v2.6.5-dev.4

Private verification candidate based on the SHA-pinned dev.3. Retains Patcher
capability selection and the audited removals, Cast/Commons handling, input
integrity checks, and the accepted hold-speed route.

## Changes

- Partition the existing helper DEX using a fixed, sorted-inventory mask:
  3,104 unchanged definitions and 3,814 remaining definitions. Both are
  delivered using the existing public extension supplier API. This keeps
  all 6,918 classes and allows a capable host to copy the compact stable
  extension instead of retaining dead code from the original mixed DEX.
  No Patcher-version allowlist, removal-gate relaxation, or compiler-map
  mutation is introduced. Older hosts retain their existing rebuild path.
- Coalesce pending preference notifications to one UI refresh; a closed
  listener cannot refresh a replacement activity view.
- Prevent Glass sampling/drawing of hidden or cross-root cached sources.
- Apply a short common effects motion to the newly opened playback menu
  rows, without delaying the primary action or changing navigation.
  The existing motion policy covers disabled animations, TalkBack touch
  exploration and power saving. No extra UI library or assets.

## Validation

The recipe checks the parent hash, all helper definition hashes, exact
four-class runtime delta, partition disjointness/full definition identity,
root DEX 038 and 43-class inventory with just MaterialPilotExtension changed,
and exact outer member/hash validation. Both root JVM and DEX register
the same additional extension; the historical fixed recipe uses JDK21 ASM
only for reconstruction, not as an app or Patcher dependency.

Local working archive and canonical compressed archive have identical
uncompressed members. The actual desktop Patcher 2.8.2, 2.9.0 and 2.9.1
applied the working archive to verified stock 6.49; all 5,500 deletions and
21,251 output classes retained. On Patcher 2.9.0/2.9.1 the resulting host
APK decreased from 17,936,536 to 16,158,108 bytes; on 2.8.2 from 15,559,925
to 15,425,629 bytes. A complete independent disassembly of the 2.9.1
outputs compared all 21,251 definitions and 2,866 non-DEX entries:
just the reviewed four app definitions differed; every non-DEX entry was
byte-identical. These unsigned host APK sizes are not device benchmarks.
The canonical MPP includes about 36 KB additional compression overhead.

Settings burst/stale-listener/handoff branch tests and Glass/common motion
contracts execute against emitted definitions. Real Android UI, animation,
rendering, memory, and Android 17 Patcher 2.9.2-dev.3 performance remain
device checks. No publication or distribution metadata changes.

## Remaining optimization boundaries

- The Material extension's existing payload integrity gate stays intact;
  its smaller residual orphan region is not removed by this partition.
- No risky changes to the Patcher's internal input-file verification or
  audited scan rules. Runtime speed is not inferred from smaller DEX files.
- All other app UI regions are still subject to the existing Expressive
  adoption ledger and device measurements; this candidate is incremental.
- No dependency version changes in this candidate. See dependency follow-up
  for the actual audit status.
