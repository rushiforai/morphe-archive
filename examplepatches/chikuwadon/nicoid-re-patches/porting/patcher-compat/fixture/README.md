# Desktop Patcher compatibility fixture

This is a regression test for a class migration, not a modified upstream runtime. It creates an APK with two original synthetic classes and a single named patch, using official Desktop's bundled smali assembler. It needs no original app APK, Android SDK, credentials or network. Use a separately authenticated official Morphe Desktop all-JAR and JDK 17+, Python 3.11+. The fixture's `.mpp` exercises the JVM Jar loader. It intentionally contains no Android-loader DEX and must not be distributed as a Manager patch.

```bash
python3 porting/patcher-compat/fixture/run.py \
  --runtime "$STABLE_DESKTOP_JAR" --work "$OUT/one" --expect modern --index
python3 porting/patcher-compat/fixture/run.py \
  --runtime "$OLDER_DESKTOP_JAR" --work "$OUT/two" --expect legacy --prepared "$OUT/one"
```

The work paths must not exist before each run. With `--prepared`, the class files, APK, and MPP are reused verbatim, without recompilation. `--index` includes the official optional class index for versions that support it; leave it out to exercise field/method discovery. `--expect` is only an assertion for the chosen fixture row; it is not part of production routing. If specified, `--ecj` uses an existing trusted ECJ JAR instead of javac. Real host versions come from the bundled Patcher's own `version.properties`; never use a spoofed version property.

## What it proves

- The loader exposes exactly one named entry. A private unnamed predecessor runs before the private standard-extension dependency, which runs before the public consumer.
- Modern: preflight A/B and collision check C, public static `removeClasses(Collection)`, absent=0 and A=1, fresh lookup finds no A, then a standard extension supplies a completely new A and a new C. B survives. The final compiled APK has exactly one definition per type and the original marker on A is gone. No replacement state is carried in an old class handle.
- Legacy: the same MPP loads without eager linkage to an absent symbol, and an addition-only standard extension preserves original A when the modern removal capability is missing. This small fallback is **not** a test of the actual nicoid legacy rebuild. Only the production MPP on the original APK can prove that.
- Separate negative controls prove preflight veto, collision veto, extension merge hazard while original A is present, predecessor failure after mutation on modern hosts, and final veto. No output is written after a failed patch result. On old hosts there is no public post-removal veto to exercise; that case checks the preserved legacy outcome. The preexisting A in the merge-order case **retains the old marker**, so putting removal in the same patch's execute block would be too late.
- This is real desktop Patcher selection, loading, DEX compilation and APK writing. It does not simulate Android, prove an ART verifier result or a Cast session, or substitute for the private stock-APK application gate.

Upstream contract/source: [public patch functions](https://github.com/MorpheApp/morphe-patcher/blob/v2.9.2-dev.3/src/main/kotlin/app/morphe/patcher/patch/PatchFunctions.kt), [patch and extension ordering](https://github.com/MorpheApp/morphe-patcher/blob/v2.9.2-dev.3/src/main/kotlin/app/morphe/patcher/patch/Patch.kt), [upstream strip tests](https://github.com/MorpheApp/morphe-patcher/blob/v2.9.2-dev.3/src/test/kotlin/app/morphe/patcher/patch/StripFastTest.kt).

For hosts with public removal and ART-profile carry-over, run `python3 porting/patcher-compat/fixture/profile.py --prepared "$OUT/one" --runtime "$STABLE_DESKTOP_JAR" --work "$OUT/profile"`. A valid synthetic v010 profile tracks A and B into the rebuilt DEXes and verifies both descriptors and per-DEX zip CRC, not the input DEX's header checksum. A malformed input must leave no stale output profile. The stock nicoid fixture alone cannot test this because it has no baseline profile.
