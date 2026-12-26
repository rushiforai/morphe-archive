# Review a list of changes instead of maintaining a second copy of every edit

The audit used to hold its own hand-written copy of each edit, thousands of lines of Java next to the patch code. Every
change had to be made twice by the same author, who could make the same mistake twice. The full check took most of an
hour and reported a mismatch between two descriptions, not what had changed in the app.

`tools/audit changes` knows nothing about the patches. It decodes both APKs and prints the differences: entries,
manifest and XML events, and each class member, instruction, annotation and debug position. The reviewed text is
`inventory/<version>/changes.txt`, and `tools/audit verify` requires exactly those lines.

## Consequences

- A person reviews the real effect on the app, and a pull request shows it as a text diff.
- The list is only as good as its review. Regenerating it without reading it makes the check worthless.
- The matrix of deliberately broken input APKs is gone. The unit tests cover the same rejections in minutes.
- Some details aren't in the list: XML line numbers, string pool order, the choice between the two string load opcodes,
  extra bytes in the ZIP container, and the unused DEX fields named in `DexModel`. The resource table and the startup
  profiles have exact checks of their own.
