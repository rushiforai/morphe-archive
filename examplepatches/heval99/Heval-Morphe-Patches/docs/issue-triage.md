# AI issue triage

The "Issue triage" GitHub Action (`.github/workflows/issue_triage.yml`, script
`.github/scripts/issue-triage/triage.js`) checks new issues with a free OpenRouter model.

It handles routine intake only. Investigations, status labels (`in-progress`, `blocked`,
`in-prerelease`, `server-side`, `wontfix`, `duplicate`), closing and patch work stay with the
maintainers (the Claude Code main session).

What it does on a new issue:

- Renames a title that does not match the body to `bug: ...`, `feat: ...` or `question: ...`; a scope
  such as `bug(Sofascore): ...` is kept only when it names the app the issue is about.
- Adds intake labels: `bug` / `enhancement` / `question`, plus `Request` (an app we do not support),
  `new-patch` (a new feature for a supported app), `app-update` (a newer version of a supported app) and
  `crash`. Supported apps come from `patches-list.json`, never from the model alone.
- Adds `needs-info` and one comment listing what to add when the report is too vague to act on. It
  never closes an issue. When the author edits the issue or replies, it is checked again (at most
  twice) and `needs-info` is removed once it is clear enough.
- Mentions a possible duplicate (`This may be the same as #N`) only when the model picks one of the
  earlier issues about the same supported app that the script found itself.
- Never asks for information on an issue that has logs, a stack trace, a screenshot or another
  attachment.
- Skips issues that a maintainer already handles (a status label or a maintainer reply), issues
  opened by the owner, members, collaborators and bots, and app removal requests (title starting
  with `remove:`).

Issue events run workflows from the default branch, so changes only take effect once they are on
`main` (after the dev to main merge).

Comments are built only from fixed text in the script and validated issue numbers, never from the
model's reply. Tests: `node --test .github/scripts/issue-triage/`.

## Modes

It runs as a **dry run by default** (this repository has been `live` since 13 December 2026): it only writes what it would do to the run summary
(Actions > Issue triage > a run > Summary). Nothing on the issue changes.

| Repository variable | Value | Effect |
|---|---|---|
| `ISSUE_TRIAGE_MODE` | `live` | Renames, labels and comments. Never closes or reopens. Any other value or unset: dry run. |
| `OPENROUTER_MODEL` | `model-a,model-b` | Replaces the default free models (tried in order). |
| `ISSUE_TRIAGE_INCLUDE_MAINTAINERS` | `true` | Also triages issues of maintainers. |

## Setup

1. Create an OpenRouter account and an API key at https://openrouter.ai/settings/keys.
2. Add it as the repository secret `OPENROUTER_API_KEY` (Settings > Secrets and variables >
   Actions). Without it the action only logs that it is not set up.
3. In OpenRouter's privacy settings (https://openrouter.ai/settings/privacy), allow the providers of
   the free models.
4. Evaluate before going live: run the workflow by hand on past issues (a manual dry run also
   triages closed and already handled issues and changes nothing), e.g.
   `gh workflow run issue_triage.yml -f issue_number=238`, and compare each run summary's labels,
   title and duplicate with the issue's real labels. Then watch a few new issues in dry run.
5. Set `ISSUE_TRIAGE_MODE` to `live`.

To check one issue by hand: Actions > Issue triage > Run workflow, with the issue number.
To turn it off: Actions > Issue triage > "..." menu > Disable workflow.

## Limits and privacy

- Free models allow about 20 requests a minute and 50 a day (1000 a day after buying at least
  $10 of OpenRouter credits). A new issue costs one request, each re-check one more.
- Issue text is sent to OpenRouter and the model provider, which may log it or train on it. Issues
  are public anyway, but do not rely on the action for anything private.
- Free models come and go. If runs fail, set `OPENROUTER_MODEL` to models that exist.
