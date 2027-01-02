# [1.0.15](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.15) (2027-01-01)

### Features

* **Yoga for Weight Loss:** support version 1.10.9 in addition to 1.10.8.

# [1.0.14](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.14) (2026-12-28)

### Bug Fixes

* **Warung Life Simulator:** the account screen no longer shows “Warung ini belum bisa diperiksa. Cek internet lalu coba lagi.” when Disable analytics is on. That warning came from the cloud-package check (`periksa_isi_paket` → server RPC `rk_n7c6`), whose RPC URL Disable analytics clears; the check now passes locally instead, so Google cloud save keeps working with analytics off.

# [1.0.13](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.13) (2026-12-28)

### Bug Fixes

* **Warung Life Simulator:** Google sign-in (“Tautkan akun”) no longer crashes the game with a `VerifyError`. The Play-services availability check compared the `Context` register instead of the version `int` (`p1` → `p2` on the instance methods; the static `GooglePlayServicesUtil` checks keep `p1`).

# [1.0.12](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.12) (2026-12-28)

### Features

* **Warung Life Simulator:** new patches — Skip intro (goes straight to the menu, skipping the studio-logo cat video, the intro video, and the tap-to-skip delay) and Warga Peduli status (local) (turns on the local supporter status: gold shop name and supporter-code features; the Warga Peduli title on the online board is decided by the game server and is not changed by this patch).

# [1.0.11](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.11) (2026-12-28)

### Bug Fixes

* **Warung Life Simulator:** Legendary fish chance percent can now be cleared and retyped — the option is a text field validated at patch time (1-100), instead of a required numeric field that Morphe Manager kept restoring to the default (75).

# [1.0.10](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.10) (2026-12-28)

### Features

* **Warung Life Simulator:** new patch set — Clone, Instant ad rewards, Legendary fish chance (configurable 1-100%), Google login via MicroG-RE (supports both MicroG-RE 7.x and 8.x), and Disable analytics. Adapted from amfakh/fakh-patches (GPL-3.0) with runtime MicroG package detection.

# [1.0.9](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.9) (2026-12-26)

### Features

* **Badminton 27, Yoga for Weight Loss, Lose Weight App for Men:** all patches are now enabled by default, including the signature-bypass patches and Google login via MicroG-RE. The Lose Weight App for Men login patch is no longer marked experimental.

# [1.0.8](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.8) (2026-12-25)

### Fixes

* **Badminton 27, Yoga for Weight Loss, Lose Weight App for Men:** fix crash on launch in v1.0.7 — the MicroG package rewrite recursed into itself when resolving the GMS package string.

# [1.0.7](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.7) (2026-12-25)

### Features

* **Badminton 27, Yoga for Weight Loss, Lose Weight App for Men:** Google login via MicroG-RE now works with both MicroG-RE 7.x (`app.revanced.android.gms`) and 8.x (`app.morphe.android.gms`) — the installed package is detected at runtime.

# [1.0.6](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.6) (2026-12-23)

### Fixes

* **Lose Weight App for Men:** fix Google login via MicroG-RE — spoof the original certificate SHA-1 in the FirebaseAuth header so sign-in completes.

# [1.0.5](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.5) (2026-12-23)

### Features

* **Lose Weight App for Men:** unlock premium and remove ads; experimental Google login via MicroG-RE.

# [1.0.4](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.4) (2026-12-23)

### Fixes

* **Yoga for Weight Loss:** bypass Java signature checks in app code so the app no longer exits on launch.

# [1.0.3](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.3) (2026-12-23)

### Fixes

* **Yoga for Weight Loss:** bypass the native liblpcore signature check so the repatched APK can load its resources.

# [1.0.2](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.2) (2026-12-23)

### Fixes

* **Yoga for Weight Loss:** initial premium and MicroG-RE login patches.

# [1.0.1](https://github.com/binolus/bino-morphe-patch/releases/tag/v1.0.1) (2026-12-23)

### Fixes

* **Badminton 27:** unlock premium, remove ads and route Google login through MicroG-RE.
