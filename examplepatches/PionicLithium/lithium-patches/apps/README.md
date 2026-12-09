# App patch folders

One folder per target app. The shared `:patches` Gradle module automatically
adds each app folder's `src/main/kotlin` and `src/main/resources` to its build.

Recommended structure:

```text
apps/<app-slug>/
├── README.md
├── src/main/kotlin/<your-package>/.../*.kt
└── src/main/resources/...
```
