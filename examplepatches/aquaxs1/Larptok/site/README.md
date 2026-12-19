# Larptok — website

The Larptok landing page. Plain HTML, CSS and JavaScript: no build step, no framework,
nothing loaded from another host.

| File | What it is |
| --- | --- |
| `index.html` | Landing page: features, live preview, comparison, patches, install, FAQ, download |
| `privacy.html` | Privacy |
| `404.html` | Shown for any address that does not exist |
| `app.js` | The "Try it" phone preview (numbers, badge, look, effects, button order) |
| `assets/site.css` | This project's accent colour, the preview phone and anything only this site needs |
| `assets/scene.js` | The 3D scene in the page header: one video, larped and as others see it |
| `assets/logo.png` | Copy of `assets/larptok-logo.png` from the repository root |
| `assets/aqx/` | The look and behaviour shared by all AquAxs project sites |

## The shared part

`assets/aqx/` is the same in every project site (copied unchanged from Larpcord): the
stylesheet (`aqx.css`), the interactions (`aqx.js`), the 3D stage (`stage.js`), the release
lookup (`release.js`), three.js and the three typefaces. Change the accent in
`assets/site.css` (`--ac`, `--ac-hi`), not in `aqx.css`.

## Preview

Links have no `.html` (Vercel serves `/privacy` from `privacy.html`), so open the folder
through a server that does the same:

```bash
npx serve site
```

## Deploy

Vercel → *Add New Project* → this repository → **Root Directory `site`**, Framework
Preset *Other*, no build command, no output directory. `vercel.json` sets clean URLs, caching
for the shared kit and the security headers (CSP included). The site sets no cookies and
stores nothing.

The canonical URL, Open Graph tags, `robots.txt` and `sitemap.xml` use
`https://larptok.vercel.app`. If the project gets another domain, replace it in those files.

## Download buttons

`assets/aqx/release.js` asks `api.github.com` for the latest release of `aquaxs1/Larptok` and
points the buttons at the `.apk` and `.mpp` assets. Without the API the buttons keep their
links to the releases page. That request is why `connect-src` allows `https://api.github.com`,
and it is described in `privacy.html`.

**The repository must be public** for this to work for visitors: the API and the release
downloads of a private repository answer 404 to anyone who is not signed in with access.
