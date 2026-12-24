# testplans

One JSON file per app, named `<key>.json`. `tools/device.py` uses it to drive
the same scripted pass against the stock and patched builds.

```json
{
  "name": "example",
  "package": "com.example.app",
  "launchWaitSeconds": 30,
  "settleSeconds": 3,
  "prewarmScrolls": 4,
  "scroll": { "x": 540, "yFrom": 1800, "yTo": 600, "durationMs": 280, "settleMs": 900 },
  "steps": [
    { "name": "home", "tap": [107, 2250], "waitSeconds": 12, "scrolls": 3 }
  ],
  "markers": ["Loaded Successfully", "showAd"],
  "slots": [
    { "label": "ad slots", "prefix": "Ad slot: " }
  ]
}
```

Rules:

- `markers` are logcat substrings that prove the code path ran.
- A marker that is 0 on **both** stock and patched builds means the pass never
  triggered the path. It is an invalid experiment, not a pass.
- `slots` lists the prefixes whose unique values are counted.
- Taps are screen coordinates. Flutter exposes no useful accessibility nodes.
- Keep waits long enough for a cold start; tune from a stock run.
