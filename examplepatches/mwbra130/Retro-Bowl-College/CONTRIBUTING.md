# Contributing

## Create an issue

Choose the form that matches what you need:

- **Question:** Ask about using patches or the repository. Only the question itself is required.
- **Bug Report:** Report a problem with an existing patch. App name, patch name, what happened, and reproduction steps are required. Device details, versions, APK source, screenshots, and logs are optional unless they are relevant to the problem.
- **Feature Request:** Suggest an improvement to an existing patch. App name and the requested change are required.
- **New App to Patch:** Request support for an app that is not currently patched. App name, app URL, and patches wanted are required.
- **Missing Patch for an App:** Request a patch that is missing for an app. App name, app URL, and the requested patch are required.

The issue bot applies the matching label and normalizes titles to these formats: \`bug: App - problem\`, \`feat: App - request\`, \`new-app: App - patch ideas\`, \`new-patch: App - requested patch\`, and \`question: question\`. If required information is missing, it adds the \`question\` label and lists exactly what is missing. Edit the original issue to provide it. Incomplete issues may be closed after 7 days. Error logs are never required.

## Pull requests
1. Keep each PR focused and explain the reason.
2. Run ./gradlew :patches:buildAndroid :patches:generatePatchesList --no-daemon.
3. Run python -m unittest discover -s .github/scripts -p 'test_*.py' when changing automation.
4. State whether the patch was build-only, emulator-tested, or physical-device-tested. A successful build is not proof of runtime compatibility.
5. Never commit tokens, signing keys, private data, or APK binaries.
