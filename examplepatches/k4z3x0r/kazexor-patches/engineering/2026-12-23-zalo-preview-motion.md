# Zalo 26.12.01 · selective previews and Story motion

Discovery 64 and 65 on the modified 261201901 sample `00d400e7…`. The three notification keys together uniquely identify `4c59c842f63ccfebef92`. At 0260, 026f and 027b the host checks for integer 1 before the common preview branch. The Story viewer constructor `a37eaac28479a4273d78` caches a boolean used twice by the StoryDetailsView callback. Both preference readers already route through the legacy filters on this sample. No new DEX injection, permissions, content reads or settings writes to the host.

Four opt-in Lab controls gated by the hidden features selection. Suppress only a selected preview type when the host requests it. Preserve unknown values, text policy and stricter shields. Reopen the Story viewer after changing reduced motion or master pause. Use synthetic notifications for picture, video, sticker and text, check each independently with and without lock-screen shielding. Check Story navigation, playback and restoring native motion. Quick reply settings and poor network alerts remain under investigation. Rollback to dev.36.

Focused compilation and 129 JVM plus 101 Robolectric tests passed. No end-to-end APK result. A separate read-only DEX experiment on the existing call mute matcher resolved one activity method, two sites and 14 route entries. This does not verify injection or actual microphone behavior. No calls, messages, login or device installation.

## Release test correction

CI 51392477658 and CodeQL 51392477515 passed on `297b3d06`. Release 51392477670 stopped before publication with one failure among 854 Zalo tests. The tag comparison at line 194 followed an asynchronous ledger write, a fixed 200 ms sleep and a cache clear. That delay provided no ordering guarantee. The test now waits for a bounded marker on the actual single-worker ledger queue before invalidation, and on the library scan queue before draining UI callbacks. No assertions removed or production recording behavior changed. Three consecutive runs of the five API 28 recording-library tests passed locally. The complete release suite must run again.

Additional static checks found the two popup reply rows share a visibility gate and submit a server request when changed. The network warning reader also affects existing hang-up messaging. Neither flag is forced. The native camera double-tap handler `48d0175a0f03285b0a9a` already calls the same method as the switch-camera button in eligible preview states. Native voice long press can open the recorder or enter hands-free mode depending on its current state. These are existing gesture paths, not new patches. No physical-device result inferred.

## Verified dev.37

Feature `297b3d06`, test correction `1204f099`, release `842720d6`, feed `58313a5f`. CI 51393863645, CodeQL 51393863525 and Release 51393863565 PASS. Downloaded MPP SHA-256 `53b5a7c9706f528f1695481980428d6efeef966b6eb3ea6a268c37a75f675142` matched the published digest and attestation. Checked Story and notification DEX markers, 79 unique titles, 72 recommended, seven optional, 49 source commits and ten issue scenarios. Local T1 blocked by RAM, T2 not run, T3 missing clean APK, T4 and T5 not run.
