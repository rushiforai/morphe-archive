# Architecture and privacy boundary

**Selector boundary.** Change package name sets the manifest identity and
launcher label independently of the review UI. Search provider selector
moves MAIN and SEND to the exported SearchActivity. If retained, the original
launcher is non-exported. Its onCreate hook discards the intent and requests
finish. It cannot prevent initialization of the stock Application or other
components. Strict mode removes the original launcher declaration altogether.
The active Google image share goes directly to the separate Google app using
a package-scoped intent. Builds without the selector retain original routing.

With Local camera, MAIN opens the in-activity rear camera. SEND routes
directly to review. The flash toggles torch mode where supported. Preview
selection prefers the largest exact 4:3 NV21 stream up to four megapixels,
otherwise the closest supported ratio within that bound. A centered surface
fits the oriented frame with black margins. The shutter captures the next
frame of that stream at preview resolution. Its pixel rotation follows
the display orientation and it has no EXIF or second still-photo crop.

When enabled, a local ZXing worker examines a single camera luminance
frame at a time, waiting at least 450 ms between passes. Still images are
decoded separately. Results from closed cameras or replaced images are
discarded. The chip opens a detail dialog. Only explicitly approved HTTP(S)
addresses can launch a browser, and offline-only mode disables that action.

The review screen decodes once into bounded pixels, lets the user select a
region and quality, and creates a fresh JPEG from a flattened, resized crop.
Only settings persist. The system picker and an incoming content provider
are external trust boundaries. Use trusted local sources. A cloud picker may
access its network before selection. The extension submits no camera frame while
previewing. Android camera services, screen capture and other apps have
separate trust boundaries.

Direct adapters construct a single fixed HTTPS destination per engine.
The extension makes no availability request, sets no Cookie header and
disables automatic redirect following. It does not switch providers on
error. An upload retry starts a new request after another tap. Errors return control to the review screen. A result
link is validated before opening a package-targeted Custom Tab. No browser
service is bound and no URL is prefetched. Browser cookies, DNS,
network proxies, the selected service and its onward sharing remain outside
the patch. A browser or handler can read result identifiers. Strict mode
excludes the original launcher and uses framework application startup, removing
unneeded background components. It is scoped to this pinned APK and these
flows. It is not an OS firewall.

Use Java in the injected extension to avoid Kotlin runtime collisions with
the host. Kotlin defines Morphe patches, dependencies and fingerprints. Keep
all feature flags patch-time controlled. A saved default can only preselect
an available provider. It cannot grant consent. Unknown or removed defaults
revert to Ask. A single direct provider can then be selected automatically. See docs/testing.md for the release gates.
