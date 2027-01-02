# Patches

> Generated from `patches-list.json` — **v2.5.1** (`main`) · **19 patches** across **4 apps** · back to [README](README.md)

---

## Gearslip (app.seb3thehacker.gearslip)

**Supported versions:** `0.5.4-alpha`

| Patch | Details |
|---|---|
| **Audio with a locked phone** | Starts the car audio (audio through Gearslip) when the phone is still locked as it is connected. Gearslip shows itself over the lock screen only for the moment it asks Android for the audio, then steps aside to the lock screen again. |
| **Directions on the car's dashboard** | Shows the directions on the car's dashboard (instrument cluster), as Android Auto does: claims the car's navigation focus while an app navigates, and also sends the turns and distances in the newer messages (0x8006/0x8007) that cars on protocol 1.6 and later read. |
| **Fixed colors** | Keeps Gearslip in its own blue colours, on the phone and the car screen, whatever palette the phone's wallpaper or style setting gives Material You. |
| **Keep music player entries** | Shows only the music player when an app also provides a car Settings service, including YT Music Morphe. |
| **Lanes image** | Shows the lanes image a navigation app sends, as Android Auto does, instead of Gearslip's own drawing of the lane list. Waze sends a single placeholder lane (a right arrow) in that list, and the real lanes only in the image. |
| **Nav bar pin limit** | Lets you pin more apps to the car's nav bar. Gearslip allows 3.<br><sub>Options: Pinned apps</sub> |
| **No autoplay from the car** | Some cars, such as the 2023 Hyundai Kona, press Play themselves shortly after connecting, even with the car's own resume option off. This ignores the car's Play key for the first 30 seconds of a connection, until you touch the screen. Play/pause on the steering wheel keeps working. |
| **No route auto-start** | Removes the 5-second countdown on the Go button of a route preview (alternative routes in Waze), so the route only starts when you tap Go, as in Android Auto. |
| **Notifications button** | Adds a bell to the car's nav bar, left of the clock, that opens a screen with only the phone's notifications and lights up when a new one comes in. The dashboard stays as it is. |
| **Quiet chats** | Chats whose messages don't pop up on the car screen. They still go to the notifications list (and the bell). Fill in the chat names, such as a WhatsApp group's name, separated by commas.<br><sub>Options: Chats</sub> |
| **Sharper video** | Sends the car a sharper picture, as Gearslip 0.4 did: up to 25 Mbit/s over a cable and 15 Mbit/s over Wi-Fi, instead of 8. The phone gets warmer; Gearslip still lowers it when the phone is hot. |
| **Waze hide sound button** | Removes Waze's sound button from the top row. Its place stays free, so the other buttons don't move and Waze's trip bar can start in the top-right corner, also in split screen. |
| **Waze map buttons** | Keeps Waze's trip bar on the right edge clear: the report button moves next to search, the zoom button to the bottom right, and the pan button is removed. |
| **Waze pinch to zoom** | Lets you zoom the Waze map by pinching, as in Android Auto. Gearslip sends only the zoom, not the scroll, to Waze while you pinch. |

---

## Google Maps (com.google.android.apps.maps)

**Supported versions:** `26.47.00.1022347503`

| Patch | Details |
|---|---|
| **Globe when zoomed out** | Shows the map as a globe you can turn when you zoom far out. Satellite view gets a globe of its own, with pictures by NASA that come along in the app. Closer by, with terrain on, and in Android Auto the map stays flat. Also turns on Google Maps' new map renderer, which the globe needs. |

---

## Sofascore (com.sofascore.results)

**Supported versions:** `26.11.23`

| Patch | Details |
|---|---|
| **Show goal difference in full standings** | Adds the goal difference column (Diff) after the goals column in the full standings view, as in the compact view. Sofascore normally drops it there for football. Column titles are kept on one line, so they shrink instead of wrapping ("PT / S"). |
| **Show team logos in full standings** | Shows the team logo in front of the team name in the full and form standings views, as in the compact view. Sofascore normally only shows it in the compact view. |

---

## Waze (com.waze)

**Supported versions:** `5.27.4.900`

| Patch | Details |
|---|---|
| **Alerts bar in Android Auto** | Shows a vertical bar on the right of the Android Auto map with the reports on your route in the next 10 km: speed cameras, police, accidents, jams, hazards and closures. In a section control zone it also shows your average speed, the speed limit and the distance left. |
| **Favorites on map** | Always shows your favorites as stars with their name on the map, on the phone and in Android Auto, also when not navigating. |

---
