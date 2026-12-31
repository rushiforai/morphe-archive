# Providers

| Choice | What leaves the extension | Outcome and limitations |
|---|---|---|
| Ask every time | Nothing | Prompts for a choice when several engines are available. The only direct provider can appear immediately. No choice approves sending. |
| Yandex Images | A reviewed JPEG over HTTPS to yandex.com | Validates a bounded JSON response, then opens results in a Custom Tab. An earlier host probe was reported successful. This audit used simulated requests. Device support is experimental. |
| Bing Visual Search | Multipart fields cbir and imageBin, carrying the JPEG as base64, to www.bing.com | Experimental, pre-selected. An earlier host probe reported 302 and a relative search link with insightsToken. Accept only HTTPS Bing Images search links with that field. No general redirect following. |
| Google Lens | A fresh JPEG through a temporary read-only URI, after Search | The Google Lens patch targets the installed Google app. Requires a compatible receiver. Google controls processing and presentation. |
| TinEye website | No file, pixels, search URL or metadata from the selected image | Optional manual navigation to https://tineye.com/ only. A browser reveals connection information. Selecting an original file there bypasses local sanitation. No reverse-search integration is claimed. |
| Offline QR / barcode | Nothing during detection | Camera and still-image codes appear as chips. Opening a web address requires separate user action. |

The camera and review switchers list enabled Yandex, Bing, Google Lens and
manual TinEye patches. With no saved choice Google Lens is initially selected if
included. Otherwise the previous Yandex or Bing selection rule applies.
An override applies to the current review. The gear changes the saved
default. The scanner is automatic and never appears as a provider.

Google Lens uses ACTION_SEND for image/jpeg, scoped to
com.google.android.googlequicksearchbox. The app takes the first exported receiver with “lens” in its class
name. Otherwise exactly one exported image receiver must match. With
no match or multiple unnamed candidates it reports an error. This
heuristic does not verify receiver functionality or signing identity.
The extension does not open a generic chooser or try another app. The
recipient decides whether to display Lens results, and acceptance on a
real device has not been verified.

## Network contract

See Providers.java for the exact website request formats. The Yandex upload is
a POST to /images-apphost/image-download with parameters from the reviewed
upstream code. The app constructs a new /images/search URL on yandex.com from
the limited ID and original-path fields. It does not fetch the returned image
host. Bing uses a multipart POST to /images/search. Both providers can change
their sites, block requests or impose regional or authentication challenges.
No API agreement or service-level guarantee is implied. Review current terms
before use. The extension sets no API key, credentials, proxy or cookie header.
The browser and recipient apps can have signed-in accounts.

An existing Java cookie handler stops direct delivery. Device TLS trust and
system network routing apply. No sign-in, automatic retry or provider switch
is offered. A 401, 403 or 429 is reported directly. A changed response format
can fail after the provider has received the image. The extension checks for
a generic browser locally before sending. It does not probe the network.
Timeouts are 10 s to connect, 15 s for reads and a 35 s UI deadline including
preparation. Cancellation stops delivery of late responses and requests
disconnection. It cannot guarantee that a server received no bytes.

## Result tabs

Search authorizes both submission and opening the validated result URL.
The extension checks generic HTTPS handlers with the system package manager.
It prefers stable Brave (com.brave.browser), then the resolved default
browser. A missing browser or unresolved system chooser blocks submission
with a Retry option. The extension passes a result URL with potentially sensitive
identifiers. It attaches no photo or source URI. Bing can include extra
query parameters. The browser can use a result link to retrieve a photo. There is no WebView, browser warmup or prefetch.

The request uses the AndroidX Browser Custom Tabs intent protocol with
a null session, dark toolbar, close icon and caller-owned transition
resources. In portrait it requests an adjustable 76% height. Browsers can
ignore sizing and styling. Landscape and multi-window request full height.
A browser without Custom Tabs can handle the explicit HTTPS intent as a
regular page. Its cookies, history and subsequent navigation are outside
the extension's control.

Closing the tab should return to an active review if Android retains it. The image and crop stay in
memory, including through configuration changes behind the tab. Process
death can discard them. Retry after an upload error resubmits only on tap.
If launching the tab failed, Retry reopens the result URL without sending
image data again. After handoff the browser handles page errors and reload.
