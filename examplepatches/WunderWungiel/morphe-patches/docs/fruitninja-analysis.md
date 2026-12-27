# Fruit Ninja Classic analysis

## Supported build
- `com.halfbrick.fruitninja` 2.4.6, Android 4.1 / API 16+. Each ABI is an APK of its own:
  - ARM64 (54474303): SHA-256 `404edf62594576a74857926aa3e34213a756b4e1d0806e0da8f9a8465b188b6d`
  - ARMv7 (54474301): SHA-256 `b73d9d5601a166b4e183098220ee29bdf6f86eb3bec9b754e1ad10058115a18c`

## Fix high refresh rate speed
`Mortar::GameTaskUpdate(float, bool)` in `libmortargame.so` replaces the time step of every frame shorter than 0.0166 s with a fixed 0.015604 s (threshold × 0.94). Above 60 Hz frames are shorter than that, so the game runs faster than real time.

The patch lowers both constants and keeps the factor. Refresh rates up to 1000 Hz then follow real time, 60 Hz behaves as before, and the first frame, which reports 0 s, still gets a step.

| | ARM64 | ARMv7 (Thumb) |
| --- | --- | --- |
| Function | `0x9dbf08` | `0x7c564c` |
| Fixed step | `0x1334040` | `0x7c579c` |
| Threshold | `0x1334044` | `0x7c57a0` |

Only this function reads the constants. In ARMv7 they are in its own literal pool.

## Updating
Find the function again in both libraries, check that nothing else reads the two constants, and run the archive test once with each APK.

## Not tested
A phone with a high refresh rate, for both ABIs.
