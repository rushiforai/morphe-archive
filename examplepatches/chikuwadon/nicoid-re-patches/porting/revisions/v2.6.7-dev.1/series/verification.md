# Series metadata regression

Reproduction video: sm47230968. Baseline actual helper DEX from the public v2.6.6 MPP (SHA-256 e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063).

## Live public observation

Anonymous HTTPS GET to the official watch page returned HTTP 200. The embedded server-response JSON was data.response.$watchV4.data; video.id matched sm47230968, and the base JSON **did not contain a series property**. Its official lazy authKey and action track ID were kept in transient process memory only. No login cookie was sent.

Official HTTPS POST to nvapi.nicovideo.jp/v4/watch/lazy/sm47230968 with the public page's transient token and track ID returned HTTP 200, meta.status=200. data.series was an object with integer id=316145, title=単発ホラゲ, thumbnailUrl string starting with HTTPS, description and video object. video.prev.id=sm47198427; video.next=null. This proves membership in the reported series, not inference from the video description. The result was observed twice. Login-gated access conditions other than this public video were not tested.

The official playlist/series/316145?page=1&pageSize=20 route also returned HTTP 200/meta.status=200: data.id, data.items (20), data.meta and data.totalCount=402. A row contains content and watchId. The prior/next list and series-end status come from the live lazy record; the explicit last-page list request encountered a connection timeout and is not reported as passed. Existing series playback fetch uses CreatorData.video to unwrap content and DetailData.target to obtain the canonical video URL, which the actual host fixture exercises.

## Fault and repair

The parent VideoDetails playback screen stored a negative marker from a non-authoritative watch JSON null. The historical addKnownNoSeries266 then suppressed the official lazy lookup. The information screen independently rendered missing/null/malformed series as definitively unregistered. This double shortcut explains the false message.

Both routes now prefer only well-formed metadata bound to the same video; missing/null/malformed watch data goes through the shared, cancellable V4 lazy lookup. Only explicit null from a successful V4 response is authoritative absence. Missing/malformed/rejected responses are exceptions and follow the existing retry/error UI. The exact public-series object is retained including thumbnail and previous/next metadata. A compact optional HTTPS series thumbnail uses the existing VideoDetails/ThumbnailCorners loading implementation without adding new authentication or transport. Missing thumbnail falls back to the title.

Legacy negative Bundle state and stale per-video positive data are discarded; a positive Bundle marker is bound to video ID. Successful V4 responses retain the existing 60s/16-entry cache, additionally keyed to current session generation. Cancellation/session changes stop cache insertion; explicit session clearance clears this cache as well. Because the original MAIN callback only tested cancellation, a one-shot weak request ticket now records the session generation when the UI starts the load. It gates the background operation and both MAIN result/error deliveries. Login/logout invalidates queued tickets even when the same view remains attached. No automatic additional request is introduced. Existing TLS, same-domain request headers, authenticated-cookie behavior, transfer limits, KEY_EXPIRED retry, playback and queue classes remain unchanged.

## Verification

The two selected parent classes were assembled using the original pinned Smali tool. Structural assertions cover both UI routes, authoritative absence/error separation, previous/next handling and cache generation. The offline fixture uses real projected SeriesMetadata215 and supporting parent classes; 42 checks passed on the local replacement donor, including malformed/missing/non-200 data, numeric/string IDs, explicit null, title and HTTPS thumbnail preservation, first/middle/last, canonical list targets, 60s cache boundary, session isolation and cancellation, and six callback-order cases (including generation change after posting, cancellation, duplicate callback and explicit clearance). No transient public-page key or actual authenticated response is persisted in the fixture.

The final integrated candidate must be tested with test_series.py --smali ... --mpp ... --cache ... (without --donor). Physical UI layout/thumbnail, live account-restricted content, Android playback transitions and complete paging/queue execution require real-device testing. No mandatory CI step contacts the live API.
