# Contributing

Read [DEVELOPMENT.md](DEVELOPMENT.md) for environment setup, build commands, and
the release process.

## Before you start

- **Discuss new patches, features, and major changes first.** Before
  implementing a new patch, new feature, or large change to an existing feature,
  open a thread in
  [GitHub Discussions](https://github.com/Nich87/nich87-patches/discussions)
  explaining the use case and your proposed design to get feedback first.
- **Small changes do not need prior discussion.** Bug fixes and small
  improvements can be submitted directly as pull requests.

## Out-of-scope requests and contributions

We do not implement, accept or support features that bypass paid subscriptions,
billing, paywalls, or service or platform restrictions. This also applies to
unauthorized or unofficial access to third-party services or APIs.

We **immediately close** any issue or pull request that requests or implements
such functionality. In malicious, abusive or repeated cases, we **lock the
conversation and block the user**.

## Required details

**Every issue and pull request must include a clear, thorough description.**
Vague or incomplete submissions may be closed without review.

### Issues

- Give the target app's package name and exact original version.
- For bugs, describe the expected and actual behavior and provide step-by-step
  instructions to reproduce the problem. For feature requests, explain the
  motivation and use case and describe the steps in the current workflow.
- Include relevant logs and screenshots. Remove secrets and personal information
  before sharing them.

### Pull requests

- Branch from `dev` and target `dev`. Keep each pull request focused and do not
  include unrelated changes.
- Link any related Discussion or issue.
- Explain the motivation and scope, describe each change and identify all
  affected patches and modules.
- Document how you tested the changes, including the exact target app versions
  used.
- Report the results of the Android bundle build, unit tests, Morphe Desktop
  loading, APK patching, installation and runtime checks separately. Identify
  any steps you skipped and explain why.

## Code quality and development rules

- Keep implementations simple and reuse existing code where possible.
- **You are responsible for all code you submit, including AI-generated code.**
  Review and test every change yourself before opening a pull request.
- Use `feat:` for features, `fix:` for fixes, and `chore:` for maintenance.
- Build the Android `.mpp` and load it with Morphe Desktop. Changes to actual
  app behavior also need testing against the declared target APK.
- Keep APKs, credentials, private signing keys and generated release metadata
  out of contributions. Preserve `LICENSE` and `NOTICE`.
- The `dev` to `main` release merge preserves commits; do not squash it.
