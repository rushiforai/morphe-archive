# Credits & Attribution

`Morphe-Patches-SKILL` builds on the public work of the Morphe community. This
file records the projects that shaped its agent instructions, skill
references and helper scripts. No upstream project endorses this workspace.

## MorpheApp

The Morphe ecosystem and its documentation are maintained by
[MorpheApp](https://github.com/MorpheApp):

| Project | Role |
|---|---|
| [`morphe-patcher`](https://github.com/MorpheApp/morphe-patcher) | Patch loading, fingerprinting and APK rewriting |
| [`morphe-patches`](https://github.com/MorpheApp/morphe-patches) | Reference patch implementations |
| [`morphe-patches-template`](https://github.com/MorpheApp/morphe-patches-template) | Project structure and Gradle conventions |
| [`morphe-patches-library`](https://github.com/MorpheApp/morphe-patches-library) | Shared patch and extension utilities |
| [`morphe-patches-gradle-plugin`](https://github.com/MorpheApp/morphe-patches-gradle-plugin) | `buildAndroid`, `generatePatchesList`, `generatePatchesBundle` |
| [`morphe-desktop`](https://github.com/MorpheApp/morphe-desktop) | Desktop/CLI patching and local verification |
| [`morphe-manager`](https://github.com/MorpheApp/morphe-manager) | On-device patch management |
| [`ARSCLib`](https://github.com/MorpheApp/ARSCLib) | Compiled resource and `resources.arsc` editing |
| [`find-smali-usages-plugin`](https://github.com/MorpheApp/find-smali-usages-plugin) | IDE cross-references for smali descriptors |
| [`smali`](https://github.com/MorpheApp/smali) | Dalvik bytecode assembly/disassembly |
| [`jadb`](https://github.com/MorpheApp/jadb) | ADB front-end used in device workflows |
| [`morphe-documentation`](https://github.com/MorpheApp/morphe-documentation) | Source of the vendored `docs/` reference |
| [`morphe-cli`](https://github.com/MorpheApp/morphe-cli) | CLI patching and bundle verification workflows |

## Community patch repositories

These public repositories inspired conventions, workflows and recipes. They
are credited as references, not as endorsements:

| Repository | Influence on this workspace |
|---|---|
| [`franticg33k/morphe-patches`](https://github.com/franticg33k/morphe-patches) | Multi-runtime reverse-engineering workflows, Python pipeline helpers, Flutter/PairIP patching patterns |
| [`Nai64/Nai64ExtraPatches`](https://github.com/Nai64/Nai64ExtraPatches) | Configurable patch options (`booleanOption`, `listOption`, etc.), SDK-level hooks, manifest surgery recipes |
| [`heval99/Heval-Morphe-Patches`](https://github.com/heval99/Heval-Morphe-Patches) | Smoke-test verification structure, signature spoofing, GmsCore/MicroG conventions |
| [`hxreborn/morphe-patches`](https://github.com/hxreborn/morphe-patches) | Extension hooks, in-app settings patterns, multi-version compatibility structure |
| [`semicoloncolonel/mobile-enhancement-patches`](https://github.com/semicoloncolonel/mobile-enhancement-patches) | Integrity/anti-fraud security caveats for finance/government apps, split-APK bundle notes |
| [`rushiforai/morphe-patches`](https://github.com/rushiforai/morphe-patches) | Pre-patch client-side vs. server-side feasibility gate conventions |
| [`bearinmindcat/morphe-patches`](https://github.com/bearinmindcat/morphe-patches) | Broad multi-app compatibility and bundle metadata discipline |
| [`andronedev/morphe-patches`](https://github.com/andronedev/morphe-patches) | Utility/tooling-oriented patch patterns |
| [`crimera/piko`](https://github.com/crimera/piko) | Large-scale patch project structure and maintenance patterns |

## Ported code

The `tools/` directory contains stdlib-only Python helpers ported from
`franticg33k/morphe-patches`, which is licensed GPL-3.0. The license and notice
travel with that code in [`tools/LICENSE`](tools/LICENSE) and
[`tools/NOTICE`](tools/NOTICE). Modifications in this workspace are documented
in the file history.

The vendored `docs/` Markdown comes from `MorpheApp/morphe-documentation`.
Project-specific notes and recipes live in `.opencode/skills/*/references/`
instead of editing vendor docs.

## Community ecosystem

The [morphe-patches.software](https://morphe-patches.software) community index
lists 900+ public Morphe patch bundles and their maintainers. This workspace is
meant to help contributors build high-quality bundles that fit that ecosystem.
Credit belongs to every bundle maintainer whose public work, issue reports, and
patch patterns make Morphe better.

## Educational & Research Disclaimer

`Morphe-Patches-SKILL` distributes only AI agent instructions, documentation
and local helper scripts. It contains:

- **no APKs**
- **no copyrighted binaries**
- **no circumvention keys**

It is an independent educational and research workspace. It is **not
affiliated with, endorsed by or connected to MorpheApp**, Google, or any app
developer whose software may be examined with these instructions.

Patches can modify third-party applications and may conflict with their terms
of service. Use them only on software you own or are authorised to modify, keep
backups, and accept that accounts, data or devices may be affected. The authors
provide no warranty and are not responsible for misuse or damage.
