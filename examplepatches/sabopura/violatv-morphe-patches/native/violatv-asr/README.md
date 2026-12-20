# `libviolatv_asr.so` Native JNI Bridge

This directory contains the C++17 JNI wrapper and CMake build configuration for ViolaTV's isolated `:asr` on-device speech recognition and voice activity detection library (`libviolatv_asr.so`).

## Upstream Dependency

- **Library**: [`handy-computer/transcribe.cpp`](https://github.com/handy-computer/transcribe.cpp) (MIT License; includes vendored `ggml`, `miniz`, and `silero-vad` segmentation utilities, see root [`NOTICE`](../../NOTICE))
- **Pinned Commit**: `fcdf11ce393741db1bf7a84c9d3b6d74c6684866` (`v0.6.0`)
- **Models Executed at Runtime** (downloaded on demand into app-private storage and verified via SHA-256):
  - Speech-to-text: Cohere Transcribe 2.0 Nano (`Q4_K_M` / `Q8_0` GGUF)
  - Streaming Voice Activity Detection: Silero VAD v6.2 (`silero-vad-v6.2-F32.gguf`)

## ABI & Packaging Invariants (Gate G15)

- **ABIs**: `arm64-v8a` (`EM_AARCH64`) and `x86_64` (`EM_X86_64`), targeting Android 8.1+ (`android-27`).
- **16 KB Page Size Alignment**: Linked with `-Wl,-z,max-page-size=16384` so every `PT_LOAD` segment satisfies `p_align >= 0x4000` for Android 15+ 16 KB page-size devices.
- **Size & Path Hygiene**: Built with `-Oz -ffunction-sections -fdata-sections`, `-Wl,--gc-sections -Wl,-s`, `llvm-strip --strip-unneeded`, and `-ffile-prefix-map` across all targets so zero host paths leak into the binary.
- **Exported JNI Surface**: Linked with `-Wl,--exclude-libs,ALL` and `-Wl,--version-script=violatv_asr.lds` so only `Java_io_github_sabopura_violatv_playback_LocalAsrEngine_native*` symbols are exported in `.dynsym`; all internal C/C++ symbols stay hidden.
- **JNI Memory & CheckJNI Safety**: Native sessions are referenced through a mutex-guarded monotonic ID registry (`std::shared_ptr`), and UTF-8 transcripts are decoded to UTF-16 (`NewString`) rather than Modified-UTF-8 (`NewStringUTF`).

## Reproducible Build

1. Clone `transcribe.cpp` at the pinned commit:
   ```powershell
   git clone https://github.com/handy-computer/transcribe.cpp.git
   git -C transcribe.cpp checkout fcdf11ce393741db1bf7a84c9d3b6d74c6684866
   ```
2. Ensure Android SDK with NDK `27.1.12297006` and CMake `3.22.1` (including Ninja) is installed under `ANDROID_HOME`.
3. Run the build script with `TRANSCRIBE_DIR`:
   ```powershell
   $env:TRANSCRIBE_DIR = "path/to/transcribe.cpp"
   powershell -ExecutionPolicy Bypass -File native/violatv-asr/build-native.ps1
   ```
4. Verify the rebuilt `.so` resources with Gate G15:
   ```powershell
   python -I gates/native_lib.py --check
   ```
