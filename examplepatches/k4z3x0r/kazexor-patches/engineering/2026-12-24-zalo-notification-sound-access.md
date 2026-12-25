# Zalo app-provided notification sound access

The report describes an OriginOS conversation notification using the system tone. The named log was unavailable at the supplied path when opened. The screenshot does not identify the notification channel ID, the current sound URI or a playback exception. The device-specific cause is unresolved.

In `CustomSounds.customChannel`, URI grants previously ran only when the custom channel was first created. A reused channel could point to the expected app-provided URI without refreshing its read grants. Renew the existing narrow grants for `android` and `com.android.systemui` on reuse only when the registered sound still equals that URI. Retain the existing channel ID, preserve system sound overrides, and leave channel importance, calls and the notification sound guard unchanged. The sound provider remains private except for explicitly granted individual read URIs.

Added Robolectric scenarios for first creation, reuse, and unaffected call and low-importance channels. Windows build and APK patching remain outside this work. Device acceptance needs a verified bundle and a physical OriginOS reproduction with two distinct chat tones, including after reboot, alongside a system-selected sound and a silent channel.

The existing conversation sound dialog also has a five-second local preview that stops on dismissal. Android channel settings are offered when exactly one existing per-contact channel references the selected file by channel ID. The dialog checks the current account and file before acting. Reset retains its existing behavior. Added channel selection regression coverage for unrelated, unique and ambiguous channels.
