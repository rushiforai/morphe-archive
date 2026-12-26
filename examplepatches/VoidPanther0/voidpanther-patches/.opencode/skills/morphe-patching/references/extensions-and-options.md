# Extensions and Options

## When to write an extension
- Behavior needs a few lines of Kotlin rather than a full method hook.
- Injecting code at a lifecycle point (`onResume`, `onCreate`) without
  replacing the method.
- Need to modify a field value or call an existing helper/class.
- The same helper logic would otherwise be duplicated across multiple patches.

## Extension shape
Check the exact extension API in `docs/4_apis.md` and the project's existing
extensions before writing. Keep it minimal and self-contained:
```kotlin
// Sketch only: verify annotations and superclass in docs/4_apis.md.
class ExampleExtension : Extension(...) {
    override fun execute(context: ...) {
        // minimal hook body
    }
}
```

## Patch options
- Use the option types supported by your Morphe version (`booleanOption`,
  `listOption`, `stringOption`, `intOption` as verified in `docs/4_apis.md`).
- Group breaking changes behind explicit options with conservative defaults.
- Validate option values and document which features change.
- Never add a dependency for a few lines of code.

## R8 / ProGuard keep rules
Keep only what the extension actually needs; verify with a release build:
```
-keep class com.example.app.extension.** { *; }
-keepclassmembers class * extends com.example.app.extension.Extension { *; }
```
Avoid global `-keep class ** { *; }` rules.

## Form-factor and variant extensions
- TV: `LEANBACK_LAUNCHER` -> guard UI hooks.
- IME: `InputMethodService` -> exclude password/URI/email/number fields.
- React Native: hook JS bridge/storage boundaries, not obfuscated bundle
  internals.

## Placeholder policy
Use `com.example.app` only. Never hardcode third-party app package names.
