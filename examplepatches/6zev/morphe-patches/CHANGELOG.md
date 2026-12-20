## [1.11.4](https://github.com/6zev/morphe-patches/compare/v1.11.3...v1.11.4) (2026-12-19)

### 🐛 Bug Fixes

* **vidhub:** arm the vipfucker native tamper exit trap ([298b0d5](https://github.com/6zev/morphe-patches/commit/298b0d5b2eb097002acfdae15fea14349879c3f7))

## [1.11.3](https://github.com/6zev/morphe-patches/compare/v1.11.2...v1.11.3) (2026-12-19)

### 🐛 Bug Fixes

* **vidhub:** retain original signature on patchers that support it ([fbcc439](https://github.com/6zev/morphe-patches/commit/fbcc439943f768222c70f190e236669b8e2a4e59))

## [1.11.2](https://github.com/6zev/morphe-patches/compare/v1.11.1...v1.11.2) (2026-12-19)

### 🐛 Bug Fixes

* **vidhub:** call getSharedPreferences with invoke-virtual ([4d08ab5](https://github.com/6zev/morphe-patches/commit/4d08ab55cde4388c03e18220d6fad43ac329237d))

## [1.11.1](https://github.com/6zev/morphe-patches/compare/v1.11.0...v1.11.1) (2026-12-19)

### 🐛 Bug Fixes

* **vidhub:** extract libnesec.so before reading it ([ea05503](https://github.com/6zev/morphe-patches/commit/ea0550301e22f8f4b297797d32bf525407f96d8a))

## [1.11.0](https://github.com/6zev/morphe-patches/compare/v1.10.0...v1.11.0) (2026-12-19)

### ✨ New Features

* **vidhub:** add Morphe patches for VidHub premium and install-source check ([d9f4ba7](https://github.com/6zev/morphe-patches/commit/d9f4ba7778df685c4f4d112a0932bb75f8be285e))

### 🐛 Bug Fixes

* **vidhub:** build against Morphe patcher 2.1 APIs ([d105c66](https://github.com/6zev/morphe-patches/commit/d105c66b67c8434f6932281698579d156a0a300e))

## [1.10.0](https://github.com/6zev/morphe-patches/compare/v1.9.1...v1.10.0) (2026-12-17)

### ✨ New Features

* **3.10:** support tvQuickActions Pro 3.10.0 ([7a58f97](https://github.com/6zev/morphe-patches/commit/7a58f97b8dbdcfb3895ec3d96f5d2e0d789992b6))

## [1.9.1](https://github.com/6zev/morphe-patches/compare/v1.9.0...v1.9.1) (2026-12-17)

### 🐛 Bug Fixes

* correct misleading native patch compatibility diagnostics ([#11](https://github.com/6zev/morphe-patches/issues/11)) ([8e71948](https://github.com/6zev/morphe-patches/commit/8e719489a6552a0b8eeee29e7c4ec6e59520ac03))

## [1.9.0](https://github.com/6zev/morphe-patches/compare/v1.8.6...v1.9.0) (2026-12-15)

### ✨ New Features

* **adb:** keep the engine server alive and open its log ([1c5296b](https://github.com/6zev/morphe-patches/commit/1c5296bcac9438007a5773613365f20416561c3e))

## [1.8.6](https://github.com/6zev/morphe-patches/compare/v1.8.5...v1.8.6) (2026-12-15)

### 🐛 Bug Fixes

* **native:** take the 3.9 constructors from INIT_ARRAY, not a prologue ([81cfed8](https://github.com/6zev/morphe-patches/commit/81cfed80723821d0f39b62bc6ae0c8a79cf261ba)), closes [#16](https://github.com/6zev/morphe-patches/issues/16)

## [1.8.5](https://github.com/6zev/morphe-patches/compare/v1.8.4...v1.8.5) (2026-12-13)

### 🐛 Bug Fixes

* **never-stop:** resolve anchors from both builds and stop clobbering live registers ([4960011](https://github.com/6zev/morphe-patches/commit/4960011114f58151114cf54cc852a550b19853ca))

## [1.8.4](https://github.com/6zev/morphe-patches/compare/v1.8.3...v1.8.4) (2026-12-12)

### 🐛 Bug Fixes

* **never-stop:** try the direct runner before the Intent handler ([906d323](https://github.com/6zev/morphe-patches/commit/906d323e3c0f187634c52b77df9656632b8b0db6))

## [1.8.3](https://github.com/6zev/morphe-patches/compare/v1.8.2...v1.8.3) (2026-12-12)

### 🐛 Bug Fixes

* **never-stop:** support both the 3.8 and 3.9 layouts ([b2da3e5](https://github.com/6zev/morphe-patches/commit/b2da3e5fe5abbe65e4e33f3d196167846d617ca0))

## [1.8.2](https://github.com/6zev/morphe-patches/compare/v1.8.1...v1.8.2) (2026-12-12)

### 🐛 Bug Fixes

* **never-stop:** stop guessing util/K and AdbLibService.t ([e2123b8](https://github.com/6zev/morphe-patches/commit/e2123b8dc44c843f38f4d22c35ea230dfa152011))

## [1.8.1](https://github.com/6zev/morphe-patches/compare/v1.8.0...v1.8.1) (2026-12-12)

### 🐛 Bug Fixes

* **never-stop:** resolve the RUN_COMMAND handler instead of guessing ([94c1c45](https://github.com/6zev/morphe-patches/commit/94c1c45adfbde388b4708c3255899de844a74289))

## [1.8.0](https://github.com/6zev/morphe-patches/compare/v1.7.15...v1.8.0) (2026-12-12)

### ✨ New Features

* **3.9:** support tvQuickActions 3.9.0 and document the native findings ([5c9e4cb](https://github.com/6zev/morphe-patches/commit/5c9e4cb572a06a74e60a1c0f02c0c9bc14c9b253)), closes [#2](https://github.com/6zev/morphe-patches/issues/2) [#1](https://github.com/6zev/morphe-patches/issues/1)
* patch the native engine by structure instead of fixed offsets ([c7d137f](https://github.com/6zev/morphe-patches/commit/c7d137f8b2d60c61f87507e8e9d3c154055c1aec))

### 🐛 Bug Fixes

* **engine:** neutralise nativeControl on 64-bit as well ([f4e16fa](https://github.com/6zev/morphe-patches/commit/f4e16fa2e85b76e9d981006796b02934055005bd)), closes [#0](https://github.com/6zev/morphe-patches/issues/0)
* **engine:** never retarget a symbol-based init_array entry ([b1ddf65](https://github.com/6zev/morphe-patches/commit/b1ddf65d819a95f4c9cba2e77a37215e80baa98b))
* **engine:** on 32-bit, neutralise each constructor in place ([ee459d7](https://github.com/6zev/morphe-patches/commit/ee459d78f0ebb3cea97b7452c7214911fbd56243))
* **engine:** pick the return gadget only from executable segments ([daeb087](https://github.com/6zev/morphe-patches/commit/daeb08716e318882f99f55982ab3fcd10c10ee75))
* **engine:** redirect constructors through the RELA addend on 64-bit ([f1d882b](https://github.com/6zev/morphe-patches/commit/f1d882b80accb4e482bf26cac3f28810fd899b2f))
* **patches:** build without the patcher util aliases ([af1293d](https://github.com/6zev/morphe-patches/commit/af1293d5e5ac49572da2bfcbf56f945066612129))
* **patches:** stop assigning method.implementation ([178f813](https://github.com/6zev/morphe-patches/commit/178f813743270f222f4d8d2fd418c9b8cfa55d64))

## [1.7.15](https://github.com/6zev/morphe-patches/compare/v1.7.14...v1.7.15) (2026-11-28)

### 🐛 Bug Fixes

* **patches:** rethrow the caught exception, not p0, in the heartbeat catchall ([6608a71](https://github.com/6zev/morphe-patches/commit/6608a71c80f74688c41129f32028ede89d37a099))

## [1.7.14](https://github.com/6zev/morphe-patches/compare/v1.7.13...v1.7.14) (2026-11-28)

### 🐛 Bug Fixes

* **patches:** give the heartbeat catchall a real protected range ([a23642a](https://github.com/6zev/morphe-patches/commit/a23642aca8d900505306d1b20448431d0af34d19))

## [1.7.13](https://github.com/6zev/morphe-patches/compare/v1.7.12...v1.7.13) (2026-11-28)

### 🐛 Bug Fixes

* **patches:** keep the heartbeat mutex shape so the synchronized methods boot ([41fc4df](https://github.com/6zev/morphe-patches/commit/41fc4dfbb20595124913772bd8f7e041720c47f1))

## [1.7.12](https://github.com/6zev/morphe-patches/compare/v1.7.11...v1.7.12) (2026-11-27)

### 🐛 Bug Fixes

* **patches:** stop emitting a monitor the heartbeat method never took ([e76e665](https://github.com/6zev/morphe-patches/commit/e76e665f9b6569b335866efb309ec8544b74e0bf))

## [1.7.11](https://github.com/6zev/morphe-patches/compare/v1.7.10...v1.7.11) (2026-11-27)

### 🐛 Bug Fixes

* **patches:** answer the DataStore counter from memory so the mapping never aborts ([c3aaf59](https://github.com/6zev/morphe-patches/commit/c3aaf5947edc9bf9714a619d83f08665d9b022c8))

## [1.7.10](https://github.com/6zev/morphe-patches/compare/v1.7.9...v1.7.10) (2026-11-27)

### 🐛 Bug Fixes

* **patches:** open the Firebase preference store under the store's own name ([65fb85d](https://github.com/6zev/morphe-patches/commit/65fb85d19d081056b395350550d7e46d050b641c))

## [1.7.9](https://github.com/6zev/morphe-patches/compare/v1.7.8...v1.7.9) (2026-11-27)

### 🐛 Bug Fixes

* **patches:** keep startup off the DataStore shared counter and the heartbeat store ([b5c6843](https://github.com/6zev/morphe-patches/commit/b5c6843c3ab014940de760748627b250a6d65c32))

## [1.7.8](https://github.com/6zev/morphe-patches/compare/v1.7.7...v1.7.8) (2026-11-27)

### 🐛 Bug Fixes

* **patches:** find the licence checker by shape and keep patched classes in their own dex ([b5beb3c](https://github.com/6zev/morphe-patches/commit/b5beb3c660fbec615c1027fbcee89103ba9a74bb))

## [1.7.7](https://github.com/6zev/morphe-patches/compare/v1.7.6...v1.7.7) (2026-11-26)

### 🐛 Bug Fixes

* **patches:** drop the native licence disarm, keep the Java grant only ([ead2419](https://github.com/6zev/morphe-patches/commit/ead2419948d5072f34f79db486f01896786c780e))

## [1.7.6](https://github.com/6zev/morphe-patches/compare/v1.7.5...v1.7.6) (2026-11-26)

### 🐛 Bug Fixes

* **patches:** land the engine disarm on the branch, not the word after it ([e04781f](https://github.com/6zev/morphe-patches/commit/e04781f1851da2209c3e8879591ec842b35b2693))

## [1.7.5](https://github.com/6zev/morphe-patches/compare/v1.7.4...v1.7.5) (2026-11-26)

### 🐛 Bug Fixes

* **patches:** disarm every licence refusal in the engine, not just the routine's ([6186676](https://github.com/6zev/morphe-patches/commit/6186676e008220c98061c944dd861a090154230c))

## [1.7.4](https://github.com/6zev/morphe-patches/compare/v1.7.3...v1.7.4) (2026-11-26)

### 🐛 Bug Fixes

* **patches:** disarm only the engine refusals, never its callers ([71a7df5](https://github.com/6zev/morphe-patches/commit/71a7df5b8e9fad327e977c9bb8de13e33840f3fd))

## [1.7.3](https://github.com/6zev/morphe-patches/compare/v1.7.2...v1.7.3) (2026-11-26)

### 🐛 Bug Fixes

* **patches:** anchor the arm32 shell-command guard on its decision seats ([bffd0e0](https://github.com/6zev/morphe-patches/commit/bffd0e0a02d8ab629a605266757c5226e1931eb3))

## [1.7.2](https://github.com/6zev/morphe-patches/compare/v1.7.1...v1.7.2) (2026-11-26)

### 🐛 Bug Fixes

* **build:** do not query runPatch properties during configuration ([c659ea6](https://github.com/6zev/morphe-patches/commit/c659ea69e086adf02b599d1f22e7f11bfade53cd))

## [1.7.1](https://github.com/6zev/morphe-patches/compare/v1.7.0...v1.7.1) (2026-11-16)

### 🐛 Bug Fixes

* never call the engine's verification routine, leave it intact ([6dcc8c2](https://github.com/6zev/morphe-patches/commit/6dcc8c27f2ec9ebfaf114116226f7fa8cbc1d28f))

## [1.7.1](https://github.com/6zev/morphe-patches/compare/v1.7.0...v1.7.1) (2026-11-16)

### 🐛 Bug Fixes

* **keep the engine's verification routine intact and stop calling it.** Both earlier attempts edited the routine itself, and both failed on the device: overwriting its prologue with `mov w0, wzr; ret` left the engine half-initialised, so `nativeActions` - the JNI entry point behind every key-code injection - silently did nothing and a remote's dialpad stayed dead; running it in full made the app ANR during startup (`failed to complete startup`, 98% CPU). The routine has exactly four callers in the ARM64 build (and four in the ARM32 one), so those `bl` sites are now no-ops and the routine is never entered. The prologue and body are untouched, which is also what a build without the protection does - 3.6.0 ships the same `nativeActions` key-code path and its dialpad works.
* **drop the dialpad patch that went through `InputManager`**: it made every dialpad key raise `SecurityException: Injecting to another application requires INJECT_EVENTS permission`, since `INJECT_EVENTS` is a signature permission the app cannot hold. It also replaced the fallback unconditionally, so it broke key injection even with "ADB speed up" off.

## [1.7.0](https://github.com/6zev/morphe-patches/compare/v1.6.10...v1.7.0) (2026-11-16)

### ✨ New Features

* inject dialpad key codes without the native engine ([31a5e44](https://github.com/6zev/morphe-patches/commit/31a5e44582b956e3b2a806603a25f34511b45ea4))

## [1.6.10](https://github.com/6zev/morphe-patches/compare/v1.6.9...v1.6.10) (2026-11-16)

### 🐛 Bug Fixes

* disarm libd traps without removing the verification routine ([2e79d09](https://github.com/6zev/morphe-patches/commit/2e79d09d6dfbc9004ce3f9975f1407ab54358c6e))

## [1.6.11](https://github.com/6zev/morphe-patches/compare/v1.6.10...v1.6.11) (2026-11-16)

### 🐛 Bug Fixes

* **dialpad without the engine**: the key code was the one input still injected through the native engine (`nativeActions`), which silently does nothing on a re-signed APK - that is why a remote's numpad was dead while pointer input, which uses the app's own `InputManager` path, kept working. The fallback now builds a `KeyEvent` DOWN/UP pair and injects it with `K1/o.R(int, int)`, the same call the app already uses for its own server endpoints.
* revert the native engine change that removed the verification routine: running it in full made the app ANR (`failed to complete startup`, 98% CPU). The traps are disarmed and the routine is skipped again, which is known to start.

## [1.6.9](https://github.com/6zev/morphe-patches/compare/v1.6.8...v1.6.9) (2026-11-10)

### 🐛 Bug Fixes

* keep ADB input working without the speed-up server ([0f08d21](https://github.com/6zev/morphe-patches/commit/0f08d21746f02a18d183b3a7de9aac1455ecad2b))

## [1.6.8](https://github.com/6zev/morphe-patches/compare/v1.6.7...v1.6.8) (2026-11-08)

### 🐛 Bug Fixes

* replace Looper.prepare() with invoke-static myLooper to satisfy verifier type requirements ([3d6c794](https://github.com/6zev/morphe-patches/commit/3d6c7946dade822065ff26dcbf89b2160bc9a97a))
* drop the Looper patch: `Server.main` must keep `Looper.prepare()`. The device log line `MainLooper already prepared` comes from `P3/C2` *inside* the server coroutine, so the prepare had already succeeded; replacing it removed the Looper that `Looper.loop()` needs and made the server exit 255 on every start
* add **Input without the ADB server**: gate every `localhost:15000` injection site on the app's own port probe (`h3.e.n()`), so numpad keys, pointer and gamepad input fall back to local injection while the speed-up server is down
* **ADB server log** now appends `tvqa-server-exit=<status>`, telling `255` (System.exit), `137` (SIGKILL), `132` (SIGILL) and `139` (SIGSEGV) apart

## [1.6.7](https://github.com/6zev/morphe-patches/compare/v1.6.6...v1.6.7) (2026-11-08)

### 🐛 Bug Fixes

* ensure Looper prepare nop is properly compiled ([4e3ef72](https://github.com/6zev/morphe-patches/commit/4e3ef72e2ea15006044796ac4640107e9e978dc5))

## [1.6.6](https://github.com/6zev/morphe-patches/compare/v1.6.5...v1.6.6) (2026-11-08)

### 🐛 Bug Fixes

* turn Looper.prepare into nop in Server.main to eliminate VerifyError ([fe6b950](https://github.com/6zev/morphe-patches/commit/fe6b95018c1e9aac81fcec0216961aa25785835c))

## [1.6.5](https://github.com/6zev/morphe-patches/compare/v1.6.4...v1.6.5) (2026-11-08)

### 🐛 Bug Fixes

* use safe register for Looper guard to avoid VerifyError ([f5ef3ec](https://github.com/6zev/morphe-patches/commit/f5ef3ec68938f2875d25c84792a72bbfb0489a56))

## [1.6.4](https://github.com/6zev/morphe-patches/compare/v1.6.3...v1.6.4) (2026-11-07)

### 🐛 Bug Fixes

* patch ARM64 server self-stop calls ([843251e](https://github.com/6zev/morphe-patches/commit/843251e372546d202226cb1c361ab600791651d9))

## [1.6.3](https://github.com/6zev/morphe-patches/compare/v1.6.2...v1.6.3) (2026-11-07)

### 🐛 Bug Fixes

* reuse prepared Looper in ADB server ([c81126a](https://github.com/6zev/morphe-patches/commit/c81126a9f4d85e619405178f34bcd1e77d786eba))

## [1.6.2](https://github.com/6zev/morphe-patches/compare/v1.6.1...v1.6.2) (2026-11-07)

### 🐛 Bug Fixes

* match case-insensitive DEX logger opcodes ([71a63c5](https://github.com/6zev/morphe-patches/commit/71a63c5358793546684601b9191fc3de51f2fa21))

## [1.6.1](https://github.com/6zev/morphe-patches/compare/v1.6.0...v1.6.1) (2026-11-07)

### 🐛 Bug Fixes

* make ADB logger detection resilient ([ba7799a](https://github.com/6zev/morphe-patches/commit/ba7799a8221d0647715bd657c819ce74756b2cd7))

## [1.6.0](https://github.com/6zev/morphe-patches/compare/v1.5.1...v1.6.0) (2026-11-03)

### ✨ New Features

* make the ADB server's own log readable ([33c92a1](https://github.com/6zev/morphe-patches/commit/33c92a16843741694388cfc9cf527470bb667bf0))

## [1.5.1](https://github.com/6zev/morphe-patches/compare/v1.5.0...v1.5.1) (2026-11-02)

### 🐛 Bug Fixes

* no-op the liba.so call that force-stops the app ([cfeb192](https://github.com/6zev/morphe-patches/commit/cfeb192d8ef6e27cab3d9963b852cde6c01f327e))

## [1.5.0](https://github.com/6zev/morphe-patches/compare/v1.4.2...v1.5.0) (2026-11-02)

### ✨ New Features

* drop self-stop commands in the ADB shell helper ([4f1a97b](https://github.com/6zev/morphe-patches/commit/4f1a97b3d3fe2e1b27348f692b0b1464a87f2a43))

## [1.4.2](https://github.com/6zev/morphe-patches/compare/v1.4.1...v1.4.2) (2026-11-02)

### 🐛 Bug Fixes

* the self-stop guard tested the branch the wrong way round ([107fea2](https://github.com/6zev/morphe-patches/commit/107fea26477184f3d809a630e30cd8cd990e32dd))

## [1.4.1](https://github.com/6zev/morphe-patches/compare/v1.4.0...v1.4.1) (2026-11-02)

### 🐛 Bug Fixes

* make the app's own stop command a no-op ([26056ba](https://github.com/6zev/morphe-patches/commit/26056bae4198a4e362314f56d8445001fa5b4d45))

## [1.4.0](https://github.com/6zev/morphe-patches/compare/v1.3.3...v1.4.0) (2026-11-02)

### ✨ New Features

* keep the app out of its own Stop recent apps list ([f483382](https://github.com/6zev/morphe-patches/commit/f483382fc68dd6bda2bee0ca1c23406a76087f1d))

## [1.3.3](https://github.com/6zev/morphe-patches/compare/v1.3.2...v1.3.3) (2026-11-02)

### 🐛 Bug Fixes

* disable the verification routine instead of disarming it ([d45a1d9](https://github.com/6zev/morphe-patches/commit/d45a1d903bde9d9f855ea50e9d3abb2133319b4e))

## [1.3.2](https://github.com/6zev/morphe-patches/compare/v1.3.1...v1.3.2) (2026-11-02)

### 🐛 Bug Fixes

* neutralise every trap, and the anti-tamper constructor on 32-bit ([4c9ce8c](https://github.com/6zev/morphe-patches/commit/4c9ce8c6d26da3aa52aedae3530cab4736df93e5))

## [1.3.1](https://github.com/6zev/morphe-patches/compare/v1.3.0...v1.3.1) (2026-11-02)

### 🐛 Bug Fixes

* read the build guard at the width of the instruction ([6f4483b](https://github.com/6zev/morphe-patches/commit/6f4483b3e9f48caa4d39e223b402fb1689f4b9cb))

## [1.3.0](https://github.com/6zev/morphe-patches/compare/v1.2.1...v1.3.0) (2026-11-02)

### ✨ New Features

* patch the 32-bit ARM engine library too ([f6941fd](https://github.com/6zev/morphe-patches/commit/f6941fdcadfbcdcef71bd60404aad67a70d0d70a))

## [1.2.1](https://github.com/6zev/morphe-patches/compare/v1.2.0...v1.2.1) (2026-11-02)

### 🐛 Bug Fixes

* nop the trap instructions instead of replacing the whole routine ([dd444b2](https://github.com/6zev/morphe-patches/commit/dd444b21b9c41bf7c4ce148c57de122f66b5d106)), closes [#0](https://github.com/6zev/morphe-patches/issues/0)

## [1.2.0](https://github.com/6zev/morphe-patches/compare/v1.1.0...v1.2.0) (2026-11-02)

### ✨ New Features

* patch the native engine library instead of dropping it ([3577807](https://github.com/6zev/morphe-patches/commit/35778076f22512249c76c0364432ac5b8ea643df)), closes [#0](https://github.com/6zev/morphe-patches/issues/0)

## [1.1.0](https://github.com/6zev/morphe-patches/compare/v1.0.2...v1.1.0) (2026-11-01)

### ✨ New Features

* merge the two patches into a single Unlock premium patch ([49a74ab](https://github.com/6zev/morphe-patches/commit/49a74ab4e55420b013ae874dd6b792f58ea61ee8))

## [1.0.2](https://github.com/6zev/morphe-patches/compare/v1.0.1...v1.0.2) (2026-11-01)

### 🐛 Bug Fixes

* stub the native engine methods so the app no longer dies with UnsatisfiedLinkError ([a87caf2](https://github.com/6zev/morphe-patches/commit/a87caf2e5d77b7ad6a898ab6d7a7ee31cccfa45c))

## [1.0.1](https://github.com/6zev/morphe-patches/compare/v1.0.0...v1.0.1) (2026-11-01)

### 🐛 Bug Fixes

* point metadata and links at the actual repository ([11c50a4](https://github.com/6zev/morphe-patches/commit/11c50a42c8f5e37aaaa1592b8a4124bc61ca3ef5))

## 1.0.0 (2026-11-01)

### ✨ New Features

* tvQuickActions Pro patches (unlock premium, skip native engine load) ([19dc4f3](https://github.com/6zev/morphe-patches/commit/19dc4f3bab618fbe18e22064022bb94471c11af9))

### 🐛 Bug Fixes

* app icon color must be 0xRRGGBB, not ARGB ([685e31c](https://github.com/6zev/morphe-patches/commit/685e31cc022df377ddc36c1f40c7131850240de6))
* use an Int app icon color literal ([e74b1d0](https://github.com/6zev/morphe-patches/commit/e74b1d0d3bfeaf60c443929bdfddff9df91929be))
