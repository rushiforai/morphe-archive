## Summary
- 

## Patcher & CI Safety Checklist
- [ ] No new files or entries added under `res/values/*.xml` (ARSCLib `XmlEncodeException` rule)
- [ ] Java extension code strictly uses Android API <= 26 (no `isBlank`, `List.of`, `Map.of`, `Set.of`, `WindowInsetsController`, `getInsets()`)
- [ ] Any new APK/DEX hooks verified against the real APK (no guessed signatures or offsets)
- [ ] Commit message uses `feat:` or `fix:` (not `feat!:`) for semantic-release

## Verification
- [ ] Isolated pure-Java checks (if pure logic changed)
- [ ] GitHub Actions `Release` workflow passes (`exit code 0`)
- [ ] Physical device verification: *(state "not verified on device" or list device & checks)*
