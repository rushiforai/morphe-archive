# Building the unofficial v2.8.1 WireGuard bundle

The source is based on Morphe Patches `main` at
`99002f12e624a9003d5379faf25a22adb9d04aa1`. This is the upstream v2.8.0 release
plus its publication metadata. The corresponding source ZIP contains the
custom source under `morphe-wireguard/`, public dependency source snapshots,
the license notices, and `SOURCE-PROVENANCE.json` with exact revisions.

The source archive keeps the snapshots in its `public-dependencies/` directory.
The libass JNI distribution also supplies locked dependency sources and relink
objects in a separate archive with SHA-256
`bb3936750e512c6c150005a3c14554b3ade1d4ec1d937052e908da8c1f275d61`.
[Download libass-jni 0.1.2 source and relink files](https://github.com/MorpheApp/libass-jni/releases/download/v0.1.2/libass-jni-0.1.2-source.tar.gz).

## Toolchain

| Input | Version |
| --- | --- |
| Gradle | Checked-in wrapper 9.9.4 |
| Gradle JVM | JDK 21 |
| Android platform and Build Tools | 37.0 and 37.0.0 |
| Go | 1.26.10 |
| Android NDK | 28.2.13676358 |
| Native Android minimum | API 26 |
| Native ABIs | `arm64-v8a`, `x86_64` |

Use the custom source tree and set `JAVA_HOME` and `ANDROID_HOME` to your
JDK and SDK. Put the pinned Go on your PATH or set `WIREGUARD_GO_BIN`.
If needed, set `ANDROID_NDK_HOME` to the pinned NDK. Gradle downloads
published dependencies. The source ZIP includes public source snapshots
for provenance and inspection.

The source ZIP includes the build and validation commands at
`morphe-wireguard/docs/wireguard-source-build.md`.
[Frozen build and validation commands](https://github.com/seo-rii/morphe-patches/blob/62786b8eb27484996541dd293deda0bf0b335b06/docs/wireguard-source-build.md)

The [v2.8.1 report](wireguard-upstream-2.8.1.md) records the checks run against
the release bundle.

The [v2.8.0 source build instructions](https://github.com/seo-rii/morphe-wireguard-patches/blob/v2.8.0/docs/wireguard-source-build.md)
remain available with the earlier release.
