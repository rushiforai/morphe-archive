# Guarded media review for 26.12.01

The existing opt-in send guard checks filename hints on camera, gallery and quick picker confirmations. It considers up to 100 entries, warns on overflow, strips query and fragment text and avoids opening image data. Generic camera names, opaque URIs and wrappers with no usable name remain undetectable. This does not implement visual classification or OCR. Guarded text, voice, file and photo actions recheck the resumed activity, account and presenter conversation before dispatch and temporary unlock.

Focused Java suite PASS (98 tests including three new review cases). T0 PASS. T1 BLOCKED by RAM, T2 NOT_RUN, T3 BLOCKED by missing clean 261201901. Device acceptance NOT_RUN. Check changed recipient and account, temporary unlock, cancellation, later screenshot in a selection and normal unguarded sending with synthetic data. Roll back by reverting this change on dev. The previous artifact is dev.22.

Correction to the follow-up report: the ASR preset label alone does not prove consumption by Zalo. The share caption flag does not prove a Story or call subtitle editor. Neither is counted as working.
