# Zalo 26.12.01 · voice copy editor

Base feed 810ecded. The existing Voice Note Mic Gain & Noise Gate DSP selection now depends on the internal voice menu and uses an opt-in editor for downloaded audio. Its existing catalog identity is retained for saved Morphe selections. Live microphone gain and pre-send interception remain unavailable. No new network, recorder, service or root requirement.

The implementation uses the project transcript decoder, an independent PCM16 selection and peak normalization routine, Android AAC-LC encoder and MP4 muxer. Only the first 90 seconds are decoded at 16 kHz mono output. A quiet-sample gate is optional. The original is never opened for writing. Only explicit Save publishes the preview to Music/ZaloVoiceNotes. The preview is private and discarded on pause, cancel or re-edit. A later opening removes abandoned previews older than one hour. The shared voice saver now waits for stream close and publication success and cleans failed copies.

Local T0 PASS. Focused Java PASS (87), Robolectric PASS (42). T1 BLOCKED by local memory at review, T2 NOT_RUN, T3 BLOCKED without clean 261201901, T4 and T5 NOT_RUN. Hardware AAC encode and playback MANUAL_TEST_REQUIRED. Use a synthetic note, check a 100 ms crop, quiet and clipped samples, playback, re-edit, cancellation during encode, account and chat locks, app backgrounding, storage failure and explicit public save. Test unselected and paused cases separately. No personal message evidence collected.

Rollback by disabling the editor or returning to dev.19. Do not patch a modified input or replace user data.
