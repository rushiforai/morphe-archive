# Native libraries

For the patches that use `shared/native/`: eduVULCAN and Fruit Ninja Classic. StepsApp replaces whole libraries instead.

## Which ABIs

- Patches that leave native libraries alone support every ABI in the original. If ABIs ship as separate builds, check the version code of each and the hashes of all files that the patches use.
- Patches that edit libraries support ARM64 first. Add ARMv7 where it is worth a separate analysis, and x86 or x86_64 only on request. Each ABI needs its own edits and hashes.
- Declare the ABIs with `availability(arm64Only)`, or `availability(armOnly)` for ARM64 and ARMv7, so that Manager does not offer the patch for others.
- Never leave an unpatched library of another ABI in the output. Delete the folders from `NativeLibraries.otherAbiDirectories`, so that a universal archive still works and the result only installs where the patch applies.
- Say in the analysis which ABIs were not tested on a device.

## Edits

- Disassemble the exact library. Check each target with its callers, registers, object layout and return convention. Keep initialization and async behavior intact.
- Each pattern must match exactly once. Mask only bits whose meaning is known, and keep the exact original bytes of every edit.
- `NativeReplacement.BranchLink` is for ARM64 only and assumes that file offsets equal virtual addresses in the executable segments. Check this in the ELF headers.

## Profiles

- A `NativeBuild` pins the version, code, ABI, minimum SDK, input and output hash and the edits.
- When patches share a library, each must also accept the output of the others. List those hashes in `compatibleInputs` if the edits are the same, and use a separate profile if they are not, such as for other ELF sizes. Test every order.
- The model allows one version code for each ABI and version.
