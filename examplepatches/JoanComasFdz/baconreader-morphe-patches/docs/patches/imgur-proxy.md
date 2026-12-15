<!-- SPDX-FileCopyrightText: 2026 JoanComasFdz -->
<!-- SPDX-License-Identifier: GPL-3.0-only -->
<!-- scenarios: ImgurProxyTests -->

# Imgur proxy

Imgur's images load through a proxy you pick, such as DuckDuckGo's, where Imgur is blocked.

- With a proxy on, BaconReader asks the proxy for every image on i.imgur.com instead of Imgur: in posts, in comments,
  in galleries, in thumbnails and when you save one to the device.
- Images from other sites, and Imgur's own pages, load as before.

**Settings** (BaconReader → Settings → Patches, under "Images and videos"):
- **Imgur proxy** (Off by default): Off loads Imgur's images from Imgur. DuckDuckGo loads them through
  `https://external-content.duckduckgo.com/iu/?u=`. Custom uses the Custom proxy URL.
- **Custom proxy URL** (empty by default): what goes before an Imgur image's address when Imgur proxy is Custom. When it
  ends with "=", the address goes after it encoded, as DuckDuckGo needs.

**Limits**:
- DuckDuckGo's proxy only loads images and GIFs. Imgur's videos (MP4 and GIFV) and Imgur albums and galleries, which
  BaconReader loads through Imgur's API, still don't load where Imgur is blocked.
- Uploading an image to Imgur from a comment or a post doesn't go through the proxy.
