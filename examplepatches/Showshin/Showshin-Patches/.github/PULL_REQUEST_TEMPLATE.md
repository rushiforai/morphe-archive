## What changed

<!-- Brief summary of the change and why. Add "Closes #123" if resolving an issue. -->

## Tested on

- **Chess.com version / build:**
- **Device / emulator:**

## Checklist

- [ ] `./gradlew :patches:clean :patches:buildAndroid :patches:generatePatchesList` succeeds
- [ ] Verified with `morphe-desktop --verify-with-sdk` (0 new DEX errors)
- [ ] All 10 languages in `Strings.java` updated *(if UI text changed)*
- [ ] Fair-play compliant (no live-game assistance against human opponents)
