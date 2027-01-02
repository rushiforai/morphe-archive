# How it works

## When a page is corrected

- Pages open at normal speed. An artist that was never checked is checked right after the page has loaded, and the page refreshes itself if something changes. Results are stored on the device, so the next time the page is right at once.
- Artists you follow are checked in advance, and so is one that was never checked when you type the whole name into the search. The screen can be off while TIDAL plays music.
- Apple allows about 20 lookups a minute, which is what limits the speed. Eight artists at a time therefore share their lookups in advance. An artist you open goes first.
- Artists you open are checked on any connection. In advance, mobile data is only used for what was never checked, has gaps or is new, for at most 24 followed artists each time the app is started. With battery saver, data saver or roaming, nothing is checked in advance.
- If TIDAL or Apple cannot be reached, TIDAL's own page is shown.

## New releases

TIDAL's page of an artist lists the newest releases first. So one small call for each profile of the name, and one search for the name, show whether there is anything new. None of that involves Apple.

- This happens in the background when you open an artist again after two hours, and once a day for artists you follow (every three days on mobile data).
- Only if something is new, the artist is checked. The page is then completed while it is open, usually within a few seconds.

| What comes out | What you see |
| :--- | :--- |
| A release under the right profile | At once, because TIDAL's own page has it. On a page without a clear owner after the check. |
| A release under another profile of the name, also one that is new or belongs to somebody else | It is added after the check. |
| A namesake's release on your artist's page | At first it is there, and after the check it is gone. |
| A release that Apple does not have yet | It is shown. The artist is checked again once a day for up to ten days, until it is clear whose it is. |
| A release that TIDAL files under none of these profiles, but only under a guest or partner | It is found with the next full check. |

A full check is repeated after 14 days for corrected pages and after 30 days for all others, in case TIDAL or Apple have corrected something older. It takes few calls, because what Apple has said about a release is remembered for two months. *Check all artists again* forgets that as well.

## What decides

- Barcodes, titles, labels, genres and writing systems are compared with Apple's public catalogue. A release is only hidden if there is evidence that it belongs to somebody else, and only added if it is clear that it belongs to the artist. Names and titles are compared across Greek and Latin letters.
- What is missing may be on any of TIDAL's other profiles of the same name, so all of them are looked at. Joint records that name somebody else first are included if there is evidence, such as a whole album by the two or a label they share.
- Apple makes mistakes, too. A remix or a single that Apple files under a namesake is not hidden if the original, or the song itself, is on the artist's own list. Neither is one of the artist's usual genre from an entry at Apple that is a pile of several artists.
- If two artists really share a page, the one whose music is in your library is shown. If that does not settle it, a bar at the bottom of the page asks you. A page on which one artist is clearly at home is never handed over to a namesake.
- On a page without a clear owner, only releases that are known to be the artist's are shown, also behind "View all".

## Several profiles for one artist

- What is settled for one profile (followed, saved or chosen) also answers the question on the others.
- One profile stands for all of them: the one you follow, or else the one with most of the artist's own records. It has the music of all, search lists only this one, and links to the others open it. The switch *One profile per artist* turns this off. Different artists of the same name stay separate.
- "Credits" and "Appears On" show what all of the artist's profiles have, in one order everywhere, and what the artist performs is among the popular tracks, too.

## The dot

| Dot | Meaning |
| :--- | :--- |
| Pulsing blue | The artist is being checked |
| Green | The page was corrected |
| Grey ring | Checked, and shown the way TIDAL has it |
| Orange with a ring | Several artists, you need to choose |
| Red ring | The check was not possible and is tried again later |

## What is not changed

Videos, artist radio, mixes, and anything else that TIDAL puts together on its servers. The Play button of a page plays what the page shows, up to about 50 songs if something had to be hidden.

## Storage

Results are stored compressed, roughly 1 MB for 35 artists. A new check replaces the old result. Artists that were not opened for four months are forgotten, unless you follow them or made a choice.

## Together with other patches

The patch adds three calls to TIDAL and changes nothing else:

| Where | What for |
| :--- | :--- |
| `App.onCreate` | Start |
| `OkHttpClient.Builder.build` | Be in front of everything else that handles TIDAL's answers, so that caches only store what TIDAL sent |
| The list of TIDAL's settings | The entry *Artist Fix* |

It does not matter whether other patches are applied before or after it. If MaterialTidal is there, its cache is told when a page has changed, and the settings and dialogs use its colours if *Material You* is on.

If the old fork of MaterialTidal is patched into the same app, this version does nothing, because every page would otherwise be corrected twice.

## The log

The detailed log shows what was decided and why. It is off unless you turn it on in the settings, and then the long parts of it are not even put together. Problems are always logged, but there are hardly any.

Android keeps it, in memory and only the last lines of it, so it does not add up over time. *Save log* in the settings writes to a file what is there. With a computer you can also follow it live:

```sh
adb logcat -s TidalArtistFix
```

It never contains sign-in data, but it does name the artists that were checked.

## The exported file

```json
{
  "format": "tidal-artist-fix",
  "version": 1,
  "exported": "2026-12-31T19:53:00Z",
  "settings": {"enabled": true, "hints": true, "dot": true, "ahead": true, "mobile": true, "one_profile": true},
  "artists": [
    {
      "id": "45456646",
      "name": "Jim White",
      "artists": ["1119665958"],
      "choice": ["1119665958"],
      "rejected": [],
      "shownReleases": [],
      "hiddenReleases": [],
      "shownSongs": [],
      "hiddenSongs": []
    }
  ]
}
```

`id` and the releases and songs are TIDAL's numbers. `artists`, `choice` and `rejected` are Apple's artist numbers. A file with another `format` or a newer `version` is refused, and nothing is changed.
