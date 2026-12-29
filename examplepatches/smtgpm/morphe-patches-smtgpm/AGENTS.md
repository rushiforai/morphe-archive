# Adding a patched app

- Copy the app's original launcher icon into `.github/assets/icons/<app>.png`.
- Add the app to the README's patched apps table and create a matching collapsible section with its icon, patch count, descriptions and setup notes. Follow the existing 36 px icon format.
- Run `python3 tools/check_readme_icons.py` before committing and include the icon in the commit.
