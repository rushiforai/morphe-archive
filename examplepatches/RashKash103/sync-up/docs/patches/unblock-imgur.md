---
patch: Unblock Imgur
settings:
  - screen: Redirects
    where: Settings > Redirects
  - screen: Imgur
    where: Settings > Redirects > Imgur
  - screen: DuckDuckGo proxy
    where: Settings > Redirects > Imgur > DuckDuckGo proxy
  - screen: Rimgo
    where: Settings > Redirects > Imgur > Rimgo
  - screen: Proxy
    where: Settings > Redirects > Imgur > Proxy
notes:
  sync_up_redirect_imgur_when: >-
    *Only once Imgur refuses* asks Imgur first and takes another route only after a refusal.
  sync_up_redirect_imgur_last: Says which route is actually carrying the pictures.
---

Loads Imgur pictures, videos, and albums where Imgur refuses your region, the United Kingdom
among them, by reaching the same content another way. Off until it is turned on under
Settings > Redirects.

## What it changes

- **Three routes, tried in order.** Whichever answers first is used. Where none does, Imgur is
  asked anyway, so the app is never worse off than without this, and
  [Automatically undelete Imgur media](#automatically-undelete-imgur-media) can still find a
  picture that is really gone.
- **Only Imgur is affected**, and only the hosts that are refused. Everything else in the app
  goes out exactly as before.
- **Pictures kept from before are thrown away** when a route is turned on or off. Otherwise a
  feed would go on showing the refusal notice it kept the first time.

### The routes

- **The DuckDuckGo proxy** is on once Imgur is, and needs nothing set up: it fetches a picture
  through the proxy DuckDuckGo runs for its own image search. Pictures and animated GIFs come
  back exactly as Imgur serves them, but nothing else: **videos and albums need Rimgo or a
  proxy.**
- **Rimgo** is a front end for Imgur that other people run, and serves pictures, videos, and
  albums. It is opt-in, and so is each instance:
    - The published list is LibRedirect's, fetched when the screen first opens. You can add one
      of your own beside it.
    - *Instances* shows what each was last found to be, in green or red. Being on the list says
      little about working.
    - The instance that last worked is used again. One that fails is rested for five minutes,
      and a request one refuses is tried on the next.
    - An album is asked of each chosen instance in turn, since some serve pictures but refuse
      albums.
    - Long-press an instance to attach a client certificate. It is offered to that instance
      alone.
- **A proxy of your own**, HTTP or SOCKS, carries the request itself, so it answers anything
  Imgur serves, its API included, and finds out what an album holds through it too. It takes a
  username and password, and a client certificate where it asks for one. *Try the proxy* asks
  Imgur for a picture through it and says what happened.

### Certificates, sharing, and backups

- **A certificate is chosen from a file or pasted in**, as a PKCS#12 in base64 or as PEM
  blocks. Choosing a file uses the system's own picker and needs no storage permission.
- **Sharing and copying can hand out the route's address** instead of Imgur's, so what you send
  works for whoever gets it. The DuckDuckGo proxy and Rimgo each have a switch, off until asked
  for, and each only speaks for what it can serve: with the DuckDuckGo proxy, an album still
  goes out as Imgur's address. Only text that is nothing but an Imgur address is ever changed.
- **Nothing that identifies you goes into a backup.** The certificates and the proxy's address
  and sign-in are kept in a file of their own. A restored copy that used a certificate says at
  the top of the settings which instance is missing it, and tapping that goes straight to
  attaching it. The instance list and the switches travel in a backup as usual.

<!-- settings -->

## Limits

- **An album may still not open with the DuckDuckGo proxy alone.** Imgur's album page, its
  embed, and its API are refused together, so this tries each of them, each chosen Rimgo
  instance, and the Wayback Machine. Where none answers, Sync opens the link in a browser.
- **Public Rimgo instances are often unreliable**, rate limited by Imgur, overloaded, or gone.
  One of your own has to run somewhere Imgur is not refusing.
