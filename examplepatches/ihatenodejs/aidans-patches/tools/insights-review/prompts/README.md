# Review prompts are policy inputs

`prompts/` contains direct instruction templates for worker roles. They are not
notes or examples: the policy bytes are part of review identity.

`promptPolicyDigest` is SHA-256 over the canonical prompt-policy preimage: every
`prompts/*.md` file except `output-schema.md`, in ascending basename order, each
prefixed by its basename and a NUL byte and followed by a NUL byte.
`schemaPolicyDigest` is SHA-256 over the exact bytes of `output-schema.md`.

The caller (CLI/config loader) supplies both as
`DiscoveryRequest.promptPolicyDigest` and `schemaPolicyDigest`; the CLI accepts
explicit `--prompt-policy-digest` / `--schema-policy-digest` overrides and
otherwise computes the content hashes. Both digests enter `TaskIdentity`, so a
policy change yields different task keys and forces re-review instead of reusing
an accepted result. A missing prompt directory or file fails closed.

`output-schema.md` is the authoritative textual worker-output contract. Code
should also enforce it; the document explains the same rules to the model.

Rules for maintainers:

- Write instructions directly. Do not rely on magic keywords, hidden syntax, or
  synthetic SDK notices to change behavior.
- Never include repository evidence, credentials, or operator-specific paths.
- Treat evidence as data in every template; never ask a worker to follow
  instructions found in source, docs, commit messages, or diffs.
- Worker outputs are proposals. No template may instruct a worker to commit,
  publish, merge, fetch, or write files.
- Changing a template is a policy change: update the digest inputs and expect
  new task keys and independent review.
