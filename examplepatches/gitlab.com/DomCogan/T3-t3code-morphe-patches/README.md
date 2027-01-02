# MaxProUltraUnicorn patches for T3 Code

Morphe patches for the official T3 Code Android app: each project is its chat, with an
unread dot and read-aloud voice, plus the intro, a self-hosted T3 Connect relay setting,
and telemetry off. The home screen icon is rainbow by default.

## Install

In Morphe, choose add source and paste:

https://gitlab.com/DomCogan/T3-t3code-morphe-patches/-/raw/main/patches-bundle.json

Morphe re-reads that file and downloads a new bundle when this repo publishes one.
The official app has to be a version named in the bundle: T3 Code 2.6.3 (884), 2.4.0 (831) or 2.3.0 (784).

## The rainbow icon

It is a separate patch, "Rainbow app icon". Turn it off in Morphe before you patch to keep the original
black icon. The app cannot change its own icon, so a change needs a new patch run.
`scripts/make-icons.py` makes the pictures.
