# v2.3.3-dev.12 — distinct identity for the audited pruning correction

SC-52D reported the old `expected=11424` diagnostic after the dev.11 correction. Two different dev.11 MPPs had identical names and manifest versions. The corrected dev.11 build (21249f00) reported SHA-256 `daa7e1132329a4ac49a09032332d2c0ffd4391c20737443aad14e3997dfb7de5`. The earlier build reported `fd29efede4f8c00ed0bd1983fa69a20fae4f52daec8f0a68b191a955875d6d24`. Which file the device loaded has not been independently verified.

Rebuild from the same pinned dev.10 input with the audited dev.11 fix, but use a unique dev.12 manifest, runtime version markers, MPP filename and artifact names. Verify the packaged root DEX contains the corrected diagnostic and no old one. Preserve strict base inventory, 5,500 removals, SDK count 527, all functional changes and the previous device-reviewed input. No formal release or new UI work; device verification required.
