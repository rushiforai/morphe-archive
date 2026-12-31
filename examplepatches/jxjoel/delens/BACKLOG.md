# Feature research — ON HOLD

**ON HOLD.** Research only. None of these ideas is part of the interface refresh.
Preserve provider choice, local review and explicit Search consent. No root.
The counts below reflect the public discussions reviewed, not unique users.
Ease and usefulness are estimates out of 10.

| Idea | Requests and observed demand | Ease | Usefulness | Risk | Requirements |
|---|---|---:|---:|---|---|
| Copy text with offline OCR | CircleToSearch [41](https://github.com/AKS-Labs/CircleToSearch/issues/41), [27](https://github.com/AKS-Labs/CircleToSearch/issues/27), [60](https://github.com/AKS-Labs/CircleToSearch/issues/60). Repeated, including multilingual recognition | 6 | 10 | Low | Optional patch, local OCR engine and models |
| Paste images into review | Search by Image [114](https://github.com/dessant/search-by-image/issues/114) with 34 comments and six thumbs up, [301](https://github.com/dessant/search-by-image/issues/301) | 9 | 9 | Low | Clipboard API only on explicit tap |
| Search a screen selection | [366](https://github.com/dessant/search-by-image/issues/366), [Firefox review](https://addons.mozilla.org/en-US/firefox/addon/search_by_image/reviews/2520954/), related [activation request](https://github.com/AKS-Labs/CircleToSearch/issues/63) | 5 | 10 | Medium | Optional tile, MediaProjection consent, foreground service. Respect protected windows |
| Share a crop | CircleToSearch [36](https://github.com/AKS-Labs/CircleToSearch/issues/36), [32](https://github.com/AKS-Labs/CircleToSearch/issues/32). Two requests | 9 | 9 | Low | Explicit share sheet and temporary read-only URI |
| Translate locally | CircleToSearch [30](https://github.com/AKS-Labs/CircleToSearch/issues/30), [27](https://github.com/AKS-Labs/CircleToSearch/issues/27), [98](https://github.com/AKS-Labs/CircleToSearch/issues/98). Three mentions of translation | 4 | 9 | Low | OCR, local translation engine and language packs |
| Private results tabs | Search by Image [403](https://github.com/dessant/search-by-image/issues/403), [174](https://github.com/dessant/search-by-image/issues/174), [172](https://github.com/dessant/search-by-image/issues/172). Three Android privacy reports | 7 | 9 | Low | [Ephemeral Custom Tabs](https://developer.chrome.com/docs/android/custom-tabs/guide-ephemeral-tab), verify browser support before offering |
| Copyseeker | [348](https://github.com/dessant/search-by-image/issues/348), [389](https://github.com/dessant/search-by-image/issues/389), [Firefox review](https://addons.mozilla.org/en-US/firefox/addon/search_by_image/reviews/2156645/). Three requests | 5 | 8 | Medium | Optional provider, validate upload integration |
| Self-hosted search | CircleToSearch [44](https://github.com/AKS-Labs/CircleToSearch/issues/44), Search by Image [168](https://github.com/dessant/search-by-image/issues/168), [136](https://github.com/dessant/search-by-image/issues/136). Repeated across two projects | 5 | 8 | Medium | Optional patch, validated HTTPS destination and upload format |
| Mirror before searching | [315](https://github.com/dessant/search-by-image/issues/315). One request with two comments | 10 | 7 | Low | Local bitmap transform in review |

Top three if resumed are offline OCR for everyday copying, screen selection for quick access and clipboard input for low implementation effort. None needs a Google app patch.
Excluded [default Exact Matches](https://github.com/dessant/search-by-image/issues/346) because control of the results interface may require patching the Google app.
