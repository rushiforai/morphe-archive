# Privacy guide

**Scope.** These protections describe the selector. With only the package
rename or telemetry patch, Android can deliver images directly to stock
Lens. Non-strict builds still include a stock Application, exported components
and startup code. See the [data flows](docs/providers.md) and [audit](AUDIT.md).
Search and a confirmed upload retry can each submit a crop. Confirming a
QR link or TinEye can open a browser without sharing the crop. A QR link
can itself include private data and can use unencrypted HTTP.

**For the strongest available isolation use Offline only.** It requires
Strict privacy mode, removes the package's INTERNET permission and hides
all online options. The pre-selected camera patch allows local capture.
A document provider can fetch remote content independently. Use a trusted,
local provider, and review what is visible in the image.

**For Yandex use Strict privacy mode with Yandex Images.** Leave Google
Lens unticked for no Google handoff. Strict mode removes the original
application class, stock activities, services, original providers and
broadcast receivers. The separate Google Lens patch adds a non-exported
provider for temporary JPEG reads. The launcher opens the optional camera
and SEND opens review. The review activity requests no storage, account or
location permission. Local camera requests CAMERA on opening.
This design reduces exposure in the patched package. It has not been verified
by an Android traffic capture. There is no app-wide hostname firewall.

**Allow screenshots is pre-selected.** Untick it to set Android FLAG_SECURE
in review, its dialogs and the local camera. With this patch selected the app
omits this flag in those windows. Screen recorders and screen sharing may
then capture sensitive images and results. Device policies, external browsers
and the separate Google app remain outside the patch.

| Protection | Evidence and limits |
|---|---|
| No automatic image submission or provider fallback observed in simulated selector flows | Robolectric share to review, cancellation, simulated HTTPS and single-destination checks passed. A persisted choice cannot approve sending. No live capture audit yet. |
| Image sanitation | Local crop and fresh opaque JPEG plus APP/COM header removal tested with synthetic data. Visible text, faces, landmarks, barcodes, reflections and other pixels remain identifying. Check rotation before sending. |
| Storage | No extension image cache or search history. Clear image drops the preview reference, restores the saved selection and clears any pending stock payload. Memory reclamation, system URI grants, source files, other apps and server retention are outside this control. No secure-erasure claim. |
| Google Lens | Search with Google Lens grants the Google app a read-only URI to the cropped JPEG. The in-memory provider rejects new reads after 60 seconds, replacement or clear. Android URI grants and already opened streams can outlast this check. Closing the activity does not immediately erase the buffer. Google may copy, upload or retain the image. |
| Code detection | ZXing samples camera luminance and examines decoded stills locally. No automatic link visits, object identification, model downloads or provider calls. A tapped chip shows a local dialog. Only Open link sends the URL to the browser. Offline only disables that action. |
| Telemetry | Manifest checks confirm removal of specific permissions and components. This does not establish how much telemetry the original emitted or how much remains, especially outside strict mode. |
| Settings | Private preferences hold only provider ID, resolution, quality, theme, accent choice and the optional Liquid glass switch state. Dynamic colour reads system colours locally. Settings → Reset preferences clears them. App backup is disabled by the selector. No explicit extension logging of URIs, images, links, tokens or scan contents was found. The OS, libraries and recipients may log independently. |
| Browser | Search authorizes the upload and opening the validated result link in Brave or the default browser. The link may grant access to the search. The browser may keep history, use signed-in accounts, load other domains and set cookies. A Custom Tab does not imply private browsing. |

Online searches are not anonymous. The selected provider can receive your
image, IP address, timing, connection metadata and request headers. Sending
can succeed even if the result link is rejected. Cancelling cannot undo a
completed transfer. Disabling the original app's network access does not
disable other apps. Stock Lens, external pickers, Google Photos, keyboards,
accessibility services and the OS are outside this control.
