---
patch: Lock an account with a PIN
capture:
  pin-lock:
    # The PIN is 1234, salted with sample-salt.
    settings: {sync_up_pin_start: true}
    files: {sync_up_locks: {"sample_reader/sync_up_pin": "a7922554bf1eb66ba5df547d5c172e32b3baf704a8a69fe99361413e014976f5", "sample_reader/sync_up_pin_salt": "sample-salt"}}
    open: feed
    crop: [0, 0.15, 1, 0.48]
    wait: 5
pictures:
  - {shot: pin-lock.webp, caption: "The PIN asked for as Sync opens, over the screen it has already built"}
settings:
  - key: sync_up_pin
    where: Settings > Security
  - key: sync_up_pin_start
    where: Settings > Security
  - key: sync_up_lock_mode
    where: Settings > Security
notes:
  sync_up_pin: >-
    Each account has its own PIN, or none. It is kept as a salted hash and left out of Sync's
    Backup file.
  sync_up_pin_start: >-
    Without it, the account already open when Sync starts is not behind the PIN.
  sync_up_lock_mode: >-
    With *Ask for either*, the fingerprint is offered on the same screen as the PIN, so there is
    one prompt rather than two. Faded until both locks are set.
---

Adds a PIN to Sync's Security settings, asked for when an account is opened and, if you like,
when the app is opened, beside or instead of Sync's fingerprint lock.

## What it changes

- **A PIN where Sync asks for a fingerprint**: when choosing an account and when acting on one.
  It is useful where someone else's finger can open the same phone.
- **Together with the fingerprint, not instead of it.** With neither set nothing is asked. Sync's
  alone asks for a fingerprint, a PIN alone asks for the PIN, and both ask for the fingerprint and
  then the PIN, unless you choose *Ask for either*.
- **A lock when the app opens**, which covers the account already open at launch.
- **The lock covers the screen** the app has already built, opaque and full screen, so nothing
  shows through and the app keeps working when a foldable is opened.

<!-- settings -->

## Limits

- **Four digits are not strong protection** against someone who already has the app's files;
  the hash only keeps the PIN from sitting there in the open.
- **A lock that cannot be drawn leaves the app open** rather than stuck, which is the safer of
  the two failures.
