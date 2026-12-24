# Contributing

Pull requests are welcome, whether it's a fingerprint fix after an app update or a whole new app.

## Send it here

If you've patched an app this project covers, please send the work here instead of putting it in a new source. When two sources patch the same app, they drift apart, and users end up guessing which one still works. One patch that people help maintain is better than three that nobody does.

If another source already handles an app well, contribute there. The [Morphe patches site](https://morphe-patches.software/) lists every source.

## Overlap

I only pick up an app another source covers when that source has stopped keeping up with it, meaning its patches no longer work on the current version and issues go unanswered. If you do the same, credit the original author in the patch and in [NOTICE](NOTICE), and keep their license.

If a hook you need already exists in another app's patch here, move it into `shared/` and use it from both instead of copying it.

## Credit

Your name goes in the commit, the changelog, and [NOTICE](NOTICE) if you send a patch or a technique others build on.

When you build on someone else's work, name them in the patch's header comment with a link to the original, and add them to NOTICE with the license. If you port their code, add a `Co-authored-by:` line for them in the commit. Credit ideas too, not only copied code. If you're not sure whether something needs credit, give it.

## Steps

1. Fork the repo and branch from `dev`. `main` is for stable releases.
2. Build with `./gradlew :patches:build`. You'll need JDK 17, an Android SDK in `ANDROID_HOME`, and access to GitHub Packages, where Morphe's packages live: set `GITHUB_ACTOR` to your GitHub username and `GITHUB_TOKEN` to a token with `read:packages` (or put them in `~/.gradle/gradle.properties` as `gpr.user` and `gpr.key`).
3. Patch the app, install it, and check that each patch you touched actually works on a phone.
4. Open the PR against `dev` with the app version and the phone you tested on.

For a new app, go through the [new app checklist](.github/NEW_APP_CHECKLIST.md).

## Conventions

- Commit messages use [Conventional Commits](https://www.conventionalcommits.org/) with the app as the scope, like `fix(CNN): ...`. The changelog is built from them.
- Match code by strings, signatures, and library names, not obfuscated names. Those change every build.
- If a patch can't find what it needs, throw a `PatchException` that says what's missing. Don't let it apply and do nothing.
- Add a header comment saying what the patch hooks and why.
- Keep any extension method that injected code calls in `extensions/proguard-rules.pro`.
- Update [What the patches do](docs/patches.md) when you add or change a patch. On a pull request to dev, the Pull request docs workflow updates [Supported apps](docs/apps.md), the issue forms, and the README's app counts, and commits the changes to your branch. For a new app, move its row from Unsorted into its section and fill in Get it from.

## License

GPL-3.0, with the additional terms at the end of [LICENSE](LICENSE): forks keep NOTICE and the credits in the source, and say they're changed. Contributions are licensed the same way.
