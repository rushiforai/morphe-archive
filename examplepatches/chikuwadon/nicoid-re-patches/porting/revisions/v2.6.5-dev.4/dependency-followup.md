# Dependency follow-up (2026-12-27)

Baseline: dev.3 commit 2c08322260f7033a2822596bf99fdfc6f20aedb2.
Comparison against v2.6.4 dependency handoff baseline
d8c179c3074a7d33734bea67866bd75291785394 shows no dependency catalog,
Gradle settings, package manifest or npm lock changes. The version in
gradle.properties is the only matching version configuration change.
The actual payload partition preserves all class definitions except
four app-specific changes; Media3, Material and Cast payloads are unchanged.

Current official release checks: Morphe Patcher 2.9.1, Desktop 2.8.0,
Gradle 9.9.4, MDC 1.14.0, semantic-release 26.0.3,
CodeQL CLI 2.27.7. The Okio and OkHttp official changelogs list 3.19.0
and 5.5.1 respectively. Do not replace those with prereleases or
independently force transitive majors. The device's newer development
Patcher is a compatibility target, not a mandatory build-tool version.
Existing Kotlin host and ABI holds remain pending evidence of safe upgrades.

Dev.3 and dev.4 dependency submission runs 51984914451 and 51987586492
completed successfully. Both graph artifacts and Maven audit CSVs were
subsequently retrieved and SHA-256 checked. Their resolved manifests and
Maven-audit CSV contents matched: 186 GAVs, 161 GA, 50 direct, 136 indirect,
515 dependency edges; 97 matching candidates, 84 differing, 5 metadata
gaps. JNA and JNA Platform 5.19.1 are the two additional GAVs relative
to the 184-GAV handoff; both match their registry candidate. The older
5.6.0 pair is selected by another owner and is not globally forced.
The registry's ANTLR candidate 2.7.6 is below resolved 2.7.7.
See the dev.5 dependency follow-up for the subsequent full npm audit.
No version changes were made in dev.4.
