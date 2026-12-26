# Support a few exact microG versions, starting with 0.3.18 and 0.3.19

The patches accepted exactly one microG file. People then can't take a security update until a new patch release drops
the old version for everyone, and can't go back if the new one breaks something for them.

They now accept a short list of versions. Each one is still matched exactly: its own hash, components, name uses and
method fingerprints, and its own reviewed change list. Everything else is refused.

0.3.19 is the recommended version. It adds checks on which app is calling, stops accepting a ready-made login token from
another app, and no longer exports two receivers. The patches already removed the token login and closed one of the
receivers in 0.3.18, but not the rest. The bundle therefore carries a note for
0.3.18 that recommends 0.3.19.

## Considered options

- **A copy of the tables per version.** Few lines differ, and a copy of more than 2,000 lines would hide which ones. One table
  with marked differences shows them.
- **Matching that tolerates small changes**, so new versions work at once. Rejected: an edit that lands one instruction
  off can leak an account, and nobody would notice.
- **Versions before 0.3.18.** They have known security problems, and supporting one takes the same review as a new one.

## Consequences

- The full check runs once per version.
- An old version can be dropped when it costs more than it helps.
