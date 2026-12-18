# tvQuickActions Pro 3.10.0 — native layout

3.10.0 moved every native offset again, so the 3.8.0 and 3.9.0 tables do not apply. Instead of
deriving a third table, the 3.10 build uses the structural pass (`nativeEngine310Patch`): it reads
the constructor table, the PLT stubs and the JNI symbols out of each library.

## What the structural pass finds in 3.10.0

| library | constructors | retargeted | gadget | PLT stubs | `nativeControl` |
|---|---|---|---|---|---|
| arm64-v8a/libd.so | 13 | 12 RELATIVE + 1 ABS64 (`OPENSSL_cpuid_setup`, untouched) | `0x5a1d14` | none (see below) | absent |
| arm64-v8a/liba.so | 15 | 14 RELATIVE + 1 ABS64 | `0x705e14` | none | `0x70e6c0` |
| armeabi-v7a/libd.so | 10 | 10 `bx lr` at each entry | `0x2bb75` | `pthread_mutex_destroy 0x7d3fc0` +3, `dlclose 0x7c2480` +5 | absent |
| armeabi-v7a/liba.so | 12 | 12 `bx lr` | `0x9bd35` | `pthread_mutex_destroy 0x97c4c0` +2, `dlclose 0x96f220` +5 | `0x29baf0` |

Those counts are the same as 3.9.0 (13 / 15 / 10 / 12), which is the check that the layout is the
same family and that the structural pass is reading it correctly.

## Known limits

- **arm64 has no PLT disarming.** `gePltStub` only decodes the 32-bit PLT form, so on arm64
  `pthread_mutex_destroy` and `dlclose` are left alone and the constructor retarget is the whole
  fix. That is the same behaviour the 3.9.0 arm64 table had.
- **Halfword Thumb calls can be missed.** The call-site scan steps four bytes, so a `BL` that starts
  on a halfword boundary survives. Pre-existing (3.9.0 misses more), and the stub itself is a no-op
  by then, so it only matters for call sites that read the GOT directly.
- **Bytecode targets renamed again**: policy `N3/h.a()Z`, shutdown `U3/a0.j(Z)V`, log gate
  `Y3/c.c(I)Z`, shell helper `util/U.U(Context,String)Z3/n`, recents `C3/j.a(Context,Intent)`.
  Every one of them is now matched by structure rather than by name, which is what made the 3.10
  build work without a new set of constants.
