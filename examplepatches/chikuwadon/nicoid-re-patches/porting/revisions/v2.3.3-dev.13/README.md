# v2.3.3-dev.13 — repair both executable formats

Downloaded actual dev.12 artifact 15703432391 and verified MPP SHA-256 dd8305da034842b802af9b9e8d11b2bdffa3d9afea649dfd9e2776079df61a17. The root DEX is corrected, but javap confirms the JVM LegacyOkHttpPrune262.class still has the old registry, sipush 11424 and old diagnostic; LateCastIntegrationKt.class still has two sipush 11424 instructions. Manager's embedded JVM loads these class files. This is a packaging defect, not established cache corruption.

Patch the two exact JVM class inputs with bounded ASM transformations, verify the emitted methods and scan both executable formats before delivery. Locally ran the Java transformer on the real dev.12 classes and disassembled its outputs; counts 11425/527 and motion registration verified. Preserve all other entries except existing dev.11 overlay changes and version markers. No new features, no relaxed guard, no release. Real-device patch execution remains required.
