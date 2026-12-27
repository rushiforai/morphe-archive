# Prototypes of the analysis of Dec 26

Measured in copies of 0.1.49, none of them shipped or run through the regression checks. OPTIMIZATION_LEDGER.md has the figures and
what each still needs. Apply with `patch -p0` in `editor/`. Delete a file once its change is on `main` or rejected.

| File | Entry | State |
| --- | --- | --- |
| `story-all.patch` | L-36, L-37 (its L-35 part is built differently) | with the two corrections of the second check |
| `lock-redraw.patch` | L-39 | two tiny changes of motion |
| `box-rows.patch` | L-41 | one lock link in Navigation is 7 px off right after the tap |
| `press-marks.patch` | L-42 | looks of a press compared for one kind of control only |
