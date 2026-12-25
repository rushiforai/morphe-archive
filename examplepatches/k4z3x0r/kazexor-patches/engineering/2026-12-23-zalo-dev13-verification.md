# Zalo 26.12.01 build 261201901, dev.13 and local photo comparison

Source b8d3e086, tag 3b4aa07d, feed 3533105c. CI 51319509880, CodeQL 51319509881 and Release 51319509896 PASS. Download and GitHub attestation agree on SHA-256 `7daba2b37049e8d735e2b16b0d6617620ab55215e21f00a1adf8de11ad4f256a`. Verified the chat photo policy reference in both DEX payloads, the aggregate marker and the 79/72 catalog. A source simulation covered 72 combinations of incoming flags, local and global choices over the two sources. This does not verify execution in Zalo. Roll back to dev.12 per its verification note.

## Next change

The existing export picker now also supports private side-by-side previews for exactly two selected files. Do not invoke the publication path. Display format, encoded dimensions and size, without names or location in the preview. Sample each long edge to at most 768 pixels. Skip oversized or changed inputs. Do not infer relative upload quality or auto-send anything. Reject a changed selection, paused session, locked chat or account change before display. Close the secure comparison on focus loss. Public copies still require the original confirmation. Test both cancel and deliberate export independently.

Focused 66 Java tests PASS. The first preview fixture lacked MIME data in the default graphics simulation. A second run with native graphics exposed a file descriptor reflection error. Switched to rewindable input streams, rejected unknown MIME explicitly and kept the native graphics fixture. 23 combined tests PASS including a temporary 1536×512 PNG downsampled to 768×256 and rejected after modification. No private user inputs. T3 BLOCKED pending stock APK. T4 and T5 NOT_RUN. Roll back this comparison change with dev.13.
