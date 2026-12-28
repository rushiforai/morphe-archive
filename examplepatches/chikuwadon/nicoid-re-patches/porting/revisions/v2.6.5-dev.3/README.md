# v2.6.5-dev.3

Private validation candidate, based on the SHA-pinned dev.2. The inline player
had no hold-speed event owner: the newer gesture path disables quiet handling
in the video list activity, while the older path deliberately skips hold-speed
handling for that activity. Route hold-speed events at the inline dispatch
boundary after existing exclusions, leaving standalone and popup routes intact.
Preserve the native synthetic cancellation, competing gestures and playback
ownership checks. Keep the dev.2 settings change, Patcher implementation,
resources and library payloads unchanged.

The fixed-input recipe checks the exact parent SHA, method anchor, all 6,918
helper definitions, two-class delta, ZIP member delta and canonical candidate
digest. The branch-graph regression test executes the disassembled method with
deterministic collaborators, including the old bypass, normal touch, held
release, multi-touch, cancellation, competing controls and no owner.
This is not a substitute for device timing/Media3 playback testing.
No release or distribution metadata change is authorized.
